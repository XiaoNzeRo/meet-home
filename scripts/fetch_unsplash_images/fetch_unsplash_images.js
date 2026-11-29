/**
 * 从 Unsplash（公开图片）抓取公寓/房间图片并下载到本地目录。
 *
 * 为什么使用 API 而不是直接“爬页面”：
 * - ✅ 稳定：页面 DOM 容易改版，API 相对稳定
 * - ✅ 合规：Unsplash 官方建议通过 API 获取图片，并触发 download_location 计数
 * - ✅ 可控：可做关键词、分页、去重、限流、失败重试
 *
 * 你需要先准备 Unsplash Access Key：
 * - 打开 https://unsplash.com/developers 注册应用获取 Access Key
 * - 在环境变量中设置：UNSPLASH_ACCESS_KEY=xxxx
 *
 * 用法（PowerShell）：
 *   # 查看帮助
 *   node .\scripts\fetch_unsplash_images.js --help
 *
 *   # 默认：公寓10张、房间100张，下载到 scripts/downloads/
 *   $env:UNSPLASH_ACCESS_KEY="YOUR_KEY"
 *   node .\scripts\fetch_unsplash_images.js
 *
 *   # 自定义数量与目录
 *   node .\scripts\fetch_unsplash_images.js --apartmentCount 10 --roomCount 100 --outDir .\scripts\downloads
 *
 * 输出：
 * - scripts/downloads/apartments/*.jpg
 * - scripts/downloads/rooms/*.jpg
 * - scripts/downloads/manifest.json  （图片元数据清单，便于后续入库/绑定）
 */

const fs = require("fs");
const path = require("path");

const UNSPLASH_API_BASE = "https://api.unsplash.com";
const DEFAULT_APARTMENT_COUNT = 10;
const DEFAULT_ROOM_COUNT = 100;

// 为了“更像系统里的公寓/房间”，用多关键词轮询，减少同质化。
const DEFAULT_APARTMENT_QUERIES = [
  "apartment building exterior",
  "apartment complex",
  "apartment lobby",
  "apartment corridor",
  "apartment facade",
  "apartment entrance",
];

const DEFAULT_ROOM_QUERIES = [
  "bedroom",
  "modern bedroom",
  "cozy bedroom",
  "living room",
  "minimal room interior",
  "studio apartment interior",
  "hotel room interior",
  "dorm room",
];

function parseArgs(argv) {
  const args = {};
  for (let i = 2; i < argv.length; i++) {
    const item = argv[i];
    if (!item.startsWith("--")) continue;
    const key = item.slice(2);
    const next = argv[i + 1];
    if (next && !next.startsWith("--")) {
      args[key] = next;
      i++;
    } else {
      args[key] = true;
    }
  }
  return args;
}

function toInt(value, fallback) {
  const n = Number.parseInt(String(value), 10);
  return Number.isFinite(n) ? n : fallback;
}

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

function ensureDir(dirPath) {
  fs.mkdirSync(dirPath, { recursive: true });
}

function safeFilename(name) {
  return String(name).replace(/[\\/:*?"<>|]/g, "_");
}

function pickExtByContentType(contentType) {
  if (!contentType) return "jpg";
  const ct = contentType.toLowerCase();
  if (ct.includes("png")) return "png";
  if (ct.includes("webp")) return "webp";
  return "jpg";
}

async function fetchWithRetry(url, options = {}, { retries = 6, baseBackoffMs = 800 } = {}) {
  let lastErr = null;
  for (let attempt = 0; attempt <= retries; attempt++) {
    try {
      const res = await fetch(url, options);
      // 429/5xx 做退避重试
      if (res.status === 429 || (res.status >= 500 && res.status <= 599)) {
        const retryAfter = res.headers.get("retry-after");
        const waitMs =
          (retryAfter ? toInt(retryAfter, 0) * 1000 : 0) ||
          Math.min(20_000, baseBackoffMs * Math.pow(2, attempt));
        await sleep(waitMs);
        continue;
      }
      return res;
    } catch (e) {
      lastErr = e;
      const waitMs = Math.min(20_000, baseBackoffMs * Math.pow(2, attempt));
      await sleep(waitMs);
    }
  }
  throw lastErr || new Error(`请求失败：${url}`);
}

async function fetchJson(url, options = {}) {
  const res = await fetchWithRetry(url, options);
  const text = await res.text();
  let json;
  try {
    json = JSON.parse(text);
  } catch {
    throw new Error(`非 JSON 响应：${url}，status=${res.status}，body=${text.slice(0, 200)}`);
  }
  if (!res.ok) {
    const msg = json && (json.errors || json.error || json.message);
    throw new Error(`Unsplash API 错误：status=${res.status}，${JSON.stringify(msg)}`);
  }
  return json;
}

function buildApiUrl(pathname, query) {
  const url = new URL(UNSPLASH_API_BASE + pathname);
  if (query && typeof query === "object") {
    for (const [k, v] of Object.entries(query)) {
      if (v === null || v === undefined || v === "") continue;
      url.searchParams.set(k, String(v));
    }
  }
  return url.toString();
}

/**
 * 搜索图片：返回 photo 列表（Unsplash Photo 对象）。
 * https://unsplash.com/documentation#search-photos
 */
async function searchPhotos({ accessKey, query, page, perPage, orientation }) {
  const url = buildApiUrl("/search/photos", {
    query,
    page,
    per_page: perPage,
    orientation,
    content_filter: "high",
    client_id: accessKey,
  });
  const data = await fetchJson(url, {
    method: "GET",
    headers: { "Accept-Version": "v1" },
  });
  return Array.isArray(data.results) ? data.results : [];
}

/**
 * 根据 Unsplash 规范，下载前建议调用 download_location（用于统计/规范下载流程）。
 * https://unsplash.com/documentation#track-a-photo-download
 */
async function resolveDownloadUrl({ accessKey, photo }) {
  if (photo && photo.links && photo.links.download_location) {
    const url = `${photo.links.download_location}?client_id=${encodeURIComponent(accessKey)}`;
    try {
      const data = await fetchJson(url, {
        method: "GET",
        headers: { "Accept-Version": "v1" },
      });
      if (data && data.url) return data.url;
    } catch {
      // 忽略：兜底用 urls.full/regular
    }
  }
  // 兜底：full > regular > raw
  return (photo && photo.urls && (photo.urls.full || photo.urls.regular || photo.urls.raw)) || null;
}

async function downloadToFile({ url, filePath }) {
  const res = await fetchWithRetry(url, { method: "GET" });
  if (!res.ok) {
    const body = await res.text().catch(() => "");
    throw new Error(`下载失败：status=${res.status}，url=${url}，body=${body.slice(0, 200)}`);
  }
  const arrayBuffer = await res.arrayBuffer();
  const buf = Buffer.from(arrayBuffer);
  fs.writeFileSync(filePath, buf);
  return {
    bytes: buf.length,
    contentType: res.headers.get("content-type"),
  };
}

/**
 * 批量获取指定数量的照片（跨关键词轮询、分页、去重）。
 * 注意：Unsplash API 单次 per_page 最大 30。
 */
async function collectPhotos({
  accessKey,
  queries,
  targetCount,
  perPage = 30,
  orientation = "landscape",
  maxPagesPerQuery = 8,
  minDelayMs = 350,
}) {
  const out = [];
  const seen = new Set();

  // 轮询多个 query，降低同质化，同时提高“凑够数量”的成功率。
  let qIndex = 0;
  while (out.length < targetCount && qIndex < queries.length * 2) {
    const q = queries[qIndex % queries.length];
    qIndex++;

    for (let page = 1; page <= maxPagesPerQuery && out.length < targetCount; page++) {
      const photos = await searchPhotos({
        accessKey,
        query: q,
        page,
        perPage,
        orientation,
      });

      for (const p of photos) {
        if (!p || !p.id) continue;
        if (seen.has(p.id)) continue;
        seen.add(p.id);
        out.push(p);
        if (out.length >= targetCount) break;
      }

      // 轻度限流，避免触发 429，也更友好。
      await sleep(minDelayMs);
    }
  }

  return out.slice(0, targetCount);
}

async function main() {
  const args = parseArgs(process.argv);

  if (args.help) {
    console.log(
      [
        "Unsplash 图片抓取脚本",
        "",
        "必需环境变量：",
        "  - UNSPLASH_ACCESS_KEY：Unsplash Developers 的 Access Key",
        "",
        "常用参数：",
        "  --apartmentCount 10     公寓图片数量（默认 10）",
        "  --roomCount 100         房间图片数量（默认 100）",
        "  --outDir .\\scripts\\downloads  输出目录（默认 scripts/downloads）",
        "",
        "示例：",
        "  $env:UNSPLASH_ACCESS_KEY='YOUR_KEY'",
        "  node .\\scripts\\fetch_unsplash_images.js",
      ].join("\n")
    );
    return;
  }

  const accessKey = process.env.UNSPLASH_ACCESS_KEY || process.env.UNSPLASH_KEY;
  if (!accessKey) {
    throw new Error("缺少环境变量 UNSPLASH_ACCESS_KEY（请在 https://unsplash.com/developers 获取 Access Key）");
  }

  const apartmentCount = toInt(args.apartmentCount, DEFAULT_APARTMENT_COUNT);
  const roomCount = toInt(args.roomCount, DEFAULT_ROOM_COUNT);
  const outDir = path.resolve(process.cwd(), args.outDir || path.join("scripts", "downloads"));

  if (apartmentCount <= 0 || roomCount <= 0) {
    throw new Error("apartmentCount / roomCount 必须为正整数");
  }

  const apartmentDir = path.join(outDir, "apartments");
  const roomDir = path.join(outDir, "rooms");
  ensureDir(apartmentDir);
  ensureDir(roomDir);

  console.log(`输出目录：${outDir}`);
  console.log(`准备抓取：公寓 ${apartmentCount} 张，房间 ${roomCount} 张`);

  console.log("\n[1/3] 搜索公寓图片...");
  const apartmentPhotos = await collectPhotos({
    accessKey,
    queries: DEFAULT_APARTMENT_QUERIES,
    targetCount: apartmentCount,
    orientation: "landscape",
  });
  if (apartmentPhotos.length < apartmentCount) {
    console.warn(`公寓图片未凑够：实际=${apartmentPhotos.length}，期望=${apartmentCount}（可增加 maxPages 或调整关键词）`);
  }

  console.log("[2/3] 搜索房间图片...");
  const roomPhotos = await collectPhotos({
    accessKey,
    queries: DEFAULT_ROOM_QUERIES,
    targetCount: roomCount,
    orientation: "landscape",
  });
  if (roomPhotos.length < roomCount) {
    console.warn(`房间图片未凑够：实际=${roomPhotos.length}，期望=${roomCount}（可增加 maxPages 或调整关键词）`);
  }

  const manifest = {
    generatedAt: new Date().toISOString(),
    source: "unsplash",
    apartmentCount: apartmentPhotos.length,
    roomCount: roomPhotos.length,
    apartments: [],
    rooms: [],
  };

  console.log("[3/3] 开始下载图片（含失败重试与轻度限流）...");

  async function handleOne(type, idx, photo, targetDir) {
    const downloadUrl = await resolveDownloadUrl({ accessKey, photo });
    if (!downloadUrl) throw new Error(`无法解析下载链接：photoId=${photo && photo.id}`);

    // 文件命名：类型 + 序号 + unsplashId，确保稳定可追溯
    const baseName = safeFilename(`${type}_${String(idx + 1).padStart(3, "0")}_${photo.id}`);
    const tmpPath = path.join(targetDir, `${baseName}.tmp`);

    const { contentType, bytes } = await downloadToFile({ url: downloadUrl, filePath: tmpPath });
    const ext = pickExtByContentType(contentType);
    const finalPath = path.join(targetDir, `${baseName}.${ext}`);
    fs.renameSync(tmpPath, finalPath);

    // attribution：建议保留作者/链接，后续你若展示在页面上也方便合规署名
    const user = photo.user || {};
    const item = {
      type,
      localPath: finalPath,
      bytes,
      contentType,
      unsplash: {
        id: photo.id,
        createdAt: photo.created_at,
        width: photo.width,
        height: photo.height,
        color: photo.color,
        blurHash: photo.blur_hash,
        description: photo.description || photo.alt_description || null,
        pageUrl: photo.links ? photo.links.html : null,
        downloadUrl,
        user: {
          name: user.name || null,
          username: user.username || null,
          profileUrl: user.links ? user.links.html : null,
        },
      },
    };
    return item;
  }

  // 顺序下载：避免对外部服务产生突发流量；同时减少 429 风险。
  for (let i = 0; i < apartmentPhotos.length; i++) {
    const item = await handleOne("apartment", i, apartmentPhotos[i], apartmentDir);
    manifest.apartments.push(item);
    console.log(`  公寓 ${i + 1}/${apartmentPhotos.length} 下载完成：${path.basename(item.localPath)}`);
    await sleep(250);
  }

  for (let i = 0; i < roomPhotos.length; i++) {
    const item = await handleOne("room", i, roomPhotos[i], roomDir);
    manifest.rooms.push(item);
    console.log(`  房间 ${i + 1}/${roomPhotos.length} 下载完成：${path.basename(item.localPath)}`);
    await sleep(250);
  }

  const manifestPath = path.join(outDir, "manifest.json");
  fs.writeFileSync(manifestPath, JSON.stringify(manifest, null, 2), "utf-8");

  console.log("\n完成。");
  console.log(`- 公寓图片：${apartmentDir}`);
  console.log(`- 房间图片：${roomDir}`);
  console.log(`- 清单文件：${manifestPath}`);
}

main().catch((err) => {
  console.error("\n脚本执行失败：", err && err.message ? err.message : err);
  process.exit(1);
});


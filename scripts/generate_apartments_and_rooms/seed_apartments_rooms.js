/**
 * 批量创建公寓 + 房间数据（并触发房间向量构建）。
 *
 * ✅ 公寓：调用 /admin/apartment/saveOrUpdate
 * ✅ 房间：调用 /admin/room/saveOrUpdate（保存后会调用 vectorRoomIndexService.rebuildByRoomId）
 * ✅ 为确保向量真正入库：需要“发布房间”（以及房间所属公寓已发布）
 *
 * 由于后台登录接口需要验证码，本脚本会：
 * 1) 请求验证码并保存到本地 png
 * 2) 你手动打开图片输入验证码
 * 3) 登录拿 token 后批量创建数据
 *
 * 用法（PowerShell）：
 *   node seed_apartments_rooms.js --baseUrl http://localhost:8080
 *
 * 环境变量（命令行参数优先）：
 *   BASE_URL, ADMIN_USERNAME, ADMIN_PASSWORD
 */

const fs = require("fs");
const path = require("path");
const readline = require("readline");

const DEFAULT_BASE_URL = process.env.BASE_URL || "http://localhost:8080";
const DEFAULT_USERNAME = process.env.ADMIN_USERNAME;
const DEFAULT_PASSWORD = process.env.ADMIN_PASSWORD;

const APARTMENT_COUNT = 10;
const ROOMS_PER_APARTMENT = 6;

const RELEASED = 1; // ReleaseStatus.RELEASED (1)
const NOT_RELEASED = 0; // ReleaseStatus.NOT_RELEASED (0)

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

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

function randomInt(min, max) {
  return Math.floor(Math.random() * (max - min + 1)) + min;
}

function randomChoice(arr) {
  return arr[Math.floor(Math.random() * arr.length)];
}

function sample(arr, k) {
  if (!Array.isArray(arr) || arr.length === 0) return [];
  const copy = [...arr];
  const out = [];
  const target = Math.min(k, copy.length);
  for (let i = 0; i < target; i++) {
    const idx = Math.floor(Math.random() * copy.length);
    out.push(copy[idx]);
    copy.splice(idx, 1);
  }
  return out;
}

function makeMobile() {
  const second = randomChoice(["3", "4", "5", "6", "7", "8", "9"]);
  let rest = "";
  for (let i = 0; i < 9; i++) rest += String(randomInt(0, 9));
  return `1${second}${rest}`;
}

function makeLatLng() {
  // 随机生成一个“中国范围内”的经纬度（用于测试/展示）
  const lat = (Math.random() * (45 - 20) + 20).toFixed(6);
  const lng = (Math.random() * (125 - 100) + 100).toFixed(6);
  return { latitude: lat, longitude: lng };
}

function buildApartmentName(provinceName, cityName, districtName, idx) {
  const suffix = ["闲云公寓", "雅居公寓", "悦享公寓", "栖居公寓", "云栖公寓"];
  return `${cityName}${districtName}${randomChoice(suffix)}·${idx + 1}号院`;
}

function buildIntro(name) {
  const templates = [
    `【${name}】位于城市成熟生活圈，交通便利，周边商业与公共服务完善。公区干净整洁，管理规范，适合通勤与长期居住。`,
    `【${name}】主打舒适与安全，配套齐全，生活氛围安静。步行可达便利店、餐饮与公交站点，居住体验友好。`,
    `【${name}】环境整洁、配套完善，适合年轻人合租/独居。周边生活设施丰富，出行便捷。`,
  ];
  return randomChoice(templates);
}

async function prompt(question) {
  const rl = readline.createInterface({
    input: process.stdin,
    output: process.stdout,
  });
  return new Promise((resolve) => {
    rl.question(question, (answer) => {
      rl.close();
      resolve(answer);
    });
  });
}

function stripBase64Prefix(base64) {
  if (!base64) return base64;
  const idx = base64.indexOf("base64,");
  if (idx >= 0) return base64.slice(idx + "base64,".length);
  return base64;
}

function assertOk(result, context) {
  if (!result || typeof result.code !== "number") {
    throw new Error(`${context}：响应格式异常`);
  }
  if (result.code !== 200) {
    throw new Error(`${context}：${result.message || "请求失败"}（code=${result.code}）`);
  }
}

async function main() {
  const args = parseArgs(process.argv);
  const baseUrl = (args.baseUrl || DEFAULT_BASE_URL).replace(/\/$/, "");
  const username = args.username || DEFAULT_USERNAME;
  const password = args.password || DEFAULT_PASSWORD;
  if (!username || !password) {
    throw new Error("请设置 ADMIN_USERNAME 和 ADMIN_PASSWORD，或传入对应的命令行参数");
  }

  const state = {
    token: null,
  };

  async function api(pathname, { method = "GET", query, body } = {}) {
    const url = new URL(baseUrl + pathname);
    if (query && typeof query === "object") {
      Object.entries(query).forEach(([k, v]) => {
        if (v === null || v === undefined || v === "") return;
        url.searchParams.set(k, String(v));
      });
    }

    const headers = {
      "Content-Type": "application/json",
    };
    if (state.token) headers["access-token"] = state.token;

    const res = await fetch(url.toString(), {
      method,
      headers,
      body: body ? JSON.stringify(body) : undefined,
    });

    const text = await res.text();
    let json;
    try {
      json = JSON.parse(text);
    } catch {
      throw new Error(`请求失败：${method} ${url}，非 JSON 响应：${text.slice(0, 200)}`);
    }
    return json;
  }

  console.log(`[1/6] 获取验证码...`);
  const captchaRes = await api("/admin/login/captcha");
  assertOk(captchaRes, "获取验证码失败");
  const { image, key } = captchaRes.data || {};
  if (!image || !key) throw new Error("验证码接口返回缺少 image/key");

  const captchaBase64 = stripBase64Prefix(image);
  const captchaPath = path.resolve(__dirname, "captcha.png");
  fs.writeFileSync(captchaPath, Buffer.from(captchaBase64, "base64"));
  console.log(`验证码已保存到：${captchaPath}`);
  console.log(`请打开图片查看验证码。`);

  const captchaCode = String(await prompt("请输入验证码（不区分大小写）：")).trim();
  if (!captchaCode) throw new Error("未输入验证码，退出。");

  console.log(`[2/6] 登录获取 token...`);
  const loginRes = await api("/admin/login", {
    method: "POST",
    body: {
      username,
      password,
      captchaKey: key,
      captchaCode,
    },
  });
  assertOk(loginRes, "登录失败");
  state.token = loginRes.data;
  console.log(`登录成功。token 已获取。`);

  console.log(`[3/6] 拉取地区信息（省/市/区）...`);
  const provinceRes = await api("/admin/region/province/list");
  assertOk(provinceRes, "查询省份失败");
  const provinces = provinceRes.data || [];
  if (!provinces.length) throw new Error("省份列表为空");

  async function pickRegion() {
    // 随机挑一个有城市/区县的省市区
    for (let t = 0; t < 20; t++) {
      const province = randomChoice(provinces);
      const cityRes = await api("/admin/region/city/listByProvinceId", {
        query: { id: province.id },
      });
      assertOk(cityRes, "查询城市失败");
      const cities = cityRes.data || [];
      if (!cities.length) continue;

      const city = randomChoice(cities);
      const districtRes = await api("/admin/region/district/listByCityId", {
        query: { id: city.id },
      });
      assertOk(districtRes, "查询区县失败");
      const districts = districtRes.data || [];
      if (!districts.length) continue;

      const district = randomChoice(districts);
      return { province, city, district };
    }
    throw new Error("无法随机到有效的省市区（请检查地区数据是否完整）");
  }

  console.log(`[4/6] 拉取可选配置（用于随机填充房间属性/配套/标签等）...`);
  // 这些不是强制字段，但有助于生成更“真实”的向量内容
  const [attrRes, facilityRoomRes, labelRoomRes, payRes, termRes, facilityAptRes, labelAptRes] =
    await Promise.all([
      api("/admin/attr/list"),
      api("/admin/facility/list", { query: { type: 2 } }), // ItemType.ROOM=2
      api("/admin/label/list", { query: { type: 2 } }), // ItemType.ROOM=2
      api("/admin/payment/list"),
      api("/admin/term/list"),
      api("/admin/facility/list", { query: { type: 1 } }), // ItemType.APARTMENT=1
      api("/admin/label/list", { query: { type: 1 } }), // ItemType.APARTMENT=1
    ]);

  // 忽略非 200 的情况（不影响最小化灌数据）
  const attrKeys = attrRes && attrRes.code === 200 ? attrRes.data || [] : [];
  const roomFacilities = facilityRoomRes && facilityRoomRes.code === 200 ? facilityRoomRes.data || [] : [];
  const roomLabels = labelRoomRes && labelRoomRes.code === 200 ? labelRoomRes.data || [] : [];
  const paymentTypes = payRes && payRes.code === 200 ? payRes.data || [] : [];
  const leaseTerms = termRes && termRes.code === 200 ? termRes.data || [] : [];
  const aptFacilities = facilityAptRes && facilityAptRes.code === 200 ? facilityAptRes.data || [] : [];
  const aptLabels = labelAptRes && labelAptRes.code === 200 ? labelAptRes.data || [] : [];

  const allAttrValueIds = [];
  for (const k of attrKeys) {
    if (Array.isArray(k.attrValueList)) {
      for (const v of k.attrValueList) {
        if (v && v.id) allAttrValueIds.push(v.id);
      }
    }
  }

  console.log(`[5/6] 开始创建 ${APARTMENT_COUNT} 套公寓，每套 ${ROOMS_PER_APARTMENT} 个房间...`);

  const runId = `seed_${Date.now()}`;
  const created = [];

  for (let i = 0; i < APARTMENT_COUNT; i++) {
    const region = await pickRegion();
    const { province, city, district } = region;
    const name = buildApartmentName(province.name, city.name, district.name, i);
    const intro = buildIntro(name);
    const { latitude, longitude } = makeLatLng();
    const phone = makeMobile();
    const addressDetail = `${province.name}${city.name}${district.name}${randomInt(1, 99)}号`;

    const apartmentPayload = {
      name: `${name}（${runId}）`,
      introduction: intro,
      provinceId: province.id,
      cityId: city.id,
      districtId: district.id,
      addressDetail,
      latitude,
      longitude,
      phone,
      // 关联信息：可为空；为增强数据丰富度，随机取少量
      facilityInfoIds: sample(aptFacilities.map((x) => x.id).filter(Boolean), randomInt(0, 4)),
      labelIds: sample(aptLabels.map((x) => x.id).filter(Boolean), randomInt(0, 4)),
      feeValueIds: [],
      graphVoList: [],
      // 不传 isRelease，后续用 updateReleaseStatusById 可靠发布
    };

    console.log(`\n[公寓 ${i + 1}/${APARTMENT_COUNT}] 创建：${apartmentPayload.name}`);
    const saveAptRes = await api("/admin/apartment/saveOrUpdate", {
      method: "POST",
      body: apartmentPayload,
    });
    assertOk(saveAptRes, "创建公寓失败");

    // 通过区县下公寓列表反查 id（saveOrUpdate 不返回 id）
    let apartmentId = null;
    for (let retry = 0; retry < 15; retry++) {
      const listRes = await api("/admin/apartment/listInfoByDistrictId", {
        query: { id: district.id },
      });
      assertOk(listRes, "查询公寓列表失败");
      const list = listRes.data || [];
      const hit = list.find((x) => x && x.name === apartmentPayload.name);
      if (hit && hit.id) {
        apartmentId = hit.id;
        break;
      }
      await sleep(300);
    }
    if (!apartmentId) {
      throw new Error(`无法反查新建公寓ID：${apartmentPayload.name}`);
    }
    console.log(`公寓ID：${apartmentId}`);

    // 发布公寓（否则房间发布校验会失败）
    const releaseAptRes = await api("/admin/apartment/updateReleaseStatusById", {
      method: "POST",
      query: { id: apartmentId, status: RELEASED },
    });
    assertOk(releaseAptRes, "发布公寓失败");
    console.log(`公寓已发布。`);

    const rooms = [];
    for (let j = 0; j < ROOMS_PER_APARTMENT; j++) {
      const roomNumber = String(100 + j + 1); // 101~106
      const rent = randomInt(1500, 6500);

      const roomPayload = {
        roomNumber,
        rent,
        apartmentId,
        // 关联信息：可为空；为增强向量内容，随机取少量
        attrValueIds: sample(allAttrValueIds, randomInt(0, 4)),
        facilityInfoIds: sample(roomFacilities.map((x) => x.id).filter(Boolean), randomInt(0, 4)),
        labelInfoIds: sample(roomLabels.map((x) => x.id).filter(Boolean), randomInt(0, 4)),
        paymentTypeIds: sample(paymentTypes.map((x) => x.id).filter(Boolean), randomInt(1, 2)),
        leaseTermIds: sample(leaseTerms.map((x) => x.id).filter(Boolean), randomInt(1, 2)),
        graphVoList: [],
      };

      console.log(`  [房间 ${j + 1}/${ROOMS_PER_APARTMENT}] 创建房间号=${roomNumber}, rent=${rent}`);
      const saveRoomRes = await api("/admin/room/saveOrUpdate", {
        method: "POST",
        body: roomPayload,
      });
      assertOk(saveRoomRes, "创建房间失败");

      // 反查房间 id（saveOrUpdate 不返回 id）
      let roomId = null;
      for (let retry = 0; retry < 15; retry++) {
        const pageRes = await api("/admin/room/pageItem", {
          query: {
            current: 1,
            size: 200,
            provinceId: province.id,
            cityId: city.id,
            districtId: district.id,
            apartmentId,
          },
        });
        assertOk(pageRes, "查询房间列表失败");
        const records = (pageRes.data && pageRes.data.records) || [];
        const hit = records.find((x) => x && x.roomNumber === roomNumber && x.apartmentId === apartmentId);
        if (hit && hit.id) {
          roomId = hit.id;
          break;
        }
        await sleep(300);
      }
      if (!roomId) {
        throw new Error(`无法反查新建房间ID：apartmentId=${apartmentId}, roomNumber=${roomNumber}`);
      }

      // 发布房间（发布会触发向量重建与写入向量库）
      const releaseRoomRes = await api("/admin/room/updateReleaseStatusById", {
        method: "POST",
        query: { id: roomId, status: RELEASED },
      });
      assertOk(releaseRoomRes, "发布房间失败");

      rooms.push({ roomId, roomNumber, rent });
      console.log(`    房间已发布并触发向量构建：roomId=${roomId}`);
    }

    created.push({
      apartmentId,
      apartmentName: apartmentPayload.name,
      region: { provinceId: province.id, cityId: city.id, districtId: district.id },
      rooms,
    });
  }

  console.log(`\n[6/6] 完成。共创建公寓 ${created.length} 套。`);

  const outPath = path.resolve(__dirname, `seed_result_${runId}.json`);
  fs.writeFileSync(outPath, JSON.stringify(created, null, 2), "utf-8");
  console.log(`结果已输出：${outPath}`);
  console.log(`如需兜底重建全部向量，可调用：POST ${baseUrl}/admin/vector/room/rebuildAll`);
}

main().catch((err) => {
  console.error("\n脚本执行失败：", err && err.message ? err.message : err);
  process.exit(1);
});


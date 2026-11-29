import { service } from "@/utils/http";

/**
 * @description 上传文件
 * @param file 文件对象
 * @returns 文件URL
 */
export function uploadFile(file: File) {
  const formData = new FormData();
  formData.append("file", file);

  return service.post<string>("/app/file/upload", formData, {
    headers: {
      "Content-Type": "multipart/form-data"
    }
  }).then((response: any) => {
    // 响应拦截器已经处理了响应，返回格式为 { code, data, message }
    // 如果 data 是字符串，直接返回；如果是对象，取 data 字段
    const url = typeof response === "string" ? response : (response.data || "");
    return {
      data: url
    };
  });
}


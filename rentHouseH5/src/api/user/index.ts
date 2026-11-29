import http from "@/utils/http";
import type {
  EmailCodeQueryInterface,
  loginQueryInterface,
  settingsInterface,
  SmsCodeQueryInterface,
  UserInfoInterface
} from "@/api/user/types";

/**
 * @description 登录
 * @param params
 */
export function login(params: loginQueryInterface) {
  return http.post<string>(`/app/login`, params);
}

/**
 * @description 通过邮箱登录
 * @param params
 */
export function loginByEmail(params: loginQueryInterface) {
  return http.post<string>(`/app/loginByEmail`, params);
}

/**
 * @description 设置用户信息
 * @param params
 */
export function setUserInfo(params: settingsInterface) {
  return http.post(`/app/settings/setUserInfo`, params);
}

/**
 * @description 保存或更新用户信息
 * @param params 用户信息
 */
export function saveOrUpdateUserInfo(params: Partial<UserInfoInterface>) {
  return http.post(`/app/userInfo/saveOrUpdate`, params);
}

/**
 * @description 获取短信验证码
 * @param params
 */
export function getSmsCode(params: SmsCodeQueryInterface) {
  return http.get(`/app/login/getCodeByPhone`, params);
}

/**
 * @description 获取邮件验证码
 * @param params
 */
export function getEmailCode(params: EmailCodeQueryInterface) {
  return http.get(`/app/login/getCodeByEmail`, params);
}

/**
 * @description 获取用户信息
 */
export function getUserInfo() {
  return http.get<UserInfoInterface>(`/app/userInfo/userInfo`);
}

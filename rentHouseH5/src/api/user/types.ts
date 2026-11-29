// 登录
export interface loginQueryInterface {
  // 手机号码
  phone: string;
  email: string;
  // 	短信验证码
  code: string;
}
// 设置
export interface settingsInterface {
  // 手机号码
  phone: string;
  email: string;
}
// 获取短信验证码
export interface SmsCodeQueryInterface {
  // 手机号码
  phone: string;
}

// 获取邮件验证码
export interface EmailCodeQueryInterface {
  // 邮件地址
  email: string;
}

// 用户信息
export interface UserInfoInterface {
  id?: number;
  // 头像
  avatarUrl?: string;

  // 身份证号码
  identificationNumber?: string;

  // 用户名
  nickname?: string;

  // 手机号
  phone?: string;

  // 邮箱
  email?: string;

  // 状态
  status?: string;
}
// 用户state
export interface UserStateInterface {
  // 用户信息
  userInfo: UserInfoInterface | null;
  // token
  token: string | null;
}

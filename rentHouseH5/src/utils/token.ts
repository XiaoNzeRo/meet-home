// 获取token
import { useUserStore } from "@/store/modules/user";
export const getToken = () => {
  const userStore = useUserStore();
  return userStore.token;
};
// 设置token
export const setToken = (token: string) => {
  const userStore = useUserStore();
  userStore.setToken(token);
};
// 移除token
export const removeToken = () => {
  const userStore = useUserStore();
  userStore.$reset();
};

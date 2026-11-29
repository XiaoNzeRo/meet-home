import {
  createRouter,
  createWebHashHistory,
  type RouteLocationNormalized
} from "vue-router";
import routes from "./routes";
import { useCachedViewStoreHook } from "@/store/modules/cachedView";
import NProgress from "@/utils/progress";
import setPageTitle from "@/utils/set-page-title";
import { getToken } from "@/utils/token";

const router = createRouter({
  history: createWebHashHistory(),
  routes
});

export interface toRouteType extends RouteLocationNormalized {
  meta: {
    title?: string;
    noCache?: boolean;
    /** 是否需要登录才能访问，未登录时跳转登录页并带上 redirect */
    requiresAuth?: boolean;
  };
}

router.beforeEach((to: toRouteType, from, next) => {
  NProgress.start();

  // 需要登录但未登录：跳转登录页，并记录目标路径以便登录后回跳
  if (to.meta.requiresAuth && !getToken()) {
    next({
      path: "/login",
      query: { redirect: to.fullPath }
    });
    return;
  }

  // 解决路由缓存导致的 keep-alive 组件不刷新的问题
  if (to.name === "Login") {
    useCachedViewStoreHook().delAllCachedViews();
  }
  // 路由缓存
  useCachedViewStoreHook().addCachedView(to);
  // 页面 title
  setPageTitle(to.meta.title);
  next();
});

router.afterEach(() => {
  NProgress.done();
});

export default router;

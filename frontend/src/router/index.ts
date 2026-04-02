import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router';

import { setupRouterGuard } from './guard';
import { addDynamicRoutesToRouter, resetDynamicRoutesFromRouter } from './runtime';
import { staticRoutes } from './static-routes';

const router = createRouter({
  history: createWebHistory(),
  routes: staticRoutes,
  scrollBehavior: () => ({ top: 0 }),
});

export function addDynamicRoutes(routes: RouteRecordRaw[]) {
  addDynamicRoutesToRouter(router, routes);
}

export function resetDynamicRoutes() {
  resetDynamicRoutesFromRouter(router);
}

setupRouterGuard(router, addDynamicRoutes, resetDynamicRoutes);

export default router;

import type { RouteRecordName, RouteRecordRaw, Router } from 'vue-router';

const dynamicRouteNames = new Set<RouteRecordName>();

function collectRouteNames(route: RouteRecordRaw) {
  if (route.name) {
    dynamicRouteNames.add(route.name as NonNullable<RouteRecordName>);
  }
  route.children?.forEach((child) => collectRouteNames(child));
}

export function addDynamicRoutesToRouter(router: Router, routes: RouteRecordRaw[]) {
  routes.forEach((route) => {
    router.addRoute('Root', route);
    collectRouteNames(route);
  });
}

export function resetDynamicRoutesFromRouter(router: Router) {
  dynamicRouteNames.forEach((routeName) => {
    const normalizedName = routeName as NonNullable<RouteRecordName>;
    if (router.hasRoute(normalizedName)) {
      router.removeRoute(normalizedName);
    }
  });
  dynamicRouteNames.clear();
}

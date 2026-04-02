import type { MenuItem } from '@/types/auth';
import type { RouteRecordRaw } from 'vue-router';

import { featureRoutes } from './static-routes';

function normalizePath(path: string): string {
  if (!path) {
    return '/';
  }
  return path.startsWith('/') ? path : `/${path}`;
}

function resolvePath(parentPath: string, childPath: string): string {
  if (childPath.startsWith('/')) {
    return normalizePath(childPath);
  }
  if (!parentPath || parentPath === '/') {
    return normalizePath(childPath);
  }
  return normalizePath(`${parentPath}/${childPath}`.replace(/\/+/g, '/'));
}

function collectMenuMap(menus: MenuItem[], map = new Map<string, MenuItem>()) {
  menus.forEach((menu) => {
    const fullPath = normalizePath(menu.path);
    map.set(fullPath, menu);
    if (menu.children?.length) {
      collectMenuMap(menu.children, map);
    }
  });
  return map;
}

function filterRouteTree(
  routes: RouteRecordRaw[],
  menuMap: Map<string, MenuItem>,
  parentPath = '/',
): RouteRecordRaw[] {
  return routes.reduce<RouteRecordRaw[]>((result, route) => {
    const fullPath = resolvePath(parentPath, route.path);
    const filteredChildren = route.children?.length
      ? filterRouteTree(route.children, menuMap, fullPath)
      : [];
    const matchedMenu = menuMap.get(fullPath);
    const shouldInclude = Boolean(matchedMenu) || filteredChildren.length > 0;

    if (!shouldInclude) {
      return result;
    }

    const nextRoute: RouteRecordRaw = {
      ...route,
      meta: {
        ...route.meta,
        title: matchedMenu?.title || matchedMenu?.name || route.meta?.title,
        menuPath: fullPath,
      },
    };

    if (filteredChildren.length > 0) {
      nextRoute.children = filteredChildren;
      if (!matchedMenu && !nextRoute.redirect) {
        const firstChild = filteredChildren[0];
        nextRoute.redirect = firstChild.path.startsWith('/')
          ? firstChild.path
          : resolvePath(fullPath, firstChild.path);
      }
    } else {
      delete nextRoute.children;
    }

    result.push(nextRoute);
    return result;
  }, []);
}

export function buildDynamicRoutes(menus: MenuItem[]): RouteRecordRaw[] {
  const menuMap = collectMenuMap(menus);
  return filterRouteTree(featureRoutes, menuMap);
}

export function getFirstRoutePath(routes: RouteRecordRaw[]): string {
  const [firstRoute] = routes;
  if (!firstRoute) {
    return '/dashboard';
  }
  if (typeof firstRoute.redirect === 'string') {
    return firstRoute.redirect;
  }
  if (firstRoute.children?.length) {
    return getFirstRoutePath(firstRoute.children);
  }
  return firstRoute.path.startsWith('/') ? firstRoute.path : `/${firstRoute.path}`;
}

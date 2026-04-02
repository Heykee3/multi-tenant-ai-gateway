import type { Router } from 'vue-router';
import type { RouteRecordRaw } from 'vue-router';

import { useAuthStore } from '@/stores/auth';
import { usePermissionStore } from '@/stores/permission';
import { useUserStore } from '@/stores/user';

async function bootstrapRoutes(
  addRoutes: (routes: RouteRecordRaw[]) => void,
  resetRoutes: () => void,
) {
  const userStore = useUserStore();
  const permissionStore = usePermissionStore();
  await userStore.fetchProfileAction();
  const routes = permissionStore.buildRoutes(userStore.menus);
  resetRoutes();
  addRoutes(routes);
}

export function setupRouterGuard(
  router: Router,
  addRoutes: (routes: RouteRecordRaw[]) => void,
  resetRoutes: () => void,
) {
  router.beforeEach(async (to) => {
    const authStore = useAuthStore();
    const userStore = useUserStore();
    const permissionStore = usePermissionStore();

    if (to.path === '/login') {
      if (!authStore.token) {
        return true;
      }

      if (!permissionStore.isRoutesReady) {
        await bootstrapRoutes(addRoutes, resetRoutes);
      }

      return permissionStore.homePath || '/dashboard';
    }

    if (!authStore.token) {
      return {
        path: '/login',
        query: {
          redirect: to.fullPath,
        },
      };
    }

    if (!permissionStore.isRoutesReady) {
      try {
        await bootstrapRoutes(addRoutes, resetRoutes);
        return {
          path: to.path,
          query: to.query,
          hash: to.hash,
          replace: true,
        };
      } catch {
        await authStore.logoutAction(false);
        userStore.clearProfile();
        permissionStore.reset();
        resetRoutes();
        return {
          path: '/login',
          query: {
            redirect: to.fullPath,
          },
        };
      }
    }

    return true;
  });
}

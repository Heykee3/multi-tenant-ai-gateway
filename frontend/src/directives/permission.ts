import type { App, Directive } from 'vue';

import { usePermissionStore } from '@/stores/permission';

function canAccess(required?: string | string[]) {
  return usePermissionStore().hasPermission(required);
}

export const permissionDirective: Directive<HTMLElement, string | string[]> = {
  mounted(el, binding) {
    if (!canAccess(binding.value)) {
      el.parentNode?.removeChild(el);
    }
  },
  updated(el, binding) {
    if (!canAccess(binding.value)) {
      el.parentNode?.removeChild(el);
    }
  },
};

export function setupPermissionDirective(app: App) {
  app.directive('permission', permissionDirective);
}

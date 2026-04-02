import { ref } from 'vue';
import { defineStore } from 'pinia';

import type { CurrentTenant } from '@/types/auth';
import { getStoredCurrentTenant, setStoredCurrentTenant } from '@/utils/auth';

export const useTenantStore = defineStore('tenant', () => {
  const currentTenant = ref<CurrentTenant | null>(getStoredCurrentTenant());

  function setCurrentTenant(tenant: CurrentTenant | null) {
    currentTenant.value = tenant;
    setStoredCurrentTenant(tenant);
  }

  function switchTenant(tenant: CurrentTenant | null) {
    setCurrentTenant(tenant);
  }

  return {
    currentTenant,
    setCurrentTenant,
    switchTenant,
  };
});

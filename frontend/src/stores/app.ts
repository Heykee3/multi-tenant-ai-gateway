import { ref } from 'vue';
import { defineStore } from 'pinia';

import { getStoredCurrentAppId, setStoredCurrentAppId } from '@/utils/auth';

export const useAppStore = defineStore('app', () => {
  const currentAppId = ref<number | null>(getStoredCurrentAppId());

  function setCurrentApp(appId: number | null) {
    currentAppId.value = appId;
    setStoredCurrentAppId(appId);
  }

  return {
    currentAppId,
    setCurrentApp,
  };
});

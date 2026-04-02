import { ref } from 'vue';
import { defineStore } from 'pinia';

import { fetchProfile } from '@/api/auth';
import type { CurrentUser, MenuItem, ProfileVO } from '@/types/auth';
import {
  getStoredMenus,
  getStoredPermissions,
  getStoredUserInfo,
  setStoredMenus,
  setStoredPermissions,
  setStoredUserInfo,
} from '@/utils/auth';

import { useTenantStore } from './tenant';

export const useUserStore = defineStore('user', () => {
  const userInfo = ref<CurrentUser | null>(getStoredUserInfo());
  const permissions = ref<string[]>(getStoredPermissions());
  const menus = ref<MenuItem[]>(getStoredMenus());

  function setProfile(profile: ProfileVO) {
    userInfo.value = profile.userInfo;
    permissions.value = profile.permissions;
    menus.value = profile.menus;
    setStoredUserInfo(profile.userInfo);
    setStoredPermissions(profile.permissions);
    setStoredMenus(profile.menus);
    useTenantStore().setCurrentTenant(profile.currentTenant);
  }

  function clearProfile() {
    userInfo.value = null;
    permissions.value = [];
    menus.value = [];
    setStoredUserInfo(null);
    setStoredPermissions([]);
    setStoredMenus([]);
    useTenantStore().setCurrentTenant(null);
  }

  async function fetchProfileAction() {
    const profile = await fetchProfile();
    setProfile(profile);
    return profile;
  }

  return {
    userInfo,
    permissions,
    menus,
    setProfile,
    clearProfile,
    fetchProfileAction,
  };
});

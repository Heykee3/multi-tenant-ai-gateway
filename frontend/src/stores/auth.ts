import { computed, ref } from 'vue';
import { defineStore } from 'pinia';

import { login, logout } from '@/api/auth';
import type { LoginRequest, LoginResponse } from '@/types/auth';
import {
  clearProfileStorage,
  clearTokenStorage,
  getAccessToken,
  getExpiresAt,
  getRefreshToken,
  setAccessToken,
  setExpiresAt,
  setRefreshToken,
} from '@/utils/auth';

export const useAuthStore = defineStore('auth', () => {
  const token = ref(getAccessToken());
  const refreshToken = ref(getRefreshToken());
  const expiresAt = ref(getExpiresAt());

  const isLoggedIn = computed(() => Boolean(token.value));

  function setAuth(payload: Pick<LoginResponse, 'accessToken' | 'refreshToken' | 'expiresIn'>) {
    token.value = payload.accessToken;
    refreshToken.value = payload.refreshToken;
    expiresAt.value = Date.now() + payload.expiresIn * 1000;
    setAccessToken(payload.accessToken);
    setRefreshToken(payload.refreshToken);
    setExpiresAt(expiresAt.value);
  }

  function clearAuth() {
    token.value = '';
    refreshToken.value = '';
    expiresAt.value = 0;
    clearTokenStorage();
    clearProfileStorage();
  }

  async function loginAction(payload: LoginRequest) {
    const response = await login(payload);
    setAuth(response);
    return response;
  }

  async function logoutAction(shouldRequest = true) {
    try {
      if (shouldRequest && token.value) {
        await logout();
      }
    } finally {
      clearAuth();
    }
  }

  return {
    token,
    refreshToken,
    expiresAt,
    isLoggedIn,
    setAuth,
    clearAuth,
    loginAction,
    logoutAction,
  };
});

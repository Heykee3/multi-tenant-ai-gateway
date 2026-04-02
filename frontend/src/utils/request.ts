import axios, { type AxiosError, type AxiosRequestConfig } from 'axios';
import { ElMessage } from 'element-plus';

import { handleMockRequest } from '@/mock';
import type { ApiResponse } from '@/types/common';

import { clearProfileStorage, clearTokenStorage, getAccessToken } from './auth';

const requestInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 15000,
});

let redirecting = false;

function redirectToLogin(): void {
  if (redirecting) {
    return;
  }

  redirecting = true;
  clearTokenStorage();
  clearProfileStorage();
  const redirect = encodeURIComponent(window.location.pathname + window.location.search);
  window.location.replace(`/login?redirect=${redirect}`);
}

function normalizeConfig(config: AxiosRequestConfig): AxiosRequestConfig {
  const headers = {
    ...(config.headers as Record<string, string> | undefined),
  };
  const token = getAccessToken();

  if (token && !headers.Authorization) {
    headers.Authorization = `Bearer ${token}`;
  }

  if (!headers['X-Request-Id']) {
    headers['X-Request-Id'] = `web-${Date.now()}`;
  }

  return {
    ...config,
    headers,
  };
}

async function http<T>(config: AxiosRequestConfig): Promise<T> {
  const normalizedConfig = normalizeConfig(config);

  if (import.meta.env.VITE_USE_MOCK === 'true') {
    return handleMockRequest<T>(normalizedConfig);
  }

  try {
    const response = await requestInstance.request<ApiResponse<T>>(normalizedConfig);
    const payload = response.data;

    if (payload.code !== 0) {
      ElMessage.error(payload.message || '请求失败');
      if (payload.code === 40100) {
        redirectToLogin();
      }
      throw new Error(payload.message || '请求失败');
    }

    return payload.data;
  } catch (error) {
    const axiosError = error as AxiosError<ApiResponse<unknown>>;
    const message =
      axiosError.response?.data?.message || axiosError.message || '网络请求失败';

    if (axiosError.response?.status === 401) {
      ElMessage.error('登录已过期，请重新登录');
      redirectToLogin();
      throw error;
    }

    ElMessage.error(message);
    throw error;
  }
}

export const request = {
  get<T>(url: string, config?: AxiosRequestConfig) {
    return http<T>({
      ...config,
      method: 'get',
      url,
    });
  },
  post<T, D = unknown>(url: string, data?: D, config?: AxiosRequestConfig) {
    return http<T>({
      ...config,
      method: 'post',
      url,
      data,
    });
  },
  put<T, D = unknown>(url: string, data?: D, config?: AxiosRequestConfig) {
    return http<T>({
      ...config,
      method: 'put',
      url,
      data,
    });
  },
  patch<T, D = unknown>(url: string, data?: D, config?: AxiosRequestConfig) {
    return http<T>({
      ...config,
      method: 'patch',
      url,
      data,
    });
  },
  delete<T>(url: string, config?: AxiosRequestConfig) {
    return http<T>({
      ...config,
      method: 'delete',
      url,
    });
  },
  upload<T>(url: string, data: FormData, config?: AxiosRequestConfig) {
    return http<T>({
      ...config,
      method: 'post',
      url,
      data,
      headers: {
        ...(config?.headers as Record<string, string> | undefined),
        'Content-Type': 'multipart/form-data',
      },
    });
  },
};

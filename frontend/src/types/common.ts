export type Id = number | string;

export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
  requestId: string;
}

export interface PageResult<T> {
  records: T[];
  total: number;
  current: number;
  size: number;
}

export interface PageQuery {
  current?: number;
  size?: number;
}

export interface OptionItem {
  label: string;
  value: Id;
  disabled?: boolean;
}

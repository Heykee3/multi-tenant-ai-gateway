import 'vue-router';

declare module 'vue-router' {
  interface RouteMeta {
    title?: string;
    icon?: string;
    hidden?: boolean;
    permission?: string | string[];
    activeMenu?: string;
    menuPath?: string;
  }
}

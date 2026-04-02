<template>
  <div class="app-layout">
    <aside class="app-layout__aside">
      <div class="app-layout__logo">
        <div class="app-layout__logo-mark">AI</div>
        <div>
          <div class="app-layout__logo-title">Gateway SaaS</div>
          <div class="app-layout__logo-subtitle">企业 AI 管理台</div>
        </div>
      </div>
      <SideMenu />
    </aside>
    <section class="app-layout__main">
      <HeaderBar />
      <TabBar />
      <main class="app-layout__content">
        <RouterView />
      </main>
    </section>
  </div>
</template>

<script setup lang="ts">
import { RouterView } from 'vue-router';

import HeaderBar from './HeaderBar.vue';
import SideMenu from './SideMenu.vue';
import TabBar from './TabBar.vue';
</script>

<style scoped lang="scss">
.app-layout {
  display: grid;
  grid-template-columns: var(--app-sidebar-width) minmax(0, 1fr);
  min-height: 100vh;

  &__aside {
    padding: 22px 18px;
    background:
      linear-gradient(180deg, rgba(11, 41, 62, 0.98) 0%, rgba(10, 69, 89, 0.96) 100%);
    color: #ffffff;
  }

  &__logo {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 8px 6px 18px;
  }

  &__logo-mark {
    display: grid;
    width: 42px;
    height: 42px;
    place-items: center;
    border-radius: 14px;
    background: linear-gradient(135deg, #0d7c66, #46a7df);
    font-weight: 800;
  }

  &__logo-title {
    font-size: 16px;
    font-weight: 700;
  }

  &__logo-subtitle {
    margin-top: 4px;
    color: rgba(255, 255, 255, 0.72);
    font-size: 12px;
  }

  &__main {
    min-width: 0;
  }

  &__content {
    padding: 24px;
  }
}

@media (max-width: 1200px) {
  .app-layout {
    grid-template-columns: 220px minmax(0, 1fr);
  }
}

@media (max-width: 960px) {
  .app-layout {
    grid-template-columns: 1fr;

    &__aside {
      display: none;
    }
  }
}
</style>

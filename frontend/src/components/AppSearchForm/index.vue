<template>
  <el-card class="panel-card" shadow="never">
    <div class="search-form">
      <div class="search-form__fields">
        <slot />
      </div>
      <div class="search-form__actions">
        <slot name="actions" />
      </div>
    </div>
  </el-card>
</template>

<style scoped lang="scss">
.search-form {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;

  &__fields {
    flex: 1;
    min-width: 0;
  }

  &__actions {
    flex-shrink: 0;
    display: flex;
    align-items: center;
    gap: 12px;
  }
}

@media (max-width: 960px) {
  .search-form {
    flex-direction: column;

    &__actions {
      width: 100%;
      justify-content: flex-end;
    }
  }
}
</style>

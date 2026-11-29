<template>
  <div class="layout-sidebar-container" :class="{ 'is-collapse': collapse }">
    <Logo />

    <el-scrollbar>
      <el-menu
        background-color="#001529"
        text-color="hsla(0,0%,100%,.65)"
        active-text-color="#fff"
        :defaultActive="activeMenu"
        :collapse="collapse"
        :unique-opened="true"
        router
      >
        <el-menu-item index="/index">
          <el-icon>
            <component is="HomeFilled"></component>
          </el-icon>
          <template #title>
            <span>首页</span>
          </template>
        </el-menu-item>
        <el-sub-menu index="1">
          <template #title>
            <el-icon>
              <component is="Setting"></component>
            </el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/system/user">
            <el-icon>
              <component is="UserFilled"></component>
            </el-icon>
            <template #title>
              <span>用户管理</span>
            </template>
          </el-menu-item>
          <el-menu-item index="/system/post">
            <el-icon>
              <component is="Postcard"></component>
            </el-icon>
            <template #title>
              <span>岗位管理</span>
            </template>
          </el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="2">
          <template #title>
            <el-icon>
              <component is="OfficeBuilding"></component>
            </el-icon>
            <span>公寓管理</span>
          </template>
          <el-menu-item
            index="/apartmentManagement/apartmentManagement/apartmentManagement"
          >
            <el-icon>
              <component is="OfficeBuilding"></component>
            </el-icon>
            <template #title>
              <span>公寓管理</span>
            </template>
          </el-menu-item>
          <el-menu-item
            index="/apartmentManagement/roomManagement/roomManagement"
          >
            <el-icon>
              <component is="House"></component>
            </el-icon>
            <template #title>
              <span>房间管理</span>
            </template>
          </el-menu-item>
          <el-menu-item
            index="/apartmentManagement/attributeManagement/attributeManagement"
          >
            <el-icon>
              <component is="List"></component>
            </el-icon>
            <template #title>
              <span>属性管理</span>
            </template>
          </el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="3">
          <template #title>
            <el-icon>
              <component is="Management"></component>
            </el-icon>
            <span>租赁管理</span>
          </template>
          <el-menu-item index="/rentManagement/appointment/appointment">
            <el-icon>
              <component is="Clock"></component>
            </el-icon>
            <template #title>
              <span>看房预约管理</span>
            </template>
          </el-menu-item>
          <el-menu-item index="/agreementManagement/agreement/agreement">
            <el-icon>
              <component is="Document"></component>
            </el-icon>
            <template #title>
              <span>租约管理</span>
            </template>
          </el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="4">
          <template #title>
            <el-icon>
              <component is="Tools"></component>
            </el-icon>
            <span>报修管理</span>
          </template>
          <el-menu-item index="/rentManagement/repair/repair">
            <el-icon>
              <component is="Tools"></component>
            </el-icon>
            <template #title>
              <span>用户报修管理</span>
            </template>
          </el-menu-item>
          <el-menu-item index="/repairManagement/category/category">
            <el-icon>
              <component is="List"></component>
            </el-icon>
            <template #title>
              <span>故障类别管理</span>
            </template>
          </el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="5">
          <template #title>
            <el-icon>
              <component is="Document"></component>
            </el-icon>
            <span>账单管理</span>
          </template>
          <el-menu-item index="/billManagement/billList/billList">
            <el-icon>
              <component is="Document"></component>
            </el-icon>
            <template #title>
              <span>账单列表</span>
            </template>
          </el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="6">
          <template #title>
            <el-icon>
              <component is="ChatLineRound"></component>
            </el-icon>
            <span>圈子管理</span>
          </template>
          <el-menu-item index="/communityManagement/postList/postList">
            <el-icon>
              <component is="ChatLineRound"></component>
            </el-icon>
            <template #title>
              <span>帖子列表</span>
            </template>
          </el-menu-item>
          <el-menu-item index="/communityManagement/reportAudit/reportAudit">
            <el-icon>
              <component is="Warning"></component>
            </el-icon>
            <template #title>
              <span>举报审核</span>
            </template>
          </el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="7">
          <template #title>
            <el-icon>
              <component is="DataAnalysis"></component>
            </el-icon>
            <span>向量数据管理</span>
          </template>
          <el-menu-item index="/vectorManagement/roomVector/roomVector">
            <el-icon>
              <component is="House"></component>
            </el-icon>
            <template #title>
              <span>房间向量管理</span>
            </template>
          </el-menu-item>
          <el-menu-item index="/vectorManagement/documentVector/documentVector">
            <el-icon>
              <component is="Document"></component>
            </el-icon>
            <template #title>
              <span>文档向量管理</span>
            </template>
          </el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/userManagement/userManagement">
          <el-icon>
            <component is="User"></component>
          </el-icon>
          <span>用户管理</span>
        </el-menu-item>
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script lang="ts">
import { defineComponent, computed } from 'vue'
import { useSettingsStore } from '@/store/modules/settings'
import { useRoute } from 'vue-router'
import Logo from '../Logo/index.vue'
export default defineComponent({
  components: {
    Logo,
  },
  setup() {
    const settingsStore = useSettingsStore()
    const route = useRoute()
    const collapse = computed(() => settingsStore.collapse)
    const themeConfig = computed(() => settingsStore.themeConfig)
    const activeMenu = computed(() =>
      route.meta.activeMenu ? (route.meta.activeMenu as string) : route.path,
    )
    return {
      collapse,
      activeMenu,
      themeConfig,
    }
  },
})
</script>

<style scoped lang="scss">
@mixin active {
  &:hover {
    color: $base-color-white;
  }

  &.is-active {
    color: $base-color-white;
    background-color: var(--el-color-primary) !important;
  }
}

.layout-sidebar-container {
  position: fixed;
  top: 0;
  bottom: 0;
  left: 0;
  z-index: $base-z-index;
  width: $base-left-menu-width;
  height: 100vh;
  background: $base-menu-background;
  box-shadow: 4px 0 8px rgba(0, 0, 0, 0.1); // Slightly deeper shadow
  transition: width $base-transition-time;

  &.is-collapse {
    width: $base-left-menu-width-min;
    border-right: 0;
  }

  :deep(.el-scrollbar__wrap) {
    overflow-x: hidden;

    .el-menu {
      border: 0;
      padding: 10px 0; // Add padding top/bottom
    }

    .el-menu-item,
    .el-sub-menu__title {
      height: 50px; // Standard height
      line-height: 50px;
      margin: 4px 10px; // Add margin for floating look
      border-radius: 8px; // Rounded corners
      width: auto; // Auto width to respect margins
      
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      vertical-align: middle;
      
      &:hover {
        background-color: rgba(255, 255, 255, 0.05) !important; // Subtle hover
        color: $base-color-white;
      }
    }

    .el-menu-item {
       &.is-active {
        color: $base-color-white;
        background-color: var(--el-color-primary) !important;
        box-shadow: 0 4px 12px rgba(24, 144, 255, 0.3); // Glow effect
        font-weight: 600;
        
        &::before {
          content: '';
          position: absolute;
          left: 0;
          top: 0;
          bottom: 0;
          width: 0; // No side bar, use full fill
        }
      }
    }
  }
}
</style>

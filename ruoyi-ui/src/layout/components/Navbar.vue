<template>
  <div class="navbar" :class="sideTheme">
    <hamburger id="hamburger-container" :is-active="sidebar.opened" class="hamburger-container" @toggleClick="toggleSideBar" />

    <div class="nav-center-wrapper">
      <breadcrumb v-if="!topNav" id="breadcrumb-container" class="breadcrumb-container" />
      <top-nav v-if="topNav" id="topmenu-container" class="topmenu-container" />
    </div>

    <div class="right-menu">
      <template v-if="device!=='mobile'">
        <search id="header-search" class="right-menu-item hover-effect" />
        <screenfull id="screenfull" class="right-menu-item hover-effect" />
        <el-tooltip content="布局大小" effect="dark" placement="bottom">
          <size-select id="size-select" class="right-menu-item hover-effect" />
        </el-tooltip>
      </template>

      <el-dropdown
        class="avatar-container right-menu-item hover-effect"
        trigger="click"
        :popper-class="`custom-dropdown custom-dropdown-${sideTheme}`"
        @visible-change="val => dropdownActive = val"
      >
        <div class="avatar-wrapper" :class="{'is-active': dropdownActive}">
          <img :src="avatar" class="user-avatar">
          <span class="user-nickname">{{ nickName }}</span>
          <i class="el-icon-arrow-down arrow-icon"></i>
        </div>
        <el-dropdown-menu slot="dropdown">
          <router-link to="/user/profile">
            <el-dropdown-item class="dropdown-item">
              <i class="el-icon-user"></i>
              <span>个人中心</span>
            </el-dropdown-item>
          </router-link>
          <el-dropdown-item v-if="setting" @click.native="setLayout" class="dropdown-item">
            <i class="el-icon-setting"></i>
            <span>布局设置</span>
          </el-dropdown-item>
          <el-dropdown-item divided @click.native="logout" class="dropdown-item logout-item">
            <i class="el-icon-switch-button"></i>
            <span>退出登录</span>
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import Breadcrumb from '@/components/Breadcrumb'
import TopNav from '@/components/TopNav'
import Hamburger from '@/components/Hamburger'
import Screenfull from '@/components/Screenfull'
import SizeSelect from '@/components/SizeSelect'
import Search from '@/components/HeaderSearch'

export default {
  components: { Breadcrumb, TopNav, Hamburger, Screenfull, SizeSelect, Search },
  data() {
    return {
      dropdownActive: false
    }
  },
  computed: {
    ...mapGetters(['sidebar', 'avatar', 'device', 'nickName']),
    setting() { return this.$store.state.settings.showSettings },
    topNav() { return this.$store.state.settings.topNav },
    sideTheme() { return this.$store.state.settings.sideTheme }
  },
  methods: {
    toggleSideBar() { this.$store.dispatch('app/toggleSideBar') },
    setLayout() { this.$emit('setLayout') },
    logout() {
      this.$confirm('确定注销并退出系统吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        customClass: `custom-confirm-box confirm-dialog-${this.sideTheme}`
      }).then(() => {
        this.$store.dispatch('LogOut').then(() => {
          location.href = '/index'
        })
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.navbar {
  height: 60px;
  display: flex;
  align-items: center;
  overflow: hidden;
  position: relative;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  z-index: 10;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(10px); /* 磨砂玻璃效果 */

  /* --- 5 大主题背景适配 --- */
  &.theme-light {
    background: rgba(255, 255, 255, 0.9) !important;
    border-bottom: 1px solid #f0f0f0;
  }
  &.theme-morandi {
    background: linear-gradient(135deg, #94A3B8 0%, #64748B 100%) !important;
  }
  &.theme-twilight {
    background: linear-gradient(135deg, #312E81 0%, #1E1B4B 100%) !important;
  }
  &.theme-cyber {
    background: #09090B !important;
    border-bottom: 1px solid rgba(139, 92, 246, 0.3);
  }
  &.theme-dark {
    background: #000000 !important;
    border-bottom: 1px solid #262626;
  }

  /* --- 文字与图标颜色状态控制 --- */

  // 深色系组
  &.theme-cyber, &.theme-dark, &.theme-twilight, &.theme-morandi {
    ::v-deep .hamburger-container .hamburger { fill: #ffffff !important; }
    .user-nickname { color: #ffffff !important; }
    .right-menu-item {
      color: rgba(255, 255, 255, 0.8) !important;
      &:hover { color: #ffffff !important; background: rgba(255, 255, 255, 0.1) !important; }
    }
    .arrow-icon { color: rgba(255, 255, 255, 0.7); }
  }

  // 浅色系组
  &.theme-light {
    .user-nickname { color: #334155 !important; }
    .right-menu-item {
      color: #64748B !important;
      &:hover { background: rgba(0, 0, 0, 0.04) !important; }
    }
  }

  /* --- 组件布局 --- */
  .hamburger-container {
    line-height: 60px;
    height: 100%;
    float: left;
    cursor: pointer;
    transition: background .3s;
    -webkit-tap-highlight-color:transparent;
    padding: 0 20px;
  }

  .nav-center-wrapper {
    flex: 1;
    height: 100%;
    display: flex;
    align-items: center;
    padding-left: 10px;
  }

  .right-menu {
    display: flex;
    align-items: center;
    height: 100%;
    padding-right: 15px;

    .right-menu-item {
      display: flex;
      align-items: center;
      padding: 0 10px;
      height: 40px;
      margin: 0 2px;
      font-size: 18px;
      border-radius: 8px;
      transition: all 0.2s;

      &.hover-effect {
        cursor: pointer;
      }
    }

    .avatar-container {
      margin-left: 10px;

      .avatar-wrapper {
        display: flex;
        align-items: center;
        gap: 8px;
        cursor: pointer;
        padding: 4px 8px;
        border-radius: 8px;
        transition: all 0.3s;

        &.is-active {
          background: rgba(var(--current-theme-rgb), 0.1);
          .arrow-icon { transform: rotate(180deg); }
        }

        .user-avatar {
          width: 32px;
          height: 32px;
          border-radius: 10px;
          box-shadow: 0 2px 8px rgba(0,0,0,0.1);
        }

        .user-nickname {
          font-size: 14px;
          font-weight: 500;
        }

        .arrow-icon {
          font-size: 12px;
          transition: transform 0.3s;
        }
      }
    }
  }
}

/* 移动端适配 */
@media (max-width: 768px) {
  .user-nickname, .breadcrumb-container { display: none !important; }
}
</style>

<style lang="scss">
/* --- 全局注入：下拉菜单与弹窗适配 --- */

.custom-dropdown {
  border: none !important;
  border-radius: 12px !important;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.15) !important;
  padding: 6px !important;
  animation: dropdownIn 0.3s ease;

  .el-dropdown-menu__item {
    border-radius: 6px;
    padding: 10px 18px !important;
    display: flex;
    align-items: center;
    gap: 10px;
    font-weight: 500;

    i { font-size: 16px; margin: 0; }
    &:hover { transform: translateX(4px); }
  }

  .logout-item {
    color: #f56c6c !important;
    &:hover { background: #fef2f2 !important; }
  }
}

/* 深色主题下拉框适配 */
[class*="custom-dropdown-theme-dark"],
[class*="custom-dropdown-theme-cyber"],
[class*="custom-dropdown-theme-twilight"] {
  background: #1f1f1f !important;
  border: 1px solid #333 !important;

  .el-dropdown-menu__item {
    color: #eee !important;
    &:hover { background: rgba(255,255,255,0.1) !important; color: #fff !important; }
  }
  .el-dropdown-menu__item--divided {
    border-top: 1px solid #333 !important;
    &::before { background: #1f1f1f !important; }
  }
}

/* --- 确认弹窗主题适配 --- */
.custom-confirm-box {
  border-radius: 12px !important;
  border: none !important;

  &[class*="confirm-dialog-theme-dark"],
  &[class*="confirm-dialog-theme-cyber"] {
    background: #18181b !important;
    .el-message-box__title, .el-message-box__content { color: #fff !important; }
    .el-button--default { background: #27272a !important; border: none; color: #ccc; }
  }
}

@keyframes dropdownIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>

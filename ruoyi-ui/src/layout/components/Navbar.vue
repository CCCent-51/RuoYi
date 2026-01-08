<template>
  <div class="navbar" :class="sideTheme">
    <hamburger id="hamburger-container" :is-active="sidebar.opened" class="hamburger-container" @toggleClick="toggleSideBar" />

    <div class="nav-center-wrapper">
      <breadcrumb v-if="!topNav" id="breadcrumb-container" class="breadcrumb-container" />
      <top-nav v-if="topNav" id="topmenu-container" class="topmenu-container" />
    </div>

    <div class="right-menu">
      <template v-if="device!=='mobile'">
        <search id="header-search" class="right-menu-item" />
        <screenfull id="screenfull" class="right-menu-item hover-effect" />
        <el-tooltip content="布局大小" effect="dark" placement="bottom">
          <size-select id="size-select" class="right-menu-item hover-effect" />
        </el-tooltip>
      </template>

      <el-dropdown class="avatar-container right-menu-item hover-effect" trigger="hover">
        <div class="avatar-wrapper">
          <img :src="avatar" class="user-avatar">
          <span class="user-nickname">{{ nickName }}</span>
        </div>
        <el-dropdown-menu slot="dropdown">
          <router-link to="/user/profile">
            <el-dropdown-item>个人中心</el-dropdown-item>
          </router-link>
          <el-dropdown-item v-if="setting" @click.native="setLayout">
            <span>布局设置</span>
          </el-dropdown-item>
          <el-dropdown-item divided @click.native="logout">
            <span>退出登录</span>
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </div>
  </div>
</template>

<script>
// ... 原有 import 逻辑保持不变 ...
import { mapGetters } from 'vuex'
import Breadcrumb from '@/components/Breadcrumb'
import TopNav from '@/components/TopNav'
import Hamburger from '@/components/Hamburger'
import Screenfull from '@/components/Screenfull'
import SizeSelect from '@/components/SizeSelect'
import Search from '@/components/HeaderSearch'

export default {
  components: { Breadcrumb, TopNav, Hamburger, Screenfull, SizeSelect, Search },
  computed: {
    ...mapGetters(['sidebar', 'avatar', 'device', 'nickName']),
    setting() { return this.$store.state.settings.showSettings },
    topNav() { return this.$store.state.settings.topNav },
    sideTheme() { return this.$store.state.settings.sideTheme } // 获取当前主题类名
  },
  methods: {
    toggleSideBar() { this.$store.dispatch('app/toggleSideBar') },
    setLayout() { this.$emit('setLayout') },
    logout() {
      this.$confirm('确定注销并退出系统吗？', '提示', { type: 'warning' }).then(() => {
        this.$store.dispatch('LogOut').then(() => { location.href = '/index' })
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.navbar {
  height: 50px;
  display: flex; /* 改用 flex 布局，自动处理左右对齐 */
  align-items: center;
  overflow: hidden;
  position: relative;
  box-shadow: 0 1px 4px rgba(0,21,41,.08);
  z-index: 10;
  transition: background 0.3s;

  /* 1. 根据当前主题统一 Navbar 的背景色 */
  &.theme-tech { background-color: #0F172A !important; }
  &.theme-business { background-color: #1D4ED8 !important; }
  &.theme-organic { background-color: #065F46 !important; }
  &.theme-cyber { background-color: #09090B !important; }
  &.theme-morandi { background-color: #94A3B8 !important; }
  &.theme-warm { background-color: #FACC15 !important; }
  &.theme-light { background-color: #ffffff !important; }
  &.theme-dark { background-color: #000000 !important; }

  &.theme-tech, &.theme-business, &.theme-organic,
  &.theme-cyber, &.theme-monochrome, &.theme-dark {

    .hamburger-container .hamburger {
      fill: #ffffff !important; // 修复三道杠图标颜色
    }

    .breadcrumb-container .no-redirect {
      color: rgba(255, 255, 255, 0.85) !important; // 修复面包屑文字
    }

    .right-menu {
      .right-menu-item {
        color: #ffffff !important; // 修复右侧图标颜色
        i { color: #ffffff !important; }
      }
      .user-nickname {
        color: #ffffff !important; // 修复用户昵称
      }
    }
  }

  // 针对暖阳色 (theme-warm)，保持黑色字体以确保对比度
  &.theme-warm {
    .right-menu-item, .user-nickname {
      color: #1e293b !important;
    }
  }

  .theme-monochrome {
    background-color: #374151 !important; // 强制深灰
    .user-nickname, .el-breadcrumb__inner { color: #fff !important; }
  }

  .hamburger-container {
    padding: 0 15px;
    height: 100%;
    display: flex;
    align-items: center;
    cursor: pointer;
    transition: background .3s;
    &:hover { background: rgba(255, 255, 255, 0.1); }
  }

  .nav-center-wrapper {
    flex: 1; /* 占据中间剩余所有空间 */
    height: 100%;
    display: flex;
    align-items: center;
    overflow: hidden;
  }

  /* 移除 TopNav 的绝对定位，让其在 flex 中自然排列 */
  .topmenu-container {
    height: 100%;
    flex: 1;
  }

  .right-menu {
    display: flex;
    align-items: center;
    height: 100%;
    padding-right: 15px;

    .right-menu-item {
      display: flex;
      align-items: center;
      padding: 0 8px;
      color: inherit;
      height: 100%;
      font-size: 18px;
      transition: background 0.3s;

      &.hover-effect {
        cursor: pointer;
        &:hover { background: rgba(255, 255, 255, 0.1); }
      }
    }

    .avatar-container {
      .avatar-wrapper {
        display: flex;
        align-items: center;
        gap: 8px; /* 头像和名字的间距 */

        .user-avatar {
          width: 32px;
          height: 32px;
          border-radius: 50%;
          border: 1px solid rgba(255, 255, 255, 0.2);
        }

        .user-nickname {
          font-size: 14px;
          font-weight: 500;
          white-space: nowrap;
        }
      }
    }
  }
}
</style>

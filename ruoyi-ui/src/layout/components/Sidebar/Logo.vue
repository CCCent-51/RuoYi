<template>
  <div class="sidebar-logo-container" :class="[sideTheme, {'collapse': collapse}]">
    <transition name="sidebarLogoFade">
      <router-link v-if="collapse" key="collapse" class="sidebar-logo-link" to="/">
        <img v-if="logo" :src="logo" class="sidebar-logo" />
        <h1 v-else class="sidebar-title">{{ title }} </h1>
      </router-link>
      <router-link v-else key="expand" class="sidebar-logo-link" to="/">
        <img v-if="logo" :src="logo" class="sidebar-logo" />
        <h1 class="sidebar-title">{{ title }} </h1>
      </router-link>
    </transition>
  </div>
</template>

<script>
import logoImg from '@/assets/logo/logo.png'

export default {
  name: 'SidebarLogo',
  props: {
    collapse: {
      type: Boolean,
      required: true
    }
  },
  computed: {
    sideTheme() {
      return this.$store.state.settings.sideTheme
    }
  },
  data() {
    return {
      title: process.env.VUE_APP_TITLE,
      logo: logoImg
    }
  }
}
</script>

<style lang="scss" scoped>
.sidebarLogoFade-enter-active {
  transition: opacity 1.5s;
}

.sidebarLogoFade-enter,
.sidebarLogoFade-leave-to {
  opacity: 0;
}

.sidebar-logo-container {
  position: relative;
  width: 100%;
  height: 50px;
  line-height: 50px;
  text-align: center;
  overflow: hidden;
  transition: background-color 0.3s; // 增加平滑切换效果

  /* 核心：根据主题类名分发颜色 */

  // 1. 极简白
  &.theme-light {
    background-color: #ffffff !important;
    .sidebar-title { color: #333 !important; }
  }

  // 2. 深邃蓝
  &.theme-dark {
    background-color: #304156 !important;
    .sidebar-title { color: #ffffff !important; }
  }

  // 3. 酷炫黑
  &.theme-black {
    background-color: #001529 !important;
    .sidebar-title { color: #ffffff !important; }
  }

  // 4. 午夜紫
  &.theme-purple {
    background-color: #1a0b2e !important;
    .sidebar-title { color: #ffffff !important; }
  }

  &.theme-sea {
    background-color: #f0f5ff !important;
    .sidebar-title { color: #003a8c !important; }
  }

  &.theme-green {
    background-color: #1b3d32 !important;
    .sidebar-title { color: #ffffff !important; }
  }

  &.theme-orange {
    background-color: #4d2600 !important;
    .sidebar-title { color: #ffffff !important; }
  }

  & .sidebar-logo-link {
    height: 100%;
    width: 100%;

    & .sidebar-logo {
      width: 32px;
      height: 32px;
      vertical-align: middle;
      margin-right: 12px;
      transition: all 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275);
      &:hover {
        transform: rotate(5deg) scale(1.1); // 旋转并放大
        filter: drop-shadow(0 0 8px rgba(var(--theme-rgb), 0.5));
      }
    }

    & .sidebar-title {
      display: inline-block;
      margin: 0;
      font-weight: 600;
      line-height: 50px;
      font-size: 14px;
      font-family: Avenir, Helvetica Neue, Arial, Helvetica, sans-serif;
      vertical-align: middle;
      transition: color 0.3s;
    }
  }

  &.collapse {
    .sidebar-logo {
      margin-right: 0px;
    }
  }
}
</style>

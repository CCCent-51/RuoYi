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
  /* 关键：默认透明，继承父级 Sidebar 的背景色，避免色差 */
  background-color: transparent !important;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);

  /* --- 适配 5 种核心主题 --- */

  // 1. 极简纯白 (theme-light)
  &.theme-light {
    border-bottom: 1px solid rgba(0, 0, 0, 0.05);
    .sidebar-title { color: #333333 !important; }
  }

  // 2. 莫兰迪文艺 (theme-morandi)
  &.theme-morandi {
    .sidebar-title { color: #ffffff !important; }
  }

  // 3. 暮色紫调 (theme-twilight)
  &.theme-twilight {
    .sidebar-title { color: #ffffff !important; }
  }

  // 4. 赛博深色 (theme-cyber)
  &.theme-cyber {
    border-bottom: 1px solid rgba(139, 92, 246, 0.2);
    .sidebar-title {
      color: #bc13fe !important; // 使用霓虹紫
      text-shadow: 0 0 5px rgba(188, 19, 254, 0.3);
    }
  }

  // 5. 深邃之黑 (theme-dark)
  &.theme-dark {
    .sidebar-title { color: #ffffff !important; }
  }

  & .sidebar-logo-link {
    height: 100%;
    width: 100%;
    display: flex;
    align-items: center;
    justify-content: center;

    & .sidebar-logo {
      width: 32px;
      height: 32px;
      vertical-align: middle;
      transition: all 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275);
    }

    & .sidebar-title {
      display: inline-block;
      margin: 0;
      margin-left: 12px;
      font-weight: 600;
      line-height: 50px;
      font-size: 14px;
      font-family: Avenir, Helvetica Neue, Arial, Helvetica, sans-serif;
      vertical-align: middle;
      white-space: nowrap;
      transition: color 0.3s;
    }
  }

  &.collapse {
    .sidebar-logo {
      margin: 0;
    }
    .sidebar-title {
      display: none;
    }
  }
}

/* 悬停微互动 */
.sidebar-logo-container:hover .sidebar-logo {
  transform: scale(1.1) rotate(5deg);
  filter: drop-shadow(0 0 8px rgba(var(--current-theme-rgb, "255,255,255"), 0.5));
}
</style>

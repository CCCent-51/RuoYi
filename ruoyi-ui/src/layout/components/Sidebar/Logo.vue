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
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);

  /* --- 适配九种全新主题配色 --- */

  // 1. 简约极客
  &.theme-tech {
    background-color: #0F172A !important;
  }

  // 2. 商务精英
  &.theme-business {
    background-color: #1D4ED8 !important;
  }

  // 3. 森林秘境
  &.theme-organic {
    background-color: #065F46 !important;
  }

  // 4. 赛博深色
  &.theme-cyber {
    background-color: #09090B !important;
    border-bottom: 1px solid rgba(139, 92, 246, 0.2); // 淡淡的紫色底边
  }

  // 5. 莫兰迪文艺
  &.theme-morandi {
    background-color: #94A3B8 !important;
  }

  // 6. 暖阳活力
  &.theme-warm {
    background-color: #FACC15 !important;
  }

  // 7. 极致极简
  &.theme-monochrome {
    background-color: #374151 !important;
  }

  // 8. 纯净之白
  &.theme-light {
    background-color: #ffffff !important;
    border-bottom: 1px solid #f0f0f0;
  }

  // 9. 深邃之黑
  &.theme-dark {
    background-color: #000000 !important;
  }
  &.theme-tech, &.theme-business, &.theme-organic,
  &.theme-cyber, &.theme-monochrome, &.theme-dark, &.theme-red, &.theme-purple {
    .sidebar-title {
      color: #FFFFFF !important;
    }
  }

  // 针对亮色主题，保持深色文字
  &.theme-light, &.theme-warm {
    .sidebar-title {
      color: #333333 !important;
    }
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
    }
  }

  &.collapse {
    .sidebar-logo {
      margin-right: 0px;
      margin-left: 0px;
    }
    .sidebar-title {
      display: none;
    }
  }
}

// 增加 Logo 在悬停时的微互动，更有极客感
.sidebar-logo-container:hover .sidebar-logo {
  transform: scale(1.1) rotate(5deg);
  filter: drop-shadow(0 0 5px rgba(255, 255, 255, 0.3));
}
</style>

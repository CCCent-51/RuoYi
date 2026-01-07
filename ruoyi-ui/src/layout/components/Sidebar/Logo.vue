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
  /* --- 七彩光谱主题 (赤橙黄绿蓝靛紫) --- */

  // 1. 赤 (theme-red) - 保持深红，质感高级
  &.theme-red {
    background-color: #a21010 !important;
    .sidebar-title { color: #ffffff !important; }
  }

  // 2. 橙 (theme-orange) - 调亮，不再是深褐色
  &.theme-orange {
    background-color: #d46b08 !important; // 橙色
    .sidebar-title { color: #ffffff !important; }
  }

  // 3. 黄 (theme-yellow) - 采用明黄色，注意：这里文字用深色才清晰
  &.theme-yellow {
    background-color: #ad8b00 !important; // 明黄
    .sidebar-title { color: #333333 !important; } // 黄色背景配深色字
  }

  // 4. 绿 (theme-green) - 翠绿色，比之前的森野绿更明亮
  &.theme-green {
    background-color: #1b3d32 !important; // 翠绿
    .sidebar-title { color: #ffffff !important; }
  }

  // 5. 蓝 (theme-sea) - 标准海港蓝
  &.theme-sea {
    background-color: #1890ff !important; // 蓝
    .sidebar-title { color: #ffffff !important; }
  }

  // 6. 靛 (theme-indigo) - [新增] 介于蓝紫之间的高级色
  &.theme-indigo {
    background-color: #2f54eb !important; // 靛青
    .sidebar-title { color: #ffffff !important; }
  }

  // 7. 紫 (theme-purple) - 标准紫罗兰
  &.theme-purple {
    background-color: #512da8 !important; // 紫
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

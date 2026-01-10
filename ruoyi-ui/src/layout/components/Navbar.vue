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
      >
        <div class="avatar-wrapper">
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
        type: 'warning',
        customClass: `confirm-dialog-${this.sideTheme}`,
        confirmButtonText: '确定',
        cancelButtonText: '取消'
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
  height: 60px; /* 增加高度 */
  display: flex;
  align-items: center;
  overflow: hidden;
  position: relative;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1); /* 增强阴影效果 */
  z-index: 10;
  transition: all 0.3s ease; /* 添加过渡动画 */

  /* 主题背景色 */
  &.theme-tech {
    background: linear-gradient(135deg, #0F172A 0%, #1E293B 100%) !important;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  }
  &.theme-business {
    background: linear-gradient(135deg, #1D4ED8 0%, #3B82F6 100%) !important;
  }
  &.theme-cyber {
    background: linear-gradient(135deg, #09090B 0%, #18181B 100%) !important;
    border-bottom: 1px solid #3F3F46;
  }
  &.theme-morandi {
    background: linear-gradient(135deg, #94A3B8 0%, #CBD5E1 100%) !important;
  }
  &.theme-light {
    background: linear-gradient(135deg, #ffffff 0%, #F8FAFC 100%) !important;
    border-bottom: 1px solid #E2E8F0;
  }
  &.theme-dark {
    background: linear-gradient(135deg, #000000 0%, #1A202C 100%) !important;
  }

  /* 深色主题下的文字和图标颜色 */
  &.theme-tech, &.theme-business,
  &.theme-cyber, &.theme-dark {
    .hamburger-container .hamburger {
      fill: #ffffff !important;
    }

    .breadcrumb-container .no-redirect {
      color: rgba(255, 255, 255, 0.9) !important;
    }

    .right-menu {
      .right-menu-item {
        color: #ffffff !important;
        i {
          color: #ffffff !important;
          transition: color 0.3s ease;
        }

        &.hover-effect:hover {
          background: rgba(255, 255, 255, 0.15) !important;
          border-radius: 8px;
        }
      }

      .user-nickname {
        color: #ffffff !important;
      }
    }
  }

  /* 浅色主题样式 */
  &.theme-light, &.theme-morandi {
    .right-menu {
      .right-menu-item {
        color: #64748B !important;
        i { color: #64748B !important; }

        &.hover-effect:hover {
          background: rgba(15, 23, 42, 0.08) !important;
          border-radius: 8px;
        }
      }

      .user-nickname {
        color: #1E293B !important;
      }
    }
  }

  .hamburger-container {
    padding: 0 20px; /* 增加内边距 */
    height: 100%;
    display: flex;
    align-items: center;
    cursor: pointer;
    transition: all 0.3s ease;

    &:hover {
      background: rgba(255, 255, 255, 0.15) !important;
      transform: scale(1.05); /* 添加悬停放大效果 */
    }
  }

  .nav-center-wrapper {
    flex: 1;
    height: 100%;
    display: flex;
    align-items: center;
    overflow: hidden;
  }

  .topmenu-container {
    height: 100%;
    flex: 1;
  }

  .right-menu {
    display: flex;
    align-items: center;
    height: 100%;
    padding-right: 20px; /* 增加内边距 */
    gap: 8px; /* 添加间距 */

    .right-menu-item {
      display: flex;
      align-items: center;
      padding: 0 12px; /* 调整内边距 */
      color: inherit;
      height: 36px; /* 固定高度 */
      font-size: 18px;
      transition: all 0.3s ease; /* 添加过渡动画 */
      border-radius: 8px; /* 圆角效果 */
      position: relative;

      &.hover-effect {
        cursor: pointer;

        &:hover {
          transform: translateY(-1px); /* 悬停上浮效果 */
          box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
        }
      }

      /* 添加徽标效果 */
      &::after {
        content: '';
        position: absolute;
        top: 8px;
        right: 8px;
        width: 6px;
        height: 6px;
        background: #EF4444;
        border-radius: 50%;
        opacity: 0;
        transition: opacity 0.3s ease;
      }

      &.has-notification::after {
        opacity: 1;
      }
    }

    .avatar-container {
      margin-left: 8px;

      .avatar-wrapper {
        display: flex;
        align-items: center;
        gap: 12px; /* 增加间距 */
        padding: 4px 8px;
        border-radius: 12px;
        transition: all 0.3s ease;
        position: relative;

        &:hover {
          background: rgba(255, 255, 255, 0.1);
          transform: translateY(-1px);
        }

        .user-avatar {
          width: 36px; /* 稍微增大头像 */
          height: 36px;
          border-radius: 50%;
          border: 2px solid rgba(255, 255, 255, 0.3);
          transition: all 0.3s ease;
          object-fit: cover;

          &:hover {
            border-color: rgba(255, 255, 255, 0.6);
            transform: scale(1.05);
          }
        }

        .user-nickname {
          font-size: 14px;
          font-weight: 600; /* 加重字体 */
          white-space: nowrap;
          max-width: 120px;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .arrow-icon {
          font-size: 12px;
          transition: transform 0.3s ease;
          opacity: 0.7;
        }
      }

      /* 下拉菜单展开时箭头旋转 */
      &.is-active .arrow-icon {
        transform: rotate(180deg);
      }
    }
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .navbar {
    height: 56px;

    .right-menu {
      padding-right: 12px;

      .right-menu-item {
        padding: 0 8px;
        height: 32px;

        &:not(.avatar-container) {
          display: none; /* 移动端隐藏非必要图标 */
        }
      }

      .avatar-container .avatar-wrapper {
        .user-nickname {
          display: none; /* 移动端隐藏用户名 */
        }
      }
    }

    .hamburger-container {
      padding: 0 12px;
    }
  }
}
</style>

<style lang="scss">
/* 全局下拉菜单样式 - 不使用scoped以影响下拉菜单 */
.custom-dropdown {
  border: none !important;
  border-radius: 12px !important;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2) !important;
  overflow: hidden;
  margin-top: 8px !important;

  .el-dropdown-menu {
    padding: 8px !important;
    border: none !important;
    background: transparent !important;
  }

  .el-dropdown-menu__item {
    display: flex !important;
    align-items: center !important;
    gap: 12px !important;
    padding: 12px 16px !important;
    border-radius: 8px !important;
    margin: 2px 0 !important;
    transition: all 0.3s ease !important;
    font-size: 14px !important;
    font-weight: 500 !important;
    border: none !important;

    i {
      font-size: 16px !important;
      width: 16px !important;
      text-align: center !important;
    }

    &:not(.is-disabled):focus,
    &:not(.is-disabled):hover {
      background: rgba(59, 130, 246, 0.1) !important;
      color: #3B82F6 !important;
      transform: translateX(4px) !important;
    }
  }

  .el-dropdown-menu__item--divided {
    border-top: 1px solid rgba(0, 0, 0, 0.06) !important;
    margin-top: 8px !important;
    padding-top: 16px !important;
  }

  /* 退出登录项特殊样式 */
  .logout-item {
    color: #EF4444 !important;

    &:not(.is-disabled):focus,
    &:not(.is-disabled):hover {
      background: rgba(239, 68, 68, 0.1) !important;
      color: #EF4444 !important;
    }
  }
}

/* 深色主题下拉菜单 */
.custom-dropdown-theme-tech,
.custom-dropdown-theme-business,
.custom-dropdown-theme-cyber,
.custom-dropdown-theme-dark {
  background: #1F2937 !important;

  .el-dropdown-menu__item {
    color: #FFFFFF !important;

    &:not(.is-disabled):focus,
    &:not(.is-disabled):hover {
      background: rgba(59, 130, 246, 0.2) !important;
    }
  }

  .el-dropdown-menu__item--divided {
    border-top-color: rgba(255, 255, 255, 0.1) !important;
  }

  .logout-item {
    color: #EF4444 !important;

    &:not(.is-disabled):focus,
    &:not(.is-disabled):hover {
      background: rgba(239, 68, 68, 0.2) !important;
    }
  }
}

/* 浅色主题下拉菜单 */
.custom-dropdown-theme-light,
.custom-dropdown-theme-morandi {
  background: #FFFFFF !important;
  border: 1px solid #E2E8F0 !important;

  .el-dropdown-menu__item {
    color: #64748B !important;

    &:not(.is-disabled):focus,
    &:not(.is-disabled):hover {
      background: #F1F5F9 !important;
      color: #1E293B !important;
    }
  }
}

/* 特殊主题定制 */
.custom-dropdown-theme-morandi {
  background: #F8FAFC !important;
  border: 1px solid #E2E8F0 !important;
}

.custom-dropdown-theme-business {
  background: #1E40AF !important;
}

.custom-dropdown-theme-cyber {
  background: #18181B !important;
  border: 1px solid #3F3F46 !important;
}

/* 确认对话框主题适配 */
.confirm-dialog-theme-tech,
.confirm-dialog-theme-business,
.confirm-dialog-theme-cyber,
.confirm-dialog-theme-dark {
  .el-message-box {
    background: #1F2937 !important;
    color: #FFFFFF !important;
    border: 1px solid #374151 !important;
  }

  .el-message-box__title {
    color: #FFFFFF !important;
  }

  .el-message-box__content {
    color: #D1D5DB !important;
  }
}

/* 动画效果 */
@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(-10px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.custom-dropdown {
  animation: slideIn 0.2s ease-out !important;
}

/* 图标悬停动效 */
.right-menu-item {
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: 50%;
    left: 50%;
    width: 0;
    height: 0;
    background: rgba(255, 255, 255, 0.1);
    border-radius: 50%;
    transition: all 0.3s ease;
    transform: translate(-50%, -50%);
  }

  &:hover::before {
    width: 100%;
    height: 100%;
  }
}

.navbar.theme-light .right-menu-item::before,
.navbar.theme-morandi .right-menu-item::before {
  background: rgba(15, 23, 42, 0.05) !important;
}
</style>

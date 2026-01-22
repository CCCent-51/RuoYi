<template>
  <div v-if="!item.hidden">
    <template v-if="hasOneShowingChild(item.children,item) && (!onlyOneChild.children||onlyOneChild.noShowingChildren)&&!item.alwaysShow">
      <app-link v-if="onlyOneChild.meta" :to="resolvePath(onlyOneChild.path, onlyOneChild.query)">
        <el-menu-item :index="resolvePath(onlyOneChild.path)" :class="{'submenu-title-noDropdown':!isNest}">
          <div class="menu-item-content">
            <item :icon="onlyOneChild.meta.icon||(item.meta&&item.meta.icon)" :title="onlyOneChild.meta.title" />
          </div>
        </el-menu-item>
      </app-link>
    </template>

    <el-submenu v-else ref="subMenu" :index="resolvePath(item.path)" popper-append-to-body>
      <template slot="title">
        <div class="menu-item-content">
          <item v-if="item.meta" :icon="item.meta && item.meta.icon" :title="item.meta.title" />
        </div>
      </template>
      <sidebar-item
        v-for="(child, index) in item.children"
        :key="child.path + index"
        :is-nest="true"
        :item="child"
        :base-path="resolvePath(child.path)"
        class="nest-menu"
      />
    </el-submenu>
  </div>
</template>

<script>
import path from 'path'
import { isExternal } from '@/utils/validate'
import Item from './Item'
import AppLink from './Link'
import FixiOSBug from './FixiOSBug'

export default {
  name: 'SidebarItem',
  components: { Item, AppLink },
  mixins: [FixiOSBug],
  props: {
    item: { type: Object, required: true },
    isNest: { type: Boolean, default: false },
    basePath: { type: String, default: '' }
  },
  data() {
    this.onlyOneChild = null
    return {}
  },
  methods: {
    hasOneShowingChild(children = [], parent) {
      if (!children) children = [];
      const showingChildren = children.filter(item => {
        if (item.hidden) return false;
        this.onlyOneChild = item;
        return true;
      })
      if (this.item.alwaysShow) return false;
      if (showingChildren.length === 1) return true;
      if (showingChildren.length === 0) {
        this.onlyOneChild = { ... parent, path: '', noShowingChildren: true };
        return true;
      }
      return false;
    },
    resolvePath(routePath, routeQuery) {
      if (isExternal(routePath)) return routePath;
      if (isExternal(this.basePath)) return this.basePath;
      if (routeQuery) {
        let query = JSON.parse(routeQuery);
        return { path: path.resolve(this.basePath, routePath), query: query };
      }
      return path.resolve(this.basePath, routePath);
    }
  }
}
</script>

<style lang="scss" scoped>
.menu-item-content {
  display: flex;
  align-items: center;
}

::v-deep {
  /* 针对菜单项的 Hover 反馈 */
  .el-menu-item, .el-submenu__title {
    // 基础过渡效果
    transition: all 0.3s cubic-bezier(0.645, 0.045, 0.355, 1);

    &:hover {
      /* 1. 图标发光效果：利用我们之前定义的 --theme-rgb 变量 */
      .svg-icon, i {
        color: var(--settings-theme, #1890ff) !important;
        // 核心：基于主题色的外发光
        filter: drop-shadow(0 0 5px rgba(var(--theme-rgb), 0.8));
        /* 2. 调用弹跳动画 */
        animation: icon-bounce 0.5s ease;
      }

      /* 3. 文字也轻微右移，增加推入感 */
      span {
        display: inline-block;
        transform: translateX(4px);
        transition: transform 0.3s ease;
        color: var(--settings-theme, #1890ff) !important;
      }
    }
  }

  /* 激活状态的图标增强：保持常亮发光 */
  .el-menu-item.is-active {
    .svg-icon, i {
      filter: drop-shadow(0 0 3px rgba(255, 255, 255, 0.6));
    }
  }

  /* 折叠状态 */
  .el-menu--collapse {
    .el-menu-item,
    .el-submenu__title {
      display: flex !important;
      justify-content: center !important;
      align-items: center !important;
      padding: 0 !important;
      height: 48px !important;
      line-height: 48px !important;
    }

    .menu-item-content {
      display: flex !important;
      justify-content: center !important;
      align-items: center !important;
    }

    .menu-item-content span {
      display: none !important;
    }

    .menu-item-content .svg-icon,
    .menu-item-content i {
      margin: 0 !important;
      font-size: 18px;
    }
  }
}

@keyframes icon-bounce {
  0%, 100% {
    transform: translateY(0) scale(1);
  }
  30% {
    transform: translateY(-4px) scale(1.1); // 向上弹并轻微放大
  }
  50% {
    transform: translateY(0) scale(0.9); // 回落时轻微压缩，增加弹性感
  }
  80% {
    transform: translateY(-1px) scale(1.02);
  }
}

/* 针对子菜单缩进 */
.nest-menu ::v-deep .el-menu-item {
  padding-left: 50px !important;
}
</style>

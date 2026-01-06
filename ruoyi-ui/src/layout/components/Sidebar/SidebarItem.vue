<template>
  <div v-if="!item.hidden">
    <template v-if="hasOneShowingChild(item.children,item) && (!onlyOneChild.children||onlyOneChild.noShowingChildren)&&!item.alwaysShow">
      <app-link v-if="onlyOneChild.meta" :to="resolvePath(onlyOneChild.path, onlyOneChild.query)">
        <el-menu-item :index="resolvePath(onlyOneChild.path)" :class="{'submenu-title-noDropdown':!isNest}">
          <item :icon="onlyOneChild.meta.icon||(item.meta&&item.meta.icon)" :title="onlyOneChild.meta.title" />
        </el-menu-item>
      </app-link>
    </template>

    <el-submenu v-else ref="subMenu" :index="resolvePath(item.path)" popper-append-to-body>
      <template slot="title">
        <item v-if="item.meta" :icon="item.meta && item.meta.icon" :title="item.meta.title" />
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
// ... (JS 部分逻辑保持不变，确保 hasOneShowingChild 逻辑正确)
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
::v-deep {
  /* 统一菜单项和子菜单标题的基础样式 */
  .el-menu-item, .el-submenu__title {
    height: 48px !important;
    line-height: 48px !important;
    margin: 4px 8px !important;
    border-radius: 8px !important;
    font-size: 14px !important;
    // 关键：不要在这里写具体的颜色，让它继承外层的配置
    color: inherit !important;

    i, span {
      color: inherit !important;
    }

    &:hover {
      background-color: rgba(144, 147, 153, 0.1) !important;
    }
  }

  /* 激活状态：这个需要固定颜色 */
  .el-menu-item.is-active {
    background-color: var(--prev-color-primary, #1890ff) !important;
    color: #ffffff !important; // 激活时强制白色
    font-weight: bold;

    i, span {
      color: #ffffff !important;
    }
  }

  /* 解决子菜单箭头的颜色 */
  .el-submenu__icon-arrow {
    color: inherit !important;
  }
}

/* 针对子菜单缩进 */
.nest-menu ::v-deep .el-menu-item {
  padding-left: 50px !important;
}
</style>

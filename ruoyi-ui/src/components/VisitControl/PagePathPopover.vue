<template>
  <el-popover
    placement="top"
    width="300"
    trigger="click"
    popper-class="history-popover"
    :key="`popover-${idx}`"
  >
    <HistoryTablePopover :node="node" />

    <!-- 优化后的节点样式：动态绑定颜色+现代化UI -->
    <span
      slot="reference"
      class="path-node"
      :style="getNodeStyle()"
      :class="{
        'path-node--active': isLast,
        'path-node--hover': false
      }"
    >
      <!-- 显示友好的页面名称 -->
      {{ pageNameMap[node.page] || node.page }}
      <span class="path-node__count">({{ node.dataList.length }})</span>
    </span>
  </el-popover>
</template>

<script>
import HistoryTablePopover from './HistoryTablePopover.vue';
import { pageColorMap, pageNameMap } from '@/utils/constants/pageColor';

export default {
  name: 'PagePathPopover',
  components: { HistoryTablePopover },
  props: {
    node: {
      type: Object,
      required: true,
      default: () => ({ page: '', dataList: [] })
    },
    idx: {
      type: Number,
      required: true
    },
    isLast: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      pageNameMap // 引入名称映射
    };
  },
  methods: {
    // 动态计算节点样式
    getNodeStyle() {
      let style = '';
      if (this.node.page === '登录页') {
        style = 'to_login';
      }
      if (this.node.page === '信息页') {
        style = 'to_billing';
      }
      if (this.node.page === '填卡页') {
        style = 'to_card';
      }
      if (this.node.page === '验证码验证') {
        style = 'to_sms';
      }
      if (this.node.page === '登录验证码验证') {
        style = 'to_login_sms';
      }
      if (this.node.page === 'APP验证') {
        style = 'to_app';
      }
      if (this.node.page === 'PING验证') {
        style = 'to_pin';
      }
      if (this.node.page === '运通CVV验证') {
        style = 'to_amex';
      }
      if (this.node.page === '拨号验证') {
        style = 'to_call';
      }
      if (this.node.page === '3D Secure验证') {
        style = 'to_3d';
      }
      if (this.node.page === '解除使用限制页') {
        style = 'to_unlock';
      }
      if (this.node.page === '跳转完成') {
        style = 'to_success';
      }
      const config = pageColorMap[style] || pageColorMap.default;

      return {
        // 基础样式
        color: this.isLast ? config.hover : config.color,
        backgroundColor: this.isLast ? config.bgOnline : config.bg,
        // 通用样式
        borderRadius: '6px',
        padding: '4px 10px',
        transition: 'all 0.2s ease-in-out',
        // 激活态强化
        ...(this.isLast ? {
          fontWeight: '600',
          border: `1px solid ${config.color}`
        } : {
          border: '1px solid transparent'
        })
      };
    }
  }
};
</script>

<style lang="scss" scoped>
// 弹窗样式
.history-popover {
  padding: 0 !important;
  border-radius: 8px !important;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1) !important;
}

// 路径节点核心样式
.path-node {
  cursor: pointer;
  display: inline-block; // 支持padding和背景色
  position: relative;
  user-select: none;

  // 悬浮交互
  &:hover {
    background-color: v-bind('(pageColorMap[node.page] || pageColorMap.default).bg') !important;
    border-color: v-bind('(pageColorMap[node.page] || pageColorMap.default).color') !important;
    transform: translateY(-1px);
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  }

  // 激活态（最后节点）
  &.path-node--active {
    &:hover {
      transform: none;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }
  }

  // 数据条数样式优化
  &__count {
    font-size: 12px;
    margin-left: 4px;
    opacity: 0.8;
  }
}

// 修复scoped样式穿透
:deep(.el-popover) {
  border: none;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
}
</style>

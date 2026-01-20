<template>
  <el-popover
    placement="top"
    width="300"
    trigger="click"
    popper-class="history-popover"
    :key="`popover-${idx}`"
  >
    <HistoryTablePopover :node="node" />
    <span slot="reference" class="path-node" :class="{'is-last': isLast}">
      {{ node.page }}({{node.dataList.length}}条数据)
    </span>
  </el-popover>
</template>

<script>
import HistoryTablePopover from './HistoryTablePopover.vue';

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
  }
}
</script>

<style lang="scss" scoped>
.history-popover {
  padding: 0 !important;
}

.path-node {
  cursor: pointer;
  color: var(--text-secondary, #666);
  &:hover {
    color: var(--current-theme, #1890ff);
  }
  &.is-last {
    color: var(--text-primary, #333);
    font-weight: bold;
  }
}
</style>

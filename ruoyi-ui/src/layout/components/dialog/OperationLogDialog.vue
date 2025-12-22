<template>
  <el-dialog
      title="实时操作审计日志"
      :visible="visible"
      width="700px"
      custom-class="log-console-dialog"
      append-to-body
      @close="$emit('update:visible', false)"
  >
    <div class="console-wrapper">
      <div class="console-header">
        <div class="dots">
          <span class="dot red"></span>
          <span class="dot yellow"></span>
          <span class="dot green"></span>
        </div>
        <div class="console-title">audit_logs.log</div>
      </div>

      <div class="console-body" ref="logContainer">
        <div v-for="(log, i) in logs" :key="i" class="log-line">
          <span class="line-number">{{ i + 1 }}</span>
          <span class="log-timestamp">[{{ formatTime(log.timestamp) }}]</span>
          <span class="log-operator">{{ log.operator }}</span>
          <span class="log-at">@</span>
          <span class="log-ip">{{ log.ip }}</span>
          <span class="log-action" :class="getActionClass(log.action)">{{ log.action }}</span>
          <span class="log-path">-> {{ log.pageName }}</span>
        </div>

        <div v-if="!logs || logs.length === 0" class="console-empty">
          > NO RECORDS FOUND IN SYSTEM BUFFER...
        </div>
      </div>
    </div>
  </el-dialog>
</template>

<script>
export default {
  props: { visible: Boolean, logs: Array },
  methods: {
    formatTime(ts) {
      const d = new Date(ts);
      return `${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')}:${d.getSeconds().toString().padStart(2, '0')}`;
    },
    getActionClass(action) {
      const map = {
        '点击': 'type-info',
        '输入': 'type-warning',
        '提交': 'type-success',
        '离开': 'type-danger'
      };
      return map[action] || 'type-default';
    }
  }
};
</script>

<style lang="scss" scoped>
.log-console-dialog {
  ::v-deep .el-dialog__body {
    background: #0f172a; // 深蓝色底
    padding: 15px;
  }
}

.console-wrapper {
  background: #1e293b;
  border-radius: 8px;
  border: 1px solid #334155;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0,0,0,0.5);
}

.console-header {
  background: #334155;
  padding: 8px 15px;
  display: flex;
  align-items: center;

  .dots {
    display: flex;
    gap: 6px;
    margin-right: 15px;
    .dot {
      width: 10px;
      height: 10px;
      border-radius: 50%;
      &.red { background: #ff5f56; }
      &.yellow { background: #ffbd2e; }
      &.green { background: #27c93f; }
    }
  }

  .console-title {
    color: #94a3b8;
    font-size: 12px;
    font-family: monospace;
  }
}

.console-body {
  padding: 15px;
  max-height: 450px;
  overflow-y: auto;
  font-family: 'Fira Code', 'Cascadia Code', 'Consolas', monospace;
  font-size: 13px;
  line-height: 1.6;
  color: #e2e8f0;

  .log-line {
    display: flex;
    gap: 8px;
    padding: 2px 0;
    border-bottom: 1px solid rgba(255,255,255,0.02);

    &:hover { background: rgba(255,255,255,0.05); }

    .line-number { color: #475569; min-width: 20px; text-align: right; margin-right: 10px; }
    .log-timestamp { color: #64748b; }
    .log-operator { color: #38bdf8; font-weight: bold; }
    .log-at { color: #475569; }
    .log-ip { color: #94a3b8; }

    .log-action {
      padding: 0 4px;
      border-radius: 3px;
      &.type-info { color: #3b82f6; }
      &.type-success { color: #4ade80; font-weight: bold; }
      &.type-warning { color: #fbbf24; }
      &.type-danger { color: #f87171; }
    }

    .log-path { color: #94a3b8; font-style: italic; }
  }

  .console-empty {
    text-align: center;
    padding: 40px;
    color: #475569;
    letter-spacing: 2px;
  }
}

// 自定义滚动条
.console-body::-webkit-scrollbar { width: 6px; }
.console-body::-webkit-scrollbar-thumb { background: #334155; border-radius: 10px; }
</style>

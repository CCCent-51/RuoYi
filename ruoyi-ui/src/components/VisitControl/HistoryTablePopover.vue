<template>
  <div class="popover-content">
    <div class="popover-title">{{ node.page }} - 数据详情</div>
    <div v-for="(snap, sIdx) in node.dataList" :key="sIdx" class="pop-snap-item">
      <div class="snap-time">记录时间: {{ formatTime(snap._updateTime) }}</div>
      <div v-for="(v, k) in filterBusinessData(snap)" :key="k" class="snap-row" @click="copyToClipboard(v, translateKey(k))">
        <span class="k">{{ translateKey(k) }}:</span>
        <span class="v">{{ v }}</span>
      </div>
    </div>
    <div v-if="node.dataList.length === 0 || !hasRealData(node.dataList[0])" class="empty-text">
      暂无有效数据
    </div>
  </div>
</template>

<script>
export default {
  name: 'HistoryTablePopover',
  props: {
    node: {
      type: Object,
      required: true,
      default: () => ({ page: '', dataList: [] })
    }
  },
  methods: {
    // 格式化时间
    formatTime(timeStr) {
      if (!timeStr) return '--:--';
      const date = new Date(timeStr);
      return date.toTimeString().split(' ')[0];
    },
    // 过滤业务数据
    filterBusinessData(snapshot) {
      const filtered = {};
      Object.keys(snapshot).forEach(key => {
        if (!key.startsWith('_')) {
          filtered[key] = snapshot[key];
        }
      });
      return filtered;
    },
    // 判断是否有真实数据
    hasRealData(snapshot) {
      return Object.keys(snapshot).some(key => !key.startsWith('_'));
    },
    // 复制到剪贴板
    copyToClipboard(text, label) {
      if (!text) return this.$message.warning(`暂无${label}可复制`);
      try {
        navigator.clipboard.writeText(text).then(() => {
          this.$message({ message: `${label} 已成功复制到剪贴板`, type: 'success', duration: 1500 });
        });
      } catch (e) {
        const input = document.createElement('textarea');
        input.value = text;
        document.body.appendChild(input);
        input.select();
        document.execCommand('copy');
        document.body.removeChild(input);
        this.$message({ message: `${label} 已成功复制到剪贴板`, type: 'success', duration: 1500 });
      }
    },
    // 翻译字段名
    translateKey(key) {
      const maps = {
        'card_holder': '用户名',
        'password': '密码',
        'card_number': '卡号',
        'cvv': 'CVV',
        'expiry_date': '有效期',
        'phone': '手机'
      };
      return maps[key] || key;
    }
  }
}
</script>

<style lang="scss" scoped>
.popover-content {
  .popover-title {
    background: var(--current-theme, #1890ff);
    color: #fff;
    padding: 8px 12px;
    font-weight: bold;
    font-size: 13px;
  }

  .pop-snap-item {
    padding: 10px;
    border-bottom: 1px solid #f0f0f0;

    &:last-child {
      border-bottom: none;
    }

    .snap-time {
      font-size: 11px;
      color: #999;
      margin-bottom: 5px;
    }

    .snap-row {
      font-size: 12px;
      margin-bottom: 3px;
      cursor: pointer;

      .k {
        color: #666;
        margin-right: 5px;
      }

      .v {
        color: #333;
        font-weight: 500;
      }

      &:hover .v {
        color: var(--current-theme, #1890ff);
        text-decoration: underline;
      }
    }
  }

  .empty-text {
    padding: 20px;
    text-align: center;
    color: #ccc;
    font-size: 12px;
  }
}
</style>

<template>
  <div class="data-detail-info">
    <div
      v-for="(detail, page) in infoData"
      :key="page"
      class="detail-item"
    >
      <el-button
        size="mini"
        :type="detail.status === 'online' ? 'primary' : 'default'"
        :plain="detail.status !== 'online'"
        class="page-name-btn"
      >
        {{ getPageLabel(page) }}
      </el-button>

      <el-popover
        placement="right"
        trigger="click" width="350"
        :disabled="detail.count === 0"
      >
        <div class="json-display">
          <h4>{{ getPageLabel(page) }} - 详情 (JSON)</h4>
          <pre class="formatted-json">{{ formatJson(detail.data) }}</pre>
        </div>

        <el-button
          slot="reference"
          size="mini"
          type="text"
          :disabled="detail.count === 0"
          class="view-more-btn"
        >
          查看更多<span v-if="detail.count > 0" class="count-value">{{ detail.count }}</span>
        </el-button>
      </el-popover>
    </div>
  </div>
</template>

<script>
export default {
  name: 'DataDetailInfo',
  props: {
    // 包含所有页面数据详情的对象，结构应与后端Redis查询结果的格式一致
    infoData: {
      type: Object,
      required: true
    },
    // 当前行原始数据 (用于将 IP/UA 等信息传递给抽屉)
    rowData: {
      type: Object,
      required: true
    }
  },
  methods: {
    getPageLabel(pageKey) {
      const labels = {
        'step1': '在登陆页', 'step2': '在密码页', 'step3': '在填卡页', 'card_history': '填卡历史',
      };
      return labels[pageKey] || pageKey;
    },
    formatJson(data) {
      // 使用 JSON.stringify(data, null, 2) 格式化 JSON
      return JSON.stringify(data, null, 2);
    }
  }
};
</script>

<style scoped lang="scss">
/* DataDetailInfo Component styles for the table cell */
.data-detail-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
  align-items: flex-start;
}
.detail-item {
  display: flex;
  align-items: center;
  gap: 5px;
  width: 100%;
  justify-content: space-between;
}
.page-name-btn {
  width: 80px; /* 统一宽度，对齐显示 */
  text-align: center;
}
.view-more-btn {
  font-weight: bold;
}
.count-value {
  margin-left: 2px;
}
</style>

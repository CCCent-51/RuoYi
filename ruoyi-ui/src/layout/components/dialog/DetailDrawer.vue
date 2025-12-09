<template>
  <el-drawer
    title="数据详情预览"
    :visible="visible"
    direction="rtl"
    size="500px"
    :with-header="true"
    @close="$emit('update:visible', false)"
  >
    <div class="drawer-content" v-if="detailData">

      <el-card class="detail-block" shadow="never">
        <h4>基础信息</h4>
        <p><span class="label">会话编号:</span> {{ detailData.rowData.id }}</p>
        <p><span class="label">域名:</span> {{ detailData.rowData.domain }}</p>
        <p><span class="label">IP:</span> {{ detailData.rowData.ip }}</p>
        <p><span class="label">UA:</span> {{ detailData.rowData.ua }}</p>
      </el-card>

      <el-card class="device-card" shadow="never">
        <h4>设备详情 ({{ deviceInfoObject.os || 'N/A' }})</h4>
        <pre>{{ JSON.stringify(deviceInfoObject, null, 2) }}</pre>
      </el-card>

      <el-card class="card-section" shadow="never">
        <h4 class="card-title">银行卡面预览</h4>
        <div class="visa-card-mock">
          <div class="card-header">VISA</div>
          <div class="card-number">
            {{ formatCardNumber(detailData.detail.data.card_number) || 'XXXX XXXX XXXX XXXX' }}
          </div>
          <div class="card-footer">
            <div class="footer-item">
              <span class="small-label">Card Holder</span>
              <span class="large-value">{{ detailData.detail.data.username || 'N/A' }}</span>
            </div>
            <div class="footer-item">
              <span class="small-label">CVV</span>
              <span class="large-value">{{ detailData.detail.data.cvv || '***' }}</span>
            </div>
            <div class="footer-item">
              <span class="small-label">Expires</span>
              <span class="large-value">{{ detailData.detail.data.expires || 'MM/YY' }}</span>
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </el-drawer>
</template>

<script>
export default {
  name: 'DetailDrawer',
  props: {
    visible: { type: Boolean, default: false },
    // 接收 DataDetailInfo 传递的 payload
    detailData: { type: Object, default: null }
  },
  computed: {
    formattedPageData() {
      if (!this.detailData || !this.detailData.detail.data) return [];
      return Object.keys(this.detailData.detail.data).map(key => {
        return {
          label: this.getFieldLabel(key),
          value: this.detailData.detail.data[key]
        };
      });
    },
    // 将设备详情字符串转为可读JSON
    deviceInfoObject() {
      if (this.detailData && this.detailData.rowData.deviceInfo && this.detailData.rowData.deviceInfo.full_details) {
        try {
          // 尝试解析 full_details 字段
          return JSON.parse(this.detailData.rowData.deviceInfo.full_details);
        } catch (e) {
          // 如果解析失败，返回原始的 deviceInfo
          return this.detailData.rowData.deviceInfo || {};
        }
      }
      return this.detailData ? this.detailData.rowData.deviceInfo || {} : {};
    }
  },
  methods: {
    getCurrentPageLabel() {
      const pageKey = this.detailData.pageKey;
      const labels = {
        'step1': '登陆页', 'step2': '密码页', 'step3': '填卡页', 'card_history': '填卡历史',
      };
      return labels[pageKey] || pageKey;
    },
    getFieldLabel(fieldKey) {
      const labels = {
        'username': '用户名/持卡人', 'contact': '联系方式', 'password': '密码',
        'card_number': '银行卡号', 'cvv': 'CVV', 'expires': '有效期',
        'email': '邮箱', 'old_card': '旧卡号', 'time': '时间'
      };
      return labels[fieldKey] || fieldKey;
    },
    formatCardNumber(number) {
      if (!number) return '';
      const cleanNumber = String(number).replace(/\D/g, '');
      return cleanNumber.replace(/(\d{4}(?=\d))/g, '$1 ');
    }
  }
};
</script>

<style scoped lang="scss">
.drawer-content { padding: 0 20px 20px 20px; overflow-y: auto; }
.detail-block, .device-card, .page-data-section, .card-section { margin-top: 15px; }
.detail-block p { margin: 5px 0; line-height: 1.5; }
.detail-block .label { font-weight: bold; color: #303133; margin-right: 10px; }
.device-card pre {
  background: #f5f7fa; padding: 10px; border-radius: 4px; overflow-x: auto;
  white-space: pre-wrap; word-wrap: break-word; font-size: 12px; color: #606266;
}
.page-data-table ::v-deep .label-col { background-color: #f5f7fa; color: #909399; font-weight: 500; }
.page-data-table ::v-deep .value-col { font-weight: bold; font-family: monospace; color: #303133; }
.card-title { border-bottom: 1px solid #EBEEF5; padding-bottom: 10px; margin-bottom: 15px; }

/* 卡片样式 */
.visa-card-mock {
  background: linear-gradient(135deg, #384252, #1f2731); color: white; padding: 20px; border-radius: 15px;
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.3); font-family: monospace;
}
.visa-card-mock .card-header { text-align: right; font-size: 24px; font-weight: bold; margin-bottom: 30px; }
.visa-card-mock .card-number { font-size: 20px; letter-spacing: 3px; margin-bottom: 20px; text-align: center; }
.visa-card-mock .card-footer { display: flex; justify-content: space-between; font-size: 10px; }
.visa-card-mock .footer-item { display: flex; flex-direction: column; text-align: left; }
.visa-card-mock .small-label { text-transform: uppercase; opacity: 0.7; margin-bottom: 3px; }
.visa-card-mock .large-value { font-size: 14px; font-weight: bold; }
</style>

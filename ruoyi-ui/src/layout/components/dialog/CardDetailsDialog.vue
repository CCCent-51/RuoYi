<template>
  <el-dialog
    :visible="dialogVisible"
    title="卡面信息详情"
    width="650px"
    class="card-details-dialog-v2"
    :append-to-body="true"
    @close="handleClose"
  >
    <div v-if="cardData" class="card-details-body">

      <div class="card-meta-header">
        <span class="record-number">编号: #{{ cardData.id }}</span>
      </div>

      <div class="card-main-content-layout">

        <div class="card-display-container">
          <el-tabs v-model="cardViewMode" class="card-style-tabs">

            <el-tab-pane label="卡样式(常规)" name="regular">
              <div class="card-display-wrapper">
                <div class="card-display regular-card">
                  <div class="card-header">
                    <img src="/visa-logo.png" class="bank-logo" alt="Bank Logo" v-if="cardData.bin">
                    <span class="card-type">VISA</span>
                  </div>
                  <div class="card-number-large">{{ formatCardNumber(cardData.card_number) || 'XXXX XXXX XXXX XXXX' }}</div>
                  <div class="card-footer">
                    <div class="card-holder-info">
                      <span class="label">Card Holder</span>
                      <span class="value">{{ cardData.card_holder || cardData.username || 'N/A' }}</span>
                    </div>
                    <div class="card-detail-group">
                      <div class="detail-item">
                        <span class="label">CVV</span>
                        <span class="value">{{ cardData.cvv || '000' }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="label">Expires</span>
                        <span class="value">
                            {{ cardData.exp_month || 'MM' }}/{{ cardData.exp_year ? String(cardData.exp_year).slice(-2) : 'YY' }}
                          </span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="卡样式(精简)" name="simple">
              <div class="card-display-wrapper card-simple-wrapper">
                <el-table :data="getCardDetailsTable" :show-header="false" size="mini" class="simple-card-table">
                  <el-table-column prop="label" width="100px" class-name="label-col"></el-table-column>
                  <el-table-column prop="value" class-name="value-col"></el-table-column>
                </el-table>
              </div>
            </el-tab-pane>

          </el-tabs>
        </div>

        <div class="additional-info-sidebar">
          <div class="bin-info-header">
            <span class="label">BIN/IIN:</span>
            <span class="value">{{ cardData.bin || 'N/A' }}</span>
          </div>
          <el-divider></el-divider>

          <div class="info-item">
            <span class="info-label">卡牌:</span>
            <span class="info-value">VISA</span>
          </div>
          <div class="info-item">
            <span class="info-label">卡的种类:</span>
            <span class="info-value">CREDIT</span>
          </div>
          <div class="info-item">
            <span class="info-label">卡级:</span>
            <span class="info-value">BUSINESS</span>
          </div>
          <el-divider></el-divider>
          <div class="info-item issuer-info">
            <span class="info-label">发行人名称/银行:</span>
            <span class="info-value large-text">SUMITOMO MITSUI CARD COMPANY, LTD.</span>
          </div>
          <el-button type="text" class="bin-link-btn">跳转查看BIN详情</el-button>
        </div>

      </div>

      <div class="bottom-device-ua">
        <el-alert
          v-if="!cardData.card_number"
          title="提示"
          type="warning"
          description="用户尚未提交或输入完整的卡号信息。"
          show-icon
          :closable="false"
          style="margin-bottom: 15px;"
        ></el-alert>

        <h4>🧭 浏览器 UA</h4>
        <p class="ua-text">{{ cardData.user_agent || 'N/A' }}</p>

        <el-divider></el-divider>

        <h4>💻 设备详情 (IP: {{ cardData.userIp || 'N/A' }})</h4>
        <pre class="device-json-text">{{ cardData.device_info_display || '{}' }}</pre>
      </div>

    </div>
    <div slot="footer" class="dialog-footer">
      <el-button @click="handleClose">关 闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
export default {
  name: 'CardDetailsDialog',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    cardData: {
      type: Object,
      default: () => null
    }
  },
  data() {
    return {
      cardViewMode: 'regular',
    };
  },
  computed: {
    /**
     * 🌟 修复 Vue Prop 警告：使用 computed 属性的 getter/setter 实现 .sync 模式
     */
    dialogVisible: {
      get() {
        return this.visible;
      },
      set(val) {
        this.$emit('update:visible', val);
      }
    },

    /**
     * 计算属性：用于精简卡样式表格的数据
     */
    getCardDetailsTable() {
      if (!this.cardData) return [];

      const {
        card_number,
        cvv,
        username,
        card_holder,
        exp_month,
        exp_year,
        zip_code
      } = this.cardData;

      const expiration = (exp_month && exp_year) ? `${exp_month}/${String(exp_year).slice(-2)}` : 'N/A';

      return [
        { label: '卡号', value: this.formatCardNumber(card_number) || 'N/A' },
        { label: '持卡人', value: card_holder || username || 'N/A' },
        { label: 'CVV', value: cvv || 'N/A' },
        { label: '有效期', value: expiration },
        { label: '邮编', value: zip_code || 'N/A' },
      ];
    }
  },
  methods: {
    /**
     * 卡号格式化方法
     */
    formatCardNumber(number) {
      if (!number) return '';
      const cleanNumber = String(number).replace(/\D/g, '');
      return cleanNumber.replace(/(\d{4}(?=\d))/g, '$1 ').trim();
    },

    /**
     * 关闭弹窗并通知父组件
     */
    handleClose() {
      this.dialogVisible = false;
    }
  }
};
</script>

<style scoped>
.card-details-dialog-v2 ::v-deep .el-dialog__body {
  padding: 15px 20px 0;
}
.card-details-dialog-v2 ::v-deep .el-dialog__header {
  border-bottom: 1px solid #eee;
}

/* 核心布局容器 */
.card-main-content-layout {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
}

/* 左侧卡面区域 */
.card-display-container {
  flex: 1;
  min-width: 350px;
  padding-right: 20px;
}

/* 右侧侧边栏 */
.additional-info-sidebar {
  width: 250px;
  background-color: #f9f9f9;
  padding: 15px;
  border-radius: 4px;
}

.bin-info-header {
  font-size: 14px;
  font-weight: bold;
  margin-bottom: 10px;
  display: flex;
  justify-content: space-between;
}
.bin-info-header .label {
  color: #606266;
}
.bin-info-header .value {
  color: #3f78e0;
  font-weight: 600;
}

/* 信息项样式 */
.info-item {
  display: flex;
  justify-content: space-between;
  line-height: 1.8;
  font-size: 13px;
}
.info-label {
  color: #606266;
}
.issuer-info {
  flex-direction: column;
}
.large-text {
  font-weight: bold;
}

/* 卡面样式 */
.card-display-wrapper {
  padding: 10px 0;
}
.regular-card {
  background: #2a2a2a;
  color: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.3);
}
.card-number-large {
  font-size: 28px;
  letter-spacing: 2px;
  margin: 15px 0 25px;
}
.card-footer {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
}
.card-holder-info {
  flex: 1;
  text-transform: uppercase;
}
.detail-item {
  margin-left: 15px;
}
.label {
  color: #aaa;
  display: block;
}
.value {
  font-weight: bold;
}

/* 底部设备信息 */
.bottom-device-ua {
  padding: 15px 0;
  border-top: 1px solid #eee;
}
.ua-text, .device-json-text {
  font-size: 12px;
  color: #606266;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>

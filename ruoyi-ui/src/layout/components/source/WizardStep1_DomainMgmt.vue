<template>
  <div class="step-domain-mgmt">
    <el-row :gutter="20">
      <el-col :span="12">
        <div class="config-panel left-panel">
          <div class="panel-group">
            <div class="field-label-main">
              域名绑定
              <span class="field-hint-inline">(如有多个域名，一行一个)</span>
            </div>
            <div class="domain-add-area">
              <el-input
                v-model="newDomainText"
                type="textarea"
                :rows="4"
                placeholder="example.com"
                class="domain-textarea"
              />
              <el-button
                type="primary"
                class="add-btn"
                @click="addMultipleDomains"
              >
                添加
              </el-button>
            </div>
          </div>

          <div class="panel-group">
            <div class="field-label">
              <span class="required-star">*</span>
              前台入口
              <span class="field-hint">(随机字符串 例如: xlsaax)</span>
            </div>
            <el-input
              v-model="config.frontendEntry"
              placeholder="zon.jp"
              class="entry-input"
            />
          </div>

          <div class="panel-group domain-list-section">
            <div class="field-label">域名列表</div>
            <div class="domain-controls">
              <el-checkbox v-model="hideDeletePrompt">
                关闭删除提示 <i class="el-icon-info-outline info-icon"></i>
              </el-checkbox>
            </div>

            <div class="domain-list-wrapper">
              <div class="domain-list-scroll">
                <div
                  v-for="(domain, index) in config.frontendUrl"
                  :key="index"
                  class="domain-item"
                >
                  <span class="domain-text">{{ domain }}</span>
                  <el-button
                    type="text"
                    class="delete-btn"
                    @click="removeDomain(index)"
                  >
                    删除
                  </el-button>
                </div>
                <div v-if="config.frontendUrl.length === 0" class="empty-domain">
                  <p>暂无配置域名</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :span="12">
        <div class="config-panel right-panel">
          <div class="panel-group">
            <div class="field-label-main">
              国家白名单
              <span class="field-hint-inline">(只允许指定国家访问)</span>
            </div>
            <el-select
              v-model="config.countryWhitelist"
              multiple
              placeholder="不设置的话任何国家都可以访问"
              class="full-width-select"
            >
              <el-option
                v-for="country in countries"
                :key="country.value"
                :label="country.label"
                :value="country.value"
              />
            </el-select>
          </div>

          <div class="panel-group checkbox-grid">
            <el-checkbox v-model="config.useIpRegistry">
              使用ipregistryApi防红 <i class="el-icon-info-outline info-icon"></i>
            </el-checkbox>
            <el-checkbox v-model="config.blockComputer">
              拦截电脑设备 <i class="el-icon-info-outline info-icon"></i>
            </el-checkbox>
            <el-checkbox v-model="config.blockIOS">
              拦截IOS设备 <i class="el-icon-info-outline info-icon"></i>
            </el-checkbox>
            <el-checkbox v-model="config.blockAndroid">
              拦截Android设备 <i class="el-icon-info-outline info-icon"></i>
            </el-checkbox>
          </div>

          <div class="panel-group">
            <div class="field-label">
              邮箱地址
              <span class="field-hint">(用于申请证书，随便一个邮箱地址)</span>
            </div>
            <el-input
              v-model="config.certificateEmail"
              placeholder="carmelsasso721@gmail.com"
              class="full-width-input"
            />
          </div>

          <div class="panel-group">
            <div class="field-label">错误提示文案</div>
            <el-input
              v-model="config.errorMessage"
              type="textarea"
              :rows="4"
              placeholder="不设置将使用默认文案 (不设置跳转域名将会提示错误文案)"
              class="error-message-input"
            />
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
export default {
  name: 'WizardStep1_DomainMgmt',
  props: ['domainData'],
  data() {
    return {
      newDomainText: '',
      hideDeletePrompt: false,
      config: {
        frontendEntry: this.domainData.frontendEntry || '',
        frontendUrl: this.domainData.frontendUrl || [],
        countryWhitelist: this.domainData.countryWhitelist || [],
        useIpRegistry: this.domainData.useIpRegistry !== undefined ? this.domainData.useIpRegistry : true,
        blockComputer: this.domainData.blockComputer !== undefined ? this.domainData.blockComputer : false,
        blockIOS: this.domainData.blockIOS !== undefined ? this.domainData.blockIOS : false,
        blockAndroid: this.domainData.blockAndroid !== undefined ? this.domainData.blockAndroid : false,
        certificateEmail: this.domainData.certificateEmail || 'carmelsasso721@gmail.com',
        errorMessage: this.domainData.errorMessage || '',
      },
      countries: [
        { label: '日本', value: 'JP' },
        { label: '美国', value: 'US' },
        { label: '中国', value: 'CN' },
      ],
    };
  },
  mounted() {
    if (!this.config.frontendEntry || this.config.frontendEntry.trim() === '') {
      const randomEntry = this.generateRandomString(6);
      this.config.frontendEntry = randomEntry;
      this.$emit('update-data', 'frontendEntry', randomEntry);
    }
  },
  watch: {
    domainData: {
      deep: true,
      handler(newVal) {
        this.config = { ...this.config, ...newVal };
      }
    },
    'config.frontendEntry': {
      handler(newVal) {
        this.$emit('update-data', 'frontendEntry', newVal);
      }
    },
    'config.frontendUrl': {
      handler(newVal) {
        this.$emit('update-data', 'frontendUrl', newVal);
      }
    }
  },
  methods: {
    generateRandomString(length = 6) {
      const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789';
      let result = '';
      for (let i = 0; i < length; i++) {
        result += chars.charAt(Math.floor(Math.random() * chars.length));
      }
      return result;
    },
    addMultipleDomains() {
      if (!this.newDomainText.trim()) return;
      const domainLines = this.newDomainText.split('\n').map(d => d.trim()).filter(d => d && d.length > 0);
      domainLines.forEach(domain => {
        const fullDomain = `${domain}/${this.config.frontendEntry}`;
        if (!this.config.frontendUrl.includes(fullDomain)) {
          this.config.frontendUrl.push(fullDomain);
        }
      });
      this.newDomainText = '';
      if (domainLines.length > 0) {
        this.$message.success(`成功添加 ${domainLines.length} 个域名`);
      }
    },
    removeDomain(index) {
      if (this.hideDeletePrompt) {
        this.config.frontendUrl.splice(index, 1);
        return;
      }
      this.$confirm('确定要删除这个域名吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }).then(() => {
        this.config.frontendUrl.splice(index, 1);
      });
    },
  },
};
</script>

<style scoped lang="scss">
.step-domain-mgmt {
  padding: 15px;
  background-color: #fcfcfc;

  .config-panel {
    background: #fff;
    border: 1px solid #f0f0f0;
    border-radius: 8px;
    padding: 24px;
    min-height: 680px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);

    &.left-panel { border-top: 4px solid #409eff; }
    &.right-panel { border-top: 4px solid #67c23a; }
  }

  .panel-group {
    margin-bottom: 22px;
  }

  .field-label-main {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin-bottom: 12px;
    .field-hint-inline {
      font-size: 13px;
      color: #999;
      font-weight: normal;
      margin-left: 8px;
    }
  }

  .field-label {
    font-size: 14px;
    color: #606266;
    margin-bottom: 10px;
    .required-star { color: #f56c6c; margin-right: 4px; }
    .field-hint { font-size: 12px; color: #909399; margin-left: 5px; }
  }

  .domain-textarea {
    margin-bottom: 12px;
    ::v-deep .el-textarea__inner { border-radius: 6px; background-color: #fafafa; }
  }

  .add-btn {
    width: 60px;
    float: right;
    padding: 8px 15px;
  }

  .domain-list-section {
    clear: both;
    padding-top: 10px;
  }

  .domain-controls {
    margin-bottom: 12px;
    .info-icon { color: #333; font-weight: bold; margin-left: 4px; }
  }

  .domain-list-wrapper {
    border: 1px solid #ebeef5;
    border-radius: 4px;
    height: 200px;
    background: #fff;

    .domain-list-scroll {
      height: 100%;
      overflow-y: auto;
      .domain-item {
        display: flex;
        justify-content: space-between;
        padding: 10px 15px;
        border-bottom: 1px solid #f5f7fa;
        &:hover { background: #fbfcfe; }
        .domain-text { color: #409eff; font-size: 14px; }
        .delete-btn { color: #409eff; padding: 0; }
      }
    }
  }

  .checkbox-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 15px 10px;
    margin: 25px 0;
    .info-icon { color: #333; font-weight: bold; margin-left: 4px; }
  }

  .full-width-select, .full-width-input { width: 100%; }

  .error-message-input {
    ::v-deep .el-textarea__inner { background-color: #fafafa; }
  }
}
</style>

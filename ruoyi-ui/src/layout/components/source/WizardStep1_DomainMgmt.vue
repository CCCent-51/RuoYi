<template>
  <div class="step-domain-mgmt">
    <el-row :gutter="20">
      <!-- 左侧面板：域名绑定 -->
      <el-col :span="12">
        <div class="config-panel left-panel">
          <!-- 标题区域 -->
          <div class="panel-title">
            <h3>域名绑定</h3>
            <span class="panel-subtitle">(如有多个域名，一行一个)</span>
          </div>

          <!-- 域名添加区域 -->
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

          <!-- 前台入口区域 -->
          <div class="frontend-entry-area">
            <div class="field-label">
              <span class="required-star">*</span>
              前台入口
              <span class="field-hint">(随机字符串 例如:xlsaax)</span>
            </div>
            <el-input
              v-model="config.frontendEntry"
              placeholder="ngxhgckt"
              class="entry-input"
            />
          </div>

          <!-- 域名列表区域 -->
          <div class="domain-list-area">
            <div class="field-label">
              域名列表
            </div>

            <div class="domain-controls">
              <el-checkbox v-model="hideDeletePrompt">关闭删除提示</el-checkbox>
            </div>

            <!-- 域名列表容器 -->
            <div class="domain-list-wrapper">
              <div class="domain-list-scroll">
                <div
                  v-for="(domain, index) in config.frontendUrl"
                  :key="index"
                  class="domain-item"
                >
                  <span class="domain-text">{{ domain }}</span>
                  <el-button
                    type="danger"
                    text
                    class="delete-btn"
                    @click="removeDomain(index)"
                  >
                    删除
                  </el-button>
                </div>

                <div v-if="config.frontendUrl.length === 0" class="empty-domain">
                  <i class="el-icon-folder-opened empty-icon"></i>
                  <p>暂无域名，请添加</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 右侧面板：国家白名单 -->
      <el-col :span="12">
        <div class="config-panel right-panel">
          <!-- 标题区域 -->
          <div class="panel-title">
            <h3>国家白名单</h3>
            <span class="panel-subtitle">(只允许指定国家访问)</span>
          </div>

          <!-- 国家选择区域 -->
          <div class="country-select-area">
            <el-select
              v-model="config.countryWhitelist"
              multiple
              placeholder=""
              class="country-select"
            >
              <el-option
                v-for="country in countries"
                :key="country.value"
                :label="country.label"
                :value="country.value"
              />
            </el-select>
          </div>

          <!-- 复选框组 -->
          <div class="checkbox-group">
            <el-checkbox v-model="config.useIpRegistry">
              使用API防红
            </el-checkbox>

            <el-checkbox v-model="config.blockComputer">
              拦截电脑设备
            </el-checkbox>

            <el-checkbox v-model="config.blockIOS">
              拦截IOS设备
            </el-checkbox>

            <el-checkbox v-model="config.blockAndroid">
              拦截Android设备
            </el-checkbox>
          </div>

          <!-- 邮箱地址区域 -->
          <div class="email-area">
            <div class="field-label">
              邮箱地址
              <span class="field-hint">(用于申请证书，随便一个邮箱地址)</span>
            </div>
            <el-input
              v-model="config.certificateEmail"
              placeholder="tosiakimzn674@gmail.com"
              class="email-input"
            />
          </div>

          <!-- 错误提示文案区域 -->
          <div class="error-message-area">
            <div class="field-label">
              错误提示文案
            </div>
            <div class="field-hint">不设置将使用默认文案(不设置跳转域名将会提示错误文案)</div>
            <el-input
              v-model="config.errorMessage"
              type="textarea"
              :rows="3"
              placeholder="请输入错误提示文案"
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
        // 只有在完全没有配置的情况下才自动生成
        frontendEntry: this.domainData.frontendEntry || '',
        frontendUrl: this.domainData.frontendUrl || [],
        countryWhitelist: this.domainData.countryWhitelist || ['JP'],
        useIpRegistry: this.domainData.useIpRegistry !== undefined ? this.domainData.useIpRegistry : true,
        blockComputer: this.domainData.blockComputer !== undefined ? this.domainData.blockComputer : true,
        blockIOS: this.domainData.blockIOS !== undefined ? this.domainData.blockIOS : true,
        blockAndroid: this.domainData.blockAndroid !== undefined ? this.domainData.blockAndroid : false,
        certificateEmail: this.domainData.certificateEmail || 'tosiakimzn674@gmail.com',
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
    // 组件挂载时，如果前台入口为空，生成随机字符串
    if (!this.config.frontendEntry || this.config.frontendEntry.trim() === '') {
      const randomEntry = this.generateRandomString(6);
      this.config.frontendEntry = randomEntry;
      // 通知父组件更新数据
      this.$emit('update-data', 'frontendEntry', randomEntry);
    }
  },
  watch: {
    domainData: {
      deep: true,
      handler(newVal) {
        this.config = {
          ...this.config,
          ...newVal
        };
      }
    },
    // 监听前台入口变化，通知父组件更新
    'config.frontendEntry': {
      handler(newVal) {
        this.$emit('update-data', 'frontendEntry', newVal);
      }
    },
    // 监听域名列表变化，通知父组件更新
    'config.frontendUrl': {
      handler(newVal) {
        this.$emit('update-data', 'frontendUrl', newVal);
      }
    }
  },
  methods: {
    // 生成指定长度的随机大写字符串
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

      const domainLines = this.newDomainText.split('\n')
        .map(d => d.trim())
        .filter(d => d && d.length > 0);

      domainLines.forEach(domain => {
        // 拼接前台入口字符串到域名后面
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
        this.$message.success('域名已删除');
        return;
      }

      this.$confirm('确定要删除这个域名吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }).then(() => {
        this.config.frontendUrl.splice(index, 1);
        this.$message.success('域名已删除');
      });
    },
  },
};
</script>

<style scoped lang="scss">
.step-domain-mgmt {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 120px);

  .el-row {
    display: flex;
    height: 100%;

    .el-col {
      display: flex;
      flex-direction: column;
    }
  }
}

/* 配置面板基本样式 */
.config-panel {
  background: #ffffff;
  border-radius: 4px;
  padding: 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
  border: 1px solid #dcdfe6;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  min-height: 600px;
  max-height: 700px;

  &.left-panel {
    border-top: 3px solid #409EFF;
  }

  &.right-panel {
    border-top: 3px solid #67C23A;
  }
}

/* 标题区域 */
.panel-title {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;

  h3 {
    margin: 0 0 5px 0;
    font-size: 18px;
    font-weight: 600;
    color: #303133;
  }

  .panel-subtitle {
    font-size: 12px;
    color: #909399;
  }
}

/* 字段标签样式 */
.field-label {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
  margin-bottom: 8px;
  display: flex;
  align-items: center;

  .required-star {
    color: #f56c6c;
    margin-right: 4px;
  }

  .field-hint {
    font-size: 12px;
    color: #909399;
    font-weight: normal;
    margin-left: 8px;
  }
}

/* 左侧面板样式 */
.left-panel {
  .domain-add-area {
    margin-bottom: 20px;

    .domain-textarea {
      margin-bottom: 10px;

      ::v-deep .el-textarea__inner {
        font-family: 'Courier New', monospace;
        font-size: 13px;
        resize: vertical;
        min-height: 100px;
        border-radius: 4px;
      }
    }

    .add-btn {
      width: 100%;
    }
  }

  .frontend-entry-area {
    margin-bottom: 20px;

    .entry-input {
      ::v-deep .el-input__inner {
        font-family: 'Courier New', monospace;
        border-radius: 4px;
      }
    }
  }

  .domain-list-area {
    flex: 1;
    display: flex;
    flex-direction: column;
    min-height: 0;

    .domain-controls {
      margin-bottom: 10px;

      ::v-deep .el-checkbox__label {
        font-size: 12px;
        color: #606266;
      }
    }

    /* 域名列表包装器 */
    .domain-list-wrapper {
      flex: 1;
      min-height: 0;
      border: 1px solid #dcdfe6;
      border-radius: 4px;
      background-color: #f5f7fa;
      overflow: hidden;
      position: relative;

      .domain-list-scroll {
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        overflow-y: auto;
        padding: 8px;

        &::-webkit-scrollbar {
          width: 6px;
        }

        &::-webkit-scrollbar-track {
          background: #f1f1f1;
          border-radius: 3px;
        }

        &::-webkit-scrollbar-thumb {
          background: #c1c1c1;
          border-radius: 3px;

          &:hover {
            background: #a8a8a8;
          }
        }

        .domain-item {
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 8px 10px;
          margin-bottom: 6px;
          background-color: #ffffff;
          border: 1px solid #ebeef5;
          border-radius: 4px;
          transition: all 0.3s ease;

          &:last-child {
            margin-bottom: 0;
          }

          &:hover {
            border-color: #b3d8ff;
            background-color: #f0f9ff;
          }

          .domain-text {
            font-family: 'Courier New', monospace;
            font-size: 13px;
            color: #606266;
            flex: 1;
            word-break: break-all;
            padding-right: 10px;
          }

          .delete-btn {
            padding: 4px 8px;
            height: auto;
            font-size: 12px;
            flex-shrink: 0;

            &:hover {
              color: #f56c6c;
              background-color: #fef0f0;
            }
          }
        }

        .empty-domain {
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          height: 100%;
          color: #c0c4cc;

          .empty-icon {
            font-size: 40px;
            margin-bottom: 10px;
          }

          p {
            margin: 0;
            font-size: 13px;
          }
        }
      }
    }
  }
}

/* 右侧面板样式 */
.right-panel {
  .country-select-area {
    margin-bottom: 20px;

    .country-select {
      width: 100%;

      ::v-deep .el-select__tags {
        .el-tag {
          background-color: #e6f7ff;
          border-color: #91d5ff;
          color: #1890ff;

          .el-icon-close {
            color: #1890ff;

            &:hover {
              background-color: #1890ff;
              color: white;
            }
          }
        }
      }

      ::v-deep .el-input__inner {
        border-radius: 4px;
      }
    }
  }

  .checkbox-group {
    margin-bottom: 20px;
    display: flex;
    flex-direction: column;
    gap: 10px;

    ::v-deep .el-checkbox {
      .el-checkbox__label {
        font-size: 13px;
        color: #606266;
      }
    }
  }

  .email-area {
    margin-bottom: 20px;

    .email-input {
      ::v-deep .el-input__inner {
        font-family: 'Courier New', monospace;
        border-radius: 4px;
      }
    }
  }

  .error-message-area {
    flex: 1;
    display: flex;
    flex-direction: column;
    min-height: 0;

    .field-hint {
      font-size: 12px;
      color: #909399;
      margin-bottom: 8px;
    }

    .error-message-input {
      flex: 1;

      ::v-deep .el-textarea__inner {
        font-size: 13px;
        resize: vertical;
        border-radius: 4px;
        min-height: 100px;
      }
    }
  }
}

/* 响应式调整 */
@media (max-width: 768px) {
  .step-domain-mgmt {
    padding: 10px;
  }

  .config-panel {
    padding: 15px;
    min-height: auto;
    max-height: none;
  }
}
</style>

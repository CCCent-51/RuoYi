<template>
  <div class="system-config-page">
    <!-- 顶部Tab导航 -->
    <div class="page-tabs-container">
      <el-tabs v-model="activeTab" type="border-card" @tab-click="handleTabClick">
        <el-tab-pane label="防红配置" name="antiRed"></el-tab-pane>
        <el-tab-pane label="后台设置" name="backend"></el-tab-pane>
        <el-tab-pane label="卡头设置" name="cardHead"></el-tab-pane>
        <el-tab-pane label="TG通知/数据备份" name="tgBackup"></el-tab-pane>
      </el-tabs>

      <!-- 配置内容区域 -->
      <div class="config-content">
        <!-- 防红配置 -->
        <div v-show="activeTab === 'antiRed'" class="tab-pane-content">
          <el-row :gutter="40">
            <el-col :span="12" class="config-section">
              <div class="section-title">参数配置</div>
              <el-form :model="antiRedForm" label-width="120px" size="small" class="config-form">
                <el-form-item label-width="0">
                  <div class="api-tip">
                    <span>访问</span>
                    <a href="https://dashboard.ipregistry.co/signin" target="_blank">https://dashboard.ipregistry.co/signin</a>
                    <span>申请免费密钥</span>
                  </div>
                </el-form-item>

                <el-form-item label="API Keys">
                  <div class="api-key-info">
                    <span class="remaining-credits">(剩余积分：{{ apiCredits }})</span>
                  </div>
                  <el-input
                    v-model="antiRedForm.apiKeys"
                    placeholder="ira_ZNWEGg4SHGXrsE8gAJlPRGRSMJp4zx0dfq2s"
                    class="api-input"
                  >
                    <template #append>
                      <el-button icon="el-icon-document-copy" @click="copyApiKey"></el-button>
                    </template>
                  </el-input>
                </el-form-item>

                <el-form-item label="拦截后的跳转地址">
                  <el-input
                    v-model="antiRedForm.redirectUrl"
                    placeholder="https://www.amazon.co.jp/"
                  ></el-input>
                </el-form-item>
              </el-form>
            </el-col>

            <el-col :span="12" class="config-section">
              <div class="section-title">防红规则</div>

              <div class="custom-rule-section">
                <el-switch
                  v-model="antiRedForm.useCustomRules"
                  active-text="自定义-防红规则"
                  class="custom-rule-switch"
                ></el-switch>
                <p class="rule-tip">
                  使用自定义规则也是需要配置API Keys
                </p>
              </div>

              <div class="rule-description">
                <p>请注意：默认情况下，所有使用以下网络访问的访客都将被拦截(只有正常ip用户才能访问)。例如)您希望允许使用VPN的用户访问您的网站前台，您可以启用自定义规则并勾选VPN连接选项。如有不明白的地方，请保持当前设置不变。</p>
              </div>

              <el-card class="rules-card" shadow="never">
                <div class="rules-container">
                  <el-checkbox-group v-model="antiRedForm.rules" class="rules-checkbox-group">
                    <div class="rules-column">
                      <el-checkbox label="代理服务器">代理服务器</el-checkbox>
                      <el-checkbox label="VPN连接">VPN连接</el-checkbox>
                      <el-checkbox label="匿名网络">匿名网络</el-checkbox>
                      <el-checkbox label="滥用者">滥用者</el-checkbox>
                      <el-checkbox label="攻击者">攻击者</el-checkbox>
                    </div>
                    <div class="rules-column">
                      <el-checkbox label="虚假IP">虚假IP</el-checkbox>
                      <el-checkbox label="云服务提供商">云服务提供商</el-checkbox>
                      <el-checkbox label="中继服务器">中继服务器</el-checkbox>
                      <el-checkbox label="Tor匿名网络连接">Tor匿名网络连接</el-checkbox>
                      <el-checkbox label="Tor网络出口节点">Tor网络出口节点</el-checkbox>
                      <el-checkbox label="不安全IP">不安全IP</el-checkbox>
                    </div>
                  </el-checkbox-group>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>

        <!-- 后台设置 -->
        <div v-show="activeTab === 'backend'" class="tab-pane-content">
          <el-row :gutter="40">
            <el-col :span="12" class="config-section">
              <div class="section-title">模式设置</div>
              <div class="mode-description">
                <p>3D验证/无人值守(2D验证)模式切换，开启无人值守后用户输入完卡号点击提交将自动跳转完成。</p>
                <p>无人值守模式下，系统可以在后台关闭时正常运行，无需保持浏览器后台持续开启。</p>
              </div>

              <el-form :model="backendForm" label-width="120px" size="small" class="config-form">
                <el-form-item label="模式设置">
                  <el-radio-group v-model="backendForm.modeSetting">
                    <el-radio label="3d">3D验证</el-radio>
                    <el-radio label="nocard">无卡</el-radio>
                    <el-radio label="emptycard">空卡</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-form>
            </el-col>

            <el-col :span="12" class="config-section">
              <div class="section-title">过滤设置</div>
              <div class="filter-description">
                <p>按卡类型拒绝Credit信用卡/Debit借记卡(还在测试阶段，没特别需求可以先关闭)</p>
              </div>

              <el-form :model="backendForm" label-width="120px" size="small" class="config-form">
                <el-form-item label="按卡类型拒绝">
                  <el-switch
                    v-model="backendForm.dropCardType"
                    active-text="开启"
                    inactive-text="关闭"
                    active-value="on"
                    inactive-value="off"
                  ></el-switch>
                </el-form-item>

                <el-form-item label="拒绝C卡文案">
                  <el-input
                    v-model="backendForm.dropCardCText"
                    placeholder="不设置将使用默认值"
                  ></el-input>
                </el-form-item>

                <el-form-item label="拒绝D卡文案">
                  <el-input
                    v-model="backendForm.dropCardDText"
                    placeholder="不设置将使用默认值"
                  ></el-input>
                </el-form-item>
              </el-form>
            </el-col>

            <!-- 其他设置 -->
            <el-col :span="24" class="config-section other-settings">
              <div class="section-title">其他设置</div>
              <div class="other-settings-container">
                <el-form :model="backendForm" size="small" inline>
                  <el-form-item>
                    <el-checkbox v-model="backendForm.showSourceNameDomain">显示源码名称和域名</el-checkbox>
                  </el-form-item>
                  <el-form-item>
                    <el-checkbox v-model="backendForm.showBinInfo">显示卡头BIN信息</el-checkbox>
                  </el-form-item>
                  <el-form-item>
                    <el-checkbox v-model="backendForm.showClientNamePassword">显示客户名称和密码</el-checkbox>
                  </el-form-item>
                </el-form>
              </div>
            </el-col>
          </el-row>
        </div>

        <!-- 卡头设置 -->
        <div v-show="activeTab === 'cardHead'" class="tab-pane-content">
          <el-row :gutter="40">
            <el-col :span="12" class="config-section">
              <div class="section-title">卡头颜色配置</div>
              <div class="card-head-description">
                <p>设置自动拒绝的卡头，和需要高亮的卡头以及颜色</p>
              </div>

              <el-form :model="cardHeadForm" label-width="120px" size="small" class="config-form">
                <el-form-item label="自动拒绝的卡头">
                  <div class="form-tip">不显示在访问控制中</div>
                  <el-input
                    type="textarea"
                    :rows="4"
                    v-model="cardHeadForm.rejectHeads"
                    placeholder="例如：440333|440444 不要手动换行"
                    class="head-textarea"
                  ></el-input>
                </el-form-item>

                <el-form-item label="高亮的卡头1">
                  <el-input
                    type="textarea"
                    :rows="4"
                    v-model="cardHeadForm.highlightHeads1"
                    placeholder="例如：440333|440444 不要手动换行"
                    class="head-textarea"
                  ></el-input>
                </el-form-item>

                <div class="section-title" style="margin-top: 30px; margin-bottom: 15px;">简单版导入导出</div>
                <el-form-item label="导入">
                  <el-input
                    type="textarea"
                    :rows="3"
                    v-model="cardHeadForm.importData"
                    placeholder="导入数据"
                    class="import-export-textarea"
                  ></el-input>
                </el-form-item>
                <el-form-item label="导出">
                  <el-input
                    type="textarea"
                    :rows="3"
                    v-model="cardHeadForm.exportData"
                    placeholder="导出数据"
                    readonly
                    class="import-export-textarea"
                  ></el-input>
                </el-form-item>
              </el-form>
            </el-col>

            <el-col :span="12" class="config-section">
              <div class="section-title">卡头备注</div>
              <div class="card-remark-description">
                <p>为不同的卡头设置备注PS:格式是515307|US|打C,或者440333|440334|440335|US|打A通道前面是卡头后面两个是备注</p>
              </div>

              <el-form :model="cardHeadForm" label-width="120px" size="small" class="config-form">
                <el-form-item label="卡头备注1">
                  <el-input
                    type="textarea"
                    :rows="8"
                    v-model="cardHeadForm.remark1"
                    placeholder="例如：440333|US|打A通道,或者440333|440334|440335|US|打A通道"
                    class="remark-textarea"
                  ></el-input>
                </el-form-item>
              </el-form>
            </el-col>
          </el-row>
        </div>

        <!-- TG通知/数据备份 -->
        <div v-show="activeTab === 'tgBackup'" class="tab-pane-content">
          <div class="empty-tab">
            <i class="el-icon-setting empty-icon"></i>
            <p>TG通知/数据备份功能开发中</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部操作按钮 -->
    <div class="bottom-actions">
      <el-button type="primary" size="small" @click="handleConfirm">确认</el-button>
      <el-button size="small" @click="handleReset">重置</el-button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'SystemConfig',
  data() {
    return {
      activeTab: 'antiRed',
      apiCredits: 97695, // API剩余积分

      // 防红配置表单
      antiRedForm: {
        apiKeys: 'ira_ZNWEGg4SHGXrsE8gAJlPRGRSMJp4zx0dfq2s',
        redirectUrl: 'https://www.amazon.co.jp/',
        useCustomRules: true,
        rules: [
          '代理服务器',
          'VPN连接',
          '匿名网络',
          '滥用者',
          '攻击者',
          '虚假IP',
          '云服务提供商',
          '中继服务器',
          'Tor匿名网络连接',
          'Tor网络出口节点',
          '不安全IP'
        ]
      },

      // 后台设置表单
      backendForm: {
        modeSetting: '3d',
        dropCardType: 'off',
        dropCardCText: '',
        dropCardDText: '',
        showSourceNameDomain: true,
        showBinInfo: true,
        showClientNamePassword: true
      },

      // 卡头设置表单
      cardHeadForm: {
        rejectHeads: '440331440444',
        highlightHeads1: '',
        importData: '',
        exportData: '导出的数据将在这里显示',
        remark1: '440331440335|JSTA备注/440331440335|JSTA备注'
      }
    };
  },
  methods: {
    handleTabClick(tab) {
      // Tab切换处理
      // console.log('切换到:', tab.name);
    },

    // 复制API Key
    copyApiKey() {
      if (!this.antiRedForm.apiKeys) {
        this.$message.warning('没有API Key可复制');
        return;
      }

      navigator.clipboard.writeText(this.antiRedForm.apiKeys)
        .then(() => {
          this.$message.success('API Key已复制到剪贴板');
        })
        .catch(err => {
          console.error('复制失败:', err);
          this.$message.error('复制失败');
        });
    },

    // 确认保存
    handleConfirm() {
      let configName = '';
      let formData = {};

      switch (this.activeTab) {
        case 'antiRed':
          configName = '防红配置';
          formData = this.antiRedForm;
          break;
        case 'backend':
          configName = '后台设置';
          formData = this.backendForm;
          break;
        case 'cardHead':
          configName = '卡头设置';
          formData = this.cardHeadForm;
          break;
        case 'tgBackup':
          this.$message.warning('TG通知/数据备份功能尚未配置，无法保存！');
          return;
      }

      // console.log(`保存 ${configName}:`, formData);
      this.$message.success(`${configName} 保存成功！`);

      // 这里可以添加API调用
      // this.$api.saveConfig({ tab: this.activeTab, data: formData });
    },

    // 重置当前配置
    handleReset() {
      this.$confirm(`确定要重置${this.getCurrentTabName()}的配置吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        const initialData = this.$options.data.call(this);

        switch (this.activeTab) {
          case 'antiRed':
            this.antiRedForm = { ...initialData.antiRedForm };
            break;
          case 'backend':
            this.backendForm = { ...initialData.backendForm };
            break;
          case 'cardHead':
            this.cardHeadForm = { ...initialData.cardHeadForm };
            break;
        }

        this.$message.success('重置成功');
      }).catch(() => {});
    },

    // 获取当前Tab的名称
    getCurrentTabName() {
      const tabNames = {
        antiRed: '防红配置',
        backend: '后台设置',
        cardHead: '卡头设置',
        tgBackup: 'TG通知/数据备份'
      };
      return tabNames[this.activeTab] || '当前';
    }
  }
};
</script>

<style lang="scss" scoped>
.system-config-page {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 84px);
  box-sizing: border-box;
}

.page-tabs-container {
  background-color: #ffffff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  overflow: hidden;

  ::v-deep .el-tabs__header {
    margin-bottom: 0;
    background-color: #f8f9fa;
    padding: 0 0;

    .el-tabs__nav {
      border: none;
    }

    .el-tabs__item {
      height: 40px;
      line-height: 40px;
      padding: 0 20px;
      border-radius: 4px 4px 0 0;
      border: 1px solid transparent;

      &.is-active {
        background-color: #ffffff;
        border-color: #dcdfe6;
        border-bottom-color: transparent;
      }
    }
  }
}

.config-content {
  padding: 20px;
  min-height: 500px;
}

.tab-pane-content {
  .config-section {
    padding: 0 10px;

    .section-title {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 15px;
      padding-bottom: 10px;
      border-bottom: 1px solid #ebeef5;
    }
  }
}

// 防红配置样式
.api-tip {
  background-color: #f0f9ff;
  border: 1px solid #c6e2ff;
  border-radius: 4px;
  padding: 12px 15px;
  margin-bottom: 20px;
  font-size: 13px;
  color: #606266;

  a {
    color: #409eff;
    text-decoration: none;
    margin: 0 4px;

    &:hover {
      text-decoration: underline;
    }
  }
}

.api-key-info {
  margin-bottom: 8px;

  .remaining-credits {
    font-size: 12px;
    color: #67c23a;
    font-weight: 500;
  }
}

.api-input {
  ::v-deep .el-input-group__append {
    background-color: #409eff;
    border-color: #409eff;
    color: white;

    .el-button {
      color: white;
      padding: 0 12px;

      &:hover {
        background-color: #66b1ff;
      }
    }
  }
}

.custom-rule-section {
  display: flex;
  align-items: center;
  margin-bottom: 15px;

  .custom-rule-switch {
    ::v-deep .el-switch__label {
      font-size: 14px;
      color: #606266;
    }

    ::v-deep .el-switch__label.is-active {
      color: #409eff;
    }
  }

  .rule-tip {
    font-size: 12px;
    color: #909399;
    margin-left: 15px;
    margin-bottom: 0;
  }
}

.rule-description {
  background-color: #f8f9fa;
  border-left: 4px solid #e6a23c;
  padding: 12px 15px;
  margin-bottom: 20px;
  border-radius: 0 4px 4px 0;

  p {
    margin: 0;
    font-size: 13px;
    color: #606266;
    line-height: 1.5;
  }
}

.rules-card {
  border: 1px solid #ebeef5;
  border-radius: 6px;

  .rules-container {
    padding: 15px;
  }

  .rules-checkbox-group {
    display: flex;
    gap: 30px;

    .rules-column {
      display: flex;
      flex-direction: column;
      gap: 12px;

      ::v-deep .el-checkbox {
        margin-right: 0;

        .el-checkbox__label {
          font-size: 13px;
          color: #606266;
        }
      }
    }
  }
}

// 后台设置样式
.mode-description,
.filter-description {
  background-color: #f8f9fa;
  padding: 12px 15px;
  margin-bottom: 20px;
  border-radius: 4px;

  p {
    margin: 5px 0;
    font-size: 13px;
    color: #606266;
    line-height: 1.5;
  }
}

.config-form {
  ::v-deep .el-form-item {
    margin-bottom: 20px;

    &.is-error {
      .el-form-item__error {
        padding-top: 4px;
      }
    }
  }

  ::v-deep .el-form-item__label {
    font-size: 13px;
    color: #606266;
  }
}

.other-settings {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;

  .other-settings-container {
    background-color: #f8f9fa;
    padding: 20px;
    border-radius: 6px;

    ::v-deep .el-form-item {
      margin-bottom: 0;
      margin-right: 30px;

      &:last-child {
        margin-right: 0;
      }
    }

    ::v-deep .el-checkbox__label {
      font-size: 13px;
      color: #606266;
    }
  }
}

// 卡头设置样式
.card-head-description,
.card-remark-description {
  background-color: #f8f9fa;
  padding: 12px 15px;
  margin-bottom: 20px;
  border-radius: 4px;

  p {
    margin: 0;
    font-size: 13px;
    color: #606266;
    line-height: 1.5;
  }
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.head-textarea,
.remark-textarea,
.import-export-textarea {
  ::v-deep .el-textarea__inner {
    font-family: 'Courier New', monospace;
    font-size: 13px;
  }
}

.import-export-textarea {
  ::v-deep .el-textarea__inner {
    background-color: #f8f9fa;

    &:readonly {
      color: #909399;
    }
  }
}

// 空标签页样式
.empty-tab {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  color: #c0c4cc;

  .empty-icon {
    font-size: 60px;
    margin-bottom: 20px;
  }

  p {
    margin: 0;
    font-size: 16px;
  }
}

// 底部操作按钮
.bottom-actions {
  margin-top: 20px;
  padding: 20px;
  background-color: #ffffff;
  border-radius: 8px;
  text-align: right;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);

  .el-button {
    width: 100px;

    + .el-button {
      margin-left: 15px;
    }
  }
}

// 响应式调整
@media (max-width: 768px) {
  .system-config-page {
    padding: 10px;
  }

  .page-tabs-container {
    ::v-deep .el-tabs__item {
      padding: 0 0;
      font-size: 13px;
    }
  }

  .config-content {
    padding: 15px 10px;
  }

  .other-settings-container {
    ::v-deep .el-form-item {
      margin-right: 15px;
    }
  }
}
</style>

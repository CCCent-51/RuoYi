<template>
  <div class="system-config-page">

    <div class="page-tabs-container">
      <el-tabs v-model="activeTab" type="card" @tab-click="handleTabClick">
        <el-tab-pane label="防红配置" name="antiRed"></el-tab-pane>
        <el-tab-pane label="后台设置" name="backend"></el-tab-pane>
        <el-tab-pane label="卡头设置" name="cardHead"></el-tab-pane>
        <el-tab-pane label="TG通知/数据备份" name="tgBackup"></el-tab-pane>
      </el-tabs>

      <div class="config-content">

        <div v-show="activeTab === 'antiRed'" class="tab-pane-content">
          <el-row :gutter="40">
            <el-col :span="12" class="config-section">
              <div class="section-title">参数配置</div>
              <el-form :model="antiRedForm" label-width="120px" size="small">

                <el-form-item label-width="0">
                  <p class="form-tip">
                    引用：<a href="https://dash.ipregistry.co/signup" target="_blank">https://dash.ipregistry.co/signup</a> 申请免费 API 密匙
                  </p>
                </el-form-item>

                <el-form-item label="API Keys">
                  <el-input v-model="antiRedForm.apiKeys" type="password" placeholder="密钥: 97695"></el-input>
                  <p class="form-tip">
                    (注意: 默认情况下, 所有使用以下同域名访问的用户都被标记为正常用户, 例如: 恶意客户端绕开防红的网站地址, 您可以自定义防红规则绕开 VPN 违规连接, 避免不明白的用户, 请谨慎设置不要随便勾选。)
                  </p>
                </el-form-item>

                <el-form-item label="绕红后的跳转地址">
                  <el-input v-model="antiRedForm.redirectUrl" placeholder="https://www.amazon.co.jp/"></el-input>
                </el-form-item>
              </el-form>
            </el-col>

            <el-col :span="12" class="config-section">
              <div class="section-title">防红规则</div>

              <div class="custom-rule-switch">
                <el-switch
                  v-model="antiRedForm.useCustomRules"
                  active-text="自定义防红规则"
                ></el-switch>
                <p class="tip-text-small">
                  使用自定义规则需配置 API Keys
                </p>
              </div>

              <el-card shadow="never" class="rules-card">
                <div slot="header" class="rules-header">
                  <span>勾选以下选项，匹配项将强制跳转至绕红跳转地址：</span>
                </div>
                <el-checkbox-group v-model="antiRedForm.rules" class="rules-checkbox-group">
                  <el-row :gutter="20">
                    <el-col :span="12">
                      <el-checkbox label="代理服务器">代理服务器</el-checkbox>
                      <el-checkbox label="VPN连接">VPN连接</el-checkbox>
                      <el-checkbox label="跳板服务器">跳板服务器</el-checkbox>
                      <el-checkbox label="Tor网络匿名">Tor网络匿名</el-checkbox>
                    </el-col>
                    <el-col :span="12">
                      <el-checkbox label="匿名网络">匿名网络</el-checkbox>
                      <el-checkbox label="恶意者">恶意者</el-checkbox>
                      <el-checkbox label="恶意域名">恶意域名</el-checkbox>
                      <el-checkbox label="Tor网络出口节点">Tor网络出口节点</el-checkbox>
                    </el-col>
                    <el-col :span="12">
                      <el-checkbox label="爬虫">爬虫</el-checkbox>
                      <el-checkbox label="攻击者">攻击者</el-checkbox>
                      <el-checkbox label="匿名IP">匿名IP</el-checkbox>
                      <el-checkbox label="不安全IP">不安全IP</el-checkbox>
                    </el-col>
                  </el-row>
                </el-checkbox-group>
              </el-card>
            </el-col>
          </el-row>
        </div>

        <div v-show="activeTab === 'backend'" class="tab-pane-content">
          <el-row :gutter="40">
            <el-col :span="12" class="config-section">
              <div class="section-title">模式设置</div>
              <p class="section-tip">
                3D验证/无信用卡/无空卡自动切换，开启后用户输入无卡头卡号点提交将自动跳转完成。
                <br>
                无卡/空卡模式下，系统可以点击后台同步运行，无须保持浏览器开启运行。
              </p>

              <el-form :model="backendForm" label-width="120px" size="small">
                <el-form-item label="模式设置">
                  <el-select v-model="backendForm.modeSetting" style="width: 100%;">
                    <el-option label="3D验证" value="3d"></el-option>
                    <el-option label="无卡" value="nocard"></el-option>
                    <el-option label="空卡" value="emptycard"></el-option>
                  </el-select>
                </el-form-item>
              </el-form>

              <div class="section-title" style="margin-top: 30px;">其他设置</div>
              <el-form :model="backendForm" label-width="150px" size="small">
                <el-form-item label="显示源码名称和域名" style="margin-bottom: 0;">
                  <el-switch v-model="backendForm.showSourceNameDomain"></el-switch>
                </el-form-item>
                <el-form-item label="显示卡头BIN信息" style="margin-bottom: 0;">
                  <el-switch v-model="backendForm.showBinInfo"></el-switch>
                </el-form-item>
                <el-form-item label="显示客户名称和密码">
                  <el-switch v-model="backendForm.showClientNamePassword"></el-switch>
                </el-form-item>
              </el-form>
            </el-col>

            <el-col :span="12" class="config-section">
              <div class="section-title">过滤设置</div>
              <p class="section-tip">
                掉卡类型Credit/掉卡Debit标记卡 (还在测试阶段, 强烈要求可以先关闭)
              </p>

              <el-form :model="backendForm" label-width="100px" size="small">
                <el-form-item label="掉卡类型筛选">
                  <el-select v-model="backendForm.dropCardType" style="width: 100%;">
                    <el-option label="关闭" value="off"></el-option>
                    <el-option label="开启" value="on"></el-option>
                  </el-select>
                </el-form-item>

                <el-form-item label="掉包C卡文案">
                  <el-input v-model="backendForm.dropCardCText" placeholder="不设置则使用默认文案"></el-input>
                </el-form-item>

                <el-form-item label="掉包D卡文案">
                  <el-input v-model="backendForm.dropCardDText" placeholder="不设置则使用默认文案"></el-input>
                </el-form-item>
              </el-form>
            </el-col>
          </el-row>
        </div>

        <div v-show="activeTab === 'cardHead'" class="tab-pane-content">
          <el-row :gutter="40">
            <el-col :span="12" class="config-section">
              <div class="section-title">卡头颜色配置</div>
              <p class="section-tip">
                设置自动拒绝的卡头，和需要高亮的卡头以及颜色
              </p>

              <el-form :model="cardHeadForm" label-width="100px" size="small">
                <el-form-item label-width="0" style="margin-bottom: 20px;">
                  <el-switch
                    v-model="cardHeadForm.autoReject"
                    active-text="自动拒绝的卡头"
                    inactive-text="不要在控制台中"
                  ></el-switch>
                </el-form-item>

                <el-form-item label-width="0">
                  <el-input
                    type="textarea"
                    :rows="5"
                    v-model="cardHeadForm.rejectHeads"
                    placeholder="例如: 440331440444 不要手动进行"
                  ></el-input>
                  <p class="form-tip">自动拒绝的卡头</p>
                </el-form-item>

                <el-form-item label="高亮的卡头 1">
                  <el-input
                    type="textarea"
                    :rows="3"
                    v-model="cardHeadForm.highlightHeads1"
                    placeholder="例如: 440331440444 不要手动进行"
                  ></el-input>
                </el-form-item>
              </el-form>

              <div class="section-title" style="margin-top: 30px;">简单导入导出</div>
              <el-form :model="cardHeadForm" label-width="100px" size="small">
                <el-form-item label="导入" style="margin-bottom: 10px;">
                  <el-input type="textarea" :rows="3" v-model="cardHeadForm.importData"></el-input>
                </el-form-item>
                <el-form-item label="导出">
                  <el-input type="textarea" :rows="3" v-model="cardHeadForm.exportData"></el-input>
                </el-form-item>
              </el-form>
            </el-col>

            <el-col :span="12" class="config-section">
              <div class="section-title">卡头备注</div>
              <p class="section-tip">
                为不同的卡头设置备注. 格式: 515307|JSTC, 接着440331440334|JSTA备注
                <br>
                新增卡头后面两个备注会
              </p>
              <el-form :model="cardHeadForm" label-width="80px" size="small">
                <el-form-item label="卡头备注 1">
                  <el-input
                    type="textarea"
                    :rows="12"
                    v-model="cardHeadForm.remark1"
                    placeholder="例如: 440338|JSTA备注/440331440335|JSTA备注"
                  ></el-input>
                </el-form-item>
              </el-form>
            </el-col>
          </el-row>
        </div>

        <div v-show="activeTab === 'tgBackup'" class="tab-pane-content">
          <el-empty description="TG通知/数据备份配置区域"></el-empty>
        </div>
      </div>
    </div>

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

      // --- 1. 防红配置 Form ---
      antiRedForm: {
        apiKeys: 'ita_ZNWE4i94shZ0XoE6gXJPRGSM4p4xn0dx2s',
        redirectUrl: 'https://www.amazon.co.jp/',
        useCustomRules: true,
        rules: [
          '代理服务器',
          'VPN连接',
          '恶意域名',
          '攻击者',
          '匿名IP',
          '不安全IP'
        ]
      },

      // --- 2. 后台设置 Form ---
      backendForm: {
        modeSetting: '3d', // 3D验证
        dropCardType: 'off', // 掉卡类型筛选
        dropCardCText: '',
        dropCardDText: '',
        showSourceNameDomain: true,
        showBinInfo: false,
        showClientNamePassword: true
      },

      // --- 3. 卡头设置 Form ---
      cardHeadForm: {
        autoReject: true,
        rejectHeads: '440331440444',
        highlightHeads1: '',
        importData: '',
        exportData: '',
        remark1: '440338|JSTA备注/440331440335|JSTA备注'
      }

      // --- 4. TG通知/数据备份 Form (暂无，需要时添加) ---
    };
  },
  methods: {
    handleTabClick(tab) {
      // 切换 Tab 时不需要额外操作，v-show 会自动处理
      // console.log('切换到:', tab.name);
    },

    // 底部确认按钮，根据当前 Tab 决定保存哪个表单
    handleConfirm() {
      let formData;
      let configName;

      switch (this.activeTab) {
        case 'antiRed':
          formData = this.antiRedForm;
          configName = '防红配置';
          break;
        case 'backend':
          formData = this.backendForm;
          configName = '后台设置';
          break;
        case 'cardHead':
          formData = this.cardHeadForm;
          configName = '卡头设置';
          break;
        case 'tgBackup':
          this.$message.warning('TG通知/数据备份功能尚未配置，无法保存！');
          return;
        default:
          return;
      }

      // console.log(`保存 ${configName}:`, formData);
      this.$message.success(`${configName} 已成功保存！`);
      // 实际：调用 API 提交数据
    },

    // 底部重置按钮
    handleReset() {
      this.$confirm('确定重置当前 Tab 的配置项为默认值吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 获取组件初始 data 的方法
        const initialData = this.$options.data();

        switch (this.activeTab) {
          case 'antiRed':
            // 使用深拷贝重置当前 Tab 的数据
            this.antiRedForm = JSON.parse(JSON.stringify(initialData.antiRedForm));
            break;
          case 'backend':
            this.backendForm = JSON.parse(JSON.stringify(initialData.backendForm));
            break;
          case 'cardHead':
            this.cardHeadForm = JSON.parse(JSON.stringify(initialData.cardHeadForm));
            break;
          case 'tgBackup':
            // 如果有 tgBackupForm，则在这里重置
            break;
        }
        this.$message.info(`${this.activeTab} 配置已重置。`);
      }).catch(() => {});
    }
  }
};
</script>

<style lang="scss" scoped>
.system-config-page {
  padding: 20px;
  background-color: #f0f2f5;
  min-height: 100vh;
  box-sizing: border-box;
}

.page-tabs-container {
  background-color: #ffffff;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);

  ::v-deep .el-tabs__header {
    margin-bottom: 0;
  }
  ::v-deep .el-tabs__nav-wrap::after {
    background-color: transparent;
  }
}

.config-content {
  padding: 20px 0;
  min-height: 400px; /* 确保内容区有最小高度 */
}

.tab-pane-content {
  padding: 10px 0;
}

.config-section {
  padding: 0 10px;

  .section-title {
    font-size: 16px;
    font-weight: bold;
    margin-bottom: 20px;
    border-left: 4px solid #409EFF;
    padding-left: 10px;
    color: #303133;
  }
  .section-tip {
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
    margin-bottom: 20px;
  }
}

// 通用提示文本
.form-tip {
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
  margin-top: 5px;
  margin-bottom: 10px;
  a {
    color: #409EFF;
    text-decoration: none;
  }
}

/* --- 防红配置 样式 (antiRed) --- */
.custom-rule-switch {
  display: flex;
  align-items: center;
  margin-bottom: 20px;

  .tip-text-small {
    font-size: 12px;
    color: #909399;
    margin-left: 15px;
  }
}

.rules-card {
  .rules-header {
    font-size: 14px;
    color: #303133;
  }
}

.rules-checkbox-group {
  padding: 0 10px;

  .el-col {
    padding-top: 10px;
  }

  .el-checkbox {
    display: block;
    margin-bottom: 10px;
    margin-right: 0;
  }
}

/* --- 后台设置 样式 (backend) --- */
.backend-form {
  // 确保其他设置的开关对齐
  .el-form-item {
    ::v-deep .el-form-item__content {
      line-height: 1;
    }
  }
}


/* --- 卡头设置 样式 (cardHead) --- */
.card-head-config {
  // 样式调整，保持简洁
}


// 底部操作按钮
.bottom-actions {
  margin-top: 20px;
  padding: 15px 20px;
  background-color: #ffffff;
  border-top: 1px solid #EBEEF5;
  border-radius: 4px;
  text-align: right;
  box-shadow: 0 -2px 4px rgba(0, 0, 0, 0.03);
}
</style>

<template>
  <div class="system-config-page">
    <div class="main-content">
      <div class="nav-white-wrapper">
        <el-tabs v-model="activeTab" class="light-neon-tabs">
          <el-tab-pane name="antiRed">
            <span slot="label"><i class="el-icon-lock"></i> 防红配置</span>
          </el-tab-pane>
          <el-tab-pane name="backend">
            <span slot="label"><i class="el-icon-monitor"></i> 后台设置</span>
          </el-tab-pane>
          <el-tab-pane name="cardHead">
            <span slot="label"><i class="el-icon-bank-card"></i> 卡头设置</span>
          </el-tab-pane>
          <el-tab-pane name="tgBackup">
            <span slot="label"><i class="el-icon-message"></i> TG通知/数据备份</span>
          </el-tab-pane>
        </el-tabs>
      </div>

      <div class="config-body anim-fade-in">

        <div v-show="activeTab === 'antiRed'" class="tab-content">
          <el-row :gutter="25">
            <el-col :span="12">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-cpu"></i> 参数配置</div>
                <div class="notice-bar-light">
                  <span>访问 <a href="https://dashboard.ipregistry.co/signin" target="_blank">ipregistry.co</a> 申请免费密钥</span>
                  <i class="el-icon-right"></i>
                </div>
                <el-form label-position="top" size="small">
                  <el-form-item label="API Keys (当前剩余积分: 99894)" class="heavy-label">
                    <el-input v-model="antiRedForm.apiKeys" class="focus-neon-input" placeholder="ira_..."></el-input>
                  </el-form-item>
                  <el-form-item label="拦截后的跳转地址" class="heavy-label">
                    <el-input v-model="antiRedForm.redirectUrl" class="focus-neon-input" placeholder="https://www.amazon.co.jp/"></el-input>
                  </el-form-item>
                </el-form>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-aim"></i> 防红规则</div>
                <div class="switch-area-light">
                  <span class="main-label">自定义-防红规则</span>
                  <el-switch v-model="antiRedForm.useCustomRules" active-color="#409EFF"></el-switch>
                  <span class="sub-tip">开启自定义需先配置API Keys</span>
                </div>
                <div class="rule-hint-box">
                  "请注意：默认情况下，所有使用以下网络访问的访客都将被拦截(只有正常ip用户才能访问)。"
                </div>
                <div class="grid-checkbox-light">
                  <el-checkbox-group v-model="antiRedForm.rules">
                    <el-checkbox v-for="r in rulesList" :key="r" :label="r">{{ r }}</el-checkbox>
                  </el-checkbox-group>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>

        <div v-show="activeTab === 'backend'" class="tab-content">
          <el-row :gutter="25">
            <el-col :span="12">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-setting"></i> 模式设置</div>
                <div class="info-bubble-light">
                  3D验证/无人值守(2D验证)模式切换。
                  <p class="highlight-text">无人值守模式下，系统可以在后台关闭时正常运行。</p>
                </div>
                <el-form label-position="top" size="small">
                  <el-form-item label="核心模式选择" class="heavy-label">
                    <el-select v-model="backendForm.modeSetting" class="focus-neon-input" style="width:100%">
                      <el-option label="3D验证" value="3d"></el-option>
                      <el-option label="无人值守" value="auto"></el-option>
                    </el-select>
                  </el-form-item>
                </el-form>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-finished"></i> 过滤设置</div>
                <div class="info-bubble-light">按卡类型拒绝 (Credit/Debit) - <span style="color:#909399">测试阶段</span></div>
                <el-form label-position="top" size="small">
                  <el-form-item label="自动拒绝策略" class="heavy-label">
                    <el-select v-model="backendForm.dropCardType" class="focus-neon-input" style="width:100%">
                      <el-option label="关闭所有过滤" value="off"></el-option>
                      <el-option label="拒绝所有信用卡 (Credit)" value="credit"></el-option>
                    </el-select>
                  </el-form-item>
                  <el-row :gutter="10">
                    <el-col :span="12"><el-input v-model="backendForm.dropCardCText" placeholder="自定义拒绝C卡文案" class="focus-neon-input"></el-input></el-col>
                    <el-col :span="12"><el-input v-model="backendForm.dropCardDText" placeholder="自定义拒绝D卡文案" class="focus-neon-input"></el-input></el-col>
                  </el-row>
                </el-form>
              </div>
            </el-col>
            <el-col :span="24">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-view"></i> 全局视图显示</div>
                <div class="switch-group-light">
                  <div class="s-item"><span>源码标识与域名</span><el-switch v-model="backendForm.showSourceNameDomain"></el-switch></div>
                  <div class="s-item"><span>卡头BIN实时数据</span><el-switch v-model="backendForm.showBinInfo"></el-switch></div>
                  <div class="s-item"><span>用户敏感隐私信息</span><el-switch v-model="backendForm.showClientNamePassword"></el-switch></div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>

        <div v-show="activeTab === 'cardHead'" class="tab-content">
          <el-row :gutter="25">
            <el-col :span="12">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-brush"></i> 卡头视觉策略</div>
                <el-form label-position="top" size="small">
                  <el-form-item class="heavy-label">
                    <div slot="label" class="label-flex">
                      自动拒绝的卡头 <el-checkbox v-model="cardHeadForm.hideInControl" style="margin-left:12px">不显示在访问控制中</el-checkbox>
                    </div>
                    <el-input type="textarea" :rows="4" v-model="cardHeadForm.rejectHeads" class="focus-neon-textarea" placeholder="输入卡头，例如：440333|440444"></el-input>
                  </el-form-item>
                  <el-form-item class="heavy-label">
                    <div slot="label" class="label-flex">
                      高亮的卡头1 <el-button type="text" icon="el-icon-circle-plus-outline" style="padding:0;margin-left:8px"></el-button>
                    </div>
                    <el-input type="textarea" :rows="4" v-model="cardHeadForm.highlightHeads1" class="focus-neon-textarea" placeholder="高亮显示的卡头"></el-input>
                  </el-form-item>
                </el-form>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-edit"></i> 智能备注矩阵</div>
                <el-form label-position="top" size="small">
                  <el-form-item class="heavy-label">
                    <div slot="label" class="label-flex">卡头备注列表 <el-button type="text" icon="el-icon-circle-plus-outline" style="padding:0;margin-left:8px"></el-button></div>
                    <el-input type="textarea" :rows="11" v-model="cardHeadForm.remark1" class="focus-neon-textarea code-style" placeholder="格式：515307|US|备注内容"></el-input>
                  </el-form-item>
                </el-form>
              </div>
            </el-col>
            <el-col :span="24">
              <div class="white-floating-card">
                <div class="card-header">数据交换中心</div>
                <div class="io-action-bar">
                  <el-button size="mini" icon="el-icon-download">导入配置</el-button>
                  <el-button size="mini" icon="el-icon-upload2">导出配置</el-button>
                </div>
                <el-input type="textarea" :rows="3" v-model="cardHeadForm.ioData" class="focus-neon-textarea" style="margin-top:10px" placeholder="导入/导出数据流..."></el-input>
              </div>
            </el-col>
          </el-row>
        </div>

        <div v-show="activeTab === 'tgBackup'" class="tab-content">
          <el-row :gutter="25">
            <el-col :span="12">
              <div class="white-floating-card">
                <div class="card-header">Telegram 通讯链路 <span class="header-warn">连接异常请检查访问日志</span></div>
                <el-form label-position="top" size="small">
                  <el-form-item label="Bot Token" class="heavy-label"><el-input v-model="tgForm.token" class="focus-neon-input"></el-input></el-form-item>
                  <el-form-item label="Target Chat ID" class="heavy-label"><el-input v-model="tgForm.userId" class="focus-neon-input"></el-input></el-form-item>
                </el-form>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="white-floating-card">
                <div class="card-header">实时推送订阅</div>
                <div class="light-event-list">
                  <div class="l-item" v-for="(v, k) in tgEvents" :key="k">
                    <span class="l-text">{{ v }}</span>
                    <el-switch v-model="tgForm[k]" active-color="#409EFF"></el-switch>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </div>

      <div class="sticky-action-bar">
        <el-button type="primary" class="modern-save-btn" @click="save">保存并应用全局配置</el-button>
        <el-button class="modern-reset-btn" @click="reset">重置更改</el-button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      activeTab: 'antiRed',
      rulesList: ['代理服务器', 'VPN连接', '匿名网络', '滥用者', '攻击者', '虚假IP', '云服务提供商', '中继服务器', 'Tor匿名网络连接', 'Tor网络出口节点', '不安全IP'],
      tgEvents: { notifyHome: '用户进入首页', notifyLogin: '提交登录行为', notifyCard: '提交卡片行为', notifyCode: '提交验证码行为', notifyJump: '跳转完成通知' },
      antiRedForm: { apiKeys: 'ira_5nUzhLVANh9waQk3KWQpmskUKHQ5ZX48oeBv', redirectUrl: 'https://www.amazon.co.jp/', useCustomRules: true, rules: [] },
      backendForm: { modeSetting: '3d', dropCardType: 'off', dropCardCText: '', dropCardDText: '', showSourceNameDomain: true, showBinInfo: true, showClientNamePassword: true },
      cardHeadForm: { rejectHeads: '', highlightHeads1: '', remark1: '', hideInControl: true, ioData: '' },
      tgForm: { token: '', userId: '', notifyHome: false, notifyLogin: true, notifyCard: true, notifyCode: true, notifyJump: false }
    }
  },
  methods: {
    save() { this.$notify({ title: '配置成功', message: '所有更改已即时生效', type: 'success' }); },
    reset() { this.$message('已恢复至初始设置'); }
  }
}
</script>

<style lang="scss" scoped>
/* 1. 纯净背景与布局 */
.system-config-page {
  min-height: 100vh;
  background: #f0f2f5; /* 浅灰底色 */
  padding: 25px;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}

.main-content {
  max-width: 1400px;
  margin: 0 auto;
}

/* 2. 悬浮白卡片设计 */
.white-floating-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
  border: 1px solid #e8e8e8;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 12px 24px rgba(0, 0, 0, 0.08);
  }

  .card-header {
    font-size: 16px; font-weight: 700; color: #1f1f1f; margin-bottom: 20px;
    display: flex; align-items: center; gap: 8px;
    i { color: #409EFF; font-size: 18px; }
  }
}

/* 3. 科技交互逻辑 (白色版霓虹) */
::v-deep .focus-neon-input .el-input__inner,
::v-deep .focus-neon-textarea .el-textarea__inner {
  background: #fafafa !important;
  border: 1px solid #d9d9d9 !important;
  color: #262626 !important;
  border-radius: 8px;
  transition: all 0.2s ease;

  &:focus {
    background: #fff !important;
    border-color: #409EFF !important;
    box-shadow: 0 0 0 4px rgba(64, 158, 255, 0.15); /* 浅蓝色霓虹光晕 */
  }
}

/* 4. 样式细节优化 */
.nav-white-wrapper {
  background: #fff;
  border-radius: 12px;
  padding: 0 10px;
  border: 1px solid #e8e8e8;
  margin-bottom: 25px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.heavy-label ::v-deep .el-form-item__label {
  font-weight: 600; color: #434343; padding-bottom: 4px;
}

.notice-bar-light {
  background: #e6f7ff; border: 1px solid #91d5ff; color: #0050b3;
  padding: 10px 15px; border-radius: 8px; font-size: 13px; margin-bottom: 20px;
  display: flex; justify-content: space-between; align-items: center;
  a { font-weight: 600; color: #409EFF; }
}

.info-bubble-light {
  background: #f9f9f9; border-left: 4px solid #409EFF;
  padding: 12px 16px; border-radius: 4px; font-size: 13px; color: #595959; margin-bottom: 20px;
  .highlight-text { color: #d48806; font-weight: 600; margin-top: 5px; }
}

.rule-hint-box {
  background: #fff2e8; border: 1px dashed #ffbb96; color: #d4380d;
  padding: 12px; font-size: 12px; border-radius: 6px; margin-bottom: 15px; line-height: 1.6;
}

.switch-group-light {
  display: flex; gap: 40px;
  .s-item { display: flex; align-items: center; gap: 10px; font-size: 14px; color: #262626; font-weight: 500; }
}

.light-event-list {
  .l-item {
    display: flex; justify-content: space-between; align-items: center;
    padding: 14px 0; border-bottom: 1px solid #f0f0f0;
    &:last-child { border-bottom: none; }
    .l-text { font-size: 14px; color: #434343; }
  }
}

.sticky-action-bar {
  background: #fff; border: 1px solid #e8e8e8; border-radius: 12px;
  padding: 16px 24px; display: flex; gap: 16px; margin-top: 10px;
  box-shadow: 0 -4px 12px rgba(0,0,0,0.03);
  .modern-save-btn {
    background: #409EFF; border: none; padding: 12px 40px; border-radius: 8px; font-weight: 600;
    box-shadow: 0 4px 10px rgba(64, 158, 255, 0.3);
    &:hover { background: #66b1ff; }
  }
  .modern-reset-btn { border: 1px solid #d9d9d9; border-radius: 8px; color: #595959; }
}

.label-flex { display: flex; align-items: center; }
.code-style ::v-deep .el-textarea__inner { font-family: "Fira Code", monospace; font-size: 13px; }

.header-warn { font-size: 12px; font-weight: normal; color: #faad14; margin-left: 10px; }

.anim-fade-in { animation: fadeIn 0.4s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
</style>

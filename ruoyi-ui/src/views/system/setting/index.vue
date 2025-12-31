<template>
  <div class="system-config-page">
    <div class="minimal-bg"></div>

    <div class="main-content">
      <div class="nav-white-wrapper">
        <el-tabs v-model="activeTab" class="art-neon-tabs">
          <el-tab-pane name="antiRed">
            <span slot="label"><i class="el-icon-lock"></i> 防红安全配置</span>
          </el-tab-pane>
          <el-tab-pane name="backend">
            <span slot="label"><i class="el-icon-monitor"></i> 核心业务模式</span>
          </el-tab-pane>
          <el-tab-pane name="cardHead">
            <span slot="label"><i class="el-icon-bank-card"></i> 卡头识别策略</span>
          </el-tab-pane>
          <el-tab-pane name="tgBackup">
            <span slot="label"><i class="el-icon-message"></i> TG通知链路/备份</span>
          </el-tab-pane>
        </el-tabs>
      </div>

      <div class="config-body anim-fade-in">
        <!-- 防红安全配置 -->
        <div v-show="activeTab === 'antiRed'" class="tab-content">
          <el-row :gutter="24">
            <el-col :span="12">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-cpu"></i> 核心参数鉴权</div>
                <div class="notice-bar-light">
                  <span>访问 <a href="https://dashboard.ipregistry.co/signin" target="_blank">ipregistry.co</a> 获取安全密钥</span>
                  <i class="el-icon-right"></i>
                </div>
                <el-form label-position="top" size="medium">
                  <el-form-item label="API 安全密钥 (当前配额: 99894)" class="heavy-label">
                    <el-input v-model="antiRedForm.apiKeys" class="art-neon-input" placeholder="ira_..."></el-input>
                  </el-form-item>
                  <el-form-item label="拦截后的重定向地址" class="heavy-label">
                    <el-input v-model="antiRedForm.redirectUrl" class="art-neon-input" placeholder="https://www.amazon.co.jp/"></el-input>
                  </el-form-item>
                </el-form>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-aim"></i> 动态防御规则</div>
                <div class="switch-area-light">
                  <span class="main-label">开启自定义防红过滤</span>
                  <el-switch v-model="antiRedForm.useCustomRules" active-color="#3B82F6"></el-switch>
                </div>
                <div class="rule-hint-box">
                  安全策略：默认将拦截所有异常网络环境。仅允许真实物理 IP 的用户访问业务页面。
                </div>
                <div class="grid-checkbox-art">
                  <el-checkbox-group v-model="antiRedForm.rules">
                    <el-checkbox v-for="r in rulesList" :key="r" :label="r">{{ r }}</el-checkbox>
                  </el-checkbox-group>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>

        <!-- 核心业务模式 -->
        <div v-show="activeTab === 'backend'" class="tab-content">
          <el-row :gutter="24">
            <el-col :span="12">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-setting"></i> 系统运行模式</div>
                <div class="info-bubble-art">
                  <b>无人值守模式：</b>系统可在控制台离线状态下自动处理业务逻辑与捕获。
                </div>
                <el-form label-position="top">
                  <el-form-item label="核心拦截模式" class="heavy-label">
                    <el-select v-model="backendForm.modeSetting" class="art-neon-input" style="width:100%">
                      <el-option label="3D 强认证验证模式" value="3d"></el-option>
                      <el-option label="无人值守自动捕获模式" value="auto"></el-option>
                    </el-select>
                  </el-form-item>
                </el-form>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-finished"></i> 自动化过滤策略</div>
                <el-form label-position="top">
                  <el-form-item label="卡类型自动拒绝策略" class="heavy-label">
                    <el-select v-model="backendForm.dropCardType" class="art-neon-input" style="width:100%">
                      <el-option label="放行所有卡片" value="off"></el-option>
                      <el-option label="拒绝所有信用卡 (Credit)" value="credit"></el-option>
                    </el-select>
                  </el-form-item>
                  <el-row :gutter="10">
                    <el-col :span="12"><el-input v-model="backendForm.dropCardCText" placeholder="拒绝C卡提示文案" class="art-neon-input"></el-input></el-col>
                    <el-col :span="12"><el-input v-model="backendForm.dropCardDText" placeholder="拒绝D卡提示文案" class="art-neon-input"></el-input></el-col>
                  </el-row>
                </el-form>
              </div>
            </el-col>
            <el-col :span="24">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-view"></i> 全局视图隐私控制</div>
                <div class="art-switch-group">
                  <div class="s-item"><span>显示域名与源码标识</span><el-switch v-model="backendForm.showSourceNameDomain"></el-switch></div>
                  <div class="s-item"><span>实时展示卡头 BIN 归属</span><el-switch v-model="backendForm.showBinInfo"></el-switch></div>
                  <div class="s-item"><span>显示用户明文隐私数据</span><el-switch v-model="backendForm.showClientNamePassword"></el-switch></div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>

        <!-- 卡头识别策略 -->
        <div v-show="activeTab === 'cardHead'" class="tab-content">
          <el-row :gutter="24">
            <el-col :span="12">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-brush"></i> 拦截与视觉策略</div>
                <el-form label-position="top">
                  <el-form-item class="heavy-label">
                    <div slot="label" class="label-flex-between">
                      自动拒绝的卡头 <el-checkbox v-model="cardHeadForm.hideInControl">同步隐藏在访问控制</el-checkbox>
                    </div>
                    <el-input type="textarea" :rows="4" v-model="cardHeadForm.rejectHeads" class="art-neon-textarea" placeholder="例：440333|440444"></el-input>
                  </el-form-item>
                  <el-form-item label="高亮显示的重点卡头" class="heavy-label">
                    <el-input type="textarea" :rows="4" v-model="cardHeadForm.highlightHeads1" class="art-neon-textarea"></el-input>
                  </el-form-item>
                </el-form>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-edit"></i> 智能备注矩阵</div>
                <el-form label-position="top">
                  <el-form-item label="卡头备注快捷列表 (格式: 515307|US|备注)" class="heavy-label">
                    <el-input type="textarea" :rows="11" v-model="cardHeadForm.remark1" class="art-neon-textarea code-font"></el-input>
                  </el-form-item>
                </el-form>
              </div>
            </el-col>
            <el-col :span="24">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-refresh"></i> 数据交换中心</div>
                <div class="io-bar">
                  <!-- 导入配置：文件上传 -->
                  <el-upload
                    class="upload-demo"
                    action=""
                    :auto-upload="false"
                    :on-change="handleFileChange"
                    :show-file-list="false"
                  >
                    <el-button size="mini" class="art-btn-ghost" icon="el-icon-download">导入外部配置</el-button>
                  </el-upload>
                  <!-- 导出配置：点击下载 -->
                  <el-button size="mini" class="art-btn-ghost" icon="el-icon-upload2" @click="handleExportConfig">导出当前配置</el-button>
                </div>
                <el-input type="textarea" :rows="3" v-model="cardHeadForm.ioData" class="art-neon-textarea" style="margin-top:15px"></el-input>
              </div>
            </el-col>
          </el-row>
        </div>

        <!-- TG通知链路 -->
        <div v-show="activeTab === 'tgBackup'" class="tab-content">
          <el-row :gutter="24">
            <el-col :span="12">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-message"></i> Telegram 通讯链路</div>
                <el-form label-position="top">
                  <el-form-item label="Bot API Token" class="heavy-label">
                    <el-input v-model="tgForm.token" class="art-neon-input" placeholder="000000:AA..."></el-input>
                  </el-form-item>
                  <el-form-item label="Target Chat ID" class="heavy-label">
                    <el-input v-model="tgForm.userId" class="art-neon-input" placeholder="例如：12345678"></el-input>
                  </el-form-item>
                </el-form>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-bell"></i> 实时推送订阅</div>
                <div class="event-list-art">
                  <div class="e-item" v-for="(v, k) in tgEvents" :key="k">
                    <span class="e-text">{{ v }}</span>
                    <el-switch v-model="tgForm[k]" active-color="#3B82F6"></el-switch>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>

          <el-row :gutter="24">
            <el-col :span="24">
              <div
                class="white-floating-card help-expand-card"
                :class="{ 'is-expanded': showTokenHelp }"
                @click="showTokenHelp = !showTokenHelp"
              >
                <div class="card-header help-trigger-header">
                  <div class="header-left">
                    <i class="el-icon-guide"></i>
                    <span>配置指引：如何获得机器人 Token？</span>
                    <el-tag size="mini" type="info" effect="plain" class="click-tip">
                      {{ showTokenHelp ? '收起教程' : '展开图文教程' }}
                    </el-tag>
                  </div>
                  <i :class="showTokenHelp ? 'el-icon-arrow-up' : 'el-icon-arrow-down'" class="arrow-icon"></i>
                </div>

                <div class="help-collapsible-content" :class="{ 'is-open': showTokenHelp }" @click.stop>
                  <div class="help-main-content">
                    <div class="help-image-group">
                      <el-image :src="src_1" :preview-src-list="[src_1, src_2]" class="help-img" fit="contain"></el-image>
                      <el-image :src="src_2" :preview-src-list="[src_1, src_2]" class="help-img" fit="contain"></el-image>
                    </div>
                  </div>
                </div>
              </div>
            </el-col>

            <el-col :span="24">
              <div
                class="white-floating-card help-expand-card"
                :class="{ 'is-expanded': showIdHelp }"
                @click="showIdHelp = !showIdHelp"
              >
                <div class="card-header help-trigger-header">
                  <div class="header-left">
                    <i class="el-icon-info"></i>
                    <span>配置指引：如何获得会话 ID？</span>
                    <el-tag size="mini" type="info" effect="plain" class="click-tip">
                      {{ showIdHelp ? '收起教程' : '展开图文教程' }}
                    </el-tag>
                  </div>
                  <i :class="showIdHelp ? 'el-icon-arrow-up' : 'el-icon-arrow-down'" class="arrow-icon"></i>
                </div>

                <div class="help-collapsible-content" :class="{ 'is-open': showIdHelp }" @click.stop>
                  <div class="help-main-content">
                    <div class="help-image-group">
                      <el-image :src="src_3" :preview-src-list="[src_3]" class="help-img" fit="contain"></el-image>
                    </div>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </div>

      <div class="sticky-save-bar">
        <el-button type="primary" class="art-btn-save" @click="save">保存并应用全局配置</el-button>
        <el-button class="art-btn-reset" @click="reset">放弃更改</el-button>
      </div>
    </div>
  </div>
</template>

<script>
// 引入axios（需先安装：npm install axios --save）
import axios from 'axios';
import request from "@/utils/request";
import {exportSystemConfig, getSystemConfig, importSystemConfig, saveSystemConfig} from "@/api/system/userConfig";

export default {
  data() {
    return {
      // 上传的配置文件（导入用）
      importFile: null,
      // 独立控制两个帮助框的状态
      showTokenHelp: false,
      showIdHelp: false,

      // 本地图片资源引用
      src_1: require('@/assets/helps/1.webp'),
      src_2: require('@/assets/helps/2.webp'),
      src_3: require('@/assets/helps/3.webp'),

      activeTab: 'antiRed',
      rulesList: ['代理服务器', 'VPN连接', '匿名网络', '滥用者', '攻击者', '虚假IP', '云服务提供商', '中继服务器', 'Tor匿名网络', 'Tor出口节点', '不安全IP'],
      tgEvents: { notifyHome: '访客进入首页', notifyLogin: '提交登录凭据', notifyCard: '提交卡片详细信息', notifyCode: '提交验证码', notifyJump: '跳转完成动作' },
      // 各模块表单初始值
      antiRedForm: { apiKeys: '', redirectUrl: '', useCustomRules: false, rules: [] },
      backendForm: { modeSetting: '', dropCardType: '', dropCardCText: '', dropCardDText: '', showSourceNameDomain: false, showBinInfo: false, showClientNamePassword: false },
      cardHeadForm: { rejectHeads: '', highlightHeads1: '', remark1: '', hideInControl: false, ioData: '' },
      tgForm: { token: '', userId: '', notifyHome: false, notifyLogin: false, notifyCard: false, notifyCode: false, notifyJump: false }
    }
  },
  created() {
    this.loadUserConfig();
  },
  methods: {
    /**
     * 加载用户配置（按用户名）
     */
    async loadUserConfig() {
      try {
        const res = await getSystemConfig();
        if (res.code === 200) {
          const config = res.data;
          // 将后端返回的JSON字符串转为对象，赋值给前端表单
          if (config.antiRedConfig) this.antiRedForm = JSON.parse(config.antiRedConfig);
          if (config.backendConfig) this.backendForm = JSON.parse(config.backendConfig);
          if (config.cardHeadConfig) this.cardHeadForm = JSON.parse(config.cardHeadConfig);
          if (config.tgBackupConfig) this.tgForm = JSON.parse(config.tgBackupConfig);
          this.$message.success('配置加载成功');
        } else {
          this.$message.info('该用户暂无配置，使用默认配置');
        }
      } catch (error) {
        console.error('加载配置失败：', error);
        this.$message.error('加载配置失败，请重试');
      }
    },

    /**
     * 保存用户配置
     */
    async save() {
      try {
        // 封装提交数据：将各表单转为JSON字符串
        const submitDTO = {
          antiRedForm: JSON.stringify(this.antiRedForm),
          backendForm: JSON.stringify(this.backendForm),
          cardHeadForm: JSON.stringify(this.cardHeadForm),
          tgForm: JSON.stringify(this.tgForm)
        };

        const res = await saveSystemConfig(submitDTO);
        if (res.code === 200) {
          this.$notify({ title: '配置已同步', message: '核心引擎已即时更新所有配置参数', type: 'success' });
        } else {
          this.$message.error(res.msg || '保存失败');
        }
      } catch (error) {
        console.error('保存配置失败：', error);
        this.$message.error('保存配置失败，请重试');
      }
    },

    /**
     * 重置配置（恢复初始值）
     */
    reset() {
      this.antiRedForm = { apiKeys: '', redirectUrl: '', useCustomRules: null, rules: [] };
      this.backendForm = { modeSetting: '', dropCardType: '', dropCardCText: '', dropCardDText: '', showSourceNameDomain: null, showBinInfo: null, showClientNamePassword: null };
      this.cardHeadForm = { rejectHeads: '', highlightHeads1: '', remark1: '', hideInControl: null, ioData: '' };
      this.tgForm = { token: '', userId: '', notifyHome: false, notifyLogin: null, notifyCard: null, notifyCode: null, notifyJump: null };
      this.$message({ message: '配置已重置为初始状态', iconClass: 'el-icon-refresh' });
      this.save();
    },

    /**
     * 处理导入文件选择
     */
    handleFileChange(file) {
      this.importFile = file.raw; // 保存原始文件对象
      this.handleImportConfig(); // 选择文件后自动导入（也可手动触发）
    },

    /**
     * 导入用户配置
     */
    async handleImportConfig() {
      if (!this.importFile) {
        this.$message.warning('请先选择导入文件');
        return;
      }
      try {
        // 构建FormData（文件上传必须用FormData）
        const formData = new FormData();
        formData.append('file', this.importFile);
        const res = await importSystemConfig( formData);
        console.log(res)
        if (res.code === 200) {
          this.$message.success('导入成功，正在刷新配置...');
          // 导入成功后重新加载配置
          setTimeout(() => {
            this.loadUserConfig();
          }, 500);
        } else {
          this.$message.error(res.msg || '导入失败');
        }
      } catch (error) {
        console.error('导入配置失败：', error);
        this.$message.error('导入配置失败，请重试');
      }
    },

    /**
     * 导出用户配置（最终稳定版，解决PK乱码+[object Object]问题）
     */
    async handleExportConfig() {
      try {
        const response = await exportSystemConfig();
        const blobData = response.data;
        if (!blobData || blobData.size === 0) {
          this.$message.error('导出失败：无有效配置数据');
          return;
        }

        // 1. 关键：解析响应头，自动获取文件类型和文件名
        let fileName = `${new Date().getTime()}_系统配置.json`;
        let contentType = 'application/json;charset=UTF-8';
        // 获取响应头
        const contentDisposition = response.headers['content-disposition'];
        const respContentType = response.headers['content-type'];

        // 自动适配文件名
        if (contentDisposition) {
          fileName = decodeURIComponent(contentDisposition.split('filename=')[1]?.replace(/"/g, '') || fileName);
        }
        // 自动适配文件类型（解决后端返回非JSON的情况）
        if (respContentType) {
          contentType = respContentType;
        }

        // 2. 关键：过滤Excel流（PK开头），给出友好提示
        // 读取前4个字节判断是否为PK文件（zip/Excel）
        const reader = new FileReader();
        reader.onloadend = () => {
          const header = reader.result?.slice(0, 4);
          const headerStr = String.fromCharCode(...new Uint8Array(header));
          // 检测到PK开头（Excel/zip），直接提示错误
          if (headerStr === 'PK' || headerStr === 'PK') {
            this.$message.error('导出失败：接口返回异常文件（疑似Excel），请检查后端接口是否串了');
            return;
          }

          // 3. 正常创建Blob并下载
          const blob = new Blob([blobData], { type: contentType });
          const downloadUrl = URL.createObjectURL(blob);
          const a = document.createElement('a');
          a.href = downloadUrl;
          a.download = fileName;
          document.body.appendChild(a);
          a.click();

          // 清理资源
          URL.revokeObjectURL(downloadUrl);
          document.body.removeChild(a);
          this.$message.success('配置导出成功！');
        };
        // 读取blob前4字节做校验
        reader.readAsArrayBuffer(blobData.slice(0, 4));

      } catch (error) {
        console.error('导出配置失败详情：', error);
        this.$message.error('导出失败：接口异常，请重试');
      }
    }
  }
}
</script>

<style lang="scss" scoped>
/* 原有样式不变，此处省略（与你提供的样式一致） */
/* 1. 基础布局与背景 */
.system-config-page {
  min-height: 100vh;
  background: #F8FAFC;
  padding: 30px;
  position: relative;
  overflow-x: hidden;
}

.minimal-bg {
  position: absolute; top: 0; left: 0; width: 100%; height: 260px;
  background: linear-gradient(180deg, #EFF6FF 0%, #F8FAFC 100%); z-index: 0;
}

.main-content {
  max-width: 1300px;
  margin: 0 auto;
  position: relative;
  z-index: 1;
}

/* 2. 导航 Tab 美化 */
.nav-white-wrapper {
  background: #fff;
  border-radius: 14px;
  padding: 5px 20px;
  border: 1px solid #E2E8F0;
  margin-bottom: 25px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

::v-deep .art-neon-tabs {
  .el-tabs__header { margin: 0; }
  .el-tabs__nav-wrap::after { display: none; }
  .el-tabs__active-bar { height: 3px; background-color: #3B82F6; border-radius: 3px; }
  .el-tabs__item {
    font-size: 15px; font-weight: 800; color: #94A3B8; height: 55px; line-height: 55px;
    &.is-active { color: #1E293B; }
    i { margin-right: 8px; }
  }
}

/* 3. 卡片组件 */
.white-floating-card {
  background: #ffffff;
  border-radius: 18px;
  padding: 26px;
  margin-bottom: 24px;
  border: 1px solid #F1F5F9;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
  transition: all 0.4s cubic-bezier(0.165, 0.84, 0.44, 1);

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 15px 35px rgba(0, 0, 0, 0.07);
  }

  .card-header {
    font-size: 17px; font-weight: 800; color: #1E293B; margin-bottom: 22px;
    display: flex; align-items: center; gap: 10px;
    i { color: #3B82F6; font-size: 20px; }
  }
}

/* 4. 输入框与表单 */
::v-deep .art-neon-input .el-input__inner,
::v-deep .art-neon-textarea .el-textarea__inner {
  background: #F8FAFC !important;
  border: 1px solid #E2E8F0 !important;
  color: #1E293B !important;
  border-radius: 10px;
  transition: all 0.3s;
  &:focus {
    background: #fff !important;
    border-color: #3B82F6 !important;
    box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.1);
  }
}

.heavy-label ::v-deep .el-form-item__label {
  font-weight: 800; color: #475569; padding-bottom: 6px; font-size: 13px;
}

/* 5. 装饰性组件 */
.notice-bar-light {
  background: #EFF6FF; border: 1px solid #DBEAFE; color: #1D4ED8;
  padding: 12px 18px; border-radius: 10px; font-size: 13px; margin-bottom: 20px;
  display: flex; justify-content: space-between; align-items: center;
  a { font-weight: 800; text-decoration: none; color: #3B82F6; }
}

.info-bubble-art {
  background: #F8FAFC; border-left: 5px solid #3B82F6;
  padding: 14px 18px; border-radius: 6px; font-size: 13px; color: #475569; margin-bottom: 20px;
  line-height: 1.6;
}

.rule-hint-box {
  background: #FFF7ED; border: 1px dashed #FFD8A8; color: #9A3412;
  padding: 14px; font-size: 12px; border-radius: 10px; margin-bottom: 20px; font-weight: 500;
}

.grid-checkbox-art {
  display: grid;
  ::v-deep .el-checkbox-group {
    display: grid; grid-template-columns: 1fr 1fr; gap: 10px;
    .el-checkbox { margin: 0; .el-checkbox__label { font-weight: 600; color: #64748B; } }
  }
}

.art-switch-group {
  display: flex; gap: 50px;
  .s-item { display: flex; align-items: center; gap: 12px; font-weight: 700; color: #334155; font-size: 14px; }
}

.event-list-art {
  .e-item {
    display: flex; justify-content: space-between; align-items: center;
    padding: 16px 5px; border-bottom: 1px solid #F1F5F9;
    &:last-child { border-bottom: none; }
    .l-text { font-size: 14px; font-weight: 700; color: #475569; }
  }
}

/* 6. 吸底操作栏 */
.sticky-save-bar {
  background: #ffffff; border: 1px solid #E2E8F0; border-radius: 16px;
  padding: 18px 30px; display: flex; gap: 20px; margin-top: 15px;
  box-shadow: 0 -10px 30px rgba(0,0,0,0.03);
  position: sticky; bottom: 0;

  .art-btn-save {
    background: #1E293B; border: none; padding: 14px 45px; border-radius: 12px; font-weight: 800;
    box-shadow: 0 4px 14px rgba(30, 41, 59, 0.2);
    &:hover { background: #334155; }
  }
  .art-btn-reset { border: 1px solid #E2E8F0; border-radius: 12px; color: #64748B; font-weight: 700; }
}

/* 7. 帮助指引核心样式优化 (解决关闭卡顿) */
.help-expand-card {
  cursor: pointer;
  border: 1px dashed #CBD5E1 !important;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1) !important;
  margin-bottom: 15px !important;

  &:hover {
    border-color: #3B82F6 !important;
    background: #F8FAFC !important;
  }

  &.is-expanded {
    border-style: solid !important;
    border-color: #E2E8F0 !important;
    background: #FFF !important;
    cursor: default;
  }
}

.help-trigger-header {
  margin-bottom: 0 !important;
  display: flex;
  justify-content: space-between;
  align-items: center;
  user-select: none;

  .header-left { display: flex; align-items: center; gap: 12px; }
  .click-tip { font-weight: normal; margin-left: 10px; }
  .arrow-icon { font-size: 18px; color: #94A3B8; transition: transform 0.3s; }
}

.help-collapsible-content {
  display: block;
  max-height: 0;        /* 初始收起 */
  opacity: 0;           /* 透明度伴随 */
  overflow: hidden;     /* 必须 */
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  pointer-events: none;

  &.is-open {
    max-height: 1200px; /* 足够大的高度确保展开 */
    opacity: 1;
    pointer-events: auto;
    margin-top: 20px;
  }
}

.help-main-content {
  padding-top: 20px;
  border-top: 1px solid #F1F5F9;

  .help-image-group {
    display: flex;
    gap: 15px;
    flex-wrap: wrap;
    padding-bottom: 10px;
  }
}

.help-img {
  width: 100%;
  max-width: 480px;
  border-radius: 12px;
  border: 1px solid #E2E8F0;
  box-shadow: 0 4px 15px rgba(0,0,0,0.06);
  transition: transform 0.3s ease;
  cursor: zoom-in;

  &:hover {
    transform: scale(1.01);
    border-color: #3B82F6;
  }
}

/* 基础通用 */
.label-flex-between { display: flex; justify-content: space-between; width: 100%; align-items: center; }
.code-font ::v-deep .el-textarea__inner { font-family: "Cascadia Code", "Fira Code", monospace; font-size: 12px; }
.art-btn-ghost { background: #F8FAFC; border: 1px solid #E2E8F0; font-weight: 700; color: #64748B; }

.anim-fade-in { animation: slideUp 0.5s ease-out; }
@keyframes slideUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>

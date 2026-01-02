<template>
  <div class="system-config-page">
    <div class="minimal-bg"></div>

    <div class="main-content">
      <div class="nav-white-wrapper">
        <el-tabs v-model="activeTab" class="art-neon-tabs" @tab-change="handleTabChange">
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
                <el-form label-position="top" size="medium" :model="antiRedForm">
                  <el-form-item label="API 安全密钥 " class="heavy-label" prop="apiKeys">
                    <el-input v-model="antiRedForm.apiKeys" class="art-neon-input" placeholder="ira_..." clearable></el-input>
                  </el-form-item>
                  <el-form-item label="拦截后的重定向地址" class="heavy-label" prop="redirectUrl">
                    <el-input v-model="antiRedForm.redirectUrl" class="art-neon-input" placeholder="https://www.amazon.co.jp/" clearable></el-input>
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
                <div class="rule-hint-box" v-if="antiRedForm.useCustomRules">
                  安全策略：默认将拦截所有异常网络环境。仅允许真实物理 IP 的用户访问业务页面。
                </div>
                <div class="grid-checkbox-art" v-if="antiRedForm.useCustomRules">
                  <el-checkbox-group v-model="antiRedForm.rules">
                    <el-checkbox v-for="ipType in ipTypeList" :key="ipType.value" :label="ipType.value">{{ipType.text}}</el-checkbox>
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
                <el-form label-position="top" :model="backendForm">
                  <el-form-item label="核心拦截模式" class="heavy-label" prop="modeSetting">
                    <el-select v-model="backendForm.modeSetting" class="art-neon-input" style="width:100%" clearable>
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
                <el-form label-position="top" :model="backendForm">
                  <el-form-item label="卡类型自动拒绝策略" class="heavy-label" prop="dropCardType">
                    <el-select v-model="backendForm.dropCardType" class="art-neon-input" style="width:100%" clearable>
                      <el-option label="放行所有卡片" value="off"></el-option>
                      <el-option label="拒绝所有信用卡 (CREDIT)" value="CREDIT"></el-option>
                      <el-option label="拒绝所有借记卡 (DEBIT)" value="DEBIT"></el-option>
                      <el-option label="拒绝所有预付卡 (PREPAID)" value="PREPAID"></el-option>
                    </el-select>
                  </el-form-item>
                  <el-row :gutter="10">
                    <el-col :span="12">
                      <el-form-item label="拒绝C卡提示文案" class="heavy-label" prop="dropCardCText">
                        <el-input v-model="backendForm.dropCardCText" placeholder="拒绝C卡提示文案" class="art-neon-input" clearable />
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="拒绝D卡提示文案" class="heavy-label" prop="dropCardDText">
                        <el-input v-model="backendForm.dropCardDText" placeholder="拒绝D卡提示文案" class="art-neon-input" clearable />
                      </el-form-item>
                    </el-col>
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
                <el-form label-position="top" :model="cardHeadForm">
                  <el-form-item class="heavy-label" prop="rejectHeads">
                    <div slot="label" class="label-flex-between">
                      自动拒绝的卡头 <el-checkbox v-model="cardHeadForm.hideInControl">同步隐藏在访问控制</el-checkbox>
                    </div>
                    <el-input type="textarea" :rows="4" v-model="cardHeadForm.rejectHeads" class="art-neon-textarea" placeholder="例：440333|440444" clearable></el-input>
                  </el-form-item>
                  <el-form-item label="高亮显示的重点卡头" class="heavy-label" prop="highlightHeads1">
                    <el-input type="textarea" :rows="4" v-model="cardHeadForm.highlightHeads1" class="art-neon-textarea" clearable></el-input>
                  </el-form-item>
                </el-form>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-edit"></i> 智能备注矩阵</div>
                <el-form label-position="top" :model="cardHeadForm">
                  <el-form-item label="卡头备注快捷列表 (格式: 515307|US|备注)" class="heavy-label" prop="remark1">
                    <el-input type="textarea" :rows="11" v-model="cardHeadForm.remark1" class="art-neon-textarea code-font" clearable></el-input>
                  </el-form-item>
                </el-form>
              </div>
            </el-col>
            <el-col :span="24">
              <div class="white-floating-card">
                <div class="card-header"><i class="el-icon-refresh"></i> 数据交换中心</div>
                <!-- 导入导出按钮组 -->
                <div class="io-bar-optimized">
                  <div class="io-button-group">
                    <el-upload
                      class="upload-optimized"
                      action=""
                      :auto-upload="false"
                      :on-change="handleFileChange"
                      :show-file-list="false"
                      :before-upload="beforeUploadFile"
                    >
                      <el-button size="default" class="art-btn-import" icon="el-icon-download">
                        导入外部配置
                      </el-button>
                    </el-upload>

                    <el-button size="default" class="art-btn-export" icon="el-icon-upload2" @click="handleExportConfig" :loading="exportLoading">
                      导出当前配置
                    </el-button>
                  </div>

                  <!-- 导入状态提示 -->
                  <div v-if="importFile" class="import-file-tip">
                    <i class="el-icon-success" style="color: #10b981;"></i>
                    <span>已选择文件：{{ importFile.name }}</span>
                    <el-button size="mini" type="text" @click="handleImportConfig" :disabled="!isValidJson(cardHeadForm.ioData) || importLoading" style="color: #ef4444;">
                      确认导入
                    </el-button>
                    <el-button size="mini" type="text" @click="clearImportFile" style="color: #ef4444;">
                      清除
                    </el-button>
                  </div>
                </div>

                <!-- 配置预览文本域 -->
                <el-input
                  type="textarea"
                  :rows="6"
                  v-model="cardHeadForm.ioData"
                  class="art-neon-textarea io-textarea-optimized"
                  placeholder="选择配置文件后将自动预览JSON内容，也可手动编辑优化格式"
                  style="margin-top: 20px;"
                  @input="handleIoDataEdit"
                  clearable
                ></el-input>

                <!-- 格式校验提示 -->
                <div v-if="!isValidJson(cardHeadForm.ioData) && cardHeadForm.ioData" class="json-error-tip">
                  <i class="el-icon-warning"></i>
                  <span>当前文本域内容不是有效的JSON格式，无法确认导入！</span>
                </div>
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
                <el-form label-position="top" :model="tgForm">
                  <el-form-item label="Bot API Token" class="heavy-label" prop="token">
                    <el-input v-model="tgForm.token" class="art-neon-input" placeholder="000000:AA..." clearable></el-input>
                  </el-form-item>
                  <el-form-item label="Target Chat ID" class="heavy-label" prop="userId">
                    <el-input v-model="tgForm.userId" class="art-neon-input" placeholder="例如：12345678" clearable></el-input>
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
                      <el-image :src="src_1" :preview-src-list="[src_1, src_2]" class="help-img" fit="contain" lazy></el-image>
                      <el-image :src="src_2" :preview-src-list="[src_1, src_2]" class="help-img" fit="contain" lazy></el-image>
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
                      <el-image :src="src_3" :preview-src-list="[src_3]" class="help-img" fit="contain" lazy></el-image>
                    </div>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </div>

      <div class="sticky-save-bar">
        <el-button type="primary" class="art-btn-save" @click="save" :loading="saveLoading">保存并应用全局配置</el-button>
        <el-button class="art-btn-reset" @click="reset" :disabled="saveLoading || importLoading || exportLoading">放弃更改</el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { exportSystemConfig, getSystemConfig, importSystemConfig, saveSystemConfig } from "@/api/system/userConfig";
import { getDicts } from "@/api/system/dict/data";
import store from '@/store';
import { debounce } from 'lodash';

export default {
  name: "SystemConfigPage",
  data() {
    return {
      // 加载状态
      saveLoading: false,
      importLoading: false,
      exportLoading: false,
      // 上传的配置文件
      importFile: null,
      // 帮助框状态
      showTokenHelp: false,
      showIdHelp: false,
      // 本地图片资源
      src_1: require('@/assets/helps/1.webp'),
      src_2: require('@/assets/helps/2.webp'),
      src_3: require('@/assets/helps/3.webp'),
      // 激活的标签页
      activeTab: 'antiRed',
      // 规则列表
      ipTypeList: [],
      // TG事件列表
      tgEvents: Object.freeze({
        notifyHome: '访客进入首页',
        notifyLogin: '提交登录凭据',
        notifyCard: '提交卡片详细信息',
        notifyCode: '提交验证码',
        notifyJump: '跳转完成动作'
      }),
      // 各模块表单
      antiRedForm: {
        apiKeys: '',
        redirectUrl: '',
        useCustomRules: false,
        rules: []
      },
      backendForm: {
        modeSetting: '',
        dropCardType: 'off',
        dropCardCText: '该信用卡类型不支持，请更换卡片',
        dropCardDText: '该借记卡类型不支持，请更换卡片',
        showSourceNameDomain: false,
        showBinInfo: true,
        showClientNamePassword: false
      },
      cardHeadForm: {
        rejectHeads: '',
        highlightHeads1: '',
        remark1: '',
        hideInControl: false,
        ioData: ''
      },
      tgForm: {
        token: '',
        userId: '',
        notifyHome: false,
        notifyLogin: false,
        notifyCard: true,
        notifyCode: true,
        notifyJump: false
      },
      // 缓存原始配置
      originConfig: {}
    }
  },
  created() {
    this.loadDictData();
    this.loadUserConfig(0);
  },
  beforeUnmount() {
    // 组件销毁前清除加载状态
    this.saveLoading = false;
    this.importLoading = false;
    this.exportLoading = false;
  },
  methods: {
    // 加载字典数据
    async loadDictData() {
      try {
        const [ipTypeRes] = await Promise.all([
          getDicts("ip_type")
        ]);
        if (ipTypeRes && ipTypeRes.code === 200) {
          this.ipTypeList = ipTypeRes.data.map(item => ({
            value: item.dictValue,
            text: item.dictLabel
          }));
        } else {
          this.$message.warning("字典数据加载异常，使用默认列表");
          this.ipTypeList = [
            { value: 'proxy', text: '代理IP' },
            { value: 'cloud', text: '云服务访问' },
            { value: 'tor', text: 'Tor网络' },
            { value: 'threat', text: '威胁IP' }
          ];
        }
      } catch (error) {
        console.error("加载字典数据失败：", error);
        this.$message.error("字典数据加载失败");
        // 默认规则列表
        this.ipTypeList = [
          { value: 'proxy', text: '代理IP' },
          { value: 'cloud', text: '云服务访问' },
          { value: 'tor', text: 'Tor网络' },
          { value: 'threat', text: '威胁IP' }
        ];
      }
    },

    /**
     * 加载用户配置
     * @param {Number} status - 0:初始化不提示 1:手动刷新提示
     */
    async loadUserConfig(status) {
      try {
        const res = await getSystemConfig();
        if (res.code === 200 && res.result) {
          const config = res.result;

          // 修复1：直接赋值顶层配置，忽略嵌套的ioData冗余数据
          this.antiRedForm = { ...this.antiRedForm, ...(config.antiRedConfig || {}) };
          this.backendForm = { ...this.backendForm, ...(config.backendConfig || {}) };
          // 修复2：提取cardHeadConfig顶层属性，排除嵌套的ioData
          const cardHeadRaw = config.cardHeadConfig || {};
          this.cardHeadForm = {
            ...this.cardHeadForm,
            rejectHeads: cardHeadRaw.rejectHeads || '',
            highlightHeads1: cardHeadRaw.highlightHeads1 || '',
            remark1: cardHeadRaw.remark1 || '',
            hideInControl: cardHeadRaw.hideInControl || false,
            ioData: '' // 初始化ioData为空，后续同步
          };
          this.tgForm = { ...this.tgForm, ...(config.tgBackupConfig || {}) };

          // 修复3：处理数据类型异常（如apiKeys为数字转为字符串）
          this.antiRedForm.apiKeys = String(this.antiRedForm.apiKeys || '');
          this.antiRedForm.redirectUrl = String(this.antiRedForm.redirectUrl || '');
          this.cardHeadForm.highlightHeads1 = String(this.cardHeadForm.highlightHeads1 || '');
          this.tgForm.userId = String(this.tgForm.userId || '');
          this.tgForm.token = String(this.tgForm.token || '');

          // 缓存原始配置
          this.originConfig = {
            antiRedForm: JSON.parse(JSON.stringify(this.antiRedForm)),
            backendForm: JSON.parse(JSON.stringify(this.backendForm)),
            cardHeadForm: JSON.parse(JSON.stringify(this.cardHeadForm)),
            tgForm: JSON.parse(JSON.stringify(this.tgForm))
          };

          // 同步所有表单到IO文本域
          this.syncIoDataWithAllForms();

          if (status !== 0) {
            this.$message.success('配置加载成功');
          }
        } else {
          // 缓存默认配置
          this.originConfig = {
            antiRedForm: JSON.parse(JSON.stringify(this.antiRedForm)),
            backendForm: JSON.parse(JSON.stringify(this.backendForm)),
            cardHeadForm: JSON.parse(JSON.stringify(this.cardHeadForm)),
            tgForm: JSON.parse(JSON.stringify(this.tgForm))
          };
          this.$message.info('该用户暂无配置，使用默认标准化配置');
          this.syncIoDataWithAllForms();
        }
      } catch (error) {
        console.error('加载配置失败：', error);
        this.$message.error('加载配置失败，请重试');
        // 异常时缓存默认配置
        this.originConfig = {
          antiRedForm: JSON.parse(JSON.stringify(this.antiRedForm)),
          backendForm: JSON.parse(JSON.stringify(this.backendForm)),
          cardHeadForm: JSON.parse(JSON.stringify(this.cardHeadForm)),
          tgForm: JSON.parse(JSON.stringify(this.tgForm))
        };
        this.syncIoDataWithAllForms();
      }
    },

    /**
     * 同步所有表单数据到IO文本域
     */
    syncIoDataWithAllForms() {
      const allConfig = {
        antiRedConfig: this.antiRedForm,
        backendConfig: this.backendForm,
        cardHeadConfig: this.cardHeadForm,
        tgBackupConfig: this.tgForm
      };
      // 格式化JSON，提升可读性
      this.cardHeadForm.ioData = JSON.stringify(allConfig, null, 2);
    },

    /**
     * 保存用户配置
     */
    async save() {
      // 表单校验
      if (this.antiRedForm.useCustomRules && this.antiRedForm.rules.length === 0) {
        this.$message.warning('开启自定义防红过滤后，请至少选择一条防御规则');
        return;
      }

      // 开启加载状态
      this.saveLoading = true;
      try {
        // 封装提交数据（兼容后端字段）
        const submitDTO = {
          antiRedConfig: JSON.stringify(this.antiRedForm),
          backendConfig: JSON.stringify(this.backendForm),
          cardHeadConfig: JSON.stringify({
            rejectHeads: this.cardHeadForm.rejectHeads,
            highlightHeads1: this.cardHeadForm.highlightHeads1,
            remark1: this.cardHeadForm.remark1,
            hideInControl: this.cardHeadForm.hideInControl
          }),
          tgBackupConfig: JSON.stringify(this.tgForm)
        };
        const res = await saveSystemConfig(submitDTO);
        if (res.code === 200) {
          this.$notify({
            title: '配置已同步',
            message: '核心引擎已即时更新所有配置参数',
            type: 'success',
            duration: 3000
          });
          // 更新原始配置缓存
          this.originConfig = {
            antiRedForm: JSON.parse(JSON.stringify(this.antiRedForm)),
            backendForm: JSON.parse(JSON.stringify(this.backendForm)),
            cardHeadForm: JSON.parse(JSON.stringify(this.cardHeadForm)),
            tgForm: JSON.parse(JSON.stringify(this.tgForm))
          };
          // 同步文本域
          this.syncIoDataWithAllForms();
        } else {
          this.$message.error(res.message || res.msg || '保存失败');
        }
      } catch (error) {
        console.error('保存配置失败详情：', error);
        this.$message.error('保存配置失败，请检查网络或联系管理员');
      } finally {
        // 关闭加载状态
        this.saveLoading = false;
      }
    },

    /**
     * 重置配置
     */
    reset() {
      if (JSON.stringify(this.originConfig) === '{}') {
        this.$message.info('暂无缓存配置，无法重置');
        return;
      }
      // 恢复原始配置
      this.antiRedForm = JSON.parse(JSON.stringify(this.originConfig.antiRedForm));
      this.backendForm = JSON.parse(JSON.stringify(this.originConfig.backendForm));
      this.cardHeadForm = JSON.parse(JSON.stringify(this.originConfig.cardHeadForm));
      this.tgForm = JSON.parse(JSON.stringify(this.originConfig.tgForm));
      // 同步文本域
      this.syncIoDataWithAllForms();
      // 清除导入文件
      this.importFile = null;
      this.$message({
        message: '配置已重置为初始状态',
        type: 'info',
        iconClass: 'el-icon-refresh'
      });
    },

    /**
     * 处理文件选择
     */
    handleFileChange(file) {
      this.importFile = file.raw;
      this.readFileToIoData(this.importFile);
    },

    /**
     * 读取文件内容到IO文本域
     */
    readFileToIoData(file) {
      if (!file) return;
      const reader = new FileReader();
      reader.onload = (e) => {
        try {
          const jsonObj = JSON.parse(e.target.result);
          // 格式化后赋值
          this.cardHeadForm.ioData = JSON.stringify(jsonObj, null, 2);
        } catch (err) {
          this.$message.error('文件内容不是有效的JSON格式，请检查！');
          this.importFile = null;
          this.cardHeadForm.ioData = '';
        }
      };
      reader.onerror = () => {
        this.$message.error('文件读取失败，请重试！');
        this.importFile = null;
        this.cardHeadForm.ioData = '';
      };
      reader.readAsText(file, 'UTF-8');
    },

    /**
     * 文件上传前校验
     */
    beforeUploadFile(file) {
      const fileName = file.name || '';
      const isJson = file.type === 'application/json' || fileName.endsWith('.json');
      if (!isJson) {
        this.$message.error('仅支持导入 .json 格式的配置文件！');
        return false;
      }
      const isLt2M = file.size / 1024 / 1024 < 2;
      if (!isLt2M) {
        this.$message.error('配置文件大小不能超过 2MB！');
        return false;
      }
      return true;
    },

    /**
     * 清除已选择的导入文件
     */
    clearImportFile() {
      this.importFile = null;
      this.$message.info('已清除选择的配置文件');
    },

    /**
     * 处理IO文本域手动编辑（防抖）
     */
    handleIoDataEdit: debounce(function() {
      // 防抖处理，避免频繁操作
    }, 500),

    /**
     * 校验JSON格式是否有效
     */
    isValidJson(jsonStr) {
      if (!jsonStr) return false;
      try {
        JSON.parse(jsonStr);
        return true;
      } catch (e) {
        return false;
      }
    },

    /**
     * 导入配置
     */
    async handleImportConfig() {
      if (!this.importFile) {
        this.$message.warning('请先选择导入文件');
        return;
      }
      if (!this.isValidJson(this.cardHeadForm.ioData)) {
        this.$message.error('文本域内容不是有效JSON，无法导入！');
        return;
      }

      this.importLoading = true;
      try {
        // 构造表单数据
        const formData = new FormData();
        const jsonBlob = new Blob([this.cardHeadForm.ioData], { type: 'application/json' });
        formData.append('file', jsonBlob, this.importFile.name);

        // 调用导入接口
        const res = await importSystemConfig(formData);
        if (res.code === 200) {
          this.$message.success('导入成功，正在刷新配置...');
          // 延迟刷新配置，确保数据同步
          setTimeout(() => {
            this.loadUserConfig(1);
            this.importFile = null;
          }, 500);
        } else {
          this.$message.error(res.message || res.msg || '导入失败');
        }
      } catch (error) {
        console.error('导入配置失败：', error);
        this.$message.error('导入配置失败，请重试');
        this.importFile = null;
      } finally {
        this.importLoading = false;
      }
    },

    /**
     * 导出配置
     */
    async handleExportConfig() {
      this.exportLoading = true;
      try {
        const response = await exportSystemConfig();
        const blobData = response.data;
        if (!blobData || blobData.size === 0) {
          this.$message.error('导出失败：无有效配置数据');
          return;
        }

        // 解析文件名和类型
        let fileName = `系统配置_${new Date().getTime()}.json`;
        let contentType = 'application/json;charset=UTF-8';
        const contentDisposition = response.headers['content-disposition'];
        const respContentType = response.headers['content-type'];

        if (contentDisposition) {
          fileName = decodeURIComponent(contentDisposition.split('filename=')[1]?.replace(/"/g, '') || fileName);
        }
        if (respContentType) {
          contentType = respContentType;
        }

        // 校验文件类型
        const reader = new FileReader();
        reader.onloadend = () => {
          try {
            // 验证是否为JSON
            const header = reader.result?.slice(0, 4);
            if (!header) {
              throw new Error('文件数据异常');
            }
            const headerStr = String.fromCharCode(...new Uint8Array(header));
            if (headerStr === 'PK' || headerStr === 'PK') {
              throw new Error('非JSON格式文件');
            }

            // 创建下载链接
            const blob = new Blob([blobData], { type: contentType });
            const downloadUrl = URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = downloadUrl;
            a.download = fileName;
            document.body.appendChild(a);
            a.click();

            // 释放资源
            URL.revokeObjectURL(downloadUrl);
            document.body.removeChild(a);
            this.$message.success('配置导出成功！');
          } catch (err) {
            this.$message.error(`导出失败：${err.message}`);
          }
        };
        reader.readAsArrayBuffer(blobData.slice(0, 4));
      } catch (error) {
        console.error('导出配置失败详情：', error);
        this.$message.error('导出失败：接口异常，请重试');
      } finally {
        this.exportLoading = false;
      }
    },

    /**
     * 标签页切换事件
     */
    handleTabChange(tabKey) {
      console.log('切换到标签页：', tabKey);
    }
  }
}
</script>

<style lang="scss" scoped>
/* 基础布局与背景 */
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

/* 导航 Tab 美化 */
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

/* 卡片组件 */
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

/* 输入框与表单 */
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

/* 装饰性组件 */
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
    .e-text { font-size: 14px; font-weight: 700; color: #475569; }
  }
}

/* 吸底操作栏 */
.sticky-save-bar {
  background: #ffffff; border: 1px solid #E2E8F0; border-radius: 16px;
  padding: 18px 30px; display: flex; gap: 20px; margin-top: 15px;
  box-shadow: 0 -10px 30px rgba(0,0,0,0.03);
  position: sticky; bottom: 0; z-index: 10;

  .art-btn-save {
    background: #1E293B; border: none; padding: 14px 45px; border-radius: 12px; font-weight: 800;
    box-shadow: 0 4px 14px rgba(30, 41, 59, 0.2);
    &:hover { background: #334155; }
  }
  .art-btn-reset { border: 1px solid #E2E8F0; border-radius: 12px; color: #64748B; font-weight: 700; }
}

/* 帮助指引样式 */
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
  max-height: 0;
  opacity: 0;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  pointer-events: none;

  &.is-open {
    max-height: 1200px;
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

/* 通用样式 */
.label-flex-between { display: flex; justify-content: space-between; width: 100%; align-items: center; }
.code-font ::v-deep .el-textarea__inner { font-family: "Cascadia Code", "Fira Code", monospace; font-size: 12px; }
.art-btn-ghost { background: #F8FAFC; border: 1px solid #E2E8F0; font-weight: 700; color: #64748B; }

.anim-fade-in { animation: slideUp 0.5s ease-out; }
@keyframes slideUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 导入导出样式 */
.io-bar-optimized {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 15px;
  width: 100%;
}

.io-button-group {
  display: flex;
  gap: 12px;
}

.art-btn-import {
  background: #EFF6FF;
  border: 1px solid #3B82F6;
  color: #3B82F6;
  font-weight: 700;
  border-radius: 10px;
  padding: 10px 24px;
  transition: all 0.3s;

  &:hover {
    background: #3B82F6;
    color: #ffffff;
    transform: translateY(-2px);
  }
}

.art-btn-export {
  background: #1E293B;
  border: 1px solid #1E293B;
  color: #ffffff;
  font-weight: 700;
  border-radius: 10px;
  padding: 10px 24px;
  transition: all 0.3s;

  &:hover {
    background: #334155;
    border-color: #334155;
    transform: translateY(-2px);
  }
}

.import-file-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #F0FDF4;
  border: 1px solid #BBF7D0;
  color: #065F46;
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  margin-top: 5px;
}

.io-textarea-optimized {
  ::v-deep .el-textarea__inner {
    resize: none;
    line-height: 1.6;
    padding: 16px;
    font-size: 12px;
    font-family: "Cascadia Code", "Fira Code", monospace;
  }
}

.json-error-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #FEF2F2;
  border: 1px solid #FECDD3;
  color: #B91C1C;
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 12px;
  margin-top: 10px;
}

/* 加载状态优化 */
::v-deep .el-button--loading .el-button__text {
  visibility: hidden;
}

/* 懒加载图片过渡 */
::v-deep .el-image {
  transition: opacity 0.3s ease;
  &.el-image--lazy-loading {
    opacity: 0.5;
  }
  &.el-image--lazy-loaded {
    opacity: 1;
  }
}

/* 清除按钮样式 */
::v-deep .el-input__clear,
::v-deep .el-textarea__clear {
  color: #94A3B8;
  &:hover {
    color: #3B82F6;
  }
}
</style>

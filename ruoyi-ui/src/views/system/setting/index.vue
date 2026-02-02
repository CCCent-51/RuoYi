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
        </el-tabs>
      </div>

      <div class="config-body anim-fade-in">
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
                <div class="rules-container" :class="{ 'rules-disabled': !antiRedForm.useCustomRules }">
                  <div class="rule-hint-box">
                    安全策略：默认将拦截所有异常网络环境。仅允许真实物理 IP 的用户访问业务页面。
                  </div>
                  <div class="grid-checkbox-art">
                    <el-checkbox-group v-model="antiRedForm.rules" :disabled="!antiRedForm.useCustomRules">
                      <el-checkbox v-for="ipType in ipTypeList" :key="ipType.value" :label="ipType.value">{{ipType.text}}</el-checkbox>
                    </el-checkbox-group>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>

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

                <div v-if="!isValidJson(cardHeadForm.ioData) && cardHeadForm.ioData" class="json-error-tip">
                  <i class="el-icon-warning"></i>
                  <span>当前文本域内容不是有效的JSON格式，无法确认导入！</span>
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
      // 激活的标签页
      activeTab: 'antiRed',
      // 规则列表
      ipTypeList: [],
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
     */
    async loadUserConfig(status) {
      try {
        const res = await getSystemConfig();
        if (res.code === 200 && res.result) {
          const config = res.result;

          this.antiRedForm = { ...this.antiRedForm, ...(config.antiRedConfig || {}) };
          this.backendForm = { ...this.backendForm, ...(config.backendConfig || {}) };

          const cardHeadRaw = config.cardHeadConfig || {};
          this.cardHeadForm = {
            ...this.cardHeadForm,
            rejectHeads: cardHeadRaw.rejectHeads || '',
            highlightHeads1: cardHeadRaw.highlightHeads1 || '',
            remark1: cardHeadRaw.remark1 || '',
            hideInControl: cardHeadRaw.hideInControl || false,
            ioData: ''
          };

          this.antiRedForm.apiKeys = String(this.antiRedForm.apiKeys || '');
          this.antiRedForm.redirectUrl = String(this.antiRedForm.redirectUrl || '');
          this.cardHeadForm.highlightHeads1 = String(this.cardHeadForm.highlightHeads1 || '');

          this.originConfig = {
            antiRedForm: JSON.parse(JSON.stringify(this.antiRedForm)),
            backendForm: JSON.parse(JSON.stringify(this.backendForm)),
            cardHeadForm: JSON.parse(JSON.stringify(this.cardHeadForm))
          };

          this.syncIoDataWithAllForms();

          if (status !== 0) {
            this.$message.success('配置加载成功');
          }
        } else {
          this.originConfig = {
            antiRedForm: JSON.parse(JSON.stringify(this.antiRedForm)),
            backendForm: JSON.parse(JSON.stringify(this.backendForm)),
            cardHeadForm: JSON.parse(JSON.stringify(this.cardHeadForm))
          };
          this.$message.info('该用户暂无配置，使用默认标准化配置');
          this.syncIoDataWithAllForms();
        }
      } catch (error) {
        console.error('加载配置失败：', error);
        this.$message.error('加载配置失败，请重试');
        this.originConfig = {
          antiRedForm: JSON.parse(JSON.stringify(this.antiRedForm)),
          backendForm: JSON.parse(JSON.stringify(this.backendForm)),
          cardHeadForm: JSON.parse(JSON.stringify(this.cardHeadForm))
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
        cardHeadConfig: this.cardHeadForm
      };
      this.cardHeadForm.ioData = JSON.stringify(allConfig, null, 2);
    },

    /**
     * 保存用户配置
     */
    async save() {
      if (this.antiRedForm.useCustomRules && this.antiRedForm.rules.length === 0) {
        this.$message.warning('开启自定义防红过滤后，请至少选择一条防御规则');
        return;
      }

      this.saveLoading = true;
      try {
        const submitDTO = {
          antiRedConfig: JSON.stringify(this.antiRedForm),
          backendConfig: JSON.stringify(this.backendForm),
          cardHeadConfig: JSON.stringify({
            rejectHeads: this.cardHeadForm.rejectHeads,
            highlightHeads1: this.cardHeadForm.highlightHeads1,
            remark1: this.cardHeadForm.remark1,
            hideInControl: this.cardHeadForm.hideInControl
          })
        };
        const res = await saveSystemConfig(submitDTO);
        if (res.code === 200) {
          this.$notify({
            title: '配置已同步',
            message: '核心引擎已即时更新所有配置参数',
            type: 'success',
            duration: 3000
          });
          this.originConfig = {
            antiRedForm: JSON.parse(JSON.stringify(this.antiRedForm)),
            backendForm: JSON.parse(JSON.stringify(this.backendForm)),
            cardHeadForm: JSON.parse(JSON.stringify(this.cardHeadForm))
          };
          this.syncIoDataWithAllForms();
        } else {
          this.$message.error(res.message || res.msg || '保存失败');
        }
      } catch (error) {
        console.error('保存配置失败详情：', error);
        this.$message.error('保存配置失败，请检查网络或联系管理员');
      } finally {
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
      this.antiRedForm = JSON.parse(JSON.stringify(this.originConfig.antiRedForm));
      this.backendForm = JSON.parse(JSON.stringify(this.originConfig.backendForm));
      this.cardHeadForm = JSON.parse(JSON.stringify(this.originConfig.cardHeadForm));
      this.syncIoDataWithAllForms();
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
        const formData = new FormData();
        const jsonBlob = new Blob([this.cardHeadForm.ioData], { type: 'application/json' });
        formData.append('file', jsonBlob, this.importFile.name);

        const res = await importSystemConfig(formData);
        if (res.code === 200) {
          this.$message.success('导入成功，正在刷新配置...');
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

        const reader = new FileReader();
        reader.onloadend = () => {
          try {
            const header = reader.result?.slice(0, 4);
            if (!header) throw new Error('文件数据异常');

            const blob = new Blob([blobData], { type: contentType });
            const downloadUrl = URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = downloadUrl;
            a.download = fileName;
            document.body.appendChild(a);
            a.click();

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
    }
  }
}
</script>

<style lang="scss" scoped>
/* 基础布局与背景 */
.system-config-page {
  min-height: 100vh;
  background: transparent;
  padding: 30px;
  position: relative;
  overflow-x: hidden;
}

.minimal-bg {
  position: absolute; top: 0; left: 0; width: 100%; height: 260px;
  background: transparent;
  z-index: 0;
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
  transition: all 0.3s ease;
}

.rules-container {
  transition: all 0.3s ease;
}

.rules-container.rules-disabled {
  opacity: 0.6;
  .rule-hint-box {
    background: #F1F5F9; border: 1px dashed #CBD5E1; color: #94A3B8;
  }
  ::v-deep .el-checkbox__input.is-disabled + .el-checkbox__label {
    color: #94A3B8;
  }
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

/* 清除按钮样式 */
::v-deep .el-input__clear,
::v-deep .el-textarea__clear {
  color: #94A3B8;
  &:hover {
    color: #3B82F6;
  }
}
</style>

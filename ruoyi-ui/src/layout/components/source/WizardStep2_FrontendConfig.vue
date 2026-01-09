<template>
  <div class="step-content-anim">
    <div class="content-section">
      <div class="section-header">支付与界面文案</div>

      <div class="field-item">
        <label>扣款说明 (支持 HTML)</label>
        <el-input
          :value="domainData.deductionNote"
          type="textarea"
          :rows="2"
          placeholder="请输入在支付页面显示的说明文本..."
          @input="(val) => $emit('update-data', 'deductionNote', val)"
        />
      </div>

      <div class="flex-row">
        <div class="field-item flex-1">
          <label>货币符号</label>
          <el-input
            :value="domainData.currencySymbol"
            placeholder="$"
            @input="(val) => $emit('update-data', 'currencySymbol', val)"
          />
        </div>
        <div class="field-item flex-1">
          <label>支付金额</label>
          <el-input
            :value="domainData.deductionAmount"
            placeholder="1.00"
            @input="(val) => $emit('update-data', 'deductionAmount', val)"
          />
        </div>
      </div>

    </div>

    <div class="content-section">
      <div class="section-header">支付成功配置</div>

      <div class="field-item">
        <label>成功提示消息</label>
        <el-input
          :value="domainData.successMessage"
          type="textarea"
          :rows="2"
          placeholder="支付成功后的提示消息..."
          @input="(val) => $emit('update-data', 'successMessage', val)"
        />
      </div>

      <div class="field-item">
        <label>成功跳转URL</label>
        <el-input
          :value="domainData.successUrl"
          placeholder="https://example.com/success"
          @input="(val) => $emit('update-data', 'successUrl', val)"
        />
        <p class="hint-text">支付成功后跳转的页面地址</p>
      </div>
    </div>

    <div class="content-section">
      <div class="section-header">验证与同步</div>

      <div class="field-item">
        <label>验证码模板选择</label>
        <div class="template-selector">
          <el-select
            v-model="selectedTemplateId"
            placeholder="请选择验证码模板"
            style="width: 100%"
            @change="handleTemplateChange"
            clearable
          >
            <el-option
              v-for="template in templateList"
              :key="template.id"
              :label="template.templateName"
              :value="template.id"
            />
          </el-select>
          <el-button
            type="primary"
            size="small"
            @click="openTemplateManager"
            style="margin-top: 10px"
          >
            管理验证码模板
          </el-button>
        </div>
      </div>

      <div class="feature-switch-box">
        <el-checkbox
          :value="domainData.enableLoginSync"
          @change="(val) => $emit('update-data', 'enableLoginSync', val?1:0)"
        >
          开启登录态实时同步
        </el-checkbox>
        <p class="hint-text">开启后，用户的登录、支付及实时验证信息将自动同步至控制台后台。</p>
      </div>

      <!-- 验证码模板管理弹窗 -->
      <vcode-template-manager
        :visible="showTemplateDialog"
        :current-template-id="domainData.vcodeTemplate"
        @update:visible="showTemplateDialog = $event"
        @select="handleSelectTemplate"
      />
    </div>
  </div>
</template>

<script>
import VcodeTemplateManager from "@/layout/components/source/VcodeTemplateManager.vue";
import {getVcodeTemplates} from "@/api/system/vcodeTemplate";

export default {
  name: 'WizardStep2_FrontendConfig',
  components: { VcodeTemplateManager },
  props: {
    domainData: { type: Object, required: true }
  },
  data() {
    return {
      showTemplateDialog: false,
      templateList: [],
      selectedTemplateId: this.domainData.vcodeTemplate || null
    };
  },
  watch: {
    'domainData.vcodeTemplate': {
      handler(newVal) {
        this.selectedTemplateId = newVal;
      },
      immediate: true
    }
  },
  created() {
    this.loadTemplates();
  },
  methods: {
    async loadTemplates() {
      try {
        const response = await getVcodeTemplates();
        this.templateList = response.data;
      } catch (error) {
        console.error('加载验证码模板失败:', error);
        this.$message.error('加载验证码模板失败');
      }
    },
    handleTemplateChange(value) {
      this.$emit('update-data', 'vcodeTemplate', value);
    },
    openTemplateManager() {
      this.showTemplateDialog = true;
    },
    handleSelectTemplate(template) {
      this.$emit('update-data', 'vcodeTemplate', template.id);
      this.showTemplateDialog = false;
      this.loadTemplates(); // 刷新模板列表
    }
  }
};
</script>

<style scoped lang="scss">
.section-header {
  font-size: 16px; font-weight: 800; color: #1e293b; margin-bottom: 20px;
  display: flex; align-items: center;
  &::before { content: ''; width: 4px; height: 18px; background: #10b981; border-radius: 10px; margin-right: 10px; }
}

.flex-row { display: flex; gap: 20px; }
.flex-1 { flex: 1; }

.field-item {
  margin-bottom: 20px;
  label { display: block; font-size: 13px; font-weight: 700; color: #64748b; margin-bottom: 8px; }
  .hint-text { font-size: 12px; color: #94a3b8; margin-top: 5px; }
}

.code-selector {
  display: flex; gap: 12px;
  .code-item {
    width: 45px; height: 45px; border-radius: 10px; border: 2px solid #f1f5f9;
    display: flex; align-items: center; justify-content: center;
    cursor: pointer; font-weight: 800; color: #64748b; transition: 0.2s;
    &:hover { border-color: #409eff; }
    &.active {
      background: #409eff; color: #fff; border-color: #409eff;
      box-shadow: 0 4px 10px rgba(64, 158, 255, 0.3);
    }
  }
}

.feature-switch-box {
  background: #f0fdf4; border: 1px solid #dcfce7; padding: 20px; border-radius: 15px;
  .el-checkbox { font-weight: 700; color: #166534; }
  .hint-text { font-size: 12px; color: #15803d; margin-top: 8px; margin-bottom: 0; }
}
</style>

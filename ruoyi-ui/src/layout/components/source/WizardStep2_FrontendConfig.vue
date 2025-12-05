<template>
  <div class="step-frontend-config">
    <el-tabs v-model="activeName">
      <el-tab-pane label="自定义前台验证页面" name="custom">
        <div class="frontend-config-buttons">
          <el-button size="small" type="success">导出自定义</el-button>
          <el-button size="small" type="primary">导入自定义</el-button>
        </div>

        <el-form label-width="120px" size="small" style="margin-top: 20px;">
          <el-button type="text" icon="el-icon-plus">新增自定义</el-button>
        </el-form>

        <h3>前台自定义设置</h3>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="货币符号">
              <el-input v-model="config.currencySymbol"></el-input>
            </el-form-item>
            <el-form-item label="首页标题">
              <el-input v-model="config.homepageTitle"></el-input>
            </el-form-item>
            <el-form-item label="卡错误提示">
              <el-input v-model="config.cardErrorTip"></el-input>
            </el-form-item>
            <el-form-item label="自动拒绝D卡的提示">
              <el-input v-model="config.refuseDTip"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="扣款金额">
              <el-input v-model="config.deductionAmount"></el-input>
            </el-form-item>
            <el-form-item label="首页内容 (支持HTML)">
              <el-input v-model="config.homepageContent" type="textarea" :rows="3"></el-input>
            </el-form-item>
            <el-form-item label="填卡界面扣款说明">
              <el-input v-model="config.deductionNote"></el-input>
            </el-form-item>
            <el-form-item label="自动拒绝C卡的提示">
              <el-input v-model="config.refuseCTip"></el-input>
            </el-form-item>
            <el-form-item label="自动拒绝BIN/黑名单提示">
              <el-input v-model="config.refuseBINBlacklistTip"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="放行，验证完成后跳转地址 (默认跳官网; 例如: https://xxx.com)">
          <el-input v-model="config.successRedirectUrl"></el-input>
        </el-form-item>

      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
export default {
  name: 'WizardStep2_FrontendConfig',
  props: ['domainData'],
  data() {
    return {
      activeName: 'custom',
      config: {
        currencySymbol: '$',
        deductionAmount: '1',
        homepageTitle: '验证您的支付信息',
        homepageContent: '您的账户存在异常，请验证。',
        deductionNote: '验证时将扣除$1, 验证成功后返回',
        cardErrorTip: '卡片信息错误',
        refuseCTip: '暂不支持C卡',
        refuseDTip: '暂不支持D卡',
        refuseBINBlacklistTip: '该卡号被禁止使用',
        successRedirectUrl: 'https://www.jp-bank.japanpost.jp/index.html',
      },
    };
  },
  watch: {
    config: {
      deep: true,
      handler(newVal) {
        this.$emit('update-data', 'step2_config', newVal);
      },
    },
  },
};
</script>

<style scoped>
.frontend-config-buttons {
  text-align: right;
  margin-bottom: 10px;
}
</style>

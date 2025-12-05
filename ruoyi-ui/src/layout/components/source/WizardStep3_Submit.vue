<template>
  <div class="step-submit-final">
    <div class="submit-message">
      <i class="el-icon-upload" style="font-size: 60px; color: #409EFF;"></i>
      <h2>提交🎉</h2>
      <p>提交以启动您的项目。</p>
    </div>
  </div>
</template>

<script>
export default {
  name: 'WizardStep3_Submit',
};
</script>

<style scoped>
.step-submit-final {
  text-align: center;
  padding: 50px;
}
.submit-message h2 {
  margin-top: 10px;
  margin-bottom: 5px;
}
.submit-message p {
  color: #909399;
}
</style>

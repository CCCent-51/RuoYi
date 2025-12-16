<template>
  <div class="code-style">
    <el-tabs v-model="activeName" @tab-click="handleClick">
      <el-tab-pane label="已下载" name="first">
        <DomainCardList @open-config="openConfigWizard"/>
      </el-tab-pane>
      <el-tab-pane label="源码市场" name="second">
        <SourceListContent />
      </el-tab-pane>
    </el-tabs>
    <DomainConfigWizard
      v-if="configWizardVisible"
      :visible.sync="configWizardVisible"
      :domain-data="currentDomainData"
      :key="wizardKey"
      @closed="handleWizardClosed"
    />
  </div>
</template>

<script>
import SourceListContent from '@/layout/components/source/SourceListContent.vue';
import DomainCardList from '@/layout/components/source/DomainCardList.vue';
import DomainConfigWizard from '@/layout/components/source/DomainConfigWizard.vue';

export default {
  name: 'DashboardView',
  components: {
    SourceListContent,
    DomainCardList,
    DomainConfigWizard,
  },
  data() {
    return {
      activeName: 'first',
      configWizardVisible: false,
      currentDomainData: {},
      wizardKey: 0,
      lastOpenedDomainId: null
    };
  },
  methods: {
    handleClick(tab, event) {
    },
    openConfigWizard(domain) {
      if (this.lastOpenedDomainId === domain?.id && this.configWizardVisible) {
        // console.log('重复打开同一个配置，先关闭再打开');
        this.configWizardVisible = false;
        this.$nextTick(() => this.reopenWizard(domain));
        return;
      }

      this.reopenWizard(domain);
    },
    reopenWizard(domain) {
      // 🚨 创建全新的对象，避免引用问题
      this.currentDomainData = domain ? {
        ...domain,
        _fresh: true, // 标记为新数据
        _timestamp: Date.now()
      } : null;

      this.lastOpenedDomainId = domain?.id;

      // 🚨 强制重新渲染
      this.wizardKey += 1;

      // 🚨 确保DOM更新后再显示对话框
      this.$nextTick(() => {
        this.configWizardVisible = true;
      });
    },
    handleWizardClosed() {
      this.lastOpenedDomainId = null;
      this.currentDomainData = null;
    },
  },
};
</script>
<style>
.code-style {
  padding-left: 20px;
  padding-right: 50px;
}
</style>

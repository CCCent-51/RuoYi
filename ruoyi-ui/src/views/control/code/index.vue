<template>
  <div class="content-dashboard-container">

    <div class="top-nav-tabs">
      <div
        :class="['nav-tab', { 'is-active': activeTopTab === 'downloaded' }]"
        @click="activeTopTab = 'downloaded'"
      >
        已下载
      </div>
      <div
        :class="['nav-tab', { 'is-active': activeTopTab === 'sourceList' }]"
        @click="activeTopTab = 'sourceList'"
      >
        源码列表
      </div>
    </div>

    <div class="dashboard-content-wrapper">

      <SourceListContent v-if="activeTopTab === 'sourceList'" />

      <DomainCardList v-if="activeTopTab === 'downloaded'" @open-config="openConfigWizard" />

    </div>

    <DomainConfigWizard
      :visible.sync="configWizardVisible"
      :domain-data="currentDomainData"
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
      activeTopTab: 'downloaded', // 根据您的描述，我们默认停留在“已下载”页面 (即域名卡片)
      configWizardVisible: false,
      currentDomainData: null,
    };
  },
  methods: {
    openConfigWizard(domain) {
      this.currentDomainData = domain;
      this.configWizardVisible = true;
    },
  },
};
</script>

<style scoped>
/* 顶层样式请沿用前一次回答中的内容，以保证 Tab 样式一致 */
/* 容器基础样式 */
.content-dashboard-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

/* 顶部的 Tab 切换样式 (模拟图片中的样式) */
.top-nav-tabs {
  display: flex;
  margin-bottom: 0;
}

.nav-tab {
  padding: 8px 20px;
  background-color: #FFFFFF;
  border: 1px solid #DCDFE6;
  cursor: pointer;
  font-size: 14px;
  color: #606266;
  border-radius: 4px 4px 0 0;
  margin-right: -1px; /* 让边框重叠 */
}

.nav-tab.is-active {
  background-color: #409EFF; /* 激活时是蓝色背景 */
  color: #FFFFFF;
  border-color: #409EFF;
  z-index: 1; /* 确保激活的 Tab 位于顶部 */
}

/* 内容区域的样式 */
.dashboard-content-wrapper {
  background-color: #FFFFFF;
  padding: 20px;
  border: 1px solid #DCDFE6;
  border-radius: 0 4px 4px 4px;
}
</style>

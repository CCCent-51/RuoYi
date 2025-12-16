<template>
  <div>
    <el-tabs v-model="activeName" @tab-click="handleClick">
      <el-tab-pane label="已下载" name="first">
        <DomainCardList @open-config="openConfigWizard"/>
      </el-tab-pane>
      <el-tab-pane label="源码市场" name="second">
        <SourceListContent />
      </el-tab-pane>
    </el-tabs>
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
      activeName: 'first',
      configWizardVisible: false,
      currentDomainData: null,
    };
  },
  methods: {
    handleClick(tab, event) {
      console.log(this.activeName)
    },
    openConfigWizard(domain) {
      this.currentDomainData = domain;
      this.configWizardVisible = true;
    },
  },
};
</script>

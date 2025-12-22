<template>
  <div class="art-full-wrapper">
    <div class="minimal-bg"></div>

    <div class="layout-container">
      <header class="top-navigation">
        <div class="nav-left">
          <el-tabs v-model="activeName" class="clean-tabs" @tab-click="handleClick">
            <el-tab-pane label="已下载资产" name="first"></el-tab-pane>
            <el-tab-pane label="源码市场" name="second"></el-tab-pane>
          </el-tabs>
        </div>
        <div class="nav-right">
          <span class="system-status"><i class="el-icon-connection"></i> 节点已连接</span>
        </div>
      </header>

      <main class="content-viewport">
        <transition name="page-fade" mode="out-in">
          <div :key="activeName" class="view-panel">
            <template v-if="activeName === 'first'">
              <DomainCardList
                :current-page="currentPage"
                :page-size="pageSize"
                :domains="domains"
                @open-config="openConfigWizard"
                @total-changed="handleTotalChanged"
              />

              <div class="matrix-footer">
                <el-pagination
                  @size-change="handleSizeChange"
                  @current-change="handleCurrentChange"
                  :current-page="currentPage"
                  :page-sizes="pageSizes"
                  :page-size="pageSize"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="total"
                  class="flat-pagination"
                />
              </div>
            </template>

            <template v-else>
              <div class="market-view-wrapper">
                <SourceListContent />
              </div>
            </template>
          </div>
        </transition>
      </main>
    </div>

    <DomainConfigWizard
      v-if="configWizardVisible"
      :visible.sync="configWizardVisible"
      :domain-data="currentDomainData"
      :key="wizardKey"
      @closed="handleWizardClosed"
      @save="handleSave"
    />
  </div>
</template>

<script>
import SourceListContent from '@/layout/components/source/SourceListContent.vue';
import DomainCardList from '@/layout/components/source/DomainCardList.vue';
import DomainConfigWizard from '@/layout/components/source/DomainConfigWizard.vue';

export default {
  name: 'DashboardView',
  components: { SourceListContent, DomainCardList, DomainConfigWizard },
  data() {
    return {
      activeName: 'first',
      configWizardVisible: false,
      currentDomainData: {},
      wizardKey: 0,
      lastOpenedDomainId: null,
      domains: [],
      currentPage: 1,
      pageSizes: [12, 60, 120, 240],
      pageSize: 12,
      total: 152
    };
  },
  mounted() { this.initDomains(); },
  methods: {
    initDomains() {
      const titles = ['亚马逊Amazon', 'Stripe Payments', 'Netflix Global', 'PayPal Node', 'Apple Service'];
      const data = [];
      for (let i = 1; i <= 152; i++) {
        data.push({
          id: i,
          title: titles[i % titles.length] + (i > 5 ? ` #${i}` : ''),
          version: `v2.${i}.0`,
          frontendEntry: 'CORE_ENTRY',
          frontendUrl: [`https://matrix-api.net/node-${i}`],
          remark: "核心链路已同步，状态正常。"
        });
      }
      this.domains = data;
    },
    openConfigWizard(domain) {
      if (this.lastOpenedDomainId === domain?.id && this.configWizardVisible) {
        this.configWizardVisible = false;
        this.$nextTick(() => this.reopenWizard(domain));
        return;
      }
      this.reopenWizard(domain);
    },
    reopenWizard(domain) {
      this.currentDomainData = domain ? { ...domain } : null;
      this.lastOpenedDomainId = domain?.id;
      this.wizardKey += 1;
      this.$nextTick(() => { this.configWizardVisible = true; });
    },
    handleWizardClosed() { this.lastOpenedDomainId = null; },
    handleSizeChange(val) { this.pageSize = val; this.currentPage = 1; },
    handleCurrentChange(val) {
      this.currentPage = val;
      window.scrollTo({ top: 0, behavior: 'smooth' });
    },
    handleTotalChanged(total) { this.total = total; },
    handleSave(updatedDomain) {
      const index = this.domains.findIndex(d => d.id === updatedDomain.id);
      if (index !== -1) {
        this.domains.splice(index, 1, updatedDomain);
        this.$message.success('配置已生效');
      }
    },
    handleClick() {}
  }
};
</script>

<style lang="scss" scoped>
/* 1. 容器：不再使用 fixed 全屏，而是使用 min-height 确保 Navbar 正常显示 */
.art-full-wrapper {
  background: #FFFFFF;
  min-height: calc(100vh - 50px); /* 假设 Navbar 高度为 50px，根据实际调整 */
  width: 100%;
  position: relative;
}

.minimal-bg {
  position: absolute; /* 改为 absolute，随页面滚动 */
  top: 0; left: 0; width: 100%; height: 100%;
  background: radial-gradient(circle at top left, #F5F8FF 0%, #FFFFFF 50%);
  z-index: 0;
  pointer-events: none;
}

.layout-container {
  position: relative;
  z-index: 1;
}

/* 2. 顶部局部导航：左上角布局 */
.top-navigation {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 30px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid #F0F2F5;
  /* 确保在页面内部吸顶，不遮盖全局 Navbar */
  position: sticky;
  top: 0;
  z-index: 99;
}

.nav-right .system-status {
  font-size: 12px;
  color: #94A3B8;
  font-weight: 600;
  letter-spacing: 0.5px;
}

/* 3. Tabs 样式：纯色、深色焦点 */
::v-deep .clean-tabs {
  .el-tabs__header { margin: 0; }
  .el-tabs__nav-wrap::after { display: none; }
  .el-tabs__active-bar { background-color: #1E293B; height: 2px; }
  .el-tabs__item {
    font-weight: 700;
    color: #94A3B8;
    height: 60px;
    line-height: 60px;
    font-size: 15px;
    transition: all 0.2s;
    &.is-active { color: #1E293B; }
    &:hover { color: #3B82F6; }
  }
}

/* 4. 内容视口：通栏全屏 */
.content-viewport {
  width: 100%;
  padding: 25px 30px; /* 侧边留出适度呼吸感 */
  box-sizing: border-box;
}

/* 5. 分页：扁平化 */
.matrix-footer {
  margin-top: 50px;
  padding: 24px 0;
  border-top: 1px solid #F0F2F5;
  display: flex;
  justify-content: center;
}

::v-deep .flat-pagination {
  .el-pager li, button {
    background: #F1F4F9 !important;
    border-radius: 6px !important;
    margin: 0 4px;
    font-weight: 700;
    &.active { background: #1E293B !important; color: #fff !important; }
  }
}

/* 6. 核心样式覆盖：强制子组件标题为纯色浅色系 */
::v-deep {
  /* 强制覆盖子组件中的任何渐变 Title 样式 */
  .card-title, .domain-title, .source-title, h3, h4 {
    background: transparent !important;
    background-image: none !important;
    -webkit-text-fill-color: #334155 !important; /* 纯色深灰 */
    color: #334155 !important;
    font-weight: 800 !important;
    text-shadow: none !important;
  }

  /* 如果你的子组件中有特殊的文字渐变，需彻底重置 */
  .el-card__header, .title-wrapper {
    background: transparent !important;
  }
}

/* 动效 */
.page-fade-enter-active, .page-fade-leave-active { transition: opacity 0.2s; }
.page-fade-enter, .page-fade-leave-to { opacity: 0; }
</style>

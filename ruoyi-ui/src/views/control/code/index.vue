<template>
  <div class="art-full-wrapper theme-adaptive">
    <div class="minimal-bg"></div>

    <div class="layout-container">
      <header class="top-navigation">
        <div class="nav-left">
          <el-tabs v-model="activeName" class="clean-tabs" @tab-click="handleTabClick">
            <el-tab-pane label="已下载资产" name="first"></el-tab-pane>
            <el-tab-pane label="源码市场" name="second"></el-tab-pane>
          </el-tabs>
        </div>
        <div class="nav-right">
          <div class="system-status">
            <span class="status-pulse"></span>
            监控中心已就绪
          </div>
        </div>
      </header>

      <main class="content-viewport" v-loading="globalLoading">
        <transition name="page-fade" mode="out-in">
          <div :key="activeName" class="view-panel">

            <template v-if="activeName === 'first'">
              <DomainCardList
                ref="assetList"
                :current-page="currentPage"
                :page-size="pageSize"
                :domains="domains"
                @open-config="openConfigWizard"
                @refresh="fetchAssets"
                @remove-asset="removeAsset"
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
                <SourceListContent @installed-success="handleInstallSuccess" />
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
      @save="handleSaveConfig"
    />
  </div>
</template>

<script>
// 导入业务组件
import SourceListContent from '@/layout/components/source/SourceListContent.vue';
import DomainCardList from '@/layout/components/source/DomainCardList.vue';
import DomainConfigWizard from '@/layout/components/source/DomainConfigWizard.vue';

// 导入 API 接口
import {deleteAsset, getInstalledAssets, updateAssetConfig} from '@/api/system/source';

export default {
  name: 'DashboardView',
  components: { SourceListContent, DomainCardList, DomainConfigWizard },
  data() {
    return {
      activeName: 'first',
      globalLoading: false,
      configWizardVisible: false,
      currentDomainData: {},
      wizardKey: 0,

      // 数据列表
      domains: [],
      currentPage: 1,
      pageSizes: [12, 24, 60, 120],
      pageSize: 12,
      total: 0,

      // 定时器用于状态轮询
      refreshTimer: null
    };
  },

  created() {
    this.fetchAssets();
  },

  mounted() {
    // 开启域名在线状态自动轮询 (每 60 秒)
    this.refreshTimer = setInterval(() => {
      if (this.activeName === 'first') {
        this.fetchAssets(true); // 静默刷新，不显示 loading
      }
    }, 60000);
  },

  beforeDestroy() {
    if (this.refreshTimer) clearInterval(this.refreshTimer);
  },

  methods: {
    // 【核心接口】对接后端获取资产
    async fetchAssets(silent = false) {
      if (!silent) this.globalLoading = true;
      try {
        const params = {
          page: this.currentPage,
          size: this.pageSize
        };
        const res = await getInstalledAssets(params);
        if (res.code === 200) {
          this.domains = res.data.rows;
          this.total = res.data.total;
        }
      } catch (err) {
        this.$message.error('资产列表加载失败');
      } finally {
        this.globalLoading = false;
      }
    },

    async removeAsset(id) {
      try {
        const res = await deleteAsset(id);
        if (res.code === 200){
          this.$message.success('卸载源码成功');
          await this.fetchAssets();
        }
      } catch (err) {
        this.$message.error('资产删除失败');
      } finally {
        this.globalLoading = false;
      }
    },

    // 处理市场安装成功
    handleInstallSuccess() {
      this.activeName = 'first';
      this.fetchAssets();
    },

    // 打开配置向导弹窗
    openConfigWizard(domain) {
      this.currentDomainData = JSON.parse(JSON.stringify(domain));
      this.wizardKey += 1;
      this.configWizardVisible = true;
    },

    // 【核心接口】保存配置对接
    async handleSaveConfig(updatedDomain) {
      try {
        this.globalLoading = true;
        const res = await updateAssetConfig(updatedDomain);
        if (res.code === 200) {
          this.$message.success('云端配置已同步并重新部署');
          this.configWizardVisible = false;
          this.fetchAssets();
        }
      } catch (err) {
        this.$message.error('配置保存失败，请检查网络');
      } finally {
        this.globalLoading = false;
      }
    },

    handleTabClick(tab) {
      if (tab.name === 'first') this.fetchAssets();
    },

    handleSizeChange(val) {
      this.pageSize = val;
      this.currentPage = 1;
      this.fetchAssets();
    },

    handleCurrentChange(val) {
      this.currentPage = val;
      this.fetchAssets();
      window.scrollTo({ top: 0, behavior: 'smooth' });
    }
  }
};
</script>

<style lang="scss" scoped>
/* 1. 全局容器适配：背景色跟随主题主背景 */
.art-full-wrapper {
  min-height: calc(100vh - 50px);
  width: 100%;
  position: relative;
  background-color: var(--app-main-bg) !important; /* 关键：继承主题背景 */
  transition: background-color 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 2. 导航栏适配：磨砂玻璃感 + 边框主题化 */
.top-navigation {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 40px;
  background: rgba(var(--card-bg-rgb, 255, 255, 255), 0.7); /* 根据主题卡片背景透明化 */
  backdrop-filter: blur(20px);
  border-bottom: 1px solid var(--card-border);
  position: sticky;
  top: 0;
  z-index: 100;
  height: 64px;
}

/* 3. 状态指示灯适配 */
.system-status {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--text-muted); /* 文字随主题变色 */
  font-weight: 600;

  .status-pulse {
    width: 8px;
    height: 8px;
    background: var(--current-theme); /* 使用系统主色调 */
    border-radius: 50%;
    position: relative;
    box-shadow: 0 0 8px var(--current-theme);
    &::after {
      content: "";
      position: absolute;
      width: 100%; height: 100%;
      background: inherit;
      border-radius: inherit;
      animation: pulse 2s infinite;
    }
  }
}

@keyframes pulse {
  0% { transform: scale(1); opacity: 0.6; }
  100% { transform: scale(3); opacity: 0; }
}

/* 4. Tabs 统一样式适配 */
::v-deep .clean-tabs {
  .el-tabs__header { margin: 0; }
  .el-tabs__nav-wrap::after { display: none; }
  .el-tabs__active-bar {
    background-color: var(--current-theme); /* 线条随主题变 */
    height: 3px;
    border-radius: 3px;
  }
  .el-tabs__item {
    font-weight: 700;
    color: var(--text-muted);
    height: 64px;
    line-height: 64px;
    font-size: 15px;
    transition: color 0.3s;
    &.is-active {
      color: var(--text-title); /* 激活项随主题变 */
    }
    &:hover {
      color: var(--current-theme);
    }
  }
}

/* 5. 主内容区适配 */
.content-viewport {
  width: 100%;
  padding: 32px 40px;
  box-sizing: border-box;
  background: transparent;
}

/* 6. 分页器适配 */
.matrix-footer {
  margin-top: 40px;
  padding: 30px 0;
  display: flex;
  justify-content: center;

  ::v-deep .flat-pagination {
    background: transparent;
    .el-pagination__total, .el-pagination__jump {
      color: var(--text-main);
    }
    button, .el-pager li {
      background-color: var(--card-bg) !important;
      color: var(--text-main);
      border: 1px solid var(--card-border);
      border-radius: 4px;
      &:hover {
        color: var(--current-theme);
      }
      &.active {
        background-color: var(--current-theme) !important;
        border-color: var(--current-theme);
        color: #fff;
      }
    }
  }
}

.page-fade-enter-active, .page-fade-leave-active { transition: all 0.25s ease; }
.page-fade-enter, .page-fade-leave-to { opacity: 0; transform: translateY(10px); }

/* 市场视图包装器（确保其内部组件背景也能透传） */
.market-view-wrapper {
  background: transparent;
}
</style>

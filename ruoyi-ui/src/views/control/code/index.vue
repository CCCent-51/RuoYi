<template>
  <div class="art-full-wrapper">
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
import { getInstalledAssets, updateAssetConfig } from '@/api/system/source';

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
          limit: this.pageSize
        };
        const res = await getInstalledAssets(params);
        if (res.code === 200) {
          this.domains = res.data.records; // 后端返回 list 必须包含表结构字段
          this.total = res.data.total;
        }
      } catch (err) {
        this.$message.error('资产列表加载失败');
      } finally {
        this.globalLoading = false;
      }
    },

    // 处理市场安装成功
    handleInstallSuccess() {
      this.activeName = 'first'; // 自动跳转到资产页
      this.fetchAssets(); // 刷新
    },

    // 打开配置向导弹窗
    openConfigWizard(domain) {
      // 深度克隆原始数据，避免弹窗内修改直接影响列表展示
      this.currentDomainData = JSON.parse(JSON.stringify(domain));
      this.wizardKey += 1;
      this.configWizardVisible = true;
    },

    // 【核心接口】保存配置对接
    async handleSaveConfig(updatedDomain) {
      try {
        this.globalLoading = true;
        const res = await updateAssetConfig(updatedDomain.id, updatedDomain);
        if (res.code === 200) {
          this.$message.success('云端配置已同步并重新部署');
          this.configWizardVisible = false;
          this.fetchAssets(); // 保存后刷新列表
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
/* 1. 布局重塑 */
.art-full-wrapper {
  min-height: calc(100vh - 50px);
  width: 100%;
  position: relative;
  background-color: #F8FAFC;
}

.top-navigation {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 40px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid #E2E8F0;
  position: sticky;
  top: 0;
  z-index: 100;
  height: 64px;
}

/* 2. 状态指示灯样式 */
.system-status {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #64748B;
  font-weight: 600;

  .status-pulse {
    width: 8px;
    height: 8px;
    background: #10B981;
    border-radius: 50%;
    position: relative;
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

/* 3. 分页与 Tabs 统一样式 */
::v-deep .clean-tabs {
  .el-tabs__header { margin: 0; }
  .el-tabs__nav-wrap::after { display: none; }
  .el-tabs__active-bar { background-color: #0F172A; height: 3px; border-radius: 3px; }
  .el-tabs__item {
    font-weight: 700;
    color: #94A3B8;
    height: 64px;
    line-height: 64px;
    font-size: 15px;
    &.is-active { color: #0F172A; }
  }
}

.content-viewport {
  width: 100%;
  padding: 32px 40px;
  box-sizing: border-box;
}

.matrix-footer {
  margin-top: 40px;
  padding: 30px 0;
  display: flex;
  justify-content: center;
}

.page-fade-enter-active, .page-fade-leave-active { transition: all 0.25s ease; }
.page-fade-enter, .page-fade-leave-to { opacity: 0; transform: translateY(10px); }
</style>

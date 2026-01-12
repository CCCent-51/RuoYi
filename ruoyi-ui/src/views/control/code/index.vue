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
                :domains="domains"
                @open-config="openConfigWizard"
                @remove-asset="removeAsset"
                @deploy="handleDeploy"
                @update-code="handleUpdateCode"
                @redeploy="handleRedeploy"
                @apply-ssl="handleApplySSL"
              />

              <div class="matrix-footer" v-if="domains.length > 0">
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
import { deleteAsset, getInstalledAssets, updateAssetConfig, deploySource, updateSource } from '@/api/system/source';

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
      refreshTimer: null,
      // 部署轮询器
      deployPollingTimers: {}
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
    // 清除所有部署轮询器
    Object.values(this.deployPollingTimers).forEach(timer => clearInterval(timer));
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

          // 检查是否有部署中的资产，如果有则开启轮询
          this.checkAndStartDeployPolling();
        }
      } catch (err) {
        console.error('资产列表加载失败:', err);
        this.$message.error('资产列表加载失败');
      } finally {
        this.globalLoading = false;
      }
    },

    // 检查并启动部署状态轮询
    checkAndStartDeployPolling() {
      const deployingAssets = this.domains.filter(item => item.deployStatus === 1);

      deployingAssets.forEach(asset => {
        if (!this.deployPollingTimers[asset.id]) {
          this.startDeployPolling(asset.id);
        }
      });

      // 清理已完成的轮询器
      Object.keys(this.deployPollingTimers).forEach(assetId => {
        const assetExists = this.domains.some(item => item.id === parseInt(assetId));
        if (!assetExists) {
          clearInterval(this.deployPollingTimers[assetId]);
          delete this.deployPollingTimers[assetId];
        }
      });
    },

    // 启动部署状态轮询
    startDeployPolling(assetId) {
      if (this.deployPollingTimers[assetId]) {
        clearInterval(this.deployPollingTimers[assetId]);
      }

      let attempts = 0;
      const maxAttempts = 50; // 最多轮询 25 秒（0.5秒 * 50）

      this.deployPollingTimers[assetId] = setInterval(async () => {
        attempts++;

        if (attempts >= maxAttempts) {
          clearInterval(this.deployPollingTimers[assetId]);
          delete this.deployPollingTimers[assetId];
          return;
        }

        try {
          // 这里应该调用获取单个资产详情的接口
          // 为了简单起见，我们直接刷新整个列表
          const params = {
            page: this.currentPage,
            size: this.pageSize
          };
          const res = await getInstalledAssets(params);

          if (res.code === 200) {
            const updatedAsset = res.data.rows.find(item => item.id === assetId);

            // 如果资产不存在或部署已完成/失败，停止轮询
            if (!updatedAsset || updatedAsset.deployStatus !== 1) {
              clearInterval(this.deployPollingTimers[assetId]);
              delete this.deployPollingTimers[assetId];

              // 更新本地数据
              const index = this.domains.findIndex(item => item.id === assetId);
              if (index !== -1 && updatedAsset) {
                this.$set(this.domains, index, updatedAsset);
              }

              // 显示部署结果
              if (updatedAsset) {
                if (updatedAsset.deployStatus === 2) {
                  this.$notify({
                    title: '部署成功',
                    message: `资产 ${updatedAsset.title} 部署完成`,
                    type: 'success'
                  });
                } else if (updatedAsset.deployStatus === 3) {
                  this.$notify({
                    title: '部署失败',
                    message: `资产 ${updatedAsset.title} 部署失败，请查看日志`,
                    type: 'error'
                  });
                }
              }
            }
          }
        } catch (error) {
          console.error('轮询部署状态失败:', error);
        }
      }, 60); // 每0.5秒轮询一次
    },

    // 处理部署
    async handleDeploy(assetId) {
      try {
        await this.$confirm('确定要开始部署吗？这将会在服务器上安装源码。', '确认部署', {
          confirmButtonText: '开始部署',
          cancelButtonText: '取消',
          type: 'info'
        });

        this.globalLoading = true;
        const res = await deploySource(assetId);

        if (res.code === 200) {
          this.$message.success('部署已开始，请稍候...');
          // 启动轮询
          this.startDeployPolling(assetId);
          // 刷新列表
          await this.fetchAssets(true);
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('部署启动失败');
        }
      } finally {
        this.globalLoading = false;
      }
    },

    // 处理更新代码
    async handleUpdateCode(assetId) {
      try {
        await this.$confirm('确定要更新代码吗？这将重新部署源码到服务器。', '确认更新', {
          confirmButtonText: '开始更新',
          cancelButtonText: '取消',
          type: 'warning'
        });

        this.globalLoading = true;
        const res = await updateSource(assetId);

        if (res.code === 200) {
          this.$message.success('代码更新已开始，请稍候...');
          // 启动轮询
          this.startDeployPolling(assetId);
          // 刷新列表
          await this.fetchAssets(true);
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('更新启动失败');
        }
      } finally {
        this.globalLoading = false;
      }
    },

    // 处理重新部署
    async handleRedeploy(assetId) {
      try {
        await this.$confirm('确定要重新部署吗？这将重新执行部署流程。', '确认重新部署', {
          confirmButtonText: '重新部署',
          cancelButtonText: '取消',
          type: 'warning'
        });

        this.globalLoading = true;
        const res = await deploySource(assetId);

        if (res.code === 200) {
          this.$message.success('重新部署已开始，请稍候...');
          // 启动轮询
          this.startDeployPolling(assetId);
          // 刷新列表
          await this.fetchAssets(true);
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('重新部署失败');
        }
      } finally {
        this.globalLoading = false;
      }
    },

    async removeAsset(id) {
      try {
        await this.$confirm('确定要移除这个资产吗？此操作将删除所有相关配置。', '确认移除', {
          confirmButtonText: '确定移除',
          cancelButtonText: '取消',
          type: 'warning'
        });

        const res = await deleteAsset(id);
        if (res.code === 200){
          this.$message.success('资产移除成功');
          // 停止该资产的轮询
          if (this.deployPollingTimers[id]) {
            clearInterval(this.deployPollingTimers[id]);
            delete this.deployPollingTimers[id];
          }
          await this.fetchAssets();
        }
      } catch (err) {
        if (err !== 'cancel') {
          this.$message.error('资产移除失败');
        }
      }
    },

    // 处理申请SSL证书
    async handleApplySSL(assetId) {
      try {
        this.$message.info('SSL证书申请功能正在开发中...');
        // TODO: 调用申请SSL证书的接口
      } catch (error) {
        this.$message.error('操作失败');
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
          this.$message.success('配置保存成功');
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
/* 1. 基础容器：背景色透传与流畅过渡 */
.art-full-wrapper {
  min-height: calc(100vh - 50px);
  width: 100%;
  position: relative;
  background-color: var(--app-main-bg) !important;
  transition: background-color 0.3s ease;
  overflow-x: hidden;
}

/* 2. 顶部导航：磨砂玻璃质感 + 主题边框 */
.top-navigation {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 40px;
  /* 使用主题卡片色的透明版，营造玻璃感 */
  background: rgba(var(--current-theme-rgb, "255,255,255"), 0.03);
  backdrop-filter: blur(15px);
  -webkit-backdrop-filter: blur(15px);
  border-bottom: 1px solid var(--card-border);
  position: sticky;
  top: 0;
  z-index: 100;
  height: 64px;
}

/* 3. 系统状态指示灯：使用主题色(var(--current-theme)) */
.system-status {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  color: var(--text-main);
  background: var(--card-bg);
  padding: 6px 16px;
  border-radius: 20px;
  border: 1px solid var(--card-border);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);

  .status-pulse {
    width: 8px;
    height: 8px;
    background: var(--current-theme); /* 随主题变色 */
    border-radius: 50%;
    position: relative;
    box-shadow: 0 0 8px var(--current-theme);

    &::after {
      content: "";
      position: absolute;
      width: 100%; height: 100%;
      background: inherit;
      border-radius: inherit;
      animation: pulse-ring 2s infinite;
    }
  }
}

@keyframes pulse-ring {
  0% { transform: scale(1); opacity: 0.6; }
  100% { transform: scale(3); opacity: 0; }
}

/* 4. Tabs 深度适配：文字色与激活条 */
::v-deep .clean-tabs {
  .el-tabs__header { margin: 0; }
  .el-tabs__nav-wrap::after { display: none; }
  .el-tabs__active-bar {
    background-color: var(--current-theme);
    height: 3px;
    border-radius: 3px;
  }
  .el-tabs__item {
    font-weight: 600;
    color: var(--text-main);
    opacity: 0.7;
    height: 64px;
    line-height: 64px;
    font-size: 15px;
    transition: all 0.3s;
    &.is-active {
      color: var(--text-title);
      opacity: 1;
    }
    &:hover {
      color: var(--current-theme);
      opacity: 1;
    }
  }
}

/* 5. 视口与布局 */
.content-viewport {
  width: 100%;
  padding: 30px 40px;
  box-sizing: border-box;
}

/* 6. 分页器：背景与按钮主题化 */
.matrix-footer {
  margin-top: 40px;
  padding-bottom: 30px;
  display: flex;
  justify-content: center;

  ::v-deep .flat-pagination {
    background: var(--card-bg) !important;
    padding: 10px 20px;
    border-radius: 12px;
    border: 1px solid var(--card-border);

    .el-pagination__total, .el-pagination__jump {
      color: var(--text-main);
    }

    button, .el-pager li {
      background-color: transparent !important;
      color: var(--text-main);
      border: 1px solid var(--card-border);
      margin: 0 3px;
      border-radius: 6px;
      &:hover {
        color: var(--current-theme) !important;
      }
      &.active {
        background-color: var(--current-theme) !important;
        border-color: var(--current-theme);
        color: #ffffff !important;
      }
    }
  }
}

/* 7. 动画过渡 */
.page-fade-enter-active, .page-fade-leave-active {
  transition: all 0.3s ease;
}
.page-fade-enter {
  opacity: 0;
  transform: translateY(10px);
}
.page-fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* 8. 针对深色模式(Cyber/Dark)的特殊微调 */
[class*="theme-cyber"], [class*="theme-dark"] {
  .top-navigation {
    background: rgba(0, 0, 0, 0.4);
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.4);
  }
  .matrix-footer .flat-pagination {
    box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
  }
}
</style>

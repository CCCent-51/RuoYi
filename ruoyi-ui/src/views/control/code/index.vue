<template>
  <div class="code-style">
    <el-tabs v-model="activeName" @tab-click="handleClick">
      <el-tab-pane label="已下载" name="first">
        <DomainCardList 
          :current-page="currentPage"
          :page-size="pageSize"
          :domains="domains"
          @open-config="openConfigWizard"
          @total-changed="handleTotalChanged"
        />
        <div class="pagination-container">
          <el-pagination
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            :current-page="currentPage"
            :page-sizes="pageSizes"
            :page-size="pageSize"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
          >
          </el-pagination>
        </div>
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
      lastOpenedDomainId: null,
      // 域名数据
      domains: [],
      // 分页相关
      currentPage: 1,
      pageSizes: [12, 60, 120, 240],
      pageSize: 12,
      total: 152 // 预先设置总条数
    };
  },
  mounted() {
    // 初始化域名数据（这里可以从API获取，暂时使用模拟数据）
    this.initDomains();
  },
  methods: {
    initDomains() {
      // 生成测试数据
      const titles = ['电商平台', '社交应用', '新闻网站', '博客系统', '论坛社区', '教育平台', '金融应用', '医疗系统'];
      const data = [];
      
      // 添加原始数据
      data.push(
        {
          id: 1,
          title: '亚马逊amazon',
          version: "v1.0.2",
          frontendEntry: 'ngxhgckt',
          frontendUrl: [
            'https://www.amazan-cojp.online/ngxhgckt',
            'https://amazuo-products.com/ngxhgckt',
            'https://www.amazan-jp-com.online/ngxhgckt',
            'https://www.amazan-ad-com.online/ngxhgckt',
            'https://www.amazan-jpwr-com.online/ngxhgckt',
            'https://www.amazan-jpsad-com.online/ngxhgckt',
            'https://www.amazan-sag-com.online/ngxhgckt',
            'https://www.amazan-htrh-com.online/ngxhgckt',
            'com.online/ngxhgckt'
          ],
          remark: "可钓账户/钓卡，钓账户需要在设置中开启登录同步",
        },
        {
          id: 2,
          title: '叮咚鸡',
          version: "v0.1.2",
          frontendEntry: 'AKFDUK',
          frontendUrl: [
            'https://amazuo-products.com/AKFDUK',
          ],
          remark: "叮咚鸡电商平台，支持多种支付方式，提供优质的商品和服务",
        }
      );
      
      // 生成测试数据，确保id不重复
      for (let i = 3; i <= 152; i++) {
        const title = `${titles[Math.floor(Math.random() * titles.length)]} ${i}`;
        const frontendEntry = this.generateRandomString();
        data.push({
          id: i,
          title: title,
          version: `v${Math.floor(Math.random() * 10)}.${Math.floor(Math.random() * 10)}.${Math.floor(Math.random() * 10)}`,
          frontendEntry: frontendEntry,
          frontendUrl: [`https://example.com/${title.toLowerCase().replace(/\s+/g, '-')}/${frontendEntry}`],
          remark: `${title}是一个功能完整的应用系统，支持多种业务场景和用户需求。`,
        });
      }
      
      this.domains = data;
    },
    generateRandomString(length = 6) {
      const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789';
      let result = '';
      for (let i = 0; i < length; i++) {
        result += chars.charAt(Math.floor(Math.random() * chars.length));
      }
      return result;
    },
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
    // 分页相关方法
    handleSizeChange(val) {
      this.pageSize = val;
      this.currentPage = 1; // 切换每页显示数量时重置到第一页
    },
    handleCurrentChange(val) {
      this.currentPage = val;
    },
    handleTotalChanged(total) {
      this.total = total;
    },
    handleSave(updatedDomain) {
      // 查找并更新domains数组中的对应域名
      const index = this.domains.findIndex(domain => domain.id === updatedDomain.id);
      if (index !== -1) {
        this.domains.splice(index, 1, updatedDomain);
        this.$message.success('域名配置已更新！');
      }
    }
  },
};
</script>
<style>
.code-style {
  padding-left: 20px;
  padding-right: 50px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px 0;
  background-color: #f8f9fa;
  border-radius: 8px;
  margin-left: -20px;
  margin-right: -50px;
}
</style>

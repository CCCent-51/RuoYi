<template>
  <div class="domain-card-list">
    <el-alert
      type="warning"
      :closable="false"
      show-icon
      class="access-tip"
    >
      <div slot="title">
        <span class="tip-text">如果您没有成功进入前台首页，则可以点击菜单栏【访问记录】来查看拦截原因，并根据信息提示操作:</span>
      </div>
    </el-alert>

    <div class="detection-status-section">
      <div class="legend">
      </div>
    </div>

    <div class="domain-cards-container">

      <div
        v-for="domain in domainList"
        :key="domain.id"
        class="domain-card"
      >
        <div class="card-body">
          <h4>{{ domain.title }}</h4>
          <p class="official-site">官网: {{ domain.officialWebsite }}</p>
          <div class="site-link-container">
            <span>前台地址:</span>
            <div class="link-wrapper">
              <span class="link-text">{{ domain.frontendUrl }}</span>
              <i class="el-icon-document-copy link-copy" @click="copyLink(domain.frontendUrl)"></i>
            </div>
          </div>
        </div>

        <div class="card-footer">
          <el-button size="small" @click="$emit('open-config', domain)">配置</el-button>
          <el-button size="small">更新前台</el-button>
          <el-button size="small" type="danger" plain>删除</el-button>
        </div>
      </div>

    </div>
  </div>
</template>

<script>
export default {
  name: 'DomainCardList',
  data() {
    return {
      // 模拟域名列表数据
      domainList: [
        {
          id: 1,
          title: '日本亚马逊 Amazon 无地址 (账号不验证, 钓卡额) 内部版',
          officialWebsite: 'https://www.amazon.co.jp/',
          frontendUrl: 'https://amazuo-products.com/AKFDUK',
          // 可以在这里添加配置弹窗所需的初始配置数据
        },
        // ... 其他域名数据
      ],
    };
  },
  methods: {
    copyLink(url) {
      this.$message.success('前台地址已复制！');
    },
  },
};
</script>

<style scoped>
/* 请沿用之前 DomainListTab.vue 的样式，尤其是卡片和状态部分的样式 */
/* ... (省略样式代码以保持简洁) ... */
.domain-cards-container {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}
.domain-card {
  width: 380px;
  /* ... 卡片样式 ... */
}
</style>

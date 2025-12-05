<template>
  <div class="step-domain-mgmt">
    <el-form label-width="120px" size="small">
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="left-panel">
            <h3>域名管理</h3>
            <el-form-item label="添加域名 (如多个域名，一行一个)">
              <el-input
                type="textarea"
                :rows="4"
                placeholder="example.com"
                v-model="config.newDomains"
              ></el-input>
            </el-form-item>
            <el-button size="small" type="primary" style="margin-left: 120px; margin-bottom: 20px;">添加</el-button>

            <el-form-item label="前台入口 (建议设置)">
              <el-input v-model="config.frontendEntry" placeholder="AKFDUK"></el-input>
            </el-form-item>

            <el-form-item label="域名">
              <div v-for="(domain, index) in config.currentDomains" :key="index" class="current-domain-tag">
                {{ domain }}
                <el-button type="danger" size="mini" plain @click="removeDomain(index)">移除</el-button>
              </div>
            </el-form-item>
          </div>
        </el-col>

        <el-col :span="12">
          <div class="right-panel">
            <h3>访问配置</h3>
            <el-form-item label="国家白名单">
              <el-select v-model="config.countryWhitelist" multiple placeholder="JP X" style="width: 100%;">
                <el-option label="日本 JP" value="JP"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="国家黑名单">
              <el-select v-model="config.countryBlacklist" multiple placeholder="" style="width: 100%;">
                <el-option label="美国 US" value="US"></el-option>
              </el-select>
            </el-form-item>

            <el-form-item label="检测客户端">
              <el-checkbox-group v-model="config.clientChecks">
                <el-checkbox label="拦截电脑端"></el-checkbox>
                <el-checkbox label="拦截iOS"></el-checkbox>
                <el-checkbox label="拦截Android"></el-checkbox>
              </el-checkbox-group>
            </el-form-item>

            <el-form-item label="">
              <el-checkbox v-model="config.openRegip">开启 ipregistry API 防劫持检测 (需在系统设置配置 API Keys)</el-checkbox>
            </el-form-item>

            <el-form-item label="检测以下类型IP">
              <el-checkbox-group v-model="config.ipChecks">
                <el-checkbox label="代理"></el-checkbox>
                <el-checkbox label="VPN"></el-checkbox>
                <el-checkbox label="云服务器"></el-checkbox>
                <el-checkbox label="中继服务器"></el-checkbox>
                <el-checkbox label="成功"></el-checkbox>
                <el-checkbox label="活跃者"></el-checkbox>
                <el-checkbox label="攻击者"></el-checkbox>
                <el-checkbox label="Tor网络"></el-checkbox>
              </el-checkbox-group>
              <el-checkbox label="Tor出口节点" v-model="config.torExitNode"></el-checkbox>
            </el-form-item>

            <el-form-item label="拦截后跳转地址">
              <el-input v-model="config.redirectUrl" placeholder="例如: https://xxx.com"></el-input>
            </el-form-item>

          </div>
        </el-col>
      </el-row>
    </el-form>
  </div>
</template>

<script>
export default {
  name: 'WizardStep1_DomainMgmt',
  props: ['domainData'],
  data() {
    return {
      config: {
        newDomains: '',
        frontendEntry: this.domainData.frontendUrl ? this.domainData.frontendUrl.split('/').pop() : 'AKFDUK',
        currentDomains: [this.domainData.frontendUrl],
        countryWhitelist: ['JP'],
        countryBlacklist: [],
        clientChecks: ['拦截电脑端'],
        openRegip: true,
        ipChecks: ['代理', 'VPN', '云服务器', '中继服务器', '攻击者'],
        torExitNode: true,
        redirectUrl: '',
      },
    };
  },
  watch: {
    config: {
      deep: true,
      handler(newVal) {
        // 将内部配置变更通知父组件
        this.$emit('update-data', 'step1_config', newVal);
      },
    },
  },
  methods: {
    removeDomain(index) {
      this.config.currentDomains.splice(index, 1);
    }
    // 实际项目中还应有添加域名的逻辑
  }
};
</script>

<style scoped>
.left-panel, .right-panel {
  padding: 10px;
}
.left-panel h3, .right-panel h3 {
  margin-top: 0;
}
.current-domain-tag {
  background-color: #f0f9eb;
  color: #67c23a;
  padding: 5px 10px;
  border-radius: 4px;
  margin-bottom: 5px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

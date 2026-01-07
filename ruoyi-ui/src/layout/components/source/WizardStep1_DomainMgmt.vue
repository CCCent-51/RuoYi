<template>
  <div class="step-content-anim">
    <div class="content-section">
      <div class="section-header">域名绑定管理</div>

      <div class="domain-input-box">
        <el-input
          v-model="newDomainText"
          type="textarea"
          :rows="3"
          placeholder="请输入域名(一行一个)，例如：&#10;domain1.com&#10;domain2.com"
          class="custom-textarea"
        />
        <el-button type="primary" icon="el-icon-plus" @click="addMultipleDomains">批量添加</el-button>
      </div>

      <div class="field-item">
        <label>前台入口路径 (随机生成或自定义)</label>
        <el-input
          v-model="localEntry"
          placeholder="例如: login"
          @input="handleEntryChange"
        />
      </div>

      <div class="domain-display-list">
        <div v-for="(url, index) in domainData.frontendUrl" :key="index" class="domain-tag">
          <span>{{ url }}</span>
          <i class="el-icon-close" @click="removeDomain(index)"></i>
        </div>
        <div v-if="!domainData.frontendUrl || !domainData.frontendUrl.length" class="empty-holder">尚未配置访问域名</div>
      </div>
    </div>

    <div class="content-section">
      <div class="section-header">访问安全拦截</div>
      <div class="switch-grid">
        <div class="switch-card">
          <span>使用 Ipregistry 防红</span>
          <el-switch :value="domainData.useIpRegistry" @change="(val) => $emit('update-data', 'useIpRegistry', val)" />
        </div>
        <div class="switch-card">
          <span>拦截 PC 设备</span>
          <el-switch :value="domainData.blockComputer" @change="(val) => $emit('update-data', 'blockComputer', val)" />
        </div>
        <div class="switch-card">
          <span>拦截 IOS 设备</span>
          <el-switch :value="domainData.blockIOS" @change="(val) => $emit('update-data', 'blockIOS', val)" />
        </div>
        <div class="switch-card">
          <span>拦截 Android 设备</span>
          <el-switch :value="domainData.blockAndroid" @change="(val) => $emit('update-data', 'blockAndroid', val)" />
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'WizardStep1_DomainMgmt',
  props: {
    domainData: { type: Object, required: true }
  },
  data() {
    return {
      newDomainText: '',
      localEntry: this.domainData.frontendEntry || ''
    };
  },
  created() {
    // 如果入口为空，自动初始化一个
    if (!this.localEntry) {
      this.localEntry = this.generateRandomString(6);
      this.$emit('update-data', 'frontendEntry', this.localEntry);
    }
  },
  methods: {
    generateRandomString(length = 6) {
      const chars = 'abcdefghijklmnopqrstuvwxyz0123456789';
      let result = '';
      for (let i = 0; i < length; i++) {
        result += chars.charAt(Math.floor(Math.random() * chars.length));
      }
      return result;
    },
    handleEntryChange(val) {
      this.$emit('update-data', 'frontendEntry', val);
    },
    addMultipleDomains() {
      if (!this.newDomainText.trim()) return;

      const entry = this.localEntry || 'index';
      const lines = this.newDomainText.split('\n')
        .map(d => d.trim().replace(/\/$/, '')) // 去除首尾空格和末尾斜杠
        .filter(d => d && d.length > 0);

      const currentUrls = [...(this.domainData.frontendUrl || [])];
      let addedCount = 0;

      lines.forEach(domain => {
        const fullDomain = `${domain}/${entry}`;
        if (!currentUrls.includes(fullDomain)) {
          currentUrls.push(fullDomain);
          addedCount++;
        }
      });

      if (addedCount > 0) {
        this.$emit('update-data', 'frontendUrl', currentUrls);
        this.$message.success(`成功添加 ${addedCount} 个域名`);
        this.newDomainText = '';
      } else {
        this.$message.warning('域名已存在或格式不正确');
      }
    },
    removeDomain(index) {
      this.$confirm('确定要删除这个域名配置吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }).then(() => {
        const currentUrls = [...(this.domainData.frontendUrl || [])];
        currentUrls.splice(index, 1);
        this.$emit('update-data', 'frontendUrl', currentUrls);
      }).catch(() => {});
    },
  },
};
</script>

<style scoped lang="scss">
.section-header {
  font-size: 16px; font-weight: 800; color: #1e293b; margin-bottom: 20px;
  display: flex; align-items: center;
  &::before { content: ''; width: 4px; height: 18px; background: #409eff; border-radius: 10px; margin-right: 10px; }
}

.content-section { margin-bottom: 40px; }

.domain-input-box {
  display: flex; gap: 15px; margin-bottom: 20px;
  .custom-textarea { flex: 1; }
}

.field-item {
  margin-bottom: 20px;
  label { display: block; font-size: 13px; font-weight: 700; color: #64748b; margin-bottom: 8px; }
}

.domain-display-list {
  background: #f8fafc; border-radius: 12px; padding: 15px; border: 1px solid #f1f5f9;
  display: flex; flex-wrap: wrap; gap: 10px; min-height: 100px;
  .domain-tag {
    background: #fff; border: 1px solid #e2e8f0; padding: 6px 12px; border-radius: 8px;
    font-size: 13px; color: #475569; display: flex; align-items: center; gap: 8px;
    i { cursor: pointer; color: #94a3b8; transition: 0.2s; &:hover { color: #ef4444; } }
  }
  .empty-holder { width: 100%; text-align: center; color: #cbd5e1; padding-top: 25px; font-size: 13px; }
}

.switch-grid {
  display: grid; grid-template-columns: 1fr 1fr; gap: 15px;
  .switch-card {
    padding: 15px 20px; background: #f8fafc; border-radius: 12px;
    display: flex; justify-content: space-between; align-items: center;
    span { font-size: 14px; font-weight: 600; color: #475569; }
  }
}
</style>

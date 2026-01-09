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
        <div v-for="(url, index) in domainData.fullUrl" :key="index" class="domain-tag">
          <span>{{ url }}</span>
          <i class="el-icon-close" @click="removeDomain(index)"></i>
        </div>
        <div v-if="!domainData.fullUrl || !domainData.fullUrl.length" class="empty-holder">尚未配置访问域名</div>
      </div>
    </div>

    <div class="content-section">
      <div class="section-header">访问安全拦截</div>
      <div class="switch-grid">
        <div class="switch-card">
          <span>使用 Ipregistry 防红</span>
          <el-switch :value="domainData.useIpRegistry===1" @change="(val) => $emit('update-data', 'useIpRegistry', val)" />
        </div>
        <div class="switch-card">
          <span>拦截 PC 设备</span>
          <el-switch :value="domainData.blockComputer===1" @change="(val) => $emit('update-data', 'blockComputer', val)" />
        </div>
        <div class="switch-card">
          <span>拦截 IOS 设备</span>
          <el-switch :value="domainData.blockIOS===1" @change="(val) => $emit('update-data', 'blockIOS', val)" />
        </div>
        <div class="switch-card">
          <span>拦截 Android 设备</span>
          <el-switch :value="domainData.blockAndroid===1" @change="(val) => $emit('update-data', 'blockAndroid', val)" />
        </div>
      </div>
    </div>

    <!-- 新增：国家白名单设置 -->
    <div class="content-section">
      <div class="section-header">国家地区白名单</div>
      <div class="field-item">
        <label>允许访问的国家代码 (ISO 3166-1 alpha-2)</label>
        <el-select v-model="countryWhitelist" multiple collapse-tags style="width: 100%" placeholder="请选择国家（可多选）">
          <el-option v-for="item in countryNameList" :key="item.value" :label="item.text" :value="item.value" />
        </el-select>
        <p class="hint-text">留空表示允许所有国家访问.</p>
      </div>

      <div class="tag-display-area">
        <el-tag
          v-for="(country, index) in countryWhitelist"
          :key="country"
          closable
          @close="removeCountry(index)"
          class="country-tag"
        >
          {{ country }}
        </el-tag>
        <div v-if="!countryWhitelist.length" class="empty-holder">未设置国家白名单，允许所有国家访问</div>
      </div>
    </div>

    <!-- 新增：SSL证书邮箱 -->
    <div class="content-section">
      <div class="section-header">SSL证书配置</div>
      <div class="field-item">
        <label>证书申请邮箱 (用于SSL证书申请)</label>
        <el-input
          :value="domainData.certificateEmail"
          placeholder="admin@example.com"
          @input="(val) => $emit('update-data', 'certificateEmail', val)"
        />
        <p class="hint-text">用于Let's Encrypt证书申请和到期提醒</p>
      </div>
    </div>
    <!-- 新增：错误文案 -->
    <div class="field-item">
      <label>错误提示文案</label>
      <el-input
        :value="domainData.errorMessage"
        type="textarea"
        :rows="2"
        placeholder="当访问被拦截时显示的错误信息..."
        @input="(val) => $emit('update-data', 'errorMessage', val)"
      />
    </div>
  </div>
</template>

<script>
import {getDicts} from "@/api/system/dict/data";

export default {
  name: 'WizardStep1_DomainMgmt',
  props: {
    domainData: { type: Object, required: true }
  },
  data() {
    return {
      newDomainText: '',
      countryNameList: [],
      localEntry: this.domainData.frontendEntry || '',
      countryWhitelist: this.domainData.countryWhitelist || []
    };
  },
  watch: {
    'domainData.countryWhitelist': {
      handler(newVal) {
        this.countryWhitelist = newVal || [];
      },
      deep: true
    },
    countryWhitelist: {
      handler(newVal) {
        this.$emit('update-data', 'countryWhitelist', newVal);
      },
      deep: true
    }
  },
  created() {
    this.loadDictData()
    if (!this.localEntry) {
      this.localEntry = this.generateRandomString(6);
      this.$emit('update-data', 'frontendEntry', this.localEntry);
    }
    // 初始化国家白名单显示
    if (this.countryWhitelist) {
      this.countryWhitelist = this.domainData.countryWhitelist;
      this.$emit('update-data', 'countryWhitelist', this.countryWhitelist);
    }
  },
  methods: {
    async loadDictData() {
      try {
        const [countryRes] = await Promise.all([
          getDicts("country_name")
        ]);
        this.countryNameList = countryRes.data.map(item => ({
          value: item.dictValue,
          text: item.dictLabel
        }));
      } catch (error) {
        console.error("加载字典数据失败：", error);
        this.$message.error("字典数据加载失败");
      }
    },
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
        .map(d => d.trim().replace(/\/$/, ''))
        .filter(d => d && d.length > 0);

      const currentUrls = [...(this.domainData.fullUrl || [])];
      let addedCount = 0;

      lines.forEach(domain => {
        const fullDomain = `${domain}/${entry}`;
        if (!currentUrls.includes(fullDomain)) {
          currentUrls.push(fullDomain);
          addedCount++;
        }
      });

      if (addedCount > 0) {
        this.$emit('update-data', 'fullUrl', currentUrls);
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
        const currentUrls = [...(this.domainData.fullUrl || [])];
        currentUrls.splice(index, 1);
        this.$emit('update-data', 'fullUrl', currentUrls);
      }).catch(() => {});
    },
    removeCountry(index) {
      this.countryWhitelist.splice(index, 1);
      this.$emit('update-data', 'countryWhitelist', this.countryWhitelist);
    }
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
  .hint-text { font-size: 12px; color: #94a3b8; margin-top: 5px; }
}

.domain-display-list, .tag-display-area {
  background: #f8fafc; border-radius: 12px; padding: 15px; border: 1px solid #f1f5f9;
  display: flex; flex-wrap: wrap; gap: 10px; min-height: 100px;
  .domain-tag, .country-tag {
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

.country-tag {
  ::v-deep .el-tag__close { color: #94a3b8; &:hover { color: #ef4444; } }
}
</style>

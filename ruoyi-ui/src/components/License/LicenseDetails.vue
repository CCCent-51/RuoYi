<template>
  <div class="license-details">
    <div class="license-header">
      <h3>许可证信息</h3>
      <el-tag :type="statusTagType">{{ activationStatusText }}</el-tag>
    </div>

    <el-card v-if="isActivated" class="license-info">
      <div class="info-item">
        <span class="label">到期时间：</span>
        <span class="value">{{ formatDate(licenseInfo.expiryDate) }}</span>
      </div>
      <div class="info-item">
        <span class="label">剩余天数：</span>
        <span class="value" :class="{ 'expiring': isExpiringSoon, 'expired': isExpired }">
          {{ daysRemaining }}天
        </span>
      </div>
      <div class="info-item">
        <span class="label">硬件指纹：</span>
        <span class="value fingerprint">{{ licenseInfo.hardwareHash }}</span>
      </div>
      <div v-if="licenseInfo.features.length" class="info-item">
        <span class="label">功能特性：</span>
        <div class="features">
          <el-tag
            v-for="feature in licenseInfo.features"
            :key="feature"
            size="small"
            class="feature-tag"
          >
            {{ feature }}
          </el-tag>
        </div>
      </div>
    </el-card>

    <el-card v-else class="not-activated">
      <p>当前未激活许可证</p>
      <el-button type="primary" @click="showActivationDialog">
        立即激活
      </el-button>
    </el-card>
  </div>
</template>

<script>
import { mapState, mapGetters, mapActions } from 'vuex';

export default {
  name: 'LicenseDetails',

  computed: {
    ...mapState('license', ['isActivated', 'licenseInfo']),
    ...mapGetters('license', [
      'daysRemaining',
      'isExpiringSoon',
      'isExpired',
      'activationStatusText'
    ]),

    statusTagType() {
      if (!this.isActivated) return 'info';
      if (this.isExpired) return 'danger';
      if (this.isExpiringSoon) return 'warning';
      return 'success';
    }
  },

  methods: {
    ...mapActions('license', ['showActivationDialog']),

    formatDate(dateString) {
      if (!dateString) return '未知';
      return new Date(dateString).toLocaleDateString('zh-CN');
    }
  },

  mounted() {
    // 组件加载时检查许可证状态
    this.$store.dispatch('license/checkLicenseStatus');
  }
};
</script>

<style scoped>
.license-details {
  max-width: 600px;
  margin: 0 auto;
}

.license-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.info-item {
  display: flex;
  margin-bottom: 15px;
  align-items: flex-start;
}

.label {
  font-weight: bold;
  min-width: 100px;
  color: #666;
}

.value {
  flex: 1;
}

.value.expiring {
  color: #e6a23c;
  font-weight: bold;
}

.value.expired {
  color: #f56c6c;
  font-weight: bold;
}

.fingerprint {
  font-family: monospace;
  font-size: 12px;
  word-break: break-all;
}

.features {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.feature-tag {
  margin-right: 5px;
}

.not-activated {
  text-align: center;
  padding: 40px;
}

.not-activated p {
  margin-bottom: 20px;
  color: #909399;
}
</style>

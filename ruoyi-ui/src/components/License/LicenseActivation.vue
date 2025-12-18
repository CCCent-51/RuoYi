<template>
  <div class="license-activation-system">
    <!-- 激活状态指示器 -->
    <div class="status-indicator" :class="statusClass" @click="showDialog">
      <i class="status-icon" :class="iconClass"></i>
      <span class="status-text">{{ activationStatusText }}</span>
      <el-tooltip v-if="isExpiringSoon" content="许可证即将过期，请及时续期" placement="top">
        <i class="el-icon-warning-outline warning-icon"></i>
      </el-tooltip>
    </div>

    <!-- 激活对话框 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="showActivationDialog"
      width="500px"
      :before-close="handleDialogClose"
      custom-class="license-dialog"
    >
      <!-- 步骤1: 输入激活码 -->
      <div v-if="activationStep === 1" class="activation-step">
        <div class="step-header">
          <h3>输入激活码</h3>
          <p>请输入您获得的许可证激活码</p>
        </div>

        <el-form @submit.native.prevent="handleActivate" class="activation-form">
          <el-form-item label="激活码">
            <el-input
              v-model="activationCode"
              placeholder="请输入激活码"
              :disabled="activationLoading"
              clearable
            ></el-input>
          </el-form-item>

          <div class="hardware-info">
            <p>设备指纹: {{ truncatedFingerprint }}</p>
            <el-tooltip content="复制设备指纹">
              <el-button
                type="text"
                icon="el-icon-document-copy"
                @click="copyFingerprint"
              ></el-button>
            </el-tooltip>
          </div>

          <el-alert
            v-if="lastActivationError"
            :title="lastActivationError"
            type="error"
            show-icon
            :closable="false"
          ></el-alert>

          <div class="dialog-actions">
            <el-button
              type="primary"
              :loading="activationLoading"
              :disabled="!activationCode"
              @click="handleActivate"
            >
              {{ activationLoading ? '激活中...' : '立即激活' }}
            </el-button>
            <el-button @click="handleDialogClose">取消</el-button>
          </div>
        </el-form>
      </div>

      <!-- 步骤2: 激活结果 -->
      <div v-else class="activation-result">
        <div class="result-content" :class="resultClass">
          <i class="result-icon" :class="resultIconClass"></i>
          <h3>{{ resultTitle }}</h3>
          <p>{{ resultMessage }}</p>

          <div v-if="isActivated" class="license-details">
            <el-descriptions title="许可证信息" :column="1" border>
              <el-descriptions-item label="到期时间">
                {{ formatDate(licenseInfo.expiryDate) }}
              </el-descriptions-item>
              <el-descriptions-item label="剩余时间">
                {{ daysRemaining }} 天
              </el-descriptions-item>
              <el-descriptions-item label="设备指纹">
                {{ truncatedFingerprint }}
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </div>

        <div class="result-actions">
          <el-button
            v-if="!isActivated"
            type="primary"
            @click="activationStep = 1"
          >
            重新输入
          </el-button>
          <el-button
            v-else
            type="success"
            @click="handleDialogClose"
          >
            开始使用
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { mapState, mapGetters, mapActions } from 'vuex';
import { fingerprintGenerator } from '@/utils/fingerprint';

export default {
  name: 'LicenseActivation',

  data() {
    return {
      activationCode: '',
      hardwareFingerprint: '',
      localLoading: false
    };
  },

  computed: {
    ...mapState('license', ['isActivated', 'licenseInfo']),
    ...mapGetters('license', ['daysRemaining', 'activationStatusText']),

    // 状态指示器样式
    statusClass() {
      return {
        'status-active': this.isActivated && !this.isExpired,
        'status-expiring': this.isExpiringSoon,
        'status-expired': this.isExpired,
        'status-inactive': !this.isActivated
      };
    },

    iconClass() {
      if (this.isExpired) return 'el-icon-close-circle';
      if (this.isExpiringSoon) return 'el-icon-warning';
      if (this.isActivated) return 'el-icon-success';
      return 'el-icon-question';
    },

    // 对话框标题
    dialogTitle() {
      return this.activationStep === 1 ? '许可证激活' : '激活结果';
    },

    // 截断显示的设备指纹
    truncatedFingerprint() {
      if (!this.hardwareFingerprint) return '计算中...';
      return `${this.hardwareFingerprint.substring(0, 16)}...`;
    },

    // 激活结果样式
    resultClass() {
      return {
        'result-success': this.isActivated,
        'result-error': !this.isActivated && this.activationStep === 2
      };
    },

    resultIconClass() {
      return this.isActivated ? 'el-icon-success' : 'el-icon-error';
    },

    resultTitle() {
      return this.isActivated ? '激活成功！' : '激活失败';
    },

    resultMessage() {
      if (this.isActivated) {
        return `许可证已成功激活，有效期至 ${this.formatDate(this.licenseInfo.expiryDate)}`;
      }
      return this.lastActivationError || '激活过程中出现错误';
    }
  },

  async mounted() {
    await this.initializeFingerprint();
    await this.initializeLicense();

    // 定期检查许可证状态（每小时一次）
    setInterval(() => {
      this.checkLicenseStatus();
    }, 60 * 60 * 1000);
  },

  methods: {
    ...mapActions('license', ['activateLicense', 'checkLicenseStatus']),

    // 初始化设备指纹
    async initializeFingerprint() {
      try {
        this.hardwareFingerprint = await fingerprintGenerator.generateStableFingerprint();
      } catch (error) {
        // console.error('设备指纹生成失败:', error);
        this.hardwareFingerprint = '生成失败';
      }
    },

    // 处理激活
    async handleActivate() {
      if (!this.activationCode.trim()) {
        this.$message.error('请输入激活码');
        return;
      }

      const result = await this.activateLicense(this.activationCode.trim());

      if (result.success) {
        this.$message.success(result.message);
      } else {
        this.$message.error(result.message);
      }
    },

    // 显示对话框
    showDialog() {
      this.clearError();
      this.activationCode = '';
      this.showActivationDialog();
    },

    // 处理对话框关闭
    handleDialogClose() {
      this.hideActivationDialog();
      this.clearError();
      this.activationCode = '';
    },

    // 复制设备指纹
    async copyFingerprint() {
      try {
        await navigator.clipboard.writeText(this.hardwareFingerprint);
        this.$message.success('设备指纹已复制到剪贴板');
      } catch (error) {
        // console.error('复制失败:', error);
        this.$message.error('复制失败');
      }
    },

    // 格式化日期
    formatDate(dateString) {
      if (!dateString) return '未知';
      return new Date(dateString).toLocaleString('zh-CN');
    }
  }
};
</script>

<style scoped lang="scss">
.license-activation-system {
  .status-indicator {
    display: inline-flex;
    align-items: center;
    padding: 8px 12px;
    border-radius: 4px;
    cursor: pointer;
    transition: all 0.3s ease;
    border: 1px solid #ebeef5;

    &:hover {
      background-color: #f5f7fa;
    }

    .status-icon {
      margin-right: 8px;
      font-size: 16px;
    }

    .warning-icon {
      margin-left: 8px;
      color: #e6a23c;
    }

    &.status-active {
      border-color: #67c23a;
      background-color: #f0f9ff;
      .status-icon { color: #67c23a; }
    }

    &.status-expiring {
      border-color: #e6a23c;
      background-color: #fdf6ec;
      .status-icon { color: #e6a23c; }
    }

    &.status-expired {
      border-color: #f56c6c;
      background-color: #fef0f0;
      .status-icon { color: #f56c6c; }
    }

    &.status-inactive {
      border-color: #909399;
      background-color: #f4f4f5;
      .status-icon { color: #909399; }
    }
  }
}

.license-dialog {
  .activation-step, .activation-result {
    .step-header, .result-content {
      text-align: center;
      margin-bottom: 20px;

      h3 {
        margin-bottom: 8px;
        color: #303133;
      }

      p {
        color: #606266;
        margin: 0;
      }
    }

    .hardware-info {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 8px 12px;
      background: #f5f7fa;
      border-radius: 4px;
      margin-bottom: 16px;

      p {
        margin: 0;
        font-family: 'Courier New', monospace;
        font-size: 12px;
      }
    }

    .dialog-actions, .result-actions {
      display: flex;
      justify-content: center;
      gap: 12px;
      margin-top: 20px;
    }
  }

  .activation-result {
    .result-content {
      .result-icon {
        font-size: 48px;
        margin-bottom: 16px;
      }

      &.result-success .result-icon {
        color: #67c23a;
      }

      &.result-error .result-icon {
        color: #f56c6c;
      }

      .license-details {
        margin-top: 20px;
        text-align: left;
      }
    }
  }
}
</style>

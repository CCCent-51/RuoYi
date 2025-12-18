<template>
  <div class="activation-container">
    <el-card class="activation-card" shadow="always">
      <div slot="header" class="card-header">
        <i class="el-icon-lock"></i>
        <span>软件授权管理</span>
      </div>

      <div v-if="!isActivated" class="activation-form">
        <el-alert
          title="系统处于未授权状态"
          description="请输入您的激活码以解锁系统完整功能。"
          type="warning"
          :closable="false"
          show-icon
          class="activation-alert"
        ></el-alert>

        <el-form :model="form" :rules="rules" ref="activationForm" label-position="top">
          <el-form-item label="设备硬件指纹" class="fingerprint-item">
            <div class="device-info-box">
              <code class="fingerprint-text">{{ truncatedFingerprint }}</code>
              <el-tooltip content="点击复制指纹" placement="top">
                <el-button
                  type="text"
                  icon="el-icon-document-copy"
                  @click="copyFingerprint"
                >复制</el-button>
              </el-tooltip>
            </div>
          </el-form-item>

          <el-form-item label="激活码" prop="activationCode">
            <el-input
              v-model="form.activationCode"
              placeholder="请输入授权激活码"
              clearable
              prefix-icon="el-icon-key"
              @keyup.enter.native="handleActivate"
            ></el-input>
          </el-form-item>
        </el-form>

        <div class="action-buttons">
          <el-button
            type="primary"
            :loading="activating"
            @click="handleActivate"
            class="activate-btn"
            icon="el-icon-check"
          >
            {{ activating ? '正在验证授权...' : '立即激活系统' }}
          </el-button>
          <el-button icon="el-icon-refresh" @click="checkLicenseStatus" :disabled="activating">
            刷新授权状态
          </el-button>
        </div>
      </div>

      <div v-else class="activation-success">
        <el-result
          icon="success"
          title="授权验证通过"
          :sub-title="`当前状态：已授权使用`"
        >
          <template slot="extra">
            <div class="success-actions">
              <el-button type="primary" size="medium" @click="goToHome" icon="el-icon-monitor">
                进入系统工作台
              </el-button>
              <el-button size="medium" @click="showLicenseDialog = true" icon="el-icon-info">
                查看详情
              </el-button>
            </div>
          </template>
        </el-result>
      </div>
    </el-card>

    <el-dialog
      title="授权许可证详细信息"
      :visible.sync="showLicenseDialog"
      width="480px"
      append-to-body
      custom-class="license-dialog"
    >
      <div class="detail-list">
        <div class="detail-item">
          <span class="label">绑定设备指纹:</span>
          <span class="value">{{ truncatedFingerprint }}</span>
        </div>
        <div class="detail-item">
          <span class="label">到期时间:</span>
          <span class="value highlight">{{ formattedExpiryDate }}</span>
        </div>
        <div class="detail-item">
          <span class="label">剩余可用天数:</span>
          <span class="value" :class="{'text-danger': remainingDays < 7}">{{ remainingDays }} 天</span>
        </div>
        <div class="detail-item">
          <span class="label">剩余下载次数:</span>
          <span class="value">{{ stats.remainingDownloads || 0 }} / {{ stats.maxDownloads || 0 }}</span>
        </div>
      </div>
      <div slot="footer">
        <el-button @click="showLicenseDialog = false">关闭窗口</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { fingerprintGenerator, updateServerOffset, getCorrectedDate } from '@/utils/fingerprint'
import { mapState, mapActions } from "vuex";

export default {
  name: 'ActivationPage',
  data() {
    return {
      form: { activationCode: '' },
      rules: {
        activationCode: [{ required: true, message: '请输入激活码', trigger: 'blur' }]
      },
      activating: false,
      hardwareFingerprint: '',
      showLicenseDialog: false
    }
  },
  computed: {
    // 🚨 核心：从 Vuex 获取状态，这样激活成功后数据会实时变动
    ...mapState('license', ['isActivated', 'stats']),

    truncatedFingerprint() {
      if (!this.hardwareFingerprint) return '读取中...';
      return this.hardwareFingerprint.substring(0, 8).toUpperCase() + '...' + this.hardwareFingerprint.slice(-8).toUpperCase();
    },

    formattedExpiryDate() {
      // 🚨 增加防御性编程，防止 stats 为空时报错
      if (this.stats && this.stats.tokenExpiryDate) {
        return this.stats.tokenExpiryDate;
      }
      return '加载中...';
    },

    remainingDays() {
      if (!this.stats || !this.stats.tokenExpiryDate) return 0;

      // 🚨 确保日期解析正确
      const expiry = new Date(this.stats.tokenExpiryDate);
      const now = getCorrectedDate();
      const diffTime = expiry.getTime() - now.getTime();
      const days = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
      return days > 0 ? days : 0;
    }
  },
  async created() {
    this.hardwareFingerprint = await fingerprintGenerator.generateStableFingerprint();
    // 进入页面先检查一次最新的授权详情
    this.checkLicenseStatus();
  },
  methods: {
    ...mapActions('license', ['activateLicense', 'getActivationDetail']),

    async handleActivate() {
      this.$refs.activationForm.validate(async (valid) => {
        if (!valid) return
        this.activating = true

        try {
          // 🚨 调用 Vuex 的 action 进行激活
          const success = await this.activateLicense(this.form.activationCode);

          if (success) {
            this.$message.success('系统已成功激活');
          } else {
            this.$message.error('激活失败，请检查激活码是否有效');
          }
        } catch (error) {
          this.$message.error(error.message || '网络异常');
        } finally {
          this.activating = false
        }
      })
    },

    async checkLicenseStatus() {
      // 🚨 调用同步方法获取最新详情
      await this.getActivationDetail();
    },

    async copyFingerprint() {
      try {
        await navigator.clipboard.writeText(this.hardwareFingerprint)
        this.$message.success('已复制');
      } catch (error) {
        this.$message.error('复制失败');
      }
    },

    goToHome() {
      this.$router.replace('/').then(() => {
        // 🚨 必须重刷，让 permission.js 重新走一遍，加载菜单
        window.location.reload();
      });
    }
  }
}
</script>

<style scoped>
.activation-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 20px;
}
.activation-card {
  width: 100%;
  max-width: 500px;
  border-radius: 12px;
}
.card-header {
  font-size: 18px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 10px;
}
.activation-alert {
  margin-bottom: 25px;
}
.device-info-box {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 15px;
  background: #f8f9fb;
  border: 1px solid #ebeef5;
  border-radius: 6px;
  margin-top: 5px;
}
.fingerprint-text {
  font-family: monospace;
  color: #409EFF;
  font-weight: bold;
}
.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 20px;
}
.activate-btn {
  width: 100%;
  height: 45px;
  font-size: 16px;
}
.success-actions {
  display: flex;
  gap: 15px;
  justify-content: center;
}
.detail-list {
  padding: 10px 0;
}
.detail-item {
  display: flex;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px dashed #ebeef5;
}
.detail-item .label {
  color: #909399;
}
.detail-item .value {
  color: #303133;
  font-weight: 500;
}
.detail-item .highlight {
  color: #67c23a;
  font-weight: bold;
}
.text-danger {
  color: #F56C6C !important;
}
</style>

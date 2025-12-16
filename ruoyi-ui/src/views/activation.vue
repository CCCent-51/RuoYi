<template>
  <div class="activation-container">
    <el-card class="activation-card">
      <div slot="header">
        <h2>软件激活</h2>
      </div>

      <div v-if="!isActivated" class="activation-form">
        <el-alert
            title="请先激活软件以继续使用"
            type="warning"
            :closable="false"
            show-icon
            class="activation-alert"
        ></el-alert>

        <el-form :model="form" :rules="rules" ref="activationForm">
          <el-form-item label="激活码" prop="activationCode">
            <el-input
                v-model="form.activationCode"
                placeholder="请输入激活码"
                clearable
                @keyup.enter.native="handleActivate"
            >
              <template slot="prepend">
                <i class="el-icon-key"></i>
              </template>
            </el-input>
          </el-form-item>

          <div class="device-info">
            <p><strong>设备指纹:</strong> {{ truncatedFingerprint }}</p>
            <el-button
                type="text"
                icon="el-icon-document-copy"
                @click="copyFingerprint"
            >
              复制
            </el-button>
          </div>
        </el-form>

        <div class="action-buttons">
          <el-button
              type="primary"
              :loading="activating"
              @click="handleActivate"
              class="activate-btn"
          >
            {{ activating ? '激活中...' : '立即激活' }}
          </el-button>

          <el-button @click="checkLicenseStatus">
            检查状态
          </el-button>
        </div>
      </div>

      <div v-else class="activation-success">
        <el-result
            icon="success"
            title="激活成功"
            :sub-title="`许可证有效期至：${formattedExpiryDate}`"
        >
          <template slot="extra">
            <el-button type="primary" @click="goToHome">
              进入系统
            </el-button>
            <el-button @click="viewLicenseDetails">
              查看详情
            </el-button>
          </template>
        </el-result>
      </div>
    </el-card>

    <!-- 许可证详情对话框 -->
    <el-dialog
        title="许可证详情"
        :visible.sync="showLicenseDialog"
        width="500px"
    >
      <license-details
          v-if="showLicenseDialog"
          :license-info="licenseInfo"
      />
    </el-dialog>
  </div>
</template>

<script>
import { fingerprintGenerator, licenseTokenUtil } from '@/utils/fingerprint'
import { licenseApi } from '@/api/licenseApi'
import LicenseDetails from '@/components/License/LicenseDetails.vue'

export default {
  name: 'ActivationPage',
  components: {
    LicenseDetails
  },
  data() {
    return {
      form: {
        activationCode: ''
      },
      rules: {
        activationCode: [
          { required: true, message: '请输入激活码', trigger: 'blur' }
        ]
      },
      activating: false,
      isActivated: false,
      licenseInfo: {},
      hardwareFingerprint: '',
      showLicenseDialog: false
    }
  },

  computed: {
    truncatedFingerprint() {
      if (!this.hardwareFingerprint) return '计算中...'
      return `${this.hardwareFingerprint.substring(0, 16)}...${this.hardwareFingerprint.substring(this.hardwareFingerprint.length - 8)}`
    },

    formattedExpiryDate() {
      if (!this.licenseInfo.expiryDate) return ''
      return new Date(this.licenseInfo.expiryDate).toLocaleString('zh-CN')
    }
  },

  async created() {
    await this.initializeFingerprint()
    this.checkLocalLicense()
  },

  methods: {
    // 初始化设备指纹
    async initializeFingerprint() {
      try {
        this.hardwareFingerprint = await fingerprintGenerator.generateStableFingerprint()
      } catch (error) {
        // console.error('设备指纹生成失败:', error)
        this.$message.error('设备指纹生成失败')
      }
    },

    // 检查本地许可证状态
    checkLocalLicense() {
      const encryptedToken = localStorage.getItem('license_token')
      if (!encryptedToken) {
        this.isActivated = false
        return
      }

      try {
        const payload = licenseTokenUtil.decryptToken(encryptedToken)
        if (payload && new Date(payload.expiry) > new Date()) {
          this.isActivated = true
          this.licenseInfo = {
            expiryDate: payload.expiry,
            licenseId: payload.license
          }
        } else {
          this.isActivated = false
          localStorage.removeItem('license_token')
        }
      } catch (error) {
        // console.error('解析本地许可证失败:', error)
        this.isActivated = false
        localStorage.removeItem('license_token')
      }
    },

    // 处理激活
    async handleActivate() {
      this.$refs.activationForm.validate(async (valid) => {
        if (!valid) return

        this.activating = true
        try {
          // 🚨 使用统一的API调用方式
          const result = await licenseApi.activateLicense(this.form.activationCode,this.hardwareFingerprint)

          if (result && result.code === 200) {
            this.$message.success(result.msg || '激活成功')
            this.isActivated = true

            // 更新本地状态
            setTimeout(() => {
              this.checkLocalLicense()
            }, 1000)

          } else {
            this.$message.error(result?.msg || '激活失败')
          }
        } catch (error) {
          // console.error('激活失败:', error)
          this.$message.error(error.response?.data?.msg || '激活失败，请检查网络连接')
        } finally {
          this.activating = false
        }
      })
    },

    // 检查许可证状态
    async checkLicenseStatus() {
      try {
        const isValid = await licenseApi.checkLicenseStatus()
        if (isValid) {
          this.$message.success('许可证状态正常')
          this.checkLocalLicense()
        } else {
          this.$message.warning('许可证无效或已过期')
        }
      } catch (error) {
        this.$message.error('检查许可证状态失败')
      }
    },

    // 复制设备指纹
    async copyFingerprint() {
      try {
        await navigator.clipboard.writeText(this.hardwareFingerprint)
        this.$message.success('设备指纹已复制')
      } catch (error) {
        // console.error('复制失败:', error)
        this.$message.error('复制失败')
      }
    },

    // 查看许可证详情
    viewLicenseDetails() {
      this.showLicenseDialog = true
    },

    // 跳转到首页
    goToHome() {
      this.$router.replace('/')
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
  background: #f5f7fa;
  padding: 20px;
}

.activation-card {
  width: 100%;
  max-width: 500px;
}

.activation-alert {
  margin-bottom: 20px;
}

.device-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px;
  background: #f0f2f5;
  border-radius: 4px;
  margin-bottom: 20px;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.activate-btn {
  flex: 1;
}
</style>

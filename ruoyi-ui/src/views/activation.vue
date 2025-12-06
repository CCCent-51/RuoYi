<template>
  <div>
    <h2>软件激活</h2>
    <el-input v-model="activationCode" placeholder="请输入激活码 K"></el-input>
    <el-button @click="handleActivate">激活</el-button>
  </div>
</template>

<script>
import {getHardwareFingerprint, decryptToken} from '@/utils/licenseUtils';
import {activation} from "@/api/activation"; // 假设的 Axios 封装

export default {
  data() {
    return {
      activationCode: '',
      isActivated: false,
      licenseExpiryDate: null,
    };
  },

  created() {
    this.checkLocalLicense();
  },

  methods: {
    async handleActivate() {
      const hardwareHash = getHardwareFingerprint();

      try {
        // 🚨 使用 await/async 结构，方便处理响应
        const response = await activation({
          activationCode: this.activationCode,
          hardwareHash: hardwareHash,
        });

        // 假设后端 R.ok 返回的数据结构是 { code: 200, msg: "...", data: encryptedTokenT }
        const encryptedTokenT = response.data; // Ruoyi R.ok("msg", data) 的 data 在 response.data 中

        // 2d. 缓存 Token T 到本地
        localStorage.setItem('license_token', encryptedTokenT);

        // 🚨 优化：使用后端返回的 msg 提示，其中应包含新的到期时间
        this.$message.success(response.msg || '激活成功！');
        this.parseAndSetLicenseInfo(encryptedTokenT);

      } catch (e) {
        // 捕获 API 失败和网络错误
        let errorMsg = e.response && e.response.data ? e.response.data.msg : '网络错误或服务器异常。';
        this.$message.error(errorMsg);
      }
    },

    // 3e. 校验本地 License Token T
    checkLocalLicense() {
      const encryptedTokenT = localStorage.getItem('license_token');
      if (!encryptedTokenT) return false;

      this.parseAndSetLicenseInfo(encryptedTokenT);
    },

    parseAndSetLicenseInfo(encryptedTokenT) {
      const payload = decryptToken(encryptedTokenT);

      if (payload) {
        // 3e. 检查 Token T 的本地时效性和硬件指纹
        const expiry = new Date(payload.expiry);
        const currentHash = getHardwareFingerprint();

        if (new Date() > expiry) {
          this.$alert('本地授权已过期，请联系管理员或重新激活！', '授权过期');
          this.isActivated = false;
          return;
        }
        if (currentHash !== payload.hash) {
          this.$alert('检测到硬件环境变更，授权无效！', '安全警告');
          this.isActivated = false;
          return;
        }

        // 校验通过
        this.isActivated = true;
        this.licenseExpiryDate = expiry;
        // 路由到主应用页面
        this.$router.push('/dashboard');
      } else {
        localStorage.removeItem('license_token');
        this.isActivated = false;
      }
    },

    async checkLicense() {
      const encryptedTokenT = localStorage.getItem('license_token');
      if (!encryptedTokenT) return false;

      const hardwareHash = getHardwareFingerprint();

      try {
        // 调用后端的在线校验接口
        const response = await checkLicense({
          activationCode: encryptedTokenT, // Token T 放在 activationCode 字段
          hardwareHash: hardwareHash,
        });

        // 假设后端返回 R.ok(true) 或 R.ok(false)
        const isValid = response.data;

        if (isValid) {
          // 在线校验通过，可以返回 true 或更新状态
          this.isActivated = true;
          return true;
        } else {
          // 在线校验失败（可能已过期或被吊销）
          localStorage.removeItem('license_token');
          this.isActivated = false;
          this.$alert('您的许可证已失效或被吊销，请重新激活。', '授权失效');
          // 强制跳转到激活页（如果不在当前页）
          if (this.$route.path !== '/activation') {
            this.$router.push({ path: '/activation', replace: true });
          }
          return false;
        }
      } catch (e) {
        console.error("Online license check failed:", e);
        // 网络错误或服务器异常，为保守起见，暂时不清除本地Token，但返回未通过
        return false;
      }
    }
  },
};
</script>

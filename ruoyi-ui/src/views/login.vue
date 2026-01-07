<template>
  <div class="login-wrapper">
    <div class="bg-blobs">
      <div class="blob blob-1"></div>
      <div class="blob blob-2"></div>
    </div>

    <div class="login-card">
      <div class="login-header">
        <h2 class="title">{{ title }}</h2>
        <p class="desc">安全登录验证</p>
      </div>

      <el-form ref="loginForm" :model="loginForm" :rules="loginRules">
        <el-form-item prop="username">
          <el-input v-model="loginForm.username" prefix-icon="el-icon-user" placeholder="账号" />
        </el-form-item>

        <el-form-item prop="password">
          <el-input v-model="loginForm.password" type="password" prefix-icon="el-icon-lock" placeholder="密码" @keyup.enter.native="showCaptcha" />
        </el-form-item>

        <el-form-item>
          <el-button :loading="loading" type="primary" class="login-btn" @click.native.prevent="showCaptcha">
            立即登录
          </el-button>
        </el-form-item>
      </el-form>

      <Verify
        @success="handleSuccess"
        :captchaType="'blockPuzzle'"
        :imgSize="{ width: '310px', height: '155px' }"
        ref="verify"
      ></Verify>
    </div>
  </div>
</template>

<script>
// 注意：需要引入 AJ-Captcha 的前端文件，通常在若依中放于 src/components/Verifition
import Verify from '@/components/Verifition/Verify'

export default {
  name: "Login",
  components: { Verify },
  data() {
    return {
      title: "RuoYi Pro",
      loading: false,
      loginForm: {
        username: "admin",
        password: "admin123",
        captchaVerification: "" // 滑块校验成功后的二次票据
      },
      loginRules: {
        username: [{ required: true, trigger: "blur", message: "请输入账号" }],
        password: [{ required: true, trigger: "blur", message: "请输入密码" }]
      }
    }
  },
  methods: {
    // 1. 点击登录不直接请求，先弹出滑块
    showCaptcha() {
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          this.$refs.verify.show()
        }
      })
    },
    // 2. 滑块验证成功后的回调
    handleSuccess(params) {
      // params.captchaVerification 是后端需要的二次验证票据
      this.loginForm.captchaVerification = params.captchaVerification;
      this.doLogin();
    },
    // 3. 真正的登录请求
    doLogin() {
      this.loading = true;
      this.$store.dispatch("Login", this.loginForm).then(() => {
        this.$router.push({ path: "/" }).catch(() => {});
      }).catch(() => {
        this.loading = false;
      });
    }
  }
}
</script>

<style lang="scss" scoped>
/* 此处沿用之前的毛玻璃 CSS 样式 */
.login-wrapper {
  height: 100vh;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  background-image: url("../assets/images/login-background.jpg");
  background-size: cover;
  padding-right: 10%;
}
.login-card {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(15px);
  padding: 40px;
  border-radius: 20px;
  width: auto; /* 改为 auto */
  min-width: 400px; /* 设置最小宽度 */
}
.login-btn {
  width: 100%;
  height: 45px;
  background: linear-gradient(90deg, #4facfe 0%, #00f2fe 100%);
  border: none;
}
</style>

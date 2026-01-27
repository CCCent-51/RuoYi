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
      <el-form
        ref="loginForm"
        :model="loginForm"
        :rules="loginRules"
        action="#"
        method="post"
      >
        <el-form-item prop="username">
          <!-- 核心修改2：账号框加autocomplete="username"，开启自动填充标识 -->
          <el-input
            v-model="loginForm.username"
            prefix-icon="el-icon-user"
            placeholder="账号"
            autocomplete="username"
          />
        </el-form-item>

        <el-form-item prop="password">
          <!-- 核心修改3：密码框加autocomplete="current-password"，简化回车事件（去掉native不影响） -->
          <el-input
            v-model="loginForm.password"
            type="password"
            prefix-icon="el-icon-lock"
            placeholder="密码"
            @keyup.enter="showCaptcha"
            autocomplete="current-password"
          />
        </el-form-item>

        <el-form-item>
          <el-button :loading="loading" type="primary" class="login-btn" @click.prevent="showCaptcha">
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
import Verify from '@/components/Verifition/Verify'

export default {
  name: "Login",
  components: {Verify},
  data() {
    return {
      title: "RuoYi Pro",
      loading: false,
      // 去掉写死的账号密码，让用户自行输入（关键：写死值会覆盖浏览器自动填充）
      loginForm: {
        username: "",
        password: "",
        captchaVerification: ""
      },
      loginRules: {
        username: [{required: true, trigger: "blur", message: "请输入账号"}],
        password: [{required: true, trigger: "blur", message: "请输入密码"}]
      }
    }
  },
  methods: {
    showCaptcha() {
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          this.$refs.verify.show()
        }
      })
    },
    handleSuccess(params) {
      this.loginForm.captchaVerification = params.captchaVerification;
      this.doLogin();
    },
    doLogin() {
      this.loading = true;
      this.$store.dispatch("Login", this.loginForm).then(() => {
        this.$router.push({path: "/"}).catch(() => {
        });
      }).catch(() => {
        this.loading = false;
        // 可选：验证失败时重置验证码组件，方便重新验证
        this.$refs.verify.reset()
      });
    }
  }
}
</script>

<style lang="scss" scoped>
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
  -webkit-backdrop-filter: blur(15px) !important;
  backdrop-filter: blur(15px) !important;
  padding: 40px;
  border-radius: 20px;
  width: auto;
  min-width: 400px;
  border: 1px solid rgba(255, 255, 255, 0.2); // 可选：加边框，提升遮罩效果
}

.login-btn {
  width: 100%;
  height: 45px;
  background: linear-gradient(90deg, #4facfe 0%, #00f2fe 100%);
  border: none;
}
</style>

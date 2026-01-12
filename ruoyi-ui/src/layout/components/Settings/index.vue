<template>
  <el-drawer size="300px" :visible="showSettings" :with-header="false" :append-to-body="true" :before-close="closeSetting">
    <div class="drawer-container">
      <div class="setting-drawer-content">
        <h3 class="drawer-title">侧边栏风格适配</h3>

        <div class="theme-grid">
          <div v-for="item in sideThemes" :key="item.value"
               class="theme-item" :class="{'active': sideTheme === item.value}"
               @click="handleTheme(item.value)">
            <div class="preview" :class="item.value + '-preview'"></div>
            <span>{{ item.label }}</span>
          </div>
        </div>

        <el-divider/>

        <div class="drawer-item">
          <span>系统主题色</span>
          <theme-picker style="float: right;" @change="themeChange" />
        </div>

        <el-divider/>

        <h3 class="drawer-title">系统布局配置</h3>

        <div class="drawer-item" v-for="(val, key) in layoutOptions" :key="key">
          <span>{{ val.label }}</span>
          <el-switch v-model="layoutModels[key]" class="drawer-switch" />
        </div>

        <el-divider/>

        <div class="btn-group">
          <el-button size="small" type="primary" icon="el-icon-document-add" @click="saveSetting">保存配置</el-button>
          <el-button size="small" icon="el-icon-refresh" @click="resetSetting">重置</el-button>
        </div>
      </div>
    </div>
  </el-drawer>
</template>

<script>
import ThemePicker from '@/components/ThemePicker'

export default {
  components: { ThemePicker },
  data() {
    return {
      theme: this.$store.state.settings.theme,
      sideTheme: this.$store.state.settings.sideTheme,
      showSettings: false,
      sideThemes: [
        { label: '极简纯白', value: 'theme-light' },
        { label: '莫兰迪文艺', value: 'theme-morandi' },
        { label: '暮色紫调', value: 'theme-twilight' },
        { label: '赛博深色', value: 'theme-cyber' },
        { label: '深邃之黑', value: 'theme-dark' }
      ],
      layoutOptions: {
        topNav: { label: '开启 TopNav' },
        tagsView: { label: '开启 Tags-Views' },
        fixedHeader: { label: '固定 Header' },
        sidebarLogo: { label: '显示 Logo' },
        dynamicTitle: { label: '动态标题' }
      }
    }
  },
  computed: {
    layoutModels: {
      get() { return this.$store.state.settings },
      set() {}
    },
    ...['topNav', 'tagsView', 'fixedHeader', 'sidebarLogo', 'dynamicTitle'].reduce((acc, key) => {
      acc[key] = {
        get() { return this.$store.state.settings[key] },
        set(val) { this.$store.dispatch('settings/changeSetting', { key, value: val }) }
      }
      return acc
    }, {})
  },
  methods: {
    themeChange(val) {
      this.$store.dispatch('settings/changeSetting', { key: 'theme', value: val })
      this.theme = val
    },
    handleTheme(val) {
      this.$store.dispatch('settings/changeSetting', { key: 'sideTheme', value: val });
      this.sideTheme = val;

      const body = document.body;
      const oldClasses = Array.from(body.classList).filter(c => c.startsWith('theme-'));
      oldClasses.forEach(c => body.classList.remove(c));
      body.classList.add(val);

      // 自动适配系统主色
      const colorMap = {
        'theme-light': '#0052D9',    // 科技蓝
        'theme-morandi': '#3d55f4',  // 优雅蓝
        'theme-twilight': '#6366F1', // 暮色紫
        'theme-cyber': '#8B5CF6',    // 霓虹紫
        'theme-dark': '#1890FF',     // 标准蓝
      };

      if (colorMap[val]) {
        this.themeChange(colorMap[val]);
      }
    },
    openSetting() { this.showSettings = true },
    closeSetting() { this.showSettings = false },
    saveSetting() {
      this.$modal.loading("配置已同步...")
      const settings = {
        sideTheme: this.sideTheme,
        theme: this.theme,
        topNav: this.topNav,
        tagsView: this.tagsView,
        fixedHeader: this.fixedHeader,
        sidebarLogo: this.sidebarLogo,
        dynamicTitle: this.dynamicTitle
      }
      this.$cache.local.set("layout-setting", JSON.stringify(settings))
      setTimeout(() => this.$modal.closeLoading(), 500)
    },
    resetSetting() {
      this.$cache.local.remove("layout-setting")
      window.location.reload()
    }
  }
}
</script>

<style lang="scss" scoped>
.drawer-container {
  padding: 24px;
  background-color: #fff;
  height: 100%;

  .drawer-title {
    font-size: 14px;
    font-weight: 700;
    margin: 20px 0 16px;
    display: flex;
    align-items: center;
    color: #1a1a1a;
    &:first-child { margin-top: 0; }
    &::before {
      content: '';
      width: 3px;
      height: 14px;
      background: #409EFF;
      margin-right: 8px;
      border-radius: 10px;
    }
  }

  .drawer-item {
    padding: 10px 0;
    font-size: 13px;
    color: #444;
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.theme-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-bottom: 20px;

  .theme-item {
    cursor: pointer;
    position: relative;
    border: 1px solid #f0f0f0;
    border-radius: 8px;
    padding: 6px;
    background: #fff;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    text-align: center;

    &:hover {
      border-color: #409EFF;
      box-shadow: 0 4px 12px rgba(0,0,0,0.06);
    }

    &.active {
      border-color: #409EFF;
      background: #f0f7ff;
      &::after {
        content: "\e6da";
        font-family: 'element-icons' !important;
        position: absolute;
        right: 4px;
        top: 2px;
        color: #409EFF;
        font-size: 12px;
        font-weight: bold;
      }
    }

    .preview {
      height: 38px;
      border-radius: 4px;
      margin-bottom: 6px;
      position: relative;
      overflow: hidden;
      border: 1px solid rgba(0,0,0,0.04);

      &::before {
        content: '';
        position: absolute;
        left: 0;
        width: 30%;
        height: 100%;
      }
    }

    /* --- 各主题预览图样式 --- */

    .theme-light-preview {
      background: #f6f8fa;
      &::before { background: #ffffff; border-right: 1px solid #eef0f2; }
    }

    .theme-morandi-preview {
      background: #f1f5f9;
      &::before { background: #94A3B8; }
    }

    .theme-twilight-preview {
      background: #f5f3ff;
      &::before { background: #312e81; }
    }

    .theme-cyber-preview {
      background: #000;
      &::before { background: #121212; border-right: 1px solid #8B5CF6; }
    }

    .theme-dark-preview {
      background: #1a1a1a;
      &::before { background: #000000; }
    }

    span {
      font-size: 11px;
      color: #555;
      display: block;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
  }
}

.btn-group {
  display: flex;
  gap: 10px;
  margin-top: 24px;
  .el-button {
    flex: 1;
    border-radius: 6px;
    font-weight: 500;
    transition: all 0.2s;
  }
}
</style>

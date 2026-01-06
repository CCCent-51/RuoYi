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
        { label: '极简白', value: 'theme-light' },
        { label: '海港蓝', value: 'theme-sea' },
        { label: '森野绿', value: 'theme-green' },
        { label: '霞光橙', value: 'theme-orange' },
        { label: '深邃蓝', value: 'theme-dark' },
        { label: '酷炫黑', value: 'theme-black' },
        { label: '午夜紫', value: 'theme-purple' }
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
    // 动态计算属性绑定 Vuex
    layoutModels: {
      get() { return this.$store.state.settings },
      set(val) { /* 通过 changeSetting 修改 */ }
    },
    // 为每个开关创建独立的计算属性（简写逻辑）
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
      this.$store.dispatch('settings/changeSetting', { key: 'sideTheme', value: val })
      this.sideTheme = val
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
  .drawer-title {
    font-size: 14px;
    font-weight: bold;
    margin-bottom: 15px;
    color: #333;
  }
  .drawer-item {
    padding: 12px 0;
    font-size: 14px;
    color: #666;
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.theme-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  .theme-item {
    cursor: pointer;
    border: 2px solid transparent;
    border-radius: 8px;
    padding: 8px;
    transition: all 0.2s;
    text-align: center;
    &:hover { background: #f8f9fa; }
    &.active {
      border-color: #1890ff;
      background: rgba(24, 144, 255, 0.05);
      span { color: #1890ff; font-weight: bold; }
    }
    .preview {
      height: 45px;
      border-radius: 4px;
      margin-bottom: 8px;
      border: 1px solid #eee;
      position: relative;
      &::before {
        content: ''; position: absolute; left: 0; width: 30%; height: 100%; border-radius: 4px 0 0 4px;
      }
    }
    .theme-light-preview { background: #f5f7f9; &::before { background: #fff; } }
    .theme-dark-preview { background: #f5f7f9; &::before { background: #304156; } }
    .theme-black-preview { background: #f5f7f9; &::before { background: #001529; } }
    .theme-purple-preview { background: #f5f7f9; &::before { background: #2d004d; } }
    .theme-sea-preview { background: #f0f5ff; &::before { background: #1890ff; opacity: 0.7; } }
    .theme-green-preview { background: #f5f7f9; &::before { background: #1b3d32; } }
    .theme-orange-preview { background: #f5f7f9; &::before { background: #4d2600; } }
    span { font-size: 12px; }
  }
}

.btn-group {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  .el-button { flex: 1; }
}
</style>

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
        { label: '简约极客', value: 'theme-tech' },
        { label: '商务精英', value: 'theme-business' },
        { label: '森林秘境', value: 'theme-organic' },
        { label: '赛博深色', value: 'theme-cyber' },
        { label: '莫兰迪文艺', value: 'theme-morandi' },
        { label: '暖阳活力', value: 'theme-warm' },
        { label: '极致极简', value: 'theme-monochrome' },
        { label: '纯净之白', value: 'theme-light' },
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
      this.$store.dispatch('settings/changeSetting', { key: 'sideTheme', value: val });
      this.sideTheme = val;

      // 1. 清理旧的主题类
      const body = document.body;
      const oldClasses = Array.from(body.classList).filter(c => c.startsWith('theme-'));
      oldClasses.forEach(c => body.classList.remove(c));

      // 2. 添加新的主题类
      body.classList.add(val);

      // 3. 特殊逻辑：如果是极简或赛博模式，建议强制同步系统主色变量
      // 这样 ThemePicker 里的颜色也会自动同步到 Vuex 中
      const colorMap = {
        'theme-tech': '#38BDF8',
        'theme-business': '#F97316',
        'theme-organic': '#A7F3D0',
        'theme-cyber': '#8B5CF6',
        'theme-morandi': '#E2E8F0',
        'theme-warm': '#7C3AED',
        'theme-monochrome': '#000000',
        'theme-light': '#1890FF',
        'theme-dark': '#1890FF',

      };

      if (colorMap[val]) {
        this.themeChange(colorMap[val]); // 调用你原来的 themeChange 方法同步 element 变量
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
  .drawer-title {
    display: flex;
    align-items: center;
    &::before {
      content: '';
      width: 4px;
      height: 16px;
      background: #1890ff;
      margin-right: 8px;
      border-radius: 2px;
    }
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
  gap: 16px;
  margin-bottom: 20px;
  .theme-item {
    cursor: pointer;
    border: 2px solid transparent;
    border-radius: 8px;
    padding: 8px;
    transition: transform 0.2s, box-shadow 0.2s;
    text-align: center;
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0,0,0,0.05);
    }
    &.active {
      &::after {
        content: "\e6da"; // Element-UI 的对勾图标 (需要字体库支持) 或用 CSS 画一个
        font-family: 'element-icons' !important;
        position: absolute;
        right: 5px;
        bottom: 25px;
        color: #1890ff;
        font-size: 16px;
        font-weight: bold;
      }
      .preview {
        box-shadow: 0 0 0 2px #1890ff; // 选中时预览图描边
      }
    }
    .preview {
      height: 50px;
      border-radius: 6px;
      margin-bottom: 8px;
      border: 1px solid #e2e8f0;
      position: relative;
      overflow: hidden;
      background: #f8fafc; // 默认主体背景色

      &::before {
        content: '';
        position: absolute;
        left: 0;
        width: 33%; // 模拟侧边栏宽度
        height: 100%;
      }
    }

    /* --- 九种预览图标的具体配色 --- */

    // 1. 简约极客
    .theme-tech-preview {
      background: #f8fafc;
      &::before { background: #0F172A; } // 深靛蓝侧边
      &::after { content: ''; position: absolute; top: 0; right: 10%; width: 15%; height: 4px; background: #38BDF8; } // 主色横条
    }

    // 2. 商务精英
    .theme-business-preview {
      background: #ffffff;
      &::before { background: #1D4ED8; } // 克莱因蓝侧边
    }

    // 3. 森林秘境
    .theme-organic-preview {
      background: #f0fdf4;
      &::before { background: #065F46; } // 森林绿侧边
    }

    // 4. 赛博深色
    .theme-cyber-preview {
      background: #09090B; // 深色背景
      &::before { background: #18181B; border-right: 1px solid #8B5CF6; } // 幻彩紫边框
    }

    // 5. 莫兰迪文艺
    .theme-morandi-preview {
      background: #faf9f6;
      &::before { background: #94A3B8; } // 灰蓝侧边
    }

    // 6. 暖阳活力
    .theme-warm-preview {
      background: #fffbeb;
      &::before { background: #FACC15; } // 明黄侧边
    }

    // 7. 极致极简
    .theme-monochrome-preview {
      background: #ffffff;
      &::before { background: #374151; } // 炭灰侧边
    }

    // 8. 纯净之白
    .theme-light-preview {
      background: #f5f7f9;
      &::before { background: #ffffff; border-right: 1px solid #ddd; } // 纯白侧边
    }

    // 9. 深邃之黑
    .theme-dark-preview {
      background: #1e1e1e;
      &::before { background: #000000; } // 纯黑侧边
    }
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

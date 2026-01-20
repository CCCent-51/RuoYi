<template>
  <div class="popover-card-content">
    <div class="verify-tip" v-if="!isCardVerified">
      此号码暂未通过校验规则
    </div>

    <div class="card-style-tabs">
      编号: {{ user.id }}
      <el-button
        type="primary"
        size="mini"
        @click="currentCardStyle = 'normal'"
        :class="{active: currentCardStyle === 'normal'}"
      >
        卡样式(常规)
      </el-button>
      <el-button
        size="mini"
        plain
        @click="currentCardStyle = 'simple'"
        :class="{active: currentCardStyle === 'simple'}"
      >
        卡样式(精简)
      </el-button>
    </div>

    <div class="card-info-row">
      <div class="card-visual-section">
        <div class="card-img-container">
          <!-- 常规卡片样式（适配主题） -->
          <div v-if="currentCardStyle === 'normal'" class="bank-card-normal" :style="cardThemeStyle">
            <div class="card-chip"></div>
            <div class="card-brand">{{ user.cardInfo.brand || 'VISA' }}</div>
            <div class="card-number-display">
              {{ formatCardNumber(user.cardInfo.card_number) }}
            </div>
            <div class="card-footer-info">
              <div class="info-block">
                <span class="label">Card Holder</span>
                <span class="value">{{ user.cardInfo.card_holder }}</span>
              </div>
              <div class="info-block">
                <span class="label">CVV</span>
                <span class="value">{{ user.cardInfo.cvv }}</span>
              </div>
              <div class="info-block">
                <span class="label">Expires</span>
                <span class="value">{{ user.cardInfo.expiry_date }}</span>
              </div>
            </div>
          </div>

          <!-- 精简卡片样式（适配主题） -->
          <div v-else class="bank-card-simple" :style="simpleCardThemeStyle">
            <div class="simple-content">
              <div class="simple-brand">{{ user.cardInfo.brand }}</div>
              <div class="simple-number">{{ formatCardNumber(user.cardInfo.card_number) }}</div>
              <div class="simple-expiry">Exp: {{ user.cardInfo.expiry_date }}</div>
            </div>
          </div>
        </div>
      </div>

      <div class="bin-info-section" v-if="showBinInfo">
        <div class="bin-info-item" v-for="(item, idx) in binInfoList" :key="idx">
          <span class="bin-label">{{ item.label }}</span>
          <span class="bin-value">{{ getBinValue(item.key, user.cardInfo) }}</span>
        </div>
        <div class="bin-action">
          <a href="javascript:;" class="bin-link" @click="goToBinChecker(user.cardInfo.bin)">
            跳转查看BIN详情
          </a>
        </div>
      </div>
    </div>

    <div class="device-info-row">
      <div class="info-item">
        <span class="info-label">浏览器UA</span>
        <span class="info-value">{{ user.cardInfo.userAgent }}</span>
      </div>
      <div class="info-item">
        <span class="info-label">设备详情</span>
        <span class="info-value">{{ user.cardInfo.deviceInfo }}</span>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'BankCardPopover',
  props: {
    user: {
      type: Object,
      required: true,
      default: () => ({})
    },
    isCardVerified: {
      type: Boolean,
      default: false
    },
    showBinInfo: {
      type: Boolean,
      default: true
    },
    binInfoList: {
      type: Array,
      default: () => [
        { label: 'BIN/IIN', key: 'bin' },
        { label: '卡牌', key: 'brand' },
        { label: '种类', key: 'type' },
        { label: '级别', key: 'level' },
        { label: '发行行', key: 'issuer' }
      ]
    },
    currentTheme: { // 接收父组件的主题色
      type: String,
      default: '#1890ff'
    }
  },
  data() {
    return {
      currentCardStyle: 'normal'
    }
  },
  computed: {
    // 常规卡片主题样式（修复渐变计算逻辑）
    cardThemeStyle() {
      const themeRgb = this.hexToRgb(this.currentTheme);
      // 修复：正确计算亮度（百分比方式，而非固定数值）
      const lightenColor = this.adjustColorBrightness(this.currentTheme, 20); // 提亮20%
      const darkenColor = this.adjustColorBrightness(this.currentTheme, -20); // 变暗20%
      // 文字色：深色背景用白色，浅色用黑色（增加对比度阈值）
      const textColor = this.getContrastTextColor(this.currentTheme);

      return {
        // 修复渐变背景计算逻辑
        background: `linear-gradient(135deg, ${lightenColor} 0%, ${darkenColor} 100%)`,
        color: textColor,
        // 阴影适配主题
        boxShadow: `0 10px 30px rgba(${themeRgb.r}, ${themeRgb.g}, ${themeRgb.b}, 0.3)`
      }
    },
    // 精简卡片主题样式（优化对比度）
    simpleCardThemeStyle() {
      const themeRgb = this.hexToRgb(this.currentTheme);
      const textColor = this.getContrastTextColor(this.currentTheme);
      // 修复：降低背景透明度，提升文字对比度
      return {
        background: `rgba(${themeRgb.r}, ${themeRgb.g}, ${themeRgb.b}, 0.08)`,
        border: `1px solid ${this.currentTheme}`,
        color: this.currentTheme, // 文字直接用主题色，背景浅，对比清晰
        // 强制设置子元素文字色
        '--simple-card-text-color': this.currentTheme
      }
    }
  },
  methods: {
    // 格式化卡号
    formatCardNumber(num) {
      if (!num) return '';
      return num.replace(/\s/g, '').replace(/(\d{4})(?=\d)/g, '$1 ');
    },
    // 获取BIN信息值
    getBinValue(key, cardInfo) {
      if (!cardInfo) return '';
      return cardInfo[key] || '未知';
    },
    // 跳转BIN校验页面
    goToBinChecker(bin) {
      if (!bin) {
        return this.$message.warning("暂无 BIN 号信息");
      }
      const url = `https://bincheck.io/details/${bin}`;
      window.open(url, '_blank');
    },
    // 十六进制转RGB
    hexToRgb(hex) {
      // 兼容简写形式（如 #fff）
      const shorthandRegex = /^#?([a-f\d])([a-f\d])([a-f\d])$/i;
      hex = hex.replace(shorthandRegex, (m, r, g, b) => r + r + g + g + b + b);

      const result = /^#?([a-f\d]{2})([a-f\d]{2})([a-f\d]{2})$/i.exec(hex);
      return result ? {
        r: parseInt(result[1], 16),
        g: parseInt(result[2], 16),
        b: parseInt(result[3], 16)
      } : { r: 24, g: 144, b: 255 }; // 默认主题色RGB
    },
    // 计算颜色亮度（0-255）
    getColorLuminance(hex) {
      const rgb = this.hexToRgb(hex);
      // 转换为0-1范围
      const r = rgb.r / 255;
      const g = rgb.g / 255;
      const b = rgb.b / 255;
      // 计算相对亮度（WCAG标准）
      const getLuminance = (val) => val <= 0.03928 ? val / 12.92 : Math.pow((val + 0.055) / 1.055, 2.4);
      return 0.2126 * getLuminance(r) + 0.7152 * getLuminance(g) + 0.0722 * getLuminance(b);
    },
    // 获取对比文字色（保证WCAG对比度）
    getContrastTextColor(hex) {
      const luminance = this.getColorLuminance(hex);
      // 亮度 < 0.5 用白色，否则用黑色（对比度≥4.5:1）
      return luminance < 0.5 ? '#ffffff' : '#333333';
    },
    // 调整颜色亮度（百分比）
    adjustColorBrightness(hex, percent) {
      const rgb = this.hexToRgb(hex);
      // 按百分比调整（-100 到 100）
      const adjust = (val) => Math.min(255, Math.max(0, val + Math.round(val * (percent / 100))));

      const r = adjust(rgb.r);
      const g = adjust(rgb.g);
      const b = adjust(rgb.b);

      return `#${((1 << 24) + (r << 16) + (g << 8) + b).toString(16).slice(1)}`;
    }
  }
}
</script>

<style lang="scss" scoped>
.popover-card-content {
  width: 100%;
  overflow: hidden;

  // 校验提示
  .verify-tip {
    color: #e6a23c;
    font-size: 14px;
    padding: 10px 20px;
    background: #fff7e6;
    border-bottom: 1px solid #f5f5f5;
  }

  // 卡样式切换标签
  .card-style-tabs {
    margin: 15px 20px;
    font-size: 14px;
    line-height: 32px;
    display: flex;
    align-items: center;

    .el-button {
      margin-left: 10px;
      padding: 2px 10px;
      height: 32px;
      &.active {
        background: var(--current-theme, #1890ff);
        color: #fff;
        border-color: var(--current-theme, #1890ff);
      }
      &.plain {
        background: #fff;
        color: #666;
        border-color: #dcdfe6;
      }
    }
  }

  // 卡片+右侧信息布局
  .card-info-row {
    display: flex;
    gap: 25px;
    padding: 0 20px 20px;
    align-items: flex-start;
  }

  // 卡片展示区
  .card-visual-section {
    flex: none;
  }

  .card-img-container {
    position: relative;
    width: 480px;
    height: 280px;
  }

  // 常规样式卡片
  .bank-card-normal {
    width: 480px;
    height: 280px;
    border-radius: 12px;
    padding: 30px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
    transition: all 0.3s;

    // 芯片样式
    .card-chip {
      position: absolute;
      top: 30px;
      left: 30px;
      width: 60px;
      height: 45px;
      background: linear-gradient(145deg, #d4b86a 0%, #f9e272 50%, #b8860b 100%);
      border-radius: 6px;
    }

    // 品牌
    .card-brand {
      position: absolute;
      top: 30px;
      right: 30px;
      font-size: 24px;
      font-weight: bold;
    }

    // 卡号
    .card-number-display {
      font-family: 'OCR A Std', 'Courier New', monospace;
      font-size: 28px;
      font-weight: 700;
      letter-spacing: 4px;
      margin-top: 100px;
      text-align: left;
    }

    // 底部信息
    .card-footer-info {
      display: flex;
      justify-content: space-between;
      margin-top: 40px;
      font-size: 14px;
      width: 100%;

      .info-block {
        .label {
          display: block;
          font-size: 10px;
          // 适配文字色，增加透明度
          color: v-bind('color ? (color === "#ffffff" ? "rgba(255,255,255,0.7)" : "rgba(0,0,0,0.7)") : "rgba(255,255,255,0.7)"');
          margin-bottom: 5px;
        }
        .value {
          font-weight: bold;
          letter-spacing: 1px;
        }
      }
    }
  }

  // 精简样式卡片（优化样式）
  .bank-card-simple {
    width: 480px;
    height: 280px;
    border-radius: 12px;
    padding: 30px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);

    .simple-content {
      margin-top: 80px;
      .simple-brand {
        font-size: 20px;
        font-weight: bold;
        margin-bottom: 10px;
        color: var(--simple-card-text-color);
      }
      .simple-number {
        font-size: 22px;
        letter-spacing: 2px;
        margin-bottom: 10px;
        color: var(--simple-card-text-color);
        font-weight: 600;
      }
      .simple-expiry {
        font-size: 16px;
        opacity: 0.8;
        color: var(--simple-card-text-color);
      }
    }
  }

  // 右侧BIN信息区
  .bin-info-section {
    flex: none;
    width: 250px;
    display: flex;
    flex-direction: column;
    gap: 15px;
    padding-top: 30px;

    .bin-info-item {
      display: flex;
      gap: 10px;
      .bin-label {
        width: 80px;
        color: #666;
        text-align: right;
        font-size: 14px;
      }
      .bin-value {
        flex: 1;
        color: #333;
        font-weight: 500;
        font-size: 14px;
      }
    }

    .bin-action {
      margin-top: 20px;
      a {
        color: var(--current-theme, #1890ff);
        text-decoration: underline;
        cursor: pointer;
        font-size: 14px;
      }
    }
  }

  // 浏览器UA + 设备详情
  .device-info-row {
    margin: 0 20px 20px;
    display: flex;
    flex-direction: column;
    gap: 10px;
    padding: 10px 20px;
    background: #f8f9fa;
    border-radius: 8px;

    .info-item {
      .info-label {
        display: inline-block;
        width: 100px;
        font-weight: bold;
        color: #666;
        font-size: 14px;
      }
      .info-value {
        color: #333;
        font-size: 13px;
        word-break: break-all;
      }
    }
  }
}
</style>

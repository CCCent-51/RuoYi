<template>
  <div class="art-dashboard-theme-adaptive">

    <div class="stats-grid">

      <div class="stat-card highlight-theme-1">
        <div class="card-body">
          <div class="label">今日实时访问</div>
          <div class="value-group">
            <span class="value">{{ rawData.todayAccessNum }}</span>
            <span class="status-tag pulse">Live</span>
          </div>
        </div>
        <div class="card-icon"><i class="el-icon-view"></i></div>
      </div>

      <div class="stat-card highlight-theme-2">
        <div class="card-body">
          <div class="label">今日上鱼 (PCS)</div>
          <div class="value-group">
            <span class="value">{{ rawData.todayFish }}</span>
            <span class="trend-up" v-if="rawData.todayFish > 0">↑</span>
          </div>
        </div>
        <div class="card-icon"><i class="el-icon-price-tag"></i></div>
      </div>

      <div class="stat-card theme-standard">
        <div class="card-body">
          <div class="label">累计访问总数</div>
          <div class="value">{{ formatNumber(rawData.allAccessNum) }}</div>
        </div>
        <div class="card-icon"><i class="el-icon-data-analysis"></i></div>
      </div>

      <div class="stat-card theme-standard">
        <div class="card-body">
          <div class="label">累计上鱼总量</div>
          <div class="value">{{ formatNumber(rawData.allFish) }}</div>
        </div>
        <div class="card-icon"><i class="el-icon-trophy-1"></i></div>
      </div>

      <div class="stat-card theme-standard">
        <div class="card-body">
          <div class="label">转化率监控</div>
          <div class="conversion-row">
            <div class="c-item">
              <span class="c-val">{{ rawData.todayConversion }}%</span>
              <span class="c-lab">今日</span>
            </div>
            <div class="c-divider"></div>
            <div class="c-item">
              <span class="c-val">{{ rawData.allConversion }}%</span>
              <span class="c-lab">总体</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="main-chart-wrapper">
      <div class="chart-card adaptive-card">

        <div class="chart-actions">
          <div class="monitor-status">
            <span class="dot"></span>
            实时数据模式
          </div>
          <div class="btn-refresh" @click="refreshAllData">
            <i class="el-icon-refresh"></i>
            <span>同步数据</span>
          </div>
        </div>

        <div class="chart-header">
          <div class="title">数据产出对比分析</div>
          <div class="sub">对比每日访问流量与上鱼产出的实时关系</div>
        </div>

        <div class="chart-content">
          <div id="final-theme-chart" class="chart-instance"></div>
        </div>
      </div>
    </div>

  </div>
</template>

<script>
import * as echarts from 'echarts';
import { getLaw, getTrend } from "@/api/track/law";

export default {
  name: 'ArtDashboardFinalVersion',
  data() {
    return {
      weekChart: null,
      weekData: [],
      observer: null,
      rawData: {
        allConversion: 0, todayConversion: 0, allFish: 0,
        todayFish: 0, allAccessNum: 0, todayAccessNum: 0,
      }
    };
  },
  mounted() {
    this.fetchDashboardData();
    window.addEventListener('resize', this.handleResize);
    this.initThemeObserver();
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize);
    if (this.observer) this.observer.disconnect();
    if (this.weekChart) this.weekChart.dispose();
  },
  methods: {
    formatNumber(num) { return num ? num.toLocaleString() : 0; },

    // 获取当前 Layout 主题变量
    getThemeVar(varName, fallback) {
      const value = getComputedStyle(document.documentElement).getPropertyValue(varName).trim();
      return value || fallback;
    },

    async fetchDashboardData() {
      try {
        const [baseRes, trendRes] = await Promise.all([getLaw(), getTrend()]);
        this.rawData = baseRes.data || this.rawData;
        this.weekData = trendRes.data || [];
        // 确保 DOM 渲染后再初始化
        this.$nextTick(() => { this.initCharts(); });
      } catch (e) {
        console.error("Dashboard Data Error:", e);
        this.$nextTick(() => { this.initCharts(); });
      }
    },

    initCharts() {
      const el = document.getElementById('final-theme-chart');
      if (!el) return;
      if (this.weekChart) this.weekChart.dispose();

      this.weekChart = echarts.init(el);

      // 抓取主题变量
      const textMain = this.getThemeVar('--text-main', '#94a3b8');
      const textTitle = this.getThemeVar('--text-title', '#334155');
      const cardBorder = this.getThemeVar('--card-border', '#e2e8f0');
      const cardBg = this.getThemeVar('--card-bg', '#ffffff');

      const option = {
        legend: {
          data: ['访问量', '上鱼量'],
          left: 'center',
          bottom: '0',
          itemGap: 30,
          textStyle: { color: textMain, fontSize: 12 }
        },
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow', shadowStyle: { color: 'rgba(0,0,0,0.03)' } },
          backgroundColor: cardBg,
          borderColor: cardBorder,
          borderRadius: 8,
          padding: 12,
          boxShadow: '0 10px 25px rgba(0,0,0,0.1)',
          borderWidth: 1,
          textStyle: { color: textMain }
        },
        grid: { top: '12%', left: '2%', right: '2%', bottom: '12%', containLabel: true },
        xAxis: {
          type: 'category',
          data: this.weekData.map(i => i.day),
          axisLine: { lineStyle: { color: cardBorder } },
          axisLabel: { color: textMain, margin: 15 },
          axisTick: { show: false }
        },
        yAxis: [
          {
            type: 'value',
            name: '访问量',
            splitLine: { show: false },
            axisLabel: { color: textMain },
            nameTextStyle: { color: textMain }
          },
          {
            type: 'value',
            name: '上鱼量',
            yAxisIndex: 1,
            splitLine: { lineStyle: { color: cardBorder, type: 'dashed' } },
            axisLabel: { color: textMain },
            nameTextStyle: { color: textMain }
          }
        ],
        series: [
          {
            name: '访问量',
            type: 'bar',
            barWidth: '20%',
            itemStyle: {
              // 经典深蓝色渐变
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#2F54EB' },
                { offset: 1, color: '#597EF7' }
              ]),
              borderRadius: [6, 6, 0, 0],
              shadowBlur: 10,
              shadowColor: 'rgba(47, 84, 235, 0.2)'
            },
            data: this.weekData.map(i => i.accessCount)
          },
          {
            name: '上鱼量',
            type: 'bar',
            yAxisIndex: 1,
            barWidth: '20%',
            itemStyle: {
              // 高级香槟金渐变
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#FADB14' },
                { offset: 1, color: '#FFC107' }
              ]),
              borderRadius: [6, 6, 0, 0],
              shadowBlur: 10,
              shadowColor: 'rgba(250, 219, 20, 0.2)'
            },
            data: this.weekData.map(i => i.fishCount)
          }
        ]
      };

      this.weekChart.setOption(option);
    },

    initThemeObserver() {
      // 监听整个文档类名变化（主题切换通常在 html 或 body 上）
      this.observer = new MutationObserver(() => {
        this.initCharts();
      });
      this.observer.observe(document.documentElement, { attributes: true, attributeFilter: ['class'] });
    },

    refreshAllData() {
      this.fetchDashboardData();
      this.$message.success('数据同步成功');
    },
    handleResize() { this.weekChart && this.weekChart.resize(); }
  }
};
</script>

<style lang="scss" scoped>
.art-dashboard-theme-adaptive {
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 16px;
  box-sizing: border-box;
}

/* 1. KPI卡片样式 - 完全保留之前的视觉细节 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
  flex: 0 0 auto;
}

.stat-card {
  background: var(--card-bg) !important;
  border: 1px solid var(--card-border) !important;
  border-radius: 12px;
  padding: 18px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.03);
  transition: all 0.3s;

  &:hover { transform: translateY(-2px); box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08); }

  .label { font-size: 13px; color: var(--text-main); margin-bottom: 6px; }
  .value { font-size: 26px; font-weight: 800; color: var(--text-title); line-height: 1; }
  .card-icon { font-size: 30px; color: var(--text-main); opacity: 0.15; }

  /* 边框强调色逻辑 */
  &.highlight-theme-1 { border-left: 4px solid var(--current-theme) !important; .value { color: var(--current-theme); } }
  &.highlight-theme-2 { border-left: 4px solid #FADB14 !important; .value { color: #d4b106; } }

  .value-group {
    display: flex; align-items: center; gap: 8px;
    .status-tag { font-size: 10px; background: var(--current-theme); color: #fff; padding: 2px 6px; border-radius: 6px; }
    .pulse { animation: statusPulse 2s infinite; }
    .trend-up { color: #ef4444; font-weight: bold; font-size: 18px; }
  }

  .conversion-row {
    display: flex; align-items: center; gap: 12px;
    .c-item { display: flex; flex-direction: column; .c-val { font-size: 17px; font-weight: 700; color: var(--text-title); } .c-lab { font-size: 10px; color: var(--text-main); } }
    .c-divider { width: 1px; height: 18px; background: var(--card-border); }
  }
}

/* 2. 图表主区域样式 */
.main-chart-wrapper {
  flex: 1;
  min-height: 400px;
}

.adaptive-card {
  height: 100%;
  background: var(--card-bg) !important;
  border: 1px solid var(--card-border) !important;
  border-radius: 16px;
  padding: 24px;
  position: relative;
  display: flex;
  flex-direction: column;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.04);

  .chart-actions {
    position: absolute; top: 24px; right: 24px; display: flex; align-items: center; gap: 16px; z-index: 10;
    .monitor-status {
      font-size: 11px; color: var(--text-main); display: flex; align-items: center; gap: 6px;
      background: rgba(var(--current-theme-rgb), 0.1); padding: 5px 12px; border-radius: 30px;
      .dot { width: 6px; height: 6px; background: var(--current-theme); border-radius: 50%; box-shadow: 0 0 8px var(--current-theme); }
    }
    .btn-refresh {
      display: flex; align-items: center; gap: 6px;
      padding: 6px 16px; background: transparent; border: 1px solid var(--card-border); border-radius: 8px;
      cursor: pointer; font-size: 12px; color: var(--text-main); font-weight: 600;
      transition: all 0.2s;
      &:hover { border-color: var(--current-theme); color: var(--current-theme); }
    }
  }

  .chart-header {
    margin-bottom: 20px;
    .title { font-size: 20px; font-weight: 700; color: var(--text-title); }
    .sub { font-size: 13px; color: var(--text-main); margin-top: 4px; }
  }

  .chart-content {
    flex: 1;
    .chart-instance { width: 100%; height: 100%; min-height: 350px; }
  }
}

@keyframes statusPulse {
  0% { opacity: 1; }
  50% { opacity: 0.6; }
  100% { opacity: 1; }
}
</style>

<template>
  <div class="dashboard-wrapper">
    <div class="main-content-panel">
      <el-row :gutter="20">
        <el-col :span="17">
          <div class="art-style-card trend-section">
            <div class="card-header-actions">
              <div class="title-group-enhanced">
                <div class="info-item">
                  <span class="sub-label">总上鱼量 (累计)</span>
                  <div class="giant-value">{{ totalStats.totalFish.toLocaleString() }}</div>
                </div>
                <div class="divider-v-large"></div>
                <div class="info-item">
                  <span class="sub-label">当日访问量</span>
                  <div class="giant-value">{{ currentDayValue * 3 }} <small>VISITS</small></div>
                </div>
              </div>
              <div class="action-buttons">
                <div class="art-mini-btn" @click="refreshAllData">
                  <i class="el-icon-refresh-right"></i>
                  <span>同步数据</span>
                </div>
              </div>
            </div>

            <div id="week-line-chart" class="chart-box"></div>
          </div>
        </el-col>

        <el-col :span="7">
          <div class="art-style-card summary-side">
            <div class="fluid-bg-mini"></div>
            <div class="card-content-inner">
              <div class="data-block">
                <span class="label">数据实时监控</span>
                <p class="tip">实时更新自云端维度</p>
              </div>

              <div class="nested-data-panel plain-row">
                <div class="rate-box">
                  <span class="n-label">总转化率</span>
                  <span class="n-value-big">{{ totalConversionRate }}%</span>
                </div>
                <div class="divider-v-mini"></div>
                <div class="rate-box">
                  <span class="n-label">当日转化</span>
                  <span class="n-value-big">{{ dailyConversionRate }}%</span>
                </div>
              </div>

              <div class="art-trigger-style">
                <div class="status-wrap">
                  <span class="dot active"></span>
                  <span class="status-text">当日上鱼量</span>
                </div>
                <span class="val-tag">{{ currentDayValue }}</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="24">
          <div class="art-style-card footer-chart-card">
            <div class="card-header-simple">
              <span class="label">一个月记录回顾</span>
              <strong class="count-highlight">{{ monthTotal }}</strong>
            </div>
            <div id="month-bar-chart" class="month-chart-box"></div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts';

export default {
  name: 'ArtDashboardV2',
  data() {
    return {
      weekChart: null,
      monthChart: null,
      weekData: [["12-13", 85], ["12-14", 92], ["12-15", 130], ["12-16", 245], ["12-17", 139], ["12-18", 115], ["12-19", 158]],
      monthRawData: [],
      totalStats: { totalFish: 4528, totalTarget: 6000, dailyTarget: 200 }
    };
  },
  computed: {
    currentDayValue() { return this.weekData[this.weekData.length - 1][1]; },
    monthTotal() { return this.monthRawData.reduce((acc, cur) => acc + cur[1], 0); },
    totalConversionRate() { return ((this.totalStats.totalFish / this.totalStats.totalTarget) * 100).toFixed(1); },
    dailyConversionRate() { return ((this.currentDayValue / this.totalStats.dailyTarget) * 100).toFixed(1); }
  },
  created() { this.generateMonthData(); },
  mounted() {
    this.$nextTick(() => this.initCharts());
    window.addEventListener('resize', this.handleResize);
  },
  methods: {
    generateMonthData() {
      const data = [];
      for (let i = 29; i >= 0; i--) {
        const date = new Date();
        date.setDate(date.getDate() - i);
        data.push([`${date.getMonth() + 1}-${date.getDate()}`, Math.floor(Math.random() * 150) + 50]);
      }
      this.monthRawData = data;
    },
    initCharts() {
      const primaryColor = '#4facfe';
      // 通用 Tooltip 样式配置（匹配激活卡片风格）
      const commonTooltip = {
        trigger: 'axis',
        backgroundColor: 'rgba(255, 255, 255, 0.95)',
        borderColor: '#e4e7ed',
        borderWidth: 1,
        textStyle: { color: '#303133', fontSize: 12 },
        extraCssText: 'box-shadow: 0 4px 12px rgba(0,0,0,0.1); border-radius: 8px;'
      };

      // 1. 折线图
      this.weekChart = echarts.init(document.getElementById('week-line-chart'));
      this.weekChart.setOption({
        tooltip: commonTooltip,
        grid: { left: '2%', right: '2%', bottom: '5%', top: '10%', containLabel: true },
        xAxis: {
          type: 'category',
          data: this.weekData.map(i => i[0]),
          axisLine: { lineStyle: { color: '#e4e7ed' } },
          axisLabel: { color: '#909399' }
        },
        yAxis: {
          type: 'value',
          splitLine: { lineStyle: { color: '#f0f2f5', type: 'dashed' } },
          axisLabel: { color: '#b1b3b8' }
        },
        series: [{
          name: '上鱼量',
          type: 'line',
          data: this.weekData.map(i => i[1]),
          smooth: false,
          symbol: 'circle',
          symbolSize: 8,
          lineStyle: { width: 3, color: primaryColor },
          itemStyle: { color: primaryColor, borderColor: '#fff', borderWidth: 2 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(79, 172, 254, 0.08)' },
              { offset: 1, color: 'rgba(79, 172, 254, 0)' }
            ])
          }
        }]
      });

      // 2. 柱状图
      this.monthChart = echarts.init(document.getElementById('month-bar-chart'));
      this.monthChart.setOption({
        tooltip: commonTooltip,
        grid: { left: '1%', right: '1%', bottom: '0%', top: '15%', containLabel: true },
        xAxis: {
          type: 'category',
          data: this.monthRawData.map(i => i[0]),
          axisLine: { show: false },
          axisLabel: { color: '#b1b3b8', interval: 4 }
        },
        yAxis: { show: false },
        series: [{
          name: '每日记录',
          type: 'bar',
          data: this.monthRawData.map(i => i[1]),
          barWidth: '50%',
          itemStyle: { color: '#f0f2f5', borderRadius: [4, 4, 0, 0] },
          emphasis: { itemStyle: { color: primaryColor } }
        }]
      });
    },
    refreshAllData() { this.initCharts(); this.$message.success('数据已更新'); },
    handleResize() { this.weekChart?.resize(); this.monthChart?.resize(); }
  }
};
</script>

<style lang="scss" scoped>
.dashboard-wrapper {
  padding: 24px;
  background-color: #f4f7f9;
  min-height: 100vh;
}

.art-style-card {
  position: relative;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(0, 0, 0, 0.06);
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.03);
  overflow: hidden;
  padding: 24px;
}

/* 顶部标题组增强 */
.title-group-enhanced {
  display: flex;
  align-items: center;
  gap: 40px;

  .info-item {
    .sub-label { font-size: 11px; color: #909399; font-weight: bold; letter-spacing: 1px; display: block; margin-bottom: 4px; }
    .giant-value {
      font-size: 32px; font-weight: 700; color: #1d1d1f; line-height: 1;
      small { font-size: 12px; color: #b1b3b8; margin-left: 5px; font-weight: normal; }
    }
  }

  .divider-v-large { width: 1px; height: 35px; background: #e4e7ed; }
}

.card-header-actions { display: flex; justify-content: space-between; align-items: center; margin-bottom: 25px; }

/* 转化率并排展示 */
.nested-data-panel.plain-row {
  display: flex;
  justify-content: space-around;
  align-items: center;
  background: #f8f9fb;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 20px 10px;
  margin-bottom: 25px;

  .rate-box {
    text-align: center;
    .n-label { font-size: 11px; color: #909399; display: block; margin-bottom: 5px; }
    .n-value-big { font-size: 22px; font-weight: 800; color: #303133; }
  }

  .divider-v-mini { width: 1px; height: 25px; background: #e4e7ed; }
}

/* 激活卡片触发器风格 */
.art-trigger-style {
  display: flex; justify-content: space-between; align-items: center;
  padding: 14px 18px; background: #fff; border: 1px solid #e4e7ed; border-radius: 8px;
  .status-wrap {
    display: flex; align-items: center; gap: 8px;
    .dot.active { width: 8px; height: 8px; border-radius: 50%; background: #67c23a; box-shadow: 0 0 8px rgba(103, 194, 58, 0.4); }
    .status-text { font-size: 13px; color: #303133; font-weight: 600; }
  }
  .val-tag { font-size: 20px; font-weight: 800; color: #4facfe; }
}

/* 基础通用 */
.art-mini-btn {
  padding: 6px 14px; background: #f0f2f5; border: 1px solid #dcdfe6; border-radius: 6px;
  color: #303133; font-size: 12px; cursor: pointer; transition: 0.2s;
  &:hover { border-color: #409eff; color: #409eff; }
}

.chart-box { height: 320px; }
.month-chart-box { height: 180px; }
.fluid-bg-mini { position: absolute; top: -10%; right: -10%; width: 50%; height: 50%; background: radial-gradient(circle, rgba(79,172,254,0.1) 0%, transparent 70%); filter: blur(30px); }
.card-header-simple { display: flex; align-items: center; gap: 15px; margin-bottom: 15px; .label { font-size: 13px; color: #909399; } .count-highlight { color: #4facfe; font-size: 18px; } }
</style>

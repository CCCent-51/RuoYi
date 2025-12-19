<template>
  <div class="dashboard-container">
    <el-card class="box-card dashboard-chart">
      <el-row :gutter="20">
        <el-col :span="16">
          <div class="chart-section">
            <div class="chart-wrapper">
              <div class="chart-title-area">
                <span class="title-label">最近 7 日趋势</span>
                <span class="highlight-value">{{ currentDayValue }} <small>TODAY</small></span>
              </div>
              <div id="week-line-chart" class="chart-container"></div>
            </div>
            <el-button type="info" size="mini" plain icon="el-icon-refresh" @click="refreshAllData">
              同步最新维度
            </el-button>
          </div>
        </el-col>

        <el-col :span="8">
          <div class="summary-section">
            <p class="summary-title">总上鱼量 (累计)</p>
            <p class="summary-value">{{ totalStats.totalFish }}</p>
            <p class="summary-tip">含主卡及历史填卡所有记录</p>

            <div class="rate-card">
              <div class="rate-item">
                <div class="rate-header">
                  <span>总转化率</span>
                  <span class="rate-num">{{ totalConversionRate }}%</span>
                </div>
                <div class="custom-progress-bg">
                  <div class="custom-progress-fill" :style="{width: totalConversionRate + '%', background: '#7c4dff'}"></div>
                </div>
              </div>
              <div class="rate-item">
                <div class="rate-header">
                  <span>当日转化率</span>
                  <span class="rate-num">{{ dailyConversionRate }}%</span>
                </div>
                <div class="custom-progress-bg">
                  <div class="custom-progress-fill" :style="{width: dailyConversionRate + '%', background: '#00f2fe'}"></div>
                </div>
              </div>
            </div>

            <p class="summary-title" style="margin-top: 35px;">当日上鱼量</p>
            <p class="summary-value" style="color: #00f2fe; font-size: 32px;">{{ currentDayValue }}</p>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 30px;">
        <el-col :span="24">
          <div class="month-chart-section">
            <p class="chart-header-label">一个月记录回顾 <strong class="month-num">{{ monthTotal }}</strong></p>
            <div id="month-bar-chart" class="month-chart-container"></div>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script>
import * as echarts from 'echarts';

export default {
  name: 'Dashboard',
  data() {
    return {
      weekChart: null,
      monthChart: null,
      // 7天折线图数据
      weekData: [
        ["12-13", 85], ["12-14", 92], ["12-15", 130], ["12-16", 245],
        ["12-17", 139], ["12-18", 115], ["12-19", 158] // 最后一天即为今日
      ],
      // 一个月柱状图数据 (模拟30天)
      monthRawData: [],
      totalStats: {
        totalFish: 4528, // 演示总量
        totalTarget: 6000, // 用于计算总转化率
        dailyTarget: 200 // 用于计算当日转化率
      }
    };
  },
  computed: {
    // 获取今日数据（折线图最后一位）
    currentDayValue() {
      return this.weekData[this.weekData.length - 1][1];
    },
    // 计算月总量
    monthTotal() {
      return this.monthRawData.reduce((acc, cur) => acc + cur[1], 0);
    },
    // 计算总转化率
    totalConversionRate() {
      return ((this.totalStats.totalFish / this.totalStats.totalTarget) * 100).toFixed(1);
    },
    // 计算当日转化率 (今日量 / 今日目标)
    dailyConversionRate() {
      return ((this.currentDayValue / this.totalStats.dailyTarget) * 100).toFixed(1);
    }
  },
  created() {
    this.generateMonthData();
  },
  mounted() {
    this.$nextTick(() => {
      this.initAllCharts();
    });
    window.addEventListener('resize', this.handleResize);
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize);
    if (this.weekChart) this.weekChart.dispose();
    if (this.monthChart) this.monthChart.dispose();
  },
  methods: {
    // 随机生成过去30天的数据用于展示
    generateMonthData() {
      const data = [];
      for (let i = 29; i >= 0; i--) {
        const date = new Date();
        date.setDate(date.getDate() - i);
        const dateStr = `${date.getMonth() + 1}-${date.getDate()}`;
        data.push([dateStr, Math.floor(Math.random() * 150) + 50]);
      }
      this.monthRawData = data;
    },
    initAllCharts() {
      this.renderWeekLine();
      this.renderMonthBar();
    },
    // 精致 7 天折线图
    renderWeekLine() {
      const chartDom = document.getElementById('week-line-chart');
      if (!chartDom) return;
      this.weekChart = echarts.init(chartDom);

      const option = {
        visualMap: [{
          show: false,
          type: 'continuous',
          min: 50,
          max: 250,
          inRange: { color: ['#00f2fe', '#7c4dff'] }
        }],
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'line', lineStyle: { color: '#eee', type: 'dashed' } }
        },
        grid: { left: '2%', right: '3%', bottom: '2%', top: '15%', containLabel: true },
        xAxis: {
          type: 'category',
          data: this.weekData.map(i => i[0]),
          boundaryGap: true,
          axisLine: { lineStyle: { color: '#eee' } },
          axisLabel: { color: '#999', fontSize: 11 }
        },
        yAxis: {
          type: 'value',
          splitLine: { lineStyle: { color: '#f8f8f8' } },
          axisLabel: { color: '#ccc' }
        },
        series: [{
          type: 'line',
          data: this.weekData.map(i => i[1]),
          smooth: false,
          symbol: 'circle',
          symbolSize: 6,
          lineStyle: { width: 2 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(124, 77, 255, 0.15)' },
              { offset: 1, color: 'rgba(124, 77, 255, 0)' }
            ])
          }
        }]
      };
      this.weekChart.setOption(option);
    },
    // 清晰月度柱状图
    renderMonthBar() {
      const chartDom = document.getElementById('month-bar-chart');
      if (!chartDom) return;
      this.monthChart = echarts.init(chartDom);

      const option = {
        tooltip: { trigger: 'axis' },
        grid: { left: '1%', right: '1%', bottom: '5%', top: '15%', containLabel: true },
        xAxis: {
          type: 'category',
          data: this.monthRawData.map(i => i[0]),
          axisTick: { show: false },
          axisLine: { lineStyle: { color: '#eee' } },
          axisLabel: { color: '#bbb', fontSize: 10, interval: 2 } // 每隔两个显示一个坐标，避免拥挤
        },
        yAxis: {
          type: 'value',
          splitLine: { lineStyle: { color: '#f9f9f9' } },
          axisLabel: { color: '#ddd' }
        },
        series: [{
          type: 'bar',
          data: this.monthRawData.map(i => i[1]),
          barWidth: '45%',
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#9face6' },
              { offset: 1, color: '#74ebd5' }
            ]),
            borderRadius: [4, 4, 0, 0]
          },
          emphasis: { itemStyle: { color: '#7c4dff' } }
        }]
      };
      this.monthChart.setOption(option);
    },
    refreshAllData() {
      this.generateMonthData();
      this.initAllCharts();
      this.$message.success('云端数据同步完成');
    },
    handleResize() {
      this.weekChart && this.weekChart.resize();
      this.monthChart && this.monthChart.resize();
    }
  }
};
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
  background-color: #fafbfc;
}

.dashboard-chart {
  border-radius: 12px;
  border: 1px solid #f0f1f2;
}

.chart-title-area {
  margin-bottom: 15px;
}

.title-label {
  font-size: 13px;
  color: #a0a0a0;
  letter-spacing: 1px;
}

.highlight-value {
  display: block;
  font-size: 38px;
  font-weight: 800;
  color: #2c3e50;
}

.highlight-value small {
  font-size: 12px;
  color: #bfcbd9;
  margin-left: 5px;
}

.chart-container {
  height: 300px;
}

.month-chart-container {
  height: 220px;
}

/* 右侧侧边栏 */
.summary-section {
  padding-left: 25px;
  border-left: 1px solid #f2f3f5;
}

.summary-title {
  font-size: 12px;
  color: #909399;
  margin-bottom: 5px;
}

.summary-value {
  font-size: 40px;
  font-weight: 900;
  color: #333;
  margin: 0;
  letter-spacing: -1px;
}

.summary-tip {
  font-size: 11px;
  color: #c0c4cc;
  margin-bottom: 25px;
}

.rate-item {
  margin-bottom: 15px;
}

.rate-header {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #606266;
  margin-bottom: 5px;
}

.rate-num {
  font-weight: bold;
}

.custom-progress-bg {
  height: 6px;
  background: #f0f2f5;
  border-radius: 3px;
  overflow: hidden;
}
.custom-progress-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 0.8s ease-in-out;
}

.month-num {
  color: #7c4dff;
  font-size: 20px;
  margin-left: 10px;
}

.chart-header-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 10px;
}
</style>

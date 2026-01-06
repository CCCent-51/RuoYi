<template>
  <div class="dashboard-wrapper">
    <div class="main-content-panel">
      <el-row :gutter="20">
        <el-col :span="17">
          <div class="art-style-card trend-section">
            <div class="card-header-actions">
              <div class="title-group-enhanced">
                <div class="info-item">
                  <span class="sub-label">总访问</span>
                  <div class="giant-value">{{ rawData.allAccessNum }}</div>
                </div>
                <div class="divider-v-large"></div>
                <div class="info-item">
                  <span class="sub-label">日访问</span>
                  <div class="giant-value">{{ rawData.todayAccessNum }} <small>VISITS</small></div>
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
              <div class="data-block total-fish-highlight">
                <span class="label">累计上鱼总量</span>
                <div class="total-val">{{ rawData.allFish }} <small>PCS</small></div>
              </div>

              <div class="data-block">
                <span class="label">数据实时监控</span>
                <p class="tip">实时更新自云端维度</p>
              </div>

              <div class="nested-data-panel plain-row">
                <div class="rate-box">
                  <span class="n-label">总转化率</span>
                  <span class="n-value-big">{{ rawData.allConversion }}%</span>
                </div>
                <div class="divider-v-mini"></div>
                <div class="rate-box">
                  <span class="n-label">当日转化</span>
                  <span class="n-value-big">{{ rawData.todayConversion }}%</span>
                </div>
              </div>

              <div class="art-trigger-style">
                <div class="status-wrap">
                  <span class="dot active"></span>
                  <span class="status-text">当日上鱼量</span>
                </div>
                <span class="val-tag">{{ rawData.todayFish }}</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts';
import request from "@/utils/request";
import {getLaw, getTrend} from "@/api/track/law";

export default {
  name: 'ArtDashboardV2',
  data() {
    return {
      weekChart: null,
      monthChart: null,
      weekData: [],
      totalStats: { totalFish: 4528, totalTarget: 6000, dailyTarget: 200 },
      rawData: {
        allConversion:0,
        todayConversion:0,
        allFish:0,
        todayFish:0,
        allAccessNum:0,
        todayAccessNum:0,
      }
    };
  },
  computed: {
  },
  created() {
     this.fetchDashboardData();
  },
  mounted() {
    window.addEventListener('resize', this.handleResize);
  },
  methods: {
    async fetchDashboardData() {
      const [baseRes, trendRes] = await Promise.all([
        getLaw(),
        getTrend() // 调用新接口
      ]);
      this.rawData = baseRes.data;
      this.weekData = trendRes.data;
      // 4. 数据到位后，初始化或更新图表
      this.initCharts();
    },
    initCharts() {
      this.weekChart = echarts.init(document.getElementById('week-line-chart'));

      const option = {
        tooltip: {
          trigger: 'axis',
          // 增强悬浮窗展示，同时看到两个数据
          formatter: params => {
            let res = `<div style="font-weight:bold;margin-bottom:4px;">${params[0].name}</div>`;
            params.forEach(item => {
              res += `<div>${item.marker} ${item.seriesName}: <span style="float:right;font-weight:bold;margin-left:20px;">${item.value}</span></div>`;
            });
            return res;
          }
        },
        legend: { data: ['访问量', '上鱼量'], bottom: 0 }, // 图例
        grid: { left: '3%', right: '3%', bottom: '10%', top: '10%', containLabel: true },
        xAxis: {
          type: 'category',
          data: this.weekData.map(i => i.day),
          axisLine: { lineStyle: { color: '#e4e7ed' } }
        },
        yAxis: [
          {
            type: 'value',
            name: '访问',
            splitLine: { show: false }
          },
          {
            type: 'value',
            name: '上鱼',
            splitLine: { lineStyle: { type: 'dashed' } }
          }
        ],
        series: [
          {
            name: '访问量',
            type: 'line',
            yAxisIndex: 0, // 使用左侧坐标轴
            data: this.weekData.map(i => i.accessCount),
            smooth: true,
            itemStyle: { color: '#909399' }, // 灰色表示流量背景
            lineStyle: { width: 2, type: 'dashed' } // 虚线
          },
          {
            name: '上鱼量',
            type: 'line',
            yAxisIndex: 1, // 使用右侧坐标轴
            data: this.weekData.map(i => i.fishCount),
            smooth: true,
            symbolSize: 8,
            itemStyle: { color: '#000000' }, // 黑色实线表示核心产出
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(0,0,0,0.1)' },
                { offset: 1, color: 'transparent' }
              ])
            }
          }
        ]
      };
      this.weekChart.setOption(option);
    },
    refreshAllData() { this.fetchDashboardData(); this.$message.success('数据已更新'); },
    handleResize() { this.weekChart?.resize(); this.monthChart?.resize(); }
  }
};
</script>

<style lang="scss" scoped>
/* 保持你原有的所有样式不变 */
.dashboard-wrapper {
  padding: 20px;
  background-color: transparent;
  min-height: auto;
  height: 100%;
  box-sizing: border-box;
}

.main-content-panel {
  /* 确保内部 Row 不会撑开额外高度 */
  height: 100%;
}

.art-style-card {
  position: relative;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(0, 0, 0, 0.06);
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.03);
  overflow: hidden;
  padding: 24px;
}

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

.data-block {
  margin-bottom: 20px;
  .label { font-size: 14px; font-weight: 600; color: #303133; display: block; margin-bottom: 4px; }
  .tip { font-size: 12px; color: #909399; margin: 0; }
}

/* 新增：总上鱼量专用样式，保持与你的 art-trigger-style 逻辑呼应 */
.total-fish-highlight {
  background: #f8f9fb;
  padding: 15px;
  border-radius: 8px;
  border-left: 4px solid #000; /* 使用你折线图的 primaryColor */
  margin-bottom: 25px !important;
  .total-val {
    font-size: 26px; font-weight: 800; color: #1d1d1f; margin-top: 5px;
    small { font-size: 12px; color: #909399; font-weight: normal; }
  }
}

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

.art-mini-btn {
  padding: 6px 14px; background: #f0f2f5; border: 1px solid #dcdfe6; border-radius: 6px;
  color: #303133; font-size: 12px; cursor: pointer; transition: 0.2s;
  &:hover { border-color: #409eff; color: #409eff; }
}

.chart-box {
  /* 使用响应式高度或确保总高度受控 */
  height: calc(100vh - 350px);
  min-height: 280px;
}
.fluid-bg-mini { position: absolute; top: -10%; right: -10%; width: 50%; height: 50%; background: radial-gradient(circle, rgba(79,172,254,0.1) 0%, transparent 70%); filter: blur(30px); }
</style>

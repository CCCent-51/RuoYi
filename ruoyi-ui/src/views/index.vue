<template>
  <div class="dashboard-container">
    <el-card class="box-card dashboard-chart">
      <el-row :gutter="20">
        <el-col :span="16">
          <div class="chart-section">
            <p class="chart-header-value">总访问量 <strong class="highlight-value">9</strong></p>

            <div id="visit-chart" class="chart-container">
            </div>

            <p class="chart-footer-value">日访问量 <strong class="highlight-value">6</strong></p>

            <el-button type="danger" size="small" plain icon="el-icon-refresh">
              重置
            </el-button>
          </div>
        </el-col>

        <el-col :span="8">
          <div class="summary-section">
            <p class="summary-title">总上鱼量</p>
            <p class="summary-value">0</p>
            <p class="summary-tip">每次提交卡片都算一次上鱼(主卡+填卡历史)</p>

            <el-row :gutter="10">
              <el-col :span="12" class="conversion-rate-item">
                <p>总转化率 <span class="rate-value">0.00%</span></p>
                <el-progress :percentage="0" :stroke-width="6" :show-text="false" color="#45c55d"></el-progress>
              </el-col>
              <el-col :span="12" class="conversion-rate-item">
                <p>日转化率 <span class="rate-value">0.00%</span></p>
                <el-progress :percentage="0" :stroke-width="6" :show-text="false" color="#45c55d"></el-progress>
              </el-col>
            </el-row>

            <p class="summary-title" style="margin-top: 20px;">日上鱼量</p>
            <p class="summary-value">0</p>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script>
// 在实际项目中，需要确保 ECharts 已经被正确安装并导入
import * as echarts from 'echarts';

export default {
  name: 'Dashboard',
  data() {
    return {
      // 访问量数据，模拟波动曲线
      visitData: [7, 8, 9, 7, 8.5, 9.2, 8.8, 9]
    };
  },
  mounted() {
    this.renderChart();
    // 监听窗口大小变化，以保证图表响应式
    window.addEventListener('resize', this.handleResize);
  },
  beforeDestroy() {
    // 销毁组件时移除监听器
    window.removeEventListener('resize', this.handleResize);
    if (this.myChart) {
      this.myChart.dispose();
    }
  },
  methods: {
    // ECharts 渲染函数
    renderChart() {
      const chartDom = document.getElementById('visit-chart');
      if (!chartDom) return;

      // 初始化 ECharts 实例
      this.myChart = echarts.init(chartDom);

      const option = {
        // 隐藏所有不必要的边框、网格和坐标轴
        grid: {
          left: '0%',
          right: '0%',
          bottom: '0%',
          top: '10%',
          containLabel: false
        },
        xAxis: {
          type: 'category',
          show: false, // 隐藏 X 轴
          boundaryGap: false, // 曲线从边界开始
          data: []
        },
        yAxis: {
          type: 'value',
          show: false // 隐藏 Y 轴
        },
        series: [
          {
            data: this.visitData,
            type: 'line',
            smooth: true, // 启用平滑曲线，更像图片效果
            showSymbol: false, // 隐藏数据点
            lineStyle: {
              color: '#409EFF', // Element UI Primary Blue
              width: 2
            }
          }
        ]
      };

      this.myChart.setOption(option);
    },

    // 处理窗口尺寸变化
    handleResize() {
      if (this.myChart) {
        this.myChart.resize();
      }
    }
  }
};
</script>

<style scoped>
/* --- 布局容器和卡片样式 --- */
.dashboard-container {
  padding: 20px;
}

.dashboard-chart {
  /* 调整最小高度以包含所有内容 */
  min-height: 250px;
}

/* --- 左侧图表区域样式 --- */
.chart-section {
  padding: 10px;
  /* 确保左侧内容在垂直方向上与右侧对齐 */
  height: 100%;
}

.chart-container {
  height: 120px; /* ECharts 渲染区域高度 */
  margin: 10px 0 10px 0;
  /* 背景透明，让曲线浮在白底上 */
  background-color: transparent;
}

/* 访问量文本样式 */
.chart-header-value,
.chart-footer-value {
  font-size: 14px;
  color: #606266;
}

/* 访问量数字高亮样式 */
.highlight-value {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-left: 5px;
}

/* --- 右侧汇总区域样式 --- */
.summary-section {
  padding: 10px;
  /* 模拟图片中的右侧灰色背景（如果需要的话，图片中是白色，所以这里保持默认） */
}

.summary-title {
  font-size: 14px;
  font-weight: normal;
  color: #909399; /* 浅灰色文本 */
  margin-bottom: 5px;
}

.summary-value {
  font-size: 30px;
  font-weight: bold;
  color: #303133; /* 深色数字，与图片接近 */
  margin-top: 0;
  margin-bottom: 10px;
}

.summary-tip {
  font-size: 12px;
  color: #909399;
  margin-bottom: 20px;
}

/* 转化率容器样式 */
.conversion-rate-item p {
  font-size: 12px;
  color: #909399;
  margin: 0 0 5px 0;
  white-space: nowrap;
}

.rate-value {
  color: #45c55d; /* 绿色，匹配图片中转化率的颜色 */
  font-weight: bold;
}

.el-progress {
  margin-top: 0;
}
</style>

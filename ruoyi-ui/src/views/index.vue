<template>
  <div class="dashboard-container">
    <el-card class="box-card dashboard-chart">
      <!-- 第一行：周记录和上鱼量 -->
      <el-row :gutter="20">
        <el-col :span="16">
          <div class="chart-section">
            <!-- 一周记录柱状图 -->
            <div class="chart-wrapper">
              <p class="chart-header-value">一周记录 <strong class="highlight-value">35</strong></p>
              <div id="week-chart" class="chart-container"></div>
            </div>

            <el-button type="danger" size="small" plain icon="el-icon-refresh" style="margin-top: 10px;">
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
      
      <!-- 第二行：月记录独占一行 -->
      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="24">
          <div class="month-chart-section">
            <p class="chart-header-value">一个月记录 <strong class="highlight-value">156</strong></p>
            <div id="month-chart" class="month-chart-container"></div>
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
      // 一周记录数据
      weekData: {
        categories: [],
        values: []
      },
      // 一个月记录数据
      monthData: {
        categories: [],
        values: []
      },
      // 图表实例
      weekChart: null,
      monthChart: null,
      // 定时器
      updateTimer: null
    };
  },
  mounted() {
    // 初始化数据
    this.generateWeekData();
    this.generateMonthData();
    // 渲染两个柱状图
    this.renderWeekChart();
    this.renderMonthChart();
    // 监听窗口大小变化，以保证图表响应式
    window.addEventListener('resize', this.handleResize);
    // 设置定时器，每天12点自动更新数据
    this.setUpdateTimer();
  },
  beforeDestroy() {
    // 销毁组件时移除监听器
    window.removeEventListener('resize', this.handleResize);
    // 清除定时器
    if (this.updateTimer) {
      clearTimeout(this.updateTimer);
    }
    // 销毁图表实例
    if (this.weekChart) {
      this.weekChart.dispose();
    }
    if (this.monthChart) {
      this.monthChart.dispose();
    }
  },
  methods: {
    // 生成最近7天的数据（包括今天）
    generateWeekData() {
      const now = new Date();
      const categories = [];
      const values = [];

      for (let i = 6; i >= 0; i--) {
        const date = new Date(now);
        date.setDate(date.getDate() - i);

        // 格式化日期显示
        const month = date.getMonth() + 1;
        const day = date.getDate();
        const weekDay = this.getWeekDay(date.getDay());
        categories.push(`${month}/${day}(${weekDay})`);

        // 生成随机数据
        values.push(Math.round(Math.random() * 20) + 5);
      }

      this.weekData.categories = categories;
      this.weekData.values = values;
    },

    // 生成整个月的每天数据
    generateMonthData() {
      const now = new Date();
      const year = now.getFullYear();
      const month = now.getMonth();
      const categories = [];
      const values = [];

      // 获取当月天数
      const daysInMonth = new Date(year, month + 1, 0).getDate();

      for (let i = 1; i <= daysInMonth; i++) {
        // 格式化日期显示
        categories.push(`${month + 1}/${i}`);

        // 生成随机数据
        values.push(Math.round(Math.random() * 20) + 5);
      }

      this.monthData.categories = categories;
      this.monthData.values = values;
    },

    // 获取星期几
    getWeekDay(day) {
      const weekDays = ['日', '一', '二', '三', '四', '五', '六'];
      return weekDays[day];
    },

    // 设置每天12点自动更新的定时器
    setUpdateTimer() {
      const now = new Date();
      // 计算距离明天12点的时间
      const tomorrow = new Date(now);
      tomorrow.setDate(tomorrow.getDate() + 1);
      tomorrow.setHours(12, 0, 0, 0);

      const timeUntilUpdate = tomorrow.getTime() - now.getTime();

      // 设置定时器
      this.updateTimer = setTimeout(() => {
        // 更新数据
        this.generateWeekData();
        this.generateMonthData();
        // 重新渲染图表
        this.renderWeekChart();
        this.renderMonthChart();
        // 重新设置定时器
        this.setUpdateTimer();
      }, timeUntilUpdate);
    },

    // 渲染一周记录柱状图
    renderWeekChart() {
      const chartDom = document.getElementById('week-chart');
      if (!chartDom) return;

      // 初始化 ECharts 实例
      if (!this.weekChart) {
        this.weekChart = echarts.init(chartDom);
      }

      const option = {
        grid: {
          left: '5%',
          right: '5%',
          bottom: '10%',
          top: '10%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: this.weekData.categories,
          axisLabel: {
            fontSize: 12,
            rotate: 45
          }
        },
        yAxis: {
          type: 'value',
          splitLine: {
            lineStyle: {
              type: 'dashed'
            }
          }
        },
        series: [
          {
            data: this.weekData.values,
            type: 'bar',
            barWidth: '40%',
            itemStyle: {
              color: '#409EFF'
            }
          }
        ]
      };

      this.weekChart.setOption(option);
    },

    // 渲染一个月记录柱状图
    renderMonthChart() {
      const chartDom = document.getElementById('month-chart');
      if (!chartDom) return;

      // 初始化 ECharts 实例
      if (!this.monthChart) {
        this.monthChart = echarts.init(chartDom);
      }

      const option = {
        grid: {
          left: '5%',
          right: '5%',
          bottom: '20%',
          top: '10%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: this.monthData.categories,
          axisLabel: {
            fontSize: 10,
            rotate: 45
          }
        },
        yAxis: {
          type: 'value',
          splitLine: {
            lineStyle: {
              type: 'dashed'
            }
          }
        },
        series: [
          {
            data: this.monthData.values,
            type: 'bar',
            barWidth: '30%',
            itemStyle: {
              color: '#67C23A'
            }
          }
        ]
      };

      this.monthChart.setOption(option);
    },

    // 处理窗口尺寸变化
    handleResize() {
      if (this.weekChart) {
        this.weekChart.resize();
      }
      if (this.monthChart) {
        this.monthChart.resize();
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
  /* 调整最小高度以包含两个柱状图 */
  min-height: 550px;
}

/* --- 左侧图表区域样式 --- */
.chart-section {
  padding: 10px;
  /* 确保左侧内容在垂直方向上与右侧对齐 */
  height: 100%;
}

.chart-wrapper {
  margin-bottom: 20px;
}

.chart-container {
  height: 200px; /* 调整图表高度以适应两个柱状图 */
  margin: 10px 0 10px 0;
  /* 背景透明，让柱状图浮在白底上 */
  background-color: transparent;
}

/* --- 月记录图表区域样式 --- */
.month-chart-section {
  padding: 10px;
}

.month-chart-container {
  height: 250px; /* 月记录图表高度更大，因为数据更多 */
  margin: 10px 0 10px 0;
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

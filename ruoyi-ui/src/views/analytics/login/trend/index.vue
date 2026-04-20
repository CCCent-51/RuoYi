<template>
  <div class="login-trend-container">
    <!-- 筛选条件 -->
    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" size="small">
        <el-form-item label="时间粒度">
          <el-radio-group v-model="granularity" @change="loadData">
            <el-radio-button label="hour">按小时</el-radio-button>
            <el-radio-button label="day">按天</el-radio-button>
            <el-radio-button label="week">按周</el-radio-button>
            <el-radio-button label="month">按月</el-radio-button>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
            @change="loadData"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="loadData">查询</el-button>
          <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 趋势统计摘要 -->
    <el-row :gutter="20" class="summary-row">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-label">总登录次数</div>
            <div class="stat-value">{{ summary.totalLogins || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-label">日均登录</div>
            <div class="stat-value">{{ summary.avgDailyLogins || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-label">峰值日期</div>
            <div class="stat-value text-small">{{ summary.peakDay || '-' }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-label">峰值登录数</div>
            <div class="stat-value">{{ summary.peakCount || 0 }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 登录趋势图 -->
    <el-card shadow="never">
      <div slot="header">
        <span>登录趋势分析</span>
      </div>
      <div ref="trendChart" style="height: 400px"></div>
    </el-card>

    <!-- 时段热力图 -->
    <el-card shadow="never" style="margin-top: 20px">
      <div slot="header">
        <span>登录时段热力图</span>
        <span class="header-tip">（颜色越深表示登录越频繁）</span>
      </div>
      <div ref="heatmapChart" style="height: 300px"></div>
    </el-card>

    <!-- Top 活跃用户 -->
    <el-card shadow="never" style="margin-top: 20px">
      <div slot="header">
        <span>Top 10 活跃用户</span>
      </div>
      <el-table
        :data="topUsers"
        style="width: 100%"
        :default-sort="{prop: 'loginCount', order: 'descending'}"
      >
        <el-table-column type="index" label="排名" width="80" align="center" />
        <el-table-column prop="userName" label="用户名" width="150" />
        <el-table-column prop="loginCount" label="登录次数" width="120" sortable>
          <template slot-scope="scope">
            <el-tag type="success">{{ scope.row.loginCount }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="successRate" label="成功率" width="120" sortable>
          <template slot-scope="scope">
            <el-progress
              :percentage="scope.row.successRate"
              :color="scope.row.successRate >= 90 ? '#67C23A' : '#E6A23C'"
            />
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginTime" label="最后登录时间" width="180" />
        <el-table-column prop="lastLoginLocation" label="最后登录地点" />
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { getLoginTrendDetail, getLoginHeatmap, getTopUsers } from '@/api/analytics/login'
import * as echarts from 'echarts'

export default {
  name: 'LoginTrend',
  data() {
    return {
      loading: false,
      granularity: 'day',
      dateRange: [],
      trendData: {
        xAxis: [],
        series: []
      },
      heatmapData: [],
      topUsers: [],
      summary: {},
      trendChart: null,
      heatmapChart: null
    }
  },
  mounted() {
    this.initCharts()
    this.initDateRange()
    this.loadData()
  },
  beforeDestroy() {
    if (this.trendChart) {
      this.trendChart.dispose()
    }
    if (this.heatmapChart) {
      this.heatmapChart.dispose()
    }
    window.removeEventListener('resize', this.handleResize)
  },
  methods: {
    // 初始化图表
    initCharts() {
      this.trendChart = echarts.init(this.$refs.trendChart)
      this.heatmapChart = echarts.init(this.$refs.heatmapChart)
      window.addEventListener('resize', this.handleResize)
    },
    
    // 初始化日期范围（默认最近7天）
    initDateRange() {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 7)
      this.dateRange = [
        this.formatDate(start),
        this.formatDate(end)
      ]
    },
    
    // 加载所有数据
    async loadData() {
      this.loading = true
      try {
        await Promise.all([
          this.loadTrendData(),
          this.loadHeatmapData(),
          this.loadTopUsers()
        ])
      } finally {
        this.loading = false
      }
    },
    
    // 加载趋势数据
    async loadTrendData() {
      const params = {
        startDate: this.dateRange[0],
        endDate: this.dateRange[1],
        granularity: this.granularity
      }
      const res = await getLoginTrendDetail(params)
      if (res.code === 200) {
        this.trendData = res.data.trend
        this.summary = res.data.summary
        this.renderTrendChart()
      }
    },
    
    // 加载热力图数据
    async loadHeatmapData() {
      const res = await getLoginHeatmap({ timeRange: 'week' })
      if (res.code === 200) {
        this.heatmapData = res.data.heatmapData
        this.renderHeatmapChart()
      }
    },
    
    // 加载Top用户
    async loadTopUsers() {
      const res = await getTopUsers({ timeRange: 'week', limit: 10 })
      if (res.code === 200) {
        this.topUsers = res.data.topUsers || []
      }
    },
    
    // 渲染趋势图
    renderTrendChart() {
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross',
            label: {
              backgroundColor: '#6a7985'
            }
          }
        },
        legend: {
          data: ['成功登录', '失败登录']
        },
        toolbox: {
          feature: {
            saveAsImage: { title: '保存为图片' }
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: this.trendData.xAxis
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '成功登录',
            type: 'line',
            stack: 'Total',
            smooth: true,
            lineStyle: {
              width: 2
            },
            showSymbol: true,
            areaStyle: {
              opacity: 0.8,
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(103, 194, 58, 0.5)' },
                { offset: 1, color: 'rgba(103, 194, 58, 0.1)' }
              ])
            },
            emphasis: {
              focus: 'series'
            },
            data: this.trendData.series[0]?.data || [],
            itemStyle: {
              color: '#67C23A'
            }
          },
          {
            name: '失败登录',
            type: 'line',
            stack: 'Total',
            smooth: true,
            lineStyle: {
              width: 2
            },
            showSymbol: true,
            areaStyle: {
              opacity: 0.8,
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(245, 108, 108, 0.5)' },
                { offset: 1, color: 'rgba(245, 108, 108, 0.1)' }
              ])
            },
            emphasis: {
              focus: 'series'
            },
            data: this.trendData.series[1]?.data || [],
            itemStyle: {
              color: '#F56C6C'
            }
          }
        ]
      }
      this.trendChart.setOption(option)
    },
    
    // 渲染热力图
    renderHeatmapChart() {
      const hours = Array.from({ length: 24 }, (_, i) => i + '时')
      const days = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
      
      // 转换数据格式 [day, hour, value]
      const data = this.heatmapData.map(item => [
        item.hour,        
        item.day - 1, // day: 1-7 转为 0-6
        item.value || 0
      ])
      
      // 计算最大值用于颜色映射
      const maxValue = Math.max(...data.map(item => item[2]))
      
      const option = {
        tooltip: {
          position: 'top',
          formatter: params => {
            const h = params.data?.[0]
            const d = params.data?.[1]
            const v = params.data?.[2] ?? 0
            return `${days[d] || '-'} ${hours[h] || '-'}<br/>登录次数: ${v}`
          }
        },
        grid: {
          height: '50%',
          top: '10%'
        },
        xAxis: {
          type: 'category',
          data: hours,
          splitArea: {
            show: true
          }
        },
        yAxis: {
          type: 'category',
          data: days,
          splitArea: {
            show: true
          }
        },
        visualMap: {
          min: 0,
          max: maxValue,
          calculable: true,
          orient: 'horizontal',
          left: 'center',
          bottom: '15%',
          inRange: {
            color: ['#ebedf0', '#c6e48b', '#7bc96f', '#239a3b', '#196127']
          }
        },
        series: [
          {
            name: '登录次数',
            type: 'heatmap',
            data: data,
            label: {
              show: true
            },
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      }
      this.heatmapChart.setOption(option)
    },
    
    // 重置查询
    resetQuery() {
      this.granularity = 'day'
      this.initDateRange()
      this.loadData()
    },
    
    // 窗口大小变化
    handleResize() {
      this.trendChart?.resize()
      this.heatmapChart?.resize()
    },
    
    // 格式化日期
    formatDate(date) {
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    }
  }
}
</script>

<style lang="scss" scoped>
.login-trend-container {
  padding: 20px;
  
  .filter-card {
    margin-bottom: 20px;
  }
  
  .summary-row {
    margin-bottom: 20px;
    
    .stat-item {
      text-align: center;
      padding: 10px 0;
      
      .stat-label {
        font-size: 14px;
        color: #909399;
        margin-bottom: 10px;
      }
      
      .stat-value {
        font-size: 24px;
        font-weight: bold;
        color: #303133;
        
        &.text-small {
          font-size: 16px;
        }
      }
    }
  }
  
  .header-tip {
    font-size: 12px;
    color: #909399;
    margin-left: 10px;
  }
}
</style>

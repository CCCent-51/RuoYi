<template>
  <div class="analytics-dashboard">
    <!-- 时间范围选择器 -->
    <el-card class="filter-card" shadow="never">
      <el-radio-group v-model="timeRange" size="small" @change="handleTimeRangeChange">
        <el-radio-button label="today">今日</el-radio-button>
        <el-radio-button label="week">本周</el-radio-button>
        <el-radio-button label="month">本月</el-radio-button>
      </el-radio-group>
      <el-button
        icon="el-icon-refresh"
        size="small"
        style="margin-left: 10px"
        @click="refreshData"
      >刷新</el-button>
    </el-card>

    <!-- 核心指标卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
            <i class="el-icon-user"></i>
          </div>
          <div class="stat-content">
            <div class="stat-title">总登录次数</div>
            <div class="stat-value">{{ overview.loginStats.totalLogins || 0 }}</div>
            <div class="stat-compare" :class="getCompareClass(overview.loginStats.compareLastPeriod.totalLogins)">
              <i :class="getCompareIcon(overview.loginStats.compareLastPeriod.totalLogins)"></i>
              {{ overview.loginStats.compareLastPeriod.totalLogins || '-' }}
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
            <i class="el-icon-success"></i>
          </div>
          <div class="stat-content">
            <div class="stat-title">登录成功率</div>
            <div class="stat-value">{{ overview.loginStats.successRate || 0 }}%</div>
            <div class="stat-compare" :class="getCompareClass(overview.loginStats.compareLastPeriod.successRate)">
              <i :class="getCompareIcon(overview.loginStats.compareLastPeriod.successRate)"></i>
              {{ overview.loginStats.compareLastPeriod.successRate || '-' }}
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
            <i class="el-icon-user-solid"></i>
          </div>
          <div class="stat-content">
            <div class="stat-title">活跃用户数</div>
            <div class="stat-value">{{ overview.loginStats.activeUsers || 0 }}</div>
            <div class="stat-compare" :class="getCompareClass(overview.loginStats.compareLastPeriod.activeUsers)">
              <i :class="getCompareIcon(overview.loginStats.compareLastPeriod.activeUsers)"></i>
              {{ overview.loginStats.compareLastPeriod.activeUsers || '-' }}
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);">
            <i class="el-icon-document"></i>
          </div>
          <div class="stat-content">
            <div class="stat-title">总操作数</div>
            <div class="stat-value">{{ overview.operationStats.totalOperations || 0 }}</div>
            <div class="stat-compare" :class="getCompareClass(overview.operationStats.compareLastPeriod.totalOperations)">
              <i :class="getCompareIcon(overview.operationStats.compareLastPeriod.totalOperations)"></i>
              {{ overview.operationStats.compareLastPeriod.totalOperations || '-' }}
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <!-- 登录趋势图 -->
      <el-col :span="16">
        <el-card shadow="never">
          <div slot="header">
            <span>登录趋势</span>
          </div>
          <div
            ref="loginTrendChart"
            v-loading="chartLoading.trend"
            element-loading-text="正在加载趋势数据..."
            element-loading-spinner="el-icon-loading"
            style="height: 350px"
          ></div>
        </el-card>
      </el-col>

      <!-- 实时操作流 -->
      <el-col :span="8">
        <el-card shadow="never">
          <div slot="header">
            <span>实时操作</span>
          </div>
          <div
            v-loading="chartLoading.operations"
            element-loading-text="正在加载操作记录..."
            element-loading-spinner="el-icon-loading"
            class="operation-list"
          >
            <el-timeline v-if="recentOperations.length > 0">
              <el-timeline-item
                v-for="(item, index) in recentOperations"
                :key="index"
                :timestamp="item.operTime"
                placement="top"
                :color="item.status === '成功' ? '#67C23A' : '#F56C6C'"
              >
                <div class="operation-item">
                  <div class="operation-user">{{ item.operName }}</div>
                  <div class="operation-detail">
                    {{ item.title }} - {{ item.businessType }}
                  </div>
                  <div class="operation-time-cost">耗时: {{ item.costTime }}ms</div>
                </div>
              </el-timeline-item>
            </el-timeline>
            <el-empty v-else description="暂无操作记录" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 地理分布图 -->
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card shadow="never">
          <div slot="header">
            <span>登录地理分布</span>
          </div>
          <div
            ref="geoChart"
            v-loading="chartLoading.geo"
            element-loading-text="正在加载地理数据..."
            element-loading-spinner="el-icon-loading"
            style="height: 450px"
          ></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getOverview, getLoginTrend, getGeoDistribution, getRecentOperations } from '@/api/analytics/dashboard'
import * as echarts from 'echarts'
import chinaMap from '@/assets/map/china.json' // 需要准备中国地图数据

export default {
  name: 'AnalyticsDashboard',
  data() {
    return {
      timeRange: 'today',
      loading: false,
      chartLoading: {
        trend: false,
        geo: false,
        operations: false
      },
      chartError: {
        trend: false,
        geo: false,
        operations: false
      },
      overview: {
        loginStats: {
          totalLogins: 0,
          successRate: 0,
          activeUsers: 0,
          failedLogins: 0,
          compareLastPeriod: {}
        },
        operationStats: {
          totalOperations: 0,
          successRate: 0,
          avgResponseTime: 0,
          abnormalCount: 0,
          compareLastPeriod: {}
        }
      },
      loginTrendData: {
        xAxis: [],
        series: []
      },
      geoData: {
        provinceData: []
      },
      recentOperations: [],
      // ECharts 实例
      loginTrendChart: null,
      geoChart: null
    }
  },
  mounted() {
    this.initCharts()
    this.loadData()
    // 定时刷新实时操作
    this.timer = setInterval(() => {
      this.loadRecentOperations()
    }, 10000) // 每10秒刷新一次
  },
  beforeDestroy() {
    if (this.timer) {
      clearInterval(this.timer)
    }
    if (this.resizeTimer) {
      clearTimeout(this.resizeTimer)
    }
    if (this.loginTrendChart) {
      this.loginTrendChart.dispose()
    }
    if (this.geoChart) {
      this.geoChart.dispose()
    }
    window.removeEventListener('resize', this.handleResize)
  },
  methods: {
    // 初始化图表
    initCharts() {
      this.loginTrendChart = echarts.init(this.$refs.loginTrendChart)
      this.geoChart = echarts.init(this.$refs.geoChart)
      
      // 注册中国地图
      echarts.registerMap('china', chinaMap)
      
      // 监听窗口变化
      window.addEventListener('resize', this.handleResize)
    },
    
    // 加载所有数据
    async loadData() {
      this.loading = true
      try {
        await Promise.all([
          this.loadOverview(),
          this.loadLoginTrend(),
          this.loadGeoDistribution(),
          this.loadRecentOperations()
        ])
      } catch (error) {
        console.error('加载数据失败:', error)
        this.$message.error('数据加载失败，请检查后端服务是否启动')
      } finally {
        this.loading = false
      }
    },

    // 加载概览统计
    async loadOverview() {
      try {
        const res = await getOverview({ timeRange: this.timeRange })
        if (res.code === 200) {
          const loginStats = res.data?.loginStats || {}
          const operationStats = res.data?.operationStats || {}

          // 合并：保留默认结构，避免 compareLastPeriod 丢失导致模板报错
          this.overview.loginStats = {
            ...this.overview.loginStats,
            ...loginStats,
            compareLastPeriod: {
              ...(this.overview.loginStats.compareLastPeriod || {}),
              ...(loginStats.compareLastPeriod || {})
            }
          }

          this.overview.operationStats = {
            ...this.overview.operationStats,
            ...operationStats,
            compareLastPeriod: {
              ...(this.overview.operationStats.compareLastPeriod || {}),
              ...(operationStats.compareLastPeriod || {})
            }
          }

          console.log('[Debug] this.overview updated:', this.overview)
        }
      } catch (error) {
        console.warn('获取概览数据失败', error)
      }
    },

    // 加载登录趋势
    async loadLoginTrend() {
      this.chartLoading.trend = true
      try {
        const res = await getLoginTrend({ timeRange: this.timeRange, granularity: 'day' })
        if (res.code === 200) {
          this.loginTrendData = res.data
          this.renderLoginTrendChart()
        }
      } catch (error) {
        console.warn('获取登录趋势数据失败')
      } finally {
        this.chartLoading.trend = false
      }
    },

    // 加载地理分布
    async loadGeoDistribution() {
      this.chartLoading.geo = true
      try {
        const res = await getGeoDistribution({ timeRange: this.timeRange })
        if (res.code === 200) {
          const provinceData = Array.isArray(res.data?.provinceData) ? res.data.provinceData : []

          const normalizeRegionName = (name) => {
            const s = (name ?? '').trim()
            // 常见后缀清理
            return s
              .replace(/特别行政区$/, '')
              .replace(/壮族自治区$|回族自治区$|维吾尔自治区$/, '')
              .replace(/自治区$/, '')
              .replace(/省$/, '')
              .replace(/市$/, '')
          }

          const normalized = provinceData.map(item => {
            const raw = item?.value
            const n = typeof raw === 'string'
              ? Number(raw.replace(/,/g, '').replace(/[^\d.-]/g, ''))
              : Number(raw)

            return {
              name: normalizeRegionName(item?.name),
              value: Number.isFinite(n) ? n : 0
            }
          })

          this.geoData = { ...res.data, provinceData: normalized }
          this.renderGeoChart()

          console.log('[Debug] geo provinceData(normalized):', normalized)
        }
      } catch (error) {
        console.warn('获取地理分布数据失败')
      } finally {
        this.chartLoading.geo = false
      }
    },

    // 加载实时操作
    async loadRecentOperations() {
      this.chartLoading.operations = true
      try {
        const res = await getRecentOperations({ limit: 10 })
        if (res.code === 200) {
          this.recentOperations = res.data.operations || []
        }
      } catch (error) {
        console.warn('获取实时操作数据失败')
      } finally {
        this.chartLoading.operations = false
      }
    },
    
    // 渲染登录趋势图
    renderLoginTrendChart() {
      const option = {
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['成功登录', '失败登录']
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
          data: this.loginTrendData.xAxis
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '成功登录',
            type: 'line',
            smooth: true,
            data: this.loginTrendData.series[0]?.data || [],
            itemStyle: {
              color: '#67C23A'
            },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
                { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
              ])
            }
          },
          {
            name: '失败登录',
            type: 'line',
            smooth: true,
            data: this.loginTrendData.series[1]?.data || [],
            itemStyle: {
              color: '#F56C6C'
            },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(245, 108, 108, 0.3)' },
                { offset: 1, color: 'rgba(245, 108, 108, 0.05)' }
              ])
            }
          }
        ]
      }
      this.loginTrendChart.setOption(option)
    },
    
    // 渲染地理分布图
    renderGeoChart() {
      const values = (this.geoData?.provinceData || [])
        .map(i => Number(i?.value))
        .filter(v => Number.isFinite(v))
      const maxValue = values.length ? Math.max(...values) : 100
      const option = {
        tooltip: {
          trigger: 'item',
          // 没数据时显示 0，避免 NaN
          formatter: (params) => {
            const v = Array.isArray(params.value) ? params.value[2] : params.value
            const num = Number(v)
            return `${params.name}: ${Number.isFinite(num) ? num : 0} 次`
          }
        },
        visualMap: {
          min: 0,
          max: Math.max(...this.geoData.provinceData.map(item => item.value)) || 100,
          text: ['高', '低'],
          realtime: false,
          calculable: true,
          inRange: {
            color: ['#e0f3f8', '#91bfdb', '#4575b4', '#313695']
          }
        },
        series: [
          {
            name: '登录次数',
            type: 'map',
            map: 'china',
            roam: true,
            itemStyle: {
              normal: {
                label: { show: true },
                borderColor: '#fff'
              },
              emphasis: {
                label: { show: true },
                areaColor: '#f4e925'
              }
            },
            data: this.geoData.provinceData
          }
        ]
      }
      this.geoChart.setOption(option)
    },
    
    // 时间范围变化
    handleTimeRangeChange() {
      this.loadData()
    },
    
    // 刷新数据
    refreshData() {
      this.loadData()
      this.$message.success('数据已刷新')
    },
    
    // 窗口大小变化（添加防抖处理）
    handleResize() {
      if (this.resizeTimer) {
        clearTimeout(this.resizeTimer)
      }
      this.resizeTimer = setTimeout(() => {
        this.loginTrendChart?.resize()
        this.geoChart?.resize()
      }, 100)
    },
    
    // 获取对比样式类
    getCompareClass(value) {
      if (!value || value === '-') return ''
      return value.startsWith('+') ? 'compare-up' : 'compare-down'
    },
    
    // 获取对比图标
    getCompareIcon(value) {
      if (!value || value === '-') return ''
      return value.startsWith('+') ? 'el-icon-top' : 'el-icon-bottom'
    }
  }
}
</script>

<style lang="scss" scoped>
.analytics-dashboard {
  padding: 20px;
  
  .filter-card {
    margin-bottom: 20px;
  }
  
  .stat-cards {
    margin-bottom: 20px;
  }
  
  .stat-card {
    position: relative;
    overflow: hidden;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      transform: translateY(-5px);
    }
    
    .stat-icon {
      position: absolute;
      right: 20px;
      top: 50%;
      transform: translateY(-50%);
      width: 80px;
      height: 80px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      
      i {
        font-size: 36px;
        color: #fff;
      }
    }
    
    .stat-content {
      padding: 10px 0;
      
      .stat-title {
        font-size: 14px;
        color: #909399;
        margin-bottom: 10px;
      }
      
      .stat-value {
        font-size: 28px;
        font-weight: bold;
        color: #303133;
        margin-bottom: 5px;
      }
      
      .stat-compare {
        font-size: 12px;
        
        &.compare-up {
          color: #67C23A;
        }
        
        &.compare-down {
          color: #F56C6C;
        }
        
        i {
          margin-right: 2px;
        }
      }
    }
  }
  
  .chart-row {
    margin-bottom: 20px;
  }
  
  .operation-list {
    max-height: 320px;
    overflow-y: auto;
    
    .operation-item {
      .operation-user {
        font-weight: bold;
        color: #303133;
        margin-bottom: 5px;
      }
      
      .operation-detail {
        font-size: 13px;
        color: #606266;
        margin-bottom: 3px;
      }
      
      .operation-time-cost {
        font-size: 12px;
        color: #909399;
      }
    }
  }
}
</style>

<template>
  <div class="login-device-container">
    <!-- 时间范围选择 -->
    <el-card class="filter-card" shadow="never">
      <el-radio-group v-model="timeRange" size="small" @change="loadData">
        <el-radio-button label="week">本周</el-radio-button>
        <el-radio-button label="month">本月</el-radio-button>
        <el-radio-button label="all">全部</el-radio-button>
      </el-radio-group>
    </el-card>

    <!-- 浏览器和操作系统分布 -->
    <el-row :gutter="20">
      <!-- 浏览器分布 -->
      <el-col :span="12">
        <el-card shadow="never">
          <div slot="header">
            <i class="el-icon-monitor"></i>
            <span> 浏览器分布</span>
          </div>
          <div ref="browserChart" style="height: 350px"></div>
          
          <!-- 浏览器详细列表 -->
          <el-table
            :data="deviceStats.browsers"
            style="width: 100%; margin-top: 20px"
            size="small"
          >
            <el-table-column prop="name" label="浏览器" width="150">
              <template slot-scope="scope">
                <i :class="getBrowserIcon(scope.row.name)"></i>
                {{ scope.row.name }}
              </template>
            </el-table-column>
            <el-table-column prop="value" label="使用次数" width="120">
              <template slot-scope="scope">
                <el-tag size="small">{{ scope.row.value }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="percentage" label="占比">
              <template slot-scope="scope">
                <el-progress
                  :percentage="scope.row.percentage"
                  :color="getProgressColor(scope.row.percentage)"
                />
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 操作系统分布 -->
      <el-col :span="12">
        <el-card shadow="never">
          <div slot="header">
            <i class="el-icon-cpu"></i>
            <span> 操作系统分布</span>
          </div>
          <div ref="osChart" style="height: 350px"></div>
          
          <!-- 操作系统详细列表 -->
          <el-table
            :data="deviceStats.os"
            style="width: 100%; margin-top: 20px"
            size="small"
          >
            <el-table-column prop="name" label="操作系统" width="150">
              <template slot-scope="scope">
                <i :class="getOsIcon(scope.row.name)"></i>
                {{ scope.row.name }}
              </template>
            </el-table-column>
            <el-table-column prop="value" label="使用次数" width="120">
              <template slot-scope="scope">
                <el-tag size="small" type="success">{{ scope.row.value }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="percentage" label="占比">
              <template slot-scope="scope">
                <el-progress
                  :percentage="scope.row.percentage"
                  :color="getProgressColor(scope.row.percentage)"
                />
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 交叉分析热力图 -->
    <el-card shadow="never" style="margin-top: 20px">
      <div slot="header">
        <i class="el-icon-s-grid"></i>
        <span> 浏览器 × 操作系统交叉分析</span>
        <span class="header-tip">（显示不同浏览器在各操作系统上的使用情况）</span>
      </div>
      <div ref="crossChart" style="height: 400px"></div>
    </el-card>

    <!-- 设备使用趋势 -->
    <el-card shadow="never" style="margin-top: 20px">
      <div slot="header">
        <i class="el-icon-trend-charts"></i>
        <span> 设备使用趋势</span>
      </div>
      <div class="trend-tips">
        <el-alert
          title="分析建议"
          type="info"
          :closable="false"
        >
          <ul>
            <li v-if="deviceStats.browsers && deviceStats.browsers[0]">
              最常用浏览器：<strong>{{ deviceStats.browsers[0].name }}</strong>（{{ deviceStats.browsers[0].percentage }}%）
            </li>
            <li v-if="deviceStats.os && deviceStats.os[0]">
              最常用操作系统：<strong>{{ deviceStats.os[0].name }}</strong>（{{ deviceStats.os[0].percentage }}%）
            </li>
            <li>建议重点针对主流设备进行兼容性测试</li>
          </ul>
        </el-alert>
      </div>
    </el-card>
  </div>
</template>

<script>
import { getDeviceStats } from '@/api/analytics/login'
import * as echarts from 'echarts'

export default {
  name: 'LoginDevice',
  data() {
    return {
      loading: false,
      timeRange: 'month',
      deviceStats: {
        browsers: [],
        os: [],
        crossAnalysis: []
      },
      browserChart: null,
      osChart: null,
      crossChart: null
    }
  },
  mounted() {
    this.initCharts()
    this.loadData()
  },
  beforeDestroy() {
    if (this.browserChart) this.browserChart.dispose()
    if (this.osChart) this.osChart.dispose()
    if (this.crossChart) this.crossChart.dispose()
    window.removeEventListener('resize', this.handleResize)
  },
  methods: {
    // 初始化图表
    initCharts() {
      this.browserChart = echarts.init(this.$refs.browserChart)
      this.osChart = echarts.init(this.$refs.osChart)
      this.crossChart = echarts.init(this.$refs.crossChart)
      window.addEventListener('resize', this.handleResize)
    },
    
    // 加载数据
    async loadData() {
      this.loading = true
      try {
        const res = await getDeviceStats({ timeRange: this.timeRange })
        if (res.code === 200) {
          this.deviceStats = res.data
          this.renderCharts()
        }
      } finally {
        this.loading = false
      }
    },
    
    // 渲染所有图表
    renderCharts() {
      this.renderBrowserChart()
      this.renderOsChart()
      this.renderCrossChart()
    },
    
    // 渲染浏览器饼图
    renderBrowserChart() {
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          top: 'center'
        },
        series: [
          {
            name: '浏览器',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: false,
              position: 'center'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: '20',
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: false
            },
            data: this.deviceStats.browsers.map(item => ({
              name: item.name,
              value: item.value
            }))
          }
        ]
      }
      this.browserChart.setOption(option)
    },
    
    // 渲染操作系统饼图
    renderOsChart() {
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          top: 'center'
        },
        series: [
          {
            name: '操作系统',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: false,
              position: 'center'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: '20',
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: false
            },
            data: this.deviceStats.os.map(item => ({
              name: item.name,
              value: item.value
            }))
          }
        ]
      }
      this.osChart.setOption(option)
    },
    
    // 渲染交叉分析热力图
    renderCrossChart() {
      // 提取唯一的浏览器和操作系统列表
      const browsers = [...new Set(this.deviceStats.crossAnalysis.map(item => item.browser))]
      const osList = [...new Set(this.deviceStats.crossAnalysis.map(item => item.os))]
      
      // 转换数据格式 [osIndex, browserIndex, count]
      const data = this.deviceStats.crossAnalysis.map(item => [
        osList.indexOf(item.os),
        browsers.indexOf(item.browser),
        item.count
      ])
      
      const maxValue = Math.max(...data.map(item => item[2]))
      
      const option = {
        tooltip: {
          position: 'top',
          formatter: params => {
            return `${osList[params.data[0]]} + ${browsers[params.data[1]]}<br/>使用次数: ${params.data[2]}`
          }
        },
        grid: {
          height: '50%',
          top: '10%'
        },
        xAxis: {
          type: 'category',
          data: browsers,
          splitArea: {
            show: true
          },
          axisLabel: {
            rotate: 45
          }
        },
        yAxis: {
          type: 'category',
          data: osList,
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
            color: ['#ebedf0', '#9be9a8', '#40c463', '#30a14e', '#216e39']
          }
        },
        series: [
          {
            name: '使用次数',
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
      this.crossChart.setOption(option)
    },
    
    // 获取浏览器图标
    getBrowserIcon(name) {
      const icons = {
        'Chrome': 'el-icon-chrome',
        'Firefox': 'el-icon-firefox',
        'Safari': 'el-icon-safari',
        'Edge': 'el-icon-edge'
      }
      return icons[name] || 'el-icon-monitor'
    },
    
    // 获取操作系统图标
    getOsIcon(name) {
      const icons = {
        'Windows': 'el-icon-windows',
        'macOS': 'el-icon-apple',
        'Linux': 'el-icon-linux'
      }
      return icons[name] || 'el-icon-cpu'
    },
    
    // 获取进度条颜色
    getProgressColor(percentage) {
      if (percentage > 50) return '#67C23A'
      if (percentage > 20) return '#E6A23C'
      return '#909399'
    },
    
    // 窗口大小变化
    handleResize() {
      this.browserChart?.resize()
      this.osChart?.resize()
      this.crossChart?.resize()
    }
  }
}
</script>

<style lang="scss" scoped>
.login-device-container {
  padding: 20px;
  
  .filter-card {
    margin-bottom: 20px;
  }
  
  .header-tip {
    font-size: 12px;
    color: #909399;
    margin-left: 10px;
  }
  
  .trend-tips {
    ul {
      margin: 0;
      padding-left: 20px;
      
      li {
        margin: 10px 0;
        line-height: 1.8;
        
        strong {
          color: #409EFF;
        }
      }
    }
  }
}
</style>

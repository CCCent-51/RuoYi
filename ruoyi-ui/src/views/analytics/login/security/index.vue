<template>
  <div class="login-security-container">
    <!-- 时间范围选择 -->
    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" size="small">
        <el-form-item label="预警类型">
          <el-select v-model="alertType" placeholder="全部" @change="loadData">
            <el-option label="全部" value="all"></el-option>
            <el-option label="暴力破解" value="bruteForce"></el-option>
            <el-option label="异常时段" value="abnormalTime"></el-option>
            <el-option label="异地登录" value="abnormalLocation"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="时间范围">
          <el-radio-group v-model="timeRange" @change="loadData">
            <el-radio-button label="today">今日</el-radio-button>
            <el-radio-button label="week">本周</el-radio-button>
            <el-radio-button label="month">本月</el-radio-button>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 安全统计概览 -->
    <el-row :gutter="20" class="summary-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card danger">
          <div class="stat-content">
            <div class="stat-icon">
              <i class="el-icon-warning"></i>
            </div>
            <div class="stat-info">
              <div class="stat-label">总预警数</div>
              <div class="stat-value">{{ alertSummary.total || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card high">
          <div class="stat-content">
            <div class="stat-icon">
              <i class="el-icon-close"></i>
            </div>
            <div class="stat-info">
              <div class="stat-label">高危预警</div>
              <div class="stat-value">{{ alertSummary.high || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card medium">
          <div class="stat-content">
            <div class="stat-icon">
              <i class="el-icon-warning-outline"></i>
            </div>
            <div class="stat-info">
              <div class="stat-label">中危预警</div>
              <div class="stat-value">{{ alertSummary.medium || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card low">
          <div class="stat-content">
            <div class="stat-icon">
              <i class="el-icon-info"></i>
            </div>
            <div class="stat-info">
              <div class="stat-label">低危预警</div>
              <div class="stat-value">{{ alertSummary.low || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 安全预警列表 -->
    <el-card shadow="never">
      <div slot="header">
        <i class="el-icon-warning"></i>
        <span> 安全预警列表</span>
      </div>
      
      <el-alert
        v-if="alerts.length === 0"
        title="当前时间范围内未发现安全风险"
        type="success"
        :closable="false"
        show-icon
      />
      
      <div v-else class="alert-list">
        <div
          v-for="(alert, index) in alerts"
          :key="index"
          class="alert-item"
          :class="'alert-' + alert.level"
        >
          <div class="alert-header">
            <div class="alert-title">
              <el-tag
                :type="getRiskType(alert.level)"
                size="medium"
                effect="dark"
              >
                {{ getRiskText(alert.level) }}
              </el-tag>
              <span class="alert-type-text">{{ getAlertTypeText(alert.type) }}</span>
            </div>
            <div class="alert-time">{{ alert.lastAttempt || alert.loginTime }}</div>
          </div>
          
          <div class="alert-body">
            <!-- 暴力破解预警 -->
            <div v-if="alert.type === 'bruteForce'" class="alert-details">
              <el-descriptions :column="2" size="small" border>
                <el-descriptions-item label="IP地址">
                  <el-tag type="danger" size="small">{{ alert.ipaddr }}</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="目标用户">{{ alert.userName }}</el-descriptions-item>
                <el-descriptions-item label="失败次数">
                  <el-tag type="danger">{{ alert.failedCount }} 次</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="时间窗口">{{ alert.timeWindow }}</el-descriptions-item>
                <el-descriptions-item label="首次尝试">{{ alert.firstAttempt }}</el-descriptions-item>
                <el-descriptions-item label="登录地点">{{ alert.location }}</el-descriptions-item>
              </el-descriptions>
            </div>
            
            <!-- 异常时段预警 -->
            <div v-if="alert.type === 'abnormalTime'" class="alert-details">
              <el-descriptions :column="2" size="small" border>
                <el-descriptions-item label="用户名">{{ alert.userName }}</el-descriptions-item>
                <el-descriptions-item label="登录时间">
                  <el-tag type="warning">{{ alert.loginTime }}</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="登录地点">{{ alert.location }}</el-descriptions-item>
                <el-descriptions-item label="异常原因">{{ alert.reason }}</el-descriptions-item>
              </el-descriptions>
            </div>
            
            <!-- 异地登录预警 -->
            <div v-if="alert.type === 'abnormalLocation'" class="alert-details">
              <el-descriptions :column="2" size="small" border>
                <el-descriptions-item label="用户名">{{ alert.userName }}</el-descriptions-item>
                <el-descriptions-item label="上次地点">{{ alert.lastLocation }}</el-descriptions-item>
                <el-descriptions-item label="当前地点">
                  <el-tag type="warning">{{ alert.currentLocation }}</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="时间差">{{ alert.timeDiff }}</el-descriptions-item>
              </el-descriptions>
            </div>
          </div>
          
          <div class="alert-actions">
            <el-button size="small" type="primary" plain @click="handleViewDetail(alert)">
              查看详情
            </el-button>
            <el-button size="small" type="warning" plain @click="handleLockUser(alert)">
              锁定用户
            </el-button>
            <el-button size="small" type="danger" plain @click="handleBlockIp(alert)">
              封禁IP
            </el-button>
            <el-button size="small" @click="handleIgnore(alert)">
              忽略
            </el-button>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 失败登录分析 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <!-- 失败原因分析 -->
      <el-col :span="12">
        <el-card shadow="never">
          <div slot="header">
            <i class="el-icon-pie-chart"></i>
            <span> 失败原因分析</span>
          </div>
          <div ref="reasonChart" style="height: 300px"></div>
        </el-card>
      </el-col>
      
      <!-- 失败IP Top 10 -->
      <el-col :span="12">
        <el-card shadow="never">
          <div slot="header">
            <i class="el-icon-s-data"></i>
            <span> 失败 IP Top 10</span>
          </div>
          <el-table
            :data="failureAnalysis.failedIpTop10"
            style="width: 100%"
            size="small"
            max-height="300"
          >
            <el-table-column type="index" label="排名" width="60" />
            <el-table-column prop="ipaddr" label="IP地址" width="150">
              <template slot-scope="scope">
                <el-tag type="danger" size="small">{{ scope.row.ipaddr }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="count" label="失败次数" width="100">
              <template slot-scope="scope">
                <el-tag type="warning">{{ scope.row.count }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="location" label="地点" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 失败用户 Top 10 -->
    <el-card shadow="never" style="margin-top: 20px">
      <div slot="header">
        <i class="el-icon-user"></i>
        <span> 失败用户 Top 10</span>
      </div>
      <el-table
        :data="failureAnalysis.failedUserTop10"
        style="width: 100%"
        size="small"
      >
        <el-table-column type="index" label="排名" width="80" align="center" />
        <el-table-column prop="userName" label="用户名" width="200" />
        <el-table-column prop="count" label="失败次数" width="150">
          <template slot-scope="scope">
            <el-tag type="danger">{{ scope.row.count }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="失败占比" width="200">
          <template slot-scope="scope">
            <el-progress
              :percentage="(scope.row.count / failureAnalysis.summary.totalFailed * 100).toFixed(1)"
              :color="'#F56C6C'"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="handleViewUserDetail(scope.row)">
              查看详情
            </el-button>
            <el-button type="text" size="small" style="color: #F56C6C" @click="handleLockUser(scope.row)">
              锁定用户
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { getSecurityAlerts, getFailureAnalysis } from '@/api/analytics/login'
import * as echarts from 'echarts'

export default {
  name: 'LoginSecurity',
  data() {
    return {
      loading: false,
      timeRange: 'week',
      alertType: 'all',
      alerts: [],
      alertSummary: {},
      failureAnalysis: {
        failureReasons: [],
        failedIpTop10: [],
        failedUserTop10: [],
        summary: {}
      },
      reasonChart: null
    }
  },
  mounted() {
    this.initCharts()
    this.loadData()
  },
  beforeDestroy() {
    if (this.reasonChart) {
      this.reasonChart.dispose()
    }
    window.removeEventListener('resize', this.handleResize)
  },
  methods: {
    // 初始化图表
    initCharts() {
      this.reasonChart = echarts.init(this.$refs.reasonChart)
      window.addEventListener('resize', this.handleResize)
    },
    
    // 加载数据
    async loadData() {
      this.loading = true
      try {
        await Promise.all([
          this.loadSecurityAlerts(),
          this.loadFailureAnalysis()
        ])
      } finally {
        this.loading = false
      }
    },
    
    // 加载安全预警
    async loadSecurityAlerts() {
      const params = {
        timeRange: this.timeRange,
        alertType: this.alertType
      }
      const res = await getSecurityAlerts(params)
      if (res.code === 200) {
        this.alerts = res.data.alerts || []
        this.alertSummary = res.data.summary || {}
      }
    },
    
    // 加载失败分析
    async loadFailureAnalysis() {
      const res = await getFailureAnalysis({ timeRange: this.timeRange })
      if (res.code === 200) {
        this.failureAnalysis = res.data
        this.renderReasonChart()
      }
    },
    
    // 渲染失败原因饼图
    renderReasonChart() {
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'right'
        },
        series: [
          {
            name: '失败原因',
            type: 'pie',
            radius: '70%',
            data: this.failureAnalysis.failureReasons.map(item => ({
              name: item.reason,
              value: item.count
            })),
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      }
      this.reasonChart.setOption(option)
    },
    
    // 获取预警类型文本
    getAlertTypeText(type) {
      const map = {
        'bruteForce': '暴力破解检测',
        'abnormalTime': '异常时段登录',
        'abnormalLocation': '异地登录检测'
      }
      return map[type] || '未知'
    },
    
    // 获取风险类型
    getRiskType(level) {
      const map = {
        'high': 'danger',
        'medium': 'warning',
        'low': 'info'
      }
      return map[level] || 'info'
    },
    
    // 获取风险文本
    getRiskText(level) {
      const map = {
        'high': '高危',
        'medium': '中危',
        'low': '低危'
      }
      return map[level] || '未知'
    },
    
    // 查看详情
    handleViewDetail(alert) {
      this.$message.info('查看预警详情')
      // 实现详情弹窗
    },
    
    // 锁定用户
    handleLockUser(alert) {
      this.$confirm('确认要锁定用户 ' + alert.userName + ' 吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$message.success('用户已锁定')
        // 调用锁定接口
      }).catch(() => {})
    },
    
    // 封禁IP
    handleBlockIp(alert) {
      this.$confirm('确认要封禁 IP ' + alert.ipaddr + ' 吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$message.success('IP已封禁')
        // 调用封禁接口
      }).catch(() => {})
    },
    
    // 忽略预警
    handleIgnore(alert) {
      this.$message.info('已忽略该预警')
      // 从列表中移除
      const index = this.alerts.indexOf(alert)
      if (index > -1) {
        this.alerts.splice(index, 1)
      }
    },
    
    // 查看用户详情
    handleViewUserDetail(row) {
      this.$message.info('查看用户 ' + row.userName + ' 的详细信息')
    },
    
    // 窗口大小变化
    handleResize() {
      this.reasonChart?.resize()
    }
  }
}
</script>

<style lang="scss" scoped>
.login-security-container {
  padding: 20px;
  
  .filter-card {
    margin-bottom: 20px;
  }
  
  .summary-row {
    margin-bottom: 20px;
    
    .stat-card {
      &.danger {
        border-left: 4px solid #F56C6C;
      }
      
      &.high {
        border-left: 4px solid #FF4D4F;
      }
      
      &.medium {
        border-left: 4px solid #E6A23C;
      }
      
      &.low {
        border-left: 4px solid #909399;
      }
      
      .stat-content {
        display: flex;
        align-items: center;
        padding: 10px 0;
        
        .stat-icon {
          width: 60px;
          height: 60px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 32px;
          margin-right: 15px;
          
          i {
            color: #F56C6C;
          }
        }
        
        .stat-info {
          flex: 1;
          
          .stat-label {
            font-size: 14px;
            color: #909399;
            margin-bottom: 8px;
          }
          
          .stat-value {
            font-size: 28px;
            font-weight: bold;
            color: #303133;
          }
        }
      }
    }
  }
  
  .alert-list {
    .alert-item {
      border: 1px solid #DCDFE6;
      border-radius: 4px;
      margin-bottom: 15px;
      padding: 20px;
      transition: all 0.3s;
      
      &:hover {
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
      }
      
      &.alert-high {
        border-left: 4px solid #F56C6C;
        background-color: #FEF0F0;
      }
      
      &.alert-medium {
        border-left: 4px solid #E6A23C;
        background-color: #FDF6EC;
      }
      
      &.alert-low {
        border-left: 4px solid #909399;
        background-color: #F4F4F5;
      }
      
      .alert-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 15px;
        
        .alert-title {
          display: flex;
          align-items: center;
          
          .alert-type-text {
            font-size: 16px;
            font-weight: bold;
            margin-left: 10px;
          }
        }
        
        .alert-time {
          color: #909399;
          font-size: 14px;
        }
      }
      
      .alert-body {
        margin-bottom: 15px;
      }
      
      .alert-actions {
        text-align: right;
      }
    }
  }
}
</style>

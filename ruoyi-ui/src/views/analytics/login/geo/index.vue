<template>
  <div class="login-geo-container">
    <!-- 时间范围选择 -->
    <el-card class="filter-card" shadow="never">
      <el-radio-group v-model="timeRange" size="small" @change="loadData">
        <el-radio-button label="today">今日</el-radio-button>
        <el-radio-button label="week">本周</el-radio-button>
        <el-radio-button label="month">本月</el-radio-button>
      </el-radio-group>
      <el-button
        icon="el-icon-refresh"
        size="small"
        style="margin-left: 10px"
        @click="loadData"
      >刷新</el-button>
    </el-card>

    <!-- 统计概览 -->
    <el-row :gutter="20" class="summary-row">
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-item">
            <i class="el-icon-location" style="color: #409EFF;"></i>
            <div class="stat-label">覆盖地区</div>
            <div class="stat-value">{{ summary.totalLocations || 0 }} 个</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-item">
            <i class="el-icon-trophy" style="color: #67C23A;"></i>
            <div class="stat-label">登录最多</div>
            <div class="stat-value">{{ summary.topLocation || '-' }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-item">
            <i class="el-icon-s-data" style="color: #E6A23C;"></i>
            <div class="stat-label">登录次数</div>
            <div class="stat-value">{{ summary.topLocationCount || 0 }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 地图和排行 -->
    <el-row :gutter="20">
      <!-- 中国地图 -->
      <el-col :span="16">
        <el-card shadow="never">
          <div slot="header">
            <span>登录地理分布图</span>
          </div>
          <div ref="mapChart" style="height: 500px"></div>
        </el-card>
      </el-col>

      <!-- 城市排行 -->
      <el-col :span="8">
        <el-card shadow="never">
          <div slot="header">
            <span>城市 Top 10</span>
          </div>
          <div class="city-ranking">
            <div
              v-for="(city, index) in cityTop10"
              :key="index"
              class="city-item"
            >
              <div class="city-rank" :class="'rank-' + (index + 1)">
                {{ index + 1 }}
              </div>
              <div class="city-info">
                <div class="city-name">{{ city.city }}</div>
                <el-progress
                  :percentage="city.percentage"
                  :color="getProgressColor(index)"
                  :show-text="false"
                />
                <div class="city-count">{{ city.count }} 次</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 异地登录检测 -->
    <el-card shadow="never" style="margin-top: 20px">
      <div slot="header">
        <span>异地登录检测</span>
        <el-tag
          v-if="abnormalLogins.length > 0"
          type="danger"
          size="small"
          style="margin-left: 10px"
        >
          发现 {{ abnormalLogins.length }} 条异常
        </el-tag>
      </div>
      
      <el-alert
        v-if="abnormalLogins.length === 0"
        title="未发现异地登录异常"
        type="success"
        :closable="false"
        show-icon
      />
      
      <el-table
        v-else
        :data="abnormalLogins"
        style="width: 100%"
      >
        <el-table-column prop="userName" label="用户名" width="120" />
        <el-table-column label="第一次登录" width="250">
          <template slot-scope="scope">
            <div>{{ scope.row.location1 }}</div>
            <div class="time-text">{{ scope.row.time1 }}</div>
          </template>
        </el-table-column>
        <el-table-column label="第二次登录" width="250">
          <template slot-scope="scope">
            <div>{{ scope.row.location2 }}</div>
            <div class="time-text">{{ scope.row.time2 }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="timeDiff" label="时间差" width="120" />
        <el-table-column label="风险等级" width="120">
          <template slot-scope="scope">
            <el-tag
              :type="getRiskType(scope.row.riskLevel)"
              size="small"
            >
              {{ getRiskText(scope.row.riskLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="150">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="handleViewDetail(scope.row)">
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
import { getGeoDistributionDetail, getAbnormalLocation } from '@/api/analytics/login'
import * as echarts from 'echarts'
import chinaJson from '@/assets/map/china.json'

export default {
  name: 'LoginGeo',
  data() {
    return {
      loading: false,
      timeRange: 'week',
      mapData: {},
      cityTop10: [],
      abnormalLogins: [],
      summary: {},
      mapChart: null
    }
  },
  mounted() {
    this.initChart()
    this.loadData()
  },
  beforeDestroy() {
    if (this.mapChart) {
      this.mapChart.dispose()
    }
    window.removeEventListener('resize', this.handleResize)
  },
  methods: {
    // 初始化地图
    initChart() {
      // 注册中国地图
      echarts.registerMap('china', chinaJson)

      this.mapChart = echarts.init(this.$refs.mapChart)
      window.addEventListener('resize', this.handleResize)
    },
    
    // 加载数据
    async loadData() {
      this.loading = true
      try {
        await Promise.all([
          this.loadGeoData(),
          this.loadAbnormalData()
        ])
      } finally {
        this.loading = false
      }
    },
    
    // 加载地理分布数据
    async loadGeoData() {
      const res = await getGeoDistributionDetail({ timeRange: this.timeRange })
      if (res.code === 200) {
        const mapData = res.data.mapData || {}

        const normalizeRegionName = (name) => {
          const s = (name ?? '').trim()
          return s
            .replace(/特别行政区$/, '')
            .replace(/壮族自治区$|回族自治区$|维吾尔自治区$/, '')
            .replace(/自治区$/, '')
            .replace(/省$/, '')
            .replace(/市$/, '')
        }

        const provinceData = Array.isArray(mapData.provinceData) ? mapData.provinceData : []
        const normalizedProvinceData = provinceData.map(item => {
          const raw = item?.value
          const n = typeof raw === 'string'
            ? Number(raw.replace(/,/g, '').replace(/[^\d.-]/g, ''))
            : Number(raw)

          return {
            name: normalizeRegionName(item?.name),
            value: Number.isFinite(n) ? n : 0
          }
        })

        this.mapData = { ...mapData, provinceData: normalizedProvinceData }
        this.cityTop10 = res.data.cityTop10 || []
        this.summary = res.data.summary || {}

        console.log('[Debug] login-geo provinceData(normalized):', normalizedProvinceData)
        this.renderMap()
      }
    },
    
    // 加载异地登录数据
    async loadAbnormalData() {
      const res = await getAbnormalLocation({ timeRange: this.timeRange })
      if (res.code === 200) {
        this.abnormalLogins = res.data.abnormalLogins || []
      }
    },
    
    // 渲染地图
    renderMap() {
      // 若图表尚未初始化，直接返回
      if (!this.mapChart) return
      
      const values = (this.mapData?.provinceData || [])
        .map(i => Number(i?.value))
        .filter(v => Number.isFinite(v))
      const maxValue = values.length ? Math.max(...values) : 100
      const option = {
        tooltip: {
          trigger: 'item',
          // 没有数据时显示 0
          formatter: (params) => {
            const v = Array.isArray(params.value) ? params.value[2] : params.value
            const num = Number(v)
            return `${params.name}<br/>登录次数: ${Number.isFinite(num) ? num : 0}`
          }
        },
        visualMap: {
          min: 0,
          max: Math.max(...(this.mapData.provinceData?.map(item => item.value) || [100])),
          text: ['高', '低'],
          realtime: false,
          calculable: true,
          inRange: {
            color: ['#e0f3f8', '#abd9e9', '#74add1', '#4575b4', '#313695']
          },
          left: 'left',
          top: 'bottom'
        },
        series: [
          {
            name: '登录次数',
            type: 'map',
            map: 'china',
            roam: true,
            scaleLimit: {
              min: 1,
              max: 3
            },
            itemStyle: {
              normal: {
                label: {
                  show: true,
                  fontSize: 10
                },
                borderColor: '#fff',
                borderWidth: 1,
                areaColor: '#f3f3f3'
              },
              emphasis: {
                label: {
                  show: true,
                  fontSize: 12
                },
                areaColor: '#f4e925'
              }
            },
            data: this.mapData.provinceData || []
          }
        ]
      }
      
      // 注册中国地图（需要先导入地图数据）
      // 这里假设已经有地图数据
      this.mapChart.setOption(option)
    },
    
    // 获取进度条颜色
    getProgressColor(index) {
      const colors = ['#f56c6c', '#e6a23c', '#5cb87a']
      return index < 3 ? colors[index] : '#909399'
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
    handleViewDetail(row) {
      this.$message.info('查看用户 ' + row.userName + ' 的详细登录记录')
      // 这里可以跳转到用户详情页或弹窗显示
    },
    
    // 锁定用户
    handleLockUser(row) {
      this.$confirm('确认要锁定用户 ' + row.userName + ' 吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$message.success('用户已锁定')
        // 调用锁定用户接口
      }).catch(() => {})
    },
    
    // 窗口大小变化
    handleResize() {
      this.mapChart?.resize()
    }
  }
}
</script>

<style lang="scss" scoped>
.login-geo-container {
  padding: 20px;
  
  .filter-card {
    margin-bottom: 20px;
  }
  
  .summary-row {
    margin-bottom: 20px;
    
    .stat-item {
      text-align: center;
      padding: 20px 0;
      
      i {
        font-size: 32px;
        margin-bottom: 10px;
      }
      
      .stat-label {
        font-size: 14px;
        color: #909399;
        margin: 10px 0;
      }
      
      .stat-value {
        font-size: 22px;
        font-weight: bold;
        color: #303133;
      }
    }
  }
  
  .city-ranking {
    max-height: 500px;
    overflow-y: auto;
    
    .city-item {
      display: flex;
      align-items: center;
      padding: 15px 10px;
      border-bottom: 1px solid #f0f0f0;
      
      &:hover {
        background-color: #f5f7fa;
      }
      
      .city-rank {
        width: 32px;
        height: 32px;
        line-height: 32px;
        text-align: center;
        font-weight: bold;
        border-radius: 4px;
        margin-right: 15px;
        flex-shrink: 0;
        background-color: #909399;
        color: #fff;
        
        &.rank-1 {
          background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
        }
        
        &.rank-2 {
          background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
        }
        
        &.rank-3 {
          background: linear-gradient(135deg, #30cfd0 0%, #330867 100%);
        }
      }
      
      .city-info {
        flex: 1;
        
        .city-name {
          font-size: 14px;
          color: #303133;
          margin-bottom: 8px;
        }
        
        .city-count {
          font-size: 12px;
          color: #909399;
          margin-top: 5px;
        }
      }
    }
  }
  
  .time-text {
    font-size: 12px;
    color: #909399;
    margin-top: 5px;
  }
}
</style>

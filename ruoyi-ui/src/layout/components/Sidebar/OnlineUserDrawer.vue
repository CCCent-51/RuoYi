<template>
  <div class="online-user-drawer" :class="{ 'open': visible }">
    <div class="drawer-overlay" @click="close"></div>
    <div class="drawer-content">
      <div class="drawer-header">
        <h3>在线用户</h3>
        <el-button type="text" @click="close" class="close-btn">
          <i class="el-icon-close"></i>
        </el-button>
      </div>
      <div class="drawer-body">
        <div v-if="loading" class="loading-state">
          <i class="el-icon-loading"></i>
          <span>加载中...</span>
        </div>
        <div v-else-if="users.length === 0" class="empty-state">
          <div class="empty-content">
            <i class="el-icon-info"></i>
            <span>暂无在线用户</span>
          </div>
        </div>
        <div v-else class="user-cards">
          <div v-for="user in users" :key="user.tokenId" class="user-card">
            <div class="card-header">
              <div class="user-avatar">
                <el-avatar :size="40" :src="user.avatar || defaultAvatar">
                  {{ user.userName ? user.userName.charAt(0).toUpperCase() : 'U' }}
                </el-avatar>
              </div>
              <div class="user-info">
                <h4>{{ user.userName }}</h4>
                <p class="dept-name">{{ user.deptName || '未知部门' }}</p>
              </div>
            </div>
            <div class="card-body">
              <div class="info-item">
                <i class="el-icon-s-home"></i>
                <span>{{ user.ipaddr }}</span>
              </div>
              <div class="info-item">
                <i class="el-icon-map-marker"></i>
                <span>{{ user.loginLocation }}</span>
              </div>
              <div class="info-item">
                <i class="el-icon-time"></i>
                <span>{{ formatDate(user.loginTime) }}</span>
              </div>
              <div class="info-item">
                <i class="el-icon-monitor"></i>
                <span>{{ user.browser }} / {{ user.os }}</span>
              </div>
            </div>
            <div class="card-footer">
              <el-button type="danger" size="small" @click="handleForceLogout(user)" v-hasPermi="['monitor:online:forceLogout']">
                强退
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { list, forceLogout } from "@/api/monitor/online"
import { formatDate } from "@/utils/dateUtil"

export default {
  name: 'OnlineUserDrawer',
  components: {},

  props: {
    visible: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      loading: false,
      users: [],
      defaultAvatar: ''
    }
  },
  watch: {
    visible: {
      handler(newVal) {
        if (newVal) {
          this.getOnlineUsers()
        }
      },
      immediate: true
    }
  },
  methods: {
    formatDate,
    close() {
      this.$emit('update:visible', false)
    },
    getOnlineUsers() {
      this.loading = true
      list({}).then(response => {
        this.users = response.rows
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    handleForceLogout(user) {
      this.$confirm('是否确认强退名称为"' + user.userName + '"的用户？').then(() => {
        return forceLogout(user.tokenId)
      }).then(() => {
        this.$message.success('强退成功')
        this.getOnlineUsers()
      }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.online-user-drawer {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 9999;
  pointer-events: none;
  
  .drawer-overlay {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.5);
    opacity: 0;
    transition: opacity 0.3s ease;
    pointer-events: none;
  }
  
  .drawer-content {
    position: absolute;
    top: 0;
    left: -400px;
    width: 380px;
    height: 100%;
    background: #fff;
    box-shadow: 2px 0 12px rgba(0, 0, 0, 0.1);
    transition: left 0.3s ease;
    display: flex;
    flex-direction: column;
    pointer-events: auto;
  }
  
  &.open {
    pointer-events: auto;
    
    .drawer-overlay {
      opacity: 1;
      pointer-events: auto;
    }
    
    .drawer-content {
      left: 0;
    }
  }
  
  .drawer-header {
    padding: 16px 20px;
    border-bottom: 1px solid #eaeaea;
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    h3 {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
    }
    
    .close-btn {
      padding: 0;
      font-size: 18px;
      color: #909399;
      
      &:hover {
        color: #606266;
      }
    }
  }
  
  .drawer-body {
    flex: 1;
    padding: 20px;
    overflow-y: auto;
  }
  
  .loading-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 200px;
    
    .el-icon {
      font-size: 32px;
      margin-bottom: 12px;
      color: #409EFF;
    }
    
    span {
      color: #909399;
    }
  }
  
  .empty-state {
    padding: 40px 0;
    display: flex;
    justify-content: center;
    align-items: center;
    
    .empty-content {
      display: flex;
      flex-direction: column;
      align-items: center;
      
      i {
        font-size: 32px;
        margin-bottom: 12px;
        color: #909399;
      }
      
      span {
        color: #909399;
      }
    }
  }
  
  .user-cards {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }
  
  .user-card {
    background: #f5f7fa;
    border-radius: 8px;
    padding: 16px;
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    }
    
    .card-header {
      display: flex;
      align-items: center;
      margin-bottom: 12px;
      
      .user-avatar {
        margin-right: 12px;
      }
      
      .user-info {
        flex: 1;
        
        h4 {
          margin: 0 0 4px 0;
          font-size: 14px;
          font-weight: 600;
        }
        
        .dept-name {
          margin: 0;
          font-size: 12px;
          color: #909399;
        }
      }
    }
    
    .card-body {
      margin-bottom: 12px;
      
      .info-item {
        display: flex;
        align-items: center;
        margin-bottom: 8px;
        font-size: 12px;
        
        i {
          margin-right: 8px;
          color: #409EFF;
          font-size: 14px;
        }
        
        span {
          color: #606266;
        }
      }
    }
    
    .card-footer {
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style>
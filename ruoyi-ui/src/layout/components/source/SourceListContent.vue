<template>
  <div class="market-view-wrapper">
    <div class="market-action-bar">
      <div class="action-left">
        <el-select
          v-model="selectedCountries"
          multiple
          collapse-tags
          placeholder="选择国家"
          class="art-select"
          style="width: 200px;"
        >
          <el-option
            v-for="item in countryOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>

        <el-input
          v-model="searchQuery"
          placeholder="搜索资产描述..."
          class="art-input"
          clearable
          style="width: 220px;"
        />
        <el-button class="art-btn-primary" icon="el-icon-search" @click="handleSearch">执行查询</el-button>
        <el-button class="art-btn-ghost" @click="handleReset">重置</el-button>
      </div>

      <div class="action-right">
        <div class="view-switcher">
          <div :class="['switch-icon', { active: viewMode === 'card' }]" @click="viewMode = 'card'">
            <i class="el-icon-menu"></i>
          </div>
          <div :class="['switch-icon', { active: viewMode === 'table' }]" @click="viewMode = 'table'">
            <i class="el-icon-s-operation"></i>
          </div>
        </div>

        <el-input
          v-model="searchCode"
          placeholder="Search Code"
          class="art-input-mini"
        />
        <el-button class="art-btn-special" icon="el-icon-setting">手动安装</el-button>
      </div>
    </div>

    <el-alert
      title="资源部署指南：安装后请验证业务链路。若有异常，请立即联系支持团队进行修复。"
      type="info"
      :closable="false"
      show-icon
      class="art-alert"
    />

    <div class="viewport-container" v-loading="loading">
      <transition name="fade-mode" mode="out-in">
        <div v-if="viewMode === 'card'" class="card-matrix" key="card">
          <div v-for="(item, index) in pagedData" :key="index" class="source-art-card">
            <div class="card-preview-zone">
              <img :src="item.previewImage" class="img-fit" alt="预览">
              <div class="hover-mask">
                <el-button type="primary" size="small" @click="handleDownload(item)">立即安装</el-button>
              </div>
            </div>
            <div class="card-info-zone">
              <div class="info-top">
                <span class="country-tag">{{ item.country }}</span>
                <span class="update-time">{{ item.updateTime.split(' ')[0] }}</span>
              </div>
              <h3 class="source-pure-title">{{ item.description || '未知源码资产' }}</h3>
              <p class="source-url-text">{{ item.officialWebsite || '无对应官网' }}</p>
            </div>
          </div>
        </div>

        <div v-else class="table-matrix" key="table">
          <el-table :data="pagedData" class="art-table-clean" border>
            <el-table-column label="标识" width="80" align="center">
              <template>
                <div class="icon-avatar"><i class="el-icon-sugar"></i></div>
              </template>
            </el-table-column>
            <el-table-column prop="country" label="资产名称" width="150" sortable />
            <el-table-column prop="officialWebsite" label="官方域" min-width="180" />
            <el-table-column prop="description" label="技术描述" />
            <el-table-column label="预览" width="100" align="center">
              <template slot-scope="scope">
                <el-popover placement="left" trigger="hover">
                  <img :src="scope.row.previewImage" style="max-width: 300px">
                  <div slot="reference" class="preview-mini-thumb">
                    <img :src="scope.row.previewImage">
                  </div>
                </el-popover>
              </template>
            </el-table-column>
            <el-table-column prop="updateTime" label="最后同步" width="160" />
            <el-table-column label="操作" width="100" fixed="right" align="center">
              <template slot-scope="scope">
                <button class="table-action-btn" @click="handleDownload(scope.row)">安装</button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </transition>
    </div>

    <div class="market-footer">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[12, 24, 48, 96]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="filteredData.length"
        class="flat-pagination"
      />
    </div>
  </div>
</template>

<script>
import { fingerprintGenerator } from "@/utils/fingerprint";
import { licenseApi } from "@/api/licenseApi";

export default {
  name: 'SourceListContent',
  data() {
    return {
      viewMode: 'card',
      loading: false,
      searchQuery: '',
      searchCode: '',
      selectedCountries: [],
      currentPage: 1,
      pageSize: 12,
      // 模拟国家选项
      countryOptions: [
        { label: '美国 USA', value: 'USA' },
        { label: '日本 Japan', value: 'Japan' },
        { label: '英国 UK', value: 'UK' },
        { label: '德国 Germany', value: 'Germany' },
        { label: '全球 Global', value: 'Global' }
      ],
      allData: [], // 存储模拟生成的几百条数据
    };
  },
  computed: {
    // 1. 先进行多条件搜索过滤
    filteredData() {
      return this.allData.filter(item => {
        const matchCountry = this.selectedCountries.length === 0 || this.selectedCountries.includes(item.countryCode);
        const matchQuery = !this.searchQuery || item.description.toLowerCase().includes(this.searchQuery.toLowerCase());
        return matchCountry && matchQuery;
      });
    },
    // 2. 对过滤后的结果进行分页切片
    pagedData() {
      const start = (this.currentPage - 1) * this.pageSize;
      const end = start + this.pageSize;
      return this.filteredData.slice(start, end);
    }
  },
  created() {
    this.generateMockData();
  },
  methods: {
    // 模拟几百条数据逻辑
    generateMockData() {
      const countries = [
        { name: '美国 USA', code: 'USA' },
        { name: '日本 Japan', code: 'Japan' },
        { name: '英国 UK', code: 'UK' },
        { name: '德国 Germany', code: 'Germany' },
        { name: '全球 Global', code: 'Global' }
      ];
      const mockList = [];
      for (let i = 1; i <= 200; i++) {
        const c = countries[i % countries.length];
        mockList.push({
          id: i,
          country: c.name,
          countryCode: c.code,
          officialWebsite: `https://service-${i}.portal.com`,
          description: `高级源码资产 #${i} - 支持${c.name}全协议链条捕获与同步`,
          previewImage: `https://placehold.co/300x150/f4f7fa/334155?text=Asset+${i}`,
          updateTime: `2025-12-${(i % 28 + 1).toString().padStart(2, '0')} 10:20:00`
        });
      }
      this.allData = mockList;
    },
    handleSearch() {
      this.loading = true;
      this.currentPage = 1; // 搜索后回到第一页
      setTimeout(() => { this.loading = false; }, 400);
    },
    handleReset() {
      this.searchQuery = '';
      this.selectedCountries = [];
      this.currentPage = 1;
    },
    handleSizeChange(val) {
      this.pageSize = val;
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      // 平滑滚动回顶部
      document.querySelector('.viewport-container')?.scrollIntoView({ behavior: 'smooth' });
    },
    handleDownload(item) {
      const hardwareHash = fingerprintGenerator.generateStableFingerprint();
      licenseApi.consumeDownload('/api/consume_download', { hardwareHash: hardwareHash }).then(res => {
        if (res.code === 200) {
          this.$store.dispatch('license/getActivationDetail');
          this.$message.success(`${item.country} 安装成功`);
        } else {
          this.$message.error(res.msg);
        }
      });
    }
  },
};
</script>

<style lang="scss" scoped>
/* 原有样式保留并补充分页器样式 */
.market-action-bar {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 25px;
  .action-left, .action-right { display: flex; align-items: center; gap: 12px; }
}

/* 下拉框与输入框统一样式 */
.art-select ::v-deep .el-input__inner,
.art-input ::v-deep .el-input__inner {
  border-radius: 10px; background: #F8FAFC; border: 1px solid #E2E8F0;
  &:focus { border-color: #3B82F6; background: #fff; }
}

.art-btn-primary { background: #1E293B; border-color: #1E293B; color: #fff; font-weight: 700; border-radius: 10px; }
.art-btn-ghost { border-radius: 10px; font-weight: 700; color: #64748B; border: 1px solid #E2E8F0; }

.view-switcher {
  display: flex; background: #F1F5F9; border-radius: 10px; padding: 4px; margin-right: 15px;
  .switch-icon {
    padding: 6px 14px; cursor: pointer; border-radius: 7px; color: #94A3B8; transition: 0.3s;
    &.active { background: #fff; color: #1E293B; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
  }
}

/* 提示栏 */
.art-alert { border-radius: 10px; margin-bottom: 25px; border: 1px solid #E0E7FF; background: #F5F8FF; }

/* 矩阵布局 */
.card-matrix { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 24px; margin-bottom: 40px;}
.source-art-card {
  background: #fff; border: 1px solid #F1F5F9; border-radius: 18px; overflow: hidden; transition: 0.4s;
  &:hover { transform: translateY(-6px); box-shadow: 0 20px 40px rgba(0,0,0,0.08); border-color: #3B82F6; .hover-mask { opacity: 1; } }
}
.card-preview-zone {
  height: 160px; background: #F8FAFC; position: relative;
  .img-fit { width: 100%; height: 100%; object-fit: cover; }
  .hover-mask {
    position: absolute; inset: 0; background: rgba(30, 41, 59, 0.5);
    display: flex; align-items: center; justify-content: center; opacity: 0; transition: 0.3s;
  }
}
.card-info-zone {
  padding: 22px;
  .info-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
  .country-tag { font-size: 11px; font-weight: 800; color: #3B82F6; background: #EFF6FF; padding: 2px 10px; border-radius: 6px; }
  .update-time { font-size: 11px; color: #94A3B8; }
  .source-pure-title { color: #1E293B !important; font-size: 16px; font-weight: 800; margin: 0 0 10px 0; }
  .source-url-text { font-size: 12px; color: #64748B; margin: 0; }
}

/* 列表模式 */
.art-table-clean { border-radius: 12px; overflow: hidden; margin-bottom: 40px; ::v-deep th { background: #F8FAFC !important; color: #64748B; font-weight: 700; } }
.preview-mini-thumb { width: 40px; height: 30px; border-radius: 4px; overflow: hidden; border: 1px solid #E2E8F0; img { width: 100%; height: 100%; object-fit: cover; } }
.table-action-btn { background: #F1F5F9; border: none; padding: 8px 18px; border-radius: 8px; color: #1E293B; font-weight: 700; cursor: pointer; transition: 0.2s; &:hover { background: #1E293B; color: #fff; } }

/* 分页器美化 */
.market-footer { display: flex; justify-content: center; padding: 20px 0 50px; }
::v-deep .flat-pagination {
  .el-pager li, button {
    background: #F1F5F9 !important; border-radius: 8px !important; margin: 0 4px; font-weight: 700;
    &.active { background: #1E293B !important; color: #fff !important; }
  }
}
</style>

<template>
  <div class="source-list-content">
    <div class="search-and-actions">
      <el-input
        v-model="searchQuery"
        placeholder=""
        style="width: 250px; margin-right: 10px;"
      />
      <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>

      <div class="right-actions">
        <el-input
          v-model="searchCode"
          placeholder="Search Code"
          style="width: 150px; margin-right: 10px;"
        />
        <el-button type="primary" icon="el-icon-setting">手动安装</el-button>
      </div>
    </div>

    <el-alert
      title="下载后请测试源码是否正常，如有问题请及时与我联系，我将第一时间进行修复或遇到任何错误"
      type="warning"
      :closable="false"
      show-icon
      class="tip-alert"
    />

    <el-table :data="tableData" border style="width: 100%">
      <el-table-column label="LOGO" width="80" align="center">
        <template slot-scope="scope">
          <i class="el-icon-sugar" style="color: #F56C6C; font-size: 20px;"></i>
        </template>
      </el-table-column>
      <el-table-column prop="country" label="国家" width="100" />
      <el-table-column prop="officialWebsite" label="官网" />
      <el-table-column prop="description" label="描述" />
      <el-table-column label="站点预览图" width="120" align="center">
        <template slot-scope="scope">
          <img :src="scope.row.previewImage" alt="预览图" class="preview-img" />
        </template>
      </el-table-column>
      <el-table-column prop="updateTime" label="更新时间" width="160" />
      <el-table-column label="操作" width="100" fixed="right" align="center">
        <template slot-scope="scope">
          <el-button type="primary" size="mini" icon="el-icon-download">安装</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
export default {
  name: 'SourceListContent',
  data() {
    return {
      searchQuery: '',
      searchCode: '',
      tableData: [
        // ... 您的表格数据 ...
        {
          country: '日本 JP',
          officialWebsite: '',
          description: '日版-日语-1人机验证 落地页 (如要多个跳转，请跟 跳板)',
          previewImage: 'https://placehold.co/40x80',
          updateTime: '2025-12-03 05:23:42'
        },
        // ...
      ],
    };
  },
  methods: {
    handleSearch() {
      // ... 搜索逻辑 ...
    },
    handleReset() {
      // ... 重置逻辑 ...
    },
  },
};
</script>

<style scoped>
/* 样式与 SourceListTab.vue 保持一致 */
.search-and-actions {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.right-actions {
  margin-left: auto;
  display: flex;
  align-items: center;
}

.tip-alert {
  margin-bottom: 20px;
}

.preview-img {
  width: 40px;
  height: 80px;
  object-fit: contain;
  display: block;
  margin: 0 auto;
}
</style>

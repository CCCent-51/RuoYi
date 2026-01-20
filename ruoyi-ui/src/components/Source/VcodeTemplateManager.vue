<template>
  <el-dialog
    :visible.sync="localVisible"
    title="验证码模板管理"
    width="900px"
    append-to-body
    @close="handleClose"
    class="template-manager-dialog"
  >
    <div class="manager-container">
      <div class="manager-header">
        <div class="header-title">
          <h3>验证码模板库</h3>
          <p class="header-subtitle">管理所有验证码模板，按需设置模板参数</p>
        </div>
        <el-button type="primary" size="medium" @click="handleAddTemplate" icon="el-icon-plus">
          新增模板
        </el-button>
      </div>

      <div v-if="templateList.length === 0" class="empty-state">
        <i class="el-icon-document" style="font-size: 48px; color: #d9d9d9; margin-bottom: 16px;"></i>
        <p style="color: #8c8c8c; margin-bottom: 8px;">暂无验证码模板</p>
        <p style="color: #bfbfbf; font-size: 12px;">点击右上角"新增模板"按钮创建第一个模板</p>
      </div>

      <div v-else class="template-grid">
        <div
          v-for="template in templateList"
          :key="template.id"
          :class="['template-card', { 'selected': template.id == currentTemplateId }]"
        >
          <div class="card-header">
            <span class="template-id">#{{ template.id }}</span>
            <el-tag
              v-if="template.id == currentTemplateId"
              type="success"
              size="mini"
              effect="dark"
            >
              已选择
            </el-tag>
          </div>

          <div class="card-body">
            <h4 class="template-name">{{ template.templateName }}</h4>
            <p class="template-title" :title="template.title">{{ template.title || '无标题' }}</p>
            <p class="template-desc" :title="template.description">
              {{ template.description ? (template.description.length > 50 ? template.description.substring(0, 50) + '...' : template.description) : '无描述' }}
            </p>
          </div>

          <div class="card-footer">
            <span class="create-time">{{ formatDate(template.createTime) }}</span>
            <div class="card-actions">
              <el-button
                type="text"
                size="small"
                @click="handleSelect(template)"
                :disabled="template.id == currentTemplateId"
              >
                {{ template.id == currentTemplateId ? '已选择' : '选择' }}
              </el-button>
              <el-button
                type="text"
                size="small"
                @click="handleEdit(template)"
                style="color: #1890ff"
              >
                编辑
              </el-button>
              <el-button
                type="text"
                size="small"
                @click="handleDelete(template)"
                style="color: #f5222d"
              >
                删除
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <template-editor
      :visible="showEditor"
      :template="currentTemplate"
      @update:visible="showEditor = $event"
      @save="handleSaveTemplate"
    />
  </el-dialog>
</template>

<script>
import { getVcodeTemplates, deleteVcodeTemplate } from '@/api/system/vcodeTemplate';
import TemplateEditor from './TemplateEditor.vue';

export default {
  name: 'VcodeTemplateManager',
  components: { TemplateEditor },
  props: {
    visible: Boolean,
    currentTemplateId: Number
  },
  data() {
    return {
      localVisible: this.visible,
      templateList: [],
      showEditor: false,
      currentTemplate: null
    };
  },
  watch: {
    visible(val) {
      this.localVisible = val;
      if (val) {
        this.loadTemplates();
      }
    },
    localVisible(val) {
      this.$emit('update:visible', val);
    }
  },
  methods: {
    async loadTemplates() {
      try {
        const response = await getVcodeTemplates();
        this.templateList = response.data || [];
      } catch (error) {
        console.error('加载模板列表失败:', error);
        this.$message.error('加载模板列表失败');
      }
    },
    formatDate(date) {
      if (!date) return '';
      const d = new Date(date);
      return `${d.getFullYear()}-${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')}`;
    },
    handleSelect(template) {
      this.$emit('select', template);
    },
    handleAddTemplate() {
      this.currentTemplate = null;
      this.showEditor = true;
    },
    handleEdit(template) {
      this.currentTemplate = { ...template };
      this.showEditor = true;
    },
    async handleDelete(template) {
      try {
        await this.$confirm(`确定删除模板 "${template.templateName}" 吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
          customClass: 'delete-confirm-modal'
        });

        await deleteVcodeTemplate(template.id);
        this.$message.success('删除成功');
        this.loadTemplates();
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败');
        }
      }
    },
    handleClose() {
      this.localVisible = false;
    },
    handleSaveTemplate() {
      this.showEditor = false;
      this.loadTemplates();
    }
  }
};
</script>

<style lang="scss" scoped>
.template-manager-dialog {
  .el-dialog__body {
    padding: 0 !important;
  }
}

.manager-container {
  padding: 24px;
  background: #fff;
  min-height: 400px;
}

.manager-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;

  .header-title {
    h3 {
      margin: 0 0 4px 0;
      font-size: 18px;
      font-weight: 600;
      color: #262626;
    }

    .header-subtitle {
      margin: 0;
      font-size: 12px;
      color: #8c8c8c;
    }
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 300px;
  text-align: center;
}

.template-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
  max-height: 400px;
  overflow-y: auto;
  padding: 4px;

  .template-card {
    border: 1px solid #f0f0f0;
    border-radius: 8px;
    padding: 16px;
    transition: all 0.3s;
    background: #fff;
    display: flex;
    flex-direction: column;

    &:hover {
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.09);
      border-color: #d9d9d9;
    }

    &.selected {
      border-color: #52c41a;
      background: linear-gradient(135deg, #f6ffed 0%, #f6ffed 100%);
      position: relative;

      &::before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        width: 4px;
        height: 100%;
        background: #52c41a;
        border-radius: 8px 0 0 8px;
      }
    }

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;

      .template-id {
        font-size: 12px;
        color: #8c8c8c;
        font-family: 'Monaco', 'Consolas', monospace;
      }
    }

    .card-body {
      flex: 1;
      margin-bottom: 12px;

      .template-name {
        margin: 0 0 8px 0;
        font-size: 15px;
        font-weight: 600;
        color: #262626;
        line-height: 1.4;
      }

      .template-title {
        margin: 0 0 8px 0;
        font-size: 13px;
        color: #595959;
        line-height: 1.4;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .template-desc {
        margin: 0;
        font-size: 12px;
        color: #8c8c8c;
        line-height: 1.5;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
    }

    .card-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .create-time {
        font-size: 11px;
        color: #bfbfbf;
      }

      .card-actions {
        display: flex;
        gap: 4px;

        .el-button {
          padding: 4px 6px;
          min-height: auto;

          &[disabled] {
            color: #52c41a;
            cursor: default;
          }
        }
      }
    }
  }
}
</style>

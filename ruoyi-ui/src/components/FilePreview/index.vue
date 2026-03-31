<template>
  <light-file-preview
    v-if="hasSource"
    v-bind="$attrs"
    :source="realSource"
    :file-name="realFileName"
    :mode="mode"
    :visible="visible"
    :loading-text="loadingText"
    :text-encoding="textEncoding"
    :max-text-bytes="maxTextBytes"
    :max-sheet-rows="maxSheetRows"
    :max-sheet-cols="maxSheetCols"
    :pdf-scale="pdfScale"
    :show-toolbar="showToolbar"
    :dialog-title="realDialogTitle"
    @update:visible="handleVisibleChange"
    @error="handleError"
  />
</template>

<script>
import { LightFilePreviewVue2 } from "@work-zhanguo/light-file-preview/vue2"
import { isExternal } from "@/utils/validate"

function isAbsolutePreviewSource(source) {
  return /^(blob:|data:)/.test(source) || isExternal(source)
}

function getFileNameBySource(source) {
  if (typeof source !== "string") {
    return ""
  }
  const pureSource = source.split("?")[0].split("#")[0]
  const fileName = pureSource.substring(pureSource.lastIndexOf("/") + 1)
  return fileName ? decodeURIComponent(fileName) : ""
}

export default {
  name: "FilePreview",
  components: {
    LightFilePreview: LightFilePreviewVue2
  },
  inheritAttrs: false,
  props: {
    source: {
      type: [String, Object],
      default: null
    },
    src: {
      type: [String, Object],
      default: null
    },
    url: {
      type: String,
      default: ""
    },
    fileName: {
      type: String,
      default: ""
    },
    name: {
      type: String,
      default: ""
    },
    mode: {
      type: String,
      default: "dialog"
    },
    visible: {
      type: Boolean,
      default: false
    },
    loadingText: {
      type: String,
      default: "文件加载中..."
    },
    textEncoding: {
      type: String,
      default: "utf-8"
    },
    maxTextBytes: {
      type: Number,
      default: 1024 * 1024 * 2
    },
    maxSheetRows: {
      type: Number,
      default: 200
    },
    maxSheetCols: {
      type: Number,
      default: 50
    },
    pdfScale: {
      type: Number,
      default: 1.35
    },
    showToolbar: {
      type: Boolean,
      default: true
    },
    title: {
      type: String,
      default: ""
    },
    dialogTitle: {
      type: String,
      default: ""
    }
  },
  computed: {
    currentSource() {
      if (this.source !== null && this.source !== undefined && this.source !== "") {
        return this.source
      }
      if (this.src !== null && this.src !== undefined && this.src !== "") {
        return this.src
      }
      if (this.url) {
        return this.url
      }
      return null
    },
    hasSource() {
      return this.currentSource !== null && this.currentSource !== undefined && this.currentSource !== ""
    },
    realSource() {
      if (!this.hasSource) {
        return null
      }
      if (typeof this.currentSource !== "string") {
        return this.currentSource
      }
      if (isAbsolutePreviewSource(this.currentSource)) {
        return this.currentSource
      }
      return process.env.VUE_APP_BASE_API + this.currentSource
    },
    realFileName() {
      const fileName = this.fileName || this.name
      if (fileName) {
        return fileName
      }
      return getFileNameBySource(this.currentSource)
    },
    realDialogTitle() {
      return this.dialogTitle || this.title || "文件预览"
    }
  },
  methods: {
    handleVisibleChange(value) {
      this.$emit("update:visible", value)
      this.$emit("input", value)
    },
    handleError(error) {
      this.$emit("error", error)
    }
  }
}
</script>

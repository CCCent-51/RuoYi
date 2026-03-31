import Vue from "vue"
import { Message } from "element-ui"
import FilePreview from "@/components/FilePreview"

const FilePreviewConstructor = Vue.extend({
  name: "FilePreviewService",
  data() {
    return {
      visible: false,
      options: {}
    }
  },
  methods: {
    open(config) {
      const options = this.normalizeOptions(config)
      if (!options.source && !options.src && !options.url) {
        Message.warning("请先传入需要预览的文件地址")
        return
      }
      this.options = options
      this.visible = true
    },
    close() {
      this.visible = false
    },
    normalizeOptions(config) {
      if (typeof config === "string") {
        return { src: config }
      }
      return config ? { ...config } : {}
    },
    handleVisibleChange(value) {
      this.visible = value
      if (value) {
        return
      }
      const onClose = this.options.onClose
      this.options = {}
      if (typeof onClose === "function") {
        onClose()
      }
    },
    handleError(error) {
      if (typeof this.options.onError === "function") {
        this.options.onError(error)
      }
    }
  },
  render(h) {
    const { onClose, onError, ...props } = this.options
    return h(FilePreview, {
      props: {
        ...props,
        visible: this.visible,
        mode: props.mode || "dialog"
      },
      on: {
        "update:visible": this.handleVisibleChange,
        error: this.handleError
      }
    })
  }
})

let instance

function getInstance() {
  if (instance) {
    return instance
  }
  instance = new FilePreviewConstructor({
    el: document.createElement("div")
  })
  document.body.appendChild(instance.$el)
  return instance
}

export default {
  open(options) {
    getInstance().open(options)
  },
  close() {
    if (!instance) {
      return
    }
    instance.close()
  }
}

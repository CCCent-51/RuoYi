// F12OnlyBlockerMixin.js

/**
 * 精简版开发者工具快捷键拦截混入
 * 仅禁用 F12 键、Ctrl/Cmd+Shift+I/J/C 快捷键和右键菜单。
 * 不进行定时检测或内容隐藏。
 */
export default {
  mounted() {
    // 监听键盘事件 (F12, Ctrl/Cmd+Shift+I/J/C)
    document.addEventListener('keydown', this.handleKeydown);

    // 监听右键菜单
    document.addEventListener('contextmenu', this.handleContextMenu);
  },

  beforeDestroy() {
    // 移除监听器，防止内存泄漏
    document.removeEventListener('keydown', this.handleKeydown);
    document.removeEventListener('contextmenu', this.handleContextMenu);
  },

  methods: {
    /**
     * 拦截键盘事件，阻止开发者工具快捷键的默认行为。
     */
    handleKeydown(e) {
      // 拦截 F12 (keyCode 123)
      if (e.keyCode === 123) {
        e.preventDefault();
      }

      // 拦截 Ctrl/Cmd + Shift + I/J/C
      // I (73), J (74), C (67)
      const isShiftKey = e.shiftKey;
      const isCtrlOrCmd = e.ctrlKey || e.metaKey; // metaKey 是 macOS 的 Command 键

      if (isCtrlOrCmd && isShiftKey &&
        (e.keyCode === 73 || e.keyCode === 74 || e.keyCode === 67)) {
        e.preventDefault();
      }

      // 拦截 Ctrl/Cmd + U (查看源代码，keyCode 85)
      if (isCtrlOrCmd && e.keyCode === 85) {
        e.preventDefault();
      }
    },

    /**
     * 拦截右键菜单事件，阻止“检查元素”的默认行为。
     */
    handleContextMenu(e) {
      e.preventDefault();
    },
  }
};

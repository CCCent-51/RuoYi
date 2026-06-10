/** 
 * v-debounce 防抖指令 
 * Copyright (c) 2026 ruoyi 
 */ 

export default {
  bind(el, binding, vnode) {
    const { value, arg = 500 } = binding;
    if (typeof value !== 'function') {
      console.error('v-debounce指令需要一个函数作为值');
      return;
    }
    
    let timeout = null;
    const debouncedFunc = function(...args) {
      if (timeout) clearTimeout(timeout);
      timeout = window.setTimeout(() => {
        value.apply(this, args);
      }, parseInt(arg));
    };
    
    el.addEventListener('click', debouncedFunc);
    el._debouncedClick = debouncedFunc;
  },
  update(el, binding) {
    const { value, arg = 500 } = binding;
    if (typeof value !== 'function') {
      console.error('v-debounce指令需要一个函数作为值');
      return;
    }
    
    // 移除旧的事件监听器
    if (el._debouncedClick) {
      el.removeEventListener('click', el._debouncedClick);
    }
    
    // 创建新的防抖函数
    let timeout = null;
    const debouncedFunc = function(...args) {
      if (timeout) clearTimeout(timeout);
      timeout = window.setTimeout(() => {
        value.apply(this, args);
      }, parseInt(arg));
    };
    
    // 添加新的事件监听器
    el.addEventListener('click', debouncedFunc);
    el._debouncedClick = debouncedFunc;
  },
  unbind(el, binding) {
    if (el._debouncedClick) {
      el.removeEventListener('click', el._debouncedClick);
      delete el._debouncedClick;
    }
  }
};
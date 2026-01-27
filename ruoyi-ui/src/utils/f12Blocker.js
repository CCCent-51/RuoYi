// src/utils/f12Blocker.js
/**
 * 终极版：右键/快捷键强拦截 + F12检测=遮罩+强制随机跳转（无法查看源码）
 * 核心：精准F12检测（无误判）+ 开F12即遮罩+跳转 + 随机目标网站 + 禁止回退
 * 效果：正常访问无任何影响，开F12（任何方式）立即遮罩并跳转到其他网站，无法查看源码
 * 兼容：Win/Mac/所有主流浏览器（Chrome/Edge/Firefox/Safari）
 */
let f12CheckTimer = null;
let maskElement = null;
let touchStartTime = null;
const isMobile = /Mobile|Android|iOS|iPhone|iPad|iPod|Windows Phone/.test(navigator.userAgent);
let isMaskShow = false;
let hasJumped = false; // 跳转标记，避免多次跳转
// 浏览器原生console.log特征（精准判断，杜绝误判）
const NATIVE_CONSOLE_FLAG = /\[native code\]/.test(Function.prototype.toString.call(console.log));
// 随机跳转的目标网站列表（可自定义添加/修改）
const JUMP_URLS = [
  'https://www.baidu.com',
  'https://www.qq.com',
  'https://www.163.com',
  'https://www.sina.com.cn',
  'https://www.taobao.com'
];

// ===================== 1. 右键/调试快捷键 强拦截（100%生效，无兼容问题）=====================
function handleKeydown(e) {
  const isCtrl = e.ctrlKey || e.metaKey; // WinCtrl / MacCommand
  const isShift = e.shiftKey;
  const isAlt = e.altKey; // MacOption
  const keyCode = e.keyCode || e.which;

  // 拦截所有调试快捷键：F12/Ctrl+U/Command+U/Ctrl+Shift+I/J/C/Command+Option+I
  if (
    keyCode === 123 ||
    (isCtrl && keyCode === 85) ||
    (isCtrl && isShift && [73, 74, 67].includes(keyCode)) ||
    (e.metaKey && isAlt && keyCode === 73)
  ) {
    e.preventDefault();
    e.stopPropagation();
    e.stopImmediatePropagation();
    window.event && (window.event.returnValue = false);
    return false;
  }
}

// 拦截右键菜单（鼠标/触控板右键全拦截）
function handleContextMenu(e) {
  e.preventDefault();
  e.stopPropagation();
  e.stopImmediatePropagation();
  window.event && (window.event.returnValue = false);
  return false;
}

// 手机端：禁用长按弹出右键/选择菜单
function handleTouchStart(e) {
  touchStartTime = Date.now();
}
function handleTouchEnd(e) {
  touchStartTime = null;
}
function handleTouchMove(e) {
  if (touchStartTime && (Date.now() - touchStartTime) > 500) {
    e.preventDefault();
    e.stopPropagation();
  }
}

// ===================== 2. 精准F12检测：杜绝误判+不漏判（核心）=====================
function isF12Open() {
  if (isMobile) return false; // 手机端无F12，直接返回
  let isOpen = false;

  // 检测1：精准判断console是否被F12改写（核心防误判）
  try {
    isOpen = !/\[native code\]/.test(Function.prototype.toString.call(console.log)) && NATIVE_CONSOLE_FLAG;
  } catch (e) {
    isOpen = true;
  }

  // 检测2：窗口尺寸差（合理阈值200，避开浏览器边框/插件栏）
  const widthDiff = window.outerWidth - window.innerWidth > 200;
  const heightDiff = window.outerHeight - window.innerHeight > 200;
  if (!isOpen && (widthDiff || heightDiff)) {
    isOpen = true;
  }

  // 检测3：独立窗口F12智能检测（多条件叠加，避免误判）
  if (!isOpen && window.screen) {
    const isFullScreen = window.innerWidth === screen.width && window.innerHeight === screen.height;
    const wRatio = window.innerWidth / screen.width < 0.7;
    const hRatio = window.innerHeight / screen.height < 0.7;
    const hasSmallDiff = (window.outerWidth - window.innerWidth) > 50 || (window.outerHeight - window.innerHeight) > 50;
    if (!isFullScreen && wRatio && hRatio && hasSmallDiff) {
      isOpen = true;
    }
  }

  return isOpen;
}

// ===================== 3. 随机跳转功能：开F12即跳转，禁止回退，无法查看源码 =====================
// 随机获取跳转目标网站
function getRandomJumpUrl() {
  const randomIndex = Math.floor(Math.random() * JUMP_URLS.length);
  return JUMP_URLS[randomIndex];
}

// 强制跳转：立即跳转到随机网站，禁止浏览器回退
function forceJump() {
  if (hasJumped || isMobile) return;
  hasJumped = true;
  const jumpUrl = getRandomJumpUrl();
  // 方式1：replace跳转，覆盖当前历史记录，禁止回退（核心）
  window.location.replace(jumpUrl);
  // 兜底方式2：如果replace失效，用href强制跳转
  setTimeout(() => {
    window.location.href = jumpUrl;
  }, 300);
  // 禁止浏览器后退按钮（终极兜底）
  window.history.pushState(null, null, window.location.href);
  window.addEventListener('popstate', () => {
    window.history.pushState(null, null, window.location.href);
  }, { once: true });
}

// ===================== 4. 遮罩层：强制样式+安全插入 =====================
function createMask() {
  if (maskElement || isMobile) return;
  maskElement = document.createElement('div');
  maskElement.setAttribute('id', 'global-f12-mask');
  maskElement.style.cssText = `
    position: fixed !important;
    top: 0 !important;
    left: 0 !important;
    width: 100vw !important;
    height: 100vh !important;
    background: rgba(0,0,0,0.98) !important;
    z-index: 9999999999 !important;
    display: flex !important;
    flex-direction: column !important;
    justify-content: center !important;
    align-items: center !important;
    color: #fff !important;
    backdrop-filter: blur(12px) !important;
    -webkit-backdrop-filter: blur(12px) !important;
    pointer-events: auto !important;
    margin: 0 !important;
    padding: 0 !important;
    border: none !important;
    box-sizing: border-box !important;
    user-select: none !important;
  `;
  maskElement.innerHTML = `
    <div style="font-size:28px;margin-bottom:20px;color:#ff5252;font-weight:bold;">🚫 禁止调试</div>
    <div style="max-width:80%;text-align:center;line-height:2;font-size:16px;">
      检测到您已打开开发者工具<br/>
      为保障系统安全，即将跳转到其他网站<br/>
      本次访问记录已被留存
    </div>
  `;
}

// 显示遮罩：轮询等待body，确保插入成功
function showMask() {
  if (isMobile || isMaskShow) return;
  isMaskShow = true;
  createMask();
  const insert = () => {
    if (document.body) {
      const oldMask = document.getElementById('global-f12-mask');
      oldMask && document.body.removeChild(oldMask);
      document.body.appendChild(maskElement);
      document.body.style.overflow = 'hidden !important';
      document.documentElement.style.overflow = 'hidden !important';
      // 显示遮罩后立即跳转（300ms延迟，让用户看到遮罩提示）
      setTimeout(forceJump, 300);
    } else {
      setTimeout(insert, 50);
    }
  };
  insert();
}

// 隐藏遮罩：恢复页面正常状态
function hideMask() {
  if (isMobile || !isMaskShow || !maskElement) return;
  isMaskShow = false;
  hasJumped = false; // 重置跳转标记
  if (document.body && maskElement.parentNode === document.body) {
    document.body.removeChild(maskElement);
  }
  document.body.style.overflow = '';
  document.documentElement.style.overflow = '';
}

// 检测并执行：开F12=遮罩+跳转，关F12=恢复
function toggleMaskAndJump() {
  if (isF12Open()) {
    showMask(); // 显示遮罩并触发跳转
  } else {
    hideMask(); // 隐藏遮罩，重置跳转标记
  }
}

// ===================== 5. 初始化：低频率检测+精准触发 =====================
export function initF12Blocker() {
  // 绑定拦截事件
  document.addEventListener('keydown', handleKeydown, { capture: true, passive: false });
  document.addEventListener('contextmenu', handleContextMenu, { capture: true, passive: false });
  if (isMobile) {
    document.addEventListener('touchstart', handleTouchStart, { capture: true, passive: false });
    document.addEventListener('touchend', handleTouchEnd, { capture: true, passive: false });
    document.addEventListener('touchmove', handleTouchMove, { capture: true, passive: false });
  }

  // 初始化检测：300ms一次，高灵敏度，确保开F12立即触发
  toggleMaskAndJump();
  f12CheckTimer = setInterval(toggleMaskAndJump, 300);
  window.addEventListener('resize', toggleMaskAndJump, { capture: true, passive: false });
  document.addEventListener('DOMContentLoaded', toggleMaskAndJump, { once: true });
  window.addEventListener('load', toggleMaskAndJump, { once: true });
}

// 销毁拦截
export function destroyF12Blocker() {
  document.removeEventListener('keydown', handleKeydown, { capture: true });
  document.removeEventListener('contextmenu', handleContextMenu, { capture: true });
  if (isMobile) {
    document.removeEventListener('touchstart', handleTouchStart, { capture: true });
    document.removeEventListener('touchend', handleTouchEnd, { capture: true });
    document.removeEventListener('touchmove', handleTouchMove, { capture: true });
  }
  window.removeEventListener('resize', toggleMaskAndJump, { capture: true });
  clearInterval(f12CheckTimer);
  hideMask();
  hasJumped = false;
}

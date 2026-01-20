// src/constants/pageColor.js
export const pageColorMap = {
  // 登录相关
  'to_login': {color: '#165DFF', hover: '#0E42D2', bg: 'rgba(22, 93, 255, 0.08)', bgOnline: 'rgba(22, 93, 255, 0.2)'},
  // 信息验证相关
  'to_billing': {color: '#00B42A', hover: '#009A25', bg: 'rgba(0, 180, 42, 0.08)', bgOnline: 'rgba(0, 180, 42, 0.02)'},
  // 银行卡相关
  'to_card': {color: '#FF7D00', hover: '#E06E00', bg: 'rgba(255, 125, 0, 0.08)', bgOnline: 'rgba(255, 125, 0, 0.2)'},
  // 验证码相关
  'to_sms': {color: '#722ED1', hover: '#6225B3', bg: 'rgba(114, 46, 209, 0.08)' , bgOnline: 'rgba(114, 46, 209, 0.2)'},
  'to_login_sms': {color: '#722ED1', hover: '#6225B3', bg: 'rgba(114, 46, 209, 0.08)' , bgOnline: 'rgba(114, 46, 209, 0.2)' ,},
  'to_app': {color: '#722ED1', hover: '#6225B3', bg: 'rgba(114, 46, 209, 0.08)' , bgOnline: 'rgba(114, 46, 209, 0.2)' ,},
  'to_pin': {color: '#722ED1', hover: '#6225B3', bg: 'rgba(114, 46, 209, 0.08)', bgOnline: 'rgba(114, 46, 209, 0.2)',},
  // 特殊验证
  'to_amex': {color: '#EB2F96', hover: '#D12883', bg: 'rgba(235, 47, 150, 0.08)' , bgOnline: 'rgba(235, 47, 150, 0.2)' ,},
  'to_call': {color: '#13C2C2', hover: '#0FB8B8', bg: 'rgba(19, 194, 194, 0.08)', bgOnline: 'rgba(19, 194, 194, 0.2)',},
  'to_3d': {color: '#FAAD14', hover: '#E09911', bg: 'rgba(250, 173, 20, 0.08)' , bgOnline: 'rgba(250, 173, 20, 0.2)' ,},
  // 限制解除
  'to_unlock': { color: '#F5222D', hover: '#D91E28', bg: 'rgba(245, 34, 45, 0.08)' , bgOnline: 'rgba(245, 34, 45, 0.2)' ,},
  // 完成页
  'to_success': { color: '#00B42A', hover: '#009A25', bg: 'rgba(0, 180, 42, 0.08)', bgOnline: 'rgba(0, 180, 42, 0.2)'},
  // 默认兜底
  'default': { color: '#666666', hover: '#333333', bg: '#F5F5F5', bgOnline: '#F5F5F5' }
};

// 页面名称映射（可选，优化显示）
export const pageNameMap = {
  'to_login': '登录页',
  'to_billing': '信息验证页',
  'to_card': '银行卡页',
  'to_sms': '短信验证页',
  'to_login_sms': '登录验证页',
  'to_app': 'APP验证页',
  'to_pin': 'PIN验证页',
  'to_amex': '运通CVV页',
  'to_call': '拨号验证页',
  'to_3d': '3D验证页',
  'to_unlock': '解除限制页',
  'to_success': '完成页'
};

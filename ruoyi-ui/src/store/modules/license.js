import { licenseApi } from '@/api/licenseApi';
import { fingerprintGenerator, licenseTokenUtil } from '@/utils/fingerprint';

const state = {
  // 许可证状态
  isActivated: false,
  activationLoading: false,
  lastActivationError: null,

  stats: {
    remainingDownloads: 0,
    maxDownloads: 0,
    tokenExpiryDate: null,
    backendOnline: 0,
    frontOnline: 0
  },

  // 许可证信息
  licenseInfo: {
    token: null,
    expiryDate: null,
    hardwareHash: null,
    features: []
  },

  // UI状态
  showActivationDialog: false,
  activationStep: 1 // 1: 输入激活码, 2: 激活结果
};

const mutations = {
  SET_ACTIVATION_STATUS(state, status) {
    state.isActivated = status;
  },
  SET_STATS(state, stats) {
    state.stats = {
      ...state.stats, // 🚨 重要：先保留原有的所有数据（包含在线人数）
      ...stats        // 🚨 然后只更新传入的新字段
    };
  },
  SET_LICENSE_INFO(state, info) {
    state.licenseInfo = { ...state.licenseInfo, ...info };
  },
  CLEAR_LICENSE(state) {
    state.isActivated = false;
    state.stats = { remainingDownloads: 0, maxDownloads: 0 };
    state.licenseInfo = { token: null, expiryDate: null };
  }
};
let loadingPromise = null;

const actions = {
  /**
   * 🚨 关键：获取授权详情（含下载次数）
   * SourceListContent 安装成功后调用此方法，index.vue 会自动更新
   */
  async getActivationDetail({ commit }) {
    if (loadingPromise) return loadingPromise;
    loadingPromise = (async () => {
      try {
        const hardwareHash = await fingerprintGenerator.generateStableFingerprint();
        const res = await licenseApi.getActivationDetail({hardwareHash});
        if (res && res.code === 200) {
          commit('SET_STATS', res.data);
          commit('SET_ACTIVATION_STATUS', true);
          return res.data;
        } else {
          commit('SET_ACTIVATION_STATUS', false);
        }
      } catch (error) {
        commit('SET_ACTIVATION_STATUS', false);
        console.error("同步授权详情失败", error);
      } finally {
        loadingPromise = null; // 请求结束后释放锁
      }
    }) ();
    return loadingPromise;
  },
  /**
   * 激活许可证
   */
  async activateLicense({ commit, dispatch }, activationCode) {
    try {
      const hardwareHash = await fingerprintGenerator.generateStableFingerprint();
      const res = await licenseApi.activateLicense(activationCode, hardwareHash);

      if (res && res.code === 200) {
        // 1. 存储 Token
        localStorage.setItem('license_token', res.token);

        // 2. 🚨 立即通过 commit 更新状态，而不是等待刷新
        // 假设接口返回了最新数据 res.data 或直接在 res 中
        if (res.data) {
          commit('SET_STATS', res.data);
          commit('SET_ACTIVATION_STATUS', true);
        } else {
          // 如果激活接口没给详情，强制拉取详情接口
          await dispatch('getActivationDetail');
        }
        window.location.reload();
        return true;
      }
      return false;
    } catch (error) {
      return false;
    }
  },

  /**
   * 检查许可证状态
   */
  async checkLicenseStatus({ commit }) {
    try {
      const isValid = await licenseApi.checkLicenseStatus();
      commit('SET_ACTIVATION_STATUS', isValid);

      if (isValid) {
        await this.dispatch('fetchActivationDetail');
      }

      return isValid;
    } catch (error) {
      // console.error('许可证状态检查失败:', error);
      commit('SET_ACTIVATION_STATUS', false);
      return false;
    }
  },

  /**
   * 获取激活详情
   */
  async fetchActivationDetail({ commit }) {
    try {
      const detail = await licenseApi.getActivationDetail();
      if (detail) {
        commit('SET_LICENSE_INFO', {
          expiryDate: detail.tokenExpiryDate,
          lastChecked: new Date().toISOString()
        });
      }
    } catch (error) {
      // console.warn('获取激活详情失败:', error);
    }
  },

  /**
   * 刷新Token
   */
  async refreshToken({ commit }) {
    try {
      const result = await licenseApi.refreshToken();
      if (result.code === 200) {
        await this.dispatch('fetchActivationDetail');
        return { success: true };
      }
      throw new Error(result.msg || 'Token刷新失败');
    } catch (error) {
      commit('SET_LAST_ERROR', error.message);
      return { success: false, message: error.message };
    }
  },

  /**
   * 🚨 修复 initializeLicense 的 commit 报错
   */
  async initializeLicense({ dispatch, commit }) {
    if (licenseApi.isTokenValid()) {
      const isValid = await dispatch('checkLicenseStatus');
      if (!isValid) {
        await dispatch('refreshToken');
      }
    } else {
      commit('CLEAR_LICENSE');
    }
  },

  /**
   * 显示激活对话框
   */
  showActivationDialog({ commit }) {
    commit('SET_UI_STATE', { key: 'showActivationDialog', value: true });
    commit('SET_UI_STATE', { key: 'activationStep', value: 1 });
    commit('SET_LAST_ERROR', null);
  },

  /**
   * 隐藏激活对话框
   */
  hideActivationDialog({ commit }) {
    commit('SET_UI_STATE', { key: 'showActivationDialog', value: false });
  },

  /**
   * 清除错误信息
   */
  clearError({ commit }) {
    commit('SET_LAST_ERROR', null);
  }
};

const getters = {
  // 许可证是否已激活
  isActivated: state => state.isActivated,

  // 剩余天数
  daysRemaining: state => {
    if (!state.licenseInfo.expiryDate) return 0;

    const expiry = new Date(state.licenseInfo.expiryDate);
    const now = new Date();
    const diffTime = expiry.getTime() - now.getTime();
    return Math.ceil(diffTime / (1000 * 60 * 60 * 24));
  },

  // 是否即将过期（7天内）
  isExpiringSoon: (state, getters) => getters.daysRemaining > 0 && getters.daysRemaining <= 7,

  // 是否已过期
  isExpired: (state, getters) => getters.daysRemaining <= 0,

  // 激活状态文本
  activationStatusText: (state, getters) => {
    if (!state.isActivated) return '未激活';
    if (getters.isExpired) return '已过期';
    if (getters.isExpiringSoon) return `即将过期（剩余${getters.daysRemaining}天）`;
    return `已激活（剩余${getters.daysRemaining}天）`;
  }
};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
};

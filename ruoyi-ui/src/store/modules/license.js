import { licenseApi } from '@/api/licenseApi';
import { fingerprintGenerator, licenseTokenUtil } from '@/utils/fingerprint';

const state = {
  // 许可证状态
  isActivated: false,
  activationLoading: false,
  lastActivationError: null,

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

  SET_ACTIVATION_LOADING(state, loading) {
    state.activationLoading = loading;
  },

  SET_LAST_ERROR(state, error) {
    state.lastActivationError = error;
  },

  SET_LICENSE_INFO(state, info) {
    state.licenseInfo = { ...state.licenseInfo, ...info };
  },

  SET_UI_STATE(state, { key, value }) {
    state[key] = value;
  },

  CLEAR_LICENSE(state) {
    state.isActivated = false;
    state.licenseInfo = {
      token: null,
      expiryDate: null,
      hardwareHash: null,
      features: []
    };
    licenseApi.clearToken();
  }
};

const actions = {
  /**
   * 激活许可证
   */
  async activateLicense({ commit, dispatch }, activationCode) {
    commit('SET_ACTIVATION_LOADING', true);
    commit('SET_LAST_ERROR', null);

    try {
      const hardwareHash = await fingerprintGenerator.generateStableFingerprint();

      const result = await licenseApi.activateLicense(activationCode,hardwareHash);

      if (result.code === 200) {
        commit('SET_ACTIVATION_STATUS', true);
        commit('SET_UI_STATE', { key: 'activationStep', value: 2 });

        // 获取详细的激活信息
        await dispatch('fetchActivationDetail');

        return { success: true, message: result.msg };
      } else {
        throw new Error(result.msg || '激活失败');
      }
    } catch (error) {
      commit('SET_LAST_ERROR', error.message);
      commit('SET_ACTIVATION_STATUS', false);
      return { success: false, message: error.message };
    } finally {
      commit('SET_ACTIVATION_LOADING', false);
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
   * 初始化许可证状态
   */
  async initializeLicense({ dispatch }) {
    // 先检查本地Token有效性
    if (licenseApi.isTokenValid()) {
      // 本地Token有效，验证服务器状态
      const isValid = await dispatch('checkLicenseStatus');
      if (!isValid) {
        // 服务器验证失败，尝试刷新Token
        await dispatch('refreshToken');
      }
    } else {
      // 本地Token无效，清除状态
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

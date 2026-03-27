import defaultSettings from "@/settings";
import { meSessionStorage } from "@/utils/storage";

export default {
  // 启用命名空间，避免命名冲突：多个 Vuex 模块，并且这些模块之间有可能存在相同的 getter、mutation 或 action 名称。
  namespaced: true,
  state: {
    settingOptions: {
      fixedHeader: defaultSettings.fixedHeader,
      showBreadcrumb: defaultSettings.showBreadcrumb,
      showTags: defaultSettings.showTags,
      showFooter: defaultSettings.showFooter,
      showSettings: defaultSettings.showSettings
    },
    sidebar: {
      opened: meSessionStorage.handleGetItem("sidebarStatus")
        ? !!+meSessionStorage.handleGetItem("sidebarStatus")
        : true
    },
    size: meSessionStorage.handleGetItem("size") || "medium", // 默认值为 "medium"
    device: "desktop"
  },
  mutations: {
    CHANGE_SETTING: (state, { key, value }) => {
      if (Object.prototype.hasOwnProperty.call(state.settingOptions, key)) {
        state.settingOptions[key] = value;
      }
    },
    TOGGLE_SIDEBAR: state => {
      state.sidebar.opened = !state.sidebar.opened;
      if (state.sidebar.opened) {
        meSessionStorage.handleSetItem("sidebarStatus", 1);
      } else {
        meSessionStorage.handleSetItem("sidebarStatus", 0);
      }
    },
    CLOSE_SIDEBAR: state => {
      meSessionStorage.handleSetItem("sidebarStatus", 0);
      state.sidebar.opened = false;
    },
    SET_SIZE: (state, size) => {
      state.size = size;
      meSessionStorage.handleSetItem("size", size);
    },
    TOGGLE_DEVICE: (state, device) => {
      state.device = device;
    }
  },
  actions: {
    changeSetting({ commit }, data) {
      commit("CHANGE_SETTING", data);
    },
    toggleSideBar({ commit }) {
      commit("TOGGLE_SIDEBAR");
    },
    closeSideBar({ commit }) {
      commit("CLOSE_SIDEBAR");
    },
    setSize({ commit }, size) {
      commit("SET_SIZE", size);
    },
    toggleDevice({ commit }, device) {
      commit("TOGGLE_DEVICE", device);
    }
  }
};

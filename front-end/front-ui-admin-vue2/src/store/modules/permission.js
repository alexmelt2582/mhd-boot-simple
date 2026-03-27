import { layoutRouter } from "@/router/modules/staticRouter";

export default {
  // 启用命名空间，避免命名冲突：多个 Vuex 模块，并且这些模块之间有可能存在相同的 getter、mutation 或 action 名称。
  // state 中不能初始化赋值 layoutRouter，可能会导致循环调用
  namespaced: true,
  state: {
    addRouters: [], // 动态添加的路由
    routers: [], // 所有路由，静态 layoutRouter 以及 动态路由
    sidebarMenus: [], // 侧边栏菜单，静态 layoutRouter 以及 动态路由经过扁平化处理，解决多级路由嵌套问题
    roleList: [], // 用户角色
    buttonList: [] // 按钮权限列表
  },
  mutations: {
    SET_ROUTERS: (state, routers) => {
      if (routers && routers.length) {
        state.addRouters = routers;
        state.routers = [...layoutRouter].concat(routers);
      }
    },
    SET_SIDEBAR_MENUS: (state, routers) => {
      if (routers && routers.length) {
        state.sidebarMenus = [...layoutRouter].concat(routers);
      }
    }
  },
  actions: {
    GenerateRoutes({ commit }, asyncRouter) {
      commit("SET_ROUTERS", asyncRouter);
    },
    SetSidebarMenus({ commit }, sidebarRouter) {
      commit("SET_SIDEBAR_MENUS", sidebarRouter);
    }
  }
};

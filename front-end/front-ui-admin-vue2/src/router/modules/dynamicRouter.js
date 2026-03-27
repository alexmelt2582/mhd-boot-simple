import ParentView from "@/layout/components/ParentView/index.vue";
import Layout from "@/layout/index.vue";
import { isExternal } from "@/utils/validate";
import store from "@/store";
import router from "@/router";
import { buildSystemMenu } from "@/api/system/menu";

export function hasRoute(path, routeList) {
  // !routeList && (routeList = this.$router.options.routes);
  for (let i = 0; i < routeList.length; i++) {
    if (routeList[i].path === path) {
      return true;
    }
    if (routeList[i].children) {
      let flag = hasRoute(path, routeList[i].children);
      if (flag) {
        return flag;
      }
    }
  }
  return false;
}

export const initDynamicRouter = async (next, to) => {
  const dynamicRouter = [
    {
      path: "/example5",
      component: "Layout",
      redirect: "noRedirect",
      title: "测试动态菜单",
      icon: "menu",
      isKeepAlive: false,
      children: [
        {
          path: "menu1",
          name: "Example5Menu1",
          component: "example/menu1/index",
          title: "测试动态二级菜单",
          icon: "index",
          isKeepAlive: false
        },
        {
          path: "menu2",
          component: "ParentView",
          redirect: "noRedirect",
          title: "测试动态三级菜单",
          icon: "index",
          isKeepAlive: false,
          children: [
            {
              path: "menu2-2",
              name: "Menu2-2",
              component: "example/menu2/menu2-2/index",
              title: "测试动态三级菜单1",
              icon: "index",
              isKeepAlive: false
            }
          ]
        }
      ]
    }
  ];
  let dynamicMenuRes = await buildSystemMenu();
  dynamicRouter.push(...dynamicMenuRes.data);
  const sidebarMenus = filterAsyncRouter(
    JSON.parse(JSON.stringify(dynamicRouter))
  );
  const rewriteRoutes = filterAsyncRouter(
    JSON.parse(JSON.stringify(dynamicRouter)),
    false,
    true
  );
  // 路由过滤外链
  let filterRewriteRoutes = [...filterIframe(rewriteRoutes)];
  // 将404路由放置在动态路由的最后，防止页面刷新时，直接匹配404还未加载动态路由
  // rewriteRoutes.push({ path: "*", redirect: "/404", hidden: true });
  filterRewriteRoutes.push({ path: "*", redirect: "/404", hidden: true });
  await store
    .dispatch("permission/GenerateRoutes", filterRewriteRoutes)
    .then(() => {
      // 存储路由
      // 动态添加可访问路由表
      filterRewriteRoutes.forEach(route => {
        router.addRoute(route);
      });
      // ...to 保证路由添加完了再进入页面 (可以理解为重进一次) replace: true 重进一次, 不保留重复历史
      next({ ...to, replace: true });
    });
  await store.dispatch("permission/SetSidebarMenus", sidebarMenus);
};

const filterAsyncRouter = (routers, lastRouter = false, type = false) => {
  return routers.map(originItem => {
    const route = {
      path: originItem.path,
      name: originItem.name,
      component: originItem.component,
      redirect: originItem.redirect,
      hidden: originItem.hidden,
      alwaysShow: originItem.alwaysShow,
      meta: {
        title: originItem.title,
        icon: originItem.icon,
        breadcrumb: originItem.isBreadcrumb,
        noCache: originItem.isKeepAlive,
        affix: originItem.isAffix,
        iframe: originItem.isIframe
      }
    };
    // 如果是外部链接
    if (isExternal(route.path)) {
      delete route.name;
      delete route.component;
      delete route.redirect;
      delete route.alwaysShow;
      delete route.meta.breadcrumb;
      delete route.meta.noCache;
      delete route.meta.affix;
      cleanObject(route);
      return route;
    } else {
      if (originItem.children && originItem.children.length) {
        route.children = originItem.children;
        if (type) {
          route.children = filterChildren(route.children);
        }
      }
      if (route.component) {
        if (route.component === "Layout") {
          // Layout组件特殊处理
          route.component = Layout;
        } else if (route.component === "ParentView") {
          route.component = ParentView;
        } else {
          const component = route.component;
          route.component = loadView(component);
        }
      }
      if (originItem.children && originItem.children.length) {
        route.children = filterAsyncRouter(route.children, route, type);
        route.alwaysShow =
          route.alwaysShow !== undefined ? route.alwaysShow : true;
      } else {
        // 如果没有子菜单，就不需要考虑 alwaysShow 字段
        delete route.alwaysShow;
        delete route.redirect;
      }
      cleanObject(route);
      return route;
    }
  });
};

function filterChildren(childrenMap, lastRouter = false) {
  let children = [];
  childrenMap.forEach((el, index) => {
    if (el.children && el.children.length) {
      if (el.component === "ParentView") {
        el.children.forEach(c => {
          c.path = el.path + "/" + c.path;
          if (c.children && c.children.length) {
            children = children.concat(filterChildren(c.children, c));
            return;
          }
          children.push(c);
        });
        return;
      }
    }
    if (lastRouter) {
      el.path = lastRouter.path + "/" + el.path;
    }
    children = children.concat(el);
  });
  return children;
}

const loadView = view => {
  // 路由懒加载
  return () => import(`@/views/${view}`);
};

function cleanObject(obj) {
  // 遍历对象的每个属性
  Object.keys(obj).forEach(key => {
    // 如果属性值是对象，递归调用 cleanObject
    if (typeof obj[key] === "object" && obj[key] !== null) {
      cleanObject(obj[key]);
    }
    // 如果属性值是 undefined，删除该属性
    if (obj[key] === undefined) {
      delete obj[key];
    }
  });
}

/**
 * 过滤掉动态路由中的非法路由，例如 外链不需要添加到路由
 */
function filterIframe(arr) {
  // 定义一个递归函数
  function filterItem(item) {
    // 如果当前项的 iframe 是 true，则直接返回 null，表示过滤掉
    if (item.children && item.children.length) {
      item.children = item.children.map(filterItem).filter(Boolean);
    }
    if (item.meta && item.meta.iframe) {
      return null;
    }
    // 返回当前项
    return item;
  }

  // 使用 map 和 filter 方法对数组进行处理
  return arr.map(filterItem).filter(Boolean);
}

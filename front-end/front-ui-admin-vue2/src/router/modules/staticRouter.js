/**
 * 路由配置项：
 * - layoutRouter：用于布局的路由
 * - staticRouter：静态路由，例如登录、注册等
 * - errorRouter：错误页面路由，例如403、404、500等
 *
 * 管理系统侧边栏菜单为 layoutRouter + 后端获取的动态路由
 *
 * layoutRouter[布局路由]：
 * - path：路由路径，如果是链接，则需要以 http(s):// 开头
 * - name：路由名称，必须填写，如果需要使用 Keep-alive 需要设置为 name
 * - component：路由组件
 * - redirect：重定向路径。当设置 noRedirect 的时候该路由在面包屑导航中不可被点击
 * - hidden：如果设置为 true，则不会在侧边栏显示
 * - alwaysShow: true 当你一个路由下面的 children 声明的路由只有一个时，当前路由不会被隐藏
 * - meta：路由元信息
 *      - title：设置该路由在侧边栏和面包屑中展示的名字
 *      - icon：设置该路由的图标，对应路径 src/assets/icons/svg
 *      - breadcrumb：如果设置为 false，则不会在面包屑中显示
 *      - noCache：如果设置为 true，则被 <keep-alive> 缓存(默认 false)
 *      - affix：如果设置为 true，它则会固定在 tags-view 中(默认 false)
 *
 * 注意：
 * - 使用 keep-alive 时，keep-alive 标签中的 include 必须与组件内部的 name 保持一致，而不是路由配置的 name！！！
 * - 当前项目需要保证路由配置的 name 和组件内部的 name都保持一致才会使得缓存生效！！！
 * - 目前三级缓存需要通过动态菜单才可以实现！！，因为路由的形式和侧边栏形式需要不一致，
 *   目前静态路由只能保持一致，路由需要扁平化处理，解决多级 router-view 缓存问题。侧边栏菜单需要非扁平化处理，保持面包屑层级正确展示
 * - 如果使用动态路由，需要将静态路由 errorRouter 中path: "/:pathMatch(.*)*" 注释掉，否则动态路由会找不到
 */

import Layout from "@/layout/index.vue";
import ParentView from "@/layout/components/ParentView/index.vue";

/**
 * LayoutRouter[布局路由]
 */
export const layoutRouter = [
  {
    path: "/",
    component: Layout,
    redirect: "/dashboard",
    children: [
      {
        path: "dashboard",
        name: "Dashboard",
        component: () => import("@/views/dashboard/index.vue"),
        meta: { title: "主页", icon: "index", affix: true, noCache: true }
      },
      {
        path: "user/center",
        name: "UserCenter",
        hidden: true,
        component: () => import("@/views/system/user/center.vue"),
        meta: { title: "个人中心", icon: "index", noCache: true }
      }
    ]
  },
  {
    path: "/example1",
    component: Layout,
    redirect: "noRedirect",
    meta: { title: "测试路由", icon: "menu", noCache: true },
    children: [
      {
        path: "cache",
        name: "Cache",
        component: () => import("@/views/example/cache/index.vue"),
        meta: { title: "缓存路由", icon: "index", noCache: false }
      },
      {
        path: "noCache",
        name: "NoCache",
        component: () => import("@/views/example/no-cache/index.vue"),
        meta: { title: "非缓存路由", icon: "index", noCache: true }
      }
    ]
  },
  {
    path: "/example2",
    component: Layout,
    redirect: "noRedirect",
    meta: { title: "测试菜单", icon: "menu", noCache: true },
    children: [
      {
        path: "menu1",
        name: "Example2Menu1",
        component: () => import("@/views/example/menu1/index.vue"),
        meta: { title: "测试二级菜单", icon: "index", noCache: true }
      },
      {
        path: "menu2",
        component: ParentView,
        redirect: "noRedirect",
        meta: { title: "测试三级菜单", icon: "index", noCache: true },
        children: [
          {
            path: "menu2/menu2-1",
            name: "Example2Menu2-1",
            component: () => import("@/views/example/menu2/menu2-1/index.vue"),
            meta: { title: "测试三级菜单1", icon: "index", noCache: true }
          },
          {
            path: "menu2/menu2-2",
            name: "Example2Menu2-2",
            component: () => import("@/views/example/menu2/menu2-2/index.vue"),
            meta: { title: "测试三级菜单2", icon: "index", noCache: false }
          }
        ]
      }
    ]
  },
  {
    path: "/example3",
    component: Layout,
    redirect: "noRedirect",
    alwaysShow: true,
    meta: {
      title: "测试只有一个子菜单时是否会折叠",
      icon: "menu",
      noCache: true
    },
    children: [
      {
        path: "menu1",
        name: "Example3Menu1",
        component: () => import("@/views/example/menu1/index.vue"),
        meta: { title: "测试", icon: "index", noCache: true }
      }
    ]
  },
  {
    path: "/example4",
    component: Layout,
    redirect: "noRedirect",
    alwaysShow: true,
    meta: {
      title: "测试不显示面包屑",
      icon: "menu",
      noCache: true
    },
    children: [
      {
        path: "menu1",
        name: "Example4Menu1",
        component: () => import("@/views/example/menu1/index.vue"),
        meta: { title: "测试", icon: "index", noCache: true, breadcrumb: false }
      }
    ]
  },
  // 采用动态菜单实现，静态菜单实现外链会加入到路由中，标记为不合法路由
  // {
  //   path: "http://www.baidu.com",
  //   meta: {
  //     title: "外部链接",
  //     icon: "menu"
  //   }
  // },
  {
    path: "/redirect",
    component: Layout,
    hidden: true,
    children: [
      {
        path: "/redirect/:path*",
        component: () => import("@/views/features/redirect.vue")
      }
    ]
  }
];

/**
 * staticRouter[静态路由]
 */
export const staticRouter = [
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/login")
  }
];

/**
 * errorRouter (错误页面路由)
 */
export const errorRouter = [
  {
    path: "/403",
    name: "403",
    component: () => import("@/views/features/403.vue")
  },
  {
    path: "/404",
    name: "404",
    component: () => import("@/views/features/404.vue")
  },
  {
    path: "/500",
    name: "500",
    component: () => import("@/views/features/500.vue")
  }
  // 找不到path将跳转404页面
  // {
  //   path: "/:pathMatch(.*)*",
  //   component: () => import("@/views/features/404.vue")
  // }
];

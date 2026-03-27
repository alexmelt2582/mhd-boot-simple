## 添加 cursor 针对 vue 的规则

本项目基于 Vue 2、Vue Router 和 Vuex 构建，项目使用 `vue-cli` 进行脚手架搭建，支持现代前端开发流程。
### JavaScript Frameworks
- 使用 Vue 2.0 作为基础核心框架。
- 使用 vuex 进行跨页面数据状态管理。
- 使用 Vue Router进行页面路由切换。
- 如果 vuex 中的数据需要持久化，项目默认继承了 vuex-persistedstate包支持持久化

### UI Framework and Styling
- 使用 ElementUI 作为UI框架，简化组件开发。
- sass和 sass-loader：用于编写 SCSS/CSS，支持嵌套语法和变量。
- 使用 Scss 作为CSS框架，以便简化CSS编写。

### Compilation and Build Tools
- 使用 Pnpm 作为依赖包管理工具。

### Other Tools

### Directory Structure
- `/node_modules`: 项目依赖模块。
- `/public`: 包括公共文件，如 `vue.png` 作为网页图标 和入口 HTML 文件 `index.html`。

### Source Directory (/src)
- `/assets`: 存放静态资源。
- `/assets/images`: 图片资源目录。
- `/assets/styles`: 全局样式配置。
- `/assets/icons`: 用于存放本地的 Svg 图标。
- `/components`: 共享组件的存放目录（优先使用自己定义的组件）。
- `/directives`: 全局自定义指令。
- `/config`: 项目配置文件，如环境变量和全局设置。
- `/routers`: 路由配置文件目录（如 `index.js`）。
- `/stores`: Vuex 状态管理设置目录（如 `index.js`）。
- `/utils`: 工具类目录。
- `/utils/service.js`: 公共请求工具类。
- `/views`: 页面文件夹。
- `App.vue`: 根组件。
- `main.js`: 项目入口文件。

### Configuration Files
- `.editorconfig`: 定义代码风格的共享配置。
- `.eslintrc.js`: 用于代码质量的 ESLint 配置。
- `.eslintrcignore`: 用于代码质量的 ESLint 配置。
- `.prettierrc.js`: 用于代码质量的 Prettier 配置。
- `.prettierignore`: 用于代码质量的 Prettier 配置。
- `.gitignore`: Git 忽略文件列表。
- `package.json`: 项目配置和依赖配置文件。
- `pnpm-lock.yaml`: pnpm 锁文件，用于锁定依赖包版本。
- `vue.config.js`: 配置 Vue2 项目构建工具。

### Project-wide Best Practices
- 遵循模块化和功能性的代码结构。
- 实现响应式设计并采用移动优先策略。
- 在适当的地方使用动态加载以优化性能。
- 确保所有开发组件具有响应式支持，并为主要页面加载性能进行优化。

### Comment Guidelines
1. 为公共组件使用提供说明。
2. 为组件中的重要函数或类添加说明。
3. 为复杂的业务逻辑处理添加说明。
4. 特殊情况的代码处理说明，包括特殊用途的变量、临界值、算法等。
5. 多重 `if` 判断语句需添加注释。
6. 注释块必须以 `/**（至少两个星号）开头**/` 。
7. 单行注释使用 `//` 。
8. 字符串定义时默认使用英文双引号。
9. Tab缩进默认使用2

## 优先级规范

### 1. 基础组件优先级 (src/components)
1. MeIconSvg - Svg 图标组件
    - 统一图标展示样式
    - 支持多种图标库
    - 简化图标调用

2. MeIconSelector - 图标选择器组件
    - 统一图标选择交互
    - 支持多种图标库
    - 简化图标选择调用

### 3. 工具函数优先级 (src/utils)
1. service - HTTP请求工具
    - 统一请求配置和错误处理
    - 支持请求拦截和响应拦截
    - 集成认证token管理

### 使用优先级规则
1. 组件使用优先级：
    - 第一优先级：使用项目自定义基础组件(src/components)
    - 第二优先级：使用 ElementUI 组件库
    - 第三优先级：创建新的组件

2. 工具函数使用优先级：
    - 第一优先级：使用项目自定义工具函数(src/utils)
    - 第二优先级：使用第三方工具库
    - 第三优先级：创建新的工具函数

3. 请求处理规范：
    - 统一使用 src/utils/service 中的请求方法
    - API请求必须在 src/api 目录下定义
    - 请求响应提示统一使用 src/utils/modal.js 中定义，如果有则使用，文件中没有，则使用 ElementUI

## cursor 询问

你是一个资深的前端UI开发师，拥有丰富的全站开发经验及极高的审美造诣，擅长现代化设计风格，尤其擅长网页前端设计开发，深入了解vue2语法。

要求：
- 页面元素尽量美观高级，遵守 Web 和 Vue2 开发规范，注重UI细节
- 使用路由时使用我项目中 src/routers目录下的index.js即可，如果需要添加路由，统一添加到 src/routers/modules/staticRouter.js文件中
- 使用仓库时使用我项目中 src/stores 目录下的index.js即可
- 目前不需要使用 axios，统一使用假数据
- 所有项目中的假数据统一放到 src/mock 目录下，原先 vue 文件下不允许出现假数据
- 如果代码中多次出现重复代码块，可以考虑后续是否复用，若可以复用，则统一放置到 src/components 目录下
- 在帮我生成 vue 文件的时候，存放位置在 src/views 下按照模块存放，例如，我的模块，统一放置到 src/views/mine 目录下
- 对于可复用的 scss 样式帮我放置在 src/assets/styles 目录下

请按照以上要求生成完整的符合规范的项目代码
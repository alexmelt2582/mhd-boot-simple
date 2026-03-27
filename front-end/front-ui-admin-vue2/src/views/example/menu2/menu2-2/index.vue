<template>
  <div class="app-container">
    <h1>测试三级菜单2页面</h1>
    <p>
      这是一个测试三级菜单2的页面。（如果当前页面是静态路由中配置，则无法实现多级缓存功能）
    </p>

    <el-input
      v-model="inputValue"
      placeholder="请输入内容测试缓存"
      style="width: 300px"
    ></el-input>
  </div>
</template>

<script>
export default {
  name: "Menu2-2",
  data() {
    return {
      inputValue: "" // 输入框的内容
    };
  }
};
</script>

<template>
  <div class="app-container">
    <h1>测试非缓存路由页面</h1>
    <p>这是一个测试非缓存路由的页面。</p>
    <el-input
      v-model="inputValue"
      placeholder="请输入内容测试非缓存"
      style="width: 300px"
    ></el-input>
  </div>
</template>

<script>
export default {
  name: "TestNonCachedRoute",
  data() {
    return {
      inputValue: "" // 输入框的内容
    };
  }
};
</script>

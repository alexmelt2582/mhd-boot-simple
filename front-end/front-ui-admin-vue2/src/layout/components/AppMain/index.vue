<template>
  <section class="app-main">
    <!--
    out-in：表示当前元素先进行过渡离开，完成后新元素再进行过渡进入。这种方式确保在旧元素完全离开之前，新元素不会开始进入，这样可以避免新旧元素同时显示的情况。
    in-out：表示新元素先进行过渡进入，完成后当前元素再进行过渡离开。这种方式允许新元素先开始进入，旧元素在新元素进入后再开始离开。
    -->
    <transition name="fade-transform" mode="out-in">
      <keep-alive :include="cachedViews">
        <router-view :key="key" />
      </keep-alive>
    </transition>
    <el-backtop :bottom="50" :right="40"
      ><i class="el-icon-caret-top"
    /></el-backtop>
    <div v-if="showFooter" id="el-main-footer">
      <span v-html="footerTxt" />
      <span v-if="caseNumber"> ⋅ </span>
      <a href="https://beian.miit.gov.cn/#/Integrated/index" target="_blank">{{
        caseNumber
      }}</a>
    </div>
  </section>
</template>

<script>
export default {
  name: "AppMain",
  computed: {
    cachedViews() {
      return this.$store.state.tagsView.cachedViews;
    },
    key() {
      return this.$route.path;
    },
    showFooter() {
      return this.$store.state.settings.settingOptions.showFooter;
    }
  },
  data() {
    return {
      footerTxt:
        '© 2025 xxx <a href="http://www.apache.org/licenses/LICENSE-2.0" target="_blank">Apache License 2.0</a>',
      caseNumber: "粤ICP备2025011234号-1"
    };
  }
};
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.module";

.app-main {
  /* 50= navbar  50  */
  min-height: calc(100vh - #{$headerHeight});
  width: 100%;
  position: relative;
  overflow: hidden;
}

.fixed-header + .app-main {
  padding-top: $headerHeight;
}

.hasTagsView {
  .app-main {
    /* 84 = navbar + tags-view = 50 + 34 */
    min-height: calc(100vh - #{$headerHeight} - #{$tagsHeight});
  }

  .fixed-header + .app-main {
    padding-top: $headerHeight + $tagsHeight;
  }
}
</style>

<style lang="scss">
// fix css style bug in open el-dialog
.el-popup-parent--hidden {
  .fixed-header {
    padding-right: 15px;
  }
}
</style>

<template>
  <div :class="classObj" class="app-wrapper">
    <div
      v-if="device === 'mobile' && sidebar.opened"
      class="drawer-bg"
      @click="handleClickOutside"
    />
    <sidebar class="sidebar-container" />
    <div :class="{ hasTagsView: showTags }" class="main-container">
      <div :class="{ 'fixed-header': fixedHeader }">
        <navbar />
        <tags-view v-if="showTags" />
      </div>
      <app-main />
      <!--      <right-panel v-if="showSettings">-->
      <!--        <settings />-->
      <!--      </right-panel>-->
    </div>
    <!--  防止刷新后主题丢失  -->
    <!--    <Theme v-show="false" ref="theme" />-->
  </div>
</template>

<script>
import { mapState } from "vuex";
import Sidebar from "@/layout/components/Sidebar/index.vue";
import Navbar from "@/layout/components/NavBar/index.vue";
import TagsView from "@/layout/components/TagsView/index.vue";
import AppMain from "@/layout/components/AppMain/index.vue";
import ResizeMixin from "./mixin/ResizeHandler";

export default {
  name: "Layout",
  components: { Sidebar, Navbar, TagsView, AppMain },
  mixins: [ResizeMixin],
  computed: {
    ...mapState({
      device: state => state.settings.device,
      sidebar: state => state.settings.sidebar,
      showSettings: state => state.settings.settingOptions.showSettings,
      fixedHeader: state => state.settings.settingOptions.fixedHeader,
      showTags: state => state.settings.settingOptions.showTags
    }),
    classObj() {
      return {
        hideSidebar: !this.sidebar.opened,
        openSidebar: this.sidebar.opened,
        mobile: this.device === "mobile"
      };
    }
  },
  methods: {
    handleClickOutside() {
      this.$store.dispatch("settings/closeSideBar");
    }
  }
};
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.module";

.app-wrapper {
  position: relative;
  height: 100%;
  width: 100%;

  &.mobile.openSidebar {
    position: fixed;
    top: 0;
  }
}

.drawer-bg {
  background: #000;
  opacity: 0.3;
  width: 100%;
  top: 0;
  height: 100%;
  position: absolute;
  z-index: 999;
}

.fixed-header {
  position: fixed;
  top: 0;
  right: 0;
  z-index: 9;
  width: calc(100% - #{$sideBarWidth});
  transition: width 0.28s;
  padding: 0;
}

.hideSidebar .fixed-header {
  width: calc(100% - #{$sideBarCollapseWidth});
}

.mobile .fixed-header {
  width: 100%;
}
</style>

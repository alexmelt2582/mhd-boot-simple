<template>
  <div class="navbar">
    <hamburger
      id="hamburger-container"
      :is-active="isOpen"
      class="hamburger-container"
      @toggleClick="toggleSideBar"
    />
    <breadcrumb
      v-if="showBreadcrumb"
      id="breadcrumb-container"
      class="breadcrumb-container"
    />
    <div class="right-menu">
      <template v-if="device !== 'mobile'">
        <el-tooltip content="全屏缩放" effect="dark" placement="bottom">
          <screenfull id="screenfull" class="right-menu-item hover-effect" />
        </el-tooltip>
        <el-tooltip content="布局设置" effect="dark" placement="bottom">
          <size-select id="size-select" class="right-menu-item hover-effect" />
        </el-tooltip>
      </template>
      <el-dropdown
        class="avatar-container right-menu-item hover-effect"
        trigger="click"
      >
        <div class="avatar-wrapper">
          <img
            :src="attachImageUrl(userInfo.avatar)"
            @error="attachImageUrlError"
            class="user-avatar"
            alt="头像"
          />
          <!--          <span class="user-nickname">{{ userInfo.username }}</span>-->
          <i class="el-icon-caret-bottom" />
        </div>
        <template #dropdown>
          <el-dropdown-menu>
<!--            <span style="display: block" @click="showSettings = true">-->
<!--              <el-dropdown-item> 布局设置 </el-dropdown-item>-->
<!--            </span>-->
            <router-link to="/user/center">
              <el-dropdown-item> 个人中心</el-dropdown-item>
            </router-link>
            <span style="display: block" @click="handleLogout">
              <el-dropdown-item divided> 退出登录 </el-dropdown-item>
            </span>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script>
import Hamburger from "./hamburger";
import Breadcrumb from "./breadcrumb";
import Screenfull from "./screenfull";
import SizeSelect from "./sizeSelect";
import imgMixin from "@/mixins/img";
import { mapState } from "vuex";

export default {
  name: "Navbar",
  components: {
    Hamburger,
    Breadcrumb,
    Screenfull,
    SizeSelect
  },
  mixins: [imgMixin],
  data() {
    return {
      // Avatar: Avatar,
      dialogVisible: false
    };
  },
  computed: {
    ...mapState("user", ["userInfo"]),
    isOpen() {
      return this.$store.state.settings.sidebar.opened;
    },
    showBreadcrumb() {
      return this.$store.state.settings.settingOptions.showBreadcrumb;
    },
    device() {
      return this.$store.state.settings.device;
    },
    showSettings: {
      get() {
        return this.$store.state.settings.settingOptions.showSettings;
      },
      set(val) {
        this.$store.dispatch("settings/changeSetting", {
          key: "showSettings",
          value: val
        });
      }
    }
  },
  methods: {
    toggleSideBar() {
      this.$store.dispatch("settings/toggleSideBar");
    },
    handleLogout() {
      this.$confirm("确定注销并退出系统吗？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(() => {
        this.$store.dispatch("user/HandleLogout").then(() => {
          setTimeout(() => {
            location.reload();
          }, 3000);
        });
      });
    }
  }
};
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.module";

.navbar {
  height: $headerHeight;
  overflow: hidden;
  position: relative;
  background: $headerBackgroundColor;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);

  .hamburger-container {
    line-height: $headerHeight;
    height: 100%;
    float: left;
    cursor: pointer;
    transition: background 0.3s;
    -webkit-tap-highlight-color: transparent;

    &:hover {
      background: rgba(0, 0, 0, 0.025);
    }
  }

  .breadcrumb-container {
    float: left;
  }

  .right-menu {
    float: right;
    height: 100%;
    line-height: $headerHeight;

    &:focus {
      outline: none;
    }

    .right-menu-item {
      display: inline-block;
      padding: 0 8px;
      height: 100%;
      font-size: 18px;
      color: #5a5e66;
      vertical-align: text-bottom;

      &.hover-effect {
        cursor: pointer;
        transition: background 0.3s;

        &:hover {
          background: rgba(0, 0, 0, 0.025);
        }
      }
    }

    .avatar-container {
      margin-right: 30px;

      .avatar-wrapper {
        margin-top: 5px;
        position: relative;

        .user-avatar {
          cursor: pointer;
          width: 40px;
          height: 40px;
          border-radius: 10px;
        }

        .user-nickname {
          margin-left: 5px;
          font-size: 14px;
        }

        .el-icon-caret-bottom {
          cursor: pointer;
          position: absolute;
          right: -20px;
          top: 25px;
          font-size: 12px;
        }
      }
    }
  }
}
</style>

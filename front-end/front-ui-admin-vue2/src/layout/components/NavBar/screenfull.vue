<template>
  <div>
    <me-icon-svg
      :name="isFullscreen ? 'exit-fullscreen' : 'fullscreen'"
      @click="clickFull"
    />
  </div>
</template>

<script>
import screenfull from "screenfull";
import { meMsgWarning } from "@/utils/modal";

export default {
  name: "screenFull",
  data() {
    return {
      isFullscreen: false
    };
  },
  methods: {
    clickFull() {
      if (screenfull.isEnabled) {
        this.isFullscreen = !this.isFullscreen;
        screenfull.toggle();
      } else {
        meMsgWarning({
          message: "您的浏览器不支持全屏"
        });
        return false;
      }
    }
  }
};
</script>

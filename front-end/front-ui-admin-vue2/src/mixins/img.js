import defaultImage from "@/assets/images/default/default_avatar.png";
import { normalizeUrl } from "@/utils/url";
import { isExternal } from "@/utils/validate";
import { getBaseURL } from "@/utils/service";

const imgMixin = {
  data() {
    return {
      defaultImage: defaultImage
    };
  },
  methods: {
    attachImageUrl(url) {
      if (!url) {
        return "";
      }
      if (isExternal(url) || url.startsWith("data:")) {
        return url;
      }
      return normalizeUrl(getBaseURL(), url);
    },
    async attachImageUrlError(event) {
      let base64Image;
      if (this.defaultImage.startsWith("data:")) {
        base64Image = this.defaultImage;
      } else {
        try {
          base64Image = await this.convertImageToBase64(this.defaultImage);
        } catch (error) {
          console.error("convertImageToBase64 error", error);
          // 如果转换失败，使用原始的默认图片路径
          base64Image = this.defaultImage;
        }
      }
      event.target.src = base64Image;
    },
    // 将 图片转化为 base64
    async convertImageToBase64(url) {
      if (!url) {
        return "";
      }
      try {
        const response = await fetch(url);
        if (!response.ok) {
          throw new Error(`HTTP error! status: ${response.status}`);
        }
        const blob = await response.blob();
        return new Promise((resolve, reject) => {
          const reader = new FileReader();
          reader.onloadend = () => resolve(reader.result);
          reader.onerror = () => reject(new Error("FileReader error"));
          reader.readAsDataURL(blob);
        });
      } catch (error) {
        console.error("convertImageToBase64 error:", error);
        throw error;
      }
    }
  }
};

export default imgMixin;

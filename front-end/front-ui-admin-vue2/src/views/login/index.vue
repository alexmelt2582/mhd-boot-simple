<template>
  <div
    class="
      absolute
      w-full
      h-full
      flex
      items-center
      justify-center
      bg-cover bg-no-repeat bg-center
    "
    :style="{
      backgroundImage:
        'url(' + require('@/assets/images/login/login.jpeg') + ')'
    }"
  >
    <!--auto-complete="off" 关闭客户端的自动完成功能，例如，提示原先保存信息等-->
    <el-form
      ref="loginForm"
      :model="loginForm"
      :rules="loginRules"
      label-position="left"
      label-width="0px"
      class="me-login-form"
    >
      <h3 class="title">
        {{ title }}
      </h3>
      <el-form-item prop="username">
        <el-input
          v-model.trim="loginForm.username"
          type="text"
          auto-complete="off"
          placeholder="请输入用户名"
        >
          <template #prefix>
            <me-icon-svg name="user" class="el-input__icon input-icon" />
          </template>
        </el-input>
      </el-form-item>
      <el-form-item prop="password">
        <el-input
          v-model.trim="loginForm.password"
          type="password"
          auto-complete="off"
          placeholder="密码"
          @keyup.enter.native="handleLogin"
        >
          <template #prefix>
            <me-icon-svg name="password" class="el-input__icon input-icon" />
          </template>
        </el-input>
      </el-form-item>
      <el-form-item prop="code">
        <el-input
          v-model.trim="loginForm.code"
          auto-complete="off"
          placeholder="验证码"
          style="width: 63%"
          @keyup.enter.native="handleLogin"
        >
          <template #prefix>
            <me-icon-svg name="validCode" class="el-input__icon input-icon" />
          </template>
        </el-input>
        <div class="login-code">
          <img :src="codeUrl" alt="验证码" @click="getCode" />
        </div>
      </el-form-item>
      <el-checkbox v-model="loginForm.rememberMe" style="margin: 0 0 25px 0">
        记住我
      </el-checkbox>
      <el-form-item style="width: 100%">
        <el-button
          :loading="loading"
          size="medium"
          type="primary"
          style="width: 100%"
          @click.native.prevent="handleLogin"
        >
          <span v-if="!loading">登 录</span>
          <span v-else>登 录 中...</span>
        </el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
import defaultSettings from "@/settings";
import { meMsgSuccess } from "@/utils/modal";
import { getCodeImg } from "@/api/login/login";
import { passwordValidator, usernameValidator } from "@/enums/validator";

export default {
  name: "Login",
  data() {
    return {
      title: defaultSettings.title,
      codeUrl: undefined,
      loading: false,
      loginForm: {
        username: undefined,
        password: undefined,
        rememberMe: false,
        code: undefined,
        uuid: undefined
      },
      loginRules: {
        username: [{ validator: usernameValidator, trigger: "blur" }],
        password: [{ validator: passwordValidator, trigger: "blur" }],
        code: [{ required: true, trigger: "blur", message: "验证码不能为空" }]
      }
    };
  },
  mounted() {
    // 获取验证码
    this.getCode();
  },
  methods: {
    getCode() {
      const that = this;
      getCodeImg().then(res => {
        that.codeUrl = res.data.img;
        that.loginForm.uuid = res.data.uuid;
      });
    },
    handleLogin() {
      const that = this;
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          this.loading = true;
          const user = {
            username: that.loginForm.username,
            password: that.loginForm.password,
            code: that.loginForm.code,
            uuid: that.loginForm.uuid
          };
          try {
            that.$store
              .dispatch("user/HandleLogin", user, that.loginForm.rememberMe)
              .then(() => {
                meMsgSuccess({
                  message: "登录成功"
                });
                that.loading = false;
                that.$router.push({ path: "/" });
              });
          } catch (e) {
            that.getCode();
          } finally {
            that.loading = false;
          }
        }
      });
    }
  }
};
</script>

<style lang="scss" scoped>
$me-var-loginInputHeight: 40px;
.me-login-form {
  width: 385px;
  padding: 25px 25px 5px 25px;
  background: rgba(255, 255, 255, 0.5);
  border-radius: 5px;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);

  .title {
    margin: 0 auto 30px auto;
    text-align: center;
    color: #707070;
  }

  ::v-deep .el-input__inner {
    height: $me-var-loginInputHeight;
    line-height: $me-var-loginInputHeight;
  }

  .login-code {
    width: 35%;
    display: inline-block;
    height: $me-var-loginInputHeight;
    float: right;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      cursor: pointer;
      vertical-align: middle;
    }
  }
}
</style>

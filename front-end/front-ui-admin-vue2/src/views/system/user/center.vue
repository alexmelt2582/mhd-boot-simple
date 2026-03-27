<template>
  <div class="app-container">
    <el-row :gutter="20">
      <el-col
        :xs="24"
        :sm="24"
        :md="8"
        :lg="6"
        :xl="5"
        style="margin-bottom: 10px"
      >
        <el-card>
          <div slot="header">
            <span>个人信息</span>
          </div>
          <div style="text-align: center">
            <img
              :src="attachImageUrl(userInfo.avatar)"
              class="avatar"
              alt=""
              title="点击上传头像"
              @click="handleUploadAvatar"
            />
          </div>
          <ul class="user-info">
            <li>
              <me-icon-svg name="login" />
              登录账号
              <div class="user-right">
                {{ userInfo.username }}
              </div>
            </li>
            <li>
              <me-icon-svg name="user1" />
              用户昵称
              <div class="user-right">
                {{ userInfo.nickName }}
              </div>
            </li>
            <li>
              <me-icon-svg name="phone" />
              手机号码
              <div class="user-right">
                {{ userInfo.mobile }}
              </div>
            </li>
            <li>
              <me-icon-svg name="anq" />
              安全设置
              <div class="user-right">
                <a @click="editPassFormOpen = true">修改密码</a>
              </div>
            </li>
          </ul>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="24" :md="16" :lg="18" :xl="19">
        <el-card>
          <el-tabs v-model="activeName">
            <el-tab-pane label="用户资料" name="first">
              <el-form
                ref="formRef"
                :model="form"
                :rules="rules"
                style="margin-top: 10px"
                label-width="65px"
              >
                <el-form-item label="昵称" prop="nickName">
                  <el-input v-model="form.nickName" style="width: 35%" />
                  <span style="color: #c0c0c0; margin-left: 10px"
                    >用户昵称不作为登录使用</span
                  >
                </el-form-item>
                <el-form-item label="手机号" prop="mobile">
                  <el-input v-model="form.mobile" style="width: 35%" />
                  <span style="color: #c0c0c0; margin-left: 10px"
                    >手机号码不能重复</span
                  >
                </el-form-item>
                <el-form-item label="性别">
                  <el-radio-group v-model="form.gender" style="width: 178px">
                    <el-radio :label="0">男</el-radio>
                    <el-radio :label="1">女</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item label="">
                  <el-button
                    :loading="saveLoading"
                    type="primary"
                    @click="handleSubmit"
                    >保存配置
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
    <me-edit-form
      title="修改密码"
      :edit-form-ref="editPassFormRef"
      :open.sync="editPassFormOpen"
      :edit-config="editPassConfig"
      :edit-form-rules="editPassRule"
      :edit-form-data="editPassForm"
      @handleEdit="handlePassSubmit"
      @handleReset="handlePassReset"
    />
    <el-dialog
      v-if="avatarOpen"
      title="头像上传"
      :visible.sync="avatarOpen"
      width="800px"
      :append-to-body="true"
      :before-close="handleAvatarClose"
    >
      <me-cover-image
        :custom-options="{
          fixedBox: true
        }"
        :initial-img="
          avatarForm.avatar ? attachImageUrl(avatarForm.avatar) : ''
        "
        @handleFile="handleAvatarFile"
        @close="handleAvatarClose"
      />
    </el-dialog>
  </div>
</template>

<script>
import imgMixin from "@/mixins/img";
import { updateAvatar, updatePass, updateSystemUser } from "@/api/system/user";
import { meMsgSuccess } from "@/utils/modal";
import {
  passwordValidator,
  phoneValidator,
  usernameValidator
} from "@/enums/validator";

export default {
  name: "SystemUserCenter",
  mixins: [imgMixin],
  mounted() {
    this.init();
  },
  data() {
    const confirmPass = (rule, value, callback) => {
      if (value) {
        if (this.editPassForm.newPass !== value) {
          callback(new Error("两次输入的密码不一致"));
        } else {
          callback();
        }
      } else {
        callback(new Error("请再次输入密码"));
      }
    };
    return {
      // region 编辑表格
      avatarOpen: false,
      defaultAvatarForm: {
        id: undefined,
        avatar: undefined
      },
      avatarForm: {},
      // endregion
      activeName: "first",
      saveLoading: false,
      userInfo: {},
      form: {},
      rules: {
        nickName: [{ validator: usernameValidator, trigger: "blur" }],
        mobile: [{ validator: phoneValidator, trigger: "blur" }]
      },
      editPassFormRef: "editPassFormRef",
      editPassFormOpen: false,
      editPassConfig: [
        { type: "text", label: "旧密码", field: "oldPass", showPassword: true },
        { type: "text", label: "新密码", field: "newPass", showPassword: true },
        {
          type: "text",
          label: "确认密码",
          field: "confirmPass",
          showPassword: true
        }
      ],
      editPassRule: {
        oldPass: [
          { required: true, message: "请输入旧密码", trigger: "blur" },
          {
            validator: passwordValidator,
            trigger: "blur"
          }
        ],
        newPass: [
          { required: true, message: "请输入新密码", trigger: "blur" },
          {
            validator: passwordValidator,
            trigger: "blur"
          }
        ],
        confirmPass: [
          { required: true, message: "请再次输入密码", trigger: "blur" },
          { validator: confirmPass, trigger: "blur" }
        ]
      },
      editPassDefaultForm: {
        id: undefined,
        oldPass: undefined,
        newPass: undefined,
        confirmPass: undefined
      },
      editPassForm: {}
    };
  },
  methods: {
    async init() {
      let res = await this.$store.dispatch("user/getUserInfo");
      this.userInfo = res.data;
      let userInfo = res.data;
      this.form = {
        id: userInfo.id,
        nickName: userInfo.nickName,
        mobile: userInfo.mobile,
        gender: userInfo.gender
      };
    },
    handleSubmit() {
      const that = this;
      this.$refs.formRef.validate(valid => {
        if (valid) {
          that.saveLoading = true;
          updateSystemUser(this.form)
            .then(() => {
              meMsgSuccess({
                message: "修改成功"
              });
              that.$store.dispatch("user/getUserInfo").then(() => {});
            })
            .finally(() => {
              this.saveLoading = false;
            });
        }
      });
    },
    handlePassSubmit(formRef) {
      const that = this;
      formRef.validate(valid => {
        if (valid) {
          // 提交
          const formData = new FormData();
          formData.append("oldPass", this.editPassForm.oldPass);
          formData.append("newPass", this.editPassForm.newPass);
          updatePass(formData)
            .then(() => {
              meMsgSuccess({
                message: "密码修改成功，请重新登录"
              });
              setTimeout(() => {
                that.$store.dispatch("user/HandleLogout").then(() => {
                  location.reload();
                });
              }, 1500);
            })
            .finally(() => {
              that.editPassFormOpen = false;
            });
        }
      });
    },
    handlePassReset(formRef) {
      this.editPassFormOpen = false;
      formRef.resetFields();
      formRef.clearValidate();
      this.resetEditPassForm();
    },
    resetEditPassForm() {
      this.editPassForm = JSON.parse(JSON.stringify(this.editPassDefaultForm));
    },
    handleUploadAvatar() {
      this.avatarForm.id = this.userInfo.id;
      this.avatarForm.avatar = this.userInfo.avatar;
      this.avatarOpen = true;
    },
    avatarReset() {
      this.avatarForm = JSON.parse(JSON.stringify(this.defaultAvatarForm));
    },
    async handleAvatarFile(blob) {
      const that = this;
      const formData = new FormData();
      formData.append("file", blob, "artist.jpg");
      formData.append("id", this.avatarForm.id);
      updateAvatar(formData).then(() => {
        meMsgSuccess({
          message: "上传成功"
        });
        that.avatarReset();
      });
    },
    handleAvatarClose() {
      this.avatarOpen = false;
      this.avatarReset();
    }
  }
};
</script>

<style lang="scss" scoped>
.avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
}

.user-info {
  padding-left: 0;
  list-style: none;

  li {
    border-bottom: 1px solid #f0f3f4;
    padding: 11px 0;
    font-size: 13px;
  }

  .user-right {
    float: right;

    a {
      color: #317ef3;
    }
  }
}
</style>

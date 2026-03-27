<template>
  <div class="app-container">
    <me-search-form
      :show-search="showSearch"
      :search-params="searchParams"
      :search-config="searchConfig"
      @handleSearch="handleSearch"
      @handleReset="handleResetSearch"
    />
    <me-crud-button
      :show-search.sync="showSearch"
      :selections.sync="selections"
      @refresh="getList"
      @add="handleAdd"
      @update="handleUpdate"
      @delete="handleDelete"
    >
      <el-button
        type="primary"
        icon="el-icon-refresh-left"
        :disabled="selections.length === 0"
        @click="resetPwd(selections)"
        >重置密码
      </el-button>
    </me-crud-button>
    <me-edit-form
      :title="editTitle"
      :open.sync="editOpen"
      :edit-config="editConfig"
      :edit-form-data="editForm"
      :edit-form-rules="editRules"
      :edit-form-ref="editFormRef"
      @handleEdit="submitForm"
      @handleReset="handleResetEdit"
    />
    <me-table
      :loading="loading"
      row-key="id"
      :showSelection="true"
      :table-data="tableData"
      :table-columns="tableColumns"
      @handleSelectChange="handleSelectionChange"
    >
      <template #gender>
        <el-table-column prop="gender" label="性别" width="80">
          <template v-slot="scope">
            <span v-if="scope.row.gender === 0">男</span>
            <span v-else-if="scope.row.gender === 1">女</span>
          </template>
        </el-table-column>
      </template>
      <template #status>
        <el-table-column prop="status" label="状态" width="80">
          <template v-slot="scope">
            <el-switch
              v-model="scope.row.status"
              :active-value="0"
              :inactive-value="1"
              @change="handleStatusChange(scope.row)"
            />
          </template>
        </el-table-column>
      </template>
      <template #operate>
        <el-table-column
          label="操作"
          fixed="right"
          width="180"
          align="center"
          class-name="small-padding fixed-width"
        >
          <template v-slot="scope">
            <el-button
              type="text"
              icon="el-icon-document-copy"
              @click="handleCopy(scope.row)"
              >复制
            </el-button>
            <el-button
              type="text"
              icon="el-icon-edit"
              @click="handleUpdate(scope.row)"
              >修改
            </el-button>
            <el-button
              type="text"
              icon="el-icon-delete"
              @click="handleDelete(scope.row)"
              >删除
            </el-button>
          </template>
        </el-table-column>
      </template>
    </me-table>
    <me-pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNo"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />
  </div>
</template>

<script>
import {
  addSystemUser,
  changeUserStatus,
  delSystemUser,
  getSystemUser,
  pageSystemUser,
  resetPwd,
  updateSystemUser
} from "@/api/system/user";
import { meMsgError, meMsgSuccess } from "@/utils/modal";
import utilMixin from "@/mixins/util";
import { listAllSystemRole } from "@/api/system/role";

export default {
  name: "SystemUser",
  mixins: [utilMixin],
  data() {
    const statusEnum = [
      { label: "开启", value: 0 },
      { label: "关闭", value: 1 }
    ];
    const genderEnum = [
      { label: "男", value: 0 },
      { label: "女", value: 1 }
    ];
    return {
      // region 枚举以及其他变量
      statusEnum,
      genderEnum,
      roleEnum: [],
      // endregion
      // region 搜索工具栏
      showSearch: true,
      searchParams: {
        username: undefined,
        nickName: undefined,
        status: undefined
      },
      searchConfig: [
        { type: "text", label: "用户账号", field: "username" },
        { type: "text", label: "用户昵称", field: "nickName" },
        {
          type: "select",
          label: "用户状态",
          field: "status",
          options: statusEnum
        }
      ],
      sortingFields: ["id:desc"],
      queryParams: {
        pageNo: 1,
        pageSize: 10
      },
      // endregion
      // region 编辑表格
      editTitle: "", // 编辑表格标题，不能设置为 undefined
      editOpen: false,
      defaultEditForm: {
        id: undefined,
        username: undefined,
        nickName: undefined,
        mobile: undefined,
        email: undefined,
        gender: 0,
        roles: []
      },
      editFormRef: "editFormRef",
      editForm: {},
      editConfig: [
        { type: "text", label: "用户账号", field: "username" },
        { type: "text", label: "用户昵称", field: "nickName" },
        { type: "text", label: "电话", field: "mobile" },
        { type: "text", label: "邮箱", field: "email" },
        { type: "radio", label: "性别", field: "gender", options: genderEnum },
        {
          type: "select",
          multiple: true,
          label: "角色",
          field: "roles",
          options: []
        }
      ],
      // 表单校验
      editRules: {
        username: [{ required: true, message: "请输入名称", trigger: "blur" }]
      },
      // endregion
      // region 表格渲染
      selections: [], // 多选框
      total: 0, // 总条数
      loading: false, // 遮罩层
      tableData: [], // 表格数据
      tableColumns: [
        { label: "用户账号", prop: "username" },
        { label: "用户昵称", prop: "nickName", minWidth: "120" },
        { label: "用户邮箱", prop: "email", width: "200" },
        { label: "手机号码", prop: "mobile", width: "180" },
        { slot: "gender" },
        { slot: "status" },
        { label: "最后登录IP", prop: "loginIp", width: "150" },
        { prop: "loginTime", label: "登录时间", width: "180" },
        { label: "备注", prop: "remark" },
        { prop: "updateTime", label: "修改时间", width: "180" },
        { prop: "createTime", label: "创建时间", width: "180" },
        { slot: "operate" }
      ]
      // endregion
    };
  },
  mounted() {
    this.init();
  },
  methods: {
    async init() {
      await this.getLoadEnum();
      await this.setEditConfig();
      await this.getList();
    },
    async getLoadEnum() {
      const that = this;
      let res = await listAllSystemRole();
      that.roleEnum = res.data.map(item => ({
        label: item.name,
        value: item.id
      }));
    },
    async setEditConfig() {
      this.editConfig.forEach(config => {
        if (config.field === "roles") {
          config.options = this.roleEnum;
        }
      });
    },
    async getList() {
      const that = this;
      this.loading = true;
      const data = Object.assign(
        { sortingFields: this.sortingFields },
        this.queryParams,
        this.searchParams ? this.searchParams : {}
      );
      pageSystemUser(data)
        .then(res => {
          that.tableData = res.list;
          that.total = res.total;
        })
        .finally(() => {
          that.loading = false;
        });
    },
    handleSearch() {
      this.queryParams.pageNo = 1;
      this.getList();
    },
    handleResetSearch() {
      this.handleSearch();
    },
    reset() {
      this.editForm = JSON.parse(JSON.stringify(this.defaultEditForm));
    },
    submitForm(formRef) {
      const that = this;
      formRef.validate(valid => {
        if (valid) {
          // 过滤 editForm 中无用属性
          // 提交
          if (that.editForm.id !== undefined) {
            updateSystemUser(that.editForm).then(() => {
              meMsgSuccess({
                message: "修改成功"
              });
              that.editOpen = false;
              that.getList();
            });
          } else {
            addSystemUser(that.editForm).then(() => {
              meMsgSuccess({
                message: "添加成功"
              });
              that.editOpen = false;
              that.getList();
            });
          }
        }
      });
    },
    handleResetEdit(formRef) {
      this.editOpen = false;
      formRef.resetFields();
      formRef.clearValidate();
      this.reset();
      this.getList();
    },
    handleAdd() {
      this.reset();
      this.editOpen = true;
      this.editTitle = "添加用户";
    },
    handleUpdate(row) {
      const that = this;
      this.reset();
      getSystemUser(row.id).then(res => {
        that.editForm = res.data;
        that.editOpen = true;
        that.editTitle = "修改用户";
      });
    },
    handleCopy(row) {
      const that = this;
      this.reset();
      getSystemUser(row.id).then(res => {
        that.editForm = res.data;
        that.editForm.id = undefined;
        that.editOpen = true;
        that.editTitle = "复制用户";
      });
    },
    handleDelete(dataList) {
      const that = this;
      const ids = [];
      if (dataList instanceof Array) {
        dataList.forEach(val => {
          ids.push(val.id);
        });
      } else {
        ids.push(dataList.id);
      }
      if (ids.length && ids.includes(this.$store.state.user.userInfo.id)) {
        meMsgError({
          message: "包含当前用户，无法删除"
        });
        return;
      }
      this.$confirm(`确认删除选中的${ids.length}条数据?`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      })
        .then(() => {
          delSystemUser(ids).then(() => {
            meMsgSuccess({
              message: "删除成功"
            });
            that.getList();
          });
        })
        .catch(() => {});
    },
    handleSelectionChange(selection) {
      this.selections = selection;
    },
    handleStatusChange(row) {
      const that = this;
      const text = row.status === 0 ? "启用" : "停用";
      this.$confirm('确认要"' + text + '""' + row.username + '"用户吗?').then(
        () => {
          const formData = new FormData();
          formData.append("id", row.id);
          formData.append("status", row.status);
          changeUserStatus(formData)
            .then(() => {
              meMsgSuccess({
                message: text + "成功"
              });
            })
            .finally(() => {
              that.getList();
            });
        }
      );
    },
    resetPwd(dataList) {
      const ids = [];
      dataList.forEach(data => {
        ids.push(data.id);
      });
      resetPwd(ids).then(() => {
        meMsgSuccess({
          message: "密码重置成功"
        });
      });
    }
  }
};
</script>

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
    />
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
    <me-edit-form
      :title="menuEditTitle"
      :open.sync="menuEditOpen"
      :edit-config="menuEditConfig"
      :edit-form-data="menuEditForm"
      :edit-form-rules="menuEditRules"
      :edit-form-ref="menuEditFormRef"
      @handleEdit="menuSubmitForm"
      @handleReset="menuHandleResetEdit"
    >
      <template #menu>
        <el-col :span="24">
          <el-form-item>
            <el-tree
              v-if="menuTreeShow"
              ref="menuTreeRef"
              :data="menuData"
              show-checkbox
              check-strictly
              node-key="id"
              empty-text="加载中，请稍后"
              :default-checked-keys="menuIds"
              :props="{
                label: 'title',
                children: 'children'
              }"
              @check="menuChange"
            />
          </el-form-item>
        </el-col>
      </template>
    </me-edit-form>
    <me-table
      :loading="loading"
      row-key="id"
      :showSelection="true"
      :table-data="tableData"
      :table-columns="tableColumns"
      @handleSelectChange="handleSelectionChange"
    >
      <template #operate>
        <el-table-column
          label="操作"
          fixed="right"
          align="center"
          class-name="small-padding fixed-width"
        >
          <template v-slot="scope">
            <el-button
              type="text"
              icon="el-icon-circle-check"
              @click="handleMenu(scope.row)"
              >菜单权限
            </el-button>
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
  addSystemRole,
  assignRoleMenu,
  delSystemRole,
  getSystemRole,
  pageSystemRole,
  updateSystemRole
} from "@/api/system/role";
import { meMsgSuccess } from "@/utils/modal";
import utilMixin from "@/mixins/util";
import {
  listAllSystemMenu,
  listSystemMenuByRole,
  listSystemMenuChild
} from "@/api/system/menu";
import { handleTree } from "@/utils/tree";

export default {
  name: "SystemRole",
  mixins: [utilMixin],
  data() {
    return {
      // region 枚举以及其他变量
      // endregion
      // region 搜索工具栏
      showSearch: true,
      searchParams: {
        name: undefined
      },
      searchConfig: [{ type: "text", label: "角色名称", field: "name" }],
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
        name: undefined
      },
      editFormRef: "editFormRef",
      editForm: {},
      editConfig: [{ type: "text", label: "角色名称", field: "name" }],
      // 表单校验
      editRules: {
        name: [{ required: true, message: "请输入角色名称", trigger: "blur" }]
      },
      // endregion
      // region 编辑表格
      menuEditTitle: "分配菜单权限", // 编辑表格标题，不能设置为 undefined
      menuEditOpen: false,
      menuDefaultEditForm: {
        id: undefined,
        name: undefined
      },
      menuEditFormRef: "menuEditFormRef",
      menuEditForm: {},
      menuEditConfig: [{ slot: "menu" }],
      // 表单校验
      menuEditRules: {
        name: [{ required: true, message: "请输入角色名称", trigger: "blur" }]
      },
      menuData: [], // 菜单列表
      menuIds: [], // 默认选中的菜单id
      currentId: undefined, // 角色分配时当前角色id
      menuTreeShow: false,
      // endregion
      // region 表格渲染
      selections: [], // 多选框
      total: 0, // 总条数
      loading: false, // 遮罩层
      tableData: [], // 表格数据
      tableColumns: [
        { prop: "name", label: "角色名称" },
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
      await this.getList();
    },
    async getList() {
      const that = this;
      this.loading = true;
      const data = Object.assign(
        { sortingFields: this.sortingFields },
        this.queryParams,
        this.searchParams ? this.searchParams : {}
      );
      pageSystemRole(data)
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
    handleResetSearch(formRef) {
      this.handleSearch();
    },
    reset() {
      this.editForm = JSON.parse(JSON.stringify(this.defaultEditForm));
    },
    submitForm(formRef) {
      const that = this;
      formRef.validate(valid => {
        if (valid) {
          // 提交
          if (that.editForm.id !== undefined) {
            updateSystemRole(that.editForm).then(res => {
              meMsgSuccess({
                message: "修改成功"
              });
              that.editOpen = false;
              that.getList();
            });
          } else {
            addSystemRole(that.editForm).then(res => {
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
      this.editTitle = "添加角色";
    },
    handleUpdate(row) {
      const that = this;
      this.reset();
      getSystemRole(row.id).then(res => {
        that.editForm = res.data;
        that.editOpen = true;
        that.editTitle = "修改角色";
      });
    },
    handleCopy(row) {
      const that = this;
      this.reset();
      getSystemRole(row.id).then(res => {
        that.editForm = res.data;
        that.editForm.id = undefined;
        that.editOpen = true;
        that.editTitle = "复制角色";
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
      this.$confirm(`确认删除选中的${ids.length}条数据?`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      })
        .then(() => {
          delSystemRole(ids).then(res => {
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
    menuReset() {
      this.menuIds = [];
      this.menuData = [];
      this.menuTreeShow = false;
      this.currentId = undefined;
      if (this.$refs.menuTreeRef) {
        this.$refs.menuTreeRef.setCheckedKeys([]);
      }
    },
    async handleMenu(row) {
      const that = this;
      this.menuReset();
      const roleId = row.id;
      this.currentId = row.id;
      const res = await listAllSystemMenu();
      that.menuData = [];
      that.menuData.push(...handleTree(res.data, "id"));
      const menuRes = await listSystemMenuByRole(roleId);
      this.$nextTick(() => {
        res.data.forEach(item => {
          that.menuIds.push(item.id);
        });
      });
      this.menuEditOpen = true;
      this.menuTreeShow = true;
    },
    menuChange(menu) {
      const that = this;
      // 获取该节点下的所有子节点，包含自身
      listSystemMenuChild(menu.id).then(res => {
        // 判断是否在 menuIds 中，如果存在则删除，否则添加
        const resIds = res.data.map(item => item.id);
        if (this.menuIds.indexOf(menu.id) !== -1) {
          for (let i = 0; i < resIds.length; i++) {
            const index = this.menuIds.indexOf(resIds[i]);
            if (index !== -1) {
              this.menuIds.splice(index, 1);
            }
          }
        } else {
          for (let i = 0; i < resIds.length; i++) {
            const index = this.menuIds.indexOf(resIds[i]);
            if (index === -1) {
              this.menuIds.push(resIds[i]);
            }
          }
        }
        this.$refs.menuTreeRef.setCheckedKeys(this.menuIds);
      });
    },
    menuSubmitForm(formRef) {
      const that = this;
      formRef.validate(valid => {
        if (valid) {
          const data = {
            id: this.currentId,
            menuIds: [...this.menuIds]
          };
          assignRoleMenu(data)
            .then(res => {
              meMsgSuccess({
                message: "菜单分配成功"
              });
            })
            .finally(() => {
              that.menuEditOpen = false;
            });
        }
      });
    },
    menuHandleResetEdit(formRef) {
      this.menuEditOpen = false;
      formRef.resetFields();
      formRef.clearValidate();
      this.menuReset();
    }
  }
};
</script>

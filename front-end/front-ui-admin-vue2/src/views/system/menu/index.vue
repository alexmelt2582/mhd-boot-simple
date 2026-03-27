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
      @refresh="getList"
      @add="handleAdd"
      :show-edit-button="false"
      :show-delete-button="false"
      :left-button-config="leftButtonConfig"
    >
      <template #expandAll>
        <el-button
          type="info"
          plain
          icon="el-icon-sort"
          @click="handleExpandAll"
          >展开/折叠
        </el-button>
      </template>
    </me-crud-button>
    <me-edit-form
      :title="editTitle"
      :open.sync="editOpen"
      :edit-config="editConfig"
      :edit-form-data="editForm"
      :edit-form-rules="editRules"
      :edit-form-ref="editFormRef"
      @radioChange="radioChange"
      @handleEdit="submitForm"
      @handleReset="handleResetEdit"
    >
      <template #iconSelect="{ show }">
        <el-col :span="24" v-show="show">
          <el-form-item label="菜单图标">
            <el-popover
              placement="bottom-start"
              width="460"
              trigger="click"
              @show="$refs['iconSelect'].reset()"
            >
              <me-icon-selector ref="iconSelect" @selected="selected" />
              <template #reference>
                <el-input
                  v-model="editForm.icon"
                  style="width: 464px"
                  placeholder="点击选择图标"
                  readonly
                >
                  <template #prefix>
                    <me-icon-svg
                      v-if="editForm.icon"
                      :name="editForm.icon"
                      class="el-input__icon"
                      style="height: 32px; width: 16px"
                    />
                    <i v-else class="el-icon-search el-input__icon" />
                  </template>
                </el-input>
              </template>
            </el-popover>
          </el-form-item>
        </el-col>
      </template>
      <template #alwaysShow="{ show }">
        <el-col :span="12" v-show="show">
          <el-form-item label="总是显示" prop="alwaysShow">
            <span slot="label">
              <el-tooltip
                content="选择不是时，当该菜单只有一个子菜单时，不展示自己，直接展示子菜单"
                placement="top"
              >
                <i class="el-icon-question" />
              </el-tooltip>
              总是显示
            </span>
            <el-radio-group v-model="editForm.alwaysShow">
              <el-radio
                v-for="radioItem in alwaysShowEnum"
                :key="radioItem.value"
                :label="radioItem.value"
                >{{ radioItem.label }}
              </el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </template>
      <template #component="{ show }">
        <el-col :span="12" v-show="show">
          <el-form-item label="组件路径" prop="component">
            <span slot="label">
              <el-tooltip
                content="默认views目录下路径，例如说：system/user/index"
                placement="top"
              >
                <i class="el-icon-question" />
              </el-tooltip>
              组件路径
            </span>
            <el-input
              v-model="editForm.component"
              placeholder="请输入组件路径"
            />
          </el-form-item>
        </el-col>
      </template>
      <template #name="{ show }">
        <el-col :span="12" v-show="show">
          <el-form-item label="组件名称" prop="name">
            <span slot="label">
              <el-tooltip
                content="如果需要开启缓存，当前配置与组件内的name必须保持一致，例如说：SystemUser"
                placement="top"
              >
                <i class="el-icon-question" />
              </el-tooltip>
              组件名称
            </span>
            <el-input v-model="editForm.name" placeholder="请输入组件名称" />
          </el-form-item>
        </el-col>
      </template>
      <template #hidden="{ show }">
        <el-col :span="12" v-show="show">
          <el-form-item label="菜单隐藏" prop="hidden">
            <span slot="label">
              <el-tooltip
                content="选择隐藏时，路由将不会出现在侧边栏，但仍然可以访问"
                placement="top"
              >
                <i class="el-icon-question" />
              </el-tooltip>
              菜单隐藏
            </span>
            <el-radio-group v-model="editForm.hidden">
              <el-radio-button
                v-for="radioItem in hiddenEnum"
                :key="radioItem.value"
                :label="radioItem.value"
                >{{ radioItem.label }}
              </el-radio-button>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </template>
      <template #treeSelect>
        <el-col :span="24">
          <el-form-item label="上级菜单">
            <tree-select
              v-model="editForm.parentId"
              :options="menuOptions"
              :normalizer="normalizer"
              :show-count="true"
              placeholder="选择上级菜单"
              noOptionsText="暂无数据"
              noChildrenText="没有子选项"
              noResultsText="没有匹配的结果"
            />
          </el-form-item>
        </el-col>
      </template>
    </me-edit-form>
    <el-table
      v-if="refreshTable"
      v-loading="loading"
      row-key="id"
      :data="tableData"
      :default-expand-all.sync="isExpandAll"
      :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
    >
      <el-table-column
        prop="title"
        label="菜单名称"
        :show-overflow-tooltip="true"
        width="250"
      />
      <el-table-column prop="icon" label="图标" align="center" width="100">
        <template v-slot="scope">
          <me-icon-svg :name="scope.row.icon ? scope.row.icon : ''" />
        </template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="60" />
      <el-table-column
        prop="permission"
        label="权限标识"
        :show-overflow-tooltip="true"
      />
      <el-table-column
        prop="component"
        label="组件路径"
        :show-overflow-tooltip="true"
      />
      <el-table-column
        prop="name"
        label="组件名称"
        :show-overflow-tooltip="true"
      />
      <el-table-column prop="status" label="状态" width="80">
        <template v-slot="scope">
          <el-tag v-if="scope.row.status === 0">开启</el-tag>
          <el-tag v-else-if="scope.row.status === 1" type="danger">关闭</el-tag>
        </template>
      </el-table-column>
      <el-table-column
        :show-overflow-tooltip="true"
        width="180"
        label="修改时间"
      >
        <template v-slot="scope">
          <span v-if="scope.row.updateTime">{{ scope.row.updateTime }}</span>
        </template>
      </el-table-column>
      <el-table-column
        label="操作"
        fixed="right"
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
    </el-table>
  </div>
</template>

<script>
import {
  addSystemMenu,
  delSystemMenu,
  getSystemMenu,
  listAllSystemMenu,
  updateSystemMenu
} from "@/api/system/menu";
import { meMsgSuccess, meMsgWarning } from "@/utils/modal";
import utilMixin from "@/mixins/util";
import { isExternal } from "@/utils/validate";
import TreeSelect from "@riophae/vue-treeselect";
import "@riophae/vue-treeselect/dist/vue-treeselect.css";
import { handleTree } from "@/utils/tree";

export default {
  name: "SystemMenu",
  mixins: [utilMixin],
  components: { TreeSelect },
  data() {
    const typeEnum = [
      { label: "目录", value: 0 },
      { label: "菜单", value: 1 },
      { label: "按钮", value: 2 }
    ];
    const hiddenEnum = [
      { label: "隐藏", value: 0 },
      { label: "可见", value: 1 }
    ];
    const alwaysShowEnum = [
      { label: "显示", value: 0 },
      { label: "不显示", value: 1 }
    ];
    const iframeEnum = [
      { label: "外链", value: 0 },
      { label: "非外链", value: 1 }
    ];
    const breadcrumbEnum = [
      { label: "显示", value: 0 },
      { label: "不显示", value: 1 }
    ];
    const keepAliveEnum = [
      { label: "缓存", value: 0 },
      { label: "不缓存", value: 1 }
    ];
    const affixEnum = [
      { label: "固定", value: 0 },
      { label: "不固定", value: 1 }
    ];
    return {
      // region 枚举以及其他变量
      typeEnum,
      hiddenEnum,
      alwaysShowEnum,
      iframeEnum,
      breadcrumbEnum,
      keepAliveEnum,
      affixEnum,
      // endregion
      // region 搜索工具栏
      showSearch: true,
      searchParams: {
        title: undefined
      },
      searchConfig: [{ type: "text", label: "菜单名称", field: "title" }],
      sortingFields: ["id:desc"],
      // endregion
      // region 按钮区域
      leftButtonConfig: [{ slot: "expandAll" }],
      isExpandAll: false,
      // endregion
      // region 编辑表格
      editTitle: "", // 编辑表格标题，不能设置为 undefined
      editOpen: false,
      defaultEditForm: {
        id: undefined,
        parentId: 0,
        title: undefined,
        type: 0,
        sort: undefined,
        path: undefined,
        name: undefined,
        component: undefined,
        hidden: false,
        icon: undefined,
        alwaysShow: true,
        isIframe: false,
        isBreadcrumb: true,
        isKeepAlive: false,
        isAffix: false,
        permission: undefined
      },
      editFormRef: "editFormRef",
      editForm: {},
      editConfig: [
        {
          type: "radio",
          label: "菜单类型",
          field: "type",
          itemType: "button",
          options: typeEnum
        },
        {
          slot: "iconSelect",
          dependency: [[{ field: "type", values: [0, 1] }]]
        },
        {
          span: 12,
          type: "text",
          label: "菜单名称",
          field: "title"
        },
        {
          span: 12,
          type: "text",
          label: "路由地址",
          field: "path",
          dependency: [[{ field: "type", values: [0, 1] }]]
        },
        {
          slot: "alwaysShow",
          dependency: [[{ field: "type", values: [0] }]]
        },
        {
          slot: "name",
          dependency: [[{ field: "type", values: [1] }]]
        },
        {
          slot: "component",
          dependency: [[{ field: "type", values: [1] }]]
        },
        {
          span: 12,
          type: "radio",
          label: "菜单外链",
          field: "isIframe",
          itemType: "button",
          options: iframeEnum,
          dependency: [[{ field: "type", values: [1] }]]
        },
        {
          span: 12,
          type: "radio",
          label: "菜单缓存",
          field: "isKeepAlive",
          itemType: "button",
          options: keepAliveEnum,
          dependency: [[{ field: "type", values: [1] }]]
        },
        {
          span: 12,
          type: "radio",
          label: "菜单面包屑",
          field: "isBreadcrumb",
          itemType: "button",
          options: breadcrumbEnum,
          dependency: [[{ field: "type", values: [1] }]]
        },
        {
          span: 12,
          type: "radio",
          label: "菜单固定",
          field: "isAffix",
          itemType: "button",
          options: affixEnum,
          dependency: [[{ field: "type", values: [1] }]]
        },
        {
          slot: "hidden",
          dependency: [[{ field: "type", values: [1] }]]
        },
        {
          span: 12,
          type: "text",
          label: "权限标识",
          field: "permission",
          dependency: [[{ field: "type", values: [2] }]]
        },
        { span: 12, type: "number", label: "排序", field: "sort" },
        { slot: "treeSelect" }
      ],
      editRules: {
        title: [{ required: true, message: "请输入菜单名称", trigger: "blur" }],
        path: [{ required: true, message: "请输入路由地址", trigger: "blur" }]
      },
      menuOptions: [], // 菜单树选项
      editInitFlag: true, // 编辑表格初始化标志
      // endregion
      // region 表格渲染
      loading: false, // 遮罩层
      refreshTable: true, // 刷新表单
      tableData: [] // 表格数据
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
        {},
        { sortingFields: this.sortingFields },
        this.searchParams ? this.searchParams : {}
      );
      listAllSystemMenu(data)
        .then(res => {
          that.tableData = handleTree(res.data, "id");
        })
        .finally(() => {
          that.loading = false;
        });
    },
    async getTreeSelect() {
      const that = this;
      const res = await listAllSystemMenu(); // 等待异步请求完成
      that.menuOptions = [];
      const menu = { id: 0, label: "主类目", children: [] };
      menu.children = handleTree(res.data, "id");
      that.menuOptions.push(menu);
    },
    handleExpandAll() {
      // 直接改变 isExpandAll 状态不会生效
      this.refreshTable = false;
      this.isExpandAll = !this.isExpandAll;
      this.$nextTick(() => {
        this.refreshTable = true;
      });
    },
    handleSearch() {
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
          // 如果是目录或者菜单，如果是外链，则 path 必须以 http(s) 开头
          // 如果不是外链，如果是顶级菜单，则必须以 / 开头，如果不是顶级菜单，则 path 不能以 / 开头
          if (that.editForm.type === 0 || that.editForm.type === 1) {
            if (!that.editForm.isIframe || that.editForm.isIframe === 1) {
              if (
                that.editForm.parentId === 0 &&
                !that.editForm.path?.startsWith("/")
              ) {
                meMsgWarning({
                  message: "顶级菜单，路由地址必须以 / 开头"
                });
                return;
              } else if (
                that.editForm.parentId !== 0 &&
                that.editForm.path?.startsWith("/")
              ) {
                meMsgWarning({
                  message: "非顶级菜单，路由地址不能以 / 开头"
                });
                return;
              }
            } else if (
              that.editForm.isIframe === 0 &&
              !isExternal(that.editForm.path)
            ) {
              meMsgWarning({
                message: "外链地址不合法"
              });
              return;
            }
          }
          // 提交
          if (that.editForm.id !== undefined) {
            updateSystemMenu(that.editForm).then(res => {
              meMsgSuccess({
                message: "修改成功"
              });
              that.editOpen = false;
              that.getList();
            });
          } else {
            addSystemMenu(that.editForm).then(res => {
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
    async handleAdd() {
      this.reset();
      await this.getTreeSelect();
      this.dynamicInit();
      this.editInitFlag = false;
      this.editOpen = true;
      this.editTitle = "添加菜单";
    },
    async handleUpdate(row) {
      const that = this;
      this.reset();
      that.editInitFlag = true;
      await this.getTreeSelect();
      getSystemMenu(row.id).then(res => {
        that.editForm = res.data;
        that.editOpen = true;
        that.editTitle = "修改菜单";
        that.editInitFlag = false;
      });
    },
    async handleCopy(row) {
      const that = this;
      this.reset();
      that.editInitFlag = true;
      await this.getTreeSelect();
      getSystemMenu(row.id).then(res => {
        that.editForm = res.data;
        that.editForm.id = undefined;
        that.editOpen = true;
        that.editTitle = "复制菜单";
        that.editInitFlag = false;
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
          delSystemMenu(ids).then(res => {
            meMsgSuccess({
              message: "删除成功"
            });
            that.getList();
          });
        })
        .catch(() => {});
    },
    dynamicInit() {
      if (this.editForm.type === 0) {
        this.editForm.alwaysShow = 0;
      } else if (this.editForm.type === 1) {
        this.editForm.isIframe = 1;
        this.editForm.isKeepAlive = 1;
        this.editForm.isBreadcrumb = 0;
        this.editForm.isAffix = 1;
        this.editForm.hidden = 1;
      }
    },
    selected(name) {
      this.editForm.icon = name;
    },
    // 加载子节点数据
    loadOptions({ action, parentNode, callback }) {
      if (action === LOAD_CHILDREN_OPTIONS) {
        //  加载点击节点的子节点数据
        parentNode.children = res.map(function (obj) {
          if (!obj.leaf) {
            obj.children = null;
          }
          return obj;
        });
        setTimeout(() => {
          callback();
        }, 100);
      }
    },
    normalizer(node) {
      if (node.children && !node.children.length) {
        delete node.children;
      }
      return {
        id: node.id,
        label: node.label || node.title,
        children:
          !node.children || !node.children.length ? undefined : node.children
      };
    },
    radioChange(value, index, field) {
      if (this.editInitFlag) {
        return;
      }
      if (field === "type") {
        this.dynamicInit();
      }
    }
  }
};
</script>

<style rel="stylesheet/scss" lang="scss" scoped>
::v-deep .vue-treeselect__control,
::v-deep .vue-treeselect__placeholder,
::v-deep .vue-treeselect__single-value {
  height: 30px;
  line-height: 30px;
}
</style>

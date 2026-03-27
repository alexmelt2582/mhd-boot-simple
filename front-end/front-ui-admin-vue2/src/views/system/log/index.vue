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
      :show-add-button="false"
      :show-update-button="false"
      :show-delete-button="false"
      :show-download-button="true"
      @refresh="getList"
      @download="handleDownload"
    />
    <me-table
      :loading="loading"
      row-key="id"
      :table-data="tableData"
      :table-columns="tableColumns"
    >
      <template #expand>
        <el-table-column type="expand">
          <template v-slot="scope">
            <el-form label-position="left" class="log-table-expand">
              <el-form-item label="请求方法">
                <span>{{ scope.row.requestMethod }}</span>
              </el-form-item>
              <el-form-item label="请求参数">
                <span>{{ scope.row.requestParams }}</span>
              </el-form-item>
            </el-form>
          </template>
        </el-table-column>
      </template>
      <template #operateResult>
        <el-table-column
          :show-overflow-tooltip="true"
          width="100"
          label="操作结果"
        >
          <template v-slot="scope">
            <el-tag v-if="scope.row.operateResult === 0">成功</el-tag>
            <el-tag v-else type="danger">失败</el-tag>
          </template>
        </el-table-column>
      </template>
      <template #duration>
        <el-table-column
          :show-overflow-tooltip="true"
          width="150"
          label="请求耗时"
        >
          <template v-slot="scope">
            <el-tag>{{ scope.row.duration }}ms</el-tag>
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
import { downloadSystemLog, pageSystemLog } from "@/api/system/log";
import utilMixin from "@/mixins/util";
import { downloadFile } from "@/utils/file";

export default {
  name: "SystemLog",
  mixins: [utilMixin],
  data() {
    const operateResultEnum = [
      { label: "成功", value: 0 },
      { label: "失败", value: 1 }
    ];
    return {
      // region 枚举以及其他变量
      operateResultEnum,
      // endregion
      // region 搜索工具栏
      showSearch: true,
      searchParams: {
        operateModule: undefined,
        operateDescription: undefined,
        operateResult: undefined,
        requestIp: undefined
      },
      searchConfig: [
        { type: "text", label: "操作模块", field: "operateModule" },
        { type: "text", label: "操作描述", field: "operateDescription" },
        {
          type: "select",
          label: "操作结果",
          field: "operateResult",
          options: operateResultEnum
        },
        { type: "text", label: "请求IP", field: "requestIp" }
      ],
      sortingFields: ["id:desc"],
      queryParams: {
        pageNo: 1,
        pageSize: 10
      },
      // endregion
      // region 表格渲染
      total: 0, // 总条数
      loading: false, // 遮罩层
      tableData: [], // 表格数据
      tableColumns: [
        { slot: "expand" },
        { prop: "operateModule", label: "操作模块" },
        { prop: "operateDescription", label: "操作描述" },
        { slot: "operateResult" },
        { prop: "requestIp", label: "请求IP" },
        { prop: "requestAddress", label: "IP来源" },
        { prop: "requestBrowser", label: "浏览器" },
        { slot: "duration" },
        { prop: "username", label: "用户名" },
        { prop: "createTime", label: "创建时间", width: "180" }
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
      pageSystemLog(data)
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
    handleDownload() {
      const that = this;
      const data = Object.assign(
        {},
        { sortingFields: this.sortingFields },
        this.searchParams ? this.searchParams : {}
      );
      downloadSystemLog(data)
        .then(res => {
          downloadFile({
            headers: res.headers,
            data: res.data
          });
        })
        .finally(() => {
          that.getList();
        });
    }
  }
};
</script>

<style lang="scss" scoped>
.log-table-expand {
  font-size: 0;

  ::v-deep {
    .el-form-item {
      padding-left: 20px;
      margin-top: 3px;
      margin-bottom: 3px;
    }

    .el-form-item__label {
      color: #99a9bf;
      font-weight: bold;
    }

    .el-form-item__content {
      font-size: 12px;
    }
  }
}
</style>

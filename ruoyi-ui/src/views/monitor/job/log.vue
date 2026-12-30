<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item :label="$t('tablecol.monitor_task_name')" prop="jobName">
        <el-input
          v-model="queryParams.jobName"
          :placeholder="$t('tablecol.monitor_task_nameTips')"
          clearable
          size="small"
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item :label="$t('tablecol.monitor_task_group')" prop="jobGroup">
        <el-select
          v-model="queryParams.jobGroup"
          :placeholder="$t('tablecol.common_choice')"
          clearable
          size="small"
          style="width: 240px"
          filterable
        >
          <el-option
            v-for="dict in jobGroupOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item :label="$t('tablecol.monitor_log_status')" prop="status">
        <el-select
          v-model="queryParams.status"
          :placeholder="$t('tablecol.common_choice')"
          clearable
          size="small"
          style="width: 240px"
          filterable
        >
          <el-option
            v-for="dict in statusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item :label="$t('tablecol.monitor_task_time')">
        <el-date-picker
          v-model="dateRange"
          size="small"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          :start-placeholder="$t('tablecol.common_beginDate')"
          :end-placeholder="$t('tablecol.common_endDate')"
        ></el-date-picker>
      </el-form-item>
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">{{$t('tablecol.common_search')}}</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">{{$t('tablecol.common_reset')}}</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['monitor:job:remove']"
        >{{$t('tablecol.common_delete')}}</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          @click="handleClean"
          v-hasPermi="['monitor:job:remove']"
        >{{$t('tablecol.common_empty')}}</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['monitor:job:export']"
        >{{$t('tablecol.common_export')}}</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="jobLogList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column :label="$t('tablecol.monitor_log_number')" align="center" prop="id" />
      <el-table-column :label="$t('tablecol.monitor_task_name')" align="center" prop="jobName" :show-overflow-tooltip="true" />
      <el-table-column :label="$t('tablecol.monitor_task_group')" align="center" prop="jobGroup" :formatter="jobGroupFormat" :show-overflow-tooltip="true" />
      <el-table-column :label="$t('tablecol.monitor_task_task')" align="center" prop="invokeTarget" :show-overflow-tooltip="true" />
      <el-table-column :label="$t('tablecol.monitor_log_message')" align="center" prop="jobMessage" :show-overflow-tooltip="true" />
      <el-table-column :label="$t('tablecol.monitor_log_status')" align="center" prop="status" :formatter="statusFormat" />
      <el-table-column :label="$t('tablecol.monitor_task_time')" align="center" prop="createTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="$t('tablecol.common_operation')" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleView(scope.row)"
            v-hasPermi="['monitor:job:query']"
          >{{$t('tablecol.common_detail')}}</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 调度日志详细 -->
    <el-dialog :title="$t('tablecol.monitor_log_titleDetail')" :visible.sync="open" width="700px" append-to-body>
      <el-form ref="form" :model="form" label-width="100px" size="mini">
        <el-row>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.monitor_log_numberDetail')">{{ form.id }}</el-form-item>
            <el-form-item :label="$t('tablecol.monitor_task_nameDetail')">{{ form.jobName }}</el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.monitor_task_groupDetail')">{{ form.jobGroup }}</el-form-item>
            <el-form-item :label="$t('tablecol.monitor_task_timeDetail')">{{ form.createTime }}</el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item :label="$t('tablecol.monitor_task_methodDetail')">{{ form.invokeTarget }}</el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item :label="$t('tablecol.monitor_log_messageDetail')">{{ form.jobMessage }}</el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item :label="$t('tablecol.monitor_log_statusDetail')">
              <div v-if="form.status == 0">{{$t('tablecol.common_normal')}}</div>
              <div v-else-if="form.status == 1">{{$t('tablecol.common_fail')}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item :label="$t('tablecol.monitor_log_statusDetail')" v-if="form.status == 1">{{ form.exceptionInfo }}</el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="open = false">{{$t('tablecol.common_close')}}</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listJobLog, delJobLog, exportJobLog, cleanJobLog } from "@/api/monitor/jobLog";

export default {
  name: "JobLog",
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 调度日志表格数据
      jobLogList: [],
      // 是否显示弹出层
      open: false,
      // 日期范围
      dateRange: [],
      // 表单参数
      form: {},
      // 执行状态字典
      statusOptions: [],
      // 任务组名字典
      jobGroupOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        jobName: undefined,
        jobGroup: undefined,
        status: undefined
      }
    };
  },
  created() {
    this.getList();
    this.getDicts("sys_job_status").then(response => {
      this.statusOptions = response.data;
    });
    this.getDicts("sys_job_group").then(response => {
      this.jobGroupOptions = response.data;
    });
  },
  methods: {
    /** 查询调度日志列表 */
    getList() {
      this.loading = true;
      listJobLog(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
          this.jobLogList = response.rows;
          this.total = response.total;
          this.loading = false;
        }
      );
    },
    // 执行状态字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    // 任务组名字典翻译
    jobGroupFormat(row, column) {
      return this.selectDictLabel(this.jobGroupOptions, row.jobGroup);
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.dateRange = [];
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
      this.multiple = !selection.length;
    },
    /** 详细按钮操作 */
    handleView(row) {
      this.open = true;
      this.form = row;
    },
    /** 刪除按钮操作 */
    handleDelete(row) {
      const ids = this.ids;
      this.$confirm(this.$t('tablecol.monitor_log_delete') + ids + this.$t('tablecol.common_deleteTipsAfter'), this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function() {
          return delJobLog(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess(this.$t('tablecol.common_cancel'));
        })
    },
    /** 清空按钮操作 */
    handleClean() {
      this.$confirm(this.$t('tablecol.monitor_log_empty'), this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function() {
          return cleanJobLog();
        }).then(() => {
          this.getList();
          this.msgSuccess(this.$t('tablecol.common_emptySuccess'));
        })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm(this.$t('tablecol.monitor_log_export'), this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function() {
          return exportJobLog(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    }
  }
};
</script>

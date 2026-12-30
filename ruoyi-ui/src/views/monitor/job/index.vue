<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item :label="$t('tablecol.monitor_task_name')" prop="jobName">
        <el-input
          v-model="queryParams.jobName"
          :placeholder="$t('tablecol.monitor_task_nameTips')"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item :label="$t('tablecol.monitor_task_group')" prop="jobGroup">
        <el-select v-model="queryParams.jobGroup" :placeholder="$t('tablecol.common_choice')" filterable clearable size="small">
          <el-option
            v-for="dict in jobGroupOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item :label="$t('tablecol.monitor_task_taskStatus')" prop="status">
        <el-select v-model="queryParams.status" :placeholder="$t('tablecol.common_choice')" filterable clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">{{$t('tablecol.common_search')}}</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">{{$t('tablecol.common_reset')}}</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['monitor:job:add']"
        >{{$t('tablecol.common_add')}}</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['monitor:job:edit']"
        >{{$t('tablecol.common_edit')}}</el-button>
      </el-col>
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
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['monitor:job:export']"
        >{{$t('tablecol.common_export')}}</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="info"
          icon="el-icon-s-operation"
          size="mini"
          @click="handleJobLog"
          v-hasPermi="['monitor:job:query']"
        >{{$t('tablecol.monitor_task_journal')}}</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
        ><a target="_blank" href="CronUserGuide.pdf">{{$t('tablecol.monitor_task_cronExplain')}}</a></el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="jobList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column :label="$t('tablecol.monitor_task_number')" align="center" prop="id" />
      <el-table-column :label="$t('tablecol.monitor_task_name')" align="center" prop="jobName" width="400px"/>
      <el-table-column :label="$t('tablecol.monitor_task_group')" align="center" prop="jobGroup" :formatter="jobGroupFormat" />
      <el-table-column :label="$t('tablecol.monitor_task_task')" align="center" prop="invokeTarget" width="400px"/>
      <el-table-column :label="$t('tablecol.monitor_task_cron')" align="center" prop="cronExpression" :show-overflow-tooltip="true" />
      <el-table-column :label="$t('tablecol.monitor_task_openLog')" align="center">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.openLog"
            active-value="0"
            inactive-value="1"
            @change="handleOpenLogChange(scope.row)"
          ></el-switch>
        </template>
      </el-table-column>
      <el-table-column :label="$t('tablecol.common_status')" align="center">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.status"
            active-value="0"
            inactive-value="1"
            @change="handleStatusChange(scope.row)"
          ></el-switch>
        </template>
      </el-table-column>
      <el-table-column :label="$t('tablecol.common_operation')" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-caret-right"
            @click="handleRun(scope.row)"
            v-hasPermi="['monitor:job:changeStatus']"
          >{{$t('tablecol.monitor_task_once')}}</el-button>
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

    <!-- 添加或修改定时任务对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="700px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="120px">
        <el-row>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.monitor_task_name')" prop="jobName">
              <el-input v-model="form.jobName" :placeholder="$t('tablecol.monitor_task_nameTips')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.monitor_task_group')" prop="jobGroup">
              <el-select v-model="form.jobGroup" filterable :placeholder="$t('tablecol.common_choice')">
                <el-option
                  v-for="dict in jobGroupOptions"
                  :key="dict.dictValue"
                  :label="dict.dictLabel"
                  :value="dict.dictValue"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item prop="invokeTarget">
              <span slot="label">
                {{$t('tablecol.monitor_task_method')}}
                <el-tooltip placement="top">
                  <div slot="content">
                    {{$t('tablecol.monitor_task_example')}}
                    <br />{{$t('tablecol.monitor_task_example1')}}
                    <br />{{$t('tablecol.monitor_task_explain')}}
                  </div>
                  <i class="el-icon-question"></i>
                </el-tooltip>
              </span>
              <el-input v-model="form.invokeTarget" :placeholder="$t('tablecol.monitor_task_taskTips')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.monitor_task_cron')" prop="cronExpression">
              <el-input v-model="form.cronExpression" :placeholder="$t('tablecol.monitor_task_cronTips')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.monitor_task_together')" prop="concurrent">
              <el-radio-group v-model="form.concurrent" size="small">
                <el-radio-button label="0">{{$t('tablecol.common_allow')}}</el-radio-button>
                <el-radio-button label="1">{{$t('tablecol.common_prohibit')}}</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item :label="$t('tablecol.monitor_task_error')" prop="misfirePolicy">
              <el-radio-group v-model="form.misfirePolicy" size="small">
                <el-radio-button label="1">{{$t('tablecol.monitor_task_immediately')}}</el-radio-button>
                <el-radio-button label="2">{{$t('tablecol.monitor_task_once')}}</el-radio-button>
                <el-radio-button label="3">{{$t('tablecol.monitor_task_giveUp')}}</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item :label="$t('tablecol.common_status')">
              <el-radio-group v-model="form.status">
                <el-radio
                  v-for="dict in statusOptions"
                  :key="dict.dictValue"
                  :label="dict.dictValue"
                >{{dict.dictLabel}}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item :label="$t('tablecol.monitor_task_openLog')">
              <el-radio-group v-model="form.openLog">
                <el-radio
                  v-for="dict in openLogOptions"
                  :key="dict.dictValue"
                  :label="dict.dictValue"
                >{{dict.dictLabel}}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>{{$t('tablecol.common_sure')}}</el-button>
        <el-button @click="cancel">{{$t('tablecol.common_cancel')}}</el-button>
      </div>
    </el-dialog>

    <!-- 任务日志详细 -->
    <el-dialog :title="$t('tablecol.monitor_task_titleDetail')" :visible.sync="openView" width="700px" append-to-body>
      <el-form ref="form" :model="form" label-width="120px" size="mini">
        <el-row>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.monitor_task_numberDetail')">{{ form.id }}</el-form-item>
            <el-form-item :label="$t('tablecol.monitor_task_nameDetail')">{{ form.jobName }}</el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.monitor_task_groupDetail')">{{ jobGroupFormat(form) }}</el-form-item>
            <el-form-item :label="$t('tablecol.monitor_task_createTimeDetail')">{{ form.createTime }}</el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.monitor_task_cronDetail')">{{ form.cronExpression }}</el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.monitor_task_nextDetail')">{{ parseTime(form.nextValidTime) }}</el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item :label="$t('tablecol.monitor_task_methodDetail')">{{ form.invokeTarget }}</el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.monitor_task_taskStatusDetails')">
              <div v-if="form.status == 0">{{$t('tablecol.common_normal')}}</div>
              <div v-else-if="form.status == 1">{{$t('tablecol.common_fail')}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.monitor_task_together')">
              <div v-if="form.concurrent == 0">{{$t('tablecol.common_allow')}}</div>
              <div v-else-if="form.concurrent == 1">{{$t('tablecol.common_prohibit')}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.monitor_task_strategy')">
              <div v-if="form.misfirePolicy == 0">{{$t('tablecol.monitor_task_strategyDefault')}}</div>
              <div v-else-if="form.misfirePolicy == 1">{{$t('tablecol.monitor_task_immediately')}}</div>
              <div v-else-if="form.misfirePolicy == 2">{{$t('tablecol.monitor_task_once')}}</div>
              <div v-else-if="form.misfirePolicy == 3">{{$t('tablecol.monitor_task_giveUp')}}</div>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="openView = false">{{$t('tablecol.common_close')}}</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listJob, getJob, delJob, addJob, updateJob, exportJob, runJob, changeJobStatus,changeOpenLog } from "@/api/monitor/job";

export default {
  name: "JobIndex",
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 定时任务表格数据
      jobList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 是否显示详细弹出层
      openView: false,
      // 任务组名字典
      jobGroupOptions: [],
      // 状态字典
      statusOptions: [],
      //任务日志字典
      openLogOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        jobName: undefined,
        jobGroup: undefined,
        status: undefined
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        jobName: [
          { required: true, message: this.$t('tablecol.monitor_task_nameNoEmpty'), trigger: "blur" }
        ],
        invokeTarget: [
          { required: true, message: this.$t('tablecol.monitor_task_taskNoEmpty'), trigger: "blur" }
        ],
        cronExpression: [
          { required: true, message: this.$t('tablecol.monitor_task_cronNoEmpty'), trigger: "blur" }
        ]
      }
    };
  },
  created() {
    this.getList();
    this.getDicts("sys_job_group").then(response => {
      this.jobGroupOptions = response.data;
    });
    this.getDicts("sys_job_status").then(response => {
      this.statusOptions = response.data;
    });
    this.getDicts("market_open_log").then(response => {
      this.openLogOptions = response.data;
      console.log("openLogOptions:" + JSON.stringify(this.openLogOptions));
    })
  },
  methods: {
    /** 查询定时任务列表 */
    getList() {
      this.loading = true;
      listJob(this.queryParams).then(response => {
        this.jobList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 任务组名字典翻译
    jobGroupFormat(row, column) {
      return this.selectDictLabel(this.jobGroupOptions, row.jobGroup);
    },
    // 状态字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        id: undefined,
        jobName: undefined,
        jobGroup: undefined,
        invokeTarget: undefined,
        cronExpression: undefined,
        misfirePolicy: 1,
        concurrent: 1,
        status: "0",
        openLog: "0",
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
      this.single = selection.length != 1;
      this.multiple = !selection.length;
    },
    // 任务状态修改
    handleStatusChange(row) {
      let text = row.status === "0" ? this.$t('tablecol.common_enable') : this.$t('tablecol.common_disable');
      this.$confirm(this.$t('tablecol.common_sure_doing') + text + '"' + row.jobName + "'" + this.$t('tablecol.monitor_task_editAfter'), this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function() {
          return changeJobStatus(row.id, row.status);
        }).then(() => {
          this.msgSuccess(text + this.$t('tablecol.common_success'));
        }).catch(function() {
          row.status = row.status === "0" ? "1" : "0";
        });
    },
    //任务日志开启
    handleOpenLogChange(row) {
      let text = row.openLog === "0" ? this.$t('tablecol.common_enable') : this.$t('tablecol.common_disable');
      this.$confirm(this.$t('tablecol.common_sure_doing') + text + '"' + row.jobName + '"' +  this.$t('tablecol.monitor_task_LogAfter'), this.$t('tablecol.common_warning'), {
        confirmButtonText: this.$t('tablecol.common_sure'),
        cancelButtonText: this.$t('tablecol.common_cancel'),
        type: "warning"
      }).then(function() {
        return changeOpenLog(row.id, row.openLog);
      }).then(() => {
        this.msgSuccess(text + this.$t('tablecol.common_success'));
      }).catch(function() {
        row.openLog = row.openLog === "0" ? "1" : "0";
      });
    },
    /* 立即执行一次 */
    handleRun(row) {
      this.$confirm(this.$t('tablecol.monitor_task_onceTips') + row.jobName + this.$t('tablecol.monitor_task_editAfter'), this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function() {
          return runJob(row.id, row.jobGroup);
        }).then(() => {
          this.msgSuccess(this.$t('tablecol.monitor_task_implementSuc'));
        }).catch(function() {});
    },
    /** 任务详细信息 */
    handleView(row) {
      getJob(row.id).then(response => {
        this.form = response.data;
        this.openView = true;
      });
    },
    /** 任务日志列表查询 */
    handleJobLog() {
      this.$router.push("/job/log");
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = this.$t('tablecol.monitor_task_add');
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids;
      getJob(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = this.$t('tablecol.monitor_task_edit');
      });
    },
    /** 提交按钮 */
    submitForm: function() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != undefined) {
            updateJob(this.form).then(response => {
              this.msgSuccess(this.$t('tablecol.common_editSuc'));
              this.open = false;
              this.getList();
            });
          } else {
            addJob(this.form).then(response => {
              this.msgSuccess(this.$t('tablecol.common_addSuccess'));
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 刪除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm(this.$t('tablecol.monitor_task_deleteTips') + ids + this.$t('tablecol.common_deleteTipsAfter'), this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function() {
          return delJob(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess(this.$t('tablecol.common_deleteSuccess'));
        })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm(this.$t('tablecol.monitor_task_export'), this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function() {
          return exportJob(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    }
  }
};
</script>

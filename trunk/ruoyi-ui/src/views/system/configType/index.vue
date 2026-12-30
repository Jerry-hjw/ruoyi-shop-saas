<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item :label="$t('tablecol.system_configType_name')" prop="configName">
        <el-input
          v-model="queryParams.configName"
          :placeholder="$t('tablecol.system_configType_nameTips')"
          clearable
          size="small"
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item :label="$t('tablecol.system_configType_key')" prop="configKey">
        <el-input
          v-model="queryParams.configKey"
          :placeholder="$t('tablecol.system_configType_keyTips')"
          clearable
          size="small"
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item :label="$t('tablecol.common_createTime')" prop="beginDate">
        <el-date-picker
          v-model="queryParams.beginDate"
          value-format="yyyy-MM-dd"
          type="date"
          placeholder="开始日期">
        </el-date-picker>
      </el-form-item>
      <el-form-item prop="endDate">
        -
        <el-date-picker
          v-model="queryParams.endDate"
          value-format="yyyy-MM-dd"
          type="date"
          placeholder="结束日期">
        </el-date-picker>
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
          v-hasPermi="['system:configType:add']"
        >{{$t('tablecol.common_add')}}</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:configType:edit']"
        >{{$t('tablecol.common_edit')}}</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:configType:remove']"
        >{{$t('tablecol.common_delete')}}</el-button>
      </el-col>
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="warning"-->
<!--          icon="el-icon-download"-->
<!--          size="mini"-->
<!--          @click="handleExport"-->
<!--          v-hasPermi="['system:configType:export']"-->
<!--        >导出</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="danger"-->
<!--          icon="el-icon-refresh"-->
<!--          size="mini"-->
<!--          @click="handleClearCache"-->
<!--          v-hasPermi="['system:config:remove']"-->
<!--        >清理缓存</el-button>-->
<!--      </el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="configTypeList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column :label="$t('tablecol.system_configType_number')" align="center" prop="id" />
      <el-table-column :label="$t('tablecol.system_configType_name')" align="center" prop="configName" :show-overflow-tooltip="true" />
      <el-table-column :label="$t('tablecol.system_configType_key')" align="center" prop="configKey" :show-overflow-tooltip="true" />
      <el-table-column :label="$t('tablecol.common_remark')" align="center" prop="remark" :show-overflow-tooltip="true" />
      <el-table-column :label="$t('tablecol.common_createTime')" align="center" prop="createTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="$t('tablecol.common_operation')" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:configType:edit']"
          >{{$t('tablecol.common_edit')}}</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:configType:remove']"
          >{{$t('tablecol.common_delete')}}</el-button>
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

    <!-- 添加或修改参数配置对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="110px">
        <el-form-item :label="$t('tablecol.system_configType_addName')" prop="configName">
          <el-input v-model="form.configName" :placeholder="$t('tablecol.system_configType_addNameTips')" />
        </el-form-item>
        <el-form-item :label="$t('tablecol.system_configType_addKey')" prop="configKey">
          <el-input v-model="form.configKey" :placeholder="$t('tablecol.system_configType_addKeyTips')" />
        </el-form-item>
        <el-form-item :label="$t('tablecol.common_remark')" prop="remark">
          <el-input v-model="form.remark" type="textarea" :placeholder="$t('tablecol.system_configType_content')" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>{{$t('tablecol.common_sure')}}</el-button>
        <el-button @click="cancel">{{$t('tablecol.common_cancel')}}</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listConfigType, getConfigType, delConfigType, addConfigType, updateConfigType, exportConfigType } from "@/api/system/configType";

export default {
  name: "ConfigType",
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
      // 参数配置表格数据
      configTypeList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 类型数据字典
      typeOptions: [],
      // 日期范围
      dateRange: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        configName: undefined,
        configKey: undefined,
        beginDate:null,
        endDate:null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        configName: [
          { required: true, message: this.$t('tablecol.system_configType_nameNoEmpty'), trigger: "blur" }
        ],
        configKey: [
          { required: true, message: this.$t('tablecol.system_configType_keyNoEmpty'), trigger: "blur" }
        ]
      }
    };
  },
  created() {
    this.getList();
    this.getDicts("sys_yes_no").then(response => {
      this.typeOptions = response.data;
    });
  },
  methods: {
    /** 查询参数配置列表 */
    getList() {
      this.loading = true;
      listConfigType(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
          this.configTypeList = response.rows;
          this.total = response.total;
          this.loading = false;
        }
      );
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
        configName: undefined,
        configKey: undefined,
        createBy: undefined,
        createTime: undefined,
        updateBy: undefined,
        updateTime: undefined,
        remark: undefined,
        endDate:undefined,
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
      this.dateRange = [];
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!=1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = this.$t('tablecol.system_configType_add');
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getConfigType(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = this.$t('tablecol.system_configType_edit');
      });
    },
    /** 提交按钮 */
    submitForm: function() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != undefined) {
            updateConfigType(this.form).then(response => {
              if (response.code === 200) {
                this.msgSuccess(this.$t('tablecol.common_editSuc'));
                this.open = false;
                this.getList();
              }
            });
          } else {
            addConfigType(this.form).then(response => {
              if (response.code === 200) {
                this.msgSuccess(this.$t('tablecol.common_addSuccess'));
                this.open = false;
                this.getList();
              }
            });
          }
        }
      });
    },
    /** 刪除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm(this.$t('tablecol.system_configType_delete') + ids + this.$t('tablecol.common_deleteTipsAfter'), this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function() {
          return delConfigType(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess(this.$t('tablecol.common_deleteSuccess'));
        }).catch(function() {});
    },
    /** 导出按钮操作 */
    // handleExport() {
    //   const queryParams = this.queryParams;
    //   this.$confirm('是否确认导出所有参数配置数据项?', "警告", {
    //       confirmButtonText: "确定",
    //       cancelButtonText: "取消",
    //       type: "warning"
    //     }).then(function() {
    //       return exportConfigType(queryParams);
    //     }).then(response => {
    //       this.download(response.msg);
    //     }).catch(function() {});
    // },
    /** 清理缓存按钮操作 */
    // handleClearCache() {
    //   clearCache().then(response => {
    //     if (response.code === 200) {
    //       this.msgSuccess("清理成功");
    //     }
    //   });
    // }
  }
};
</script>

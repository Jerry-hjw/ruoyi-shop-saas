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
<!--      <el-form-item :label="$t('tablecol.system_config_inner')" prop="configType">-->
<!--        <el-select v-model="queryParams.configType" :placeholder="$t('tablecol.common_choice')" filterable clearable size="small">-->
<!--          <el-option-->
<!--            v-for="dict in typeOptions"-->
<!--            :key="dict.dictValue"-->
<!--            :label="dict.dictLabel"-->
<!--            :value="dict.dictValue"-->
<!--          />-->
<!--        </el-select>-->
<!--      </el-form-item>-->
      <el-form-item :label="$t('tablecol.system_config_type')" prop="configType">
        <el-select v-model="queryParams.sysConfigTypeId" :placeholder="$t('tablecol.common_choice')" filterable clearable size="small">
          <el-option
            v-for="dict in sysConfigTypes"
            :key="dict.id"
            :value="dict.id"
            :label="dict.configName"
          />
        </el-select>
      </el-form-item>
      <el-form-item :label="$t('tablecol.common_createTime')">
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
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['system:config:add']"
        >{{$t('tablecol.common_add')}}</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:config:edit']"
        >{{$t('tablecol.common_edit')}}</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:config:remove']"
        >{{$t('tablecol.common_delete')}}</el-button>
      </el-col>
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="warning"-->
<!--          icon="el-icon-download"-->
<!--          size="mini"-->
<!--          @click="handleExport"-->
<!--          v-hasPermi="['system:config:export']"-->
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

    <el-table v-loading="loading" :data="configList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column :label="$t('tablecol.system_configType_number')" align="center" prop="id" />
      <el-table-column :label="$t('tablecol.system_configType_name')" align="center" prop="configName" :show-overflow-tooltip="true" />
      <el-table-column :label="$t('tablecol.system_configType_key')" align="center" prop="configKey" :show-overflow-tooltip="true" />
      <el-table-column :label="$t('tablecol.system_config_value')" align="center" prop="configValue" :formatter="sysConfigValueFormat" :show-overflow-tooltip="true"/>
      <el-table-column :label="$t('tablecol.system_config_type')" align="center" prop="sysConfigTypeId" :formatter="sysConfigTypeFormat" />
<!--      <el-table-column :label="$t('tablecol.system_config_inner')" align="center" prop="configType" :formatter="typeFormat" />-->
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
            v-hasPermi="['system:config:edit']"
          >{{$t('tablecol.common_edit')}}</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:config:remove']"
          >{{$t('tablecol.common_delete')}}</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="toDetail(scope.row)"
            v-hasPermi="['system:config:edit']">详细</el-button>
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
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item :label="$t('tablecol.system_configType_name')" prop="configName">
          <el-input v-model="form.configName" :placeholder="$t('tablecol.system_configType_nameTips')" />
        </el-form-item>
        <el-form-item :label="$t('tablecol.system_configType_key')" prop="configKey">
          <el-input v-model="form.configKey" :placeholder="$t('tablecol.system_configType_keyTips')" />
        </el-form-item>
        <el-form-item :label="$t('tablecol.system_config_value')" prop="configValue">
          <el-input v-model="form.configValue" :placeholder="$t('tablecol.system_config_valueTips')"  ref="configValuee"/>
        </el-form-item>
<!--        <el-form-item :label="$t('tablecol.system_config_inner')" prop="configType">-->
<!--          <el-radio-group v-model="form.configType">-->
<!--            <el-radio-->
<!--              v-for="dict in typeOptions"-->
<!--              :key="dict.dictValue"-->
<!--              :label="dict.dictValue"-->
<!--            >{{dict.dictLabel}}</el-radio>-->
<!--          </el-radio-group>-->
<!--        </el-form-item>-->
        <el-form-item :label="$t('tablecol.system_config_type')" prop="configType">
          <el-select v-model="form.sysConfigTypeId" :placeholder="$t('tablecol.common_choice')" filterable clearable size="small">
            <el-option
              v-for="dict in sysConfigTypes"
              :key="dict.id"
              :value="dict.id"
              :label="dict.configName"
            />
          </el-select>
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
import { listConfig, getConfig, delConfig, addConfig, updateConfig, exportConfig, clearCache, getConfigTypeList, selectSysConfigTypeId} from "@/api/system/config";

export default {
  name: "Config",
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
      // 参数表格数据
      configList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 类型数据字典
      typeOptions: [],
      // 参数类型列表
      sysConfigTypes:[],
      // 日期范围
      dateRange: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        configName: undefined,
        configKey: undefined,
        configType: undefined,
        sysConfigTypeId:undefined,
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
        ],
        configValue: [
          { required: true, message: this.$t('tablecol.system_config_valueNoEmpty'), trigger: "blur" }
        ]
      }
    };
  },

  beforeRouteLeave(to, from, next) {
    if (from.name === 'Config') {
      from.meta.isUseCache = false;
    }
    next();
  },

  activated() {
    if (!this.$route.meta.isUseCache) {
      this.getDicts("sys_yes_no").then(response => {
        this.typeOptions = response.data;
      });
      this.getConfigTypeList();

      this.resetQuery();
    }
  },

  created() {
  },
  methods: {

    toDetail(row) {
      const id = row.id;
      this.$router.push({
        path:`/system/config/details/${id}`
      })
    },
    /** 查询参数列表 */
    getList() {
      this.loading = true;
      listConfig(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
          this.configList = response.rows;
          this.total = response.total;
          this.loading = false;
        }
      );
    },
    /** 查询参数类型配置列表 */
    getConfigTypeList() {
      this.loading = true;
      getConfigTypeList().then(response => {
          this.sysConfigTypes = response.data;
        }
      );
    },
    // 参数系统内置字典翻译
    typeFormat(row, column) {
      return this.selectDictLabel(this.typeOptions, row.configType);
    },
    // 参数系统内置字典翻译
    sysConfigTypeFormat(row, column) {
      return selectSysConfigTypeId(this.sysConfigTypes, row.sysConfigTypeId);
    },
    // 参数系统内置字典翻译
    sysConfigValueFormat(row, column) {
      var configKey = row.configKey;
      if(configKey.indexOf("ftp.server.password") != -1  || configKey.indexOf("resourece.ftp.password") != -1){
        return "******"
      }else{
        return row.configValue;
      }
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
        configValue: undefined,
        configType: "Y",
        remark: undefined,
        sysConfigTypeId:undefined,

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
      this.queryParams.sysConfigTypeId = undefined;
      this.resetForm("queryForm");
      this.handleQuery();
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = this.$t('tablecol.system_configType_add');
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!=1
      this.multiple = !selection.length
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getConfig(id).then(response => {
        this.form = response.data;
        this.open = true;

        this.title = this.$t('tablecol.system_configType_edit');
        this.$nextTick(() =>{
          if(this.form.configKey.indexOf("ftp.server.password") != -1  || this.form.configKey.indexOf("resourece.ftp.password") != -1){
            this.$refs.configValuee.type = 'password';
          }else{
            this.$refs.configValuee.type = 'text';
          }
        })
      });
    },
    /** 提交按钮 */
    submitForm: function() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != undefined) {
            updateConfig(this.form).then(response => {
              if (response.code === 200) {
                this.msgSuccess(this.$t('tablecol.common_editSuc'));
                this.open = false;
                this.getList();
              }
            });
          } else {
            addConfig(this.form).then(response => {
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
      this.$confirm(this.$t('tablecol.system_config_delete') + ids + this.$t('tablecol.common_deleteTipsAfter'), this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function() {
          return delConfig(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess(this.$t('tablecol.common_deleteSuccess'));
        })
    },
    /** 导出按钮操作 */
    // handleExport() {
    //   const queryParams = this.queryParams;
    //   this.$confirm('是否确认导出所有参数数据项?', "警告", {
    //       confirmButtonText: "确定",
    //       cancelButtonText: "取消",
    //       type: "warning"
    //     }).then(function() {
    //       return exportConfig(queryParams);
    //     }).then(response => {
    //       this.download(response.msg);
    //     })
    // },
    /** 清理缓存按钮操作 */
    handleClearCache() {
      clearCache().then(response => {
        this.msgSuccess("清理成功");
      });
    }
  }
};
</script>

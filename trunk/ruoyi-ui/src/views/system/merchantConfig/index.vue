<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      ref="queryForm"
      :inline="true"
      v-show="showSearch"
      label-width="68px"
    >
      <el-form-item :label="$t('tablecol.merchant_config_name')" prop="name">
        <el-input
          v-model="queryParams.name"
          :placeholder="
            $t('tablecol.placeholder_tips') +
            $t('tablecol.merchant_config_name')
          "
          clearable
          size="small"
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item
        :label="$t('tablecol.merchant_config_domain_name')"
        prop="domainName"
      >
        <el-input
          v-model="queryParams.domainName"
          :placeholder="
            $t('tablecol.placeholder_tips') +
            $t('tablecol.merchant_config_domain_name')
          "
          clearable
          size="small"
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item
        :label="$t('tablecol.merchant_config_create_db_status')"
        prop="create_db_status"
        label-width="110px"
      >
        <el-select
          v-model="queryParams.createDbStatus"
          placeholder="请选择生成数据库状态"
          clearable
          size="small"
          style="width: 240px"
        >
          <el-option label="全部" value="" />
          <el-option
            v-for="item in createDbStatusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item>
        <el-button
          type="cyan"
          icon="el-icon-search"
          size="mini"
          @click="handleQuery"
          >{{ $t("tablecol.common_search") }}</el-button
        >
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">{{
          $t("tablecol.common_reset")
        }}</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['system:merchantConfig:add']"
          >{{ $t("tablecol.common_add") }}</el-button
        >
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:merchantConfig:edit']"
          >{{ $t("tablecol.common_edit") }}</el-button
        >
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:merchantConfig:remove']"
          >{{ $t("tablecol.common_delete") }}</el-button
        >
      </el-col>
      <!--      <el-col :span="1.5">-->
      <!--        <el-button-->
      <!--          type="danger"-->
      <!--          icon="el-icon-refresh"-->
      <!--          size="mini"-->
      <!--          @click="handleClearCache"-->
      <!--          v-hasPermi="['system:config:remove']"-->
      <!--        >清理缓存</el-button>-->
      <!--      </el-col>-->
      <right-toolbar
        :showSearch.sync="showSearch"
        @queryTable="getList"
      ></right-toolbar>
    </el-row>

    <el-table
      v-loading="loading"
      :data="merchantConfigList"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column
        :label="$t('tablecol.system_configType_number')"
        align="center"
        prop="id"
        width="60"
      />
      <el-table-column
        :label="$t('tablecol.merchant_config_name')"
        align="center"
        prop="name"
        :show-overflow-tooltip="true"
      />
      <el-table-column
        :label="$t('tablecol.merchant_config_domain_name')"
        align="center"
        prop="domainName"
        :show-overflow-tooltip="true"
      />
      <el-table-column
        :label="$t('tablecol.merchant_config_db_name')"
        align="center"
        prop="dbName"
        :show-overflow-tooltip="true"
      />
      <el-table-column
        :label="$t('tablecol.merchant_config_db_host')"
        align="center"
        prop="dbHost"
        :show-overflow-tooltip="true"
      />
      <el-table-column
        :label="$t('tablecol.merchant_config_db_port')"
        align="center"
        prop="dbPort"
        :show-overflow-tooltip="true"
      />
      <el-table-column
        :label="$t('tablecol.merchant_config_db_user')"
        align="center"
        prop="dbUser"
        :show-overflow-tooltip="true"
      />
      <!-- <el-table-column
        :label="$t('tablecol.merchant_config_db_pwd')"
        align="center"
        prop="dbPwd"
        :show-overflow-tooltip="true"
      /> -->
      <el-table-column
        :label="$t('tablecol.merchant_config_redis_host')"
        align="center"
        prop="redisHost"
        :show-overflow-tooltip="true"
      />
      <el-table-column
        :label="$t('tablecol.merchant_config_redis_port')"
        align="center"
        prop="redisPort"
        :show-overflow-tooltip="true"
      />
      <!-- <el-table-column
        :label="$t('tablecol.merchant_config_redis_pwd')"
        align="center"
        prop="redisPwd"
        :show-overflow-tooltip="true"
      /> -->
      <el-table-column
        :label="$t('tablecol.merchant_config_redis_db_index')"
        align="center"
        prop="redisDbIndex"
        :show-overflow-tooltip="true"
        width="130"
      />
      <el-table-column
        :label="$t('tablecol.merchant_config_create_db_status')"
        align="center"
        prop="createDbStatus"
        :show-overflow-tooltip="true"
      >
        <template slot-scope="scope">
          <el-tag
            :type="
              createDbStatusOptions.find(
                (item) => item.value === scope.row.createDbStatus
              ).type || 'info'
            "
            disable-transitions
          >
            {{
              createDbStatusOptions.find(
                (item) => item.value === scope.row.createDbStatus
              ).label || scope.row.createDbStatus
            }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('tablecol.common_operation')"
        align="center"
        class-name="small-padding fixed-width"
        width="120"
      >
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:merchantConfig:edit']"
            >{{ $t("tablecol.common_edit") }}</el-button
          >
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:merchantConfig:remove']"
            >{{ $t("tablecol.common_delete") }}</el-button
          >
          <el-button
            v-if="scope.row.dbName && scope.row.createDbStatus !== '2'"
            size="mini"
            type="text"
            icon="el-icon-position"
            @click="handleExecute(scope.row)"
            v-hasPermi="['system:merchantConfig:sql']"
            >{{ $t("tablecol.merchant_config_sql_generate") }}</el-button
          >
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改参数配置对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="130px">
        <el-form-item :label="$t('tablecol.merchant_config_name')" prop="name">
          <el-input
            v-model="form.name"
            :placeholder="
              $t('tablecol.placeholder_tips') +
              $t('tablecol.merchant_config_name')
            "
          />
        </el-form-item>
        <el-form-item
          :label="$t('tablecol.merchant_config_domain_name')"
          prop="domainName"
        >
          <el-input
            v-model="form.domainName"
            :placeholder="
              $t('tablecol.placeholder_tips') +
              $t('tablecol.merchant_config_domain_name')
            "
          />
        </el-form-item>
        <el-form-item
          :label="$t('tablecol.merchant_config_db_name')"
          prop="dbName"
        >
          <el-input
            v-model="form.dbName"
            :placeholder="
              $t('tablecol.placeholder_tips') +
              $t('tablecol.merchant_config_db_name')
            "
            @input="(val) => (form.dbName = val.replace(/[^a-zA-Z_]/g, ''))"
          />
        </el-form-item>
        <el-form-item
          :label="$t('tablecol.merchant_config_db_host')"
          prop="dbHost"
        >
          <el-input
            v-model="form.dbHost"
            :placeholder="
              $t('tablecol.placeholder_tips') +
              $t('tablecol.merchant_config_db_host')
            "
          />
        </el-form-item>
        <el-form-item
          :label="$t('tablecol.merchant_config_db_port')"
          prop="dbPort"
        >
          <el-input
            v-model="form.dbPort"
            type="number"
            :placeholder="
              $t('tablecol.placeholder_tips') +
              $t('tablecol.merchant_config_db_port')
            "
            @input="(val) => (form.dbPort = val.replace(/[^0-9]/g, ''))"
          />
        </el-form-item>
        <el-form-item
          :label="$t('tablecol.merchant_config_db_user')"
          prop="dbUser"
        >
          <el-input
            v-model="form.dbUser"
            :placeholder="
              $t('tablecol.placeholder_tips') +
              $t('tablecol.merchant_config_db_user')
            "
          />
        </el-form-item>
        <el-form-item
          :label="$t('tablecol.merchant_config_db_pwd')"
          prop="dbPwd"
        >
          <el-input
            v-model="form.dbPwd"
            type="password"
            show-password
            :placeholder="
              $t('tablecol.placeholder_tips') +
              $t('tablecol.merchant_config_db_pwd')
            "
          />
        </el-form-item>
        <el-form-item
          :label="$t('tablecol.merchant_config_redis_host')"
          prop="redisHost"
        >
          <el-input
            v-model="form.redisHost"
            :placeholder="
              $t('tablecol.placeholder_tips') +
              $t('tablecol.merchant_config_redis_host')
            "
          />
        </el-form-item>
        <el-form-item
          :label="$t('tablecol.merchant_config_redis_port')"
          prop="redisPort"
        >
          <el-input
            v-model="form.redisPort"
            type="number"
            :placeholder="
              $t('tablecol.placeholder_tips') +
              $t('tablecol.merchant_config_redis_port')
            "
            @input="(val) => (form.redisPort = val.replace(/[^0-9]/g, ''))"
          />
        </el-form-item>
        <el-form-item
          :label="$t('tablecol.merchant_config_redis_pwd')"
          prop="redisPwd"
        >
          <el-input
            v-model="form.redisPwd"
            type="password"
            show-password
            :placeholder="
              $t('tablecol.placeholder_tips') +
              $t('tablecol.merchant_config_redis_pwd')
            "
          />
        </el-form-item>
        <el-form-item
          :label="$t('tablecol.merchant_config_redis_db_index')"
          prop="redisDbIndex"
        >
          <el-input
            v-model="form.redisDbIndex"
            type="number"
            min="0"
            max="99"
            maxlength="2"
            :placeholder="
              $t('tablecol.placeholder_tips') +
              $t('tablecol.merchant_config_redis_db_index')
            "
            @input="
              (val) =>
                (form.redisDbIndex =
                  parseInt(val) > 99 ? 99 : val.substring(0, 2))
            "
          />
        </el-form-item>
        <el-form-item :label="$t('tablecol.common_remark')" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            :placeholder="
              $t('tablecol.placeholder_tips') + $t('tablecol.common_remark')
            "
          />
        </el-form-item>
        <el-form-item
          v-if="form.id"
          :label="$t('tablecol.merchant_config_create_db_status')"
          prop="createDbStatus"
        >
          <el-select v-model="form.createDbStatus" style="width: 100%" disabled>
            <el-option
              v-for="item in createDbStatusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button
          v-loading="loading"
          type="primary"
          @click="submitForm"
          v-preventReClick
          >{{ $t("tablecol.common_sure") }}</el-button
        >
        <el-button @click="cancel">{{
          $t("tablecol.common_cancel")
        }}</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  getMerchantConfigList,
  getMerchantConfig,
  delMerchantConfig,
  addMerchantConfig,
  updateMerchantConfig,
  sqlGenerate,
} from "@/api/system/merchantConfig";

export default {
  name: "merchantConfig",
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
      merchantConfigList: [],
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
        name: undefined,
        domainName: undefined,
        createDbStatus: undefined,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        name: [
          {
            required: true,
            message:
              this.$t("tablecol.merchant_config_name") +
              this.$t("tablecol.noEmpty"),
            trigger: "blur",
          },
        ],
        domainName: [
          {
            required: true,
            message:
              this.$t("tablecol.merchant_config_domain_name") +
              this.$t("tablecol.noEmpty"),
            trigger: "blur",
          },
        ],
        dbName: [
          {
            required: true,
            message:
              this.$t("tablecol.merchant_config_db_name") +
              this.$t("tablecol.noEmpty"),
            trigger: "blur",
          },
        ],
        dbHost: [
          {
            required: true,
            message:
              this.$t("tablecol.merchant_config_db_host") +
              this.$t("tablecol.noEmpty"),
            trigger: "blur",
          },
        ],
        dbPort: [
          {
            required: true,
            message:
              this.$t("tablecol.merchant_config_db_port") +
              this.$t("tablecol.noEmpty"),
            trigger: "blur",
          },
        ],
        dbUser: [
          {
            required: true,
            message:
              this.$t("tablecol.merchant_config_db_user") +
              this.$t("tablecol.noEmpty"),
            trigger: "blur",
          },
        ],
        dbPwd: [
          {
            required: true,
            message:
              this.$t("tablecol.merchant_config_db_pwd") +
              this.$t("tablecol.noEmpty"),
            trigger: "blur",
          },
          {
            min: 6,
            max: 20,
            message:
              this.$t("tablecol.merchant_config_db_pwd") + "长度为6-20位",
            trigger: "blur",
          },
        ],
        redisHost: [
          {
            required: true,
            message:
              this.$t("tablecol.merchant_config_redis_host") +
              this.$t("tablecol.noEmpty"),
            trigger: "blur",
          },
        ],
        redisPort: [
          {
            required: true,
            message:
              this.$t("tablecol.merchant_config_redis_port") +
              this.$t("tablecol.noEmpty"),
            trigger: "blur",
          },
        ],
        redisPwd: [
          {
            required: true,
            message:
              this.$t("tablecol.merchant_config_redis_pwd") +
              this.$t("tablecol.noEmpty"),
            trigger: "blur",
          },
          {
            min: 6,
            max: 20,
            message:
              this.$t("tablecol.merchant_config_redis_pwd") + "长度为6-20位",
            trigger: "blur",
          },
        ],
        redisDbIndex: [
          {
            required: true,
            message:
              this.$t("tablecol.merchant_config_redis_db_index") +
              this.$t("tablecol.noEmpty"),
            trigger: "blur",
          },
        ],
      },
      // 生成数据库状态选项
      createDbStatusOptions: [
        { value: "0", label: "未创建", type: "info" },
        { value: "1", label: "创建中", type: "warning" },
        { value: "2", label: "已创建", type: "success" },
        { value: "3", label: "创建失败", type: "danger" },
      ],
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询参数配置列表 */
    getList() {
      this.loading = true;
      getMerchantConfigList(this.queryParams).then((response) => {
        this.merchantConfigList = response.rows;
        this.total = response.total;
        this.loading = false;
      }).catch(() => {
        this.loading = false;
      });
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
        name: undefined,
        domainName: undefined,
        dbName: undefined,
        dbPort: undefined,
        dbUser: undefined,
        dbPwd: undefined,
        redisHost: undefined,
        redisPort: undefined,
        redisPwd: undefined,
        redisDbIndex: undefined,
        remark: undefined,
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
      this.ids = selection.map((item) => item.id);
      this.single = selection.length != 1;
      this.multiple = !selection.length;
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = this.$t("tablecol.merchant_config_add");
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids;
      getMerchantConfig(id).then((response) => {
        this.form = response.data;
        this.open = true;
        this.title = this.$t("tablecol.merchant_config_edit");
      });
    },
    /** 提交按钮 */
    submitForm: function () {
      this.$refs["form"].validate((valid) => {
        if (valid) {
          this.loading = true;
          if (this.form.id != undefined) {
            updateMerchantConfig(this.form)
              .then((response) => {
                this.loading = false;
                if (response.code === 200) {
                  this.msgSuccess(this.$t("tablecol.common_editSuc"));
                  this.open = false;
                  this.getList();
                }
              })
              .catch((err) => {
                this.loading = false;
              });
          } else {
            addMerchantConfig(this.form)
              .then((response) => {
                this.loading = false;
                if (response.code === 200) {
                  this.msgSuccess(this.$t("tablecol.common_addSuccess"));
                  this.open = false;
                  this.getList();
                }
              })
              .catch((err) => {
                this.loading = false;
              });
          }
        }
      });
    },
    /** 刪除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm(
        this.$t("tablecol.merchant_config_delete") +
          ids +
          this.$t("tablecol.common_deleteTipsAfter"),
        this.$t("tablecol.common_warning"),
        {
          confirmButtonText: this.$t("tablecol.common_sure"),
          cancelButtonText: this.$t("tablecol.common_cancel"),
          type: "warning",
        }
      )
        .then(function () {
          return delMerchantConfig(ids);
        })
        .then(() => {
          this.getList();
          this.msgSuccess(this.$t("tablecol.common_deleteSuccess"));
        })
        .catch(function () {});
    },
    handleExecute(row) {
      this.$confirm(
        this.$t("tablecol.merchant_config_sql_generateTips"),
        this.$t("tablecol.common_warning"),
        {
          confirmButtonText: this.$t("tablecol.common_sure"),
          cancelButtonText: this.$t("tablecol.common_cancel"),
          type: "warning",
        }
      )
        .then(() => {
          this.loading = true;
          return sqlGenerate(row);
        })
        .then((response) => {
          this.loading = false;
          if (response.code === 200) {
            this.msgSuccess(
              response.msg ||
                this.$t("tablecol.merchant_config_sql_generate") +
                  this.$t("tablecol.common_success")
            );
          } else {
            this.msgError(
              response.msg ||
                this.$t("tablecol.merchant_config_sql_generate") +
                  this.$t("tablecol.common_fail")
            );
          }
          this.getList();
        })
        .catch((err) => {
          this.loading = false;
          this.getList();
        });
    },
    /** 清理缓存按钮操作 */
    // handleClearCache() {
    //   clearCache().then(response => {
    //     if (response.code === 200) {
    //       this.msgSuccess("清理成功");
    //     }
    //   });
    // }
  },
};
</script>

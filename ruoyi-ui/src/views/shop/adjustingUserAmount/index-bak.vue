<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="分销商" prop="accountId">
        <el-input
          v-model="queryParams.accountId"
          placeholder="请输入分销商"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>


      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>

      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['shop:adjustingUserAmount:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['shop:adjustingUserAmount:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['shop:adjustingUserAmount:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['shop:adjustingUserAmount:export']"
        >导出</el-button>
      </el-col>
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="adjustingUserAmountList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="ID" align="center" prop="id" v-if="false"/>
      <el-table-column label="分销商" align="center" prop="accountId" :formatter="accountIdFormat" />
      <el-table-column label="调整类型" align="center" prop="subAccountType" :formatter="subAccountTypeFormat" />
      <el-table-column label="调整金额" align="center" prop="amount" :formatter="amountFormat" />
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat" />

      <el-table-column label="备注" align="center" prop="remark" :formatter="remarkFormat" />
      <el-table-column label="创建人" align="center" prop="creator" :formatter="creatorFormat" />
      <el-table-column label="创建时间" align="center" prop="creator" :formatter="creatorFormat" />

      <el-table-column label="拒绝理由" align="center" prop="rejectReason" :formatter="rejectReasonFormat" />
      <el-table-column label="审核人" align="center" prop="approver" :formatter="approverFormat" />
      <el-table-column label="审核时间" align="center" prop="approveTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['shop:adjustingUserAmount:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['shop:adjustingUserAmount:remove']"
          >删除</el-button>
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

    <!-- 添加或修改账户调整申请对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="分销商" prop="accountId">
          <el-input v-model="form.accountId" placeholder="请输入分销商" />
        </el-form-item>
        <el-form-item label="操作类型" prop="subAccountType">
          <el-select v-model="form.subAccountType" placeholder="请选择操作类型">
            <el-option
              v-for="dict in subAccountTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="parseInt(dict.dictValue)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="调整金额" prop="amount">
          <el-input v-model="form.amount" placeholder="请输入调整金额" />
        </el-form-item>
        <el-form-item label="状态：0待审批；1已拒绝；2已完成">
          <el-radio-group v-model="form.status">
            <el-radio
              v-for="dict in statusOptions"
              :key="dict.dictValue"
              :label="parseInt(dict.dictValue)"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="拒绝理由" prop="rejectReason">
          <el-input v-model="form.rejectReason" placeholder="请输入拒绝理由" />
        </el-form-item>
        <el-form-item label="附言" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入附言" />
        </el-form-item>
        <el-form-item label="操作人" prop="creator">
          <el-input v-model="form.creator" placeholder="请输入操作人" />
        </el-form-item>
        <el-form-item label="审核时间" prop="approveTime">
          <el-date-picker clearable size="small" style="width: 200px"
            v-model="form.approveTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="选择审核时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="审核人" prop="approver">
          <el-input v-model="form.approver" placeholder="请输入审核人" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listAdjustingUserAmount, getAdjustingUserAmount, delAdjustingUserAmount, addAdjustingUserAmount, updateAdjustingUserAmount, exportAdjustingUserAmount } from "@/api/shop/adjustingUserAmount";

export default {
  name: "AdjustingUserAmount",
  components: {
  },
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
      // 账户调整申请表格数据
      adjustingUserAmountList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // ID字典
      idOptions: [],
      // 分销商字典
      accountIdOptions: [],
      // 账户金额类型字典
      subAccountTypeOptions: [],
      // 调整金额字典
      amountOptions: [],
      // 状态：0待审批；1已拒绝；2已完成字典
      statusOptions: [],
      // 拒绝理由字典
      rejectReasonOptions: [],
      // 附言字典
      remarkOptions: [],
      // 创建时间字典
      createTimeOptions: [],
      // 更新时间字典
      updateTimeOptions: [],
      // 操作人字典
      creatorOptions: [],
      // 审核时间字典
      approveTimeOptions: [],
      // 审核人字典
      approverOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        accountId: null,
        subAccountType: null,
        amount: null,
        status: null,
        rejectReason: null,
        creator: null,
        approveTime: null,
        approver: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        createTime: [
          { required: true, message: "创建时间不能为空", trigger: "blur" }
        ],
        updateTime: [
          { required: true, message: "更新时间不能为空", trigger: "blur" }
        ],
      }
    };
  },
  created() {
    this.getList();
    this.getDicts("${column.dictType}").then(response => {
      this.idOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.accountIdOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.subAccountTypeOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.amountOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.statusOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.rejectReasonOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.remarkOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.createTimeOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.updateTimeOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.creatorOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.approveTimeOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.approverOptions = response.data;
    });
  },
  methods: {
    /** 查询账户调整申请列表 */
    getList() {
      this.loading = true;
      listAdjustingUserAmount(this.queryParams).then(response => {
        this.adjustingUserAmountList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // ID字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 分销商字典翻译
    accountIdFormat(row, column) {
      return this.selectDictLabel(this.accountIdOptions, row.accountId);
    },
    // 账户金额类型字典翻译
    subAccountTypeFormat(row, column) {
      return this.selectDictLabel(this.subAccountTypeOptions, row.subAccountType);
    },
    // 调整金额字典翻译
    amountFormat(row, column) {
      return this.selectDictLabel(this.amountOptions, row.amount);
    },
    // 状态：0待审批；1已拒绝；2已完成字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    // 拒绝理由字典翻译
    rejectReasonFormat(row, column) {
      return this.selectDictLabel(this.rejectReasonOptions, row.rejectReason);
    },
    // 附言字典翻译
    remarkFormat(row, column) {
      return this.selectDictLabel(this.remarkOptions, row.remark);
    },
    // 创建时间字典翻译
    createTimeFormat(row, column) {
      return this.selectDictLabel(this.createTimeOptions, row.createTime);
    },
    // 更新时间字典翻译
    updateTimeFormat(row, column) {
      return this.selectDictLabel(this.updateTimeOptions, row.updateTime);
    },
    // 操作人字典翻译
    creatorFormat(row, column) {
      return this.selectDictLabel(this.creatorOptions, row.creator);
    },
    // 审核时间字典翻译
    approveTimeFormat(row, column) {
      return this.selectDictLabel(this.approveTimeOptions, row.approveTime);
    },
    // 审核人字典翻译
    approverFormat(row, column) {
      return this.selectDictLabel(this.approverOptions, row.approver);
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        accountId: null,
        subAccountType: null,
        amount: null,
        status: 0,
        rejectReason: null,
        remark: null,
        createTime: null,
        updateTime: null,
        creator: null,
        approveTime: null,
        approver: null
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
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加账户调整申请";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getAdjustingUserAmount(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改账户调整申请";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateAdjustingUserAmount(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addAdjustingUserAmount(this.form).then(response => {
              this.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm('是否确认删除账户调整申请编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delAdjustingUserAmount(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有账户调整申请数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportAdjustingUserAmount(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    }
  }
};
</script>

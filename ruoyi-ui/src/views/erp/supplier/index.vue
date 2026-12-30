<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="供应商编号" prop="code" label-width="auto">
        <el-input
          v-model="queryParams.code"
          placeholder="请输入供应商编号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="供应商名称" prop="name" label-width="90px">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入供应商名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="联系人" prop="contact">
        <el-input
          v-model="queryParams.contact"
          placeholder="请输入联系人"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="手机" prop="mobile">
        <el-input
          v-model="queryParams.mobile"
          placeholder="请输入手机"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="座机" prop="phone">
        <el-input
          v-model="queryParams.phone"
          placeholder="请输入座机"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="email" prop="email" label-width="80px">
        <el-input
          v-model="queryParams.email"
          placeholder="请输入email"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="开户银行" prop="depositBank" label-width="80px">
        <el-input
          v-model="queryParams.depositBank"
          placeholder="请输入开户银行"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="开户账号" prop="depositAccount">
        <el-input
          v-model="queryParams.depositAccount"
          placeholder="请输入开户账号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
<!--      <el-form-item label="应付款币种" prop="payableCurrency" label-width="90px">
        <el-input
          v-model="queryParams.payableCurrency"
          placeholder="请输入应付款币种"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>-->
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
      <el-form-item label="国家" prop="country">
        <el-input
          v-model="queryParams.country"
          placeholder="请输入国家"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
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
          v-hasPermi="['erp:supplier:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['erp:supplier:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['erp:supplier:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['erp:supplier:export']"
        >导出</el-button>
      </el-col>
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="supplierList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="主键id" align="center" prop="id" v-if="false"/>
      <el-table-column label="供应商编号" align="center" prop="code" width="130"/>
      <el-table-column label="供应商名称" align="center" prop="name" width="150"/>
      <el-table-column label="国家" align="center" prop="country" />
      <el-table-column label="联系人" align="center" prop="contact" width="100"/>
      <el-table-column label="联系地址" align="center" prop="contactAddress" width="300" />
      <el-table-column label="手机" align="center" prop="mobile" width="120"/>
      <el-table-column label="座机" align="center" prop="phone" />
      <el-table-column label="email" align="center" prop="email" />
      <el-table-column label="开户银行" align="center" prop="depositBank" width="200"/>
      <el-table-column label="开户账号" align="center" prop="depositAccount" width="300"/>
      <el-table-column label="开户行地址" align="center" prop="bankAddress" width="300"/>
      <el-table-column label="开户行Swift Code" align="center" prop="bankSwiftCode" width="300"/>
<!--      <el-table-column label="应付款币种" align="center" prop="payableCurrency" />-->
<!--      <el-table-column label="应付款余额" align="center" prop="payableBalance" />-->
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat" />
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="100">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['erp:supplier:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['erp:supplier:remove']"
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

    <!-- 添加或修改【供应商信息】对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="750px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="供应商编号" prop="code" label-width="138px">
          <el-input v-model="form.code" placeholder="请输入供应商编号" />
        </el-form-item>
        <el-form-item label="供应商名称" prop="name" label-width="138px">
          <el-input v-model="form.name" placeholder="请输入供应商名称"  />
        </el-form-item>
        <el-form-item label="国家" prop="country" label-width="138px">
          <el-input v-model="form.country" placeholder="请输入国家" />
        </el-form-item>
        <el-form-item label="联系人" prop="contact" label-width="138px">
          <el-input v-model="form.contact" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系地址" prop="contactAddress" label-width="138px">
          <el-input v-model="form.contactAddress" placeholder="请输入联系地址" />
        </el-form-item>
        <el-form-item label="手机" prop="mobile" label-width="138px">
          <el-input v-model="form.mobile" placeholder="请输入手机" />
        </el-form-item>
        <el-form-item label="座机" prop="phone" label-width="138px">
          <el-input v-model="form.phone" placeholder="请输入座机" />
        </el-form-item>
        <el-form-item label="email" prop="email" label-width="138px">
          <el-input v-model="form.email" placeholder="请输入email" />
        </el-form-item>
        <el-form-item label="开户银行" prop="depositBank" label-width="138px">
          <el-input v-model="form.depositBank" placeholder="请输入开户银行" />
        </el-form-item>
        <el-form-item label="开户账号" prop="depositAccount" label-width="138px">
          <el-input v-model="form.depositAccount" placeholder="请输入开户账号" />
        </el-form-item>
        <el-form-item label="开户行地址" prop="bankAddress" label-width="138px">
          <el-input v-model="form.bankAddress" placeholder="请输入开户行地址" />
        </el-form-item>
        <el-form-item label="开户行Swift Code" prop="bankSwiftCode" label-width="138px">
          <el-input v-model="form.bankSwiftCode" placeholder="请输入开户行Swift Code" />
        </el-form-item>
<!--        <el-form-item label="应付款币种" prop="payableCurrency" label-width="100px">
          <el-input v-model="form.payableCurrency" placeholder="请输入应付款币种" />
        </el-form-item>
        <el-form-item label="应付款余额" prop="payableBalance" label-width="100px">
          <el-input v-model="form.payableBalance" placeholder="请输入应付款余额" />
        </el-form-item>-->
        <el-form-item label="状态" label-width="138px">
          <el-radio-group v-model="form.status">
            <el-radio
              v-for="dict in statusOptions"
              :key="dict.dictValue"
              :label="parseInt(dict.dictValue)"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark" label-width="138px">
          <el-input v-model="form.remark" placeholder="请输入备注" />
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
import { listSupplier, getSupplier, delSupplier, addSupplier, updateSupplier, exportSupplier } from "@/api/erp/supplier";

export default {
  name: "Supplier",
  components: {
  },
  data() {
    var validatePhone = (rule, value, callback) => {
      if (!value) {
        return callback(new Error('手机号不能为空'));
      }else if (/[^0-9\-.]+/.test(value)) {
        return callback(new Error('请正确填写手机号'));
      }
      return callback();
    };
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      codeArray: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 【请填写功能名称】表格数据
      supplierList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 主键id字典
      idOptions: [],
      // 供应商编号字典
      codeOptions: [],
      // 供应商名称字典
      nameOptions: [],
      // 联系人字典
      contactOptions: [],
      // 联系地址字典
      contactAddressOptions: [],
      // 手机字典
      mobileOptions: [],
      // 座机字典
      phoneOptions: [],
      // email字典
      emailOptions: [],
      // 开户银行字典
      depositBankOptions: [],
      // 开户账号字典
      depositAccountOptions: [],
      // 应付款币种字典
      payableCurrencyOptions: [],
      // 应付款余额字典
      payableBalanceOptions: [],
      // 状态字典
      statusOptions: [],
      // 创建时间字典
      createTimeOptions: [],
      // 更新时间字典
      updateTimeOptions: [],
      // 备注字典
      remarkOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        code: null,
        name: null,
        contact: null,
        contactAddress: null,
        mobile: null,
        phone: null,
        email: null,
        depositBank: null,
        depositAccount: null,
        payableCurrency: null,
        payableBalance: null,
        status: null,
        country: null,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        code: [
          {required: true, message: "供应商编号不能为空", trigger: "blur" },
          { min: 1, max: 50, message: '最大长度为 50 个字符', trigger: 'blur' }
        ],
        name: [
          {required: true, message: "供应商名称不能为空", trigger: "blur"},
          {min: 1, max: 300, message: "最大长度为 300 个字符", trigger: "blur"}
        ],
        contact: [
          {max: 300, message: "最大长度为 300 个字符", trigger: "blur"}
        ],
        contactAddress: [
          {max: 300, message: "最大长度为 300 个字符", trigger: "blur"}
        ],
        mobile: [
          {required: true, message: "手机号不能为空", trigger: "blur" },
          { min: 1, max: 20, message: '最大长度为 20 个字符', trigger: 'blur' },
          { validator: validatePhone, trigger: 'blur' }
        ],
        country: [
          {max: 100, message: "最大长度为 100 个字符", trigger: "blur"}
        ],
        phone: [
          {max: 50, message: "最大长度为 50 个字符", trigger: "blur"}
        ],
        email: [
          {max: 50, message: "最大长度为 50 个字符", trigger: "blur"}
        ],
        depositBank: [
          {required: true, message: "开户银行不能为空", trigger: "blur" },
          { min: 1, max: 300, message: '最大长度为 300 个字符', trigger: 'blur' }
        ],
        depositAccount: [
          {required: true, message: "开户账号不能为空", trigger: "blur" },
          { min: 1, max: 300, message: '最大长度为 300 个字符', trigger: 'blur' }
        ],
        payableCurrency: [
          {max: 20, message: "最大长度为 20 个字符", trigger: 'blur'}
        ],
        payableBalance: [
          {pattern: /^([1-9]\d*|0)(\.\d{1,2})?$/, message: '只能输入数字和最大两位小数', trigger: 'blur'}
        ],
        remark: [
          {max: 255, message: "最大长度为 255 个字符", trigger: 'blur'}
        ],
        bankAddress: [
          {required: true, message: "开户行地址不能为空", trigger: "blur" },
          {min: 1, max: 300, message: "最大长度为 300 个字符", trigger: 'blur'}
        ],
        bankSwiftCode: [
          {required: true, message: "开户行Swift Code 不能为空", trigger: "blur" },
          {min: 1, max: 255, message: "最大长度为 255 个字符", trigger: 'blur'}
        ]
      }
    };
  },
  created() {
    this.getList();
    this.getDicts("erp_supplier_status").then(response => {
      this.statusOptions = response.data;
    });
  },
  methods: {
    /** 查询【请填写功能名称】列表 */
    getList() {
      this.loading = true;
      listSupplier(this.queryParams).then(response => {
        this.supplierList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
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
        id: null,
        code: null,
        name: null,
        contact: null,
        contactAddress: null,
        mobile: null,
        phone: null,
        email: null,
        depositBank: null,
        depositAccount: null,
        payableCurrency: null,
        payableBalance: null,
        status: 0,
        createTime: null,
        updateTime: null,
        remark: null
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
      this.codeArray = selection.map(item => item.code)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加【供应商信息】";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getSupplier(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改【供应商信息】";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateSupplier(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addSupplier(this.form).then(response => {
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
      const ids = row.id || this.ids
      const codeArray = row.code || this.codeArray
      this.$confirm('是否确认删除【供应商】编号为"' + codeArray + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delSupplier(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有【供应商】数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportSupplier(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    }
  }
};
</script>

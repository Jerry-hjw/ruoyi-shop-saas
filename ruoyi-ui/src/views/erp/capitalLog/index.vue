<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="110px">
      <el-form-item label="账户名称" prop="accountId">
        <el-select v-model="queryParams.accountId" placeholder="请选择账户名称" clearable size="small">
          <el-option
            v-for="dict in accountOptions"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>

      </el-form-item>

      <el-form-item label="币种" prop="currency">
        <el-select v-model="queryParams.currency" placeholder="请选择币种" clearable>
          <el-option
            v-for="dict in currencyOptions"
            :key="dict.currencyCode"
            :label="dict.currencyName"
            :value="dict.currencyCode"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="子账户类型" prop="subAccount">
        <el-select v-model="queryParams.subAccount" placeholder="请选择子账户类型" clearable size="small">
          <el-option
            v-for="dict in subAccountOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="项目" prop="itemType">
        <el-select v-model="queryParams.itemType" placeholder="请选择项目" clearable size="small">
          <el-option
            v-for="dict in itemTypeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="原始单类型" prop="sourceType">
        <el-select v-model="queryParams.sourceType" placeholder="请选择原始单类型" clearable size="small">
          <el-option
            v-for="dict in sourceTypeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="原始单编号" prop="sourceId">
        <el-input
          v-model="queryParams.sourceId"
          placeholder="请输入原始单编号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>



      <el-form-item label="创建时间 " prop="settleDay">
        <el-date-picker clearable size="small" style="width: 200px"
          v-model="queryParams.settleDay"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="选择创建时间 ">
        </el-date-picker>
      </el-form-item>

      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['erp:capitalLog:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>


    <el-table v-loading="loading" :data="logList" @selection-change="handleSelectionChange">
<!--      <el-table-column type="selection" width="55" align="center" />-->
      <el-table-column label="流水编号" align="center" prop="id" />
      <el-table-column label="账户名称" align="center" prop="accountName" width="150" />
      <el-table-column label="币种" align="center" prop="currency"  />
      <el-table-column label="子账户类型" align="center" prop="subAccount" :formatter="subAccountFormat" />
      <el-table-column label="项目" align="center" prop="itemType" :formatter="itemTypeFormat" />
      <el-table-column label="变动前金额" align="center" prop="beforeCa" :formatter="amountFormat"/>
      <el-table-column label="存入金额" align="center" prop="debit"  :formatter="debitFormat"/>
      <el-table-column label="支出金额" align="center" prop="credit" :formatter="amountFormat"/>
      <el-table-column label="变动后金额" align="center" prop="afterCa"  :formatter="amountFormat"/>
      <el-table-column label="原始单类型" align="center" prop="sourceType" :formatter="sourceTypeFormat" />
      <el-table-column label="原始单编号" align="center" prop="sourceId"  />
      <!-- <el-table-column label="附言" align="center" prop="remark" /> -->
      <el-table-column label="创建时间 " align="center" prop="settleDay" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.settleDay, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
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

  </div>
</template>

<script>
import { listLog, getLog, delLog, addLog, updateLog, exportLog } from "@/api/erp/capitalLog";
import {LogItemType, LogSourceTypes, LogSubAccount} from "@/enums/erp/ErpCapitalLogEnum"
import {getCurrencies} from "@/api/tx/currency";
import {listPool} from "@/api/erp/capitalPool";
import {listOptions} from "@/api/tx/txBankInfo";
import { priceFormat } from "@/utils/amount"
export default {
  name: "CapitalLog",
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
      // 资金池:子流水表格数据
      logList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 原始单类型 1.资金存款/提现單,2.转账,3.汇款,4.换汇字典
      sourceTypeOptions: LogSourceTypes,
      bankOptions:[],
      // 原始单编号字典
      sourceIdOptions: [],
      // 幣別字典
      currencyOptions: [],
      // 用途：字典
      itemTypeOptions: LogItemType,
      // 余额类型：1-可用余额,2-冻结余额字典
      subAccountOptions: LogSubAccount,
      accountOptions:[],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        accountId: null,
        settleDay: null,
        sourceType: null,
        sourceId: null,
        currency: null,
        beforeCa: null,
        credit: null,
        debit: null,
        afterCa: null,
        itemType: null,
        subAccount: null
      },
      // 表单参数
      form: {},
    };
  },
  beforeRouteEnter (to, from, next) {
    next(that => {
      if(to.params.id) {
        that.queryParams.accountId = to.params.id
      }else{
        that.queryParams.accountId = null
      }
      that.getList();
    })
  },

  created() {
    getCurrencies().then(response => {
      this.currencyOptions = response.data
    })
    // 银行列表
    listOptions().then(response => {
      this.bankOptions = response.rows
    })
    this.getAccountOptions()
  },


  methods: {
    /** 查询资金池:子流水列表 */
    getList() {
      this.loading = true;
      listLog(this.queryParams).then(response => {
        this.logList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },

    getAccountOptions() {
      this.accountOptions= []
      listPool().then(res=>{
        const list = res.rows
        list.map(item=>{
          let obj={}
          obj.code = item.id
          obj.name = item.accountName
          obj.bankName = item.bankName
          this.accountOptions.push(obj)
        })
      })
    },

    //sourceTypeOptions
    // 原始单类型 1.资金存款/提现單,2.转账,3.汇款,4.换汇字典翻译
    sourceTypeFormat(row, column) {
      return this.selectDictLabel(this.sourceTypeOptions, row.sourceType);
    },
    // 余额类型：1-可用余额,2-冻结余额字典翻译
    subAccountFormat(row, column) {
      return this.selectDictLabel(this.subAccountOptions, row.subAccount);
    },
    // 用途：字典翻译
    itemTypeFormat(row, column) {
      return this.selectDictLabel(this.itemTypeOptions, row.itemType);
    },
    //存入金额
    debitFormat(row) {
     if(Number(row.debit) > 0) {
        return '+' + priceFormat(row.debit)
     }else{
        return null
     }
    },
    // 支出金额 处理器
    amountFormat(row,column) {
      if(column.property === "beforeCa" || column.property === "afterCa") {
        return priceFormat(row[column.property])
      }
      if(!row[column.property] || row[column.property] == 0) {
        return null
      }
      return priceFormat(row[column.property])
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
        settleDay: null,
        sourceType: null,
        sourceId: null,
        currency: null,
        beforeCa: null,
        credit: null,
        debit: null,
        afterCa: null,
        remark: null,
        itemType: null,
        subAccount: null
      };

      this.$refs["queryForm"].resetFields();
    },
    checkInput(value) {
      this.queryParams.id = value.replace(/[^\d]/g,'')
      return this.queryParams.id
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.reset()
      this.queryParams.accountId = null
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
      this.title = "添加资金池:子流水";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getLog(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改资金池:子流水";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateLog(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addLog(this.form).then(response => {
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
      this.$confirm('是否确认删除资金池:子流水编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delLog(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有资金池:子流水数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportLog(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    }
  }
};
</script>

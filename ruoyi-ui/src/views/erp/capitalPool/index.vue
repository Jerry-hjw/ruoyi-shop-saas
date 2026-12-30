<template>
  <div class="app-container" v-hasPermi="['erp:capitalPool:view']">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="账户编号" prop="id">
        <el-input
          v-model="queryParams.id"
          placeholder="请输入账户编号"
          @input="checkInput(queryParams.id)"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="账户名称" prop="accountName">
        <el-input
          v-model="queryParams.accountName"
          placeholder="请输入账户名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="银行名称" prop="bankId">

        <el-select v-model="queryParams.bankId" placeholder="请选择银行" size="small" clearable>
          <el-option
            v-for="dict in bankOptions"
            :key="dict.id"
            :label="dict.name"
            :value="dict.id"
          >
            <span style="float: left">{{ dict.name }}</span>
          </el-option>
        </el-select>
      </el-form-item>


      <el-form-item label="银行账号" prop="accountId">
         <el-input
          v-model="queryParams.accountId"
          placeholder="请输入银行账号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="币种" prop="currency">
        <el-select v-model="queryParams.currency" placeholder="请选择币种" size="small" clearable>
          <el-option
            v-for="dict in currencyOptions"
            :key="dict.currencyCode"
            :label="dict.currencyName"
            :value="dict.currencyCode"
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
          v-hasPermi="['erp:capitalPool:add']"
        >新增</el-button>
      </el-col>
   <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['erp:capitalPool:export']"
        >导出</el-button>
      </el-col>
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="initList"></right-toolbar>
    </el-row>
    <el-tabs v-model="activeName" type="card" @tab-click="handleClick">
      <el-tab-pane label="账户查询" name="poolList">
        <el-table v-loading="loading" :data="poolList"  >
          <!--      <el-table-column type="selection" width="55" align="center" />-->
          <el-table-column label="账户编号" align="center" prop="id" />
          <el-table-column label="账户名称" align="center" prop="accountName"  />
          <el-table-column label="银行" align="center" prop="bankName"  />
          <el-table-column label="币种" align="center" prop="currency"  :formatter="currencyFormat"/>
          <el-table-column label="银行账号" align="center" prop="accountId"  />
          <el-table-column :label="`基于${getCurrency()}汇率`" align="center" prop="exchangeRate" :formatter="rateFormat"/>
          <el-table-column label="总金额" align="center" prop="sumBalance"  />
          <el-table-column label="可用金额" align="center" prop="balance"  />
          <el-table-column label="冻结金额" align="center" prop="lockBalance"  />
          <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
            <template slot-scope="scope">
              <el-button
                size="mini"
                type="text"
                icon="el-icon-view"
                @click="handleView(scope.row)"
                v-hasPermi="['erp:capitalLog:list']"
              >账户流水</el-button>
              <el-button
                size="mini"
                type="text"
                icon="el-icon-edit"
                @click="handleUpdate(scope.row)"
                v-hasPermi="['erp:capitalPool:edit']"
              >修改</el-button>
              <!--          <el-button
                          size="mini"
                          type="text"
                          icon="el-icon-delete"
                          @click="handleDelete(scope.row)"
                          v-hasPermi="['erp:capitalPool:remove']"
                        >删除</el-button>-->
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="资金管理统计" name="summaryList">
        <el-table v-loading="loading" :data="summaryList" >
          <el-table-column label="币种" align="center" prop="currency"  :formatter="currencyFormat"/>
          <el-table-column :label="`基于${getCurrency()}汇率`" align="center" prop="exchangeRate" :formatter="rateFormat"/>
          <el-table-column label="总金额" align="center" prop="sumBalance"  />
          <el-table-column label="可用金额" align="center" prop="balance"  />
          <el-table-column label="冻结金额" align="center" prop="lockBalance"  />
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="initList"
    />

    <!-- 添加或修改资金池对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="账户名称" prop="accountName">
          <el-input v-model="form.accountName" placeholder="请输入账户名称" style="width: 250px"/>
        </el-form-item>
        <el-form-item label="银行名称" prop="bankId">
          <el-select v-model="form.bankId" placeholder="请选择银行" @change="bankChange" clearable v-if="formType!=='update'">
            <el-option
            v-for="dict in bankOptions"
            :key="dict.id"
            :label="dict.name"
            :value="dict.id"
            />
          </el-select>
          <div v-else>
            {{bankFormat(form)}}
          </div>
        </el-form-item>
        <el-form-item label="币种" prop="currency">
          <!-- <el-input v-model="form.currency" placeholder="请输入币别" /> -->
          <el-select v-model="form.currency" placeholder="请选择币种" clearable v-if="formType!=='update'">
            <el-option
              v-for="dict in currencyOptions"
              :key="dict.currencyCode"
              :label="dict.currencyName"
              :value="dict.currencyCode"
            />
          </el-select>
          <div v-else>
            {{currencyFormat(form)}}
          </div>
        </el-form-item>
        <el-form-item label="银行账号" prop="accountId" v-if="accountIdShow">
          <el-input v-model="form.accountId" placeholder="请输入银行账号" style="width: 250px" v-if="formType!=='update'"/>
          <div v-else>
            {{form.accountId}}
          </div>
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
import {
  listPool,
  getPool,
  delPool,
  addPool,
  updatePool,
  exportPool,
  summaryPool,
  exportPool1
} from "@/api/erp/capitalPool";
import {getCurrencies} from '@/api/tx/currency'
import { listOptions } from '@/api/tx/txBankInfo'
import {exportAdjust} from "@/api/erp/capitalDw";
export default {
  name: "capitalPool",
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
      // 资金池表格数据
      poolList: [],
      summaryList:[],
      activeName:'poolList',
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 银行账号字典
      bankOptions: [],
      // // 币别字典
      currencyOptions: [],
      accountIdShow:false,
      baseCurrency: process.env.VUE_APP_BASE_CURRENCY,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        id:null,
        bankId: null,
        accountId: null,
        currency: null,
        exchangeRate: null,
        balance: null,
        accountName: null,
        lockBalance: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        bankId: [
          { required: true, message: '请选择银行', trigger: 'change' }
        ],
        currency: [
          { required: true, message: '请选择币别', trigger: 'change' }
        ],
        accountId: [
          { required: true, message: '银行账号不能为空', trigger: 'change' },
          {validator:(rule, value, callback) => {

              let recode = this.bankOptions.filter(v => v.id === this.form.bankId)[0]
              console.log('recode',recode)
              if (recode.code !== "CASH") {
                if (!value) {
                  return callback(new Error('银行账号不能为空'));
                } /*else if (!Number(value)) {
                  callback(new Error('请输入数字'));
                }*/ else if (value.toString().length < 3 || value.toString().length > 50) {
                  callback(new Error('账号的长度为3-50位'));
                } else {
                  callback();
                }
              }
              ;
            } ,trigger:'blur'}
        ],
        accountName: [
          { required: true, message: '请输入账号名称', trigger: 'change' },
          { min: 2, max:100, message: '账号名称在 3 到 100 个字符', trigger: 'blur' },
          { validator: (rule, value, callback) => {
            const index = this.poolList.findIndex(v => v.accountName == value)
            if(index != -1) {
              callback(new Error('账户名称已存在'));
            }else{
              callback();
            }
          }, trigger: 'blur'}
        ],

      },
      formType:'',
    };
  },
  created() {

    getCurrencies().then(response => {
      this.currencyOptions = response.data
    })
    // 银行列表
    listOptions().then(response => {
      this.bankOptions = response.rows
    })

    this.initList()
  },
  methods: {

    initList() {
      console.log('activeName',this.activeName)
      if (this.activeName === 'poolList') {
        this.getList()
      }else{
        this.getSummaryList()
      }
    },

    handleClick(tab, event) {
      this.initList()
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },

    getSummaryList() {
      summaryPool(this.queryParams).then(res=>{
        this.summaryList  = res.rows.map(v => {
          v.lockBalance = this.formatAmount(v.lockBalance)
          v.balance = this.formatAmount(v.balance)
          v.sumBalance = this.formatAmount(v.sumBalance)
          return v
        })
        this.total = res.total;
        this.loading = false;
      })
    },

    /** 查询资金池列表 */
    getList() {
      this.loading = true;
      listPool(this.queryParams).then(response => {
        this.poolList = response.rows;
        this.poolList.map(v => {
          v.lockBalance = this.formatAmount(v.lockBalance)
          v.balance = this.formatAmount(v.balance)
          v.sumBalance = this.formatAmount(v.sumBalance)
        })
        this.total = response.total;
        console.log('list',response)
        this.loading = false;
      });
    },

    bankChange(value) {
     let recode =  this.bankOptions.filter(v=>v.id === value)[0]
      this.accountIdShow = recode.code === "CASH" ? false : true;
    },
    bankFormat(row, column) {
      if(row.bankId != null) {
        for (const option of this.bankOptions) {
          if(row.bankId === option.id) {
            return option.name
          }
        }
      }
    },
    currencyFormat(row, column) {
      if(row.currency != null) {
        for (const option of this.currencyOptions) {
          if(row.currency === option.currencyCode) {
            return option.currencyName
          }
        }
      }
    },
    rateFormat(row,column) {
      let col = column.property;
      let fixedArr = ['exchangeRate','exchangeRateHkd']
      if (row.currency === this.baseCurrency.trim()) {
        return this.toFixeds(1, 6);
      }else{
        if(fixedArr.indexOf(col) != -1) {
          // return this.toFixeds(row.exchangeRate, 6);
          return this.toFixeds(row[col], 6);
        }
      }

    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
      this.$refs["form"].resetFields()
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        bankId: null,
        accountId: null,
        currency: null,
        exchangeRate: null,
        balance: null,
        accountName: null,
        lockBalance: null
      };
      this.$refs["queryForm"].resetFields()
    },
    checkInput(value) {
      this.queryParams.id = value.replace(/[^\d]/g,'')
      return this.queryParams.id
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.initList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.queryParams.id = null;
      this.$refs["queryForm"].resetFields()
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
      this.title = "添加";
      this.formType = 'create'
      /*this.$nextTick(()=>{
        this.$refs["form"].resetFields()
      })*/
      this.$nextTick(()=>{
        this.$refs["form"].clearValidate()
      })

      console.log('form',this.form)
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      this.formType = 'update'
      getPool(id).then(response => {
        this.form = response.data;
        console.log('this,',this.form)
        this.bankChange(this.form.bankId);
        this.open = true;
        this.title = "修改";
      });
    },
    handleView(row) {
      this.$router.push({name: 'CapitalLog', params: {id: row.id} })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {

  /*        if (this.form.accountId != null) {

          }
*/
          if (this.form.id != null) {
            updatePool(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addPool(this.form).then(response => {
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
      const name = row.accountName
      this.$confirm('是否确认删除账号名称为"' + name + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delPool(row.id);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },

    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有账号管理数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportPool(queryParams);
        }).then(response => {
        const list = response.data
        for (let i = 0; i <2; i++) {
          console.log(list[i].msg)
          const iframe = document.createElement('iframe');
          iframe.style.display = 'none';
          iframe.style.height = 0;
          iframe.src =  process.env.VUE_APP_BASE_API + "/common/download?fileName=" + encodeURI(list[i].msg) + "&delete=" + true;
          // 与前两种方式不同，iframe需要挂载到页面上才能触发请求
          document.body.appendChild(iframe);
          setTimeout(() => {
            iframe.remove();
          }, 1000);

        }
      })
    }
  }
};
</script>

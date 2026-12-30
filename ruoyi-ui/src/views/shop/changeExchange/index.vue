<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto" >
      <el-form-item label="编号" prop="id">
        <el-input
          v-model="queryParams.id"
          placeholder="请输入编号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="创建时间" prop="createTimeRange">
        <el-date-picker
          v-model="createTimeRange"
          size="small"
          style="width: 240px"
          clearable
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </el-form-item>
      <el-form-item label="审核时间" prop="approveTimeRange">
        <el-date-picker
          v-model="approveTimeRange"
          size="small"
          style="width: 240px"
          clearable
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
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
          v-hasPermi="['shop:changeExchange:add']"
          @click="addChangeExchange"
        >新增
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="exchangeList" >
      <el-table-column label="状态" align="center" prop="status":formatter="formatStatus"/>
      <el-table-column label="编号" align="center" prop="id" width="80"/>
      <el-table-column label="创建人" align="center" prop="creator" :formatter="creatorFormat"/>
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template v-slot="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="审核人" align="center" prop="approver" :formatter="approveFormat"/>
      <el-table-column label="审核时间" align="center" prop="approveTime" width="180">
        <template v-slot="scope">
          <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" >
        <template v-slot="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-if="scope.row.status===0"
            v-hasPermi="['shop:changeExchange:check']"
            @click="handleView(scope.row, 'approve')"
          >审核
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-if="scope.row.status===0"
            v-hasPermi="['shop:changeExchange:update']"
            @click="handleView(scope.row, 'update')"
          >修改
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            v-hasPermi="['shop:changeExchange:view']"
            @click="handleView(scope.row, 'view')"
          >查看
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            v-if="scope.row.showAutoChange && (scope.row.status===3 || scope.row.status===6)"
            @click="jumpChangeProductPrice(scope.row,'view')"
            v-hasPermi="['shop:changeProductPrice:view']"
          >自动调价
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-if="scope.row.showManualChange&& (scope.row.status===3 || scope.row.status===6)"
            @click="toChangeProductPrice(scope.row)"
            v-hasPermi="['shop:changeProductPrice:view']"
          >审批调价
          </el-button>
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

    <el-dialog :title=title :visible.sync="exchangeOpen" append-to-body width="40%">
      <el-form label-width="120px" :model="exchangeForm" ref="exchangeForm" :rules="rules" label-position="left">
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          v-if="exchangeForm.action ==='create' || exchangeForm.action ==='update'"
          @click="addChangeExchangeData"
        >新增
        </el-button>
        <div style="margin-top: 10px"></div>
        <el-table :data="tableData" border style="width: 100%" >
          <el-table-column prop="targetCurrency" label="目标币种" align="center" width="150">
            <template v-slot="scope">
              <template v-if="exchangeForm.action ==='create' || exchangeForm.action ==='update'">
                <el-select v-model="scope.row.targetCurrency" placeholder="请选择" size="mini"  @change="handleCurrency">
                  <el-option
                    v-for="(item,index) in currencyOptions"
                    :key="index"
                    :label="item.currencyName"
                    :disabled="item.isDisable"
                    :value="item.currencyCode">
                  </el-option>
                </el-select>
              </template>
              <template v-else>
                  {{currencyFormat(scope.row.targetCurrency)}}
              </template>
            </template>
          </el-table-column>
          <el-table-column prop="exchangeRate" label="汇率" align="center">
            <template v-slot="scope">
              <template v-if="exchangeForm.action ==='create' || exchangeForm.action ==='update'">
                <el-input-number size="small" style="width: 160px" v-model="scope.row.exchangeRate" :precision="6" :step="0.01" :max="10"></el-input-number>
              </template>
              <template v-else>
                {{toFixedPrice(scope.row.exchangeRate,6)}}
              </template>
            </template>
          </el-table-column>
          <el-table-column prop="exchangeRateCurren" label="当前汇率" width="150" align="center">
            <template v-slot="scope">
              {{toFixedPrice(scope.row.exchangeRateCurren,6) || 0}}
            </template>
          </el-table-column>

          <el-table-column prop="sourceCurrency" label="平台币种" align="center" width="150"></el-table-column>
          <el-table-column  label="操作" align="center" width="80" v-if="exchangeForm.action ==='create' || exchangeForm.action ==='update'">
            <template v-slot="scope">
              <el-button
                @click.native.prevent="deleteRow(scope.$index)"
                type="text"
                size="small">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <div style="margin-top: 10px"></div>
        <el-form-item label="备注:" prop="remark">
          <template v-if="exchangeForm.action === 'create' || exchangeForm.action === 'update'">
            <el-input class= "remark" v-model="exchangeForm.remark" placeholder="请输入备注" clearable></el-input>
          </template>
          <template v-else>
            {{exchangeForm.remark}}
          </template>

        </el-form-item>

        <el-form-item label="拒绝原因:" prop="rejectReason" v-if="exchangeForm.status==4">
          <div >{{  exchangeForm.rejectReason  }}</div>
        </el-form-item>

        <div v-if="exchangeForm.action!== 'create'">
          <el-form-item label="创建人:" prop="creator">
            <div class="colorBox">{{ creatorFormat(exchangeForm) }}</div>
          </el-form-item>
          <el-form-item label="创建时间:" prop="createTime"  >
            <div class="colorBox">{{parseTime(exchangeForm.createTime, '{y}-{m}-{d} {h}:{i}:{s}')}}</div>
          </el-form-item>
        </div>
        <div v-if="exchangeForm.status !==0 && exchangeForm.action!== 'create'">
          <el-form-item label="审批人:" prop="approve" >
            <div class="colorBox">{{ approveFormat(exchangeForm) }}</div>
          </el-form-item>
          <el-form-item label="审批时间:" prop="approveTime" >
            <div class="colorBox">{{ parseTime(exchangeForm.approveTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</div>
          </el-form-item>
        </div>

      </el-form>
      <div slot="footer"  class="dialog-footer">
        <template v-if="exchangeForm.action === 'create' || exchangeForm.action === 'update'" >
          <el-button type="primary" @click="submitForm()" v-preventReClick>保 存</el-button>
          <el-button @click="exchangeOpen=false">取 消</el-button>
        </template>
        <template v-if="exchangeForm.status === 0 && exchangeForm.action === 'approve' ">
          <el-button type="danger" @click="rejectVisible=true" v-preventReClick>拒 绝</el-button>
          <el-button type="primary" @click="storageForm" v-preventReClick>审 核 通 过</el-button>
          <el-button @click="exchangeOpen=false">取 消</el-button>
        </template>
      </div>
    </el-dialog>

    <!-- 拒绝对话框 -->
    <el-dialog title="填写拒绝理由" :visible.sync="rejectVisible" append-to-body width="700px">
      <!-- :onkeyup="rejectTextarea = rejectTextarea.replace(/\s+/g,'')" -->
      <el-input
        type="textarea"
        :autosize="{ minRows: 2, maxRows: 4}"
        maxlength="100"
        placeholder="请输入拒绝原因"
        v-model="exchangeForm.rejectTextarea"
      >
      </el-input>
      <div slot="footer" class="dialog-footer">
        <el-button @click="rejectVisible = false">关 闭</el-button>
        <el-button type="primary" @click="rejectForm">确 定</el-button>
      </div>
    </el-dialog>

    <change-product
      v-if="changePriceVisible"
      :changePriceData="changePriceData"
      @backListView="backListView">
    </change-product>

  </div>
</template>

<script>

import {listExchange,addExchange,
  updateExchange,getExchangeDetail,
  approveExchange} from '@/api/shop/changeExchange'
import {getCurrencies} from "@/api/tx/currency";
import {trim} from "core-js/internals/string-trim";
import {listUser} from "@/api/system/user";
import Template from "@/views/shop/template/index.vue";
import ShopChangeProductPriceDialog from "@/views/erp/components/ShopChangeProductPriceDialog.vue";
import {toFixed} from "@/utils/common";
import {parseTime} from "../../../utils/ruoyi";
import {listCurrency} from "@/api/shop/autoPriceCurrency";
import {getRate} from "@/api/shop/baseExchangeRate";


export default {
  name: 'changeExchange',
  components: {
    Template,
    'change-product':ShopChangeProductPriceDialog
  },
  data() {
    return {
      statusOptions: [
        {
        code: 0,
        name: '待审核'
      },
        {
          code: 1,
          name: '待处理'
        },
        {
          code: 2,
          name: '处理中'
        },
        {
          code: 3,
          name: '已完成'
        },
        {
          code: 4,
          name: '已拒绝'
        },
        {
          code: 5,
          name: '已取消'
        },
        {
          code: 6,
          name: '已失效'
        }],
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
      exchangeForm:{},
      tableData:[],
      exchangeOpen:false,
      changePriceVisible:false,
      changePriceData:{},
      exchangeList:[],
      exchangeRules:[],
      sourceCurrencyOptions:[],
      currencyOptions:[],
      // 改价单表格数据
      changeProductPriceList: [],
      platformCurrency:process.env.VUE_APP_BASE_CURRENCY,
      // 弹出层标题
      title: '',
      // 查询参数
      queryParams: {
        id:null,
        pageNum: 1,
        pageSize: 10,
        status: null
      },
      userOptions:{},
      // 表单校验
      rules: {
        currencyTo: [
          { required: true, message: '请输入目标币别', trigger: 'blur' }
        ],
        exchangeRate: [
          { required: true, message: '请输入汇率', trigger: 'blur' }
        ],
      },
      submitLoading: false,
      //审核拒绝弹窗
      rejectVisible: false,
      createTimeRange:[],
      approveTimeRange:[],
    }
  },
  created() {
    this.getList()
    listUser().then(response => {
      this.userOptions = response.rows
    })
  },
  mounted() {
    listCurrency().then(res=>{
      this.sourceCurrencyOptions =  res.rows
        .filter(item=>item.status !==1)
        .map(item=>{
          let obj = {
            currencyCode:item.currencyCode,
            isDisable:false,
            currencyName:`${item.currencyName}(${item.currencyCode})`,
          }
          return obj
      })
    })
  },
  methods: {
    parseTime,
    /** 获取汇率单列表 */
    getList() {
      this.loading = true
      this.addDateRange(this.createTimeRange, this.approveTimeRange)

      listExchange(this.queryParams).then(response => {
        this.exchangeList = response.rows
        this.total = response.total
        for (let item of this.exchangeList) {
          if (item.changeProductPriceInfo) {
            const obj = JSON.parse(item.changeProductPriceInfo)
            if (obj.autoChange) {
              item.showAutoChange = true
            }else{
              item.showAutoChange = false
            }

            if (!obj.manualChange) {
              item.showManualChange = false
            }else{
              item.showManualChange = true
            }
          }
        }
        this.loading = false
      })
    },
    addChangeExchange() {
      this.reset()
      this.currencyOptions = JSON.parse(JSON.stringify(this.sourceCurrencyOptions));
      this.tableData = []
      this.exchangeForm.action = 'create'
      this.tableData.push({targetCurrency:'',sourceCurrency:this.platformCurrency,exchangeRate:'',exchangeRateCurren:0})
      this.title = '新增汇率单'
      this.exchangeOpen= true

    },

    deleteRow(index) {
      this.tableData.splice(index,1)
      this.updateCurrencyList()
    },
    currencyFormat(code, column) {
      if (this.currencyOptions) {
        for (const item of this.currencyOptions) {
          if (item.currencyCode ===code) {
            return item.currencyName
          }
        }
      }
    },


    // 操作人字典翻译
    creatorFormat(row, column) {
      if (this.userOptions) {
        let values = this.userOptions.length
        for (let i = 0; i < values; i++) {
          if (this.userOptions[i].id === row.creator) {
            return this.userOptions[i].userName
          }
        }
        return row.creator
      }
    },
    // 审核人字典翻译
    approveFormat(row, column) {
      if (this.userOptions) {
        let values = this.userOptions.length
        for (let i = 0; i < values; i++) {
          if (this.userOptions[i].id === row.approver) {
            return this.userOptions[i].userName
          }
        }
        return row.approver
      }
    },

    formatStatus(row,column) {
      if (this.statusOptions) {
        for (const o of this.statusOptions) {
          if (o.code === row.status) {
            return o.name
          }
        }
      }

    },
    // 表单重置
    reset() {
      this.exchangeForm = {
        id:null,
        currencyFrom:null,
        currencyTo:null,
        exchangeRate:null,
        remark:null,
        rejectReason:null,
        rejectTextarea:null,
        exchangeRateHkd:0,
        exchangeRateCny:0,
        exchangeRateEur:0,
        exchangeRateUsd:0,
      }
      this.resetForm('exchangeForm')
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm('queryForm')
      this.createTimeRange = []
      this.approveTimeRange = []
      this.handleQuery()
    },
    addChangeExchangeData(){
      this.tableData.push({targetCurrency:'',sourceCurrency:this.platformCurrency,exchangeRate:'',exchangeRateCurren:0})
    },
    isRepeat(arr) {
      let hash = {}
      for (let i in arr) {
        if (hash[arr[i]]) {
          return true
        }
        hash[arr[i]] = true
      }
      return false
    },
    handleCurrency(row){
      getRate(row).then(res=>{
        let obj = this.tableData.find(item=>item.targetCurrency === row)
        if (obj) {
          obj.exchangeRateCurren = res.data.exchangeRate
        }
        this.tableData.forEach(tableDatum => {
          const matchedCurrency = this.currencyOptions.find(item => item.currencyCode === tableDatum.targetCurrency);
          if (matchedCurrency) {
            matchedCurrency.isDisable = true;
          }
        });
       this.updateCurrencyList()
      })
    },
    // 将剩余的货币对象的 isDisable 属性设置为 false
    updateCurrencyList() {
      this.currencyOptions.forEach(item => {
        if (!this.tableData.some(tableDatum => tableDatum.targetCurrency === item.currencyCode)) {
          item.isDisable = false;
        }
      });
    },

    /** 提交按钮 */
    submitForm: function () {
      this.$refs['exchangeForm'].validate(valid => {
        if (valid) {
          if (this.tableData.length <= 0) {
            this.msgError("请输入汇率！")
            return
          }
          for (let item of this.tableData) {
            if (item.targetCurrency === this.platformCurrency) {
              this.msgError("目标币种不允许与平台币种相同")
              return
            }
            if (!item.targetCurrency) {
              this.msgError("目标币种不允许为空")
              return
            }
            if (!item.exchangeRate || !(item.exchangeRate > 0)) {
              this.msgError("换算汇率不允许小于等于0")
              return
            }
            if (item.exchangeRate==1) {
              this.msgError("换算汇率不允许等于1")
              return
            }

          }
          let currencyList = []
          this.tableData.forEach(item => {
            currencyList.push(item.targetCurrency)
          })
          let isExists = this.isRepeat(currencyList);
          if (isExists) {
            this.msgError("目标币种重复，请检查！")
            return
          }

          this.submitLoading = true;

          let data = {
            exchangeRatelist: this.tableData,
            remark: this.exchangeForm.remark
          }

          if (!this.exchangeForm.id) {
            addExchange(data).then(res => {
              this.msgSuccess("添加成功");
              this.getList()
            })
          } else {
            data.id = this.exchangeForm.id
            updateExchange(data).then(res => {
              this.msgSuccess("修改成功");
              this.getList()
            })
          }

          this.submitLoading = false
          this.exchangeOpen = false

        }
      })
    },
    //批准
    storageForm() {
      let params = {
        id: this.exchangeForm.id,
        approveStatus:2,
      }
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      approveExchange(params).then(response => {
        loading.close()
        this.msgSuccess('审核成功')
        this.exchangeOpen = false
        this.getList()
      }).finally(()=>{
        loading.close()
      })
    },
    //拒绝
    rejectForm() {
      let params = {
        id: this.exchangeForm.id,
        approveStatus:1,
        rejectReason:this.exchangeForm.rejectTextarea
      }
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      approveExchange(params).then(response => {
        this.msgSuccess('拒绝成功')
        this.exchangeOpen = false
        this.rejectVisible = false
        this.getList()
      }).finally(()=>{
        loading.close()
      })
    },

    handleView(row, action){
      this.reset()
      const id = row.id
      this.tableData = []
      getExchangeDetail(id).then(response => {
        this.exchangeForm = response.data
        this.tableData = response.data.exchangeRatelist
        this.exchangeForm.action = action

        if(action=='approve'){
          this.title = '审核汇率单: '  + row.id
        }else if(action =='update'){
          this.title = '修改汇率单: '  + row.id
        }else{
          this.title = '查看汇率单: '  + row.id
        }
        this.currencyOptions = JSON.parse(JSON.stringify(this.sourceCurrencyOptions));
        this.currencyOptions.forEach(item=>{
          this.tableData.forEach(tableDatum => {
            if (tableDatum.targetCurrency === item.currencyCode) {
              item.isDisable = true
            }
          });
        });
        this.exchangeOpen = true
      })
    },

    jumpChangeProductPrice(row) {
      let data = JSON.parse(row.changeProductPriceInfo);
      if (data) {
        this.changePriceData = {}
        this.changePriceData.action = 'view'
        this.changePriceData.id = data.autoChange
        this.changePriceVisible = true
      }
    },
    toChangeProductPrice(row) {
      let data = JSON.parse(row.changeProductPriceInfo);
      if (data) {
       this.$router.push({name:'ChangeProductPrice',params:{id:data.manualChange}})
       //  this.$router.push({path:'/changeProductPrice',query: {id:data.manualChange}})
        }
    },

    addDateRange(createTimeRange, approveTimeRange) {
      if (createTimeRange != null && createTimeRange !== '') {
        this.queryParams.createTimeBegin = createTimeRange[0]
        this.queryParams.createTimeEnd = createTimeRange[1]
      }
      if (approveTimeRange != null && approveTimeRange !== '') {
        this.queryParams.approveTimeBegin = approveTimeRange[0]
        this.queryParams.approveTimeEnd = approveTimeRange[1]
      }
    },
    backListView() {
      this.changePriceVisible = false
      this.getList()
    },
    toFixedPrice(value, num) {
      if (value) {
        return toFixed(value, num)
      }
      return 0;
    },

  }
}
</script>
<style scoped lang="scss">
.color-success:before{
  content: "+";
  err: '&#12288;'
}
.remark{
  width: 90%;
}
</style>

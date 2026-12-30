<template>
    <div class="app-container">
      <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="100px">
        <el-form-item label="采购单编号" prop="purchaseOrderId">
          <el-input
            v-model="queryParams.purchaseOrderId"
            placeholder="请输入采购单"
            clearable
            size="small"
            @input="checkQueryNum(queryParams.purchaseOrderId,'purchaseOrderId')"
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>
        <el-form-item label="计划编号" prop="id">
          <el-input
            v-model="queryParams.id"
            placeholder="请输入计划编号"
            clearable
            size="small"
            @input="checkQueryNum(queryParams.id,'id')"
            @keyup.enter.native="handleQuery"/>
        </el-form-item>
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="queryParams.supplierId" placeholder="请选择供应商" filterable clearable>
            <el-option
              v-for="item in supplierOptions"
              :key="item.id"
              :label="item.name"
              :value="parseInt(item.id)"
            >
              <span style="float: left">{{ item.name }}</span>
              <span style="float: right; color: #8492a6; font-size: 11px">{{ item.code }}</span>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="币种" prop="currency">
          <el-select v-model="queryParams.currency" placeholder="请选择转出币种" clearable size="small">
            <el-option
              v-for="dict in currencyOptions"
              :key="dict.currencyCode"
              :label="dict.currencyName"
              :value="dict.currencyCode">
              <span style="float: left">{{ dict.currencyName }}</span>
              <span style="float: right">{{ dict.currencyCode }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="计划付款日期" prop="planPayDateRange">
          <el-date-picker
            style="width: 300px"
            v-model="planPayDateRange"
            type="daterange"
            value-format="yyyy-MM-dd"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="采购单类型" prop="status" >
          <el-select v-model="queryParams.orderType" class="input-width" placeholder="请选择采购单类型" clearable>
            <el-option
              v-for="item in orderTypeOptions"
              :key="item.code"
              :label="item.name"
              :value="item.code">
            </el-option>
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
            type="warning"
            icon="el-icon-download"
            size="mini"
            @click="handleExport"
            v-hasPermi="['erp:purchasePaymentPlan:export']"
          >导出
          </el-button>
        </el-col>
        <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>

      <el-table :data="purchasePlanList" v-loading="loading"  >
        <el-table-column prop="purchaseOrderId" label="采购单" align="center" width="80" />
        <el-table-column prop="id" label="计划编号" align="center" width="80" />
        <el-table-column prop="orderType" label="采购单类型" align="center" width="120" :formatter="orderTypeFormat" />
        <el-table-column prop="supplierName" label="供应商" align="center"  />
<!--        <el-table-column prop="title" label="标题" align="center" width="120" />-->
        <el-table-column prop="planPayDate" label="计划付款日期" align="center" >
          <template slot-scope="scope">
            <span>{{parseTime(scope.row.planPayDate,'{y}-{m}-{d}')}}</span>
          </template>

        </el-table-column>
<!--        <el-table-column prop="status" label="状态" align="center" width="80"
                         :formatter="paymentStatusFormat"/>-->
        <el-table-column prop="currency" label="币种" align="center"  >
        </el-table-column>
        <el-table-column prop="unPayAmount" label="待付款金额" align="center"  >
          <template slot-scope="scope">
            <span>{{priceFormat(scope.row.unPayAmount)}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="payAmount" label="计划付款金额" align="center">
          <template slot-scope="scope">
            <span>{{priceFormat(scope.row.payAmount)}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="applyAmount" label="已申请付款金额" align="center"  >
          <template slot-scope="scope">
            <span>{{priceFormat(scope.row.applyAmount)}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="payedAmount" label="已付款金额" align="center"  >
          <template slot-scope="scope">
            <span>{{priceFormat(scope.row.payedAmount)}}</span>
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
import {getCurrencies} from "@/api/tx/currency";
import {priceFormat} from "@/utils/amount";
import {listPlan,exportPlan} from "@/api/erp/paymentPlan";
import {ErpPaymentPlanStatusOptions} from "@/enums/erp/ErpPayMentPlanEnums";
import {listSupplierForOptions} from "@/api/erp/supplier";
import {PurchaseOrderTypeEnum} from "@/enums/erp/PurchaseOrderTypeEnum";

export default {
  name: "purchasePaymentPlan",
  props: {},
  components: {},
  data() {
    return {
      // 遮罩层
      loading: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      queryParams:{
        pageNum: 1,
        pageSize: 10,
        purchaseOrderId: null,
        id:null,
        supplierId:null,
        currency: null,
        planPayTimeBegin:null,
        planPayTimeEnd:null,
        orderType:null,
      },
      // 币种字典
      currencyOptions: [],
      planPayDateRange:[],
      purchasePlanList:[],
      paymentStatusOptions:[],
      supplierOptions:[],
      orderTypeOptions: PurchaseOrderTypeEnum,
    }
  },
  created() {
    this.getCurrencyOptions()
    //this.initDate()
    this.getSupplierListOptions()
    this.getList();
    this.paymentStatusOptions = ErpPaymentPlanStatusOptions.filter(i=>i.dictValue!==2)
  },
  watch: {
    planPayDateRange: function (newVal,oldVal) {
      if (newVal==null) {
        this.queryParams.planPayTimeBegin = null;
        this.queryParams.planPayTimeEnd = null;
      }
    }
  },

  methods: {
    orderTypeFormat(row, column) {
      let values = this.orderTypeOptions.length
      if (row.orderType != null) {
        for (let i = 0; i < values; i++) {
          if (this.orderTypeOptions[i].code === row.orderType) {
            return this.orderTypeOptions[i].name
          }
        }
      }
    },

    getList() {
      this.loading = true;
      console.log('queryForm',this.queryParams)
      this.addDateRange(this.planPayDateRange)
      listPlan(this.queryParams).then(res => {
        this.purchasePlanList = res.rows
        this.total = res.total
        this.purchasePlanList =  this.summaryPrice(this.purchasePlanList)
        this.loading = false;
      })
    },
    summaryPrice(purchasePlanList) {
      if (purchasePlanList.length > 0) {
        let currencyList = [];
        purchasePlanList.map(item=>{
          if (currencyList.indexOf(item.currency)== -1) {
            currencyList.push(item.currency);
          }
        })
        let obj = null
        let list = []
        currencyList.forEach(currency=> {
          list =  purchasePlanList.filter(item=>item.currency == currency)
          obj = this.listCal(currency,list)
          purchasePlanList.push(obj)
       })
        return purchasePlanList
      }
    },

    listCal(currency,list) {
      const obj = {
        currency: `${currency}合计：`,
        payAmount: 0,
        unPayAmount: 0,
        applyAmount: 0,
        payedAmount: 0
      }
      if (list.length > 0) {
        list.forEach(item => {
          obj.payAmount = Number((Number(obj.payAmount) + Number(item.payAmount)).toFixed(2))
          obj.unPayAmount = Number((Number(obj.unPayAmount) + Number(item.unPayAmount)).toFixed(2))
          obj.applyAmount = Number((Number(obj.applyAmount) + Number(item.applyAmount)).toFixed(2))
          obj.payedAmount = Number((Number(obj.payedAmount) + Number(item.payedAmount)).toFixed(2))
        });
        return obj
      }

    },

    initDate() {
      const endTime = new Date()
      this.planPayDateRange[0] = this.parseTime(new Date().getTime(),'{y}-{m}-{d}')
      this.planPayDateRange[1] = this.parseTime(endTime.setDate(endTime.getDate()+90),'{y}-{m}-{d}')
    },

    addDateRange(planPayDateRange) {
      if (planPayDateRange != null && planPayDateRange !== ''&&planPayDateRange.length>0 ) {
        this.queryParams.planPayTimeBegin = planPayDateRange[0]
        this.queryParams.planPayTimeEnd = planPayDateRange[1]
      }

    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有付款计划数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return exportPlan(queryParams);
      }).then(response => {
        this.download(response.msg);
      })
    },

    getSupplierListOptions() {
      listSupplierForOptions().then(response => {
         response.rows.map(item=>{
           this.supplierOptions.push({id: item.id, code: item.code, name: item.name})
        })
      })
    },

    //获取币别
    getCurrencyOptions() {
      getCurrencies().then(response => {
        this.currencyOptions = response.data
      })
    },
    checkQueryNum(value, column) {
      value = value.replace(/[^\d]/g,'')
      return this.queryParams[column] = value
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.resetRange()
      this.handleQuery();
    },
    resetRange() {
      this.planPayDateRange = []
      this.queryParams.planPayTimeBegin = null;
      this.queryParams.planPayTimeEnd = null;
      this.queryParams.orderType = null;
    },
    priceFormat(val) {
      return priceFormat(val)
    },
    paymentStatusFormat(row, column) {
      return this.selectDictLabel(this.paymentStatusOptions, row.status);
    },
    /*currencyFormat(row, column) {
      if (this.currencyOptions.length > 0) {
        for (let i = 0; i < this.currencyOptions.length; i++) {
          if (row.currency === this.currencyOptions[i].currencyCode) {
            return this.currencyOptions[i].currencyName
          }
        }
      }
    }*/

  },
}
</script>

<style scoped lang="scss">

</style>

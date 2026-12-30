<template>
  <div>
    <el-dialog title="选择采购计划" :visible.sync="open" width="65%" append-to-body @close="openClose">
      <div>
        <el-card class="filter-container" shadow="never">
          <div>
            <i class="el-icon-search"></i>
            <span>筛选搜索</span>
            <el-button
              style="float:right"
              type="primary"
              @click="handleSelectSearch()"
              size="small">
              查询搜索
            </el-button>
            <el-button
              style="float:right;margin-right: 15px"
              @click="handleResetSearch()"
              size="small">
              重置
            </el-button>
          </div>
          <div style="margin-top: 15px">
            <el-form :inline="true" :model="queryForm" ref="queryForm" size="small" label-width="130px">
              <el-form-item label="计划编号" prop="id" >
                <el-input
                  @input="cleanValue(queryForm.id,'id')" clearable
                  v-model="queryForm.id"  class="input-width" placeholder="请输入计划编号"></el-input>
              </el-form-item>
              <el-form-item label="采购单号" prop="purchaseOrderId">
                <el-input clearable
                  @input="cleanValue(queryForm.purchaseOrderId,'purchaseOrderId')"
                  v-model="queryForm.purchaseOrderId" class="input-width" placeholder="请输入采购单号"></el-input>
              </el-form-item>

              <el-form-item label="采购单类型" prop="status" >
                <el-select v-model="queryForm.orderType" class="input-width" placeholder="请选择采购单类型" clearable>
                  <el-option
                    v-for="item in orderTypeOptions"
                    :key="item.code"
                    :label="item.name"
                    :value="item.code">
                  </el-option>
                </el-select>
              </el-form-item>

              <el-form-item label="标题" prop="title" >
                <el-input clearable
                  v-model="queryForm.title" class="input-width" placeholder="请输入标题"></el-input>
              </el-form-item>
              <el-form-item label="状态" prop="status" >
                <el-select v-model="queryForm.status" class="input-width" placeholder="请选择状态" clearable>
                  <el-option
                    v-for="item in paymentStatusOptions"
                    :key="item.dictValue"
                    :label="item.dictLabel"
                    :value="item.dictValue">
                  </el-option>
                </el-select>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
        <div class="table-container">
          <el-table :data="purchasePlanList" >
            <el-table-column prop="id" label="计划编号" align="center" width="80" />
            <el-table-column prop="purchaseOrderId" label="采购单" align="center" width="80" />
            <el-table-column prop="orderType" label="采购单类型" align="center" width="120" :formatter="orderTypeFormat" />
            <el-table-column prop="title" label="标题" align="center" width="120" />
            <el-table-column prop="planPayDate" label="计划付款日期" align="center" width="120">
              <template slot-scope="scope">
                <span>{{parseTime(scope.row.planPayDate,'{y}-{m}-{d}')}}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" align="center" width="80"
                             :formatter="paymentStatusFormat"/>
            <el-table-column prop="currency" label="币种" align="center" width="80" />
            <el-table-column prop="payAmount" label="计划付款金额" align="center">
              <template slot-scope="scope">
                <span>{{priceFormat(scope.row.payAmount)}}</span>
              </template>
            </el-table-column>
            <el-table-column prop="unPayAmount" label="待付款金额" align="center" width="110" >
              <template slot-scope="scope">
                <span>{{priceFormat(scope.row.payAmount - scope.row.payedAmount)}}</span>
              </template>
            </el-table-column>
            <el-table-column prop="applyAmount" label="已申请付款金额" align="center" width="120" >
              <template slot-scope="scope">
                <span>{{priceFormat(scope.row.applyAmount)}}</span>
              </template>
            </el-table-column>
            <el-table-column prop="payedAmount" label="已付款金额" align="center" width="110" >
              <template slot-scope="scope">
                <span>{{priceFormat(scope.row.payedAmount)}}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" align="center" class-name="small-padding fixed-width " width="150">
              <template slot-scope="scope">
                <el-button
                  size="mini"
                  type="text"
                  icon="el-icon-edit"
                  @click="setPurchasePlan(scope.row)"
                >选择
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-container">
            <el-pagination
              background
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
              layout="total, sizes,prev, pager, next,jumper"
              :page-size="queryForm.pageSize"
              :page-sizes="[5,10,15]"
              :current-page.sync="queryForm.pageNum"
              :total="total">
            </el-pagination>
          </div>
        </div>
        <div style="clear: both;"></div>
      </div>
    </el-dialog>

  </div>
</template>

<script>

import {listPlan, } from "@/api/erp/paymentPlan";
import {ErpPaymentPlanStatusOptions} from "@/enums/erp/ErpPayMentPlanEnums";
import {priceFormat} from "@/utils/amount";
import {PurchaseOrderTypeEnum} from "@/enums/erp/PurchaseOrderTypeEnum";

export default {
  name: "queryPurchasePlan",
  props: {},
  data() {
    return {
      // 遮罩层
      // loading: true,
      purchasePlanList: [],
      open: false,
      total: 0,
      queryForm: {
        pageNum: 1,
        pageSize: 5,
        id: null,
        purchaseOrderId: null,
        status:null ,
        title: null,
        orderType: null,
      },
      paymentStatusOptions:[],
      orderTypeOptions: PurchaseOrderTypeEnum,
    }
  },
  created() {
    this.getList()
    this.open = true
    this.paymentStatusOptions = ErpPaymentPlanStatusOptions.filter(i=>i.dictValue!==2)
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
      listPlan(this.queryForm).then(res => {
        this.purchasePlanList = res.rows
        this.total = res.total
      })
    },

    //选择商品查询
    handleSelectSearch() {
      this.queryForm.pageNum = 1;
      this.queryForm.pageSize = 5;
      this.getList()
    },

    handleResetSearch() {
      this.queryForm = {
        pageNum: 1,
        pageSize: 5,
        id: null,
        purchaseOrderId: null,
        status:null ,
        title: null,
        orderType: null,
      }
      this.getList()
    },
    openClose() {
      this.open = false
      this.$emit('setPurchasePlan',null)
    },

    cleanValue(value,column) {
      value = value.replace(/[^\d]/g, '')
      return this.queryForm[column]=value.replace(/[^\d]/g, '')
    },

    handleSizeChange(val) {
      this.queryForm.pageNum = 1;
      this.queryForm.pageSize = val;
      this.getList();
    },
    handleCurrentChange(val) {
      this.queryForm.pageNum = val;
      this.getList();
    },
    setPurchasePlan(row) {
      const data={
        paymentPlanId:row.id,
        purchaseOrderId: row.purchaseOrderId,
        currency:row.currency,
        orderType:row.orderType,
        planAmount:Number(row.payAmount) ,
        unPayAmount:Number(row.unPayAmount) ,
      }
      this.$emit('setPurchasePlan',data)
      this.open = false
    },
    paymentStatusFormat(row, column) {
      return this.selectDictLabel(this.paymentStatusOptions, row.status);
    },
    priceFormat(val) {
      return priceFormat(val)
    },
  },
}
</script>

<style scoped>
.input-width{
  width: 200px;
}
</style>

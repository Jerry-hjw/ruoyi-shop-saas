<!-- 选择提化单插件-->
<template>
  <div class="app-container">
    <div class="app-container">
      <el-card class="filter-container" shadow="never">
        <div>
          <i class="el-icon-search"></i>
          <span>筛选搜索</span>
          <el-button
            style="float:right"
            type="primary"
            @click="handleSearchList()"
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
          <el-form :inline="true" :model="listQuery" size="small" label-width="140px">
            <el-form-item label="采购单编号：">
              <el-input
                @blur="cleanValue(listQuery.id)"
                v-model="listQuery.id" class="input-width" clearable placeholder="采购单编号"></el-input>
            </el-form-item>
            <el-form-item label="客户订单号：">
              <el-input
                v-model="listQuery.purchaseOrderSn" class="input-width" clearable placeholder="客户订单号"></el-input>
            </el-form-item>
            <el-form-item label="创建时间：" prop="dateRange">
              <el-date-picker
                v-model="dateRange"
                size="small"
                style="width: 240px"
                value-format="yyyy-MM-dd"
                type="daterange"
                range-separator="-"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
              />
            </el-form-item>
            <el-form-item label="供应商：" prop="supplierId">
              <el-select v-model="listQuery.supplierId" placeholder="请选择供应商" filterable clearable>
                <el-option
                  v-for="item in supplierOptions"
                  :key="item.id"
                  :label="item.name"
                  :value="parseInt(item.id)">
                  <span style="float: left">{{ item.name }}</span>
                  <span style="float: right; color: #8492a6; font-size: 11px">{{ item.code}}</span>
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="标题：" prop="title">
              <el-input
                v-model="listQuery.title"
                class="input-width"
                placeholder="请输入标题"
                clearable
              />
            </el-form-item>
          </el-form>
        </div>
      </el-card>
      <el-card class="operate-container" shadow="never">
        <i class="el-icon-tickets"></i>
        <span>数据列表</span>

      </el-card>
      <div class="table-container" >
        <el-table ref="orderTable"
                  :data="list"
                  style="width: 100%;"
                  @selection-change="handleSelectionChange"
                  v-loading="listLoading" border>
          <!--        <el-table-column type="selection" width="60" align="center"></el-table-column>-->
          <el-table-column label="采购单编号" align="center">
            <template slot-scope="scope">{{scope.row.id}}</template>
          </el-table-column>
          <el-table-column label="标题" align="center">
            <template slot-scope="scope">{{scope.row.title}}</template>
          </el-table-column>
          <el-table-column label="供应商" align="center" prop="supplierId" :formatter="supplierIdFormat"/>
          <el-table-column label="客户订单号" align="center">
            <template slot-scope="scope">{{scope.row.purchaseOrderSn}}</template>
          </el-table-column>
          <el-table-column label="创建时间" align="center">
            <template slot-scope="scope">{{scope.row.createTime | formatCreateTime}}</template>
          </el-table-column>
          <el-table-column label="操作" align="center">
            <template slot-scope="scope">
              <el-button
                size="mini"
                @click="setPurchaseOrderDetail(scope.$index, scope.row)"
              >选择</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div class="pagination-container">
        <el-pagination
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          layout="total, sizes,prev, pager, next,jumper"
          :current-page.sync="listQuery.pageNum"
          :page-size="listQuery.pageSize"
          :page-sizes="[5,10,15]"
          :total="total">
        </el-pagination>
      </div>
    </div>
  </div>
</template>
<script>
import { listOrder, getOrder } from "@/api/erp/purchaseOrder";
import {formatDate} from '@/utils/date';
import Template from "@/api/shop/template";
import { listCustomer } from "@/api/erp/customer";
import {PayTypeEnum} from "@/enums/shop/orderEnum"
import {listSupplierForOptions} from '@/api/erp/supplier';

const defaultListQuery = {
  pageNum: 1,
  pageSize: 10,
  createBeginTime: null,
  createEndTime: null,
  id: null,
  purchaseOrderSn: null,
  supplierId: null,
  warehouseType: null,
  title: null,
};
export default {
  name: "PurchaseOrderComponent",
  props: ['queryParams'],
  components: {Template},
  data() {
    return {
      dateRange: [],
      listQuery: Object.assign({}, defaultListQuery),
      listLoading: true,
      list: null,
      payStatus:null,
      total: null,
      operateType: null,
      warehouseTypeOptions:[],
      multipleSelection: [],
      //客户字典
      customerOptions: [],
      //支付方式字典
      payTypeOptions: PayTypeEnum,
      closeOrder:{
        dialogVisible:false,
        content:null,
        orderIds:[]
      },
      logisticsDialogVisible:false,
      logisticsTrackingList:[],
      currentOrder:null,
      //供应商列表
      supplierOptions:[],
    }
  },
  watch: {
    queryParams(val, newval) {
      //监听传输过来的值
      this.getList();
    }
  },
  created() {
    this.getDicts("sys_warehouse_type").then(response => {
      this.warehouseTypeOptions = response.data;
    });
    listCustomer().then(response => {
      this.customerOptions = response.rows
    })
    this.getList();
    //获取供应商列表
    this.getSupplierListOptions();

  },
  filters: {
    formatCreateTime(time) {
      let date = new Date(time);
      return formatDate(date, 'yyyy-MM-dd hh:mm:ss')
    },
  },
  methods: {
    // 支付方式字典翻译
    paymentTypeFormat(row, column) {
      for (const o of PayTypeEnum) {
        if (o.code === row.paymentType) {
          return o.name;
        }
      }
    },
    handleResetSearch() {
      this.listQuery = Object.assign({}, defaultListQuery);
      this.dateRange = [];
      this.getList();
    },
    handleSearchList() {
      this.listQuery.pageNum = 1;
      this.getList();
    },
    handleSelectionChange(val){
      this.multipleSelection = val;
    },
    handleSizeChange(val){
      this.listQuery.pageNum = 1;
      this.listQuery.pageSize = val;
      this.getList();
    },
    handleCurrentChange(val){
      this.listQuery.pageNum = val;
      this.getList();
    },
    getSupplierListOptions() {
      listSupplierForOptions().then(response => {
        const list = response.rows;
        const len = list.length;
        let supplier = {};
        for (let i=0; i<len; i++) {
          supplier  = list[i];
          this.supplierOptions.push({id: supplier.id, code: supplier.code, name: supplier.name});
        }
      });
    },
    supplierIdFormat(row, column) {
      if (this.supplierOptions){
        let len = this.supplierOptions.length;
        for (let i=0;i<len;i++){
          if (this.supplierOptions[i].id === row.supplierId){
            return this.supplierOptions[i].name;
          }
        }
        return row.supplierId;
      }
      return '';
    },
    getList() {
      this.listLoading = true;
      //父组件向子组件传递参数
      this.listQuery.payStatus = this.queryParams.payStatus;
      this.listQuery.warehouseType = this.queryParams.warehouseType;
      this.listQuery.status = this.queryParams.status;
      this.addDateRange(this.dateRange);
      listOrder(this.listQuery).then(response => {
          this.listLoading = false;
          this.list = response.rows;
          this.total = response.total;
        this.payStatus=response.rows.payStatus;
        console.log("response.rows"+this.list);
      });
    },
    formatWarehouseType(row){
      console.log("row.warehouseType:" +JSON.stringify(row.warehouseType));
      var warehouseTypeOptions = this.warehouseTypeOptions;
      for(var i = 0;i<warehouseTypeOptions.length;i++){
        if(row.warehouseType === parseInt(warehouseTypeOptions[i].dictValue)){
          return warehouseTypeOptions[i].dictLabel
        }
      }
      return row.warehouseType;
    },
    setPurchaseOrderDetail(rowIndex, row) {
      //子组件向父组件传递数据
      getOrder(row.id).then(response => {
        row.productList = response.data.purchaseOrderDetailList;
        this.$emit("setPurchaseOrder", row);
      });
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },
    //时间
    addDateRange(createTimeRange) {
      if (null != createTimeRange && '' !== createTimeRange) {
        this.listQuery.createBeginTime = createTimeRange[0]
        this.listQuery.createEndTime = createTimeRange[1]
      }
    },
    cleanValue(value){
      this.listQuery.id = value.replace(/[^\d]/g,'');
      return value.replace(/[^\d]/g,'');
    },
  }
}
</script>
<style scoped>
.input-width {
  width: 203px;
}
</style>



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
            <el-form-item label="订单编号：">
              <el-input v-model="listQuery.orderSn" class="input-width" placeholder="订单编号"></el-input>
            </el-form-item>
            <el-form-item label="用户注册手机号：">
              <el-input v-model="listQuery.memberPhone" class="input-width" placeholder="手机号码"></el-input>
            </el-form-item>
            <el-form-item label="仓库类型：">
              <el-select v-model="listQuery.warehouseType" class="input-width" placeholder="全部" filterable clearable>
                <el-option v-for="item in warehouseTypeOptions"
                           :key="item.dictValue"
                           :label="item.dictLabel"
                           :value="item.dictValue">
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="支付类型：">
              <el-select v-model="listQuery.payType" class="input-width" placeholder="全部" filterable clearable>
                <el-option v-for="item in payTypeOptions"
                           :key="item.code"
                           :label="item.name"
                           :value="item.code">
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="提交时间：" prop="dateRange">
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
            <el-form-item label="支付时间：" prop="payDateRange">
              <el-date-picker
                v-model="payDateRange"
                size="small"
                style="width: 240px"
                value-format="yyyy-MM-dd"
                type="daterange"
                range-separator="-"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
              />
            </el-form-item>
          </el-form>
        </div>
      </el-card>
      <el-card class="operate-container" shadow="never">
        <i class="el-icon-tickets"></i>
        <span>数据列表</span>

      </el-card>
      <div class="table-container">
        <el-table ref="orderTable"
                  :data="list"
                  style="width: 100%;"
                  @selection-change="handleSelectionChange"
                  v-loading="listLoading" border>
          <el-table-column label="编号" align="center" prop="id"/>
          <el-table-column label="订单编号" align="center" width="155" prop="orderSn"/>
          <el-table-column label="提交时间" width="155" align="center">
            <template slot-scope="scope">{{scope.row.createTime | formatCreateTime}}</template>
          </el-table-column>
          <el-table-column label="支付时间" width="155" align="center">
            <template slot-scope="scope">{{scope.row.paymentTime | formatCreateTime}}</template>
          </el-table-column>
          <el-table-column label="用户注册手机号" width="155" align="center">
            <template slot-scope="scope">{{scope.row.memberPhone}}</template>
          </el-table-column>
          <el-table-column label="用户账号" width="155" align="center">
            <template slot-scope="scope">{{scope.row.memberUsername == null?"非会员":scope.row.memberUsername}}</template>
          </el-table-column>
          <el-table-column label="实付金额" width="140" align="center">
            <template slot-scope="scope">{{getCurrency()}} {{scope.row.payAmount}}</template>
          </el-table-column>
          <el-table-column label="支付方式" width="100" align="center">
            <template slot-scope="scope">{{scope.row.payType | formatPayType}}</template>
          </el-table-column>
          <el-table-column label="订单状态" width="80" align="center">
            <template slot-scope="scope">{{scope.row.status | formatStatus}}</template>
          </el-table-column>
          <el-table-column label="仓库类型" width="80" align="center" :formatter="formatWarehouseType" prop="warehouseType"/>
          <el-table-column label="具体仓库" align="center" prop="warehouseName" width="120"/>
          <el-table-column label="具体子仓库" align="center" prop="warehouseSubName" width="120"/>
          <el-table-column label="操作" align="center">
            <template slot-scope="scope">
              <el-button
                size="mini"
                @click="setOfflineSalesOrderDetail(scope.$index, scope.row)"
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
import { fetchList, getOrderDetail } from "@/api/shop/order";
import {formatDate} from '@/utils/date';
import Template from "@/api/shop/template";
import { listCustomer } from "@/api/erp/customer";
import { OrderStatusEnum, PayTypeEnum, SourceType,OrderStatusOverseasEnum} from '@/enums/shop/orderEnum'
import {listSupplierForOptions} from '@/api/erp/supplier';

const defaultListQuery = {
  pageNum: 1,
  pageSize: 10,
  beginTime: null,
  endTime: null,
  id: null,
  memberPhone: null,
  warehouseType: null,
  payType: null,
  orderSn: null,
  beginPayTime: null,
  endPayTime: null,
};
export default {
  name: "offlineSalesOrderComponent",
  props: ['queryParams'],
  components: {Template},
  data() {
    return {
      dateRange: [],
      payDateRange: [],
      listQuery: Object.assign({}, defaultListQuery),
      listLoading: true,
      list: null,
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
    formatPayType(code) {
      for (const o of PayTypeEnum) {
        if (o.code === code) {
          return o.name;
        }
      }
    },
    formatSourceType(code) {
      for (const o of SourceType) {
        if (o.code === code) {
          return o.name;
        }
      }
    },
    formatStatus(code) {
      let statuss = OrderStatusOverseasEnum;
      if(process.env.VUE_APP_PLATFORM_TYPE === 'CN'){
        statuss = OrderStatusEnum;
      }
      for (const o of statuss) {
        if (o.code === code) {
          return o.name;
        }
      }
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
      this.payDateRange = [];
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
      this.listQuery.status = this.queryParams.status;
      this.listQuery.sourceType = this.queryParams.sourceType;
      this.listQuery.querySource = 1;
      this.listQuery.isDailySettlement = 0;
      this.addDateRange(this.dateRange, this.payDateRange);
      fetchList(this.listQuery).then(response => {
        console.log(response.rows)
        this.listLoading = false;
        this.list = response.rows;
        this.total = response.total;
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
    setOfflineSalesOrderDetail(rowIndex, row) {
      getOrderDetail(row.id).then(response => {
        row.productList = response.data.orderItemList;
        this.$emit("setOfflineSalesOrder", row);
      });
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },
    //时间
    addDateRange(createTimeRange, payDateRange) {
      if (null != createTimeRange && '' !== createTimeRange) {
        this.listQuery.beginTime = createTimeRange[0]
        this.listQuery.endTime = createTimeRange[1]
      }
      if (null != payDateRange && '' !== payDateRange) {
        this.listQuery.beginPayTime = payDateRange[0]
        this.listQuery.endPayTime = payDateRange[1]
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



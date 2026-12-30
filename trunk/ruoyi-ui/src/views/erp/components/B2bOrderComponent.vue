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
            <el-form-item label="内部销售单编号：">
              <el-input
                @blur="cleanValue(listQuery.b2bOrderId)"
                v-model="listQuery.b2bOrderId" class="input-width" placeholder="内部销售单编号"></el-input>
            </el-form-item>
            <!-- <el-form-item label="客户" prop="customerId">
              <el-select v-model="listQuery.customerId" placeholder="请选择客户" clearable size="small">
                <el-option
                  v-for="dict in customerOptions"
                  :key="dict.id"
                  :label="dict.name"
                  :value="dict.id"
                />
              </el-select>
            </el-form-item> -->
            <el-form-item label="平台" prop="toPlatformId">
              <el-select v-model="listQuery.toPlatformId" placeholder="请选择平台" clearable size="small">
                <el-option
                  v-for="dict in platformIdOptions"
                  :key="dict.platformId"
                  :label="dict.platformName"
                  :value="dict.platformId"
                />
              </el-select>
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
          <!--        <el-table-column type="selection" width="60" align="center"></el-table-column>-->
          <el-table-column label="内部销售单号" width="100px" align="center">
            <template slot-scope="scope">{{scope.row.id}}</template>
          </el-table-column>
          <!-- <el-table-column label="客户" width="300px" align="center">
            <template slot-scope="scope">{{scope.row.customerName}}</template>
          </el-table-column> -->
          <el-table-column label="平台" width="300px" align="center">
            <template slot-scope="scope">{{scope.row.toPlatformName}}</template>
          </el-table-column>
          <el-table-column label="创建时间" align="center">
            <template slot-scope="scope">{{scope.row.createTime | formatCreateTime}}</template>
          </el-table-column>
          <el-table-column label="操作" align="center">
            <template slot-scope="scope">
              <el-button
                size="mini"
                @click="setTakeDelivery(scope.$index, scope.row)"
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
import { listOrder, getOrder } from "@/api/erp/b2bOrder";
import {formatDate} from '@/utils/date';
import { listPlatform } from '@/api/erp/warehouse'
import Template from "@/api/shop/template";
import { listCustomer } from "@/api/erp/customer";
import {PayTypeEnum} from "@/enums/shop/orderEnum"

// 面額校驗（保留兩位小數）
const validateAmount = (rule, value, callback) => {
  if (!value) {
    return callback(new Error('只能是正数，限2位小数'));
  }
  setTimeout(() => {
    if (!Number(value)) {
      callback(new Error('只能是正数，限2位小数'));
    } else {
      const re = /^((0{1}\.\d{1,2})|([1-9]\d*\.{1}\d{1,2})|([1-9]+\d*))$/;
      const rsCheck = re.test(value);
      if (!rsCheck) {
        callback(new Error('只能是正数，限2位小数'));
      } else if (Number(value) > 99999999) {
        callback(new Error('不能超过 99,999,999 元'));
      } else {
        callback();
      }
    }
  }, 0);
};

const defaultListQuery = {
  pageNum: 1,
  pageSize: 10,
  b2bOrderId: null,
  customerId: null,
  paymentType: null,
  toPlatformId: null,
  createBeginTime: null,
  createEndTime: null,
};
export default {
  name: "B2bOrderComponent",
  props: ['queryParams'],
  components: {Template},
  data() {
    return {
      dateRange: [],
      listQuery: Object.assign({}, defaultListQuery),
      listLoading: true,
      list: null,
      total: null,
      operateType: null,
      warehouseTypeOptions:[],
      multipleSelection: [],
      //客户字典
      customerOptions: [],
      // 平台列表字典
      platformIdOptions: [],
      //支付方式字典
      payTypeOptions: PayTypeEnum,
      closeOrder:{
        dialogVisible:false,
        content:null,
        orderIds:[]
      },
      logisticsDialogVisible:false,
      logisticsTrackingList:[],
      currentOrder:null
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
    //获取平台列表
    this.getPlatformOptions()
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
    handleViewOrder(index, row){
      console.log("dafd",row)
      this.$router.push({path:'/shop/order/takeDelivery/recordDetail',query:{id:row.id}})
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
    getList() {
      this.listLoading = true;
      this.listQuery.warehouseId = this.queryParams.warehouseId;
      this.listQuery.warehouseSubId = this.queryParams.warehouseSubId;
      this.listQuery.statusList = this.queryParams.statusList;
      // this.listQuery.stockOutStatus = this.queryParams.stockOutStatus;
      this.listQuery.isStockOut = this.queryParams.isStockOut;
      this.addDateRange(this.dateRange);
      console.log('this.listQuery',this.listQuery)
      listOrder(this.listQuery).then(response => {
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
    setTakeDelivery(rowIndex, row) {
      getOrder(row.id).then(response => {
        row.productList = response.data.b2bOrderDetailModelList;

        this.$emit("setB2bOrder", row);
      });
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },
    //获取平台列表
    getPlatformOptions() {
      listPlatform().then(response => {
        this.platformIdOptions = response.data
      })
    },
    //时间
    addDateRange(createTimeRange) {
      if (null != createTimeRange && '' != createTimeRange) {
        this.listQuery.createBeginTime = createTimeRange[0]
        this.listQuery.createEndTime = createTimeRange[1]
      }
    },
    cleanValue(value){
      this.listQuery.b2bOrderId = value.replace(/[^\d]/g,'');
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



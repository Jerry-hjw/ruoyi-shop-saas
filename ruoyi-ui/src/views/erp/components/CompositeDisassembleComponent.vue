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
          <el-form :inline="true" :model="listQuery" size="small" label-width="160px">
            <el-form-item label="拆装单号：">
              <el-input
                @blur="cleanValue(listQuery.id)"
                v-model="listQuery.id" class="input-width" placeholder="拆装单号"></el-input>
            </el-form-item>
            <el-form-item label="商品名称：">
              <el-input
                v-model="listQuery.productName" class="input-width" placeholder="请输入商品名称"></el-input>
            </el-form-item>
            <el-form-item label="商品货号：">
              <el-input
                v-model="listQuery.productCode" class="input-width" placeholder="请输入商品货号"></el-input>
            </el-form-item>
            <el-form-item label="RFID：">
              <el-input
                v-model="listQuery.rfid" class="input-width" placeholder="请输入商品RFID"></el-input>
            </el-form-item>
<!--            <el-form-item label="创建时间：" prop="dateRange">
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
            </el-form-item>-->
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
          <el-table-column label="拆装单号" align="center">
            <template slot-scope="scope">{{scope.row.id}}</template>
          </el-table-column>
          <el-table-column label="商品编号" align="center">
            <template slot-scope="scope">{{scope.row.compositeProductId}}</template>
          </el-table-column>
          <el-table-column label="商品名称" align="center">
            <template slot-scope="scope">{{scope.row.productName}}</template>
          </el-table-column>
          <el-table-column label="商品货号" align="center">
            <template slot-scope="scope">{{scope.row.productCode}}</template>
          </el-table-column>
          <el-table-column label="RFID" align="center">
            <template slot-scope="scope">{{scope.row.rfid}}</template>
          </el-table-column>
          <el-table-column label="创建时间" align="center">
            <template slot-scope="scope">{{scope.row.createTime | formatCreateTime}}</template>
          </el-table-column>
          <el-table-column label="操作" align="center">
            <template slot-scope="scope">
              <el-button
                size="mini"
                @click="setDisassembleDetail(scope.$index, scope.row)"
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
import { listDisassemble, getDisassembleDetail } from "@/api/erp/disassemble";
import {formatDate} from '@/utils/date';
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
  createBeginTime: null,
  createEndTime: null,
  id: null,
  productName: null,
  productCode: null,
  rfid: null,
};
export default {
  name: "CompositeDisassembleComponent",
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
      this.listQuery.status = this.queryParams.status;
      this.listQuery.isStockIn = 1;
      this.addDateRange(this.dateRange);
      listDisassemble(this.listQuery).then(response => {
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
    setDisassembleDetail(rowIndex, row) {
      getDisassembleDetail(row.compositeWarehouseProductId).then(response => {
        row.productList = response.data;
        this.$emit("setCompositeDisassemble", row);
      });
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },
    //时间
    addDateRange(createTimeRange) {
      if (null != createTimeRange && '' != createTimeRange) {
        this.listQuery.createTimeBegin = createTimeRange[0]
        this.listQuery.createTimeEnd = createTimeRange[1]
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



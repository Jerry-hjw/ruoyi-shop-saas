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
          <el-form-item label="提货单编号：">
            <el-input
              @blur="cleanValue(listQuery.queryId)"
              v-model="listQuery.queryId" class="input-width" placeholder="提货单编号"></el-input>
          </el-form-item>
          <el-form-item label="提货码：">
            <el-input v-model="listQuery.pickUpSn" class="input-width" placeholder="提货码"></el-input>
          </el-form-item>
          <el-form-item label="订单编号：">
            <el-input v-model="listQuery.orderSn" class="input-width" placeholder="订单编号"></el-input>
          </el-form-item>

          <el-form-item label="提货时间：" prop="dateRange">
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
          <el-form-item label="订单状态：">
            <el-select v-model="listQuery.orderStatus" class="input-width" placeholder="全部" filterable clearable>
              <el-option v-for="item in statusOptions"
                         :key="item.value"
                         :label="item.label"
                         :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>
          <!-- <el-form-item label="提货状态：">
            <el-select v-model="listQuery.status" class="input-width" placeholder="全部" filterable clearable>
              <el-option v-for="item in pickUpStatusOptions"
                         :key="item.value"
                         :label="item.label"
                         :value="item.value">
              </el-option>
            </el-select>
          </el-form-item> -->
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
        <el-table-column label="提货单编号" width="100px" align="center">
          <template slot-scope="scope">{{scope.row.id}}</template>
        </el-table-column>
        <el-table-column label="提货码" width="300px" align="center">
          <template slot-scope="scope">{{scope.row.pickUpSn}}</template>
        </el-table-column>
        <el-table-column label="创建时间" align="center">
          <template slot-scope="scope">{{scope.row.createTime | formatCreateTime}}</template>
        </el-table-column>
        <el-table-column label="提货状态" align="center" v-if="false">
          <template slot-scope="scope">{{scope.row.status | formatPickUpStatus}}</template>
        </el-table-column>
        <el-table-column label="提货地点" align="center">
          <template slot-scope="scope">{{scope.row.point}} {{scope.row.pickUpPoint}}</template>
        </el-table-column>
        <el-table-column label="用户账号" align="center">
          <template slot-scope="scope">{{scope.row.memberName}}</template>
        </el-table-column>
        <el-table-column label="订单编号" align="center">
          <template slot-scope="scope">{{scope.row.orderSn}}</template>
        </el-table-column>
        <el-table-column label="订单金额" align="center">
          <template slot-scope="scope">{{getCurrency()}} {{scope.row.totalAmount}}</template>
        </el-table-column>
        <el-table-column label="订单状态" align="center" v-if="false">
          <template slot-scope="scope">{{scope.row.orderStatus | formatStatus}}</template>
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
import {
  getTakeRecordList,
  getRecordDetail,
  getDetail,
  getDetailByQuery,
  getDetailForStockIn
} from '@/api/shop/takeDelivery'

import {formatDate} from '@/utils/date';
import Template from "@/api/shop/template";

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
  orderSn: null,
  pickUpSn: null,
  status: null,
  createTime: null,
  orderStatus: null,
};
export default {
  name: "takeDeliveryListComponent",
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
      closeOrder:{
        dialogVisible:false,
        content:null,
        orderIds:[]
      },
      statusOptions: [
        {
          label: '待付款',
          value: 0
        },
        {
          label: '待发货',
          value: 1
        },
        {
          label: '已发货',
          value: 2
        },
        {
          label: '已收货',
          value: 3
        },
        {
          label: '已取消',
          value: 4
        },
        {
          label: '已完成',
          value: 5
        },
        {
          label: '已退款',
          value: 6
        },
      ],
      pickUpStatusOptions: [
        {
          label: '待取货',
          value: 0
        },
        {
          label: '已提货',
          value: 1
        },
        {
          label: '已取消',
          value: 2
        },
      ],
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
    this.getList();

  },
  filters: {
    formatCreateTime(time) {
      let date = new Date(time);
      return formatDate(date, 'yyyy-MM-dd hh:mm:ss')
    },
    formatStatus(value) {
      if (value === 1) {
        return '待发货';
      } else if (value === 2) {
        return '已发货';
      } else if (value === 3) {
        return '已收货';
      } else if (value === 4) {
        return '已取消';
      } else if (value === 5) {
        return '已完成';
      } else if (value === 6) {
        return '已退款';
      } else {
        return '待付款';
      }
    },
    formatPickUpStatus(val) {
      if (val === 1) {
        return '已提货'
      } else if (val === 2) {
        return '已取消'
      } else {
        return '待取货'
      }
    }

  },
  methods: {

    handleResetSearch() {
      this.listQuery = Object.assign({}, defaultListQuery);
      this.dateRange = [];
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
      this.listQuery.status = this.queryParams.status;
      this.listQuery.StockOutStatusList = this.queryParams.StockOutStatusList;
      this.listQuery.queryType = this.queryParams.type;
      console.log('this.listQuery',this.listQuery)
      getTakeRecordList(this.addDateRange(this.listQuery, this.dateRange)).then(response => {
        this.listLoading = false;
        this.list = response.rows;
         console.log("111111111",this.list)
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
      //this.currentRow = row;
      console.log('take delivery id ' + row.id);
      let query = {
        id:row.id,
        warehouseId:this.listQuery.warehouseId,
        warehouseSubId:this.listQuery.warehouseSubId

      }
      console.log('query',query)
      if (this.listQuery.queryType == 1) {
        getDetailForStockIn(query).then(response=>{
          var takeDelivery = response.data;
          let len = takeDelivery.erpTakeDeliveryItems.length;
          row.productList = [];
          if (this.listQuery.queryType == 0) {
            for (let i = 0; i < takeDelivery.erpTakeDeliveryItems.length; i++) {
              let  item = takeDelivery.erpTakeDeliveryItems[i];
              row.productList.push(item);

            }
          }else{
            console.log('takeDelivery ', takeDelivery);
            takeDelivery.erpTakeDeliveryItems.forEach(item=>{
              if (item.outQty>0){
                row.productList .push(item)
              }
            })
          }
          this.$emit("setTakeDelivery", row);
        });
      }else{
        getDetailByQuery(query).then(response=>{
          var takeDelivery = response.data;
          let len = takeDelivery.erpTakeDeliveryItems.length;
          row.productList = [];
          if (this.listQuery.queryType == 0) {
            for (let i = 0; i < takeDelivery.erpTakeDeliveryItems.length; i++) {
              let  item = takeDelivery.erpTakeDeliveryItems[i];
              // if (item.lockQty == null) {
              //   item.lockQty = 0;
              // }
              // if (item.stockQty == null) {
              //   item.stockQty = 0;
              // }
              // let qty = item.lockQty+item.stockQty
              // if (qty==0) {
              //   this.$message({
              //     message: "请检查选择的子仓库库存是否充足",
              //     type: 'error',
              //     duration: 1000
              //   });
              //   return;
              // }
              // let toOutQty = item.takeCount-item.outQty
              // //item.takeCount
              // console.log('item.takeCount',item.takeCount)
              // console.log('item.lockQty',item.takeCount)
              //
              // if (item.takeCount>0 && toOutQty <= 0) {
              //   this.$message({
              //     message: "该商品："+item.productName+"已提货完成",
              //     type: 'error',
              //     duration: 1000
              //   });
              //   return ;
              // }
              row.productList.push(item);

            }
          }else{
            console.log('takeDelivery ', takeDelivery);
            takeDelivery.erpTakeDeliveryItems.forEach(item=>{
              if (item.outQty>0){
                row.productList .push(item)
              }
            })
          }
          this.$emit("setTakeDelivery", row);
        });
      }
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },
    cleanValue(value){
      this.listQuery.queryId = value.replace(/[^\d]/g,'');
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



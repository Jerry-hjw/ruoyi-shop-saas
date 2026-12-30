<template> 
  <div class="app-container">
  <div class="app-container">
    <el-card class="filter-container" shadow="never" >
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
          <el-form-item label="发货单编号：">
            <el-input v-model="listQuery.deliveryId" class="input-width" onkeyup="this.value=this.value.replace(/[^\d]/g,'');"
               placeholder="发货单编号">
            </el-input>
          </el-form-item>
          <el-form-item label="订单编号：">
            <el-input v-model="listQuery.orderSn" class="input-width" placeholder="订单编号"></el-input>
          </el-form-item>
          <el-form-item label="收货人手机号：">
            <el-input v-model="listQuery.receiverPhone" class="input-width" placeholder="收货人手机号"></el-input>
          </el-form-item>
          <!-- <el-form-item label="快递单号：">
            <el-input v-model="listQuery.deliverySn" class="input-width" placeholder="快递单号"></el-input>
          </el-form-item>
          <el-form-item label="快递公司：">
            <el-select v-model="listQuery.deliveryCompany" class="input-width" placeholder="全部" clearable>
              <el-option v-for="item in orderTypeOptions"
                         :key="item.id"
                         :label="item.companyName"
                         :value="item.id">
              </el-option>
            </el-select>
          </el-form-item> -->
          <el-form-item label="创建时间：">
            <el-date-picker
              class="input-width"
              v-model="listQuery.createTime"
              value-format="yyyy-MM-dd"
              type="date"
              placeholder="请选择时间">
            </el-date-picker>
            -
            <el-date-picker
              class="input-width"
              v-model="listQuery.createTimeEnd"
              value-format="yyyy-MM-dd"
              type="date"
              placeholder="请选择时间">
            </el-date-picker>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
    <div class="table-container">
      <el-table ref="orderTable"
                :data="shopOrderDeliveryList"
                style="width: 100%;"
                @selection-change="handleSelectionChange"
                v-loading="listLoading" border>
        <!-- <el-table-column type="selection" width="60" align="center"></el-table-column> -->
         <el-table-column label="发货单编号" prop="deliveryId" width="90" align="center" />
        <el-table-column label="订单编号" width="180" align="center" prop="orderSn" />
        <el-table-column label="收货人姓名" width="130" align="center" prop="receiverName" />
        <el-table-column label="收货人手机号" width="130" align="center" prop="receiverPhone" />
        <el-table-column label="收货地址" align="center" prop="receiverDetailAddress" >
            <template slot-scope="scope">{{scope.row.receiverProvince + '   ' + scope.row.receiverCity + '   ' + scope.row.receiverRegion + '   ' + scope.row.receiverDetailAddress}}</template>
        </el-table-column>
        <el-table-column label="创建时间" width="180" align="center" prop="deliveryOrderCreateTime" />
        <!-- <el-table-column label="快递公司" width="100" align="center" prop="deliveryCompany" />
        <el-table-column label="快递单号" width="140" align="center" prop="deliverySn" />
        <el-table-column label="发货单状态" width="90" align="center" prop="deliveryStatus"> -->
          <!-- <template slot-scope="scope">{{scope.row.deliveryStatus | formatStatus}}</template>
        </el-table-column> -->
        <el-table-column label="操作" width="100" align="center">
          <template slot-scope="scope">
            <el-button
              size="mini"
              @click="setShopOrder(scope.$index, scope.row)"
            >选 择</el-button>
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
import {deliverFetchList, getOrderDetail, companyAll, getOrderDetailByWarehouseSubId} from '@/api/shop/order'
  import {formatDate} from '@/utils/date';
  let that;
  const defaultListQuery = {
    pageNum: 1,
    pageSize: 10,
    id:null,
    orderSn: null,
    warehouseType: null,
    receiverKeyword: null,
    status: null,
    orderType: null,
    sourceType: null,
    createTime: null,
    warehouseId: null,
    warehouseSubId: null
  };
  export default {
    name: "orderDeliveryList",
    props: ['queryParams'],
    components:{},
    data() {
      return {
        listQuery: Object.assign({}, defaultListQuery),
        listLoading: true,
        shopOrderDeliveryList:[],
        list: null,
        total: null,
        file: null,
        showPrise:true,
        operateType: null,
        multipleSelection: [],
        companyName:null,
        orderTypeOption:'',
        tableData: [{

        }],
        delivery:{
          open:false,
          title:'',
          content:null,
        },
        closeOrder:{
          dialogVisible:false,
          content:null,
          orderIds:[]
        },
        statusOptions: [
          {
            label: '待发货',
            value: 7
          },
          {
            label: '已发货',
            value: 8
          },
          {
            label: '已收货',
            value: 9
          },
          {
            label: '已取消',
            value: 10
          },
          {
            label: '发货中',
            value: 11
          },
        ],
        mytext:[],
        mytext2:[],
        iputFile:null,
        orderTypeOptions: [],
        sourceTypeOptions: [
          {
            label: 'PC订单',
            value: 0
          },
          {
            label: 'APP订单',
            value: 1
          }
        ],
        // 表单参数
        form: {

        },
        persons:Object.assign({}, defaultListQuery),
        operateOptions: [
          {
            label: "批量发货",
            value: 1
          },
          {
            label: "关闭订单",
            value: 2
          },
          {
            label: "删除订单",
            value: 3
          }
        ],
        logisticsDialogVisible:false
      }
    },
    watch: {
      queryParams(val, newval) {
        //监听传输过来的值
        this.getList();
      }
    },
    created() {
      that=this;
      let formData = new FormData();
      companyAll(formData).then(response=>{
        this.orderTypeOptions=response.rows;
      });
      console.log('queryParams',this.queryParams)

      this.getList();
    },
    filters: {
      getOrderSn(value){
        for (let i=0;i<that.list.length;i++){
          if (that.list[i].id == value){
            return that.list[i].orderSn;
          }
        }
      },
      getReceiverName(value){
        for (let i=0;i<that.list.length;i++){
          if (that.list[i].id == value){
            return that.list[i].receiverName;
          }
        }
      },
      getReceiverPhone(value){
        for (let i=0;i<that.list.length;i++){
          if (that.list[i].id == value){
            return that.list[i].receiverPhone;
          }
        }
      },
      formatCreateTime(time) {
        let date = new Date(time);
        return formatDate(date, 'yyyy-MM-dd hh:mm:ss')
      },
      getByCompanyName(value){
        if (value == null){
          return  "";
        }
        let companyList=JSON.parse(value);
        var companyNameList="";
        var companyName="";
        if (companyList != null){
          for (var i=0;i<companyList.length;i++){
            for (var j=0;j<that.orderTypeOptions.length;j++){
              if(companyList[i].id==that.orderTypeOptions[j].id){
                companyName=that.orderTypeOptions[j].companyName;
              }
            }
            if (companyNameList !=null && companyNameList!=""){
              companyNameList=companyNameList+","+companyName;
            }else {
              companyNameList=companyName;
            }
          }
        }
        return companyNameList;
      },
      getdeliverySn(value){
        if (value == null){
          return "";
        }
        let companyList=JSON.parse(value);
        var companyIdList="";
        var companyId="";
        for (var i=0;i<companyList.length;i++){
          companyId = companyList[i].deliverySn;
          if (companyIdList !=null && companyIdList!=""){
            companyIdList=companyIdList+","+companyId;
          }else {
            companyIdList=companyId;
          }
        }
        return companyIdList;
      },
      formatStatus(value) {
        console.log(value)
        if (value === 7) {
          return '待发货';
        } else if (value === 8) {
          return '已发货';
        } else if (value === 9) {
          return '已收货';
        } else if (value === 10) {
          return '已取消';
        } else if (value === 11) {
          return '发货中';
        }else {
          return '待付款';
        }
      },
      formatReceiver(value){
        for (let i=0;i<that.list.length;i++){
          if (that.list[i].id == value){
            return that.list[i].receiverProvince+" "+that.list[i].receiverCity+" "+that.list[i].receiverDetailAddress
          }
        }
      }
    },
    methods: {
      handleResetSearch() {
        this.listQuery = Object.assign({}, defaultListQuery);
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
      getList() {
        this.listLoading = true;
        this.shopOrderDeliveryList=[];
        this.listQuery.warehouseId = this.queryParams.warehouseId;
        //this.listQuery.warehouseSubId = this.queryParams.warehouseSubId;
        this.listQuery.status = this.queryParams.status;
        this.listQuery.warehouseType = this.queryParams.warehouseType;
        deliverFetchList(this.listQuery).then(response => {
          this.listLoading = false;
          this.list = response.rows;
          var len = this.list.length;
          for (var i=0;i<len;i++) {

            this.shopOrderDeliveryList.push(this.list[i]);
            // let orderDeliveryList=this.list[i].shopOrderDeliveryList;
            // var dLen = orderDeliveryList.length;
            //  for (var d=0;d<dLen;d++) {
            //     orderDeliveryList[d].orderSn = this.list[i].orderSn;
            //     this.shopOrderDeliveryList.push(orderDeliveryList[d]);
            //  }
          }
          // this.list.forEach(item =>{
          //   let orderDeliveryList=item.shopOrderDeliveryList;
          //   orderDeliveryList.forEach(item2 =>{
          //     item2.orderSn = item.orderSn;
          //     this.shopOrderDeliveryList.push(item2)
          //   })
          // })
          this.total = response.total;
          if (this.list.length>0){
            this.showPrise=false;
          }else {
            this.showPrise=true;
          }
        });
      },
      setShopOrder(rowIndex, row) {
        //this.currentRow = row;
        console.log('order id ' + row.id);
        this.listQuery.warehouseSubId = this.queryParams.warehouseSubId;
        let query={
          orderId : row.orderId,
          warehouseSubId:this.listQuery.warehouseSubId
        }
        console.log('query',query)
        getOrderDetailByWarehouseSubId(query).then(response => {
          var order = response.data;
          var len = order.orderItemList.length;
         

          if (len == 0) {
            this.$message({
              message: "请检查选择的子仓库库存是否充足",
              type: 'error',
              duration: 1000
            });
            return;
          }

          /*var item = null;
          var itemArr = [];
          for (var i = 0; i < len; i++) {
              item = order.orderItemList[i];
          }*/
          // row.productList = itemArr;

          //row.productList = order.orderItemList;
          row.productList = [];
          let isCanCreateStockOut = false;
          for (let itx = 0; itx < len; itx++) {

            let productItem = order.orderItemList[itx];
            console.log('productItem', productItem)
            if (productItem.outQty == null) {
              productItem.outQty = 0;
            }
            if (productItem.toOutQty == null) {
              productItem.toOutQty = 0;
            }
            //检查商品是否都已出仓
            if (productItem.deliveryProductQuantity > productItem.outQty) {
                isCanCreateStockOut = true;
                row.productList.push(productItem);
            }

          }

          if(isCanCreateStockOut == false && order.erpStockOutList != null && order.erpStockOutList.length > 0){
            this.$message({
              message: "该订单已存在出仓单",
              type: 'error',
              duration: 1000
            });
            return ;
          }

          this.$emit("setShopOrder", row);
        });



      },
    }
  }
</script>
<style scoped>
  .input-width {
    width: 203px;
  }
  .btn-add{
     float:right;
    margin-left: 10px;
   }
  .file input {
    width:261px;
    height:27px;
    opacity:0;
    filter:Alpha(Opacity=0);
    position:absolute;
    margin-left:-0px;
  }
  .size13 input {
    width:200px;
    background:#FFF;
    height:25px;
    line-height:25px;
    padding-left:5px;
    border:1px solid #c3d7ef;
  }

  .filebtn{
    margin-left:5px;
    width:64px;
    height:0px;
    border:0px;
  }
  #button1 {
    margin-left:5px;
    padding-bottom: 20px;
    /*width:64px;*/
    height:20px;
    border:0px;
  }
  .set1 li {
    margin-top:15px;
    width:100%;
    float:left;
    /*overflow:hidden;*/
  }
  .button2{
    margin-top: 40px;
    font-size: 10px;
    margin-left: 400px;
    /*float: right;*/
  }
</style>



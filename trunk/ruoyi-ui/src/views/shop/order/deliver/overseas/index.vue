<template> 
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
          <el-form-item label="收货人手机号：">
            <el-input v-model="listQuery.receiverPhone" class="input-width" placeholder="收货人手机号"></el-input>
          </el-form-item>
          <el-form-item label="快递单号：">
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
          </el-form-item>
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
          <el-form-item label="发货单状态：">
            <el-select v-model="listQuery.status" class="input-width" placeholder="全部" clearable>
              <el-option v-for="item in statusOptions"
                         :key="item.value"
                         :label="item.label"
                         :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
    <el-card class="operate-container" shadow="never">
      <i class="el-icon-tickets"></i>
      <span>数据列表</span>
      <el-button size="mini" type="primary" class="btn-add" @click="batchDelivery()">批量发货</el-button>
      <el-button size="mini" type="primary" class="btn-add" @click="handleSelectProduct()">导出报表</el-button>
    </el-card>
    <div class="table-container">
      <el-table ref="orderTable"
                :data="shopOrderDeliveryList"
                style="width: 100%;"
                @selection-change="handleSelectionChange"
                v-loading="listLoading" border>
        <el-table-column type="selection" width="60" align="center"></el-table-column>
        <el-table-column label="订单编号" width="180" align="center">
          <template slot-scope="scope">{{scope.row.orderId | getOrderSn}}</template>
        </el-table-column>
        <el-table-column label="收货人姓名" width="180" align="center">
          <template slot-scope="scope">{{scope.row.orderId | getReceiverName}}</template>
        </el-table-column>
        <el-table-column label="收货人手机号" width="180" align="center">
          <template slot-scope="scope">{{scope.row.orderId | getReceiverPhone}}</template>
        </el-table-column>
        <el-table-column label="收货地址" width="180" align="center">
          <template slot-scope="scope">{{scope.row.orderId |formatReceiver}}</template>
        </el-table-column>
        <el-table-column label="创建时间" width="180" align="center">
          <template slot-scope="scope">{{scope.row.createTime| formatCreateTime}}</template>
        </el-table-column>
        <el-table-column label="快递公司" align="center">
          <template slot-scope="scope">{{scope.row.waybillNumber |getByCompanyName}}</template>
        </el-table-column>
        <el-table-column label="快递单号" align="center">
          <template slot-scope="scope">{{scope.row.waybillNumber | getdeliverySn}}</template>
        </el-table-column>
        <el-table-column label="发货单状态" width="120" align="center">
          <template slot-scope="scope">{{scope.row.deliveryStatus | formatStatus}}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center">
          <template slot-scope="scope">
            <el-button
              size="mini"
              @click="handleViewOrder(scope.$index, scope.row)"
            >查看订单</el-button>
            <el-button
              size="mini"
              @click="handleCloseOrder(scope.$index, scope.row)"
              v-show="scope.row.deliveryStatus===7 || scope.row.deliveryStatus===11 ">发货</el-button>
            <el-button
              size="mini"
              @click="handleCloseOrder(scope.$index, scope.row)"
              v-show="scope.row.deliveryStatus===8">修改发货信息</el-button>
<!--            <el-button-->
<!--              size="mini"-->
<!--              @click="handleViewLogistics(scope.$index, scope.row)"-->
<!--              v-show="scope.row.status===2||scope.row.status===3">物流跟踪</el-button>-->
<!--            <el-button-->
<!--              size="mini"-->
<!--              type="danger"-->
<!--              @click="handleDeleteOrder(scope.$index, scope.row)"-->
<!--              v-show="scope.row.status===4">删除订单</el-button>-->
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
<!--    导入报表弹框-->
    <el-dialog :title="delivery.title" :visible.sync="delivery.open" width="500px" append-to-body>
      <div class="personalupload_top">
        <ul class="set1" id="advert_img" style="">
          <li>上传文件</li>
          <li>
            <span class="size13">
              <input v-model="mytext2" name="textfield" type="text" id="textfield1" readonly="readonly">
            </span>
              <el-button  name="button" type="primary" id="button1" round>浏览</el-button>
<!--              <button name="button" type="primary" id="button1">浏览</button>-->
            <span style="float:left;" class="file">
              <input
                name="receipts"
                v-on:change="handlePreview($event)"
                type="file"
                multiple="multiple"
                ref="file"
                id="receipts"
                size="45">
              </input>
            </span>
          </li>
        </ul>
        <div class="submit">
          <el-button class="button2" @click="submitButton()" type="primary">确认</el-button>
        </div>
      </div>
    </el-dialog>
    <el-dialog
      title="添加发货信息"
      :visible.sync="closeOrder.dialogVisible" width="30%">
      <el-button
        type="primary"
        @click="handleAdd"
      >添加</el-button>
      <el-table ref="deliverOrderTable"
                style="width: 100%;"
                 :data="tableData" border>
        <el-table-column label="配送方式" align="center">
          <template slot-scope="scope">
            <el-select v-model="scope.row.id" placeholder="请选择物流公司" clearable>
              <el-option v-for="item in orderTypeOptions"
                         :key="item.id"
                         :label="item.companyName"
                         :value="item.id">
              </el-option>
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="物流单号" align="center">
          <template slot-scope="scope">
            <el-input size="small" v-model="scope.row.deliverySn"></el-input>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="100px">
          <template slot-scope="scope">
            <el-button
              type="primary"
              @click="handleDelete(scope.$index)"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <span slot="footer" class="dialog-footer">
        <el-button @click="closeOrder.dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleCloseOrderConfirm">确 定</el-button>
      </span>
    </el-dialog>
    <logistics-dialog v-model="logisticsDialogVisible"></logistics-dialog>
  </div>
</template>
<script>
  import {deliverFetchList,getdDliverByOrderId,closeOrder,deleteOrder,warehouseDeliveryReport,batchDelivery,getByCompanyId,companyAll} from '@/api/shop/order'
  import {formatDate} from '@/utils/date';
  import LogisticsDialog from '@/views/shop/order/components/logisticsDialog';
  import axios from 'axios';
  let that;
  const defaultListQuery = {
    pageNum: 1,
    pageSize: 10,
    orderSn: null,
    receiverPhone:null,
    warehouseType:2,
    receiverKeyword: null,
    status: null,
    orderType: null,
    sourceType: null,
    createTime: null,
  };
  export default {
    name: "orderList",
    components:{LogisticsDialog},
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
    created() {
      that=this;
      let formData = new FormData();
      companyAll(formData).then(response=>{
        this.orderTypeOptions=response.rows;
      });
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
      //删除按钮
      handleDelete(index){
        this.$delete(this.tableData,index);
      },
      //点击添加按钮
      handleAdd(){
        this.tableData.push({})
      },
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
      handleViewOrder(index, row){
        this.$router.push({path:'/shop/order/deliver/orderDetail',query:{id:row.id}})
      },
      handleCloseOrder(index, row){
        this.closeOrder.dialogVisible=true;
        if (row.waybillNumber != null){
          this.tableData = JSON.parse(row.waybillNumber);
        }
        this.closeOrder.orderIds=[row.id];
      },
      handleDeliveryOrder(index, row){
        let listItem = this.covertOrder(row);
        this.$router.push({path:'/shop/order/deliverOrderList',query:{list:[listItem]}})
      },
      handleViewLogistics(index, row){
        this.logisticsDialogVisible=true;
      },
      handleDeleteOrder(index, row){
        let ids=[];
        ids.push(row.id);
        this.deleteOrder(ids);
      },
      handleBatchOperate(){
        if(this.multipleSelection==null||this.multipleSelection.length<1){
          this.$message({
            message: '请选择要操作的订单',
            type: 'warning',
            duration: 1000
          });
          return;
        }
        if(this.operateType===1){
          //批量发货
          let list=[];
          for(let i=0;i<this.multipleSelection.length;i++){
            if(this.multipleSelection[i].status===1){
              list.push(this.covertOrder(this.multipleSelection[i]));
            }
          }
          if(list.length===0){
            this.$message({
              message: '选中订单中没有可以发货的订单',
              type: 'warning',
              duration: 1000
            });
            return;
          }
          this.$router.push({path:'/shop/deliverOrderList',query:{list:list}})
        }else if(this.operateType===2){
          //关闭订单
          this.closeOrder.orderIds=[];
          for(let i=0;i<this.multipleSelection.length;i++){
            this.closeOrder.orderIds.push(this.multipleSelection[i].id);
          }
          this.closeOrder.dialogVisible=true;
        }else if(this.operateType===3){
          //删除订单
          let ids=[];
          for(let i=0;i<this.multipleSelection.length;i++){
            ids.push(this.multipleSelection[i].id);
          }
          this.deleteOrder(ids);
        }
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
      handleCloseOrderConfirm() {
        if (this.tableData.length <= 0){
            this.$message({
              message: '请先填写快递信息',
              type: 'warning',
              duration: 1000
            });
            return;
        }
        //删除空对象
        for (let i = 0;i<this.tableData.length;i++){
          let obj = this.tableData[i];
          if (obj.id == null){
            this.tableData.splice(i,1);
            i--
          }
        }
        if (this.tableData.length <= 0){
          this.$message({
            message: '请先填写快递信息',
            type: 'warning',
            duration: 1000
          });
          return;
        }
        let params = new URLSearchParams();
        params.append('orderId', this.closeOrder.orderIds);
        params.append('expressCompanyModel',JSON.stringify(this.tableData));
        getdDliverByOrderId(params).then(response=>{
          this.tableData = [];
          this.closeOrder.orderIds = [];
          this.closeOrder.dialogVisible = false
            this.$message({
              message: '修改成功',
              type: 'success',
              duration: 1000
            })
          this.getList();
        })
      },
      getList() {
        this.listLoading = true;
        this.shopOrderDeliveryList=[];
        deliverFetchList(this.listQuery).then(response => {
          this.listLoading = false;
          this.list = response.rows;
          this.list.forEach(item =>{
            let orderDeliveryList=item.shopOrderDeliveryList;
            orderDeliveryList.forEach(item2 =>{
              this.shopOrderDeliveryList.push(item2)
            })
          })
          this.total = response.total;
          if (this.list.length>0){
            this.showPrise=false;
          }else {
            this.showPrise=true;
          }
        });
      },
      deleteOrder(ids){
        this.$confirm('是否要进行该删除操作?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          let params = new URLSearchParams();
          params.append("ids",ids);
          deleteOrder(params).then(response=>{
            this.$message({
              message: '删除成功！',
              type: 'success',
              duration: 1000
            });
            this.getList();
          });
        })
      },
      covertOrder(order){
        let address=order.receiverProvince+order.receiverCity+order.receiverRegion+order.receiverDetailAddress;
        let listItem={
          orderId:order.id,
          orderSn:order.orderSn,
          receiverName:order.receiverName,
          receiverPhone:order.receiverPhone,
          receiverPostCode:order.receiverPostCode,
          address:address,
          deliveryCompany:null,
          deliverySn:null
        };
        return listItem;
      },
      resolveBlob(res){
        const  link=document.createElement("a");//通过a标签
        link.style.display="none";
        link.setAttribute("555555","3.xls")
        document.body.removeChild(link);
      },
      handleSelectProduct(){
        this.$confirm('导出发货报表后，对应所有待发货的订单状态都会改变为发货中，是否确定导出？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          warehouseDeliveryReport(this.listQuery).then(response=>{
            const link = document.createElement('a')
            let blob = new Blob([response], { type: 'application/octer-stream' });
            link.style.display = 'none'
            link.href = URL.createObjectURL(blob);
            let date = new Date();
            let shopDate=formatDate(date, 'yyyyMMdd')
            link.setAttribute('download', 'shop'+shopDate+ '.xlsx');
            document.body.appendChild(link);
            link.click();
            document.body.removeChild(link);
            this.getList();
          });
        }).catch(() => {
          this.$message({
            type: 'success',
            message: '已取消操作!'
          });
          this.getList();
        });
      },
      batchDelivery(){
        // this.reset();
        // const id = row.id || this.ids
        // getOrderReturnReason(id).then(response => {
          this.delivery.open=true;
          this.delivery.title = "批量发货";
        // });
      },
      handlePreview(e) {
        this.iputFile=e;
          const inputFileName = e.target.files[0].name;
          this.mytext2=inputFileName;
          const fileType = inputFileName.split('.')[1];
          if (!(fileType =="xlsx" || fileType == "xls")){
            this.$message({
              message: '上传文件类型只能是 xlsx 或者是 xls',
              type: 'warning'
            });
            this.mytext2 = null;
            this.$refs.file.value =''
          }
      },
      submitButton(){
        if (this.iputFile == null){
          this.$message({
            message: '请上传excel文件',
            type: 'warning'
          });
        }else {
          const inputFile=this.iputFile.target.files[0];
          let blob = new Blob([inputFile], {type: 'application/octer-stream'});
          let formData = new FormData();
          formData.append("receipts", blob);
          batchDelivery(formData).then(response => {
            this.$message({
              message: response.msg,
              type: 'success',
              duration: 1000
            });
            this.iputFile = null;
            this.mytext2 = "";
            this.$refs.file.value =''
            this.delivery.open = false;
            this.getList();
          });
        }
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



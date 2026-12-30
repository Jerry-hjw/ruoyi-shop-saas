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
<!--          <el-form-item label="收货人：">-->
<!--            <el-input v-model="listQuery.receiverName" class="input-width" placeholder="收货人姓名"></el-input>-->
<!--          </el-form-item>-->
<!--          <el-form-item label="手机号码：">-->
<!--            <el-input v-model="listQuery.receiverPhone" class="input-width" placeholder="手机号码"></el-input>-->
<!--          </el-form-item>-->
<!--          <el-form-item label="提交时间：">-->
<!--            <el-date-picker-->
<!--              class="input-width"-->
<!--              v-model="listQuery.createTime"-->
<!--              value-format="yyyy-MM-dd"-->
<!--              type="date"-->
<!--              placeholder="请选择时间">-->
<!--            </el-date-picker>-->
<!--          </el-form-item>-->
          <el-form-item label="订单状态：">
            <el-select v-model="listQuery.status" class="input-width" placeholder="全部" filterable clearable>
              <el-option v-for="item in statusOptions"
                         :key="item.code"
                         :label="item.name"
                         :value="item.code">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="结算状态：">
            <el-select v-model="listQuery.settlementStatus" class="input-width" placeholder="全部" filterable clearable>
              <el-option v-for="item in settlementStatusOptions"
                         :key="item.value"
                         :label="item.label"
                         :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>
<!--          <el-form-item label="完成时间：" prop="completeDateRange">-->
<!--            <el-date-picker-->
<!--              v-model="completeDateRange"-->
<!--              size="small"-->
<!--              style="width: 240px"-->
<!--              value-format="yyyy-MM-dd"-->
<!--              type="daterange"-->
<!--              range-separator="-"-->
<!--              start-placeholder="开始日期"-->
<!--              end-placeholder="结束日期"-->
<!--            />-->
<!--          </el-form-item>-->
          <el-form-item label="结算时间：" prop="settleDateRange">
            <el-date-picker
              v-model="settleDateRange"
              size="small"
              style="width: 240px"
              value-format="yyyy-MM-dd"
              type="daterange"
              range-separator="-"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
            />
          </el-form-item>
<!--          <el-form-item label="订单分类：">-->
<!--            <el-select v-model="listQuery.orderType" class="input-width" placeholder="全部" filterable clearable>-->
<!--              <el-option v-for="item in orderTypeOptions"-->
<!--                         :key="item.value"-->
<!--                         :label="item.label"-->
<!--                         :value="item.value">-->
<!--              </el-option>-->
<!--            </el-select>-->
<!--          </el-form-item>-->
<!--          <el-form-item label="订单来源：">-->
<!--            <el-select v-model="listQuery.sourceType" class="input-width" placeholder="全部" filterable clearable>-->
<!--              <el-option v-for="item in sourceTypeOptions"-->
<!--                         :key="item.value"-->
<!--                         :label="item.label"-->
<!--                         :value="item.value">-->
<!--              </el-option>-->
<!--            </el-select>-->
<!--          </el-form-item>-->
<!--          <el-form-item label="仓库类型：">-->
<!--            <el-select v-model="listQuery.warehouseType" class="input-width" placeholder="全部" filterable clearable>-->
<!--              <el-option v-for="item in warehouseTypeOptions"-->
<!--                         :key="item.dictValue"-->
<!--                         :label="item.dictLabel"-->
<!--                         :value="item.dictValue">-->
<!--              </el-option>-->
<!--            </el-select>-->
<!--          </el-form-item>-->
        </el-form>
      </div>
    </el-card>
    <el-card class="operate-container" shadow="never">
      <i class="el-icon-tickets"></i>
      <span>数据列表</span>
      <el-button
        class="btn-add"
        @click="handleExportOrder()"
        size="mini">
        导出报表
      </el-button>
    </el-card>
    <div class="table-container">
      <el-table ref="orderTable"
                :data="list"
                style="width: 100%;"
                @selection-change="handleSelectionChange"
                v-loading="listLoading" border>
<!--        <el-table-column type="selection" width="60" align="center"/>-->
        <el-table-column label="编号" width="80" align="center">
          <template slot-scope="scope">{{scope.row.id}}</template>
        </el-table-column>
        <el-table-column label="订单编号" width="180" align="center">
          <template slot-scope="scope">{{scope.row.orderSn}}</template>
        </el-table-column>
        <el-table-column label="提交时间" width="180" align="center">
          <template slot-scope="scope">{{scope.row.createTime | formatCreateTime}}</template>
        </el-table-column>
        <el-table-column label="用户账号" align="center" width="150">
          <template slot-scope="scope">{{scope.row.memberUsername}}</template>
        </el-table-column>
        <el-table-column label="用户注册手机号" width="155" align="center">
          <template slot-scope="scope">{{scope.row.memberPhone}}</template>
        </el-table-column>
        <el-table-column label="订单金额" width="120" align="center">
          <template slot-scope="scope">{{getCurrency()}} {{scope.row.totalAmount}}</template>
        </el-table-column>
<!--        <el-table-column label="单位成本" width="120" align="center">-->
<!--          <template slot-scope="scope">{{scope.row.unitCost ? '￥' + scope.row.unitCost : ''}}</template>-->
<!--        </el-table-column>-->
        <el-table-column label="分销商等级" align="center" width="100">
          <template slot-scope="scope">{{scope.row.distributorRank === 1 ? '一级' : '二级'}}</template>
        </el-table-column>
        <el-table-column label="预计佣金" align="center" width="120">
          <template slot-scope="scope">{{getDistributorProfit(scope.row)}}</template>
        </el-table-column>
        <el-table-column label="实际佣金" align="center" width="120">
          <template slot-scope="scope">{{getCommission(scope.row)}}</template>
        </el-table-column>
        <el-table-column label="是否退款" align="center" width="80">
          <template slot-scope="scope">{{scope.row.returnStatus | formatReturnStatus}}</template>
        </el-table-column>
<!--        <el-table-column label="支付方式" width="120" align="center">-->
<!--          <template slot-scope="scope">{{scope.row.payType | formatPayType}}</template>-->
<!--        </el-table-column>-->
<!--        <el-table-column label="订单来源" width="120" align="center">-->
<!--          <template slot-scope="scope">{{scope.row.sourceType | formatSourceType}}</template>-->
<!--        </el-table-column>-->
        <el-table-column label="订单状态" width="100" align="center">
          <template slot-scope="scope">{{scope.row.status | formatStatus}}</template>
        </el-table-column>
        <el-table-column label="结算状态" width="120" align="center">
          <template slot-scope="scope">{{scope.row.settlementStatus | formatSettlementStatus}}</template>
        </el-table-column>
        <el-table-column label="结算时间" align="center">
          <template slot-scope="scope">
            <span v-if="scope.row.settleTime">{{scope.row.settleTime | formatCreateTime}}</span>
          </template>
        </el-table-column>
<!--        <el-table-column label="仓库类型" align="center" :formatter="formatWarehouseType" prop="warehouseType"/>-->
        <el-table-column label="操作" width="180" align="center">
          <template slot-scope="scope">
<!--            <el-button-->
<!--              v-if="scope.row.payType === 3 && scope.row.status === 0"-->
<!--              size="mini"-->
<!--              @click="handleUploadMaterial(scope.$index, scope.row)"-->
<!--            >上传材料</el-button>-->
            <el-button
              size="mini"
              @click="handleViewOrder(scope.$index, scope.row)"
            >查看订单</el-button>
<!--            <el-button-->
<!--              size="mini"-->
<!--              @click="handleCloseOrder(scope.$index, scope.row)"-->
<!--              v-show="scope.row.status===0">关闭订单</el-button>-->
<!--            <el-button-->
<!--              size="mini"-->
<!--              @click="handleDeliveryOrder(scope.$index, scope.row)"-->
<!--              v-show="scope.row.status===1">订单发货</el-button>-->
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
<!--    <div class="batch-operate-container">-->
<!--      <el-select-->
<!--        size="small"-->
<!--        v-model="operateType" placeholder="批量操作">-->
<!--        <el-option-->
<!--          v-for="item in operateOptions"-->
<!--          :key="item.value"-->
<!--          :label="item.label"-->
<!--          :value="item.value">-->
<!--        </el-option>-->
<!--      </el-select>-->
<!--      <el-button-->
<!--        style="margin-left: 20px"-->
<!--        class="search-button"-->
<!--        @click="handleBatchOperate()"-->
<!--        type="primary"-->
<!--        size="small">-->
<!--        确定-->
<!--      </el-button>-->
<!--    </div>-->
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
    <el-dialog
      title="关闭订单"
      :visible.sync="closeOrder.dialogVisible" width="30%">
      <span style="vertical-align: top">操作备注：</span>
      <el-input
        style="width: 80%"
        type="textarea"
        :rows="5"
        placeholder="请输入内容"
        v-model="closeOrder.content">
      </el-input>
      <span slot="footer" class="dialog-footer">
        <el-button @click="closeOrder.dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleCloseOrderConfirm">确 定</el-button>
      </span>
    </el-dialog>

    <logistics-dialog v-model="logisticsDialogVisible" />

    <!-- 上传材料 dialog -->
    <el-dialog title="上传材料" :visible.sync="uploadMaterialDialog.dialogVisible" width="600px" append-to-body>
      <el-form ref="uploadMaterialDialogForm" :model="uploadMaterialDialog.form" :rules="uploadMaterialDialog.rules" label-width="auto">
        <el-row>
          <el-card class="filter-container" style="border: none" shadow="never">
            <div>
              <el-form-item label="实际到账金额" prop="actualReceivedAmount">
                <el-input v-model="uploadMaterialDialog.form.actualReceivedAmount" placeholder="请输入实际到账金额"/>
              </el-form-item>
              <el-form-item label="收款凭证" prop="receiptVoucher">
                <el-upload action="#"
                           :show-file-list="false"
                           :before-upload="beforeUpload"
                           :http-request="requestUpload">
                  <img v-if="uploadMaterialDialog.pictureImg" :src="uploadMaterialDialog.pictureImg" width="120px">
                  <i v-else class="el-icon-plus el-upload--picture-card"></i>
                </el-upload>
              </el-form-item>
            </div>
          </el-card>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="uploadMaterialSubmitForm">确 定</el-button>
        <el-button @click="uploadMaterialCancel">取 消</el-button>
      </div>
    </el-dialog>

  </div>
</template>
<script>
  import {fetchList,closeOrder,deleteOrder,exportOrder,uploadReceiptVoucher,exportDistributorOrder,fetchDistributorList} from '@/api/shop/order'
  import {formatDate} from '@/utils/date';
  import LogisticsDialog from '@/views/shop/order/components/logisticsDialog';
  import {updateAdvertisement} from "@/api/shop/advertisement";
  import Template from "../template/index";
  import { OrderStatusEnum, OrderStatusOverseasEnum } from '@/enums/shop/orderEnum'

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
    receiverKeyword: null,
    status: null,
    orderType: null,
    sourceType: null,
    createTime: null,
    completeTime: null,
    warehouseType: undefined,
    distributorId: undefined,
    settlementStatus: undefined
  };
  export default {
    name: "orderList",
    components:{Template, LogisticsDialog},
    data() {
      return {
        completeDateRange: [],
        settleDateRange: [],
        uploadMaterialDialog: {
          dialogVisible: false,
          loadingImg: null,
          loading: true,
          form: {
            orderId: null,
            actualReceivedAmount: null,
            receiptVoucher: null
          },
          pictureFiles: null,
          pictureImg: null,
          rules: {
            actualReceivedAmount: [
              {
                required: true,
                validator: validateAmount,
                trigger: "change"
              }
            ]
          },
        },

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
        statusOptions: [],
        orderTypeOptions: [
          {
            label: '正常订单',
            value: 0
          },
          {
            label: '秒杀订单',
            value: 1
          }
        ],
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
        settlementStatusOptions: [
          {
            label: "待结算",
            value: 0
          },
          {
            label: "已结算",
            value: 1
          },
          // {
          //   label: "无需结算",
          //   value: 2
          // },
          // {
          //   label: "已退回",
          //   value: 3
          // }
        ],
        logisticsDialogVisible:false,
        distributorId: 0
      }
    },
    created() {
      // this.getDicts("sys_warehouse_type").then(response => {
      //   this.warehouseTypeOptions = response.data;
      // });
      // this.getList();
      let statusEnum = process.env.VUE_APP_PLATFORM_TYPE === 'CN' ? OrderStatusEnum : OrderStatusOverseasEnum;
      this.statusOptions = [statusEnum[1],statusEnum[2],statusEnum[3],statusEnum[5]];
    },
    activated() {
      if (!this.$route.meta.isUseCache) {
        this.getDicts("sys_warehouse_type").then(response => {
          this.warehouseTypeOptions = response.data;
        });

        this.handleResetSearch();
        this.getList();
      }
    },
    beforeRouteLeave(to, from, next) {
      if (from.name === 'distributorOrder') {
        from.meta.isUseCache = false;
      }
      if (to.name === 'Distributor') {
        to.meta.isUseCache = true;
      }
      next();
    },
    filters: {
      formatReturnStatus(value){
        if (value == 0){
          return '否'
        }else {
          return '是'
        }
      },
      formatCreateTime(time) {
        let date = new Date(time);
        return formatDate(date, 'yyyy-MM-dd hh:mm:ss')
      },
      formatPayType(value) {
        console.log('formatPayType', value)
        if (value === 1) {
          return '支付宝';
        } else if (value === 2) {
          return '微信';
        } else if (value === 3) {
          return '银行汇款';
        } else {
          return '未支付';
        }
      },
      formatSourceType(value) {
        if (value === 1) {
          return 'APP订单';
        } else {
          return 'PC订单';
        }
      },
      formatStatus(value) {
        if (value === 1) {
          return '待发货';
        } else if (value === 2) {
          return '已发货';
        } else if (value === 3) {
          return '已收货';
        } else if (value === 5) {
          return '已完成';
        } else  {
          return '已关闭';
        }
      },
      formatSettlementStatus(value) {
        if (value === 0){
          return '待结算';
        } else if (value === 1){
          return '已结算';
        }else if (value === 2){
          return '无需结算';
        }else {
          return '已退回';
        }
      }
    },
    methods: {
      getCommission(row) {
        if (row.distributorRank === 1) {
          return row.actualRefund ? this.getCurrency() + ' ' + row.actualRefund : '-'
        } else {
          return row.secondDistributorCommission ? this.getCurrency()+ ' ' + row.secondDistributorCommission : '-'
        }
      },
      getDistributorProfit(row) {
        if (row.distributorRank === 1) {
          return row.distributorProfit ? this.getCurrency()+ ' ' + row.distributorProfit : '-'
        } else {
          return row.secondDistributorProfit ? this.getCurrency()+ ' ' + row.secondDistributorProfit : '-'
        }
      },
      // 覆盖默认的上传行为
      requestUpload(file) {
        this.uploadMaterialDialog.pictureFiles = file.file;
      },
      beforeUpload(file) {
        this.openLoading();
        const fileMaxSize = this.fileMaxSize;
        if (file.type != "image/jpeg" && file.type != "image/jpg" && file.type != "image/png") {
          this.msgError('文件上传错误，请上传图片类型为,如：JPG，PNG后缀的文件。');
        } else if (file.size > fileMaxSize * 1024 * 1024) {
          this.msgError('上传图片不能大于' + fileMaxSize.toString() + "M");
        } else {
          const reader = new FileReader();
          reader.readAsDataURL(file);
          reader.onload = () => {
            this.uploadMaterialDialog.pictureImg = reader.result;
          };
        }
        this.uploadMaterialDialog.loadingImg.close();
      },
      openLoading() {
        this.uploadMaterialDialog.loadingImg = this.$loading({
          lock: true,
          text: '拼命读取中',
          spinner: "el-icon-loading",
          background: "rgba(0, 0, 0, 0.7)"
        });
      },
      uploadMaterialSubmitForm() {
        this.$refs["uploadMaterialDialogForm"].validate(valid => {
          if (valid) {
            console.log('ID：' + this.uploadMaterialDialog.form.orderId);
            console.log('实际到账金额：' + this.uploadMaterialDialog.form.actualReceivedAmount);
            console.log('收款凭证：' + this.uploadMaterialDialog.pictureFiles);

            if (this.uploadMaterialDialog.pictureFiles == null) {
              this.msgError("收款凭证不能为空");
              return false;
            }

            let formData = new FormData();
            formData.append("id", this.uploadMaterialDialog.form.orderId);
            formData.append("actualReceivedAmount", this.uploadMaterialDialog.form.actualReceivedAmount);
            formData.append("pictureFiles", this.uploadMaterialDialog.pictureFiles);

            uploadReceiptVoucher(formData).then(response => {
              this.msgSuccess("上传成功");
              this.uploadMaterialDialog.dialogVisible = false;
              this.getList();
            });

          }
        });
      },
      uploadMaterialCancel() {
        this.uploadMaterialDialog.dialogVisible = false;
      },
      handleUploadMaterial(index, row){
        this.uploadMaterialDialog.form.orderId = null;
        this.uploadMaterialDialog.form.actualReceivedAmount = null;
        this.uploadMaterialDialog.form.receiptVoucher = null;
        this.uploadMaterialDialog.pictureFiles = null;
        this.uploadMaterialDialog.pictureImg = null;

        this.uploadMaterialDialog.dialogVisible = true;
        this.uploadMaterialDialog.form.orderId = row.id;
      },
      handleResetSearch() {
        this.completeDateRange = []
        this.settleDateRange = []
        this.listQuery = Object.assign({}, defaultListQuery);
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
        this.$router.push({path:'/shop/order/orderDetail',query:{id:row.id}})
      },
      handleCloseOrder(index, row){
        this.closeOrder.dialogVisible=true;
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
        if (this.closeOrder.content == null || this.closeOrder.content === '') {
          this.$message({
            message: '操作备注不能为空',
            type: 'warning',
            duration: 1000
          });
          return;
        }
        let params = new URLSearchParams();
        params.append('ids', this.closeOrder.orderIds);
        params.append('note', this.closeOrder.content);
        closeOrder(params).then(response=>{
          this.closeOrder.orderIds=[];
          this.closeOrder.dialogVisible=false;
          this.getList();
          this.$message({
            message: '修改成功',
            type: 'success',
            duration: 1000
          });
        });
      },
      getList() {
        this.listLoading = true;
        this.distributorId = this.$route.params.id;
        this.listQuery.distributorId = this.distributorId;

        // this.addDateRange(this.listQuery, this.completeDateRange)
        fetchDistributorList(this.addDateRange(this.listQuery, this.settleDateRange)).then(response => {
          this.listLoading = false;
          this.list = response.rows;
          // for (let i = 0; i < this.list.length; i++) {
          //   this.list[i].commission = 100
          // }
          this.total = response.total;
        });
      },
      addDateRange(params, dateRange) {
        let search = params
        if (null != dateRange && '' != dateRange) {
          search.settleTimeBegin = dateRange[0]
          search.settleTimeEnd = dateRange[1]
        }
        return search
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
      handleExportOrder() {
        exportDistributorOrder(this.addDateRange(this.listQuery, this.settleDateRange)).then(response => {
          this.download(response.msg);
        });
      },
      getCurrency(){
        return process.env.VUE_APP_BASE_CURRENCY;
      }
    }
  }
</script>
<style scoped>
  .input-width {
    width: 203px;
  }
</style>



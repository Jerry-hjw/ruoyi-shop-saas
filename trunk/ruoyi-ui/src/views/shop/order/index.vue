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
          v-hasPermi="['shop:order:view']"
          size="small">
          查询搜索
        </el-button>
        <el-button
          style="float:right;margin-right: 15px"
          @click="handleResetSearch()"
          v-hasPermi="['shop:order:view']"
          size="small">
          重置
        </el-button>
      </div>
      <div style="margin-top: 15px">
        <el-form :inline="true" :model="listQuery" size="small" label-width="140px">
          <el-form-item label="订单编号：">
            <el-input v-model="listQuery.orderSn" class="input-width" placeholder="订单编号"></el-input>
          </el-form-item>
          <el-form-item label="收货人：">
            <el-input v-model="listQuery.receiverName" class="input-width" placeholder="收货人姓名"></el-input>
          </el-form-item>
          <el-form-item label="收货人手机号：">
            <el-input v-model="listQuery.receiverPhone" class="input-width" placeholder="手机号码"></el-input>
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
          <el-form-item label="订单状态：">
            <el-select v-model="listQuery.status" class="input-width" placeholder="全部" filterable clearable>
              <el-option v-for="o in orderStatusEnum"
                         :key="o.code"
                         :label="o.name"
                         :value="o.code">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="订单来源：">
            <el-select v-model="listQuery.sourceType" class="input-width" placeholder="全部" filterable clearable>
              <el-option v-for="item in sourceTypeOptions"
                         :key="item.code"
                         :label="item.name"
                         :value="item.code">
              </el-option>
            </el-select>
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
            <el-select v-model="listQuery.payType" class="input-width" placeholder="全部" @change="changeValue" filterable clearable>
              <el-option v-for="item in payTypeOptions"
                         :key="item.code"
                         :label="item.name"
                         :value="item.code">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="是否售后处理中：">
            <el-select v-model="listQuery.isAfterSaleServiceProcessing" class="input-width" placeholder="全部" filterable clearable>
              <el-option key="0" label="否" value="0"></el-option>
              <el-option key="1" label="是" value="1"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="用户注册手机号：">
            <el-input v-model="listQuery.memberPhone" class="input-width" placeholder="手机号码"></el-input>
          </el-form-item>
          <el-form-item label="是否已上传凭证：" v-if="show">
            <el-select v-model="listQuery.isBankCertificateUploaded" class="input-width" placeholder="全部" filterable clearable>
              <el-option key="0" label="否" value="0"></el-option>
              <el-option key="1" label="是" value="1"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="分销商/加盟商：">
            <el-select v-model="listQuery.distributorId" class="input-width" placeholder="全部" :filter-method="filterData" filterable clearable>
              <el-option v-for="item in newDistributorList"
                         :key="item.id"
                         :label="item.name"
                         :value="item.id">
                <span style="float: left">{{ item.name }}</span>
                <span style="float: right; color: #8492a6; font-size: 11px">{{ item.memberPhone}}</span>
              </el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="二级分销商：">
            <el-select v-model="listQuery.secDistributorId" class="input-width" placeholder="全部"  filterable clearable>
              <el-option v-for="item in secDistributorList"
                         :key="item.id"
                         :label="item.name"
                         :value="item.id">
                <span style="float: left">{{ item.name }}</span>
                <span style="float: right; color: #8492a6; font-size: 11px">{{ item.contactsPhone}}</span>
              </el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="销售员：">
            <el-select v-model="listQuery.promoterId" class="input-width" placeholder="全部"  filterable clearable>
              <el-option v-for="item in promoterList"
                         :key="item.id"
                         :label="item.name"
                         :value="item.id">
                <span style="float: left">{{ item.name }}</span>
                <span style="float: right; color: #8492a6; font-size: 11px">{{ item.phone}}</span>
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="销售点：">
            <el-select v-model="listQuery.salesPointId" class="input-width" placeholder="全部"  filterable clearable>
              <el-option v-for="item in salesPointList"
                         :key="item.id"
                         :label="item.pointName"
                         :value="item.id">
                <span style="float: left">{{ item.pointName }}</span>
<!--                <span style="float: right; color: #8492a6; font-size: 11px">{{ item.tel}}</span>-->
              </el-option>
            </el-select>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
    <el-card class="operate-container" shadow="never">
      <i class="el-icon-tickets"></i>
      <span>数据列表</span>
      <div class="top-right-btn">
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button
              class="btn-add"
              @click="handleExportOrder()"
              size="mini"
            >
              导出订单报表
            </el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              class="btn-add"
              @click="handleExportProductOrder()"
              size="mini"
            >
              导出商品报表
            </el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              class="btn-add"
              @click="setOrderWarehouse()"
              v-hasPermi="['shop:order:setRfidKey']"
              size="mini"
            >
              一键处理订单rfid关联关系
            </el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              class="btn-add"
              @click="setSaleStock()"
              v-hasPermi="['shop:order:setSaleStockKey']"
              size="mini"
            >
              一键设置销售库存
            </el-button>
          </el-col>
        </el-row>
      </div>
    </el-card>
    <div class="table-container">
      <el-table ref="orderTable"
                :data="list"
                style="width: 100%;"
                @selection-change="handleSelectionChange"
                v-loading="listLoading" border>
        <el-table-column type="selection" width="40" align="center"></el-table-column>
        <el-table-column label="编号" width="85" align="center">
          <template slot-scope="scope">{{scope.row.id}}</template>
        </el-table-column>
        <el-table-column label="订单编号" width="180" align="center">
          <template slot-scope="scope">{{scope.row.orderSn}}</template>
        </el-table-column>
        <el-table-column label="提交时间" width="155" align="center">
          <template slot-scope="scope">{{scope.row.createTime | formatCreateTime}}</template>
        </el-table-column>
        <el-table-column label="支付时间" width="155" align="center">
          <template slot-scope="scope">{{scope.row.paymentTime | formatCreateTime}}</template>
        </el-table-column>
        <el-table-column label="用户注册手机号" width="155"  align="center" >
          <template  slot-scope="scope" v-if="isSensitiveInformation==1">{{scope.row.memberPhone}}</template>
        </el-table-column>
        <el-table-column label="用户账号" width="155" align="center">
          <template slot-scope="scope">{{scope.row.memberUsername == null?"非会员":scope.row.memberUsername}}</template>
        </el-table-column>
        <el-table-column label="分销商/加盟商" width="155" align="center">
          <template slot-scope="scope">{{scope.row.distributorName}}</template>
        </el-table-column>
        <el-table-column label="二级分销商" width="155" align="center">
          <template slot-scope="scope">{{scope.row.secDistributorName}}</template>
        </el-table-column>
        <el-table-column label="销售员" width="155" align="center">
          <template slot-scope="scope">{{scope.row.promoterName}}</template>
        </el-table-column>
        <el-table-column label="收货人" align="center">
          <template slot-scope="scope">{{scope.row.receiverName}}</template>
        </el-table-column>
        <el-table-column label="收货人手机号" align="center" width="110"  >
          <template  slot-scope="scope" v-if="isSensitiveInformation==1">{{scope.row.receiverPhone}}</template>
        </el-table-column>
        <el-table-column label="手续费" width="140" align="center" v-if="false">
          <template slot-scope="scope">{{getCurrency()}} {{toFixedPrice(scope.row.chargeAmount)}}</template>
        </el-table-column>
        <el-table-column label="实付金额" width="140" align="center">
          <template slot-scope="scope">{{getCurrency()}} {{toFixedPrice(scope.row.payAmount)}}</template>
        </el-table-column>
<!--
        <el-table-column label="实付金额" width="140" align="center">
          <template slot-scope="scope">{{getCurrency()}} {{toFixedPrice(scope.row.realPayAmount)}}</template>
        </el-table-column>-->
<!--        <el-table-column label="单位成本" width="120" align="center">-->
<!--          <template slot-scope="scope">{{scope.row.unitCost ? '{{getCurrency()}}' + scope.row.unitCost : ''}}</template>-->
<!--        </el-table-column>-->
        <el-table-column label="支付方式" width="100" align="center">
          <template slot-scope="scope">{{scope.row.payType | formatPayType}}</template>
        </el-table-column>
        <el-table-column label="订单来源" width="100" align="center">
          <template slot-scope="scope">{{scope.row.sourceType | formatSourceType}}</template>
        </el-table-column>
        <el-table-column label="是否售后处理中" width="120" align="center">
          <template slot-scope="scope">{{scope.row.isAfterSaleServiceProcessing | afterSaleServiceProcessingFormat}}</template>
        </el-table-column>
        <el-table-column label="订单状态" width="80" align="center">
          <template slot-scope="scope">{{scope.row.status | formatStatus}}</template>
        </el-table-column>
        <el-table-column label="仓库类型" width="80" align="center" :formatter="formatWarehouseType" prop="warehouseType"/>
        <el-table-column label="具体仓库" v-if="false" align="center" prop="warehouseName"  width="120">
          <template v-if="false" slot-scope="scope">{{scope.row.warehouseName }}</template>
        </el-table-column>
        <el-table-column label="子仓库" v-if="false" align="center" prop="warehouseSubName"  width="120">
          <template slot-scope="scope">{{scope.row.warehouseSubName }}</template>
        </el-table-column>
        <el-table-column label="销售点" align="center" prop="salesPointName"  width="120">
          <template v-if="scope.row.sourceType==2 ||scope.row.isPayAtTheStore == 1" slot-scope="scope">{{scope.row.salesPointName }}</template>
        </el-table-column>

        <!--el-table-column label="isPushWarehouse" align="center" prop="isPushWarehouse" width="120"/ -->
        <el-table-column label="操作" width="230" align="center">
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
            <el-button
              size="mini"
              @click="handlePushOrder(scope.$index, scope.row)"
              v-hasPermi="['shop:order:handlePushOrder']"
              v-show="(scope.row.status===1 || scope.row.status===2 || scope.row.status===3 || scope.row.status===5 )
              && scope.row.applyToCustomsState ===2
              && (scope.row.payType===4 || scope.row.payType===5 || scope.row.payType===6) && scope.row.warehouseType===0
              && (scope.row.isPushWarehouse != 1)"
            >推单到仓库</el-button>
<!--            <el-button
              size="mini"
              @click="handleCloseOrder(scope.$index, scope.row)"
              v-show="scope.row.status===0">关闭订单</el-button>
            <el-button
              size="mini"
              @click="handleDeliveryOrder(scope.$index, scope.row)"
              v-show="scope.row.status===1">订单发货</el-button>-->
            <el-button
              size="mini"
              @click="handleViewLogistics(scope.$index, scope.row)"
              v-show="(scope.row.status===2||scope.row.status===3||scope.row.status===5) && scope.row.warehouseType!=2 && scope.row.sourceType!=2">物流跟踪</el-button>
            <el-button
              size="mini"
              @click="handleCheckOrder(scope.$index, scope.row)"
              v-show="scope.row.status===0&&(scope.row.payType===4 || scope.row.payType===5 || scope.row.payType===6 || scope.row.payType===7 || scope.row.payType===15 || scope.row.payType===20 || scope.row.payType===21 || scope.row.payType===22)"
            >支付状态更新</el-button>
            <el-button
              size="mini"
              @click="handleCustomsOrder(scope.$index, scope.row)"
              v-show="(scope.row.status===1 || scope.row.status===2 || scope.row.status===3 )
              && (scope.row.payType===4 || scope.row.payType===5 || scope.row.payType===6) && scope.row.warehouseType===0"
            >支付报关</el-button>
            <el-button
              size="mini"
              @click="handleQueryCustomsOrder(scope.$index, scope.row)"
              v-show="(scope.row.status===1 || scope.row.status===2 || scope.row.status===3 || scope.row.status===5 )
              && (scope.row.payType===4 || scope.row.payType===5 || scope.row.payType===6) && scope.row.warehouseType===0
              && scope.row.applyToCustomsState === 1"
            >支付报关状态查询</el-button>
            <el-button
              size="mini"
              @click="handleQueryCustomsOrder(scope.$index, scope.row)"
              v-hasPermi="['shop:order:wxDomesticPayQuery']"
              v-show=" (scope.row.payType===20)
              && scope.row.status === 0 && scope.row.outOrderId != null"
            >国内微信支付查询</el-button>
            <el-button
              size="mini"
              @click="handleCancelOrder(scope.$index, scope.row)"
              v-show="scope.row.status===0 && (scope.row.payType===3 || scope.row.payType===8 || scope.row.payType===10)"
              v-hasPermi="['shop:order:cancelOrder']"
            >取消订单</el-button>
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
<!--          :key="item.code"-->
<!--          :label="item.name"-->
<!--          :value="item.code">-->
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
    <br><br><br>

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

    <logistics-dialog v-model="logisticsDialogVisible" :current-order="currentOrder" :logistics-tracking-list="logisticsTrackingList" />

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
  import {fetchList,getAllPromoter,closeOrder,deleteOrder,exportOrder,exportOrderByProduct,uploadReceiptVoucher,logisticsTracking,queryOrder,orderApplyToCustoms,queryCustoms,cancelOrder, pushOrder,getSecDistributorIdList ,getCheckSensitiveInformation} from '@/api/shop/order'
  import {getSelectList} from '@/api/shop/distributor'
  import {getAllFranchisee} from '@/api/shop/franchisee'
  import {setOrderWarehouse,setSaleStock} from '@/api/shop/common'
  import {formatDate} from '@/utils/date';
  import LogisticsDialog from '@/views/shop/order/components/logisticsDialog';
  import {OperateOptions, OrderStatusEnum, PayTypeEnum, SourceType,OrderStatusOverseasEnum} from '@/enums/shop/orderEnum'
  import {YesOrNoStatus} from '@/enums/commonEnum'
  import {getSalesPointList} from "@/api/shop/salesPoint";
  import {toFixed} from "@/utils/common";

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
    warehouseType: undefined,
    payType: undefined,
    isAfterSaleServiceProcessing: null,
    isBankCertificateUploaded: null,
    memberPhone:null,
    receiverName: null,
    salesPointId:null,
    //首页跳转筛选
    skipType:null
  };
  export default {
    name: "orderList",
    components:{LogisticsDialog},
    data() {
      return {
        type: null,
        day_type: null,
        orderStatusEnum: process.env.VUE_APP_PLATFORM_TYPE === 'CN' ? OrderStatusEnum : OrderStatusOverseasEnum,
        dateRange: [],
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
        distributorList:[],
        newDistributorList:[],
        promoterList: [],
        secDistributorList:[],
        franchiseeList:[],
        salesPointList:[],
        payTypeOptions:PayTypeEnum,
        multipleSelection: [],
        closeOrder:{
          dialogVisible:false,
          content:null,
          orderIds:[]
        },
        sourceTypeOptions: SourceType,
        operateOptions: OperateOptions,
        logisticsDialogVisible:false,
        logisticsTrackingList:[],
        currentOrder:null,
        show: false,
        //0--无权限，1--有权限
        isSensitiveInformation:null
      }
    },
    activated() {
      if (!this.$route.meta.isUseCache) {
        this.handleResetSearch();
        this.getDicts("sys_warehouse_type").then(response => {
          this.warehouseTypeOptions = response.data;
        });
        this.type = this.$route.query.type;
        if (this.type != null){
          if (this.type == 0){
            this.listQuery.status = 0;
          }else if (this.type == 1){
            this.listQuery.status = 2;
          }else if (this.type == 2){
            this.listQuery.status = 1;
          }else if (this.type == 5){
            this.listQuery.status = 5;
          }else if (this.type == 3){
            this.listQuery.status = 0;
            this.listQuery.payType = 3;
            this.show = true;
            this.listQuery.isBankCertificateUploaded = "1";
          }
        }

        this.day_type = this.$route.query.day_type;
        if(this.day_type != null) {
          let now = new Date();
          if(this.day_type == 0) {
            now.setDate(now.getDate() - 1)
          }
          this.dateRange.push(formatDate(now, 'yyyy-MM-dd'));
          this.dateRange.push(formatDate(now, 'yyyy-MM-dd'))
          this.listQuery.skipType = 0
        }
        this.getCheckInfo();
        this.getList();
        this.getDistributorList();
        this.getPromoterList();
        this.getSecDistributorList();
        this.getFranchiseeList();
        this.getSalesPointList()
      }
    },
    beforeRouteLeave(to, from, next) {
      if (from.name === 'Order') {
        from.meta.isUseCache = false;
      }
      next();
    },
    created() {
      // this.getDicts("sys_warehouse_type").then(response => {
      //   this.warehouseTypeOptions = response.data;
      // });
      // this.getDicts("sys_pay_type").then(response => {
      //   this.payTypeOptions = response.data;
      // });
      // this.getList();
    },
    filters: {
      afterSaleServiceProcessingFormat(code) {
        for (const o of YesOrNoStatus) {
          if (o.code === code) {
            return o.name;
          }
        }
      },
      formatCreateTime(time) {
        if(time != null){
          let date = new Date(time);
          return formatDate(date, 'yyyy-MM-dd hh:mm:ss')
        }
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
        this.show = false;
        this.listQuery = Object.assign({}, defaultListQuery);
        this.dateRange = [];
        this.day_type = null;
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
        console.log("handleViewLogistics:",row)
        this.currentOrder = row;
        logisticsTracking(row.id).then(response=>{
          console.log("logisticsTracking:",response)
          this.logisticsTrackingList = response.data;
          this.logisticsDialogVisible=true;
        })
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
      getSalesPointList() {
        getSalesPointList().then(response=>{
          this.salesPointList = response.data
          console.log('this.salesPointList',this.salesPointList)
        })
      },
      getList() {
        this.listLoading = true;
        fetchList(this.addDateRange(this.listQuery, this.dateRange)).then(async (response) => {
          this.listLoading = false;
          this.list = response.rows;
          this.total = response.total;
         /* if(this.$route.query.day_type != null) {
            this.list= this.list.filter(v => v.status != 0 && v.status != 4 && v.status != 6)
            let pageSize = 10;
            let total = 0;
            let totalPage = Math.ceil(response.total / pageSize);
            for(var i = 0; i < totalPage ; i++) {
              total += (await this.getListLen(i+1)).length
            }
            this.total = total
          }else{
            this.total = response.total;
          }*/
          // console.log('this.list',this.list)
        });
      },
      getListLen(num) {
        let obj = Object.assign({}, defaultListQuery)
        obj.pageNum = num
        let list = fetchList(this.addDateRange(obj, this.dateRange)).then(response => {
          return response.rows.filter(v => v.status != 0 && v.status != 4 && v.status != 6)
        });
        return list
      },
      getDistributorList() {
        this.listLoading = true;
        getSelectList().then(response => {
          this.listLoading = false;
          this.distributorList = response.data;
          this.newDistributorList = response.data;
        });
      },

      getPromoterList() {
        this.listLoading = true;
        getAllPromoter().then(response => {
          this.listLoading = false;
          this.promoterList = response.rows;
        })
      },

      getSecDistributorList() {
        getSecDistributorIdList().then(response => {
          this.secDistributorList = response.data;
        })

      },

      getFranchiseeList() {
        this.listLoading = true;
        getAllFranchisee().then(response => {
          this.listLoading = false;
          this.franchiseeList = response.data;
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
      handleExportProductOrder() {
        exportOrderByProduct(this.listQuery).then(response => {
          this.download(response.msg);
        });
      },
      setOrderWarehouse() {
        setOrderWarehouse().then(response => {
        });
      },
      setSaleStock() {
        setSaleStock().then(response => {
        });
      },
      handleExportOrder() {
        exportOrder(this.listQuery).then(response => {
          this.download(response.msg);
        });
      },
      filterData(val) {
        if (val) {
          this.newDistributorList = this.distributorList.filter((item) => {
            if (!!~item.name.indexOf(val) || !!~item.name.toUpperCase().indexOf(val.toUpperCase()) ||
              !!~item.contactsPhone.indexOf(val)) {
              return true
            }
          })
        } else {
          this.newDistributorList = this.distributorList;
        }
      },
      handleCheckOrder(index, row){
        queryOrder(row.id).then(response=>{
          console.log("queryOrder:",response)
          if (response.code == 200){
            this.$message({
              message: '支付状态查询成功！',
              type: 'success',
              duration: 1000
            });
            this.getList();
          }else{
            this.$message({
              message: response.msg,
              type: 'success',
              duration: 1000
            });
          }
        })
      },
      handleCustomsOrder(index, row){
        orderApplyToCustoms(row.id).then(response=>{
          console.log("orderApplyToCustoms:",response)
          if (response.code == 200){
            this.$message({
              message: '支付报关成功！',
              type: 'success',
              duration: 1000
            });
            this.getList();
          }else{
            this.$message({
              message: response.msg,
              type: 'success',
              duration: 1000
            });
          }
        })
      },
      handleQueryCustomsOrder(index, row){
        queryCustoms(row.id).then(response=>{
          console.log("queryCustoms:",response)
          if (response.code == 200){
            this.$message({
              message: '支付报关成功！',
              type: 'success',
              duration: 1000
            });
            this.getList();
          }else{
            this.$message({
              message: response.msg,
              type: 'success',
              duration: 1000
            });
          }
        })
    },
    handleCancelOrder(index, row) {
      this.$confirm('是否确认取消该订单?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        cancelOrder(row.id).then(response => {
          if (response.code === 200) {
            this.$message({
              type: 'success',
              message: '取消成功!',
              duration: 1000
            });
            this.getList();
          }
        })
      });
    },
    changeValue(value) {
        if (value === "3") {
          this.show = true
        }else {
          this.show = false
        }
      },
      getCurrency(){
        return process.env.VUE_APP_BASE_CURRENCY;
      },
      //检查是否有敏感信息查看权限
      getCheckInfo(){
        getCheckSensitiveInformation().then(response=>{
          this.isSensitiveInformation=response.data
        })
      },
      handlePushOrder(index,row) {
         let params = new URLSearchParams();
         console.log('push order row.applyToCustomsState : ' + row.applyToCustomsState);
         console.log('push order : ' + row.orderSn );
        params.append('order_no', row.orderSn);
        pushOrder(row.orderSn).then(response => {
          if (response.errorMsg) {
            this.msgSuccess(row.orderSn + ' 推单失败：' + response.errorMsg);
          } else {
            this.msgSuccess('推单成功: ' + row.orderSn);
          }

        });
      },
      toFixedPrice(value) {
        return toFixed(value)
      },
    }
  }
</script>
<style scoped>
  .input-width {
    width: 203px;
  }
</style>



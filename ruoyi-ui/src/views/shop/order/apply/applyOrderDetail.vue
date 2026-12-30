<template>
  <div class="detail-container">
    <el-card shadow="never">
      <span class="font-title-medium">退货商品</span>
      <el-table
        border
        class="standard-margin"
        ref="productTable"
        :data="productList">
        <el-table-column label="商品图片" width="160" align="center">
          <template slot-scope="scope">
            <el-image :src="getFilePath(scope.row.productPic,true)" style="height: 80px">
              <div slot="error" class="image-slot">
                <img style="height: 80px" :src="defaultImageUrl">
              </div>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column label="商品名称" align="center">
          <template slot-scope="scope">
            <span class="font-small">{{scope.row.productName}}</span><br>
            <span class="font-small">品牌：{{scope.row.productBrand}}</span>
          </template>
        </el-table-column>
        <el-table-column label="价格/货号" width="180" align="center">
          <template slot-scope="scope">
            <span class="font-small">价格：{{getCurrency()}} {{scope.row.productPrice}}</span><br>
            <span class="font-small">货号：NO.{{scope.row.productId}}</span>
          </template>
        </el-table-column>
        <el-table-column label="属性" width="180" align="center">
          <template slot-scope="scope">{{scope.row.productAttr | formatProductAttr}}</template>
        </el-table-column>
        <el-table-column label="购买数量" width="100" align="center">
          <template slot-scope="scope">{{scope.row.buyCount}}</template>
        </el-table-column>
        <el-table-column label="退款数量" width="100" align="center">
          <template slot-scope="scope">{{scope.row.productCount}}</template>
        </el-table-column>
        <el-table-column label="小计" width="100" align="center">
          <template slot-scope="scope">{{getCurrency()}} {{scope.row.productPrice , (scope.row.productCount)|subtotal}}</template>
        </el-table-column>
      </el-table>
      <div style="float:right;margin-top:15px;margin-bottom:15px">
        <span class="font-title-medium">合计：</span>
        <span class="font-title-medium color-danger">{{getCurrency()}} {{totalAmount}}</span>
      </div>
    </el-card>
    <el-card shadow="never" class="standard-margin">
      <span class="font-title-medium">服务单信息</span>
      <div class="form-container-border">
        <el-row>
          <el-col :span="6" class="form-border form-left-bg font-small">退款单号</el-col>
          <el-col class="form-border font-small" :span="18">{{orderReturnApply.id}}</el-col>
        </el-row>
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6">申请状态</el-col>
          <el-col class="form-border font-small" :span="18">{{orderReturnApply.status | formatStatus}}</el-col>
        </el-row>
        <el-row>
          <el-col :span="6" class="form-border form-left-bg font-small" style="height:50px;line-height:30px">订单编号
          </el-col>
          <el-col class="form-border font-small" :span="18" style="height:50px">
            {{orderReturnApply.orderSn}}
            <el-button type="text" size="small" @click="handleViewOrder">查看</el-button>
          </el-col>
        </el-row>
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6">申请时间</el-col>
          <el-col class="form-border font-small" :span="18">{{orderReturnApply.createTime | formatTime}}</el-col>
        </el-row>
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6">用户账号</el-col>
          <el-col class="form-border font-small" :span="18">{{orderReturnApply.username}}</el-col>
        </el-row>
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6">联系人</el-col>
          <el-col class="form-border font-small" :span="18">{{orderReturnApply.returnName}}</el-col>
        </el-row>
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6">联系电话</el-col>
          <el-col class="form-border font-small" :span="18">{{orderReturnApply.returnPhone}}</el-col>
        </el-row>
        <el-row v-if="orderReturnApply.warehouse">
          <el-col class="form-border form-left-bg font-small" :span="6">仓库</el-col>
          <el-col class="form-border font-small" :span="18">{{orderReturnApply.name}}</el-col>
        </el-row>
        <el-row v-if="orderReturnApply.expressNumber">
          <el-col class="form-border form-left-bg font-small" :span="6">物流单号</el-col>
          <el-col class="form-border font-small" :span="18">{{orderReturnApply.expressNumber}}
            <el-button size="mini" @click="showLogisticsDialog">物流跟踪</el-button>
          </el-col>
        </el-row>
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6">退货原因</el-col>
          <el-col class="form-border font-small" :span="18">{{orderReturnApply.reason}}</el-col>
        </el-row>
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6">问题描述</el-col>
          <el-col class="form-border font-small" :span="18">{{orderReturnApply.description}}</el-col>
        </el-row>
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6" style="height:100px;line-height:80px">凭证图片
          </el-col>
          <el-col class="form-border font-small" :span="18" style="height:100px" v-if="proofPics && proofPics.length > 0">
            <img v-for="item in proofPics" style="width:80px;height:80px" :src="getFilePath(item)">
          </el-col>
          <el-col class="form-border font-small" :span="18" style="height:100px" v-else>
            <span style="height:100px;line-height:80px">无</span>
          </el-col>
        </el-row>
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6" style="height:100px;line-height:80px">退款凭证
          </el-col>
          <el-col class="form-border font-small" :span="18" style="height:100px" v-if="orderReturnApply.certificate">
            <img style="width:80px;height:80px" :src="getFilePath(orderReturnApply.certificate)">
          </el-col>
          <el-col class="form-border font-small" :span="18" style="height:100px" v-else>
            <span style="height:100px;line-height:80px">无</span>
          </el-col>
        </el-row>
      </div>
      <div class="form-container-border">
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6">退货金额</el-col>
          <el-col class="form-border font-small" :span="18">{{getCurrency()}} {{totalAmount}}</el-col>
        </el-row>
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6">退优惠券</el-col>
          <el-col class="form-border font-small" :span="18">-{{getCurrency()}} {{toFixedPrice(orderReturnApply.refundDiscountAmount)}}</el-col>
        </el-row>
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6">退会员折扣</el-col>
          <el-col class="form-border font-small" :span="18">-{{getCurrency()}} {{toFixedPrice(orderReturnApply.returnMemberAmount)}}</el-col>
        </el-row>
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6">退积分抵扣</el-col>
          <el-col class="form-border font-small" :span="18">-{{getCurrency()}} {{toFixedPrice(orderReturnApply.returnIntegrationAmount)}}</el-col>
        </el-row>
<!--        <el-row>-->
<!--          <el-col class="form-border form-left-bg font-small" :span="6">退运费</el-col>-->
<!--          <el-col class="form-border font-small" :span="18">{{getCurrency()}} {{orderReturnApply.freight}}</el-col>-->
<!--        </el-row>-->
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6">退手续费</el-col>
          <el-col class="form-border font-small" :span="18">{{getCurrency()}} {{toFixedPrice(orderReturnApply.returnChargeAmount)}}</el-col>
        </el-row>
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6" style="height:52px;line-height:32px">应退款金额
          </el-col>
          <el-col class="form-border font-small" style="height:52px" :span="18">
            {{getCurrency()}}
            <el-input size="small"
                      disabled
                      :value= toFixedPrice(orderReturnApply.returnAmount)
                      style="width:200px;margin-left: 10px"></el-input>
          </el-col>
<!--            <el-input size="small" v-model="updateStatusParam.returnAmount"
                      :disabled="orderReturnApply.status!==0"
                      style="width:200px;margin-left: 10px"></el-input>
          </el-col>-->
        </el-row>
<!--        <div v-show="orderReturnApply.status!==3">
          <el-row>
            <el-col class="form-border form-left-bg font-small" :span="6" style="height:52px;line-height:32px">选择收货点
            </el-col>
            <el-col class="form-border font-small" style="height:52px" :span="18">
              <el-select size="small"
                         style="width:200px"
                         :disabled="orderReturnApply.status!==0"
                         v-model="updateStatusParam.companyAddressId">
                <el-option v-for="address in companyAddressList"
                           :key="address.id"
                           :value="address.id"
                           :label="address.addressName">
                </el-option>
              </el-select>
            </el-col>
          </el-row>
          <el-row>
            <el-col class="form-border form-left-bg font-small" :span="6">收货人姓名</el-col>
            <el-col class="form-border font-small" :span="18" style="height:37px">{{currentAddress.name}}</el-col>
          </el-row>
          <el-row>
            <el-col class="form-border form-left-bg font-small" :span="6">所在区域</el-col>
            <el-col class="form-border font-small" :span="18"  style="height:37px" >广东省 深圳市</el-col>
&lt;!&ndash;            <el-col class="form-border font-small" :span="18"  style="height:37px" >{{currentAddress | formatRegion}}</el-col>&ndash;&gt;
          </el-row>
          <el-row>
            <el-col class="form-border form-left-bg font-small" :span="6">详细地址</el-col>
            <el-col class="form-border font-small" :span="18"  style="height:37px" >{{currentAddress.detailAddress}}</el-col>
          </el-row>
          <el-row>
            <el-col class="form-border form-left-bg font-small" :span="6">联系电话</el-col>
            <el-col class="form-border font-small" :span="18"  style="height:37px" >{{currentAddress.phone}}</el-col>
          </el-row>
        </div>-->
      </div>
<!--      <div class="form-container-border" v-show="orderReturnApply.status!==0">-->
<!--        <el-row>-->
<!--          <el-col class="form-border form-left-bg font-small" :span="6">处理人员</el-col>-->
<!--          <el-col class="form-border font-small" :span="18">{{orderReturnApply.handleMan}}</el-col>-->
<!--        </el-row>-->
<!--        <el-row>-->
<!--          <el-col class="form-border form-left-bg font-small" :span="6">处理时间</el-col>-->
<!--          <el-col class="form-border font-small" :span="18">{{orderReturnApply.handleTime | formatTime}}</el-col>-->
<!--        </el-row>-->
<!--        <el-row>-->
<!--          <el-col class="form-border form-left-bg font-small" :span="6">处理备注</el-col>-->
<!--          <el-col class="form-border font-small" :span="18">{{orderReturnApply.handleNote}}</el-col>-->
<!--        </el-row>-->
<!--      </div>-->
<!--      <div class="form-container-border" v-show="orderReturnApply.status===5">
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6">收货人员</el-col>
          <el-col class="form-border font-small" :span="18" style="height:37px" >{{orderReturnApply.receiveMan}}</el-col>
        </el-row>
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6" >收货时间</el-col>
          <el-col class="form-border font-small" :span="18" style="height:37px" >{{orderReturnApply.receiveTime | formatTime}}</el-col>
        </el-row>
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6">收货备注</el-col>
          <el-col class="form-border font-small" :span="18" style="height:37px"  >{{orderReturnApply.receiveNote}}</el-col>
        </el-row>
      </div>-->
<!--      <div class="form-container-border" v-show="orderReturnApply.status===1">-->
<!--        <el-row>-->
<!--          <el-col class="form-border form-left-bg font-small" :span="6" style="height:52px;line-height:32px">处理备注</el-col>-->
<!--          <el-col class="form-border font-small" :span="18">-->
<!--            <el-input  size="small" v-model="updateStatusParam.handleNote" style="width:200px;margin-left: 10px"></el-input>-->
<!--          </el-col>-->
<!--        </el-row>-->
<!--      </div>-->
<!--      <div class="form-container-border" v-show="orderReturnApply.status===1">
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6" style="height:52px;line-height:32px">退货审核备注</el-col>
          <el-col class="form-border font-small" :span="18">
            <el-input  size="small" v-model="updateStatusParam.handleNote" style="width:200px;margin-left: 10px"></el-input>
          </el-col>
        </el-row>
      </div>
      <div class="form-container-border" v-show="orderReturnApply.status === 2">
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6" style="height:52px;line-height:32px">收货备注</el-col>
          <el-col class="form-border font-small" :span="18">
            <el-input  size="small" v-model="updateStatusParam.receiveNote" style="width:200px;margin-left: 10px"></el-input>
          </el-col>
        </el-row>
      </div>-->
      <div style="margin-top:15px;text-align: center" v-show="orderReturnApply.status===0">
        <el-button type="primary" size="small"
                   v-hasPermi="['shop:orderReturnApply:audit']"
                   @click="handleUpdateStatus(1)">审核通过</el-button>
        <el-button type="danger" size="small"
                   v-hasPermi="['shop:orderReturnApply:audit']"
                   @click="handleUpdateStatus(3)">审核拒绝</el-button>
      </div>
    </el-card>
    <logistics-dialog v-model="logisticsDialogVisible" :current-order="orderReturnApply" :logistics-tracking-list="logisticsInfo"></logistics-dialog>
  </div>
</template>
<script>
  import {getOrderReturnApplyDetailsData,updateApplyStatus, getLogisticsInfo} from '@/api/shop/orderReturnApply';
  import {fetchList} from '@/api/shop/companyAddress';
  import {formatDate} from '@/utils/date';
  import defaultIcon from "@/assets/default_images/load_failure.jpg";
  import LogisticsDialog from '@/views/shop/order/components/logisticsDialog';
  import VDistpicker from "v-distpicker";
  import { toFixed } from '@/utils/common'
  import {RefundStatus} from "@/enums/shop/orderEnum";
  const defaultUpdateStatusParam = {
    companyAddressId: null,
    handleMan: 'admin',
    handleNote: null,
    receiveMan: 'admin',
    receiveNote: null,
    returnAmount: 0,
    status: 0
  };
  const defaultOrderReturnApply = {
    id: null,
    orderId: null,
    companyAddressId: null,
    productId: null,
    orderSn: null,
    createTime: null,
    memberUsername: null,
    returnAmount: null,
    returnName: null,
    returnPhone: null,
    status: null,
    handleTime: null,
    productPic: null,
    productName: null,
    productBrand: null,
    productAttr: null,
    productCount: null,
    productPrice: null,
    productRealPrice: null,
    reason: null,
    description: null,
    proofPics: null,
    handleNote: null,
    handleMan: null,
    receiveMan: null,
    receiveTime: null,
    receiveNote: null,
    uesrName: null,
    expressCompany: null,
    expressNumber: null,
    isReturnFreight: null,
    freight: null,
    returnChargeAmount: null,
    integration: null,
    returnIntegrationAmount: null,
    refundDiscountAmount: null,
    returnMemberAmount: null,
  };
  export default {
    name: 'RefundApplyOrderDetail',
    components: {LogisticsDialog},
    data() {
      return {
        id: null,
        orderReturnApply: Object.assign({},defaultOrderReturnApply),
        productList: null,
        proofPics: null,
        updateStatusParam: Object.assign({}, defaultUpdateStatusParam),
        companyAddressList: null,
        defaultImageUrl: defaultIcon,
        logisticsDialogVisible: false,
        logisticsInfo: [],
      }
    },
    beforeRouteLeave(to, from, next) {
      if (to.name === 'Apply') {
        to.meta.isUseCache = true;
      }
      next();
    },
    created() {
      this.id = this.$route.query.id;
      this.getDetail();
    },
    computed: {
      totalAmount() {
        if (this.orderReturnApply !== null) {
          let total = 0;
          if (this.productList != null) {
            for (let i = 0; i < this.productList.length; i++) {
              total = total + this.productList[i].productPrice * (this.productList[i].productCount);
            }
            return this.toFixedPrice(parseFloat(total));
          }
        }else {
          return 0;
        }
      },
      orderAmount(){
        if (this.orderReturnApply !== null) {
          let total = 0;
          if (this.productList != null) {
            for (let i = 0; i < this.productList.length; i++) {
              total = total + this.productList[i].productPrice * this.productList[i].buyCount;
            }
            return this.toFixedPrice(parseFloat(total));
          }
        }else {
          return 0;
        }
      }
      /*currentAddress() {
        console.log("currentAddress()");
        let id = this.updateStatusParam.companyAddressId;
        if(this.companyAddressList==null)return {};
        for (let i = 0; i < this.companyAddressList.length; i++) {
          let address = this.companyAddressList[i];
          if (address.id === id) {
            return address;
          }
        }
        return null;
      }*/
    },
    filters: {
      formatStatus(code) {
        for (const o of RefundStatus) {
          if (o.code === code) {
            return o.name;
          }
        }
      },
      formatTime(time) {
        if (time == null || time === '') {
          return '';
        }
        let date = new Date(time);
        return formatDate(date, 'yyyy-MM-dd hh:mm:ss')
      },
      formatRegion(address) {
        let str = address.province;
        if (address.city != null) {
          str += "  " + address.city;
        }
        str += "  " + address.region;
        return str;
      },
      subtotal(price,count){
        var total=price * count;
        return toFixed(total);
      },
      formatProductAttr(value) {
        if (value == null) {
          return '';
        } else {
          let attr = JSON.parse(value);
          let result = '';
          for (let i = 0; i < attr.length; i++) {
            result += attr[i].key;
            result += ":";
            result += attr[i].value;
            result += ";";
          }
          return result;
        }
      },
    },
    methods: {
      handleViewOrder(){
        this.$router.push({path:'/shop/order/orderDetail',query:{id:this.orderReturnApply.orderId}})
      },
      getDetail() {
        getOrderReturnApplyDetailsData(this.id).then(response => {
          this.orderReturnApply = response.data;
          console.log(JSON.stringify(this.orderReturnApply))
          this.productList = this.orderReturnApply.shopPortionReturnProductList;
          if (this.orderReturnApply.proofPics != null && this.orderReturnApply.proofPics !== '') {
            this.proofPics = this.orderReturnApply.proofPics.substring(0, this.orderReturnApply.proofPics.lastIndexOf(',')).split(',')
          }
          let pics = [];
          if (this.proofPics) {
          for (let i = 0; i < this.proofPics.length; i++) {
            if (this.proofPics[i] && this.proofPics[i] != '') {
              pics.push(this.proofPics[i]);
            }
          }
          this.proofPics = pics;
        }
          this.updateStatusParam.returnAmount = this.orderReturnApply.returnAmount;
          this.updateStatusParam.companyAddressId = this.orderReturnApply.companyAddressId;
          console.log(response)
          // this.getCompanyAddressList();
        });
      },
      getCompanyAddressList() {
        fetchList().then(response => {
          console.log("getCompanyAddressList()"+response.rows)
          this.companyAddressList = response.rows;
          for (let i = 0; i < this.companyAddressList.length; i++) {
            if (this.companyAddressList[i].receiveStatus === 1&&this.orderReturnApply.status===0) {
              this.updateStatusParam.companyAddressId = this.companyAddressList[i].id;
            }
          }
        });
      },
      handleUpdateStatus(status){
        this.updateStatusParam.status=status;
        this.$confirm('是否要进行此操作?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          updateApplyStatus(this.id,this.updateStatusParam).then(response=>{
            this.$message({
              type: 'success',
              message: '操作成功!',
              duration:1000
            });
            this.$router.back();
          });
        });
      },
      getFilePath(data){
        if(data && data.indexOf("/profile") != -1){
          return process.env.VUE_APP_BASE_API + data;
        }
        return data;
      },
      showLogisticsDialog(){
        console.log(this.orderReturnApply.expressCompany)
        let params = {
          expressCompany: this.orderReturnApply.expressCompany,
          expressNumber: this.orderReturnApply.expressNumber
        }
        getLogisticsInfo(params).then(response=>{
          console.log("logisticsTracking:",response)
          this.logisticsInfo = response.data;
          this.logisticsDialogVisible=true;
        })
      },
      toFixedPrice(value){
        return toFixed(value)
      },
      getCurrency(){
        return process.env.VUE_APP_BASE_CURRENCY;
      }
    }
  }
</script>
<style scoped>
  .el-row {
    display:flex;
    flex-wrap: wrap;
  }

  .detail-container {
    /*position: absolute;*/
    left: 0;
    right: 0;
    width: 1080px;
    padding: 35px 35px 15px 35px;
    margin: 20px auto;
  }
  .standard-margin {
    margin-top: 15px;
  }
  .form-border {
    border-right: 1px solid #DCDFE6;
    border-bottom: 1px solid #DCDFE6;
    padding: 10px;
  }
  .form-container-border {
    border-left: 1px solid #DCDFE6;
    border-top: 1px solid #DCDFE6;
    margin-top: 15px;
  }
  .form-left-bg {
    background: #F2F6FC;
  }
</style>

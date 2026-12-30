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
          <template slot-scope="scope">{{scope.row.productQuantity}}</template>
        </el-table-column>
        <el-table-column label="退款数量" width="100" align="center">
          <template slot-scope="scope">{{scope.row.productQuantity}}</template>
        </el-table-column>
        <el-table-column label="小计" width="120" align="center">
          <template slot-scope="scope">{{getCurrency()}} {{scope.row.productPrice , scope.row.productQuantity|subtotal}}</template>
        </el-table-column>
      </el-table>
      <div style="float:right;margin-top:15px;margin-bottom:15px">
        <span class="font-title-medium">合计：</span>
        <span class="font-title-medium color-danger">{{getCurrency()}} {{order.totalAmount}}</span>
      </div>
    </el-card>
    <el-card shadow="never" class="standard-margin">
      <span class="font-title-medium">服务单信息</span>
      <div class="form-container-border">
        <el-row>
          <el-col :span="6" class="form-border form-left-bg font-small" >订单编号</el-col>
          <el-col class="form-border font-small" :span="18">{{order.orderSn}}</el-col>
        </el-row>
        <el-row>
          <el-col :span="6" class="form-border form-left-bg font-small" >支付方式</el-col>
          <el-col class="form-border font-small" :span="18">{{order.payType | formatPayType}}</el-col>
        </el-row>
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6">用户账号</el-col>
          <el-col class="form-border font-small" :span="18">{{order.memberUsername == null ? "非会员" : order.memberUsername}}</el-col>
        </el-row>
        <el-row v-show="order.memberPhone">
          <el-col class="form-border form-left-bg font-small" :span="6">联系电话</el-col>
          <el-col class="form-border font-small" :span="18">{{order.memberPhone}}</el-col>
        </el-row>
        <el-row >
          <el-col class="form-border form-left-bg font-small" :span="6">仓库</el-col>
          <el-col class="form-border font-small" :span="18">{{order.warehouseName}}</el-col>
        </el-row>
      </div>
      <div class="form-container-border">
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6">订单金额</el-col>
          <el-col class="form-border font-small" :span="18">{{getCurrency()}} {{order.totalAmount}}</el-col>
        </el-row>
        <el-row>
          <el-col class="form-border form-left-bg font-small" :span="6" style="height:52px;line-height:32px">确认退款金额
          </el-col>
          <el-col class="form-border font-small" style="height:52px" :span="18">
            {{getCurrency()}}
            <el-input size="small"
                      disabled
                      :value= toFixedPrice(order.payAmount)
                      style="width:200px;margin-left: 10px"></el-input>
          </el-col>
        </el-row>
      </div>
      <div style="margin-top:15px;text-align: center">
        <el-button type="primary" size="small"
                   @click="toSave" v-preventReClick>提交</el-button>
        <el-button type="danger" size="small" @click="toCancel">取消</el-button>
      </div>
    </el-card>
  </div>
</template>
<script>
import {saveOfflineSalesRefund,updateApplyStatus} from '@/api/shop/orderReturnApply';
import defaultIcon from "@/assets/default_images/load_failure.jpg";
import { toFixed } from '@/utils/common'
import { PayTypeEnum} from '@/enums/shop/orderEnum'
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
};
export default {
  name: 'offlineSalesRefundComponent',
  props: ['offlineSalesDetail'],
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
      order: {},
    }
  },
  created() {
    console.log(this.offlineSalesDetail)
    this.productList = this.offlineSalesDetail.productList;
    this.order = this.offlineSalesDetail;
  },
  computed: {
    totalAmount() {
      if (this.orderReturnApply !== null) {
        let total = 0;
        if (this.productList != null) {
          for (let i = 0; i < this.productList.length; i++) {
            total = total + this.productList[i].productPrice * this.productList[i].productCount;
          }
          return this.toFixedPrice(parseFloat(total));
        }
      }else {
        return 0;
      }
    },
  },
  filters: {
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
    formatPayType(code) {
      for (const o of PayTypeEnum) {
        if (o.code === code) {
          return o.name;
        }
      }
    },
  },
  methods: {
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
    toFixedPrice(value){
      return toFixed(value)
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },
    toSave() {
      saveOfflineSalesRefund({orderId: this.order.id}).then(response => {
        this.$emit("setOfflineSalesDetail");
        this.msgSuccess("操作成功");
      })
    },
    toCancel() {
      this.$emit("setOfflineSalesDetailCancel");
    },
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

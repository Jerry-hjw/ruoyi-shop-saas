<template>
  <div class="detail-container" ref="printDom">
    <el-card shadow="never" style="margin-top: 15px">
      <div style="margin-top: 20px">
        <svg-icon icon-class="marker" style="color: #606266"></svg-icon>
        <span class="font-small">提货单信息</span>
        <el-button
          class="btn-add"
          style="float: right"
          @click="handlePreviewPdf()"
          size="mini">
          打印提货单-Pdf
        </el-button>
      </div>
      <div class="table-layout">
        <el-row>
          <el-col class="table-cell-title span-width">提货单编号</el-col>
          <el-col class="table-cell-title span-width">提货码</el-col>
          <el-col class="table-cell-title span-width">创建时间</el-col>
          <el-col class="table-cell-title span-width">提货状态</el-col>
          <el-col class="table-cell-title span-width">提货地点</el-col>
          <el-col class="table-cell-title span-width">提货时间</el-col>
        </el-row>
        <el-row>
          <el-col class="table-cell span-width">{{detail.id}}</el-col>
          <el-col class="table-cell span-width over" :title="detail.pickUpSn">{{detail.pickUpSn}}</el-col>
          <el-col class="table-cell span-width">{{formatTime(detail.createTime)}}</el-col>
          <el-col class="table-cell span-width">{{detail.status | formatPickUpStatus}}</el-col>
          <el-col class="table-cell span-width">{{detail.point}} {{detail.pickUpPoint}}</el-col>
          <el-col class="table-cell span-width">{{formatTime(detail.expectDeliveryTime)}}</el-col>
        </el-row>
      </div>

      <!-- 订单信息 -->
      <div style="margin-top: 20px">
        <svg-icon icon-class="marker" style="color: #606266"></svg-icon>
        <span class="font-small">订单信息</span>
      </div>
      <div class="table-layout">
        <el-row>

          <el-col :span="6" class="table-cell-title">订单编号</el-col>
          <el-col :span="6" class="table-cell-title">订单金额</el-col>
          <el-col :span="6" class="table-cell-title">订单状态</el-col>
          <el-col :span="6" class="table-cell-title">用户账号</el-col>
        </el-row>
        <el-row>
          <el-col :span="6" class="table-cell">{{detail.orderSn}}</el-col>
          <el-col :span="6" class="table-cell">{{detail.totalAmount}}</el-col>
          <el-col :span="6" class="table-cell">{{detail.orderStatus | formatStatus}}</el-col>
          <el-col :span="6" class="table-cell">{{detail.memberName}}</el-col>
        </el-row>
      </div>
      <!-- 提货人信息 -->
      <div style="margin-top: 20px">
        <svg-icon icon-class="marker" style="color: #606266"></svg-icon>
        <span class="font-small">提货人信息</span>
      </div>
      <div class="table-layout">
        <el-row>
          <el-col :span="6" class="table-cell-title">证件类型</el-col>
          <el-col :span="6" class="table-cell-title">证件编号</el-col>
          <el-col :span="6" class="table-cell-title">真实姓名</el-col>
          <el-col :span="6" class="table-cell-title">联系电话</el-col>
<!--          <el-col :span="4" class="table-cell-title">核对结果</el-col>-->
<!--          <el-col :span="4" class="table-cell-title">证件照片</el-col>-->
        </el-row>
        <el-row>
          <el-col :span="6" class="table-cell">{{detail.idTypeName}}</el-col>
          <el-col :span="6" class="table-cell">{{detail.idNumber}}</el-col>
          <el-col :span="6" class="table-cell">{{detail.idName}}</el-col>
          <el-col :span="6" class="table-cell">{{ (detail.pickUpAreaCode ? detail.pickUpAreaCode : '')  + detail.pickUpPhone}}</el-col>
<!--          <el-col :span="4" class="table-cell"></el-col>-->
<!--          <el-col :span="4" class="table-cell"></el-col>-->
        </el-row>
      </div>
      <!-- 商品信息 -->
      <div style="margin-top: 20px">
        <svg-icon icon-class="marker" style="color: #606266"></svg-icon>
        <span class="font-small">商品信息</span>
      </div>
      <el-table
        ref="orderItemTable"
        :data="detail.erpTakeDeliveryItems"
        style="width: 100%;margin-top: 20px" border>
        <el-table-column label="商品图片" width="120" align="center">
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
            {{scope.row.productName}}
          </template>
        </el-table-column>
        <el-table-column label="规格" width="120" align="center">
          <template slot-scope="scope">
            {{scope.row.productAttr}}
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120" align="center">
          <template slot-scope="scope">
            {{getCurrency()}} {{scope.row.productAmount}}
          </template>
        </el-table-column>
        <el-table-column label="购买数量" width="120" align="center">
          <template slot-scope="scope">
            {{scope.row.totalCount}}
          </template>
        </el-table-column>
        <el-table-column label="提取数量" width="120" align="center">
          <template slot-scope="scope">
            {{scope.row.takeCount}}
          </template>
        </el-table-column>
        <el-table-column label="待出仓数量" width="120" align="center">
          <template slot-scope="scope">
            {{scope.row.takeCount-scope.row.outQty}}
          </template>
        </el-table-column>
        <el-table-column label="已出仓数" width="120" align="center">
          <template slot-scope="scope">
            {{scope.row.outQty}}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>
<script>
import {getRecordDetail,exportDoc,exportPdf} from '@/api/shop/takeDelivery'
import {formatDate} from '@/utils/date';
import defaultIcon from "@/assets/default_images/load_failure.jpg";
import { OrderStatusOverseasEnum } from "@/enums/shop/orderEnum";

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
export default {
  name: 'RecordDetail',
  data() {
    return {
      defaultImageUrl: defaultIcon,
      id: null,
      detail: {},
      logisticsTrackingList:[]
    }
  },
  beforeRouteLeave(to, from, next) {
    if (to.name === 'PickUp') {
      to.meta.isUseCache = true;
    }
    next();
  },
  created() {
    console.info('created...............');
    this.id = this.$route.query.id;
    this.initOrderDetail();
  },
  activated() {
    console.info('activated...............');
    this.id = this.$route.query.id;
    this.initOrderDetail();
  },
  filters: {
    formatStatus(value) {
      let statuss = OrderStatusOverseasEnum;
      for(var i=0;i<statuss.length;i++){
        if(value === statuss[i].code){
          return statuss[i].name;
        }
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
    }
  },
  methods: {
    handleExport(){
      const id = this.$route.query.id;
      exportDoc(id).then(response => {
        this.download(response.msg);
        // this.msgSuccess("导出doc成功")
      })
    },
    handlePreviewPdf(){
      const id = this.$route.query.id;
      exportPdf(id).then(response => {
        window.open(this.getFilePath("/profile/download/"+ response.msg),'_blank');
        // this.download(response.msg);
        // this.msgSuccess("导出doc成功")
      })
    },
    handleExportPdf(){
      const id = this.$route.query.id;
      exportPdf(id).then(response => {
        this.download(response.msg);
        // this.msgSuccess("导出doc成功")
      })
    },
    initOrderDetail() {
      getRecordDetail(this.id).then(response => {
        this.detail = response.data;
        console.log('RecordDetail', this.detail)
      });
    },
    formatTime(time) {
      if (time == null || time === '') {
        return '';
      }
      let date = new Date(time);
      return formatDate(date, 'yyyy-MM-dd hh:mm:ss')
    },
    formatStepStatus(value) {
      if (value === 1) {
        //待发货
        return 2;
      } else if (value === 2) {
        //已发货
        return 3;
      } else if (value === 3) {
        //已完成
        return 4;
      } else {
        //待付款、已关闭、无限订单
        return 1;
      }
    },
    getFilePath(data, isPreview) {
      const srcList = [process.env.VUE_APP_BASE_API + data];
      if (isPreview) {
        return srcList[0];
      } else {
        return srcList;
      }
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    }
  }
}
</script>
<style scoped>
.detail-container {
  width: 80%;
  padding: 20px 20px 20px 20px;
  margin: 20px auto;
}

.operate-container {
  background: #F2F6FC;
  height: 80px;
  margin: -20px -20px 0;
  line-height: 80px;
}

.operate-button-container {
  float: right;
  margin-right: 20px
}

.table-layout {
  margin-top: 20px;
  border-left: 1px solid #DCDFE6;
  border-top: 1px solid #DCDFE6;
}

.table-layout-new {
  margin-top: 20px;
  border-left: 1px solid #DCDFE6;
}

.table-cell {
  height: 60px;
  line-height: 40px;
  border-right: 1px solid #DCDFE6;
  border-bottom: 1px solid #DCDFE6;
  padding: 10px;
  font-size: 14px;
  color: #606266;
  text-align: center;
  overflow: hidden;
}

.table-cell-new {
  height: 120px;
  line-height: 90px;
  border-right: 1px solid #DCDFE6;
  border-bottom: 1px solid #DCDFE6;
  padding: 10px;
  font-size: 14px;
  color: #606266;
  text-align: center;
  overflow: hidden;
}

.table-cell-title {
  border-right: 1px solid #DCDFE6;
  border-bottom: 1px solid #DCDFE6;
  padding: 10px;
  background: #F2F6FC;
  text-align: center;
  font-size: 14px;
  color: #303133;
}

.span-width {
  width: 16.6%;
}

.over{
  overflow : hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
</style>



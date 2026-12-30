<template>
  <div class="app-container">
    <div v-if="isPermission == 0" class="text" >
      欢迎来到酒微仓
    </div>

    <div v-if="isPermission==1">
      <div class="total-layout" >
        <el-row :gutter="20">
          <el-col :span="6">
            <div class="total-frame" @click="toOrderPageCopy(1)" style="cursor: pointer">
              <img :src="img_home_order"  class="total-icon">
              <div class="total-title">今日订单总数</div>
              <div class="total-value">{{webIndexDate.todayOrder}}</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="total-frame" @click="toOrderPageCopy(1)" style="cursor: pointer">
              <img :src="img_home_today_amount" class="total-icon">
              <div class="total-title">今日销售总额</div>
              <div class="total-value">{{getCurrency()}} {{webIndexDate.todaySaleAmount}}</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="total-frame" @click="toOrderPageCopy(0)" style="cursor: pointer">
              <img :src="img_home_yesterday_amount" class="total-icon">
              <div class="total-title">昨日销售总额</div>
              <div class="total-value">{{getCurrency()}} {{webIndexDate.yesterdaySaleAmount}}</div>
            </div>
          </el-col>
          <!--<el-col :span="6">-->
          <!--<div class="total-frame">-->
          <!--<svg-icon icon-class="total-week" class="total-icon">-->
          <!--</svg-icon>-->
          <!--<div class="total-title">近7天销售总额</div>-->
          <!--<div class="total-value">{{getCurrency()}}50000.00</div>-->
          <!--</div>-->
          <!--</el-col>-->
        </el-row>
      </div>
      <!--    <el-card class="mine-layout">-->
      <!--      <div style="text-align: center">-->
      <!--        <img width="150px" height="150px" src="http://__REDACTED_HOST__/mall/banner/qrcode_for_macrozheng_258.jpg">-->
      <!--      </div>-->
      <!--      <div style="text-align: center">mall全套学习教程连载中！</div>-->
      <!--      <div style="text-align: center;margin-top: 5px"><span class="color-main">关注公号</span>，第一时间获取。</div>-->
      <!--    </el-card>-->
      <div class="un-handle-layout">
        <div class="layout-title">待处理事务</div>
        <div class="un-handle-content">
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="un-handle-item" @click="toOrderPage(0)" style="cursor: pointer">
                <span class="font-medium">待付款订单</span>
                <span style="float: right" class="color-danger" >({{webIndexDate.waitPayOrder}})</span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="un-handle-item" @click="toOrderPage(5)" style="cursor: pointer">
                <span class="font-medium">已完成订单</span>
                <span style="float: right" class="color-danger">({{webIndexDate.finalOrder}})</span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="un-handle-item" @click="toOrderPage(1)" style="cursor: pointer">
                <span class="font-medium">待确认收货订单</span>
                <span style="float: right" class="color-danger">({{webIndexDate.waitConfirmedReceive}})</span>
              </div>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="un-handle-item" @click="toOrderPage(2)" style="cursor: pointer">
                <span class="font-medium">{{ getTitle() }}</span>
                <span style="float: right" class="color-danger">({{webIndexDate.waitConfirmedDeliver}})</span>
              </div>
            </el-col>
            <!--          <el-col :span="8">-->
            <!--            <div class="un-handle-item">-->
            <!--              <span class="font-medium">新缺货登记</span>-->
            <!--              <span style="float: right" class="color-danger">({{webIndexDate.todayOrder}})</span>-->
            <!--            </div>-->
            <!--          </el-col>-->
            <el-col :span="8">
              <div class="un-handle-item" @click="toOrderPage(3)" style="cursor: pointer">
                <span class="font-medium">待处理银行汇款订单</span>
                <span style="float: right" class="color-danger">({{webIndexDate.waitingProcessingOrderTotal}})</span>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="un-handle-item" @click="toOrderAppPage(4)" style="cursor: pointer">
                <span class="font-medium">待处理退款申请</span>
                <span style="float: right" class="color-danger">({{webIndexDate.waitHandleRefundApply}})</span>
              </div>
            </el-col>
            <el-col :span="8" v-if="showHandleTake">
              <div class="un-handle-item" @click="toTakeDeliveryRecord(7)" style="cursor: pointer">
                <span class="font-medium">待处理提货出仓</span>
                <span style="float: right" class="color-danger">({{webIndexDate.outOfWarehouse}})</span>
              </div>
            </el-col>
             <el-col :span="8" v-if="showHandleTake">
              <div class="un-handle-item" @click="toInPage(8)" style="cursor: pointer">
                <span class="font-medium">待处理提货退仓</span>
                <span style="float: right" class="color-danger">({{webIndexDate.returnOfWarehouse}})</span>
              </div>
            </el-col>
          </el-row>
          <!--        <el-row :gutter="20">-->
          <!--          <el-col :span="8">-->
          <!--            <div class="un-handle-item">-->
          <!--              <span class="font-medium">已发货订单</span>-->
          <!--              <span style="float: right" class="color-danger">({{webIndexDate.deliveredOrder}})</span>-->
          <!--            </div>-->
          <!--          </el-col>-->
          <!--          <el-col :span="8">-->
          <!--            <div class="un-handle-item">-->
          <!--              <span class="font-medium">待处理退货订单</span>-->
          <!--              <span style="float: right" class="color-danger">({{webIndexDate.waitHandleReturn}})</span>-->
          <!--            </div>-->
          <!--          </el-col>-->
          <!--          <el-col :span="8">-->
          <!--            <div class="un-handle-item">-->
          <!--              <span class="font-medium">广告位即将到期</span>-->
          <!--              <span style="float: right" class="color-danger">({{webIndexDate.todayOrder}})</span>-->
          <!--            </div>-->
          <!--          </el-col>-->
          <!--        </el-row>-->
        </div>
      </div>
      <div class="overview-layout">
        <el-row :gutter="20">
          <el-col :span="12">
            <div class="out-border">
              <div class="layout-title">商品总览</div>
              <div style="padding: 40px">
                <el-row>
                  <el-col :span="6" class="color-danger overview-item-value" @click.native="toProduct(2)" style="cursor: pointer">{{webIndexDate.offShelfProduct}}</el-col>
                  <el-col :span="6" class="color-danger overview-item-value" @click.native="toProduct(1)" style="cursor: pointer">{{webIndexDate.putOnProduct}}</el-col>
                  <el-col :span="6" class="color-danger overview-item-value" @click.native="toProductWarnPage(5)" style="cursor: pointer" >{{webIndexDate.stockNervousProduct}}</el-col>
                  <el-col :span="6" class="color-danger overview-item-value" @click.native="toProduct()" style="cursor: pointer">{{webIndexDate.allProduct}}</el-col>
                </el-row>
                <el-row class="font-medium">
                  <el-col :span="6" class="overview-item-title" @click.native="toProduct(2)" style="cursor: pointer">已下架</el-col>
                  <el-col :span="6" class="overview-item-title" @click.native="toProduct(1)" style="cursor: pointer">已上架</el-col>
                  <el-col :span="6" class="overview-item-title" @click.native="toProductWarnPage(5)" style="cursor: pointer" >库存紧张</el-col>
                  <el-col :span="6" class="overview-item-title" @click.native="toProduct()" style="cursor: pointer" >全部商品</el-col>
                </el-row>
              </div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="out-border">
              <div class="layout-title">用户总览</div>
              <div style="padding: 40px">
                <el-row>
                  <el-col :span="6" class="color-danger overview-item-value" @click.native="toMemberPage(6)" style="cursor: pointer" >{{webIndexDate.todayNewMember}}</el-col>
                  <el-col :span="6" class="color-danger overview-item-value" @click.native="toMemberPage(7)" style="cursor: pointer">{{webIndexDate.yesterdayNewMember}}</el-col>
                  <el-col :span="6" class="color-danger overview-item-value" @click.native="toMemberPage(8)" style="cursor: pointer">{{webIndexDate.monthNewMember}}</el-col>
                  <el-col :span="6" class="color-danger overview-item-value" @click.native="toMemberPage()" style="cursor: pointer">{{webIndexDate.allMember}}</el-col>
                </el-row>
                <el-row class="font-medium">
                  <el-col :span="6" class="overview-item-title" @click.native="toMemberPage(6)" style="cursor: pointer" >今日新增</el-col>
                  <el-col :span="6" class="overview-item-title" @click.native="toMemberPage(7)" style="cursor: pointer">昨日新增</el-col>
                  <el-col :span="6" class="overview-item-title" @click.native="toMemberPage(8)" style="cursor: pointer">本月新增</el-col>
                  <el-col :span="6" class="overview-item-title" @click.native="toMemberPage()" style="cursor: pointer">会员总数</el-col>
                </el-row>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
      <div class="statistics-layout">
        <div class="layout-title">订单统计</div>
        <el-row>
          <el-col :span="4">
            <div style="padding: 20px">
              <div>
                <div style="color: #909399;font-size: 14px">本月订单总数</div>
                <div style="color: #606266;font-size: 24px;padding: 10px 0">{{webIndexDate.monthOrder}}</div>
                <div>
                  <span class="color-success" style="font-size: 14px">{{webIndexDate.monthOrderCompare}}</span>
                  <span style="color: #C0C4CC;font-size: 14px">同比上月</span>
                </div>
              </div>
              <div style="margin-top: 20px;">
                <div style="color: #909399;font-size: 14px">本周订单总数</div>
                <div style="color: #606266;font-size: 24px;padding: 10px 0">{{webIndexDate.weekOrder}}</div>
                <div>
                  <span class="color-danger" style="font-size: 14px">{{webIndexDate.weekOrderCompare}}</span>
                  <span style="color: #C0C4CC;font-size: 14px">同比上周</span>
                </div>
              </div>
              <div style="margin-top: 20px;">
                <div style="color: #909399;font-size: 14px">本月销售总额</div>
                <div style="color: #606266;font-size: 24px;padding: 10px 0">{{webIndexDate.monthSaleAmount}}</div>
                <div>
                  <span class="color-success" style="font-size: 14px">{{webIndexDate.monthSaleAmountCompare}}</span>
                  <span style="color: #C0C4CC;font-size: 14px">同比上月</span>
                </div>
              </div>
              <div style="margin-top: 20px;">
                <div style="color: #909399;font-size: 14px">本周销售总额</div>
                <div style="color: #606266;font-size: 24px;padding: 10px 0">{{webIndexDate.weekSaleAmount}}</div>
                <div>
                  <span class="color-danger" style="font-size: 14px">{{webIndexDate.weekSaleAmountCompare}}</span>
                  <span style="color: #C0C4CC;font-size: 14px">同比上周</span>
                </div>
              </div>
            </div>
          </el-col>
          <el-col :span="20">
            <div style="padding: 10px;border-left:1px solid #DCDFE6">
              <el-date-picker
                style="float: right;z-index: 1"
                size="small"
                v-model="dateRange"
                type="daterange"
                align="right"
                unlink-panels
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                @change="handleDateChange"
              >
              </el-date-picker>
              <div>
                <ve-line
                  :data="chartData"
                  :legend-visible="false"
                  :loading="loading"
                  :data-empty="dataEmpty"
                  :settings="chartSettings"></ve-line>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>

  </div>
</template>

<script>
import {str2Date} from '@/utils/date';
import img_home_order from '@/assets/image/home_order.png';
import img_home_today_amount from '@/assets/image/home_today_amount.png';
import img_home_yesterday_amount from '@/assets/image/home_yesterday_amount.png';
import {getWebIndexData,getOrderStatistics} from '@/api/index.js'
const DATA_FROM_BACKEND = {
  columns: ['date', 'orderCount','orderAmount'],
  rows: [
    {date: '2018-11-01', orderCount: 10, orderAmount: 1093},
    {date: '2018-11-02', orderCount: 20, orderAmount: 2230},
    {date: '2018-11-03', orderCount: 33, orderAmount: 3623},
    {date: '2018-11-04', orderCount: 50, orderAmount: 6423},
    {date: '2018-11-05', orderCount: 80, orderAmount: 8492},
    {date: '2018-11-06', orderCount: 60, orderAmount: 6293},
    {date: '2018-11-07', orderCount: 20, orderAmount: 2293},
    {date: '2018-11-08', orderCount: 60, orderAmount: 6293},
    {date: '2018-11-09', orderCount: 50, orderAmount: 5293},
    {date: '2018-11-10', orderCount: 30, orderAmount: 3293},
    {date: '2018-11-11', orderCount: 20, orderAmount: 2293},
    {date: '2018-11-12', orderCount: 80, orderAmount: 8293},
    {date: '2018-11-13', orderCount: 100, orderAmount: 10293},
    {date: '2018-11-14', orderCount: 10, orderAmount: 1293},
    {date: '2018-11-15', orderCount: 40, orderAmount: 4293}
  ]
};
export default {
  name: 'home',
  data() {
    return {
      dateRange: [],
      startDate: '2021-06-10',
      endDate: '2021-06-16',
      webIndexDate:{},
      isPermission:null,
      orderStatic: [],
      // pickerOptions: {
      //   shortcuts: [{
      //     text: '最近一周',
      //     onClick(picker) {
      //       const end = new Date();
      //       let start = new Date();
      //       start.setFullYear(2018);
      //       start.setMonth(10);
      //       start.setDate(1);
      //       end.setTime(start.getTime() + 3600 * 1000 * 24 * 7);
      //       picker.$emit('pick', [start, end]);
      //     }
      //   }, {
      //     text: '最近一月',
      //     onClick(picker) {
      //       const end = new Date();
      //       let start = new Date();
      //       start.setFullYear(2018);
      //       start.setMonth(10);
      //       start.setDate(1);
      //       end.setTime(start.getTime() + 3600 * 1000 * 24 * 30);
      //       picker.$emit('pick', [start, end]);
      //     }
      //   }]
      // },
      orderCountDate: '',
      chartSettings: {
        xAxisType: 'time',
        area:true,
        axisSite: { right: ['orderAmount']},
        labelMap: {'orderCount': '订单数量', 'orderAmount': '订单金额'}},
      chartData: {
        columns: [],
        rows: []
      },
      loading: false,
      dataEmpty: false,
      img_home_order,
      img_home_today_amount,
      img_home_yesterday_amount,

      // 是否显示 待处理提货
      showHandleTake: false
    }
  },
  created(){
    this.initWebIndexData();
    const getPlatformType = process.env.VUE_APP_PLATFORM_TYPE;
    this.showHandleTake = getPlatformType !== 'CN' ?  true : false
  },
  beforeRouteLeave(to, from, next) {
    to.meta.isUseCache = false;
    next();
  },
  methods:{
    toOrderPage(type){
      this.$router.push({name:'Order',query: {type: type}});
    },
    toOrderPageCopy(day_type){
      /*if (day_type == 0 || day_type == 1 ) {
        return
      }*/
      this.$router.push({name:'Order',query: {day_type: day_type}});
    },
    toOrderAppPage(type){
      this.$router.push({name:'Apply',query: {type: type}});
    },
    toProductWarnPage(type){
      this.$router.push({name:'Product/stock/warn',query: {type: type}});
    },
    toProduct(type){
      if (type == 1 || type == 2) {
        return
      }
      this.$router.push({path:'/product/product',query: {type: type}});
    },
    toMemberPage(type){
      this.$router.push({name:'Member',query: {type: type}});
    },
    toTakeDeliveryRecord(type){
      this.$router.push({name: 'PickUp',query: {type: type}})
    },
    toInPage(type){
      this.$router.push({name: 'PickUp',query: {type: type}})
     // this.$router.push({name: 'In',query: {type: type}})
    },
    initWebIndexData(){
      this.initOrderCountDate();
      getWebIndexData(this.startDate,this.endDate).then(response => {
        this.webIndexDate = response.data;
        this.isPermission = response.data.isShowData;
        this.orderStatic = this.webIndexDate.orderStatic;
        this.getData();
      })
    },
    handleDateChange(){
      let startDate = this.dateRange[0];
      let endDate = this.dateRange[1];
      startDate = this.format(startDate);
      endDate = this.format(endDate);
      this.getData(startDate,endDate);
    },
    initOrderCountDate(){
      let end = new Date();
      // start.setFullYear(2018);
      // start.setMonth(10);
      // start.setDate(1);
      const start = new Date();
      start.setTime(end.getTime() - 1000 * 60 * 60 * 24 * 7);
      this.startDate = this.format(start);
      this.endDate = this.format(end);
      this.dateRange = [start,end];
      this.orderCountDate=[start,end];
    },
    format(date){
      let year = date.getFullYear();
      let month = date.getMonth() + 1;
      let day = date.getDate();
      if (month < 10){
        month = "0" + month;
      }
      if (day < 10){
        day = "0" + day
      }
      return year + '-' + month + '-' + day;
    },
    getData(startDate,endDate){
      if (startDate && endDate){
        console.log("start:" + startDate)
        console.log("end:" + endDate)
        getOrderStatistics(startDate,endDate).then(response => {
          this.orderStatic = response.data.orderStatic;
          this.chartData.rows = [];
          setTimeout(() => {
            this.chartData = {
              columns: ['date', 'orderCount','orderAmount'],
              rows: []
            };
            for(let i=0;i<this.orderStatic.length;i++){
              let item=this.orderStatic[i];
              let currDate=str2Date(item.date);
              let start=this.dateRange[0];
              let end=this.dateRange[1];
              if(currDate.getTime()>=start.getTime()&&currDate.getTime()<=end.getTime()){
                this.chartData.rows.push(item);
              }
            }
            this.dataEmpty = false;
            this.loading = false
          }, 1000)
        })
      }else {
        setTimeout(() => {
          this.chartData = {
            columns: ['date', 'orderCount','orderAmount'],
            rows: []
          };
          for(let i=0;i<this.orderStatic.length;i++){
            let item=this.orderStatic[i];
            let currDate=str2Date(item.date);
            let start=this.dateRange[0];
            let end=this.dateRange[1];
            // if(currDate.getTime()>=start.getTime()&&currDate.getTime()<=end.getTime()){
              this.chartData.rows.push(item);
            // }
          }
          this.dataEmpty = false;
          this.loading = false
        }, 1000)
      }
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },
    getTitle() {
      if (process.env.VUE_APP_PLATFORM_TYPE !== 'CN') {
        return '已存仓订单'
      } else {
        return '待发货订单'
      }
    }
  }
}
</script>

<style scoped>
.app-container {
  margin-top: 40px;
  margin-left: 120px;
  margin-right: 120px;
}

.address-layout {
}

.total-layout {
  margin-top: 20px;
}

.total-frame {
  border: 1px solid #DCDFE6;
  padding: 20px;
  height: 100px;
}

.total-icon {
  color: #409EFF;
  width: 60px;
  height: 60px;
}

.total-title {
  position: relative;
  font-size: 16px;
  color: #909399;
  left: 70px;
  top: -50px;
}

.total-value {
  position: relative;
  font-size: 18px;
  color: #606266;
  left: 70px;
  top: -40px;
}

.un-handle-layout {
  margin-top: 20px;
  border: 1px solid #DCDFE6;
}

.layout-title {
  color: #606266;
  padding: 15px 20px;
  background: #F2F6FC;
  font-weight: bold;
}

.un-handle-content {
  padding: 20px 40px;
}

.un-handle-item {
  border-bottom: 1px solid #EBEEF5;
  padding: 10px;
}

.overview-layout {
  margin-top: 20px;
}

.overview-item-value {
  font-size: 24px;
  text-align: center;
}

.overview-item-title {
  margin-top: 10px;
  text-align: center;
}

.out-border {
  border: 1px solid #DCDFE6;
}

.statistics-layout {
  margin-top: 20px;
  border: 1px solid #DCDFE6;
}
.mine-layout {
  position: absolute;
  right: 140px;
  top: 107px;
  width: 250px;
  height: 235px;
}
.address-content{
  padding: 20px;
  font-size: 18px
}
.text{
  vertical-align:middle;
  text-align: center;
  line-height: 23px;
  font-size: 36px ;
}
</style>

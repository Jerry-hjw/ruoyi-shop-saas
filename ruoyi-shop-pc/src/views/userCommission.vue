<template>
  <div class="user">
    <div class="layout">
      <div class="user_left">
        <UserMenu/>
      </div>
      <div class="user_main commission">
        <h1 class="h1">佣金管理</h1>
        <div class="commission_top">
          <div class="p1">
            <span class="span1">可提现金额</span>
            <span class="span2">{{getCurrency()}} {{profile.available_balance}}</span>
            <el-button size="small" type="primary"  @click="go('/user/withdrawal')">提现</el-button>
          </div>
          <div class="p1">
            <span class="span1">冻结金额</span>
            <span class="span3">{{getCurrency()}} {{profile.frozen_balance}}</span>
          </div>
          <div class="p2">
            本月成交：<span class="span3">{{profile.order_num}}</span>笔
          </div>
          <div class="p2">
            本月新用户：<span class="span3">{{profile.member_month_num}}</span>人
          </div>
          <div class="p2">
            累计客户：<span class="span3">{{profile.member_total_num}}</span>人
          </div>
          <div class="p2">
            我的推荐号
            <span class="span1">{{profile.distributor_code}}</span>
            <el-button
              size="small"
              type="primary"
              v-clipboard:copy="signUpUrl + profile.distributor_code"
              v-clipboard:success="onCopy"
              v-clipboard:error="onError"
            >复制</el-button>
            <el-popover
              placement="right"
              trigger="click"
              width="380"
            >
              <div class="qrcode">
                <!-- <img src="~@/assets/demo/redbookqrcode.png" alt=""> -->
                <h1 class="qrcode_h1">
                  我的推荐码
                </h1>
                <div class="qrcode_img" alt="" ref="qrCodeUrl"></div>
                <el-button
                  size="small"
                  type="primary"
                  @click="downLoadImg"
                >
                  下载保存
                </el-button>

                <p class="qrcode_p"><i class="el-icon-warning-outline"></i>分销合作伙伴，您好，您可以将以上二维码或推荐码提供给您的朋友。如您的朋友通过该二维码或推荐码首次注册成为酒微仓商城会员，他的所有订单将计算佣金给您。</p>
              </div>
               <el-button
                size="small"
                type="primary"
                slot="reference"
              >
                分享二维码
              </el-button>
            </el-popover>
          </div>
        </div>
        <div class="commission_main">
          <h1 class="h1">佣金明细</h1>
          <div class="el-tabs">
            <el-tabs v-model="page.status" @tab-click="handleClick" >
              <el-tab-pane
                v-for="(item) in commissionStatusOptions"
                :key="item.label"
                :label="item.label"
                :name="item.status"
              ></el-tab-pane>
            </el-tabs>
            <el-date-picker
              size="small"
              class="el-tabs-date"
              v-model="date"
              type="daterange"
              format="yyyy-MM-dd"
              value-format="yyyy-MM-dd"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              :picker-options="pickerOptions"
              @change="getCommissionList"
              >
            </el-date-picker>
          </div>
          <el-table
            :data="tableData"
            style="width: 100%">
            <el-table-column
              prop="create_time"
              label="日期"
              align="center">
            </el-table-column>
            <el-table-column
              prop="project"
              label="类型"
              width="100">
              <template slot-scope="scope">
                <span class="span1" @click="goCommissionDetail(scope.row)">
                  <template v-if="scope.row.project==4">交易分润</template>
                  <template v-else-if="scope.row.project==5">利润提现</template>
                  <template v-else-if="scope.row.project==12">提现退回</template>
                  <template v-else>未知状态</template>
                </span>
              </template>
            </el-table-column>
            <el-table-column
              prop="deposited_amount"
              label="金额"
              align="center">
              <template slot-scope="scope">
                <span :class="scope.row.type === 0 ?'green':'red'" >
                  {{scope.row.type ===0?'+'+ scope.row.deposited_amount : scope.row.withdraw_amount}}
                </span>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            background
            layout="prev, pager, next"
            :current-page.sync="page.currentPage"
            :page-size="page.pageSize"
            :total="page.total"
            @current-change="changePage"
            v-show="page.total > page.pageSize"
            >
          </el-pagination>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getMemberProfile } from "@/api/shop/personal"
import { getCommissionProfile } from "@/api/shop/commission"
import { getVerificationCode } from "@/api/shop/verificationCode";
import { getCommissionList } from "@/api/shop/commission.js"

import {getCurrency, getShopType} from "@/api/api"
import { mapState, mapActions, store } from "vuex";
import UserMenu from "@/components/userMenu";
import QRCode from "qrcodejs2";

export default {
  name: 'userCommission',
  props: [],
  components: {
    UserMenu
  },
  computed: {
  },
  data() {
    return {
      tableData:[],
      profile:{},
      signUpUrl:null,
      qrcode: '',
      page:{
        currentPage: 1,
        pageSize:10,
        total:0,
        status:'-1',
      },
      date:'',
      commissionStatusOptions:[
        {status:'-1',label:"全部"},
        {status:'0',label: "收入"},
        {status:'1',label: "支出"}
      ],
      pickerOptions: {
        disabledDate(time) {
          return time.getTime() > Date.now();
        },
      }
    }
  },
  async mounted() {
    this.init()
  },
  methods: {
    ...mapActions([
      "loadingOpen",
      "loadingStop",
      "loadingHide",
    ]),
    back () {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page);
    },
    getCurrency(){
      return getCurrency()
    },
    handleClick(tab, event) {
      this.page.status = tab.name;
      this.getCommissionList()
    },
    async init(){
      const url = window.location.href;
      this.signUpUrl = url.replace("user/commission","register") + '?distributorCode=';
      await this.getCommissionProfile()
      this.creatQrCode(this.signUpUrl+this.profile.distributor_code)
      this.getCommissionList()
    },
    async getCommissionProfile(){
      this.loadingOpen();
      const params = {
      };
      var response = await getCommissionProfile(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.profile = response.body;
      }
    },

    onCopy(){
      this.$notify({
        message: '复制成功',
        type: 'success'
      });
    },
    onError(){
      this.$notify.error({
        message: '复制失败',
      });
    },
    creatQrCode(data) {
      var qrcode = new QRCode(this.$refs.qrCodeUrl, {
        text: data, // 需要转换为二维码的内容
        width: 150,
        height: 150,
        colorDark: "#000000",
        colorLight: "#ffffff",
        correctLevel: QRCode.CorrectLevel.H,
      });
    },
    downLoadImg(){
      let href = this.$refs.qrCodeUrl
      let a = document.createElement("a")
      a.href =href.getElementsByTagName("img")[0].src
      a.download = "我的邀请码.png";
      a.click()
    },
    async getCommissionList(){
      this.loadingOpen();
      const params = {
        current_page: this.page.currentPage,
        page_size: this.page.pageSize,
        status: Number(this.page.status),
      };
      if(this.date){
        params.start = this.date[0]
        params.end = this.date[1]
      }
      var response = await getCommissionList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.tableData = response.body.get_commission_list_models;
        this.page.total = response.body.total;

      }
    },
    changePage(){
      this.getCommissionList()
    },
    goCommissionDetail(obj){
      console.log('obj',obj)
      let isWithdraw
      let type
      //let isWithdraw = obj.project !== 4;
      if (obj.project === 4) {
        type = 'distribute'
        isWithdraw = false
      } else if (obj.project === 22) {
        type = 'alliance'
        isWithdraw = false
      } else if (obj.project === 1 && obj.withdraw_amount) {
        type = 'distribute'
        isWithdraw = true
      }else if (obj.project === 1 && obj.deposited_amount) {
        type = 'distribute'
        isWithdraw = false
      }else {
        type = null
        isWithdraw = true
      }

      this.$router.push({
        path: '/user/commissionDetail',
        query: {
          id: obj.id,
          isWithdraw: isWithdraw,
          type
        }
      })
    }
  },

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.user{
  background: #fff;
  padding: 40px 0;
  .layout{
    display: flex;
  }

  .user_left{
    width: 200px;
  }
  .user_main{
    flex:1;
    margin-left: 20px;
    .h1{
      height: 40px;
      border-bottom: 1px solid #ddd;
      font-size: 18px;
      color: #000;
      text-indent: 10px;
    }
  }
}
.commission::v-deep{
  .commission_top{
    background: #f5f5f5;
    padding: 20px;
    margin-top: 20px;
    margin-bottom: 20px;
    .p1{
      margin-bottom: 10px;
      .span1{
        font-size: 16px;
        color: #000;
        font-weight: bold;
        margin-right: 15px;
      }
      .span2{
        color: #e62129;
        font-size: 16px;
        font-weight: bold;
        margin-right: 15px;
      }
      .span3{
        color: #288c29;
        font-size: 16px;
        font-weight: bold;
        margin-right: 15px;
      }
    }
    .p2{
      color: #000;
      font-size: 14px;
      margin-bottom: 5px;
      .span1{
        margin: 0 15px;
      }
      .span2{
        text-decoration: underline;
        cursor: pointer;
        margin-left: 5px;
      }
      .span3{
        color: #e62129;
        font-size: 16px;
        font-weight: bold;
        margin:0 5px
      }
      .el-button{
        margin-right: 10px;
      }
    }

  }
  .commission_main{
    .el-tabs{
      position: relative;
    }
    .el-tabs-date{
      position: absolute;
      right: 5px;
      top: 3.5px;
    }
    .el-tabs__header{
      margin: 0px;
    }
    .el-tabs__nav-wrap::after{
      height: 1px;
    }
    .el-tabs__active-bar{
      background-color:$redColor
    }
    .el-tabs__item.is-active{
      color:$redColor;
    }
    .el-tabs__item:hover{
      color:$redColor;
    }
    .el-tabs__item{
      font-size: 18px;
      padding: 0 20px;
    }
    .el-table{
      .span1{
        text-decoration: underline;
        cursor: pointer;
      }
      .red{
        color: #ff0000;
      }
      .green{
        color: #449745;
      }
      // th{
      //   text-align: center;
      // }
      // td{
      //   text-align: center;
      // }

    }
  }

}
.qrcode::v-deep{
  .qrcode_h1{
    font-size: 16px;
    color: #333;
    font-weight: bold;
    margin-bottom: 5px;
  }
  .qrcode_img{
    display: flex;
    justify-content: center;
    img{
      display: inline-block;
    }
  }
  .el-button{
    margin: 0 auto;
    display: block;
    margin-top: 10px;
  }
  .qrcode_p{
    font-size: 14px;
    margin-top: 10px;
    line-height:22px;
    color:#888;
    i{
      color: $redColor;
      font-size: 18px;
      margin-right: 5px;
    }
  }
}
</style>

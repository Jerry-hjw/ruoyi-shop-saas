<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="佣金管理"
      left-text="" left-arrow @click-left="back"
    >
      <template #right>
        <div class="cart-header-right" @click="go('/commissionLists')">佣金明细</div>
      </template>
    </van-nav-bar>
    <div class="wrapper">
      <div class="personal-header">
        <div class="bg-extend"></div>
        <div class="personal-card">
          <div class="personal-card-top">
            <div>
              <div>可提现金额（{{getShopCurrencyName()}}）</div>
              <div class="commission-container"><span class="amount">{{toFixed(profile.available_balance)}}</span></div>
            </div>
            <div >
              <div>冻结金额（{{getShopCurrencyName()}}）</div>
              <div class="commission-container"><span class="amount">{{toFixed(profile.frozen_balance)}}</span></div>
            </div>
          </div>

<!--          <div class="personal-card-bottom">
            <div @click="go('/commissionBill')">
              <p><span class="span1">{{ profile.order_num }}</span>笔</p>
              <p>本月成交</p>
            </div>
            <div>
              <p><span class="span">{{profile.member_month_num}}</span>人</p>
              <p>本月新用户</p>
            </div>
            <div>
              <p><span class="span">{{profile.member_total_num}}</span>人</p>
              <p>累计客户</p>
            </div>
          </div>-->
        </div>
      </div>

      <div class="personal-features-container">
        <van-cell
          title="立即提现"
          is-link
          to="withdrawal"
        />
        <van-cell
          title="银行卡管理"
          is-link
          :to="{name : 'bankLists',params: {id:profile.menber_id}}"
        />
        <van-cell
          title="提现明细"
          is-link
          :to="{name : 'withdrawLists'}"
        />
        <van-cell
          style="display: none"
          title="查看账单"
          is-link
          :to="{name : 'commissionBill'}"
        />
      </div>

    </div>
    <Tabbar />
    <van-popup v-model="showQr" round  closeable close-icon-position="top-right" class="pick_up_code">
      <div class="block">
        <ul>
          <li>
            <div class="title">我的推荐码</div>
          </li>
        </ul>
        <ul>
          <li>
            <div style="text-align: center">
              <van-image
                width="180px"
                height="180px"
                :src="qrcode"
                id="qrCode">
              </van-image>
            </div>
          </li>
        </ul>
        <van-button @click="handleDownloadLocal" class="commission-number-copy" style="margin-left: 38%" plain size="mini" type="danger">保存到本地</van-button>
      </div>
    </van-popup>
  </div>
</template>

<script>
import { getMemberProfile } from "@/api/shop/personal"
import { getCommissionProfile } from "@/api/shop/commission"
import tabbar from "@/layouts/tabbar"
import chat from "@/assets/icon/chat.png"
import { getVerificationCode } from "@/api/shop/verificationCode";
import {Dialog, Notify} from "vant";
import {toFixed} from "@/utils/common";
import {getCurrency, getPlatFormType} from "@/api/api"
import QRCode from "qrcode";

export default {

  name: 'commission',

  mixins: [],

  components: {
    Tabbar: tabbar
  },

  props: {},

  data() {
    return {
      memberProfile: {
        memberId: null,
        username: null,
        phone: null,
        integration: null,
        collectionNumber: null,
        couponNumber: null,
      },
      distributorId: 0,
      chat: chat,
      profile:{
        id:null,
        balance: null,
        referralCode: null
      },
      signUpUrl: '',
      showQr: false,
      qrcode: '',
    }
  },

  computed: {},

  watch: {},

  created() {
    this.initCommissionProfile();
    const url = window.location.href;
    this.signUpUrl = url.replace("commission","signUp") + '?distributorCode=';
  },
  mounted() {
  },

  destroyed() {
  },

  methods: {
    handleDownloadLocal(){
      //创建一个a标签节点
      let a = document.createElement("a")
      //设置a标签的href属性（将canvas变成png图片）
      a.href =this.qrcode.replace('image/png', 'image/octet-stream')
      //设置下载文件的名字
      a.download = "我的邀请码.png";
      //点击
      a.click()
    },
    openQr(){
      // const link = this.signUpUrl + this.profile.distributor_code;
      // console.log("link:" + link);
      // QRCode.toDataURL(link).then(url => {
      //   console.log("url:" + url);
      //   this.qrcode = url;
      //   this.showQr = true;
      // })
      this.$router.push({ name: 'commissionQr', query: { distributorCode: this.profile.distributor_code }})
    },
     getCurrencyType(){
        return getCurrency();
      },
    commissionDetails() {

    },
    initCommissionProfile() {
      getCommissionProfile().then(response => {
        this.profile = response.data.body;
      })
    },
    back() {
      this.$router.push("personal")
    },
    go(index) {
      this.$router.push(index)
    },
    onCopy(){
      Dialog.alert({message:'复制成功'});
    },
    onError(){
      Dialog.alert({message:'复制失败'});
    },
    toFixed(value){
      return toFixed(value)
    },
    getShopCurrencyName() {
      if (getPlatFormType() !== "CN") {
        return getCurrency();
      } else {
        return "元"
      }
    },

  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");

/deep/ .van-hairline--bottom::after {
  border-bottom-width: 0;
}

.title {
  font-size: 22px;
  padding: 0px 5px 4px 15px;
  color:#333
}

.header {
  background: @primary-color;
}

.bg-extend {
  background: @primary-color;
  width: 100%;
  height: 100px;
  border-bottom-right-radius: 20px;
  border-bottom-left-radius: 20px;
}

.personal-card {
  margin: -65px 15px 15px;
  background: #fff;
  border-radius: 10px;
  min-height: 120px;
  display: block;
  /*flex-direction: column;*/
  /*justify-content: center;*/
  vertical-align: center;
  .personal-card-top{
    display: flex;
    padding: 15px;
    >div{
      flex:1
    }
  }
  .personal-card-bottom{
    border-top: 1px solid #ddd;
    padding: 15px;
    display: flex;
    justify-content:space-between;
    > div{
      flex:1;
      text-align: center;
      p{
        color: #999;
        font-size: 14px;
      }
      .span1{
        color: #ef545b;
        font-size: 18px;
        font-weight: bold;
        margin-right: 5px;
      }
      .span{
        color: #ef545b;
        font-size: 18px;
        color: #333;
        font-weight: bold;
        margin-right: 5px;
      }
    }
  }
  .personal-list {
    align-items: center;
    margin-bottom: 15px;
    padding: 15px 15px 0;
  }

  .personal-head img {
    width: 50px;
    height: 50px;
    border-radius: 50%;
    margin-right: 10px;
  }

  .personal-name {
    font-size: 16px;
    font-weight: 700;
    color: #333;
  }

  .personal-number {
    color: #999999;
  }

  .personal-head-right img {
    width: 10px;
  }

  .personal-features {
    padding: 0 15px;

    & > div {
      width: 20%;
      margin: 0 5%;
      text-align: center;
      color: #333;
      line-height: 22px;
      cursor: pointer;

      .features-value {
        font-size: 18px;
        font-weight: 400;
      }
    }
  }
}

.order-container {
  margin: 0 15px 15px;
  border-radius: 10px;
  background: #fff;

  .order-head {
    border-bottom: 1px solid @divider-color;
    line-height: 40px;
    padding: 0 15px;

    .order-head-title {
      color: #333;
    }

    .order-head-more {
      color: #999999;
    }
  }

  .order-features {
    padding: 0 25px;

    .order-features-list {
      padding: 25px 0 15px;
      text-align: center;

      .order-features-icon {
        position: relative;

        & img {
          width: 30px;
          margin-bottom: 5px;
        }

        & span {
          position: absolute;
          top: -10px;
          right: -5px;
          display: inline-block;
          border-radius: 50%;
          line-height: 18px;
          color: #fff;
          background: #e62129;
          min-width: 18px;
          font-size: 12px;
          text-align: center;
        }
      }
    }
  }
}

.personal-features-container {
  margin: 0 15px 15px;
  background: #fff;
  border-radius: 10px;
  overflow: hidden;

  .personal-features-list {
    border-bottom: 1px solid @divider-color;
    padding: 10px 15px;
    line-height: 25px;
    align-items: center;
    color: #333;
  }
  .recommend{
    display: flex;
    align-items: center;
    justify-content: flex-end;
    .van-button{
      width: 45px;
      height: 30px;
      margin-left: 10px;
      border-radius: 5px;
      padding: 0px;
      display: inline-block;
      i{
        font-size: 25px;
      }
    }
  }
}

.features-right img {
  width: 10px;
  display: flex;
  align-items: center;
}
.commission-container{
  color: #e62129;
  margin-top: 5px;
  .amount{
    font-size: 22px;
  }
  .amount-s{
    font-size: 14px;
  }
}
.commission-number{
  color: #333;
  margin-right: 5px;
}
.commission-number-copy{
  padding: 5px 20px;
}

.pick_up_code{
  width: 90%;
  max-width: 400px;
  .block {
    padding: 20px 0 ;
  }
}
</style>


<template>
  <div >
    <van-nav-bar
      class="header"
      title="支付结果"
      left-text="" left-arrow @click-left="back"
    >
    </van-nav-bar>
    <div class="pay-return">
      <van-icon name="checked" />
      <p class="p1">恭喜您</p>
      <template v-if="payType == 3">
        <p class="p2" v-if="getPlatFormType === 'CN'">订单已提交，请尽快联系微信客服进行汇款，汇款后请上传凭证</p>
        <p class="p2" v-else>订单已提交，请尽快汇款并上传凭证</p>
        <template v-if="getPlatFormType == 'HK'">
          <!-- 海外 -->
          <p class="p3"> 
            <span class="label_name">中文名称：</span> 
            <span class="label_value">{{ companyCN }}</span>
          </p>
          <p class="p3">
            <span class="label_name">英文名称：</span>
            <span class="label_value">{{ companyEn }}</span></p>
          <p class="p3">
            <span class="label_name"></span>
            <span class="label_value">{{ companyRemark }}</span>
          </p>
          <p class="p3">
            <span class="label_name">Bank Name：</span>
            <span class="label_value">{{orderConfig.order_deposit}}</span>
          </p>
          <p class="p3">
            <span class="label_name">银行账户：</span>
            <span class="label_value">{{ accountArr[0] }}</span>
          </p>
          <p class="p3">
            <span class="label_name"></span>
            <span class="label_value">{{ accountArr[1] }}</span>
          </p>
          <p class="p3">
            <span class="label_name">Bank Address：</span>
            <span class="label_value">{{ address }}</span></p>
          <p class="p3">
            <span class="label_name">Swift Code：</span>
            <span class="label_value">{{ swiftCode }}</span>
          </p>
          <p>
            <span style="margin-left: 10px">
              <van-icon size="20"
                v-clipboard:copy="'公司名称:' + orderConfig.order_company +
                '\n' + '开户行:' + orderConfig.order_deposit +
                '\n' + '银行账户:' + orderConfig.order_bank_account"
                v-clipboard:success="onCopy"
                v-clipboard:error="onError">复制</van-icon>
            </span>
          </p>
        </template>

        <template v-else-if="getPlatFormType == 'SG'">
          <!-- 新加坡 -->
          <p class="p3">
            <span class="label_name">Account Name：</span>
            <span class="label_value">WINE MICRO STORAGE DIGITALIZETECHNOLOGY NETWORK PTE.LTD.</span>
          </p>
          <p class="p3">
            <span class="label_name">Currency Account number：</span>
            <span class="label_value">SGD 0105727083</span>
          </p>
          <p class="p3">
            <span class="label_name">Name of Bank：</span>
            <span class="label_value">Standard Chartered Bank (Singapore) Limited</span>
          </p>
          <p class="p3">
            <span class="label_name">Address of Bank：</span>
            <span class="label_value">6 Battery RoadSingapore 049909</span>
          </p>
          <p class="p3">
            <span class="label_name">Bank Code：</span>
            <span class="label_value">9496</span>
          </p>
          <p class="p3">
            <span class="label_name">Branch Code：</span>
            <span class="label_value">001</span>
          </p>
          <p class="p3">
            <span class="label_name">Swift Code：</span>
            <span class="label_value">SCBLSG22</span>
          </p>
          <p class="p3">
            <span class="label_name">Registered office Address：</span>
            <span class="label_value">10 ueI CRESCENT<br/>#03-97<br/>UBlTECHPARK<br/>SBNGAPORE (408584)</span>
          </p>

          <p>
            <span style="margin-left: 10px">
              <van-icon size="20"
                v-clipboard:copy="'Account Name：WINE MICRO STORAGE DIGITALIZETECHNOLOGY NETWORK PTE.LTD.' +
                '\n' + 'Currency Account number：SGD 0105727083' + 
                '\n' + 'Name of Bank：Standard Chartered Bank (Singapore) Limited' +
                '\n' + 'Address of Bank：6 Battery RoadSingapore 049909' + 
                '\n' + 'Bank Code：9496' + 
                '\n' + 'Branch Code：001' + 
                '\n' + 'Swift Code：SCBLSG22' +
                '\n' + 'Registered office Address：10 ueI CRESCENT#03-97 UBlTECHPARK SBNGAPORE (408584)'"
                v-clipboard:success="onCopy"
                v-clipboard:error="onError">复制</van-icon>
            </span>
          </p>
        </template>

        <template v-else>
          <!-- 国内 -->
          <!-- <p class="p2">公司名称：{{orderConfig.order_company}}</p>
          <p class="p2">开户行：{{orderConfig.order_deposit}}</p>
          <p class="p2"><span>账号：{{orderConfig.order_bank_account}}</span> <span style="margin-left: 10px">
            <van-icon size="20"
              v-clipboard:copy="'公司名称:' + orderConfig.order_company +
              '\n' + '开户行:' + orderConfig.order_deposit +
              '\n' + '账号:' + orderConfig.order_bank_account"
              v-clipboard:success="onCopy"
              v-clipboard:error="onError">复制</van-icon></span></p> -->

            <div class="contact-box">
              <van-button type="danger" @click="toWechat" round block>联系客服</van-button>
              <div class="qrcode">
                <img src="@/assets/kefu_img.jpg" alt="qrcode" />
              </div>
            </div>
        </template>
      </template>

      <template v-else-if="payType == 8">
        <template v-if="getPlatFormType !== 'SG'">
          <p class="p2">订单已提交，请到店进行支付取货</p>
          <p class="p2">公司名称：{{orderConfig.order_company}}</p>
          <p class="p2">電話：853-2875 5816</p>
          <p class="p2">地址：澳門馬摣度博士大馬路31-55號海景豪園地下C</p>
        </template>
        <template v-else>
          <p class="p2">订单已提交，请到店进行支付取货</p>
          <p class="p3">
            <span class="label_name">Name of Company：</span>
            <span class="label_value">WINE MICRO STORAGE DIGITALIZETECHNOLOGY NETWORK PTE.LTD.</span>
          </p>
          <p class="p3">
            <span class="label_name">Address：</span>
            <span class="label_value">10 ueI CRESCENT<br/>#03-97<br/>UBlTECHPARK<br/>SBNGAPORE (408584)</span>
          </p>
        </template>
      </template>
      <template v-else-if="payType == 10">
        <p class="p2">订单已提交，请尽快开具支票并拍照上传</p>
        <p class="p2">支票抬头：酒微倉數字化科技網絡有限公司</p>
      </template>
      <template v-else><p class="p2">本次交易支付成功</p></template>
      <van-button @click="go('order')">查看订单列表</van-button>
      <van-button @click="go('uploadRemittanceCertificateType')" v-if="payType == 3">上传凭证</van-button>
      <van-button @click="go('uploadRemittanceCertificateType')" v-if="payType == 10">上传支票凭证</van-button>
    </div>
  </div>

</template>


<script>
import {getCurrency,getPlatFormType} from "@/api/api";
import {Dialog} from "vant";
import {payOrder,getOrderStatus} from "@/api/shop/placeOrder";
import {getConfig} from "@/api/shop/paySuccess";

export default {

  name: 'pay',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      orderStatus:0,
      orderId:null,
      html:null,
      payType:null,
      warehouseType:null,
      orderConfig: {},

      //银行付款时先关
      //备注
      companyRemark: null,
      //中文名
      companyCN: null,
      //英文名
      companyEn: null,
      accountArr: [],
      //地址
      address: null,
      swiftCode: null
    }
  },

  computed: {
    getPlatFormType() {
      return getPlatFormType()
    }
  },

  watch: {},

  created() {
    this.initPaySuccess();
  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    onCopy(){
      Dialog.alert({message:'复制成功'});
    },
    onError(){
      Dialog.alert({message:'复制失败'});
    },
    initOrderConfig(warehouseType){
      getConfig(warehouseType).then(response => {
        this.orderConfig = response.body;
        console.log('this.orderConfig',this.orderConfig)
        if(this.getPlatFormType !== 'CN') {
          this.showInfo()
        }
      })
    },
    // 联系客服
    toWechat() {
      window.location.href = 'https://work.weixin.qq.com/kfid/kfc3f9d21726c0c6d92'
    },
    showInfo() {
      let reg1 = /[^\u4e00-\u9fa5]+/g;
      let reg2 = /([\u4e00-\u9fa5]+)/g
      let arr1 = [], arr2 = [], orderCompany = '';
      orderCompany = this.orderConfig.order_company
      //匹配非中文
      arr1 = orderCompany.match(reg1) ? orderCompany.match(reg1) : [];
      //匹配中文
      arr2 = orderCompany.match(reg2) ? orderCompany.match(reg2) : [];
      //公司英文名稱
      this.companyEn = arr1.length > 0 ? arr1[0].trim().substring(0,arr1[0].trim().indexOf('（')) : ''
      // 公司中文名稱
      this.companyCN = arr2.length > 0 ? arr2[0] : ''
      //备注
      this.companyRemark = orderCompany.indexOf('（') != -1 ? `(${arr2[1]}：${arr2[2]})` : ''
      //账户、地址、swift code
      let accArr = this.orderConfig.order_bank_account.split('/')
      accArr = accArr.map(v => v = v.trim())
      this.accountArr = accArr
      //地址
      let addressStr = accArr[2].substr(accArr[2].indexOf(':')+1)
      // this.address = addressStr + '/' + accArr[3]
      this.address = addressStr
      //swift code
      let swiftStr = accArr[accArr.length - 1]
      this.swiftCode = swiftStr.substr(swiftStr.indexOf(':')+1).trim()
    },
    back () {
      this.$router.push('/order?type=1')
    },
    initPaySuccess(){
      this.payType = this.$route.query.payType;
      this.orderId = this.$route.query.orderId;
      this.warehouseType = this.$route.query.warehouseType;
      this.initOrderConfig(this.warehouseType);
    },
    go(page) {
      this.$router.push({name: page,query:{id:this.orderId,warehouseType:this.warehouseType}});
    },
    index(){
      this.$router.push("index");
    }
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");
.pay-return{
  // height: 100vh;
  // background: #fff;
  padding-top:70px;
  text-align: center;
  /deep/ i{
    font-size: 90px;
    color: #3cc56d;
    margin-bottom: 30px;
  }
  .p1{
    font-size: 18px;
    color: #333;
    margin-bottom: 2px;
  }
  .p2{
    font-size: 14px;
    color: #666;
    margin-bottom: 30px;
  }
  .p3{
    font-size: 14px;
    color: #666;
    text-align: left;
    padding-right: 10px;
    margin-bottom: 15px;
    display: flex;
    span.label_name {
      display: block;
      text-align: right;
      flex: .6;
      margin-right: 5px;
    }
    span.label_value {
      flex: 1;
      display: block;
      line-height: 20px;
      text-align: left;
    }
  }
  .van-button{
    color: #fff;
    background: @red-color;
    border: none;
    border-radius: 35px;
    height: 35px;
    padding: 0 50px;
    margin-bottom: 10px;
  }
}

// 联系客服
.contact-box {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  margin: 0 auto 20px;
  width: 250px;
  max-width: 50%;
  .qrcode {
    width: 100%;
    img {
      width: 100%;
    }
  }
}
</style>


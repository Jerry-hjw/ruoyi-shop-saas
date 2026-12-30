<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="我的推荐码"
      left-text="" left-arrow @click-left="back"
    />
    <div class="commissionQr">
      <div class="img">
        <vue-qr :text="signUpUrl" :margin="10" :size="300" :logoSrc="logoImg" :logoScale="0.2"></vue-qr>
      </div>
      <p class="p">长按可保存推荐二维码图片</p>
      
      <div class="commissionQr_bottom">
        <span class="span">推荐码</span>
        <div class="right">
          <span class="span2">
          {{distributorCode}}</span>
          <van-button class="commission-number-copy" plain  type="danger"
            v-clipboard:copy="signUpUrl"
            v-clipboard:success="onCopy"
            v-clipboard:error="onError">复制</van-button>
        </div>
        
      </div>
      
      

      
    </div>
    <p class="p1">
        <van-icon name="warning-o" size="18" color="red" style="vertical-align: -15%"/>
        分销合作伙伴，您好，您可以将以上二维码或推荐码提供给您的朋友。如您的朋友通过该二维码或推荐码首次注册成为酒微仓商城会员，他的所有订单将计算佣金给您。</p>
    
  </div>
</template>

<script>
import VueQr from 'vue-qr'
import {Dialog, Notify} from "vant";
import { mapState, mapActions, store } from "vuex";
export default {

  name: 'commissionQr',
  mixins: [],
  components: {
    VueQr
  },
  props: {},
  data() {
    return {
      distributorCode:null,
      signUpUrl:null,
      qrcode:'',
      logoImg: require("@/assets/icon/logo5.png")
    }
  },

  computed: {},

  watch: {},

  created() {
    this.distributorCode = this.$route.query.distributorCode
    const url = window.location.href;
    this.signUpUrl = url.replace("commissionQr","signUp");
    // this.qrImg();
    this.loadingHide()
    
  },

  mounted() {
  },

  destroyed() {
  },

  filters: {
  },

  methods: {
    ...mapActions([
      "loadingOpen", // 打开
      "loadingStop", // 关闭
      "loadingHide" // 直接关闭
    ]),
    back() {
      this.$router.back()
    },
    qrImg(){
      const link = this.signUpUrl ;
      console.log("link:" + link);
      QRCode.toDataURL(link).then(url => {
        console.log("url:" + url);
        this.qrcode = url;
      })
    },
    onCopy(){
      Dialog.alert({message:'复制成功'});
    },
    onError(){
      Dialog.alert({message:'复制失败'});
    },
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");
.commissionQr{
  background: #fff;
  border-radius: 10px;
  margin: 15px;
  .h1{
    font-size: 15px;
    color: #333;
    padding: 15px;
  }
  .img{
    text-align: center;
    position: relative;
    img{
      width: 180px;
      height: 180px;
    }
    .logo{
      position:absolute;
      width: 40px;
      height: 35px;
      left: 50%;
      top: 50%;
      z-index: 1;
      margin-left: -20px;
      margin-top: -17.5px;
      background: #fff;
      // background: rgba(255, 255, 255, 0.8)
    }
  }
  .p{
    text-align: center;
    font-size: 14px;
    color: #999;
  }
  
  .commissionQr_bottom{
    border-top: 1px solid #ddd;
    font-size: 14px;
    color: #999;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 15px;
    margin-top: 10px;
    .right{
      display: flex;
      align-items: center;
      .span2{
        color: #333;
      }
      .van-button{
        height: 30px;
        border-radius: 5px;
        margin-left: 10px;
      }
    }
  }
}
.p1{
  font-size: 14px;
  margin: 0 15px;
  margin-top: 10px;
  line-height:22px;
  color:#999;
}
</style>


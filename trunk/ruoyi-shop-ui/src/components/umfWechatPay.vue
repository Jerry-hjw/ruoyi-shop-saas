<template></template>
<script>
import {getCurrency} from "@/api/api";
import {Dialog} from "vant";
import wx from 'weixin-jsapi'
import {wechatNotifyDetail,weChatPaySuccess} from '@/api/shop/umf'

export default {

  name: 'umfWechatPay',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      info:{},
      signStr:"",
      umfSign:"",
      orderId:null
    }
  },

  computed: {},

  watch: {},

  created() {
    this.initWx();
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
    back () {
      this.$router.back()
    },
    initWx(){
      wechatNotifyDetail().then(response => {
        console.log("wechatNotifyDetail:" + response);
        if(response.head.code != "00"){
          Dialog.alert({
            message: response.head.message,
            confirmButtonText:"确定",
            confirmButtonColor:"#000"
          }).then(() => {
            this.go("/payFail")
          })
          return ;
        }
        this.orderId = response.body.order_id;
        if(!response.body.pay_info || response.body.pay_info == null){

        }else{
          this.info = response.body.pay_info;
          this.signStr = response.body.sign_str;
          this.umfSign = response.body.umf_sign;
          this.sendWx();
        }
      });
    },
    sendWx(){
       console.log("this.info:",this.info)
      let that = this;
      var config = {
        debug: false, // 开启调试模式,调用的所有api的返回值会在客户端alert出来，若要查看传入的参数，可以在pc端打开，参数信息会通过log打出，仅在pc端时才会打印。
        appId: that.info.app_id, // 必填，公众号的唯一标识
        timestamp: that.info.time_stamp, // 必填，生成签名的时间戳
        nonceStr: that.info.nonce_str, // 必填，生成签名的随机串
        signature: that.signStr,// 必填，签名
        jsApiList: ['chooseWXPay'] // 必填，需要使用的JS接口列表
      };
      wx.config(config);
      wx.ready(function () {
        wx.chooseWXPay({
          timestamp: config.timestamp, // 支付签名时间戳，注意微信jssdk中的所有使用timestamp字段均为小写。但最新版的支付后台生成签名使用的timeStamp字段名需大写其中的S字符
          nonceStr: config.nonceStr, // 支付签名随机串，不长于 32 位
          package: that.info.package_str, // 统一支付接口返回的prepay_id参数值，提交格式如：prepay_id=\*\*\*）
          signType: that.info.sign_type, // 签名方式，默认为'SHA1'，使用新版支付需传入'MD5'
          paySign: that.info.pay_sign, // 支付签名
          success: function (res) {
            console.log("微信支付成功：：：：：",res)
            weChatPaySuccess({id:that.orderId}).then(response => {
              console.log("weChatPaySuccess:" + response);
              if(response.head.code == "00"){
                // 支付成功后的回调函数
                that.$router.push("/paySuccess");
              }else{
                that.$router.push("/payFail");
              }
            });
          },
          cancel: function () {
            console.log("微信支付失败：：：：：",res)
            that.$router.push("/payFail");
          }
        });
      })
    },
    go(page) {
      this.$router.push(page);
    },
    index(){
      this.$router.push("index");
    }
  },
};
</script>

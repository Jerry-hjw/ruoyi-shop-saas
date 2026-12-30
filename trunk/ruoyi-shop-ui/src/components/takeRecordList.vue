<template xmlns="http://www.w3.org/1999/html">
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="线下自提"
      left-text=""
      left-arrow
      @click-left="back"
    >
      <template #right>
        <!--        <div class="cart-header-right">管理</div>-->
      </template>
    </van-nav-bar>
    <div class="order">
      <van-empty v-if="recordList.length<=0" description="暂无数据" />
      <ul class="order_ul">
        <li class="li" v-for="item in recordList" :key="item.id">
          <div class="order_top">
            <span class="span1">{{item.create_time}}</span>
            <span class="span2">{{item.status}}</span>
          </div>
          <ul class="order_shop">
            <li v-for="item2 in item.goods_model_list">
              <div class="img">
                <img :src=getImg(item2.pic) alt="">
              </div>
              <div class="order_text">
                <div class="order_text_left">
                  <h1 class="h1">
                    {{item2.name}}
                  </h1>
                </div>
                <div class="order_text_right">
                  <p class="p1">
                    X{{item2.count}}
                  </p>
                </div>
              </div>
            </li>
          </ul>
          <div class="order_bottom">
            <span class="span1">提货人: {{item.pick_name}} {{item.id_number}}</span>
          </div>
          <div class="order_bottom">
            <span class="span1">提货地址: {{item.area}} </span>
          </div>
          <div class="order_bottom">
            <span class="span1">联系电话: {{item.phone}} </span>
          </div>
          <div class="order_bottom">
            <div style="margin-left: auto" v-if="item.status === '待核销'">
              <van-button @click="updateRecord(item.id)">修改</van-button>
              <van-button @click="changeStatus(item.id)">取消</van-button>
              <van-button @click="getQrcode(item)">提货码</van-button>
            </div>
          </div>
        </li>
      </ul>
    </div>
    <div class="cart-footer flexContainer flexCenter" v-if="!takeAll">
<!--   v-if="!takeAll || !isRefund"   -->
      <div class="cart-btn" @click="toTakeDelivery(recordForm.order_id)">我要自提/代提</div>
    </div>
    <van-popup v-model="show" round  closeable close-icon-position="top-right" class="pick_up_code">
      <div class="block">
        <ul>
          <li>
            <div class="title">提货码</div>
            <div class="tic">请到提货点交给工作人员进行处理</div>
            <div class="tic">请提货人携带有效证件<span style="color:#F00; font-weight:bold">正本</span>提货</div>
          </li>
        </ul>
        <ul>
          <li>
            <div style="text-align: center">
              <van-image
                width="180px"
                height="180px"
                :src="qrcode"
                @click="refreshQrcode">
                <template v-slot:default>
                  <div style="margin-top: -10px;color:#999">点击图片刷新提货码</div>
                </template>
              </van-image>
            </div>
            <div style="text-align: center;color:#999">
              二维码失效时间：{{ timeOut }}
            </div>
          </li>
        </ul>
      </div>
    </van-popup>
    <van-dialog v-model="showSetPassword" title="请输入提货密码" @confirm="submitPassword" show-cancel-button>
      <van-field
        class="border"
        label-width="5.2em"
        label="提货密码："
        v-model="password"
        type="password"
        clearable
        required
      />
    </van-dialog>
  </div>
</template>

<script>
import {getCurrency} from "@/api/api";
import {getTakeRecord, checkTimeOut, changeStatusById, changeQrcode, checkPassword} from "@/api/shop/takeDelivery.js"
import {getImgUrl} from "@/api/api.js"
import QRCode from "qrcode";
import {Dialog, Notify, Overlay, Toast} from "vant";
import {getMemberInfo} from "@/api/shop/personal";
export default {

  name: 'takeRecordList',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      recordList: [],
      pickUpId: null,
      show: false,
      qrcode: '',
      takeAll: false,
      isRefund: false,
      timeOut: null,
      recordForm: {
        order_id: this.$route.params.id,
      },
      showSetPassword:false,
      password:null,
      currentObj:{}

    }
  },

  computed: {

  },

  watch: {
  },

  created() {
    this.bonded = false;
    this.getRecord();
  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    back() {
      this.$router.back()
    },
    getImg(imgPath) {
      return imgPath?getImgUrl() + imgPath:null;
    },
    getRecord() {
      getTakeRecord({order_id: this.$route.params.id}).then(response => {
        this.recordList = response.data.body.take_record_models;
        this.takeAll = response.data.body.take_all;
        this.isRefund = response.data.body.refund;
        if(this.recordList.length<=0){
          this.toTakeDelivery(this.recordForm.order_id);
        }
      })
    },
    toTakeDelivery(id){
      this.$router.push("/takeDelivery/" + id)
    },
    getQrcode(obj){
      this.currentObj = obj;
      getMemberInfo().then(response => {
        var is_take_password_by_qrcode = response.data.body.is_take_password_by_qrcode;
        var password = response.data.body.take_delivery_password;
        if(is_take_password_by_qrcode === 0){
          this.buildQrcode(this.currentObj);
        }else{
          if(password == null || password == ''){
            this.$router.push({name:'UpdateTakeDeliveryPassword',query:{type:1}})
            return ;
          }
          this.showSetPassword = true;
          this.password = null;
        }
      })

    },
    buildQrcode(obj){
      checkTimeOut({id: obj.id}).then(response => {
        let timeOut = response.data.body.time_out;
        QRCode.toDataURL("" + obj.pick_up_sn).then(url =>{
          this.show = true;
          this.qrcode = url;
          if (timeOut != null) {
            this.timeOut = timeOut;
          } else {
            this.timeOut = obj.time_out;
          }
          this.pickUpId = obj.id;
        }).catch(err => {
          console.error(err);
        });
      })
    },
    updateRecord(pickId){
      this.$router.push("/updateTakeRecord/" + pickId)
    },
    changeStatus(id) {
      Dialog.confirm({
        message: "确认取消该提货单吗？",
      }).then(() => {
        changeStatusById({id: id}).then(response => {
          this.getRecord();
        })
      });
    },

    refreshQrcode(){
      changeQrcode({id: this.pickUpId}).then(response =>{
        QRCode.toDataURL("" + response.data.body.qr_code).then(url =>{
          this.qrcode = url;
          this.timeOut = response.data.body.time_out;
        }).catch(err => {
          console.error(err);
        });
      })
    },
    submitPassword(obj){
      if(this.password == null){
        Notify({type: "warning", message: "提货密码不能为空"})
        return;
      }
      checkPassword({password:this.password}).then(response => {
        if (response.data.head.code === "00") {
          this.buildQrcode(this.currentObj);
        }else{
          Notify({type: "warning", message: response.data.head.message})
        }
      })
    }
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");

.title {
  font-size: 22px;
  padding: 0px 5px 4px 15px;
  color:#333
}
.tic{
  padding: 2px 3px 2px 14px;
  color: #555;
  font-size: 14px;
}
.wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
}

.pick_up_code{
  width: 90%;
  max-width: 400px;
  .block {
   padding: 20px 0 ;
  }
}

.cart-footer {
  max-width: 750px;
  position: fixed;
  bottom: 0px;
  padding: 10px 15px;
  background: #fff;
  width: 100%;
  border-top-left-radius: 10px;
  border-top-right-radius: 10px;
  box-shadow: 0 0 5px #ccc;
}
.cart-btn {
  width: 100%;
  height: 36px;
  line-height: 36px;
  color: #fff;
  text-align: center;
  background: #e62129;
  border-radius: 5px;
}
.order_ul{
  padding: 15px;
  .li{
    border-radius: 15px;
    background: #fff;
    box-shadow: 0px 0px 8px #e6e6e6;
    margin-bottom: 10px;;
    .order_top{
      padding: 10px ;
      border-bottom: 1px solid #f0f0f0;
      font-size: 14px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      .span1{
        color: #bbb;
      }
      .span2{
        color:@red-color;
      }
    }
    .order_shop{
      li{
        border-bottom: 1px solid #f0f0f0;
        width: 100%;
        padding: 10px;
        display: flex;
        .img{
          width: 80px;
          height: 80px;
          margin-right: 10px;
          overflow: hidden;
          border-radius: 10px;
          img{
            width: 100%;
            height: 100%;
            object-fit: contain;
            background: url('~@/assets/icon/noPicture.jpg');
            background-size: cover;
            background-position: center;
          }
        }
        .order_text{
          flex:1;
          display: flex;
          .order_text_left{
            flex:1
          }
          .order_text_right{
            text-align: right;
          }
          .h1{
            font-size: 15px;
            color:#333;
            margin-bottom: 10px;
            font-weight: normal;
          }
          .p1{
            color: #999;
          }
        }
      }

    }
    .order_bottom{
      display: flex;
      padding:5px 15px;
      justify-content: space-between;
      align-items: center;
      .span1{
        color: #999;
        b{
          font-weight: normal;
          color: #333;
          margin:0 5px;
        }
        .span2{
          margin-left: 5px;
          color: #333;
        }
      }
      .van-button{
        height: 35px;
        border-radius: 7px;
        background: @red-color3;
        color: #fff;
      }
      .van-button--plain{
        color: #333;
        border: 1px solid #cfcfcf;
        border-radius: 7px;
        background: #fff;

      }
    }
  }

}
.border{
  /deep/ input{
    border: 1px solid #ddd;
    border-radius: 2px;
    height: 30px;
    line-height: 30px;
    margin-top: -2px;
    padding: 0 5px;
  }
}
</style>


<template>
  <div class="order">
    <van-empty v-if="orderList.length<=0" description="暂无订单" />
    <ul class="order_ul">
      <li class="li" v-for="item in orderList" :key="item.id">
        <div class="order_top">
          <span class="span1">{{item.create_time}}</span>
          <span class="span2">{{getStatusName(item)}}</span>
<!--          <span class="span2" v-if="item.comment_status === 1">交易成功</span>-->
        </div>
        <ul class="order_shop">
          <li v-for="item2 in item.get_order_list_product_models" @click="toOrderDetail(item.id)">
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
                <h1 class="h1">
                  {{getCurrencyType()+ ' ' + item2.price}}
                </h1>
                <p class="p1">
                  X{{item2.count}}
                </p>
                <p class="p2" v-if="item.refund_status == 5 && item2.shop_portion_return_product_id && item2.count == item2.refund_count">
                  退款成功
                </p>
                <p class="p2" v-if="item.refund_status == 5 && item2.shop_portion_return_product_id && item2.count != item2.refund_count">
                  已退x{{item2.refund_count}}
                </p>
              </div>
            </div>
          </li>
        </ul>
        <div class="order_bottom">
          <span class="span1 flexAuto">
            共<b>{{item.total_count}}</b>件 <div class="span2">实付{{getCurrencyType()+ ' ' + item.pay_amount}}</div>

          </span>
          <div>
            <van-button plain v-if="item.status === 0" @click="cancelOrder(item)">取消订单</van-button>
            <van-button v-if="item.status === 0 && item.pay_type != 3 && item.pay_type != 8 && item.pay_type != 10" @click="toPay(item)">支付</van-button>
            <van-button v-if="item.status === 0 && item.pay_type === 3 && !item.remittance_bank_account" @click="toUploadCert(item)">上传凭证</van-button>
            <van-button v-if="item.status === 0 && item.pay_type === 3 && item.remittance_bank_account" @click="toUploadCert(item)" >审核中</van-button>
            <van-button v-if="item.status === 0 && item.pay_type === 10" @click="toUploadCert(item)">上传支票凭证</van-button>
            <template v-if="item.warehouse_type != 0 || bondedIsRefund">
              <van-button v-if="((item.status === 1 && item.refund && !item.pick_up) || (item.status === 2 && item.refund)) && item.sign_status != 2 && !item.time_out" @click="toRefund(item.id)">申请退款</van-button>
              <van-button v-if="item.status === 3 && !item.time_out && item.refund && item.sign_status != 2" @click="toRefund(item.id) ">申请退款</van-button>
            </template>
            <van-button  @click="toComment(item.id)" v-if="(item.status === 3 || item.status === 5) && item.comment_status != 1">评价</van-button>
            <van-button v-if="((item.status === 1 || item.status === 2) && item.warehouse_type === 2)" @click="toTakeDelivery(item.id)">提货</van-button>
            <van-button @click="placeAnotherOrder(item)">再下一单</van-button>
          </div>
        </div>
      </li>
    </ul>

  </div>
</template>

<script>
import {getCurrency, getPlatFormType} from "@/api/api"
import {getImgUrl} from "@/api/api.js"
import {cancelOrder,addCartItemByOrder} from "@/api/shop/order"
import {Dialog} from "vant";
import {removeCartIdsCookie, setCartIdsCookie} from "@/utils/auth";
import {checkIsPickUp} from "@/api/shop/refund"
import {changeStatus} from "@/api/shop/takeDelivery"
import {getSysConfig} from "@/api/shop/common";
import {placeOrder} from "@/api/shop/placeOrder";

  export default {
    name: 'orderList',
    props: {
      orderList:Array,
      orderStatusEnum:Array
    },
    mixins: [],
    components: {
    },
    data() {
      return {
        bondedIsRefund:false,
        platformType:process.env.PLATFORM_TYPE
      }
    },
    computed: {},

    watch: {
    },

    created() {
      console.log("orderList:",this.orderList);
      this.initSysConfig();
    },

    mounted() {
    },

    destroyed() {
    },
    methods: {
     getCurrencyType(){
        return getCurrency();
      },
      go(page) {
        this.$router.push(page);
      },
      toOrderDetail(id){
        this.$router.push('orderDetail/'+id);
      },
      getImg(imgPath) {
        return imgPath?getImgUrl() + imgPath:null;
      },
      getStatusName(item){
       var status = item.status;
       console.log("item:",item)
        for(var i = 0;i<this.orderStatusEnum.length;i++){
          if(this.orderStatusEnum[i].code === status){
            if(this.orderStatusEnum[i].code === 1 && getPlatFormType() !== "CN"){
              if(item.shop_take_delivery_max_id != null){
                return "待提货"
              }else{
                return "已存仓"
              }
            }
            return this.orderStatusEnum[i].name;
          }
        }
        return status;
      },
      cancelOrder(obj){
        Dialog.confirm({
          title: '取消订单',
          message: '是否取消该订单',
        })
          .then(() => {
            cancelOrder({id:obj.id}).then(response => {
              if(response.head.code === "00"){
                Dialog.alert({
                  message: '取消成功',
                }).then(() => {
                  this.$emit('refresh')
                })
              }
            })
          })
          .catch(() => {

          })
        ;
      },
      toPay(obj){
        this.$router.push({name:'pay',params:{type:1,warehouseType:obj.warehouse_type,orderId:obj.id}})
      },
      toUploadCert(obj){
        this.$router.push({name:"uploadRemittanceCertificateType",query:{id:obj.id,warehouseType:obj.warehouse_type}})
      },
      toRefund(id) {
          if (this.platformType!=='CN'){
            checkIsPickUp({id: id}).then(response => {
              console.log('response',response)
              if (response.body.is_can_refund==0){
                Dialog.alert({
                  message: "当前没有可退货的商品，请确认是否有处理中的提货单",
                })
                return
              }
              if (response.head.code === '02') {
                Dialog.confirm({
                  message: response.head.message,
                }).then(() => {
                  // changeStatus({order_id: id}).then(response => {
                  //   this.$router.push("/refund/" + id)
                  // })
                  this.$router.push("/refund/" + id)
                });
              } else {
                this.$router.push("/refund/" + id)
              }
            })
          }else {
            this.$router.push("/refund/" + id)
          }



      },
      toComment(id){
        this.$router.push("/comment/" + id)
      },
      toTakeDelivery(id){
        this.$router.push("/takeRecordList/" + id)
      },
      placeAnotherOrder(item){
        addCartItemByOrder({order_id:item.id}).then( response => {
          if(response.body.cart_item_ids != null){
            var ids = response.body.cart_item_ids;
            var idss = "";
            for(var id of ids){
              idss = idss + "," + id.toString()
            }
            // setCartIdsCookie(idss);
            // this.$router.push({ name: 'placeOrder',params:{type:1}})
            this.$router.push({ name: 'cart',params:{warehouseType:item.warehouse_type,ids:idss}})
          }else{
            Dialog.alert({
              message: response.head.message,
              confirmButtonText:"确定",
              confirmButtonColor:"#000"
            })
          }
        })
      },
      initSysConfig(){
        getSysConfig({key:"order.bonded.isRefund"}).then( response => {
          if(response.body.value != null && response.body.value == "true"){
            this.bondedIsRefund = true;
          }
        })
      }
    },
  };
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
  @import url("~@/mytheme");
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
              margin-bottom: 10px;
            }
            .p2{
              color: #f7575e;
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
          margin-bottom: 5px;
          b{
            font-weight: normal;
            color: #333;
            margin:0 5px;
          }
          .span2{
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

</style>


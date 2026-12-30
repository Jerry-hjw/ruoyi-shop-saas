<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="订单详情"
      left-text="" left-arrow @click-left="back"
    />
    <div class="bg-extend"></div>
    <div class="order-container">
      <div class="address-container">
        <div class="goods-list">
          <div class="">订单状态：<span class="amount-red">{{ getStatusName(order.status) }}</span></div>
        </div>
        <div class="goods-list">
          <div class="">订单编号：{{ order.order_sn }}</div>
        </div>
        <div class="goods-list">
          <div class="">下单时间：{{ order.create_time }}</div>
        </div>
        <div class="goods-list">
          <div class="">支付方式：{{ formatPayType(order.pay_type) }}</div>
        </div>
        <div class="goods-list">
          <div class="">仓库类型：{{ warehouseTypeFommat(order.warehouse_type) }}</div>
        </div>

      </div>

      <div class="address-container">
        <div class="cart-list flexContainer" v-for="item in order.get_order_list_product_models">
          <div class="cart-list-left">
            <div class="img">
              <van-image
                :src="getImg(item.pic)"
                :error-icon="defaultIcon"
              />
            </div>
          </div>
          <div class="flexAuto cart-list-right">
            <div class="cart-list-right-top flexContainer">
              <div class="cart-list-right-title flexAuto"> {{ item.name }}</div>
              <div class="cart-list-right-top-right">
                <div class="cart-list-right-amount">{{getCurrencyType()+ ' ' +  item.price }}</div>
                <div class="cart-list-right-total">x{{ item.count }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="address-container">
        <div class="goods-list flexContainer flexCenter">
          <div class="">商品总额：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            {{getCurrencyType()+ ' ' +  order.total_amount }}
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">商品优惠券：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            -{{getCurrencyType()+ ' ' + order.coupon_amount }}
          </div>
        </div>
        <!--        <div class="goods-list flexContainer flexCenter">-->
        <!--          <div class="">活动优惠：</div>-->
        <!--          <div class="address-right flexAuto flexContainer coupon-right">-->
        <!--            -{{getCurrencyType()}}{{order.promotion_amount}}-->
        <!--          </div>-->
        <!--        </div>-->
        <div class="goods-list flexContainer flexCenter">
          <div class="">积分抵扣：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            -{{getCurrencyType()+ ' ' + order.integration_amount }}
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">运费：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            {{getCurrencyType()+ ' ' + order.freight_amount }}
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">税费：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            {{getCurrencyType()+ ' ' + order.tax_amount }}
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">实付金额：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            <span class="amount-red">{{getCurrencyType()+ ' ' + order.pay_amount }}</span>
          </div>
        </div>

      </div>

      <div class="address-container" v-if="order.receiver_name">
        <div class="order-detail-top">
          <div class="order-detail-top-name"><span>{{ order.receiver_name }}</span> {{ order.receiver_phone }}</div>
          <div class="order-detail-top-address">{{ order.address }}</div>
        </div>
        <div class="order-detail-bottom">物流信息：{{ order.delivery_company }}</div>
      </div>

    </div>
    <div class="cart-footer flexContainer flexCenter">
      <div class="cart-btn" @click="checkRefund">查看退货进度</div>
    </div>
    <!-- <CustomerService /> -->
  </div>
</template>

<script>
import {getCurrency} from "@/api/api";
import {getImgUrl} from "@/api/api.js"
import chat from "@/assets/icon/chat.png"
import {getEnum} from "@/api/shop/common";
import {getOrderDetail} from "@/api/shop/order";
import defaultIcon from "@/assets/icon/noPicture.jpg";
import CustomerService from "@/components/customerService"
import {PayTypeEnum} from "@/enums/payTypeEnum";
export default {

  name: 'orderDetail',

  mixins: [],

  components: {
    CustomerService
  },

  props: {},

  data() {
    return {
      defaultIcon: defaultIcon,

      chat: chat,
      checked: true,
      value: 1,
      checked2: false,
      value2: 1,
      order: {},
      orderStatusEnum: []
    }
  },

  computed: {},

  watch: {},

  created() {
    this.initOrderDetail();
    this.getOrderStatusEnum();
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
    initOrderDetail() {
      const id = this.$route.params.id;
      getOrderDetail({id: id}).then(response => {
        this.order = response.body;
      });
    },
    getImg(imgPath) {
      return imgPath?getImgUrl() + imgPath:null;
    },
    getOrderStatusEnum() {
      getEnum({enum_name: 'orderStatusEnum'}).then(response => {
        this.orderStatusEnum = response.body.get_enum_model_list;

      });
    },
    getStatusName(status) {
      for (var i = 0; i < this.orderStatusEnum.length; i++) {
        if (this.orderStatusEnum[i].code === status) {
          return this.orderStatusEnum[i].name;
        }
      }
      return status;
    },
    getAddressOrderEdit() {
      this.$router.push({
        name: "addressOrderEdit", params: {
          id: this.order.id,
          address: {
            name: this.order.receiver_name,
            city: this.order.receiver_city,
            addressDetail: this.order.receiver_detail_address,
            postalCode: this.order.receiver_post_code,
            tel: this.order.receiver_phone,
            areaCode: this.order.area_code
          }
        }
      })
    },
    warehouseTypeFommat(type) {
      if (type === 0) {
        return '保税仓';
      } else if (type === 2) {
        return '海外仓';
      } else {
        return '国内仓';
      }
    },
    formatPayType(value) {
      console.log('formatPayType', value)
      for(var i=0;i<PayTypeEnum.length;i++){
        if(value === PayTypeEnum[i].code){
          return PayTypeEnum[i].name
        }
      }
    },
    checkRefund() {
      var id = this.$route.params.refundId
      this.$router.push('/refundDetail/' + id);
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

.header {
  background: @primary-color;
}

.cart-header-right {
  color: #fff;
}

.cart-body {
  padding: 0 15px 0;
}

.bg-extend {
  background: @primary-color;
  width: 100%;
  height: 70px;
  border-bottom-right-radius: 20px;
  border-bottom-left-radius: 20px;
  padding: 0 15px;
}

.cart-footer {
  max-width: 750px;
  position: fixed;
  bottom: 0px;
  padding: 0px 15px;
  background: #fff;
  width: 100%;
  border-top-left-radius: 10px;
  border-top-right-radius: 10px;
  box-shadow: 0 0 5px #ccc;
  .cart-btn{
    margin-bottom: 10px;
  }
  .cart-btn:nth-child(1){
    margin-top: 10px;
  }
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

.cart-total {
  flex-wrap: wrap;
  align-items: center;
  justify-content: flex-start;
  font-size: 12px;
  margin-right: 10px;

  span {
    color: #e62129;
    font-size: 16px;
    margin-right: 10px;
  }
}

.sub-warehouse {
  margin: 0 10px 10px;
}

.order-container {
  margin: -50px 15px 10px;
}

.address-container {
  background: #fff;
  border-radius: 10px;
  padding: 10px;
  margin-bottom: 15px;
}

.address-container-list {
  padding: 0px 0 10px 10px;
  border-bottom: 1px solid #f4f4f4;
}

.address-container-list:last-child {
  padding-bottom: 0px;
  border-bottom: none;
}

.address-title {
  font-weight: 600;
  font-size: 15px;
  margin-bottom: 5px;
}

.address-left {
  img {
    width: 20px;
    margin-right: 5px;
  }
}

.address-right {
  img {
    width: 8px;
    margin-left: 10px;
  }
}

.img {
  width: 80px;
  height: 80px;
  margin-right: 10px;
  overflow: hidden;
  border-radius: 10px;
  position: relative;

  /deep/ .van-image {
    width: 100%;
    height: 100%;
    position: absolute;
    left: 0;
    top: 0;

    .van-icon__image {
      width: 100%;
      height: 100%;
    }
  }
}

.address-center {
  line-height: 25px;
}

.init-address {
  padding: 2px 10px;
  color: #fff;
  background: #fe6f61;
  border-radius: 10px;
  font-size: 12px;
}

.cart-list-left {
  img {
    width: 75px;
    height: 75px;
    margin-right: 10px;
    object-fit: contain;
  }
}

.cart-list {
  border-bottom: 1px solid #f4f4f4;
  padding-bottom: 10px;
}

.cart-list:last-child {
  padding-top: 10px;
  border-bottom: none;
}

.cart-list-right-title {
  font-weight: 500;
  line-height: 20px;
  height: 40px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  margin-bottom: 5px;
}

.cart-list-right-top-right {
  margin-left: 10px;
  text-align: right;
}

.cart-list-right-total {
  color: #999;
}

.coupon-left {
}

.coupon-right {
  justify-content: flex-end;
  color: #999;
}

.goods-list {
  margin-bottom: 5px;
  color: #333;

  .address-right {
    color: #333;
  }
}

.amount-red {
  color: #e62129 !important;
}

.order-detail-top {
  border-bottom: 1px solid #f4f4f4;
  margin-bottom: 10px;
  padding-bottom: 10px;
}

.order-detail-top-name {
  margin-bottom: 5px;

  span {
    margin-right: 10px;
  }
}

.order-detail-top-address {
  color: #999;
}

@media screen and (max-width: 320px) {
  .cart-btn {
    width: 25%;
  }
}
</style>


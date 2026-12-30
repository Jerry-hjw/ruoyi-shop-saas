<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="退货详情"
      left-text=""
      left-arrow
      @click-left="back"
    >
      <template #right>
        <!--        <div class="cart-header-right">管理</div>-->
      </template>
    </van-nav-bar>
    <div class="wrapper">
      <div class="cart-body">
        <div class="application-time">
          申请时间：{{ refundForm.create_time }}
        </div>
        <div class="address-container" >
          <van-steps
            direction="vertical"
            :active="active"
          >
            <van-step>
              <h3>提交审核中</h3>
            </van-step>
            <van-step v-if="refundForm.status !== 3">
              <h3>商品寄回</h3>
            </van-step>
            <van-step v-if="refundForm.status !== 3 && refundForm.status !== 5 && refundForm.status !== 6">
              <h3>退款结果</h3>
            </van-step>
            <van-step v-if="refundForm.status === 3">
              <h3>审核已拒绝</h3>
            </van-step>
            <van-step v-if="refundForm.status === 5">
              <h3>退款成功</h3>
            </van-step>
            <van-step v-if="refundForm.status === 6">
              <h3>待退款</h3>
            </van-step>
          </van-steps>
        </div>
        <div class="address-container" v-if="refundForm.status === 1 || refundForm.status === 2">
          <div class="refund-text">
            <!-- 成功退款样式 .refund-text-red -->
            <span class="">您的退款申请已经通过审核</span><br />
            请您在七天内将商品按照如下地址寄回<br />
            逾期将自动取消申请</div>
          <div class="refund-text2">
            {{ refundForm.refund_area }}<br />
            收件人：{{ refundForm.name }} 联系电话：{{ refundForm.phone }} <br />
            (请确保电话填写准确，否则会影响物流查询) <br />
          </div>
          <div><div class="cart-btn" @click="go(refundForm.refund_id)">填写商品寄回的快递信息</div></div>
        </div>
        <template>
          <li class="li" v-for="item in refundForm.product_detail_models" :key="item.id">
          <div class="cart-list">
            <div class="flexContainer flexCenter cart-good-li">
              <div class="cart-list-right flexContainer flexCenter flexAuto">
                <div class="cart-img">
                  <img
                    :src= getImg(item.pic)
                    alt=""
                  >
                </div>
                <div class="flexAuto cart-main">
                  <div class="cart-title">{{ item.name }}</div>
                  <div class="cart-title">{{ item.product_attr }}</div>
                  <div class="flexContainer flexBetween">
                    <div class="cart-amount">{{getCurrencyType()+ ' ' +  toFixedPrice(item.price) }}</div>
                    <div class="cart-sum">
                      x{{ item.count }}
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          </li>
        </template>
        <div class="address-container">
          <van-field
            center
            label="退货原因："
            :value= refundForm.reason
            readonly
          >
          </van-field>
          <van-field
            label="退货金额："
            :value= refundAmountStr
            error
            readonly
          />
          <van-field v-if="shippingAmount"
            label="退运费："
            :value= "currency + shippingAmount"
            error
            readonly
          />
        </div>
        <div class="address-container" v-if="company">
          <van-field
          center
          label="快递信息："
          :value= expressText
          readonly
        />
          <div class="cart-btn" @click="toRefundFollow(refundForm.refund_id)" >查看物流</div>
        </div>
      </div>

    </div>
  </div>
</template>

<script>
import {getCurrency} from "@/api/api";
import {getRefundInfo} from "@/api/shop/refund.js"
import {getImgUrl} from "@/api/api.js"
import {toFixed} from "@/utils/common";
export default {

  name: 'refundDetail',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      currency: null,
      refundAmountStr: getCurrency + "0.00",
      shippingAmount: null,
      active: 0,
      company: '',
      expressText: '',
      refundForm: {
        order_id: this.$route.params.orderId,
        refund_id: null,
        create_time: "",
        status: 0,
        product_detail_models: [],
        refund_amount: 0.00,
        discount_amount: 0.00,
        refund_area: '',
        name: '',
        phone: '',
        reason: '7天无理由退货',
      }
    }
  },

  computed: {

  },

  watch: {
  },

  created() {
    this.currency = getCurrency();
    // console.log(this.$route.params.id)
    getRefundInfo({id: this.$route.params.id}).then(response => {
      this.refundForm = response.body
      this.refundAmountStr = this.currency + response.body.refund_amount;
      this.shippingAmount = response.body.shipping_amount;
      this.refundForm.create_time = this.parseTime(response.body.create_time)
      this.company = response.body.company;
      this.expressText = response.body.company + " " + response.body.express_number;
      if (response.body.status === 3) {
        this.active = 1;
      } else if (response.body.status === 5 || response.body.status === 6) {
        this.active = 2;
      } else {
        this.active = response.body.status;
      }
      // console.log(this.refundForm)
    })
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
    toFixedPrice(value) {
      return toFixed(value)
    },
    go(id){
      this.$router.push('/express/' + id)
    },
    getImg(imgPath) {
      return imgPath?getImgUrl() + imgPath:null;
    },
    // 日期格式化
    parseTime(time, pattern) {
      if (arguments.length === 0 || !time) {
        return null
      }
      const format = pattern || '{y}-{m}-{d} {h}:{i}:{s}'
      let date
      if (typeof time === 'object') {
        date = time
      } else {
        if ((typeof time === 'string') && (/^[0-9]+$/.test(time))) {
          time = parseInt(time)
        } else if (typeof time === 'string') {
          time = time.replace(new RegExp(/-/gm), '/');
        }
        if ((typeof time === 'number') && (time.toString().length === 10)) {
          time = time * 1000
        }
        date = new Date(time)
      }
      const formatObj = {
        y: date.getFullYear(),
        m: date.getMonth() + 1,
        d: date.getDate(),
        h: date.getHours(),
        i: date.getMinutes(),
        s: date.getSeconds(),
        a: date.getDay()
      }
      const time_str = format.replace(/{(y|m|d|h|i|s|a)+}/g, (result, key) => {
        let value = formatObj[key]
        // Note: getDay() returns 0 on Sunday
        if (key === 'a') { return ['日', '一', '二', '三', '四', '五', '六'][value] }
        if (result.length > 0 && value < 10) {
          value = '0' + value
        }
        return value || 0
      })
      return time_str
    },

    toRefundFollow(id) {
      this.$router.push('/refundFollow/'+id);
    }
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
  height: 100px;
  border-bottom-right-radius: 20px;
  border-bottom-left-radius: 20px;
  padding: 0 15px;
}
.cart-number {
  line-height: 20px;
  text-align: right;
  color: #fff;
}
.cart-body {
  margin: 10px 0 0;
}
.cart-list {
  background: #fff;
  border-radius: 10px;
  padding: 15px 10px 10px;
  margin-bottom: 15px;
  .cart-list-right {
    align-items: flex-start;
  }
  .cart-img {
    width: 80px;
    height: 80px;
    border-radius: 10px;
    overflow: hidden;
    margin-right: 10px;
    img {
      width: 100%;
      height: 100%;
      object-fit: contain;
    }
  }
  .cart-checkbox {
    margin-right: 10px;
  }
  .cart-main {
    .cart-title {
      color: #333;
      font-size: 14px;
      line-height: 20px;
      // height: 40px;
      max-height: 40px;
      display: -webkit-box;
      -webkit-box-orient: vertical;
      -webkit-line-clamp: 2;
      overflow: hidden;
      margin-bottom: 10px;
    }
    .cart-amount {
      color: #e62129;
      font-size: 16px;
      line-height: 28px;
      font-weight: 600;
    }
    .cart-sum {
      line-height: 28px;
    }
  }
  .del-right {
    display: flex;
    justify-content: flex-end;
  }
  .cart-del {
    margin-top: 10px;
    margin-right: 10px;
    line-height: 25px;
    color: #999;
    img {
      width: 15px;
      margin-right: 5px;
    }
  }
}
.cart-disabled {
  background: #e6e6e6;
  .cart-amount-disabled {
    color: #333;
    padding: 0px 8px;
    border-radius: 20px;
    line-height: 24px;
    height: 24px;
    background: #c6c6c6;
  }
}
.cart-footer {
  max-width: 750px;
  position: fixed;
  bottom: 00px;
  padding: 10px;
  background: #fff;
  width: 100%;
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
.address-container {
  background: #fff;
  border-radius: 10px;
  margin-bottom: 15px;
  overflow: hidden;
}
.cart-good-li {
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 10px;
  padding-bottom: 5px;
}
.cart-list .cart-good-li:last-child {
  border-bottom: none;
  margin-bottom: 0;
}
.application-time {
  margin-bottom: 10px;
  padding-left: 10px;
}
.refund-text,.refund-text2{
  text-align: center;
  padding:10px 10px 5px;
  line-height: 20px;
  font-size: 12px;
  span{
    display: inline-block;
    font-size: 16px;
    margin-bottom: 5px;
  }
}
.refund-text2{
  color: #666;
  margin-bottom: 10px;
}
.refund-text-red{
  color: #e62129;
}
@media screen and (max-width: 320px) {
  .cart-btn {
  }
}
</style>


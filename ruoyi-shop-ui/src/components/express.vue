<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="商品寄回"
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

        <div class="address-container">
          <div class="refund-text">
            <span class="">请把商品寄回至</span></div>
          <div class="refund-text2">
            {{ warehouseName }}<br />
            {{ area }}
          </div>
        </div>
        <div class="address-container">
          <van-field
            v-model="company"
            center
            label="快递公司："
            @click="companyToShow"
            right-icon="arrow"
            readonly
          >
          </van-field>
          <van-field
            v-model="number"
            label="快递单号："
            placeholder="请输入单号"
          />
        </div>
      </div>

    </div>
    <div class="cart-footer flexContainer flexCenter">
      <div class="cart-btn" @click="saveExpressInfo" >确认</div>
    </div>
    <van-popup
      v-model="companyShow"
      round
      position="bottom"
    >
      <van-picker
        show-toolbar
        :columns="companyList"
        @cancel="companyShow = false"
        @confirm="onCompanyConfirm"
        :default-index="companyIndex"
      />
    </van-popup>
  </div>
</template>

<script>
import {getCurrency} from "@/api/api";
import {getExpressInfo,saveExpressInfo} from "@/api/shop/refund.js"
import {Notify} from "vant";
import {toFixed} from "@/utils/common";
export default {

  name: 'express',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      company: '',
      number: '',
      area: '',
      warehouseName: '',
      companyShow: false,
      companyList: [],
      companyIndex: 0,
    }
  },

  computed: {

  },

  watch: {
  },

  created() {
    getExpressInfo({refund_id: this.$route.params.id}).then(response => {
        this.company = response.body.company;
        this.number = response.body.number;
        this.area = response.body.area;
        this.warehouseName = response.body.warehouse_name;
        for (let i = 0; i < response.body.express_company_list.length; i++) {
          this.companyList.push(response.body.express_company_list[i].company_name);
          if (response.body.company === response.body.express_company_list[i].company_name) {
            this.companyIndex = i;
          }
        }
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
    saveExpressInfo(){
      saveExpressInfo({refund_id: this.$route.params.id, company: this.company, number: this.number}).then(response =>{
        if (response.head.code === "00") {
          Notify({type: 'success', message: '保存成功'});
          this.back();
        }
      })
    },
    companyToShow() {
      this.companyShow = true
    },
    onCompanyConfirm(value, index) {
      this.company = value;
      this.companyShow = false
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
    margin-right: 5px;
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
  padding:10px 10px 5px;
  line-height: 20px;
  font-size: 12px;
  span{
    display: inline-block;
    font-size: 16px;
    font-weight: 600;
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


<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="银行卡"
      left-text="" left-arrow @click-left="back"
    />
    <div class="order-container">

      <template v-for="obj in bankCard">
        <div class="address-container">
          <div class="order-detail-top" @click="toWithdrawal(obj)">
            <div class="order-detail-top-name"><span>{{obj.bank_name}}</span></div>
            <div class="order-detail-top-address">{{obj.account_no}}</div>
          </div>
          <div class="order-detail-bottom flexContainer flexBetween">
            <div>
              <van-radio-group v-model="obj.is_default">
                <van-radio :name="1" @click="changIsDefault(obj)">设为默认</van-radio>
              </van-radio-group>
            </div>
            <div class="flexContainer address-handle">
              <div class="flexContainer flexCenter address-handle-btn"><img
                src="../assets/icon/icon_edit.png"
                alt=""
                @click="edit(obj)"
              >编辑</div>
<!--              <div class="flexContainer flexCenter address-handle-btn"><img-->
<!--                src="../assets/icon/icon_del.png"-->
<!--                alt=""-->
<!--                @click="deleteBankCard(obj)"-->
<!--              >删除</div>-->
            </div>
          </div>
        </div>
      </template>
    </div>
<!--    <div class="cart-footer flexContainer flexCenter">-->
<!--      <div class="cart-btn" @click="add">+添加新银行卡</div>-->
<!--    </div>-->
  </div>
</template>

<script>
import { getCurrency} from "@/api/api.js"
import {getBankAccountList,saveBankAccount,editBankAccount,editBankAccountIsDefault,deleteBankAccount } from "@/api/shop/bank.js"
import chat from "@/assets/icon/chat.png"
import {Dialog} from "vant";

export default {

  name: 'bankLists',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      radio: '1',
      distributorId: null,
      bankCard: [],
    }
  },

  computed: {},

  watch: {},

  created() {
    this.distributorId = this.$route.params.id;
    this.initData();
  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    deleteBankCard(obj){
      Dialog.confirm({
        title: '删除银行卡',
        message: '是否删除该银行卡',
      }).then(() => {
        deleteBankAccount(obj.id).then(response => {
          Dialog.alert({
            message: '删除成功',
          }).then(() => {
            this.initData();
          })
        })
      })

    },
    changIsDefault(obj){
      editBankAccountIsDefault(obj).then(response => {
        this.initData();
      })

    },
    initData(){
      getBankAccountList().then(response => {
        this.bankCard = response.data.body.get_bank_account_list_models;
      })
    },
    back() {
      this.$router.push({path:'/withdrawal'})
    },
    add() {
      this.$router.push({path:'/withdrawalBackEdit',query:{distributorId:this.distributorId}})
    },
    edit(row) {
      this.$router.push({path:'/withdrawalBackEdit',query:{id:row.id}})
    },
    toWithdrawal(row){
      this.$router.push({path:'/withdrawal',query:{id:row.id}})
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
  height: 70px;
  border-bottom-right-radius: 20px;
  border-bottom-left-radius: 20px;
  padding: 0 15px;
}
.cart-footer {
  max-width: 750px;
  position: fixed;
  bottom: 0px;
  padding: 10px 15px;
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
.order-container {
  margin: 15px 15px 10px;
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
.address-handle{
  font-size: 12px;
  img{
    width: 17px;
    margin-right: 5px;
  }
}
.address-handle-btn{
  margin-right: 15px;
}
.order-detail-bottom{
  font-size: 12px;
}
@media screen and (max-width: 320px) {
  .cart-btn {
    width: 25%;
  }
}
</style>


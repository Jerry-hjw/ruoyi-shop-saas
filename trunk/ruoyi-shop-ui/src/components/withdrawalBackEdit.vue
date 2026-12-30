<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="银行卡"
      left-text="" left-arrow @click-left="back"
    />
    <div class="order-container">

      <van-cell-group class="verified-list">
        <van-field
          v-model="bankCard.account_name"
          label="真实姓名"
          placeholder="请输入您的真实姓名"
          disabled
        />
      </van-cell-group>
      <van-cell-group class="verified-list">
        <van-field
          v-model="bankCard.identity_card"
          label="身份证号"
          placeholder="请输入您的身份证号码"
        />
      </van-cell-group>

      <van-cell-group class="verified-list">
        <van-field
          v-model="bankCard.bank_name"
          label="开户银行"
          placeholder="请输入您的开户银行"
        />
      </van-cell-group>

      <van-cell-group class="verified-list">
        <van-field
          v-model="bankCard.account_no"
          label="银行卡卡号"
          placeholder="请输入您的银行卡卡号"
        />
      </van-cell-group>

      <van-cell-group class="verified-list">
        <van-field
          v-model="bankCard.phone"
          label="预留手机号"
          placeholder="请输入您的预留手机号"
        />
      </van-cell-group>

      <div class="verified-btn">
        <van-button
          type="danger"
          block
          style="margin-bottom: 10px"
          @click="onSave"
        >保存</van-button>
<!--        <van-button-->
<!--          type="default"-->
<!--          block-->
<!--        >删除</van-button>-->
      </div>

    </div>
  </div>
</template>

<script>
import {getCurrency} from "@/api/api";
import { } from "@/api/api.js"
import {getBankAccountList,saveBankAccount,editBankAccount,deleteBankAccount } from "@/api/shop/bank.js"
import chat from "@/assets/icon/chat.png"
import {Notify} from "vant";

export default {

  name: 'backEdit',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      text: '',
      tel: '',
      te2l: '',
      bankCard: {
        id:null,
        distributor_id:null,
        account_name:null,
        identity_card:null,
        bank_name:null,
        account_no:null,
        phone:null,
        is_default:0
      },
    }
  },

  computed: {},

  watch: {},

  created() {
    if (this.$route.query.id != null){
      console.log("id:" + this.$route.query.id);
      getBankAccountList(this.$route.query.id).then(response => {
        this.bankCard = response.data.body.get_bank_account_list_models[0];
      })
    }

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
    onSave() {
      if (this.bankCard.account_name == null || this.bankCard.account_name.trim() == ""){
        Notify({type: 'warning', message: '真实姓名不能为空'});
        return ;
      }
      if (this.bankCard.identity_card == null || this.bankCard.identity_card.trim() == ""){
        Notify({type: 'warning', message: '身份证号不能为空'});
        return ;
      }
      if (this.bankCard.bank_name == null || this.bankCard.bank_name.trim() == ""){
        Notify({type: 'warning', message: '开户银行不能为空'});
        return ;
      }
      if (this.bankCard.account_no == null || this.bankCard.account_no.trim() == ""){
        Notify({type: 'warning', message: '银行卡卡号不能为空'});
        return ;
      }
      if (this.bankCard.phone == null || this.bankCard.phone.trim() == ""){
        Notify({type: 'warning', message: '预留手机号不能为空'});
        return ;
      }
      if (this.bankCard.id == null){
        saveBankAccount(this.bankCard).then(response => {
          this.$router.push('/choiceBank');
        })
      }else {
        editBankAccount(this.bankCard).then(response => {
          this.$router.push('/choiceBank');
        })
      }
    },
    onDelete(contactInfo) {
    },
    onOversize(file) {
      console.log(file);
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
  margin: 15px;
}
.address-container {
  background: #fff;
  border-radius: 10px;
  padding: 10px;
  margin-bottom: 15px;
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
.verified-btn {
  padding: 32px 0px;
}
.verified-container {
  border-radius: 8px;
  overflow: hidden;
}
.verified-list{
  margin-bottom: 10px;
  border-radius: 8px;
  overflow: hidden;
}
.upload-container{
  background: #fff;
  padding: 10px 16px;
}
.upload-container-list{
  text-align: center;
}

@media screen and (max-width: 320px) {
  .cart-btn {
    width: 25%;
  }
}
</style>


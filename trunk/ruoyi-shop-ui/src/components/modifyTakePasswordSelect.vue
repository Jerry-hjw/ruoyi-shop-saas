<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="修改"
      left-text="" left-arrow @click-left="back"
    />
    <div class="order-container">
      <div v-if="is_take_password_by_delivery_hide == 'true'">
        <van-cell-group class="verified-list">
          <van-field
            label="申请提货是否需要输入提货密码："
            :value=getText(is_take_password_by_delivery)
            placeholder="请选择是或否"
            @click="typeE1"
            label-width="240px"
            readonly
          />
        </van-cell-group>
      </div>
      <div>
        <van-cell-group class="verified-list">
          <van-field
            label="查看提货码是否需要输入提货密码："
            :value=getText(is_take_password_by_qrcode)
            placeholder="请选择是或否"
            @click="typeE2"
            label-width="260px"
            readonly
          />
        </van-cell-group>
      </div>

      <div class="verified-btn">
        <van-button
          type="danger"
          block
          style="margin-bottom: 10px"
          @click="onSubmit"
        >保存</van-button>
      </div>

      <van-popup
        v-model="show1"
        round
        position="bottom"
      >
        <van-picker
          show-toolbar
          :columns="columns1"
          @cancel="show1 = false"
          @confirm="onConfirm1"
        />
      </van-popup>

      <van-popup
        v-model="show2"
        round
        position="bottom"
      >
        <van-picker
          show-toolbar
          :columns="columns2"
          @cancel="show2 = false"
          @confirm="onConfirm2"
        />
      </van-popup>



    </div>
  </div>
</template>

<script>
import {modifyTakePasswordSelect,getMemberProfile} from "@/api/shop/personal"
import {Notify} from "vant";
import defaultIcon from "@/assets/icon/icon_header.png";
import {getSysConfig} from "@/api/shop/common";

export default {

  name: 'modifyTakePasswordSelect',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      canSave: true,
      show1: false,
      show2: false,
      postData: [],
      show: false,
      defaultIcon: defaultIcon,
      is_take_password_by_qrcode:null,
      is_take_password_by_delivery:null,
      columns1:[{text:'否',value:0},{text:'是',value:1}],
      columns2:[{text:'否',value:0},{text:'是',value:1}],
      is_take_password_by_delivery_hide:0
    }
  },

  computed: {},

  watch: {},

  created() {
    this.initMemberProfile();
    this.getDeliveryHide("is.take.password.by.delivery.enable");
  },

  mounted() {

  },

  destroyed() {
  },

  methods: {
    initMemberProfile() {
      const that = this;
      getMemberProfile().then(response => {
        that.memberProfile = response.data.body;
        this.is_take_password_by_delivery=that.memberProfile.is_take_password_by_delivery
        this.is_take_password_by_qrcode=that.memberProfile.is_take_password_by_qrcode
        console.log(that.memberProfile)
      });
    },
    getDeliveryHide(value){
      getSysConfig({key:value}).then( response => {
        this.is_take_password_by_delivery_hide=response.body.value
      })
    },
    back() {
      this.$router.back()
    },

    onConfirm1(value, index) {
      this.is_take_password_by_delivery = value.value;
      this.show1 = false
    },
    onConfirm2(value, index) {
      this.is_take_password_by_qrcode = value.value;
      this.show2 = false
    },
    getText(value){
      if(value == null){
        return value
      }else if(value === 0){
        return "否"
      }else{
        return "是"
      }
    },
    typeE1() {
      this.show1 = true
    },
    typeE2() {
      this.show2 = true
    },

    onSubmit() {
      var params = {
        is_take_password_by_delivery:this.is_take_password_by_delivery,
        is_take_password_by_qrcode:this.is_take_password_by_qrcode
      };
      modifyTakePasswordSelect(params).then(response => {
        const code = response.data.head.code;
        if (code === '00') {
          Notify({type: 'success', message: '修改成功'});
          this.$router.back();
        }else {
          Notify({type: 'warning', message: response.data.head.message})
        }
      })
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
.verified-list {
  margin-bottom: 10px;
  border-radius: 8px;
  overflow: hidden;
}
.upload-container {
  background: #fff;
  padding: 10px 16px;
}
.upload-container-list {
  text-align: center;
}

.img {
  width: 90px;
  height: 90px;
  overflow: hidden;
  border-radius: 10px;
  position: relative;

  /deep/ .van-image {
    width: 100%;
    height: 100%;

    .van-icon__image {
      width: 100%;
      height: 100%;
    }
  }

  img {
    width: 100%;
    height: 100%;
    object-fit: contain;
    background: url('~@/assets/icon/noPicture.jpg');
    background-size: cover;
    background-position: center;
  }
}

@media screen and (max-width: 320px) {
  .cart-btn {
    width: 25%;
  }
}
</style>


<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="实名信息"
      left-text="" left-arrow @click-left="back"
    />
<!--    <div class="wrapper">-->

<!--      <div class="personal-features-container">-->
<!--        <van-cell-->
<!--          title="头像"-->
<!--          is-link-->
<!--          :to="{ name: 'personalEdit', params: {type : 'head', imgPath: memberProfile.head_icon}}"-->
<!--        >-->
<!--          <template #default v-if="memberProfile.head_icon === ''">-->
<!--            <span class="custom-title flexContainer"><img src="../assets/icon/icon_header.png" alt=""></span>-->
<!--          </template>-->
<!--          <template #default v-else-if="memberProfile.head_icon !== ''">-->
<!--            <span class="custom-title flexContainer"><img :src="getImg(memberProfile.head_icon)" alt=""></span>-->
<!--          </template>-->
<!--        </van-cell>-->
<!--        <van-cell-->
<!--          title="用户名"-->
<!--          is-link-->
<!--          :to="{ name: 'personalEdit', params: {type : 'name', name: memberProfile.username}}"-->
<!--        >-->
<!--          <template #default>-->
<!--            <span class="custom-title">{{ memberProfile.username }}</span>-->
<!--          </template>-->
<!--        </van-cell>-->
<!--        <van-cell-->
<!--          title="性别"-->
<!--          is-link-->
<!--          :to="{ name: 'personalEdit', params: {type : 'sex', sex: memberProfile.gender}}"-->
<!--        >-->
<!--          <template #default>-->
<!--            <span class="custom-title">{{ memberProfile.gender | sexStatus }}</span>-->
<!--          </template>-->
<!--        </van-cell>-->
<!--        <van-cell-->
<!--          title="生日"-->
<!--          is-link-->
<!--          :to="{ name: 'personalEdit', params: {type : 'birthday', date: memberProfile.birthday}}"-->
<!--        >-->
<!--          <template #default>-->
<!--            <span class="custom-title">{{ parseTime(memberProfile.birthday, '{y}-{m}-{d}') | formatDate }}</span>-->
<!--          </template>-->
<!--        </van-cell>-->
<!--      </div>-->
<!--    </div>-->

    <div class="personal-features-container">
      <template v-if="!isHasBank">
          <van-field
            label="姓名"
            v-model="memberProfile.real_name"
            placeholder="请输入您的姓名"
            input-align="right"
            :required=true
          >
          </van-field>
          <van-field
            label="证件类型"
            v-model="cardTypeName"
            placeholder="请选择您的证件类型"
            readonly
            @click="typeE5"
            input-align="right"
            :required=true
          >
          </van-field>
          <van-field
            :label="labelName"
            :placeholder="memberProfile.card_type == 3 || memberProfile.card_type == 12 ? '请输入8位数字':'请输入您的证件号码'"
            input-align="right"
            :required=true
          >
            <template slot="input">
              <template v-if="this.memberProfile.card_type == 3">H</template>
              <template v-else-if="this.memberProfile.card_type == 12">M</template>
              <input type="text" contenteditable="true" v-model="memberProfile.card_number" :placeholder="memberProfile.card_type == 3 || memberProfile.card_type == 12 ? '请输入8位数字':'请输入您的证件号码'" class="identificationNumber" :class="this.memberProfile.card_type == 3|| this.memberProfile.card_type == 12?'identificationNumberFixed':''" :maxlength="this.memberProfile.card_type == 3|| this.memberProfile.card_type == 12?8:20">
            </template>
          </van-field>
        <div v-if="memberProfile.card_type == 3 || memberProfile.card_type == 12" style="line-height:24px;color:#333;opacity: 0.5;">
          如您为港澳居民来往内地通行证，请您填写8位证件号，尾数两位换证次数无需填写。
        </div>
        <div class="verified-btn">
          <van-button
            type="danger"
            block
            style="margin-bottom: 10px"
            @click="onSubmit"
            :disabled="isHasBank"
          >保存</van-button>
        </div>
        <div class="features flexContainer flexBetween">
          <div style="line-height:24px;color:#333;opacity: 0.5;">
            <van-icon name="warning-o" size="18" color="red" style="vertical-align: -15%"/>
            如需修改实名信息，请先解绑所有银行卡。
          </div>
        </div>
      </template>

      <template v-else>
        <van-field
          label="姓名"
          v-model="memberProfile.real_name"
          placeholder="请输入您的姓名"
          input-align="right"
          :required=true
          readonly
        >
        </van-field>
        <van-field
          :label="labelName"
          :required=true
          v-model="cardTypeName"
          placeholder="请选择您的证件类型"
          input-align="right"
          readonly
        >
        </van-field>
<!--        <van-popup v-model="showPicker" round position="bottom">-->
<!--          <van-picker-->
<!--            title="区号"-->
<!--            show-toolbar-->
<!--            :columns="columns"-->
<!--            @cancel="showPicker = false"-->
<!--            @confirm="onConfirm"-->
<!--          />-->
<!--        </van-popup>-->
        <van-field
          :label=labelName
          :required=true
          v-model="memberProfile.card_number"
          placeholder="请输入您的证件号码"
          input-align="right"
          readonly
        >
          <template slot="input">
            <template v-if="this.memberProfile.card_type == 3">H</template>
            <template v-else-if="this.memberProfile.card_type == 12">M</template>
            <input type="text" contenteditable="true" v-model="memberProfile.card_number" placeholder="请输入您的证件号码" class="identificationNumber" :class="this.memberProfile.card_type == 3|| this.memberProfile.card_type == 12?'identificationNumberFixed':''" readonly>
          </template>
        </van-field>
        <div class="verified-btn">
          <van-button
            type="danger"
            block
            style="margin-bottom: 10px"
            @click="onSubmit"
            :disabled="isHasBank"
          >保存</van-button>
        </div>
        <div class="features flexContainer flexBetween">
          <div style="line-height:24px;color:#333;opacity: 0.5;">
            <van-icon name="warning-o" size="18" color="red" style="vertical-align: -15%"/>
            如需修改实名信息，请先解绑所有银行卡。
          </div>
        </div>
      </template>
    </div>

    <van-popup
      v-model="show5"
      round
      position="bottom"
    >
      <van-picker
        ref="picker5"
        show-toolbar
        :columns="columns5"
        value-key="name"
        @cancel="show5 = false"
        @confirm="onConfirm5"
      />
    </van-popup>
  </div>
</template>

<script>
  import {getCurrency} from "@/api/api";
  import { getMemberProfile } from "@/api/shop/personal"
  import {addKYCInfo, getKYCInfo, modifyKYCInfo,getBankInfo,getBankCardBin,getKYCInfoList,verificationBankCard} from "@/api/shop/verified";
  import { Notify } from "vant";
  import {getImgUrl} from "@/api/api"
  import {modifyVerified, modifyIcon} from "@/api/shop/personal"

  export default {

    name: 'verifiedPartEdit',


    mixins: [],

    components: {
    },

    props: {},

    data() {
      return {
        labelName: '证件号码',
        memberProfile : {
          memberId : null,
          username : null,
          phone : null,
          gender : null,
          birthday : "未设置",
          head_icon : null,
        },
        isHasBank: false,
        cardTypeName: '',
        columns5: [{name: '身份证',code: 0},{name: '护照',code:1},{name: '港澳台居民身份证',code:2},{name:'港澳居民往来大陆通行证（香港）',code:3},{name: '港澳居民来往大陆通行证（澳门）',code: 12},{name:'台湾居民往来大陆通行证',code: 4},{name:'外国人永久居留身份证',code:5},{name:'港澳居民居住证',code:6},{name:'台湾居民居住证',code: 7},{name: '内地居民港澳通行证',code: 8},{name: '军官证',code: 9},{name: '警官证',code: 10},{name: '士兵证',code: 11}],
        show5: false,
        urlType:null,
        type: null,
        returnType:null
      }
    },

    computed: {},

    watch: {},

    created() {
      this.urlType = this.$route.params.type;
      this.type = this.$route.query.type;
      this.returnType = this.$route.query.returnType;
      console.log("returnType:" + this.returnType)
      this.initMemberProfile();
      this.initVerified();
    },

    beforeRouteLeave(to, from, next) {
      if (to.name === 'verifiedEdit') {
        to.meta.isUseCache = true;
      }
      next();
    },

    mounted() {
    },

    destroyed() {
    },
    filters: {
      sexStatus(value) {
        if (value == 0 || value == null){
          return '未设置';
        }else if (value == 1){
          return '男';
        }else if (value == 2){
          return '女';
        }
      },
      formatDate(value) {
        if (value == null) {
          return '未设置'
        }else {
          return value;
        }
      },
    },
    methods: {
     getCurrencyType(){
        return getCurrency();
      },
      typeE5() {
        this.show5 = true
      },
      onSubmit() {
        const that = this;
        if (!that.memberProfile.real_name){
          Notify({type: "warning", message: "姓名不能为空"});
          return false;
        }
        if (!that.cardTypeName){
          Notify({type: "warning", message: "证件类型不能为空"});
          return false;
        }
        if (!that.memberProfile.card_number){
          Notify({type: "warning", message: "证件号码不能为空"});
          return false;
        }
        if (that.memberProfile.card_type == 3 || that.memberProfile.card_type == 12){
          const reg = /^\d{8}$/;
          if (!reg.test(that.memberProfile.card_number)){
            Notify({type: "warning", message: "证件类型为港澳居民来往大陆通行证的证件号码必须8位数"});
            return false;
          }
          // if (that.memberProfile.card_type == 3){
          //   that.memberProfile.card_number = 'H' + that.memberProfile.card_number;
          // }
          // if (that.memberProfile.card_type == 12){
          //   that.memberProfile.card_number = 'M' + that.memberProfile.card_number;
          // }
        }
        const params = {
          "real_name": that.memberProfile.real_name,
          "card_type": that.memberProfile.card_type,
          "card_number": that.memberProfile.card_number
        };
        modifyVerified(params).then(response => {
          const code = response.data.head.code;
          if (code === '00') {
            Notify({type: 'success', message: '修改成功'});
            if(this.urlType === 1){
              this.$router.push({name:'placeOrder'})
            }else if(this.urlType === 2){
              this.$router.push({name:"verifiedEdit",params:{type:3,orderId:this.$route.params.orderId,warehouseType:this.$route.params.warehouseType}})
            }else if(this.urlType === 3){
              this.$router.push({name:"verifiedEdit",params:{type:4,orderId:this.$route.params.orderId,warehouseType:this.$route.params.warehouseType}})
            }else if(this.urlType === 4){
              this.$router.push({name:'verifiedUmf',params:{payType:this.$route.params.payType}})
            }else if(this.urlType === 5){
              this.$router.push({name:'pay',params:{type:1,warehouseType:this.$route.params.warehouseType,orderId:this.$route.params.orderId}})
            }else{
              this.$router.back();
            }
          }else {
            Notify({type: 'warning', message: response.data.head.message})
          }
        })
      },
      onConfirm5(value, index) {
        this.cardTypeName = value.name;
        if(this.memberProfile.card_type != value.code){
          this.memberProfile.card_number = null;
        }
        this.memberProfile.card_type = value.code;
        // if (this.memberProfile.card_type == 3){
        //   this.labelName = '证件号码(H)';
        // }else if (this.memberProfile.card_type == 12){
        //   this.labelName = '证件号码(M)';
        // }else {
        //   this.labelName = '证件号码';
        // }
        this.show5 = false
      },
      cardTypeFormat(value){
        if (value == 0){
          return '身份证';
        }else if (value == 1){
          return '护照';
        }else if (value == 2){
          return '港澳台居民身份证';
        }else if (value == 3){
          return '港澳居民往来大陆通行证（香港）';
        }else if (value == 4){
          return '台湾居民往来大陆通行证';
        }else if(value == 5){
          return '外国人永久居留身份证';
        }else if (value == 6){
          return '港澳居民居住证';
        }else if (value == 7){
          return '台湾居民居住证';
        }else if (value == 8){
          return '内地居民港澳通行证';
        }else if (value == 9){
          return '军官证';
        }else if (value == 10){
          return '警官证';
        }else if (value == 11){
          return '士兵证';
        }else if (value == 12){
          return '港澳居民往来大陆通行证（澳门）';
        } else {
          return '';
        }
      },
      initVerified(){
        getKYCInfoList().then(response => {
          const banks = response.body.get_kycinfo_list;
          if (banks && banks.length > 0){
            for (let i = 0; i < banks.length; i++) {
              const bankType = banks[i].bank_type;
              if (bankType == 0){
                this.isHasBank = true;
                break;
              }
            }
          }
        });


      },
      initMemberProfile() {
        const that = this;
        getMemberProfile().then(response => {
          that.memberProfile = response.data.body;
          that.memberProfile.head_icon = response.data.body.head_icon;
          this.cardTypeName = this.cardTypeFormat(that.memberProfile.card_type);
          if (this.memberProfile.card_type == 3){
            // this.labelName = '证件号码(H)';
            this.memberProfile.card_number = this.memberProfile.card_number.toString().replace(/H/,'');
          }else if (this.memberProfile.card_type == 12){
            // this.labelName = '证件号码(M)';
            this.memberProfile.card_number = this.memberProfile.card_number.toString().replace(/M/,'');
          }else {
            this.labelName = '证件号码';
          }
          console.log(that.memberProfile.head_icon)
        });
      },
      back() {
        if(this.urlType === 1){
          this.$router.push({name:'placeOrder'})
        }else if (this.type != null && this.type == 'addBankCard'){
          const id = this.$route.query.id;
          this.$router.push({name: 'verifiedEdit',query:{id: id,returnType:this.returnType}});
        }else if(this.urlType === 2){
          this.$router.go(-2);
        }else if(this.urlType === 3){
          this.$router.go(-2);
        }else if(this.urlType === 4){
          this.$router.push({name:'verifiedEdit',params:{id:this.$route.query.id,type:2,payType:this.$route.params.payType},query:{id:this.$route.query.id}})
        }else if(this.urlType === 5){
          this.$router.push({name:'pay',params:{type:1,warehouseType:this.$route.params.warehouseType,orderId:this.$route.params.orderId}})
        }else{
          this.$router.push({name: 'accountsAndSecurity'});
        }
      },
      go(index) {
        this.$router.push(index)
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

      getImg(imgPath) {
        return imgPath?getImgUrl() + imgPath:null;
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

  .bg-extend {
    background: @primary-color;
    width: 100%;
    height: 100px;
    border-bottom-right-radius: 20px;
    border-bottom-left-radius: 20px;
  }

  .personal-card {
    margin: -65px 15px 15px;
    background: #fff;
    border-radius: 10px;
    padding: 0 0 15px;

    .personal-list {
      align-items: center;
      margin-bottom: 15px;
      padding: 15px 15px 0;
    }

    .personal-head img {
      width: 50px;
      height: 50px;
      border-radius: 50%;
      margin-right: 10px;
    }

    .personal-name {
      font-size: 16px;
      font-weight: 700;
      color: #333;
    }

    .personal-number {
      color: #999999;
    }

    .personal-head-right img {
      width: 10px;
    }

    .personal-features {
      padding: 0 15px;

      & > div {
        width: 20%;
        margin: 0 5%;
        text-align: center;
        color: #333;
        line-height: 22px;
        cursor: pointer;

        .features-value {
          font-size: 18px;
          font-weight: 400;
        }
      }
    }
  }

  .order-container {
    margin: 0 15px 15px;
    border-radius: 10px;
    background: #fff;

    .order-head {
      border-bottom: 1px solid @divider-color;
      line-height: 40px;
      padding: 0 15px;

      .order-head-title {
        color: #333;
      }

      .order-head-more {
        color: #999999;
      }
    }

    .order-features {
      padding: 0 25px;

      .order-features-list {
        padding: 25px 0 15px;
        text-align: center;

        .order-features-icon {
          position: relative;

          & img {
            width: 30px;
            margin-bottom: 5px;
          }

          & span {
            position: absolute;
            top: -10px;
            right: -5px;
            display: inline-block;
            border-radius: 50%;
            line-height: 18px;
            color: #fff;
            background: #e62129;
            min-width: 18px;
            font-size: 12px;
            text-align: center;
          }
        }
      }
    }
  }

  .personal-features-container {
    margin: 15px 0 15px;
    background: #fff;

    .personal-features-list {
      border-bottom: 1px solid @divider-color;
      padding: 10px 15px;
      line-height: 25px;
      align-items: center;
      color: #333;
    }
  }

  .features-right img {
    width: 10px;
    display: flex;
    align-items: center;
  }
  .setting-btn {
    padding: 15px;
  }
  .custom-title{
    color: #333;
    height: 24px;
    align-items: center;
    justify-content: flex-end;
    img{
      width: 24px;
      height: 24px;
      overflow: hidden;
      border-radius: 50%;
    }
  }
  .verified-btn {
    padding: 32px 0px;
    margin-top: 5px;
    /deep/ .van-button {
      background: @red-color4;
      color: #fff;
    }
  }
  .identificationNumber{
    text-align:right;
    border:0px;
    color:#323233;
    position: relative;
    // width: 140px;
    // opacity: 0;
  }
  .identificationNumber::-webkit-input-placeholder{
    color: #bbb;
  }
  .identificationNumberFixed{
    width: 95px;
  }

</style>


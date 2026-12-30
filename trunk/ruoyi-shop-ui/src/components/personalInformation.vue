<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="个人信息"
      left-text="" left-arrow @click-left="back"
    />
    <div class="wrapper">

      <div class="personal-features-container">
        <van-cell
          title="头像"
          is-link
          :to="{ name: 'personalEdit', params: {type : 'head', imgPath: memberProfile.head_icon}}"
        >
          <template #default v-if="memberProfile.head_icon === ''">
            <span class="custom-title flexContainer"><img src="../assets/icon/icon_header.png" alt=""></span>
          </template>
          <template #default v-else-if="memberProfile.head_icon !== ''">
            <span class="custom-title flexContainer"><img :src="getImg(memberProfile.head_icon)" alt=""></span>
          </template>
        </van-cell>
        <van-cell
          title="用户名"
          is-link
          :to="{ name: 'personalEdit', params: {type : 'name', name: memberProfile.username}}"
          class="user"
        >
          <template #default>
            <span class="custom-title">{{ memberProfile.username }}</span>
          </template>
        </van-cell>
        <van-cell
          title="性别"
          is-link
          :to="{ name: 'personalEdit', params: {type : 'sex', sex: memberProfile.gender}}"
        >
          <template #default>
            <span class="custom-title">{{ memberProfile.gender | sexStatus }}</span>
          </template>
        </van-cell>
        <van-cell
          title="生日"
          is-link
          :to="{ name: 'personalEdit', params: {type : 'birthday', date: memberProfile.birthday}}"
        >
          <template #default>
            <span class="custom-title">{{ parseTime(memberProfile.birthday, '{y}-{m}-{d}') | formatDate }}</span>
          </template>
        </van-cell>
      </div>
    </div>

<!--    <div class="personal-features-container">-->
<!--      <van-cell-->
<!--        title="姓名"-->
<!--        is-link-->
<!--        :to="{ name: 'personalEdit', params: {type : 'realName', realName: memberProfile.real_name}}"-->
<!--      >-->
<!--        <template #default>-->
<!--          <span class="custom-title">{{ memberProfile.real_name }}</span>-->
<!--        </template>-->
<!--      </van-cell>-->
<!--      <van-cell-->
<!--        title="证件类型"-->
<!--        is-link-->
<!--        :to="{ name: 'personalEdit', params: {type : 'cardType', cardType: memberProfile.card_type}}"-->
<!--      >-->
<!--        <template #default>-->
<!--          <span class="custom-title">{{ cardTypeFormat(memberProfile.card_type) }}</span>-->
<!--        </template>-->
<!--      </van-cell>-->
<!--      <van-cell-->
<!--        title="证件号码"-->
<!--        is-link-->
<!--        :to="{ name: 'personalEdit', params: {type : 'cardNumber', cardNumber: memberProfile.card_number}}"-->
<!--      >-->
<!--        <template #default>-->
<!--          <span class="custom-title">{{ memberProfile.card_number }}</span>-->
<!--        </template>-->
<!--      </van-cell>-->
<!--    </div>-->
  </div>
</template>

<script>
import {getCurrency} from "@/api/api";
import { getMemberProfile } from "@/api/shop/personal"
import { Notify } from "vant";
import {getImgUrl} from "@/api/api"

export default {

  name: 'personalInformation',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      memberProfile : {
        memberId : null,
        username : null,
        phone : null,
        gender : null,
        birthday : "未设置",
        head_icon : null,
      },
    }
  },

  computed: {},

  watch: {},

  created() {
    this.initMemberProfile();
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
    initMemberProfile() {
      const that = this;
      getMemberProfile().then(response => {
        that.memberProfile = response.data.body;
        that.memberProfile.head_icon = response.data.body.head_icon
        console.log(that.memberProfile.head_icon)
      });
    },
    back() {
      this.$router.push("personal")
      // this.$router.back();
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
  .user{
    /deep/ .van-cell__title{
      flex: none;
      margin-right: 10px;
    }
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
</style>


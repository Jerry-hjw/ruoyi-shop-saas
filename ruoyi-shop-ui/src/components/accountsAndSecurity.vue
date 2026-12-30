<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="设置"
      left-text="" left-arrow @click-left="back"
    />
    <div class="wrapper">

      <div class="personal-features-container">
        <van-cell title="银行卡管理" is-link to="verified" />
        <van-cell title="实名认证" is-link to="verifiedPartEdit" />
      </div>

<!--      <div class="personal-features-container">-->
<!--        <van-cell title="用户协议" is-link :to="{ name: 'protocol', params: {contentType : 'usage.rules.content'}}" />-->
<!--        <van-cell title="隐私政策" is-link :to="{ name: 'protocol', params: {contentType : 'privacy.policy.content'}}" />-->
<!--      </div>-->

<!--      <div class="personal-features-container">-->
<!--        <van-cell title="修改密码" is-link to="changePassword"/>-->
<!--      </div>-->
<!--      <div class="setting-btn">-->
<!--        <van-button-->
<!--          type="danger"-->
<!--          block-->
<!--          @click="logout"-->
<!--        >退出当前账户</van-button>-->
<!--      </div>-->

    </div>
  </div>
</template>

<script>
import { getMemberProfile } from "@/api/shop/personal"
import { logout } from "@/api/shop/login"
import { Notify } from "vant";
import {getCurrency} from "@/api/api"

export default {

  name: 'personal',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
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

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    initMemberProfile() {
      const that = this;
      getMemberProfile().then(response => {
        that.memberProfile = response.data.body;
      });
    },
    back() {
      this.$router.push("personal")
    },
    go(index) {
      this.$router.push(index)
    },
    logout(){
      logout().then(response => {
        this.$router.push("login")
      });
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
</style>


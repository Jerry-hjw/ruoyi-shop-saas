<template>
  <van-tabbar
    class="tabbar"
    v-model="active"
    @change="onChange"
  >
    <van-tabbar-item>
      <span>首页</span>
      <template #icon="props">
        <!-- <img :class="{'tab_logo': props.active}" :src="props.active ? icon.home.active : icon.home.inactive" /> -->
        <img :src="props.active ? icon.home.active : icon.home.inactive"/>
      </template>
    </van-tabbar-item>
    <van-tabbar-item>
      <span>分类</span>
      <template #icon="props">
        <img :src="props.active ? icon.brand.active : icon.brand.inactive"/>
      </template>
    </van-tabbar-item>
    <van-tabbar-item>
      <span>资讯</span>
      <template #icon="props">
        <img :src="props.active ? icon.message.active : icon.message.inactive"/>
      </template>
    </van-tabbar-item>
    <van-tabbar-item>
      <span>购物车</span>
      <template #icon="props">
        <img :src="props.active ? icon.cart.active : icon.cart.inactive"/>
      </template>
    </van-tabbar-item>
    <van-tabbar-item>
      <span>我的</span>
      <template #icon="props">
        <img :src="props.active ? icon.personal.active : icon.personal.inactive"/>
      </template>
    </van-tabbar-item>
  </van-tabbar>
</template>

<script>
  import {getCurrency} from "@/api/api"
export default {
  name: '',

  mixins: [],

  components: {},

  props: {},

  data() {
    return {
      active: 0,
      icon: {
        home: {
          inactive: require('../assets/icon/menu/icon_home.png'),
          active: require('../assets/icon/menu/icon_home_on.png'),
        },
        brand: {
          inactive: require('../assets/icon/menu/icon_menu.png'),
          active: require('../assets/icon/menu/icon_menu_on.png'),
        },
        message: {
          inactive: require('../assets/icon/menu/icon_message.png'),
          active: require('../assets/icon/menu/icon_message_on.png'),
        },
        cart: {
          inactive: require('../assets/icon/menu/icon_cart.png'),
          active: require('../assets/icon/menu/icon_cart_on.png'),
        },
        personal: {
          inactive: require('../assets/icon/menu/icon_personal.png'),
          active: require('../assets/icon/menu/icon_personal_on.png'),
        }
      },
      htmlContent: '',
      reportUrl: '',
      reportType: ''
    }
  },

  computed: {},

  watch: {},

  activated() {

  },

  created() {
    var url = this.$route.path;
    if (url.indexOf("classification") != -1) {
      this.active = 1
    } else if (url.indexOf("information") != -1) {
      this.active = 2
    } else if (url.indexOf("cart") != -1) {
      this.active = 3
    } else if (url.indexOf("personal") != -1 || url.indexOf("commission") != -1) {
      this.active = 4
    } else {
      this.active = 0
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
    onChange(index) {
      if (index == 0) {
        this.$router.push({name: 'index', params: {reportUrl: '/', reportType: 1}})
      } else if (index == 1) {
        this.$router.push({name: 'classification', params: {reportUrl: '/classification', reportType: 1}})
      } else if (index == 2) {
        this.$router.push({name: 'information', params: {reportUrl: '/information', reportType: 1}})
      } else if (index == 3) {
        this.$router.push({name: 'cart', params: {reportUrl: '/cart', reportType: 1}})
      } else if (index == 4) {
        this.$router.push({name: 'personal', params: {reportUrl: '/personal', reportType: 1}})
      }

    }
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");

/deep/ .van-tabbar-item {
  text-align: center;

  span {
    margin-top: 10px;
  }
}

/deep/ .van-tabbar-item__icon .tab_logo {
  height: 30px;
}

.tabbar {
  border-radius: 15px 15px 0 0 !important;
  overflow: hidden;
  margin-left: -1px;

  /deep/ .van-tabbar-item__icon {
    margin-bottom: 6px;
  }
}

</style>

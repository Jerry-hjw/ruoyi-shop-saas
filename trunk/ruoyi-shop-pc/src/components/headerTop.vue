<template>
  <div class="header-div">
    <div class="header-top">
      <div class="header-top-main flexContainer flexBetween">
        <div>
          <template v-if="memberInfo.id">{{memberInfo.username}}</template>
          <template v-else>亲</template>
          ，欢迎来到酒微仓！
          <template v-if="!memberInfo.username">
          <!-- <template > -->
            <span class="span1" @click="go('/login')">登录</span> 或 <span class="span1" @click="go('/register')">免费注册</span>
          </template>
        </div>
        <div class="flexContainer header-top-right" >
          <div @click="go('/index')">首页</div>
          <template v-if="memberInfo.id">
            <div @click="go('/user/order')">我的订单</div>
            <div @click="go('/cart')">购物车</div>
            <div @click="go('/user/collection')">收藏夹</div>
            <el-popconfirm
              title="确定要退出吗?"
              @confirm="logout"
            >
              <div class="logout" slot="reference" >退出</div>
            </el-popconfirm>
          </template>
          <div @click="go('/shoppingProcess?contentType=contact.us.content')">帮助中心</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import {getMemberInfo} from "@/api/shop/personal"
import { logout } from "@/api/shop/login"
import {setCurrentUrl, getBase ,removeToken,getToken} from '@/utils/auth'
import { mapState, mapActions, store } from "vuex";
export default {
  name: 'headerTop',
  props: [],
  components: {
  },
  computed: {
  },
  data() {
    return {
      memberInfo:{}
    }
  },
  watch: {
    $route(to,from) {
      if(from.name =='Login' || to.name =='Login' || from.name =='Register'){
        this.init()
      }
    }
  },
  async mounted() {
    await this.init()
  },
  methods: {
    ...mapActions([
      "loadingOpen",
      "loadingStop",
      "loadingHide",
    ]),
    go(page) {
      this.$router.push(page);
    },
    async init(){

      if(getToken()){
        await this.getMemberInfo()
      }else{
        this.memberInfo = {}
      }
    },
    async getMemberInfo(){
      const params = {
      };
      this.loadingOpen();
      var response = await getMemberInfo(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.memberInfo = response.body;
      }else{
        this.memberInfo = {}
      }
    },
    async logout(){
      const params = {
      };
      this.loadingOpen();
      var response = await logout(params)
      this.loadingStop();
      if (response.head.code == '00') {
        removeToken()
        this.go('/login')
      }
    },
  },

}
</script>

<style lang="scss" scoped>
.header-div{
  height: 30px;
}
.header-top {

  height: 30px;
  line-height: 30px;
  background: #000;
  color: #fff;
  font-size: 12px;
  position: fixed;
  width: 100%;
  z-index: 100;
}
.header-top-main::v-deep {
  max-width: 1200px;
  width: 100%;
  padding: 0 10px;
  box-sizing: border-box;
  margin: 0 auto;
  .span1 {
    cursor: pointer;
    text-decoration:underline
  }
  .logout{
    margin-left: 20px;
    cursor: pointer;
  }
}
.header-top-right > div {
  margin-left: 20px;
  cursor: pointer;
}
</style>

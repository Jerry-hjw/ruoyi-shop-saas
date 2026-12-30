<template>
  <div class="copyright">
    <ul>
      <li @click="go('/index')">首页</li>
      <li @click="go('/shoppingProcess?contentType='+ 'contact.us.content')">关于我们</li>
      <li @click="go('/shoppingProcess?contentType='+ 'privacy.policy.content')">服务协议及隐私政策</li>
      <li @click="go('/shoppingProcess?contentType='+ 'usage.rules.content')">会员章程协议</li>
      <li @click="go('/shoppingProcess?contentType='+ 'disclaimer')">免责声明</li>
    </ul>
    <p class="p" v-if="getShopType() =='CN'">
      ©2023 酒微仓版权所有    ICP证<a href="https://beian.miit.gov.cn/#/Integrated/index" target="_blank">粤ICP备2021074839号-1</a>
    </p>
  </div>
</template>

<script>
import {getShopType} from '@/api/api'
export default {
  name: 'copyright',
  props: [],
  components: {
  },
  computed: {
  },
  data() {
    return {
    }
  },
  async mounted() {
  },
  methods: {
    go(page) {
      this.$router.push(page);
    },
    getShopType(){
      return getShopType()
    }
  },

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.copyright{
  padding: 25px 0;
  text-align: center;
  border-top: 1px solid #ddd;
  ul{
    margin-bottom: 10px;
    li{
      display: inline-block;
      font-size: 14px;
      color:#333;
      margin: 0 10px;
      cursor: pointer;
    }
    li:hover{
      color: $redColor;
    }
  }
  .p{
    font-size: 14px;
    color:#000;
    a{
      color: #333;
      text-decoration: underline ;
      margin-left: 5px;
    }
  }
}
</style>

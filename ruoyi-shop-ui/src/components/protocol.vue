<template>
  <div class="">
    <van-nav-bar
      :title= "title | setTitle"
      left-text="" left-arrow @click-left="back"
    />
    <div>
      <p v-html="content" class="w-e-text hideOverflow" style="padding:10px;background: #fff;"></p>
    </div>
  </div>
</template>

<script>
  import {getCurrency} from "@/api/api";
  import {} from "@/api/api.js"
  import {getInfo} from "@/api/shop/login"
  export default {
    name: 'protocol',
    mixins: [],
    props: {},
    data() {
      return {
        title: null,
        content: null,
      }
    },
    computed: {},

    watch: {},

    // 详情页面的beforeRouteLeave钩子函数
    beforeRouteLeave (to, from, next) {
      if (to.name === 'distributor') {
        to.meta.isUseCache = true;
      }
      next();
    },

    created() {
      getInfo({content_type: this.$route.query.contentType}).then(response => {
        this.title = response.body.title;
        this.content = response.body.content;
      })
    },
    destroyed() {
    },
    filters: {
      setTitle(value) {
        switch (value) {
          case "distributor.rules.content" :
            return "分销商条款";
          case "usage.rules.content" :
            return "用户协议";
          case "privacy.policy.content" :
            return "隐私政策";
            case "contact.us.content" :
              return "关于酒微仓"
        }
      },
      formatDate(value) {
        if (value == null) {
          return '未设置'
        }
      },
    },
    methods: {
     getCurrencyType(){
        return getCurrency();
      },
      back() {
        this.$router.back()
      },
      go(page) {
        this.$router.push(page);
      },

    },
  };
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
  @import url("~@/mytheme");
  .information_content{
    height: calc(100vh - 150px);
    overflow: auto;
    
  }

  /deep/ .van-tabs__wrap{
    margin-bottom: 10px;
    .van-tabs__nav{
      background: initial;
    }
    .van-tab--active{
      color: @red-color;
      font-size: 16px;
      font-weight: bold;
    }
    .van-tabs__line{
      border-radius: 10px;
      height: 5px;
      color: @red-color;
      background-color: @red-color;
      width: 25px;
    }
  }



</style>


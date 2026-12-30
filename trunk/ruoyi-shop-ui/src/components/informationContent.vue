<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      :title="title"
      left-arrow
      @click-left="back"
    />
    <div class="wrapper">
      <iframe
        v-if="type === 0"
        :src="content"/>
      <p
        v-else
        v-html="content"
        class="ql-editor"/>
    </div>
    <Tabbar/>
  </div>
</template>

<script>
  import {getCurrency} from "@/api/api";
  import {getArticleContent} from "@/api/shop/information"
  import tabbar from "@/layouts/tabbar"
  import 'quill/dist/quill.core.css'
  import 'quill/dist/quill.snow.css'
  import 'quill/dist/quill.bubble.css'

  export default {

    name: 'InformationContent',

    mixins: [],

    components: {
      Tabbar: tabbar
    },

    props: {
    },

    data() {
      return {
        type: null,
        title: null,
        content: null
      }
    },

    computed: {},

    watch: {},

    beforeRouteLeave (to, from, next) {
      if (to.name === 'information') {
        to.meta.isUseCache = true;
      }
      next();
    },

    created() {
      this.getArticleContent();
    },

    mounted() {
    },

    destroyed() {
    },

    methods: {
     getCurrencyType(){
        return getCurrency();
      },
      getArticleContent() {
        const params = {
          'article_id': Number(this.$route.params.id),
        };
        getArticleContent(params).then(response => {
          this.type = response.data.body.type;
          this.title = response.data.body.title;
          this.content = response.data.body.content;
          console.log(response);
        });
      },
      back() {
        this.$router.back()
      },
    },
  };
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
  @import url("~@/mytheme");

  .allContainer{
    height: 100vh;
    display: flex;
    .wrapper {
      width: 100%;
      flex: 1;
      /deep/ iframe{
        width: 100%;
        height: 100%;
        border: 0px;
      }
      .ql-editor{
        /deep/ img{
        width: 100%;
      }
      }

    }
  }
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
    height: 100px;
    border-bottom-right-radius: 20px;
    border-bottom-left-radius: 20px;
    padding: 0 15px;
  }

  .cart-number {
    line-height: 20px;
    text-align: right;
    color: #fff;
  }

  .cart-body {
    margin: 10px 0 0;
    height: calc(100vh - 192px);
    overflow: auto;
  }

  .cart-list {
    background: #fff;
    border-radius: 10px;
    padding: 15px 10px 10px;
    margin-bottom: 15px;

    .cart-list-right {
      align-items: flex-start;
    }

    .cart-img {
      width: 80px;
      height: 80px;
      border-radius: 10px;
      overflow: hidden;
      margin-right: 10px;

      img {
        width: 100%;
        height: 100%;
        object-fit: contain;
      }
    }

    .cart-checkbox {
      margin-right: 5px;
    }

    .cart-main {
      .cart-title {
        color: #333;
        font-size: 14px;
        line-height: 20px;
        // height: 40px;
        max-height: 40px;
        display: -webkit-box;
        -webkit-box-orient: vertical;
        -webkit-line-clamp: 2;
        overflow: hidden;
        margin-bottom: 10px;
      }

      .cart-amount {
        color: #e62129;
        font-size: 16px;
        line-height: 28px;
        font-weight: 600;
      }
    }

    .del-right {
      display: flex;
      justify-content: flex-end;
    }

    .cart-del {
      margin-top: 10px;
      margin-right: 10px;
      line-height: 25px;
      color: #999;

      img {
        width: 15px;
        margin-right: 5px;
      }
    }
  }

  .cart-disabled {
    background: #e6e6e6;

    .cart-amount-disabled {
      color: #333;
      padding: 0px 8px;
      border-radius: 20px;
      line-height: 24px;
      height: 24px;
      background: #c6c6c6;
    }
  }

  .cart-footer {
  max-width: 750px;
    position: fixed;
    bottom: 30px;
    padding: 15px 15px 30px;
    background: #fff;
    width: 100%;
    border-top-left-radius: 10px;
    border-top-right-radius: 10px;
    box-shadow: 0 0 5px #ccc;
  }

  .cart-btn {
    width: 33%;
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

  @media screen and (max-width: 320px) {
    .cart-btn {
      width: 25%;
    }
  }
</style>


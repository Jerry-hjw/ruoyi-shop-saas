<template>
  <div>
    <van-nav-bar title="热销排行榜" left-text="" left-arrow @click-left="back"/>
    <div class="ranking_main">
      <div class="ranking_main_bg"></div>
      <van-pull-refresh @refresh="onRefresh" v-model="hotSaleProductPullRefresh.loading">
        <van-list
          v-model="hotSaleProductPullRefresh.loading"
          :finished="hotSaleProductPullRefresh.finished"
          finished-text="没有更多了"
          @load="onLoadHotSaleProductList"
        >
          <ShopListTypeRanking :shop-list="hotSaleProductPullRefresh.totalList"/>
        </van-list>
      </van-pull-refresh>
    </div>
  </div>
</template>

<script>
import {getCurrency} from "@/api/api";
import {} from "@/api/api.js"
import ShopListTypeRanking from "@/layouts/shopListTypeRanking"
import {getNewProductList} from "@/api/shop";

export default {
  name: 'ranking',
  mixins: [],
  components: {
    ShopListTypeRanking
  },
  props: {},
  data() {
    return {
      hotSaleProductPullRefresh: {
        list: [],
        totalList: [],
        loading: false,
        finished: false,
        refreshing: false,
        currentPage: 1,
        pageSize: 10,
        total: null,
      },
    }
  },
  computed: {},

  watch: {},

  beforeRouteLeave (to, from, next) {
    if (to.name === 'index') {
      to.meta.isUseCache = true;
    }
    next();
  },

  created() {
  },

  mounted() {

  },

  destroyed() {
  },

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    onRefresh() {
      // 清空列表数据
      this.hotSaleProductPullRefresh.finished = false;
      // 重新加载数据
      // 将 loading 设置为 true，表示处于加载状态
      this.hotSaleProductPullRefresh.loading = true;
      this.hotSaleProductPullRefresh.totalList = [];
      this.hotSaleProductPullRefresh.currentPage = 1;
      this.onLoadHotSaleProductList();
    },
    // 初始化 为您推荐（人气推荐）
    onLoadHotSaleProductList() {
      setTimeout(() => {
        const paramsData = {
          "current_page": this.hotSaleProductPullRefresh.currentPage,
          "page_size": this.hotSaleProductPullRefresh.pageSize
        };
        getNewProductList(paramsData).then(response => {
          const list = response.data.body.get_new_product_list;
          this.hotSaleProductPullRefresh.total = response.data.body.total;
          for (let i = 0; i < list.length; i++) {
            this.hotSaleProductPullRefresh.totalList.push(list[i]);
          }

          // 加载状态结束
          this.hotSaleProductPullRefresh.loading = false;

          // 数据全部加载完成
          if (this.hotSaleProductPullRefresh.total === this.hotSaleProductPullRefresh.totalList.length) {
            this.hotSaleProductPullRefresh.finished = true;
          } else {
            this.hotSaleProductPullRefresh.currentPage += 1;
          }

        });
      }, 1000);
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

.ranking_main {

  padding: 15px 15px 0;
  height: 200vh;
  position: relative;

  .ranking_main_bg {
    position: absolute;
    z-index: -1;
    left: 0;
    top: 0;
    height: 100px;
    width: 100%;
    background: linear-gradient(@red-color, #f3f3f6);
  }
}

</style>


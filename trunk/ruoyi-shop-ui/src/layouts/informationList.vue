<template>
  <div>
    <van-pull-refresh @refresh="onRefresh" v-model="articlePullRefresh.loading">
      <van-list
          v-model="articlePullRefresh.loading"
          :finished="articlePullRefresh.finished"
          finished-text="没有更多了"
          @load="onLoadArticleList"
      >
        <ul class="information_ul">
          <li
              v-for="item in articlePullRefresh.totalList"
              @click="go(item)"
              :key="item.article_id"
          >
            <div class="text">
              <!-- <p class="p1">{{ item.create_time }}</p> -->
              <h1 class="h1">{{ item.title }}</h1>
              <p class="p2">{{ item.content }}</p>
            </div>
            <div class="img">
              <van-image
                  :src="getImgUrl(item.picture)"
                  :error-icon="defaultIcon"
                  fit="cover"
              />
            </div>
          </li>
        </ul>
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script>
  import {getCurrency} from "@/api/api"
import {getArticleList} from "@/api/shop/information";
import {getImgUrl} from "@/api/api";
import defaultIcon from "@/assets/icon/noPicture.jpg";

export default {
  name: 'InformationList',
  props: {
    categoryId: Number
  },
  mixins: [],
  components: {},
  data() {
    return {
      defaultIcon: defaultIcon,

      loading: false,
      finished: false,
      refreshing: false,
      list: [],

      articlePullRefresh: {
        total: null,
        list: [],
        totalList: [],
        loading: false,
        finished: false,
        refreshing: false,
      },

      params: {
        type: this.type,
        currentPage: 1,
        pageSize: 10,
      }
    }
  },
  computed: {},

  watch: {},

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
      this.articlePullRefresh.finished = false;
      // 重新加载数据
      // 将 loading 设置为 true，表示处于加载状态
      this.articlePullRefresh.loading = true;
      this.articlePullRefresh.totalList = [];
      this.articlePullRefresh.currentPage = 1;
      this.onLoadArticleList();
    },
    onLoadArticleList() {
      setTimeout(() => {
        // alert('当前页：' + this.params.currentPage);
        const params = {
          'article_category_id': this.categoryId,
          'current_page': this.params.currentPage,
          'page_size': this.params.pageSize,
        };
        console.log('onLoadArticleList params', params);
        getArticleList(params).then(response => {
          const list = response.data.body.article_model_list;
          const total = response.data.body.total;

          console.log('getArticleList list', list);

          console.log(response);
          for (let i = 0; i < list.length; i++) {
            this.articlePullRefresh.totalList.push(list[i]);
          }

          // 加载状态结束
          this.articlePullRefresh.loading = false;

          // 数据全部加载完成
          if (total === this.articlePullRefresh.totalList.length) {
            this.articlePullRefresh.finished = true;
          } else {
            this.params.currentPage += 1;
          }
        });
      }, 500);
    },
    go(obj) {
      this.$router.push({path: '/informationContent/' + obj.article_id});
    },
    getImgUrl(name) {
      return getImgUrl() + name;
    },
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");

.information_ul {
  padding: 5px 15px;

  li {
    background: #fff;
    padding: 10px;
    border-radius: 10px;
    margin-bottom: 15px;
    box-shadow: 0 0 5px #ccc;
    display: flex;
    justify-content: space-between;

    .p1 {
      color: #999;
      font-size: 12px;
      margin-bottom: 5px;
    }

    .h1 {
      font-size: 16px;
      color: #222;
      margin-bottom: 5px;
      font-weight: normal;
    }

    .p2 {
      font-size: 14px;
      color: #666;
      margin-bottom: 5px;
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-box-orient: vertical;
      -webkit-line-clamp: 2;
    }

    .text {
      flex: 1;
    }

    .img {
      margin-left: 10px;
      border-radius: 10px;
      width: 150px;
      display: inline-block;
      height: 85px;
      overflow: hidden;

      /deep/ .van-image {
        width: 100%;
        height: 100%;
        left: 0;
        top: 0;
        max-height: 85px;
      }

      /deep/ .van-image__img,
      .van-image__error,
      .van-image__loading {
        width: 100%;
        height: 100%;
        max-height: 85px;
      }

      /deep/ .van-icon__image {
        width: 100%;
        height: 100%;
      }

      img {
        width: 100%;
        display: block;
        border-radius: 10px;
      }
    }
  }
}

@media screen and (max-width: 750px) {
  // .information_ul {
  //   .img {
  //     max-height: 85px;
  //     /deep/ .van-image {
  //       max-height: 85px;
  //     }
  //     /deep/ .van-image__img,
  //     .van-image__error,
  //     .van-image__loading {
  //       max-height: 85px;
  //     }
  //   }
  // }
}

@media screen and (max-width: 375px) {
  .information_ul {
    .img {
      // max-height: 130px;
      /deep/ .van-image {
        // max-height: 130px;
      }

      /deep/ .van-image__img,
      .van-image__error,
      .van-image__loading {
        // max-height: 130px;
      }
    }
  }
}
</style>


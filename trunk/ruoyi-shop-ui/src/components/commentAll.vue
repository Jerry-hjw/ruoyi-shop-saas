<template>
  <div>
    <van-nav-bar
      class="header"
      title="全部评价"
      left-text=""
      left-arrow
      @click-left="back"
    >
    </van-nav-bar>
    <div class="order-container">
      <div class="block detail_comment">
        <h1 class="h1">
          <span class="span">
            商品评价
            <b>({{comments.total_comments}})</b>
          </span>
        </h1>
        <div class="tag">
          <ul>
<!--            <li>只看有图(88)</li>-->
<!--            <li>物美(8)</li>-->
            <li>五星 ({{comments.five_star_comments}})</li>
            <li>四星 ({{comments.four_star_comments}})</li>
            <li>三星 ({{comments.three_star_comments}})</li>
            <li>二星 ({{comments.two_star_comments}})</li>
            <li>一星 ({{comments.one_star_comments}})</li>
          </ul>
        </div>
        <div class="detail_comment_ul">
          <van-pull-refresh @refresh="onRefresh" v-model="allCommentAllRefresh.loading">
            <van-list  v-model="allCommentAllRefresh.loading"
                       :finished="allCommentAllRefresh.finished"
                       finished-text=""
                       @load="onLoadCommentAllList">
              <ul>
                <li v-for="(comment, index) in allCommentAllRefresh.totalList">
                  <h1>
                    <img :src="defaultIcon" alt="" v-if="comment.icon == null">
                    <img :src="getImgUrl(comment.icon)" v-else>
                    {{comment.member_name}}
                  </h1>
                  <div class="flexContainer">
                    <van-rate v-model="comment.comment_star" readonly size="16px"  />
                    <div class="comment_type">{{comment.sku}}</div>
                  </div>
                  <p>
                    {{comment.comment_content}}
                  </p>
                </li>
              </ul>
            </van-list>
          </van-pull-refresh>
        </div>
      </div>
      <div v-if="allCommentAllRefresh.finished" style="color:#969799;font-size: 14px;line-height: 50px;text-align: center;box-sizing: border-box;"><span>没有更多了</span></div>
    </div>

  </div>

</template>


<script>
import { Dialog } from "vant";
import { payOrder, getOrderStatus } from "@/api/shop/placeOrder";
import { getImgUrl } from "@/api/api"
import { getComments } from "@/api/shop/comment"
import defaultIcon from "@/assets/icon/icon_header.png";
import {getCurrency} from "@/api/api"

export default {

  name: 'pay',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      defaultIcon: defaultIcon,
      allCommentAllRefresh: {
        list: [],
        totalList: [],
        loading: false,
        finished: false,
        refreshing: false,
        currentPage: 1,
        pageSize: 8,
      },
      value: 4,
      productId: null,
      warehouseType: null,
      comments: [],
    }
  },

  computed: {},

  watch: {},

  created() {
    this.productId = this.$route.query.productId;
    this.warehouseType = this.$route.query.warehouseType;
    this.initComments();
  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    initComments(){
      const params = { product_id:this.productId,warehouse_type:this.warehouseType,current_page:1,page_size:2};
      getComments(params).then(response => {
        this.comments = response.data.body;
        console.log("comments:" + JSON.stringify(this.comments))
      })
    },
    onLoadCommentAllList() {
      setTimeout(() => {
        const paramsData = {
          "current_page": this.allCommentAllRefresh.currentPage,
          "page_size": this.allCommentAllRefresh.pageSize,
          "product_id": this.productId,
          "warehouse_type": this.warehouseType
        };
        getComments(paramsData).then(response => {
          const list = response.data.body.get_comments_list_models;
          for (let i = 0; i < list.length; i++) {
            this.allCommentAllRefresh.totalList.push(list[i]);
          }
          // 加载状态结束
          this.allCommentAllRefresh.loading = false;
          // 数据全部加载完成
          if (list.length < this.allCommentAllRefresh.pageSize) {
            this.allCommentAllRefresh.finished = true;
          } else {
            this.allCommentAllRefresh.currentPage += 1;
          }

        });

      }, 1000);
    },
    onRefresh() {
      // 清空列表数据
      this.allCommentAllRefresh.finished = false;
      // 重新加载数据
      // 将 loading 设置为 true，表示处于加载状态
      this.allCommentAllRefresh.loading = true;
      this.allCommentAllRefresh.totalList = [];
      this.allCommentAllRefresh.currentPage = 1;
      this.onLoadCommentAllList();
    },
    getImgUrl(name){
      return getImgUrl() + name;
    },
    back() {
      this.$router.back()
    },
    index() {
      this.$router.push("index");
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
.order-container {
  padding:61px 15px 15px;

}

      .block{
        background: #fff;
        border-radius: 10px;
        margin-bottom: 15px;
        padding: 10px;
      }
.detail_comment {
  .h1 {
    font-size: 16px;
    color: #000;
    display: flex;
    justify-content: space-between;
    margin-bottom: 10px;
    b {
      font-size: 14px;
    }
    .right {
      color: #999;
      font-size: 12px;
      display: flex;
      align-items: center;
      font-weight: normal;
      .i_more {
        margin-left: 5px;
      }
    }
  }
  .tag {
    margin-bottom: 10px;
    ul {
      li {
        background: #ffe7e3;
        color: #333;
        font-size: 12px;
        padding: 3px 5px;
        border-radius: 4px;
        margin-right: 5px;
        display: inline-block;
        margin-bottom: 5px;
      }
    }
  }
  .detail_comment_ul {
    ul {
      li {
        border-bottom: 1px solid #f0f0f0;
        padding-bottom: 10px;
        margin-bottom: 10px;
        h1 {
          display: flex;
          align-items: center;
          font-size: 14px;
          color: #000;
          margin-bottom: 5px;
          img {
            width: 30px;
            height: 30px;
            border-radius: 50%;
            margin-right: 5px;
          }
        }
        p {
          font-size: 13px;
          color: #666;
          padding: 5px 0;
        }
        .comment_type{
          margin-left: 10px;
          font-size: 12px;
        }
      }
      li:nth-last-child(1) {
        border-bottom: 0px;
        margin-bottom: 0px;
      }
    }
  }
}
</style>


<template>
  <div class="activityDetails allContainerButton">
    <van-nav-bar
      class="header"
      :title="this.activity.title"
      left-text="" left-arrow @click-left="back"
    />
    <div class="banner" >
      <img :src="getImg(this.activity.big_pic)" alt="" >
    </div>
    <div class="content">
      <h1 class="h1">活动商品</h1>
      <van-pull-refresh @refresh="onRefresh" v-model="activityProductPullRefresh.loading">
        <van-list
          v-model="activityProductPullRefresh.loading"
          :finished="activityProductPullRefresh.finished"
          :finished-text="finishedText"
          @load="onLoadActivityProductList"
        >
          <ActivityProductList :shopList="activityProductPullRefresh.totalList"/>
        </van-list>
      </van-pull-refresh>
    </div>
    <Tabbar/>
  </div>
</template>

<script>
  import {getImgUrl} from "@/api/api.js";
  import tabbar from "@/layouts/tabbar";
  import ActivityProductList from "@/layouts/activityProductList";
  import {getActivityProductList,getActivityDetail} from "@/api/shop/activity";
  import  defaultIcon from "@/assets/img8.png";
  import {getCurrency} from "@/api/api"

  export default {
    name: 'activityDetails',
    mixins: [],
    components: {
      Tabbar: tabbar,
      ActivityProductList
    },
    props: {},
    data() {
      return {
        finishedText:'',
        //路径传递参数
        params : {},
        //当前活动详情
        activity : {
          title : '精选活动',
          big_pic: defaultIcon
        },
        activityProductPullRefresh: {
          list: [],
          totalList: [],
          loading: false,
          finished: false,
          refreshing: false,
          currentPage: 1,
          pageSize: 4,
          totalCount:0
        },
        shopList: [
          {
            pic: '@/assets/img1.jpg',
            name: "拉菲酒庄 Chateau Lafite Rothschild...",
            price: 9700,

          },
          {
            pic: '@/assets/img1.jpg',
            name: "拉菲酒庄 Chateau Lafite Rothschild...",
            price: 9700,

          },
          {
            pic: '@/assets/img1.jpg',
            name: "拉菲酒庄 Chateau Lafite Rothschild...",
            price: 9700,

          }
        ]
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
      //获取路径中的请求参数
      this.params = this.$route.params;
      // 获取对应活动的相关信息
      this.getActivityDetail();
      // 获取对应活动的商品列表
      // this.getActivityProductList();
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
        this.activityProductPullRefresh.finished = false;
        // 重新加载数据
        // 将 loading 设置为 true，表示处于加载状态
        this.activityProductPullRefresh.loading = true;
        this.activityProductPullRefresh.totalList = [];
        this.activityProductPullRefresh.currentPage = 1;
        this.onLoadActivityProductList();
      },
      getActivityDetail() {
        getActivityDetail({id: this.params.id}).then(response => {
          this.activity = response.body;
        });
      },
      getActivityProductList() {
        getActivityProductList({id: this.params.id}).then(response => {
         // this.shopList = response.body;
        });
      },
      // 加载对应的活动商品列表
      onLoadActivityProductList() {
        setTimeout(() => {
          const paramsData = {
            "current_page": this.activityProductPullRefresh.currentPage,
            "page_size": this.activityProductPullRefresh.pageSize,
            "id": this.params.id
          };
          getActivityProductList(paramsData).then(response => {
            const list = response.body.list;
            this.activityProductPullRefresh.totalCount = response.body.total_count;
            for (let i = 0; i < list.length; i++) {
              this.activityProductPullRefresh.totalList.push(list[i]);
            }
            if (paramsData.current_page == 1){
              if (list.length > 0){
                this.finishedText = '没有更多了';
              }else {
                this.finishedText = '';
              }
            }
            // 加载状态结束
            this.activityProductPullRefresh.loading = false;

            // 数据全部加载完成
            if (list.length < this.activityProductPullRefresh.pageSize || this.activityProductPullRefresh.totalCount <= this.activityProductPullRefresh.totalList.length) {
              this.activityProductPullRefresh.finished = true;
            } else {
              this.activityProductPullRefresh.currentPage += 1;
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
      getImg(imgPath) {
        return imgPath?getImgUrl() + imgPath:null;
      }
    },
  };
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
  @import url("~@/mytheme");
  .activityDetails{
    padding-top: 45px;
    .banner{
      width: 100%;
      img{
        width: 100%;
        display: block;
      }
    }
    .content{
      padding:10px 15px;
      .h1 {
        font-size: 15px;
        margin-bottom: 10px;
      }
    }

  }

</style>


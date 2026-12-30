<template>
  <div class="allActivity allContainerButton">
    <van-nav-bar
      class="header"
      title="精选活动"
      left-text="" left-arrow @click-left="back"
    />
    <div>
      <ul>
        <van-pull-refresh @refresh="onRefresh" v-model="allActivityRefresh.loading">
          <van-list
            v-model="allActivityRefresh.loading"
            :finished="allActivityRefresh.finished"
            :finished-text="finishedText"
            @load="onLoadAllActivityList">
            <div class="shopList_img">
              <ul>
                <li
                  v-for="(obj, index) in allActivityRefresh.totalList"
                  :key="obj.id"
                  @click="go('/activityDetails/' + obj.id)"
                >
                  <img :src="getImg(obj.logo)" alt="">
                </li>
                <!--        <li>-->
                <!--          <img src="@/assets/img3.jpg" alt="">-->
                <!--        </li>-->
              </ul>
            </div>
          </van-list>
        </van-pull-refresh>

      </ul>
    </div>
    <Tabbar/>
  </div>
</template>

<script>
  import {getImgUrl} from "@/api/api.js"
  import tabbar from "@/layouts/tabbar"
  import { getActivityList } from "@/api/shop/index"
  import {getCurrency} from "@/api/api"

  export default {
    name: 'allActivity',
    mixins: [],
    components: {
      Tabbar: tabbar
    },
    props: {},
    data() {
      return {
        finishedText: '',
        activity: {},
        allActivityRefresh: {
          list: [],
          totalList: [],
          loading: false,
          finished: false,
          refreshing: false,
          currentPage: 1,
          pageSize: 8,
          totalCount:0,
          tmpCount:0
        },
        shopList: [
          {
            img: '@/assets/img1.jpg',
            name: "拉菲酒庄 Chateau Lafite Rothschild...",
            price: 9700,

          },
          {
            img: '@/assets/img1.jpg',
            name: "拉菲酒庄 Chateau Lafite Rothschild...",
            price: 9700,

          },
          {
            img: '@/assets/img1.jpg',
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
      // this.initActivityList();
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
        this.allActivityRefresh.finished = false;
        // 重新加载数据
        // 将 loading 设置为 true，表示处于加载状态
        this.allActivityRefresh.loading = true;
        this.allActivityRefresh.totalList = [];
        this.allActivityRefresh.currentPage = 1;
        this.onLoadAllActivityList();
      },
      onLoadAllActivityList() {
        setTimeout(() => {
          const paramsData = {
            "current_page": this.allActivityRefresh.currentPage,
            "page_size": this.allActivityRefresh.pageSize,
          };
          getActivityList(paramsData).then(response => {
            if(this.allActivityRefresh.tmpCount!=0 && this.allActivityRefresh.tmpCount>=this.allActivityRefresh.totalCount) {
              this.finishedText = '没有更多了';
              this.allActivityRefresh.loading = false;
              this.allActivityRefresh.finished = true;
              return;
            }
            const list = response.data.body.get_activity_list;
            this.allActivityRefresh.totalCount = response.data.body.total_count
            console.log('this.allActivityRefresh.totalCount: '+this.allActivityRefresh.totalCount)
            for (let i = 0; i < list.length; i++) {
              this.allActivityRefresh.totalList.push(list[i]);
              this.allActivityRefresh.tmpCount++;
            }
            console.log('tmpCount: '+this.allActivityRefresh.tmpCount)


            if (paramsData.current_page == 1){
              if (list.length > 0){
                this.finishedText = '没有更多了';
              }else {
                this.finishedText = '';
              }
            }
            // 加载状态结束
            this.allActivityRefresh.loading = false;
            // 数据全部加载完成
            if (list.length < this.allActivityRefresh.pageSize) {
              this.allActivityRefresh.finished = true;
            } else {
              this.allActivityRefresh.currentPage += 1;
            }

          });

        }, 1000);
      },
      getImg(imgPath) {
        return imgPath?getImgUrl() + imgPath:null;
      },
      back() {
        this.$router.back()
      },
      go(page) {
        this.$router.push(page);
      },
      initActivityList() {
        console.log("====initActivityList====")
        // const paramsData = {
        //   "current_page": undefined,
        //   "page_size": undefined
        // };
        // getActivityList(paramsData).then(response => {
        //   this.shopList = response.data.body.get_activity_list;
        // });
      },
    },
  };
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
  @import url("~@/mytheme");
  .allActivity{
    padding-top: 45px;
    .shopList_img {
      // margin-bottom: 15px;
      padding: 15px;
      ul {
        display: grid;
        grid-template-columns: 1fr 1fr;
        grid-row-gap: 10px;
        grid-column-gap: 10px;
        li {
          position: relative;
          height: 0px;
          padding-bottom: 60%;
          img {
            position: absolute;
            width: 100%;
            height: 100%;
            left: 0px;
            top: 0px;
            object-fit: cover;
            border-radius: 10px;
            background: url('~@/assets/icon/noPicture.jpg');
            background-size: cover;
            background-position: center;
          }
        }
      }

    }

  }

</style>


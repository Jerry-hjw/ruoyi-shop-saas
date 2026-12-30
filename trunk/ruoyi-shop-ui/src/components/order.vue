<template>
  <div >

    <van-nav-bar title="我的订单" left-text="" left-arrow @click-left="go('/personal')">
    </van-nav-bar>
    <div class="brand_search">
      <van-search
        v-model="searchValue"
        show-action
        placeholder="请输入商品名称"
        @search="onSearch"
      >
        <template #action>
          <div @click="onSearch">搜索</div>
        </template>
      </van-search>
    </div>
    <van-tabs v-model="active">
      <van-tab title="全部">
        <div class="order_content" v-if="status === -1">
          <!-- <van-pull-refresh @refresh="onRefresh" v-model="orderListPullRefresh.loading"> -->
            <van-list
              v-model="orderListPullRefresh.loading"
              :finished="orderListPullRefresh.finished"
              :finished-text="finishedText"
              :immediate-check=false
              @load="onLoadOrderList"
            >
              <OrderList :orderList="orderListPullRefresh.totalList" :orderStatusEnum="orderStatusEnum" v-on:refresh="refresh"/>
            </van-list>
          <!-- </van-pull-refresh> -->
        </div>
      </van-tab>
      <van-tab :title=orderStatusName1>
        <div class="order_content" v-if="status === 0">
          <!-- <van-pull-refresh @refresh="onRefresh" v-model="orderListPullRefresh.loading"> -->
            <van-list
              v-model="orderListPullRefresh.loading"
              :finished="orderListPullRefresh.finished"
              :finished-text="finishedText"
              :immediate-check=false
              @load="onLoadOrderList"
            >
              <OrderList :orderList="orderListPullRefresh.totalList" :orderStatusEnum="orderStatusEnum" v-on:refresh="refresh"/>
            </van-list>
          <!-- </van-pull-refresh> -->
        </div>
      </van-tab>
      <van-tab :title=orderStatusName2>
        <div class="order_content" v-if="status === 1">
          <!-- <van-pull-refresh @refresh="onRefresh" v-model="orderListPullRefresh.loading"> -->
            <van-list
              v-model="orderListPullRefresh.loading"
              :finished="orderListPullRefresh.finished"
              :finished-text="finishedText"
              :immediate-check=false
              @load="onLoadOrderList"
            >
              <OrderList :orderList="orderListPullRefresh.totalList" :orderStatusEnum="orderStatusEnum"/>
            </van-list>
          <!-- </van-pull-refresh> -->
        </div>
      </van-tab>
      <van-tab :title=orderStatusName3>
        <div class="order_content" v-if="status === 2">
          <!-- <van-pull-refresh @refresh="onRefresh" v-model="orderListPullRefresh.loading"> -->
            <van-list
              v-model="orderListPullRefresh.loading"
              :finished="orderListPullRefresh.finished"
              :finished-text="finishedText"
              :immediate-check=false
              @load="onLoadOrderList"
            >
              <OrderList :orderList="orderListPullRefresh.totalList" :orderStatusEnum="orderStatusEnum"/>
            </van-list>
          <!-- </van-pull-refresh> -->
        </div>
      </van-tab>
      <van-tab :title=orderStatusName4>
        <div class="order_content" v-if="status === 5">
          <!-- <van-pull-refresh @refresh="onRefresh" v-model="orderListPullRefresh.loading"> -->
            <van-list
              v-model="orderListPullRefresh.loading"
              :finished="orderListPullRefresh.finished"
              :finished-text="finishedText"
              :immediate-check=false
              @load="onLoadOrderList"
            >
              <OrderList :orderList="orderListPullRefresh.totalList" :orderStatusEnum="orderStatusEnum"/>
            </van-list>
          <!-- </van-pull-refresh> -->
        </div>
      </van-tab>
    </van-tabs>
  </div>
</template>

<script>
import {getCurrency, getPlatFormType} from "@/api/api";
  import tabbar from "@/layouts/tabbar"
  import OrderList from "@/layouts/orderList"
  import merge from 'webpack-merge';
  import {getOrderList} from "@/api/shop/order";
  import {getEnum} from "@/api/shop/common"


  export default {
    name: 'order',
    mixins: [],
    components: {
      OrderList
    },
    props: {},
    data() {
      return {
        finishedText:null,
        searchValue:null,
        refreshing: true,
        active:null,
        orderListPullRefresh: {
          list: [],
          totalList: [],
          loading: false,
          finished: false,
          refreshing: false,
          currentPage: 1,
          pageSize: 4,
        },
        status:-1,
        orderStatusEnum:[],
        orderStatusName1:'待付款',
        orderStatusName2:'待发货',
        orderStatusName3:'待收货',
        orderStatusName4:'待评价',
      }
    },
    computed: {},

    watch: {
      active(val){
        let path = this.$router.history.current.path;
        this.$router.push({path,query:{type:val}});
        if (val === 4){
          val = 6;
        }
        this.status = val - 1
        this.reset();
        this.onLoadOrderList();
        // this.$router.push({
        //   query:merge(this.$route.query,{'type':val})
        // })
      }
    },

    created() {
      this.getOrderStatusEnum();
      this.initOrderStatusName();
    },

    mounted() {
      this.active = Number(this.$route.query.type) || 0
    },

    destroyed() {
    },

    methods: {
     getCurrencyType(){
        return getCurrency();
      },
      onSearch(){
        this.orderListPullRefresh.finished = false;
        // 重新加载数据
        // 将 loading 设置为 true，表示处于加载状态
        this.orderListPullRefresh.loading = true;
        this.orderListPullRefresh.totalList = [];
        this.orderListPullRefresh.currentPage = 1;
        this.onLoadOrderList();
      },
      onRefresh() {
        // 清空列表数据
        this.orderListPullRefresh.finished = false;
        // 重新加载数据
        // 将 loading 设置为 true，表示处于加载状态
        this.orderListPullRefresh.loading = true;
        this.orderListPullRefresh.totalList = [];
        this.orderListPullRefresh.currentPage = 1;
        this.onLoadOrderList();
      },
      back() {
        this.$router.go(-1)
      },
      go(page) {
        this.$router.push(page);
      },
      reset(){
        this.orderListPullRefresh.totalList = [];
        this.orderListPullRefresh.currentPage = 1;
        this.orderListPullRefresh.loading = false;
        this.orderListPullRefresh.finished = false;
        this.orderListPullRefresh.refreshing = false;
      },
      // 初始化 订单列表
      onLoadOrderList() {
        setTimeout(() => {
          const paramsData = {
            "current_page": this.orderListPullRefresh.currentPage,
            "page_size": this.orderListPullRefresh.pageSize,
            "search_value": this.searchValue,
          };
          if(this.status != -1){
            paramsData.status = this.status;
          }
          getOrderList(paramsData).then(response => {
            const list = response.body.get_order_list_models;
            for (let i = 0; i < list.length; i++) {
              this.orderListPullRefresh.totalList.push(list[i]);
            }
            if (paramsData.current_page == 1){
              if (list.length > 0){
                this.finishedText = '没有更多了';
              }else {
                this.finishedText = '';
              }
            }
            // 加载状态结束
            this.orderListPullRefresh.loading = false;

            // 数据全部加载完成
            if (list.length < this.orderListPullRefresh.pageSize) {
              this.orderListPullRefresh.finished = true;
            } else {
              this.orderListPullRefresh.currentPage += 1;
            }

          });

        }, 100);
      },
      getOrderStatusEnum(){
        getEnum({enum_name:'orderStatusEnum'}).then(response => {
          console.log("getEnum:",response)
          this.orderStatusEnum = response.body.get_enum_model_list;

        });
      },
      initOrderStatusName(){
        if (getPlatFormType() !== "CN") {
          this.orderStatusName2 = '已存仓';
          this.orderStatusName3 = '待提货';
        }
      },
      refresh(){
        this.onRefresh()
      }
    },
  };
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
  @import url("~@/mytheme");
  .order_content{
    height: calc(100vh - 136px);
    overflow: auto;
  }
  /deep/  .van-tabs__wrap{
    border-bottom: 1px solid #ddd;
  }
  .brand_search {
    /deep/ .van-search {
      background: @red-color;
      padding-top: 2px;
      padding-right: 10px;
    }

    /deep/ .van-search__content {
      border-radius: 15px;
    }

    /deep/ .van-search__action {
      color: #fff;
    }

    /deep/ .van-search__action:active {
      background-color: transparent;
      color: #fff;
    }
  }
</style>


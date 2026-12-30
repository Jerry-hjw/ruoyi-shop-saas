<template>
  <div class="user">
    <div class="layout">
      <div class="user_left">
        <UserMenu />
      </div>
      <div class="user_main">
        <div class="collection_top">
          <span :class="{'active': page.status == item.status}" :key="item.status" @click="getOrder(item.status)" v-for="item in collectionStatusOptions">{{item.label}}</span>


        </div>
        <div class="collection_main">
          <ShopListTypeCollection
            :data="data"
            :layoutList="4"
            @refresh="init"
          />
          <el-pagination
            background
            layout="prev, pager, next"
            :current-page.sync="page.currentPage"
            :page-size="page.pageSize"
            :total="page.total"
            @current-change="changePage"
            v-show="page.total > page.pageSize"
            >
          </el-pagination>
        </div>
          
      </div>
    </div>
  </div>
</template>

<script>
import {getCollectionList, getCollectionTotal, cancelCollect} from "@/api/shop/collection"
import ShopListTypeCollection from "@/components/shopListTypeCollection";
import UserMenu from '@/components/userMenu'
import { getCurrency, getShopType } from '@/api/api'
import { mapActions } from 'vuex'

export default {
  name: 'UserCollection',
  props: [],
  components: {
    UserMenu,
    ShopListTypeCollection
  },
  computed: {
  },
  data() {
    return {
      page:{
        currentPage: 1,
        pageSize:10,
        total:0,
        status:'-1',
      },
      collectionStatusOptions:[
        {status:'-1',label:"全部"},
        {status:'0',label: "普通"},
        {status:'1',label: "精选活动"},
        {status:'2',label: "秒杀活动"}
      ],
      data:[]
    }
  },
  async mounted() {
    this.init()
  },
  methods: {
    ...mapActions([
      'loadingOpen', // 打开
      'loadingStop', // 关闭
      'loadingHide' // 直接关闭
    ]),
    back () {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page);
    },
    getCurrency(){
      return getCurrency()
    },
    async init(){
      this.getCollectionList()
    },
    getOrder(index){
      this.page.status = index
      this.getCollectionList()
    },
    changePage(){
      this.getCollectionList()
    },
    async getCollectionTotal(){
      this.loadingOpen();
      const params = {
      };
      var response = await getCollectionTotal(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.allCollectTotal = response.body.all_collect_total;
      }
    },
    async getCollectionList(){
      this.loadingOpen();
      const params = {
        current_page: this.page.currentPage,
        page_size: this.page.pageSize,
        type: this.page.status=='-1'?null : Number(this.page.status),
      };
      var response = await getCollectionList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.data = response.body.collection_model_list;
        this.page.total = response.body.total
      }
    },
    async cancelCollect(id){
      this.loadingOpen();
      const params = {
        collection_id_array: [id]
      };
      var response = await cancelCollect(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.init()
      }
    }
  },
  
}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.user{
  background: #fff;
  padding: 40px 0;
  .layout{
    display: flex;
  }

  .user_left{
    width: 200px;
  }
  .user_main{
    flex:1;
    margin-left: 20px;
    .h1{
      height: 40px;
      border-bottom: 1px solid #ddd;
      font-size: 18px;
      color: #000;
      text-indent: 10px;
    }
    .collection_top{
      height: 40px;
      border-bottom: 1px solid #ddd;
      span{
        font-size: 18px;
        color: #000;
        padding: 0 25px;
        border-bottom: 3px solid #fff;
        height: 100%;
        display: inline-block;
        font-weight: bold;
        margin-right: 10px;
        cursor: pointer;
      }
      span.active,
      span:hover{
        color: $redColor;
        border-bottom: 3px solid $redColor;
      }
    }
    .collection_main{
      padding-top: 20px;
    }
  }
}
</style>

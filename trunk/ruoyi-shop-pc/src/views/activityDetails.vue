<template>
  <div class="activityDetails">
    <!-- <img class="banner_img" :src="activity && activity.big_pic | getImg" alt=""> -->
    <el-image :src="activity && activity.pc_big_pic | getImg" class="banner_img">
      <div slot="error" class="image-slot">
        <img src="~@/assets/icons/noPicture_home_banner.png" alt="" >
      </div>
    </el-image>
    <div class="layout">
      <h1 class="h1">活动商品</h1>
      <ShopListTypeOne
        :data="list"
        :layoutList="5"
        :type="'activity'"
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
  
</template>

<script>
import {getActivityProductList,getActivityDetail} from "@/api/shop/activity";
import { mapState, mapActions, store } from "vuex";

import ShopListTypeOne from "@/components/shopListTypeOne";

export default {
  name: 'ActivityDetails',
  props: [],
  components: {
    ShopListTypeOne
  },
  computed: {
  },
  data() {
    return {
      page:{
        currentPage: 1,
        pageSize:8,
        total:8
      },
      activityId:null,
      list:[],
      activity:{}
    }
  },
  async mounted() {
    this.init();
  },
  methods: {
    ...mapActions([
      "loadingOpen",
      "loadingStop",
      "loadingHide",
    ]),
    back () {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page);
    },
    async init(){
      this.activityId = await this.$route.params.id
      this.getActivityDetail()
      this.getActivityProductList();
    },
    async getActivityDetail(){
      this.loadingOpen();
      const paramsData = {
        id: this.activityId
      };
      var response = await getActivityDetail(paramsData)
      this.loadingStop();
      if (response.head.code == '00') {
        this.activity = response.body;
      }
    },
    async getActivityProductList(){
      this.loadingOpen();
      const paramsData = {
        id: this.activityId,
        current_page: this.page.currentPage,
        page_size: this.page.pageSize,
      };
      var response = await getActivityProductList(paramsData)
      this.loadingStop();
      if (response.head.code == '00') {
        this.page.total = response.body.total_count
        this.list = response.body.list;
      }
    },
    changePage(){
      this.getActivityProductList()
    }
  },
  
}
</script>

<style lang="scss" scoped>
.activityDetails{
  margin: 0 auto 30px;
  min-height: 600px;
  .banner_img{
    margin-top: -2px;
    width: 100%;
    display: block;
    margin-bottom: 30px;
    max-height: 350px;
    min-height: 250px;
    height: 100%;
    position: relative;
    box-shadow: 0px 0px 10px #dedede;
    img{
      position: absolute;
      left: 0;
      top: 0;
      object-fit: cover;
      width: 100%;
      height: 100%;
    }
  }
  .h1{
    display: flex;
    align-items: center;
    font-size: 22px;
    color: #000;
    margin-bottom: 20px;
    justify-content: center;
  }
}
</style>

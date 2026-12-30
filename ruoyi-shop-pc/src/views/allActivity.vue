<template>
  <div class="allActivity">
    <!-- <img class="banner_img" src="~@/assets/demo/img1.jpg" alt=""> -->
    <div class="layout">
      <h1 class="h1">精选活动</h1>
      <ul class="allActivity_ul" v-if="homeAdvertisementList.length >0">
        <li v-for="item in homeAdvertisementList" :key="item.id" @click="go('/activityDetails/' + item.id)">
          <el-image :src="item.logo | getImg" fit="cover">
            <div slot="error" class="image-slot">
              <img src="~@/assets/icons/noPicture.png" alt="" >
            </div>
          </el-image>
        </li>
      </ul>
      <el-empty :image-size="150" description="暂无精选活动" v-else></el-empty>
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
import { getActivityList } from "@/api/shop/index"
import { mapState, mapActions, store } from "vuex";

export default {
  name: 'AllActivity',
  props: [],
  components: {
    getActivityList
    
  },
  computed: {
  },
  data() {
    return {
      page:{
        currentPage: 1,
        pageSize:8,
        total:0
      },
      homeAdvertisementList:[]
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
      this.getActivityList();
    },
    async getActivityList(){
      this.loadingOpen();
      const paramsData = {
        current_page: this.page.currentPage,
        page_size: this.page.pageSize,
      };
      var response = await getActivityList(paramsData)
      this.loadingStop();
      if (response.head.code == '00') {
        this.homeAdvertisementList = response.body.get_activity_list;
        this.page.total = response.body.total_count
      }
    },
    changePage(){
      this.getActivityList()
    }
  },
  
}
</script>

<style lang="scss" scoped>
.allActivity{
  margin: 0 auto 30px;
  min-height: 900px;
  padding-top: 40px;
  .banner_img{
    margin-top: -2px;
    width: 100%;
    display: block;
    margin-bottom: 30px;
    max-height: 350px;
    object-fit: cover;
  }
  .h1{
    display: flex;
    align-items: center;
    font-size: 22px;
    color: #000;
    margin-bottom: 20px;
    justify-content: center;
  }
  .allActivity_ul{
    display: flex;
    flex-wrap: wrap;
    li{
      width: calc(33.3% - 5px);
      margin: 0 2.5px;
      position: relative;
      height:0px;
      margin-bottom: 5px;
      padding-bottom: 19.8%;
      border-radius: 10px;
      overflow: hidden;
      cursor: pointer;
      border: 1px solid #ddd;
      background: #fff;
      .el-image{
        position: absolute;
        width: 100%;
        height: 100%;
        
        img{
          width: 100%;
          height: 100%;
        }
      }
      .image-slot{
        img{
          object-fit: contain;
        }
      }
      img{
        width: 100%;
        height: 100%;
        position: absolute;
        left: 0;
        top: 0;
      }
    }
  }
}
</style>

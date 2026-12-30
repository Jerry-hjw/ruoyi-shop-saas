<template>
  <div class="information">
    <div class="information_top">
      <ul>
        <li :class="type==0?'active':''" @click="updateType(0)">关注我们</li>
        <li v-for="item in categoryList" :key="item.category_id" :class="type == item.category_id?'active':''" @click="updateType(item.category_id)">{{item.category_name}}</li>
      </ul>
    </div>
    <div class="layout information_main">
      <div class="information_main_left">
        <template v-if="!showInformationArticle">
          <h1 class="information_title">
            <i></i>
            <template v-if="type==0">关注我们</template>
            <template v-for="item in categoryList" v-if="type == item.category_id">{{item.category_name}}</template>
          </h1>
          <div class="information_content" v-if="type==0">
            <p class="p1">
              酒微倉是創新的科網企業，推動酒文化數字进程，为東西方酒文化提供跨境供應鏈服務平台。通過銀聯商務境外的商業數據增信及酒微倉創新的微公倉監管核銷模式，將交易數據轉化成為數字資產，助推澳門成為中國連接世界酒文化數字經濟的交易中心。
            </p>
            <ul class="information_content_qr">
              <li>
                <img src="~@/assets/demo/wechatcode.png" alt="">
                <p>微信公众号</p>
              </li>
              <li>
                <img src="~@/assets/demo/tiktopqrcode.jpg" alt="">
                <p>抖音</p>
              </li>
              <li>
                <img src="~@/assets/demo/toutiaoqrcode.png" alt="">
                <p>今日头条</p>
              </li>
              <li>
                <img src="~@/assets/demo/xiaohongshuqrcode.png" alt="">
                <p>小红书</p>
              </li>
            </ul>
          </div>
          <template v-else>
            <div class="information_ul"  v-if="articlelist.length>0">
              <div class="information_li" v-for="item in articlelist" :key="item.article_id" >
                <div class="img">
                  <el-image :src="item.picture | getImg">
                    <div slot="error" class="image-slot">
                      <img src="~@/assets/icons/noPicture.png" alt="" >
                    </div>
                  </el-image>
                </div>
                <div class="text">
                  <h1 class="h1" @click="go(`/informationContent/${item.article_id}`)">
                    {{item.title}}
                  </h1>
                  <p class="p1">
                    {{item.content}}
                  </p>
                  <p class="p2">
                    {{item.create_time}}
                  </p>
                </div>
              </div>
              
            </div>
            <el-empty :image-size="150" description="暂无文章" v-else></el-empty>
            <el-pagination
              background
              layout="prev, pager, next"
              :current-page.sync="page.currentPage"
              :page-size="page.pageSize"
              :total="page.total"
              @current-change="changPage"
              v-show="page.total > page.pageSize"
              >
            </el-pagination>
          </template>
        </template>
        <InformationArticle v-else/>
      </div>
      <!-- <div class="information_main_right">
        <h1 class="information_title">热门文章</h1>
        <div class="information_hot">
          <div class="information_hot_li">
            国潮之下，中国葡萄酒的机遇在哪里xxxxxxxxx？
          </div>
          <div class="information_hot_li">
            【康帝酿酒顾问】勃艮第2星名家特色...
          </div>
          <div class="information_hot_li">
            国潮之下，中国葡萄酒的机遇在哪里？
          </div>
          <div class="information_hot_li">
            国潮之下，中国葡萄酒的机遇在哪里？
          </div>
          <div class="information_hot_li">
            国潮之下，中国葡萄酒的机遇在哪里？
          </div>
        </div>
      </div> -->
    </div>
  </div>
</template>

<script>
import {getArticleCategoryList , getArticleList} from "@/api/shop/information"
import { getImgUrl } from "@/api/api"
import { mapState, mapActions, store } from "vuex";
import InformationArticle from "@/components/informationArticle";

export default {
  name: 'information',
  props: [],
  components: {
    InformationArticle
  },
  computed: {
  },
  data() {
    return {
      type:null,
      categoryList:[],
      articlelist:[],
      page:{
        currentPage: 1,
        pageSize:10,
        total:10
      },
      showInformationArticle:false,
    }
  },
  async mounted() {
    this.init()
  },
  watch:{
    $route(to,from){
      if(to.name == 'InformationContent'){
        this.showInformationArticle = true
      }else{
        this.showInformationArticle = false
      }
    }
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
      this.type = this.$route.params.categoryId || 0
      await this.getArticleCategoryList()
      if(this.type > 0){
        await this.getArticleList()
      }
      if(this.$route.name == 'InformationContent'){
        this.showInformationArticle = true
      }else{
        this.showInformationArticle = false
      }
    },
    async getArticleCategoryList(){
      this.loadingOpen();
      var response = await getArticleCategoryList()
      this.loadingStop();
      if (response.head.code == '00') {
        this.categoryList = response.body.article_category_model_list
      }
    },
    async getArticleList(){
      this.loadingOpen();
      const params = {
        article_category_id: this.type,
        current_page: this.page.currentPage,
        page_size: this.page.pageSize,
      };
      var response = await getArticleList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.articlelist = response.body.article_model_list
        this.page.total = response.body.total
      }
    },
    updateType(id){
      this.type = id
      if(id>0){
        this.getArticleList()
      }
      this.go(`/information/${this.type}`)
    },
    changPage(){
      this.getArticleList()
    },
  },
  
}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.information::v-deep{
  min-height: 600px;
  .information_top{
    width: 100%;
    background: #fff;
    line-height: 45px;
    text-align: center;
    margin-bottom: 20px;
    ul{
      display: flex;
      justify-content: center;
      align-items: center;
      li{
        font-size: 16px;
        margin: 0 20px;
        position: relative;
        cursor: pointer;
      }
      li.active{
        color: $redColor;
      }
      li.active:after{
        content: " ";
        position: absolute;
        width: 100%;
        height: 8px;
        border-radius: 15px;
        background: $redColor;
        left: 0px;
        bottom: 1px;
      }
    }
  }
  .information_main{
    display: flex;
    justify-content: space-between;
    margin-bottom: 40px;
    .information_title{
      font-size: 24px;
      color: #000;
      margin-bottom: 20px;
      display: flex;
      align-items: center;
      line-height: 30px;
      height: 30px;
      i{
        width: 30px;
        height: 30px;
        display: inline-block;
        background: url(~@/assets/icons/icon_title.png);
        background-repeat: no-repeat;
        background-size: contain;
        margin-right: 10px;
      }
    }
    .information_content{
      background: #fff;
      border-radius: 10px;
      width: 100%;
      padding: 20px;
      .p1{
        font-size: 16px;
        text-indent: 2em;
        color: #666;
        line-height: 30px;
        margin-bottom: 30px;
      }
      .information_content_qr{
        display: flex;
        li{
          flex:1;
          text-align: center;
          font-size: 16px;
          img{
            width: 150px;
            height: 150px;
          }
        }
      }
    }
    .information_main_left{
      flex:1;
      margin-right: 20px;
      
      .information_ul{
        display: grid;
        grid-template-columns: repeat(1, 1fr);
        grid-row-gap: 15px;
        grid-column-gap: 15px;
        .information_li{
          background: #fff;
          border-radius: 10px;
          width: 100%;
          display: flex;
          padding:20px 15px;
          .img{
            width: 260px;
            height: 150px;
            border-radius: 10px;
            overflow: hidden;
            margin-right: 15px;
            position: relative;
            img{
              width: 100%;
              height: 100%;
              display: block;
              object-fit: cover;
            }
            .el-image{
              position: initial;
              img{
                position: absolute;
                object-fit: cover;
                width: 100%;
                height: 100%;
                top: 0;
                left: 0;
              }
            }
          }
          .text{
            flex:1;
            display: flex;
            flex-flow: column;
            .h1{
              font-size: 20px;
              color: #222;
              cursor: pointer;
            }
            .p1{
              color: #999;
              font-size: 16px;
              flex: 1;
              line-height: 20px;
              margin: 15px 0;
            }
            .p2{
              color: #999;
              font-size: 16px;
            }
          }
        }
        
      }
    }
    .information_main_right{
      width: 290px;
      
      .information_hot{
        background: #fff;
        border-radius: 10px;
        padding: 20px 15px;
        .information_hot_li{
          cursor: pointer;
          line-height: 30px;
          font-size: 14px;
          color: #222;
          overflow: hidden;
          text-overflow:ellipsis;
          white-space: nowrap;
        }
      }
    }
  }
}
</style>

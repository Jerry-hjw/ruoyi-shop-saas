<template>
  <div class="information_article">
    <el-button type="danger" icon="el-icon-arrow-left" circle @click="back()"></el-button>
    <div class="content">
      <h1 class="h1">{{title}}</h1>
      <iframe
        v-if="type === 0"
        :src="content"/>
      <div
        v-else
        v-html="content"
        class="ql-editor"/>
    </div>
  </div>
</template>

<script>
import {getArticleContent} from "@/api/shop/information"
import { mapState, mapActions, store } from "vuex";

export default {
  name: 'InformationArticle',
  props: [],
  components: {
  },
  computed: {
  },
  data() {
    return {
      type:null,
      title:null,
      content:null,
    }
  },
  watch:{
    $route(to,from){
      // this.init()
    }
  },
  async mounted() {
    this.init()
  },
  beforeRouteEnter (to, from, next) {
    // console.log(to)
    // console.log(from)
    // console.log(next)
    next();
  },
  methods: {
    ...mapActions([
      "loadingOpen",
      "loadingStop",
      "loadingHide",
    ]),
    back () {
      if(history.length<=2){
        this.go('/information/0')
      }else{
        this.$router.back()
      }
      
    },
    go(page) {
      this.$router.push(page);
    },
    async init(){
      await this.getArticleContent()
    },
    async getArticleContent(){
      this.loadingOpen();
      const params = {
        article_id: this.$route.params.id,
      };
      var response = await getArticleContent(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.type = response.body.type;
        this.title = response.body.title;
        this.content = response.body.content;
      }
    },
  },
  
}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.information_article::v-deep{
  .h1{
    font-size: 22px;
    color: #444;
    text-align: center;
    margin-bottom: 20px;
  }
  .content{
    background: #fff;
    border-radius: 10px;
    padding: 30px;
    margin-top: 10px;
    img{
      max-width: 100%;
      display: block;
      margin: 0 auto;
    }
  }
}
</style>

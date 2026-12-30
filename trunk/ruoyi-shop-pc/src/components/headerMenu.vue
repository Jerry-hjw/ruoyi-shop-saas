<template>
  <div class="white">
    <div class="menu flexContainer">
      <div>
        <div class="menu-all">
          <div class="menu-all-top">所有分类</div>
          <div class="menu-all-ul">
            <ul>
              <li v-for="item in productSecondCategoryList" :key="item.id" @click="go('/search?id='+item.id)">{{item.name}}</li>
            </ul>
          </div>
        </div>
      </div>
      <div class="menu-all-list" @click="go('/')" :class="['Index'].includes(pageName)?'active':''">首页</div>
      <div class="menu-all-list" @click="go('/allBrand')" :class="['AllBrand','Brand'].includes(pageName)?'active':''">品牌墙</div>
      <div class="menu-all-list" @click="go('/snapUp')" :class="['SnapUp'].includes(pageName)?'active':''">限时抢购</div>
      <div class="menu-all-list" @click="go('/allActivity')" :class="['AllActivity','ActivityDetails'].includes(pageName)?'active':''">精选活动</div>
      <div class="menu-all-list" @click="go('/information/0')" :class="['Information','InformationContent'].includes(pageName)?'active':''">新闻资讯</div>
    </div>
  </div>

</template>

<script>
import {getProductCategoryList} from "@/api/shop/classification"
import { mapState, mapActions, store } from "vuex";
export default {
  name: 'headerMenu',
  props: [],
  components: {
  },
  computed: {
  },
  data() {
    return {
      productFirstCategoryList: [],
      productSecondCategoryList: [],
      activeKey: 0,
      pageName:null
    }
  },
  watch: {
    $route(to,from) {
      this.pageName = to.name
    }
  },
  async mounted() {
    this.pageName = this.$route.name
    await this.init()
  },
  methods: {
    ...mapActions([
      "loadingOpen",
      "loadingStop",
      "loadingHide",
    ]),
    go(page) {
      this.$router.push(page);
    },
    async init(){
      await this.initFirstCategoryList();
    },
    async initFirstCategoryList() {
      this.loadingOpen();
      var response = await getProductCategoryList(0)
      this.loadingStop();
      if (response.head.code == '00') {
        this.productFirstCategoryList = response.body.get_product_category_model_list;
        this.initSecondCategoryList();
      }
    },
    async initSecondCategoryList() {
      this.loadingOpen();
      var arr = []
      for(let i of this.productFirstCategoryList){
        const currentFirstCategory = i
        const response = await getProductCategoryList(currentFirstCategory.id)
        this.loadingStop();
        if (response.head.code == '00') {
          arr = [...arr,...response.body.get_product_category_model_list]
        }
      }
      this.productSecondCategoryList = arr;
    }
  },

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.menu {
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  box-sizing: border-box;
  align-items: center;
  justify-content: flex-start;
  font-size: 16px;
  font-weight: 500;
}
.menu-all {
  position: relative;
  z-index: 99;
}
.menu-all-ul {
  position: absolute;
  top: 40px;
  left: 0;
  z-index: 3;
  width: 100%;
  max-height: 0px;
  overflow: hidden;
  transition: all 0.4s;
  
  ul {
    list-style: none;
    margin: 0;
    padding: 0;
    li {
      height: 40px;
      line-height: 40px;
      color: #fff;
      text-align: center;
      background: #f7575e;
      width: 200px;
      cursor: pointer;
    }
    li:hover {
      background: $redColor;
    }
  }
}
/* 滾動條 */
::-webkit-scrollbar {
  width: 7px;
  height: 7px;
  background-color: #f7575e;
}

/*定义滚动条轨道 内阴影+圆角*/
::-webkit-scrollbar-track {
  border-radius: 10px;
  background-color: transparent;
}

/*定义滑块 内阴影+圆角*/
::-webkit-scrollbar-thumb {
  border-radius: 10px;
  background-color:#fff;
}
.menu-all-list {
  margin: 0 20px;
  height: 40px;
  line-height: 40px;
  color: #000;
  cursor: pointer;
  font-weight: bold;
}
.menu-all-list.active {
  color: $redColor;
}
.menu-all-list:hover {
  color: $redColor;
}
.menu-all-top {
  width: 200px;
  text-align: center;
  height: 40px;
  line-height: 40px;
  background: $redColor;
  color: #fff;
}
.menu-all:hover .menu-all-ul {
  max-height: 440px;
  overflow-y: auto;
}
</style>

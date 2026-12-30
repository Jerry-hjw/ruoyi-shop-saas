<template>
  <div>
    <!-- <div class="banner-top">
      <img src="~@/assets/demo/banner1.png" alt="" >
    </div> -->
    <HeaderTop />
    <div class="white">
      <div class="header-home flexContainer flexBetween">
        <div class="header-home-logo">
          <img src="~@/assets/logo/logo_index.png" alt="" @click="go('/')">
        </div>
        <div class="header-home-right flexContainer flexCenter">
          <div class="header-home-search flexContainer flexCenter">
            <img src="~@/assets/icons/search.png" alt="" > 
            <input type="text" v-model="search" placeholder="请输入搜索关键词"> <span class="header-home-search-btn" @click="goSearch">搜索</span>
          </div>
          <div class="header-home-cart-btn flexContainer flexCenter" @click="go('/cart')">
            <img src="~@/assets/icons/cart.png" alt="">购物车
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import getUrlKey from '@/utils/getUrlKey'
import HeaderTop from "@/components/headerTop";
export default {
  name: 'HeadM',
  props: [],
  components: {
    HeaderTop
  },
  computed: {
  },
  data() {
    return {
      search:null
    }
  },
  watch: {
    $route(to,from) {
      if(to.name != 'Search'){
        this.search = ''
      }
    }
  },
  async mounted() {
    this.search = this.$route.query.keyword
  },
  methods: {
    go(page) {
      this.$router.push(page);
    },
    goSearch(){      
      if(this.search){
        // this.$router.push('/search',{ query: { ...this.$route.query, keyword: this.search } });
        this.go(`/search?keyword=`+encodeURIComponent(this.search))
      }else{
        // this.$router.push('/search',{ query: { ...this.$route.query} });
        this.go(`/search`)
      }
    }
  },

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.banner-top {
  width: 100%;
  height: 80px;
  img {
    width: 100%;
    height: 80px;
    object-fit: fill;
  }
}
.header-home {
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 10px;
  box-sizing: border-box;
}
.header-home-logo {
  height: 73px;
  img {
    height: 73px;
    cursor: pointer;
  }
}
.header-home-right {
}
.header-home-search {
  border: 2px solid $redColor;
  border-radius: 20px;
  padding: 0 0 0 10px;
  overflow: hidden;
  margin-right: 20px;
  margin-top: -5px;
  input {
    width: 185px;
    border: none;
    height: 30px;
    line-height: 30px;
    outline: none;
    padding: 0 10px;
  }
  .header-home-search-btn {
    display: inline-block;
    padding: 0 10px 0 20px;
    background: $redColor;
    line-height: 30px;
    color: #fff;
    letter-spacing: 10px;
    font-size: 14px;
    cursor: pointer;
  }
}
.header-home-cart-btn {
  border: 2px solid $redColor;
  border-radius: 20px;
  padding: 0 10px;
  overflow: hidden;
  height: 34px;
  line-height: 34px;
  color: $redColor;
  cursor: pointer;
  font-weight: bold;
  img {
    margin-right: 10px;
  }
}
</style>

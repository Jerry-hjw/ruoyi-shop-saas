<template>
  <div class="layout allBrand">
    <div class="allBrand_title">
      <div class="left">
        品牌列表
      </div>
      <div class="allBrand_search">
        <input type="text" v-model="searchValue" placeholder="请输入品牌名称...">
        <div class="btn" @click="getBrandList"></div>
      </div>
    </div>
    <div class="allBrand_top">
      <span v-for="item in letter" @click="setLetter(item)" :class="item == letterSelect?'active':''">{{item}}</span>
    </div>
    <h1 class="allBrand_h1" v-if="letterSelect">
      {{letterSelect}}
    </h1>
    <div class="allBrand_ul" v-if="brandList.length">
      <div class="allBrand_li" v-for="i in brandList" :key="i.id" @click="go('/brand/'+i.id)">
        <el-image :src="i.logo | getImg" fit="contain" >
          <div slot="error" class="image-slot">
            <img src="~@/assets/icons/noPicture.png" alt="" >
          </div>
        </el-image>
        <p class="p1">{{i.name}}</p>
        <p class="p2">在售商品 <span class="span">{{i.product_count}}</span> 个</p>
      </div>
    </div>
    <el-empty :image-size="150" description="暂无品牌" v-else></el-empty>
  </div>
</template>

<script>
import {getBrandList} from "@/api/shop/brand"
import { mapState, mapActions, store } from "vuex";

export default {
  name: 'allBrand',
  props: [],
  components: {
  },
  computed: {
  },
  data() {
    return {
      letter: ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z'],
      brandList:[],
      searchValue:null,
      letterSelect:null
    }
  },
  async mounted() {
    this.init()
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
      this.getBrandList();
    },
    async getBrandList(){
      this.loadingOpen();
      const params = {
        brand_name: this.searchValue,
        first_letter: this.letterSelect
      };
      var response = await getBrandList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.brandList = response.body.get_brand_list || [];
      }
    },
    setLetter(key){
      if(key == this.letterSelect){
        this.letterSelect = null
      }else{
        this.letterSelect = key 
      }
      this.init()
    }
  },
  
}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.allBrand{
  padding-top: 30px;
  padding-bottom: 60px;
  min-height: 500px;
  .allBrand_title{
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    .left{
      font-size: 18px;
      color: #000;
    }
    .allBrand_search{
      display: flex;
      input{
        line-height: 35px;
        height: 35px;
        border: 1px solid #ddd;
        border-right: 0px;
        border-radius: 5px 0 0 5px;
        padding-left: 10px;
        padding-right: 10px;
      }
      .btn{
        height: 35px;
        width: 35px;
        border-radius: 0px 5px 5px 0px;
        background-color: $redColor;
        background-image: url(~@/assets/icons/icon_search2.png);
        display: inline-block;
        background-size: 50% auto;
        background-position: center;
        background-repeat: no-repeat;
        cursor: pointer;
      }
    }
    
  }
  .allBrand_top{
    border: 2px solid $redColor;
    display: flex;
    justify-content: space-evenly;
    span{
      cursor: pointer;
      line-height: 40px;
    }
    span:hover,
    span.active{
      color: $redColor;
    }
  }
  .allBrand_h1{
    font-size: 22px;
    color: #000;
    margin-top: 20px;
  }
  .allBrand_ul{
    
    margin-top: 20px;
    display: grid;
    grid-template-columns: repeat(7, 1fr);
    grid-row-gap: 15px;
    grid-column-gap: 15px;
    margin-bottom: 10px;
    .allBrand_li{
      background: #fff;
      width: 100%;
      text-align: center;
      cursor: pointer;
      transition: all .2s linear;
      padding: 5px;
      padding-bottom: 15px;
      .el-image{
        width: 140px;
        height: 140px;
        background: #fff;
        margin-bottom: 5px;
        img{
          width: 100%;
          height: 100%;
        }
      }
      .img{
        position: relative;
        width: 100%;
        height: 0px;
        padding-bottom: 100%;
        background: #ddd;
        margin-bottom: 5px;
        img{
          position: absolute;
          left: 0;
          top: 0;
          width: 100%;
          height: 100%;
          display: block;
        }
      }
      
      .p1{
        font-size: 14px;
        color:#000;
        margin-bottom: 5px;
      }
      .p2{
        font-size: 12px;
        color: #999;
        .span{
          color:$redColor;
          margin: 0 5px;
        }
      }
    }
    .allBrand_li:hover{
      transform: translate3d(0,-2px,0);
      box-shadow: 0 15px 30px rgb(0 0 0 / 10%)
    }
  }
}

</style>

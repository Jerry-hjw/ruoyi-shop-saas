<template>
  <div class="allContainerButton">
    <van-nav-bar
      class="header"
      title="品牌列表"
      left-text="" left-arrow @click-left="back"
    />
    <div class="brand_top">
      <div class="brand_search">
        <van-search
          v-model="searchValue"
          show-action
          placeholder="请输入品牌名称"
          @search="onSearch"
        >
          <template #action>
            <div @click="onSearch">搜索</div>
          </template>
        </van-search>
      </div>
      <div class="brand_letter_sort">
        <ul>
          <li :class="item==letterSelect?'active':''" v-for="item in letter" :key="item" @click="updateLetter(item)">
            {{item}}
          </li>
        </ul>
      </div>
    </div>

    <div class="brand_content">
      <van-empty v-if="brandList.length<=0" description="暂无品牌" />
      <van-grid v-else :gutter="10" :column-num="3">
        <van-grid-item
          v-for="obj in brandList"
          :key="obj.id"
          @click="toBrandDetail(obj.id)"
          center="false"
        >
          <div class="img">
            <img :src="getImgUrl(obj.logo)" alt="">
          </div>
          <p>
            {{obj.name}}<span class="span">{{obj.product_count}}</span>款商品
          </p>
        </van-grid-item>
      </van-grid>
    </div>
    <Tabbar/>
  </div>
</template>

<script>
  import tabbar from "@/layouts/tabbar"
  import {getImgUrl} from "@/api/api";
  import {getBrandList} from "@/api/shop/brand"
  import {getCurrency} from "@/api/api"

  export default {
    name: 'allBrand',
    mixins: [],
    components: {
      Tabbar: tabbar
    },
    props: {},
    data() {
      return {
        brandList: [],
        letter: ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z'],
        letterSelect: '',
        searchValue: null
      }
    },
    computed: {},

    watch: {},

    activated() {
      if (!this.$route.meta.isUseCache) {
        this.init()
      }
    },

    created() {
      this.init()
    },

    beforeRouteLeave (to, from, next) {
      if (to.name === 'brand') {
        to.meta.isUseCache = false;
      }
      if (to.name === 'classification') {
        to.meta.isUseCache = true;
      }
      next();
    },

    mounted() {
    },

    destroyed() {
    },

    methods: {
      init(){
        this.searchValue = null;
        this.letterSelect = '';
        this.getBrandList();
      },
     getCurrencyType(){
        return getCurrency();
      },
      getBrandList() {
        const params = {
          "brand_name": this.searchValue,
          "first_letter": this.letterSelect
        };
        getBrandList(params).then(response => {
          this.brandList = response.data.body.get_brand_list;
          console.log('this.brandList', this.brandList)
        });
      },
      back() {
        this.$router.back()
      },
      toBrandDetail(brandId) {
        // this.$router.push({path: '/productDetails/' + obj.warehouse_type + '/' + obj.id});
        this.$router.push({path: '/brand/' + brandId});
      },
      updateLetter(val) {
        if (val === this.letterSelect) {
          this.letterSelect = '';
        } else {
          this.letterSelect = val;
        }
        this.getBrandList();
      },
      onSearch() {
        this.getBrandList();
      },
      getImgUrl(name) {
        return getImgUrl() + name;
      },
    },
  };
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
  @import url("~@/mytheme");

  .brand_top {
    background: #fff;
    text-align: center;
    padding-top: 45px;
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

  .brand_letter_sort {
    margin-bottom: 5px;
    background: @red-color;
    padding: 0px 10px 5px;
  }

  .brand_letter_sort li {
    display: inline-block;
    width: 20px;
    text-align: center;
    color: #ffa3a3;
    font-size: 12px;
    margin-bottom: 3px;
  }

  .brand_letter_sort li.active {
    color: #fff
  }

  .brand_content {
    height: calc(100vh - 190px);
    overflow: auto;

    .h1 {
      font-size: 15px;
      margin-bottom: 5px;
      padding: 0 10px;
    }

    .van-grid {
      margin-bottom: 20px;

      .van-grid-item {
        /deep/ .van-grid-item__content {
          background: transparent;
        }

        .img {
          overflow: hidden;
          margin-bottom: 5px;
          position: relative;
          width: 100%;
          height: 0px;
          padding-bottom: calc(100% - 2px);
          border: 1px solid #dddddd;
          background: #fff;

          img {
            position: absolute;
            left: 0;
            top: 0;
            width: 100%;
            height: 100%;
            object-fit: contain;
          }
        }

        p {
          color: #333;
          font-size: 11px;
          word-break: break-all;
          text-align: center;
        }

        .span {
          display: inline-block;
          color: @red-color;
          margin: 0 2px;
        }

      }

      /deep/ .van-grid-item__content {
        padding: 0px;
        justify-content: initial;
      }

      /deep/ .van-grid-item__content--surround::after {
        border: 0px;
      }
    }
  }
</style>


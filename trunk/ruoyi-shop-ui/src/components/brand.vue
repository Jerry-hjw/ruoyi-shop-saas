<template>
  <div class="brand">
    <div class="brand_top">
      <div class="brand_back" @click="back"></div>
      <img :src="getImgUrl(brand.pic)" alt="">
    </div>
    <van-sticky>
      <van-nav-bar
        class="brand_header"
        :title="brand.name"
        left-text="" left-arrow @click-left="back"
      />
    </van-sticky>
    <div class="brand_main">
      <div class="brand_main_title">
        <div class="img">
          <img :src="getImgUrl(brand.logo)" alt="">
        </div>
        <div>
          <p class="p1">{{ brand.name }}</p>
          <p class="p2">在售商品 {{ brand.product_count }} 个</p>
        </div>
      </div>
      <div class="brand_main_div">
        <div class="brand_main_hot">
          <h1 class="h1">热卖商品</h1>
          <ShopListTypeOne :shopList="brandHotSaleProductList"/>
        </div>
        <search-product
          ref="search_product_ref"
          :current-scroll-top="scrollTop.use"
          :key="timer"
          :is-not-need-brand-filter="true"
          :is-not-need-head-title="true"
          :brand-id="brand.id"
          :refreshSwitch="false"
          :is-all-search="false"
          :is-show-category="false"
        />
      </div>
    </div>
  </div>
</template>

<script>
import SearchProduct from "@/components/searchProduct"
import {getSearchProductList} from "@/api/shop/searchProduct"
import {getBrandDetail} from "@/api/shop/brand"
import ShopListTypeOne from "@/layouts/shopListTypeOne"
import {getImgUrl,getCurrency } from "@/api/api";

export default {
  name: 'brand',
  mixins: [],
  components: {
    ShopListTypeOne,
    SearchProduct
  },
  props: {},
  data() {
    return {
      brandHotSaleProductList: [],
      brand: {
        id: [],
        name: null,
        pic: null,
        logo: null,
      },
      sortType: 1, // 1=综合 2=销售 3=新品 4=价格
      priceRanking: null, // 价格排序 1=升序 2=降序
      searchValue: null,
      listStyle: 0,
      timer: new Date().getTime(),
      scrollTop: {
        use: 0,
        save: 0,
        cache: 0
      },
    }
  },
  computed: {},

  watch: {
  },

  created() {
  },

  activated() {
    if (!this.$route.meta.isUseCache) {
      this.brand.id = [this.$route.params.id];
      this.initBrandDetail();
      this.initBrandHotSaleProductList();
      this.timer = new Date().getTime();
    } else {
      this.setUseScrollTop();
    }
  },

  beforeRouteLeave(to, from, next) {
    if (to.name === 'allBrand' || to.name === 'index') {
      to.meta.isUseCache = true;
    }
    if (to.name === 'productDetails' || to.name === 'productDetailsActivity' || to.name === 'productDetailsSeckill') {
      to.meta.isUseCache = false;
      this.initScrollTop(this.$refs.search_product_ref.getCurrentScrollTop());
    }
    next();
  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    initScrollTop(value) {
      this.scrollTop.save = value;
    },
    setUseScrollTop() {
      this.scrollTop.use = --this.scrollTop.save; // -- ：确保 use 有变化，用于触发 子组件的 watch
      if (this.scrollTop.use === this.scrollTop.cache) {
        ++this.scrollTop.use; // ++ ：确保 use 有变化，用于触发 子组件的 watch
      }
      this.scrollTop.cache = this.scrollTop.use;
    },
    initBrandHotSaleProductList() {
      const params = {
        "brand_id": this.brand.id,
        "current_page": 1,
        "page_size": 3,
        "sort_by_sales": true,
      };
      getSearchProductList(params).then(response => {
        this.brandHotSaleProductList = response.data.body.product_model_list;
      });
    },
    initBrandDetail() {
      const params = {
        "id": this.brand.id[0]
      };
      getBrandDetail(params).then(response => {
        this.brand.name = response.data.body.name;
        this.brand.pic = response.data.body.pic;
        this.brand.logo = response.data.body.logo;
        this.brand.product_count = response.data.body.product_count
      });
    },
    back() {
      this.$router.back()
    },
    updateSortType(index) {
      this.sortType = index
      if (index == 4) {
        if (this.priceRanking == '1') {
          this.priceRanking = 2
        } else {
          this.priceRanking = 1
        }
      } else {
        this.priceRanking = null
      }
    },
    onSearch() {

    },
    updateListStyle() {
      if (this.listStyle) {
        this.listStyle = 0
      } else {
        this.listStyle = 1
      }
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

.brand {
  .brand_top {
    position: relative;
    z-index: 1;

    img {
      width: 100%;

    }

    .brand_back {
      // width: 20px;
      // height: 20px;
      top: 10px;
      left: 10px;
      background: url('~@/assets/icon/icon_left2.png');
      position: absolute;
      background-size: contain;
      background-repeat: no-repeat;
      background-position: center center;
      width: 30px;
      height: 30px;
      background-position: left 10px center;
      background-size: 30% auto;
      background-color: rgba(0,0,0,.5);
      border-radius: 50%;
    }
  }

  .brand_main {
    position: relative;
    z-index: 2;
    margin-top: -30px;

    .brand_main_title {
      background: #fff;
      border-radius: 30px 30px 0 0;
      display: flex;
      align-items: flex-end;

      .img {
        width: 80px;
        height: 80px;
        margin-left: 15px;
        margin-top: -30px;
        border-radius: 10px;
        margin-right: 10px;
        overflow: hidden;
        box-shadow: 0px 0px 5px 0px rgba(0, 0, 0, 0.3);

        img {
          display: block;
          width: 100%;
          height: 100%;
          object-fit: cover;
        }
      }

      .p1 {
        font-size: 16px;
        margin-bottom: 3px;
      }

      .p2 {
        font-size: 12px;
        color: #999;
      }
    }

    .brand_main_div {
      // padding: 15px 0;
      .h1 {
        font-size: 15px;
        margin-bottom: 10px;
      }

      .brand_main_hot {
        background: #fff;
        padding: 15px;
        margin-bottom: 15px;
      }

      .brand_shopList {
        padding: 10px 15px;
        background: #fff;
      }

      .brand_sticky {
        margin-bottom: 1px;
      }
    }
  }
}

.search_content {
  position: relative;
  /*border-top: 1px solid #eee*/
}

.search_condition {
  height: 40px;
  background: #fff;
  display: flex;
  justify-content: space-around;
  width: 100%;
  line-height: 40px;
  height: 40px;
  font-size: 14px;
}

.search_condition i {
  width: 10px;
  height: 10px;
  display: inline-block;
  vertical-align: middle;
  margin-left: 5px;
  background: url('~@/assets/icon/icon_open1.png');
  background-position: center center;
  background-repeat: no-repeat;
  background-size: contain;
}

.search_condition .active, .search_condition .up, .search_condition .down {
  color: @red-color
}

.search_condition .up i {
  background-image: url('~@/assets/icon/icon_open2.png');
}

.search_condition .down i {
  background-image: url('~@/assets/icon/icon_open3.png');
}

.search_condition .active i {
  background-image: url('~@/assets/icon/icon_open2.png');
}



.van-search {
  // margin-bottom: 10px;
}

/deep/ .brand_header {
  display: none;
}

.van-sticky--fixed {
  .van-search {
    box-shadow: 1px 2px 3px 0px #ddd;
  }

  .brand_header {
    display: flex;
  }
}
</style>


<template>
  <div>
    <search-product
      ref="search_product_ref"
      :current-scroll-top="scrollTop.use"
      :key="timer"
      :is-all-search="isAllSearch"
      :title="title"
      :warehouse-type="warehouseType"
      :search-value="searchValue"
      :is-show-category="true"
    />

    <!-- <GoHome /> -->
  </div>
</template>

<script>
import {getCurrency} from "@/api/api"
import SearchProduct from "@/components/searchProduct"
import GoHome from "@/components/goHome"

export default {
  name: 'warehouse',
  mixins: [],
  components: {
    SearchProduct,
    GoHome
  },
  props: {},
  data() {
    return {
      searchValue: null,
      title: '',
      warehouseType: null,
      isAllSearch: false,
      timer: new Date().getTime(),
      scrollTop: {
        use: 0,
        save: 0,
        cache: 0
      }
    }
  },
  computed: {},

  watch: {},

  beforeRouteLeave(to, from, next) {
    if (to.name === 'productDetails' || to.name === 'productDetailsActivity' || to.name === 'productDetailsSeckill') {
      to.meta.isUseCache = false;
      this.initScrollTop(this.$refs.search_product_ref.getCurrentScrollTop());
    }
    if (to.name === 'index') {
      to.meta.isUseCache = true;
    }
    next();
  },

  activated() {
    if (!this.$route.meta.isUseCache) {
      const pageType = this.$route.query.type;
      this.pageType = pageType;
      // 仓库类型
      if (pageType && pageType === '1') {
        this.title = '国内仓';  // 国内仓
        this.warehouseType = [1];
      } else if (pageType && pageType === '2') {
        this.title = '保税仓';  // 保税仓
        this.warehouseType = [0];
      } else if (pageType && pageType === '3') {
        this.title = '海外仓';   // 海外仓
        this.warehouseType = [2];
      } else if (pageType && pageType === '4') {
        this.title = '新加坡仓';   // 新加坡仓
        this.warehouseType = [2];
      }
      console.log("this.$route.params.searchValue:" + this.$route.params.searchValue);
      this.searchValue = this.$route.params.searchValue || null;
      this.isAllSearch = this.$route.params.isAllSearch === true;

      this.timer = new Date().getTime();
    } else {
      this.setUseScrollTop();
    }
  },

  created() {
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
    back() {
      this.$router.back();
    },
    go(page) {
      this.$router.push(page);
    },
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");

.searchNavBar {
  /deep/ .van-nav-bar__text {
    color: #fff;
  }

  /deep/ .van-nav-bar__title {
    max-width: calc(100% - 110px);
    width: 100%;
  }

  /deep/ .van-search {
    padding: 0;
    border: 1px solid @red-color;
    border-radius: 20px;
    overflow: hidden;

    .van-cell {
      padding: 3px 8px 3px 0px;
    }

    /deep/ .van-icon {
      color: @red-color;
      font-size: 20px;
      font-weight: bold;
    }
  }

  /deep/ .van-field__control {
    color: @red-color;
    font-size: 12px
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
  background: #000;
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

.search_condition2 {
  background: #fff;
  display: flex;
  justify-content: space-around;
  align-items: end;
  width: 100%;
  height: 40px;
  font-size: 14px;
  box-shadow: 1px 2px 3px 0px #ddd;
}

.search_condition2 span {
  background: #f5f5f5;
  color: #333;
  line-height: 30px;
  padding: 0 15px 0 20px;
  border-radius: 15px;
  border: 1px solid #f5f5f5;

  i {
    width: 10px;
    height: 10px;
    background: #000;
    display: inline-block;
    vertical-align: middle;
    margin-left: 3px;
    background: url('~@/assets/icon/icon_open1.png');
    background-position: center center;
    background-repeat: no-repeat;
    background-size: contain;
  }
}

.search_condition2 span i {
  width: 10px;
  height: 10px;
  background: #000;
  display: inline-block;
  vertical-align: middle;
  margin-left: 3px;
  background: url('~@/assets/icon/icon_open1.png');
  background-position: center center;
  background-repeat: no-repeat;
  background-size: contain;
}

.search_condition2 span.active {
  color: @red-color;
  border: 1px solid @red-color;
}

.search_condition2 span.active i {
  background-image: url('~@/assets/icon/icon_open3.png');
}

.search_condition2 span.up {
  color: @red-color;
  background: #f5f5f5;
}

.search_condition2 span.up i {
  background-image: url('~@/assets/icon/icon_open2.png');
}

.search_condition_main {
  position: absolute;
  left: 0px;
  top: 80px;
  background: #fff;
  width: 100%;
}

.search_condition_main_zm {
  position: absolute;
  top: 0px;
  height: 500vh;
  background: #000;
  width: 100%;
  opacity: 0.5;
  z-index: 1
}

.search_condition_main_div {
  border-bottom: 1px solid #eee;
  z-index: 1;
  position: relative;
  background: #fff
}

.search_condition_main_div .h1 {
  color: #222;
  font-size: 15px
}

.search_condition_year {
  padding: 10px;
  padding-top: 0px;
}

.search_condition_year .h1 {
  color: #222;
  font-size: 15px
}

.search_condition_label {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  max-height: 40vh;
    overflow: auto;
}

.search_condition_label span {
  color: #222;
  font-size: 12px;
  width: 48%;
  line-height: 35px;
  border-bottom: 1px solid #fff;
  margin-right: 2%;;
  text-indent: 5px;
}

.search_condition_label span.active {
  color: @red-color;
  border-bottom: 1px solid @red-color;
  background: #fff;
  background-image: url('~@/assets/icon/icon_success_red.png');
  background-repeat: no-repeat;
  background-position: center right 5px;
  background-size: auto 25%;
}

.search_condition_originalPlace, .search_condition_type {
  padding: 10px;
  padding-top: 0px;
}

.search_condition_year .h1,
.search_condition_type .h1 {
  color: #222;
  font-size: 15px
}

.search_condition_btn {
  display: flex;
  padding: 10px;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  position: relative;
  z-index: 1

}

.search_condition_btn .btn {
  border-radius: 5px;
  border: 1px solid @red-color;
  color: @red-color;
  display: inline-block;
  height: 40px;
  line-height: 40px;
  flex: 1;
  text-align: center;
  font-size: 14px
}

.search_condition_btn .confirm {
  flex: 2.5;
  background: @red-color;
  color: #fff;
  margin-left: 10px
}

.warehouse_main {
  padding: 15px;
  height: calc(100vh - 126px);
  overflow: auto;
}

.tag_list {
  display: flex;
  flex-wrap: wrap;
  margin-bottom: 10px;

  span {
    color: #fff;
    background: @red-color;
    font-size: 12px;
    padding: 2px 10px;
    border-radius: 15px;
    margin-right: 5px;
    margin-bottom: 3px;
  }
}

</style>


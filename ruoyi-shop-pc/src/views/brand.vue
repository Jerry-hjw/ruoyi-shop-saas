<template>
  <div class="brand" v-if="brandDetail">
    <!-- <img class="banner_img" :src="brandDetail.pic+'1' | getImg" alt=""> -->
    <el-image :src="brandDetail.pc_pic | getImg" class="banner_img">
      <div slot="error" class="image-slot">
        <img src="~@/assets/icons/noPicture_home_banner.png" alt="" >
      </div>
    </el-image>
    <div class="layout">
      <div class="brand_title">
        <div class="img">
          <!-- <img :src="brandDetail.logo | getImg" alt=""> -->
          <el-image :src="brandDetail.logo | getImg" fit="contain">
            <div slot="error" class="image-slot" >
              <img src="~@/assets/icons/noPicture.png" alt="" >
            </div>
          </el-image>
        </div>
        <div>
          <p class="p1">{{brandDetail.name}}</p>
          <p class="p2">在售商品 {{brandDetail.product_count}} 个</p>
        </div>
      </div>
      <h1 class="h1">热卖商品</h1>
      <ShopListTypeOne
        :data="brandHotSaleProductList"
        :layoutList="5"
      />
      <h1 class="h2">所有商品</h1>
      <ShopListTypeOne
        :data="brandProductList"
        :layoutList="5"
      />
      <el-pagination
        background
        layout="prev, pager, next"
        :current-page.sync="page.currentPage"
        :page-size="page.pageSize"
        :total="page.total"
        @current-change="initBrandProductList"
        v-show="page.total > page.pageSize"
        >
      </el-pagination>
    </div>
  </div>
</template>

<script>
import {getProductCategoryList} from "@/api/shop/classification"
import {getSearchProductList} from "@/api/shop/searchProduct"
import {getBrandDetail} from "@/api/shop/brand"

import ShopListTypeOne from "@/components/shopListTypeOne";
import { mapState, mapActions, store } from "vuex";
export default {
  name: 'brand',
  props: [],
  components: {
    ShopListTypeOne
  },
  computed: {
  },
  data() {
    return {
      brandId:null,
      brandHotSaleProductList:[],
      brandDetail:{},
      brandProductList:[],
      page:{
        currentPage: 1,
        pageSize:20,
        total:0
      },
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
    go(page) {
      this.$router.push(page);
    },
    async init(){
      // this.initSecondCategoryList();
      this.brandId = this.$route.params.id
      this.initBrandDetail()
      this.initBrandHotSaleProductList()
      this.initBrandProductList()
    },
    async initSecondCategoryList() {
      this.loadingOpen();
      const currentFirstCategory = this.productFirstCategoryList[this.activeKey];
      var response = await getProductCategoryList(currentFirstCategory.id)
      this.loadingStop();
      if (response.head.code == '00') {
        this.productSecondCategoryList = response.body.get_product_category_model_list;
      }
    },
    async initBrandDetail() {
      this.loadingOpen();
      const params = {
        "id": this.brandId
      };
      var response = await getBrandDetail(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.brandDetail = response.body
      }
    },
    async initBrandHotSaleProductList(){
      const params = {
        "brand_id": [this.brandId],
        "current_page": 1,
        "page_size": 10,
        "sort_by_sales": true,
      };
      getSearchProductList(params).then(response => {
        this.brandHotSaleProductList = response.body.product_model_list;
      });
    },
    async initBrandProductList(){
      this.loadingOpen();
      const params = {
        current_page: this.page.currentPage,
        page_size: this.page.pageSize,
        // "max_price": this.queryParams.maxPrice || null,
        // "min_price": this.queryParams.minPrice || null,
        // "warehouse_type": this.queryParams.warehouseType, // 数组
        // "sort_by_create_time_desc": this.queryParams.isSortByCreateTimeDesc, // 新品排序
        // "sort_by_price_asc": this.queryParams.isSortByPriceAsc, //价格排序
        // "sort_by_sales_desc": this.queryParams.isSortBySalesDesc,  // 销量排序
        // "sort_by_comprehensive": this.queryParams.isSortByComprehensive,//综合排序
        // "search_value": this.queryParams.serachKeyword,
        is_click_search:true,
        sort_by_comprehensive: true,
        brand_id: [this.brandId], // 数组
        // "category_id": this.queryParams.categoryId,

        // // "is_click_search": this.queryParams.isClickSearch,
        // "dynamic_search_model_one": {
        //   'product_attribute_id': this.dynamicSearchObjectArray[0] && this.dynamicSearchObjectArray[0].product_attribute_category_id || null,
        //   'dynamic_search_value_array': this.queryParams.dynamicSearchValueArrayOne,
        // },
        // "dynamic_search_model_two": {
        //   'product_attribute_id': this.dynamicSearchObjectArray[1] && this.dynamicSearchObjectArray[1].product_attribute_category_id || null,
        //   'dynamic_search_value_array': this.queryParams.dynamicSearchValueArrayTwo,
        // },
        // "dynamic_search_model_three": {
        //   'product_attribute_id': this.dynamicSearchObjectArray[2] && this.dynamicSearchObjectArray[2].product_attribute_category_id || null,
        //   'dynamic_search_value_array': this.queryParams.dynamicSearchValueArrayThree,
        // },
      };
      var response = await getSearchProductList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.brandProductList = response.body.product_model_list;
        this.page.total = response.body.total;
      }
    }
  },

}
</script>

<style lang="scss" scoped>
.brand::v-deep{
  margin: 0 auto 30px;
  .banner_img{
    margin-top: -2px;
    width: 100%;
    display: block;
    max-height: 350px;
    min-height: 250px;
    height: 100%;
    position: relative;
    box-shadow: 0px 0px 10px #dedede;;
    img{
      position: absolute;
      left: 0;
      top: 0;
      object-fit: cover;
      width: 100%;
      height: 100%;
    }
  }
  .h1,
  .h2{
    display: flex;
    align-items: center;
    font-size: 22px;
    color: #000;
    margin-bottom: 20px;
    justify-content: center;
  }
  .h2{
    margin-top: 50px;
  }
  .brand_title{
    display: flex;
    align-items: flex-end;
    .img{
      z-index: 1;
      width: 130px;
      height: 130px;
      margin-left: 15px;
      margin-top: -60px;
      border-radius: 10px;
      margin-right: 15px;
      overflow: hidden;
      box-shadow: 0 0 5px 0 rgb(0 0 0 / 30%);
      background: #fff;
      .el-image{
        width: 100%;
        height: 100%;
      }
      img{
        display: block;
        width: 100%;
        height: 100%;
        object-fit: cover
      }
    }
    .p1{
      font-size: 20px;
      font-weight: bold;
      color: #000;
      margin-bottom: 5px;
    }
    .p2{
      font-size: 15px;
      color: #999;
      margin-bottom: 15px;
    }
  }

}

</style>

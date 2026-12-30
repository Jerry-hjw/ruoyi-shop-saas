<template>
  <div class="search layout">
    <div class="search_title">
      全部结果 > <template v-if="queryParams.serachKeyword">“{{queryParams.serachKeyword}}” </template>共 <span>{{queryParams.total}}</span> 个商品
    </div>
    <div class="search_condition1">
      <table cellspacing="0" cellpadding="0">
        <tbody>
          <!-- <tr>
            <td>其他属性</td>
            <td>
              <el-select class="search_condition_select" multiple filterable allow-create default-first-option v-model="searchFlavor" placeholder="口味">
                <el-option
                  v-for="item in searchFlavorList"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value">
                </el-option>
              </el-select>
              <el-select class="search_condition_select" multiple filterable allow-create default-first-option v-model="searchVarieties" placeholder="葡萄品种">
                <el-option
                  v-for="item in searchVarietiesList"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value">
                </el-option>
              </el-select>
              <el-select class="search_condition_select" multiple filterable allow-create default-first-option v-model="searchAlcoholContent" placeholder="酒精度">
                <el-option
                  v-for="item in searchAlcoholContentList"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value">
                </el-option>
              </el-select>
              <el-select class="search_condition_select" multiple filterable allow-create default-first-option v-model="searchNetContent" placeholder="净含量">
                <el-option
                  v-for="item in searchNetContentList"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value">
                </el-option>
              </el-select>
              <el-select class="search_condition_select" multiple filterable allow-create default-first-option v-model="searchPacking" placeholder="包装">
                <el-option
                  v-for="item in searchPackingList"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value">
                </el-option>
              </el-select>
            </td>
          </tr> -->
          <!-- {{productFirstCategoryList}} -->
          <!-- {{classifyData}} -->
          <tr v-for="(item,index) in productFirstCategoryList" :key="item.id">
            <td>{{item.name}}</td>
            <td>
              <ul class="search_condition_ul">
                <li :class="i.active?'active':''" v-for="i in classifyData[index]" :key="i.id" @click="clickSearch(i)" >{{i.name}}</li>
              </ul>
            </td>
          </tr>
          <tr v-for="(item) in dynamicSearchObjectArray" :key="item.id" >
            <td>{{item.name}}</td>
            <td>
              <ul class="search_condition_ul">
                <li :class="i.active?'active':''" v-for="i in item.search_list" @click="clickSearch(i)">{{i.name}}</li>
              </ul>
            </td>
          </tr>
          <!-- <tr>
            <td>品牌选择</td>
            <td>
              <ul class="search_condition_ul">
                <li :class="item.active?'active':''" v-for="item in brandData" :key="item.id" @click="clickSearch(item)">{{item.name}}</li>
              </ul>
            </td>
          </tr> -->
          <tr>
            <td>品牌选择</td>
            <td>
              <el-select 
                class="search_condition_select brand_select" 
                multiple 
                default-first-option  
                filterable 
                v-model="queryParams.brandId" 
                placeholder="品牌" 
                :noMatchText="'无相关品牌'"
                @visible-change="brandSelectChange"
                @remove-tag="getSearchProductList"
              >
                <el-option
                  v-for="item in brandData"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id">
                </el-option>
              </el-select>
            </td>
          </tr>
          <tr v-if="warehouseTypeName!=2">
            <td>仓库发货</td>
            <td>
              <ul class="search_condition_ul">
                <li v-for="item in warehouseData" :class="item.active?'active':''" @click="clickSearch(item)">{{ item.name }}</li>
              </ul>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <div class="search_condition2">
      <div class="li" :class="sortType === 1 ? 'active' : ''" @click="updateSortType(1)">
        综合
      </div>
      <div class="li" :class="queryParams.saleRanking ? queryParams.saleRanking === 1 ? 'up' : 'down' : ''" @click="updateSortType(2)">
        销量
        <i class="el-icon-caret-bottom"></i>
        <i class="el-icon-caret-top"></i>
      </div>
      <div class="li" :class="sortType === 3 ? 'active' : ''" @click="updateSortType(3)">
        新品
      </div>
      <div class="li" :class="queryParams.priceRanking ? queryParams.priceRanking === 1 ? 'up' : 'down' : ''" @click="updateSortType(4)">
        价格
        <i class="el-icon-caret-bottom"></i>
        <i class="el-icon-caret-top"></i>
      </div>
      <div class="li_last">
        <el-input v-model="queryParams.minPrice" placeholder="最低价" size="mini" @change="updatePrice(1)">
          <span slot="prefix" class="icon">
            {{getCurrency()=='HKD'?'$':'¥'}}
          </span>
        </el-input>
        <span class="span">-</span>
        <el-input v-model="queryParams.maxPrice" placeholder="最高价" size="mini" @change="updatePrice(2)">
          <span slot="prefix" class="icon">
            {{getCurrency()=='HKD'?'$':'¥'}}
          </span>
        </el-input>
      </div>
    </div>
    <ShopListTypeOne
      :data="productList"
      :layoutList="5"
    />
    <el-pagination
      background
      layout="prev, pager, next"
      :current-page.sync="queryParams.currentPage"
      :page-size="queryParams.pageSize"
      :total="queryParams.total"
      @current-change="changPage"
      v-show="queryParams.total > queryParams.pageSize"
      >
    </el-pagination>
  </div>
</template>

<script>
import {getCurrency, getShopType} from "@/api/api";
import {getSearchProductList, getNewProductList, getDynamicQueryObject} from "@/api/shop/searchProduct";
import {getBrandList, getDynamicBrandList} from "@/api/shop/brand";
import {getProductCategoryList} from "@/api/shop/classification"


import ShopListTypeOne from "@/components/shopListTypeOne";
import getUrlKey from '@/utils/getUrlKey'
import {WarehouseType} from "@/enums/productEnum"
import { mapState, mapActions, store } from "vuex";

export default {
  name: 'search',
  props: [],
  components: {
    ShopListTypeOne
  },
  computed: {
  },
  data() {
    return {
      productList:[],
      // searchFlavor:null,
      // searchFlavorList:[
      //   {
      //     value: '1',
      //     label: '甜味'
      //   },
      //   {
      //     value: '2',
      //     label: '青梅味'
      //   },
      //   {
      //     value: '3',
      //     label: '白桃味'
      //   },
      //   {
      //     value: '4',
      //     label: '荔枝味'
      //   },
      // ],
      // searchVarieties:null,
      // searchVarietiesList:[
      //   {
      //     value: '1',
      //     label: '赤霞珠（Cabernet Sauvignon）'
      //   },
      //   {
      //     value: '2',
      //     label: '梅洛（Merlot）'
      //   },
      //   {
      //     value: '3',
      //     label: '西拉/设拉子（Syrah/Shiraz）'
      //   },
      //   {
      //     value: '4',
      //     label: '黑皮诺（Pinot Noir）'
      //   },
      // ],
      // searchAlcoholContent:null,
      // searchAlcoholContentList:[
      //   {
      //     value: '1',
      //     label: '10度以下'
      //   },
      //   {
      //     value: '2',
      //     label: '50度及以上'
      //   },
      //   {
      //     value: '3',
      //     label: '10-19度'
      //   },
      //   {
      //     value: '4',
      //     label: '35度以下'
      //   },
      // ],
      // searchNetContent:null,
      // searchNetContentList:[
      //   {
      //     value: '1',
      //     label: '200mL以下'
      //   },
      //   {
      //     value: '2',
      //     label: '330mL以下'
      //   },
      //   {
      //     value: '3',
      //     label: '375mL以下'
      //   },
      //   {
      //     value: '4',
      //     label: '300-720ML'
      //   },
      // ],
      // searchPacking:null,
      // searchPackingList:[
      //   {
      //     value: '1',
      //     label: '袋装'
      //   },
      //   {
      //     value: '2',
      //     label: '罐装'
      //   },
      //   {
      //     value: '3',
      //     label: '瓶装'
      //   },
      //   {
      //     value: '4',
      //     label: '盒装'
      //   },
      // ],
      sortType: 1, // 1=综合 2=销售 3=新品 4=价格
      queryParams:{
        serachKeyword:null,
        categoryId:null,
        minPrice:null,
        maxPrice:null,
        isSortByComprehensive: true, 
        isSortByCreateTimeDesc: null,
        isSortByPriceAsc: null,
        isSortBySalesDesc: null,
        saleRanking:null, 
        priceRanking:null,
        dynamicSearchValueArrayOne: [],
        dynamicSearchValueArrayTwo: [],
        dynamicSearchValueArrayThree: [],
        currentPage: 1,
        pageSize:15,
        total:0
      },
      brandData:[],
      dynamicSearchObjectArray:[],
      productFirstCategoryList:[],
      classifyData:[],
      warehouseData:[],
      warehouseTypeName:null
    }
  },
  async mounted() {
    this.init()
  },
  watch: {
    $route(to,form){
      this.init()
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
      this.queryParams.serachKeyword = this.$route.query.keyword
      this.queryParams.categoryId = this.$route.query.id || []
      let warehouseTypeName = getShopType()
      if(warehouseTypeName == 'HK'){
        this.warehouseTypeName = 2
      }
      await this.initBrandData()
      await this.initDynamicQueryObject()
      await this.initClassifyData()
      await this.initSecondCategoryList()
      await this.getSearchProductList()
      this.getWarehouse()
    },
    async initBrandData(){
      this.loadingOpen();
      const params = {
        category_id: this.queryParams.categoryId.length?[this.queryParams.categoryId]:[],
        keywords:this.queryParams.serachKeyword
      };
      var response = await getDynamicBrandList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        for(let i of response.body.get_brand_list){
          i.active = false
        }
        this.brandData = response.body.get_brand_list;
      }
    },
    async initDynamicQueryObject(){
      this.loadingOpen();
      const params = {
        category_id: this.queryParams.categoryId.length?this.queryParams.categoryId : null,
        keywords:this.queryParams.serachKeyword
      };
      var response = await getDynamicQueryObject(params)
      this.loadingStop();
      if (response.head.code == '00') {
        const list = response.body.dynamic_query_object_model_list;
        if (list && list.length) {
          for(let i of list){
            // i.isShow = true;
            // i.productAttributeId = i.product_attribute_category_id
            // i.data = i.search_list
            // console.log(i.search_list)
            const list = []
            for(let item of i.search_list){
              list.push({name:item,active:false})
            }
            i.search_list = list
          }
          
          this.dynamicSearchObjectArray = list
        }
        // if (list && list.length) {
        //   for(let i of list){
        //     i.isShow = true;
        //     i.productAttributeId = i.product_attribute_category_id
        //     i.data = i.search_list
        //   }
        //   this.dynamicSearchObjectArray = list
        // }
        
      }
    },
    async initClassifyData(){
      this.loadingOpen();
      var response = await getProductCategoryList(0)
      this.loadingStop();
      if (response.head.code == '00') {
        this.productFirstCategoryList = response.body.get_product_category_model_list;
      }
    },
    async initSecondCategoryList(){
      var classifyData = []
      for(let i of this.productFirstCategoryList){
        const response = await getProductCategoryList(i.id);
        if (response.head.code == '00') {
          for(let item of response.body.get_product_category_model_list){
            if(item.id == this.queryParams.categoryId){
              item.active = true
            }
          }
          classifyData.push(response.body.get_product_category_model_list);
        }
      }
      this.classifyData = classifyData;
    },
    async getSearchProductList(){
      this.loadingOpen();
      this.setDynamicSearchValue()
      const params = {
        "current_page": this.queryParams.currentPage,
        "page_size": this.queryParams.pageSize,
        "max_price": this.queryParams.maxPrice || null,
        "min_price": this.queryParams.minPrice || null,
        "warehouse_type": this.queryParams.warehouseType, // 数组
        "sort_by_create_time_desc": this.queryParams.isSortByCreateTimeDesc, // 新品排序
        "sort_by_price_asc": this.queryParams.isSortByPriceAsc, //价格排序
        "sort_by_sales_desc": this.queryParams.isSortBySalesDesc,  // 销量排序
        "sort_by_comprehensive": this.queryParams.isSortByComprehensive,//综合排序
        "search_value": this.queryParams.serachKeyword,
        "brand_id": this.queryParams.brandId, // 数组
        "category_id": this.queryParams.categoryId,

        // "is_click_search": this.queryParams.isClickSearch,
        "dynamic_search_model_one": {
          'product_attribute_id': this.dynamicSearchObjectArray[0] && this.dynamicSearchObjectArray[0].product_attribute_category_id || null,
          'dynamic_search_value_array': this.queryParams.dynamicSearchValueArrayOne,
        },
        "dynamic_search_model_two": {
          'product_attribute_id': this.dynamicSearchObjectArray[1] && this.dynamicSearchObjectArray[1].product_attribute_category_id || null,
          'dynamic_search_value_array': this.queryParams.dynamicSearchValueArrayTwo,
        },
        "dynamic_search_model_three": {
          'product_attribute_id': this.dynamicSearchObjectArray[2] && this.dynamicSearchObjectArray[2].product_attribute_category_id || null,
          'dynamic_search_value_array': this.queryParams.dynamicSearchValueArrayThree,
        },
      };
      var response = await getSearchProductList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.productList = response.body.product_model_list;
        this.queryParams.total = response.body.total;
      }
    },
    setDynamicSearchValue(){
      const categoryId= []
      for(let i of this.classifyData){
        for(let item of i){
          if(item.active){
            categoryId.push(item.id)
          }
          
        }
      }
      const dynamicSearchValueArrayOne = []
      const dynamicSearchValueArrayTwo = []
      const dynamicSearchValueArrayThree = []
      for(let i in this.dynamicSearchObjectArray){
        for(let item of this.dynamicSearchObjectArray[i].search_list){
          if(item.active){
            if(i ==0){
              dynamicSearchValueArrayOne.push(item.name)
            }else if(i ==1){
              dynamicSearchValueArrayTwo.push(item.name)
            }else if(i ==2){
              dynamicSearchValueArrayThree.push(item.name)
            }
          }
        }
      }
      const warehouseType = []
      if(this.warehouseTypeName != 2){
        for(let i of this.warehouseData){
          if(i.active){
            warehouseType.push(i.code)
          }
        }
      }
      
      // const brandId = []
      // for(let i of this.brandData){
      //   if(i.active){
      //     brandId.push(i.id)
      //   }
      // }
      this.queryParams.categoryId = categoryId
      this.queryParams.dynamicSearchValueArrayOne = dynamicSearchValueArrayOne
      this.queryParams.dynamicSearchValueArrayTwo = dynamicSearchValueArrayTwo
      this.queryParams.dynamicSearchValueArrayThree = dynamicSearchValueArrayThree
      this.queryParams.warehouseType = warehouseType
      // this.queryParams.brandId = brandId

    },
    changPage(){
      this.getSearchProductList()

    },
    updateSortType(index) {
      this.sortType = index;

      // 初始化搜索條件
      this.resetQueryParams();

      // 综合
      if (index === 1) {
        this.queryParams.isSortByComprehensive = true;
      }

      // 销量
      if (index === 2) {
        if (this.queryParams.saleRanking === 2) {
          this.queryParams.saleRanking = 1; // up
          this.queryParams.isSortBySalesDesc = false;
        } else {
          this.queryParams.saleRanking = 2; // down
          this.queryParams.isSortBySalesDesc = true;
        }
      } else {
        this.queryParams.saleRanking = null
      }

      // 新品
      if (index === 3) {
        this.queryParams.isSortByCreateTimeDesc = true;
      }

      // 价格
      if (index === 4) {
        if (this.queryParams.priceRanking === 1) {
          this.queryParams.priceRanking = 2; // down
          this.queryParams.isSortByPriceAsc = false;
        } else {
          this.queryParams.priceRanking = 1; // up
          this.queryParams.isSortByPriceAsc = true;
        }
      } else {
        this.queryParams.priceRanking = null
      }
      this.getSearchProductList()
    },
    resetQueryParams() {
      this.queryParams.isSortByCreateTimeDesc = null;
      this.queryParams.isSortByPriceAsc = null;
      this.queryParams.isSortByComprehensive = null;
      this.queryParams.isSortBySalesDesc = null;
      // this.queryParams.currentPage = 1;
      // this.searchProductPullRefresh.totalList = [];
      // this.isSearchNewProduct = false;
      // this.queryParams.isClickSearch = false;
    },
    updatePrice(index){
      const min = this.queryParams.minPrice
      const max = this.queryParams.maxPrice
      var btn = true
      if(index == 1){
        if(min && max){
          if(Number(min)>Number(max)){
            this.queryParams.minPrice = null
            btn = false
          }
        }
      }else if(index == 2){
        if(max && min){
          if(Number(max)<Number(min)){
            this.queryParams.maxPrice = null
            btn = false
          }
        }
      }
      if(btn){
        this.getSearchProductList()
      }
    },
    clickSearch(i){
      i.active = !i.active
      this.getSearchProductList()
    },
    brandSelectChange(val){
      if(!val){
        this.getSearchProductList()
      }
      
    },
    getWarehouse(){
      var warehouseData = WarehouseType
      for(let i of warehouseData ){
        if(i.code == this.$route.params.warehouse){
          i.active = true
        }else{
          i.active = false
        }
        
      }
      this.warehouseData = warehouseData
    },
    getCurrency(){
      return getCurrency()
    },
  },
  
}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.search::v-deep{
  margin: 30px auto;
  .search_title{
    font-size: 15px;
    color: #999;
    letter-spacing: .5px;
    margin-bottom: 15px;
    span{
      color: $redColor;
      display: inline-block;
      margin: 0 5px;

    }
  }
  .search_condition1{
    margin-bottom: 15px;
    table{
      border: 1px solid #ddd;
      width: 100%;
      tr{
        td{
          border-top: 1px dashed #eee;
          background: #fff;
          padding: 12px 20px;
        }
        
        td:nth-child(1){
          background: #f8f8f8;
          width: 150px;
        }
      }
      tr:nth-child(1){
        td{
          border-top: 0px;
        }
      }
      .search_condition_ul{
        li{
          display: inline-block;
          margin-right: 20px;
          margin-bottom: 5px;
          cursor: pointer;
        }
        li:hover,
        li.active{
          color: $redColor;
        }
      }
    }
    .search_condition_select{
      margin-right: 10px;
      // margin-bottom: 10px;
    }
    .el-select .el-input.is-focus .el-input__inner{
      border-color: $redColor;
      
    }
    .brand_select{
      width:100%
    }
  }
  
  .search_condition2{
    display: flex;
    align-items: center;
    margin-bottom: 15px;
    .li,.li_last{
      border: 1px solid #ddd;
      color: #999;
      font-size: 14px;
      padding: 0px 25px;
      height: 45px;
      line-height: 45px;
      background: #fff;
      display: block;
      border-right: 0px;
      cursor: pointer;
      i{
        display: none;
      }
      .el-icon-caret-bottom{
        display: inline-block;
      }
    }
    .li.down{
      i{
        color: $redColor;
      }
    }
    .li.up{
      i{
        color: $redColor;
      }
      .el-icon-caret-bottom{
        display: none;
      }
      .el-icon-caret-top{
        display: inline-block;
      }
    }
    .li_last{
      flex:1;
      border-right:1px solid #ddd;
      cursor: initial;
      display: flex;
      align-items: center;
      padding: 0 10px;
      .el-input{
        display: flex;
        align-items: center;
        line-height: 30px;
        width: 90px;
      }
      .span{
        margin: 0 10px;
      }
    }
    .li.active,
    .li:hover,
    .li.down,
    .li.up{
      color: $redColor;
      border: 1px solid $redColor;
      border-right: 0px;
    }
    .li.active + div,
    .li:hover + div,
    .li.down + div,
    .li.up + div{
      border-left: 1px solid $redColor;
    }
    .li.active:nth-last-child(1),
    .li:nth-last-child(1):hover{
      border-right:1px solid $redColor
    }
  }
}
.el-select-dropdown.is-multiple .el-select-dropdown__item.selected{
  color: $redColor;
}
</style>

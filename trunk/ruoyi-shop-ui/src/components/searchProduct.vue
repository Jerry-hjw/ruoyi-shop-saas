<template>
  <van-sticky>
    <div v-if="isNotNeedHeadTitle === false">
      <van-nav-bar
        v-if="isAllSearch === false"
        :title="title"
        left-arrow
        @click-left="back"
      />
      <van-nav-bar
        v-if="isAllSearch === true || isAllSearch == null"
        class="searchNavBar"
        left-arrow
        @click-left="back"
        right-text="搜索"
        @click-right="handleSearch"
      >
        <template #title>
          <van-search v-model="queryParams.searchValue" placeholder="请输入搜索关键词"/>
        </template>
      </van-nav-bar>
    </div>
    <div class="search_content">
      <div class="search_content_top" v-show="!ifScroll">
        <!-- 第一行 -->
        <div class="search_condition">
          <span :class="sortType === 1 ? 'active' : ''" @click="updateSortType(1)">综合</span>
          <span :class="saleRanking ? saleRanking === 1 ? 'up' : 'down' : ''" @click="updateSortType(2)">销量<i></i></span>
          <span :class="sortType === 3 ? 'active' : ''" @click="updateSortType(3)">新品</span>
          <span :class="priceRanking ? priceRanking === 1 ? 'up' : 'down' : ''" @click="updateSortType(4)">价格<i></i></span>
          <div class="listStyle" :class="classType?'active':''" @click="updateClassType"><i></i></div>
        </div>

        <!-- 第二行 -->
        <div class="search_condition2">
          <span v-if="isShowCategory"
                data="search_condition_brand"
                :class="[searchType==7?'up':'',classifySelect.length>0?'active':'']"
                @click="search(7)">酒品分类 <i></i></span>
          <!-- 动态搜索条件 -->
          <span
            v-for="o in dynamicSearchObjectArray"
            v-show="o.isShow"
            :class="[searchType === o.searchIndex ? 'up' : '', o.originalSelect.length > 0 ? 'active' : '']"
            @click="search(o.searchIndex)"
          >{{ o.name }} <i></i></span>

          <!-- 品牌 -->
          <span v-if="isNotNeedBrandFilter === false"
                data="search_condition_brand"
                :class="[searchType==4?'up':'',brandSelect.length>0?'active':'']"
                @click="search(4)">品牌选择 <i></i></span>

          <!-- 仓库 -->
          <span
            v-if="(warehouseType === undefined && warehouseTypeName === 'CN') || (warehouseType === null && warehouseTypeName === 'CN')"
            data="search_condition_warehouse"
            :class="[searchType==5?'up':'',warehouseSelect.length>0?'active':'']"
            @click="search(5)">仓库发货 <i></i></span>
          <span
            data="search_condition_price"
            :class="[searchType==6?'up':'',minPriceSelect || maxPriceSelect?'active':'']"
            @click="search(6)">筛选 <i></i></span>

        </div>

        <!-- 第三行 -->
        <div v-if="isAllSearch === false" class="search_condition">
          <van-search
            v-model="queryParams.searchValue"
            show-action
            placeholder="请输入商品名称"
          >
            <template #action>
              <div @click="handleSearch">搜索</div>
            </template>
          </van-search>
        </div>
      </div>
      <div class="search_condition_main" v-if="searchType">
        <!-- 内容弹窗 -->
        <div class="search_condition_main_zm"></div>
        <div class="search_condition_main_div">

          <!-- 动态搜索条件 -->
          <div
            v-for="o in dynamicSearchObjectArray"
            v-if="searchType == o.searchIndex"
            class="search_block search_condition_type"
          >
            <h1 class="h1">{{ o.name }}</h1>
            <div class="search_condition_label">
              <span
                v-for="item in o.data"
                :class="cacheData.includes(item) ? 'active' : ''"
                @click="editSearch(item)"
              >
                {{ item }}
              </span>
            </div>
          </div>
          <!-- 分类 -->
          <div class="search_block search_condition_classify" v-if="searchType == 7">
            <div v-for="(item,index) in productFirstCategoryList">
              <h1 class="h1">{{item.name}}</h1>
              <div class="search_condition_label">
                <span
                  v-for="i in classifyData[index]"
                  :class="cacheData.includes(i.id)?'active':''"
                  @click="editSearch(i.id)"
                >
                  {{ i.name }}
                </span>
              </div>
            </div>

          </div>
          <!-- 品牌 -->
          <div class="search_block search_condition_brand" v-if="searchType == 4">
            <h1 class="h1">品牌选择</h1>
            <div class="search_condition_label">
              <span
                v-for="item in brandData"
                :class="cacheData.includes(item.id)?'active':''"
                @click="editSearch(item.id)"
              >
                {{ item.name }}
              </span>
            </div>
          </div>
          <!-- 仓库 -->
          <div class="search_block search_condition_warehouse" v-if="searchType == 5">
            <h1 class="h1">仓库发货</h1>
            <div class="search_condition_label">
              <span
                v-for="item in warehouseData"
                :class="cacheData.includes(item.code)?'active':''"
                @click="editSearch(item.code)"
              >
                {{ item.name }}
              </span>
            </div>
          </div>
          <!-- 价格 -->
          <div class="search_block search_condition_price" v-if="searchType == 6">
            <h1 class="h1">价格</h1>
            <div class="search_condition_label">
              <input type="text" placeholder="最低价" @blur="ifPrice" v-model="minPrice"
                     onkeyup="this.value=this.value.replace(/[^\d]/g,'');">
              <i class="span">-</i>
              <input type="text" placeholder="最高价" v-model="maxPrice" @blur="ifPrice"
                     onkeyup="this.value=this.value.replace(/[^\d]/g,'');">
            </div>
          </div>
        </div>
        <!-- 搜索按钮 -->
        <div class="search_condition_btn">
          <div class="btn reset" @click="searchReset">重置</div>
          <div class="btn confirm" @click="searchConfirm">确认</div>
        </div>
      </div>
      <div class="warehouse_main" ref="warehouseMain">
        <div class="tag_list">
          <span v-for="item in dynamicSearchObjectArray[0].originalSelect" :key="item">{{ item }}</span>
          <span v-for="item in dynamicSearchObjectArray[1].originalSelect" :key="item">{{ item }}</span>
          <span v-for="item in dynamicSearchObjectArray[2].originalSelect" :key="item">{{ item }}</span>
          <span v-for="item in classifySelectName" :key="item">{{ item }}</span>
          <span v-for="item in brandSelectName" :key="item">{{ item }}</span>
          <span v-for="item in warehouseSelectName" :key="item">{{ item }}</span>
        </div>
        <template v-if="refreshSwitch">
          <van-pull-refresh v-show="isHasData === true" @refresh="onRefresh" v-model="searchProductPullRefresh.loading">
            <van-list
              v-model="searchProductPullRefresh.loading"
              :finished="searchProductPullRefresh.finished"
              :finished-text="finishedText"
              @load="onLoadSearchProductList()"
            >
              <ShopListTypeTwo :shop-list="this.searchProductPullRefresh.totalList" :classType="classType"/>
            </van-list>
          </van-pull-refresh>
        </template>
        <template v-else>
          <van-list
            v-show="isHasData === true"
            v-model="searchProductPullRefresh.loading"
            :finished="searchProductPullRefresh.finished"
            :finished-text="finishedText"
            @load="onLoadSearchProductList()"
          >
            <ShopListTypeTwo :shop-list="this.searchProductPullRefresh.totalList" :classType="classType"/>
          </van-list>
        </template>

        <van-empty v-show="isHasData === false" description="暂无商品"/>
      </div>
    </div>
  </van-sticky>
</template>

<script>
import {getCurrency, getPlatFormType} from "@/api/api";
import ShopListTypeTwo from "@/layouts/shopListTypeTwo"
import {getSearchProductList, getNewProductList, getDynamicQueryObject} from "@/api/shop/searchProduct";
import {getBrandList, getDynamicBrandList} from "@/api/shop/brand";
import {getProductCategoryList} from "@/api/shop/classification"
import {WarehouseType} from "@/enums/productEnum"

export default {
  name: 'SearchProduct',
  mixins: [],
  components: {
    ShopListTypeTwo
  },
  props: {
    isAllSearch: Boolean,
    title: String,
    warehouseType: [],
    categoryId: Number,
    searchValue: String,
    brandId: [],
    isNotNeedHeadTitle: Boolean,
    isNotNeedBrandFilter: Boolean,
    currentScrollTop: Number,
    refreshSwitch: {
      type: Boolean,
      default: true
    },
    isShowCategory: Boolean
  },
  data() {
    return {
      warehouseTypeName: null,
      isHasData: true,
      searchType: null,   // 1:搜索条件1 、2:搜索条件2、3:搜索条件3
      dynamicSearchObjectArray: [
        {
          name: '',
          searchIndex: 1,
          isShow: false,
          data: [],
          originalSelect: [],
          productAttributeId: null
        },
        {
          name: '',
          searchIndex: 2,
          isShow: false,
          data: [],
          originalSelect: [],
          productAttributeId: null
        },
        {
          name: '',
          searchIndex: 3,
          isShow: false,
          data: [],
          originalSelect: [],
          productAttributeId: null
        },
      ],

      finishedText: '',
      sortType: 1,        // 1=综合 2=销售 3=新品 4=价格
      priceRanking: null, // 价格排序 1=升序 2=降序
      saleRanking: null,

      brandData: [],
      brandSelect: [],
      brandSelectName: [],

      productFirstCategoryList:[],
      classifyData: [],
      classifySelect: [],
      classifySelectName: [],

      warehouseData: WarehouseType,
      warehouseSelect: [],
      warehouseSelectName: [],

      cacheData: [],

      searchProductPullRefresh: {
        list: [],
        totalList: [],
        loading: false,
        finished: false,
        refreshing: false,
      },
      total: null,

      isSearchNewProduct: false,
      queryParams: {
        currentPage: 1,
        pageSize: 10,
        isSortByComprehensive: true,
        isSortByCreateTimeDesc: null,
        isSortByPriceAsc: null,
        isSortBySalesDesc: null,
        warehouseType: this.warehouseType,  // 数组
        brandId: this.brandId,              // 数组
        categoryId: this.categoryId?[this.categoryId]:[],
        searchValue: this.searchValue,
        isClickSearch: true,
        dynamicSearchValueArrayOne: [],    // 数组
        dynamicSearchValueArrayTwo: [],    // 数组
        dynamicSearchValueArrayThree: [],  // 数组
      },
      minPrice: null,
      minPriceSelect: null,
      maxPrice: null,
      maxPriceSelect: null,
      classType: false,
      ifScroll: false,
      timers: null
    }
  },

  computed: {},

  watch: {
    currentScrollTop: {
      handler: function () {
        this.$refs.warehouseMain.scrollTop = this.currentScrollTop;
      },
      deep: true
    },
  },

  created() {
    this.warehouseTypeName = this.getWarehouseType();
    console.log("warehouseTypeName:" + this.warehouseTypeName);
  },

  mounted() {
    this.initBrandData({
      'category_id': this.categoryId ? [this.categoryId] : [],
      'keywords': this.queryParams.searchValue
    });
    this.initDynamicQueryObject({
      'category_id': this.categoryId,
      'keywords': this.queryParams.searchValue
    });
    this.initClassifyData({
      'category_id': this.categoryId,
      'keywords': this.queryParams.searchValue
    })
    this.handleScroll();
  },

  destroyed() {
  },

  methods: {
    getWarehouseType() {
      return getPlatFormType();
    },
    getCurrencyType() {
      return getCurrency();
    },
    getCurrentScrollTop() {
      return this.$refs.warehouseMain.scrollTop;
    },
    onRefresh() {
      // 清空列表数据
      this.searchProductPullRefresh.finished = false;
      // 重新加载数据
      // 将 loading 设置为 true，表示处于加载状态
      this.searchProductPullRefresh.loading = true;
      this.searchProductPullRefresh.list = [];
      this.searchProductPullRefresh.totalList = [];
      this.queryParams.currentPage = 1;
      this.onLoadSearchProductList();
    },
    getParamsData() {
      return {
        "current_page": this.queryParams.currentPage,
        "page_size": this.queryParams.pageSize,
        "max_price": this.queryParams.maxPrice,
        "min_price": this.queryParams.minPrice,
        "warehouse_type": this.queryParams.warehouseType, // 数组
        "sort_by_create_time_desc": this.queryParams.isSortByCreateTimeDesc,
        "sort_by_price_asc": this.queryParams.isSortByPriceAsc,
        "sort_by_sales_desc": this.queryParams.isSortBySalesDesc,
        "sort_by_comprehensive": this.queryParams.isSortByComprehensive,
        "category_id": this.queryParams.categoryId?this.queryParams.categoryId:[],// 数组
        "search_value": this.queryParams.searchValue,
        "brand_id": this.queryParams.brandId, // 数组
        "is_click_search": this.queryParams.isClickSearch,
        "dynamic_search_model_one": {
          'product_attribute_id': this.dynamicSearchObjectArray[0].productAttributeId,
          'dynamic_search_value_array': this.queryParams.dynamicSearchValueArrayOne,
        },
        "dynamic_search_model_two": {
          'product_attribute_id': this.dynamicSearchObjectArray[1].productAttributeId,
          'dynamic_search_value_array': this.queryParams.dynamicSearchValueArrayTwo,
        },
        "dynamic_search_model_three": {
          'product_attribute_id': this.dynamicSearchObjectArray[2].productAttributeId,
          'dynamic_search_value_array': this.queryParams.dynamicSearchValueArrayThree,
        },
      };
    },
    initDynamicQueryObject(params) {
      getDynamicQueryObject(params).then(response => {
        const list = response.data.body.dynamic_query_object_model_list;
        if (list && list.length) {
          for (let i = 0; i < list.length; i++) {
            this.dynamicSearchObjectArray[i].name = list[i].name;
            this.dynamicSearchObjectArray[i].isShow = true;
            this.dynamicSearchObjectArray[i].data = list[i].search_list;
            this.dynamicSearchObjectArray[i].productAttributeId = list[i].product_attribute_category_id;
          }
        }
      });
    },
    initBrandData(params) {
      getDynamicBrandList(params).then(response => {
        this.brandData = response.data.body.get_brand_list;
        console.log('res',response)
      });
    },
    initClassifyData(params) {
      getProductCategoryList(0).then(response => {
        this.productFirstCategoryList = response.data.body.get_product_category_model_list;


        this.classifyData = []
        this.classifySelect = params.category_id?[params.category_id]:[]
        this.initSecondCategoryList();
      });
    },
    async initSecondCategoryList() {
      for(let i of this.productFirstCategoryList){
        await getProductCategoryList(i.id).then(response => {
          this.classifyData.push(response.data.body.get_product_category_model_list);
        });




      }
    },
    onLoadSearchProductList() {
      setTimeout(() => {
        const paramsData = this.getParamsData();
        console.log(paramsData)
        if (this.isSearchNewProduct === true) { // 暂不用 20210702
          // getNewProductList(paramsData).then(response => {
          //   const list = response.data.body.get_new_product_list;
          //   if (paramsData.current_page === 1) {
          //     if (list.length > 0) {
          //       this.finishedText = '没有更多了';
          //     } else {
          //       this.finishedText = '';
          //     }
          //   }
          //   const total = response.data.body.total;
          //   this.setSearchTotalList(list, total);
          // });
        } else {
          getSearchProductList(paramsData).then(response => {
            console.log("sdfsdfsdf", response)
            const list = response.data.body.product_model_list;
            if (paramsData.current_page === 1) {
              if (list.length > 0) {
                this.finishedText = '没有更多了';
              } else {
                this.finishedText = '';
              }
            }
            const total = response.data.body.total;
            this.setSearchTotalList(list, total);
          });
        }
      }, 500);
    },
    setSearchTotalList(list, total) {
      for (let i = 0; i < list.length; i++) {
        this.searchProductPullRefresh.totalList.push(list[i]);
      }
      if (this.searchProductPullRefresh.totalList && this.searchProductPullRefresh.totalList.length === 0) {
        this.isHasData = false;
      }
      // 加载状态结束
      this.searchProductPullRefresh.loading = false;
      // 数据全部加载完成
      if (total === this.searchProductPullRefresh.totalList.length) {
        this.searchProductPullRefresh.finished = true;
      } else {
        this.queryParams.currentPage += 1;
      }
    },
    back() {
      if (this.$store.getters.getFirstEntry) {
        this.$router.push({name: 'index'})
        return
      }
      this.$router.back();
    },
    go(page) {
      this.$router.push(page);
    },
    updateSortType(index) {
      this.isHasData = true;
      this.sortType = index;
      // 保證滾動條不置頂（滾動條不置頂時 vant-list 會自動觸發）
      this.$refs.warehouseMain.scrollTop = 1;
      // 初始化搜索條件
      this.resetQueryParams();

      // 综合
      if (index === 1) {
        this.queryParams.isSortByComprehensive = true;
      }

      // 销量
      if (index === 2) {
        if (this.saleRanking === 2) {
          this.saleRanking = 1; // up
          this.queryParams.isSortBySalesDesc = false;
        } else {
          this.saleRanking = 2; // down
          this.queryParams.isSortBySalesDesc = true;
        }
      } else {
        this.saleRanking = null
      }

      // 新品
      if (index === 3) {
        this.queryParams.isSortByCreateTimeDesc = true;
      }

      // 价格
      if (index === 4) {
        if (this.priceRanking === 1) {
          this.priceRanking = 2; // down
          this.queryParams.isSortByPriceAsc = false;
        } else {
          this.priceRanking = 1; // up
          this.queryParams.isSortByPriceAsc = true;
        }
      } else {
        this.priceRanking = null
      }

    },
    resetQueryParams() {
      console.log('重置~~~~~~~~~~~~~~~~~~~~');
      this.searchProductPullRefresh.finished = false;
      this.queryParams.isSortByCreateTimeDesc = null;
      this.queryParams.isSortByPriceAsc = null;
      this.queryParams.isSortByComprehensive = null;
      this.queryParams.isSortBySalesDesc = null;
      this.queryParams.currentPage = 1;
      this.searchProductPullRefresh.totalList = [];
      this.isSearchNewProduct = false;
      this.queryParams.isClickSearch = false;
    },
    search(index) {
      if (this.searchType === index) {
        this.searchType = null;
      } else {
        this.searchType = index;

        // 动态搜索条件
        for (const o of this.dynamicSearchObjectArray) {
          if (this.searchType === o.searchIndex) {
            this.cacheData = [...o.originalSelect];
          }
        }

        if (this.searchType === 4) {  // 品牌選擇
          this.cacheData = [...this.brandSelect]
        } else if (this.searchType === 5) {  // 倉庫發貨
          this.cacheData = [...this.warehouseSelect];
        } else if (this.searchType === 6) {
          this.maxPrice = this.maxPriceSelect
          this.minPrice = this.minPriceSelect
        }if (this.searchType === 7) {  // 酒品分类
          this.cacheData = [...this.classifySelect]
        }
      }
    },
    editSearch(val) {
      let list = this.cacheData;
      if (list.includes(val)) {
        list.splice(list.findIndex(item => item === val), 1)
      } else {
        list.push(val)
      }
    },
    searchReset() {
      this.cacheData = [];
      this.minPrice = this.minPriceSelect = null
      this.maxPrice = this.maxPriceSelect = null
      this.searchConfirm();
    },
    searchConfirm() {
      this.isHasData = true;
      // 保證滾動條不置頂（滾動條不置頂時 vant-list 會自動觸發）
      this.$refs.warehouseMain.scrollTop = 1;
      // 清空 totalList
      this.searchProductPullRefresh.finished = false;
      this.searchProductPullRefresh.totalList = [];
      this.queryParams.currentPage = 1;

      let data = [...this.cacheData];

      // 动态搜索条件
      for (const o of this.dynamicSearchObjectArray) {
        if (this.searchType === o.searchIndex) {
          o.originalSelect = data;
          this.setDynamicSearchValue(o);
        }
      }

      if (this.searchType == 4) {  // 品牌選擇
        this.brandSelectName = [];
        this.brandSelect = data;
        for (const so of this.brandSelect) {
          for (const o of this.brandData) {
            if (o.id === so) {
              this.brandSelectName.push(o.name);
              break;
            }
          }
        }
        if (this.brandSelect && this.brandSelect.length > 0) {
          this.queryParams.brandId = this.brandSelect;
        } else {
          this.queryParams.brandId = null;
        }
      } else if (this.searchType == 5) {  // 倉庫發貨
        this.warehouseSelectName = [];
        this.warehouseSelect = data;
        for (const so of this.warehouseSelect) {
          for (const o of this.warehouseData) {
            if (o.code === so) {
              this.warehouseSelectName.push(o.name);
              break;
            }
          }
        }
        if (this.warehouseSelect && this.warehouseSelect.length > 0) {
          this.queryParams.warehouseType = this.warehouseSelect;
        } else {
          this.queryParams.warehouseType = null;
        }
      } else if (this.searchType == 6) {  // 价格筛选
        this.minPriceSelect = this.minPrice || null
        this.maxPriceSelect = this.maxPrice || null
        this.queryParams.minPrice = this.minPriceSelect;
        this.queryParams.maxPrice = this.maxPriceSelect;
        console.log("queryParams:" + JSON.stringify(this.queryParams))
      } else if (this.searchType == 7) {  // 品牌選擇

        this.classifySelectName = [];
        this.classifySelect = data;
        for (const so of this.classifySelect) {
          this.classifyData.find(item=>{
            item.find(i=>{
              if(i.id === so){
                this.classifySelectName.push(i.name);
              }
            })
          })
        }

        if (this.classifySelect && this.classifySelect.length > 0) {
          this.queryParams.categoryId = this.classifySelect;
          this.initBrandData({
            'category_id': this.queryParams.categoryId,
            'keywords': this.queryParams.searchValue
          });
        } else {
          this.queryParams.categoryId = [];
          this.initBrandData({
            'keywords': this.queryParams.searchValue
          });
        }
      }
      this.searchType = null;
    },
    setDynamicSearchValue(o) {
      if (o.searchIndex === 1) {
        if (o.originalSelect != null && o.originalSelect.length > 0) {
          this.queryParams.dynamicSearchValueArrayOne = o.originalSelect;
        } else {
          this.queryParams.dynamicSearchValueArrayOne = null;
        }
      } else if (o.searchIndex === 2) {
        if (o.originalSelect != null && o.originalSelect.length > 0) {
          this.queryParams.dynamicSearchValueArrayTwo = o.originalSelect;
        } else {
          this.queryParams.dynamicSearchValueArrayTwo = null;
        }
      } else if (o.searchIndex === 3) {
        if (o.originalSelect != null && o.originalSelect.length > 0) {
          this.queryParams.dynamicSearchValueArrayThree = o.originalSelect;
        } else {
          this.queryParams.dynamicSearchValueArrayThree = null;
        }
      }
    },
    handleSearch() {
      this.isHasData = true;
      // 保證滾動條不置頂（滾動條不置頂時 vant-list 會自動觸發）
      this.$refs.warehouseMain.scrollTop = 1;
      // 清空 totalList
      this.searchProductPullRefresh.finished = false;
      this.searchProductPullRefresh.totalList = [];
      this.queryParams.currentPage = 1;
      this.queryParams.isClickSearch = true;

      if (this.classifySelect && this.classifySelect.length > 0) {
        this.queryParams.categoryId = this.classifySelect;
        this.initBrandData({
          'category_id': this.queryParams.categoryId,
          'keywords': this.queryParams.searchValue
        });
      } else {
        this.queryParams.categoryId = [];
        this.initBrandData({
          'keywords': this.queryParams.searchValue
        });
      }
    },
    resetDynamicQueryObject() {
      for (const o of this.dynamicSearchObjectArray) {
        o.originalSelect = [];
        o.isShow = false;
        o.productAttributeId = null;
      }
    },
    ifPrice() {
      if (this.minPrice && this.maxPrice) {
        if (Number(this.minPrice) > Number(this.maxPrice)) {
          this.maxPrice = null
        }
      } else if (this.minPrice) {
      } else if (this.maxPrice) {
      }
    },
    updateClassType() {
      this.classType = !this.classType
    },
    handleScroll() {
      this.$refs.warehouseMain.addEventListener('scroll', () => {
        this.scrollTop = this.$refs.warehouseMain.scrollY;
        this.ifScroll = true
        if (this.timers != null) {
          clearInterval(this.timers);
        }
        this.timers = setTimeout(() => {
          this.ifScroll = false
        }, 300);
      })
    }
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
  width: 100%;
  height: calc(100vh - 46px);
  display: flex;
  flex-direction: column;

  .search_content_top {
    position: absolute;
    left: 0px;
    top: 0px;
    width: 100%;
    z-index: 3;
  }

  .warehouse_main {
    flex: 1;
    padding-top: 130px;
  }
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
  position: relative;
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

.search_condition > span:nth-last-of-type(1) {
  margin-right: 25px;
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

.search_condition .listStyle {
  position: absolute;
  right: 15px;
  top: 0px;
}

.search_condition .listStyle i {
  background-image: url('~@/assets/icon/icon_list2.png');
  width: 20px;
  height: 20px;
  margin-left: 0px;
}

.search_condition .listStyle.active i {
  background-image: url('~@/assets/icon/icon_list1.png');
}

.search_condition2 {
  background: #fff;
  display: flex;
  justify-content: end;
  align-items: end;
  width: 100%;
  height: 40px;
  font-size: 14px;
  // box-shadow: 1px 2px 3px 0px #ddd;
  overflow: auto;
  padding: 0 10px;

}

.search_condition2 span {
  background: #f5f5f5;
  color: #333;
  line-height: 30px;
  padding: 0 15px 0 5px;
  border-radius: 15px;
  border: 1px solid #f5f5f5;
  margin-left: 10px;
  flex: 1 0 auto;
  text-align: center;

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

.search_condition2 span:nth-child(1) {
  margin-left: 0px;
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
  z-index: 4
}

.search_condition_main_div {
  border-bottom: 1px solid #eee;
  z-index: 4;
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

.search_condition_brand {
  padding: 10px;
  padding-top: 0px;
}

.search_condition_brand .h1 {
  color: #222;
  font-size: 15px
}
.search_condition_classify {
  padding: 10px;
  padding-top: 0px;
}

.search_condition_classify .h1 {
  color: #222;
  font-size: 15px
}

.search_condition_warehouse {
  padding: 10px;
  padding-top: 0px;
}

.search_condition_warehouse .h1 {
  color: #222;
  font-size: 15px
}

.search_condition_price {
  padding: 10px;
  padding-top: 0px;
}

.search_condition_price .h1 {
  color: #222;
  font-size: 15px
}

.search_condition_price .search_condition_label {
  justify-content: space-around;
  align-items: center;
  flex-wrap: initial;
}

.search_condition_price .search_condition_label .span {
  margin: 0 10px;
}

.search_condition_price input {
  height: 32px;
  line-height: 32px;
  background: #f5f5f5;
  color: #333;
  border: 0px;
  border-radius: 30px;
  flex: 1;
  text-align: center;
}

.search_condition_label {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  max-height: 40vh;
  overflow: auto;

  span {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
  }

  .img {
    width: 25px;
    height: 25px;
    margin-right: 5px;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }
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
  z-index: 4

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

  .h1 {
    font-size: 15px;
    color: #000;
    position: relative;
    margin-bottom: 10px;
  }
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


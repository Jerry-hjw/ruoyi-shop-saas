<template>
  <div class="allContainerButton">
    <van-nav-bar title="全部分类">
      <!--      <template #right>-->
      <!--        <i class="i_search"></i>-->
      <!--      </template>-->
    </van-nav-bar>
    <div class="classification_main">
      <div class="classification_left">
        <van-sidebar v-model="activeKey" @change="initSecondCategoryList">
          <!--          <van-sidebar-item title="品牌墙"/>-->
          <van-sidebar-item
            v-for="(obj, index) in productFirstCategoryList"
            :key="obj.id"
            :title="obj.name"/>
        </van-sidebar>
      </div>
      <div class="classification_right">
        <van-button plain @click="go('/allBrand')">查看全部品牌</van-button>
        <div class="classList">
          <h1 class="h1">
            类别
            <!--            {{ currBrandFirstCategoryName }}-->
          </h1>
          <van-grid :gutter="10" :column-num="3">
            <van-grid-item
              v-for="(obj, index) in productSecondCategoryList"
              :key="obj.id"
              @click="toCategoryProductList(obj)"
            >
              <div class="img">
                <van-image
                  :src="getImg(obj.icon)"
                  :error-icon="defaultIcon"
                />
              </div>
              {{ obj.name }}
            </van-grid-item>
          </van-grid>
        </div>
      </div>
    </div>

    <Tabbar :key="timer"/>
  </div>
</template>

<script>
import {getImgUrl,getCurrency} from "@/api/api"
import {Dialog, Notify} from 'vant';
import {getProductCategoryList} from "@/api/shop/classification"
import tabbar from "@/layouts/tabbar"
import defaultIcon from "@/assets/icon/noPicture.jpg";

export default {
  name: 'Classification',
  mixins: [],
  components: {
    Tabbar: tabbar
  },
  props: {},
  data() {
    return {
      defaultIcon: defaultIcon,
      productFirstCategoryList: [],
      currBrandFirstCategoryName: '',
      productSecondCategoryList: [],
      activeKey: 0,
      timer: new Date().getTime(),
    }
  },
  computed: {},

  watch: {},

  beforeRouteLeave(to, from, next) {
    if (to.name === 'classifyDetail' || to.name === 'allBrand') {
      to.meta.isUseCache = false;
    }
    if (from.name === 'classification') {
      from.meta.isUseCache = false;
    }
    next();
  },

  activated() {
    this.timer = new Date().getTime();
    if (!this.$route.meta.isUseCache) {
      this.init()
    }
  },

  created() {
    this.init()
  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
    init(){
      this.productFirstCategoryList = [];
      this.currBrandFirstCategoryName = '';
      this.productSecondCategoryList = [];
      this.activeKey = 0;
      this.initFirstCategoryList();
    },
     getCurrencyType(){
        return getCurrency();
      },
    initFirstCategoryList() {
      getProductCategoryList(0).then(response => {
        this.productFirstCategoryList = response.data.body.get_product_category_model_list;
        // console.log(this.productFirstCategoryList)
        this.initSecondCategoryList();
      });
    },
    initSecondCategoryList() {
      const currentFirstCategory = this.productFirstCategoryList[this.activeKey];
      this.currBrandFirstCategoryName = currentFirstCategory.name;
      getProductCategoryList(currentFirstCategory.id).then(response => {
        this.productSecondCategoryList = response.data.body.get_product_category_model_list;
        console.log(this.productSecondCategoryList)
      });
    },
    getImg(imgPath) {
      return imgPath?getImgUrl() + imgPath:null;
    },
    back() {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page);
    },
    toCategoryProductList(obj) {
      this.$router.push({path: '/classifyDetail/' + obj.name + '/' + obj.id});
      // this.$router.push({name: 'classifyDetail', params: {categoryId: obj.id, name: obj.name}})
    }
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");

.allContainerButton {
  display: flex;
  flex-flow: column;
  height: 100vh;
}

.classification_main {
  display: flex;
  overflow: hidden;
  flex: 1
}

.classification_left {
  height: 100%;

  .van-sidebar {
    height: 100%;
    width: 100px;
    overflow-y: auto;
    text-align: center;
  }

  .van-sidebar-item {
    padding: 12px 12px;
  }

  .van-sidebar-item--select::before {
    height: 100%;
    background-color: @red-color;
  }

  .van-sidebar-item--select, .van-sidebar-item--select:active {
    color: @red-color;
  }
}

.classification_right {
  flex: 1;
  height: 100%;
  background: #fff;
  padding: 10px;
  overflow-y: auto;

  .van-button--plain {
    border-radius: 20px;
    border: 1px solid @red-color;
    color: @red-color;
    width: 100%;
    margin-bottom: 20px;
    height: 40px;
    background: #fff;
  }

  .classList {
    .h1 {
      font-size: 15px;
      margin-bottom: 10px;
    }

    .van-grid {
      margin-bottom: 20px;

      .van-grid-item {
        .img {
          border-radius: 10px;
          overflow: hidden;
          margin-bottom: 5px;
          position: relative;
          width: 100%;
          height: 0px;
          padding-bottom: calc(100% - 2px);
          border: 1px solid #dddddd;

          /deep/ .van-image {
            width: 100%;
            height: 100%;
            position: absolute;
            left: 0;
            top: 0;

            .van-icon__image {
              width: 100%;
              height: 100%;
            }
          }

          img {
            position: absolute;
            left: 0;
            top: 0;
            width: 100%;
            height: 100%;
            object-fit: contain;
          }
        }

      }

      /deep/ .van-grid-item__content {
        padding: 0px;
      }

      /deep/ .van-grid-item__content--surround::after {
        border: 0px;
      }
    }

  }
}
</style>


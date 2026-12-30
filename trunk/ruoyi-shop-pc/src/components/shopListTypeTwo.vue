<template>
  <div>
    <div class="shopList-type" v-if="data.length>0">
      <template>
        <div
          class="shopList-type-list"
          v-for="item of data"
          :key="'shopList_'+item.id"
          :class="[item.stock_quantity == 0 || item.stock ==0 ?'sellOut':'',!item.is_collection?'collection':'']"
          @click="go(`/productDetails/${item.warehouse_type}/${item.id}`)"
        >
          <div class="img">
            <!-- <img
              :src="item.pic | getImg"
              alt=""
            > -->
            <el-image :src="item.pic | getImg">
              <div slot="error" class="image-slot">
                <img src="~@/assets/icons/noPicture.png" alt="" >
              </div>
            </el-image>
          </div>
          <div class="text">
            <span class="span1" v-if="item.warehouse_type==0">保税仓直邮</span>
            <span class="span1" v-else-if="item.warehouse_type==1">国内仓直邮</span>
            <span class="span1" v-else-if="item.warehouse_type==2">海外仓自提</span>
            <p class="p1">{{item.name}}</p>
            <p class="p2">{{getCurrency()}}{{item.price}}</p>
          </div>
        </div>
      </template>
    </div>
    <el-empty :image-size="150" description="暂无商品" v-else></el-empty>
  </div>
  
</template>

<script>
import {getCurrency, getShopType} from "@/api/api";

export default {
  name: 'shopListTypeTwo',
  props: ['data'],
  components: {
  },
  computed: {
  },
  data() {
    return {
    }
  },
  async mounted() {
  },
  methods: {
    go(page) {
      this.$router.push(page);
    },
    getCurrency(){
      return getCurrency()
    },
  },

}
</script>

<style lang="scss" scoped>
.shopList-type::v-deep {
  background: #fff;
  // padding-bottom: 2px;
  .shopList-type-list {
    display: flex;
    justify-content: flex-start;
    align-items:center;
    background: #fff;
    padding:15px 10px;
    border-bottom: 1px solid #f2f2f2;
    cursor: pointer;
    transition: all .2s linear;
  }
  .shopList-type-list:last-child{
    border-bottom-color: transparent;
  }
  .shopList-type-list:hover{
    transform: translate3d(0,-2px,0);
    box-shadow: 0 15px 30px rgb(0 0 0 / 10%)
  }
  .shopList-type-list.sellOut{
    .img::after{
      content: " ";
      position: absolute;
      width: 100%;
      height: 100%;
      background: #000;
      left: 0;
      top: 0;
      background: url('~@/assets/icons/sellOut.png');
      background-size: 50%;
      background-position: top 3px right -1px;
      background-repeat: no-repeat;
    }
  }
  .shopList-type-list.collection{
    .img::after{
      content: " ";
      position: absolute;
      width: 100%;
      height: 100%;
      background: #000;
      left: 0;
      top: 0;
      background: url('~@/assets/icons/collection.png');
      background-size: 50%;
      background-position: top 3px right -1px;
      background-repeat: no-repeat;
    }
  }
  .img {
    text-align: center;
    position: relative;
  }
  img {
    width: 70px;
    height: 70px;
    object-fit: contain;
    display: block;
  }
  .text {
    flex: 1;
    margin-left: 10px;
    .span1{
      background: #f7575e;
      padding: 2px 10px;
      border-radius: 15px;
      color: #fff;
      font-size: 12px;
    }
  }
  .p1 {
    width: 100%;
    // height: 40px;
    line-height: 20px;
    font-size: 14px;
    font-weight: normal;
    overflow: hidden;
    margin-bottom: 5px;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    color: #666;
    display: block;
    margin-top: 5px;
  }
  .p2 {
    font-size: 14px;
    color: #ec3c3d;
    font-weight: 600;
    s {
      font-size: 12px;
      color: #a4a4a4;
      font-weight: 400;
      margin-left: 5px;
    }
  }
}
</style>

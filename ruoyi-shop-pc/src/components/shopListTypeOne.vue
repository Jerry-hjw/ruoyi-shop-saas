<template>
  <div>
    <div class="shopList-type" :style="{gridTemplateColumns: `repeat(${layoutList}, 1fr)`}" v-if="data.length>0">
      <template>
        <div
          class="shopList-type-list"
          v-for="(item,index) of data"
          :key=index
          :class="[item.stock_quantity == 0 || item.stock ==0 ?'sellOut':'',!item.is_collection?'collection':'']"
          @click="!notBtn?goDetail(item.warehouse_type,item.id):''"
        >
          <div class="img">
            <el-image :src="item.pic | getImg">
              <div slot="error" class="image-slot">
                <img src="~@/assets/icons/noPicture.png" alt="" >
              </div>
            </el-image>
            <span class="span" v-if="item.warehouse_type==0">保税仓直邮</span>
            <span class="span" v-else-if="item.warehouse_type==1">国内仓直邮</span>
            <span class="span" v-else-if="item.warehouse_type==2">海外仓自提</span>
          </div>
          <div class="text">
            <p class="p1">{{item.name}}</p>
            <p class="p2">{{getCurrency()}}{{item.sku_show_price || item.price}}
              <s v-if="item.original_price">{{getCurrency()}}{{item.original_price}}</s>
            </p>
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
  name: 'shopListTypeOne',
  props: ['layoutList', 'data', 'type' ,'notBtn'],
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
    goDetail(warehouse_type,id){
      if(this.type=='seckill'){
        this.go('/productDetailsSeckill/'+warehouse_type+'/'+id)
      }else if(this.type=='activity'){
        this.go('/productDetailsActivity/'+warehouse_type+'/'+id)
      }else{
        this.go('/productDetails/'+warehouse_type+'/'+id)
      }

    }
  },

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.shopList-type::v-deep {
  display: grid;
  grid-row-gap: 10px;
  grid-column-gap: 10px;
  .shopList-type-list{
    background: #fff;
    padding-bottom: 20px;
    cursor: pointer;
    transition: all .2s linear;
  }
  .shopList-type-list:hover{
    transform: translate3d(0,-2px,0);
    box-shadow: 0 15px 30px rgb(0 0 0 / 10%)
  }
  .img{
    text-align: center;
    position: relative;
    width: 100%;
    height: 0px;
    padding-bottom: 100%;
    .el-image{
      position: initial;
    }
    .span{
      position:absolute;
      bottom: 7%;
      right: 7%;
      background: #f7575e;
      padding: 2px 10px;
      border-radius: 15px;
      color: #fff;
      font-size: 12px;
    }
  }
  .sellOut .img::after{
    content: " ";
    position: absolute;
    width: 100%;
    height: 100%;
    background: #000;
    left: 0;
    top: 0;
    background: url('~@/assets/icons/sellOut.png');
    background-size: 40%;
    background-position: top 3px right -1px;
    background-repeat: no-repeat;
  }
  .collection .img::after{
    content: " ";
    position: absolute;
    width: 100%;
    height: 100%;
    background: #000;
    left: 0;
    top: 0;
    background: url('~@/assets/icons/collection.png');
    background-size: 40%;
    background-position: top 3px right -1px;
    background-repeat: no-repeat;
  }
  img{
    position: absolute;
    width: 90%;
    height: 90%;
    margin: 5%;
    left: 0px;
    top: 0px;
    object-fit: contain;
  }
  .text{
    padding: 0 10px;
  }
  .p1{
    width: 100%;
    min-height: 40px;
    line-height: 20px;
    font-size: 14px;
    font-weight: 600;
    overflow: hidden;
    margin-bottom: 10px;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
  }
  .p2{
    font-size: 16px;
    color: #ec3c3d;
    font-weight: 600;
    s{
      font-size: 12px;
      color: #a4a4a4;
      font-weight: 400;
      margin-left: 5px;
    }
  }
}
</style>

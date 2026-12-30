<template>
  <div>
    <div class="shopList-type" :style="{gridTemplateColumns: `repeat(${layoutList}, 1fr)`}" v-if="data.length>0">
      <template>
        <div
          class="shopList-type-list"
          v-for="item of data"
          :key="`${Math.floor(Math.random() * 90)}_${item.id}`"
          :class="[item.stock_quantity == 0 || item.stock ==0 ?'sellOut':'',!item.is_collection?'collection':'']"
        >
          <div class="img" @click="goDetail(item)">
            <el-image :src="item.product_pic | getImg">
              <div slot="error" class="image-slot">
                <img src="~@/assets/icons/noPicture.png" alt="" >
              </div>
            </el-image>
            <span class="span" v-if="item.warehouse_type==0">保税仓直邮</span>
            <span class="span" v-else-if="item.warehouse_type==1">国内仓直邮</span>
            <span class="span" v-else-if="item.warehouse_type==2">海外仓自提</span>
          </div>
          <div class="text" @click="goDetail(item)">
            <p class="p1">{{item.product_name}}</p>
            <p class="p2">{{getCurrency()}}{{item.product_price}}</p>
            <p class="p3" v-if="item.effective === false">商品已失效</p>
            
          </div>
          <div class="bottom_p">
            <div class="collection_div" >
              <el-popconfirm
                title="确定取消收藏吗？"
                @confirm="cancelCollect(item.id)"
              >
                <i class="i_collection" slot="reference"></i>
              </el-popconfirm>
              
            </div>
          </div>
          
        </div>
      </template>
    </div>
    <el-empty :image-size="150" description="暂无商品" v-else></el-empty>
  </div>
  
</template>

<script>
import {getCollectionList, getCollectionTotal, cancelCollect} from "@/api/shop/collection"
import {getCurrency, getShopType} from "@/api/api";
import { mapActions } from 'vuex'
export default {
  name: 'shopListTypeCollection',
  props: ['layoutList', 'data', 'type'],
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
    ...mapActions([
      'loadingOpen', // 打开
      'loadingStop', // 关闭
      'loadingHide' // 直接关闭
    ]),
    go(page) {
      this.$router.push(page);
    },
    getCurrency(){
      return getCurrency()
    },
    goDetail(obj){
      if (obj && obj.effective !== false) {
        if (obj.type === 0) {
          // 普通商品
          this.$router.push({path: '/productDetails/' + obj.warehouse_type + '/' + obj.product_id});
        } else if (obj.type === 1) {
          // 精选活动
          this.$router.push('/productDetailsActivity/' + obj.warehouse_type + '/' + obj.activity_product_id)
        } else if (obj.type === 2) {
          // 秒杀活动
          this.$router.push('/productDetailsSeckill/' + obj.warehouse_type + '/' + obj.seckill_product_id)
        }
      }
    },
    async cancelCollect(id){
      this.loadingOpen();
      const params = {
        collection_id_array: [id]
      };
      var response = await cancelCollect(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.$emit("refresh")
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
    transition: all .2s linear;
    box-shadow: 0px 0px 10px #ddd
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
    cursor: pointer;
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
    cursor: pointer;
  }
  .collection_div{
    display:flex;
    align-content: center;
    justify-content: center;
    .i_collection{
      width: 25px;
      height: 25px;
      display: inline-block;
      background-image: url(~@/assets/icons/icon_stars4.png);
      background-repeat: no-repeat;
      background-position: center center;
      background-size: contain;
      cursor: pointer;
      
    }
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
  .p3{
    color: #999;
    margin-top: 5px;
  }
}
</style>

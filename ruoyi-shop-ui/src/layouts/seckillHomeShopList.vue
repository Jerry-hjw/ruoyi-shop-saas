<template>
  <div class="shopList_type1">
    <div class="shopList_type_ul" :style="{'width':width}">
      <van-empty v-if="!shopList.length" description="暂无商品" />
      <ul ref="autoWidth">
        <li
          v-for="(obj, index) in shopList"
          :key="obj.id"
          @click="toProductDetail('/productDetailsSeckill/'+obj.id)"
          :class="getClass(obj)"
          >
          <div>
            <div class="sale-container">
              <van-image
                  :src="getImg(obj.pic)"
                  :error-icon="defaultIcon"
              />
            </div>
            <span class="span" v-if="obj.warehouse_type !== 2">{{ obj.warehouse_type | warehouseNameFormat }}直邮</span>
            <span class="span" v-else>{{ obj.warehouse_type | warehouseNameFormat }}自提</span>
          </div>
          <div class="text">
            <p class="p1">{{ obj.name }}</p>
            <p class="p2">{{getCurrencyType()+ ' ' +  obj.price | productPriceFormat }}</p>
          </div>
        </li>
      </ul>
    </div>
  </div>
</template>

<script>
  import {getCurrency} from "@/api/api"
  import {getImgUrl} from "@/api/api"
  import tabbar from "@/layouts/tabbar"
  import defaultIcon from "@/assets/icon/noPicture.jpg";

  const warehouseObj = [
    {
      type: 0,
      name: '保税仓'
    },
    {
      type: 1,
      name: '国内仓'
    },
    {
      type: 2,
      name: '海外仓'
    }
  ];

  export default {
    name: 'seckillHomeShopList',
    props:['seckillTimeObj','shopList'],
    mixins: [],
    components: {
      Tabbar: tabbar
    },
    data() {
      return {
        defaultIcon: defaultIcon,
        width:5000,
      }
    },
    computed: {},

    watch: {},

    filters: {
      warehouseNameFormat(type) {
        for (const o of warehouseObj) {
          if (o.type === type) {
            return o.name;
          }
        }
      }
    },

    created() {
    },

    mounted() {
      setTimeout(()=>{
        this.width = this.$refs.autoWidth.clientWidth
      }, 500)
    },

    destroyed() {
    },

    methods: {
      getCurrencyType() {
        return getCurrency();
      },
      getImg(imgPath) {
        return imgPath ? getImgUrl() + imgPath : null;
      },
      go(page) {
        this.$router.push(page);
      },
      toProductDetail(url) {
        if (this.seckillTimeObj.status == 1) {
          this.go(url)
        }
      },
      getClass(obj) {
        if (obj.is_collection != null && obj.is_collection === 0) {
          return 'collection'
        } else if (obj.stock === 0) {
          return 'sellOut'
        } else {
          return ''
        }
      },
    },
  };
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
  @import url("~@/mytheme");
  .shopList_type1{
    overflow: auto;
    padding: 2px 0;
    margin-bottom: 15px;

    .shopList_type_ul{
      // width: 5000px;
      min-width: 100%;
      .span {
        color: #fff;
        background: @red-color;
        border-radius: 10px;
        padding: 2px 10px;
        font-size: 10px;
        margin-left: 5px;
      }
    }
    ul{

      display: inline-flex;
      li{
        width: 140px;
        margin-right: 10px;
        background: #fff;
        border-radius: 10px;
        overflow: hidden;
        box-shadow: 0px 0px 5px 0px rgba(108, 108, 108, 0.3);
        /deep/ img ,.van-image{
          width: 100%;
          height: 140px;
          object-fit: contain;
          background: url('~@/assets/icon/noPicture.jpg');
          background-size: cover;
          background-position: center;
        }
        .text{
          padding: 5px;
          .p1{
            font-size: 14px;
            color: #333;
            margin-bottom: 5px;
            overflow: hidden;
            text-overflow: ellipsis;
            display: -webkit-box;
            -webkit-line-clamp: 2; //多行在这里修改数字即可
            overflow:hidden;
            /* autoprefixer: ignore next */
            -webkit-box-orient: vertical;
          }
          .p2{
            color: #e62129;
            font-size: 15px;
          }
        }
      }
      .sellOut{
        /deep/ .van-image{
          position: relative;
        }
        /deep/ .van-image:after{
          content: " ";
          position: absolute;
          width: 100%;
          height: 100%;
          background: #000;
          left: 0;
          top: 0;
          background: url('~@/assets/sellOut.png');
          background-size: 50%;
          background-position:top 3px right -2px;
          background-repeat: no-repeat;

        }
      }
      .collection{
        /deep/ .van-image{
          position: relative;
        }
        /deep/ .van-image:after{
          content: " ";
          position: absolute;
          width: 100%;
          height: 100%;
          background: #000;
          left: 0;
          top: 0;
          background: url('~@/assets/collection.png');
          background-size: 50%;
          background-position:top 3px right -2px;
          background-repeat: no-repeat;

        }
      }
    }
  }

</style>


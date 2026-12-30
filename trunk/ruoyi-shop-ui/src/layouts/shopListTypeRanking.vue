<template>
  <div class="shopList_ranking">
    <van-empty v-if="!shopList.length" description="暂无商品" />
    <ul>
      <li
        v-for="obj in shopList"
        @click="go(obj)"
        :class="getClass(obj)"
      >
        <div class="img">
          <van-image
            :src="getImg(obj.pic)"
            :error-icon="defaultIcon"
          />
        </div>
        <div class="text">
          <p class="p1">{{ obj.name }}</p>
          <p class="p2">{{getCurrencyType()+ ' ' + obj.price | productPriceFormat }}
          <template v-if="obj && obj.name.indexOf('箱') != -1"> ({{ formatPrice(obj).single_price }} * {{ formatPrice(obj).num }})</template>
          </p>
        </div>
        <div class="icon"></div>
      </li>
    </ul>
  </div>
</template>

<script>
  import {getCurrency} from "@/api/api"
  import {getImgUrl} from "@/api/api";
  import defaultIcon from "@/assets/icon/noPicture.jpg";
  import { formatPrice } from "../utils/common";

  export default {
    name: 'shopListTypeRanking',
    props: ['shopList'],
    mixins: [],
    components: {
    },
    data() {
      return {
        defaultIcon: defaultIcon,
      }
    },
    computed: {},

    watch: {
    },

    created() {

    },

    mounted() {
    },

    destroyed() {
    },

    methods: {
      formatPrice,
     getCurrencyType(){
        return getCurrency();
      },
      getImg(imgPath) {
        return imgPath?getImgUrl() + imgPath:null;
      },
      go(obj) {
        this.$router.push({path: 'productDetails/' + obj.warehouse_type + '/' + obj.id})
      },
      getClass(obj) {
        if (obj.is_collection === 0) {
          return 'collection'
        } else if (obj.stock_quantity === 0) {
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
  .shopList_ranking{
    ul{
      display: grid;

      margin-bottom: 15px;
      li{
        width: 100%;
        background: #fff;
        border-radius: 10px;
        margin-bottom: 10px;
        padding: 15px 10px;
        display: flex;
        .img{
          position: relative;
          width: 80px;
          height: 80px;
          margin-right: 10px;
          overflow: hidden;
          border-radius: 10px;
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

          img{
            position: absolute;
            width: 100%;
            height: 100%;
            object-fit: contain;
            background: url('~@/assets/icon/noPicture.jpg');
            background-size: cover;
            background-position: center;
          }
        }
        .text{
          flex:1;
          margin-right: 5px;
          .p1{
            font-size: 15px;
            color:#333;
            margin-bottom: 10px;
          }
          .p2{
            font-size: 16px;
            font-weight: bold;
            color: #e62129;
            s{
              font-size: 14px;
              color: #c6c6c6;
              font-weight: normal;
              margin-left: 5px;
            }
          }
        }
        .icon{
          width: 40px;
          height: 40px;
          display: inline-block;

          background-size: contain;
          background-position: center center;
          background-repeat: no-repeat;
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
      li:nth-child(1){
        .icon{
          background-image: url('~@/assets/icon/icon_no1.png');
        }
      }
      li:nth-child(2){
        .icon{
          background-image: url('~@/assets/icon/icon_no2.png');
        }
      }
      li:nth-child(3){
        .icon{
          background-image: url('~@/assets/icon/icon_no3.png');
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


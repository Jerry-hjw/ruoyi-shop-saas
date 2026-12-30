<template>
  <div class="shopList_type2" :class="classType?'list':''">
    <van-empty v-if="!shopList.length" description="暂无商品"/>
    <ul>
      <li
        v-for="obj in shopList"
        @click="toShopDetail(obj)"
        :class="getClass(obj)"
      >
        <div class="img">
          <van-image
            :src="getImgUrl(obj.pic)"
            :error-icon="defaultIcon"
          />
          <span class="span" v-if="obj.warehouse_type !== 2">{{ obj.warehouse_type | warehouseNameFormat }}直邮</span>
          <span class="span" v-else>{{ obj.warehouse_type | warehouseNameFormat }}自提</span>
        </div>
        <div class="text">
          <p class="p1">{{ obj.name }}</p>
          <span class="span" v-if="obj.warehouse_type !== 2">{{ obj.warehouse_type | warehouseNameFormat }}直邮</span>
          <span class="span" v-else>{{ obj.warehouse_type | warehouseNameFormat }}自提</span>
          <p class="p2">{{getCurrencyType()+ ' ' +  obj.price | productPriceFormat}}
            <template v-if="classType">
              <span v-if="obj && obj.name.indexOf('箱') != -1">
              ({{ formatPrice(obj).single_price }} * {{ formatPrice(obj).num }})
              </span>
            </template>
          </p>
        </div>
      </li>
    </ul>
  </div>
</template>

<script>
  import {getCurrency,getPlatFormType} from "@/api/api"
  import {} from "@/api/api.js"
  import tabbar from "@/layouts/tabbar"
  import {getImgUrl} from "@/api/api";
  import defaultIcon from "@/assets/icon/noPicture.jpg";
  import { formatPrice } from "../utils/common";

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
    name: 'shopListTypeTwo',
    props: ['shopList', 'warehouseType', 'classType'],
    mixins: [],
    components: {
      Tabbar: tabbar
    },
    data() {
      return {
        defaultIcon: defaultIcon
      }
    },
    computed: {},

    filters: {
      warehouseNameFormat(type) {
        for (const o of warehouseObj) {
          if (o.type === type) {
            return o.name;
          }
        }
      }
    },

    watch: {},

    created() {
    },

    mounted() {
    },

    destroyed() {
    },

    methods: {
      //单支价格
      formatPrice,
     getCurrencyType(){
        return getCurrency();
      },
      getWarehouseType(){
        return getPlatFormType();
      },
      getImgUrl(name) {
        return getImgUrl() + name;
      },
      toShopDetail(obj) {
        this.$router.push({path: '/productDetails/' + obj.warehouse_type + '/' + obj.id});
        // this.$router.push({name: 'productDetails', params: {id: obj.id, warehouseType: this.warehouseType}})
      },
      getClass(obj) {
        if (obj.is_collection != null && obj.is_collection === 0) {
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

  .shopList_type2 {
    ul {
      display: grid;
      grid-template-columns: calc(50% - 7.5px) calc(50% - 7.5px);
      grid-row-gap: 15px;
      grid-column-gap: 15px;
      margin-bottom: 15px;

      li {
        width: 100%;
        // margin-right: 10px;
        background: #fff;
        border-radius: 10px;
        overflow: hidden;
        box-shadow: 0px 0px 5px 0px rgba(108, 108, 108, 0.3);

        .img {
          position: relative;
          height: 0px;
          padding-bottom: 100%;
          overflow: hidden;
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
            background: url('~@/assets/icon/noPicture.jpg');
            background-size: cover;
            background-position: center;
          }

          .span {
            color: #fff;
            background: @red-color;
            bottom: 5px;
            right: 5px;
            position: absolute;
            border-radius: 10px;
            padding: 2px 10px;
            font-size: 10px;
          }
        }

        .text {
          padding: 5px;
          .span {
            color: #fff;
            background: @red-color;
            border-radius: 10px;
            padding: 2px 10px;
            font-size: 10px;
            margin-bottom: 5px;
            display: none;
          }
          .p1 {
            font-size: 15px;
            color: #333;
            margin-bottom: 5px;
            text-overflow: ellipsis;
            display: -webkit-box;
            -webkit-line-clamp: 2; //多行在这里修改数字即可
            overflow: hidden;
            /* autoprefixer: ignore next */
            -webkit-box-orient: vertical;
          }

          .p2 {
            font-size: 15px;
            color: #e62129;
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
          background-size: 40%;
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
          background-size: 40%;
          background-position:top 3px right -2px;
          background-repeat: no-repeat;
        }
      }
    }
  }

  .shopList_type2.list {
    ul {
      grid-template-columns: 1fr;

      li {
        margin-right: 0px;
        display: flex;
        padding: 15px 12px;
        .img {
          width: 100px;
          height: 100px;
          padding-bottom: 0px;
          border-radius: 10px;
          overflow: hidden;
          .span{
            display: none
          }
        }
        .text{
          flex:1;
          padding-left: 10px;
          .span{
            display: inline-block;

          }
        }
      }
    }
  }
</style>


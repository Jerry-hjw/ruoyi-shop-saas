<template>
  <div class="shopList_type3">
    <van-empty v-if="!shopList.length" description="暂无商品" />
    <ul>
      <li
        v-for="obj in shopList" :key="obj.name"
        :class="getClass(obj)"
      >
        <div class="img">
          <!-- <div class="img_soldOut" v-if="(1-obj.stock/obj.total_stock)*100 == 100"></div> -->
          <img :src=getImg(obj.pic) alt="">
        </div>
        <div class="text">
          <p class="p1">{{ obj.name }}</p>
          <div class="text_div">
            <div class="left">
              <div class="progress">
                <span class="span" :style="{width:(1-obj.stock/obj.total_stock)*100+'%'}"></span>
                <span class="text" :class="(1-obj.stock/obj.total_stock)*100<65?'black':''">已抢{{ toFixed(((1-obj.stock/obj.total_stock)*100))}}%</span>
              </div>
              <p class="p2">{{getCurrencyType()+ ' ' + obj.price }} <s>{{getCurrencyType()}} {{ obj.original_price }}</s></p>
            </div>
            <div class="right">
              <van-button v-if="obj.stock > 0 && status === 1" @click="go('/productDetailsSeckill/'+obj.id)">抢购</van-button>
              <van-button disabled v-else>抢购</van-button>
            </div>
          </div>

        </div>
      </li>
    </ul>
  </div>
</template>

<script>
  import {getCurrency} from "@/api/api"
import {getImgUrl} from "@/api/api.js"
import {toFixed} from "@/utils/common";

  export default {
    name: 'shopListTypeThree',
    props: ['shopList','status'],
    mixins: [],
    components: {
    },
    data() {
      return {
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
     getCurrencyType(){
        return getCurrency();
      },
      go(page) {
        this.$router.push(page);
      },
      getImg(imgPath) {
        return imgPath?getImgUrl() + imgPath:null;
      },
      toFixed(value){
        return toFixed(value)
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
  .shopList_type3{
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
          .img_soldOut{
            position: absolute;
            left: 0px;
            top: 0px;
            width: 100%;
            height: 100%;
            z-index: 1;
            background-image: url('~@/assets/icon/icon_soldOut.png');
            background-size:  auto 35%;
            background-repeat: no-repeat;
            background-position: center center;
            background-color: rgba(0, 0, 0, 0.5);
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
          .p1{
            font-size: 15px;
            color:#333;
            margin-bottom: 10px;
          }
          .text_div{
            display: flex;
            justify-content: space-between;
            align-items: flex-end;
            .left{
              .progress{
                position: relative;
                width: 130px;
                height: 15px;
                border-radius: 15px;
                background:#f3f3f3;
                overflow: hidden;
                font-size: 12px;
                margin-bottom: 10px;
                .span{
                  position: absolute;
                  left: 0;
                  top: 0;
                  height: 100%;
                  background:@red-color ;
                  width: 35%;
                  border-radius: 15px;
                }
                .text{
                  position: absolute;
                  left: 0;
                  z-index: 1;
                  top: 1px;
                  font-size: 0.7em;
                  color: #fff;
                  margin-left:7px;
                  line-height: 15px;
                }
                .text.black{
                  color: #000;
                }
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
            .right{
              .van-button{
                line-height: 30px;
                height: 30px;
                border-radius: 5px;
                color: #000000;
              }
              .van-button:disabled{
                color: #333;
                background: #e5e5e5;
                border-color: #e5e5e5;
              }
            }
          }
        }
      }
      .sellOut{
        .img{
          position: relative;
        }
        .img:after{
          content: " ";
          position: absolute;
          width: 100%;
          height: 100%;
          background: #000;
          left: 0;
          top: 0;
          background: url('~@/assets/sellOut.png');
          background-size: 60%;
          background-position: top 3px right -1px;
          background-repeat: no-repeat;

        }
      }
      .collection{
        .img{
          position: relative;
        }
        .img:after{
          content: " ";
          position: absolute;
          width: 100%;
          height: 100%;
          background: #000;
          left: 0;
          top: 0;
          background: url('~@/assets/collection.png');
          background-size: 60%;
          background-position: top 3px right -1px;
          background-repeat: no-repeat;

        }
      }
    }
  }

</style>


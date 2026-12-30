<template>
  <div class="address-container">
    <van-list
      v-model="collectionPullRefresh.loading"
      :finished="collectionPullRefresh.finished"
      finished-text="没有更多了"
      @load="onLoadCollectionList()"
    >
      <div v-for="obj in collectionPullRefresh.totalList" class="cart-list flexContainer" :class="getClass(obj)">
        <div class="cart-list-left" @click="go(obj)">
          <div class="cart-list-left">
            <div class="img">
              <img :src="getImgUrl(obj.product_pic)" alt=""/>
            </div>

            <!--            <van-image-->
            <!--              :src="getImgUrl(obj.pic)"-->
            <!--              :error-icon="defaultIcon"-->
            <!--            />-->
          </div>
        </div>
        <div class="flexAuto cart-list-right" @click="go(obj)">
          <div class="cart-list-right-top flexContainer">
            <div class="cart-list-right-title flexAuto">{{ obj.product_name }}</div>
          </div>
          <div class="collection-amount">
            <span class="goods-amount">{{getCurrencyType()+ ' ' +  obj.product_price }}</span>
            <span class="init-address">{{ obj.warehouse_type | getWarehouseNameByType }}</span>
            <span v-if="obj.effective === false" class="init-address">已失效</span>
          </div>
        </div>
        <div
          class="flexContainer flexCenter collection-btn"
          @click="collectionE(obj.id)"
        >
          <van-icon
            name="star"
            color="#f7575e"
            size="20"
          />
        </div>
      </div>
    </van-list>
  </div>
</template>

<script>
import {getCurrency} from "@/api/api"
  import {getCollectionList, getCollectionTotal, cancelCollect} from "@/api/shop/collection"
  import {Dialog} from 'vant';
  import {getImgUrl} from "@/api/api";
  import defaultIcon from "@/assets/icon/noPicture.jpg";
  import {WarehouseType} from "@/enums/productEnum"

  export default {

    name: 'CollectionList',

    mixins: [],

    components: {},

    props: {
      type: Number
    },

    data() {
      return {
        defaultIcon: defaultIcon,

        collectionPullRefresh: {
          total: null,
          list: [],
          totalList: [],
          loading: false,
          finished: false,
          refreshing: false,
        },

        params: {
          type: this.type,
          currentPage: 1,
          pageSize: 10,
        }
      }
    },

    computed: {},

    watch: {},

    created() {
    },

    mounted() {
    },

    destroyed() {
    },

    filters: {
      getWarehouseNameByType(code) {
        for (const o of WarehouseType) {
          if (o.code === code) {
            return o.name;
          }
        }
      }
    },

    methods: {
     getCurrencyType(){
        return getCurrency();
      },
      onLoadCollectionList() {
        setTimeout(() => {
          // alert('当前页：' + this.params.currentPage);
          const params = {
            'current_page': this.params.currentPage,
            'page_size': this.params.pageSize,
            'type': this.params.type === -1 ? null : this.params.type
          };
          getCollectionList(params).then(response => {
            const list = response.data.body.collection_model_list;
            const total = response.data.body.total;

            console.log(response);
            for (let i = 0; i < list.length; i++) {
              this.collectionPullRefresh.totalList.push(list[i]);
            }

            // 加载状态结束
            this.collectionPullRefresh.loading = false;

            // 数据全部加载完成
            if (total === this.collectionPullRefresh.totalList.length) {
              this.collectionPullRefresh.finished = true;
            } else {
              this.params.currentPage += 1;
            }
          });
        }, 500);
      },
      go(obj) {
        // console.log(obj)
        if (obj && obj.effective !== false) {
          if (obj.type === 0) {
            // 普通商品
            this.$router.push({path: '/productDetails/' + obj.warehouse_type + '/' + obj.product_id});
          } else if (obj.type === 1) {
            // 精选活动
            this.$router.push('/productDetailsActivity/' + obj.activity_product_id)
          } else if (obj.type === 2) {
            // 秒杀活动
            this.$router.push('/productDetailsSeckill/' + obj.seckill_product_id)
          }
        }
      },
      back() {
        this.$router.back()
      },
      getImgUrl(name) {
        return getImgUrl() + name;
      },
      collectionE(id) {
        const that = this;
        Dialog.confirm({title: '取消收藏'})
          // click confirm
          .then(() => {

            // 1、取消收藏
            cancelCollect({'collection_id_array': [id]}).then(response => {
              // 2、取消收藏后重新获取 总收藏数并传给父组件
              getCollectionTotal({}).then(response => {
                const allCollectTotal = response.data.body.all_collect_total;
                console.log('allCollectTotal', allCollectTotal);
                that.$emit("updateAllCollectTotal", allCollectTotal);
              });
            });

            // 3、重新搜索收藏列表
            that.resetCollectionList();

          })
          // click cancel
          .catch(() => {
          });
      },
      resetCollectionList() {
        this.params.currentPage = 1;
        this.collectionPullRefresh.finished = false;
        this.collectionPullRefresh.totalList = [];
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

  /deep/ .van-hairline--bottom::after {
    border-bottom-width: 0;
  }

  .header {
    background: @primary-color;
  }

  .cart-header-right {
    color: #fff;
  }

  .cart-body {
    padding: 0 15px 0;
  }

  .bg-extend {
    background: @primary-color;
    width: 100%;
    height: 70px;
    border-bottom-right-radius: 20px;
    border-bottom-left-radius: 20px;
    padding: 0 15px;
  }

  .cart-footer {
    max-width: 750px;
    position: fixed;
    bottom: 0px;
    padding: 10px 15px;
    background: #fff;
    width: 100%;
    border-top-left-radius: 10px;
    border-top-right-radius: 10px;
    box-shadow: 0 0 5px #ccc;
  }

  .cart-btn {
    width: 33%;
    height: 36px;
    line-height: 36px;
    color: #fff;
    text-align: center;
    background: #e62129;
    border-radius: 5px;
  }

  .cart-total {
    flex-wrap: wrap;
    align-items: center;
    justify-content: flex-start;
    font-size: 12px;
    margin-right: 10px;

    span {
      color: #e62129;
      font-size: 16px;
      margin-right: 10px;
    }
  }

  .sub-warehouse {
    margin: 0 10px 10px;
  }

  .order-container {
    margin: 0px 15px 10px;
  }

  .address-container {
    background: #fff;
    border-radius: 10px;
    padding: 10px;
    margin-bottom: 15px;
  }

  .address-container-list {
    padding: 0px 0 10px 10px;
    border-bottom: 1px solid #f4f4f4;
  }

  .address-container-list:last-child {
    padding-bottom: 0px;
    border-bottom: none;
  }

  .address-title {
    font-weight: 600;
    font-size: 15px;
    margin-bottom: 5px;
  }

  .address-left {
    img {
      width: 20px;
      margin-right: 5px;
    }
  }

  .address-right {
    img {
      width: 8px;
      margin-left: 10px;
    }
  }

  .address-center {
    line-height: 25px;
  }

  .collection-btn {
    padding: 0 10px;
  }

  .init-address {
    padding: 1px 5px;
    color: #fe6f61;
    border-radius: 10px;
    font-size: 12px;
    border: 1px solid #fe6f61;
    display: inline-block;
  }

  .collection-amount {
    align-items: center;
    display: inline-block;
  }

  .goods-amount {
    color: #ee0a24;
    font-size: 16px;
    line-height: 20px;
    margin-right: 5px;
  }

  .cart-list-left {
    .img {
      width: 75px;
      height: 75px;
      margin-right: 10px;
      img{
        display: block;
        width: 100%;
        height: 100%;
        object-fit: contain;
      }
    }
  }

  .cart-list {
    border-bottom: 1px solid #f4f4f4;
  }

  .cart-list:last-child {
    padding-top: 10px;
    border-bottom: none;
  }

  .cart-list-right-title {
    font-weight: 500;
    line-height: 20px;
    height: 40px;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    margin-bottom: 5px;
  }

  .cart-list-right-top-right {
    margin-left: 10px;
    text-align: right;
  }

  .cart-list-right-total {
    color: #999;
  }

  .coupon-left {
  }

  .coupon-right {
    justify-content: flex-end;
    color: #999;
  }

  .goods-list {
    margin-bottom: 5px;
    color: #333;

    .address-right {
      color: #333;
    }
  }

  .amount-red {
    color: #e62129 !important;
  }

  .collection_p1 {
    font-size: 15px;
    color: #666;
    margin: 10px;
  }

  .collection-tab {
    margin-bottom: 15px;
    border-radius: 10px;
    overflow: hidden;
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
  @media screen and (max-width: 320px) {
    .cart-btn {
      width: 25%;
    }
  }
</style>


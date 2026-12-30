<template>
  <div class="allContainer cart">
    <van-nav-bar
      class="header"
      title="购物车"
      left-text="" left-arrow @click-left="back"
    >
      <template #right>
<!--        <div class="cart-header-right">管理</div>-->
      </template>
    </van-nav-bar>
    <div class="wrapper">
      <div class="cart-body">
        <van-empty
          v-if="getMemberCartItemModels.get_member_cart_item_bonded_models.length<1
        && getMemberCartItemModels.get_member_cart_item_domestic_models.length<1
        && getMemberCartItemModels.get_member_cart_item_overseas_models.length<1"
                   description="购物车空空如也，快去选购商品吧~" />
        <div class="bondedWarehouse">
          <div class="sub-warehouse" v-if="getMemberCartItemModels.get_member_cart_item_bonded_models && getMemberCartItemModels.get_member_cart_item_bonded_models.length>0">
            <van-checkbox
              v-model="bonded"
              @click="checks(0)"
            >保税仓</van-checkbox>
          </div>
          <template  v-for="(obj, index) in getMemberCartItemModels.get_member_cart_item_bonded_models">
            <div :class="getClass(obj)" v-if="obj.status === 1" v-model="obj[index]">
              <div class="flexContainer flexCenter">
                <div class="cart-checkbox">
                  <van-checkbox
                    v-model="checked.bondedChecked[index]"
                    checked-color="#f7575e"
                  ></van-checkbox>
                </div>
                <div class="cart-list-right flexContainer flexCenter flexAuto">
                  <div class="img">
                    <van-image
                      :src=getImgUrl(obj.product_pic)
                      :error-icon="defaultIcon"
                    />
                  </div>
                  <div class="flexAuto cart-main">
                    <div class="cart-title" @click="toShopdetail(obj,0)">{{obj.product_name}}</div>
                    <div class="cart-title" v-show="obj.product_attr" @click="toShopdetail(obj,0)">{{obj.product_attr}}</div>
                    <div class="flexContainer flexBetween amount">
                      <div class="cart-amount">{{getCurrencyType()+ ' ' + obj.price}}</div>
                      <div>
                        <van-stepper
                          v-model="obj.quantity"
                          min="1"
                          integer
                          @change="changeQuantity(obj)"
                          input-width="25px" button-size="22px"
                        />
                      </div>
                    </div>

                  </div>
                </div>
              </div>
              <div class="del-right">
                <div class="cart-del flexContainer flexCenter" @click="deleteCart(obj,index,0)">
                  <img
                    src="../assets/icon/icon_del.png"
                    alt=""
                  > 删除
                </div>

              </div>

            </div>

            <div class="cart-list cart-disabled" v-else v-model="obj[index]">
              <div class="flexContainer flexCenter">
                <div class="cart-checkbox">
                  <van-checkbox
                    v-model="checked.bondedChecked[index]"
                    checked-color="#f7575e"
                    disabled
                  ></van-checkbox>
                </div>
                <div class="cart-list-right flexContainer flexCenter flexAuto">
                  <div class="img">
                    <van-image
                      :src=getImgUrl(obj.product_pic)
                      :error-icon="defaultIcon"
                    />
                  </div>
                  <div class="flexAuto cart-main">
                    <div class="cart-title">{{obj.product_name}}</div>
                    <div class="cart-title" v-show="obj.product_attr">{{obj.product_attr}}</div>
                    <div class="flexContainer flexBetween amount">
                      <div class="cart-amount-disabled">失效</div>
                      <div>
                        <van-stepper
                          v-model="obj.quantity"
                          min="1"
                          integer
                          disabled
                          input-width="25px" button-size="22px"
                        />
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div class="del-right">
                <div class="cart-del flexContainer flexCenter" @click="deleteCart(obj,index,0)">
                  <img
                    src="../assets/icon/icon_del.png"
                    alt=""

                  > 删除
                </div>

              </div>

            </div>
          </template>
        </div>
        <div class="domesticWarehouse">
          <div class="sub-warehouse" v-if="getMemberCartItemModels.get_member_cart_item_domestic_models && getMemberCartItemModels.get_member_cart_item_domestic_models.length>0">
            <van-checkbox
              v-model="domestic"
              @click="checks(1)"
            >国内仓</van-checkbox>
          </div>
          <template  v-for="(obj, index) in getMemberCartItemModels.get_member_cart_item_domestic_models">
            <div :class="getClass(obj)" v-if="obj.status === 1">
              <div class="flexContainer flexCenter">
                <div class="cart-checkbox">
                  <van-checkbox
                    v-model="checked.domesticsChecked[index]"
                    checked-color="#26c0b7"
                  ></van-checkbox>
                </div>
                <div class="cart-list-right flexContainer flexCenter flexAuto">
                  <div class="img">
                    <van-image
                      :src=getImgUrl(obj.product_pic)
                      :error-icon="defaultIcon"
                    />
                  </div>
                  <div class="flexAuto cart-main">
                    <div class="cart-title" @click="toShopdetail(obj,1)">{{obj.product_name}}</div>
                    <div class="cart-title" @click="toShopdetail(obj,1)" v-show="obj.product_attr">{{obj.product_attr}}</div>
                    <div class="flexContainer flexBetween amount">
                      <div class="cart-amount">{{getCurrencyType()+ ' ' + obj.price}}</div>
                      <div>
                        <van-stepper
                          v-model="obj.quantity"
                          min="1"
                          integer
                          @change="changeQuantity(obj)"
                          input-width="25px" button-size="22px"
                        />
                      </div>
                    </div>

                  </div>
                </div>
              </div>
              <div class="del-right">
                <div class="cart-del flexContainer flexCenter" @click="deleteCart(obj,index,1)">
                  <img
                    src="../assets/icon/icon_del.png"
                    alt=""

                  > 删除
                </div>

              </div>

            </div>

            <div class="cart-list cart-disabled" v-else>
              <div class="flexContainer flexCenter">
                <div class="cart-checkbox">
                  <van-checkbox
                    v-model="checked.domesticsChecked[index]"
                    checked-color="#f7575e"
                    disabled
                  ></van-checkbox>
                </div>
                <div class="cart-list-right flexContainer flexCenter flexAuto">
                  <div class="img">
                    <van-image
                      :src=getImgUrl(obj.product_pic)
                      :error-icon="defaultIcon"
                    />
                  </div>
                  <div class="flexAuto cart-main">
                    <div class="cart-title">{{obj.product_name}}</div>
                    <div class="cart-title" v-show="obj.product_attr">{{obj.product_attr}}</div>
                    <div class="flexContainer flexBetween amount">
                      <div class="cart-amount-disabled">失效</div>
                      <div>
                        <van-stepper
                          v-model="obj.quantity"
                          min="1"
                          integer
                          disabled
                          input-width="25px" button-size="22px"
                        />
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div class="del-right">
                <div class="cart-del flexContainer flexCenter" @click="deleteCart(obj,index,1)">
                  <img
                    src="../assets/icon/icon_del.png"
                    alt=""

                  > 删除
                </div>

              </div>

            </div>
          </template>
        </div>
        <div class="overseasWarehouse">
          <div class="sub-warehouse"  v-if="getMemberCartItemModels.get_member_cart_item_overseas_models && getMemberCartItemModels.get_member_cart_item_overseas_models.length>0">
            <van-checkbox
              v-model="overseas"
              @click="checks(2)"
            >海外仓</van-checkbox>
          </div>
          <template  v-for="(obj, index) in getMemberCartItemModels.get_member_cart_item_overseas_models">
            <div :class="getClass(obj)" v-if="obj.status === 1">
              <div class="flexContainer flexCenter">
                <div class="cart-checkbox">
                  <van-checkbox
                    v-model="checked.overseasChecked[index]"
                    checked-color="#7524b9"
                  ></van-checkbox>
                </div>
                <div class="cart-list-right flexContainer flexCenter flexAuto">
                  <div class="img">
                    <van-image
                      :src=getImgUrl(obj.product_pic)
                      :error-icon="defaultIcon"
                    />
                  </div>
                  <div class="flexAuto cart-main">
                    <div class="cart-title" @click="toShopdetail(obj,2)">{{obj.product_name}}</div>
                    <div class="cart-title" @click="toShopdetail(obj,2)" v-show="obj.product_attr">{{obj.product_attr}}</div>
                    <div class="flexContainer flexBetween amount">
                      <div class="cart-amount">{{getCurrencyType()+ ' ' + obj.price}}</div>
                      <div>
                        <van-stepper
                          v-model="obj.quantity"
                          min="1"
                          integer
                          @change="changeQuantity(obj)"
                          input-width="25px" button-size="22px"
                        />
                      </div>
                    </div>

                  </div>
                </div>
              </div>
              <div class="del-right">
                <div class="cart-del flexContainer flexCenter" @click="deleteCart(obj,index,2)">
                  <img
                    src="../assets/icon/icon_del.png"
                    alt=""

                  > 删除
                </div>

              </div>

            </div>

            <div class="cart-list cart-disabled" v-else>
              <div class="flexContainer flexCenter">
                <div class="cart-checkbox">
                  <van-checkbox
                    v-model="checked.overseasChecked[index]"
                    checked-color="#f7575e"
                    disabled
                  ></van-checkbox>
                </div>
                <div class="cart-list-right flexContainer flexCenter flexAuto">
                  <div class="img">
                    <van-image
                      :src=getImgUrl(obj.product_pic)
                      :error-icon="defaultIcon"
                    />
                  </div>
                  <div class="flexAuto cart-main">
                    <div class="cart-title">{{obj.product_name}}</div>
                    <div class="cart-title" v-show="obj.product_attr">{{obj.product_attr}}</div>
                    <div class="flexContainer flexBetween amount">
                      <div class="cart-amount-disabled">失效</div>
                      <div>
                        <van-stepper
                          v-model="obj.quantity"
                          min="1"
                          integer
                          disabled
                          input-width="25px" button-size="22px"
                        />
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div class="del-right">
                <div class="cart-del flexContainer flexCenter" @click="deleteCart(obj,index,2)">
                  <img
                    src="../assets/icon/icon_del.png"
                    alt=""

                  > 删除
                </div>

              </div>

            </div>
          </template>
        </div>
      </div>

    </div>
    <div class="cart-footer flexContainer flexCenter">
      <div class="flexAuto cart-total flexContainer">
        <div>总价：<span>{{getCurrencyType()+ ' ' + totalPrice}}</span></div>
        <div v-if="totalQuantity!=0">数量：{{totalQuantity}}</div>
      </div>
      <div class="cart-btn" @click="buy">购买</div>
    </div>
    <!-- <CustomerService /> -->
    <Tabbar />
  </div>
</template>

<script>
import { getMemberCartItem,updateCart,deleteCart,checkInventory } from "@/api/shop/cart.js"
import tabbar from "@/layouts/tabbar"
import CustomerService from "@/components/customerService"
import chat from "@/assets/icon/chat.png"
import {getImgUrl} from "@/api/api";
import {setCartIdsCookie} from '@/utils/auth'
import {Dialog} from "vant";
import defaultIcon from "@/assets/icon/noPicture.jpg";
import {toFixed} from '@/utils/common'
import {getCurrency} from "@/api/api"


export default {

  name: 'cart',

  mixins: [],

  components: {
    Tabbar: tabbar,
    CustomerService
  },

  props: {},

  data() {
    return {
      defaultIcon: defaultIcon,
      chat: chat,
      checked:{
        bondedChecked: [],
        domesticsChecked: [],
        overseasChecked: [],
      },

      getMemberCartItemModels:[],
      totalPrice:0,
      totalQuantity:0,
      bonded:false,
      domestic:false,
      overseas:false,
      isPlaceOrder:false
    }
  },

  computed: {

  },

  watch: {
    getMemberCartItemModels: {
      handler: function () {
        console.log("this.getMemberCartItemModels:", this.getMemberCartItemModels);
        this.setTotalPriceAndQuantity();
        this.watchChecks()
      },
      deep: true
    },
    checked: {
      handler: function () {
        console.log("this.checked:", this.checked);
        this.setTotalPriceAndQuantity();
        this.watchChecks()
      },
      deep: true
    },
  },

  created() {
    this.initMemberCartItem();
    this.bonded = false;
    this.domestic = false;
    this.overseas = false;
  },

  mounted() {
  },

  destroyed() {
  },

  beforeRouteEnter (to, from, next) {
    next(vm=>{          //  这里的vm指的就是vue实例，可以用来当做this使用
      console.log(from)
      if (from.path === '/placeOrder') {
        vm.isPlaceOrder = true;
      }
    })
  },

  beforeRouteLeave (to, from, next) {
    if (to.name === 'productDetails' || to.name === 'productDetailsActivity' || to.name === 'productDetailsSeckill') {
      to.meta.isUseCache = true;
    }
    next();
  },

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    back() {
       if(this.isPlaceOrder){
         this.$router.push("/index");
         return ;
       }
      this.$router.back()
    },
    initMemberCartItem(){
      let that = this
      getMemberCartItem().then(response => {
        console.log("getMemberCartItem::",response)
        this.getMemberCartItemModels = response.body;
        that.initCheck();
        that.setSelectIds();
      });
    },
    changeQuantity(obj){
      console.log("changeQuantity:",obj)
      updateCart({id:obj.id,quantity:obj.quantity}).then(response => {
        console.log("this.getMemberCartItemModels:", this.getMemberCartItemModels);
      });
    },
    //删除对应商品
    deleteCart(obj,index,warehouseType){
      if(warehouseType == 0){
        this.checked.bondedChecked[index] = false;
        this.checked.bondedChecked.splice(index,1);
      }else if(warehouseType == 1){
        this.checked.domesticsChecked[index] = false;
        this.checked.domesticsChecked.splice(index,1);
      }else{
        this.checked.overseasChecked[index] = false;
        this.checked.overseasChecked.splice(index,1);
      }
      deleteCart({id:obj.id}).then(response => {
        if(response.head.code === "00"){
          this.deleteCartDiv(index,warehouseType);
        }
      });
    },
    //删除对应商品div
    deleteCartDiv(index,warehouseType){
      if(warehouseType == 0){
        this.getMemberCartItemModels.get_member_cart_item_bonded_models.splice(index,1);
      }else if(warehouseType == 1){
        this.getMemberCartItemModels.get_member_cart_item_domestic_models.splice(index,1);
      }else{
        this.getMemberCartItemModels.get_member_cart_item_overseas_models.splice(index,1);
      }
    },
    //统计商品总价和总数量
    setTotalPriceAndQuantity(){
      this.totalPrice = 0;
      this.totalQuantity = 0;
      let bondeds = this.getMemberCartItemModels.get_member_cart_item_bonded_models;
      let domestics = this.getMemberCartItemModels.get_member_cart_item_domestic_models;
      let overseas = this.getMemberCartItemModels.get_member_cart_item_overseas_models;
      this.setTotalPriceAndQuantityToWareHouse(this.checked.bondedChecked,bondeds)
      this.setTotalPriceAndQuantityToWareHouse(this.checked.domesticsChecked,domestics)
      this.setTotalPriceAndQuantityToWareHouse(this.checked.overseasChecked,overseas)
    },
    setTotalPriceAndQuantityToWareHouse(obj,warehouse){
      console.log("obj:",obj)
      console.log("warehouse:",warehouse)
      if(obj == null || !obj || obj.length<1){
        return ;
      }
      let totalPrice = parseFloat(this.totalPrice);
      for(var i = 0;i<obj.length;i++){
        console.log("obj[i]:",obj[i]);
        if(!obj[i] || !warehouse[i] || warehouse[i] == null){
          continue ;
        }
        this.totalQuantity = parseInt(this.totalQuantity) + parseInt(warehouse[i].quantity);
        totalPrice = totalPrice + warehouse[i].quantity*warehouse[i].price;
      }
      this.totalPrice = toFixed(totalPrice);
    },
    initCheck() {
      let bondeds = this.getMemberCartItemModels.get_member_cart_item_bonded_models;
      let domestics = this.getMemberCartItemModels.get_member_cart_item_domestic_models;
      let overseas = this.getMemberCartItemModels.get_member_cart_item_overseas_models;
      for (let i = 0; i < bondeds.length; i++) {
        this.checked.bondedChecked[i] = false
      }
      for (let i = 0; i < domestics.length; i++) {
        this.checked.domesticsChecked[i] = false
      }
      for (let i = 0; i < overseas.length; i++) {
        this.checked.overseasChecked[i] = false
      }
    },
    checks(type){
      let newValue = false;
      if(type == 0){
        if(this.bonded){
          newValue = true
        }
        this.bonded = newValue;

        //设置值
        console.log('触发set方法',newValue)
        for(var i = 0;i<this.getMemberCartItemModels.get_member_cart_item_bonded_models.length;i++){
          if(this.getMemberCartItemModels.get_member_cart_item_bonded_models[i].status == 0){
            continue;
          }
          this.checked.bondedChecked[i] = newValue
        }

      }else if(type == 1){
        if(this.domestic){
          newValue = true
        }
        this.domestic = newValue;
        //设置值
        console.log('触发set方法',newValue)
        for(var i = 0;i<this.getMemberCartItemModels.get_member_cart_item_domestic_models.length;i++){
          if(this.getMemberCartItemModels.get_member_cart_item_domestic_models[i].status == 0){
            continue;
          }
          console.log("this.checked.domesticsChecked[i]:",this.checked.domesticsChecked[i])
          console.log("this.checked:",this.checked)
          this.checked.domesticsChecked[i] = newValue
        }
      }else{
        if(this.overseas){
          newValue = true
        }
        this.overseas = newValue;
        //设置值
        console.log('触发set方法',newValue)
        for(var i = 0;i<this.getMemberCartItemModels.get_member_cart_item_overseas_models.length;i++){
          if(this.getMemberCartItemModels.get_member_cart_item_overseas_models[i].status == 0){
            continue;
          }
          this.checked.overseasChecked[i] = newValue
        }
      }
      this.setTotalPriceAndQuantity();
    },
    watchChecks(){
      if(this.checked.bondedChecked.length > 0){
        this.bonded = this.checked.bondedChecked.every(item=>item);
      }
      if(this.checked.domesticsChecked.length > 0){
        this.domestic = this.checked.domesticsChecked.every(item=>item);
      }
      if(this.checked.overseasChecked.length > 0){
        this.overseas = this.checked.overseasChecked.every(item=>item);
      }
    },
    toShopdetail(obj, warehouseType) {
      if(obj.activity_type === 1){
        this.$router.push({ path: '/productDetailsActivity/' + obj.activity_product_id });
      }else if(obj.activity_type === 2){
        this.$router.push({ path: '/productDetailsSeckill/' + obj.seckill_product_id });
      }else{
        this.$router.push({ path: '/productDetails/' + warehouseType + '/' + obj.product_id });
      }
    },
    buy(){
      if(!this.checkWarehouses()){
        Dialog.alert({
          message: '只能同时购买一个仓库的商品',
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        })
        return false;
      }
      console.log("this.getMemberCartItemModels:",this.getMemberCartItemModels);
      var ids = "";
      ids = this.setIds(ids,this.checked.bondedChecked,this.getMemberCartItemModels.get_member_cart_item_bonded_models);
      ids = this.setIds(ids,this.checked.domesticsChecked,this.getMemberCartItemModels.get_member_cart_item_domestic_models);
      ids = this.setIds(ids,this.checked.overseasChecked,this.getMemberCartItemModels.get_member_cart_item_overseas_models);
      console.log("ids:",ids)
      if(ids == "" || !ids){
        Dialog.alert({
          message: '请选择购买商品',
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        })
        return false;
      }
      if(this.bonded) {
        Dialog.confirm({
          title: "提示",
          message: "您好。感谢您对酒微仓商品的信任。跨境电商进口商品等同于境外购买商品，故商品本身可能无中文标签或中文说明书。您可以通过商品详情页查看中文标签及说明。如有疑问，请通过客服联络我们。",
        })
          .then(() => {
            this.checkInventory(ids);
          })
          .catch(() => {
            // on cancel
          });
      }else{
        this.checkInventory(ids);
      }


    },
    checkInventory(ids){
      checkInventory({cart_item_ids:ids}).then(response => {
        console.log("checkInventory:", response);
        if(response.head.code == "00"){
          if(response.body.result){
            setCartIdsCookie(ids);
            this.$router.push({ name: 'placeOrder',params:{type:1}})
          }else{
            Dialog.alert({
              message: response.body.name + ' 库存不足',
              confirmButtonText:"确定",
              confirmButtonColor:"#000"
            })
          }
        }else{
          Dialog.alert({
            message: response.head.message,
            confirmButtonText:"确定",
            confirmButtonColor:"#000"
          })
        }

      });
    },
    checkWarehouses(){
      var i = 0;
      if(this.checked.bondedChecked.indexOf(true) != -1){
        i++;
      }
      if(this.checked.domesticsChecked.indexOf(true) != -1){
        i++;
      }
      if(this.checked.overseasChecked.indexOf(true) != -1){
        i++;
      }
      return i < 2;
    },
    setIds(ids,obj,warehouseList){
      for(var i=0;i<obj.length;i++){
        if(obj[i]){
          ids = ids + ',' + warehouseList[i].id
        }
      }
      return ids;
    },
    getImgUrl(name){
      return getImgUrl() + name;
    },
    toFixedPrice(value){
      return toFixed(value)
    },
    getClass(obj) {
      if (obj.is_collection === 0) {
        return "cart-list collection"
      } else if (obj.stock_quantity === 0 || obj.stock_quantity == null) {
        return "cart-list sellOut"
      } else {
        return "cart-list"
      }
    },
    //再下一单预选商品
    setSelectIds(){
       let warehouseType = this.$route.params.warehouseType;
       if(warehouseType == null){
         return ;
       }else if(warehouseType == 0){
         this.setCheckIds(this.$route.params.ids,this.getMemberCartItemModels.get_member_cart_item_bonded_models,this.checked.bondedChecked);
       }else if(warehouseType == 1){
         this.setCheckIds(this.$route.params.ids,this.getMemberCartItemModels.get_member_cart_item_domestic_models,this.checked.domesticsChecked);
       }else if(warehouseType == 2){
         this.setCheckIds(this.$route.params.ids,this.getMemberCartItemModels.get_member_cart_item_overseas_models,this.checked.overseasChecked);
       }
    },
    setCheckIds(ids,list,checkList){
       var ids = ids.split(",");
       for(let id of ids){
         for(var i=0;i<list.length;i++){
           if(list[i].id == id){
             checkList[i] = true;
           }
         }
       }
    }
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
  height: 100px;
  border-bottom-right-radius: 20px;
  border-bottom-left-radius: 20px;
  padding: 0 15px;
}
.cart-number {
  line-height: 20px;
  text-align: right;
  color: #fff;
}
.cart-body {
  margin: 10px 0 0;
  height: calc(100vh - 165px);
  overflow: auto;
}
.cart-list {
  background: #fff;
  border-radius: 10px;
  padding: 15px 10px 10px;
  margin: 0 10px 15px;

  .cart-list-right {
    align-items: flex-start;
  }
  .cart-img {
    width: 80px;
    height: 80px;
    border-radius: 10px;
    overflow: hidden;
    margin-right: 10px;
    img {
      width: 100%;
      height: 100%;
      object-fit: contain;
    }
  }
  .cart-checkbox {
    margin-right: 5px;
  }
  .cart-main {
    .cart-title {
      color: #333;
      font-size: 14px;
      line-height: 20px;
      // height: 40px;
      max-height: 40px;
      display: -webkit-box;
      -webkit-box-orient: vertical;
      -webkit-line-clamp: 2;
      overflow: hidden;
      margin-bottom: 10px;
    }
    .cart-amount {
      color: #e62129;
      font-size: 16px;
      line-height: 28px;
      font-weight: 600;
    }
    /deep/ .van-stepper{
      width: 74px;
    }
    .amount{
      align-items: center;
    }
  }
  .del-right {
    display: flex;
    justify-content: flex-end;
  }
  .cart-del {
    margin-top: 10px;
    margin-right: 10px;
    line-height: 25px;
    color: #999;
    img {
      width: 15px;
      margin-right: 5px;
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
    background-size: 60%;
    background-position: top 3px right -1px;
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
    background-size: 60%;
    background-position: top 3px right -1px;
    background-repeat: no-repeat;
  }
}
.cart-disabled {
  background: #e6e6e6;
  .cart-amount-disabled {
    color: #333;
    padding: 0px 8px;
    border-radius: 20px;
    line-height: 24px;
    height: 24px;
    background: #c6c6c6;
    display: inline-block;
  }
}
.cart-footer {
  max-width: 750px;
  position: fixed;
  bottom: 30px;
  padding: 15px 15px 30px;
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

.bondedWarehouse,
.domesticWarehouse,
.overseasWarehouse{
  border-radius: 15px;
  margin-bottom: 10px;
  overflow: hidden;
  .sub-warehouse{
    background: #f7575e;
    padding: 5px 10px 5px;
    color:#fff;
    background-image: url('~@/assets/icon/icon_bondedWarehouse.png');
    background-size:auto 80%;
    background-position: right 10px bottom ;
    background-repeat: no-repeat;
    margin-bottom: 10px;
    /deep/ .van-checkbox__label{
      color:#fff
    }
    /deep/ .van-icon{
      border: 0px;
      background: #fff;
    }
    /deep/ .van-checkbox__icon--checked .van-icon:before{
      color: #f7575e;
    }
  }
}
.bondedWarehouse{
  background: #fee3e4;
}
.domesticWarehouse{
  background: #d1eeec;
  .sub-warehouse{
    background-image: url('~@/assets/icon/icon_domesticWarehouse.png');
    background-color: #26c0b7;
    /deep/ .van-checkbox__icon--checked .van-icon:before{
      color: #26c0b7;
    }
  }

}
.overseasWarehouse{
  background: #e6daee;
  .sub-warehouse{
    background-image: url('~@/assets/icon/icon_overseasWarehouse.png');
    background-color: #7524b9;
    /deep/ .van-checkbox__icon--checked .van-icon:before{
      color: #7524b9;
    }
  }
}
@media screen and (max-width: 369px) {
  .cart-list {

    .cart-main {
      .flexContainer {
        display: block;
      }
      /deep/ .van-stepper{
        width: 74px;
      }
    }

  }
}
@media screen and (max-width: 320px) {
  .cart-btn {
    width: 25%;
  }
}
.img {
  width: 80px;
  height: 80px;
  margin-right: 10px;
  overflow: hidden;
  border-radius: 10px;
  position: relative;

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
    width: 100%;
    height: 100%;
    object-fit: contain;
    background: url('~@/assets/icon/noPicture.jpg');
    background-size: cover;
    background-position: center;
  }
}
</style>


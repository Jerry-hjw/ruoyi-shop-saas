<template>
  <div class="cart">
    <div class="layout">
      <h1 class="cart_title">
        我的购物车（{{ view.totalNumber }}）
      </h1>
      <div class="cart_list">
        <div class="cart_li">
          <div class="cart_div">
            <el-checkbox v-model="isAllChecked" @change="allChecked" />
          </div>
          <div class="cart_div">全选</div>
          <div class="cart_div">商品信息</div>
          <div class="cart_div">单价（{{ getCurrency() }}）</div>
          <div class="cart_div">数量</div>
          <div class="cart_div">金额（{{ getCurrency() }}）</div>
          <div class="cart_div">操作</div>
        </div>
        <template v-for="(obj,i) in getMemberCartItemModels">
          <div v-if="obj.data.length" :key="i" class="cart_h1">
            <el-checkbox v-model="obj.isCheck" @change="warehouseChecked($event,obj.data)">
              <template v-if="obj.key=='get_member_cart_item_bonded_models'">保税仓</template>
              <template v-if="obj.key=='get_member_cart_item_domestic_models'">国内仓</template>
              <template v-if="obj.key=='get_member_cart_item_overseas_models'">海外仓</template>
            </el-checkbox>
          </div>
          <div v-for="item in obj.data" :key="item.id" class="cart_li" :class="[item.stock_quantity==0||item.stock_quantity==null?'sellOut':'',!item.is_collection?'collection':'',item.status != 1?'invalid':'']">
            <div class="cart_div">
              <span v-if="item.status != 1" class="span4">无效</span>
              <el-checkbox v-else v-model="item.check" @change="checkedCommodity($event,item,obj)" />
            </div>
            <div class="cart_div">
              <el-image :src="item.product_pic | getImg" class="shop_img">
                <div slot="error" class="image-slot">
                  <img src="~@/assets/icons/noPicture.png" alt="">
                </div>
              </el-image>
            </div>
            <div class="cart_div">
              <p :class="item.status != 1?'':'p1'" @click="item.status != 1?'':toShopdetail(item,obj.key)">{{ item.product_name }} <br>
                <template v-if="item.product_attr">
                  {{ item.product_attr }}<br>
                </template>
              </p>
            </div>
            <div class="cart_div">{{ item.price }}</div>
            <div class="cart_div">
              <el-input-number v-model="item.quantity" :min="1" :max="item.quantity>item.stock_quantity?item.quantity:item.stock_quantity" size="small" :disabled="item.status!=1" @change="updateCart(item)" />
              <p v-if="item.quantity>item.stock_quantity" class="red">
                <template v-if="item.stock_quantity<=0">
                  暂无库存
                </template>
                <template v-else>
                  已超出库存上限<br>
                  剩余:{{ item.stock_quantity }}
                </template>
              </p>
            </div>
            <div class="cart_div">
              {{ totalPrice(item.price,item.quantity) }}
            </div>
            <div class="cart_div">
              <span class="span2" @click="deleteCart(item.id,obj.data)">删除</span><br>
              <!-- <span class="span2" @click="clickFollow(item.id,obj.key)" v-if="item.is_collection!=0">移入我的收藏</span> -->
            </div>
          </div>
        </template>
        <el-empty v-if="view.totalNumber == 0" :image-size="150" description="购物车暂无商品,快去选购把~" />

        <div id="cart" class="cart_bottom" :class="scrollTopBtn?'cart_bottom_fixed':''">
          <div class="layout">
            <div class="left">
              <el-checkbox v-model="isAllChecked" @change="allChecked">全选</el-checkbox>
              <span class="span" @click="deleteSelect">删除选中商品</span>
              <!-- <span class="span">清除无效商品</span> -->
            </div>
            <div class="right">
              <div>
                <p class="p1">已选商品 <span class="span1">{{ view.checkedNumber }}</span> 件      总价（不含运费）：<span class="span2">{{ getCurrency() }}{{ toFixed(view.checkedAmout) }}</span></p>
              </div>

              <el-button type="primary" @click="buy">去结算</el-button>
            </div>
          </div>
        </div>
      </div>
      <RecommendList />
    </div>
  </div>
</template>

<script>
import { getMemberCartItem, updateCart, deleteCart, checkInventory } from '@/api/shop/cart.js'
import { cancelCollect, addCollect } from '@/api/shop/collection'
import Big from 'big.js'
import { setCartIdsCookie } from '@/utils/auth'
import { getCurrency } from '@/api/api'
import { mapActions } from 'vuex'
import RecommendList from '@/components/recommendList'
import { toFixed } from '@/utils/common'

export default {
  name: 'Cart',
  components: {
    RecommendList
  },
  props: [],
  data() {
    return {
      num: 0,
      data: [{}, {}, {}, {}],
      view: {
        totalNumber: 0, // 商品数量
        checkedAmout: 0, // 选中金额
        checkedNumber: 0 // 选中数量
      },
      isAllChecked: false,
      getMemberCartItemModels: {
      },
      cartItemIds: '',
      scrollTop: 0,
      scrollTopBtn: false,
      scrollTopTimer: null,
      getMemberCartItemModelsBefore: {}
    }
  },
  computed: {

  },
  async mounted() {
    this.init()
    var that = this
    setTimeout(() => {
      window.addEventListener('scroll', that.listenerTop)
    }, 1000)
  },
  methods: {
    ...mapActions([
      'loadingOpen',
      'loadingStop',
      'loadingHide'
    ]),
    back() {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page)
    },
    getCurrency() {
      return getCurrency()
    },
    async init() {
      await this.initMemberCartItem()
    },
    async initMemberCartItem() {
      this.loadingOpen()
      var response = await getMemberCartItem()
      this.loadingStop()
      if (response.head.code === '00') {
        var totalNumber = 0
        var list = []
        // response.body['get_member_cart_item_bonded_models'] = JSON.parse(JSON.stringify(response.body['get_member_cart_item_overseas_models']))
        // response.body['get_member_cart_item_domestic_models'] = JSON.parse(JSON.stringify(response.body['get_member_cart_item_overseas_models']))
        for (const i in response.body) {
          totalNumber += response.body[i].length
          const cartLists = []; const invalidLists = []
          for (const o of response.body[i]) {
            o.check = false
            if (o.status === 1) {
              cartLists.push(o)
            } else {
              invalidLists.push(o)
            }
          }
          list.push({ key: i, data: [...cartLists, ...invalidLists], isCheck: false })
        }
        this.getMemberCartItemModelsBefore = list
        this.setSelectIds()
        this.getMemberCartItemModels = this.getMemberCartItemModelsBefore
        this.view.totalNumber = totalNumber
        setTimeout(() => {
          this.checkAmout()
          this.updateScrollTop()
          this.listenerTop()
        }, 500)
      }
    },
    // 再下一单预选商品
    setSelectIds() {
      const warehouseType = this.$route.params.warehouseType
      if (warehouseType == null) {
        return
      } else if (warehouseType === 0) {
        this.getMemberCartItemModelsBefore[0].data = this.setCheckIds(this.$route.params.ids, this.getMemberCartItemModelsBefore[0].data)
      } else if (warehouseType === 1) {
        this.getMemberCartItemModelsBefore[1].data = this.setCheckIds(this.$route.params.ids, this.getMemberCartItemModelsBefore[1].data)
      } else if (warehouseType === 2) {
        this.getMemberCartItemModelsBefore[2].data = this.setCheckIds(this.$route.params.ids, this.getMemberCartItemModelsBefore[2].data)
      }
    },
    setCheckIds(idString, list) {
      var ids = idString.split(',')
      for (const id of ids) {
        for (var i = 0; i < list.length; i++) {
          if (list[i].id === Number(id)) {
            list[i].check = true
          }
        }
      }
      return list
    },
    warehouseChecked(event, obj) {
      for (var i of obj) {
        if (i.status === 1) { i.check = event }
      }
      this.checkAmout()
    },
    allChecked(val) {
      // console.log(val)
      for (var i of this.getMemberCartItemModels) {
        for (const item of i.data) {
          if (item.status === 1) {
            item.check = val
          }
        }
      }
      this.checkAmout()
    },
    checkedCommodity(event, item, obj) {
      this.checkAmout()
    },
    checkAmout() {
      var amout = 0
      var number = 0
      var cartItemIds = ''
      for (const i of this.getMemberCartItemModels) {
        let btn = true
        for (const item of i.data) {
          if (!item.check && item.status === 1) {
            btn = false
          }
          if (item.check && item.status === 1) {
            var total = this.totalPrice(item.price, item.quantity)
            number = new Big(number).plus(item.quantity)
            amout = new Big(amout).plus(total)
            cartItemIds += `,${item.id}`
          }
        }
        i.isCheck = btn
      }
      this.view.checkedAmout = amout
      this.view.checkedNumber = number
      this.cartItemIds = cartItemIds
    },
    totalPrice(price, number) {
      return `${new Big(price || 0).times(number)}`
    },
    async clickFollow(id, warehouseType) {
      var _warehouseType = this.getWarehouseType(warehouseType)
      this.loadingOpen()
      const params = {
        type: 0,
        warehouse_type: _warehouseType,
        product_id: id
      }
      if (this.followed) {
        const response = cancelCollect(params)
        this.loadingStop()
        if (response.head.code === '00') {
          this.followed = false
        }
      } else {
        const response = addCollect(params)
        this.loadingStop()
        if (response.head.code === '00') {
          this.followed = true
        }
      }
    },
    async deleteCart(id, obj) {
      this.loadingOpen()
      const params = {
        id: id
      }
      var response = await deleteCart(params)
      this.loadingStop()
      if (response.head.code === '00') {
        obj.splice(obj.findIndex(item => item.id === id), 1)
        this.updateScrollTop()
      }
      this.checkAmout()
    },
    async deleteSelect() {
      this.loadingOpen()
      for (const i of this.getMemberCartItemModels) {
        const arr = i.data.filter(item => {
          if (item.check) {
            const params = {
              id: item.id
            }
            deleteCart(params)
          }
          return !item.check
        })
        i.data = arr
      }
      this.loadingStop()
      this.checkAmout()
    },
    checkWarehouses() {
      var index = 0
      for (const i of this.getMemberCartItemModels) {
        for (const item of i.data) {
          if (item.check) {
            index += 1
            break
          }
        }
      }
      return index
    },
    buy() {
      const btn = this.checkWarehouses()
      if (!btn || btn > 1) {
        var message = ''
        if (btn > 1) {
          message = '只能同时购买一个仓库的商品'
        } else {
          message = '请选择购买商品'
        }
        this.$notify({
          message: message,
          type: 'warning'
        })
        return false
      }
      this.checkInventory()
    },
    async checkInventory() {
      this.loadingOpen()
      const params = {
        cart_item_ids: this.cartItemIds
      }
      var response = await checkInventory(params)
      this.loadingStop()
      if (response.head.code === '00') {
        if (response.body.result) {
          setCartIdsCookie(this.cartItemIds)
          this.$router.push({ name: 'PlaceOrder', params: { type: 1 }})
        } else {
          this.$notify({
            message: response.body.name + ' 库存不足',
            type: 'warning'
          })
        }
      } else {
        this.$notify({
          message: response.head.message,
          type: 'warning'
        })
      }
    },
    getWarehouseType(key) {
      var warehouseType = null
      if (key === 'get_member_cart_item_bonded_models') {
        warehouseType = 0
      } else if (key === 'get_member_cart_item_domestic_models') {
        warehouseType = 1
      } else if (key === 'get_member_cart_item_overseas_models') {
        warehouseType = 2
      }
      return warehouseType
    },
    toShopdetail(obj, warehouseType) {
      var _warehouseType = this.getWarehouseType(warehouseType)
      if (obj.activity_type === 1) {
        this.$router.push({ path: '/productDetailsActivity/' + _warehouseType + '/' + obj.activity_product_id })
      } else if (obj.activity_type === 2) {
        this.$router.push({ path: '/productDetailsSeckill/' + _warehouseType + '/' + obj.seckill_product_id })
      } else {
        this.$router.push({ path: '/productDetails/' + _warehouseType + '/' + obj.product_id })
      }
    },
    async updateCart(item) {
      this.loadingOpen()
      const params = {
        id: item.id,
        quantity: item.quantity
      }
      var response = await updateCart(params)
      this.loadingStop()
      if (response.head.code === '00') {
        this.checkAmout()
      }
    },
    toFixed(value) {
      return toFixed(value)
    },
    updateScrollTop() {
      this.scrollTop = document.getElementById('cart').offsetTop
      if (this.scrollTop > document.body.clientHeight - 58) {
        this.scrollTopBtn = true
      } else {
        this.scrollTopBtn = false
      }
    },
    listenerTop() {
      var that = this
      // that.scrollTop = document.getElementById('cart').offsetTop;
      const scrollTop = document.documentElement.scrollTop || document.body.scrollTop
      const offNum = document.body.clientHeight
      var btn = true
      if (scrollTop + offNum - 58 > that.scrollTop) {
        btn = false
      }
      clearInterval(this.scrollTopTimer)
      this.scrollTopTimer = setTimeout(() => {
        that.scrollTopBtn = btn
      }, 300)
    }
  },
  destroyed() {
    window.removeEventListener('scroll', this.listenerTop)
  }

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.cart{
  background: #fff;
  padding: 40px 0;
  min-height: 500px;
  .cart_title{
    font-size: 24px;
    color: #000;
    margin-bottom: 10px;
  }
  .cart_list{
    .cart_li{
      display: flex;
      border: 1px solid #ddd;
      align-items: center;
      margin-bottom: 15px;
      padding: 10px 0;
      font-size: 15px;
      color: #000;
      .cart_div{
        text-align: center;
        padding: 5px;
        line-height: 20px;
        .red{
          color: $redColor;
          font-size: 12px;
        }
        .shop_img{
          width: 70px;
          height: 70px;
          border: 1px solid #ddd;
          img{
            width: 100%;
            height: 100%;
            object-fit: contain;
            object-position: center center;
            display: block;
          }
        }
        .span1{
          color: $redColor;
          font-size: 14px;
        }
        .span2{
          color: #666;
          font-size: 14px;
          cursor: pointer;
        }
        .span3{
          color: #999;
          font-size: 14px;
        }
        .span4{
          color: #666;
          font-size: 14px;
        }
        .p1{
          cursor: pointer;
        }
      }
      .cart_div:nth-child(1){
        width: 50px;
      }
      .cart_div:nth-child(2){
        width: 80px;
      }
      .cart_div:nth-child(3){
        flex:1;
        text-align: left;
      }
      .cart_div:nth-child(4){
        width:110px
      }
      .cart_div:nth-child(5){
        width:160px
      }
      .cart_div:nth-child(6){
        width:170px
      }
      .cart_div:nth-child(7){
        width:120px;
        // text-align: center;
      }
    }
    .cart_li:nth-child(1){
      color: #999;
      .cart_div:nth-child(1){
      }
      .cart_div:nth-child(2){
      }
      .cart_div:nth-child(3){
        text-align: center;
      }
      .cart_div:nth-child(4){
      }
      .cart_div:nth-child(5){
      }
      .cart_div:nth-child(6){
      }
      .cart_div:nth-child(7){
        text-align: center;
      }
    }

    .cart_li.active{
      background: #fffbf0;
    }
    .cart_li.invalid{
      background: #eee;
    }
    .cart_li.sellOut{
      .shop_img::after{
        content: " ";
        position: absolute;
        width: 100%;
        height: 100%;
        background: #000;
        left: 0;
        top: 0;
        background: url('~@/assets/icons/sellOut.png');
        background-size: 70%;
        background-position: top 3px right -1px;
        background-repeat: no-repeat;
      }

    }
    .cart_li.collection{
      .shop_img::after{
        content: " ";
        position: absolute;
        width: 100%;
        height: 100%;
        background: #000;
        left: 0;
        top: 0;
        background: url('~@/assets/icons/collection.png');
        background-size: 70%;
        background-position: top 3px right -1px;
        background-repeat: no-repeat;
      }
    }
    .cart_h1{
      margin-bottom: 15px;
      color: #000;
      font-size: 15px;
    }
    .cart_bottom{
      margin-bottom: 50px;
      border: 1px solid #ddd;

      .layout{

        display: flex;
        justify-content: space-between;
        align-items: center;
      }
      .left{
        padding: 10px 0 10px 20px;
        .span{
          margin-left: 25px;
          font-size: 15px;
          color: #666;
          cursor: pointer;
        }
      }
      .right{
        display: flex;
        justify-content: space-between;
        align-items: center;
        text-align: right;
        .el-button{
          border-radius: 0px;
          padding: 20px 40px;
          margin-left: 20px;
        }
        .p1{
          font-size: 14px;
          color: #666;
          line-height: 23px;
          .span1{
            color: $redColor;
            font-size: 20px;
          }
          .span2{
            color: $redColor;
            font-size: 18px;
          }
        }
      }
    }
    .cart_bottom_fixed{
      position: fixed;
      bottom: 0;
      left: 0;
      width: 100%;
      background: #fff;
      border: 0px;
      border-top: 1px solid #ddd;
      margin-bottom: 0px;
      z-index: 999;
    }
  }
  .cart_title2{
    font-size: 24px;
    color: #000;
    text-align: center;
    margin: 50px 0 30px;
  }
}
</style>

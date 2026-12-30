<template>
  <div class="orderDetail">
    <div class="layout">
      <div class="orderDetail_top">
        当前位置： <span>个人中心</span>> <span class="span1" @click="go('/user/order')">我的订单</span>> <span class="span2">订单详情</span>
      </div>
      <div class="orderDetail_title">
        订单详情
      </div>
      <div class="border orderDetail_state">
        <!-- <i class="i success" /> -->
        当前状态：<span class="amount-red">{{ getStatusName(order.status) }}</span>
        <el-button v-if="order.status === 0 && order.warehouse_type !== 2" class="marginL" type="primary" @click="getAddressOrderEdit">修改订单信息</el-button>
      </div>
      <!-- <div class="border orderDetail_progress">
        <div class="orderDetail_progress_top">
          <span class="actvie"><i />提交审核中</span>
          <span><i />商品寄回</span>
          <span><i />退款结果</span>
        </div>
        <p class="p1">退货原因：7天无理由退货</p>
        <p class="p1">退货金额：<span class="span">¥0.00</span></p>
      </div> -->
      <div v-if="order.warehouse_type !== 2" class="border orderDetail_info">
        <h1 class="addressH1">收货地址</h1>
        <div class="order-detail-top">
          <div class="order-detail-top-name"><span>{{ order.receiver_name }}</span> {{ order.receiver_phone }}</div>
          <div class="order-detail-top-address">{{ order.address }}</div>
        </div>
        <div v-if="order.status == 2 || order.status == 3 || order.status == 5" class="order-detail-bottom">物流信息：{{ order.delivery_company }}</div>
      </div>

      <div class="border orderDetail_info">
        <p class="p1">订单编号：{{ order.order_sn }}</p>
        <p class="p1">下单时间：{{ order.create_time }}</p>
        <p v-if="order.payment_time != null" class="p1">支付时间：{{ order.payment_time }}</p>
        <p class="p1">支付方式：{{ formatPayType(order.pay_type) }}</p>
        <p class="p1">仓库类型：{{ warehouseTypeFommat(order.warehouse_type) }}</p>
      <!-- <p class="p1" style="margin-bottom:40px">支付金额：¥102.95</p>
        <p class="p1">实名信息：陈*文 440402*********9016</p>
        <p class="p1">收货地址：陈*文  170****0101   广东省 珠海市 香洲区 珠澳跨境工业区</p>
        <p class="p1">物流信息：圆通速递配送    运单号：532069494266</p> -->
      </div>
      <table cellspacing="0" cellpadding="0" class="orderDetail_table">
        <thead>
          <tr>
            <th>商品信息</th>
            <th>仓库</th>
            <th>单价（{{ getCurrencyType() }}）</th>
            <th>数量</th>
            <th>金额（{{ getCurrencyType() }}）</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(item,index) in order.get_order_list_product_models" :key="index">
            <td>
              <div class="info">
                <div class="img">
                  <el-image :src="item.pic | getImg">
                    <div slot="error" class="image-slot">
                      <img src="~@/assets/icons/noPicture.png" alt="">
                    </div>
                  </el-image>
                </div>
                <div>
                  <p class="p" @click="toShopdetail(item,order.warehouse_type)">
                    {{ item.name }}
                  </p>
                  <div>
                    {{ item.sp_data_format }}
                  </div>
                </div>

              </div>
            </td>
            <td>{{ warehouseTypeFommat(order.warehouse_type) }}</td>
            <td>{{ `${getCurrencyType()} ${item.price}` }}</td>
            <td>{{ item.count }}</td>
            <td>
              {{ getAmount(item.price, item.count) }}
              <div v-if="order.refund_status == 5 && item.refund_count == item.count && item.refund_count > 0"><span class="amount-red">退款成功</span></div>
              <div v-if="order.refund_status == 5 && item.refund_count != item.count && item.refund_count > 0"><span class="amount-red">已退x{{ item.refund_count }}</span></div>
            </td>
          </tr>
        </tbody>
      </table>

      <div class="border orderDetail_price">
        <p class="p1">
          <span class="span1">商品总额：</span>
          <span class="span2">{{ `${getCurrencyType()} ${toFixedPrice(order.total_amount)}` }}</span>
        </p>
        <p class="p1">
          <span class="span1">运费：</span>
          <span class="span2">{{ `${getCurrencyType()} ${toFixedPrice(order.freight_amount)}` }}</span>
        </p>
        <p class="p1">
          <span class="span1">税费：</span>
          <span class="span2">{{ `${getCurrencyType()} ${toFixedPrice(order.tax_amount)}` }}</span>
        </p>
        <p class="p1">
          <span class="span1">运费优惠：</span>
          <span class="span2">-{{ `${getCurrencyType()} ${toFixedPrice(order.shipping_coupon_amount)}` }}</span>
        </p>
        <p class="p1">
          <span class="span1">商品优惠券：</span>
          <span class="span2">-{{ `${getCurrencyType()} ${toFixedPrice(order.coupon_amount)}` }}</span>
        </p>
        <p class="p1">
          <span class="span1">积分抵扣：</span>
          <span class="span2">-{{ `${getCurrencyType()} ${toFixedPrice(order.integration_amount)}` }}</span>
        </p>
        <p class="p1">
          <span class="span1">会员等级折扣金额：</span>
          <span class="span2">-{{ `${getCurrencyType()} ${toFixedPrice(order.member_discount_amount)}` }}</span>
        </p>
        <p class="p1">
          <span class="span1">手续费：</span>
          <span class="span2"> <b>{{ `${getCurrencyType()} ${toFixedPrice(order.charge_amount)}` }}</b></span>
        </p>
        <p class="p1">
          <span class="span1">实付金额：</span>
          <span class="span2"> <b>{{ `${getCurrencyType()} ${toFixedPrice(order.pay_amount)}` }}</b></span>
        </p>
        <p class="p1">
          <span class="span1">订单备注：</span>
          <span class="span2">{{ order.note }}</span>
        </p>
      </div>
      <div class="border orderDetail_info">
        <template v-if="[0,1,2].includes(order.status)">
          <el-button v-if="order.status == 0 && order.pay_type != 3 && order.pay_type != 8 && order.pay_type != 10" type="primary" class="cart-btn" @click="toPay(order)">支付</el-button>
          <el-button v-if="order.status == 0 && order.pay_type == 3" type="primary" class="cart-btn" @click="toUploadCert(order)">上传凭证</el-button>
          <el-button v-if="order.status == 0 && order.pay_type == 10" type="primary" class="cart-btn" @click="toUploadCert(order)">上传支票凭证</el-button>
          <el-button v-if="order.status == 2 && order.warehouse_type !== 2 && (order.refund_status == null || order.refund_status == 3)" type="primary" class="cart-btn" @click="confirmOrder">确认收货</el-button>
          <el-button v-if="order.status !== 0 && order.pay_type === 3" type="primary" class="cart-btn" @click="toUploadCert(order)">查看凭证</el-button>
          <el-button v-if="order.status !== 0 && order.pay_type === 10" type="primary" class="cart-btn" @click="toUploadCert(order)">查看支票凭证</el-button>
          <el-button v-if="[1,2].includes(order.status) && order.warehouse_type === 2" type="primary" class="cart-btn" @click="toTakeDelivery(order.id)">线下自提</el-button>
        </template>
        <template v-if="order.warehouse_type !== 2">
          <el-button v-if="[2,3,5].includes(order.status)" type="primary" class="cart-btn" @click="toOrderFollow">订单追踪</el-button>
          <el-button v-if="[3,5].includes(order.status) && order.bill_type === 0 && order.warehouse_type === 1" type="primary" class="cart-btn" @click="toTakeInvoice(order.id)">开发票</el-button>
          <el-button v-if="[3,5].includes(order.status) && order.bill_type === 1 && order.warehouse_type === 1" type="primary" class="cart-btn" @click="toTakeInvoice(order.id)">查看发票</el-button>
        </template>

      </div>
    </div>

    <el-dialog title="收货地址" :visible.sync="addressOrderEdit">
      <el-form ref="form" :model="address" label-width="120px" :show-message="false">
        <el-form-item label="姓名" :required="true">
          <el-input v-model="address.name" />
        </el-form-item>
        <el-form-item label="电话" :required="true">
          <el-input v-model="address.phone_number" :maxlength="11" />
        </el-form-item>
        <el-form-item label="地区" :required="true">
          <div class="block">
            <el-cascader
              v-model="city"
              :options="options"
              :props="{value:'label'}"
              @change="handleChange"
            />
          </div>
        </el-form-item>

        <el-form-item label="详细地址" :required="true">
          <el-input
            v-model="address.detail_address"
            type="textarea"
            :autosize="{ minRows: 2, maxRows: 4}"
          />
        </el-form-item>
        <el-form-item label="邮政编码">
          <el-input v-model="address.post_code" :maxlength="6" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="onSave">保存</el-button>
      </div>
    </el-dialog>

  </div>

</template>

<script>
import areaList from '@/area'
import chat from '@/assets/icons/chat.png'
import { getOrderDetail, confirmOrder, updateOrder } from '@/api/shop/order'
import { getEnum } from '@/api/shop/common'
import { getCurrency, getShopType } from '@/api/api'
import { PayTypeEnum } from '@/enums/payTypeEnum'
import Big from 'big.js'
import { toFixed } from '@/utils/common'
import { mapActions } from 'vuex'
export default {
  name: 'UserOrderDetail',
  components: {
  },
  props: [],
  data() {
    return {
      chat: chat,
      checked: true,
      value: 1,
      checked2: false,
      value2: 1,
      order: {},
      orderStatusEnum: [],
      options: areaList,
      city: [],
      canSave: true,
      address: {
        name: '',
        city: '',
        detail_address: '',
        post_code: '',
        phone_number: '',
        area_code: ''
      },
      addressOrderEdit: false
    }
  },
  computed: {
  },
  async mounted() {
    await this.initOrderDetail()
    await this.getOrderStatusEnum()
  },
  methods: {
    ...mapActions([
      'loadingOpen', // 打开
      'loadingStop', // 关闭
      'loadingHide' // 直接关闭
    ]),
    back() {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page)
    },
    async initOrderDetail() {
      var id = this.$route.query.id
      this.loadingOpen()
      const response = await getOrderDetail({ id: id })
      this.loadingStop()
      this.order = response.body
    },
    async getOrderStatusEnum() {
      this.loadingOpen()
      const response = await getEnum({ enum_name: 'orderStatusEnum' })
      this.loadingStop()
      this.orderStatusEnum = response.body.get_enum_model_list
    },
    getStatusName(status) {
      for (var i = 0; i < this.orderStatusEnum.length; i++) {
        if (this.orderStatusEnum[i].code === status) {
          if (this.orderStatusEnum[i].code === 1 && getShopType() === 'HK') {
            if (this.order.take_delivery) {
              return '待提货'
            } else {
              return '已存仓'
            }
          }
          return this.orderStatusEnum[i].name
        }
      }
      return status
    },
    getAddressOrderEdit() {
      // this.$router.push({ name: 'addressOrderEdit', params: {
      //   id: this.order.id,
      //   address: {
      //     name: this.order.receiver_name,
      //     city: this.order.receiver_city,
      //     addressDetail: this.order.receiver_detail_address,
      //     postalCode: this.order.receiver_post_code,
      //     tel: this.order.receiver_phone,
      //     areaCode: this.order.area_code
      //   }
      // }})
      const addressList = this.order.address.split(' ')
      this.city = [addressList[0], addressList[1], addressList[2]]
      this.address = {
        id: this.order.id,
        name: this.order.receiver_name,
        province: addressList[0],
        city: this.order.receiver_city,
        region: addressList[2],
        detail_address: this.order.receiver_detail_address,
        post_code: this.order.receiver_post_code,
        phone_number: this.order.receiver_phone,
        area_code: this.order.area_code
      }
      const province = areaList.filter((v, i, arr) => {
        return v.label === addressList[0]
      })
      const city = province[0].children.filter((v, i, arr) => {
        return v.label === addressList[1]
      })
      // console.log('province', addressList[0], province)
      // console.log('city', addressList[1], city)
      province[0].children = city
      const areaListData = province
      // console.log('areaListData', areaListData)
      this.options = areaListData
      this.addressOrderEdit = true
    },
    handleChange(e) {
      this.address.province = e[0]
      this.address.city = e[1]
      this.address.region = e[2]
    },
    formatPayType(value) {
      for (var i = 0; i < PayTypeEnum.length; i++) {
        if (value === PayTypeEnum[i].code) {
          return PayTypeEnum[i].name
        }
      }
    },
    warehouseTypeFommat(type) {
      if (type === 0) {
        return '保税仓'
      } else if (type === 2) {
        return '海外仓'
      } else {
        return '国内仓'
      }
    },
    getAmount(price, number) {
      const amount = `${new Big(price).times(number).toFixed(2)}`
      return amount
    },
    getCurrencyType() {
      return getCurrency() || 'HKD'
    },
    toFixedPrice(value) {
      return toFixed(value)
    },
    toUploadCert(obj) {
      this.$router.push({ name: 'UploadRemittanceCertificateType', query: { id: obj.id, warehouseType: obj.warehouse_type }})
    },
    toTakeDelivery(id) {
      this.$router.push('/user/takeRecordList?id=' + id)
    },
    toPay(obj) {
      this.$router.push({ name: 'Pay', params: { type: 1 }, query: { warehouseType: obj.warehouse_type, orderId: obj.id }})
      // this.$router.push({ name: 'pay', params: { type: 1, warehouseType: obj.warehouse_type, orderId: obj.id }})
    },
    async confirmOrder() {
      const that = this
      this.$confirm('确认收货成功？')
        .then(async _ => {
          that.loadingOpen()
          await confirmOrder({ id: that.order.id })
          that.loadingStop()
          window.location.reload()
        })
    },
    toTakeInvoice() {
      this.$router.push('/user/takeInvoice?id=' + this.order.id)
    },
    toOrderFollow() {
      this.$router.push('/user/orderFollow?id=' + this.order.id)
    },
    toShopdetail(obj, warehouseType) {
      var _warehouseType = warehouseType
      if (obj.activity_type === 1) {
        this.$router.push({ path: '/productDetailsActivity/' + _warehouseType + '/' + obj.activity_product_id })
      } else if (obj.activity_type === 2) {
        this.$router.push({ path: '/productDetailsSeckill/' + _warehouseType + '/' + obj.seckill_product_id })
      } else {
        this.$router.push({ path: '/productDetails/' + _warehouseType + '/' + obj.product_id })
      }
    },
    async onSave(obj) {
      if (!this.canSave) {
        return false
      }
      if (!this.address.name) {
        this.$notify({
          message: '收货人不能为空',
          type: 'warning'
        })
        return false
      }
      if (!this.address.phone_number) {
        this.$notify({
          message: '手机号码不能为空',
          type: 'warning'
        })
        return false
      }
      if (!this.address.city) {
        this.$notify({
          message: '所在地区不能为空',
          type: 'warning'
        })
        return false
      }
      if (!this.address.detail_address) {
        this.$notify({
          message: '详细地址不能为空',
          type: 'warning'
        })
        return false
      }
      const regex = /[1-9]\d{5}(?!\d)/
      if (this.address.post_code && !regex.test(this.address.post_code)) {
        this.$notify({
          message: '邮政编码格式不正确',
          type: 'warning'
        })
        return false
      }
      this.canSave = false
      const params = this.address
      this.loadingOpen()
      const response = await updateOrder(params)
      this.loadingStop()
      if (response.head.code === '00') {
        this.$notify({ type: 'success', message: '修改成功' })
        setTimeout(() => {
          window.location.reload()
        }, 1000)
      }
    }
  }

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.orderDetail::v-deep{
  background: #fff;
  padding-bottom: 50px;
  .orderDetail_top{
    padding-top: 30px;
    font-size: 15px;
    color: #999;
    letter-spacing: .5px;
    margin-bottom: 25px;
    .span2{
      color: #000;
      display: inline-block;
    }
    .span1{
      cursor: pointer;
      text-decoration:underline;
      color:#555;
    }
    span{
      margin: 0 5px;
    }
  }
  .orderDetail_title{
    font-size: 24px;
    color: #000;
    margin-bottom: 10px;
  }
  .border{
    border: 1px solid #ddd;
    padding: 25px;
    margin-bottom: 15px;
    background: #fff;
  }
  .orderDetail_state{
    display: flex;
    align-items: center;
    font-size: 16px;
    color: #000;
    i{
      width: 45px;
      height: 45px;
      display: inline-block;
      background: url(~@/assets/icons/icon_success.png);
      background-position: center center;
      background-size: contain;
      background-repeat: no-repeat;
      display: inline-block;
      margin-right: 20px;
    }

  }
  .orderDetail_progress{
    .orderDetail_progress_top{
      margin-bottom: 20px;
      span{
        font-size: 16px;
        color: #999;
        margin-right: 40px;
        display: inline-block;
        i{
          width: 15px;
          height: 15px;
          display: inline-block;
          background: #999;
          border-radius: 50%;
          vertical-align: middle;
          margin-top: -2px;
          margin-right: 5px;
        }
      }
      span.actvie{
        color: #0bc261;
        i{
          background-image: url(~@/assets/icons/icon_success.png);
          background-size: contain;
          background-color: transparent;
        }
      }
    }
    .p1{
      margin-bottom: 10px;
      font-size: 14px;
      color: #333;
      .span{
        color: $redColor;
      }
    }
  }
  .orderDetail_info{
    .p1{
      margin-bottom: 10px;
      font-size: 14px;
      color: #333;
    }
  }
  .orderDetail_table{
    margin-bottom: 15px;
    width: 100%;
    border-collapse:separate;
    border-spacing:0px 15px;
    thead{
      tr{

        th{
          border: 1px solid #ddd;
          border-left: 0px;
          color: #999;
          font-size: 15px;
          padding:10px 0;
          font-weight: normal;
        }
        th:nth-child(1){
          border-left: 1px solid #ddd;
        }
      }

    }
    tbody{
      tr{
        border: 1px solid #ddd;
        td{
          text-align: center;
          margin-top: 50px;
          border-top: 1px solid #ddd;
          border-bottom: 1px solid #ddd;
          padding: 10px;
        }
        td:nth-child(1){
          border-left: 1px solid #ddd;
        }
        td:nth-last-child(1){
          border-right: 1px solid #ddd;
        }
        .info{
          display: flex;
          align-items: center;
          text-align: left;
          .p{
            cursor: pointer;
          }
          .img{
            border: 1px solid #ddd;
            margin-right: 10px;
            width: 80px;
            height: 80px;
            img{
              width: 100%;
              height: 100%;
              object-fit: contain;
            }
          }
        }
      }
    }
  }
  .orderDetail_price{
    background: #f7f7f7;
    .p1{
      color: #333;
      font-size: 14px;
      margin-bottom: 15px;
      .span1{
        width: 130px;
        text-align: right;
        margin-right: 10px;
        display: inline-block;
      }
      .span2{

      }
      b{
        font-size: 16px;
        color: $redColor;
      }
    }
    .p1:nth-last-child(1){
      margin-bottom: 0px;
    }
  }
  .amount-red {
  color: #e62129 !important;
}
.marginL{
  margin-left: 10px;
}
.addressH1{
  font-size: 16px;
  margin-bottom: 10px;
}
}
</style>

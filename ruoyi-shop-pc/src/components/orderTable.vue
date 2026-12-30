<template>
  <table cellspacing="0">
    <thead>
      <tr>
        <td colspan="2">商品详细</td>
        <td width="80">售价</td>
        <td width="80">数量</td>
        <td width="140">总计</td>
        <td width="120">订单状态</td>
        <td width="120">操作</td>
      </tr>
    </thead>
    <tbody>
      <template v-for="(item,indexw) in orderLists">
        <tr :key="indexw" class="tr_title">
          <td colspan="7" style="margin-top:20px">
            <div class="title">
              <span class="span_1">
                <template v-if="item.warehouse_type==0">保税仓</template>
                <template v-if="item.warehouse_type==1">国内仓</template>
                <template v-if="item.warehouse_type==2">海外仓</template>
              </span>
              <!-- <span class="span_2">订单号：{{ item.order_sn }}</span> -->
              <span class="span_2">下单时间：{{ item.create_time }}</span>
            </div>

          </td>
        </tr>
        <template v-for="(i,index) in item.get_order_list_product_models">
          <tr :key="`${indexw}${index}0`">
            <td>
              <div class="img">
                <el-image :src="i.pic | getImg" fit="contain">
                  <div slot="error" class="image-slot">
                    <img src="~@/assets/icons/noPicture.png" alt="">
                  </div>
                </el-image>
              </div>
            </td>
            <td class="left">
              <p class="p" @click="toShopdetail(i,item.warehouse_type)">
                {{ i.name }}
              </p>

            </td>
            <td>
              <!-- <s>{{ i.price }}</s> -->
              {{ `${getCurrencyType()} ${i.price}` }}
              <div v-if="item.refund_status == 5 && i.refund_count == i.count && i.refund_count > 0"><span class="amount-red">退款成功</span></div>
              <div v-if="item.refund_status == 5 && i.refund_count != i.count && i.refund_count > 0"><span class="amount-red">已退x{{ i.refund_count }}</span></div>
            </td>
            <td>{{ i.count }}</td>
            <td v-if="index==0" :rowspan="item.get_order_list_product_models.length">
              {{ `${getCurrencyType()} ${item.pay_amount}` }}
              <!-- <div class="span1">(含运/税费:25.74)</div> -->
            </td>
            <td v-if="index==0" :rowspan="item.get_order_list_product_models.length">
              <span class="span2">{{ getStatusName(item) }}</span>
              <span class="span3" @click="toOrderDetail(item.id)">订单详情</span>
            </td>
            <td v-if="index==0 && operation" :rowspan="item.get_order_list_product_models.length">
              <!-- <div class="span1">请在0小时22分14秒内付款</div> -->
              <el-button v-if="item.status === 0 && item.pay_type != 3 && item.pay_type != 8 && item.pay_type != 10" type="primary" @click="toPay(item)">支付</el-button>
              <el-button v-if="item.status === 0 && item.pay_type === 3" type="primary" @click="toUploadCert(item)">上传凭证</el-button>
              <el-button v-if="item.status === 0 && item.pay_type === 10" type="primary" @click="toUploadCert(item)">上传支票凭证</el-button>
              <template v-if="item.warehouse_type != 0 || bondedIsRefund">

                <el-button v-if="((item.status === 1 && item.refund && !item.pick_up) || (item.status === 2 && item.refund)) && item.sign_status != 2 && !item.time_out" type="primary" @click="toRefund(item.id)">申请退款</el-button>
                <el-button v-if="item.status === 3 && !item.time_out && item.refund && item.sign_status != 2" type="primary" @click="toRefund(item.id)">申请退款</el-button>
              </template>

              <el-button v-if="(item.status === 3 || item.status === 5) && item.comment_status != 1" type="primary" @click="toComment(item.id)">评价</el-button>
              <el-button v-if="((item.status === 1 || item.status === 2) && item.warehouse_type === 2)" type="primary" @click="toTakeDelivery(item.id)">提货</el-button>
               <el-button type="primary" @click="placeAnotherOrder(item)">再下一单</el-button>
              <span v-if="item.status === 0" class="span3" @click="cancelOrder(item)">取消订单</span>
            </td>
          </tr>
        </template>

      </template>
    </tbody>
  </table>
</template>

<script>
import { getCurrency, getShopType } from '@/api/api'
import { cancelOrder, addCartItemByOrder } from '@/api/shop/order'
import { getEnum, getSysConfig } from '@/api/shop/common'
import { checkIsPickUp } from '@/api/shop/refund'
import { changeStatus } from '@/api/shop/takeDelivery'
import { setCartIdsCookie } from '@/utils/auth'
export default {
  name: 'OrderTable',
  components: {
  },
  props: {
    orderLists: {
      type: Array,
      default: () => []
    },
    operation: {
      type: Boolean,
      default: true
    }
  },
  data() {
    return {
      orderStatusEnum: [],
      bondedIsRefund: false

    }
  },
  computed: {
  },
  async mounted() {
    await this.getOrderStatusEnum()
    await this.initSysConfig()
  },
  methods: {
    back() {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page)
    },
    getCurrencyType() {
      return getCurrency() || 'HKD'
    },
    async getOrderStatusEnum() {
      const response = await getEnum({ enum_name: 'orderStatusEnum' })
      this.orderStatusEnum = response.body.get_enum_model_list
    },
    getStatusName(item) {
      var status = item.status
      for (var i = 0; i < this.orderStatusEnum.length; i++) {
        if (this.orderStatusEnum[i].code === status) {
          if (this.orderStatusEnum[i].code === 1 && getShopType() === 'HK') {
            if (item.shop_take_delivery_max_id != null) {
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
    toOrderDetail(id) {
      this.$router.push('/user/order/detail?id=' + id)
    },
    toTakeDelivery(id) {
      this.$router.push('/user/takeRecordList?id=' + id)
    },
    toComment(id) {
      this.$router.push('/user/comment?id=' + id)
    },
    toUploadCert(obj) {
      this.$router.push({ name: 'UploadRemittanceCertificateType', query: { id: obj.id, warehouseType: obj.warehouse_type }})
    },
    async toRefund(id) {
      const response = await checkIsPickUp({ id: id })
      if (response.head.code === '02') {
        this.$confirm(response.head.message)
          .then(async _ => {
            await changeStatus({ order_id: id })
            this.$router.push('/user/refund?id=' + id)
          })
      } else {
        this.$router.push('/user/refund?id=' + id)
      }
    },
    async cancelOrder(obj) {
      this.$confirm('确认取消订单？')
        .then(async _ => {
          const response = await cancelOrder({ id: obj.id })
          if (response.head.code === '00') {
            this.$emit('refresh')
          }
        })
    },
    toPay(obj) {
      this.$router.push({ name: 'Pay', params: { type: 1 }, query: { warehouseType: obj.warehouse_type, orderId: obj.id }})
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
    async initSysConfig() {
      const response = await getSysConfig({ key: 'order.bonded.isRefund' })
      if (response.body.value != null && response.body.value === 'true') {
        this.bondedIsRefund = true
      }
    },
    async placeAnotherOrder(item) {
      const response = await addCartItemByOrder({ order_id: item.id })
      if (response.body.cart_item_ids != null) {
        const ids = response.body.cart_item_ids
        let idss = ''
        for (const lid of ids) {
          idss = idss + ',' + lid.toString()
        }
        // setCartIdsCookie(idss)
        // this.$router.push({ name: 'PlaceOrder', params: { type: 1 }})
        this.$router.push({ name: 'Cart', params: { warehouseType: item.warehouse_type, ids: idss }})
      } else {
        this.$notify({
          message: response.head.message,
          type: 'warning'
        })
      }
    }
  }

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
table{
        width: 100%;
        thead{
          tr{
            td{
              background: #f5f5f5;
              font-size: 14px;
              color: #000;
              text-align: center;
              padding: 10px 0;
            }
          }
        }
        tbody{
          tr{
            td{
              border: 1px solid #ddd;
              border-left: 0px;
              border-top: 0px;
              padding: 10px;
              font-size: 14px;
              color: #000;
              text-align: center;
            }
            td:nth-child(1){
              border-left: 1px solid#ddd;
              border-right: 0px;
              text-align: left;
              width: 100px;
            }
            td:nth-child(2){
              border-right: 0px;
            }
            td:nth-child(3){
              border-right: 0px;
              min-width: 100px;
            }
            .left{
              text-align: left;
              .p{
                cursor: pointer;
              }
            }
            .img{
              display: inline-block;
              width: 100px;
              height: 100px;
              .el-image{
                width: 100%;
                height: 100%;
                border: 1px solid #ddd;
              }
              img{
                width: 100px;
                height: 100px;
                object-fit: contain;
              }
            }
            .span1{
              color: #999;
              display: block
            }
            .span2{
              color: $redColor;

              margin-bottom: 5px;
              display: block;
            }
            .span3{
              cursor: pointer;
              display: block;
              text-decoration: underline;
            }
            .el-button{
              margin: 5px 0;
              border-radius: 20px;
              padding-top: 8px;
              padding-bottom: 8px;
            }
            s{
              color: #999;
              display: block;
            }
          }
          .tr_title{
            td{
              border: 0px;
              padding: 0px;
              text-align: left;
            }
            td:nth-child(1){
              border-left: 0px
            }
            .title{
              border: 1px solid #ddd;
              margin-top: 20px;
              background: #f5f5f5;
              padding: 10px 20px;
              font-size: 14px;
              span{
                margin-right: 15px;
              }
              .span_1{
                color: #000;
                font-weight: bold;
              }
              .span_2{
                color: #666;
              }
            }
          }

        }
        .amount-red {
          color: #e62129 !important;
        }
      }
</style>

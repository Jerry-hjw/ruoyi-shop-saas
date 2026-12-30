<template>
  <div class="orderDetail">
    <div class="layout">
      <div class="orderDetail_top">
        当前位置： <span>个人中心</span>> <span class="span1" @click="go('/user/refundList')">退货清单</span>> <span class="span2">退货详情</span>
      </div>
      <div class="orderDetail_title">
        退货详情
      </div>
      <!-- <div class="border orderDetail_state">
        当前状态：<span class="amount-red">{{ getStatusName(refundForm.status) }}</span>
      </div> -->
      <div class="border orderDetail_progress">
        <!-- <div class="orderDetail_progress_top">
          <span class="actvie"><i />提交审核中</span>
          <span><i />商品寄回</span>
          <span><i />退款结果</span>
        </div> -->
        <el-steps :space="50" :active="active" process-status="success" finish-status="success" direction="vertical">
          <el-step title="提交审核中" />
          <el-step v-if="refundForm.status !== 3" title="商品寄回" />
          <el-step v-if="refundForm.status !== 3 && refundForm.status !== 5 && refundForm.status !== 6" title="退款结果" />
          <el-step v-if="refundForm.status === 3" title="审核已拒绝" />
          <el-step v-if="refundForm.status === 5" title="退款成功" />
          <el-step v-if="refundForm.status === 6" title="待退款" />
        </el-steps>
        <p class="p1">下单时间：{{ refundForm.create_time }}</p>
        <p class="p1">退货原因：{{ refundForm.reason }}</p>
        <p class="p1">退货金额：<span class="span">{{ `${getCurrencyType()} ${toFixedPrice(refundAmountStr)}` }}</span></p>
        <p v-if="shippingAmount" class="p1">退运费：{{ `${getCurrencyType()} ${toFixedPrice(shippingAmount)}` }}</p>
        <p v-if="company" class="p1">
          快递信息：{{ expressText }}
        </p>

        <div>
          <el-button v-if="company" type="primary" @click="toRefundFollow(refundForm.refund_id)">查看物流</el-button>
        </div>
      </div>
      <div v-if="refundForm.status === 1 || refundForm.status === 2" class="address-container border">
        <div v-if="!companyShow">
          <div class="refund-text">
            <!-- 成功退款样式 .refund-text-red -->
            <span class="">您的退款申请已经通过审核</span><br>
            请您在七天内将商品按照如下地址寄回<br>
            逾期将自动取消申请</div>
          <div class="refund-text2">
            {{ refundForm.refund_area }}<br>
            收件人：{{ refundForm.name }} 联系电话：{{ refundForm.phone }} <br>
            (请确保电话填写准确，否则会影响物流查询) <br>
          </div>
          <el-button type="primary" @click="goExpress(refundForm.refund_id)">填写商品寄回的快递信息</el-button>
        </div>

        <div v-else class="express">
          <h1>
            请把商品寄回至
          </h1>
          <div class="refund-text2">
            {{ warehouseName }}<br>
            {{ area }}
          </div>
          <el-form ref="form" label-width="90px" :show-message="false">
            <el-form-item label="快递公司：">
              <el-select v-model="companyValue" style="width: 100%" placeholder="请选择">
                <el-option
                  v-for="item in companyList"
                  :key="item"
                  :label="item"
                  :value="item"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="快递单号：">
              <el-input v-model="number" />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="saveExpressInfo">确认</el-button>
            </el-form-item></el-form>
        </div>
      </div>

      <!-- <div class="border orderDetail_info">
        <p class="p1">下单时间：{{ refundForm.create_time }}</p>
      <p class="p1" style="margin-bottom:40px">支付金额：¥102.95</p>
        <p class="p1">实名信息：陈*文 440402*********9016</p>
        <p class="p1">收货地址：陈*文  170****0101   广东省 珠海市 香洲区 珠澳跨境工业区</p>
        <p class="p1">物流信息：圆通速递配送    运单号：532069494266</p>
      </div> -->
      <table cellspacing="0" cellpadding="0" class="orderDetail_table">
        <thead>
          <tr>
            <th>商品信息</th>
            <th>单价</th>
            <th>数量</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(item,index) in refundForm.product_detail_models" :key="index">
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
                  {{ item.name }}
                  <div>
                    {{ item.product_attr }}
                  </div>
                </div>

              </div>
            </td>
            <td>{{ `${getCurrencyType()} ${toFixedPrice(item.price)}` }}</td>
            <td>x{{ item.count }}</td>
          </tr>
        </tbody>
      </table>

    </div>
  </div>

</template>

<script>
import { getRefundInfo } from '@/api/shop/refund.js'
import { getCurrency } from '@/api/api'
import { toFixed } from '@/utils/common'
import { mapActions } from 'vuex'
import { getExpressInfo, saveExpressInfo } from '@/api/shop/refund.js'
export default {
  name: 'UserOrderDetail',
  components: {
  },
  props: [],
  data() {
    return {
      currency: null,
      refundAmountStr: '',
      shippingAmount: null,
      active: 0,
      company: '',
      expressText: '',
      refundForm: {
        order_id: this.$route.params.orderId,
        refund_id: null,
        create_time: '',
        status: 0,
        product_detail_models: [],
        refund_amount: 0.00,
        discount_amount: 0.00,
        refund_area: '',
        name: '',
        phone: '',
        reason: '7天无理由退货'
      },
      companyValue: '',
      number: '',
      area: '',
      warehouseName: '',
      companyShow: false,
      companyList: [],
      companyIndex: 0
    }
  },
  computed: {
  },
  async mounted() {
    await this.onGetRefundInfo()
  },
  methods: {
    ...mapActions([
      'loadingOpen', // 打开
      'loadingStop', // 关闭
      'loadingHide' // 直接关闭
    ]),
    async onGetRefundInfo() {
      this.loadingOpen()
      this.currency = await this.getCurrencyType()
      const response = await getRefundInfo({ id: this.$route.query.id })
      this.loadingStop()
      this.refundForm = response.body
      this.refundAmountStr = response.body.refund_amount
      this.shippingAmount = response.body.shipping_amount
      this.refundForm.create_time = this.parseTime(response.body.create_time)
      this.company = response.body.company
      this.expressText = response.body.company + ' ' + response.body.express_number
      if (response.body.status === 3) {
        this.active = 1
      } else if (response.body.status === 5 || response.body.status === 6) {
        this.active = 2
      } else {
        this.active = response.body.status
      }
    },
    getCurrencyType() {
      return getCurrency() || 'HKD'
    },
    back() {
      this.$router.back()
    },
    toFixedPrice(value) {
      return toFixed(value)
    },
    go(id) {
      this.$router.push(id)
      // this.$router.push('/express/' + id)
    },
    // 日期格式化
    parseTime(time, pattern) {
      if (arguments.length === 0 || !time) {
        return null
      }
      const format = pattern || '{y}-{m}-{d} {h}:{i}:{s}'
      let date
      if (typeof time === 'object') {
        date = time
      } else {
        if ((typeof time === 'string') && (/^[0-9]+$/.test(time))) {
          time = parseInt(time)
        } else if (typeof time === 'string') {
          time = time.replace(new RegExp(/-/gm), '/')
        }
        if ((typeof time === 'number') && (time.toString().length === 10)) {
          time = time * 1000
        }
        date = new Date(time)
      }
      const formatObj = {
        y: date.getFullYear(),
        m: date.getMonth() + 1,
        d: date.getDate(),
        h: date.getHours(),
        i: date.getMinutes(),
        s: date.getSeconds(),
        a: date.getDay()
      }
      const time_str = format.replace(/{(y|m|d|h|i|s|a)+}/g, (result, key) => {
        let value = formatObj[key]
        // Note: getDay() returns 0 on Sunday
        if (key === 'a') { return ['日', '一', '二', '三', '四', '五', '六'][value] }
        if (result.length > 0 && value < 10) {
          value = '0' + value
        }
        return value || 0
      })
      return time_str
    },

    toRefundFollow(id) {
      this.$router.push('/user/orderFollow?id=' + id)
    },
    async goExpress(id) {
      // this.$router.push('/express?id=' + id)
      this.loadingOpen()
      const response = await getExpressInfo({ refund_id: this.$route.query.id })
      this.loadingStop()
      this.companyValue = response.body.company
      this.number = response.body.number
      this.area = response.body.area
      this.warehouseName = response.body.warehouse_name
      for (let i = 0; i < response.body.express_company_list.length; i++) {
        this.companyList.push(response.body.express_company_list[i].company_name)
        if (response.body.company === response.body.express_company_list[i].company_name) {
          this.companyValue = response.body.express_company_list[i].company_name
        }
      }
      this.companyShow = true
    },
    async saveExpressInfo() {
      this.loadingOpen()
      const response = await saveExpressInfo({ refund_id: this.$route.query.id, company: this.company, number: this.number })
      this.loadingStop()
      if (response.head.code === '00') {
        this.$notify({
          message: '保存成功',
          type: 'success'
        })
        setTimeout(() => { window.location.reload() }, 1000)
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
.address-container{
  text-align: center;
}
.refund-text{
  color: #000;
  font-size: 16px;
  margin-bottom: 10px;
  line-height: 20px;
}
.refund-text2{
  color: #666;
  margin-bottom: 10px;
  line-height: 20px;
}
.express{
  text-align: left;
  width: 50%;
  h1{
    margin-bottom: 10px;
    font-size: 16px;
  }
  .refund-text2{
    margin-bottom: 20px;
  }
}
}
</style>

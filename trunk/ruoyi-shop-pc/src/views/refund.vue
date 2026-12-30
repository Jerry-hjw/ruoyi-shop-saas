<template>
  <div class="user">
    <div class="layout">
      <div class="user_left">
        <UserMenu />
      </div>
      <div class="user_main">
        <div class="order_top">
          <span>申请退货</span>
        </div>
        <div class="order_main">
          <div
            v-for="(item) in refundForm.product_list"
            :key="item.id"
            class="li"
          >
            <div class="cart-img">
              <el-image :src="item.pic | getImg" fit="contain">
                <div slot="error" class="image-slot">
                  <img src="~@/assets/icons/noPicture.png" alt="">
                </div>
              </el-image>
            </div>
            <div class="flexAuto cart-main">
              <div class="cart-title">{{ item.name }}</div>
              <div class="cart-title">{{ item.product_attr }}</div>
              <div class="flexContainer flexBetween">
                <div class="cart-amount">{{ getCurrencyType() + item.price }}</div>

              </div>
            </div>
            <div class="cart-sum">
              <el-input-number
                v-model="item.count"
                :disabled="isDisable"
                :min="refundForm.product_list.length > 1 ? 0 : 1"
                :max="item.check_count"
                size="mini"
                @change="(e,old)=>handleChange(e, old, item)"
              />
            </div>
          </div>
          <div class="info-container">
            <p v-if="warehouseType === 1" class="subtext">国内仓订单不支持部分退款</p>
            <el-form ref="form" :model="refundForm" label-width="120px">
              <el-form-item label="退货原因：">
                <el-select v-model="refundForm.reason" @change="onConfirm">
                  <el-option v-for="item in columns" :key="item" :label="item" :value="item" />
                </el-select>
              </el-form-item>
              <el-form-item label="退货金额：">
                <div>{{ currency + ' ' + toFixedPrice(refundForm.refund_price_sum)}}</div>
              </el-form-item>
              <el-form-item label="退优惠券：">
                <div>{{'-'+ currency + ' ' + toFixedPrice(refundForm.refund_discount_amount)}}</div>
              </el-form-item>
              <el-form-item label="退会员折扣：">
                <div>{{'-'+ currency + ' ' + toFixedPrice(refundForm.refund_member_discount_amount)}}</div>
              </el-form-item>
              <el-form-item label="退积分抵扣：">
                <div>{{'-'+ currency + ' ' + toFixedPrice(refundForm.integration_amount)}}</div>
              </el-form-item>
              <el-form-item label="退手续费：">
                <div>{{ currency + ' ' + toFixedPrice(refundForm.refund_charge_amount)}}</div>
              </el-form-item>
              <el-form-item label="应退款金额：">
                <div class="cart-amount">{{ currency + ' ' + toFixedPrice(refundForm.refund_amount)}}</div>
              </el-form-item>
<!--              <el-form-item label="运费：">-->
<!--                <div class="cart-amount">{{ currency + shippingAmount }}</div>-->
<!--              </el-form-item>-->
              <el-form-item label="退货说明：">
                <el-input v-model="refundForm.remarks" placeholder="选填" />
              </el-form-item>
              <el-form-item label="上传凭证：">
                <el-upload
                  class="avatar-uploader"
                  action="#"
                  list-type="picture-card"
                  :before-upload="beforeRead"
                  :on-change="changeUpload"
                  :file-list="fileList"
                  :auto-upload="false"
                >

                  <i slot="default" class="el-icon-plus" />
                  <div slot="file" slot-scope="{file}">
                    <img
                      class="el-upload-list__item-thumbnail"
                      :src="file.url"
                      alt=""
                    >
                    <span class="el-upload-list__item-actions">
                      <span
                        class="el-upload-list__item-preview"
                        @click="handlePictureCardPreview(file)"
                      >
                        <i class="el-icon-zoom-in" />
                      </span>
                      <span
                        class="el-upload-list__item-delete"
                        @click="handleRemove(file, fileList)"
                      >
                        <i class="el-icon-delete" />
                      </span>
                    </span>
                  </div>
                </el-upload>
              </el-form-item>

              <el-form-item>
                <div v-if="warehouseType == 2" style="line-height:24px;color:#333;opacity: 0.5;">
                  由于该退款涉及跨境支付与结算，需时5~14个工作日，请您耐心等待，并留意到款信息，谢谢
                </div>
                <div style="line-height:24px;color:#333;opacity: 0.5;">
                  <i class="el-icon-warning" style="color: red;" />
                  如商品已申请提货并取消，需要等待后台管理员进仓后，才能选择商品进行退款，请耐心等待或联系客户处理
                </div>

              </el-form-item>

              <el-form-item>
                <el-button :disabled="currentTotalCount === 0" type="primary" @click="submit">提交申请</el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </div>
    </div>
    <el-dialog :visible.sync="dialogVisible">
      <img width="100%" :src="dialogImageUrl" alt="">
    </el-dialog>
  </div>
</template>

<script>
import UserMenu from '@/components/userMenu'
import { mapActions } from 'vuex'
import { getCurrency } from '@/api/api'
import { toFixed } from '@/utils/common'
import { PayTypeEnum } from '@/enums/payTypeEnum'
import { getImgUrl } from '@/api/api.js'
import { getShopProductList, getRefundAmount, saveRefund, uploadPic } from '@/api/shop/refund.js'
import Big from 'big.js'
import Compressor from 'compressorjs'

export default {

  name: 'Refund',

  components: {
    UserMenu
  },

  mixins: [],

  props: {},

  data() {
    return {
      currency: null,
      uploader: [],
      show: false,
      columns: [],
      disable: false,
      isDisable: false,
      warehouseType: null,
      refundForm: {
        order_id: this.$route.query.id,
        product_list: [],
        refund_price_sum: 0.00,
        refund_charge_amount: 0.00,
        refund_amount: 0.00,
        integration: 0,
        integration_amount: 0.00,
        remarks: '',
        img: '',
        reason: '',
        type: 0,
        refund_discount_amount: 0,
        refund_member_discount_amount: 0,
        refund_percent: 1
      },
      returnItemArr: [],
      disableObjectList: [],
      currentTotalCount: 0,
      totalCount: 0,
      fileList: [],
      dialogImageUrl: '',
      dialogVisible: false
    }
  },

  computed: {},

  watch: {},

  async created() {
    this.currency = getCurrency()
    const response = await getShopProductList({ order_id: this.$route.query.id })
    this.refundForm.refund_price_sum = response.body.refund_price_sum;
    this.refundForm.refund_charge_amount = response.body.charge_amount;
    this.refundForm.refund_discount_amount = response.body.coupon_discount_amount;
    this.refundForm.refund_amount = response.body.refund_amount;
    this.refundForm.integration = response.body.integration;
    this.refundForm.integration_amount = response.body.integration_amount
    this.refundForm.refund_member_discount_amount = response.body.member_discount_amount;
    this.warehouseType = response.body.warehouse_type

    for (let i = 0; i < response.body.shop_order_return_reasons.length; i++) {
      this.columns.push(response.body.shop_order_return_reasons[i].name)
    }

    this.refundForm.product_list = response.body.product_detail_model_list
    if (this.refundForm.product_list.length === 0) {
      this.$confirm('请等待管理员将商品重新入库，稍后再试').then(() => {
        this.back()
      })
    }

    let totalCount = 0
    for (const o of this.refundForm.product_list) {
      // 商品总数
      totalCount += o.count

      // 初始化：id_count  例：139_4
      const returnItem = o.id + '_' + o.count
      this.returnItemArr.push(returnItem)

      // 遍历时，分配各自的 disable
      let isDisable
      if (o.count === 1) {
        isDisable = false
      } else {
        isDisable = o.count === 1
      }
      this.disableObjectList.push({
        id: o.id,
        disable: isDisable
      })
    }
    this.totalCount = totalCount
    this.currentTotalCount = totalCount

    // if (this.warehouseType === 1 || response.body.pay_type == PayTypeEnum[7].code) {
    if (this.warehouseType === 1 || response.body.pay_type === PayTypeEnum[15].code || (response.body.pay_type === PayTypeEnum[7].code && response.body.upop_refund_type === 1)) {
      this.isDisable = true
    }

    this.updateRefundProductPriceSum(true)
    if (totalCount === 1) {
      this.updateDisableObject(null, true, true)
    }
  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
    ...mapActions([
      'loadingOpen', // 打开
      'loadingStop', // 关闭
      'loadingHide' // 直接关闭
    ]),
    getCurrencyType() {
      return getCurrency()
    },
    handleChange(e, old, item) {
      // add
      if (new Big(e).gt(old)) {
        this.add(item.id, item.count)
      } else {
        this.reduce(item.id, item.count)
      }
    },
    handlePictureCardPreview(file, fileList) {
      console.log('fileList', fileList)
      this.dialogImageUrl = file.url
      this.dialogVisible = true
    },
    add(id, count) {
      this.currentTotalCount++
      const currentCount = count
      if (currentCount >= 1) {
        this.updateDisableObject(id, false, true)
      }
      this.updateReturnItemList(id, currentCount)
      this.updateRefundProductPriceSum(false)
      this.calculateRefundAmount()
    },
    reduce(id, count) {
      this.currentTotalCount--
      const currentCount = count
      if (this.currentTotalCount === 1) {
        this.updateDisableObject(id, true, true)
      } else if (currentCount === 0) {
        this.updateDisableObject(id, true, false)
      }
      this.updateReturnItemList(id, currentCount)
      this.updateRefundProductPriceSum(false)
      this.calculateRefundAmount()
    },
    updateRefundProductPriceSum(isAll) {
      this.refundForm.refund_product_price_sum = 0
      if (isAll) {
        for (const o of this.refundForm.product_list) {
          const price = o.price
          const count = o.count
          this.refundForm.refund_product_price_sum += count * price
        }
      } else {
        for (let i = 0; i < this.returnItemArr.length; i++) {
          const arr = this.returnItemArr[i].split('_')
          const count = Number(arr[1])
          const id = Number(arr[0])
          const price = this.getSalePriceById(id)
          this.refundForm.refund_product_price_sum += count * price
        }
      }
    },
    getSalePriceById(id) {
      for (const o of this.refundForm.product_list) {
        if (o.id === id) {
          return o.price
        }
      }
    },
    assignDisableObject(id) {
      for (const o of this.disableObjectList) {
        if (o.id === id) {
          return o.disable
        }
      }
    },
    back() {
      this.$router.back()
    },
    toFixedPrice(value) {
      return toFixed(value)
    },
    refundE() {
      this.show = true
    },
    go() {
      this.$router.push('/refundDetail')
    },
    getImg(imgPath) {
      return imgPath ? getImgUrl() + imgPath : null
    },
    onConfirm(value, index) {
      this.refundForm.type = index
      this.refundForm.reason = value
      this.show = false
    },
    updateDisableObject(id, isDisable, isUpdateAll) {
      for (const o of this.disableObjectList) {
        if (isUpdateAll) {
          o.disable = isDisable
        } else {
          if (o.id === id) {
            o.disable = isDisable
          }
        }
      }
    },
    async calculateRefundAmount() {
      const params = {
        order_id: this.refundForm.order_id,
        return_item_arr: this.returnItemArr
      }
      const response = await getRefundAmount(params)
      this.refundForm.refund_amount = response.body.refund_amount;
      this.refundForm.integration = response.body.integration;
      this.refundForm.integration_amount = response.body.integration_amount
      this.refundForm.refund_percent = response.body.refund_percent;
      this.refundForm.refund_price_sum = response.body.refund_price_sum;
      this.refundForm.refund_charge_amount = response.body.refund_charge_amount;
      this.refundForm.refund_member_discount_amount = response.body.member_discount_amount;
      this.refundForm.refund_discount_amount = response.body.refund_discount_amount;
    },
    updateReturnItemList(id, count) {
      for (let i = 0; i < this.returnItemArr.length; i++) {
        const arr = this.returnItemArr[i].split('_')
        const oId = Number(arr[0])
        if (oId === id) {
          this.returnItemArr[i] = oId + '_' + count
        }
      }
    },
    async submit() {
      // const toast = Toast.loading({
      //   duration: 0, // 持续展示 toast
      //   forbidClick: true,
      //   message: "提交中..."
      // });
      if (this.refundForm.reason === '') {
        this.$notify({
          message: '请选择退货原因',
          type: 'warning'
        })
        return
      }
      const formData = new FormData()
      if (this.fileList?.length > 0) {
        this.fileList.map((item) => {
          formData.append('file', item.raw)
        })
        const response = await uploadPic(formData)
        if (!response.body.success) {
          this.$notify({
            message: '上传图片失败',
            type: 'warning'
          })
          return
        }
        this.refundForm.img = response.body.pic_url
      }

      const responseSave = await saveRefund(this.refundForm)
      if (responseSave.head.code === '00') {
        this.$notify({
          message: '提交成功',
          type: 'success'
        })
        setTimeout(() => {
          this.back()
        }, 2000)
      }
      if (responseSave.head.code === '02') {
        this.$notify({
          message: responseSave.head.message,
          type: 'warning'
        })
      }
    },
    beforeRead(file) {
      if (file.type !== 'image/jpeg' && file.type !== 'image/png') {
        this.$notify({
          message: '上传文件必须是jpg或png格式',
          type: 'warning'
        })
        return false
      }
      return true
    },
    afterUpload(file) {
      console.log('afterUpload', file)
      const that = this
      new Compressor(file.file, {
        quality: 0.6, async success(file) {
          const formData = new FormData()
          formData.append('file', file, file.name)
          that.loadingOpen()
          const response = await uploadPic(formData)
          that.loadingStop()
          that.refundForm.img += response.body.pic_url
        }
      })
    },
    changeUpload(file, fileList) {
      // console.log(file, fileList, this.fileList)
      this.fileList = fileList
    },
    handleRemove(file, fileList) {
      let index = null
      this.fileList.map((v, i, arr) => {
        if (v.uid === file.uid) {
          index = i
        }
      })
      if (![null, undefined, ''].includes(index)) {
        this.fileList.splice(index, 1)
      }
      // console.log('changeUpload', this.fileList)
    }

  }
}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.user {
  background: #fff;
  padding: 40px 0;
  .layout {
    display: flex;
  }

  .user_left {
    width: 200px;
  }
  .user_main {
    flex: 1;
    margin-left: 20px;
    .order_top {
      height: 40px;
      border-bottom: 1px solid #ddd;
      span {
        font-size: 18px;
        color: #000;
        padding: 0 10px;
        border-bottom: 3px solid #fff;
        height: 100%;
        display: inline-block;
        font-weight: bold;
        margin-right: 10px;
      }
    }
    .more-container {
      text-align: center;
      padding: 10px 0;
    }
    .order_main {
      padding-top: 20px;
      .order_search {
        width: 100%;
        max-width: 350px;
        margin-bottom: 15px;
      }
      .allCheck-container{
        padding: 10px 15px;
      }
      .li {
        width: 100%;
        border: 1px solid #ddd;
        display: flex;
        align-items: center;
        padding: 10px;
        font-size: 15px;
        color: #000;
        margin-bottom: 15px;
        .cart-img,.image-slot{
          width: 70px;
          height: 70px;

          .el-image{
            width: 100%;
            height: 100%;
          }
        }

        .cart_div,.cart-img,.cart-main,.cart-sum {
          text-align: center;
          padding: 5px;
          line-height: 20px;
        }
        .cart-img{
          padding: 0px;
          border: 1px solid #ddd;
        }
        .cart-main{
          flex: 1;
        }
        .cart-title{
          text-align: left;
        }
      }
    }
    .info-container{
      padding-top: 10px;
      .el-form-item{
        margin-bottom: 5px;
      }
    }

  }
  .address-name{
      .p1{
        color: #000;
        font-size: 16px;
        margin-bottom: 10px;
      }
      .p2{
        color: #777;
        font-size: 14px;
        line-height: 19px;
      }
    }
    .lookAddress{
      color: #e62129;
      cursor: pointer;
    }
    .subtext{
      margin-bottom: 15px;
      color: #e62129;
      padding-top: 5px;
    }
    .cart-amount{
      color: #e62129;
      font-weight: 700;
    }
}
</style>

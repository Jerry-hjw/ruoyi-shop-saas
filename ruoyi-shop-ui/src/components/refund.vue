<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="申请退货"
      left-text=""
      left-arrow
      @click-left="back"
    >
      <template #right>
        <!--        <div class="cart-header-right">管理</div>-->
      </template>
    </van-nav-bar>
    <div class="wrapper">
      <div class="cart-body">
        <template>
          <li class="li" v-for="item in refundForm.product_list" :key="item.id">
            <div class="cart-list">
              <div class="flexContainer flexCenter cart-good-li">
                <div class="cart-list-right flexContainer flexCenter flexAuto">
                  <div class="cart-img">
                    <img :src=getImg(item.pic) alt="">
                  </div>
                  <div class="flexAuto cart-main">
                    <div class="cart-title">{{ item.name }}</div>
                    <div class="cart-title">{{ item.product_attr }}</div>
                    <div class="flexContainer flexBetween">
                      <div class="cart-amount">{{ getCurrencyType()+ ' ' + item.price }}</div>
                      <div class="cart-sum">
                        <van-stepper
                          v-model="item.can_return_count"
                          min="0"
                          :max=item.checkReturnCount
                          :disable-minus=assignDisableObject(item.id)
                          :disabled=isDisable
                          disable-input
                          @plus="add(item.id, item.can_return_count)"
                          @minus="reduce(item.id, item.can_return_count)"
                          input-width="25px" button-size="22px"
                          integer
                        />
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </li>

        </template>
        <van-divider
          v-if="warehouseType === 1"
          :style="{ color: '#bbb',
            borderColor: '#bbb',}"
        >国内仓订单不支持部分退款
        </van-divider>
        <div class="address-container">
          <van-field
            center
            label="退货原因："
            :value=refundForm.reason
            right-icon="arrow"
            readonly
            @click="refundE"
          >
          </van-field>
          <van-field
            label="退货金额："
            :value="currency +' '+ toFixedPrice(refundForm.refund_price_sum)"
            readonly
          />
          <van-field
            label="退优惠券："
            :value="'-'+currency +' '+ toFixedPrice(refundForm.refund_discount_amount)"
            readonly
          />
          <van-field
            label="退会员折扣："
            :value="'-'+currency +' '+ toFixedPrice(refundForm.refund_member_discount_amount)"
            readonly
          />
          <van-field
            label="退积分抵扣："
            :value="'-'+currency +' '+ toFixedPrice(refundForm.integration_amount)"
            readonly
          />
<!--          <van-field-->
<!--            label="退运费："-->
<!--            :value="currency +' '+ toFixedPrice(shippingAmount)"-->
<!--            readonly-->
<!--          />-->
          <van-field
            label="退手续费："
            :value="currency +' '+  toFixedPrice(refundForm.refund_charge_amount)"
            readonly
          />
          <van-field
            label="应退款金额："
            :value="currency +' '+ toFixedPrice(refundForm.refund_amount)"
            error
            readonly
          />
          <van-field
            label="退货说明："
            v-model="refundForm.remarks"
            placeholder="选填"
          />
          <van-field
            name="uploader"
            label="上传凭证"
          >
            <template #input>
              <van-uploader
                v-model="uploader"
                :before-read="beforeRead"
              />
            </template>
          </van-field>
        </div>
      </div>
      <div class="cart-body" v-if="warehouseType == 2">
        <div style="line-height:24px;color:#333;opacity: 0.5;">
          <van-icon name="warning-o" size="18" color="red" style="vertical-align: -15%"/>
          由于该退款涉及跨境支付与结算，需时5~14个工作日，请您耐心等待，并留意到款信息，谢谢
        </div>
        <div style="line-height:24px;color:#333;opacity: 0.5;">
          <van-icon name="warning-o" size="18" color="red" style="vertical-align: -15%"/>
          如商品已申请提货并取消，需要等待后台管理员进仓后，才能选择商品进行退款，请耐心等待或联系客户处理
        </div>
      </div>
    </div>
    <div class="cart-footer flexContainer flexCenter">
      <div class="cart-btn" @click="submit">提交申请</div>
    </div>
    <van-popup
      v-model="show"
      round
      position="bottom"
    >
      <van-picker
        show-toolbar
        :columns="columns"
        @cancel="show = false"
        @confirm="onConfirm"
      />
    </van-popup>
  </div>
</template>

<script>
import {getCurrency} from "@/api/api";
import {getShopProductList, getRefundAmount, saveRefund, uploadPic} from "@/api/shop/refund.js"
import {getImgUrl} from "@/api/api.js"
import {Notify, Toast} from "vant";
import {toFixed} from "@/utils/common";
import {PayTypeEnum} from "@/enums/payTypeEnum";
import {Dialog} from "vant";

export default {

  name: 'refund',

  mixins: [],

  components: {},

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
        order_id: this.$route.params.id,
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
    }
  },

  computed: {},

  watch: {},

  created() {
    this.currency = getCurrency();
    getShopProductList({order_id: this.$route.params.id}).then(response => {
      this.refundForm.refund_price_sum = response.body.refund_price_sum;
      this.refundForm.refund_charge_amount = response.body.charge_amount;
      this.refundForm.refund_discount_amount = response.body.coupon_discount_amount;
      this.refundForm.refund_amount = response.body.refund_amount;
      this.refundForm.integration = response.body.integration;
      this.refundForm.integration_amount = response.body.integration_amount
      this.refundForm.refund_member_discount_amount = response.body.member_discount_amount;

      this.warehouseType = response.body.warehouse_type;
      for (let i = 0; i < response.body.shop_order_return_reasons.length; i++) {
        this.columns.push(response.body.shop_order_return_reasons[i].name)
      }
      this.refundForm.product_list = response.body.product_detail_model_list;
      this.refundForm.product_list.map(v => {
        v.checkReturnCount = v.can_return_count
      })
      if (this.refundForm.product_list.length === 0) {
        Dialog.alert({
          message: '请等待管理员将商品重新入库，稍后再试',
        }).then(() => {
          this.back();
        });
      }

      let totalCount = 0;
      for (const o of this.refundForm.product_list) {
        // 商品总数
        totalCount += o.can_return_count

        // 初始化：id_count  例：139_4
        const returnItem = o.id + '_' + o.can_return_count;
        this.returnItemArr.push(returnItem);

        // 遍历时，分配各自的 disable
        let isDisable;
        if (o.can_return_count === 1) {
          isDisable = false;
        } else {
          isDisable = o.can_return_count === 1;
        }
        this.disableObjectList.push({
          id: o.id,
          disable: isDisable
        })
      }
      this.totalCount = totalCount;
      this.currentTotalCount = totalCount;

      // if (this.warehouseType === 1 || response.body.pay_type == PayTypeEnum[7].code) {
      if (this.warehouseType === 1|| (response.body.pay_type == PayTypeEnum[7].code && response.body.upop_refund_type === 1)) {
        this.isDisable = true;
      }

      if(totalCount === 1){
        this.updateDisableObject(null, true, true)
      }
    })
  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    add(id, count) {
      this.currentTotalCount++;
      const currentCount = ++count;
      if (currentCount >= 1) {
        this.updateDisableObject(id, false, true);
      }
      this.updateReturnItemList(id, currentCount);
      this.calculateRefundAmount();
    },
    reduce(id, count) {
      this.currentTotalCount--;
      const currentCount = --count;
      if (this.currentTotalCount === 1) {
        this.updateDisableObject(id, true, true);
      } else if (currentCount === 0) {
        this.updateDisableObject(id, true, false);
      }
      this.updateReturnItemList(id, currentCount);
      this.calculateRefundAmount();
    },
    getSalePriceById(id) {
      for (const o of this.refundForm.product_list) {
        if (o.id === id) {
          return o.price;
        }
      }
    },
    assignDisableObject(id) {
      for (const o of this.disableObjectList) {
        if (o.id === id) {
          return o.disable;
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
      return imgPath?getImgUrl() + imgPath:null;
    },
    onConfirm(value, index) {
      this.refundForm.type = index;
      this.refundForm.reason = value;
      this.show = false
    },
    updateDisableObject(id, isDisable, isUpdateAll) {
      for (let o of this.disableObjectList) {
        if (isUpdateAll) {
          o.disable = isDisable;
        } else {
          if (o.id === id) {
            o.disable = isDisable;
          }
        }
      }
    },
    calculateRefundAmount() {
      let params = {
        order_id: this.refundForm.order_id,
        return_item_arr: this.returnItemArr
      }
      getRefundAmount(params).then(response => {
        this.refundForm.refund_amount = response.body.refund_amount;
        this.refundForm.integration = response.body.integration;
        this.refundForm.integration_amount = response.body.integration_amount
        this.refundForm.refund_percent = response.body.refund_percent;
        this.refundForm.refund_price_sum = response.body.refund_price_sum;
        this.refundForm.refund_charge_amount = response.body.refund_charge_amount;
        this.refundForm.refund_member_discount_amount = response.body.member_discount_amount;
        this.refundForm.refund_discount_amount = response.body.refund_discount_amount;
      })
    },
    updateReturnItemList(id, count) {
      for (let i = 0; i < this.returnItemArr.length; i++) {
        const arr = this.returnItemArr[i].split('_');
        const oId = Number(arr[0]);
        if (oId === id) {
          this.returnItemArr[i] = oId + "_" + count;
        }
      }
      // console.log(this.returnItemArr);
    },
    submit() {
      // const toast = Toast.loading({
      //   duration: 0, // 持续展示 toast
      //   forbidClick: true,
      //   message: "提交中..."
      // });
      if (this.refundForm.reason === '') {
        Notify({type: "warning", message: "请选择退货原因"})
        return;
      }
      let formData = new FormData();
      if (this.uploader.length > 0) {
        this.uploader.map((item) => {
          formData.append('file', item.file);
        })
        uploadPic(formData).then(response => {
          if (!response.data.body.success) {
            Notify({type: "warning", message: "上传图片失败"})
            return;
          }
          this.refundForm.img = response.data.body.pic_url;
          saveRefund(this.refundForm).then(response => {
            if (response.head.code === "00") {
              Notify({type: "success", message: "提交成功"})
              setTimeout(() => {
                Toast.clear();
                this.back();
              }, 2000)
            }
            if (response.head.code === "02") {
              Notify({type: "warning", message: response.head.message})
              Toast.clear();
            }
          })
        })
      } else {
        saveRefund(this.refundForm).then(response => {
          if (response.head.code === "00") {
            Notify({type: "success", message: "提交成功"})
            setTimeout(() => {
              Toast.clear();
              this.back();
            }, 1000)
          }
          if (response.head.code === "02") {
            Notify({type: "warning", message: response.head.message})
            Toast.clear();
          }
        })
      }
    },
    beforeRead(file) {
      if (file.type !== 'image/jpeg' && file.type !== 'image/png') {
        Notify({type: 'warning', message: "上传文件必须是jpg或png格式"});
        return false;
      }
      return true;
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
}

.cart-list {
  background: #fff;
  border-radius: 10px;
  padding: 15px 10px 10px;
  margin-bottom: 15px;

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

.cart-disabled {
  background: #e6e6e6;

  .cart-amount-disabled {
    color: #333;
    padding: 0px 8px;
    border-radius: 20px;
    line-height: 24px;
    height: 24px;
    background: #c6c6c6;
  }
}

.cart-footer {
  max-width: 750px;
  position: fixed;
  bottom: 00px;
  padding: 10px;
  background: #fff;
  width: 100%;
  box-shadow: 0 0 5px #ccc;
}

.cart-btn {
  width: 100%;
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

.address-container {
  background: #fff;
  border-radius: 10px;
  margin-bottom: 15px;
  overflow: hidden;
}

.cart-good-li {
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 10px;
  padding-bottom: 5px;
}

.cart-list .cart-good-li:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

@media screen and (max-width: 320px) {
  .cart-btn {
  }
}

.features {
  line-height: 40px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>


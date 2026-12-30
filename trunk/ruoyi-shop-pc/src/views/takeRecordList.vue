<template>
  <div class="user">
    <div class="layout">
      <div class="user_left">
        <UserMenu />
      </div>
      <div class="user_main">
        <div class="order_top">
          <span>线下自提</span>
          <div v-if="!takeAll && !isRefund" class="cart-btn">
            <el-button type="primary" @click="toTakeDelivery(recordForm.order_id)">我要自提/代提</el-button>
          </div>
        </div>
        <div class="order_main">

          <div
            v-for="(i) in recordList"
            :key="i.id"
            class="order_list"
          >
            <div class="order-header-container">
              <span class="span2"><el-tag type="danger">{{ i.status }}</el-tag></span>
              <span class="span1">{{ i.create_time }}</span>
            </div>
            <div
              v-for="(item,index) in i.goods_model_list"
              :key="item.id+ index"
              class="li_in"
            >
              <div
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

                </div>
                <div class="cart-sum">
                  X{{ item.count }}
                </div>
              </div>

            </div>
            <div class="record_info">
              <div class="order_bottom">
                <span class="span1">提货人: {{ i.pick_name }} {{ i.id_number }}</span>
              </div>
              <div class="order_bottom">
                <span class="span1">提货地址: {{ i.area }} </span>
              </div>
              <div class="order_bottom">
                <span class="span1">联系电话: {{ i.phone }} </span>
              </div>
              <div class="order_bottom order_bottom2">
                <div v-if="i.status === '待核销'" style="margin-left: auto">
                  <el-button type="primary" @click="updateRecord(i.id)">修改</el-button>
                  <el-button type="primary" @click="changeStatus(i.id)">取消</el-button>
                  <el-button type="primary" @click="getQrcode(i)">提货码</el-button>

                </div>
              </div>
            </div>

          </div>

        </div>
      </div>
    </div>
    <el-dialog :visible.sync="showSetPassword" title="请输入提货密码">
      <el-form>
        <el-form-item>
          <el-input v-model="password" type="password" />

        </el-form-item>
        <el-button type="primary" @click="submitPassword">确定</el-button>

      </el-form>
    </el-dialog>
    <el-dialog :visible.sync="show" title="提货码">
      <div>
        <div class="tic">请到提货点交给工作人员进行处理</div>
        <div class="tic">请提货人携带有效证件<span style="color:#F00; font-weight:bold">正本</span>提货</div>
      </div>
      <div style="text-align: center">
        <el-image style="width: 180px;height: 180px;" :src="qrcode" fit="contain" @click="refreshQrcode">
          <div
            slot="error"
            class="error_code"
            style="width: 100%;height: 100%;display: flex;justify-content: center;align-items: center;cursor: pointer;"
          >
            <div style="margin-top: 0px;color:#999">点击图片刷新提货码</div>
          </div>
        </el-image>
      </div>
      <div style="text-align: center;color:#999">
        二维码失效时间：{{ timeOut }}
      </div>
    </el-dialog>
  </div>
</template>

<script>
import UserMenu from '@/components/userMenu'
import { getTakeRecord, checkTimeOut, changeStatusById, changeQrcode, checkPassword } from '@/api/shop/takeDelivery.js'
import { getMemberInfo } from '@/api/shop/personal'
import { mapActions } from 'vuex'
import QRCode from 'qrcode'

export default {
  name: 'TakeRecordList',
  components: {
    UserMenu
  },
  props: [],
  data() {
    return {
      recordList: [],
      pickUpId: null,
      show: false,
      qrcode: '',
      takeAll: false,
      isRefund: false,
      timeOut: null,
      recordForm: {
        order_id: this.$route.query.id
      },
      showSetPassword: false,
      password: null,
      currentObj: {}
    }
  },
  computed: {
  },
  watch: {
  },
  async mounted() {
    await this.getRecord()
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
    async getRecord() {
      this.loadingOpen()
      const response = await getTakeRecord({ order_id: this.$route.query.id })
      this.loadingStop()
      this.recordList = response.body.take_record_models || []
      this.takeAll = response.body.take_all
      this.isRefund = response.body.refund
      if (this.recordList.length <= 0) {
        this.toTakeDelivery(this.recordForm.order_id)
      }
    },
    toTakeDelivery(id) {
      this.$router.push('/user/takeDelivery?id=' + id)
    },
    updateRecord(pickId) {
      this.$router.push('/user/updateTakeRecord?id=' + pickId)
    },
    changeStatus(id) {
      const that = this
      this.$confirm('确认取消该提货单吗？')
        .then(async _ => {
          that.loadingOpen()
          await changeStatusById({ id: id })
          that.loadingStop()
          that.getRecord()
        })
    },
    async getQrcode(obj) {
      this.currentObj = obj
      const response = await getMemberInfo()
      var is_take_password_by_qrcode = response.body.is_take_password_by_qrcode
      var password = response.body.take_delivery_password
      if (is_take_password_by_qrcode === 0) {
        this.buildQrcode(this.currentObj)
      } else {
        if (password == null || password === '') {
          this.$router.push({ name: 'UpdateTakeDeliveryPassword', query: { type: 1 }})
          return
        }
        this.showSetPassword = true
        this.password = null
      }
    },
    async buildQrcode(obj) {
      const response = await checkTimeOut({ id: obj.id })
      const timeOut = response.body.time_out
      QRCode.toDataURL('' + obj.pick_up_sn).then(url => {
        this.show = true
        this.qrcode = url
        if (timeOut != null) {
          this.timeOut = timeOut
        } else {
          this.timeOut = obj.time_out
        }
        this.pickUpId = obj.id
      }).catch(err => {
        console.error(err)
      })
    },
    async submitPassword(obj) {
      if (this.password == null) {
        this.$notify({
          message: '提货密码不能为空',
          type: 'warning'
        })
        return
      }
      const response = await checkPassword({ password: this.password })
      if (response.head.code === '00') {
        this.buildQrcode(this.currentObj)
        this.showSetPassword = false
      } else {
        this.$notify({
          message: response.head.message,
          type: 'warning'
        })
      }
    },
    async refreshQrcode() {
      const response = await changeQrcode({ id: this.pickUpId })
      QRCode.toDataURL('' + response.body.qr_code).then(url => {
        this.qrcode = url
        this.timeOut = response.body.time_out
      }).catch(err => {
        console.error(err)
      })
    }
  }

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.user{
  background: #fff;
  padding: 40px 0;
  .layout{
    display: flex;
  }

  .user_left{
    width: 200px;
  }
  .user_main{
    flex:1;
    margin-left: 20px;
    .order_top{
      height: 40px;
      border-bottom: 1px solid #ddd;
      display: flex;
      justify-content: space-between;
      align-items: center;
      span{
        font-size: 18px;
        color: #000;
        padding: 0 25px;
        border-bottom: 3px solid #fff;
        height: 100%;
        display: inline-block;
        font-weight: bold;
        margin-right: 10px;
        cursor: pointer;
      }
    }
    .more-container{
      text-align: center;
      padding: 10px 0;
    }
    .order_main{
      padding-top: 20px;
      .order_search{
        width: 100%;
        max-width: 350px;
        margin-bottom: 15px;
      }
    }
  }
  .li {
        width: 100%;

        display: flex;
        align-items: center;

        font-size: 15px;
        color: #000;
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
        .error_code{
        width: 100%;
        height: 100%;
        display: flex;
        justify-content: center;
        align-items: center;
      }
      }
      .order_list{
        margin-bottom: 25px;

      }
      .li_in{
        border: 1px solid #ddd;
        padding: 10px;
        margin-bottom: 5px;
      }
      .order-header-container{
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding-bottom: 5px;
        .span2{
          color: red;
        }
      }
      .record_info{
        padding-top: 10px;
      }
      .order_bottom{
        margin-bottom: 5px;
      }
      .order_bottom2{
        margin-top: 15px;
        margin-bottom: 50px;
      }
      .tic{
        text-align: center;
      }
      .cart-btn{
        margin-bottom: 20px;
      }

}
</style>

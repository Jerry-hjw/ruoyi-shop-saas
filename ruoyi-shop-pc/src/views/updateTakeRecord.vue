<template>
  <div class="user">
    <div class="layout">
      <div class="user_left">
        <UserMenu />
      </div>
      <div class="user_main">
        <div class="order_top">
          <span>申请提货</span>
        </div>
        <div class="order_main">
          <h1 style="font-size: 16px">选择要提货的商品</h1>
          <div class="allCheck-container">
            <el-checkbox
              v-model="allChecked"
              :disabled="isDisable"
              @change="allCheck"
            >全选</el-checkbox>
          </div>
          <div
            v-for="(item) in recordForm.product_list"
            v-show="selectedData.includes(item.order_item_id)"
            :key="item.order_item_id"
            class="li"
          >
            <div class="cart_div">
              <el-checkbox-group
                v-model="selectedData"
                :disabled="isDisable"
                @change="choose"
              >
                <el-checkbox
                  :key="item.order_item_id"
                  :label="item.order_item_id"
                >{{ '' }}</el-checkbox>
              </el-checkbox-group>
            </div>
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
                :min="1"
                :max="item.check_count"
                size="mini"
                @change="(e)=>handleChange(e, item)"
              />
            </div>
          </div>
          <div class="info-container info-container-max">
            <h1 style="font-size: 16px">提货人信息</h1>
            <p class="subtext">提货人本人需要与此证件信息一致</p>
            <el-form ref="form" :model="recordForm" label-width="120px">
              <el-form-item label="提货方式：">
                <el-select v-model="nameType" @change="onNameTypeConfirm">
                  <el-option v-for="item in nameTypes" :key="item" :label="item" :value="item" />
                </el-select>
              </el-form-item>
              <el-form-item label="提货人姓名：">
                <el-input v-model="recordForm.id_name" />
              </el-form-item>
              <el-form-item label="提货人手机号：">
                <el-input v-model="recordForm.pick_up_phone">
                  <el-select slot="prepend" v-model="recordForm.pick_up_area_code" style="width: 130px;" @change="onTypeAreaConfirm">
                    <el-option v-for="item in columnsAreaCode" :key="item.text" :label="item.text" :value="item" value-key="text" />
                  </el-select>
                </el-input>
              </el-form-item>
              <el-form-item label="证件类型：">
                <el-select v-model="idTypeText" @change="onTypeConfirm">
                  <el-option v-for="item in typeEnums" :key="item.text" :label="item.text" :value="item" value-key="text" />
                </el-select>

              </el-form-item>
              <el-form-item label="证件号码：">
                <el-input v-model="recordForm.id_number" />
              </el-form-item>
              <el-form-item label="预计提货时间：">
                {{recordForm.date}}
              </el-form-item>

              <h1 style="font-size: 16px">提货地址</h1>
              <el-form-item label="提货地区：">
                <div>{{ recordForm.area }}</div>
              </el-form-item>
              <el-form-item label="提货点：">
                <div>{{ recordForm.pick_up_point }}</div>
              </el-form-item>
              <el-form-item label="自提地址：">
                <div @click="showMap">{{ recordForm.store }} <span class="lookAddress">查看地址</span></div>

              </el-form-item>

              <el-form-item>
                <el-button type="primary" @click="enterPassword">提交申请</el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </div>
    </div>
    <el-dialog :visible.sync="mapShow" title="提货地区">
      <el-image :src="map | getImg" fit="contain">
        <div slot="error" class="image-slot">
          <img src="~@/assets/icons/noPicture.png" alt="">
        </div>
      </el-image>
      <div class="address-name">
        <!-- {{ recordForm.area }} -->
        <p class="p1">提货点1 - 酒微仓酒文化展厅</p>
        <p class="p2">澳门黑沙环马揸度博士大马路31-55号海景豪园店铺C </p>
        <p class="p3">预约电话:+853 2843 6796</p>
        <p class="p3">传真:+853 2843 6796</p>
      </div>
    </el-dialog>
    <el-dialog :visible.sync="showSetPassword" title="请输入提货密码">
      <el-form>
        <el-form-item>
          <el-input v-model="password" type="password" />
        </el-form-item>

        <el-button type="primary" @click="submitPassword">确定</el-button>

      </el-form>
    </el-dialog>
  </div>
</template>

<script>
import UserMenu from '@/components/userMenu'
import { mapActions } from 'vuex'
import { getCurrency } from '@/api/api'
import { saveUpdateRecord, checkPassword, updateTakeRecord } from '@/api/shop/takeDelivery.js'
import { getMemberInfo } from '@/api/shop/personal'
import { getImgUrl } from '@/api/api.js'

export default {
  name: 'TakeDelivery',
  components: {
    UserMenu
  },
  props: [],
  data() {
    return {
      isDisable: true,
      canSave: true,
      allChecked: false,
      storeShow: false,
      uploader: [],
      typeShow: false,
      typeAreaCodeShow: false,
      areaShow: false,
      timeShow: true,
      timeShowOpacity: true,
      minDate: new Date(1900, 0, 1),
      maxDate: new Date(2099, 10, 1),
      currentDate: new Date(),
      typeEnums: [],
      areaChild: [],
      disable: false,
      idTypeText: '',
      selectedData: [],
      mapShow: false,
      map: '',
      nameTypes: ['自提', '代提'],
      nameType: '',
      nameShow: false,
      recordForm: {
        id: this.$route.query.id,
        product_list: [],
        new_goods_list: [],
        id_type: null,
        id_number: '',
        id_name: '',
        total_num: null,
        pick_up_phone: '',
        pick_up_area_code: '',
        area: '',
        pick_up_point: '',
        store: '',
        take_type: null,
        date: ''
      },
      certificate: {
        name: '',
        number: '',
        type: null,
        typeText: '',
        phone: ''
      },
      errMsg: {
        mobile: '',
        name: '',
        number: ''
      },
      mapImgShow: false,
      mapImg: [],
      showSetPassword: false,
      password: null,
      is_take_password_by_delivery: null,
      columnsAreaCode: [{ text: '+86', value: '86' }, { text: '+853', value: '853' }, { text: '+852', value: '852' }],
      isLogin: false,
      isFullPath: false
    }
  },
  computed: {
  },
  watch: {
    map(val) {
      this.mapImg = []
      this.mapImg.push(this.getImg(val))
    }
  },
  async mounted() {
    const that = this
    await this.initCheckPassword()
    const response = await updateTakeRecord({ pick_up_id: this.$route.query.id })
    if (response.body.date) {
      response.body.date = response.body.date.replace(/-/g, '/')
    }
    this.recordForm.product_list = response.body.goods_model_list
    this.recordForm.area = response.body.area
    this.recordForm.id_name = response.body.name
    this.recordForm.id_number = response.body.number
    this.recordForm.pick_up_point = response.body.point
    this.recordForm.id_type = response.body.type
    this.recordForm.pick_up_phone = response.body.phone
    this.recordForm.pick_up_area_code = response.body.area_code
    this.pointId = response.body.point_id - 1
    this.idTypeText = response.body.type_name
    this.recordForm.take_type = response.body.take_type
    this.map = response.body.map
    this.recordForm.store = response.body.detail_area
    this.currentDate = this.timeFormat(new Date(response.body.date))
    this.recordForm.date = this.formatDate(new Date(response.body.date))
    // this.isDisable = response.body.stock_out;
    this.minDate = this.timeFormat(new Date(response.body.date))
    for (let i = 0; i < response.body.goods_model_list.length; i++) {
      if (response.body.goods_model_list[i].check) {
        this.selectedData.push(response.body.goods_model_list[i].order_item_id)
      }
    }
    if (this.selectedData.length === this.recordForm.product_list.length) {
      this.allChecked = true
    }
    // 证件类型
    for (let i = 0; i < response.body.type_enums.length; i++) {
      this.typeEnums.push({ text: response.body.type_enums[i].name, value: response.body.type_enums[i].code })
    }
    // 提货点
    for (let i = 0; i < response.body.area_child_list.length; i++) {
      this.areaChild.push({ text: response.body.area_child_list[i].name, id: response.body.area_child_list[i].id })
    }
    let totalNum = 0
    for (let i = 0; i < this.recordForm.product_list.length; i++) {
      totalNum += this.recordForm.product_list[i].count
    }
    if (totalNum === 1) {
      this.disable = true
    }
    if (response.body.certificate_number) {
      this.certificate.name = response.body.certificate_name
      this.certificate.type = response.body.certificate_type
      this.certificate.number = response.body.certificate_number
      this.certificate.typeText = response.body.type_text
      this.certificate.phone = response.body.member_phone
      this.certificate.areaCode = response.body.pick_up_area_code
    }
    this.nameType = response.body.take_type_text
    this.nameIndex = response.body.take_type
    if (this.recordForm.take_type === 1) {
      this.oldInfo.name = response.body.name
      this.oldInfo.number = response.body.number
      this.oldInfo.type = response.body.type
      this.oldInfo.typeText = response.body.type_name
      this.oldInfo.phone = response.body.phone
      this.oldInfo.area_code = response.body.area_code
    }
    this.allChecked = false
    // this.selectedData = []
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
    getCurrencyType() {
      return getCurrency()
    },
    async initCheckPassword() {
      const response = await getMemberInfo()
      this.is_take_password_by_delivery = response.body.is_take_password_by_delivery
      if (this.is_take_password_by_delivery !== 0) {
        var password = response.body.take_delivery_password
        var id = response.body.id
        if (id != null && (password == null || password === '')) {
          this.$router.push({ name: 'UpdateTakeDeliveryPassword', query: { type: 1 }})
          return
        }
      }
    },
    getImg(imgPath) {
      return imgPath ? getImgUrl() + imgPath : null
    },
    timeFormat(time) { // 时间格式化 2019-09-08
      const year = time.getFullYear()
      const month = time.getMonth()
      let day = time.getDate()
      let hour = time.getHours()
      if (hour < 9) {
        hour = 9
      } else if (hour > 21) {
        day++
        hour = 9
      }
      const minDate = new Date(year, month, day, hour, 0)
      return minDate
    },
    // 全选
    allCheck(val) {
      const checkedCount = this.selectedData.length
      if (val) {
        // 全选
        this.selectedData = this.recordForm.product_list.map(item => item.order_item_id)
      } else {
        // 取消全选
        if (checkedCount === this.recordForm.product_list.length) {
          // 如果不增加这个条件判断点击某一项时会全部取消
          this.selectedData = []
        }
      }
    },
    // 单选
    choose() {
      this.allChecked = this.selectedData.length === this.recordForm.product_list.length
    },
    handleChange(e, obj) {
    },
    onNameTypeConfirm(value) {
      this.nameType = value
      this.recordForm.take_type = value === '自提' ? 0 : 1
      if (this.recordForm.take_type === 0) {
        this.recordForm.id_name = this.certificate.name
        this.recordForm.id_type = this.certificate.type
        this.recordForm.id_number = this.certificate.number
        this.idTypeText = this.certificate.typeText
        this.recordForm.pick_up_phone = this.certificate.phone
        this.recordForm.pick_up_area_code = this.certificate.areaCode
      } else {
        this.recordForm.id_name = ''
        this.recordForm.id_type = ''
        this.recordForm.id_number = ''
        this.idTypeText = ''
        this.recordForm.pick_up_phone = ''
        this.recordForm.pick_up_area_code = '86'
      }
    },
    onTypeAreaConfirm(value, index) {
      this.recordForm.pick_up_area_code = value.value
    },
    onTypeConfirm(value, index) {
      this.idTypeText = value.text
      this.recordForm.id_type = value.value
    },
    enterPassword() {
      let totalNum = 0
      const result = []
      let sameCount = 0
      for (let i = 0; i < this.recordForm.product_list.length; i++) {
        const tempA = this.recordForm.product_list[i]
        for (let j = 0; j < this.selectedData.length; j++) {
          const tempB = this.selectedData[j]
          if (tempA.order_item_id === tempB) {
            result[sameCount] = tempA
            totalNum += this.recordForm.product_list[i].count
            sameCount++
          }
        }
      }
      const check = this.check()
      if (!check) {
        // this.$notify({
        //   message: '请填写正确的数据格式',
        //   type: 'warning'
        // });
        this.canSave = true
        return
      }
      if (sameCount === 0) {
        this.$notify({
          message: '至少选择一个商品',
          type: 'warning'
        });
        this.canSave = true
        return
      }
      if (this.recordForm.id_name == null || this.recordForm.id_name === '') {
        this.$notify({
          message: '提货人姓名不能为空',
          type: 'warning'
        });
        this.canSave = true
        return
      }
      if (this.recordForm.pick_up_phone == null || this.recordForm.pick_up_phone === '') {
        this.$notify({
          message: '提货人手机号不能为空',
          type: 'warning'
        });
        this.canSave = true
        return
      }
      if (this.recordForm.id_type == null || this.recordForm.id_type === '') {
        this.$notify({
          message: '证件类型不能为空',
          type: 'warning'
        });
        this.canSave = true
        return
      }
      if (this.recordForm.id_number == null || this.recordForm.id_number === '') {
        this.$notify({
          message: '证件号码不能为空',
          type: 'warning'
        });
        this.canSave = true
        return
      }
      if (this.recordForm.pick_up_point == null || this.recordForm.pick_up_point === '') {
        this.$notify({
          message: '提货点不能为空',
          type: 'warning'
        });
        this.canSave = true
        return
      }
      if (this.recordForm.date == null || this.recordForm.date === '') {
        this.$notify({
          message: '预计提货时间不能为空',
          type: 'warning'
        });
        this.canSave = true
        return
      }
      this.recordForm.total_num = totalNum
      this.recordForm.new_goods_list = result
      if (this.is_take_password_by_delivery === 0) {
        this.submitPassword()
      } else {
        this.showSetPassword = true
        this.password = null
        return
      }
    },
    async change(e) {
    },
    showMap() {
      this.mapShow = true
    },
    formatDate(time) {
      const year = time.getFullYear()
      const month = time.getMonth() + 1
      const day = time.getDate()
      const hour = time.getHours()
      return `${year}-${month}-${day} ${hour}:00`
    },
    check() {
      if (this.recordForm.id_name !== '') {
        if (this.recordForm.id_name.length > 20) {
          // this.errMsg.name = '姓名长度限制20位'
          this.$notify({
            message: '姓名长度限制20位',
            type: 'warning'
          });
          return false
        }
      }

      if (this.recordForm.pick_up_phone !== '') {
        const regx = /^[0-9-]+$/
        if (this.recordForm.pick_up_phone.length < 8 || this.recordForm.pick_up_phone.length > 11) {
          // this.errMsg.mobile = '手机号长度限制8~11位'
          this.$notify({
            message: '手机号长度限制8~11位',
            type: 'warning'
          });
          return false
        } else if (!regx.test(this.recordForm.pick_up_phone)) {
          // this.errMsg.mobile = '手机号格式不正确'
          this.$notify({
            message: '手机号格式不正确',
            type: 'warning'
          });
          return false
        }
      }

      if (this.recordForm.id_number !== '') {
        const regx = /^[A-Za-z0-9]+$/
        if (this.recordForm.id_type === 0) {
          if (this.recordForm.id_number.length < 15 || this.recordForm.id_number.length > 18) {
            // this.errMsg.number = '大陆身份证长度限制15~18位'
            this.$notify({
              message: '大陆身份证长度限制15~18位',
              type: 'warning'
            });
            return false
          } else if (!regx.test(this.recordForm.id_number)) {
            // this.errMsg.number = '只能输入数字和字母'
            this.$notify({
              message: '只能输入数字和字母',
              type: 'warning'
            });
            return false
          }
        } else {
          const regx = /^[A-Za-z0-9]+$/
          if (this.recordForm.id_number.length < 8 || this.recordForm.id_number.length > 20) {
            // this.errMsg.number = '证件号码长度限制8~20位'
            this.$notify({
              message: '证件号码长度限制8~20位',
              type: 'warning'
            });
            return false
          } else if (!regx.test(this.recordForm.id_number)) {
            // this.errMsg.number = '只能输入数字和字母'
            this.$notify({
              message: '只能输入数字和字母',
              type: 'warning'
            });
            return false
          }
        }
      }
      this.errMsg.name = ''
      this.errMsg.mobile = ''
      this.errMsg.number = ''
      return true
    },
    async submitPassword() {
      if (this.is_take_password_by_delivery === 0) {
        await this.submit()
      } else {
        if (this.password == null) {
          this.$notify({
              message: '提货密码不能为空',
              type: 'warning'
            });
          this.canSave = true
          return
        }
        const response = await checkPassword({ password: this.password })
        if (response.head.code === '00') {
          await this.submit()
        } else {
          this.$notify({
            message: response.head.message,
            type: 'warning'
          });
        }
      }
    },
    async submit() {
      // const toast = Toast.loading({
      //   duration: 0, // 持续展示 toast
      //   forbidClick: true,
      //   message: "提交中..."
      // });
      const that = this
      const response = await saveUpdateRecord(this.recordForm)
      if (response.head.code === '00') {
        this.$notify({
          message: '提交成功',
          type: 'success'
        });
        setTimeout(() => {
          that.back()
        }, 1000)
      } else {
        this.$notify({
          message: response.head.message,
          type: 'warning'
        });
        this.canSave = true
      }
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
      h1{
        margin-top: 20px;
      }
    }
    .info-container-max{
      max-width: 550px;
      .el-select{
        width: 100%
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
      margin-bottom: 10px;
      color: #e62129;
      padding-top: 5px;
    }
    .cart-amount{
      color: #e62129;
    }
    .el-checkbox__input.is-disabled.is-checked .el-checkbox__inner{
      background-color: #1890ff;
    border-color: #1890ff;
    }
}
</style>

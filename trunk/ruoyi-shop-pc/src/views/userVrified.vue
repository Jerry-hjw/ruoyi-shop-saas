<template>
  <div class="user">
    <div class="layout">
      <div class="user_left">
        <UserMenu />
      </div>
      <div class="user_main userVrified">
        <h1 class="h1">已保存实名认证</h1>
        <template v-if="!(memberProfile2.real_name && memberProfile2.card_number)">
          <el-button style="margin-top: 10px;margin-bottom:30px;" type="primary" @click="newUser">添加</el-button>
          <el-empty v-if="!isEditContainer" :image-size="150" description="暂无实名认证" />
        </template>
        <div v-else class="userVrified_ul">
          <li class="active">
            <p class="p1">{{ memberProfile2.real_name }}</p>
            <p class="p2">{{ cardTypeName2 }} <br>{{ memberProfile2.card_number }}</p>
            <p class="p3">
              <span class="span1" @click="modify">修改</span>
            </p>
            <i class="icon" />
          </li>
        </div>
        <h1 v-if="isEditContainer" class="h2">
          <span v-if="isEdit">修改实名认证</span>
          <span v-else>新增实名认证</span>
        </h1>
        <div v-if="isEditContainer" class="userVrified_form">
          <el-form v-if="!isHasBank" ref="form" :model="memberProfile" label-width="120px">
            <el-form-item label="姓名">
              <el-input v-model="memberProfile.real_name" placeholder="请输入姓名" />
            </el-form-item>
            <el-form-item label="证件类型">
              <el-select v-model="cardTypeName" style="width: 100%" placeholder="请选择" value-key="name" @change="onConfirm5">
                <el-option
                  v-for="item in columns5"
                  :key="item.name"
                  :label="item.name"
                  :value="item"
                />
              </el-select>
            </el-form-item>
            <el-form-item :label="labelName">
              <el-input
                v-model="memberProfile.card_number"
                :placeholder="memberProfile.card_type == 3 || memberProfile.card_type == 12 ? '请输入8位数字':'请输入您的证件号码'"
                :maxlength="memberProfile.card_type == 3|| memberProfile.card_type == 12 ? 8 : 20"
              />
            </el-form-item>
            <el-form-item>
              <div
                v-if="memberProfile.card_type == 3 || memberProfile.card_type == 12"
                style="line-height:24px;color:#333;opacity: 0.5;"
              >
                如您为港澳居民来往内地通行证，请您填写8位证件号，尾数两位换证次数无需填写。
              </div>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" :disabled="isHasBank" @click="onSubmit">保存</el-button>
            </el-form-item>
            <el-form-item>
              <div style="color: #f7575e;" >
                <i style="color: red;" class="el-icon-warning" /> 如需修改实名信息，请先解绑所有银行卡。
              </div>
            </el-form-item>
          </el-form>
          <el-form v-else ref="form" :model="memberProfile" label-width="120px">
            <el-form-item label="姓名">
              <el-input v-model="memberProfile.real_name" />
            </el-form-item>
            <el-form-item label="证件类型">
              <el-select v-model="cardTypeName" style="width: 100%" placeholder="请选择" value-key="name" @change="onConfirm5">
                <el-option
                  v-for="item in columns5"
                  :key="item.name"
                  :label="item.name"
                  :value="item"
                />
              </el-select>
            </el-form-item>
            <el-form-item :label="labelName">
              <el-input
                v-model="memberProfile.card_number"
                :placeholder="memberProfile.card_type == 3 || memberProfile.card_type == 12 ? '请输入8位数字':'请输入您的证件号码'"
                :maxlength="memberProfile.card_type == 3|| memberProfile.card_type == 12 ? 8 : 20"
              />
            </el-form-item>
            <el-form-item>
              <div
                v-if="memberProfile.card_type == 3 || memberProfile.card_type == 12"
                style="line-height:24px;color:#333;opacity: 0.5;"
              >
                如您为港澳居民来往内地通行证，请您填写8位证件号，尾数两位换证次数无需填写。
              </div>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" :disabled="isHasBank" @click="onSubmit">保存</el-button>
            </el-form-item>
            <el-form-item>
              <div style="color: #f7575e;" >
                <i style="color: red;" class="el-icon-warning" /> 如需修改实名信息，请先解绑所有银行卡。
              </div>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import UserMenu from '@/components/userMenu'
import { mapActions } from 'vuex'
import { getMemberProfile } from '@/api/shop/personal'
import { getKYCInfoList } from '@/api/shop/verified'
import { modifyVerified } from '@/api/shop/personal'

export default {
  name: 'UserVrified',
  components: {
    UserMenu
  },
  filters: {
    sexStatus(value) {
      if (value === 0 || value == null) {
        return '未设置'
      } else if (value === 1) {
        return '男'
      } else if (value === 2) {
        return '女'
      }
    },
    formatDate(value) {
      if (value == null) {
        return '未设置'
      } else {
        return value
      }
    }
  },
  props: [],
  data() {
    return {
      isEditContainer: false,
      isEdit: true,
      labelName: '证件号码',
      memberProfile: {
        real_name: null,
        card_number: null,
        head_icon: null
      },
      memberProfile2: {
        real_name: null,
        card_number: null,
        head_icon: null
      },
      isHasBank: false,
      cardTypeName: '',
      cardTypeName2: '',
      columns5: [{ name: '身份证', code: 0 }, { name: '护照', code: 1 }, { name: '港澳台居民身份证', code: 2 }, { name: '港澳居民往来大陆通行证（香港）', code: 3 }, { name: '港澳居民来往大陆通行证（澳门）', code: 12 }, { name: '台湾居民往来大陆通行证', code: 4 }, { name: '外国人永久居留身份证', code: 5 }, { name: '港澳居民居住证', code: 6 }, { name: '台湾居民居住证', code: 7 }, { name: '内地居民港澳通行证', code: 8 }, { name: '军官证', code: 9 }, { name: '警官证', code: 10 }, { name: '士兵证', code: 11 }],
      show5: false,
      urlType: null,
      type: null,
      returnType: null
    }
  },
  computed: {
  },
  async mounted() {
    this.urlType = this.$route.params.type
    this.type = this.$route.query.type
    this.returnType = this.$route.query.returnType
    await this.initMemberProfile()
    await this.initVerified()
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
    newUser() {
      this.isEditContainer = true
      this.isEdit = false
      this.memberProfile.real_name = ''
      this.cardTypeName = ''
      this.memberProfile.card_number = ''
    },
    reset() {
      this.memberProfile.real_name = ''
      this.cardTypeName = ''
      this.memberProfile.card_number = ''
      this.memberProfile2.real_name = ''
      this.cardTypeName2 = ''
      this.memberProfile2.card_number = ''
    },
    async initMemberProfile() {
      // const that = this
      this.loadingOpen()
      const response = await getMemberProfile()
      this.loadingStop()
      this.memberProfile2 = response.body
      this.memberProfile2.head_icon = response.body.head_icon
      this.cardTypeName = this.cardTypeFormat(response.body.card_type)

      const cardTypeName = this.cardTypeName
      this.cardTypeName2 = cardTypeName
      if (this.memberProfile2.card_type === 3) {
        this.labelName = '证件号码(H)'
        // this.memberProfile.card_number = this.memberProfile.card_number.toString().replace(/H/, '')
      } else if (this.memberProfile2.card_type === 12) {
        this.labelName = '证件号码(M)'
        // this.memberProfile.card_number = this.memberProfile.card_number.toString().replace(/M/, '')
      } else {
        this.labelName = '证件号码'
      }
    },
    async initVerified() {
      this.loadingOpen()
      const response = await getKYCInfoList()
      this.loadingStop()
      const banks = response.body.get_kycinfo_list
      if (banks && banks.length > 0) {
        for (let i = 0; i < banks.length; i++) {
          const bankType = banks[i].bank_type
          if (bankType === 0) {
            this.isHasBank = true
            break
          }
        }
      }
    },
    cardTypeFormat(value) {
      if (value === 0) {
        return '身份证'
      } else if (value === 1) {
        return '护照'
      } else if (value === 2) {
        return '港澳台居民身份证'
      } else if (value === 3) {
        return '港澳居民往来大陆通行证（香港）'
      } else if (value === 4) {
        return '台湾居民往来大陆通行证'
      } else if (value === 5) {
        return '外国人永久居留身份证'
      } else if (value === 6) {
        return '港澳居民居住证'
      } else if (value === 7) {
        return '台湾居民居住证'
      } else if (value === 8) {
        return '内地居民港澳通行证'
      } else if (value === 9) {
        return '军官证'
      } else if (value === 10) {
        return '警官证'
      } else if (value === 11) {
        return '士兵证'
      } else if (value === 12) {
        return '港澳居民往来大陆通行证（澳门）'
      } else {
        return ''
      }
    },
    modify() {
      this.isEditContainer = true
      this.isEdit = true
      this.memberProfile.real_name = this.memberProfile2.real_name
      this.cardTypeName = this.cardTypeName2
      this.memberProfile.card_number = this.memberProfile2.card_number
      this.memberProfile.card_type = this.memberProfile2.card_type
      if (this.memberProfile.card_type === 3) {
        this.labelName = '证件号码(H)'
        this.memberProfile.card_number = this.memberProfile.card_number.toString().replace(/H/, '')
      } else if (this.memberProfile.card_type === 12) {
        this.labelName = '证件号码(M)'
        this.memberProfile.card_number = this.memberProfile.card_number.toString().replace(/M/, '')
      } else {
        this.labelName = '证件号码'
      }
    },
    async onSubmit() {
      const that = this
      if (!that.memberProfile.real_name) {
        this.$notify({
          message: '姓名不能为空',
          type: 'warning'
        })
        return false
      }
      if (!that.cardTypeName) {
        this.$notify({
          message: '证件类型不能为空',
          type: 'warning'
        })
        return false
      }
      if (!that.memberProfile.card_number) {
        this.$notify({
          message: '证件号码不能为空',
          type: 'warning'
        })
        return false
      }
      if (that.memberProfile.card_type === 3 || that.memberProfile.card_type === 12) {
        const reg = /^\d{8}$/
        if (!reg.test(that.memberProfile.card_number)) {
          this.$notify({
            message: '证件类型为港澳居民来往大陆通行证的证件号码必须8位数',
            type: 'warning'
          })
          return false
        }
        // if (that.memberProfile.card_type == 3){
        //   that.memberProfile.card_number = 'H' + that.memberProfile.card_number;
        // }
        // if (that.memberProfile.card_type == 12){
        //   that.memberProfile.card_number = 'M' + that.memberProfile.card_number;
        // }
      }
      const params = {
        'real_name': this.memberProfile.real_name,
        'card_type': this.memberProfile.card_type,
        'card_number': this.memberProfile.card_number
      }
      this.loadingOpen()
      const response = await modifyVerified(params)
      this.loadingStop()
      const code = response.head.code
      if (code === '00') {
        this.$notify({
          message: '修改成功',
          type: 'success'
        })
        if (this.urlType === 1) {
          // this.$router.push({ name: 'placeOrder' })
        } else if (this.urlType === 2) {
          // this.$router.push({ name: 'verifiedEdit', params: { type: 3, orderId: this.$route.params.orderId, warehouseType: this.$route.params.warehouseType }})
        } else if (this.urlType === 3) {
          // this.$router.push({ name: 'verifiedEdit', params: { type: 4, orderId: this.$route.params.orderId, warehouseType: this.$route.params.warehouseType }})
        } else if (this.urlType === 4) {
          // this.$router.push({ name: 'verifiedUmf', params: { payType: this.$route.params.payType }})
        } else {
          this.isEditContainer = false
          await this.initMemberProfile()
          await this.initVerified()
        }
      } else {
        this.$notify({
          message: response.data.head.message,
          type: 'warning'
        })
      }
    },
    onConfirm5(value, index) {
      this.cardTypeName = value.name
      if (this.memberProfile.card_type !== value.code) {
        this.memberProfile.card_number = null
      }
      this.memberProfile.card_type = value.code
      if (this.memberProfile.card_type === 3) {
        this.labelName = '证件号码(H)'
      } else if (this.memberProfile.card_type === 12) {
        this.labelName = '证件号码(M)'
      } else {
        this.labelName = '证件号码'
      }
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
    .h1{
      height: 40px;
      border-bottom: 1px solid #ddd;
      font-size: 18px;
      color: #000;
      text-indent: 10px;
    }
  }
}
.userVrified{
  .userVrified_ul{
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    grid-row-gap: 10px;
    grid-column-gap: 10px;
    margin-bottom: 100px;
    li{
      border: 1px solid #ddd;
      border-top-width:7px;
      position: relative;
      .p1{
        border-bottom: 1px solid #ddd;
        font-size:14px ;
        color: #000;
        padding: 10px 15px;
      }
      .p2{
        padding: 10px 15px;
        font-size:14px ;
        color: #000;
      }
      .p3{
        padding: 10px 15px;
        font-size:14px ;
        color: #000;
        .span1{
          color: #666;
          display: inline-block;
          margin-right: 10px;
          cursor: pointer;
        }
      }
      .icon{
        display: none;
        position:absolute;
        width: 15px;
        height: 15px;
        bottom: 0px;
        right: 1px;
        z-index: 1;
        background: url(~@/assets/icons/icon_success_white.png);
        background-repeat: no-repeat;
        background-size: contain;
      }

    }
    li.active{
      border-color: $redColor;
      border-width: 2px;
      border-top-width: 7px;
      .icon{
        display: block;
      }
    }
    li.active:after{
      content: " ";
      position:absolute;
      width: 0;
      height: 0;
      border-bottom: 30px solid red;
      border-left: 30px solid transparent;
      right: 0px;
      bottom: 0px;
      z-index: 0;
    }
  }
  .h2{
    font-size: 18px;
    color: #000;
    margin-bottom: 20px;
  }
  .userVrified_form::v-deep{
    padding-top: 20px;
    width: 100%;
    max-width: 500px;
    .img_update{
      display: flex;
      margin-top: 10px;
      .avatar-uploader{
        margin-right: 20px;
      }
      .avatar-uploader .el-upload {
        cursor: pointer;
        position: relative;
        overflow: hidden;
      }
      .avatar-uploader .el-upload:hover {
        border-color: #409EFF;
      }
      .avatar-uploader-icon {
        font-size: 28px;
        color: #8c939d;
        width: 100px;
        height: 100px;
        line-height: 100px;
        text-align: center;

      }
      .icon{
        display: inline-block;
        width: 150px;
        height: 100px;
        background-size: 100% 100%;
      }
      .icon_back{
        background-image: url(~@/assets/icons/IDcard-back.png);
      }
      .icon_front{
        background-image: url(~@/assets/icons/IDcard-front.png);
      }
      .p{
        display: block;
        margin-top: -20px;
      }
      .avatar {
        width: 150px;
        height: 100px;
        display: block;
      }
    }

    .el-form-item__label{
      font-weight: normal;
      padding-right: 20px;
    }
    .el-form-item{
      margin-bottom: 5px;
    }
    .el-button{
      margin-top: 15px;
      padding: 15px 45px;
    }
    .el-form-item__error{
      position: initial;
    }
  }

}
</style>

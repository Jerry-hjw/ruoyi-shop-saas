<template>
  <div class="user">
    <div class="layout">
      <div class="user_left">
        <UserMenu />
      </div>
      <div class="user_main address">
        <h1 class="h1">已保存地址</h1>
        <el-button class="addButton" type="primary" @click="newAddress">新增地址</el-button>
        <div v-if="addressList.length>0" class="address_ul">
          <li v-for="obj,index in addressList" :key="index" :class="{'active': obj.default_status === 1}">
            <p class="p1">
              <span class="span">{{ obj.name }}</span>
              <span class="span">{{ obj.phone_number }}</span>
            </p>
            <p class="p2">{{ obj.province }}{{ obj.city }}{{ obj.region }}{{ obj.detail_address }}</p>
            <p class="p3">
              <span class="span1" @click="setDefault(obj)">设为默认</span>
              <span class="span1" @click="toAddressEdit(obj)">修改</span>
              <span class="span1" @click="deleteAdress(obj)">删除</span>
            </p>
            <i class="icon" />
          </li>
        </div>
        <el-empty v-else-if="!isEditContainer" :image-size="150" description="暂无地址" />

        <h1 v-if="isEditContainer" class="h2">
          <span v-if="isEdit">修改收货地址</span>
          <span v-else>新增收货地址</span>
        </h1>
        <div v-if="isEditContainer" class="address_form">
          <el-form ref="form" :model="receiveAddress" label-width="120px" :show-message="false">
            <el-form-item label="收货人" :required="true">
              <el-input v-model="receiveAddress.name" placeholder="请输入收货人"/>
            </el-form-item>
            <el-form-item label="手机号码" :required="true">
              <el-input v-model="receiveAddress.phone_number" :maxlength="11" placeholder="请输入手机号码"/>
            </el-form-item>
            <el-form-item label="所在地区" :required="true">
              <div class="block">
                <el-cascader
                  ref="address"
                  v-model="city"
                  :options="options"
                  :props="{value:'label'}"
                  @change="handleChange"
                />
              </div>
            </el-form-item>

            <el-form-item label="详细地址" :required="true" placeholder="请输入详细地址">
              <el-input
                v-model="receiveAddress.detail_address"
                type="textarea"
                :autosize="{ minRows: 2, maxRows: 4}"
              />
            </el-form-item>
            <el-form-item label="邮政编码">
              <el-input v-model="receiveAddress.post_code" :maxlength="6" placeholder="请输入邮政编码"/>
            </el-form-item>
            <el-form-item label="默认收货地址">
              <el-switch
                v-model="receiveAddress.default_status"
                active-color="#f00"
              />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="onSubmit">保存地址</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import areaList from '@/area'
import UserMenu from '@/components/userMenu'
import { getReceiveAddressList, modifyReceiveAddressDefaultSetting, deleteReceiveAddress, addReceiveAddress, getReceiveAddressEdit, modifyReceiveAddress } from '@/api/shop/address'

import { mapActions } from 'vuex'

export default {
  name: 'UserAddress',
  components: {
    UserMenu
  },
  props: [],
  data() {
    return {
      isEdit: false,
      isEditContainer: false,
      canSave: true,
      options: areaList,
      addressList: [],
      city: [],
      receiveAddress: {
        city: '',
        detail_address: '',
        name: '',
        phone_number: '',
        post_code: '',
        province: '',
        region: '',
        default_status: false
      }
    }
  },
  computed: {
  },
  async mounted() {
    await this.reset()
    await this.initAddressList()
  },
  methods: {
    ...mapActions([
      'loadingOpen', // 打开
      'loadingStop', // 关闭
      'loadingHide' // 直接关闭
    ]),
    reset() {
      this.canSave = true
      this.addressList = []
      this.isEditContainer = false
      this.isEdit = false
      this.city = []
      this.receiveAddress = {
        city: '',
        detail_address: '',
        name: '',
        phone_number: '',
        post_code: '',
        province: '',
        region: '',
        default_status: false
      }
    },
    back() {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page)
    },
    address() {
      this.$router.push({ name: 'addressEdit' })
    },
    newAddress() {
      this.isEditContainer = true
      this.isEdit = false
      this.city = []
      this.receiveAddress = {
        city: '',
        detail_address: '',
        name: '',
        phone_number: '',
        post_code: '',
        province: '',
        region: '',
        default_status: false
      }
    },
    async initAddressList() {
      this.loadingOpen()
      const response = await getReceiveAddressList()
      this.loadingStop()
      this.addressList = response.body.member_receive_address_model_list
    },
    async setDefault(obj) {
      const params = { id: obj.id, default_status: 1 }
      this.loadingOpen()
      const response = await modifyReceiveAddressDefaultSetting(params)
      this.loadingStop()
      if (response.head.code === '00') {
        await this.initAddressList()
      }
    },
    deleteAdress(obj) {
      const that = this
      const params = { id: obj.id }
      this.$confirm('确定删除？')
        .then(async _ => {
          that.loadingOpen()
          const response = await deleteReceiveAddress(params)
          if (response.head.code === '00') {
            this.$notify({ type: 'success', message: '删除成功' })
            await this.reset()
            setTimeout(() => {
              that.loadingStop()
              that.initAddressList()
            }, 2000)
          }

          that.loadingStop()
          // window.location.reload()
        })
    },
    async toAddressEdit(obj) {
      // this.$router.push({ name: 'addressEdit', params: { id: obj.id }})
      this.loadingOpen()
      const response = await getReceiveAddressEdit({ id: obj.id })
      this.loadingStop()
      this.receiveAddress = response.body
      this.receiveAddress.default_status = !!response.body.default_status
      this.city = [this.receiveAddress.province, this.receiveAddress.city, this.receiveAddress.region]
      this.isEditContainer = true
      this.isEdit = true
    },
    handleChange(e) {
      const obj = this.$refs['address'].getCheckedNodes();
      this.receiveAddress.area_code = obj[0].data.value;
      this.receiveAddress.province = e[0]
      this.receiveAddress.city = e[1]
      this.receiveAddress.region = e[2]
    },
    async onSubmit() {
      const that = this
      if (!this.canSave) {
        return false
      }
      if (!this.receiveAddress.name) {
        this.$notify({
          message: '收货人不能为空',
          type: 'warning'
        })
        return false
      }
      if (this.receiveAddress.phone_number.length !== 11) {
        this.$notify({
          message: '手机号码不正确',
          type: 'warning'
        })
        return false
      }
      if (!this.receiveAddress.city) {
        this.$notify({
          message: '所在地区不能为空',
          type: 'warning'
        })
        return false
      }
      if (!this.receiveAddress.detail_address) {
        this.$notify({
          message: '详细地址不能为空',
          type: 'warning'
        })
        return false
      }
      const regex = /[1-9]\d{5}(?!\d)/
      if (this.receiveAddress.post_code && !regex.test(this.receiveAddress.post_code)) {
        this.$notify({
          message: '邮政编码格式不正确',
          type: 'warning'
        })
        return false
      }
      this.canSave = false
      // var params = {}
      this.receiveAddress.default_status = this.receiveAddress.default_status ? 1 : 0
      if (this.isEdit) {
        this.loadingOpen()
        await modifyReceiveAddress(this.receiveAddress)
        this.$notify({ type: 'success', message: '修改成功' })
        await this.reset()
        setTimeout(() => {
          that.loadingStop()
          that.initAddressList()
        }, 2000)
      } else {
        this.loadingOpen()
        addReceiveAddress(this.receiveAddress)
        this.$notify({ type: 'success', message: '新增成功' })
        await this.reset()
        setTimeout(() => {
          that.loadingStop()
          that.initAddressList()
        }, 2000)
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
.address::v-deep{
  .address_ul{
    display: grid;
    grid-template-columns: repeat(4, 1fr);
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
        display: flex;
        justify-content:space-between;
      }
      .p2{
        padding: 10px 15px;
        font-size:14px ;
        color: #000;
        line-height: 20px;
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
  .address_form{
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
  .addButton{
    margin: 10px 0 30px;
  }
  .el-cascader{
    width: 100%;
  }

}
</style>

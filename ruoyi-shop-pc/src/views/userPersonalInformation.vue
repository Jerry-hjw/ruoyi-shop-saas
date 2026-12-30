<template>
  <div class="user">

    <div class="layout">
      <div class="user_left">
        <UserMenu />
      </div>
      <div class="user_main">
        <h1 class="h1">账户管理</h1>
        <div class="personalInformation_main">
          <el-form ref="form" :model="memberProfile" label-width="120px">
            <el-form-item label="头像">
              <el-upload
                class="avatar-uploader"
                action="#"
                :http-request="afterUpload"
                :show-file-list="false"
                :on-success="handleAvatarSuccess"
                :before-upload="beforeAvatarUpload"
              >
                <img v-if="memberProfile.head_icon" :src="memberProfile.head_icon | getImg" class="avatar">
                <img v-else src="~@/assets/icons/icon_header.png" class="avatar">
              </el-upload>
            </el-form-item>
            <el-form-item label="用户名">
              <el-input v-model="memberProfile.username" />
            </el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="memberProfile.gender">
                <el-radio :label="1">男</el-radio>
                <el-radio :label="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="生日">
              <el-date-picker
                v-model="memberProfile.birthday"
                type="date"
                placeholder="选择日期"
                format="yyyy-MM-dd"
                value-format="timestamp"
              />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" :disabled="!canSave" @click="onSubmit">{{ canSave ? '保存':'图片上传中....' }}</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import UserMenu from '@/components/userMenu'
import { modifyMember, modifyIcon } from '@/api/shop/personal'
import { getMemberProfile } from '@/api/shop/personal'
import Compressor from 'compressorjs'
import { mapActions } from 'vuex'

export default {
  name: 'UserPersonalInformation',
  components: {
    UserMenu
  },
  props: [],
  data() {
    return {
      memberProfile: {
        memberId: null,
        username: null,
        phone: null,
        gender: null,
        birthday: '未设置',
        head_icon: null
      },
      canSave: true
    }
  },
  computed: {
  },
  async mounted() {
    await this.initMemberProfile()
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
    handleAvatarSuccess(res, file) {
      // this.imageUrl = file.url
    },
    beforeAvatarUpload(file) {
      const isJPG = file.type === 'image/jpeg' || file.type === 'image/png'
      const isLt2M = file.size / 1024 / 1024 < 2

      if (!isJPG) {
        this.$notify({
          message: '上传头像图片只能是 JPG/PNG 格式!',
          type: 'warning'
        });
      }
      if (!isLt2M) {
        this.$notify({
          message: '上传头像图片大小不能超过 2MB!',
          type: 'warning'
        });
      }
      return isJPG && isLt2M
    },
    async onSubmit() {
      const params = {
        username: this.memberProfile.username,
        gender: this.memberProfile.gender,
        birthday: this.parseTime(this.memberProfile.birthday, '{y}-{m}-{d}'),
        icon: this.memberProfile.head_icon,
        card_number: '',
        card_type: '',
        phone: '',
        real_name: '',
        sms_code: ''
      }

      if (!this.memberProfile.username) {
        this.$notify({
          message: '用户名不能为空',
          type: 'warning'
        });
        return false
      }
      if (this.memberProfile.username.length > 20) {
        this.$notify({
          message: '用户名长度不能超过20个字符',
          type: 'warning'
        });
        return false
      }
      this.loadingOpen()
      const response = await modifyMember(params)
      this.loadingStop()
      const code = response.head.code
      if (code === '00') {
        this.$notify({
          message: '修改成功',
          type: 'success'
        });
        await this.initMemberProfile()
      } else {
        this.$notify({
          message: response.head.message,
          type: 'warning'
        });
      }
    },
    async initMemberProfile() {
      // const that = this
      this.loadingOpen()
      const response = await getMemberProfile()
      this.loadingStop()
      this.memberProfile = response.body
      this.memberProfile.head_icon = response.body.head_icon
    },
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
    afterUpload(file) {
      // let formData = new FormData();
      // formData.append("file", file.file)
      // modifyIcon(formData).then(response => {
      //   this.iconFiles = response.data.body.pic
      // })
      const that = this
      that.canSave = false
      new Compressor(file.file, {
        quality: 0.6, async success(file) {
          const formData = new FormData()
          formData.append('file', file, file.name)
          that.loadingOpen()
          const response = await modifyIcon(formData)
          that.loadingStop()
          that.memberProfile.head_icon = response.body.pic
          that.canSave = true
        }
      })
    }
  }

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.user::v-deep{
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
    .personalInformation_main{
      padding-top: 20px;
      width: 100%;
      max-width: 400px;
      .avatar-uploader .el-upload {
        border: 1px dashed #d9d9d9;
        border-radius: 6px;
        cursor: pointer;
        position: relative;
        overflow: hidden;
        border-radius: 50%;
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
      .avatar {
        width: 100px;
        height: 100px;
        display: block;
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

    }
  }
}
</style>

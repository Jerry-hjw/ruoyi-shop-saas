<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="修改"
      left-text="" left-arrow @click-left="back"
    />
    <div class="order-container">

      <div v-if="type === 'head'">
        <div style="text-align: center;">
          <van-uploader
            :after-read="afterUpload"
            :before-read="beforeUpload"
            :max-size="fileMaxSize * 1024"
            @oversize="onOversize"
          >
            <div class="img">
            <van-image
              round
              width="90px"
              height="90px"
              :src="img"
              :error-icon="defaultIcon"
            />
            </div>
          </van-uploader>
        </div>
<!--        <div>-->
<!--          <span style="color: #9E9E9E">{{this.fileMaxSize * 1000 + 'KB'}}</span>-->
<!--        </div>-->
      </div>
      <div v-else-if="type === 'name'">
        <van-cell-group class="verified-list">
          <van-field
            label="用户名"
            v-model="name"
            placeholder="请输入您的用户名"
          />
        </van-cell-group>
      </div>
      <div v-else-if="type === 'realName'">
        <van-cell-group class="verified-list">
          <van-field
            label="姓名"
            v-model="realName"
            placeholder="请输入您的姓名"
          />
        </van-cell-group>
      </div>
      <div v-else-if="type === 'cardType'">
        <van-cell-group class="verified-list">
          <van-field
            label="证件类型"
            v-model="cardTypeName"
            placeholder="请选择您的证件类型"
            @click="typeE5"
            readonly
          />
        </van-cell-group>
      </div>
      <div v-else-if="type === 'cardNumber'">
        <van-cell-group class="verified-list">
          <van-field
            label="证件号码"
            v-model="cardNumber"
            placeholder="请选择您的证件号码"
          />
        </van-cell-group>
      </div>
      <div v-else-if="type === 'sex'">
        <div class="verified-list">
          <van-radio-group v-model="gender">
            <van-cell-group>
              <van-cell
                title="男"
                clickable
                @click="gender = '1'"
              >
                <template #right-icon>
                  <van-radio name="1" />
                </template>
              </van-cell>
              <van-cell
                title="女"
                clickable
                @click="gender = '2'"
              >
                <template #right-icon>
                  <van-radio name="2" />
                </template>
              </van-cell>
            </van-cell-group>
          </van-radio-group>

        </div>
      </div>
      <div v-else-if="type === 'birthday'">
        <van-cell-group class="verified-list">
          <van-field
            label="生日"
            :value="date"
            readonly
            @click="show = true"
          />
        </van-cell-group>

        <van-popup
          v-model="show"
          position="bottom"
        >
          <van-datetime-picker
            v-model="currentDate"
            type="date"
            title="选择年月日"
            :min-date="minDate"
            :max-date="maxDate"
            :formatter="formatter"
            @cancel="show = false"
            @confirm="confirmPicker"
          />
        </van-popup>
      </div>
      <div v-else-if="type === 'phone'">
        <van-cell-group class="verified-list">
          <van-field
            label="手机号"
            v-model="phone"
            required
            placeholder="请输入您的手机号"
          />
        </van-cell-group>

        <van-cell-group class="verified-list">
          <van-field
            v-model="sms"
            center
            clearable
            label="验证码"
            required
            maxlength="6"
            placeholder="请输入验证码"
          >
            <template #button>
              <van-button
                size="small"
                type="danger"
                @click="getVerificationCode"
              >发送验证码</van-button>
            </template>
          </van-field>
        </van-cell-group>
      </div>

      <div class="verified-btn">
        <van-button
          type="danger"
          block
          style="margin-bottom: 10px"
          @click="onSubmit"
          :disabled="!canSave"
        >{{canSave ? '保存':'图片上传中....'}}</van-button>
      </div>

      <van-popup
        v-model="show5"
        round
        position="bottom"
      >
        <van-picker
          ref="picker5"
          show-toolbar
          :columns="columns5"
          value-key="name"
          @cancel="show5 = false"
          @confirm="onConfirm5"
        />
      </van-popup>



    </div>
  </div>
</template>

<script>
import {getCurrency} from "@/api/api";
import { } from "@/api/api.js"
import chat from "@/assets/icon/chat.png"
import {modifyMember, modifyIcon} from "@/api/shop/personal"
import {getVerificationCode} from "@/api/shop/verificationCode"
import {getImgUrl} from "@/api/api"
import {Notify} from "vant";
import defaultIcon from "@/assets/icon/icon_header.png";
import {getSysConfig} from "@/api/shop/common";
import Toast from 'vant';
import Compressor from "compressorjs";

export default {

  name: 'personalEdit',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      canSave: true,
      show5: false,
      postData: [],
      gender: '',
      date: '',
      show: false,
      minDate: new Date(1900, 0, 1),
      maxDate: new Date(2099, 10, 1),
      currentDate: new Date(2021, 0, 17),
      sms: '',
      type: '',
      name: '',
      realName: '',
      cardType:'',
      cardNumber:'',
      phone: '',
      cardTypeName: '',
      img: null,
      verifyCode: {
        showView: true,
        count: 0,
        timer: null
      },
      fileMaxSize:1,
      ileNameMaxLength:100,
      iconFiles: null,
      defaultIcon: defaultIcon,
      columns5: [{name: '身份证',code: 0},{name: '护照',code:1},{name: '港澳台居民身份证',code:2},{name:'港澳居民往来大陆通行证（香港）',code:3},{name:'台湾居民往来大陆通行证',code: 4},{name:'外国人永久居留身份证',code:5},{name:'港澳居民居住证',code:6},{name:'台湾居民居住证',code: 7},{name: '内地居民港澳通行证',code: 8},{name: '军官证',code: 9},{name: '警官证',code: 10},{name: '士兵证',code: 11},{name:'港澳居民往来大陆通行证（澳门）',code:12}],
    }
  },

  computed: {},

  watch: {},

  created() {
    this.getFileMaxSize("file.max.size");
    this.getFileNameMaxLength("file.name.max.length");
  },

  mounted() {
    console.log("this.$route.params.cardNumber:" + JSON.stringify(this.$route.params))
    if (this.$route.params.type) {
      this.type = this.$route.params.type;

      if (this.$route.params.sex) {
        this.gender = this.$route.params.sex + '';
      } else if (this.$route.params.name) {
        this.name = this.$route.params.name;
      }else if (this.$route.params.date) {
        this.currentDate = this.timeFormat(new Date(this.$route.params.date))
        this.date = this.parseTime(this.$route.params.date, '{y}-{m}-{d}');
      }else if (this.$route.params.phone) {
        this.phone = this.$route.params.phone
      }else if (this.$route.params.imgPath) {
        this.img = this.getImg(this.$route.params.imgPath)
        this.iconFiles = this.$route.params.imgPath
      }else if (this.$route.params.realName){
        this.realName = this.$route.params.realName;
      }else if (this.$route.params.cardType + ''){
        this.cardType = this.$route.params.cardType;
        this.cardTypeName = this.cardTypeFormat(this.$route.params.cardType);
      }
      if (this.$route.params.cardNumber){
        this.cardNumber = this.$route.params.cardNumber;
      }
    } else {
      this.$router.push('/personalInformation')
    }
  },

  destroyed() {
  },

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    cardTypeFormat(value){
      if (value == 0){
        return '身份证';
      }else if (value == 1){
        return '护照';
      }else if (value == 2){
        return '港澳台居民身份证';
      }else if (value == 3){
        return '港澳居民往来大陆通行证（香港）';
      }else if (value == 4){
        return '台湾居民往来大陆通行证';
      }else if(value == 5){
        return '外国人永久居留身份证';
      }else if (value == 6){
        return '港澳居民居住证';
      }else if (value == 7){
        return '台湾居民居住证';
      }else if (value == 8){
        return '内地居民港澳通行证';
      }else if (value == 9){
        return '军官证';
      }else if (value == 10){
        return '警官证';
      }else if (value == 11){
        return '士兵证';
      }else if (value == 12){
        return '港澳居民往来大陆通行证（澳门）'
      } else {
        return '';
      }
    },
    back() {
      this.$router.back()
    },
    onSave(contactInfo) {
      console.log(contactInfo)
      Toast('保存');
    },
    onDelete(contactInfo) {
      Toast('删除');
    },
    onOversize(file) {
      Notify({type: 'warning', message: "上传文件的大小不能超过"+this.fileMaxSize/1024 + "M"});
      return false;
    },

    getFileMaxSize(value){
      getSysConfig({key:value}).then( response => {
        this.fileMaxSize = parseInt(response.body.value) * 1024;
      })
    },
    getFileNameMaxLength(value){
      getSysConfig({key:value}).then( response => {
        this.fileNameMaxLength = parseInt(response.body.value);
      })
    },

    onConfirm5(value, index) {
      this.cardTypeName = value.name;
      this.cardType = value.code;
      this.show5 = false
    },

    typeE5() {
      this.show5 = true
    },

    onSubmit() {
      const that = this;
      const params = {
        "username": that.name,
        "gender": that.gender,
        "phone": that.phone,
        "birthday": that.date,
        "sms_code": that.sms,
        "icon": that.iconFiles,
        "real_name": that.realName,
        "card_type": that.cardType,
        "card_number": that.cardNumber
      };
      if (this.type === 'name') {
        if(!this.name) {
          Notify({type: "warning", message: "用户名不能为空"});
          return false;
        }
        if(this.name.length > 20) {
          Notify({type: "warning", message: "用户名长度不能超过20个字符"});
          return false;
        }
      }
      console.log("params:" + JSON.stringify(params))
      modifyMember(params).then(response => {
        const code = response.data.head.code;
        if (code === '00') {
          Notify({type: 'success', message: '修改成功'});
          this.$router.back();
        }else {
          Notify({type: 'warning', message: response.data.head.message})
        }
      })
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
          time = time.replace(new RegExp(/-/gm), '/');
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

    // 确认选择的时间
    confirmPicker (val) {
      let year = val.getFullYear()
      let month = val.getMonth() + 1
      let day = val.getDate()
      if (month >= 1 && month <= 9) { month = `0${month}` }
      if (day >= 1 && day <= 9) { day = `0${day}` }
      this.date = `${year}-${month}-${day}`
      this.show = false
    },
    // 选项格式化函数
    formatter (type, value) {
      if (type === 'year') {
        return `${value}年`
      } else if (type === 'month') {
        return `${value}月`
      } else if (type === 'day') {
        return `${value}日`
      }
      return value
    },

    timeFormat(time) { // 时间格式化 2019-09-08
      let year = time.getFullYear();
      let month = time.getMonth();
      let day = time.getDate();
      return new Date(year, month, day);
    },

    getVerificationCode() {
      getVerificationCode(this.phone).then(response => {
        const code = response.data.head.code;
        const message = response.data.head.message;
        if (code === '00') {
          Notify({type: 'success', message: '验证码发送成功'});
          this.countDown();
        } else {
          Notify({type: 'warning', message: message});
        }
      });
    },
    countDown() {
      const TIME_COUNT = 20;
      if (!this.verifyCode.timer) {
        this.verifyCode.count = TIME_COUNT;
        this.verifyCode.showView = false;
        this.verifyCode.timer = setInterval(() => {
          if (this.verifyCode.count > 0 && this.verifyCode.count <= TIME_COUNT) {
            this.verifyCode.count--;
          } else {
            this.verifyCode.showView = true;
            clearInterval(this.verifyCode.timer);
            this.verifyCode.timer = null;
          }
        }, 1000)
      }
    },

    beforeUpload(file) {
      console.log("file:" + file.size);
      if (file.type !== 'image/jpeg' && file.type !== 'image/png' && file.size > this.fileMaxSize * 1024 ) {
        Notify({type: 'warning', message: "上传文件必须是jpg或png格式"});
        return false;
      }
      if (file.size > this.fileMaxSize * 1024 ) {
        Notify({type: 'warning', message: "上传文件不能大于" + this.fileMaxSize / 1024 + "M"});
        return false;
      }
      if(file.name.length > this.fileNameMaxLength){
        Notify({type: 'warning', message: "上传文件名字不能超出"+this.fileNameMaxLength+"个字"});
        return false;
      }
      const reader = new FileReader();
      reader.readAsDataURL(file);
      reader.onload = () => {
        this.img = reader.result;
      }
      return true;
    },

    afterUpload(file) {
      // let formData = new FormData();
      // formData.append("file", file.file)
      // modifyIcon(formData).then(response => {
      //   this.iconFiles = response.data.body.pic
      // })
      const that = this;
      that.canSave = false;
      new Compressor(file.file,{
        quality: 0.6,success(file) {
          let formData = new FormData();
          formData.append("file",file,file.name);
          modifyIcon(formData).then( response => {
            that.iconFiles = response.data.body.pic
            that.canSave = true;
          })
        }
      })
    },

    getImg(imgPath) {
      return imgPath?getImgUrl() + imgPath:null;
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
  height: 70px;
  border-bottom-right-radius: 20px;
  border-bottom-left-radius: 20px;
  padding: 0 15px;
}
.cart-footer {
  max-width: 750px;
  position: fixed;
  bottom: 0px;
  padding: 10px 15px;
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
.order-container {
  margin: 15px;
}
.address-container {
  background: #fff;
  border-radius: 10px;
  padding: 10px;
  margin-bottom: 15px;
}

.address-center {
  line-height: 25px;
}
.init-address {
  padding: 2px 10px;
  color: #fff;
  background: #fe6f61;
  border-radius: 10px;
  font-size: 12px;
}
.verified-btn {
  padding: 32px 0px;
}
.verified-container {
  border-radius: 8px;
  overflow: hidden;
}
.verified-list {
  margin-bottom: 10px;
  border-radius: 8px;
  overflow: hidden;
}
.upload-container {
  background: #fff;
  padding: 10px 16px;
}
.upload-container-list {
  text-align: center;
}

.img {
  width: 90px;
  height: 90px;
  overflow: hidden;
  border-radius: 10px;
  position: relative;

  /deep/ .van-image {
    width: 100%;
    height: 100%;

    .van-icon__image {
      width: 100%;
      height: 100%;
    }
  }

  img {
    width: 100%;
    height: 100%;
    object-fit: contain;
    background: url('~@/assets/icon/noPicture.jpg');
    background-size: cover;
    background-position: center;
  }
}

@media screen and (max-width: 320px) {
  .cart-btn {
    width: 25%;
  }
}
</style>


<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="我要提货"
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
        <div class="sub-warehouse" >
          <h1 style="font-size: 16px">选择要提货的商品</h1>
        </div>
        <div class="sub-warehouse" >
          <van-checkbox
            v-model="allChecked"
            checked-color="#f7575e"
            @click="allCheck(allChecked)"
          >全选</van-checkbox>
        </div>
        <template>
          <li class="li" v-for="(item, index) in recordForm.product_list" :key="item.order_item_id">
            <div class="cart-list">
              <div class="flexContainer flexCenter cart-good-li">
                <div class="cart-list-right flexContainer flexCenter flexAuto">
                  <div class="cart-checkbox">
                    <van-checkbox-group  ref="checkboxGroup" v-model="selectedData" @change="choose">
                      <van-checkbox :name="item.order_item_id" ></van-checkbox>
                    </van-checkbox-group>
                  </div>
                  <div class="cart-img">
                    <img
                      :src= getImg(item.pic)
                      alt=""
                    >
                  </div>
                  <div class="flexAuto cart-main">
                    <div class="cart-title">{{ item.name }}</div>
                    <div class="cart-title">{{ item.product_attr }}</div>
                    <div class="flexContainer flexBetween">
                      <div class="cart-amount">{{getCurrencyType()+ ' ' +  item.price }}</div>
                      <div class="cart-sum">
                        <van-stepper
                          v-model="item.count"
                          min="1"
                          :max= item.check_count
                          :disable-minus= disable
                          disable-input
                          @plus="add(item)"
                          @minus="reduce(item)"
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
        <div class="sub-warehouse" >
          <h1 style="font-size: 16px">提货人信息</h1>
          <van-divider
            :style="{ color: '#bbb',
            borderColor: '#bbb',
            margin: '0px'}"
          >提货人本人需要与此证件信息一致
          </van-divider>
        </div>
        <div class="address-container">
          <van-field
            center
            label-width="7.2em"
            label="提货方式："
            :value=nameType
            right-icon="arrow"
            readonly
            required
            @click="nameTypeShow"
          />
          <van-field
            v-if="recordForm.id_type === 0"
            label-width="7.2em"
            label="提货人姓名："
            v-model="recordForm.id_name"
            @blur="check"
            :error-message="errMsg.name"
            placeholder="国内身份证请输入简体中文姓名"
            clearable
            required
          />
          <van-field
            v-else
            label-width="7.2em"
            label="提货人姓名："
            v-model="recordForm.id_name"
            @blur="check"
            :error-message="errMsg.name"
            clearable
            required
          />
          <div class="pickUp">
            <span class="left">
              <span class="span">*</span>提货人手机号：
            </span>
            <div class="right">
              <van-field
                class="code"
                center
                :value="recordForm.pick_up_area_code?`+${recordForm.pick_up_area_code}`:``"
                placeholder="区号"
                readonly
                @click="typeAreaCode"
              />
              <van-field
                v-model="recordForm.pick_up_phone"
                @blur="check"
                placeholder="提货人手机号"
                :error-message="errMsg.mobile"
                clearable
              />
            </div>
          </div>
          <!--
                    <van-field
                      label-width="7.2em"
                      center
                      label="提货人区号："
                      :value=recordForm.pick_up_area_code
                      right-icon="arrow"
                      readonly
                      required
                      @click="typeAreaCode"
                    />
                    <van-field
                      label-width="7.2em"
                      label="提货人手机号："
                      v-model="recordForm.pick_up_phone"
                      @blur="check"
                      required
                      :error-message="errMsg.mobile"
                      clearable
                    /> -->
          <van-field
            label-width="7.2em"
            center
            label="证件类型："
            :value=idTypeText
            right-icon="arrow"
            readonly
            required
            @click="typeE"
          />
          <van-field
            label-width="7.2em"
            label="证件号码："
            v-model="recordForm.id_number"
            @blur="check"
            required
            :error-message="errMsg.number"
            clearable
          />
          <van-field
            label-width="7.2em"
            center
            label="预计提货时间："
            :value=recordForm.date
            right-icon="arrow"
            readonly
            required
            @click="timeShow = true"
          />
        </div>
        <div class="sub-warehouse" >
          <h1 style="font-size: 16px">提货地址</h1>
        </div>
        <div class="address-container">
          <van-field
            label="提货地区："
            v-model = "recordForm.area"
            readonly

          />
          <van-field
            center
            label="提货点："
            :value= recordForm.pick_up_point
            
            readonly
            required
            @click="areaE"
          >
          </van-field>
          <van-field
            center
            label="自提地址"
            v-if="storeShow"
            :value = recordForm.store
            type="textarea"
            @click="showMap"
            readonly
          >
            <!--          <template #right-icon>-->
            <!--          </template>-->
          </van-field>
          <div @click="showMap" class="flexContainer flexCenter addressLook">查看地址 <img src="../assets/icon/icon_mappic.png" alt=""></div>

        </div>
      </div>

    </div>
    <van-dialog v-model="showSetPassword" title="请输入提货密码" @confirm="submitPassword" show-cancel-button>
      <van-field
        class="border"
        label-width="5.2em"
        label="提货密码："
        v-model="password"
        type="password"
        clearable
        required
      />
    </van-dialog>
    <div class="cart-footer flexContainer flexCenter">
      <div class="cart-btn" @click="enterPassword">提交申请</div>
    </div>
    <van-popup
      v-model="typeShow"
      round
      position="bottom"
    >
      <van-picker
        show-toolbar
        :columns="typeEnums"
        @cancel="typeShow = false"
        @confirm="onTypeConfirm"
      />
    </van-popup>
    <van-popup
      v-model="typeAreaCodeShow"
      round
      position="bottom"
    >
      <van-picker
        show-toolbar
        :columns="columnsAreaCode"
        @cancel="typeAreaCodeShow = false"
        @confirm="onTypeAreaConfirm"
      />
    </van-popup>
    <van-popup
      v-model="areaShow"
      round
      position="bottom"
    >
      <van-picker
        show-toolbar
        :columns="areaChild"
        @cancel="areaShow = false"
        @confirm="onAreaConfirm"
      />
    </van-popup>
    <van-popup
      v-model="nameShow"
      round
      position="bottom"
    >
      <van-picker
        show-toolbar
        :columns="nameTypes"
        @cancel="nameShow = false"
        @confirm="onNameTypeConfirm"
      />
    </van-popup>
    <van-popup v-model="mapShow" round  closeable close-icon-position="top-right" class="map-container">
      <div class="block">
        <ul>
          <li>
            <div class="title">提货地区<template v-if="getCurrencyType() === 'SGD'">：新加坡</template></div>
          </li>
        </ul>
        <ul>
          <li>
            <div style="text-align: center">
              <img :src="getImg(map)" alt="" @click="enlarge">
            </div>
          </li>
        </ul>

        <div class="address-name">
          <!-- {{ recordForm.area }} -->
          <template v-if="getCurrencyType() !== 'SGD'">
            <p class="p1">提货点1 - 酒微仓酒文化展厅</p>
            <p class="p2">澳门黑沙环马揸度博士大马路31-55号海景豪园店铺C </p>
            <p class="p3">预约电话:+853 2843 6796</p>
            <p class="p3">传真:+853 2843 6796</p>
          </template>
          <template v-else>
            <p class="p4">
              <span class="label_name">提货点：</span>
              <span class="label_value">WINE MICRO STORAGE</span>
            </p>
            <p class="p4">
              <span class="label_name"></span>
              <span class="label_value">DIGITALIZETECHNOLOGY NETWORK PTE.LTD.</span>
            </p>
            <p class="p4">
              <span class="label_name">自提地址：</span>
              <span class="label_value">10 UBI CRESCENT#03-97</span>
            </p>
            <p class="p4">
              <span class="label_name"></span>
              <span class="label_value">UBI TECHPARK</span>
            </p>
            <p class="p4">
              <span class="label_name"></span>
              <span class="label_value">SINGAPORE(408564)</span>
            </p>
          </template>
        </div>
      </div>
    </van-popup>
    <div :class="timeShowOpacity?'timeShowOpacity':''" v-show="timeShow">
      <van-popup
        v-model="timeShow"
        position="bottom"

      >
        <van-datetime-picker
          v-model="currentDate"
          type="datehour"
          title="选择完整时间"
          :min-date="minDate"
          :max-date="maxDate"
          :formatter="formatter"
          @cancel="timeShow = false"
          :filter="filter"
          @confirm="confirmPicker"
        />
      </van-popup>
    </div>
    <van-image-preview v-model="mapImgShow" :images="mapImg" >
    </van-image-preview>
  </div>
</template>

<script>
import {getCurrency} from "@/api/api";
import {getGoodsList, saveRecord, changeDetailArea,checkPassword} from "@/api/shop/takeDelivery.js"
import {getMemberInfo} from "@/api/shop/personal"
import {getImgUrl} from "@/api/api.js"
import {Dialog, Notify, Toast} from "vant";
import {toFixed} from "@/utils/common";
export default {

  name: 'takeDelivery',

  mixins: [],

  components: {

  },

  props: {},

  data() {
    return {
      canSave: true,
      allChecked: false,
      storeShow: false,
      uploader: [],
      typeShow: false,
      typeAreaCodeShow: false,
      areaShow: false,
      timeShow: true,
      timeShowOpacity:true,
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
      nameTypes: ["自提", "代提"],
      nameType: '',
      nameShow: false,
      recordForm: {
        order_id: this.$route.params.id,
        product_list: [],
        new_goods_list:[],
        id_type: null,
        id_number: "",
        id_name: "",
        total_num: null,
        pick_up_phone: "",
        pick_up_area_code: "",
        area: '',
        pick_up_point: '',
        store: '',
        take_type: null,
        date: '',
      },
      certificate:{
        name: "",
        number: "",
        type: null,
        typeText: "",
        phone: ""
      },
      errMsg: {
        mobile: '',
        name: '',
        number: '',
      },
      mapImgShow: false,
      mapImg:[],
      showSetPassword:false,
      password:null,
      is_take_password_by_delivery:null,
      columnsAreaCode:[{text:"+86",value:"86"},{text:"+65",value:"65"},{text:"+853",value:"853"},{text:"+852",value:"852"}],
      isLogin:false,
      isFullPath:false
    }
  },

  computed: {
  },

  watch: {
    map(val){
      this.mapImg = []
      this.mapImg.push(this.getImg(val))
    }
  },

  created() {
    this.initCheckPassword();
    this.bonded = false;
    getGoodsList({order_id: this.$route.params.id}).then(response => {
      console.log(response)
      if(response.data.body.star_time){
        response.data.body.star_time = response.data.body.star_time.replace(/-/g, "/")
      }
      this.recordForm.product_list = response.data.body.goods_model_list;
      console.log('this.recordForm.product_list',this.recordForm.product_list)
      if (this.recordForm.product_list.length === 0) {
        Dialog.alert({
          message: '请等待管理员将商品重新入库，稍后再试',
        }).then(() => {
          this.back();
        });
      }

      this.recordForm.area = response.data.body.area;
      this.minDate = this.timeFormat(new Date(response.data.body.star_time));
      //证件类型
      for (var i = 0; i < response.data.body.type_enums.length; i++) {
        this.typeEnums.push({text:response.data.body.type_enums[i].name,value:response.data.body.type_enums[i].code})
      }
      //提货点
      for (var i = 0; i < response.data.body.area_child_list.length; i++) {
        this.areaChild.push({text: response.data.body.area_child_list[i].name, id: response.data.body.area_child_list[i].id})
      }
      if(this.areaChild.length>0){
        this.onAreaConfirm(this.areaChild[0]);
      }
      var totalNum = 0;
      for (var i = 0; i < this.recordForm.product_list.length; i++) {
        totalNum += this.recordForm.product_list[i].count
      }
      if (totalNum === 1) {
        this.disable = true
      }
      if (response.data.body.certificate_number) {
        this.certificate.name = response.data.body.certificate_name;
        this.certificate.type = response.data.body.certificate_type;
        this.certificate.number = response.data.body.certificate_number;
        this.certificate.typeText = response.data.body.type_text;
        this.certificate.phone = response.data.body.pick_up_phone;
        this.certificate.areaCode = response.data.body.pick_up_area_code;
      }
    })
  },

  mounted() {
    this.allChecked = false
    this.selectedData = []
    setTimeout(() => {
      this.timeShow = false
      // this.timeShowOpacity = false
      setTimeout(()=>{
        this.timeShowOpacity = false
      },1000)
    }, 100);
  },

  destroyed() {
  },
  beforeRouteEnter (to, from, next) {
    next(vm=>{          //  这里的vm指的就是vue实例，可以用来当做this使用
      console.log(from)
      if (from.path === '/login') {
        vm.isLogin = true;
      }
      if (from.path === '/') {
        vm.isFullPath = true;
      }
    })
  },

  methods: {
    getCurrencyType(){
      return getCurrency();
    },
    back() {
      if(this.isLogin){
        this.$router.push("/order?type=3")
      }else if(this.isFullPath){
        this.$router.push("/order?type=3")
      }else{
        this.$router.go(-2)
      }
    },
    toFixedPrice(value) {
      return toFixed(value)
    },
    go() {
      this.$router.push('/refundDetail')
    },
    getImg(imgPath) {
      return imgPath?getImgUrl() + imgPath:null;
    },
    add(obj) {
      var totalNum = 1;
      for (var i = 0; i < this.recordForm.product_list.length; i++) {
        totalNum += this.recordForm.product_list[i].count
      }
      if (totalNum > 1) {
        this.disable = false;
      }
      if (this.selectedData.length < this.recordForm.product_list.length) {
        if (this.selectedData.length > 0) {
          for (let i = 0; i < this.selectedData.length; i++) {
            if (this.selectedData.indexOf(obj.order_item_id) === -1) {
              this.selectedData.push(obj.order_item_id)
            }
          }
        } else {
          this.selectedData.push(obj.order_item_id)
        }
      }
    },
    reduce(obj) {
      var totalNum = -1;
      for (var i = 0; i < this.recordForm.product_list.length; i++) {
        totalNum += this.recordForm.product_list[i].count
      }
      if (totalNum <= 1) {
        this.disable = true;
      }
      if (this.selectedData.length < this.recordForm.product_list.length) {
        if (this.selectedData.length > 0) {
          for (let i = 0; i < this.selectedData.length; i++) {
            if (this.selectedData.indexOf(obj.order_item_id) === -1) {
              this.selectedData.push(obj.order_item_id)
            }
          }
          if (obj.count === 1) {
            this.selectedData.splice(this.selectedData.indexOf(obj.order_item_id), 1);
          }
        } else {
          if (obj.count > 1) {
            this.selectedData.push(obj.order_item_id)
          }
        }
      } else {
        if (obj.count === 1) {
          this.selectedData.splice(this.selectedData.indexOf(obj.order_item_id), 1);
        }
      }
    },
    submit(){
      // const toast = Toast.loading({
      //   duration: 0, // 持续展示 toast
      //   forbidClick: true,
      //   message: "提交中..."
      // });
      console.log(this.recordForm)
      saveRecord(this.recordForm).then(response => {
        if (response.data.head.code === "00") {
          Notify({type: "success", message: "提交成功"})
          this.canSave = true;
          setTimeout(()=>{
            Toast.clear();
            this.back();
          },1000)
        }else{
          Notify({type: "warning", message: response.data.head.message})
          this.canSave = true;
        }
      })
    },

    enterPassword(){
      let totalNum = 0;
      const result = new Array();
      let sameCount = 0;
      for (let i = 0; i < this.recordForm.product_list.length; i++) {
        const tempA = this.recordForm.product_list[i];
        for (let j = 0; j < this.selectedData.length; j++) {
          const tempB = this.selectedData[j];
          if (tempA.order_item_id === tempB) {
            console.log(tempA)
            result[sameCount] = tempA;
            totalNum += this.recordForm.product_list[i].count
            sameCount++;
          }
        }
      }
      const check = this.check();
      if (!check) {
        Notify({type: "warning", message: "请填写正确的数据格式"})
        this.canSave = true;
        return;
      }
      if (sameCount === 0) {
        Notify({type: "warning", message: "至少选择一个商品"})
        this.canSave = true;
        return;
      }
      if (this.recordForm.id_name == null || this.recordForm.id_name === '') {
        Notify({type: "warning", message: "提货人姓名不能为空"})
        this.canSave = true;
        return;
      }
      if (this.recordForm.pick_up_phone == null || this.recordForm.pick_up_phone === '') {
        Notify({type: "warning", message: "提货人手机号不能为空"})
        this.canSave = true;
        return;
      }
      if (this.recordForm.id_type == null || this.recordForm.id_type === '') {
        Notify({type: "warning", message: "证件类型不能为空"})
        this.canSave = true;
        return;
      }
      if (this.recordForm.id_number == null || this.recordForm.id_number === '') {
        Notify({type: "warning", message: "证件号码不能为空"})
        this.canSave = true;
        return;
      }
      if (this.recordForm.pick_up_point == null || this.recordForm.pick_up_point === '') {
        Notify({type: "warning", message: "提货点不能为空"})
        this.canSave = true;
        return;
      }
      if (this.recordForm.date == null || this.recordForm.date ==='') {
        Notify({type: "warning", message: "预计提货时间不能为空"})
        this.canSave = true;
        return;
      }
      this.recordForm.total_num = totalNum;
      this.recordForm.new_goods_list = result;
      this.recordForm.id_name = this.recordForm.id_name.trim()
      if(this.is_take_password_by_delivery === 0){
        this.submitPassword();
      }else{
        this.showSetPassword = true;
        this.password = null;
        return ;
      }
    },
    initCheckPassword(){
      getMemberInfo().then(response => {
        this.is_take_password_by_delivery = response.data.body.is_take_password_by_delivery;
        if(this.is_take_password_by_delivery != 0){
          var password = response.data.body.take_delivery_password;
          var id = response.data.body.id;
          if(id != null && (password == null || password == '')){
            this.$router.push({name:'UpdateTakeDeliveryPassword',query:{type:1}})
            return ;
          }
        }
      })
    },

    onTypeConfirm(value, index) {
      this.idTypeText = value.text;
      this.recordForm.id_type = value.value;
      this.typeShow = false
    },

    onTypeAreaConfirm(value, index) {
      this.recordForm.pick_up_area_code = value.value;
      this.typeAreaCodeShow = false
    },

    onAreaConfirm(value, index) {
      this.recordForm.pick_up_point = value.text;
      changeDetailArea({id: value.id}).then(response => {
        this.recordForm.store = response.data.body.detail_area;
        this.map = response.data.body.map_path;
      })
      this.storeShow = true;
      this.areaShow = false;
    },

    onNameTypeConfirm(value, index) {
      this.nameType = value;
      this.recordForm.take_type = index;
      if (index === 0) {
        this.recordForm.id_name = this.certificate.name;
        this.recordForm.id_type = this.certificate.type;
        this.recordForm.id_number = this.certificate.number;
        this.idTypeText = this.certificate.typeText;
        this.recordForm.pick_up_phone = this.certificate.phone;
        this.recordForm.pick_up_area_code = this.certificate.areaCode;
      } else {
        this.recordForm.id_name = "";
        this.recordForm.id_type = "";
        this.recordForm.id_number = "";
        this.idTypeText = "";
        this.recordForm.pick_up_phone = "";
        this.recordForm.pick_up_area_code = "86";
      }
      this.nameShow = false;
    },
    typeE() {
      this.typeShow = true
    },
    typeAreaCode() {
      this.typeAreaCodeShow = true
    },
    areaE() {
      // this.areaShow = true
    },
    nameTypeShow() {
      this.nameShow = true
    },
    //全选
    allCheck(val) {
      let checkedCount = this.selectedData.length
      if (val) {
        //全选
        this.selectedData = this.recordForm.product_list.map(item => item.order_item_id)
      } else{
        //取消全选
        if (checkedCount === this.recordForm.product_list.length) {
          //如果不增加这个条件判断点击某一项时会全部取消
          this.selectedData = []
        }
      }
    },

    //单选
    choose() {
      this.allChecked = this.selectedData.length == this.recordForm.product_list.length;
    },
    showMap(){
      this.mapShow = true;
    },

    check() {
      if (this.recordForm.id_name !== '') {
        if (this.recordForm.id_name.length > 20) {
          this.errMsg.name = '姓名长度限制20位';
          return false
        }
      }

      if (this.recordForm.pick_up_phone !== '') {
        const regx = /^[0-9-]+$/
        if (this.recordForm.pick_up_phone.length < 8 || this.recordForm.pick_up_phone.length > 11 ) {
          this.errMsg.mobile = '手机号长度限制8~11位';
          return false;
        } else if (!regx.test(this.recordForm.pick_up_phone)) {
          this.errMsg.mobile = '手机号格式不正确';
          return false;
        }
      }

      if (this.recordForm.id_number !== '') {
        const regx = /^[A-Za-z0-9]+$/;
        if (this.recordForm.id_type === 0) {
          if (this.recordForm.id_number.length < 15 || this.recordForm.id_number.length > 18) {
            this.errMsg.number = '大陆身份证长度限制15~18位'
            return false;
          } else if (!regx.test(this.recordForm.id_number)) {
            this.errMsg.number = '只能输入数字和字母';
            return false;
          }
        } else {
          const regx = /^[A-Za-z0-9]+$/;
          if (this.recordForm.id_number.length < 8 || this.recordForm.id_number.length > 20) {
            this.errMsg.number = '证件号码长度限制8~20位';
            return false;
          } else if (!regx.test(this.recordForm.id_number)) {
            this.errMsg.number = '只能输入数字和字母';
            return false;
          }
        }
      }
      this.errMsg.name = '';
      this.errMsg.mobile = '';
      this.errMsg.number = '';
      return true;
    },
    // 确认选择的时间
    confirmPicker (val) {
      let year = val.getFullYear()
      let month = val.getMonth() + 1
      let day = val.getDate()
      let hour = val.getHours()
      if (month >= 1 && month <= 9) { month = `0${month}` }
      if (day >= 1 && day <= 9) { day = `0${day}` }
      if (hour >= 1 && hour <= 9) { hour = `0${hour}` }
      this.recordForm.date = `${year}-${month}-${day} ${hour}:00`
      this.timeShow = false
    },

    // 选项格式化函数
    formatter(type, value) {
      if (type === 'year') {
        return `${value}年`
      } else if (type === 'month') {
        return `${value}月`
      } else if (type === 'day') {
        return `${value}日`
      } else if (type === 'hour') {
        return `${value}时`
      }
      return value
    },
    timeFormat(time) { // 时间格式化 2019-09-08
      let year = time.getFullYear();
      let month = time.getMonth();
      let day = time.getDate();
      let hour = time.getHours();
      if (hour < 9) {
        hour = 9;
      } else if (hour > 21) {
        day++;
        hour = 9;
      }
      const minDate = new Date(year, month, day, hour, 0);
      console.log('minDate', minDate)
      return minDate
    },

    filter(type, options) {
      if (type === 'hour') {
        return options.filter((option) => option >= 9 && option <= 21 );
      }
      return options;
    },
    enlarge(){
      this.mapImgShow = true
    },
    submitPassword(){
      if (!this.canSave){
        return;
      }
      this.canSave = false;
      if(this.is_take_password_by_delivery === 0){
        this.submit();
      }else{
        if(this.password == null){
          Notify({type: "warning", message: "提货密码不能为空"})
          this.canSave = true;
          return;
        }
        checkPassword({password:this.password}).then(response => {
          if (response.data.head.code === "00") {
            this.submit();
          }else{
            Notify({type: "warning", message: response.data.head.message})
            this.canSave = true;
          }
        })
      }

    }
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
    margin-right: 10px;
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
.cart-good-li{
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 10px;
  padding-bottom: 5px;
}
.cart-list .cart-good-li:last-child{
  border-bottom: none;
  margin-bottom: 0;
}
.title {
  font-size: x-large;
  padding: 10px 5px 4px 15px;
}

.map-container{
  border-radius: 10px;
  width: 90%;
  .title{
    font-size: 20px;
    padding: 15px 5px 15px 15px;
  }
}
.block {
  width: 100%;
  background-color: #fff;
  img{
    width: 90%;
    margin: 0 auto;
  }
  .address-name{
    width: 90%;
    margin: 10px auto 20px;
    .p1{
      font-size: 17px;
      color: #000;
      margin-bottom: 5px;
    }
    .p2{
      font-size: 14px;
      color: #777;
      margin-bottom: 10px;
    }
    .p3{
      font-size: 14px;
      color: #777;
    }
    .p4{
      font-size: 14px;
      color: #666;
      text-align: left;
      padding-right: 10px;
      margin-bottom: 5px;
      display: flex;
      span.label_name {
        display: block;
        text-align: right;
        flex: .2;
        margin-right: 5px;
      }
      span.label_value {
        flex: 1;
        display: block;
        line-height: 20px;
        text-align: left;
      }
    }
  }
}
.addressLook{
  font-size: 15px;
  font-weight: 400;
  color: #e62129;
  img{
    width: 18px;
    margin-left: 5px;
  }
}
.timeShowOpacity{
  opacity: 0;
}
.border{
  /deep/ input{
    border: 1px solid #ddd;
    border-radius: 2px;
    height: 30px;
    line-height: 30px;
    margin-top: -2px;
    padding: 0 5px;
  }
}
.pickUp{
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #F6F6F6;
  margin: 0 10px;
  .left{
    font-size: 14px;
    color: #646566;
    .span{
      color:#ee0a24 ;
      margin-right: 2px;
    }
  }
  .right{
    flex:1;
    display: flex;
    align-items: center;
    /deep/ .van-cell{
      // padding: ;
      padding: 10px 0;
    }
    /deep/ .code{
      border-bottom: 0px;
      width: 80px;

      input{
        text-align: center;
      }

    }
    /deep/ .van-cell:after{
      border-bottom:0PX
    }
  }
}
@media screen and (max-width: 320px) {
  .cart-btn {
  }
}
@media screen and (max-width: 500px) {
  .p4 {
    span.label_name {
      flex: .4 !important;
    }
  }
}
</style>


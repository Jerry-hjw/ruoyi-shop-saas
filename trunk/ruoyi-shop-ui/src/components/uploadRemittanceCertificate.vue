<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      :title=title
      left-text="" left-arrow @click-left="back"
    />
    <div class="order-container">
      <div class="pay-return">
<!--        <van-icon name="checked" />-->
<!--        <p class="p1">恭喜您</p>-->
        <template v-if="payType == 3">
<!--          <p class="p2">订单已提交，请尽快汇款并上传凭证</p>-->
          <!-- <p class="p2">公司名称：{{orderConfig.order_company}}</p>
          <p class="p2">开户行：{{orderConfig.order_deposit}}</p>
          <p class="p2"><span>账号：{{orderConfig.order_bank_account}}</span> <span style="margin-left: 10px">
            <van-icon size="20" v-clipboard:copy="'公司名称:' + orderConfig.order_company +
                                                  '\n' + '开户行:' + orderConfig.order_deposit +
                                                   '\n' + '账号:' + orderConfig.order_bank_account"
                                v-clipboard:success="onCopy"
                                v-clipboard:error="onError">复制</van-icon></span></p> -->
          
          <template v-if="getPlatFormType == 'HK'">
            <!-- 海外 -->
            <p class="p3"> 
              <span class="label_name">中文名称：</span> 
              <span class="label_value">{{ companyCN }}</span>
            </p>
            <p class="p3">
              <span class="label_name">英文名称：</span>
              <span class="label_value">{{ companyEn }}</span></p>
            <p class="p3">
              <span class="label_name"></span>
              <span class="label_value">{{ companyRemark }}</span>
            </p>
            <p class="p3">
              <span class="label_name">Bank Name：</span>
              <span class="label_value">{{orderConfig.order_deposit}}</span>
            </p>
            <p class="p3">
              <span class="label_name">银行账户：</span>
              <span class="label_value">{{ accountArr[0] }}</span>
            </p>
            <p class="p3">
              <span class="label_name"></span>
              <span class="label_value">{{ accountArr[1] }}</span>
            </p>
            <p class="p3">
              <span class="label_name">Bank Address：</span>
              <span class="label_value">{{ address }}</span></p>
            <p class="p3">
              <span class="label_name">Swift Code：</span>
              <span class="label_value">{{ swiftCode }}</span>
            </p>
            <p>
              <span style="margin-left: 10px">
                <van-icon size="20"
                  v-clipboard:copy="'公司名称:' + orderConfig.order_company +
                  '\n' + '开户行:' + orderConfig.order_deposit +
                  '\n' + '银行账户:' + orderConfig.order_bank_account"
                  v-clipboard:success="onCopy"
                  v-clipboard:error="onError">复制</van-icon>
              </span>
            </p>
          </template>

          <template v-else-if="getPlatFormType == 'SG'">
            <!-- 新加坡 -->
            <p class="p3">
              <span class="label_name">Account Name：</span>
              <span class="label_value">WINE MICRO STORAGE DIGITALIZETECHNOLOGY NETWORK PTE.LTD.</span>
            </p>
            <p class="p3">
              <span class="label_name">Currency Account number：</span>
              <span class="label_value">SGD 0105727083</span>
            </p>
            <p class="p3">
              <span class="label_name">Name of Bank：</span>
              <span class="label_value">Standard Chartered Bank (Singapore) Limited</span>
            </p>
            <p class="p3">
              <span class="label_name">Address of Bank：</span>
              <span class="label_value">6 Battery RoadSingapore 049909</span>
            </p>
            <p class="p3">
              <span class="label_name">Bank Code：</span>
              <span class="label_value">9496</span>
            </p>
            <p class="p3">
              <span class="label_name">Branch Code：</span>
              <span class="label_value">001</span>
            </p>
            <p class="p3">
              <span class="label_name">Swift Code：</span>
              <span class="label_value">SCBLSG22</span>
            </p>
            <p class="p3">
              <span class="label_name">Registered office Address：</span>
              <span class="label_value">10 ueI CRESCENT<br/>#03-97<br/>UBlTECHPARK<br/>SBNGAPORE (408584)</span>
            </p>

            <p>
              <span style="margin-left: 10px">
                <van-icon size="20"
                  v-clipboard:copy="'Account Name：WINE MICRO STORAGE DIGITALIZETECHNOLOGY NETWORK PTE.LTD.' +
                  '\n' + 'Currency Account number：SGD 0105727083' + 
                  '\n' + 'Name of Bank：Standard Chartered Bank (Singapore) Limited' +
                  '\n' + 'Address of Bank：6 Battery RoadSingapore 049909' + 
                  '\n' + 'Bank Code：9496' + 
                  '\n' + 'Branch Code：001' + 
                  '\n' + 'Swift Code：SCBLSG22' +
                  '\n' + 'Registered office Address：10 ueI CRESCENT#03-97 UBlTECHPARK SBNGAPORE (408584)'"
                  v-clipboard:success="onCopy"
                  v-clipboard:error="onError">复制</van-icon>
              </span>
            </p>
          </template>

          <template v-else>
            <!-- 国内 -->
            <!-- <p class="p2">公司名称：{{orderConfig.order_company}}</p>
            <p class="p2">开户行：{{orderConfig.order_deposit}}</p>
            <p class="p2"><span>账号：{{orderConfig.order_bank_account}}</span> <span style="margin-left: 10px">
              <van-icon size="20"
                v-clipboard:copy="'公司名称:' + orderConfig.order_company +
                '\n' + '开户行:' + orderConfig.order_deposit +
                '\n' + '账号:' + orderConfig.order_bank_account"
                v-clipboard:success="onCopy"
                v-clipboard:error="onError">复制</van-icon></span></p> -->
            
            <p class="p2">订单已提交，请尽快联系微信客服进行汇款，汇款后请上传凭证</p>
            <div class="contact-box">
              <van-button type="danger" @click="toWechat" round block>联系客服</van-button>
              <div class="qrcode">
                <img src="@/assets/kefu_img.jpg" alt="qrcode" />
              </div>
            </div>
          </template>

        </template>
        <template v-if="payType == 10">
          <p class="p2">支票抬头：酒微倉數字化科技網絡有限公司</p>
        </template>
        <template v-if="payType == 3">
          <div style="margin: 0 0 7px">
            <span style="color: #f5575e;margin-left: 12px">*汇款人姓名须与汇款凭证一致。</span>
          </div>
        </template>
      </div>
      <van-form @submit="onSubmit" v-if="payType == 3">
<!--        <van-cell-group class="order-list">-->
<!--          <van-field-->
<!--            v-model.trim="order.remittance_order_no"-->
<!--            label="汇款单号"-->
<!--            placeholder="请输入汇款单号"-->
<!--            :required=true-->
<!--            :rules="[{ required: true }]"-->
<!--            :readonly="readonly"-->
<!--          />-->
<!--        </van-cell-group>-->
        <van-cell-group class="order-list">
          <van-field
            v-model.trim="order.remittance_bank_account"
            label="汇款人姓名"
            placeholder="请输入汇款人姓名"
            :required=true
            :rules="[{ required: true}]"
            :readonly="readonly"
          />
        </van-cell-group>

<!--        <van-cell-group class="order-list">-->
<!--          <van-field-->
<!--            v-model.trim="order.remittance_amount"-->
<!--            label="汇款金额"-->
<!--            placeholder="请输入您的汇款金额"-->
<!--            :required=true-->
<!--            :rules="[{ required: true}]"-->
<!--            :readonly="readonly"-->
<!--          />-->
<!--        </van-cell-group>-->
              <div>
                <van-cell-group>
                  <van-cell value="汇款凭证" :required=true
                  />
                  <div class="flexContainer flexBetween upload-container">
                    <div class="flexAuto  upload-container-list">
                      <van-uploader :max-size=fileMaxSize
                                    @oversize="onOversize"
                                    max-count="4"
                                    v-model="fileList"
                                    :before-read="beforeRead"
                                    :disabled="readonly"
                                    :deletable="!readonly"/>
                      <div>上传凭证</div>
                    </div>
                  </div>
                </van-cell-group>
              </div>
        <div class="order-btn" v-if="order.status === 0">
          <van-button
            block
            style="margin-bottom: 10px"
            native-type="submit"
            :disabled="!canSave"
          >{{canSave ? '保存':'图片上传中....'}}</van-button>
        </div>
      </van-form>

      <van-form @submit="onSubmit" v-if="payType == 10">
<!--        <van-cell-group class="order-list">-->
<!--          <van-field-->
<!--            v-model.trim="order.remittance_order_no"-->
<!--            label="支票单号"-->
<!--            placeholder="请输入支票单号"-->
<!--            :required=true-->
<!--            :rules="[{ required: true }]"-->
<!--            :readonly="readonly"-->
<!--          />-->
<!--        </van-cell-group>-->
<!--        <van-cell-group class="order-list">-->
<!--          <van-field-->
<!--            v-model.trim="order.remittance_bank_account"-->
<!--            label="支票银行账号"-->
<!--            placeholder="请输入您的支票银行账号"-->
<!--            :required=true-->
<!--            :rules="[{ required: true}]"-->
<!--            :readonly="readonly"-->
<!--          />-->
<!--        </van-cell-group>-->

<!--        <van-cell-group class="order-list">-->
<!--          <van-field-->
<!--            v-model.trim="order.remittance_amount"-->
<!--            label="支票金额"-->
<!--            placeholder="请输入您的支票金额"-->
<!--            :required=true-->
<!--            :rules="[{ required: true}]"-->
<!--            :readonly="readonly"-->
<!--          />-->
<!--        </van-cell-group>-->
        <div>
          <van-cell-group>
            <van-cell value="支票凭证" :required=true
            />
            <div class="flexContainer flexBetween upload-container">
              <div class="flexAuto  upload-container-list">
                <van-uploader :max-size=fileMaxSize
                              @oversize="onOversize"
                              max-count="4"
                              v-model="fileList"
                              :before-read="beforeRead"
                              :disabled="readonly"
                              :deletable="!readonly"/>
                <div>上传凭证</div>
              </div>
            </div>
          </van-cell-group>
        </div>
        <div class="order-btn" v-if="order.status === 0">
          <van-button
            block
            style="margin-bottom: 10px"
            native-type="submit"
            :disabled="!canSave"
          >{{canSave ? '保存':'图片上传中....'}}</van-button>
        </div>
      </van-form>
    </div>
  </div>
</template>

<script>
  import {getCurrency,getPlatFormType} from "@/api/api";
  import {uploadCertificate, getCertificate} from "@/api/shop/order";
  import {getImgUrl,getApiServerUrl,} from "@/api/api";
  // import  {uploadPic} from "@/api/shop/distributor"
  import {uploadPic} from "@/api/shop/refund.js"
  import {Dialog, Notify} from "vant";
  import {getSysConfig} from "@/api/shop/common";
  import {getConfig} from "@/api/shop/paySuccess";
  import Compressor from 'compressorjs';
  import {getVersion, uuid} from "../api/api";

  export default {

    name: 'uploadRemittanceCertificate',

    mixins: [],

    components: {
    },

    props: {},

    data() {
      return {
        canSave: true,
        warehouseType: null,
        payType:3,
        orderConfig: {},
        setIconAction:undefined,
        baseUrl:undefined,
        picUrl:undefined,
        fileList: [],
        isEdit:false,
        id:null,
        type:0,
        readonly: false,
        order:{
          id:null,
          remittance_order_no:null,
          remittance_bank_account:null,
          remittance_amount:0,
          remittance_certificate: null,
          status: null,
        },
        fileMaxSize: 500 * 1024,
        fileNameMaxLength:100,
        title:"银行凭证",

        //银行付款时相关
        //备注
        companyRemark: null,
        //中文名
        companyCN: null,
        //英文名
        companyEn: null,
        accountArr: [],
        //地址
        address: null,
        swiftCode: null
      }
    },

    computed: {
      getPlatFormType() {
        return getPlatFormType()
      }
    },

    watch: {},

    created() {

      this.baseUrl = getApiServerUrl();
      this.picUrl = getImgUrl();
      this.setIconAction = this.baseUrl + "/distributor/savePic";
      this.getFileMaxSize("file.max.size");
      this.getFileNameMaxLength("file.name.max.length");
      this.initOrder();

    },

    mounted() {
    },

    destroyed() {
    },

    methods: {
     getCurrencyType(){
        return getCurrency();
      },
      initOrderConfig(warehouseType){
        getConfig(warehouseType).then(response => {
          this.orderConfig = response.body;
          if(this.getPlatFormType !== 'CN') {
            this.showInfo()
          }
        })
      },
      toWechat() {
        window.location.href = 'https://work.weixin.qq.com/kfid/kfc3f9d21726c0c6d92'
      },
      showInfo() {
        let reg1 = /[^\u4e00-\u9fa5]+/g;
        let reg2 = /([\u4e00-\u9fa5]+)/g
        let arr1 = [], arr2 = [], orderCompany = '';
        orderCompany = this.orderConfig.order_company
        //匹配非中文
        arr1 = orderCompany.match(reg1) ? orderCompany.match(reg1) : [];
        //匹配中文
        arr2 = orderCompany.match(reg2) ? orderCompany.match(reg2) : [];
        //公司英文名稱
        this.companyEn = arr1.length > 0 ? arr1[0].trim().substring(0,arr1[0].trim().indexOf('（')) : ''
        // 公司中文名稱
        this.companyCN = arr2.length > 0 ? arr2[0] : ''
        //备注
        this.companyRemark = orderCompany.indexOf('（') != -1 ? `(${arr2[1]}：${arr2[2]})` : ''
        //账户、地址、swift code
        let accArr = this.orderConfig.order_bank_account.split('/')
        accArr = accArr.map(v => v = v.trim())
        this.accountArr = accArr
        //地址
        let addressStr = accArr[2].substr(accArr[2].indexOf(':')+1)
        // this.address = addressStr + '/' + accArr[3]
        this.address = addressStr
        //swift code
        let swiftStr = accArr[accArr.length - 1]
        this.swiftCode = swiftStr.substr(swiftStr.indexOf(':')+1).trim()
      },
      onCopy(){
        Dialog.alert({message:'复制成功'});
      },
      onError(){
        Dialog.alert({message:'复制失败'});
      },
     async afterReadIdentityPicPositivePic(res){
        // this.canSave = false;
        // let formData = new FormData();
        // formData.append("file",res.file);
        // uploadPic(this.setIconAction,formData).then( response => {
        //   if (!response.data.body.success){
        //     Notify({type: "warning",message:"上传图片失败!"})
        //     return;
        //   }
        //   this.order.remittance_certificate = response.data.body.pic_url;
        //   this.canSave = true;
        // })
       const url = this.setIconAction;
       const that = this;
       that.canSave = false;
       let formData = new FormData();
       let urls = ''
       let upload = false
        res.map((item) => {
          if(item.file){
            formData.append('file', item.file);
            upload = true
          }
          if(item.url){
            //console.log('123',item.url.substring(item.url.indexOf('path=')+ 5))
            urls += `${item.url.substring(item.url.indexOf('path=') + 5)},`
          }
        
        })
        if(upload){
          const response = await uploadPic(formData)
          if (!response.data.body.success){
            Notify({type: "warning",message:"上传图片失败!"})
            return false;
          }
          urls += response.data.body.pic_url
        }
      
        that.order.remittance_certificate = urls;
        //console.log('urls', urls)
        //console.log('that.order.remittance_certificate', that.order.remittance_certificate)
        that.canSave = true;
        return true;
      },
      beforeRead(file) {
        if (file.type !== 'image/jpeg' && file.type !== 'image/png') {
          Notify({type: 'warning', message: "上传文件必须是jpg或png格式"});
          return false;
        }
        if(file.name.length > this.fileNameMaxLength){
          Notify({type: 'warning', message: "上传文件名字不能超出"+this.fileNameMaxLength+"个字"});
          return false;
        }
        return true;
      },
      back() {
        this.$router.back()
      },
      onSave(contactInfo) {
        Toast('保存');
      },
      onDelete(contactInfo) {
        Toast('删除');
      },
      onOversize(file) {
        Notify({type: 'warning', message: "上传文件的大小不能超过"+this.fileMaxSize / 1024 / 1000 +"M"});
        return false;
      },
      async onSubmit() {
        //console.log('this.fileList',this.fileList);
        //console.log("this.order:" + JSON.stringify(this.order));
        if(this.payType === 3){
          // if (Number(this.order.remittance_amount) > 99999999) {
          //   Notify({type: 'warning', message: '汇款金额最大为99,999,999元'});
          //   return false;
          // }
          // if (this.order.remittance_order_no.length > 200) {
          //   Notify({type: 'warning', message: '单号最多200个字符'});
          //   return false;
          // }
          if (this.order.remittance_bank_account.length > 200) {
            Notify({type: 'warning', message: '汇款人姓名最多200个字符'});
            return false;
          }
        }
        if (!this.fileList[0]){
          Notify({type: 'warning', message: "上传凭证不能为空"});
          return false;
        }
        this.order.remittance_order_no = this.order.remittance_bank_account;


       const result =  await this.afterReadIdentityPicPositivePic(this.fileList)
       if(!result){
         return false
       }
        
        uploadCertificate(this.order).then( response => {
          if(response.head.code == "00"){
            Notify({type: 'warning', message: "上传凭证成功"});
            this.$router.push('/order');
          }else{
            Notify({type: 'warning', message: response.head.message});
          }
        })
      },
      initOrder(){
        this.order.id = this.$route.query.id;
        this.warehouseType = this.$route.query.warehouseType;
        //console.log("this.order.id:" + this.order.id)
        //console.log("warehouseType:" + this.warehouseType)
        getCertificate({id: this.order.id}).then(response => {
          this.order = response.body;
          this.payType = this.order.pay_type
          if(this.payType === 10){
            this.title = "支票"
          }
          if (response.body.remittance_certificate) {
            let urls = response.body.remittance_certificate.split(',')
            urls.pop()
            //console.log('urls', urls)
            urls.map((v)=>{
              let path = this.getImg(v)
              this.fileList.push({url: path})
            })
            
          }
          if (this.order.status !== 0) {
            this.readonly = true;
          }
          this.initOrderConfig(this.warehouseType);
        })
      },
      getFileMaxSize(value){
        getSysConfig({key:value}).then( response => {
          this.fileMaxSize = parseInt(response.body.value) * 1024 * 1000;
        })
      },
      getFileNameMaxLength(value){
        getSysConfig({key:value}).then( response => {
          this.fileNameMaxLength = parseInt(response.body.value);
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
  .order-btn {
    padding: 32px 0px;
    /deep/ .van-button{
      background: @red-color4;
      color:#fff
    }
  }
  .order-container {
    border-radius: 8px;
    overflow: hidden;
  }
  .order-list{
    margin-bottom: 10px;
    border-radius: 8px;
    overflow: hidden;
  }
  .upload-container{
    background: #fff;
    padding: 10px 16px;
  }
  .upload-container-list{
    text-align: center;
  }
  /deep/ .van-uploader__preview-image{
    width: 90px;
    height: 90px;
  }

  @media screen and (max-width: 320px) {
    .cart-btn {
      width: 25%;
    }
  }
  .pay-return {
    // height: 100vh;
    // background: #fff;
    padding-top: 10px;
    text-align: center;

    /deep/ i {
      font-size: 90px;
      color: #3cc56d;
      margin-bottom: 30px;
    }

    .p1 {
      font-size: 18px;
      color: #333;
      margin-bottom: 2px;
    }

    .p2 {
      font-size: 14px;
      color: #666;
      margin-bottom: 30px;
    }
    .p3{
      font-size: 14px;
      color: #666;
      text-align: left;
      padding-right: 10px;
      margin-bottom: 15px;
      display: flex;
      span.label_name {
        display: block;
        text-align: right;
        flex: .6;
        margin-right: 5px;
      }
      span.label_value {
        flex: 1;
        display: block;
        line-height: 20px;
        text-align: left;
      }
    }

    .van-button {
      color: #fff;
      background: @red-color;
      border: none;
      border-radius: 35px;
      height: 35px;
      padding: 0 50px;
    }
  }

    // 联系客服
.contact-box {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  margin: 0 auto 20px;
  width: 250px;
  max-width: 60%;
  .van-button {
    padding: 0 20px;
    margin-bottom: 10px;
  }
  .qrcode {
    width: 100%;
    img {
      width: 100%;
    }
  }
}
</style>

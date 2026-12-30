<template>
  <div style="margin-top: 50px">
    <el-form :model="value" :rules="rules" ref="productInfoForm" label-width="140px" style="width: 740px" size="small">
      <el-form-item label="商品分类：" prop="productCategoryId">
        <el-cascader
          v-if="isShow"
          filterable
          v-model="selectProductCateValue"
          @change="handleCateChange"
          :disabled="isEdit && value.alcoholStatus == '1'"
          :options="productCateOptions">
        </el-cascader>
      </el-form-item>
      <!-- <el-form-item label="商品名称：" prop="name">
        <el-input v-model="value.name"></el-input>
      </el-form-item>
      <el-form-item label="副标题：" prop="subTitle">
        <el-input v-model="value.subTitle"></el-input>
      </el-form-item> -->
      <el-form-item label="商品品牌：" prop="brandId">
        <el-select
          v-model="value.brandId"
          @change="handleBrandChange"
          filterable
          placeholder="请选择品牌">
          <el-option
            v-for="item in brandOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value">
          </el-option>
        </el-select>
      </el-form-item>
<!--      <el-form-item label="商品介绍：" prop="description">-->
<!--        <el-input-->
<!--          :autoSize="true"-->
<!--          v-model="value.description"-->
<!--          type="textarea"-->
<!--          placeholder="请输入内容"></el-input>-->
<!--      </el-form-item>-->
      <el-form-item label="商品货号：" prop="productSn" v-if="isEdit && value.alcoholStatus == '1'">
        <el-input  disabled="true" v-model="value.productSn"></el-input>
      </el-form-item>
      <el-form-item label="商品货号：" :rules="[{ required: true, message: '请填写商品货号', trigger: 'blur' },{min: 9, max: 50, message: '非酒类商品货号建议限制至少输入9位', trigger: 'blur'}]" prop="productSn" v-else-if="value.alcoholStatus != '1'">
        <el-input v-model="value.productSn"></el-input>
      </el-form-item>
      <el-form-item label="期酒价：" prop="enPrimeurPrice" v-if="value.specType === 0 || value.specType == ''">
<!--        <el-input v-model="value.enPrimeurPrice" size="large " style="width: 180px"></el-input>-->
        <el-input-number v-model="value.enPrimeurPrice" size="large" controls-position="right" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="预计进货价：">

        <el-input-number v-model="value.costPrice" size="large" controls-position="right" :max=99999999></el-input-number>
      </el-form-item>
<!--      <el-form-item label="会员价：">-->
<!--        <el-input v-model="value.price"></el-input>-->
<!--      </el-form-item>-->
      <el-form-item label="零售价：" prop="originalPrice" v-show="false" :disabled=isOpenPrice>
        <el-input-number controls-position="right" v-model="value.originalPrice" size="large" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="商品库存：" v-if="isOpenErp != 'true'">
        <el-input v-model="value.stock"></el-input>
      </el-form-item>
<!--      <el-form-item label="库存预警值：" v-if="value.specType === 0">-->
<!--        <el-input v-model="value.lowStock"></el-input>-->
<!--      </el-form-item>-->
      <el-form-item label="计量单位：">
        <el-select
          v-model="value.erpUnitId"
          filterable
          placeholder="请选择计量单位">
          <el-option
            v-for="item in erpUnitList"
            :key="item.id"
            :label="item.name"
            :value="item.id">
          </el-option>
        </el-select>
      </el-form-item>
<!--      <el-form-item label="计量单位：">-->
<!--        <el-input v-model="value.unit"></el-input>-->
<!--      </el-form-item>-->
      <el-form-item label="商品重量：" prop="weight">
        <el-input-number controls-position="right" v-model="value.weight" style="width: 300px" size="large" :max=99999999></el-input-number>
        <span style="margin-left: 20px">克</span>
      </el-form-item>
      <el-form-item label="排序：" prop="sort">
        <el-input-number controls-position="right" v-model="value.sort" :step="1" size="large" :max=99999999 ></el-input-number>
      </el-form-item>
      <el-form-item label="收藏商品：" prop="isCollection">
        <el-switch v-model="value.isCollection" :active-value='0' :inactive-value='1'></el-switch>
      </el-form-item>

      <el-form-item label="汇率浮动自动调价：" prop="exchangeAutoPrice">
        <el-switch v-model="value.exchangeAutoPrice" :active-value='1' :inactive-value='0' @change="handleExchangeAutoPriceChange"></el-switch>
      </el-form-item>
      <el-form-item label="锚定币种：" prop="exchangeCurrency" v-if="value.exchangeAutoPrice === 1">
        <el-select v-model="value.exchangeCurrency" placeholder="请选择锚定币种"  label-width="120px" style="width: 200px" size="small">
          <el-option
            v-for="item in currencyOptions"
            :key="item.currencyCode"
            :label="item.currencyName"
            :value="item.currencyCode">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="最低百分比：" prop="exchangeFloatingRatio" v-if="value.exchangeAutoPrice === 1">
        <strong class="text-label">-</strong> <el-input-number controls-position="right" :max=100 :min="1" v-model.number="value.exchangeFloatingRatio" placeholder="请输入最低浮动比例" :step="1"  style="width: 180px">
      </el-input-number>
        <span class="note-margin">%</span>
      </el-form-item>
      <el-form-item label="最高百分比：" prop="exchangeMaxFloatingRatio" v-if="value.exchangeAutoPrice === 1">
        <strong class="text-label">+</strong><el-input-number controls-position="right" :max=100 :min="1" v-model.number="value.exchangeMaxFloatingRatio" placeholder="请输入最高浮动比例" :step="1" style="width: 180px">
      </el-input-number>
        <span class="note-margin">%</span>
      </el-form-item>
      <el-form-item label="最低利润金额：" prop="exchangeMinProfit"  v-if="value.exchangeAutoPrice === 1">
          <el-input v-model="value.exchangeMinProfit" style="width: 200px" placeholder="请输入最低利润"
                     @input="handleInput($event)">
            <template slot="append">{{getCurrency()}}</template>
          </el-input>
      </el-form-item>

<!--      <el-form-item label="仓库类型：">-->
<!--        <el-radio-group v-model="value.warehouseType">-->
<!--          <el-radio-->
<!--            v-for="dict in warehouseTypeOptions"-->
<!--            :key="parseInt(dict.dictValue)"-->
<!--            :label="parseInt(dict.dictValue)"-->
<!--          >{{dict.dictLabel}}</el-radio>-->
<!--        </el-radio-group>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="仓库类型：">-->
<!--        <el-checkbox-group v-model="warehouseTypeList">-->
<!--          <el-checkbox v-for="(item, index) in warehouseTypeOptions" :label=item.dictValue-->
<!--          >{{item.dictLabel}}</el-checkbox>-->
<!--        </el-checkbox-group>-->
<!--      </el-form-item>-->
      <el-form-item label="仓库类型：" prop="warehouseTypeList">
        <el-checkbox-group v-model="warehouseTypeList">
          <el-checkbox :disabled="value.bondedWarehouse && value.bondedWarehouse.id" :label="0">保税仓</el-checkbox>
          <el-checkbox :disabled="value.domesticWarehouse && value.domesticWarehouse.id" :label="1">国内仓</el-checkbox>
          <el-checkbox :disabled="value.overseasWarehouse && value.overseasWarehouse.id" :label="2">海外仓</el-checkbox>
        </el-checkbox-group>
      </el-form-item>
      <el-form-item label="商品相册：" prop="pic">
        <multi-upload v-model="selectProductPics"></multi-upload>
        <el-input v-model="value.pic" style="display: none"></el-input>
      </el-form-item>
      <el-form-item label="商品详情：">
        <el-tabs v-model="activeHtmlName" type="card">
          <el-tab-pane label="电脑端详情" name="pc">
            <tinymce :width="595" :height="300" v-model="value.detailHtml"></tinymce>
          </el-tab-pane>
          <el-tab-pane label="移动端详情" name="mobile">
            <tinymce :width="595" :height="300" v-model="value.detailMobileHtml"></tinymce>
          </el-tab-pane>
        </el-tabs>
      </el-form-item>
<!--      <el-form-item label="包邮：">-->
<!--        <el-switch-->
<!--          v-model="value.transFee"-->
<!--          :active-value="1"-->
<!--          :inactive-value="0">-->
<!--        </el-switch>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="运费模板：" v-if="value.transFee === 0">-->
<!--        <el-select-->
<!--          v-model="value.transportTemplateId"-->
<!--          filterable-->
<!--          placeholder="请选择运费模板">-->
<!--          <el-option-->
<!--            v-for="item in transportTemplateList"-->
<!--            :key="item.id"-->
<!--            :label="item.name"-->
<!--            :value="item.id">-->
<!--          </el-option>-->
<!--        </el-select>-->
<!--      </el-form-item>-->
      <el-form-item style="text-align: center">
        <el-button type="primary" size="medium" @click="handleNext('productInfoForm')">下一步</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
  import {fetchListWithChildren} from '@/api/shop/productCate'
  import {fetchList as fetchBrandList} from '@/api/shop/productBrand'
  import {getProduct} from '@/api/shop/product';
  import { listAllTemplate } from "@/api/shop/template";
  import { listUnit } from '@/api/erp/unit'
  import MultiUpload from '@/components/Shop/Upload/multiUpload'
  import Tinymce from '@/components/Shop/Tinymce/index'
  import {getListCurrency} from "@/api/shop/autoPriceCurrency";
  import {getProductPricePercentage} from '@/api/shop/percentage'
  import {toFixed} from "@/utils/common";

  export default {
    name: "ProductInfoDetail",
    components: {MultiUpload, Tinymce},
    props: {
      value: Object,
      isOpenErp: String,
      isOpenPrice: Boolean,
      isEdit: {
        type: Boolean,
        default: false
      }
    },
    data() {
      const validateWarehouseType = (rule, value, callback) => {
        if (!this.warehouseTypeList || this.warehouseTypeList.length < 1) {
          return callback(new Error('请选择仓库类型'));
        }
        setTimeout(() => {
          if (!this.warehouseTypeList || this.warehouseTypeList.length < 1) {
            return callback(new Error('请选择仓库类型'));
          } else {
            callback();
          }
        }, 0);
      };
     /* const checkEnPrimeurPrice = (rule, value, callback) => {
        if (value === '') {
          callback(new Error('期酒价不能为空'))
        } else if (isNaN(value)) {
          callback(new Error('期酒价只能输入数字'))
        } else if (value <= 0) {
          callback(new Error('期酒价不能小于0或等于0'))
        } else {
          callback()
        }
      }*/
      return {
        warehouseTypeCheckBoxDisabled: {
          domestic: true,
          overseas: true,
          bonded: true
        },
        warehouseTypeOptions:[],
        hasEditCreated:false,
        isShow:true,
        //选中商品分类的值
        selectProductCateValue: [],
        productCateOptions: [],
        brandOptions: [],
        rules: {
          name: [
            {required: true, message: '请输入商品名称', trigger: 'blur'},
            {min: 2, max: 90, message: '长度在 2 到 90 个字符', trigger: 'blur'}
          ],
          subTitle: [
            {required: true, message: '请输入商品副标题', trigger: 'blur'},
            {min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur'}
          ],
          productCategoryId: [{required: true, message: '请选择商品分类', trigger: 'blur'}],
          brandId: [{required: true, message: '请选择商品品牌'}],
          description: [
            // {required: true, message: '请输入商品介绍', trigger: 'blur'},
            {min: 2, max: 200, message: '长度在 2 到 200 个字符', trigger: 'blur'}
          ],
          originalPrice:[
          ],
          requiredProp: [{required: true, message: '该项为必填项', trigger: 'blur'}],
          pic: [{required: true, message: '请添加图片', trigger: 'blur'}],
          warehouseTypeList: [{required: true, validator: validateWarehouseType, trigger: 'blur'}],

          exchangeCurrency: [
            {required: true, message: '请选择目标币种', trigger: 'blur'}
          ],
          exchangeFloatingRatio: [
            {required: true, message: '请输入最低浮动比例', trigger: 'blur'}
          ],
          exchangeMaxFloatingRatio: [
            {required: true, message: '请输入最高浮动比例', trigger: 'blur'}
          ],
          exchangeMinProfit: [
            {required: true, message: '请输入最低利润', trigger: 'blur'}
          ],
        //  enPrimeurPrice:[{ validator: checkEnPrimeurPrice, trigger: 'blur' }],
          // productSn: [
          //   {required: true, message: '请输入商品货号', trigger: 'blur'},
          //   {min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur'},
          //   {
          //     pattern: /(?!^\d+$)(?!^[a-zA-Z]+$)[0-9a-zA-Z]/,
          //     message: '只能输入字母或数字',
          //     trigger: 'blur'
          //   }
          //   ],
          weight:[
          ],
          sort:[
          ],
        },
        transportTemplateList:[],
        erpUnitList:[],
        //商品富文本详情激活类型
        activeHtmlName: 'pc',
        //币种选择
        currencyOptions: null,
        // isOpenErp:null
        percentage:{
          exchangeFloatingRatio:0,
          exchangeMaxFloatingRatio:0,
          exchangeMinProfit:0,
        }
      };
    },
    created() {
      this.getProductCateList();
      this.getBrandList();
      this.getDicts("sys_warehouse_type").then(response => {
        this.warehouseTypeOptions = response.data;
      });
      this.getTransportTemplateList();
      this.getErpUnitList();
      this.getCurrencyOptions();

      if(!this.isEdit){
        this.getPercentage();
      }
    },
    computed:{
      //商品的编号
      productId(){
        return this.value.id;
      },
      //商品的主图和画册图片
      selectProductPics:{
        get:function () {
          let pics=[];
          if(this.value.pic===undefined||this.value.pic==null||this.value.pic===''){
            return pics;
          }
          pics.push(this.value.pic);
          if(this.value.albumPics===undefined||this.value.albumPics==null||this.value.albumPics===''){
            return pics;
          }
          let albumPics = this.value.albumPics.split(',');
          for(let i=0;i<albumPics.length;i++){
            pics.push(albumPics[i]);
          }
          return pics;
        },
        set:function (newValue) {
          if (newValue == null || newValue.length === 0) {
            this.value.pic = null;
            this.value.albumPics = null;
          } else {
            this.value.pic = newValue[0];
            this.value.albumPics = '';
            if (newValue.length > 1) {
              for (let i = 1; i < newValue.length; i++) {
                this.value.albumPics += newValue[i];
                if (i !== newValue.length - 1) {
                  this.value.albumPics += ',';
                }
              }
            }
          }
        }
      },
      //选中的服务保证
      selectServiceList: {
        get() {
          let list = [];
          if (this.value.warehouseTypes === undefined || this.value.warehouseTypes == null || this.value.warehouseTypes === '') return list;
          let ids = this.value.warehouseTypes.split(',');
          for (let i = 0; i < ids.length; i++) {
            list.push(Number(ids[i]));
          }
          return list;
        },
        set(newValue) {
          let serviceIds = '';
          if (newValue != null && newValue.length > 0) {
            for (let i = 0; i < newValue.length; i++) {
              serviceIds += newValue[i] + ',';
            }
            if (serviceIds.endsWith(',')) {
              serviceIds = serviceIds.substr(0, serviceIds.length - 1)
            }
            this.value.warehouseTypes = serviceIds;
          } else {
            this.value.warehouseTypes = null;
          }
          console.log("this.value.serviceIds:",this.value.warehouseTypes)
        }
      },
      //选中的仓库类型
      warehouseTypeList: {
        get() {
          let list = [];
          console.log("this.value.serviceIds :::::;",this.value.serviceIds)
          if (this.value.warehouseTypes === undefined || this.value.warehouseTypes == null || this.value.warehouseTypes === '') return list;
          let ids = this.value.warehouseTypes.split(',');
          for (let i = 0; i < ids.length; i++) {
            list.push(Number(ids[i]));
          }
          return list;
        },
        set(newValue) {
          let serviceIds = '';
          if (newValue != null && newValue.length > 0) {
            for (let i = 0; i < newValue.length; i++) {
              serviceIds += newValue[i] + ',';
            }
            if (serviceIds.endsWith(',')) {
              serviceIds = serviceIds.substr(0, serviceIds.length - 1)
            }
            this.value.warehouseTypes = serviceIds;
          } else {
            this.value.warehouseTypes = null;
          }
          console.log("this.value.serviceIds:",this.value.warehouseTypes)
        }
      }
    },
    watch: {
      productId:function(newValue){
        if(!this.isEdit)return;
        if(this.hasEditCreated)return;
        if(newValue===undefined||newValue==null||newValue===0)
          return;
        this.handleEditCreated();
      },
      selectProductCateValue: function (newValue) {
        if (newValue != null && newValue.length === 2) {
          // alert(newValue[1])
          this.value.productCategoryId = newValue[1];
          this.value.productCategoryName= this.getCateNameById(this.value.productCategoryId);
        } else {
          this.value.productCategoryId = null;
          this.value.productCategoryName=null;
        }
      },
    },
    methods: {
      handleExchangeAutoPriceChange(){
        if(this.value.exchangeAutoPrice === 1){
          // if(this.value.exchangeCurrency == null){
          //   this.value.exchangeCurrency = this.currencyOptions[0].currencyCode;
          // }
        }
      },
      //处理编辑逻辑
      handleEditCreated(){
        if(this.value.productCategoryId!=null){
          this.selectProductCateValue.push(this.value.cateParentId);
          this.selectProductCateValue.push(this.value.productCategoryId);
          this.getProductCateList();
        }
        this.hasEditCreated=true;
        this.isShow = false;
        setTimeout(() => {
          this.isShow = true;
        }, 100);
      },
      getProductCateList() {
        fetchListWithChildren().then(response => {
          console.log("fetchListWithChildren:",response.data)
          let list = response.data;
          this.productCateOptions = [];
          for (let i = 0; i < list.length; i++) {
            let children = [];
            if (list[i].children != null && list[i].children.length > 0) {
              for (let j = 0; j < list[i].children.length; j++) {
                children.push({label: list[i].children[j].name, value: list[i].children[j].id,alcoholStatus: list[i].children[j].alcoholStatus});
              }
            }
            this.productCateOptions.push({label: list[i].name, value: list[i].id, children: children,alcoholStatus: list[i].alcoholStatus});
          }
          if(this.isEdit){
            this.handleCateChange([this.value.cateParentId]);
            this.productCateOptions = [];
            for (let i = 0; i < list.length; i++) {
              if(this.isEdit && this.value.alcoholStatus != '1' && list[i].name == "酒类"){
                continue;
              }
              let children = [];
              if (list[i].children != null && list[i].children.length > 0) {
                for (let j = 0; j < list[i].children.length; j++) {
                  children.push({label: list[i].children[j].name, value: list[i].children[j].id,alcoholStatus: list[i].children[j].alcoholStatus});
                }
              }
              this.productCateOptions.push({label: list[i].name, value: list[i].id, children: children,alcoholStatus: list[i].alcoholStatus});
            }
          }
        });
      },
      getBrandList() {
        fetchBrandList({pageNum: 1, pageSize: 99999}).then(response => {
          this.brandOptions = [];
          console.log("fetchBrandList::::::::::::",response)
          let brandList = response.rows;
          for (let i = 0; i < brandList.length; i++) {
            this.brandOptions.push({label: brandList[i].name, value: brandList[i].id});
          }
        });
      },
      getTransportTemplateList() {
        listAllTemplate().then(response => {
          this.transportTemplateList = response.data;
          console.log("transportTemplateList::::::::::::",response)
        });
      },
      getErpUnitList() {
        listUnit().then(response => {
          this.erpUnitList = response.rows;
          console.log("erpUnitList::::::::::::",response)
        });
      },
      getCateNameById(id){
        let name=null;
        for(let i=0;i<this.productCateOptions.length;i++){
          for(let j=0;j<this.productCateOptions[i].children.length;j++){
            if(this.productCateOptions[i].children[j].value===id){
              name=this.productCateOptions[i].children[j].label;
              return name;
            }
          }
        }
        return name;
      },
      handleNext(formName){
        this.$refs[formName].validate((valid) => {
          if (valid) {
            this.$emit('nextStep');
          } else {
            this.$message({
              message: '请输入正确的商品信息',
              type: 'error',
              duration:1000
            });
            return false;
          }
        });
      },
      handleBrandChange(val) {
        let brandName = '';
        for (let i = 0; i < this.brandOptions.length; i++) {
          if (this.brandOptions[i].value === val) {
            brandName = this.brandOptions[i].label;
            break;
          }
        }
        this.value.brandName = brandName;
      },
      handleCateChange(val) {
        let cate = '';
        var id = val[0];
        for (let i = 0; i < this.productCateOptions.length; i++) {
          if (this.productCateOptions[i].value === id) {
            cate = this.productCateOptions[i];
            break;
          }
        }
        console.log("cate:::",cate)
        console.log("this.productCateOptions:::",this.productCateOptions)
        this.value.alcoholStatus = cate.alcoholStatus;
      },
      getCurrencyOptions() {
        getListCurrency().then(response => {
          this.currencyOptions = response.data
          // if(!this.isEdit){
          //   this.getFirstCurrency();
          // }
        })
      },
      getCurrency(){
        return process.env.VUE_APP_BASE_CURRENCY;
      },
      getFirstCurrency() {
          this.value.exchangeCurrency = this.currencyOptions[0].currencyCode
      },
      getPercentage(){
        getProductPricePercentage().then(response=>{
          this.percentage = this.handleMultiply(response.rows[0])
          console.log("this.percentage", this.percentage)
          this.value.exchangeFloatingRatio = this.percentage.exchangeFloatingRatio;
          this.value.exchangeMaxFloatingRatio = this.percentage.exchangeMaxFloatingRatio;
          this.value.exchangeMinProfit  = this.percentage.exchangeMinProfit;
        })
      },
      handleMultiply(obj){
        this.percentage.exchangeFloatingRatio=this.toFixedPrice(obj.exchangeFloatingRatio*100,0)
        this.percentage.exchangeMaxFloatingRatio=this.toFixedPrice(obj.exchangeMaxFloatingRatio*100,0)
        this.percentage.exchangeMinProfit=obj.exchangeMinProfit
        return this.percentage
      },

      toFixedPrice(value,num){
        if (value){
          return toFixed(value,num)
        }
        return 0;
      },
      handleInput(value){
        let str = (value && value.split("")) || [];
        let reg1 = /\d/;
        let reg2 = /\./;
        // let reg3 = /^-?\d/;
        var btn = true
        var val = ''
        // 第一个字符不能为小数点
        if (str[0] == ".") {
          val = "";
          btn = false
        }
        if(btn){
//        isNan
          // 过滤掉除数字和小数点外的字符
          value = str.filter((e) => reg1.test(e) || reg2.test(e));
          // 匹配小数点后只能有两位小数
          let valJoin = value.join("");
          val = valJoin.match(/^\d*(\.?\d{0,2})/g)[0] || null;
        }
        this.value.exchangeMinProfit = val
      },
    }
  }
</script>

<style scoped>
.text-label {
  margin-right: 6px;
}
.note-margin {
  margin-left: 15px;
}
</style>

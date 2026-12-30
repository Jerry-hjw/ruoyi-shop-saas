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
        <el-input  disabled v-model="value.productSn"></el-input>
      </el-form-item>
      <el-form-item label="商品货号："  :rules="[{ required: true, message: '请填写商品货号', trigger: 'blur' },{min: 9, max: 50, message: '非酒类商品货号建议限制至少输入9位', trigger: 'blur'}]" prop="productSn" v-else-if="value.alcoholStatus != '1'">
        <el-input v-model="value.productSn"></el-input>
      </el-form-item>
      <el-form-item label="期酒价：" prop="enPrimeurPrice">
        <el-input-number disabled v-model="value.enPrimeurPrice" size="large" controls-position="right" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="预计进货价：" prop="costPrice">
        <el-input-number v-model="value.costPrice" size="large" controls-position="right" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="商品库存：" v-if="isOpenErp != 'true'" prop="stock">
        <el-input v-model="value.stock"></el-input>
      </el-form-item>
<!--      <el-form-item label="商品库存：" v-if="isOpenErp == 'true' && isEdit">-->
<!--        <el-input v-model="value.stock" disabled></el-input>-->
<!--      </el-form-item>-->
      <el-form-item label="库存预警值：" prop="lowStock">
        <el-input-number v-model="value.lowStock" controls-position="right" :max=10000000 size="large" ></el-input-number>
      </el-form-item>
      <!--      <el-form-item label="商品库存：" v-if="value.isOpenErp == 'true' && !value.isEdit" style="">-->
      <!--        <el-input v-model="value.stock"></el-input>-->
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
      <el-form-item label="商品重量：">
        <el-input-number v-model="value.weight" controls-position="right" style="width: 300px" size="large" :max=99999999></el-input-number>
        <span style="margin-left: 20px">克</span>
      </el-form-item>
      <el-form-item label="排序：">
        <el-input-number v-model="value.sort" controls-position="right" size="large" :max=99999999 ></el-input-number>
      </el-form-item>
      <el-form-item label="收藏商品：" prop="isCollection">
        <el-switch v-model="value.isCollection" :active-value='0' :inactive-value='1'></el-switch>
      </el-form-item>
      <el-form-item label="仓库类型：" prop="warehouseTypeList">
        <el-checkbox-group v-model="warehouseTypeList" :disabled="isEdit">
          <el-checkbox :disabled="value.bondedWarehouse && value.bondedWarehouse.id" :label="0">保税仓</el-checkbox>
          <el-checkbox :disabled="value.domesticWarehouse && value.domesticWarehouse.id" :label="1">国内仓</el-checkbox>
          <el-checkbox :disabled="value.overseasWarehouse && value.overseasWarehouse.id" :label="2">海外仓</el-checkbox>
        </el-checkbox-group>
      </el-form-item>
      <el-form-item label="商品相册：" prop="pic">
        <multi-upload v-model="selectProductPics"></multi-upload>
        <el-input v-model="value.pic" style="display: none"></el-input>
      </el-form-item>
      <el-form-item label="单品：" :required="true">
        <single-product-select :value="value" v-on:onProductChange="handleProductChange" v-on:combinProductModel = 'onCombinProduct'  v-if="value.productCategoryName!=''">
        </single-product-select>
      </el-form-item>
      <el-form-item label="汇率浮动自动调价：" prop="exchangeAutoPrice" disabled>
        <el-switch v-model="value.exchangeAutoPrice" :active-value='1' :inactive-value='0' :disabled="true"></el-switch>
      </el-form-item>
      <el-form-item label="锚定币种：" prop="exchangeCurrency" v-if="value.exchangeAutoPrice === 1">
        <el-select v-model="value.exchangeCurrency" label-width="120px" style="width: 200px" size="small" :disabled="true">
          <el-option
            v-for="item in currencyOptions"
            :key="item.currencyCode"
            :label="item.currencyName"
            :value="item.currencyCode">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="最低百分比：" prop="exchangeFloatingRatio" v-if="value.exchangeAutoPrice === 1">
        <strong class="text-label">-</strong> <el-input-number controls-position="right" :disabled="true" :max=100 :min="1" v-model.number="value.exchangeFloatingRatio" :step="1"  style="width: 180px">
      </el-input-number>
        <span class="note-margin">%</span>
      </el-form-item>
      <el-form-item label="最高百分比：" prop="exchangeMaxFloatingRatio" v-if="value.exchangeAutoPrice === 1">
        <strong class="text-label">+</strong><el-input-number controls-position="right" :disabled="true" :max=100 :min="1" v-model.number="value.exchangeMaxFloatingRatio" :step="1" style="width: 180px">
      </el-input-number>
        <span class="note-margin">%</span>
      </el-form-item>
      <el-form-item label="最低利润金额：" prop="exchangeMinProfit"  v-if="value.exchangeAutoPrice === 1">
        <el-input v-model="value.exchangeMinProfit" style="width: 200px" :disabled="true">
          <template slot="append">{{getCurrency()}}</template>
        </el-input>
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
import { listAllRateTemplate } from '@/api/shop/rateTemplate'
import Template from '@/views/shop/template/index'
import { listNoSpecByPid } from '@/api/shop/skuStock'
import SingleUpload from '@/components/Shop/Upload/singleUpload'
import MultiUpload from '@/components/Shop/Upload/multiUpload'
import SingleProductSelect from '@/views/shop/product/combinRemovable/singleProductSelect'
import Tinymce from '@/components/Shop/Tinymce/index'
import {getListCurrency} from "@/api/shop/autoPriceCurrency";
import {toFixed} from "@/utils/common";

 const stepsKey = 1;
export default {
  name: "ProductInfoDetail",
  components: { Template,SingleUpload, MultiUpload, SingleProductSelect,Tinymce },
  props: {
    value: Object,
    isOpenErp: String,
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
    return {
      warehouseTypeOptions:[],
      hasEditCreated:false,
      isShow:true,
      //商品富文本详情激活类型
      activeHtmlName: 'pc',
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
        brandId: [{required: true, message: '请选择商品品牌', trigger: 'blur'}],
        description: [
          // {required: true, message: '请输入商品介绍', trigger: 'blur'},
          {min: 2, max: 200, message: '长度在 2 到 200 个字符', trigger: 'blur'}
        ],
        requiredProp: [{required: true, message: '该项为必填项', trigger: 'blur'}],
        productSn: [
          {required: true, message: '请输入商品货号', trigger: 'blur'},
          {min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur'},
          {
            pattern: /(?!^\d+$)(?!^[a-zA-Z]+$)[0-9a-zA-Z]/,
            message: '只能输入字母或数字',
            trigger: 'blur'
          }],
        weight:[
        ],
        sort:[
        ],
        rateTemplateId: [{required: true, message: '请选择税率模板', trigger: 'blur'}],
        transportTemplateId: [{required: true, message: '请选择运费模板', trigger: 'blur'}],
        warehouseTypeList: [{required: true, validator: validateWarehouseType, trigger: 'blur'}],
      },
      erpUnitList:[],
      //币种选择
      currencyOptions: null,
    };
  },
  created() {
    this.getProductCateList();
    this.getBrandList();
    this.getCurrencyOptions();
    this.getDicts("sys_warehouse_type").then(response => {
      this.warehouseTypeOptions = response.data;
    });
    this.getErpUnitList();
  },
  computed:{
    //商品的编号
    productId(){
      return this.value.id;
    },
    //选中的仓库类型
    warehouseTypeList: {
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
        console.log("this.value.serviceIds:",this.value.warehouseTypes);
        this.combinProductModel = [];

      }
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
  },
  watch: {
    productId:function(newValue){
      if(!this.isEdit)return;
      if(this.hasEditCreated)return;
      if(newValue===undefined||newValue==null||newValue===0)
        return;
      this.handleEditCreated();
      this.watchTransFee(this.value.transFee);
      this.checkWarehouseType(this.value.warehouseType);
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
    }
  },
  methods: {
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
    getErpUnitList() {
      listUnit().then(response => {
        this.erpUnitList = response.rows;
        if(!this.isEdit){
          for(var o of this.erpUnitList){
            if(o.name == "箱"){
              this.value.erpUnitId = o.id
            }
          }
        }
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
      console.log("this.combinProductModel:::::",this.combinProductModel)
      if(this.combinProductModel == null || this.combinProductModel.combinProduct == null ||  this.combinProductModel.combinProduct.length === 0){
        this.$message({
          type: 'warning',
          message: "请添加单品"
        });
        return ;
      }
      if(this.value.pic == null || this.value.pic == ''){
        this.$message({
          type: 'warning',
          message: "请添加图片"
        });
        return ;
      }
      this.$refs[formName].validate((valid) => {
        if (valid) {
          const mergeCombinResult = this.mergeCombinProduct();
          if (mergeCombinResult.mergeResult === false) {
            this.$message({
              type: 'warning',
              message: mergeCombinResult.errorMsg
            });
            return null;
          }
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
    watchTransFee(value){
      if(value == 0){
        this.rules.transportTemplateId = [];
      }else{
        this.rules.transportTemplateId = [{required: true, message: '请选择运费模板', trigger: 'blur'}];
      }
    },
    checkWarehouseType(value){
      if(value === 2){
        this.value.transFee = 0;
        this.rules.transportTemplateId = [];
        this.rules.rateTemplateId = [];
      }else{
        this.rules.rateTemplateId = [{required: true, message: '请选择税费模板', trigger: 'blur'}];
        if(this.value.transFee != 0){
          this.rules.transportTemplateId = [{required: true, message: '请选择运费模板', trigger: 'blur'}];
        }
      }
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
    handleProductChange(product) {
      console.log("handleProductChange:",product)

      this.value.exchangeAutoPrice = product.exchangeAutoPrice
      this.value.exchangeCurrency = product.exchangeCurrency
      this.value.exchangeFloatingRatio = this.toFixedPrice(product.exchangeFloatingRatio*100,0)
      this.value.exchangeMaxFloatingRatio = this.toFixedPrice(product.exchangeMaxFloatingRatio*100,0)
      this.value.exchangeMinProfit = product.exchangeMinProfit
    },
    onCombinProduct(data){
      console.log("onCombinProduct:",data)
      // var flag = false;
      // if(data != null &&
      //   data.combinProduct[0].id != null &&
      //   this.value.indexType != 1 &&
      //   (this.value.oldId == null || this.value.oldId != data.combinProduct[0].id)){
      //   flag = true;
      // }
      this.combinProductModel = data
      //TODO 期酒价
      /*if (this.value.id == null) {
        this.value.enPrimeurPrice = this.combinProductModel.enPrimeurPrice;
      }*/
      if (this.value.indexType == 1 || this.value.id == null) {
        this.value.enPrimeurPrice = this.combinProductModel.enPrimeurPrice;
      }


      // var count = data.combinProduct[0].count;
      // if(this.isEdit && this.value.indexType != 1) {
      //   return;
      // }
      // if(flag){
      //   listNoSpecByPid(data.combinProduct[0].id).then(response=>{
      //     console.log(response)
      //     let productList = response.data;
      //     this.value.oldId = data.combinProduct[0].id;
      //     for(let product of productList){
      //       console.log("product.warehouseType:::",product.warehouseType)
      //       if(product.warehouseType === 0){
      //         this.setWarehousePrice(this.value.bondedWarehouse,product,this.value.bondedProduct,data,count)
      //       }
      //       if(product.warehouseType === 1){
      //         this.setWarehousePrice(this.value.domesticWarehouse,product,this.value.domesticProduct,data,count)
      //       }
      //       if(product.warehouseType === 2){
      //         this.setWarehousePrice(this.value.overseasWarehouse,product,this.value.overseasProduct,data,count)
      //       }
      //     }
      //   });
      // }else{
      //   if(this.value.warehouseTypes.indexOf("0") != -1){
      //     console.log("warehouseTypes:::0000",this.value.bondedWarehouse)
      //     this.setWarehousePrice(this.value.bondedWarehouse,this.value.bondedProduct,this.value.bondedProduct,null,count)
      //   }
      //   if(this.value.warehouseTypes.indexOf("1") != -1){
      //     console.log("warehouseTypes:::1111",this.value.domesticWarehouse)
      //     this.setWarehousePrice(this.value.domesticWarehouse,this.value.domesticProduct,this.value.domesticProduct,null,count)
      //   }
      //   if(this.value.warehouseTypes.indexOf("2") != -1){
      //     console.log("warehouseTypes:::2222",this.value.overseasWarehouse)
      //     console.log("warehouseTypes:::2222",this.value.overseasProduct)
      //     this.setWarehousePrice(this.value.overseasWarehouse,this.value.overseasProduct,this.value.overseasProduct,null,count)
      //   }
      // }
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },
    getCurrencyOptions() {
      getListCurrency().then(response => {
        this.currencyOptions = response.data
      })
    },
    toFixedPrice(value,num){
      if (value){
        return toFixed(value,num)
      }
      return 0;
    },
    setWarehousePrice(warehouse,obj,oldWarehouse,data,count){
      warehouse.originalPrice = obj.originalPrice*count;
      warehouse.price = obj.price*count;
      warehouse.agentPrice = obj.agentPrice*count;
      warehouse.secAgentPrice = obj.secAgentPrice*count;
      warehouse.regionalAgentPrice = obj.regionalAgentPrice*count;
      warehouse.provincialAgentPrice = obj.provincialAgentPrice*count;
      if(data != null){
        oldWarehouse.originalPrice = obj.originalPrice;
        oldWarehouse.price = obj.price;
        oldWarehouse.agentPrice = obj.agentPrice;
        oldWarehouse.secAgentPrice = obj.secAgentPrice;
        oldWarehouse.regionalAgentPrice = obj.regionalAgentPrice;
        oldWarehouse.provincialAgentPrice = obj.provincialAgentPrice;
        oldWarehouse.id = data.combinProduct[0].id;
      }
      console.log("asdasdasdasdadasd:::",this.value.overseasWarehouse)
      console.log("oldWarehouse:::",oldWarehouse)
    },
    //合并商品属性图片
    mergeCombinProduct() {
      //将原价合计加到父类的value中
      this.value.combinOriginalPrice = this.combinProductModel.combinOriginalPrice;
      //将绑定的单品信息加到父类的value中
      this.value.combinProductList = [];
      let errorMsg;
      let mergeResult = true;
      if (this.combinProductModel.combinProduct) {
        let combinProduct = this.combinProductModel.combinProduct;
        let isSingleSelectProduct = false;
        for (let i = 0; i < combinProduct.length; i++) {
          if (combinProduct[i].id != null) {
            isSingleSelectProduct = true;
            if (combinProduct[i].count === null || combinProduct[i].count == 0) {
              errorMsg = '单位数量不能为空或零';
              mergeResult = false;
            }
            this.value.combinProductList.push(combinProduct[i]);
          }
        }
        if (isSingleSelectProduct === false) {
          errorMsg = '单品不能为空';
          mergeResult = false;
        }
      }
      return {
        errorMsg : errorMsg,
        mergeResult: mergeResult
      };
    },
  }
}
</script>

<style scoped>
.item /deep/ .el-form-item__label{
  text-decoration:line-through
}
</style>

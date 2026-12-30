<template> 
  <el-card class="form-container" shadow="never" style="margin:20px 0 0 300px">
    <el-steps :key="productParam.warehouseTypes != null && (productParam.warehouseTypes.indexOf('0') != -1 || productParam.warehouseTypes.indexOf('1') != -1 || productParam.warehouseTypes.indexOf('2') != -1) ? new Date() : stepsKey"  :active="activeEdit" finish-status="success" align-center>
      <el-step title="填写商品信息"></el-step>
      <el-step v-if="!isEdit" title="选择商品类型"/>
      <el-step v-if="productParam.warehouseTypes != null && productParam.warehouseTypes.indexOf('0') != -1 && stepsKey++ != 0" title="保税仓信息"/>
      <el-step v-if="productParam.warehouseTypes != null && productParam.warehouseTypes.indexOf('1') != -1 && stepsKey++ != 0" title="国内仓信息"/>
      <el-step v-if="productParam.warehouseTypes != null && productParam.warehouseTypes.indexOf('2') != -1 && stepsKey++ != 0" title="海外仓信息"/>
      <el-step  title="填写商品参数"/>
<!--      <el-step title="选择商品关联"></el-step>-->
    </el-steps>
    <product-info-detail
      v-show="showStatus[0]"
      v-model="productParam"
      :is-edit="isEdit"
      :is-open-erp="isOpenErp"
      :is-open-price="isOpenPrice"
      @nextStep="nextStep">
    </product-info-detail>
    <product-select-attr
      v-if="!isEdit"
      v-show="showStatus[1]"
      v-model="productParam"
      :is-edit="isEdit"
      :is-open-erp="isOpenErp"
      :is-open-price="isOpenPrice"
      @prevStep="prevStep"
      @nextStep="nextStep">
    </product-select-attr>
    <product-bonded-detail
      v-show="showStatus[2]"
      v-model="productParam"
      :is-edit="isEdit"
      :is-open-erp="isOpenErp"
      :is-open-price="isOpenPrice"
      :sku-code-input-or-not="skuCodeInputOrNot"
      @prevStep="prevStep"
      @nextStep="nextStep">
    </product-bonded-detail>
    <product-domestic-detail
      v-show="showStatus[3]"
      v-model="productParam"
      :is-edit="isEdit"
      :is-open-erp="isOpenErp"
      :is-open-price="isOpenPrice"
      :sku-code-input-or-not="skuCodeInputOrNot"
      @prevStep="prevStep"
      @nextStep="nextStep">
    </product-domestic-detail>
    <product-overseas-detail
      v-show="showStatus[4]"
      v-model="productParam"
      :is-edit="isEdit"
      :is-open-erp="isOpenErp"
      :is-open-price="isOpenPrice"
      :sku-code-input-or-not="skuCodeInputOrNot"
      @prevStep="prevStep"
      @nextStep="nextStep">
    </product-overseas-detail>
    <product-sale-detail
      v-show="showStatus[5]"
      v-model="productParam"
      :is-edit="isEdit"
      @nextStep="nextStep"
      @prevStep="prevStep"
      @finishCommit="finishCommit(isEdit)">
    </product-sale-detail>
<!--    <product-relation-detail-->
<!--      v-show="showStatus[6]"-->
<!--      v-model="productParam"-->
<!--      :is-edit="isEdit"-->
<!--      @prevStep="prevStep"-->
<!--      @finishCommit="finishCommit">-->
<!--    </product-relation-detail>-->
  </el-card>
</template>
<script>
import ProductInfoDetail from './ProductInfoDetail';
import ProductSaleDetail from './ProductSaleDetail';
import ProductAttrDetail from './ProductAttrDetail';
import ProductRelationDetail from './ProductRelationDetail';
import {createProduct,getProduct,updateProduct} from '@/api/shop/product';
import { getSysConfigByConfigKey } from '@/api/system/config'
import ProductSelectAttr from './ProductSelectAttr'
import ProductBondedDetail from '@/views/shop/product/components/ProductBondedDetail'
import ProductDomesticDetail from '@/views/shop/product/components/ProductDomesticDetail'
import ProductOverseasDetail from '@/views/shop/product/components/ProductOverseasDetail'
import {toFixed} from "@/utils/common";

const stepsKey = 1;

const defaultProductParam = {
  albumPics: '',
  brandId: null,
  brandName: '',
  deleteStatus: 0,
  description: '',
  detailDesc: '',
  detailHtml: '',
  detailMobileHtml: '',
  detailTitle: '',
  feightTemplateId: 0,
  flashPromotionCount: 0,
  flashPromotionId: 0,
  flashPromotionPrice: 0,
  flashPromotionSort: 0,
  giftPoint: 0,
  giftGrowth: 0,
  keywords: '',
  lowStock: 0,
  name: '',
  newStatus: 0,
  note: '',
  originalPrice: 0,
  enPrimeurPrice:null,
  costPrice: 0,
  pic: '',
  warehouseType: 1,
  transFee: 1,
  shipPrice: 0,
  //会员价格{memberLevelId: 0,memberPrice: 0,memberLevelName: null}
  memberPriceList: [],
  //商品满减
  productFullReductionList: [{fullPrice: 0, reducePrice: 0}],
  //商品阶梯价格
  productLadderList: [{count: 0,discount: 0,price: 0}],
  previewStatus: 0,
  price: 0,
  agentPrice: 0,
  secAgentPrice: 0,
  regionalAgentPrice: 0,
  provincialAgentPrice: 0,
  productAttributeCategoryId: null,
  //商品属性相关{productAttributeId: 0, value: ''}
  productAttributeValueList: [],
  productAttributeValueBondedList: [],
  productAttributeValueDomesticList: [],
  productAttributeValueOverseasList: [],
  //商品sku库存信息{lowStock: 0, pic: '', price: 0, sale: 0, skuCode: '', spData: '', stock: 0}
  skuStockList: [],
  //保税仓商品sku库存信息{lowStock: 0, pic: '', price: 0, sale: 0, skuCode: '', spData: '', stock: 0}
  skuStockBondedList: [],
  //国内仓商品sku库存信息{lowStock: 0, pic: '', price: 0, sale: 0, skuCode: '', spData: '', stock: 0}
  skuStockDomesticList: [],
  //海外仓商品sku库存信息{lowStock: 0, pic: '', price: 0, sale: 0, skuCode: '', spData: '', stock: 0}
  skuStockOverseasList: [],
  //保税仓基本信息
  bondedWarehouse: {},
  //国内仓基本信息
  domesticWarehouse: {},
  //海外仓基本信息
  overseasWarehouse: {},
  //商品相关专题{subjectId: 0}
  subjectProductRelationList: [],
  //商品相关优选{prefrenceAreaId: 0}
  prefrenceAreaProductRelationList: [],
  productCategoryId: null,
  productCategoryName: '',
  productSn: '',
  promotionEndTime: '',
  promotionPerLimit: 0,
  promotionPrice: null,
  promotionStartTime: '',
  promotionType: 0,
  publishStatus: 1,
  recommandStatus: 0,
  sale: 0,
  serviceIds: '',
  sort: 0,
  stock: 0,
  subTitle: '',
  unit: '',
  usePointLimit: 0,
  verifyStatus: 0,
  weight: 0,
  transportTemplateId: null,
  rateTemplateId: null,
  erpUnitId: null,
  selectedAttrSpecIds:[],
  selectedAttrParamIds:[],
  warehouseTypes:'',
  specType:0,
  codeOriginWineryId:null,
  codeOriginWineryCode:null,
  isCollection:1,
  alcoholStatus: null,
  exchangeAutoPrice:0,
  exchangeCurrency: '',
  exchangeFloatingRatio: null,
  exchangeMaxFloatingRatio: null,
  exchangeMinProfit: null,
};
export default {
  name: 'addProduct',
  components: { ProductOverseasDetail, ProductDomesticDetail, ProductBondedDetail, ProductSelectAttr, ProductInfoDetail, ProductSaleDetail, ProductAttrDetail, ProductRelationDetail},
  props: {
    isEdit: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      active: 0,
      activeEdit: 0,
      productParam: Object.assign({}, defaultProductParam),
      showStatus: [true, false, false, false,false, false, false, false],
      showHtml: [true, true, true, true,true, true, true, true],
      isOpenErp: null,
      isOpenPrice: true,
      skuCodeInputOrNot: null,
    }
  },
  created(){
    if(this.isEdit){
      getProduct(this.$route.query.id).then(response=>{
        this.productParam = response.data
        this.handleMultiply()
        this.productParam.warehouseTypes = ''

        if(this.productParam.bondedWarehouse != null && this.productParam.bondedWarehouse.id != null){
          this.productParam.warehouseTypes = this.productParam.warehouseTypes + "0,"
        }
        if(this.productParam.domesticWarehouse != null && this.productParam.domesticWarehouse.id != null){
          this.productParam.warehouseTypes = this.productParam.warehouseTypes + "1,"
        }
        if(this.productParam.overseasWarehouse != null && this.productParam.overseasWarehouse.id != null){
          this.productParam.warehouseTypes = this.productParam.warehouseTypes + "2,"
        }
        if (this.productParam.warehouseTypes.endsWith(',')) {
          this.productParam.warehouseTypes = this.productParam.warehouseTypes.substr(0, this.productParam.warehouseTypes.length - 1)
        }
        console.log("response.data:",response.data)
      });
      this.showHtml[1] = false;
    }
    this.getSysConfigByConfigKeyByIsOpenErp({"configType":"shop.product.config","configKey":"shop.erp.stock.isOpen"});
    this.getSysConfigByConfigKeyByIsOpenPrice({"configType":"shop.product.config","configKey":"shop.price.adjustment.isOpen"});
    this.getSysConfigByConfigKeyBySkuCodeInputOrNot({"configType":"shop.product.config","configKey":"product.skuCode.input.or.not"});
  },
  watch: {
    'productParam.warehouseTypes':function (newValue) {
      console.log("type of newValue",newValue)
      this.showHtml[2] = false;
      this.showHtml[3] = false;
      this.showHtml[4] = false;
      if(newValue != null && newValue.indexOf("0") != -1){
        this.showHtml[2] = true;
      }
      if(newValue != null && newValue.indexOf("1") != -1){
        this.showHtml[3] = true;
      }
      if(newValue != null && newValue.indexOf("2") != -1){
        this.showHtml[4] = true;
      }
    }
  },
  methods: {
    handleMultiply(){
      this.productParam.exchangeFloatingRatio=this.toFixedPrice(this.productParam.exchangeFloatingRatio*100,0)
      this.productParam.exchangeMaxFloatingRatio=this.toFixedPrice(this.productParam.exchangeMaxFloatingRatio*100,0)
    },
    toFixedPrice(value,num){
      if (value){
        return toFixed(value,num)
      }
      return 0;
    },
    hideAll() {
      for (let i = 0; i < this.showStatus.length; i++) {
        this.showStatus[i] = false;
      }
    },
    prevStep() {
      if (this.active > 0 && this.active < this.showStatus.length) {
        this.getShowStatus(1,this.active);
        this.hideAll();
        this.showStatus[this.active] = true;
        this.getShowFalseNum()
      }
    },
    nextStep() {
      console.log("this.active:",this.active)
      if (this.active < this.showStatus.length - 1) {
        this.getShowStatus(0,this.active);
        this.hideAll();
        console.log("this.active2:",this.active)
        this.showStatus[this.active] = true;
        this.getShowFalseNum()
      }
    },
    getShowFalseNum(){
      var num = 0;
      for(var i = 0;i<this.active;i++){
        if(!this.showHtml[i]){
          num++;
        }
      }
      this.activeEdit = this.active - num;
      console.log("this.activeEdit:",this.activeEdit)
      console.log("this.num:",num)
    },
    getShowStatus(type,active){
      console.log("active:",active)
      if(type === 0){
        active++;
      }else{
        active--;
      }
      if(this.showHtml[active]){
        console.log("this.showHtml[active]:",active)
        this.active = active;
      }else{
        this.getShowStatus(type,active);
      }
    },
    setProductPrice(){
      var price = 0;
      var agentPrice = 0;
      var secAgentPrice = 0;
      var regionalAgentPrice = 0;
      var provincialAgentPrice = 0;
      if(this.productParam.bondedWarehouse != null){
        price = this.setPrice(this.productParam.bondedWarehouse.price,price);
        agentPrice = this.setPrice(this.productParam.bondedWarehouse.agentPrice,agentPrice);
        secAgentPrice = this.setPrice(this.productParam.bondedWarehouse.secAgentPrice,secAgentPrice);
        regionalAgentPrice = this.setPrice(this.productParam.bondedWarehouse.regionalAgentPrice,regionalAgentPrice);
        provincialAgentPrice = this.setPrice(this.productParam.bondedWarehouse.provincialAgentPrice,provincialAgentPrice);
      }
      if(this.productParam.domesticWarehouse != null){
        price = this.setPrice(this.productParam.domesticWarehouse.price,price);
        agentPrice = this.setPrice(this.productParam.domesticWarehouse.agentPrice,agentPrice);
        secAgentPrice = this.setPrice(this.productParam.domesticWarehouse.secAgentPrice,secAgentPrice);
        regionalAgentPrice = this.setPrice(this.productParam.domesticWarehouse.regionalAgentPrice,regionalAgentPrice);
        provincialAgentPrice = this.setPrice(this.productParam.domesticWarehouse.provincialAgentPrice,provincialAgentPrice);
      }
      if(this.productParam.overseasWarehouse != null){
        price = this.setPrice(this.productParam.overseasWarehouse.price,price);
        agentPrice = this.setPrice(this.productParam.overseasWarehouse.agentPrice,agentPrice);
        secAgentPrice = this.setPrice(this.productParam.overseasWarehouse.secAgentPrice,secAgentPrice);
        regionalAgentPrice = this.setPrice(this.productParam.overseasWarehouse.regionalAgentPrice,regionalAgentPrice);
        provincialAgentPrice = this.setPrice(this.productParam.overseasWarehouse.provincialAgentPrice,provincialAgentPrice);
      }
      this.productParam.price = price;
      this.productParam.agentPrice = agentPrice;
      this.productParam.secAgentPrice = secAgentPrice;
      this.productParam.regionalAgentPrice = regionalAgentPrice;
      this.productParam.provincialAgentPrice = provincialAgentPrice;
    },
    setPrice(objPrice,price){
      console.log("obj::::;",objPrice)
      if(objPrice != null){
        if(parseFloat(objPrice) < price || price === 0){
          console.log("parseFloat(obj.price):",parseFloat(objPrice))
          return parseFloat(objPrice);
        }
      }
      return price;
    },
    finishCommit(isEdit) {
      this.setProductPrice();
      console.log("this.productParam:",this.productParam)
      this.$confirm('是否要提交该产品', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        if(this.productParam.selectedAttrSpecIds != null){
          this.productParam.selectedAttrSpecIds = this.productParam.selectedAttrSpecIds.toString();
        }
        if(this.productParam.selectedAttrParamIds != null){
          this.productParam.selectedAttrParamIds = this.productParam.selectedAttrParamIds.toString();
        }
        console.log("this.productParam2:",this.productParam)
        if(isEdit){
          updateProduct(this.$route.query.id,this.productParam).then(response=>{
            this.$message({
              type: 'success',
              message: '提交成功',
              duration:1000
            });
            this.$router.back();
          });
        }else{
          console.log('createProduct',this.productParam)
          createProduct(this.productParam).then(response=>{
            this.$message({
              type: 'success',
              message: '提交成功',
              duration:1000
            });
            this.$router.back();
          });
        }
      })
    },
    getSysConfigByConfigKeyByIsOpenErp(query){
      getSysConfigByConfigKey(query).then(response => {
          console.log("response:",response)
          if(response.msg != ""){
            console.log("isOpenErp:",response.msg)
            this.isOpenErp = response.msg
            console.log("isOpenErp:",this.isOpenErp)
          }
        }
      );
    },
    getSysConfigByConfigKeyByIsOpenPrice(query){
      getSysConfigByConfigKey(query).then(response => {
          console.log("response:",response)
          if(response.msg != "" && response.msg === "true"){
            this.isOpenPrice = true
          }else{
            this.isOpenPrice = false
          }
        }
      );
    },
    getSysConfigByConfigKeyBySkuCodeInputOrNot(query){
      getSysConfigByConfigKey(query).then(response => {
          console.log("response:",response)
          if(response.msg != ""){
            console.log("skuCodeInputOrNot:",response.msg)
            this.skuCodeInputOrNot = response.msg
            console.log("skuCodeInputOrNot:",this.skuCodeInputOrNot)
          }
        }
      );
    },
    /**
     * 深拷贝
     *  @param source Array/Object  对象/数组
     */
    deepClone(targetObj,source){
      for(let keys in source){ // 遍历目标
        if(source.hasOwnProperty(keys)){
          if(source[keys] && typeof source[keys] === 'object'){ // 如果值是对象，就递归一下
            targetObj[keys] = source[keys].constructor === Array ? [] : {};
            targetObj[keys] = this.deepClone(source[keys]);
          }else{ // 如果不是，就直接赋值
            targetObj[keys] = source[keys];
          }
        }
      }
      return targetObj;
    }
  }
}
</script>
<style scoped>
.form-container {
  width: 1000px;
}
</style>



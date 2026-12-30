<template> 
  <el-card class="form-container" shadow="never" style="margin:20px 0 0 300px">
    <el-steps :active="active" finish-status="success" align-center>
      <el-step title="填写商品信息"></el-step>
      <el-step title="填写商品促销"></el-step>
      <el-step title="填写商品属性"></el-step>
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
    <product-sale-detail
      v-show="showStatus[1]"
      v-model="productParam"
      :is-edit="isEdit"
      @nextStep="nextStep"
      @prevStep="prevStep">
    </product-sale-detail>
    <product-attr-detail
      v-show="showStatus[2]"
      v-model="productParam"
      :is-edit="isEdit"
      @finishCommit="finishCommit"
      @nextStep="nextStep"
      @prevStep="prevStep">
    </product-attr-detail>
<!--    <product-relation-detail-->
<!--      v-show="showStatus[3]"-->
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
import {createProduct,getProduct,updateProduct} from '@/api/shop/productCombin';
import { getSysConfigByConfigKey } from '@/api/system/config'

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
  enPrimeurPrice:0,
  costPrice: 0,
  pic: '',
  warehouseType: 1,
  transFee: 0,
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
  //商品sku库存信息{lowStock: 0, pic: '', price: 0, sale: 0, skuCode: '', spData: '', stock: 0}
  skuStockList: [],
  //保税仓商品sku库存信息{lowStock: 0, pic: '', price: 0, sale: 0, skuCode: '', spData: '', stock: 0}
  skuStockBondedList: [],
  //国内仓商品sku库存信息{lowStock: 0, pic: '', price: 0, sale: 0, skuCode: '', spData: '', stock: 0}
  skuStockDomesticList: [],
  //海外仓商品sku库存信息{lowStock: 0, pic: '', price: 0, sale: 0, skuCode: '', spData: '', stock: 0}
  skuStockOverseasList: [],
  //保税仓基本信息
  bondedWarehouse: [],
  //国内仓基本信息
  domesticWarehouse: [],
  //海外仓基本信息
  overseasWarehouse: [],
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
  publishStatus: 0,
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
  combinProductList: [],
  combinToCombinList: [],
  transportTemplateId: null,
  rateTemplateId: null,
  erpUnitId: null,
  specType:0,
  isCollection:1,
  selectAssociateProductList:[],
};
export default {
  name: 'addProductCombin',
  components: {ProductInfoDetail, ProductSaleDetail, ProductAttrDetail, ProductRelationDetail},
  props: {
    isEdit: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      active: 0,
      productParam: Object.assign({}, defaultProductParam),
      showStatus: [true, false, false, false],
      isOpenErp: null,
      isOpenPrice: false,
    }
  },
  created(){
    if(this.isEdit){
      getProduct(this.$route.query.id).then(response=>{
        this.productParam=response.data;
      });
    }
    this.getSysConfigByConfigKeyByIsOpenErp({"configType":"shop.product.config","configKey":"shop.erp.stock.isOpen"});
    this.getSysConfigByConfigKeyByIsOpenPrice({"configType":"shop.product.config","configKey":"shop.price.adjustment.isOpen"});
  },
  methods: {
    hideAll() {
      for (let i = 0; i < this.showStatus.length; i++) {
        this.showStatus[i] = false;
      }
    },
    prevStep() {
      if (this.active > 0 && this.active < this.showStatus.length) {
        this.active--;
        this.hideAll();
        this.showStatus[this.active] = true;
      }
    },
    nextStep() {
      if (this.active < this.showStatus.length - 1) {
        this.active++;
        this.hideAll();
        this.showStatus[this.active] = true;
      }
    },
    finishCommit(isEdit) {
      console.log(this.productParam)
      this.$confirm('是否要提交该产品', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        if(isEdit){
          updateProduct(this.$route.query.id,this.productParam).then(response=>{
            this.$message({
              type: 'success',
              message: '提交成功',
              duration:1000
            });
            // this.$router.back();
            this.$router.push('/product/product')
          });
        }else{
          createProduct(this.productParam).then(response=>{
            this.$message({
              type: 'success',
              message: '提交成功',
              duration:1000
            });
            // this.$router.push({ path: "/shop/product/addProductCombin" });
            this.$router.push('/product/product')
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
  }
}
</script>
<style scoped>
.form-container {
  width: 840px;
}
</style>



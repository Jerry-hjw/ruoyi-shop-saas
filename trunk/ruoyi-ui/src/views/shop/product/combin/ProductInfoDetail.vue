<template>
  <div style="margin-top: 50px">
    <el-form :model="value" :rules="rules" ref="productInfoForm" label-width="120px" style="width: 600px" size="small">
      <el-form-item label="商品分类：" prop="productCategoryId">
        <el-cascader
          v-if="isShow"
          filterable
          v-model="selectProductCateValue"
          :options="productCateOptions">
        </el-cascader>
      </el-form-item>
      <el-form-item label="商品名称：" prop="name">
        <el-input v-model="value.name"></el-input>
      </el-form-item>
      <el-form-item label="副标题：" prop="subTitle">
        <el-input v-model="value.subTitle"></el-input>
      </el-form-item>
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
      <el-form-item label="商品货号：" prop="productSn">
        <el-input v-model="value.productSn"></el-input>
      </el-form-item>
      <el-form-item label="预计进货价：">
        <el-input-number v-model="value.costPrice" size="large" controls-position="right" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="零售价：" prop="originalPrice" class="item">
        <el-input-number v-model="value.originalPrice" :disabled=isOpenPrice size="large" controls-position="right" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="成本价：" class="item" v-if="isEdit">
        <el-input-number controls-position="right" :disabled=isOpenPrice v-model="value.unitCostPrice" size="large" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="最高进货价：" class="item" v-if="isEdit">
        <el-input-number controls-position="right" :disabled=isOpenPrice v-model="value.maxInPrice" size="large" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="会员价：" prop="price">
        <el-input-number v-model="value.price" :disabled=isOpenPrice size="large" controls-position="right" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="初级加盟价：" prop="agentPrice">
        <el-input-number v-model="value.agentPrice" :disabled=isOpenPrice size="large" controls-position="right" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="高级加盟价：" prop="secAgentPrice">
        <el-input-number v-model="value.secAgentPrice" :disabled=isOpenPrice size="large" controls-position="right" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="区域加盟价：" prop="regionalAgentPrice">
        <el-input-number v-model="value.regionalAgentPrice" :disabled=isOpenPrice size="large" controls-position="right" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="省级加盟价：" prop="provincialAgentPrice">
        <el-input-number v-model="value.provincialAgentPrice" :disabled=isOpenPrice size="large" controls-position="right" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="商品库存：" v-if="isOpenErp != 'true'">
        <el-input v-model="value.stock"></el-input>
      </el-form-item>
<!--      <el-form-item label="商品库存：" v-if="isOpenErp == 'true' && isEdit">-->
<!--        <el-input v-model="value.stock" disabled></el-input>-->
<!--      </el-form-item>-->
      <el-form-item label="库存预警值：">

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
      <el-form-item label="仓库类型：">
        <el-radio-group v-model="value.warehouseType" :disabled="isEdit">
          <el-radio
            v-for="dict in warehouseTypeOptions"
            :key="parseInt(dict.dictValue)"
            :label="parseInt(dict.dictValue)"
            @change="checkWarehouseType"
          >{{dict.dictLabel}}</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="包邮：" v-show="value.warehouseType != 2 && value.warehouseType != 1 ">
        <el-switch
          v-model="value.transFee"
          :active-value="1"
          :inactive-value="0"
          @change="watchTransFee"
        >
        </el-switch>
      </el-form-item>
      <el-form-item
        label="运费模板："
        v-show="value.transFee === 1 && value.warehouseType != 2 && value.warehouseType != 1 "
      >
        <el-select
          v-model="value.transportTemplateId"
          filterable
          placeholder="请选择运费模板">
          <el-option
            v-for="item in transportTemplateList"
            :key="item.id"
            :label="item.name"
            :value="item.id">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="税率模板：" prop="rateTemplateId" v-show="value.warehouseType != 2">
        <el-select
          v-model="value.rateTemplateId"
          filterable
          placeholder="请选择税率模板">
          <el-option
            v-for="item in rateTemplateList"
            :key="item.id"
            :label="item.name"
            :value="item.id">
          </el-option>
        </el-select>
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


export default {
  name: "ProductInfoDetail",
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
    return {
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
        price: [{required: true, message: '请输入会员价', trigger: 'blur'}],
        agentPrice: [{required: true, message: '请输入初级加盟价', trigger: 'blur'}],
        secAgentPrice: [{required: true, message: '请输入高级加盟价', trigger: 'blur'}],
        regionalAgentPrice: [{required: true, message: '请输入区域加盟价', trigger: 'blur'}],
        provincialAgentPrice: [{required: true, message: '请输入省级加盟价', trigger: 'blur'}],
        originalPrice: [{required: true, message: '请输入零售价', trigger: 'blur'}],
      },
      transportTemplateList:[],
      rateTemplateList:[],
      erpUnitList:[],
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
    this.getRateTemplateList();
  },
  computed:{
    //商品的编号
    productId(){
      return this.value.id;
    }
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
      }
      this.hasEditCreated=true;
      this.isShow = false;
      setTimeout(() => {
        this.isShow = true;
      }, 100);
    },
    getProductCateList() {
      fetchListWithChildren().then(response => {
        let list = response.data;
        this.productCateOptions = [];
        for (let i = 0; i < list.length; i++) {
          let children = [];
          if (list[i].children != null && list[i].children.length > 0) {
            for (let j = 0; j < list[i].children.length; j++) {
              children.push({label: list[i].children[j].name, value: list[i].children[j].id});
            }
          }
          this.productCateOptions.push({label: list[i].name, value: list[i].id, children: children});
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
    getRateTemplateList() {
      listAllRateTemplate().then(response => {
        this.rateTemplateList = response.data;
        console.log("rateTemplateList::::::::::::",response)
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
    }
  }
}
</script>

<style scoped>
.item /deep/ .el-form-item__label{
  text-decoration:line-through
}
</style>

<template>
  <div style="margin-top: 50px">
    <el-form :model="value" ref="productAttrForm" :rules="rules" label-width="120px" style="width: 720px" size="small">
      <template v-if="isEdit">
        <el-form-item label="属性类型：" :rules="{type: 'array', required: true, message: '请选择属性类型', trigger: 'blur' }">
          <el-select v-model="value.productAttributeCategoryId" filterable
                     placeholder="请选择属性类型"
                     @change="handleProductAttrChange" disabled>
            <el-option
              v-for="item in productAttributeCategoryOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
      </template>
      <template v-else>
        <el-form-item label="属性类型：" :rules="{type: 'array', required: true, message: '请选择属性类型', trigger: 'blur' }">
          <el-select v-model="value.productAttributeCategoryId" filterable
                     placeholder="请选择属性类型"
                     :disabled="alcoholStatus==1"
                     @change="handleProductAttrChange">
            <el-option
              v-for="item in productAttributeCategoryOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
      </template>

      <el-form-item label="参数选择：" :required="true">
        <el-checkbox-group v-model="selectedAttrParamIdsArr" size="medium">
          <el-checkbox v-for="(item, index) in selectProductParamCate" :key="index" :label="item.id" :disabled="value.alcoholStatus == '1' && (item.name == '年份' ||item.name == '容量')"
          >{{item.name}}</el-checkbox>
        </el-checkbox-group>
      </el-form-item>
      <el-form-item label="商品参数：">
        <el-card shadow="never" class="cardBg">
          <div v-for="(item,index) in selectProductParam" :key="index" :class="{littleMarginTop:index!==0}">
            <div class="paramInputLabel">{{item.name}}:</div>
            <el-select v-if="item.inputType===1" class="paramInput" v-model="selectProductParam[index].value" @change="changeProductTitle" :placeholder="'请选择'+item.name" filterable>
              <!-- <el-option
                v-for="item in getParamInputList(item.inputList)"
                :key="item"
                :label="item"
                :value="item">
              </el-option> -->
              <el-option
                v-for="(item2,index) in getParamInputList(item.inputList)"
                :key="index"
                :label="item2"
                :value="item2">
              </el-option>
            </el-select>
            <el-input v-else class="paramInput" @input="changeProductTitle" v-model="selectProductParam[index].value"></el-input>
          </div>
        </el-card>
      </el-form-item>
      <!-- v-if="value.alcoholStatus == '1'" -->
      <el-form-item label="生产酒庄：" v-if="value.alcoholStatus == '1'"  :rules="{ required: true, message: '请选择生产酒庄', trigger: 'blur' }">
        <el-select
          v-model="codeOriginWineryId"
          @change="handleCodeOriginWineryChange"
          filterable
          placeholder="请选择生产酒庄">
          <el-option
            @click.native="changeProductTitle"
            v-for="item in codeOriginWineryOptions"
            :key="item.id"
            :label="item.name+'-'+item.code"
            :value="item.id">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="自定义编码：" v-if="codeOriginWineryLevel === 1 && value.alcoholStatus == 1" :rules="{ required: true, message: '请输入自定义编码', trigger: 'blur' }">
        <el-input v-model="codeOriginWineryCode" @input="changeProductTitle" placeholder="请輸入2位数字或英文自定义代号"></el-input>
      </el-form-item>
      <el-form-item label="自定义编码：" v-if="codeOriginWineryLevel === 2 && value.alcoholStatus == 1 " :rules="{ required: true, message: '请选择自定义编码', trigger: 'blur' }">
        <el-select
          v-model="codeOriginWineryCode"
          filterable
          @change="handleCodeOriginWineryCodeChange"
          placeholder="请选择自定义编码">
          <el-option
            @click.native="changeProductTitle"
            v-for="item in codeOriginWineryCoptions"
            :key="item.code"
            :label="item.name+'-'+item.code"
            :value="item.code">
          </el-option>
        </el-select>
      </el-form-item>

      <el-form-item label="商品名称："   :rules="{ required: true, message: '请输入商品名称', trigger: 'blur' }">
        <el-input v-model="value.name" @change="changeTitle" placeholder="请输入商品名称"></el-input>
      </el-form-item>
      <el-form-item label="副标题："  :rules="{ required: true, message: '请输入商品副标题', trigger: 'blur' }">
        <el-input v-model="value.subTitle" @change="changeSubTitle" placeholder="请输入商品副标题"></el-input>
      </el-form-item>

<!--      <el-form-item label="商品相册：" prop="pic">-->
<!--        <multi-upload v-model="selectProductPics"></multi-upload>-->
<!--        <el-input v-model="value.pic" style="display: none"></el-input>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="单品：" :required="true">-->
<!--        <single-product-select :value="value" v-on:combinProductModel = 'onCombinProduct' v-if="value.name!=''">-->
<!--        </single-product-select>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="商品详情：">-->
<!--        <el-tabs v-model="activeHtmlName" type="card">-->
<!--          <el-tab-pane label="电脑端详情" name="pc">-->
<!--            <tinymce :width="595" :height="300" v-model="value.detailHtml"></tinymce>-->
<!--          </el-tab-pane>-->
<!--          <el-tab-pane label="移动端详情" name="mobile">-->
<!--            <tinymce :width="595" :height="300" v-model="value.detailMobileHtml"></tinymce>-->
<!--          </el-tab-pane>-->
<!--        </el-tabs>-->
<!--      </el-form-item>-->
      <el-form-item style="text-align: center">
        <el-button size="medium" @click="handlePrev">上一步</el-button>
<!--        <el-button type="primary" size="medium" @click="handleNext('productAttrForm')">下一步，填写商品关联</el-button>-->
        <el-button type="primary" size="medium" @click="handleNext('productAttrForm')" v-preventReClick>完成</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
import {fetchList as fetchProductAttrCateList} from '@/api/shop/productAttrCate'
import {
  fetchList as fetchProductAttrList,
  getSpecAndParamList,
  getSpecAndParamListByCid
} from '@/api/shop/productAttr'
import SingleUpload from '@/components/Shop/Upload/singleUpload'
import MultiUpload from '@/components/Shop/Upload/multiUpload'
import Tinymce from '@/components/Shop/Tinymce'
import SingleProductSelect from '@/views/shop/product/combinRemovable/singleProductSelect'
import Template from '@/views/shop/template/index'
import { fetchCodeOriginWineryListAll, fetchCodeOriginWineryTreeList } from '@/api/shop/codeOriginWinery'
import { listNoSpecByPid } from '@/api/shop/skuStock'

export default {
  name: "ProductAttrDetail",
  components: { Template, SingleUpload, MultiUpload, SingleProductSelect,Tinymce},
  props: {
    value: Object,
    isEdit: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      //编辑模式时是否初始化成功
      hasEditCreated:false,
      //商品属性分类下拉选项
      productAttributeCategoryOptions: [],
      //选中的商品属性
      selectProductAttr: [],
      //选中的商品参数
      selectProductParam: [],
      //全部的商品参数
      selectProductParamCate: [],
      selectedAttrParamIdsArr:[],
      //选中的商品属性图片
      selectProductAttrPics: [],
      //可手动添加的商品属性
      addProductAttrValue: '',
      //商品富文本详情激活类型
      activeHtmlName: 'pc',
      oldProductAttributeCategoryId:null,
      oldSkuValue: [],
      oldProductAttrPics:[],
      combinProductModel:{},
      selectedAttrParamIds:null,
      codeOriginWineryOptions:[],
      codeOriginWineryCoptions:[],
      codeOriginWineryId:null,
      codeOriginWineryCode:null,
      codeOriginWineryLevel:1,
      rules:{
        pic: [{required: true, message: '请添加图片', trigger: 'blur'}],
        price: [{required: true, message: '请输入会员价', trigger: 'blur'}],
        agentPrice: [{required: true, message: '请输入初级加盟价', trigger: 'blur'}],
        secAgentPrice: [{required: true, message: '请输入高级加盟价', trigger: 'blur'}],
        regionalAgentPrice: [{required: true, message: '请输入区域加盟价', trigger: 'blur'}],
        provincialAgentPrice: [{required: true, message: '请输入省级加盟价', trigger: 'blur'}],
        originalPrice: [{required: true, message: '请输入零售价', trigger: 'blur'}],
      }

    }
  },
  computed: {
    //是否有商品属性图片
    hasAttrPic() {
      if (this.selectProductAttrPics.length < 1) {
        return false;
      }
      return true;
    },
    //商品的编号
    productId(){
      return this.value.id;
    },
    productAttributeCategoryId(){
      return this.value.productAttributeCategoryId;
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
    alcoholStatus(){
      return this.value.alcoholStatus;
    },
  },
  created() {
    this.getProductAttrCateList();
    this.getCodeOriginWineryList();
  },
  watch: {
    productId:function (newValue) {
      if(!this.isEdit)return;
      if(this.hasEditCreated)return;
      if(newValue===undefined||newValue==null||newValue===0)return;
      this.handleEditCreated();
      this.initEditCodeOriginWinery();
    },
    productAttributeCategoryId: function(newValue) {
      if (newValue === undefined || newValue == null || newValue === 0)
        return;
      this.selectProductParam = [];
      this.value.selectedAttrParamIds = null;
      if(!this.isEdit){
        this.selectedAttrParamIdsArr = [];
      }
      this.getProductAttrListCate(this.value.productAttributeCategoryId);
    },
    selectedAttrParamIds:function (newValue) {
      if(newValue == null || !newValue || newValue == ''){
        return ;
      }
      this.getProductAttrList(newValue);
      console.log("this.value.selectedAttrParamIds:",newValue)
    },
    selectedAttrParamIdsArr:function (newValue) {
      if(newValue == null || !newValue || newValue.length == 0){
        this.selectProductParam = [];
        return ;
      }
      this.selectedAttrParamIds = newValue;
    },
    alcoholStatus: function(newValue) {
      if(newValue == 1){
        for(let obj of this.productAttributeCategoryOptions){
          if(obj.label == "酒类"){
            this.value.productAttributeCategoryId = obj.value;
            this.getProductAttrList(this.value.productAttributeCategoryId);
          }
        }
      }
    },
  },
  methods: {
    handleEditCreated() {
      //根据商品属性分类id获取属性和参数
      if(this.value.productAttributeCategoryId!=null){
        this.handleProductAttrChange(this.value.productAttributeCategoryId);
      }
      this.hasEditCreated=true;
    },
    getProductAttrCateList() {
      let param = {pageNum: 1, pageSize: 100};
      fetchProductAttrCateList(param).then(response => {
        this.productAttributeCategoryOptions = [];
        let list = response.rows;
        for (let i = 0; i < list.length; i++) {
          this.productAttributeCategoryOptions.push({label: list[i].name, value: list[i].id});
        }
      });
      this.initEditCodeOriginWinery()
    },
    getProductAttrList(ids) {
      if(ids == null){
        return ;
      }
      getSpecAndParamList(ids).then(response => {
        let list = response.data;
        var oldSelectProductParam = this.selectProductParam;
        this.selectProductParam = [];
        for (let i = 0; i < list.length; i++) {
          if(list[i] == null || list[i].id == null){
            continue;
          }
          let value=null;
          if(this.isEdit){
            //编辑模式下获取参数属性
            value= this.getEditParamValue(list[i].id);
          }
          //将已编辑的数据给重新设置到商品参数中
          for(var j = 0;j<oldSelectProductParam.length;j++){
            if(list[i].id == oldSelectProductParam[j].id && oldSelectProductParam[j].value && oldSelectProductParam[j].value != null){
              value = oldSelectProductParam[j].value;
            }
          }
          this.selectProductParam.push({
            id: list[i].id,
            name: list[i].name,
            value: value,
            inputType: list[i].inputType,
            inputList: list[i].inputList
          });
        }
        console.log("value.ids:",ids)
        console.log("value.getSpecAndParamList:",this.selectProductParam)
      });
    },
    getProductAttrListCate(cid) {
      // this.getProductAttrList(cid);
      if(this.oldProductAttributeCategoryId == null){
        this.oldProductAttributeCategoryId = cid
      }
      getSpecAndParamListByCid(cid).then(response => {
        let map = response.data;
        this.selectProductParamCate = [];
        for (let i = 0; i < map.selectProductParam.length; i++) {
          this.selectProductParamCate.push({id: map.selectProductParam[i].id, name: map.selectProductParam[i].name});
          if(map.selectProductParam[i].name == "容量" || map.selectProductParam[i].name == "年份"){
            if(this.selectedAttrParamIdsArr.indexOf(parseInt(map.selectProductParam[i].id)) == -1) {
              this.selectedAttrParamIdsArr.push(parseInt(map.selectProductParam[i].id))
            }
          }
        }
        console.log("map:",map)
        console.log("this.selectProductParamCate:",this.selectProductParamCate)
      });
      var ids = this.value.selectedAttrParamIds;
      if(ids == null || ids == ''){
        return ;
      }
      var a = ids.split(",");
      for(var i=0;i<a.length;i++){
        console.log("aaaa:",a[i])
        this.selectedAttrParamIdsArr.push(parseInt(a[i]))
      }
    },
    //获取设置的可手动添加属性值
    getEditAttrOptions(id) {
      let options = [];
      for (let i = 0; i < this.value.productAttributeValueList.length; i++) {
        let attrValue = this.value.productAttributeValueList[i];
        if (attrValue.productAttributeId === id) {
          let strArr = attrValue.value.split(',');
          for (let j = 0; j < strArr.length; j++) {
            options.push(strArr[j]);
          }
          break;
        }
      }
      return options;
    },
    //获取选中的属性值
    getEditAttrValues(index) {
      let values = new Set();
      if (index === 0) {
        for (let i = 0; i < this.value.skuStockList.length; i++) {
          let sku = this.value.skuStockList[i];
          let spData = JSON.parse(sku.spData);
          if (spData!= null && spData.length>=1) {
            values.add(spData[0].value);
          }
        }
      } else if (index === 1) {
        for (let i = 0; i < this.value.skuStockList.length; i++) {
          let sku = this.value.skuStockList[i];
          let spData = JSON.parse(sku.spData);
          if (spData!= null && spData.length>=2) {
            values.add(spData[1].value);
          }
        }
      } else {
        for (let i = 0; i < this.value.skuStockList.length; i++) {
          let sku = this.value.skuStockList[i];
          let spData = JSON.parse(sku.spData);
          if (spData!= null && spData.length>=3) {
            values.add(spData[2].value);
          }
        }
      }
      return Array.from(values);
    },
    //获取属性的值
    getEditParamValue(id){
      for(let i=0;i<this.value.productAttributeValueList.length;i++){
        if(id===this.value.productAttributeValueList[i].productAttributeId){
          return this.value.productAttributeValueList[i].value;
        }
      }
    },
    handleProductAttrChange(value) {
      this.selectProductParam = [];
      this.selectedAttrParamIds = null;
      this.selectedAttrParamIdsArr = [];
      this.getProductAttrListCate(value);
    },
    getInputListArr(inputList) {
      return inputList.split(',');
    },
    getProductSkuSp(row, index) {
      let spData = JSON.parse(row.spData);
      if(spData!=null&&index<spData.length){
        return spData[index].value;
      }else{
        return null;
      }
    },
    handleSyncProductSkuPrice(){
      this.$confirm('将同步第一个sku的价格到所有sku,是否继续', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        if(this.value.skuStockList!==null&&this.value.skuStockList.length>0){
          let tempSkuList = [];
          tempSkuList = tempSkuList.concat(tempSkuList,this.value.skuStockList);
          let price=this.value.skuStockList[0].price;
          for(let i=0;i<tempSkuList.length;i++){
            tempSkuList[i].price=price;
          }
          this.value.skuStockList=[];
          this.value.skuStockList=this.value.skuStockList.concat(this.value.skuStockList,tempSkuList);
        }
      });
    },
    handleSyncProductSkuStock(){
      this.$confirm('将同步第一个sku的库存到所有sku,是否继续', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        if(this.value.skuStockList!==null&&this.value.skuStockList.length>0){
          let tempSkuList = [];
          tempSkuList = tempSkuList.concat(tempSkuList,this.value.skuStockList);
          let stock=this.value.skuStockList[0].stock;
          let lowStock=this.value.skuStockList[0].lowStock;
          for(let i=0;i<tempSkuList.length;i++){
            tempSkuList[i].stock=stock;
            tempSkuList[i].lowStock=lowStock;
          }
          this.value.skuStockList=[];
          this.value.skuStockList=this.value.skuStockList.concat(this.value.skuStockList,tempSkuList);
        }
      });
    },
    //获取商品相关属性的图片
    getProductSkuPic(name){
      for(let i=0;i<this.value.skuStockList.length;i++){
        let spData = JSON.parse(this.value.skuStockList[i].spData);
        if(name===spData[0].value){
          return this.value.skuStockList[i].pic;
        }
      }
      return null;
    },
    //合并商品属性
    mergeProductAttrValue() {
      this.value.productAttributeValueList = [];
      for (let i = 0; i < this.selectProductAttr.length; i++) {
        let attr = this.selectProductAttr[i];
        if (attr.handAddStatus === 1 && attr.options != null && attr.options.length > 0) {
          this.value.productAttributeValueList.push({
            productAttributeId: attr.id,
            value: this.getOptionStr(attr.options),
            warehouseType:this.value.warehouseType
          });
        }
      }
      for (let i = 0; i < this.selectProductParam.length; i++) {
        let param = this.selectProductParam[i];
        this.value.productAttributeValueList.push({
          productAttributeId: param.id,
          value: param.value,
          warehouseType:this.value.warehouseType
        });
      }
    },
    //合并商品属性图片
    mergeProductAttrPics() {
      for (let i = 0; i < this.selectProductAttrPics.length; i++) {
        for (let j = 0; j < this.value.skuStockList.length; j++) {
          let spData = JSON.parse(this.value.skuStockList[j].spData);
          if (spData[0].value === this.selectProductAttrPics[i].name) {
            this.value.skuStockList[j].pic = this.selectProductAttrPics[i].pic;
          }
        }
      }
    },
    getOptionStr(arr) {
      let str = '';
      for (let i = 0; i < arr.length; i++) {
        str += arr[i];
        if (i != arr.length - 1) {
          str += ',';
        }
      }
      return str;
    },
    handleRemoveProductSku(index, row) {
      let list = this.value.skuStockList;
      if (list.length === 1) {
        list.pop();
      } else {
        list.splice(index, 1);
      }
    },
    getParamInputList(inputList) {
      return inputList.split(',');
    },
    handlePrev() {
      this.value.codeOriginWineryId = this.codeOriginWineryId;
      this.value.codeOriginWineryCode = this.codeOriginWineryCode;
      this.$emit('prevStep')
    },
    handleNext(formName) {
      if((this.selectedAttrParamIdsArr == null || this.selectedAttrParamIdsArr.length < 1) && !this.isEdit){
        this.$message({
          type: 'warning',
          message: "请选择商品参数"
        });
        return ;
      }
      if(this.value.alcoholStatus == '1'){
        if(this.codeOriginWineryCode == null){
          this.$message({
            type: 'warning',
            message: "请输入或选择自定义编码"
          });
          return ;
        }
        if(this.codeOriginWineryCode.length > 2 ){
          this.$message({
            type: 'warning',
            message: "自定义编码最多两位字符"
          });
          return ;
        }
        var reg =  /^\d+$|^\d+[.]?\d+$/;
        if(!this.codeOriginWineryCode.match(reg)){
          this.$message({
            type: 'warning',
            message: "自定义编码只能输入数字"
          });
          return ;
        }
        this.value.codeOriginWineryId = this.codeOriginWineryId;
        this.value.codeOriginWineryCode = this.codeOriginWineryCode;
        console.log("codeOriginWineryId:::::::",this.codeOriginWineryId)

        for (let i = 0; i < this.selectProductParam.length; i++) {
          if (this.selectProductParam[i].name == "年份" || this.selectProductParam[i].name == "容量") {
            if (!this.selectProductParam[i].value || this.selectProductParam[i].value == null) {
              this.$message({
                message: this.selectProductParam[i].name + '不能为空',
                type: 'warning'
              });
              return false;
            }
          }
        }
      }
      this.$refs[formName].validate((valid) => {
        if (valid) {
          if(this.selectedAttrParamIds != null){
            this.value.selectedAttrParamIds = this.selectedAttrParamIds.toString();
          }
          this.mergeProductAttrValue();
          this.mergeProductAttrPics();
          // this.$emit('nextStep')
          this.$emit('finishCommit',this.isEdit);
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
    handleFinishCommit(){
      this.mergeProductAttrValue();
      this.mergeProductAttrPics();
      console.log("this.value.combinProduct:",this.value.combinProductList)
      this.$emit('finishCommit',this.isEdit);
    },
    getCodeOriginWineryList() {
      fetchCodeOriginWineryTreeList().then(response => {
        this.codeOriginWineryOptions = response.data;
        console.log("fetchCodeOriginWineryTreeList::::::::::::",response)
        this.initEditCodeOriginWinery()
      });
    },
    handleCodeOriginWineryChange(val) {
      for (let i = 0; i < this.codeOriginWineryOptions.length; i++) {
        if (this.codeOriginWineryOptions[i].id === val) {
          var obj = this.codeOriginWineryOptions[i];
          this.codeOriginWineryId = val;
          if(obj.shopCodeOriginWineryModelList != null && obj.shopCodeOriginWineryModelList.length>0){
            this.codeOriginWineryLevel = 2;
            this.codeOriginWineryCoptions = obj.shopCodeOriginWineryModelList;
            this.codeOriginWineryCode = null;
          }else{
            this.codeOriginWineryCode = val;
            this.codeOriginWineryLevel = 1;
            this.codeOriginWineryCode = null;
          }
          break;
        }
      }
      console.log("codeOriginWineryId:::",this.codeOriginWineryId)
    },

    handleCodeOriginWineryCodeChange(val) {
      this.codeOriginWineryCode = val
    },

    initEditCodeOriginWinery(){
      var codeOriginWineryId = this.value.codeOriginWineryId;
      fetchCodeOriginWineryListAll().then(response => {
        var codeOriginWineryOptions = response.data;
        console.log("fetchCodeOriginWineryListAll::::::::::::",response)
        for (let i = 0; i < codeOriginWineryOptions.length; i++) {
          if (codeOriginWineryOptions[i].id === codeOriginWineryId) {
            this.handleCodeOriginWineryChange(codeOriginWineryId);
            break;
          }
        }
        this.codeOriginWineryId = codeOriginWineryId;
        this.codeOriginWineryCode = this.value.codeOriginWineryCode

      });
    },

    changeProductTitle() {
        // 商品名称
          let countStr = '', prodParam = '',chateauChineseName = '',chateauEnglishName = '',codeName = '';
          // （x支整箱装）
          countStr = "【"+this.value.combinProductList[0].count+"支整箱装】"
          // 商品参数
          if(this.selectProductParam && this.selectProductParam.length != 0) {
            /* this.selectProductParam.forEach((item,index) => {
              prodParam += item.value + '\xA0\xA0'
            }) */
            this.selectProductParam[0].value = this.selectProductParam[0].value ? this.selectProductParam[0].value : ''
            this.selectProductParam[1].value = this.selectProductParam[1].value ? this.selectProductParam[1].value : ''
            prodParam = this.selectProductParam[1].value + ' ' + this.selectProductParam[0].value + ' '
          }else{
            const [ param1, param2 ] = this.value.productAttributeValueList
            param1.value = param1.value ? param1.value : ''
            param2.value = param2.value ? param2.value : ''
            prodParam = `${param1.value}  ${param2.value}`
          }

          // 酒庄中文名称
          const chateauObj = this.codeOriginWineryOptions.filter(v => v.id == this.codeOriginWineryId)[0]
          chateauChineseName = chateauObj && chateauObj.name ? chateauObj.name : ''
          // 英文名称
          chateauEnglishName = chateauObj && chateauObj.englishName ? chateauObj.englishName : ''
          // 自定义编码
      if (this.codeOriginWineryCode) {
        if(this.codeOriginWineryLevel == 2){
          const codeObj = this.codeOriginWineryCoptions.filter(v => v.code === this.codeOriginWineryCode)[0];
          codeName = codeObj && codeObj.name ?  codeObj.name : '';
        }
      }

          //code = code ? code : '';
          // 自定义编码名称
          /*const codeObj = this.codeOriginWineryCoptions.filter(v => v.code === this.codeOriginWineryCode)[0]
          console.log('codeObj',codeObj)
          codeName = codeObj && codeObj.name ?  codeObj.name : '';*/

          /* const productTitle = `${countStr}${chateauChineseName} ${codeName} ${chateauEnglishName ? chateauEnglishName + ' ' : ''}${prodParam}`
          const productSubTitle = `${countStr}${chateauChineseName} ${codeName} ${chateauEnglishName ? chateauEnglishName + ' ' : ''}${prodParam}` */
          const productTitle = countStr+' '+chateauChineseName+' '+codeName+' '+chateauEnglishName+' '+prodParam
          const productSubTitle = countStr+' '+chateauChineseName+' '+codeName+' '+chateauEnglishName+' '+prodParam

          this.value.name = productTitle;
          this.value.subTitle = productSubTitle
    },
    // 名称修改内容
    changeTitle(val) {
      this.value.name = val
    },
    // 副标题修改内容
    changeSubTitle(val) {
      this.value.subTitle = val
    },
  }
}
</script>

<style scoped>
.littleMarginLeft {
  margin-left: 10px;
}

.littleMarginTop {
  margin-top: 10px;
}

.paramInput {
  width: 250px;
}

.paramInputLabel {
  display: inline-block;
  width: 100px;
  text-align: right;
  padding-right: 10px
}

.cardBg {
  background: #F8F9FC;
}
</style>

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
          <el-checkbox v-for="(item, index) in selectProductParamCate" :key="index" :label="item.id"
          >{{item.name}}</el-checkbox>
        </el-checkbox-group>
      </el-form-item>
      <el-form-item label="商品参数：">
        <el-card shadow="never" class="cardBg">
          <div v-for="(item,index) in selectProductParam" :class="{littleMarginTop:index!==0}">
            <div class="paramInputLabel">{{item.name}}:</div>
            <el-select v-if="item.inputType===1" class="paramInput" v-model="selectProductParam[index].value" filterable>
              <el-option
                v-for="item in getParamInputList(item.inputList)"
                :key="item"
                :label="item"
                :value="item">
              </el-option>
            </el-select>
            <el-input v-else class="paramInput" v-model="selectProductParam[index].value"></el-input>
          </div>
        </el-card>
      </el-form-item>
      <el-form-item label="商品相册：" prop="pic">
        <multi-upload v-model="selectProductPics"></multi-upload>
        <el-input v-model="value.pic" style="display: none"></el-input>
      </el-form-item>
      <el-form-item label="单品：" :required="true">
        <single-product-select :value="value" v-on:combinProductModel = 'onCombinProduct' v-if="value.name!=''">
        </single-product-select>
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
import SingleProductSelect from '@/views/shop/product/combin/singleProductSelect'
import Template from '@/views/shop/template/index'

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
      rules:{
        pic: [{required: true, message: '请添加图片', trigger: 'blur'}],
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
    }
  },
  created() {
    this.getProductAttrCateList();
  },
  watch: {
    productId:function (newValue) {
      if(!this.isEdit)return;
      if(this.hasEditCreated)return;
      if(newValue===undefined||newValue==null||newValue===0)return;
      this.handleEditCreated();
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
        return ;
      }
      this.selectedAttrParamIds = newValue;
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
    handleAddProductAttrValue(idx) {
      let options = this.selectProductAttr[idx].options;
      if (this.addProductAttrValue == null || this.addProductAttrValue == '') {
        this.$message({
          message: '属性值不能为空',
          type: 'warning',
          duration: 1000
        });
        return
      }
      if (options.indexOf(this.addProductAttrValue) !== -1) {
        this.$message({
          message: '属性值不能重复',
          type: 'warning',
          duration: 1000
        });
        return;
      }
      this.selectProductAttr[idx].options.push(this.addProductAttrValue);
      this.addProductAttrValue = null;
    },
    handleRemoveProductAttrValue(idx, index,item) {
      this.selectProductAttr[idx].options.splice(index, 1);
      var obj = this.selectProductAttr[idx];
      for(var i = 0;i < obj.values.length;i++){
        if(item === obj.values[i]){
          obj.values.splice(i, 1);
        }
      }
      // this.selectProductAttr[idx].value.splice(index, 1);
    },
    getProductSkuSp(row, index) {
      let spData = JSON.parse(row.spData);
      if(spData!=null&&index<spData.length){
        return spData[index].value;
      }else{
        return null;
      }
    },
    handleRefreshProductSkuList() {
      this.$confirm('刷新列表将导致sku信息重新生成，是否要刷新', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.refreshProductAttrPics();
        this.refreshProductSkuList();
      });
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
    refreshProductSkuList() {
      //将旧规格保存在oldSkuValue
      this.oldSkuValue = this.value.skuStockList;
      this.value.skuStockList = [];
      let skuList = this.value.skuStockList;
      //只有一个属性时
      if (this.selectProductAttr.length === 1) {
        let attr = this.selectProductAttr[0];
        for (let i = 0; i < attr.values.length; i++) {
          skuList.push({
            spData: JSON.stringify([{key:attr.name,value:attr.values[i]}])
          });
        }
      } else if (this.selectProductAttr.length === 2) {
        let attr0 = this.selectProductAttr[0];
        let attr1 = this.selectProductAttr[1];
        for (let i = 0; i < attr0.values.length; i++) {
          if (attr1.values.length === 0) {
            skuList.push({
              spData: JSON.stringify([{key:attr0.name,value:attr0.values[i]}])
            });
            continue;
          }
          for (let j = 0; j < attr1.values.length; j++) {
            let spData = [];
            spData.push({key:attr0.name,value:attr0.values[i]});
            spData.push({key:attr1.name,value:attr1.values[j]});
            skuList.push({
              spData: JSON.stringify(spData)
            });
          }
        }
      } else {
        let attr0 = this.selectProductAttr[0];
        let attr1 = this.selectProductAttr[1];
        let attr2 = this.selectProductAttr[2];
        for (let i = 0; i < attr0.values.length; i++) {
          if (attr1.values.length === 0) {
            skuList.push({
              spData: JSON.stringify([{key:attr0.name,value:attr0.values[i]}])
            });
            continue;
          }
          for (let j = 0; j < attr1.values.length; j++) {
            if (attr2.values.length === 0) {
              let spData = [];
              spData.push({key:attr0.name,value:attr0.values[i]});
              spData.push({key:attr1.name,value:attr1.values[j]});
              skuList.push({
                spData: JSON.stringify(spData)
              });
              continue;
            }
            for (let k = 0; k < attr2.values.length; k++) {
              let spData = [];
              spData.push({key:attr0.name,value:attr0.values[i]});
              spData.push({key:attr1.name,value:attr1.values[j]});
              spData.push({key:attr2.name,value:attr2.values[k]});
              skuList.push({
                spData: JSON.stringify(spData)
              });
            }
          }
        }
      }
      //将之前已选中规格与新选中规格做对比，如果他们之间的规格相等则，将旧规格的属性对象赋值给新规格
      for(var i = 0;i < skuList.length;i++){
        for(var j = 0;j < this.oldSkuValue.length;j++){
          if(skuList[i].spData === this.oldSkuValue[j].spData){
            skuList[i] = this.oldSkuValue[j];
          }
        }
      }
    },
    refreshProductAttrPics() {
      //将旧规格图片保存在oldProductAttrPics
      this.oldProductAttrPics = this.selectProductAttrPics;
      this.selectProductAttrPics = [];
      if (this.selectProductAttr.length >= 1) {
        let values = this.selectProductAttr[0].values;
        for (let i = 0; i < values.length; i++) {
          let pic=null;
          if(this.isEdit){
            //编辑状态下获取图片
            pic=this.getProductSkuPic(values[i]);
          }
          this.selectProductAttrPics.push({name: values[i], pic: pic})
          console.log("this.selectProductAttr:",this.selectProductAttr);
          console.log("this.selectProductAttrPics:",this.selectProductAttrPics);
        }
      }
      //将之前已选中规格与新选中规格做对比，如果他们之间的规格相等则，将旧规格的属性对象赋值给新规格
      for(var i = 0;i < this.selectProductAttrPics.length;i++){
        for(var j = 0;j < this.oldProductAttrPics.length;j++){
          if(this.selectProductAttrPics[i].name === this.oldProductAttrPics[j].name){
            this.selectProductAttrPics[i] = this.oldProductAttrPics[j];
          }
        }
      }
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
      if(this.combinProductModel == null || this.combinProductModel.combinProduct == null ||  this.combinProductModel.combinProduct.length === 0){
        this.$message({
          type: 'warning',
          message: "请添加单品"
        });
        return ;
      }
      if(this.value.pic == null){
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
      this.mergeCombinProduct();
      this.mergeProductAttrValue();
      this.mergeProductAttrPics();
      console.log("this.value.combinProduct:",this.value.combinProductList)
      this.$emit('finishCommit',this.isEdit);
    },
    onCombinProduct(data){
      console.log("onCombinProduct:",data)
      this.combinProductModel = data;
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

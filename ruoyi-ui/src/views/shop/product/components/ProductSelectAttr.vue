<template>
  <div style="margin-top: 50px">
    <el-form :model="value" ref="productSaleForm" label-width="120px" style="width: 600px" size="small">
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
<!--      <el-form-item label="商品参数：" prop="selectedAttrParamIds" :rules="{ required: true, message: '请选择商品参数', trigger: 'blur' }">-->
<!--        <el-checkbox-group v-model="selectedAttrParamIds" size="medium">-->
<!--          <el-checkbox v-for="(item, index) in selectProductParam" :key="index" :label="item.id"-->
<!--          >{{item.name}}</el-checkbox>-->
<!--        </el-checkbox-group>-->
<!--      </el-form-item>-->
      <el-form-item label="开启多规格：">
        <el-switch
          v-model="value.specType"
          :active-value="1"
          :inactive-value="0">
        </el-switch>
      </el-form-item>
      <el-form-item label="商品规格：" prop="selectedAttrSpecIds" :rules="{ required: true, message: '请选择商品规格', trigger: 'blur' }" v-if="value.specType === 1">
        <el-checkbox-group v-model="selectedAttrSpecIds" size="medium">
          <el-checkbox v-for="(item, index) in selectProductAttr" :key="index" :label="item.id"
                       >{{item.name}}</el-checkbox>
        </el-checkbox-group>
      </el-form-item>
      <el-form-item style="text-align: center">
        <el-button size="medium" @click="handlePrev">上一步</el-button>
        <el-button type="primary" size="medium" @click="handleNext">下一步</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
  import { getSpecAndParamListByCid } from '@/api/shop/productAttr'
  import { fetchList as fetchProductAttrCateList } from '@/api/shop/productAttrCate'

  export default {
    name: "ProductSelectAttr",
    props: {
      value: Object,
      isEdit: {
        type: Boolean,
        default: false
      }
    },
    data() {
      return {
        //商品属性分类下拉选项
        productAttributeCategoryOptions: [],
        selectedAttrSpecIds:[],
        selectedAttrParamIds:[],
        //选中的商品属性
        selectProductAttr: [],
        //选中的商品参数
        selectProductParam: [],
      }
    },
    created() {
      this.getProductAttrCateList()
      if (this.isEdit) {
        // this.handleEditCreated();
      } else {

      }
    },
    computed: {
      productId(){
        return this.value.id;
      },
      alcoholStatus(){
        return this.value.alcoholStatus;
      },
    },
    watch: {
      productId: function(newValue) {
        if (!this.isEdit) return;
        // if (this.hasEditCreated) return;
        if (newValue === undefined || newValue == null || newValue === 0)
          return;
        this.handleEditCreated();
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
      handleEditCreated(){
        this.getProductAttrList(this.value.productAttributeCategoryId);
        var a = this.value.selectedAttrParamIds.split(",");
        for(var i=0;i<a.length;i++){
          console.log("a:",a[i])
          this.selectedAttrParamIds.push(parseInt(a[i]))
        }
      },
      handleProductAttrChange(value) {
        this.selectedAttrSpecIds = [];
        this.selectedAttrParamIds = [];
        this.getProductAttrList(value);
      },
      getProductAttrList(cid) {
        if(this.oldProductAttributeCategoryId == null){
          this.oldProductAttributeCategoryId = cid
        }
        getSpecAndParamListByCid(cid).then(response => {
          let map = response.data;
          this.selectProductAttr = [];
          this.selectProductParam = [];
          for (let i = 0; i < map.selectProductAttr.length; i++) {
            this.selectProductAttr.push({id: map.selectProductAttr[i].id, name: map.selectProductAttr[i].name});
          }
          for (let i = 0; i < map.selectProductParam.length; i++) {
            this.selectProductParam.push({id: map.selectProductParam[i].id, name: map.selectProductParam[i].name});
          }
          console.log("map:",map)
          console.log("selectProductAttr:",this.selectProductAttr)
          console.log("this.selectProductParam:",this.selectProductParam)
        });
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
      handlePrev() {
        this.$emit('prevStep')
      },
      handleNext() {
        if(this.value.productAttributeCategoryId == null){
          this.$message({
            message: '请选择属性类型',
            type: 'error',
            duration:1000
          });
          return ;
        }
        if(this.value.specType === 1 && this.selectedAttrSpecIds.length == 0){
          this.$message({
            message: '请选择商品规格',
            type: 'error',
            duration:1000
          });
          return ;
        }
        // if(this.selectedAttrParamIds.length == 0){
        //   this.$message({
        //     message: '请选择商品参数',
        //     type: 'error',
        //     duration:1000
        //   });
        //   return ;
        // }
        this.value.selectedAttrSpecIds = this.selectedAttrSpecIds;
        // this.value.selectedAttrParamIds = this.selectedAttrParamIds;
        this.$emit('nextStep')

      }
    }
  }
</script>

<style scoped>
  .littleMargin {
    margin-top: 10px;
  }
</style>

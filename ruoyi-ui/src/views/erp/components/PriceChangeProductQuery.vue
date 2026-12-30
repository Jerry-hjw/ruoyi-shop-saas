<template> 
  <div>
    <el-card class="filter-container" shadow="never">
      <div>
        <i class="el-icon-search"></i>
        <span>筛选搜索</span>
        <el-button
          style="float:right"
          type="primary"
          @click="handleSelectSearch()"
          size="small">
          查询搜索
        </el-button>
        <el-button
          style="float:right;margin-right: 15px"
          @click="handleResetSearch()"
          size="small">
          重置
        </el-button>
      </div>
      <div style="margin-top: 15px">
        <el-form :inline="true" :model="listQuery" size="small" label-width="140px">
          <el-form-item label="商品编号：">
            <el-input
              @blur="cleanValue(listQuery.id)"
              v-model="listQuery.id" class="input-width" placeholder="请输入商品编号"></el-input>
          </el-form-item>
          <el-form-item label="商品名称：">
            <el-input
              v-model="listQuery.keyword" class="input-width" placeholder="请输入商品名称"></el-input>
          </el-form-item>
          <el-form-item label="商品货号：">
            <el-input
              v-model="listQuery.productSn" class="input-width" placeholder="请输入商品货号"></el-input>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
    <div class="table-container">
      <el-table :data="list" max-heigth="700"
                @selection-change="handleDialogSelectionChange" border ref="tb">
        <!--        <el-table-column type="selection" width="60" align="center"></el-table-column>-->
        <el-table-column label="商品编号" width="80px" align="center">
          <template slot-scope="scope">{{ scope.row.productId }}</template>
        </el-table-column>
        <el-table-column label="商品货号" width="140px" align="center">
          <template slot-scope="scope">{{ scope.row.productSn }}</template>
        </el-table-column>
        <el-table-column label="商品名称" align="center" width="300">
          <template slot-scope="scope">{{ scope.row.productName }}</template>
        </el-table-column>
        <el-table-column label="规格" prop="skuName" align="center">
          <template slot-scope="scope">{{ scope.row.skuName }}</template>
        </el-table-column>
        <!-- <el-table-column label="单位" prop="unitId" align="center">
          <template slot-scope="scope">{{ scope.row.unitId }}</template>
        </el-table-column> -->
<!--        <el-table-column label="成本价" align="center" prop="unitCost"  >
        </el-table-column>
        <el-table-column label="最高进货价" align="center" prop="inPrice" >
        </el-table-column>-->
        <el-table-column label-class-name="deleteLine" label="零售价" align="center" prop="originalPrice" >
        </el-table-column>
        <el-table-column label="会员价" align="center" prop="price" >
        </el-table-column>
        <el-table-column label="初级加盟价" align="center" prop="agentPrice" >
        </el-table-column>
        <el-table-column label="高级加盟价" align="center" prop="secAgentPrice">
        </el-table-column>
        <el-table-column label="区域加盟价" align="center" prop="regionalAgentPrice" >
        </el-table-column>
        <el-table-column label="省级加盟价" align="center" prop="provincialAgentPrice" >
        </el-table-column>

        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="text"
              icon="el-icon-edit"
              @click="selectProduct(scope.row)"
            >选择
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-container">
        <el-pagination
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          layout="total, sizes,prev, pager, next,jumper"
          :page-size="listQuery.pageSize"
          :page-sizes="[5,10,15]"
          :current-page.sync="listQuery.pageNum"
          :total="total">
        </el-pagination>
      </div>
    </div>
    <div style="clear: both;"></div>


    <el-dialog title="商品规格详情" :visible.sync="dialogVisibleSku" width="50%" append-to-body>
      <div style="margin-bottom: 20px">
        <span>商品名称:</span><span>{{productDetail.name}}</span>
        <br>
        <!-- <span>零售价:</span><span>{{productDetail.originalPrice}}</span> -->
      </div>
      <el-table :data="productDetail.singlProductSkuDetailModels"
                max-heigth="500"
                @selection-change="handleDialogSelectionChange" border ref="tb">
        <!--        <el-table-column type="selection" width="60" align="center"></el-table-column>-->

        <el-table-column label="商品图片" v-if="false" width="160" align="center">
          <!--          <template slot-scope="scope"><img :src=scope.row.pic height="80px" width="80px"></template>-->
          <template slot-scope="scope">
            <el-image :src="scope.row.pic" style="height: 80px;width: 80px">
              <div slot="error" class="image-slot">
                <img style="height: 80px;width: 80px" :src="defaultImageUrl">
              </div>
            </el-image>
          </template>
        </el-table-column>

        <el-table-column label="规格" align="center">
          <template slot-scope="scope">{{scope.row.spDataName}}</template>
        </el-table-column>
        <el-table-column label="SKU 编号" align="center">
          <template slot-scope="scope">{{scope.row.skuCode}}</template>
        </el-table-column>
        <el-table-column label="当前库存" width="120"  v-if="false" align="center">
          <template slot-scope="scope">{{scope.row.stock}}</template>
        </el-table-column>
        <!-- <el-table-column label="进货价" width="120" align="center">
          <template slot-scope="scope">{{getCurrency()}}{{scope.row.costPrice}}</template>
        </el-table-column> -->
        <el-table-column label="采购价" width="120" align="center">
          <template slot-scope="scope">{{getCurrency()}} {{scope.row.costPrice}}</template>
        </el-table-column>
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="text"
              icon="el-icon-edit"
              @click="selectProductSku(productDetail,scope.row)"
            >选择</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="clear: both;"></div>
    </el-dialog>


  </div>
</template>
<script>
// import {policy} from '@/api/oss'

import {getToken} from "@/utils/auth";
import {
  getChangeProductModelList,
  getCombinProductList,
  getSinglProduct,
  getSinglProduct2
} from "@/api/shop/changeProductPrice";
import defaultIcon from "@/assets/default_images/load_failure.jpg";

const defaultListQuery = {
  keyword: null,
  pageNum: 1,
  pageSize: 5,
  warehouseType:1,
  productType:0,
  id: null,
  productSn: null,
};

export default {
  name: 'PriceChangeProductQuery',
  props: ['logo'],
  computed: {

  },
  data() {
    return {
      defaultImageUrl: defaultIcon,
      listQuery: Object.assign({}, defaultListQuery),
      list: null,
      productDetail: {
        singlProductSkuDetailModels:null
      },
      total: null,
      dialogVisibleSku: false,
      unitShow:true,
      listLoading: true,
      headers: { Authorization: "Bearer " + getToken() },
      currentIndex:0,
      selectedProduct: null,
      selectedProductSku: null,
      combinProduct:[
        {
          id:null,
          skuId:null,
          name:null,
          count:null,
          price:null,
          pic:null,
        },
        {
          id:null,
          skuId:null,
          name:null,
          count:null,
          price:null,
          pic:null,
        },
        {
          id:null,
          skuId:null,
          name:null,
          count:null,
          price:null,
          pic:null,
        },
      ],
      combinProductModel:{}
    };
  },
  created() {
    this.listQuery.name='';
   // console.log('product warehouse type  ' + this.warehouseType);
    this.getList();
    //this.getSysConfigByConfigKey({"configType":"file.config","configKey":"file.max.size"});
    // this.setCombinProductModel();
  },
  watch: {
    logo(val, newval) {
      //监听传输过来的值
      this.listQuery.name= null;
      this.getList();
      this.listQuery.name='';
    }
  },
  methods: {
    setCombinProductModel() {
      console.log("let value:",this.value)
      let value = this.value;
      if(value.combinProductList){
        for (let i = 0; i < value.combinProductList.length; i++) {
          this.combinProduct[i] = value.combinProductList[i]
        }
      }
    },
    //选择商品
    handleSelectProduct(index){
      this.currentIndex = index
      this.selectDialogVisible=true;
      this.getList();
    },
    //选择商品查询
    handleSelectSearch(){
      this.listQuery.pageNum = 1;
      this.getList();
    },
    handleResetSearch() {
      this.listQuery = Object.assign({}, defaultListQuery);
      this.dateRange = [];
      this.getList();
    },
    handleDialogSelectionChange(val){
      this.dialogData.multipleSelection = val;
      if (val.length > 1) {
        this.$refs.tb.clearSelection();
        this.$refs.tb.toggleRowSelection(val.pop());
      }
    },
    getList() {
      this.listLoading = true;
      this.listQuery.warehouseType = this.logo.warehouseType;
      if (this.logo.pageNum) {
        this.listQuery.pageNum = this.logo.pageNum;
      }
      let params = {
        pageSize :this.listQuery.pageSize,
        currentPage :this.listQuery.pageNum,
        warehouseType :this.listQuery.warehouseType,
        name  :this.listQuery.keyword,
        id  :this.listQuery.id,
        productSn  :this.listQuery.productSn,
      }
      getChangeProductModelList(params).then(response => {
        this.listLoading = false;
        console.log("rows::::::::::::",response)
        this.list = response.rows;
        this.total = response.total;
      });
    },
    /*getProductDetail(id) {
      this.listLoading = true;
      var queryObj = {};
      queryObj.id = id;
      queryObj.warehouseType = this.logo.warehouseType;

      if (this.logo.warehouseType == null) {
        queryObj.warehouseType = -1;
      }
      var that = this;
      getSinglProduct2(queryObj).then(response => {
        that.listLoading = false;
        var detailInfo = response.data;
        if (detailInfo.isRegenerateCode === 1) {
          this.msgError("该商品需要重新生成商品编码后才能进行采购");
          return;
        }
        if (detailInfo.singlProductSkuDetailModels == null
          || detailInfo.singlProductSkuDetailModels.length === 0
          || (detailInfo.singlProductSkuDetailModels[0].id == null
            && detailInfo.singlProductSkuDetailModels.length === 1 )) {
          that.$emit("setProduct", {'product': detailInfo, 'productSku' : null});
          that.dialogVisibleSku = false;
        } else {

          that.productDetail = detailInfo;
          if (that.productDetail.singlProductSkuDetailModels){
            var len = that.productDetail.singlProductSkuDetailModels.length;
            for (var i=0;i<len;i++) {
              that.productDetail.singlProductSkuDetailModels[i].costPrice = this.selectedProduct.costPrice;
            }
          }

          that.dialogVisibleSku = true;
        }
      });
    },*/
    handleSizeChange(val) {
      this.listQuery.pageNum = 1;
      this.listQuery.pageSize = val;
      this.getList();
    },
    handleCurrentChange(val) {
      this.logo.pageNum = null;
      this.listQuery.pageNum = val;
      this.getList();
    },
    selectProduct(row) {
      //判断商品是否table中存在
      let isExist = this.ifExist(row)
      if (isExist) {
        return
      } else {
        //判断是否为复核商品
        this.ifIsRemovable(row)
      }
    },
    ifExist(row) {
      let tableData = this.logo.tableDataList
      let isExist = false
      if (tableData && tableData.length > 0) {
        tableData.forEach((item,i)=>{
          if (row.skuStockId){
            if (item.skuStockId == row.skuStockId && item.productId == row.productId){
              this.msgError(row.productName+row.skuName +',已经在列表中');
              isExist = true
            }
          }else{
            if ( item.productId == row.productId ){
              this.msgError(row.productName+'已经在列表中');
              isExist = true
            }

          }
        })
      }
      return isExist
    },

    ifIsRemovable(row) {
      this.selectedProduct = row;
      if (row.isRemovable == 1) {
        //如果是复合商品，直接返回数据
        this.$emit("setProduct", this.selectedProduct);
      }else{
        //如果不是，判断单品是否存在复核商品
        this.getProductDetailNew(row)
      }
    },

    getProductDetailNew(row) {
      console.log('aaaa',row)
      let queryparams={
        id:row.productId ,
        warehouseType :this.logo.warehouseType,
      }
      getCombinProductList(queryparams).then(response=>{
        console.log('response',response)
        //如果返回为空，说明不存在复合商品
        if (response.data == null) {
          this.$emit("setProduct", this.selectedProduct);
        }else{
          //包含复合商品信息一并返回
          this.selectedProduct = response.data
          this.$emit("setProduct", this.selectedProduct);
        }
      })
    },
    selectProductSku(obj,row) {

      // this.$emit('combinProduct',this.combinProduct);
      this.selectedProductSku = row;
      this.$emit("setProduct", {'product': this.productDetail, 'productSku' : this.selectedProductSku });
      this.dialogVisibleSku = false;
    },
    reset(index){
      this.combinProduct[index] = {
        id:null,
        skuId:null,
        name:null,
        count:null,
        price:null,
        pic:null
      };
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },
    cleanValue(value){
      this.listQuery.id = value.replace(/[^\d]/g,'');
      return value.replace(/[^\d]/g,'');
    },
  }
}
</script>
<style scoped>

</style>



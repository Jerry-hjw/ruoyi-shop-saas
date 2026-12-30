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
        <el-table-column label="商品名称" align="center" width="400">
          <template slot-scope="scope">{{ scope.row.productName }}</template>
        </el-table-column>
        <el-table-column label="规格" prop="skuName"width="140" align="center">
          <template slot-scope="scope">{{ scope.row.skuName }}</template>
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
  </div>
</template>
<script>

import {getToken} from "@/utils/auth";
import {
  getChangeProductModelList,
  getSinglProduct,
  getSinglProduct2,
  getSupplierCompareProductList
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
  name: 'supplierCompareProductQuery',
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
    };
  },
  created() {
    this.resetInput()
    this.listQuery.name='';
    this.getList();
    //this.getSysConfigByConfigKey({"configType":"file.config","configKey":"file.max.size"});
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
    resetInput() {
      this.listQuery={
        id:null,
        keyword: null,
        name:null,
        pageNum: 1,
        pageSize: 5,
        warehouseType:1,
        productType:0,
      }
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
     // this.listQuery.warehouseType = this.logo.warehouseType;
      if (this.logo.pageNum) {
        this.listQuery.pageNum = this.logo.pageNum;
      }
      let params = {
        pageSize :this.listQuery.pageSize,
        currentPage :this.listQuery.pageNum,
        warehouseType :this.logo.warehouseType,
        name  :this.listQuery.keyword,
        id  :this.listQuery.id,
        productSn  :this.listQuery.productSn,
      }

      getSupplierCompareProductList(params).then(response => {
        this.listLoading = false;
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

      this.selectedProduct = row;
      this.$emit("setProduct", this.selectedProduct);
      this.dialogVisibleSku = false;
    },
    /*selectProductSku(obj,row) {

      // this.$emit('combinProduct',this.combinProduct);
      this.selectedProductSku = row;
      this.$emit("setProduct", {'product': this.productDetail, 'productSku' : this.selectedProductSku });
      this.dialogVisibleSku = false;
    },*/
    /*reset(index){
      this.combinProduct[index] = {
        id:null,
        skuId:null,
        name:null,
        count:null,
        price:null,
        pic:null
      };
    },*/
    /*cleanValue(value){
      this.listQuery.id = value.replace(/[^\d]/g,'');
      return value.replace(/[^\d]/g,'');
    },*/
  }
}
</script>
<style scoped>

</style>



<template> 
  <div>
    <el-input v-model="listQuery.name"
              style="width: 250px;margin-bottom: 20px"
              size="small"
              placeholder="商品名称搜索">
      <el-button slot="append" icon="el-icon-search" @click="handleSelectSearch()"></el-button>
    </el-input>
    <el-table :data="list"
              @selection-change="handleDialogSelectionChange" border ref="tb">
      <!--        <el-table-column type="selection" width="60" align="center"></el-table-column>-->
      <el-table-column label="商品图片" width="160" align="center">
        <template slot-scope="scope">
          <!--            <img :src=scope.row.pic height="80px" width="80px">-->
          <el-image :src="scope.row.pic" style="height: 80px;width: 80px">
            <div slot="error" class="image-slot">
              <img style="height: 80px;width: 80px" :src="defaultImageUrl">
            </div>
          </el-image>
        </template>
      </el-table-column>
      <el-table-column label="商品名称" align="center" width="500">
        <template slot-scope="scope">{{scope.row.name}}</template>
      </el-table-column>
      <el-table-column label="会员价" width="120" align="center">
        <template slot-scope="scope">{{getCurrency()}} {{scope.row.price}}</template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="selectProduct(scope.row)"
          >选择</el-button>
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
    <div style="clear: both;"></div>

  </div>
</template>
<script>
// import {policy} from '@/api/oss'

import {getToken} from "@/utils/auth";
import {getSinglProductList2,getSinglProduct, getSinglProduct2 } from "@/api/shop/productCombin";
import defaultIcon from "@/assets/default_images/load_failure.jpg";

const defaultListQuery = {
  name: null,
  pageNum: 1,
  pageSize: 5,
  warehouseType:1,
  productType:0
};

export default {
  name: 'ProductComponent',
  props: ['queryParams'],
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
    this.listQuery.name='';
    console.log('product warehouse type  ' + this.warehouseType);
    this.getList();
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
    handleDialogSelectionChange(val){
      this.dialogData.multipleSelection = val;
      if (val.length > 1) {
        this.$refs.tb.clearSelection();
        this.$refs.tb.toggleRowSelection(val.pop());
      }
    },
    getList() {
      this.listLoading = true;
      this.listQuery.warehouseType = this.queryParams.warehouseType;
      getSinglProductList2(this.listQuery).then(response => {
        this.listLoading = false;
        console.log("rows::::::::::::",response)
        this.list = response.rows;
        this.total = response.total;
      });
    },
    handleSizeChange(val) {
      this.listQuery.pageNum = 1;
      this.listQuery.pageSize = val;
      this.getList();
    },
    handleCurrentChange(val) {
      this.listQuery.pageNum = val;
      this.getList();
    },
    selectProduct(row) {
      this.$emit("setProduct", row);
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
    }
  }
}
</script>
<style scoped>

</style>



<template> 
  <div>
      <el-input v-model="listQuery.name"
                style="width: 250px;margin-bottom: 20px"
                size="small"
                placeholder="商品名称搜索">
        <el-button slot="append" icon="el-icon-search" @click="handleSelectSearch()"></el-button>
      </el-input>
      <el-table :data="list" max-heigth="700"
                @selection-change="handleDialogSelectionChange" border ref="tb">
<!--        <el-table-column type="selection" width="60" align="center"></el-table-column>-->
        <el-table-column label="商品编号" width="80px" align="center">
          <template slot-scope="scope">{{scope.row.id}}</template>
        </el-table-column>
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
        <el-table-column label="商品名称" align="center">
          <template slot-scope="scope">{{scope.row.name}}</template>
        </el-table-column>
        <el-table-column label="采购价" width="120" align="center">
          <template slot-scope="scope">{{getCurrency()}} {{scope.row.costPrice}}</template>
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
          <template slot-scope="scope">{{getCurrency()}} {{scope.row.costPrice}}</template>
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
  import {getSinglProductList,getSinglProduct, getSinglProduct2 } from "@/api/shop/productCombin";
  import defaultIcon from "@/assets/default_images/load_failure.jpg";

  const defaultListQuery = {
    name: null,
    pageNum: 1,
    pageSize: 5,
    warehouseType:1,
    productType:0
  };

  export default {
    name: 'ProductQuery',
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
      console.log('product warehouse type  ' + this.warehouseType);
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
        getSinglProductList(this.listQuery).then(response => {
          this.listLoading = false;
          console.log("rows::::::::::::",response)
          this.list = response.rows;
          this.total = response.total;
        });
      },
      getProductDetail(id) {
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
      },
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
        console.log(row)

        this.getProductDetail(row.id);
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
      }
    }
  }
</script>
<style scoped>

</style>



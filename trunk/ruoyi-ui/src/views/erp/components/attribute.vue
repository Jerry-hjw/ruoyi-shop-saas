<template>
    <div class="app-container">
        <el-row >
<!--            <el-col :span="24" class="card-box">-->
<!--                <el-card>-->
          <div style="width: 250px;margin-bottom: 20px">
            <span>商品名称:</span><span>{{dialogData.name}}</span>
            <br>
            <span>零售价:</span><span>{{dialogData.originalPrice}}</span>
          </div>
          <el-table :data="dialogData.singlProductSkuDetailModels"
                    @selection-change="handleDialogSelectionChange" border ref="tb">
            <!--        <el-table-column type="selection" width="60" align="center"></el-table-column>-->
            <el-table-column label="商品图片" width="160" align="center">
              <template slot-scope="scope"><img :src=scope.row.pic height="80px" width="80px"></template>
            </el-table-column>
            <el-table-column label="规格" align="center">
              <template slot-scope="scope">{{scope.row.spDataName}}</template>
            </el-table-column>
            <el-table-column label="当前库存" width="120" align="center">
              <template slot-scope="scope">{{getCurrency()}} {{scope.row.stock}}</template>
            </el-table-column>
            <el-table-column label="进货价" width="120" align="center">
              <template slot-scope="scope">{{getCurrency()}} {{scope.row.costPrice}}</template>
            </el-table-column>
            <el-table-column label="店铺价格" width="120" align="center">
              <template slot-scope="scope">{{getCurrency()}} {{scope.row.price}}</template>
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
          <!--                </el-card>-->
<!--            </el-col>-->
        </el-row>
    </div>
</template>


<script>
  import {getSinglProductList,getSinglProduct} from "@/api/shop/productCombin";


  const defaultListQuery = {
    name: null,
    pageNum: 1,
    pageSize: 5,
    warehouseType:1,
    productType:0
  };
  export default {
        name: "InDetails",
        props:{
          attributeId:Number
        },
        data() {
            return {
               inData:{},
              dialogVisible:false,
              isMask:false,
              handleDialogSelectionChange:[],
              productId:null,
              listLoading:false,
              listQuery:Object.assign({}, defaultListQuery),
              dialogData:{
                singlProductSkuDetailModels:null
              },

            };
        },

        created() {
          console.log(this.attributeId)
            this.getList();

        },
        methods: {
            /** 查询商品信息 */
            getList() {
              this.listLoading = true;
              getSinglProduct(this.attributeId).then(response => {
                this.listLoading = false;
                console.log("productDetail::::::::::::",response)
                this.dialogData = response.data;
              });
            },
            //根据商品名称搜索
            handleSelectSearch(){
              this.dialogData.listQuery.pageNum = 1;
              this.productId = null;
              this.getList();
            },
            //选择商品分页
            handleDialogSizeChange(val) {
              this.dialogData.listQuery.pageNum = 1;
              this.dialogData.listQuery.pageSize = val;
              this.getList();
            },
            handleDialogCurrentChange(val) {
              this.dialogData.listQuery.pageNum = val;
              this.getList();
            },
          getCurrency(){
            return process.env.VUE_APP_BASE_CURRENCY;
          }
            // // 打开加载层
            // openLoading() {
            //     this.loading = this.$loading({
            //         lock: true,
            //         text: "拼命读取中",
            //         spinner: "el-icon-loading",
            //         background: "rgba(0, 0, 0, 0.7)"
            //     });
            // }
        }
    };
</script>

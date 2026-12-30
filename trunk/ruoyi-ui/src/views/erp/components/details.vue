<template>
    <div class="app-container">
        <el-row >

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
              <template slot-scope="scope"><img :src=scope.row.pic height="80px" width="80px"></template>
            </el-table-column>
            <el-table-column label="商品名称" align="center">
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
                  v-hasPermi="['shop:attributeType:edit']"
                >选择</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-container">
            <el-pagination
              background
              @size-change="handleDialogSizeChange"
              @current-change="handleDialogCurrentChange"
              layout="prev, pager, next"
              :current-page.sync="listQuery.pageNum"
              :page-size="listQuery.pageSize"
              :page-sizes="[5,10,15]"
              :total="total">
            </el-pagination>
          </div>
          <div style="clear: both;"></div>
        </el-row>
    </div>
</template>


<script>
  import {getSinglProductList,getSinglProduct} from "@/api/shop/productCombin";
  var that;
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
          value:{}
        },
        data() {
            return {
              inData:{},
              productDialogShow:true,
              dialogVisible:false,
              total: null,
              name:null,
              productId:null,
              multipleSelection:[],
              warehouseType:null,
              productName:null,
              listLoading:false,
              list:[],
              listQuery:Object.assign({}, defaultListQuery),
            };
        },

        created() {
            this.getList();
            that=this;
          console.log(this.value)
        },
        methods: {
            /** 查询商品信息 */
            getList() {
              this.listLoading = true;
              // console.log(this.$refs.productDialog)
              // this.listQuery.warehouseType = this.$refs.productDialog.warehouseType;
              getSinglProductList(this.listQuery).then(response => {
                this.listLoading = false;
                console.log("rows::::::::::::",response)
                this.list = response.rows;
                this.total = response.total;
              });
            },
            changeHandler(row){
              that.productName = row.name;
            },
            //根据商品名称搜索
            handleSelectSearch(){
              this.listQuery.pageNum = 1;
              this.productId = null;
              this.getList();
            },
            //选择商品分页
            handleDialogSizeChange(val) {
              console.log("=====================88888888888--------------------")
              this.listQuery.pageNum = 1;
              this.listQuery.pageSize = val;

              this.getList();
            },
            handleDialogCurrentChange(val) {
              console.log("=====================88888888888--------------------"+val)
              this.listQuery.pageNum = val;
              this.getList();
            },
            selectProduct(value){
              this.$emit('change',value)
            },
            handleDialogSelectionChange(val){
              this.multipleSelection = val;
              // if (val.length > 1) {
              //   this.$refs.tb.clearSelection();
              //   this.$refs.tb.toggleRowSelection(val.pop());
              // }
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

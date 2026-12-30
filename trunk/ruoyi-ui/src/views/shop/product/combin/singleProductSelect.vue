<template> 
  <div>
    <div>
      <!-- 0 -->
      <template v-for="(item,index) in combinProduct">
        <div style="width: 700px">
          <el-form :inline="true">
            <el-input type="hidden" style="display: none" v-model="item.id"/>
            <el-input type="hidden" style="display: none" v-model="item.skuId"/>
            <el-form-item label="名称">
              <el-input v-model="item.name" :value=item.name @click.native="handleSelectProduct(index)" readonly="readonly"/>
            </el-form-item>
            <el-form-item label="单位数量">
              <el-input-number style="width: 120px" controls-position="right" size="large"  :min=0 :max=99999999 v-model="item.count" @change="calculateOriginalprice()" onkeypress='return( /[\d]/.test(String.fromCharCode(event.keyCode)))' clearable/>
            </el-form-item>
            <el-form-item>
              <el-button @click="reset(index)">重置</el-button>
            </el-form-item>
            <el-form-item>
              <el-link type="primary" @click="handleViewImage(item.pic)">预览图片</el-link>
            </el-form-item>
            <el-form-item>
              <el-button @click="removeProductNum(index)">-</el-button>
            </el-form-item>
            <el-form-item v-if="index === combinProduct.length-1">
              <el-button @click="addProductNum()">+</el-button>
            </el-form-item>
          </el-form>
        </div>
        <br>
      </template>

      <!--      <p>-->
      <!--        <el-input type="hidden" v-model="combinProduct[0].id"/>-->
      <!--        <el-input type="hidden" v-model="combinProduct[0].skuId"/>-->
      <!--        <span>名称</span><el-input v-model="combinProduct[0].name" :value=combinProduct[0].name @click.native="handleSelectProduct(0)" readonly="readonly"></el-input>-->
      <!--        <span>单位数量</span><el-input v-model="combinProduct[0].count"  style="width: 100px;margin-left: 10px" @blur="calculateOriginalprice()" clearable></el-input>-->
      <!--        <el-button @click="reset(0)">重置</el-button>-->
      <!--        <span>-->
      <!--          <el-link type="primary" @click="handleViewImage(combinProduct[0].pic)">预览图片</el-link>-->
      <!--           <el-image-viewer-->
      <!--             v-if="showViewer"-->
      <!--             :on-close="()=>{showViewer=false}"-->
      <!--             :url-list="[imgUrl]"  />-->
      <!--        </span>-->
      <!--      </p>-->
      <!--      <p>-->
      <!--        <el-input type="hidden" v-model="combinProduct[1].id"/>-->
      <!--        <el-input type="hidden" v-model="combinProduct[1].skuId"/>-->
      <!--        <span>名称</span><el-input v-model="combinProduct[1].name" style="width: 300px;margin-left: 10px" @click.native="handleSelectProduct(1)" readonly="readonly"></el-input>-->
      <!--        <span>单位数量</span><el-input v-model="combinProduct[1].count" style="width: 100px;margin-left: 10px" @blur="calculateOriginalprice()" clearable></el-input>-->
      <!--        <el-button @click="reset(1)">重置</el-button>-->
      <!--        <span>-->
      <!--          <el-link type="primary" @click="handleViewImage(combinProduct[1].pic)">预览图片</el-link>-->
      <!--           <el-image-viewer-->
      <!--             v-if="showViewer"-->
      <!--             :on-close="()=>{showViewer=false}"-->
      <!--             :url-list="[imgUrl]"  />-->
      <!--        </span>-->
      <!--      </p>-->
      <!--      <p>-->
      <!--        <el-input type="hidden" v-model="combinProduct[2].id"/>-->
      <!--        <el-input type="hidden" v-model="combinProduct[2].skuId"/>-->
      <!--        <span>名称</span><el-input v-model="combinProduct[2].name" style="width: 300px;margin-left: 10px" @click.native="handleSelectProduct(2)" readonly="readonly"></el-input>-->
      <!--        <span>单位数量</span><el-input v-model="combinProduct[2].count" style="width: 100px;margin-left: 10px" @blur="calculateOriginalprice()" clearable></el-input>-->
      <!--        <el-button @click="reset(2)">重置</el-button>-->
      <!--        <span>-->
      <!--          <el-link type="primary" @click="handleViewImage(combinProduct[2].pic)">预览图片</el-link>-->
      <!--           <el-image-viewer-->
      <!--             v-if="showViewer"-->
      <!--             :on-close="()=>{showViewer=false}"-->
      <!--             :url-list="[imgUrl]"  />-->
      <!--        </span>-->
      <!--      </p>-->
      <br>
      <span>原价合计：</span><span style="color: red">{{ combinOriginalPrice }}</span>
    </div>

    <el-dialog title="选择商品" :visible.sync="dialogVisible" width="50%">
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
    </el-dialog>


    <el-dialog title="商品规格详情" :visible.sync="dialogVisibleSku" width="50%">
      <div style="margin-bottom: 20px">
        <span>商品名称:</span><span>{{productDetail.name}}</span>
        <br>
        <span>零售价:</span><span>{{productDetail.originalPrice}}</span>
      </div>
      <el-table :data="productDetail.singlProductSkuDetailModels"
                @selection-change="handleDialogSelectionChange" border ref="tb">
        <!--        <el-table-column type="selection" width="60" align="center"></el-table-column>-->
        <el-table-column label="商品图片" width="160" align="center">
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
        <el-table-column label="当前库存" width="120" align="center">
          <template slot-scope="scope">{{scope.row.stock}}</template>
        </el-table-column>
        <!--        <el-table-column label="进货价" width="120" align="center">-->
        <!--          <template slot-scope="scope">{{getCurrency()}}{{scope.row.costPrice}}</template>-->
        <!--        </el-table-column>-->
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
    </el-dialog>

    <!-- 图片预览 -->
    <el-image-viewer
        v-if="showViewer"
        :on-close="()=>{showViewer=false}"
        :url-list="[imgUrl]"  />

  </div>
</template>
<script>
// import {policy} from '@/api/oss'
import ElImageViewer from 'element-ui/packages/image/src/image-viewer';
import {getToken} from "@/utils/auth";
import {getSysConfigByConfigKey} from "@/api/system/config";
import {getSinglProductList,getSinglProduct,getWarehouseSingleProduct} from "@/api/shop/productCombin";
import defaultIcon from '@/assets/default_images/load_failure.jpg'
import { toFixed } from '@/utils/common'
import Template from '@/views/shop/template/index'

const defaultListQuery = {
  name: null,
  pageNum: 1,
  pageSize: 5,
  warehouseType:1,
  productType:0
};

export default {
  name: 'singleProductSelect',
  props: {
    value: {}
  },
  components: {
    Template,
    ElImageViewer
  },
  computed: {

  },
  data() {
    return {
      defaultImageUrl: defaultIcon,
      showViewer:false,
      imgUrl: '',

      listQuery: Object.assign({}, defaultListQuery),
      list: null,
      productDetail: {
        singlProductSkuDetailModels:null
      },
      total: null,
      dialogVisible: false,
      dialogVisibleSku: false,
      listLoading: true,
      headers: { Authorization: "Bearer " + getToken() },
      currentIndex:0,
      combinProduct:[],
      combinOriginalPrice:0,
      combinProductModel:{},
      productNum:3,
      maxNum:10,
      minNum:3,
    };
  },
  created() {
    this.getSysConfigByConfigKey({"configType":"file.config","configKey":"file.max.size"});
    this.getSingleProductMaxNum({"configType":"shop.product.config","configKey":"product.single.max.num"});
    this.getSingleProductMinNum({"configType":"shop.product.config","configKey":"product.single.min.num"});
    this.setCombinProductModel();
  },
  watch:{
    combinOriginalPrice:function (value){
      this.combinOriginalPrice = value;
      this.combinProductModel.combinOriginalPrice = this.combinOriginalPrice;
      this.combinProductModel.combinProduct = this.combinProduct;
      this.$emit('combinProductModel',this.combinProductModel);
      // this.$emit('combinProduct',this.combinProduct);
    },
    // combinProduct:function (value){
    //   this.calculateOriginalprice();
    //   console.log("asdadsadsad")
    // },
  },
  methods: {
    handleViewImage(imgUrl) {
      if (imgUrl === null || imgUrl.trim() === '') {
        this.$message({
          message: '图片未添加',
          type: 'warning',
          duration: 1000
        });
        return null;
      }
      this.showViewer = true;
      this.imgUrl = imgUrl;
    },
    setCombinProductModel() {
      console.log("let value:",this.value)
      let value = this.value;
      if(value.combinProductList != null && value.combinProductList.length > 0){
        this.productNum = value.combinProductList.length;
        this.setProductNum();
        this.combinOriginalPrice = value.combinOriginalPrice;
        if(value.combinProductList){
          for (let i = 0; i < value.combinProductList.length; i++) {
            this.combinProduct[i] = value.combinProductList[i]
          }
        }
        this.calculateOriginalprice();
      }else{
        getSysConfigByConfigKey({"configType":"shop.product.config","configKey":"product.combin.single.num"}).then(response => {
            if(response.msg != ""){
              this.productNum = parseInt(response.msg);
            }
          this.setProductNum();
          }
        );
      }
    },
    setProductNum(){
      for(var i=0;i<this.productNum;i++){
        this.combinProduct.push({
          id:null,
          skuId:null,
          name:null,
          count:null,
          price:null,
          pic:null,
        },)
      }
    },
    addProductNum(){
      if(this.productNum >= this.maxNum){
        this.$alert("已超出最大添加单品数"+this.maxNum.toString(), { dangerouslyUseHTMLString: true });
        return ;
      }
      this.productNum ++;
      this.combinProduct.push({
        id:null,
        skuId:null,
        name:null,
        count:null,
        price:null,
        pic:null,
      },)
    },
    removeProductNum(index){
      if(this.productNum <= this.minNum){
        this.$alert("套装单品数量已经达到套装单品可添加最小个数，不能再编辑单品数量", { dangerouslyUseHTMLString: true });
        return ;
      }
      this.productNum --;
      this.combinProduct.splice(index,1);
      this.calculateOriginalprice();
    },
    getSysConfigByConfigKey(query){
      getSysConfigByConfigKey(query).then(response => {
            if(response.msg != ""){
              console.log(response.msg)
              this.fileMaxSize = response.msg
            }
          }
      );
    },
    getSingleProductMaxNum(query){
      getSysConfigByConfigKey(query).then(response => {
          if(response.msg != ""){
            this.maxNum = parseInt(response.msg)
          }
        }
      );
    },
    getSingleProductMinNum(query){
      getSysConfigByConfigKey(query).then(response => {
          if(response.msg != ""){
            this.minNum = parseInt(response.msg)
          }
        }
      );
    },
    checkFileNum(){
      this.msgError("只能添加一张图片");
    },
    //选择商品
    handleSelectProduct(index){
      this.currentIndex = index
      this.selectDialogVisible=true;
      this.dialogVisible=true;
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
      this.listQuery.warehouseType = this.value.warehouseType;
      getSinglProductList(this.listQuery).then(response => {
        this.listLoading = false;
        console.log("rows::::::::::::",response)
        this.list = response.rows;
        this.total = response.total;
      });
    },
    getProductDetail(id, warehouseType) {
      this.listLoading = true;
      getWarehouseSingleProduct(id, warehouseType).then(response => {
        this.listLoading = false;
        console.log("productDetail::::::::::::",response);
        this.productDetail = response.data;
        if(this.productDetail.specType == null || this.productDetail.specType === 0){
          this.selectProductSku(this.productDetail,this.productDetail.singlProductSkuDetailModels[0])
        }else{
          this.dialogVisibleSku = true;
        }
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
      // this.dialogVisible = false;
      const warehouseType = this.value.warehouseType;
      this.getProductDetail(row.id, Number(warehouseType));
    },
    selectProductSku(obj,row) {
      this.dialogVisible = false;
      this.dialogVisibleSku = false;
      this.combinProduct[this.currentIndex].id = obj.id;
      this.combinProduct[this.currentIndex].skuId = row.id;
      this.combinProduct[this.currentIndex].name = obj.name;
      this.combinProduct[this.currentIndex].pic = row.pic;
      this.combinProduct[this.currentIndex].price = row.price;
      console.log("this.combinProduct:",this.combinProduct)
      console.log("this.row:",row)
      this.calculateOriginalprice();
      // this.$emit('combinProduct',this.combinProduct);
    },
    calculateOriginalprice(){
      this.combinOriginalPrice = 0;
      for(var i = 0;i<this.combinProduct.length;i++){
        if(this.combinProduct[i].price != null && this.combinProduct[i].count != null){
          this.combinOriginalPrice = this.combinOriginalPrice + (this.combinProduct[i].price*this.combinProduct[i].count)
        }
      }
      this.combinOriginalPrice = this.toFixedPrice(this.combinOriginalPrice)
    },
    reset(index){
      console.log("this.combinProduct[index]:",this.combinProduct[index])
      this.combinProduct[index].id = null;
      this.combinProduct[index].skuId = null;
      this.combinProduct[index].name = null;
      this.combinProduct[index].count = null;
      this.combinProduct[index].price = null;
      this.combinProduct[index].pic = null;
      this.calculateOriginalprice();
    },
    toFixedPrice(value){
      return toFixed(value)
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    }
  }
}
</script>
<style scoped>

</style>



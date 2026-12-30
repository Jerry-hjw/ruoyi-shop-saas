<template> 
  <div>
    <el-dialog title="选择商品" :visible.sync="allProductInfo" width="50%" append-to-body >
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
          <el-form :inline="true" :model="listQuery" size="small" label-width="140px" >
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
        <el-table :data="list"  ref="productTable" max-heigth="700" border>
          <!-- border       -->
          <el-table-column label="商品编号" width="80px" align="center">
            <template slot-scope="scope">{{ scope.row.id }}</template>
          </el-table-column>
          <el-table-column label="商品货号"  align="center">
            <template slot-scope="scope">{{ scope.row.productSn }}</template>
          </el-table-column>
          <el-table-column label="商品名称" align="left" width="400">
            <template slot-scope="scope">{{ scope.row.name }}</template>
          </el-table-column>
          <el-table-column label="采购价"  align="center">
            <template slot-scope="scope">{{ getCurrency() }}{{ scope.row.costPrice }}</template>
          </el-table-column>
          <el-table-column label="操作" align="center" class-name="small-padding fixed-width " width="150">
            <template slot-scope="scope">
              <el-button
                size="mini"
                type="text"
                icon="el-icon-edit"
                @click="handleCurrentData(scope.row)"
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
    </el-dialog>


    <el-dialog title="商品规格详情" :visible.sync="dialogVisibleSku" width="50%" append-to-body >
      <div style="margin-bottom: 20px">
        <span>商品名称:</span><span>{{productDetail.name}}</span>
        <br>
        <!-- <span>零售价:</span><span>{{productDetail.originalPrice}}</span> -->
      </div>
      <el-table :data="productDetail.singlProductSkuDetailModels"
                max-heigth="500" ref="productTable">
        <el-table-column label="规格" align="center">
          <template slot-scope="scope">{{scope.row.spDataName}}</template>
        </el-table-column>
        <el-table-column label="SKU 编号" align="center">
          <template slot-scope="scope">{{scope.row.skuCode}}</template>
        </el-table-column>
        <el-table-column label="采购价" width="120" align="center">
          <template slot-scope="scope">{{getCurrency()}}{{scope.row.costPrice}}</template>
        </el-table-column>
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="text"
              icon="el-icon-edit"
              @click="selectProductSku(scope.row)"
            >选择</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="clear: both;"></div>
    </el-dialog>


    <el-dialog title="商品信息" :visible.sync="productInfo" width="70%" append-to-body>
      <el-form   :inline="true">
      <el-row>
        <el-form-item label="商品名称" label-position="left" label-width="100px" >
          {{productForm.productName}}
        </el-form-item>
      </el-row>
        <el-row>
          <el-col :span="6">
            <el-form-item label="商品编号" label-position="left" label-width="100px" >
              {{productForm.productId}}
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="商品货号" label-position="left" label-width="100px" prop="productSn">
            {{productForm.productSn}}
            </el-form-item>
          </el-col>
          <el-col :span="4">
            <el-form-item label="规格" label-position="left" label-width="70px" prop="spDataName">
            {{productForm.spDataName}}
            </el-form-item>
          </el-col>
          <el-col :span="3">
            <el-form-item label="单位" label-position="left" label-width="70px" prop="unitId">
              {{unitIdFormat(productForm.unitId||'')}}
            </el-form-item>
          </el-col>
          <el-col :span="5">
            <el-form-item label="包装数量" label-position="left" label-width="100px" prop="packingQty">
              {{productForm.packingQty||''}}
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="6">
            <el-form-item label="当前库存总数" label-position="left" label-width="120px" prop="stockCountQty">
              {{productForm.stockCountQty}}
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="已采购数" label-position="left" label-width="100px" prop="purchaseQty">
              {{productForm.purchaseQty ||0 }}

            </el-form-item>
          </el-col>
          <el-col :span="4">
            <el-form-item label="在途数" label-position="left" label-width="80px" prop="toPurchaseQty">
            {{productForm.toPurchaseQty ||0}}
            </el-form-item>
          </el-col>
          <el-col :span="4">
            <el-form-item label="移动平均价" label-position="left" label-width="100px" prop="unitCost">
              {{toFixedPrice(productForm.unitCost,2) ||0}}
            </el-form-item>
          </el-col>
          <el-col :span="4">
            <p class="err-msg" v-html="'&#12288;'"></p>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="6">
            <el-form-item label="最低采购单价" label-position="left" label-width="120px" prop="lowPurchaseUniPrice">
              {{formatAmount(productForm.lowPurchaseUniPrice ||0,getCurrency())}}
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="最高采购单价" label-position="left" label-width="120px" prop="highPurchaseUniPrice">
              {{formatAmount(productForm.highPurchaseUniPrice ||0,getCurrency())}}
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="期酒价" label-position="left" label-width="90px" prop="enPrimeurPrice">
              {{formatAmount(productForm.enPrimeurPrice ||0,getCurrency())}}
            </el-form-item>
<!--            <p class="err-msg" v-html="'&#12288;'"></p>-->
          </el-col>
          <el-col :span="6">
            <el-form-item label="采购数量" prop="purchaseQuantity" label-position="left" label-width="90px">
              <el-input v-model="productForm.purchaseQuantity"
                        @input="handleInput($event,'1')"
                        :disabled="action==='view'"
                        class="input" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="6">
            <!-- 交易单价           -->
            <el-form-item :label=purchasePriceLabel prop="price" label-position="left" label-width="130px">
              <el-input v-model="productForm.price" :disabled="action==='view'" style="width: 130px"
                        @input="handleInput($event,'2')"
                        />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label='折扣'  prop="discountPercentage" label-position="left" label-width="90px">
              <el-input v-model="productForm.discountPercentage" style=" width: 120px" maxlength="5"
                        @input="handleInput($event,'3')" oninput="if(value){value=value.replace(/[^0-9.]/g,'')} if(value<0){value=0} if(value>100){value=100}"
                        :disabled="isForbid || action==='view' "
              >
                <template slot="append">%</template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label='折扣单价' prop="purchasePrice" label-position="left" label-width="100px">
              <template>

                {{formatAmount(productForm.purchasePrice ||0,logo.currency)}} / {{formatAmount(productForm.transactionPrice ||0,getCurrency())}}
              </template>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label='小计金额'  label-position="left" label-width="90px">
              {{formatAmount(productForm.sumPrice ||0,logo.currency)}} / {{formatAmount(productForm.sumPurchasePrice ||0,getCurrency())}}
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="6">
            <el-form-item label='单支关税' prop="tariffAmount" label-position="left" label-width="100px">
              <el-input  v-model="productForm.tariffAmount" style="width: 150px" :disabled="action==='view'"
                         @input="handleInput($event,'4')">
                <template slot="append">{{getCurrency()}}</template>
              </el-input>
            </el-form-item>
          </el-col>

          <el-col :span="6">
            <el-form-item label='小计关税' prop="sumTariffAmount" label-position="left" label-width="90px">
              {{formatAmount(productForm.sumTariffAmount ||0,getCurrency())}}
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="已送货数" label-position="left" label-width="100px" prop="deliveryQuantity">
              {{productForm.deliveryQuantity}}
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="已进仓数" label-position="left" label-width="100px" prop="completeQuantity">
              {{productForm.completeQuantity}}
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <span>历史数据</span>
        </el-row>
        <div style="margin-top: 20px"></div>
        <el-row >
          <el-col :span='4'>
            <el-button type="primary" @click="skip('purchaseRecord')">采购记录</el-button>
          </el-col>
          <el-col :span='4'>
            <el-button type="primary" @click="skip('marketStatistics')">销售统计</el-button>
          </el-col>
          <el-col :span='4'>
            <el-button type="primary" @click="skip('marketingResearch')">市场调查</el-button>
          </el-col>
          <el-col :span="12">
            <p class="err-msg" v-html="'&#12288;'"></p>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer"  class="dialog-footer" v-if="!(action=='view')">
        <el-button type="primary"  v-preventReClick @click="setProduct">保 存</el-button>
        <!--create stockIn -->
        <el-button @click="cancel()">取 消</el-button>
      </div>
    </el-dialog>
    <el-dialog :title=dialogTitle :visible.sync="commonVisible" append-to-body width="1500px" >
      <marketing-research v-if="marketing"  :logo="productQueryParams"  v-bind:z-index="1"></marketing-research>
      <purchase-record v-if="purchase"  :logo="productQueryParams"  v-bind:z-index="1"></purchase-record>
      <market-statistics v-if="marketStatistics"  :logo="productQueryParams"  v-bind:z-index="1"></market-statistics>
    </el-dialog>
  </div>
</template>
<script>

import {getToken} from "@/utils/auth";
import {getProductInfo, getProductModelList, getSinglProduct2, getSinglProduct3} from "@/api/shop/productCombin";
import defaultIcon from "@/assets/default_images/load_failure.jpg";
import marketingResearch from "@/views/erp/components/marketingResearch";
import marketStatistics from "@/views/erp/components/marketStatistics";
import purchaseRecord from "@/views/erp/components/purchaseRecord";
import {getCurrencies} from "@/api/tx/currency";
import {listAllUnit} from "@/api/erp/unit";
import {toFixed} from "@/utils/common";
import Big from "big.js";

const defaultListQuery = {
  pageNum: 1,
  pageSize: 5,
  keyword: null,
  warehouseType:1,
  id: null,
  productSn: null,
  productType:null
};

export default {
  name: 'PurchaseOrderProductQuery',
  props: ['logo'],
  components: {
    'marketing-research':marketingResearch ,
    'market-statistics':marketStatistics,
    'purchase-record':purchaseRecord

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
      currencyOptions: [],
      dialogVisibleSku: false,
      unitShow:true,
      listLoading: true,
      allProductInfo:false,
      headers: { Authorization: "Bearer " + getToken() },
      currentIndex:0,
      selectedProduct: null,
      selectedProductSku: null,
      isCheck:true,
      action:null,
      typeForm:{},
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
      combinProductModel:{},
      commonVisible:false,
      marketing:false,
      purchase :false,
      marketStatistics :false,
      productQueryParams: {},
      dialogTitle:'',
      productForm:{},
      currency:null,
      //商品信息
      productInfo:false,
      purchasePriceLabel:'',
      discountLabel:'',
      // 单位id字典
      unitIdOptions: [],
      isForbid:''
    };
  },
  created() {
    this.listQuery.name='';
    this.getCurrencyOptions()
    //this.getList();
    this.getUnitOptions();
    this.checkAction()
  },
  watch: {
    logo(val, newval) {
      //监听传输过来的值
      this.checkAction()
      //this.getList();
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
  /*  //选择商品
    handleSelectProduct(index){
      this.currentIndex = index
      this.selectDialogVisible=true;
      this.getList();
    },*/
    //选择商品查询
    handleSelectSearch(){
      this.listQuery.pageNum = 1;
      this.getList();
    },
    //重置
    handleResetSearch() {
      this.listQuery = Object.assign({}, defaultListQuery);
      this.dateRange = [];
      this.getList();
    },
    getCurrencyOptions() {
      getCurrencies().then(response => {
        this.currencyOptions = response.data
        if (this.logo.currency != null) {
          for (let i = 0; i < this.currencyOptions.length; i++) {
            if ((this.currencyOptions[i].currencyCode).trim() == (this.logo.currency).trim()) {
              this.purchasePriceLabel = '交易单价（' + this.currencyOptions[i].currencyName + ')'

            }
          }
        }
      })
    },
    checkAction(){
      this.action = this.logo.action;
       this.resetProductForm()
      if (this.action==='update' || this.action==='view') {
        this.getProductInfo()
      }else{
        this.getList()
      }

    },
    getList() {
      this.listQuery.warehouseType = this.logo.warehouseType;
      if (this.logo.pageNum) {
        this.listQuery.pageNum = 1
      }
      //剔除套装商品
      this.listQuery.productType=0
        this.listLoading = true;
        getProductModelList(this.listQuery).then(response => {
          this.listLoading = false;
          console.log('response',response)
          this.list = response.rows;
          this.total = response.total;
          this.allProductInfo=true
        });
    },
    getUnitOptions() {
      listAllUnit().then(response => {
        this.unitIdOptions = response.data;
      });
    },
    initProductInfo(){
      if (this.logo.discountType == 0) {
        this.isForbid =true
      }else if (this.logo.discountType == 1){
        this.isForbid =false
      }else{
        this.isForbid =true
      }
      let discountPercentage = this.logo.discountPercentage
      discountPercentage =  discountPercentage==null?0:discountPercentage
        this.productForm.discountPercentage = Number(discountPercentage)
      if (this.action=='view' || this.action=='update'){
        this.productForm.price = Number(this.logo.price)
        this.productForm.purchaseQuantity = Number(this.logo.purchaseQuantity)
        this.productForm.tariffAmount =Number(this.logo.tariffAmount)
        this.productForm.productType = Number(this.logo.productType)
        this.productForm.productIsRemovable = Number(this.logo.productIsRemovable)
      }

    },
    resetProductForm(){
      this.productForm={
        //采购价
        price:0,
        //折扣单价
        purchasePrice:0,
        //交易单价
        transactionPrice:0,
        //折扣百分比
        discountPercentage:0,
        //单支税金
        tariffAmount:0,
        //总税金
        sumTariffAmount:0,
        //采购数量
        purchaseQuantity:0,
        //金额小计
        settlementPrice:0,
        //结算价（根据币种的选择）
        settlementAfterPrice:0
      }
    },
    cancel(){
      this.productInfo=false
      //this.allProductInfo = false
      this.$emit('setProduct',null)
    },
    getProductInfo() {
      let queryObj = {};
      queryObj.id = this.logo.productId
      queryObj.warehouseType = this.logo.warehouseType;
      queryObj.productSkuId = this.logo.productSkuId
      queryObj.purchaseOrderId = this.logo.purchaseOrderId
      queryObj.purchaseType = 0
      //let that = this
      console.log('queryObj',queryObj)
      let that = this
      getProductInfo(queryObj).then(response=>{
        let detailInfo = response.data
          that.productForm.productId = detailInfo.id
          that.productForm.packingQty = detailInfo.packingQty
          that.productForm.productName = detailInfo.name
          that.productForm.productSn = detailInfo.productSn
          that.productForm.unitId = detailInfo.unit
        that.productForm.unitCost = detailInfo.unitCost
        that.productForm.productSkuId = detailInfo.productSkuId
        that.productForm.spDataName = detailInfo.spDataName
        that.productForm.purchaseQty = detailInfo.purchaseQty
        that.productForm.toPurchaseQty = detailInfo.toPurchaseQty
        that.productForm.stockCountQty = detailInfo.stockCountQty
        that.productForm.lowPurchaseUniPrice = detailInfo.lowPurchaseUniPrice
        that.productForm.highPurchaseUniPrice = detailInfo.highPurchaseUniPrice
        that.productForm.enPrimeurPrice = detailInfo.enPrimeurPrice
        that.productForm.isRemovable = detailInfo.isRemovable;
        that.productForm.deliveryQuantity = detailInfo.deliveryQuantity
        that.productForm.completeQuantity = detailInfo.completeQuantity

        that.initProductInfo()
        that.numCalculations()
        this.productInfo=true
        console.log('this.productForm',that.productForm)

      })
    },
    getProductDetail(id) {
      this.listLoading = true;
      var queryObj = {};
      queryObj.id = id;
      queryObj.warehouseType = this.logo.warehouseType;
      if (this.logo.warehouseType == null) {
        queryObj.warehouseType = -1;
      }
      // getSinglProduct2(queryObj).then(response => {
      let that = this;
      getSinglProduct3(queryObj).then(response => {
        that.listLoading = false;
        var detailInfo = response.data;
        console.log('data',response.data)
        if (detailInfo.isRegenerateCode === 1) {
          this.msgError("该商品需要重新生成商品编码后才能进行采购");
          return;
        }
        if (detailInfo.singlProductSkuDetailModels == null
          || detailInfo.singlProductSkuDetailModels.length === 0
          || (detailInfo.singlProductSkuDetailModels[0].id == null
            && detailInfo.singlProductSkuDetailModels.length === 1 )) {
          that.productForm.productId = detailInfo.id
          that.productForm.packingQty = detailInfo.packingQty
          that.productForm.productName = detailInfo.name
          that.productForm.productSn = detailInfo.productSn
          that.productForm.unitId = detailInfo.unit
          that.productForm.specType = detailInfo.specType
          that.productForm.productIsRemovable = detailInfo.productIsRemovable
          that.productForm.productType = detailInfo.productType
          that.productForm.isRemovable = detailInfo.productIsRemovable
          detailInfo.singlProductSkuDetailModels.forEach(itme=>{
            that.productForm.unitCost = itme.unitCost
            that.productForm.spDataName = itme.spDataName
            that.productForm.purchaseQty = itme.purchaseQty
            that.productForm.toPurchaseQty = itme.toPurchaseQty
            that.productForm.stockCountQty = itme.stockCountQty
            that.productForm.lowPurchaseUniPrice = itme.lowPurchaseUniPrice
            that.productForm.highPurchaseUniPrice = itme.highPurchaseUniPrice
            that.productForm.enPrimeurPrice = itme.enPrimeurPrice
            that.productForm.deliveryQuantity = 0
            that.productForm.completeQuantity = 0

          })
          that.initProductInfo()
          that.dialogVisibleSku = false;
          that.productInfo= true
        } else {
          that.productDetail = detailInfo;
          that.dialogVisibleSku = true;
        }
      });
    },
    // 单位id字典翻译
    unitIdFormat(unitId) {
      if (this.unitIdOptions) {
        var keyArr = Object.keys(this.unitIdOptions);
        var valueArr = Object.values(this.unitIdOptions);
        var unitLen = keyArr.length;
        for (var i = 0; i < unitLen; i ++) {
          if (keyArr[i] == unitId) {
            return valueArr[i];
          }
        }
      }
      return '';
    },
    handleInput(value,type){
      let str = (value && value.split("")) || [];
      let reg1 = /\d/;
      let reg2 = /\./;
      // let reg3 = /^-?\d/;
      var btn = true
      var val = ''
      // 第一个字符不能为小数点
      if (str[0] == ".") {
        val = "";
        btn = false
      }
      if(btn){
//        isNan
        // 过滤掉除数字和小数点外的字符
        value = str.filter((e) => reg1.test(e) || reg2.test(e));
        // 匹配小数点后只能有两位小数
        let valJoin = value.join("");
        val = valJoin.match(/^\d*(\.?\d{0,2})/g)[0] || null;
      }
      let item = this.productForm
      //采购数量
      if (type == 1) {
        item.purchaseQuantity = val
      }else if(type == 2){  //transactionPrice
        item.price = val
      }else if (type==3){
        item.discountPercentage = val
      }else{
        item.tariffAmount = val
      }
      this.numCalculations()
    },
    numCalculations(){
      let exchangeRate =  new Big(this.logo.exchangeRate)
      let item = this.productForm
      if (item.discountPercentage >=0 && item.price > 0) {
        let discount = (new Big(1).minus(new Big(item.discountPercentage).div(new Big(100)))).toFixed(6)
        //折扣单价
        item.purchasePrice = (new Big(discount).times(new Big(item.price))).toFixed(2);
        //结算单价
        item.transactionPrice = (new Big(item.purchasePrice).times(exchangeRate)).toFixed(2);
        if (item.purchaseQuantity > 0) {
          item.sumPrice = (new Big(item.purchasePrice ).times(new Big(item.purchaseQuantity))).toFixed(2);
          item.sumPurchasePrice =  (new Big(item.transactionPrice).times(new Big(item.purchaseQuantity))).toFixed(2);
          item.sumTariffAmount =  (new Big(item.tariffAmount ).times( new Big(item.purchaseQuantity))).toFixed(2);
        }
      }
      //取整 + 拼接 币种后缀
      //折扣单价
     /* item.discountPrice = this.toFixedPrice(item.discountPrice==null?0:item.discountPrice,0);
      //结算单价
      item.purchasePrice = this.toFixedPrice(item.purchasePrice==null?0:item.purchasePrice,2);
      item.sumPrice = this.toFixedPrice(item.sumPrice==null?0:item.sumPrice,0);
      item.sumPurchasePrice = this.toFixedPrice(item.sumPurchasePrice==null?0:item.sumPurchasePrice,0);
      item.sumTariffAmount = this.toFixedPrice(item.sumTariffAmount==null?0:item.sumTariffAmount,0);*/


    },
    //
    formatAmount(amount,currency){
      return amount+'  '+currency
    },
    toFixedPrice(value,num){
      if (value){
        return toFixed(value,num)
      }
      return 0;
    },
    //跳转
    skip(name) {
      this.productQueryParams = {
        productId:this.productForm.productId,
        warehouseType: this.logo.warehouseType,
        skuStockId : this.productForm.productSkuId,
        isRemovable : this.productForm.isRemovable,
        productType:this.productForm.productType,
        productIsRemovable:this.productForm.productIsRemovable,
        purchaseType:0}
      console.log('productQueryParams',this.productQueryParams)
      this.commonVisible = true
      if (name ==='marketingResearch'){
        this.dialogTitle = '市场调查'
        this.marketing =true
          this.purchase =false
          this.marketStatistics =false
      }else if (name === 'purchaseRecord') {
        this.dialogTitle = '采购记录'
        this.marketing =false
          this.purchase =true
          this.marketStatistics =false
      }else {
        this.dialogTitle = '销售统计'
        this.marketing =false
          this.purchase =false
          this.marketStatistics =true
      }
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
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
    setProduct(){

      if (!this.productForm.purchaseQuantity || this.productForm.purchaseQuantity == ''||this.productForm.purchaseQuantity == 0) {
        this.msgError('请输入采购数量！')
        return
      }
      if (!this.productForm.price || this.productForm.price == ''||this.productForm.price == 0) {
        this.msgError('请输入交易单价！')
        return
      }
      if ((!this.productForm.discountPercentage || this.productForm.discountPercentage == ''||this.productForm.discountPercentage == 0) &&this.logo.discountType==1) {
        this.$confirm('当前商品单品折扣为0, 是否继续?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$emit("setProduct", this.productForm);
          this.allProductInfo=false
          this.productInfo=false
        }).catch(() => {
        });
      }else{
        this.allProductInfo=false
        this.productInfo=false
        this.$emit("setProduct", this.productForm);
      }
    },

    handleCurrentData(row) {
      this.selectedProduct = row;
      let tableDataList = this.logo.tableDataList
      let isExists = false
      if(tableDataList && tableDataList.length>0){
        tableDataList.forEach(item=>{
          if (!item.productSkuId) {
            if (item.productId == row.id) {
              isExists = true;
              return;
            }
          }

        })}
        if (isExists) {
          this.msgError(row.name+'已经在列表中');
          return
        }else{
          //获取商品详细 ,判断是否为多规格的商品
          this.getProductDetail(row.id);
        }
    },

    selectProductSku(row) {
      this.selectedProductSku = row;
      let tableDataList = this.logo.tableDataList
      let isExists = false
      if(tableDataList && tableDataList.length>0) {
        tableDataList.forEach(item => {
          if (item.productSkuId == this.selectedProductSku.id && item.productId == this.productDetail.id) {
            isExists = true
            return;
          }
        })
      }
        if (isExists) {
          this.msgError(this.productDetail.name+this.selectedProductSku.spDataName+'已经在列表中');
          return
        }else{
          this.productForm.productId = this.productDetail.id
          this.productForm.packingQty = this.productDetail.packingQty
          this.productForm.productName = this.productDetail.name
          this.productForm.productSn = this.productDetail.productSn
          this.productForm.unitId = this.productDetail.unit
          this.productForm.productType = this.productDetail.productType
          this.productForm.isRemovable = this.productDetail.isRemovable
          //this.productForm.specType = this.productDetail.specType
          this.productForm.productSkuId = this.selectedProductSku.id
          this.productForm.unitCost = this.selectedProductSku.unitCost
          this.productForm.spDataName = this.selectedProductSku.spDataName
          this.productForm.purchaseQty = this.selectedProductSku.purchaseQty
          this.productForm.toPurchaseQty = this.selectedProductSku.toPurchaseQty
          this.productForm.stockCountQty = this.selectedProductSku.stockCountQty
          this.productForm.lowPurchaseUniPrice = this.selectedProductSku.lowPurchaseUniPrice
          this.productForm.highPurchaseUniPrice = this.selectedProductSku.highPurchaseUniPrice
          this.productForm.enPrimeurPrice = this.selectedProductSku.enPrimeurPrice
          this.productForm.deliveryQuantity = 0
          this.productForm.completeQuantity = 0
          this.initProductInfo()
          //this.$emit("setProduct", {'product': this.productDetail, 'productSku' : this.selectedProductSku });
          this.dialogVisibleSku = false;
          this.productInfo=true
        }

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
    cleanValue(value){
      this.listQuery.id = value.replace(/[^\d]/g,'');
      return value.replace(/[^\d]/g,'');
    },
  }
}
</script>
<style scoped>
.input{
  width: 120px;
}
</style>



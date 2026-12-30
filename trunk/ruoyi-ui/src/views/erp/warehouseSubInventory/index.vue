<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="仓库" prop="warehouseName">
        <el-select v-model="queryParams.warehouseId" placeholder="请选择仓库" filterable >
          <el-option
            v-for="item in warehouseIdOptions"
            :key="item.key"
            :label="item.value"
            :value="parseInt(item.key)">
            <span style="float: left">{{ item.value }}</span>
            <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName}}</span>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="子仓库" prop="warehouseSubId">
        <el-select v-model="queryParams.warehouseSubId" placeholder="请选择子仓库" filterable clearable>
          <el-option
            v-for="item in warehouseSubOptions"
            :key="item.key"
            :label="item.value"
            :value="parseInt(item.key)">
            <span style="float: left">{{ item.value }}</span>
            <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName}}</span>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="上架状态" prop="onSaleStatus">
        <el-select v-model="queryParams.onSaleStatus" placeholder="请选择上架状态" filterable>
          <el-option
            v-for="item in onSaleStatusEnum"
            :key="item.code"
            :label="item.name"
            :value="item.code">
            <span>{{ item.name }}</span>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="商品名称" prop="productName">
        <el-input
          v-model="queryParams.productName"
          placeholder="请输入商品名称"
          clearable
          size="small"
         >

        </el-input>
      </el-form-item>
      <el-form-item label="规格" prop="productSkuName">
        <el-input
          v-model="queryParams.productSkuName"
          placeholder="请输入规格"

          size="small"
        />
      </el-form-item>
      <el-form-item label="商品编号" prop="productId">
        <el-input
          v-model="queryParams.productId"
          placeholder="请输入商品编号"
          clearable
          @blur="cleanValue(queryParams.productId)"
          size="small"
         >
        </el-input>
      </el-form-item>
       <el-form-item label="商品货号" prop="productSn">
        <el-input
          v-model="queryParams.productSn"
          placeholder="请输入商品货号"
          clearable

          size="small"
         >
        </el-input>
      </el-form-item>
      <el-form-item label="总库存数" prop="inventoryMin">
        <el-input
          v-model="queryParams.inventoryMin"
          placeholder="总库存数最小值"
          clearable
          size="small"
          style="width: 140px"
          @blur="cleanMinValue(queryParams.inventoryMin)"
        >
        </el-input>
        -
        <el-input
          v-model="queryParams.inventoryMax"
          placeholder="总库存数最大值"
          clearable
          size="small"
          style="width: 140px"
          @blur="cleanMaxValue(queryParams.inventoryMax)"
        >
        </el-input>
      </el-form-item>
      <el-form-item label="成本价" prop="inventoryMin" v-if="showCostPrice">
        <el-input
          v-model="queryParams.costMin"
          placeholder="成本价最小值"
          clearable
          size="small"
          style="width: 140px"
          oninput="value=value.replace(/[^\d]/g,'')"
        >
        </el-input>
        -
        <el-input
          v-model="queryParams.costMax"
          placeholder="成本价最大值"
          clearable
          size="small"
          style="width: 140px"
          oninput="value=value.replace(/[^\d]/g,'')"
        >
        </el-input>
      </el-form-item>
      <el-form-item label="年份" prop="productSn">
        <el-input
          v-model="queryParams.years"
          placeholder="请输入年份"
          clearable

          size="small"
        >
        </el-input>
      </el-form-item>
      <el-form-item label="产地" prop="productSn">
        <el-input
          v-model="queryParams.origin"
          placeholder="请输入产地"
          clearable

          size="small"
        >
        </el-input>
      </el-form-item>
      <el-form-item label="商品分类：">
        <el-cascader
          clearable
          filterable
          v-model="selectProductCateValue"
          :options="productCateOptions" style="width: 203px">
        </el-cascader>
      </el-form-item>
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

   <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['erp:subinventory:export']"
        >导出</el-button>
      </el-col>
	  <!--right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar -->
    </el-row>

    <el-table v-loading="loading" :data="inventoryList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" v-if="false" />
      <el-table-column label="单位" align="center" prop="id" v-if="false"/>
      <el-table-column label="仓库" align="center" prop="warehouseId" :formatter="warehouseIdFormat" width="100"  />
      <el-table-column label="子仓库" align="center" prop="warehouseSubName"  width="100"  />
      <el-table-column label="商品名称" align="center" prop="productName" width="350">
        <template slot-scope="scope">
          <span  style="white-space: pre-wrap">{{scope.row.productName}}</span >
        </template>
      </el-table-column>
      <el-table-column label="规格" align="center" prop="productSku" :formatter="skuStockIdFormat" width="150"/>
      <el-table-column label="商品分类" align="center" prop="productCategoryName" width="100"/>
      <el-table-column label="上架状态" align="center" prop="onSaleStatus" width="75">
        <template slot-scope="scope">
          {{ scope.row.onSaleStatus | formatOnSaleStatus }}
        </template>
      </el-table-column>
      <el-table-column label="可用库存" align="center" prop="stockQuantity" :formatter="stockQuantityFormat" width="80"  />
      <el-table-column label="冻结库存" align="center" prop="lockQuantity" :formatter="lockQuantityFormat" width="80"  />
      <el-table-column label="组装库存" align="center" prop="constituteQuantity" width="80">
        <template slot-scope="scope">
          {{ scope.row.constituteQuantity ? scope.row.constituteQuantity : 0 }}
        </template>
      </el-table-column>
      <el-table-column label="总库存" align="center" prop="constituteQuantity" width="80">
        <template slot-scope="scope">
          {{ scope.row.stockQuantity + scope.row.lockQuantity + scope.row.constituteQuantity }}
        </template>
      </el-table-column>
      <el-table-column label="上次盘点数" align="center" prop="lastCheckQuantity" width="90">
        <template slot-scope="scope">
          {{ scope.row.lastCheckQuantity + scope.row.lastCheckLockQuantity + scope.row.lastCheckConstituteQuantity }}
        </template>
      </el-table-column>
      <el-table-column label="成本价" align="center" prop="unitCost" width="80"  v-if="showCostPrice" />
      <el-table-column label="单支成本价" align="center" prop="singleCostPrice" width="100" v-if="showCostPrice"  /><!-- v-hasPermi="['erp:costPrice:view']" -->
      <el-table-column label="会员价" align="center" prop="productPrice" width="80" v-if="showCostPrice"/>
      <el-table-column label="初级加盟价" align="center" prop="agentPrice" width="100" v-if="showCostPrice"/>
      <el-table-column label="高级加盟价" align="center" prop="secAgentPrice" width="100" v-if="showCostPrice"/>
      <el-table-column label="区域加盟价" align="center" prop="regionalAgentPrice" width="100" v-if="showCostPrice"/>
      <el-table-column label="省级加盟价" align="center" prop="provincialAgentPrice" width="100" v-if="showCostPrice" />
      <el-table-column label="商品类型" align="center" prop="productType"  width="75">
        <template slot-scope="scope">
          {{ scope.row.productType | formatProductType }}
        </template>
      </el-table-column>
      <el-table-column label="商品编号" align="center" prop="productId" width="75"   />
      <el-table-column label="商品货号" align="center" prop="productSn" width="120"   />
      <el-table-column label="单位" align="center" prop="unitId" :formatter="unitIdFormat" width="50"  />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="180" >
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleInventoryHistory(scope.row)"
          >子仓库库存流水</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />
    <br><br><br>

    <el-dialog title="选择仓库" :visible.sync="warehouseOpen" width="60" center append-to-body>
        <warehouse-query   @setWarehouse="setWarehouse" >
        </warehouse-query>
    </el-dialog>
    <el-dialog title="选择商品" :visible.sync="productOpen" width="60" center append-to-body>
        <product-query ref="productDialog"   @setProduct="setProduct" :logo="productQueryParams" :warehouseType="queryParams.warehouseType" >
        </product-query>
    </el-dialog>

     <!--库存流水  -->
    <el-dialog :title="title" :visible.sync="inventoryHistoryOpen"  append-to-body width="90%">
      <inventory_history_components  :logo="inventoryHistoryQueryParams"   v-bind:z-index="1" ref="inventoryHistoryDialog"></inventory_history_components>
    </el-dialog>

    <el-dialog title="销售库存分配" :visible.sync="allocateSalesInventoryOpen"  append-to-body width="70%">
      <el-table :data="allocateInventoryDataList" border  >
        <el-table-column label="仓库名称" align="center" prop="warehouseId" :formatter="warehouseIdFormat"/>
        <el-table-column label="商品编号" align="center" prop="productId" />
        <el-table-column label="商品名称" align="center" prop="productName" />
        <el-table-column label="仓库可用库存" align="center" prop="stockQuantity" />
        <el-table-column label="仓库冻结库存" align="center" prop="lockQuantity" />
        <el-table-column label="现有销售库存" align="center" prop="existingSalesInventory" />
        <el-table-column label="分配销售库存" align="center" prop="salesInventory">
          <template slot-scope="scope">
            <el-input-number style="width: 150px" v-model="scope.row.salesInventory" controls-position="right" @change="countAllocateInventoryChange(scope.row)"></el-input-number>
          </template>
        </el-table-column>
      </el-table>
      <div style="clear: both;"></div>
      <div slot="footer">
        <el-button  size="small" @click="allocateSalesInventoryOpen = false">取 消</el-button>
        <el-button  size="small" type="primary" @click="toSaveSalesInventory()" v-preventReClick :loading="saveLoading">确 定</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>

import WarehouseQuery from '@/views/erp/components/WarehouseQuery';
import ProductQuery from '@/views/erp/components/ProductQuery';
import inventoryHistoryComponents from "@/views/erp/components/subInventoryHistoryComponents";
import { listWarehouse, checkShowCostPrice} from "@/api/erp/warehouse";
 // import { listInventory, getInventory, exportInventory, saveSalesInventory } from "@/api/erp/inventory";
import { listInventory, getInventory, exportInventory, saveSalesInventory } from "@/api/erp/warehouseSubInventory";
import {listAllUnit} from "@/api/erp/unit";
import { InventoryProductType, onSaleStatusEnum } from '@/enums/erp/ErpInventoryEnum'
import { fetchListWithChildren } from '@/api/shop/productCate'
import { listWarehouseSub,listWarehouseSubModel } from "@/api/erp/warehouseSub";


export default {
  name: "WarehouseSubInventoryIndex",
  components: {
    WarehouseQuery, ProductQuery, "inventory_history_components": inventoryHistoryComponents
  },
  data() {
    return {
      onSaleStatusEnum: onSaleStatusEnum,
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 库存表格数据
      inventoryList: [],
      // 弹出层标题
      title: "",
      // 是否显示仓库弹出层
      warehouseOpen: false,
      // 是否显示商品弹出层
      productOpen: false,
      //库存流水窗口
      inventoryHistoryOpen:false,
      // 库存流水查询条件
      inventoryHistoryQueryParams : {},
      // 单位id字典
      idOptions: [],
      // 仓库id字典
      warehouseIdOptions: [],
      warehouseTypeOptions:[],
      // 商品id字典
      productIdOptions: [],
      // 规格id字典
      skuStockIdOptions: [],
      // 库存数字典
      stockQuantityOptions: [],
      // 冻结数字典
      lockQuantityOptions: [],
      // 上次盘点数字典
      lastCheckQuantityOptions: [],
      //子仓库字典
      warehouseSubOptions: [],
      warehouseSubShowOptions: [],
      // 单位id字典
      unitIdOptions: [],
      //商品查询参数
      productQueryParams:{},
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        warehouseId: null,
        warehouseName: null,
        warehouseType: null,
        productId: null,
        productName: null,
        skuStockId: null,
        skuStockName: null,
        stockQuantity: null,
        lockQuantity: null,
        lastCheckQuantity: null,
        unitId: null,
        all: true,
        inventoryMin: null,
        inventoryMax: null,
        costMin: null,
        costMax: null,
        years: null,
        origin: null,
        productCategoryId: null,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
      },
      //分配销售库存弹窗
      allocateSalesInventoryOpen: false,
      allocateInventoryDataList:[],
      allocateInventoryData: {
        id: null,
        warehouseId: null,
        stockQuantity: null,
        lockQuantity: null,
        salesInventory: null,
        productId: null,
        existingSalesInventory: null,
        productName: null,
      },
      saveLoading: false,
      productCateOptions:[],
      selectProductCateValue:null,
      showCostPrice : false
    };
  },
  created() {



    this.getList();
    this.getUnitOptions();
    this.getProductCateList();

          //获取仓库类型
      this.getDicts("sys_warehouse_type").then(response => {
         this.warehouseTypeOptions = response.data;
        //获取仓库列表
         this.getWarehouseOptions(this.warehouseTypeOptions);
      });
    // this.getWarehouseOptions();


    this.toCheckShowCostPrice();
    console.info("is_show_cost_price", this.showCostPrice);

  },
  watch: {
    selectProductCateValue: function (newValue) {
      if (newValue != null && newValue.length == 2) {
        this.queryParams.productCategoryId = newValue[1];
      } else {
        this.queryParams.productCategoryId = null;
      }

    }
  },
  filters: {
    formatOnSaleStatus(code) {
      for (const o of onSaleStatusEnum) {
        if (o.code === code) {
          return o.name
        }
      }
    },
    formatProductType(code) {
      for (const o of InventoryProductType) {
        if (o.code === code) {
          return o.name
        }
      }
    }
  },
  methods: {
    /** 查询库存列表 */
    getList() {
      if (this.queryParams.productSkuName == '') {
          this.queryParams.productSkuName = null;
      }
      this.loading = true;
      listInventory(this.queryParams).then(response => {
        console.log('listInventory', response.rows)
        this.total = response.total;
        this.inventoryList = response.rows;
        this.loading = false;
      });
    },
    // 单位id字典翻译
    idFormat(row, column) {
      return row.id;
    },
    // 仓库id字典翻译
    warehouseIdFormat(row, column) {
     if (this.warehouseIdOptions) {

          var len = this.warehouseIdOptions.length;
          for (var i = 0; i < len; i ++) {
            if (this.warehouseIdOptions[i].key == row.warehouseId) {
              return this.warehouseIdOptions[i].value;
            }
          }
      }
      return row.warehouseId;
    },
    // 商品id字典翻译
    productIdFormat(row, column) {
      return row.productId;
    },
    // 规格id字典翻译
    skuStockIdFormat(row, column) {
       var sku = '';
      if (row.productSku) {
        var obj = eval(row.productSku);

        console.log('obj len '  + obj.length);

        for (var i=0; i<obj.length;i++) {
            sku = sku +  obj[i].key + ': ' + obj[i].value + ' ';
        }
      }
      return sku;
    },
    // 库存数字典翻译
    stockQuantityFormat(row, column) {
      return row.stockQuantity;
    },
    // 冻结数字典翻译
    lockQuantityFormat(row, column) {
      return row.lockQuantity;
    },
    // 上次盘点数字典翻译
    lastCheckQuantityFormat(row, column) {
      return row.lastCheckQuantity;
    },
    // 单位id字典翻译
    unitIdFormat(row, column) {
      if (this.unitIdOptions) {
          var keyArr = Object.keys(this.unitIdOptions);
          var valueArr = Object.values(this.unitIdOptions);
          var unitLen = keyArr.length;
          for (var i = 0; i < unitLen; i ++) {
            if (keyArr[i] == row.unitId) {
              return valueArr[i];
            }
          }
      }
      return row.unitId;
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        warehouseId: null,
        productId: null,
        skuStockId: null,
        stockQuantity: null,
        lockQuantity: null,
        lastCheckQuantity: null,
        unitId: null
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.queryParams={
        pageNum: 1,
        pageSize: 10,
        warehouseId: null,
        warehouseName: null,
        warehouseType: null,
        productId: null,
        productName: null,
        skuStockId: null,
        skuStockName: null,
        stockQuantity: null,
        lockQuantity: null,
        lastCheckQuantity: null,
        unitId: null,
        all: true,
        inventoryMin: null,
        inventoryMax: null,
        costMin: null,
        costMax: null,
        years: null,
        origin: null,
        productCategoryId: null,
      };
      this.selectProductCateValue = null;
      this.productQueryParams = {};
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },

    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getInventory(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改库存";
      });
    },

    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有库存数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportInventory(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    },
    setWarehouse(warehouse){
      this.queryParams.warehouseId = warehouse.id;
      this.queryParams.warehouseName = warehouse.name;
      this.queryParams.warehouseType = warehouse.type;
      this.warehouseOpen = false;
    },
    setProduct(product){

      this.queryParams.productId = product.product.id;
      this.queryParams.productName = product.product.name;
      this.queryParams.skuStockId = product.productSku.id;
      this.queryParams.skuStockName = product.productSku.spDataName;

      this.productOpen = false;
    },
    handleQueryWareHouse() {
       this.warehouseOpen = true;
    },
    handleQueryProduct() {
      this.productQueryParams = {};
      this.productQueryParams.warehouseType = this.queryParams.warehouseType;
       this.productOpen = true;
        console.log('queryParams.warehouseType  ' + this.queryParams.warehouseType);
     //  this.$refs.productDialog.getList(this.queryParams.warehouseType);
    },
    getUnitOptions() {
      listAllUnit().then(response => {
           this.unitIdOptions = response.data;
      });
    },
    /** 查看库存流水 */
    handleInventoryHistory(row) {
      const ids = row.id || this.ids;
      this.inventoryHistoryOpen = true;

      this.title="子仓库库存流水";
      var queryInventoryHistoryParams = {pageNum :1, pageSize:10};
      queryInventoryHistoryParams.warehouseId = row.warehouseId;
      queryInventoryHistoryParams.warehouseSubId = row.warehouseSubId;
      queryInventoryHistoryParams.productId = row.productId;
      if (row.skuStockId == null) {
        queryInventoryHistoryParams.skuStockId = -99;
      } else {
        queryInventoryHistoryParams.skuStockId = row.skuStockId;
      }

      if (row.unitId == null) {
        queryInventoryHistoryParams.unitId = -99;
      } else {
        queryInventoryHistoryParams.unitId = row.unitId;
      }

      queryInventoryHistoryParams.unitId = row.unitId;
      this.inventoryHistoryQueryParams = queryInventoryHistoryParams;

    },
    //分配销售库存
    allocateSalesInventory(row) {
      this.allocateInventoryDataList = [];
      this.allocateInventoryData.id = row.id;
      this.allocateInventoryData.stockQuantity = row.stockQuantity;
      this.allocateInventoryData.lockQuantity = row.lockQuantity;
      this.allocateInventoryData.warehouseId = row.warehouseId;
      this.allocateInventoryData.productId = row.productId;
      this.allocateInventoryData.productName = row.productName;
      this.allocateInventoryData.existingSalesInventory = row.salesInventory == null ? 0 : row.salesInventory;
      this.allocateInventoryData.salesInventory = 0;
      this.allocateInventoryDataList.push(this.allocateInventoryData);
      this.allocateSalesInventoryOpen = true;
    },
    toCheckShowCostPrice() {
      var that = this;
      checkShowCostPrice().then(response => {
        console.info('checkShowCostPrice', response);
        if (response.data) {
          that.showCostPrice = true;
        }
      });
    },
    getWarehouseOptions(warehouseTypeOptions){

         var warehouseQueryParams = {pageNum:0, pageSize:99999999};
        listWarehouse(warehouseQueryParams).then(response => {
            var warehouseList = response.rows;
            var len = warehouseList.length;
            var optionObj = null;
            var optionArr = [];
            var enableArr = [];
            for (var i=0;i<len;i++) {
                  optionObj = {};
                  optionObj.key = warehouseList[i].id;
                  optionObj.value = warehouseList[i].name;
                  optionObj.type = warehouseList[i].type;
                  for (var a=0;a < warehouseTypeOptions.length; a++) {
                      if (warehouseTypeOptions[a].dictValue == optionObj.type) {
                         optionObj.typeName = warehouseTypeOptions[a].dictLabel;
                      }
                  }
                  if (warehouseList[i].status == 1) {//有效
                      enableArr.push(optionObj);
                  }
                  optionArr.push(optionObj);
            }
            this.warehouseIdOptions = optionArr;
          this.getWarehouseSubOptions(this.warehouseIdOptions);
        });
      },
    cleanValue(value){
      this.queryParams.productId = value.replace(/[^\d]/g,'');
      return value.replace(/[^\d]/g,'');
    },
    countAllocateInventoryChange(row) {
      if (row.salesInventory > row.stockQuantity) {
        this.msgError("分配库存不能大于可用库存")
        return;
      }
      if (this.allocateInventoryData.salesInventory < 0) {
        if (Math.abs(this.allocateInventoryData.salesInventory) > this.allocateInventoryData.existingSalesInventory) {
          this.msgError("减少库存大于现有销售库存");
          return;
        }
      }
    },
    toSaveSalesInventory() {
      if (this.allocateInventoryData.salesInventory === 0) {
        this.msgError("分配库存不能为0")
        return;
      }
      if (this.allocateInventoryData.salesInventory > this.allocateInventoryData.stockQuantity) {
        this.msgError("分配库存不能大于可用库存")
        return;
      }
      if (this.allocateInventoryData.salesInventory < 0) {
        if (Math.abs(this.allocateInventoryData.salesInventory) > this.allocateInventoryData.existingSalesInventory) {
          this.msgError("减少库存大于现有销售库存");
          return;
        }
      }
      let params = {
        id: this.allocateInventoryData.id,
        salesInventory: this.allocateInventoryData.salesInventory
      }
      this.saveLoading = true;
      saveSalesInventory(params).then(response => {
        if (response.code === 200) {
          this.msgSuccess("分配成功");
          this.allocateSalesInventoryOpen = false
          this.getList();
          this.saveLoading = false
        }
      })
    },
    cleanMinValue(value){
      this.queryParams.inventoryMin = value.replace(/[^\d]/g,'');
      return value.replace(/[^\d]/g,'');
    },
    cleanMaxValue(value){
      this.queryParams.inventoryMax = value.replace(/[^\d]/g,'');
      return value.replace(/[^\d]/g,'');
    },
    getProductCateList() {
      fetchListWithChildren().then(response => {
        let list = response.data;
        this.productCateOptions = [];
        for (let i = 0; i < list.length; i++) {
          let children = [];
          if (list[i].children != null && list[i].children.length > 0) {
            for (let j = 0; j < list[i].children.length; j++) {
              children.push({label: list[i].children[j].name, value: list[i].children[j].id});
            }
          }
          this.productCateOptions.push({label: list[i].name, value: list[i].id, children: children});
        }
      });
    },
    getWarehouseSubOptions(warehouseIdOptions) {
      let queryParam = {pageNum : 1, pageSize : 999999};
      listWarehouseSub(queryParam).then(response => {
        const warehouseSubList = response.rows;
        const len = warehouseSubList.length;
        let optionObj = null;
        const optionArr = [];
        this.warehouseSubOptions = [];
        if (len > 0) {
          for (let i = 0; i < len; i++) {
            optionObj = {};
            optionObj.key = warehouseSubList[i].id;
            optionObj.value = warehouseSubList[i].name;
            for (let a = 0; a < warehouseIdOptions.length; a++) {
              if (warehouseIdOptions[a].key === warehouseSubList[i].warehouseId) {
                optionObj.typeName = warehouseIdOptions[a].value
              }
            }
            optionArr.push(optionObj);
            this.warehouseSubShowOptions.push(warehouseSubList[i]);
          }
          this.warehouseSubOptions = optionArr;
        }
      })
    },
  }
};
</script>

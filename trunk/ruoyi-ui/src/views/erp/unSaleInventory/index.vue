<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="创建时间" prop="createTimeRange">
        <el-date-picker
          v-model="createTimeRange"
          size="small"
          style="width: 240px"
          clearable
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
<!--        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>-->
      </el-form-item>
    </el-form>

   <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['erp:unSaleInventory:export']"
        >导出</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="inventoryList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" v-if="false" />
      <el-table-column label="单位" align="center" prop="id" v-if="false"/>
      <el-table-column label="仓库" align="center" prop="warehouseId" :formatter="warehouseIdFormat" width="100"  />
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
      <el-table-column label="销售库存" align="center" prop="salesInventory" width="80" >
        <template slot-scope="scope">
          {{scope.row.salesInventory||0}}
        </template>
      </el-table-column>
      <el-table-column label="已采购数" align="center" prop="purchaseQuantity" width="80" >
        <template slot-scope="scope">
          {{scope.row.purchaseQuantity||0}}
        </template>
      </el-table-column>
      <el-table-column label="在途数" align="center" prop="deliveryQuantity" width="80"  >
        <template slot-scope="scope">
          {{scope.row.deliveryQuantity||0}}
        </template>
      </el-table-column>
      <el-table-column label="成本价" align="center" prop="unitCost" width="80"  v-if="showCostPrice" :formatter="priceFormat" />
      <el-table-column label="单支成本价" align="center" prop="singleCostPrice" width="100" v-if="showCostPrice" :formatter="priceFormat" />
      <!-- v-hasPermi="['erp:costPrice:view']" -->
      <el-table-column label="会员价" align="center" prop="productPrice" width="80" v-if="showCostPrice" />
      <el-table-column label="初级加盟价" align="center" prop="agentPrice" width="100"  v-if="showCostPrice" />
      <el-table-column label="高级加盟价" align="center" prop="secAgentPrice" width="100" v-if="showCostPrice" />
      <el-table-column label="区域加盟价" align="center" prop="regionalAgentPrice" width="100" v-if="showCostPrice"  />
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
          >库存流水</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-if="scope.row.warehouseId != franchiseeWarehouseId"
            @click="allocateSalesInventory(scope.row)"
          >分配销售库存</el-button>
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
import inventoryHistoryComponents from "@/views/erp/components/inventoryHistoryComponents";
  import { listWarehouse, checkShowCostPrice4UnSale} from "@/api/erp/warehouse";
import { unSaleList, getInventory, exportUnSaleInventory, saveSalesInventory } from "@/api/erp/inventory";
import {listAllUnit} from "@/api/erp/unit";
import { InventoryProductType, onSaleStatusEnum } from '@/enums/erp/ErpInventoryEnum'
import { fetchListWithChildren } from '@/api/shop/productCate'
import {getConfigValue} from "@/api/system/config";


export default {
  name: "InventoryIndex",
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
      createTimeRange: [],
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
      // 单位id字典
      unitIdOptions: [],
      //商品查询参数
      productQueryParams:{},
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        createBeginTime: null,
        createEndTime: null,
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
      showCostPrice : false,
      //加盟商id
      franchiseeWarehouseId:null,
    };
  },
  created() {
    //获取加盟商id
    getConfigValue('franchisee.warehouse.id').then(response=>{
      console.log('getConfigKeyUnverified',response.msg)
      this.franchiseeWarehouseId = response.msg
    })
    this.setDefaultTimeRange()
    this.getList();
    this.getUnitOptions();
    this.getProductCateList();
    //获取仓库类型
    this.getDicts("sys_warehouse_type").then(response => {
      this.warehouseTypeOptions = response.data;
      //获取仓库列表
      this.getWarehouseOptions(this.warehouseTypeOptions);
    });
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
      this.loading = true;
      this.addDateRange(this.createTimeRange)
      unSaleList(this.queryParams).then(response => {
        console.log('unSaleList', response.rows)
        this.total = response.total;
        this.inventoryList = response.rows;
        this.loading = false;
      });
    },
    // 设置创建时间默认时间段
    /*setDefaultTimeRange() {
      let myDate = new Date()
      // 上个月的今天
      let lastTime = myDate.getTime() - 1000 * 3600 * 24 * 30;
      let d = new Date(lastTime)
      const last = {
        yyyy: d.getFullYear(),
        MM: +d.getMonth() + 1 < 10 ? '0' + (+d.getMonth() + 1) : d.getMonth(),
        dd: d.getDate() - 1 < 10 ? '0' + (d.getDate() - 1) : d.getDate() - 1
      }
     const current = {
        yyyy: myDate.getFullYear(),
        MM: +myDate.getMonth() + 1 < 10 ? '0' + (+myDate.getMonth() + 1) : myDate.getMonth(),
        dd: myDate.getDate() < 10 ? '0' + myDate.getDate() : myDate.getDate()
      }
      let lastDate = `${last.yyyy}-${last.MM}-${last.dd}`
      let currentDate = `${current.yyyy}-${current.MM}-${current.dd}`
      this.createTimeRange =  [lastDate, currentDate]
    },*/
    setDefaultTimeRange() {
      const today = new Date();
      const lastMonthToday = new Date(today.getFullYear(), today.getMonth() - 1, today.getDate());
      const lastDate = lastMonthToday.toISOString().slice(0, 10);
      const currentDate = today.toISOString().slice(0, 10);
      this.createTimeRange = [lastDate, currentDate];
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
        createBeginTime: null,
        createEndTime: null,
      };
      this.createTimeRange = []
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

    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有未销售商品库存数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportUnSaleInventory(queryParams);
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
    //时间
    addDateRange(createTimeRange) {
      if (createTimeRange != null && createTimeRange !== '') {
        this.queryParams.createBeginTime = createTimeRange[0]
        this.queryParams.createEndTime = createTimeRange[1]
      }
    },
    /** 查看库存流水 */
    handleInventoryHistory(row) {
      const ids = row.id || this.ids;
      this.inventoryHistoryOpen = true;

      this.title="库存流水";
      var queryInventoryHistoryParams = {pageNum :1, pageSize:10};
      queryInventoryHistoryParams.warehouseId = row.warehouseId;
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
      checkShowCostPrice4UnSale().then(response => {
        console.info('checkShowCostPrice4UnSale', response);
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
    priceFormat(row, cloumn,val, index){
      if (!isNaN(val)) {
        return Number(val).toFixed(2)
      }
      return val
    }
  }
};
</script>

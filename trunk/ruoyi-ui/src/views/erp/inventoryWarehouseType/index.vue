<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="仓库类型" prop="warehouseType">
        <el-select v-model="queryParams.warehouseType" placeholder="请选择仓库类型" clearable size="small">
          <el-option
            v-for="dict in warehouseTypeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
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
      <el-form-item label="规格" prop="spData">
        <el-input
          v-model="queryParams.spData"
          placeholder="请输入规格"

          size="small"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="inventoryWarehouseTypeList">
      <el-table-column label="编号" align="center" prop="id" width="90" />
      <el-table-column label="商品编号" align="center" prop="productId"  width="90" />
      <el-table-column label="仓库类型" align="center" prop="warehouseType" :formatter="warehouseTypeFormat" width="100" />
      <el-table-column label="商品" align="center" prop="productName" />
      <el-table-column label="规格" align="center" prop="spData" :formatter="skuStockFormat" />
      <el-table-column label="库存数量" align="center" prop="stockQty" width="80" />
      <el-table-column label="单价" align="center" prop="unitCost" width="80" />
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />
    <el-dialog title="选择商品" :visible.sync="productOpen" width="60" center append-to-body>
        <product-query ref="productDialog"   @setProduct="setProduct" :logo="productQueryParams" :warehouseType="queryParams.warehouseType" >
        </product-query>
    </el-dialog>
  </div>
</template>

<script>
import { listInventoryWarehouseType, getInventoryWarehouseType } from "@/api/erp/inventoryWarehouseType";
import ProductQuery from '@/views/erp/components/InventoryWarehouseTypeProductQuery';

export default {
  name: "InventoryWarehouseTypeIndex",
  components: {
    "product-query" : ProductQuery
  },
  data() {
    return {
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
      // InventoryWarehouseType表格数据
      inventoryWarehouseTypeList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询商品弹出层
      productOpen : false,
      // 库存单价字典
      idOptions: [],
      //商品查询参数
      productQueryParams:{},
      // 仓库类型字典
      warehouseTypeOptions: [],
      // 产品ID字典
      procudtIdOptions: [],
      // 规格ID字典
      skuStockIdOptions: [],
      // 库存数量字典
      stockQtyOptions: [],
      // 库存单价字典
      unitCostOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        warehouseType: null,
        procudtId: null,
        productName:null,
        skuStockId: null,
        skuStockName:null,
        stockQty: null,
        unitCost: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        warehouseType: [
          { required: true, message: "仓库类型不能为空", trigger: "change" }
        ],
        procudtId: [
          { required: true, message: "产品ID不能为空", trigger: "blur" }
        ],
      }
    };
  },
  created() {
    this.getList();

    this.getDicts("sys_warehouse_type").then(response => {
      this.warehouseTypeOptions = response.data;
    });
  },
  methods: {
    /** 查询InventoryWarehouseType列表 */
    getList() {
      this.loading = true;
      listInventoryWarehouseType(this.queryParams).then(response => {
        this.inventoryWarehouseTypeList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 产品ID字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 仓库类型字典翻译
    warehouseTypeFormat(row, column) {
      return this.selectDictLabel(this.warehouseTypeOptions, row.warehouseType);
    },
    spDataFormat(row, column){
      return row.spData;
    },
    // 产品ID字典翻译
    procudtIdFormat(row, column) {
      return this.selectDictLabel(this.procudtIdOptions, row.procudtId);
    },
    // 规格ID字典翻译
    skuStockIdFormat(row, column) {
      return this.selectDictLabel(this.skuStockIdOptions, row.skuStockId);
    },
    // 库存数量字典翻译
    stockQtyFormat(row, column) {
      return this.selectDictLabel(this.stockQtyOptions, row.stockQty);
    },
    // 库存单价字典翻译
    unitCostFormat(row, column) {
      return this.selectDictLabel(this.unitCostOptions, row.unitCost);
    },

    // 表单重置
    reset() {
      this.form = {
        id: null,
        warehouseType: null,
        procudtId: null,
        procudtName: null,
        skuStockId: null,
        skuStockName: null,
        stockQty: null,
        unitCost: null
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
      this.queryParams.warehouseType = null;
      this.queryParams.productId = null;
      this.queryParams.productName = null;
      this.queryParams.skuStockId = null;
      this.queryParams.skuStockName = null;
      this.handleQuery();
    },
    //选择商品并返回数据
    setProduct(product){

      this.queryParams.productId = product.product.id;
      this.queryParams.productName = product.product.name;
      this.queryParams.skuStockId = product.productSku.id;
      this.queryParams.skuStockName = product.productSku.spDataName;

      this.productOpen = false;
    },
    handleQueryProduct() {
      this.productQueryParams = {};
      this.productQueryParams.warehouseType = this.queryParams.warehouseType;
      this.productOpen = true;
      console.log('queryParams.warehouseType  ' + this.queryParams.warehouseType);

    },
     skuStockFormat(row, column){
      let sp = JSON.parse(row.spData);
      let sku='';
      if (sp) {
        for (let l = 0; l < sp.length; l++) {
          sku = sku + "   " + sp[l].key + ":" + sp[l].value;
        }
      }
      return sku;
    },
  }
};
</script>

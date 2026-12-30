<template>
  <div class="app-container">
    <div class="app-container">
    <el-table v-loading="loading" :data="historyList" @selection-change="handleSelectionChange">
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="仓库" align="center" prop="warehouseId" :formatter="warehouseIdFormat" width="120"/>
      <el-table-column label="子仓库" align="center" prop="warehouseSubId" :formatter="warehouseSubIdFormat" width="120"/>
      <el-table-column label="商品" align="center" prop="productName"  width="250"/>
      <el-table-column label="规格" align="center" prop="skuStockId" :formatter="skuStockIdFormat" width="150"/>
<!--      <el-table-column label="采购价" align="center" prop="inPrice" width="90" :formatter="inPriceFormat" />-->
      <el-table-column label="成本价" align="center" prop="unitCost" width="90" v-if="showCostPrice" />
      <el-table-column label="单支成本价" align="center" prop="singleCostPrice" width="90" v-if="showCostPrice"  />
      <el-table-column label="变动前数量" align="center" prop="beforeQuantity" width="150" />
      <el-table-column label="变动数量" align="center" prop="changeQuantity" width="150" :formatter="changeQuantityFormat" />
      <el-table-column label="变动后数量" align="center" prop="afterQuantity" width="150" />

      <el-table-column label="变动前数量（冻结）" align="center" prop="lockBeforeQuantity" width="150" />
      <el-table-column label="变动数量（冻结）" align="center" prop="lockChangeQuantity" width="150" :formatter="changeLockQuantityFormat" />
      <el-table-column label="变动后数量（冻结）" align="center" prop="lockAfterQuantity"   width="150" />

      <el-table-column label="变动前数量（套装）" align="center" prop="constituteBeforeQuantity" width="150" />
      <el-table-column label="变动数量（套装）" align="center" prop="constituteChangeQuantity" width="150">
        <template slot-scope="scope">
          <span>{{ scope.row.constituteChangeQuantity | formatChangeQuantity }}</span>
        </template>
      </el-table-column>
      <el-table-column label="变动后数量（套装）" align="center" prop="constituteAfterQuantity"   width="150" />

      <el-table-column label="单位" align="center" prop="unitId" :formatter="unitIdFormat" />
      <el-table-column label="原始单类型" align="center" prop="sourceType" :formatter="sourceTypeFormat" width="100"/>
      <el-table-column label="原始单编号" align="center" prop="sourceId" width="100" />
       <el-table-column label="创建时间" align="center" prop="createTime" width="150">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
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
    </div>
  </div>
</template>

<script>
import { listHistory, getHistory } from "@/api/erp/inventoryHistory";
import {listHistory as  subListHistory} from "@/api/erp/warehouseSubInventoryHistory";


import {listAllUnit} from "@/api/erp/unit";
import {listWareHouse, checkShowCostPrice} from "@/api/erp/stockIn";
import {listWarehouseSub} from "@/api/erp/warehouseSub";

export default {
  name: "History",
  props: ['logo'],
  components: {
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
      // 库存历史（流水）表格数据
      historyList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      warehouseOpen : false,
      productOpen:false,
      createTimeDaterange : [],
      // 备注字典
      idOptions: [],
      // 仓库id字典
      warehouseIdOptions: [],
      // 子仓库id字典
      warehouseSubOptions: [],
      // 商品id字典
      productIdOptions: [],
      // 规格id字典
      skuStockIdOptions: [],
      // 原始单类型字典
      sourceTypeOptions: [],
      // 原始单id字典
      sourceIdOptions: [],
      // 变动前数量字典
      beforeQuantityOptions: [],
      // 变动数量字典
      changeQuantityOptions: [],
      // 变动后数量字典
      afterQuantityOptions: [],
      // 单位id字典
      unitIdOptions: [],
      // 备注字典
      remarkOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        warehouseId: null,
        productId: null,
        skuStockId: null,
        sourceType: null,
        sourceId: null,
        beforeQuantity: null,
        changeQuantity: null,
        afterQuantity: null,
        unitId: null,
      },
      showCostPrice : false,
      // 表单参数
      form: {},
      // 表单校验
      rules: {
      }
    };
  },
  filters: {
    formatChangeQuantity(changeQuantity){
      if (changeQuantity == null) {
        return '';
      }
      if (changeQuantity > 0) {
        return "+" + changeQuantity
      }
      if (changeQuantity === 0) {
        return ""
      }
      if (changeQuantity < 0) {
        return changeQuantity
      }
    },
  },
  created() {
    this.getList();

    this.getUnitOptions();
    this.getWarehouseOptions();
    this.getWarehouseSubOptions();

    this.getDicts("erp_form_type").then(response => {
      this.sourceTypeOptions = response.data;
    });

    this.toCheckShowCostPrice();

  },
    watch: {
    logo(val, newval) {
      console.log('new val ' + newval);
      //监听传输过来的值
      this.getList();
    }
  },
  methods: {
    /** 查询库存历史（流水）列表 */
    getList() {
      this.loading = true;
      this.queryParams = this.logo;
      //TODO获取子仓库库存流水
      // listHistory(this.queryParams).then(response => {
      subListHistory(this.queryParams).then(response => {
        console.log(response.rows)
        this.historyList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 仓库id字典翻译
    warehouseIdFormat(row, column) {
      if (this.warehouseIdOptions) {
          var keyArr = Object.keys(this.warehouseIdOptions);
          var valueArr = Object.values(this.warehouseIdOptions);
          var len = keyArr.length;
          for (var i = 0; i < len; i ++) {
            if (keyArr[i] == row.warehouseId) {
              return valueArr[i];
            }
          }
      }
      return row.warehouseId;
    },
    //子仓库ID字典翻译
    warehouseSubIdFormat(row, column) {
      if (this.warehouseSubOptions){
        let len = this.warehouseSubOptions.length;
        for (let i=0;i<len;i++){
          if (this.warehouseSubOptions[i].key == row.warehouseSubId){
            return this.warehouseSubOptions[i].value;
          }
        }
        return row.warehouseSubId;
      }
    },

    inPriceFormat(row, column){
      if (row.sourceType == 1){//进仓单
        return row.inPrice;
      }
      return null;
    },
    // 规格id字典翻译
    skuStockIdFormat(row, column) {
       var sku = '';
      if (row.productSku) {
        var obj = eval(row.productSku);

        for (var i=0; i<obj.length;i++) {
            sku = sku +  obj[i].key + ': ' + obj[i].value + ' ';
        }
      }
      return sku;
    },
    // 原始单类型字典翻译
    sourceTypeFormat(row, column) {
      return this.selectDictLabel(this.sourceTypeOptions, row.sourceType);
    },
    changeQuantityFormat(row, column){
      //return row.changeQuantity;
      if (row.changeQuantity == null) {
        return null;
      }
      if (row.changeQuantity < 0) {
        return row.changeQuantity;
      } else if (row.changeQuantity > 0 && row.beforeQuantity > row.afterQuantity) {
        return '- ' + row.changeQuantity;
      } else {
        return '+ ' + row.changeQuantity;
      }
    },
    changeLockQuantityFormat(row, column){
      //return row.changeQuantity;
      if (row.lockChangeQuantity < 0) {
        return row.lockChangeQuantity;
      } else if (row.lockChangeQuantity > 0 && row.lockBeforeQuantity > row.lockAfterQuantity) {
        return '- ' + row.lockChangeQuantity;
      } else {
        if (row.lockChangeQuantity){
          return '+ ' + row.lockChangeQuantity;
        }
      }
    },
    // 原始单id字典翻译
    sourceIdFormat(row, column) {
      return this.selectDictLabel(this.sourceIdOptions, row.sourceId);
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
      this.queryParams.warehouseId = null;
      this.queryParams.productId = null;
      this.queryParams.skuStockId = null;
      this.createTimeDaterange = [];
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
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
    getUnitOptions() {
      listAllUnit().then(response => {
           this.unitIdOptions = response.data;
      });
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
    getWarehouseOptions(){
      listWareHouse().then(response => {
           this.warehouseIdOptions = response.data;
      });
      this.getWarehouseSubOptions(this.warehouseIdOptions)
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
            optionObj.warehouseId = warehouseSubList[i].warehouseId;
            optionArr.push(optionObj);
          }
          this.warehouseSubOptions = optionArr;
        }
      })
    },
  }
};
</script>

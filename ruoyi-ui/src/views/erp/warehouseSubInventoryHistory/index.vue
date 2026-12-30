<template><!-- 子仓库 库存流水 -->
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="仓库" prop="warehouseName">
        <el-select v-model="queryParams.warehouseId" placeholder="请选择仓库" filterable>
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
      <el-form-item label="商品名称" prop="productName">
        <el-input
          v-model="queryParams.productName"
          placeholder="请输入商品名称"
          clearable
          size="small">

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
          size="small">
        </el-input>
      </el-form-item>
      <el-form-item label="原始单类型" prop="sourceType" label-width="100">
        <el-select v-model="queryParams.sourceType" placeholder="请选择原始单类型" clearable size="small">
          <el-option
            v-for="dict in sourceTypeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="原始单编号" prop="sourceId" label-width="100">
        <el-input
          v-model="queryParams.sourceId"
          placeholder="请输入原始单编号"
          clearable
          size="small"
          onkeyup="this.value=this.value.replace(/[^\d]/g,'');"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="创建时间" prop="createTime" label-width="100px" >
        <el-date-picker
          v-model="createTimeDaterange"
          size="small"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery"  v-hasPermi="['erp:inventoryHistory:query']"  >搜索</el-button>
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
          v-hasPermi="['erp:inventoryHistory:export']"
        >导出</el-button>
      </el-col>
	  <!-- <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar> -->
    </el-row>

    <el-table v-loading="loading" :data="historyList">
      <el-table-column label="编号" align="center" prop="id" width="60"/>
      <el-table-column label="仓库" align="center" prop="warehouseId" :formatter="warehouseIdFormat" width="100"/>
      <el-table-column label="子仓库" align="center" prop="warehouseSubName"  width="100"  />
      <el-table-column label="商品" align="center" prop="productName" width="250"/>
      <el-table-column label="规格" align="center" prop="skuStockId" :formatter="skuStockIdFormat" width="150"/>
<!--      <el-table-column label="采购价" align="center" prop="inPrice" width="90" :formatter="inPriceFormat"/>-->
<!--      <el-table-column label="成本价" align="center" prop="unitCost" width="90"  v-if="showCostPrice" />
      <el-table-column label="单支成本价" align="center" prop="singleCostPrice" width="90"  v-if="showCostPrice" />-->
      <el-table-column label="变动前数量" align="center" prop="beforeQuantity" width="90"/>
      <el-table-column label="变动数量" align="center" prop="changeQuantity" :formatter="changeQuantityFormat" width="80" />
      <el-table-column label="变动后数量" align="center" prop="afterQuantity" width="90"/>
      <el-table-column label="变动前数量（冻结）" align="center" prop="lockBeforeQuantity" width="140"></el-table-column>

      <el-table-column label="变动数量（冻结）" align="center" prop="lockChangeQuantity" :formatter="changeLockQuantityFormat" width="140" />

      <el-table-column label="变动后数量（冻结）" align="center" prop="lockAfterQuantity" width="140"/>
      <el-table-column label="变动前数量（套装）" align="center" prop="constituteBeforeQuantity" width="140" />

      <el-table-column label="变动数量（套装）" align="center" prop="constituteChangeQuantity" width="140">
        <template slot-scope="scope">
          <span>{{ scope.row.constituteChangeQuantity | formatChangeQuantity }}</span>
        </template>
      </el-table-column>

      <el-table-column label="变动后数量（套装）" align="center" prop="constituteAfterQuantity" width="140"/>
      <el-table-column label="商品类型" align="center" prop="productType" width="100">
        <template slot-scope="scope">
          {{ scope.row.productType | formatProductType }}
        </template>
      </el-table-column>
      <el-table-column label="商品编号" align="center" prop="productId" width="75"/>
      <el-table-column label="单位" align="center" prop="unitId" :formatter="unitIdFormat" width="90"/>
      <el-table-column label="原始单类型" align="center" prop="sourceType" :formatter="sourceTypeFormat" width="160"/>
      <el-table-column label="原始单编号" align="center" prop="sourceId" width="100"/>
      <el-table-column label="创建时间" align="center" prop="createTime" width="150">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="80">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleUpdate(scope.row)"
          >查看
          </el-button>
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

    <br>
    <br>
    <br>

    <!-- 添加或修改库存历史（流水）对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="仓库：" prop="warehouseId">
          {{form.warehouseName}}
        </el-form-item>
        <el-form-item label="子仓库：" prop="warehouseSubId">
          {{form.warehouseSubName}}
        </el-form-item>
        <el-form-item label="商品：" prop="productId" label-width="100px">
          {{form.productName}}
        </el-form-item>
        <el-form-item label="规格：" prop="skuStockName" label-width="100px">
          {{form.skuStockName}}
        </el-form-item>
        <el-form-item label="原始单类型：" prop="sourceType" label-width="100px">
            {{form.sourceTypeName}}
        </el-form-item>
        <el-form-item label="变动前数量：" prop="beforeQuantity" label-width="100px">
          {{form.beforeQuantity}}
        </el-form-item>
        <el-form-item label="变动数量：" prop="changeQuantity" label-width="100px">
          {{form.changeQuantity}}
        </el-form-item>
        <el-form-item label="变动后数量：" prop="afterQuantity" label-width="100px">
          {{form.afterQuantity}}
        </el-form-item>
        <el-form-item label="冻结数变动前数量：" prop="lockBeforeQuantity" label-width="100px">
          {{form.lockBeforeQuantity}}
        </el-form-item>
        <el-form-item label="冻结数变动数量：" prop="lockChangeQuantity" label-width="100px">
          {{form.lockChangeQuantity}}
        </el-form-item>
        <el-form-item label="冻结数变动后数量：" prop="lockAfterQuantity" label-width="100px">
          {{form.lockAfterQuantity}}
        </el-form-item>
        <el-form-item label="单位：" prop="unitId" label-width="100px">
          {{form.unitName}}
        </el-form-item>
        <el-form-item label="备注：" prop="remark" label-width="100px">
          {{form.remark}}
        </el-form-item>
        <el-form-item label="原始单编号：" prop="sourceId" label-width="100px">
          {{form.sourceId}}
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="cancel">返回</el-button>
      </div>
    </el-dialog>

    <el-dialog title="选择仓库" :visible.sync="warehouseOpen" width="60" center append-to-body>
        <warehouse-query   @setWarehouse="setWarehouse" >
        </warehouse-query>
    </el-dialog>
    <el-dialog title="选择商品" :visible.sync="productOpen" width="60" center append-to-body>
        <product-query ref="productDialog"   @setProduct="setProduct" :logo="productQueryParams" :warehouseType="queryParams.warehouseType" >
        </product-query>
    </el-dialog>
  </div>
</template>

<script>
import { listHistory, getHistory,  exportHistory } from "@/api/erp/warehouseSubInventoryHistory";

import WarehouseQuery from '@/views/erp/components/WarehouseQuery';
import ProductQuery from '@/views/erp/components/ProductQuery';

import {listAllUnit} from "@/api/erp/unit";
import {checkShowCostPrice, listWarehouse} from "@/api/erp/warehouse";
import { InventoryProductType } from '@/enums/erp/ErpInventoryEnum'
import {listWarehouseSub} from "@/api/erp/warehouseSub";

export default {
  name: "WarehouseInventoryHistoryIndex",
  components: {
    WarehouseQuery, ProductQuery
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
      warehouseSubOptions:[],
      warehouseTypeOptions:[],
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
      // 表单参数
      form: {},
      //商品查询参数
      productQueryParams:{},
      // 表单校验
      rules: {
      },
      showCostPrice : false
    };
  },
  created() {
    this.getList();

    this.getUnitOptions();
    // this.getWarehouseOptions();
              //获取仓库类型
      this.getDicts("sys_warehouse_type").then(response => {
         this.warehouseTypeOptions = response.data;
        //获取仓库列表
         this.getWarehouseOptions(this.warehouseTypeOptions);
      });

    this.getDicts("erp_form_type").then(response => {
      this.sourceTypeOptions = response.data;
      console.log('erp_form_type sourceTypeOptions', this.sourceTypeOptions)
    });
    this.toCheckShowCostPrice();
  },
  filters: {
    formatProductType(code) {
      for (const o of InventoryProductType) {
        if (o.code === code) {
          return o.name
        }
      }
    },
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
  methods: {
    /** 查询库存历史（流水）列表 */
    getList() {
      this.loading = true;
      var timeRangeObj = {};
      timeRangeObj = this.addDateRange(timeRangeObj, this.createTimeDaterange);
      this.queryParams.createTimeBegin = timeRangeObj.beginTime;
      this.queryParams.createTimeEnd = timeRangeObj.endTime;
      listHistory(this.queryParams).then(response => {
        console.log('getList',response.rows)
        // this.historyList = response.rows;
        let arr = this.formatArrData(response.rows)
        this.historyList = arr;
        this.total = response.total;
        this.loading = false;
      });
    },

    // 格式化列表数据
    formatArrData(arr) {
      arr.map(v => {
          // 套装
          if(v.constituteChangeQuantity == 0 || v.constituteChangeQuantity == null) {
            v.constituteBeforeQuantity = v.constituteAfterQuantity = null
          }
          // 冻结
          if(v.lockChangeQuantity == 0 || v.lockChangeQuantity == null) {
            v.lockBeforeQuantity = v.lockAfterQuantity = null
          }
      })
      return arr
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
    inPriceFormat(row, column) {
      if (row.sourceType == 1) {//进仓单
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
      if (row.changeQuantity == null) {
        return '';
      }
      //return row.changeQuantity;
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
        sourceType: null,
        sourceId: null,
        beforeQuantity: null,
        changeQuantity: null,
        afterQuantity: null,
        unitId: null,
        remark: null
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
      this.queryParams.warehouseId = null;
      this.queryParams.productId = null;
      this.queryParams.skuStockId = null;
      this.createTimeDaterange = [];
      this.productQueryParams = {};
      this.handleQuery();
    },

    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getHistory(id).then(response => {
        this.form = response.data;
        this.form.warehouseName = row.warehouseName;
        this.form.warehouseSubName = row.warehouseSubName;
        this.form.productName = row.productName;

        var sku = '';
        console.log('this.row.productSku ' + row.productSku);
        if (row.productSku) {
          var obj = eval(row.productSku);

          for (var i=0; i<obj.length;i++) {
              sku = sku +  obj[i].key + ': ' + obj[i].value + ' ';
          }
        }
        this.form.skuStockName = sku;
        this.form.sourceTypeName =  this.selectDictLabel(this.sourceTypeOptions, row.sourceType);
        this.form.unitName = this.unitIdFormat(this.form, null);

        this.open = true;
        this.title = "子仓库库存历史（流水） 编号: " + this.form .id;
      });
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有子仓库库存历史（流水）数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportHistory(queryParams);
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
      //  console.log('queryParams.warehouseType  ' + this.queryParams.warehouseType);
       //this.$refs.productDialog.getList(this.queryParams.warehouseType);
    },
    getUnitOptions() {
      listAllUnit().then(response => {
           this.unitIdOptions = response.data;
      });
    },
    toCheckShowCostPrice() {
      var that = this;
      checkShowCostPrice().then(response => {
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
            //this.warehouseSubShowOptions.push(warehouseSubList[i]);
          }
          this.warehouseSubOptions = optionArr;
        }
      })
    },
  }
};
</script>

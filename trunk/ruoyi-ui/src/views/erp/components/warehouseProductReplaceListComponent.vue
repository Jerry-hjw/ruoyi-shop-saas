<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="RFID编码" prop="name" label-width="auto">
        <el-input
          v-model="queryParams.rfid"
          placeholder="请输入RFID编码"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="商品编码" prop="name" label-width="auto">
        <el-input
          v-model="queryParams.productCode"
          placeholder="请输入商品编码"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="创建时间" prop="createTimeRage">
        <el-date-picker
          v-model="createTimeRage"
          size="small"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </el-form-item>

      <el-form-item label="更新时间" prop="updateTimeRage">
        <el-date-picker
          v-model="updateTimeRage"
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
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">
          搜索
        </el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    <div v-if="detailArray.length > 0">
      <el-table :data="detailArray">
        <el-table-column :label="'商品编号'" align="center" prop="productId"/>
        <el-table-column :label="'商品编码'" align="center" prop="productCode" v-if="detail.productCode"/>
        <el-table-column :label="'商品名称'" align="center" prop="productName"/>
        <el-table-column label="规格名称" align="center" prop="productSkuName" v-if="detail.productSkuName"/>
      </el-table>
    </div>

    <br>

    <div>
      <el-table v-loading="loading" :data="productRfidList">
        <el-table-column label="RFID编码" align="center" prop="rfid"/>
        <el-table-column label="商品编码" align="center" prop="productCode"/>
        <el-table-column label="仓库" align="center" prop="warehouseId" :formatter="warehouseIdFormat"/>
        <el-table-column label="子仓库" align="center" prop="warehouseSubId" :formatter="warehouseSubIdFormat"/>
        <el-table-column label="状态" align="center" prop="warehouseProductsStatus" width="100px">
          <template slot-scope="scope">
            <span>{{ scope.row.warehouseProductsStatus | formatErpStockAdjustStatus }}</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" align="center" prop="createTime">
          <template slot-scope="scope">
            <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="更新时间" align="center" prop="updateTime">
          <template slot-scope="scope">
            <span>{{ parseTime(scope.row.updateTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center">
          <template slot-scope="scope">
            <el-button
              size="mini"
              @click="toChooseProduct(scope.row)"
            >选择
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <div>
      <pagination
        v-show="total>0"
        :total="total"
        :page.sync="queryParams.currentPage"
        :limit.sync="queryParams.pageSize"
        @pagination="getList"
      />
    </div>
  </div>
</template>

<script>
import { getProductRfidList, chooseWarehouseProduct } from '@/api/erp/rfid'
import { ErpStockCheckDetailRfidCheckStatusEnum, WarehouseProductsStatusEnum } from '@/enums/erp/rfidEnum'
import {listWarehouseSub} from "@/api/erp/warehouseSub";
import {listWarehouse} from "@/api/erp/warehouse";

export default {
  name: 'WarehouseProductReplaceList',
  props: {
    detail: {
      id: Number,
      productId: Number,
      productName: String,
      productSkuName: String,
      productCode: String,
      warehouseId: Number,
      warehouseSubId: Number,
    },
  },
  data() {
    return {
      stockInTimeRage: [],
      createTimeRage: [],
      updateTimeRage: [],
      warehouseProductsStatusEnum: WarehouseProductsStatusEnum,
      stockCheckDetailRfidCheckStatus: ErpStockCheckDetailRfidCheckStatusEnum,
      //商品名称
      productName: '',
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
      // 仓库表格数据
      productRfidList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 地区字典
      areaOptions: [],
      // 仓库类型：0->国内仓；1->保税仓；2->海外仓字典
      typeOptions: [],
      // 状态：0->停用；1->有效字典
      statusOptions: [],
      // 创建时间字典
      queryParams: {
        currentPage: 1,
        pageSize: 50,
        id: null,
        type: null,
        warehouseProductsStatus: null,
        rfid: null,
        productCode: null,
        stockInId: null,
        checkStatus: null,
      },
      detailType: null,
      // 表单参数
      form: {},
      // 表单校验
      rules: {},
      warehouseIdOptions: [],
      warehouseSubOptions:[],

      showDetail: {},

      detailArray: [],
      //仓库类型
      warehouseTypeOptions:[
        {
          value:0,
          label:'保税仓'
        },
        {
          value:1,
          label:'国内仓'
        },
        {
          value:2,
          label:'海外仓'
        }
      ],
    }
  },
  filters: {
    formatErpStockAdjustStatus(code) {
      for (const o of WarehouseProductsStatusEnum) {
        if (o.code === code) {
          return o.name
        }
      }
    },
    formatErpStockCheckDetailRfidCheckStatus(code) {
      for (const o of ErpStockCheckDetailRfidCheckStatusEnum) {
        if (o.code === code) {
          return o.name
        }
      }
    }
  },
  created() {
    if (this.detail) {
      this.detailArray[0] = this.detail
    }
    this.getList()
    //获取仓库类型
    this.getDicts("sys_warehouse_type").then(response => {
      this.warehouseTypeOptions = response.data;
      //获取仓库列表
      this.getWarehouseOptions(this.warehouseTypeOptions);
    });
  },
  watch: {},
  methods: {
    handleQuery() {
      this.queryParams.currentPage = 1
      this.getList()
    },
    resetQuery() {
      this.stockInTimeRage = []
      this.createTimeRage = []
      this.updateTimeRage = []

      this.queryParams.rfid = null
      this.queryParams.productCode = null
      this.queryParams.stockInId = null
      this.queryParams.warehouseProductsStatus = null
      this.queryParams.checkStatus = null

      this.handleQuery()
    },
    /** 查询可替换的仓库商品列表 */
    getList() {
      this.loading = true
      this.queryParams.id = this.detail.id
      this.queryParams.productId = this.detail.productId
      this.queryParams.warehouseId = this.detail.warehouseId
     // this.queryParams.warehouseSubId = this.detail.warehouseSubId
      this.queryParams.type = "replace"
      this.queryParams.warehouseProductsStatus = 0 //查询待销售的仓库商品
      getProductRfidList(this.addDateRange(this.queryParams, this.createTimeRage, this.updateTimeRage)).then(response => {
        this.productRfidList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    //规格
    skuStockFormat(row, column) {
      let sp = JSON.parse(row.sku)
      let sku = ''
      if (sp) {
        for (let l = 0; l < sp.length; l++) {
          sku = sku + '   ' + sp[l].key + ':' + sp[l].value
        }
      }
      return sku
    },

    // 原仓库ID字典翻译
    warehouseIdFormat(row, column) {
      return this.getWarehouseNameById(row.warehouseId);
    },
    warehouseSubIdFormat(row, column) {
      return this.getWarehouseSubNameById(row.warehouseSubId);
    },
    getWarehouseNameById(warehouseId) {
      var warehouseName = '';
      if (this.warehouseIdOptions) {
        for (let i = 0; i < this.warehouseIdOptions.length; i++) {
          if (warehouseId == this.warehouseIdOptions[i].key) {
            return this.warehouseIdOptions[i].value;
          }
        }
      }
      return warehouseName;
    },
    getWarehouseSubNameById(warehouseSubId) {
      var warehouseSubName = '';
      if (this.warehouseSubOptions) {
        for (let i = 0; i < this.warehouseSubOptions.length; i++) {
          if (warehouseSubId == this.warehouseSubOptions[i].key) {
            return this.warehouseSubOptions[i].value;
          }
        }
      }
      return warehouseSubName;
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
        this.enableWarehouseIdOptions = enableArr;
        this.warehouseIdOptions = optionArr;
        this.getWarehouseSubOptions(this.warehouseIdOptions);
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
            optionObj.warehouseId = warehouseSubList[i].warehouseId;
            for (let a = 0; a < warehouseIdOptions.length; a++) {
              if (warehouseIdOptions[a].key === warehouseSubList[i].warehouseId) {
                optionObj.typeName = warehouseIdOptions[a].value
              }
            }
            optionArr.push(optionObj);
          }
          this.warehouseSubOptions = optionArr;
        }
      })
    },
    addDateRange(params, createTimeRange, updateTimeRange) {
      let search = params
      search.createBeginTime = null
      search.createEndTime = null
      search.updateBeginTime = null
      search.updateEndTime = null
      if (createTimeRange != null && createTimeRange.length > 0) {
        search.createBeginTime = createTimeRange[0]
        search.createEndTime = createTimeRange[1]
      }
      if (updateTimeRange != null && updateTimeRange.length > 0) {
        search.updateBeginTime = updateTimeRange[0]
        search.updateEndTime = updateTimeRange[1]
      }
      return search
    },
    toChooseProduct(row) {
      let params = {
        oldWarehouseProductId: this.detail.oldWarehouseProductId,
        replaceWarehouseProductId: row.id
      }
      console.log(params)
      this.$confirm('是否确认使用该仓库商品替换原仓库商品?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        chooseWarehouseProduct(params).then(response => {
          if (response.code === 200) {
            this.msgSuccess('替换成功')
            let flag = false;
            this.$emit("replace", flag)
          }
        })
      })
    }
  }
}
</script>

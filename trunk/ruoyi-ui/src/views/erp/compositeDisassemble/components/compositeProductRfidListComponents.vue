<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" label-width="auto">
      <el-form-item label="仓库" prop="warehouseId">
        <el-select v-model="queryParams.warehouseId" placeholder="请选择仓库" size="small" filterable clearable>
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
        <el-select v-model="queryParams.warehouseSubId" filterable="" size="small" placeholder="请选择仓库">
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
      <el-form-item label="RFID编码" prop="rfid">
        <el-input
          v-model="queryParams.rfid"
          placeholder="请输入RFID编码"
          clearable
          size="small"
        />
      </el-form-item>
      <el-form-item label="商品编码" prop="productCode">
        <el-input
          v-model="queryParams.productCode"
          placeholder="请输入商品编码"
          clearable
          size="small"
        />
      </el-form-item>
      <el-form-item label="商品名称" prop="productName">
        <el-input
          v-model="queryParams.productName"
          placeholder="请输入商品名称"
          clearable
          size="small"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="compositeProductRfidList">
      <el-table-column label="仓库" align="center" prop="warehouseName" width="100px"/>
      <el-table-column label="子仓库" align="center" prop="warehouseSubName" width="100px"/>
      <el-table-column label="商品编号" align="center" prop="productId" width="80px"/>
      <el-table-column label="商品名称" align="center" prop="productName" width="350px"/>
      <el-table-column label="规格名称" align="center" prop="skuStockName"/>
      <el-table-column label="RFID编码" align="center" prop="rfid" width="220px"/>
      <el-table-column label="商品编码" align="center" prop="productCode" width="220px"/>
      <el-table-column label="状态" align="center" width="100px">
        <template slot-scope="scope">
          <span>{{ scope.row.status | formatErpStockAdjustStatus }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            @click="emitSelectedResult(scope.row)"
          >选择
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
  </div>
</template>

<script>
import { listCompositeProduct } from '@/api/erp/disassemble'
import {
  ErpStockCheckDetailRfidCheckStatusEnum,
  WarehouseProductsStatusEnum,
  RfidPrintStatusEnum
} from '@/enums/erp/rfidEnum'
import {listWarehouse} from "@/api/erp/warehouse";
import {listWarehouseSub} from "@/api/erp/warehouseSub";

export default {
  name: 'CompositeProductRfidList',
  props: {},
  data() {
    return {
      compositeProductRfidList: [],
      total: 0,
      // 遮罩层
      loading: true,
      warehouseIdOptions: [],
      //子仓库字典
      warehouseSubOptions: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        rfid: null,
        productCode: null,
        warehouseId:null,
        warehouseSubId:null
      },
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
    formatRfidPrintStatus(code) {
      for (const o of RfidPrintStatusEnum) {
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
    //获取仓库类型
    this.getDicts("sys_warehouse_type").then(response => {
      this.warehouseTypeOptions = response.data;
      //获取仓库列表
      this.getWarehouseOptions(this.warehouseTypeOptions);
    });
    this.getList()
  },
  watch: {},
  methods: {
    emitSelectedResult(row) {
      // productRfidOpen
      this.$emit('selected-object', {
        productRfidOpen: false,
        productName: row.productName,
        rfid: row.rfid
      })
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.queryParams.pageNum = 1
      this.queryParams.rfid = null
      this.queryParams.productCode = null
      this.queryParams.productName = null
      this.queryParams.warehouseId = null,
      this.queryParams.warehouseSubId = null
      this.handleQuery()
    },
    /** 查询商品rfid列表 */
    getList() {
      listCompositeProduct(this.queryParams).then(response => {
        this.compositeProductRfidList = response.rows
        this.total = response.total
        this.loading = false
      })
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
          optionArr.push(optionObj);
        }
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
  }
}
</script>

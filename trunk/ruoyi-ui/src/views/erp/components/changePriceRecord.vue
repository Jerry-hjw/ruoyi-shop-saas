<!--
  *@name changePriceRecord.vue
  *@author ligenlin
  *@date 2022/5/17:18:07
  *@description 调价记录
-->
<template>
    <div class="app-container">
      <el-form :model="listQuery" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
        <el-form-item label="创建时间" prop="createTimeRange" label-width="90">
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
          <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-row>
          <el-button
            type="primary"
            size="mini"
          >列表
          </el-button>
      </el-row>
<!--      <el-row :gutter="10" class="mb8">
        <el-col :span="1.5">
          <el-button
            type="primary"
            size="mini"
            @click="handleSelectWarehouseType"
          >列表
          </el-button>
          <el-button
            type="primary"
            size="mini"
            @click="handleSelectWarehouseType"
          >图表
          </el-button>
        </el-col>
        <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>-->
      <el-table v-loading="loading" :data="tableData"   style="width: 100%" max-height="500">
        <el-table-column label="调价单编号" align="center" prop="changeProductPriceId"  width="100"/>
        <el-table-column  label="零售价（前）" width="125" align="center" prop="originalPriceBefore"  />
        <el-table-column  label="零售价（后）" width="125" align="center" prop="originalPriceAfter"  />
        <el-table-column label="会员价（前）" width="125" align="center" prop="priceBefore" />
        <el-table-column label="会员价（后）" width="125" align="center" prop="priceAfter" />
        <el-table-column label="初级加盟价（前）" width="150" align="center" prop="agentPriceBefore" />
        <el-table-column label="初级加盟价（后）" width="150" align="center" prop="agentPriceAfter"  />
        <el-table-column label="高级加盟价（前）" width="150" align="center" prop="secAgentPriceBefore" />
        <el-table-column label="高级加盟价（后）" width="150" align="center" prop="secAgentPriceAfter"  />
        <el-table-column label="区域加盟价（前）" width="125" align="center" prop="regionalAgentPriceBefore"  />
        <el-table-column label="区域加盟价（后）" width="125" align="center" prop="regionalAgentPriceAfter"  />
        <el-table-column label="省级加盟价（前）" width="125" align="center" prop="provincialAgentPriceBefore"  />
        <el-table-column label="省级加盟价（后）" width="125" align="center" prop="provincialAgentPriceAfter"  />
        <el-table-column label="总部利润价（前）" width="125" align="center" prop="totalProfitPriceBefore"  />
        <el-table-column label="总部利润价（后）" width="125" align="center" prop="totalProfitPrice"  />
        <el-table-column label="总部利润（前）" width="125" align="center" prop="totalProfitBefore"  />
        <el-table-column label="总部利润（后）" width="125" align="center" prop="totalProfit"  />
        <el-table-column label="锚定币种" width="125" align="center" prop="exchangeCurrency"  />
        <el-table-column label="调价汇率（前）" width="125" align="center" prop="exchangeRateBefore"  />
        <el-table-column label="调价汇率（后）" width="125" align="center" prop="exchangeRateAfter"  />
        <el-table-column label="汇率浮动比例" width="125" align="center" prop="exchangeRateRatio"  />
        <el-table-column label="审核时间" align="center" prop="approveTime" width="180">
          <template slot-scope="scope">
            <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" align="center" prop="createTime" width="180">
          <template slot-scope="scope">
            <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
          </template>
        </el-table-column>
      </el-table>
      <!-- <div slot="footer"  align="right" class="dialog-footer">
        调价记录条数: {{total}} 条
      </div> -->
      <el-row>
        <pagination
          v-show="total>0"
          :total="total"
          :page.sync="listQuery.pageNum"
          :limit.sync="listQuery.pageSize"
          @pagination="getList"
        />
      </el-row>

    </div>
</template>

<script>
import Template from "@/views/shop/template";

const defaultListQuery = {
  warehouseType:null,
  productId:null,
  createTimeBegin: null,
  createTimeEnd: null,
  pageNum: 1,
  pageSize: 10
};

import {getChangePriceRecord} from "@/api/shop/changeProductPrice"
export default {
  name: "changePriceRecord",
  components: {Template},
  props: ['logo','warehouseType'],
  data() {
    return {
      listQuery: Object.assign({}, defaultListQuery),
      tableData:[],
      showSearch: true,
      createTimeRange: [],
      // 总条数
      total: 0,
      // 遮罩层
      loading: true,
    }
  },
  watch: {
    logo(val, newval) {
      console.log("log::::",val, newval)
      //监听传输过来的值
      this.listQuery.name= null;
      this.getList();
      this.listQuery.name='';
    }
  },
  created() {
    this.getList();
  },
  methods: {
    getList(){
      this.addDateRange(this.createTimeRange)
      let params = {
        warehouseType: this.logo.warehouseType,
        productId: this.logo.productId,
        createTimeBegin: this.listQuery.createTimeBegin,
        createTimeEnd: this.listQuery.createTimeEnd,
        skuStockId: this.logo.skuStockId,
        pageNum: this.listQuery.pageNum,
        pageSize: this.listQuery.pageSize
      }
      // console.log("params",params)
      this.loading=true
      getChangePriceRecord(params).then(response=>{
        // console.log('response', response)
        this.tableData=response.rows
        this.total = response.total
        this.loading=false
      })
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.listQuery.pageNum = 1
      /* if  ( this.createTimeRange == null  || (this.createTimeRange[0] == null && this.createTimeRange[1]==null) ) {
        this.msgError('请选择创建时间！')
        return
      } */
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm('queryForm')
      this.createTimeRange = []
      this.getList()
    },
    //时间
    addDateRange(createTimeRange) {
      if (createTimeRange != null && createTimeRange !== '' && createTimeRange.length > 0) {
        this.listQuery.createTimeBegin = createTimeRange[0]
        this.listQuery.createTimeEnd = createTimeRange[1]
      }else {
        this.listQuery.createTimeBegin = null
        this.listQuery.createTimeEnd = null
      }

      /* if (createTimeRange != null && createTimeRange !== '' && createTimeRange.length > 0) {
        if (createTimeRange[0].indexOf(' 00:00:00') < 0) {
          this.listQuery.createTimeBegin = createTimeRange[0] + ' 00:00:00'
        } else {
          this.listQuery.createTimeBegin = createTimeRange[0]
        }
        if (createTimeRange[1].indexOf(' 23:59:59') < 0) {
          this.listQuery.createTimeEnd = createTimeRange[1] + ' 23:59:59'
        } else {
          this.listQuery.createTimeEnd = createTimeRange[1]
        }
        console.log('createTimeRange', createTimeRange)
      } else {
        //
        let dottedBase = new Date();
        let year = dottedBase.getFullYear();
        let month = dottedBase.getMonth() + 1 < 10 ? '0' + (dottedBase.getMonth() + 1) : dottedBase.getMonth() + 1;
        let day = dottedBase.getDate() < 10 ? '0' + dottedBase.getDate() : dottedBase.getDate();
        let beforeDate = new Date(dottedBase - 15 * 1000 * 60 * 60 * 24)
        let beforeYear = beforeDate.getFullYear();
        let beforeMonth = beforeDate.getMonth() + 1 < 10 ? '0' + (beforeDate.getMonth() + 1) : beforeDate.getMonth() + 1;
        let beforeDay = beforeDate.getDate() < 10 ? '0' + beforeDate.getDate() : beforeDate.getDate();
        this.listQuery.createTimeBegin = beforeYear + '-' + beforeMonth + '-' + beforeDay + ' 00:00:00'
        this.listQuery.createTimeEnd = year + '-' + month + '-' + day + ' 23:59:59'
        this.createTimeRange[0] = this.listQuery.createTimeBegin
        this.createTimeRange[1] = this.listQuery.createTimeEnd
      } */
    },
  }
}
</script>

<style scoped>

</style>

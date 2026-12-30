<!--
  *@name marketStatistics.vue
  *@author ligenlin
  *@date 2022/5/17:18:03
  *@description 销售统计
-->
<template>
  <div class="app-container">
    <el-form :model="listQuery" ref="queryForm" :inline="true" v-show="showSearch"  label-width="auto">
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

    <div style="margin-top: 20px">
      <el-radio-group v-model="type" size="small" @change="handleSwitch">
        <el-radio-button label="列表"></el-radio-button>
        <el-radio-button label="图表" ></el-radio-button>
      </el-radio-group>
    </div>

    <template v-show="showTable">
      
      <el-table v-loading="loading" :data="tableData"  v-show="showTable" style="width: 100%" max-height="500">
        <el-table-column label="日期" align="center" prop="createTime" >
          <template slot-scope="scope">
            <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column  label="会员价"  align="center" prop="memberPrice"  />
        <el-table-column  label="数量"  align="center" prop="productQuantity"  />
        <el-table-column  label="金额"  align="center" prop="Amount" >
          <template slot-scope="scope">
            <span>{{scope.row.memberPrice * scope.row.productQuantity }}</span>
          </template>
        </el-table-column>
      </el-table>

      <el-row v-show="total > 0 && showTable">
          <pagination
            v-show="total>0"
            :total="total"
            :page.sync="listQuery.pageNum"
            :limit.sync="listQuery.pageSize"
            @pagination="getList"
          />
      </el-row>
    </template>

    <div  id="charts" v-show="showChart" style="width: 1400px;height:400px;">
    </div>
  </div>

</template>

<script>
import {getOrderRecord} from "@/api/shop/order";
import Template from "@/views/shop/template";
import echarts from "echarts";
import {toFixed} from "@/utils/common";
require('echarts/theme/macarons')

const defaultListQuery = {
  warehouseType:1,
  productId:null,
  createBeginTime: null,
  createEndTime: null,
  pageNum: 1,
  pageSize: 10
};

export default {
  name: "marketStatistics",
  components: {Template},
  props: ['logo'],
  data() {
    return {
      listQuery: Object.assign({}, defaultListQuery),
      tableData:[],
      // 显示搜索条件
      showSearch: true,
      type: null,
      createTimeRange: [],
      // 总条数
      total: 0,
      // 弹出层标题
      title: '',
      currencyOptions: null,
      purchasePriceLabel: '报价',
      // 遮罩层
      loading: true,
      showTable :true ,
      showChart:false ,
      dateList:[],
      numList:[],
      priceList:[],
      //供应商列表
      supplierOptions: [],
      //状态正常的供应商列表
      enableSupplierOptions: [],
      priceLabel: process.env.VUE_APP_PLATFORM_TYPE != 'CN' ? `采购单价（${localStorage.getItem("currencyName")}）` : '采购单价（人民币）',
    }
  },
  created() {
    this.type='列表'
    this.getList();
  },
  mounted() {

  },
  watch: {
    logo(val, newval) {
      console.log("log::::",val, newval)
      //监听传输过来的值
      this.getList();
      //this.drawLine()
    }
  },

  methods: {

    drawLine() {
      let myChart = echarts.init(document.getElementById('charts'))

      let option = {
        title: {
          text: '销售统计'
        },
        tooltip: {
          trigger: 'axis'
        },
        toolbox: {
          feature: {
            saveAsImage: {}
          }
        },
        legend:{
        },
        xAxis: {
          type: 'category',
          boundaryGap: true,
          data: this.dateList
        },
        yAxis: [{
          name:'会员价',
          type:'value',
          position:'left',
          axisLabel: {
            formatter: '{value}'
          }
        },
          {
            name:'数量',
            type: 'value',
            position:'right',
            axisLabel: {
              formatter: '{value}'
            }
        }

        ],
        series: [
          {
            name:'会员价',
            type:'line',
            yAxisIndex: 0,
            data: this.priceList

          },
          {
            name:'数量',
            type: 'bar',
            yAxisIndex: 1,
            data: this.numList,

          },

        ]
      };

      if (option && typeof option === 'object') {
        myChart.setOption(option);
      }

    },

    toFixedPrice(value,num){
      if (value){
        return toFixed(value,num)
      }
      return 0;
    },

    getList(){
      this.loading=true
      this.addDateRange(this.createTimeRange)
      let params = {
        warehouseType: this.logo.warehouseType,
        productId: this.logo.productId,
        createBeginTime: this.listQuery.createBeginTime,
        createEndTime: this.listQuery.createEndTime,
        productSkuId: this.logo.skuStockId,
        pageNum: this.listQuery.pageNum,
        pageSize: this.listQuery.pageSize
      }
      // console.log("params",params)
      getOrderRecord(params).then(response=>{
        this.tableData=response.list
        this.total = response.total
        this.dateList=response.dateList
        this.numList=response.numList
        this.priceList=response.priceList
        this.drawLine()
        this.loading=false
      })
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.handleSwitch()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm('queryForm')
      this.createTimeRange = []
      this.addDateRange()
      this.handleSwitch()
    },
    //检查日期是否输入
    checkDate(){
      if  ( this.createTimeRange == null  || (this.createTimeRange[0] == null && this.createTimeRange[1]==null) ) {
        this.msgError('请选择创建时间！')
        return
      }
    },
    //时间
    addDateRange(createTimeRange) {
      if (this.createTimeRange != null && this.createTimeRange !== ''&& this.createTimeRange.length>0) {
        this.listQuery.createBeginTime = this.createTimeRange[0]
        this.listQuery.createEndTime = this.createTimeRange[1]
      }else {
        this.listQuery.createBeginTime = null
        this.listQuery.createEndTime = null
      }

      /* if (createTimeRange != null && createTimeRange !== ''&& createTimeRange.length>0) {
        if (createTimeRange[0].indexOf(' 00:00:00')<0){
          this.listQuery.createBeginTime = createTimeRange[0]+' 00:00:00'
        }else{
          this.listQuery.createBeginTime = createTimeRange[0]
        }
        if (createTimeRange[1].indexOf(' 23:59:59')<0){
          this.listQuery.createEndTime = createTimeRange[1]+' 23:59:59'
        }else{
          this.listQuery.createEndTime = createTimeRange[1]
        }
        console.log('createTimeRange',createTimeRange)
      }else {
        let dottedBase = new Date();
        let year= dottedBase.getFullYear();
        let month = dottedBase.getMonth() + 1 < 10 ?'0' + (dottedBase.getMonth() + 1) : dottedBase.getMonth() + 1;
        let day = dottedBase.getDate() < 10 ?'0' + dottedBase.getDate() : dottedBase.getDate();
        let beforeDate = new Date(dottedBase-15*1000*60*60*24)
        let beforeYear= beforeDate.getFullYear();
        let beforeMonth = beforeDate.getMonth() + 1 < 10 ?'0' + (beforeDate.getMonth() + 1) : beforeDate.getMonth() + 1;
        let beforeDay = beforeDate.getDate() < 10 ?'0' + beforeDate.getDate() : beforeDate.getDate();
        this.listQuery.createBeginTime = beforeYear+'-'+beforeMonth+'-'+beforeDay+' 00:00:00'
        this.listQuery.createEndTime = year+'-'+month+'-'+day+' 23:59:59'
        this.createTimeRange[0]=this.listQuery.createBeginTime
        this.createTimeRange[1]=this.listQuery.createEndTime
        console.log('this.listQuery.createBeginTime',this.listQuery.createBeginTime)
        console.log('this.listQuery.createEndTime',this.listQuery.createEndTime)
      } */
    },
    handleSwitch(){
      // this.checkDate()
      this.getList()
      //this.drawLine()
      if (this.type == '列表') {
        this.showTable =true
        this.showChart=false
      }else {
        this.showTable =false
        this.showChart=true
      }
    },
  }
}
</script>

<style scoped>

</style>

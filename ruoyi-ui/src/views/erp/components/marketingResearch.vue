<!--
  *@name marketingResearch.vue
  *@author ligenlin
  *@date 2022/5/17:10:53
  *@description 市场调查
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
      <el-form-item prop="str">
        <span style="margin-right: 20px">{{str1}}</span> <span>{{str2}}</span>
      </el-form-item>
    </el-form>
    <div style="margin-top: 20px">
      <el-radio-group v-model="type" size="small" @change="handleSwitch">
        <el-radio-button label="列表"></el-radio-button>
        <el-radio-button label="图表" ></el-radio-button>
      </el-radio-group>
    </div>
    <template v-show="showTable">
      <el-table v-loading="loading" v-show="showTable" :data="tableData" style="width: 100%" max-height="500">
        <el-table-column label="报价单编号" align="center" prop="quotationId"/>
        <el-table-column label="供应商" align="center" prop="supplierId" :formatter="supplierIdFormat"/>
        <el-table-column label="商品编号" align="center" prop="productId"  />
        <el-table-column label="商品" align="center" prop="productName"  />
        <el-table-column label="报价月份" align="center" prop="quotationMonth"  />
        <el-table-column label="有效天数" align="center" prop="days"  />
        <el-table-column label="报价币种" align="center" prop="currency" :formatter="ccyFormat"/>
        <el-table-column :label="purchasePriceLabel" align="center" prop="beforePrice" width="150">
          <template slot-scope="scope">
            <span> {{scope.row.beforePrice}}</span>
          </template>
        </el-table-column>
        <el-table-column label="汇率" align="center" prop="rate"/>
        <el-table-column :label="'报价单价（'+shopCurrency+'）'" align="center" prop="price" width="150">
          <template slot-scope="scope" >
            <span>{{ scope.row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column :label="'单支报价（'+shopCurrency+')'" align="center" prop="singlePrice" width="150">
          <template slot-scope="scope" >
            <span>{{ scope.row.singlePrice }}</span>
          </template>
        </el-table-column>
        <el-table-column :label="'箱装报价（'+shopCurrency+')'" v-if="isRemovable == 1" align="center" prop="boxPrice" width="150">
          <template slot-scope="scope" >
            <span>{{ scope.row.boxPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column label="期酒价±" align="center" prop="enPrimeurPrice" width="150" :formatter="formatPrice">
        </el-table-column>
        <el-table-column label="创建时间" align="center" prop="createTime" width="180">
          <template slot-scope="scope">
            <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
          </template>
        </el-table-column>
      </el-table>

      <el-row  v-show="total > 0 && showTable">
          <pagination
            v-show="total>0"
            :total="total"
            :page.sync="listQuery.pageNum"
            :limit.sync="listQuery.pageSize"
            @pagination="initQuotation"
          />
      </el-row>

    </template>

    <div  id="myChart"  v-show="showChart" style="width: 1400px;height:400px;"></div>

  </div>
</template>

<script>
import {queryQuotaiton} from "@/api/erp/quotation";
import {getCurrencies} from "@/api/tx/currency";
import {listSupplierForOptions} from "@/api/erp/supplier";
import Template from "@/views/shop/template";
import echarts from "echarts";
require('echarts/theme/macarons')

const defaultListQuery = {
  warehouseType:1,
  productId:null,
  skuStockId:null,
  createBeginTime: null,
  createEndTime: null,
  pageNum: 1,
  pageSize: 10
};
export default {
  name: "marketingResearch",
  components: {Template},
  props: ['logo','warehouseType'],
  computed: {

  },
  data() {
    return {
      listQuery: Object.assign({}, defaultListQuery),
      tableData:[],
      //操作人字典
      userOptions: {},
      type: null,
      // 显示搜索条件
      showSearch: true,
      createTimeRange: [],
      // 总条数
      total: 0,
      // 弹出层标题
      title: '',
      showTable:true,
      showChart: false,
      currencyOptions: null,
      purchasePriceLabel: '报价',
      // 遮罩层
      loading: true,
      //供应商列表
      supplierOptions: [],
      //状态正常的供应商列表
      enableSupplierOptions: [],
      shopCurrency: process.env.VUE_APP_PLATFORM_TYPE != 'CN' ? `${localStorage.getItem("currencyName")}` : '人民币',
      priceLabel: process.env.VUE_APP_PLATFORM_TYPE != 'CN' ? `报价单价（${localStorage.getItem("currencyName")}）` : '报价单价（人民币）',
      lineMap : null,
      //复合商品对应的单品的数据
     // combinLineMap : null,
      lineDateArr : [] ,
      str1:'' ,
      str2:'' ,
      singleName:null ,
      singleEnPrimeurPrice:null ,
      combinName:null ,
      combinEnPrimeurPrice :null ,
      isRemovable:null,

    }
  },
  created() {
    console.log('product warehouse type  ' + this.warehouseType);
    this.type='列表'
    this.initQuotation();
    //获取报价币种
    this.getCurrencyOptions()
    //获取供应商列表
    this.getSupplierListOptions()
    this.isRemovable = this.logo.isRemovable == null ? 0 : this.logo.isRemovable;
  },

  watch: {
    logo(val, oldVal) {
      console.log("log::::",val, oldVal)
      //监听传输过来的值
      this.initQuotation();
      this.isRemovable = val.isRemovable == null ? 0 : val.isRemovable;
    },

  },

  methods: {
    initQuotation() {
      this.str1 = ''
      this.str2 = ''
      this.addDateRange(this.createTimeRange)
      this.loading=true
   //   console.log('logo','warehouseType',this.logo,this.warehouseType)
      this.listQuery.productId = this.logo.productId;
      this.listQuery.warehouseType = this.logo.warehouseType;
      this.listQuery.skuStockId = this.logo.skuStockId;
      this.listQuery.isRemovable = this.logo.isRemovable;
      let params = {
        warehouseType :this.listQuery.warehouseType,
        skuStockId: this.listQuery.skuStockId,
        productId  :this.listQuery.productId,
        createBeginTime: this.listQuery.createBeginTime,
        createEndTime: this.listQuery.createEndTime,
        isRemovable : this.listQuery.isRemovable,
        pageNum: this.listQuery.pageNum,
        pageSize: this.listQuery.pageSize,
      }
    //  console.log("params",params)
      queryQuotaiton(params).then(response => {
         console.log('response',response)
          this.tableData=response.list
          this.total = response.total

          let single =  this.tableData.filter(item=>item.isRemovable == 0)
          let combin = this.tableData.filter(item=>item.isRemovable != 0)
          if (single.length > 1) {
            for (let i = 0; i < single.length; i++) {
              for (let j = i + 1; j < single.length; j++) {
                if(single[i] && single[j]) {
                  if (single[i].productId == single[j].productId){
                    single.splice(i,1);
                    i--;
                  }
                }
                /* if (single[i].productId == single[j].productId){
                  single.splice(i,1);
                  i--;
                } */
              }
            }
          }
          single.forEach(item=>{
            let enPrimeurPrice = item.enPrimeurPrice == null ?'':item.enPrimeurPrice
            this.str1 += `商品名称：${item.productName} -- 期酒价：${enPrimeurPrice}`
          })
          if (combin.length > 1) {
            for (let i = 0; i < combin.length; i++) {
              for (let j = i + 1; j < combin.length; j++) {
                if(combin[i] && combin[j]) {
                  if (combin[i].productId == combin[j].productId){
                    combin.splice(i,1);
                    i--;
                  }
                }
                /* if (combin[i].productId == combin[j].productId){
                  combin.splice(i,1);
                  i--;
                } */
              }
            }
          }
          combin.forEach(item=>{
            let enPrimeurPrice = item.enPrimeurPrice == null ?'':item.enPrimeurPrice
            this.str2 +=  `商品名称：${item.productName} -- 期酒价：${enPrimeurPrice}\xa0\xa0\xa0\xa0\xa0\xa0`
          //  console.log(this.str2)
          })
          this.lineMap = response.lineMap;
          this.lineDateArr   = response.dateList
        //  this.lineMap = response.combinLineMap;
      //   console.log("response",response)
          //console.log("linemap key", this.lineMap[0], this.lineMap[10])
          this.drawLine()
          this.loading=false


      })
    },
    drawLine() {
      let preChart= echarts.init(document.getElementById('myChart'))
      preChart.dispose();

      let myChart= echarts.init(document.getElementById('myChart'))


      //获取供应商数组
      let supplier = []
      let serieData= []

      this.tableData.forEach(item=>{
          if (this.supplierOptions) {
            this.supplierOptions.forEach((supplierOptions) => {
              //debugger
              if (supplierOptions.id ==item.supplierId) {
                if (supplier.length>0){
                  if (supplier.indexOf(supplierOptions.name+ '_'+ item.productId) === -1) {
                    supplier.push(supplierOptions.name+ '_'+ item.productId)
                  }
                }else {
                  supplier.push(supplierOptions.name + '_'+ item.productId)
                }
              }
            })
          }
      })
      console.info('  supplier  ', supplier)
      let len = this.supplierOptions.length

      for (let lineData in this.lineMap){

        var suName = '';
        let supplierIdNum = lineData.split("_")[0];
        let productIdStr = lineData.split("_")[1];
        for (let i = 0; i < len; i++) {
          if (Number(this.supplierOptions[i].id) === Number(supplierIdNum)) {
            suName =  this.supplierOptions[i].name + '_' + productIdStr
          }
        }
        /* console.info('  lineData  ', lineData)
        console.info('this.lineMap[lineData]', this.lineMap[lineData]) */
        serieData.push({
          name: suName ,
          type: 'line',
          data: this.lineMap[lineData]
        })
      }
      console.info('serieData   ', serieData)
    let option = {
        title: {
          text: '市场调查'
        },
        tooltip: {
          trigger: 'axis',
        },
        toolbox: {
          feature: {
            saveAsImage: {}
          }
        },
        legend: {
          data: supplier,
          left: '10%',
          right: '10%',
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: true,
          data: this.lineDateArr
        },
        yAxis: {
          name: this.isRemovable==0?"单支采购价":"箱装采购价",
          type: 'value',
          position: 'left',
          axisLabel: {
            formatter: '{value}',
          }
        },
        series: serieData
      }
    //  console.log('option',option)
      if (option && typeof option === 'object') {
        myChart.setOption(option);
      }
    },
    formatPrice(row,index) {
      if (row.enPrimeurPrice > 0) {
        let compare = Number(row.enPrimeurPrice - row.price).toFixed(2);

        if (compare >0) {
          return '+'+ Math.abs(compare)
        }else if (compare<0){
          return '-'+Math.abs(compare)
        }else {
          return 0
        }
      }else{
        return ''
      }

    },
    //时间
    addDateRange(createTimeRange) {
      if (this.createTimeRange != null && this.createTimeRange !== ''&& this.createTimeRange.length>0 ) {
        this.listQuery.createBeginTime = this.createTimeRange[0]
        this.listQuery.createEndTime = this.createTimeRange[1]
      }else {
        this.listQuery.createBeginTime = null
        this.listQuery.createEndTime = null
      }

      /* if (createTimeRange != null && createTimeRange !== ''&&createTimeRange.length>0 ) {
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
    //    console.log('createTimeRange',createTimeRange)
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
        this.createTimeRange[0]= this.listQuery.createBeginTime
        this.createTimeRange[1]= this.listQuery.createEndTime

      } */
    },
    //获取报价币别
    getCurrencyOptions() {
      getCurrencies().then(response => {
        this.currencyOptions = response.data

      })
    },
    getSupplierListOptions() {
    //  console.log('go listSupplierForOptions')
      listSupplierForOptions().then(response => {
        const list = response.rows
        const len = list.length
        let supplier = {}
        for (let i = 0; i < len; i++) {
          supplier = list[i]
          this.supplierOptions.push({ id: supplier.id, code: supplier.code, name: supplier.name })
          if (supplier.status === 1) {
            this.enableSupplierOptions.push({ id: supplier.id, code: supplier.code, name: supplier.name })
          }
        }
      })
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.handleSwitch()
    },
    checkDate(){
      if  ( this.createTimeRange == null  || (this.createTimeRange[0] == null && this.createTimeRange[1]==null) ) {
        this.msgError('请选择创建时间！')
        return
      }
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.str1 = ''
      this.str2 = ''
      this.resetForm('queryForm')
      this.createTimeRange = []
      this.addDateRange()
      this.handleSwitch()
    },
    //供应商码值转换字符
    supplierIdFormat(row, column) {
      if (this.supplierOptions) {
        let len = this.supplierOptions.length
        for (let i = 0; i < len; i++) {
          if (this.supplierOptions[i].id === row.supplierId) {
            return this.supplierOptions[i].name
          }
        }
        return row.supplierId
      }
      return ''
    },
    //币种转换
    ccyFormat(row,column){
      if (this.currencyOptions){
        let values = this.currencyOptions.length
        for (let i = 0; i < values; i++) {
          if (this.currencyOptions[i].currencyCode === row.currency) {
            return this.currencyOptions[i].currencyName;
          }
        }
        return row.currency;
      }
    },
    handleSwitch(){
      // this.checkDate()
      this.initQuotation()
      if (this.type=='列表'){
        this.showTable = true
        this.showChart = false
      }else {
        this.showTable = false
        this.showChart = true
        //
      }
      this.$forceUpdate();
    },
  }
}
</script>

<style scoped>

</style>

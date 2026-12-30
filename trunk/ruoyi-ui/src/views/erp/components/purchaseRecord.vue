<!--
  *@name purchaseRecord.vue
  *@author ligenlin
  *@date 2022/5/17:18:01
  *@description 采购记录
-->
<template>
  <div class="app-container">
    <el-form :model="listQuery" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="采购时间" prop="createTimeRange" label-width="90">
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

      <el-table v-loading="loading" :data="tableData" v-show="showTable" style="width: 100%" max-height="500">
        <el-table-column label="采购单编号" align="center" prop="purchaseId" />
        <el-table-column label="商品编号" align="center" prop="productId" />
        <el-table-column label="商品" align="center" prop="productName" />
        <el-table-column label="采购单价（外币）" align="center" prop="purchasePrice" >
          <template slot-scope="scope">
            {{scope.row.purchasePrice+'（'+scope.row.currency+'）'}}
          </template>
        </el-table-column>
        <el-table-column label="汇率" align="center" prop="exchangeRate" />
        <el-table-column :label="priceLabel"  align="center" prop="transactionPrice" >
          <template slot-scope="scope">
            {{scope.row.transactionPrice}}
          </template>
        </el-table-column>
        <el-table-column :label="'单支采购价('+defaultCurrencyName+')'" align="center" prop="singlePrice" >
          <template #default = "scope">
            <span>{{toFixedPrice((scope.row.singlePrice),2)}}</span>
          </template>
        </el-table-column>
        <el-table-column :label="'箱装采购价('+defaultCurrencyName+')'" align="center"  prop="boxPrice" v-if="isRemovable == 1" >
          <template slot-scope="scope">
            <span>{{toFixedPrice((scope.row.boxPrice),2)}}</span>
          </template>
        </el-table-column>
        <el-table-column label="采购数量" align="center" prop="purchaseQuantity" />
        <el-table-column :label="'采购金额('+defaultCurrencyName+')'" align="center" prop="amount" >
          <template slot-scope="scope">
            <span>{{toFixedPrice((scope.row.transactionPrice * scope.row.purchaseQuantity),2)}}</span>
          </template>
        </el-table-column>
        <el-table-column label="供应商" align="center" prop="supplierId" :formatter="supplierIdFormat"/>
        <el-table-column label="采购时间" align="center" prop="createTime" width="180">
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
            @pagination="getList"
          />
      </el-row>

    </template>

    <div  id="myCharts" v-show="showChart" style="width: 1400px;height:400px;">
    </div>


  </div>
</template>

<script>
import {listSupplierForOptions} from "@/api/erp/supplier";
import {getPurchaseOrder} from"@/api/erp/purchaseOrder"
import Template from "@/views/shop/template";
import echarts from "echarts";
import {toFixed} from "@/utils/common";
require('echarts/theme/macarons')


const defaultListQuery = {
  warehouseType:null,
  productId:null,
  createBeginTime: null,
  createEndTime: null,
  skuStockId : null,
  pageNum: 1,
  pageSize: 10
};
export default {
  name: "purchaseRecord",
  components: {Template},
  props: ['logo'],
  data() {
    return {
      listQuery: Object.assign({}, defaultListQuery),
      tableData: [],
      dateList: [],
      numList: [],
      priceList: [],
      // 遮罩层
      loading: true,
      type:null,
      createTimeRange: [],
      //供应商列表
      supplierOptions: [],
      //状态正常的供应商列表
      enableSupplierOptions: [],
      showSearch: true,
      showTable: true,
      showChart: false,
      priceLabel: process.env.VUE_APP_PLATFORM_TYPE !== 'CN' ? `采购价(${localStorage.getItem("currencyName")})` : '采购价（人民币）',
      defaultCurrencyName: process.env.VUE_APP_PLATFORM_TYPE !== 'CN' ? `${localStorage.getItem("currencyName")}` : '人民币',
      purchaseOrderData : null,
      total: 0,
      isRemovable:null,
    }
  },
  created() {
    this.type='列表'
    //获取供应商列表
    this.getSupplierListOptions()
    this.getList()
    this.isRemovable = this.logo.isRemovable == null ? 0 : this.logo.isRemovable;
  },
  watch: {
    logo(val, newval) {
      //console.log("logo", val, newval)
      //监听传输过来的值
      this.getList();
    },
  },
  methods: {

    reset() {
      this.purchaseOrderData = []
      this.tableData = []
      this.dateList = []
      this.numList= []
      this.priceList= []
    },
    getList() {
      this.loading = true;
      this.reset()
      this.addDateRange(this.createTimeRange)
      let params = {
        warehouseType: this.logo.warehouseType,
        productId: this.logo.productId,
        createBeginTime: this.listQuery.createBeginTime,
        createEndTime: this.listQuery.createEndTime,
        productSkuId: this.logo.skuStockId,
        isRemovable : this.logo.isRemovable,
        pageNum: this.listQuery.pageNum,
        pageSize: this.listQuery.pageSize,
        purchaseType : this.logo.purchaseType
      }
      //console.log("params", params)
      getPurchaseOrder(params).then(response => {
      //console.info('getPurchaseOrder', response)
        this.purchaseOrderData = response;
        this.tableData = response.list
        this.total = response.total
        this.dateList = response.dateList
        this.numList=response.numList //采购数数组
        this.priceList=response.priceList //采购价格数组
        this.$nextTick(()=>{
          this.drawLine() //echarts画图
        })
        this.loading = false;
      })
    },
    toFixedPrice(value, num) {
      if (value) {
        return toFixed(value, num)
      }
      return 0;
    },

    getSupplierListOptions() {
      listSupplierForOptions().then(response => {
        const list = response.rows
        const len = list.length
        let supplier = {}
        for (let i = 0; i < len; i++) {
          supplier = list[i]
          this.supplierOptions.push({id: supplier.id, code: supplier.code, name: supplier.name})
          if (supplier.status === 1) {
            this.enableSupplierOptions.push({id: supplier.id, code: supplier.code, name: supplier.name})
          }
        }
      })
    },

    getDayAll(startDay, endDay) {
      let arr = []
      let dates = []

      // 设置两个日期UTC时间

      let db = new Date(startDay);

      let de = new Date(endDay);

      // 获取两个日期GTM时间

      var s = db.getTime() - 24 * 60 * 60 * 1000;

      var d = de.getTime() - 24 * 60 * 60 * 1000;

      // 获取到两个日期之间的每一天的毫秒数

      for (let i = s; i <= d;) {

        i = i + 24 * 60 * 60 * 1000;

        arr.push(parseInt(i))
      //console.log('arr',arr)
      }


      // 获取每一天的时间  YY-MM-DD

      for (let j in arr) {

        let time = new Date(arr[j]);

        let year = time.getFullYear(time);

        let mouth = (time.getMonth() + 1) >= 10 ? (time.getMonth() + 1) : ('0' + (time.getMonth() + 1));

        let day = time.getDate() >= 10 ? time.getDate() : ('0' + time.getDate());

        let YYMMDD = year + '-' + mouth + '-' + day;

        dates.push(YYMMDD)

      }
      return dates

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
    //时间
    addDateRange(createTimeRange) {
      if (this.createTimeRange != null && this.createTimeRange !== '' && this.createTimeRange.length > 0) {
        this.listQuery.createBeginTime = this.createTimeRange[0]
        this.listQuery.createEndTime = this.createTimeRange[1]
      }else {
        this.listQuery.createBeginTime = null
        this.listQuery.createEndTime = null
      }

      /* if (createTimeRange != null && createTimeRange !== '' && createTimeRange.length > 0) {
        if (createTimeRange[0].indexOf(' 00:00:00') < 0) {
          this.listQuery.createBeginTime = createTimeRange[0] + ' 00:00:00'
        } else {
          this.listQuery.createBeginTime = createTimeRange[0]
        }
        if (createTimeRange[1].indexOf(' 23:59:59') < 0) {
          this.listQuery.createEndTime = createTimeRange[1] + ' 23:59:59'
        } else {
          this.listQuery.createEndTime = createTimeRange[1]
        }
     //   console.log('createTimeRange', createTimeRange)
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
        this.listQuery.createBeginTime = beforeYear + '-' + beforeMonth + '-' + beforeDay + ' 00:00:00'
        this.listQuery.createEndTime = year + '-' + month + '-' + day + ' 23:59:59'
        this.createTimeRange[0] = this.listQuery.createBeginTime
        this.createTimeRange[1] = this.listQuery.createEndTime
      } */
    },
    // 根据tableData数组长度设置dateList区间数组
    setDateList(data) {
      if(data.length > 0) {
        let maxTime, minTime;
        let timeArr = []
        data.forEach(v => {
          let d = new Date(v.createTime)
          timeArr.push(d.getTime())
        })
        //最大值
        maxTime  = Math.max.apply({}, timeArr)
        //最小值
        minTime  = Math.min.apply({}, timeArr)

        this.dateList = this.getDayAll(minTime,maxTime)
        if(data.length < 2) {
          this.priceList = [data[0].purchasePrice]
          this.numList = [data[0].purchaseQuantity]
        }
      }else {
        this.dateList = []
      }
    },
    //商品id,createTime换取采购单号
    getPurchaseIdByProductId(proId,createTime) {
      let ids = this.tableData.filter(v => v.productId == proId && v.createTime == createTime)
      let idStr = ''
      if(ids.length > 1) {
        ids.forEach(v => {
          idStr  += v.purchaseId +'、'
        })
        idStr = idStr.replace(/\、$/g, '')
      }else if(ids.length === 1){
        idStr = ids[0].purchaseId
      }
      return idStr
    },
    drawLine() {
      let preChart= echarts.init(document.getElementById('myCharts'))
      preChart.dispose();
      let myChart = echarts.init(document.getElementById('myCharts'))

      let seriesArr = [];
      if (this.purchaseOrderData.priceList) {
          seriesArr.push({name: '采购价', type: 'line', yAxisIndex: 0, data: this.priceList});
        //  seriesArr.push({name: '采购数量', type: type, yAxisIndex: 1, data: this.numList});
      } else {
          for (let item in this.purchaseOrderData) {
            if (item.indexOf('priceList_') == 0) {
              const num = item.substr(10, item.length-1)
              let proArr = this.tableData.filter(v => v.productId == num)
              let productName = proArr.length > 0 ? proArr[0].productName : ''
              let priceObj = {name: item.substr(10, item.length-1)+productName, type: 'line', yAxisIndex: 0, data: this.purchaseOrderData[item]}
              seriesArr.push(priceObj);
            }/* else if (item.indexOf('numList_') == 0) {
              let numObj = {name: '采购数量' + item.substr(7, item.length-1), type: type, yAxisIndex: 1, data: this.purchaseOrderData[item]}
              if(type === 'bar') {
                numObj.barMaxWidth = '5%'
              }
              seriesArr.push(numObj);
            }*/
          }
      }

      let that = this;
      let option = {
       /* title: {
          text: '采购记录'
        },*/
        tooltip: {
          trigger: 'axis',
          padding: [5,10],
          formatter: function (params) {
            var str = '';
            // console.log('params', params);
            let title = ''
            let timeStr = params[0].name + '<br/>'
            let content = ''
            let purchaseIds = ''
            params.forEach(item=>{
              let pid = item.seriesName.match(/^\d+/)[0]
              purchaseIds = that.getPurchaseIdByProductId(pid,item.axisValue)
              if(purchaseIds) {
                title += `${pid}对应采购单号: ${purchaseIds}<br/>`
              }
              // title += `${purchaseIds}，`
              if(item.seriesIndex == params.length - 1) {
                title = title.substr(0,title.length - 1) + '<br/>'
              }
              if(item.value) {
                content += `<div style="display: flex;align-items:center;justify-content: flex-start;">
                <span style="width: 10px;height:10px; border-radius: 50%;background: ${item.color};
                margin-right: 5px;line-height: 10px;"></span><span>${pid}：${item.value}</span></div>`
              }
            })
            str += title + timeStr + content
            return str
          }
        },
        legend: {
          left: 'center',
          itemWidth: 8,//图标宽
          itemHeight: 10,//图标高
          itemGap: 13,//间距
          top:10,
          padding: [5, 10]
        },
       /* formatter: function (name) {
          return echarts.format.truncateText(name, 100, '14px Microsoft Yahei', '…');
        },*/
        /*formatter: function (name) {
          return name.length > 17 ? name.substr(0, 17) + '...' : name
        },*/
        toolbox: {
          feature: {
            saveAsImage: {}
          }
        },
        grid:{
          top:'30%',//距上边距

          left:'4%',//距离左边距

          right:'10%',//距离右边距
        },
        xAxis: {
          type: 'category',
          boundaryGap: true,
          data: this.dateList
        },
        yAxis: [
          {
            name: this.isRemovable==0?"单支采购价":"箱装采购价",
            type: 'value',
            position: 'left',
            axisLabel: {
              formatter: '{value}',
            }
          },
         /* {
            name: '采购数量',
            type: 'value',
            position: 'right',
            axisLabel: {
              formatter: '{value}'
            }
          },*/],
        series: seriesArr
      };
      if (option && typeof option === 'object') {
        myChart.setOption(option);
      }
    },
    checkDate(){
      if  ( this.createTimeRange == null  || (this.createTimeRange[0] == null && this.createTimeRange[1]==null) ) {
        this.msgError('请选择创建时间！')
        return
      }
    },

    handleSwitch(){
      // this.checkDate()
      this.getList()
      if (this.type=='列表'){
        this.showTable = true
        this.showChart = false
      }else {
        this.showTable = false
        this.showChart = true
        //this.$forceUpdate();
      }
    },
  }
}
</script>

<style scoped>

</style>

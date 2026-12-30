<template>
<div class="app-container">
  <div class="app-container">
        <el-card class="filter-container" shadow="never">
      <div>
        <i class="el-icon-search"></i>
        <span>筛选搜索</span>
        <el-button
          style="float:right"
          type="primary"
          @click="handleQuery()"
          size="small">
          查询搜索
        </el-button>
        <el-button
          style="float:right;margin-right: 15px"
          @click="resetQuery()"
          size="small">
          重置
        </el-button>
      </div>
      <div style="margin-top: 15px">
        <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
          <el-form-item label="退货单编号" prop="id" label-width="200">
            <el-input
              v-model="queryParams.id"
              placeholder="退货单编号"
              clearable
              onkeyup="this.value=this.value.replace(/[^\d]/g,'');"
              size="small"
              @keyup.enter.native="handleQuery"
            />
          </el-form-item>
          <el-form-item label="退款单号" prop="orderSn">
            <el-input
              v-model="queryParams.orderSn"
              placeholder="退款单号"
              clearable
              size="small"
              @keyup.enter.native="handleQuery"
            />
          </el-form-item>
          <!-- <el-form-item label="申请状态" prop="status">
            <el-select v-model="queryParams.status" placeholder="全部" size="small">
            <el-option v-for="item in statusOptions"
                       :key="item.value"
                       :label="item.label"
                       :value="item.value">
            </el-option>
            </el-select>
          </el-form-item> -->
          <el-form-item label="申请时间" prop="applyDateRange">
            <el-date-picker
              v-model="applyDateRange"
              size="small"
              style="width: 240px"
              value-format="yyyy-MM-dd"
              type="daterange"
              range-separator="-"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
            />
          </el-form-item>
          <el-form-item label="处理时间" prop="handleDateRange">
            <el-date-picker
              v-model="handleDateRange"
              size="small"
              style="width: 240px"
              value-format="yyyy-MM-dd"
              type="daterange"
              range-separator="-"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
            />
          </el-form-item>
        </el-form>
      </div>
    </el-card>
    <el-table v-loading="loading" :data="orderReturnApplyList" @selection-change="handleSelectionChange" border>
      <!-- <el-table-column type="selection" width="55" align="center"  /> -->
      <el-table-column label="退货单编号" align="center" prop="id" width="100" />
      <el-table-column label="退款单号" align="center" prop="orderSn"  >
        <template slot-scope="scope">{{scope.row.orderSn}}</template>
      </el-table-column>
      <el-table-column label="申请时间" align="center" prop="createTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime2(scope.row.createTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
       <el-table-column label="用户姓名" align="center">
        <!-- <template slot-scope="scope">{{scope.row | getUsername}}</template> -->
         <template slot-scope="scope">{{scope.row.username}}</template>
      </el-table-column>
      <el-table-column label="退款金额" align="center" prop="returnAmount" />
      <el-table-column label="物流公司" align="center" prop="expressCompany" />
      <el-table-column label="物流单号" align="center" prop="expressNumber" />
      <el-table-column label="申请状态" align="center" prop="status">
        <template slot-scope="scope">{{scope.row.status|formatStatus}}</template>
      </el-table-column>
      <el-table-column label="处理时间" align="center" prop="handleTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.handleTime, '{y}-{m}-{d}') |formatHandleTime}}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            type="plain"
            @click="selectShopOrderApply(scope.row)"
          >选 择</el-button>
        </template>
      </el-table-column>
    </el-table>

<!--    分页标签-->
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

import { listOrderReturnApply, getOrderReturnApplyDetailsData, detailsForStockIn } from "@/api/shop/orderReturnApply";
const defaultStatusOptions = [
  {
    label: '等待审核',
    value: 0
  },{
    label: '审核通过',
    value: 1
  },{
    label: '商品寄回',
    value: 2
  },{
    label: '审核拒绝',
    value: 3
  },{
    label: '退款失败',
    value: 4
  },{
    label: '退款成功',
    value: 5
  }
];
  const defaultListQuery = {
    pageNum: 1,
    pageSize: 10,
    warehouseId : null,
    status:null
  };

export default {
  name: "OrderReturnApplyComponent",
  props: ['queryParams'],
  data() {
    return {
      listQuery: Object.assign({}, defaultListQuery),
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
      // 订单退货申请表格数据
      orderReturnApplyList: [],
      applyDateRange:[],
      handleDateRange:[],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 申请状态：0-&gt;待处理；1-&gt;退货中；2-&gt;已完成；3-&gt;已拒绝字典
      statusOptions: Object.assign({}, defaultStatusOptions),
      multipleSelection:[],
      operateType:null,


      // 表单参数
      form: {},
      radio: '1',
      dialogFormVisible: false,
      visible: false,
      orderId: '',
      tip: ''
    };
  },
  watch: {
    queryParams(val, newval) {
      //监听传输过来的值
      this.getList();
    }
  },
  created() {
    this.getList();

  },
  filters: {
    formatStatus(value){
      if (value =='0'){
        return '等待审核';
      }else if (value =='1'){
        return '审核通过';
      }else if (value =='2'){
        return '商品寄回';
      }else if (value =='3'){
        return '审核拒绝';
      }else if (value == '4'){
        return '退款失败';
      }else if (value == '5'){
        return '退款成功';
      }
    },
    formatHandleTime(value){
      if (value==null){
        return '';
      }else {
        return value;
      }
    },
    formatReturnAmount(value){
      if (value==null){
        return this.getCurrency() + '0.0';
      }else {
        return this.getCurrency() + value;
      }
    },
    getUsername(row) {
      if (row.member) {
        return row.member.username;
      }
    }
  },
  methods: {
    addDateRange(params, applyDateRange, handleDateRange) {
      console.log(applyDateRange)
      let search = params;
      search.applyBeginTime = null;
      search.applyEndTime = null;
      search.handleBeginTime = null;
      search.handleEndTime = null;
      if (applyDateRange != null && applyDateRange.length > 0) {
        search.applyBeginTime = applyDateRange[0];
        search.applyEndTime = applyDateRange[1];
      }
      if (handleDateRange != null && handleDateRange.length > 0) {
        search.handleBeginTime = handleDateRange[0];
        search.handleEndTime = handleDateRange[1];
      }
      return search;
    },
    /** 查询订单退货申请列表 */
    getList() {
      this.loading = true;
      this.listQuery.warehouseId = this.queryParams.warehouseId;
      this.listQuery.status = this.queryParams.status;
      this.listQuery.orderSn = this.queryParams.orderSn;
      this.listQuery.forStockIn = this.queryParams.forStockIn;
      this.listQuery.id = this.queryParams.id;
      listOrderReturnApply(this.addDateRange(this.listQuery, this.applyDateRange, this.handleDateRange)).then(response => {
        console.log('apply', response);
        this.orderReturnApplyList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    /** 搜索按钮操作 */
    handleQuery() {

      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.applyDateRange = [];
      this.handleDateRange= [];
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    parseTime2(time, fm) { // 解析时间  time: 时间戳或者实践对象 fm: 格式 默认是{y}-{m}-{d} {h}:{i}:{s}
      if (arguments.length === 0) {
        return null
      }
      const format = fm || '{y}-{m}-{d} {h}:{i}:{s}'
      let date
      if (typeof time === 'object') {
        date = time
      } else {
        if (('' + time).length === 10) time = parseInt(time) * 1000
        date = new Date(time)
      }
      const formatObj = {
        y: date.getFullYear(),
        m: date.getMonth() + 1,
        d: date.getDate(),
        h: date.getHours(),
        i: date.getMinutes(),
        s: date.getSeconds(),
        a: date.getDay()
      }
      const time_str = format.replace(/{(y|m|d|h|i|s|a)+}/g, (result, key) => {
        let value = formatObj[key]
        if (key === 'a') return ['一', '二', '三', '四', '五', '六', '日'][value - 1]
        if (result.length > 0 && value < 10) {
          value = '0' + value
        }
        return value || 0
      })
      return time_str
    },
    selectShopOrderApply(row) {

      detailsForStockIn
      if (this.queryParams.forStockIn = 1) {
        detailsForStockIn(row.id).then(response => {

          var orderReturnApply = response.data;
          var productList = orderReturnApply.shopPortionReturnProductList;

          row.productList = productList;
          this.$emit("setApply", row);
        });
        
      } else {
        getOrderReturnApplyDetailsData(row.id).then(response => {
          console.log('response ', response);
          var orderReturnApply = response.data;
          var productList = orderReturnApply.shopPortionReturnProductList;
          console.log('return apply  productList', productList);
          row.productList = productList;
          this.$emit("setApply", row);
        });
      }


    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    }
  }
};
</script>
<style scoped>
.el-dialog{
  display: flex;
  flex-direction: column;
  margin:0 !important;
  position:absolute;
  top:50%;
  left:50%;
  transform:translate(-50%,-50%);
}

</style>

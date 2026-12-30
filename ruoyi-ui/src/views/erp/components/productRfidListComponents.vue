<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="状态" prop="warehouseProductsStatus">
        <el-select v-model="queryParams.warehouseProductsStatus" placeholder="请选择状态" filterable>
          <el-option
            v-for="o in warehouseProductsStatusEnum"
            :key="o.code"
            :label="o.name"
            :value="parseInt(o.code)"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="盘点状态" prop="warehouseId" v-if="type === 'check'">
        <el-select v-model="queryParams.checkStatus" placeholder="请选择盘点状态" filterable>
          <el-option
            v-for="o in stockCheckDetailRfidCheckStatus"
            :key="o.code"
            :label="o.name"
            :value="parseInt(o.code)"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="货位号" prop="itemNo" v-if="type === 'check'">
        <el-input
          v-model="queryParams.itemNo"
          placeholder="请输入货位号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="RFID编码" prop="name">
        <el-input
          v-model="queryParams.rfid"
          placeholder="请输入RFID编码"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="商品编码" prop="name">
        <el-input
          v-model="queryParams.productCode"
          placeholder="请输入商品编码"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="进仓单编号" prop="name" v-if="false">
        <el-input
          v-model="queryParams.stockInId"
          placeholder="请输入进仓单编号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="进仓时间" prop="stockInTimeRage" v-if="stockInTimeShow">
        <el-date-picker
          v-model="stockInTimeRage"
          size="small"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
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
        <el-button type="cyan" icon="el-icon-search" size="mini" v-hasPermi="['erp:check:list']" @click="handleQuery">
          搜索
        </el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8" v-if="productRfidList.length > 0">
      <el-button
          v-if="queryParams.type === 'stockIn' && printRfidShow"
          type="primary"
          size="mini"
          @click="handlePrintRfid(null, queryParams.stockInId)"
      >打印标签
      </el-button>
      <el-button
          v-if="queryParams.type === 'stockIn'&& !printRfidShow"
          type="danger"
          size="mini"
          @click="handlePrintRfidAgain(null, queryParams.stockInId)"
      >重新打印标签
      </el-button>
      <el-button
          v-if="(type === 'check' && checkId != null) || type === 'stockIn'"
          type="warning"
          size="mini"
          @click="handleExport()"
      >导出
      </el-button>
    </el-row>

    <div v-if="detailArray.length > 0">
      <el-table :data="detailArray">
        <el-table-column :label="constituteId ? '商品编号（套装）' : '商品编号'" align="center" prop="productId"/>
        <el-table-column :label="constituteId ? '商品编码（套装）' : '商品编码'" align="center" prop="productCode" v-if="detail.productCode"/>
        <el-table-column :label="constituteId ? '商品名称（套装）' : '商品名称'" align="center" prop="productName"/>
        <el-table-column label="规格名称" align="center" prop="productSkuName" v-if="detail.productSkuName"/>
      </el-table>
    </div>

    <br>

    <div>
      <el-table v-loading="loading" :data="productRfidList">
        <el-table-column label="货位号" align="center" prop="itemNo" v-if="type === 'check'"/>
        <el-table-column label="商品编号" align="center" prop="productId" v-if="type === 'constitute_set' || checkId != null" :width="columnWidth.productId"/>
        <el-table-column label="商品名称" align="center" prop="productName" v-if="type === 'constitute_set' || checkId != null" :width="columnWidth.productName"/>
        <el-table-column label="规格名称" align="center" prop="skuStockName" v-if="type === 'constitute_set' || checkId != null" :width="columnWidth.skuStockName"/>
        <el-table-column label="RFID编码" align="center" prop="rfid" :width="columnWidth.rfid"/>
        <el-table-column label="商品编码" align="center" prop="productCode" :width="columnWidth.productCode"/>
        <el-table-column label="备注" align="center" prop="adjustRemark" v-if="type === 'adjust'" :width="columnWidth.adjustRemark"/>
        <el-table-column label="状态" align="center" prop="warehouseProductsStatus" :width="columnWidth.warehouseProductsStatus">
          <template slot-scope="scope">
            <span>{{ scope.row.warehouseProductsStatus | formatErpStockAdjustStatus }}</span>
          </template>
        </el-table-column>
        <el-table-column label="盘点状态" align="center" prop="checkStatus" v-if="type === 'check'" :width="columnWidth.checkStatus">
          <template slot-scope="scope">
            <span>{{ scope.row.checkStatus | formatErpStockCheckDetailRfidCheckStatus }}</span>
          </template>
        </el-table-column>
        <el-table-column label="进仓单编号" align="center" prop="stockInId" v-if="false"/>
        <el-table-column label="进仓时间" align="center" prop="stockInTime" v-if="false">
          <template slot-scope="scope">
            <span>{{ parseTime(scope.row.stockInTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" align="center" prop="createTime" :width="columnWidth.createTime">
          <template slot-scope="scope">
            <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="更新时间" align="center" prop="updateTime" :width="columnWidth.updateTime">
          <template slot-scope="scope">
            <span>{{ parseTime(scope.row.updateTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="打印状态" align="center" prop="warehouseProductsStatus" v-if="queryParams.type === 'stockIn'" :width="columnWidth.printStatus">
          <template slot-scope="scope">
            <span>{{ scope.row.printStatus | formatRfidPrintStatus }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" v-if="queryParams.type === 'stockIn'" :width="columnWidth.operate">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="text"
              v-if="!scope.row.rfid && scope.row.printStatus === -1"
              @click="handlePrintRfid(scope.row.productCode, null)"
            >打印标签
            </el-button>
            <el-button
              size="mini"
              type="text"
              v-else
              @click="handlePrintRfidAgain(scope.row.productCode, null)"
              ><span style="color: #ff0b0b">重新打印标签</span></el-button>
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

    <el-dialog title="选择标签类型" :visible.sync="selectLabelTypeOpen" append-to-body width="30%">
      <el-form ref="printForm" :model="printParams" :rules="labelRules">
        <el-form-item label="标签类型" label-width="120px" prop="labelType">
          <el-select v-model="printParams.labelType" placeholder="请选择标签类型" clearable style="width: 240px;">
            <el-option
              v-for="dict in labelTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="dict.dictValue"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="selectLabelTypeOpen = false">取 消</el-button>
        <el-popover
          placement="top"
          width="160"
          v-model="visible"
          style="padding-left: 10px">
          <p>是否确认打印RFID标签?</p>
          <div style="text-align: right; margin: 0">
            <el-button size="mini" type="text" @click="visible = false">取消</el-button>
            <el-button type="primary" v-show="printType === 'new'" size="mini" @click="printRfid()" >确定</el-button>
            <el-button type="primary" v-show="printType ==='again'" size="mini" @click="printRfidAgain()" >确定</el-button>
          </div>
          <el-button slot="reference" type="primary">确定</el-button>
        </el-popover>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import {
  getProductRfidList,
  toPrintRfid,
  toPrintRfidAgain,
  queryTotalPrintStatus,
  exportProductRfidList
} from '@/api/erp/rfid'
import {
  ErpStockCheckDetailRfidCheckStatusEnum,
  WarehouseProductsStatusEnum,
  LabelTypeEnum,
  RfidPrintStatusEnum
} from '@/enums/erp/rfidEnum'
import { exportProducts } from '@/api/erp/warehouseProducts'

export default {
  name: 'ProductRfidList',
  props: {
    detail: {
      id: Number,
      productId: Number,
      productName: String,
      productSkuName: String,
      productCode: String,
      detailId : Number
    },
    type: String,
    constituteId: Number, // 组装单专用
    constituteWarehouseProductsId: Number, // 组装单专用
    checkId: Number,  // 盘点单专用
  },
  data() {
    return {
      // 不要直接修改里面的值，参考 initColumnWidth 进行初始化
      columnWidth: {
        productId: '80px',
        productName: null,
        skuStockName: null,
        rfid: null,
        productCode: null,
        adjustRemark: null,
        warehouseProductsStatus: '100px',
        checkStatus: null,
        createTime: null,
        updateTime: null,
        printStatus: '100px',
        operate: null
      },

      stockInTimeRage: [],
      createTimeRage: [],
      updateTimeRage: [],
      warehouseProductsStatusEnum: WarehouseProductsStatusEnum,
      stockCheckDetailRfidCheckStatus: ErpStockCheckDetailRfidCheckStatusEnum,
      labelTypeOptions: null,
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
        constituteId: null,
        labelType: null,
        itemNo: null
      },
      //打印参数
      printParams: {
        labelType: null,
        productCode: null,
        stockInId: null,
      },
      labelRules: {
        labelType:[
          {required: true, message: "标签类型不能为空", trigger: "change"}
        ]
      },
      detailType: null,
      // 表单参数
      form: {},
      // 表单校验
      rules: {},

      showDetail: {},

      detailArray: [],
      stockInTimeShow: true,
      printRfidShow: true,
      //选择标签类型窗口
      selectLabelTypeOpen: false,
      visible: false,
      printType:'',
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
    console.log('rfid list component create', this.detail)
    console.log(this.detail)

    //获取打印标签类型
    this.getDicts("sys_rfid_label_type").then(response => {
      this.labelTypeOptions = response.data;

      this.printParams.labelType = this.labelTypeOptions[0].dictValue
    });

    if (this.detail) {
      this.detailArray[0] = this.detail
    }
    if (this.type === 'stockOut') {
      this.stockInTimeShow = false
    }
    this.initColumnWidth()
    this.getList()

  },
  watch: {},
  methods: {
    initColumnWidth() {
      if (this.type === 'check') {
        if (this.checkId) {
          this.columnWidth.productId = '80px'
          this.columnWidth.productName = '400px'
          // this.columnWidth.skuStockName = '250px'
          this.columnWidth.rfid = '220px'
          this.columnWidth.productCode = '200px'
          this.columnWidth.warehouseProductsStatus = '80px'
          this.columnWidth.checkStatus = '80px'
          this.columnWidth.createTime = '150px'
          this.columnWidth.updateTime = '150px'
        }
      }
    },
    handleExport() {
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      const queryParams = this.queryParams
      this.$confirm('是否确认导出仓库商品数据项', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportProductRfidList(queryParams)
      }).then(response => {
        loading.close()
        this.download(response.msg)
      }).catch(() => {
        loading.close()
      })
    },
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
      this.queryParams.itemNo = null

      this.handleQuery()
    },
    /** 查询商品rfid列表 */
    getList() {
      if (this.detail) {
        this.queryParams.id = this.detail.id
        this.queryParams.detailId = this.detail.detailId;
        this.queryParams.stockInId = this.detail.stockInId
        this.queryParams.productId = this.detail.productId
        this.queryParams.skuStockId = this.detail.skuStockId
      }
      this.queryParams.type = this.type
      this.queryParams.constituteId = this.constituteId
      this.queryParams.constituteWarehouseProductsId = this.constituteWarehouseProductsId
      this.queryParams.checkId = this.checkId
      getProductRfidList(this.addDateRange(this.queryParams, this.stockInTimeRage, this.createTimeRage, this.updateTimeRage)).then(response => {
        this.productRfidList = response.rows
        this.total = response.total
        if (response.sign === 0) {
          this.printRfidShow = false
        }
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
    addDateRange(params, stockInTimeRange, createTimeRange, updateTimeRange) {
      let search = params
      search.stockInBeginTime = null
      search.stockInEndTime = null
      search.createBeginTime = null
      search.createEndTime = null
      search.updateBeginTime = null
      search.updateEndTime = null

      if (stockInTimeRange != null && stockInTimeRange.length > 0) {
        search.stockInBeginTime = stockInTimeRange[0]
        search.stockInEndTime = stockInTimeRange[1]
      }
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
    //打印标签
    handlePrintRfid(productCode, stockInId) {
      queryTotalPrintStatus().then(response => {
        if (response.code === 200) {
          this.printParams.productCode = productCode;
          this.printParams.stockInId = stockInId;
          this.printParams.productId = this.detailArray[0].productId;
          this.printParams.skuStockId = this.detailArray[0].skuStockId;
          this.selectLabelTypeOpen = true;
          this.printParams.labelType = this.labelTypeOptions[0].dictValue;
          this.printType = 'new';
        }
      })
    },
    //重新打印标签
    handlePrintRfidAgain(productCode, stockInId) {
      queryTotalPrintStatus().then(response => {
        if (response.code === 200) {
          this.printParams.productCode = productCode;
          this.printParams.stockInId = stockInId;
          this.printParams.productId = this.detailArray[0].productId;
          this.printParams.skuStockId = this.detailArray[0].skuStockId;
          this.selectLabelTypeOpen = true;
          this.printParams.labelType = this.labelTypeOptions[0].dictValue;
          this.printType = 'again';
        }
      })
    },
    printRfid() {
      this.$refs['printForm'].validate(valid => {
        if (valid) {
          toPrintRfid(this.printParams).then(response => {
            if (response.code === 200) {
              this.getList()
              this.msgSuccess('提交成功')
              this.selectLabelTypeOpen = false;
            }
          })
        }
      })
      this.visible = false;
    },
    printRfidAgain() {
      this.$refs['printForm'].validate(valid => {
        if (valid) {
          toPrintRfidAgain(this.printParams).then(response => {
            if (response.code === 200) {
              this.getList()
              this.msgSuccess('提交成功')
              this.selectLabelTypeOpen = false;
            }
          })
        }
      })
      this.visible = false;
    },
  }
}
</script>

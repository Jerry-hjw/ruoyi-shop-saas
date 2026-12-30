<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">

      <el-form-item label="调价单" prop="scppId">
        <el-input
          v-model="queryParams.scppId"
          placeholder="调价单号"
          clearable
          oninput="value=value.replace(/[^\d]/g,'')"
          maxlength="9"
          @blur="cleanValue(queryParams.scppId)"
          size="small"
        >
        </el-input>
      </el-form-item>
      <el-form-item label="仓库" prop="warehouseType">
        <el-select v-model="queryParams.warehouseType" placeholder="请选择仓库类型" clearable size="small">
          <el-option
            v-for="dict in warehouseTypeOptions"
            :key="dict.k"
            :label="dict.v"
            :value="dict.k"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="商品名称" prop="productName">
        <el-input
          v-model="queryParams.productName"
          placeholder="请输入商品"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="规格" prop="productSkuName">
        <el-input
          v-model="queryParams.productSkuName"
          placeholder="请输入规格"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="商品编号" prop="productId">
        <el-input
          v-model="queryParams.productId"
          placeholder="请输入商品编号"
          clearable
          oninput="value=value.replace(/[^\d]/g,'')"
          maxlength="9"
          @blur="cleanValue(queryParams.productId)"
          size="small"
        >
        </el-input>
      </el-form-item>
      <el-form-item label="商品货号" prop="productSn">
        <el-input
          v-model="queryParams.productSn"
          placeholder="请输入商品货号"
          clearable

          size="small"
        >
        </el-input>
      </el-form-item>

      <el-form-item label="创建时间">
        <el-date-picker
          v-model="settleDateRange"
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
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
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
          v-hasPermi="['shop:history:export']"
        >导出</el-button>
      </el-col>
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="historyList" @selection-change="handleSelectionChange">
<!--      <el-table-column type="selection" width="55" align="center" />-->
      <el-table-column label="ID" align="center" prop="id" v-if="false"/>

      <el-table-column label="调价单" align="center" prop="scppId"  width="100"/>

      <el-table-column label="仓库" align="center" prop="warehouseType">
        <template slot-scope="scope">
          <span>{{ scope.row.warehouseType | formatWarehouseType }}</span>
        </template>
      </el-table-column>
      <el-table-column label="商品编号" align="center" prop="productId"  width="100"/>
      <el-table-column label="商品货号" align="center" prop="productSn" width="150"/>
      <el-table-column label="商品" align="center" prop="productName"  width="350"/>
      <el-table-column label="规格" align="center" prop="productSkuName" width="150"/>
      <el-table-column label-class-name="deleteLine" label="零售价（前）" width="125" align="center" prop="originalPriceBefore"  />
      <el-table-column label-class-name="deleteLine" label="零售价（后）" width="125" align="center" prop="originalPriceAfter"  />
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
      <el-table-column label="总部利润价（后）" width="125" align="center" prop="totalProfitPriceAfter"  />
      <el-table-column label="总部利润（前）" width="125" align="center" prop="totalProfitBefore"  />
      <el-table-column label="总部利润（后）" width="125" align="center" prop="totalProfit"  />
      <el-table-column label="锚定币种" width="125" align="center" prop="exchangeCurrency"  />
      <el-table-column label="调价汇率（前）" width="125" align="center" prop="exchangeRateBefore"  />
      <el-table-column label="调价汇率（后）" width="125" align="center" prop="exchangeRateAfter"  />
      <el-table-column label="汇率浮动比例" width="125" align="center" prop="exchangeRateRatio"  />
      <el-table-column label="操作人" align="center" prop="creator"  :formatter="creatorFormat" width="120"/>
      <el-table-column label="审核人" align="center" prop="approver" :formatter="approverFormat" width="120"/>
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
import { listHistory, getHistory, exportHistory } from "@/api/shop/history";
import {numberFormat} from "@/utils/ruoyi";
import { WarehouseType } from '@/enums/shop/orderEnum'

export default {
  name: "History",
  components: {
  },
  data() {
    return {
      //创建时间
      settleDateRange: [],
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
      // 调价单历史表格数据
      historyList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // ID字典
      idOptions: [],
      // 仓库类型：0保税仓；1国内仓；2海外仓字典
      warehouseTypeOptions: [{"k":0,"v":"保税仓"},{"k":1,"v":"国内仓"},{"k":2,"v":"海外仓"}],
      // 商品id字典
      productIdOptions: [],
      // 调价单id字典
      scppIdOptions: [],
      // 规格id字典
      skuStockIdOptions: [],
      // 会员价格字典
      priceBeforeOptions: [],
      // 会员价格字典
      priceAfterOptions: [],
      // 初级加盟价格字典
      agentPriceBeforeOptions: [],
      // 初级加盟价格字典
      agentPriceAfterOptions: [],
      // 高级加盟价格字典
      secAgentPriceBeforeOptions: [],
      // 高级加盟价格字典
      secAgentPriceAfterOptions: [],
      // 区域加盟价字典
      regionalAgentPriceBeforeOptions: [],
      // 区域加盟价字典
      regionalAgentPriceAfterOptions: [],
      // 省级加盟价字典
      provincialAgentPriceBeforeOptions: [],
      // 省级加盟价字典
      provincialAgentPriceAfterOptions: [],
      // 市场价字典
      originalPriceBeforeOptions: [],
      // 市场价字典
      originalPriceAfterOptions: [],
      // 操作人字典
      creatorOptions: [],

      // 审核人字典
      approverOptions: [],
      // 审核时间字典
      approveTimeOptions: [],
      // 创建时间字典
      createTimeOptions: [],

      // 商品名称字典
      productNameOptions: [],
      // 商品规格字典
      productSkuNameOptions: [],
      // 商品货号字典
      productSnOptions: [],

      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        warehouseType: null,
        productId: null || this.$route.query.id,
        scppId: null,
        skuStockId: null,
        priceBefore: null,
        priceAfter: null,
        agentPriceBefore: null,
        agentPriceAfter: null,
        secAgentPriceBefore: null,
        secAgentPriceAfter: null,
        regionalAgentPriceBefore: null,
        regionalAgentPriceAfter: null,
        provincialAgentPriceBefore: null,
        provincialAgentPriceAfter: null,
        originalPriceBefore: null,
        originalPriceAfter: null,
        creator: null,
        approver: null,
        approveTime: null,
        createTime: null,
        productName: null,
        productSkuName: null,
        productSn: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
      }
    };
  },
  created() {
    this.getList();
    this.getDicts("${column.dictType}").then(response => {
      this.idOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.productIdOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.scppIdOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.productNameOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.productSkuNameOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.productSnOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.skuStockIdOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.priceBeforeOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.priceAfterOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.agentPriceBeforeOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.agentPriceAfterOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.secAgentPriceBeforeOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.secAgentPriceAfterOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.regionalAgentPriceBeforeOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.regionalAgentPriceAfterOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.provincialAgentPriceBeforeOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.provincialAgentPriceAfterOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.originalPriceBeforeOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.originalPriceAfterOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.creatorOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.createTimeOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.approverOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.approveTimeOptions = response.data;
    });
  },
  filters: {
    formatWarehouseType(code) {
      for (const o of WarehouseType) {
        if (o.code === code) {
          return o.name
        }
      }
    }
  },
  methods: {
    addDateRange(params, settleDateRange) {
      let search = params
      search.settleTimeBegin = null
      search.settleTimeEnd = null
      if (settleDateRange != null && settleDateRange.length > 0) {
        search.settleTimeBegin = settleDateRange[0]
        search.settleTimeEnd = settleDateRange[1]+' 23:59'
      }
      return search
    },
    /** 查询调价单历史列表 */
    getList() {
      this.loading = true;
      listHistory(this.addDateRange(this.queryParams,this.settleDateRange)).then(response => {
        this.historyList = response.rows;
        console.log('list',this.historyList)
        this.total = response.total;
        this.loading = false;
      });
    },
    // ID字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 仓库类型：0保税仓；1国内仓；2海外仓字典翻译
    warehouseTypeFormat(row, column) {
      if(row.warehouseType) {
        return this.warehouseTypeOptions[row.warehouseType].v||'';
      }
    },
    // 商品id字典翻译
    productIdFormat(row, column) {
      return this.selectDictLabel(this.productIdOptions, row.productId);
    },
    // 调价单id字典翻译
    scppIdFormat(row, column) {
      return this.selectDictLabel(this.scppIdOptions, row.scppId);
    },

    //商品名称
    productNameFormat(row, column) {
      return this.selectDictLabel(this.productNameOptions, row.productName);
    },
    //规格
    productSkuNameFormat(row, column) {
      return this.selectDictLabel(this.productSkuNameOptions, row.productSkuName);
    },
    //商品货号
    productSnFormat(row, column) {
      return this.selectDictLabel(this.productSnOptions, row.productSn);
    },

    // 规格id字典翻译
    skuStockIdFormat(row, column) {
      return this.selectDictLabel(this.skuStockIdOptions, row.skuStockId);
    },
    // 会员价格字典翻译
    priceBeforeFormat(row, column) {
      return this.numberFormat(this.priceBeforeOptions, row.priceBefore);
    },
    // 会员价格字典翻译
    priceAfterFormat(row, column) {
      return this.numberFormat(this.priceAfterOptions, row.priceAfter);
    },
    // 初级加盟价格字典翻译
    agentPriceBeforeFormat(row, column) {
      return this.numberFormat(this.agentPriceBeforeOptions, row.agentPriceBefore);
    },
    // 初级加盟价格字典翻译
    agentPriceAfterFormat(row, column) {
      return this.numberFormat(this.agentPriceAfterOptions, row.agentPriceAfter);
    },
    // 高级加盟价格字典翻译
    secAgentPriceBeforeFormat(row, column) {
      return this.numberFormat(this.secAgentPriceBeforeOptions, row.secAgentPriceBefore);
    },
    // 高级加盟价格字典翻译
    secAgentPriceAfterFormat(row, column) {
      return this.numberFormat(this.secAgentPriceAfterOptions, row.secAgentPriceAfter);
    },
    // 区域加盟价字典翻译
    regionalAgentPriceBeforeFormat(row, column) {
      return this.numberFormat(this.regionalAgentPriceBeforeOptions, row.regionalAgentPriceBefore);
    },
    // 区域加盟价字典翻译
    regionalAgentPriceAfterFormat(row, column) {
      return this.numberFormat(this.regionalAgentPriceAfterOptions, row.regionalAgentPriceAfter);
    },
    // 省级加盟价字典翻译
    provincialAgentPriceBeforeFormat(row, column) {
      return this.numberFormat(this.provincialAgentPriceBeforeOptions, row.provincialAgentPriceBefore);
    },
    // 省级加盟价字典翻译
    provincialAgentPriceAfterFormat(row, column) {
      return this.numberFormat(this.provincialAgentPriceAfterOptions, row.provincialAgentPriceAfter);
    },
    // 市场价字典翻译
    originalPriceBeforeFormat(row, column) {
      return this.numberFormat(this.originalPriceBeforeOptions, row.originalPriceBefore);
    },
    // 市场价字典翻译
    originalPriceAfterFormat(row, column) {
      return this.numberFormat(this.originalPriceAfterOptions, row.originalPriceAfter);
    },
    // 操作人字典翻译
    creatorFormat(row, column) {
      // return this.selectDictLabel(this.creatorOptions, row.creator);
      return row.creatorName;
    },

    // 审核人字典翻译
    approverFormat(row, column) {
      // return this.selectDictLabel(this.approverOptions, row.approver);
      return row.approverName;
    },
    // 审核时间字典翻译
    approveTimeFormat(row, column) {
      return this.selectDictLabel(this.approveTimeOptions, row.approveTime);
    },
    createTimeFormat(row, column) {
      return this.selectDictLabel(this.createTimeOptions, row.createTime);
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
        warehouseType: null,
        productId: null,
        scppId:null,
        skuStockId: null,
        priceBefore: null,
        priceAfter: null,
        agentPriceBefore: null,
        agentPriceAfter: null,
        secAgentPriceBefore: null,
        secAgentPriceAfter: null,
        regionalAgentPriceBefore: null,
        regionalAgentPriceAfter: null,
        provincialAgentPriceBefore: null,
        provincialAgentPriceAfter: null,
        originalPriceBefore: null,
        originalPriceAfter: null,
        creator: null,
        approver: null,
        approveTime: null,
        createTime: null,
        productName: null,
        productSkuName: null,
        productSn: null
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
      this.queryParams.productId=null;
      this.settleDateRange = []
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },

    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有调价单历史数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportHistory(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    },
  }
};
</script>

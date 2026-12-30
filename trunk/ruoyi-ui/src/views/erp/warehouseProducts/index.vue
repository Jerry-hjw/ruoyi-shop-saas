<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="仓库" prop="warehouseId">
        <el-select v-model="queryParams.warehouseId" placeholder="请选择仓库" filterable>
          <el-option
            v-for="item in warehouseIdOptions"
            :key="item.key"
            :label="item.value"
            :value="parseInt(item.key)"
          >
            <span style="float: left">{{ item.value }}</span>
            <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName }}</span>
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
<!--      <el-form-item label="入仓单完成时间" prop="stockInTime">
        <el-date-picker clearable size="small" style="width: 200px"
          v-model="queryParams.stockInTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="选择入仓单完成时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="进仓单id" prop="stockInId">
        <el-input
          v-model="queryParams.stockInId"
          placeholder="请输入进仓单id"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>-->
      <el-form-item label="商品编号" prop="productId">
        <el-input
          v-model="queryParams.productId"
          placeholder="请输入商品编号"
          clearable
          size="small"
          @blur="cleanValue(queryParams.productId)"
        />
      </el-form-item>
      <el-form-item label="商品名称" prop="productName">
        <el-input
          v-model="queryParams.productName"
          placeholder="请输入商品名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="商品编码" prop="productCode">
        <el-input
          v-model="queryParams.productCode"
          placeholder="请输入商品编码"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="供应商" prop="supplier">
        <el-input
          v-model="queryParams.supplier"
          placeholder="请输入供应商"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="规格" prop="productSku">
        <el-input
          v-model="queryParams.productSku"
          placeholder="请输入规格"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
<!--      <el-form-item label="计量单位id" prop="unitId">
        <el-input
          v-model="queryParams.unitId"
          placeholder="请输入计量单位id"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>-->
      <el-form-item label="RFID" prop="rfid">
        <el-input
          v-model="queryParams.rfid"
          placeholder="请输入RFID"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
<!--      <el-form-item label="商品进货币种" prop="inCurrency" label-width="100px">
        <el-input
          v-model="queryParams.inCurrency"
          placeholder="请输入商品进货币种"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="商品成本价币种" prop="costPriceCurrency" label-width="110px">
        <el-input
          v-model="queryParams.costPriceCurrency"
          placeholder="请输入商品成本价币种"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>-->
      <el-form-item label="商品类型" prop="warehouseProductType">
        <el-select v-model="queryParams.warehouseProductType" class="input-width" placeholder="全部" filterable clearable>
          <el-option v-for="item in warehouseProductType"
                     :key="item.code"
                     :label="item.name"
                     :value="item.code">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" class="input-width" placeholder="全部" filterable clearable>
          <el-option v-for="item in selectStatusOptions"
                     :key="item.code"
                     :label="item.name"
                     :value="item.code">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="清算状态" prop="settleStatus">
        <el-select v-model="queryParams.settleStatus" class="input-width" placeholder="全部" filterable clearable>
          <el-option v-for="item in selectSettleStatusOptions"
                     :key="item.code"
                     :label="item.name"
                     :value="item.code">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="货位号" prop="itemNo">
        <el-input
          v-model="queryParams.itemNo"
          placeholder="请输入货位号"
          clearable
          size="small"
        />
      </el-form-item>
      <el-form-item label="进仓单号" prop="stockInId">
        <el-input
          v-model="queryParams.stockInId"
          placeholder="请输入进仓单编号"
          clearable
          size="small"
          @blur="cleanStockInValue(queryParams.stockInId)"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
<!--      <el-col :span="1.5">
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['system:products:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:products:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:products:remove']"
        >删除</el-button>
      </el-col>-->
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['erp:warehouseProducts:export']"
        >导出</el-button>
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="importItemNoOpen = true,$refs.files.clearFiles(),files = null"
          v-hasPermi="['erp:warehouseProducts:importItemNo']"
        >导入货位号</el-button>
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleTotalExport"
          v-hasPermi="['erp:warehouseProducts:totalExport']"
        >导出仓库总资产报表</el-button>
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleCountSubWarehouse"
          v-hasPermi="['erp:warehouseProducts:countSubWarehouse']"
        >查看子仓库商品数量</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="primary"
          icon="el-icon-printer"
          size="mini"
          @click="handleBatchReplay"
          :disabled="multiple"
          v-hasPermi="['erp:warehouseProducts:retypeRfid']"
        >批量重打标签</el-button>
      </el-col>
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table ref="multipleTable" v-loading="loading" :data="productsList" @selection-change="handleSelectionChange" :row-key="getRowKeys">
      <el-table-column type="selection" width="55" align="center" :reserve-selection="true" :selectable="checkboxSelect" />
      <el-table-column label="RFID" align="center" prop="id" v-if="false"/>
      <el-table-column label="进仓单号" align="center" prop="stockInId" width="150" />
      <el-table-column label="仓库" align="center" prop="warehouse" width="150" />
      <el-table-column label="子仓库" align="center" prop="warehouseSubName" width="150" />
<!--      <el-table-column label="入仓单完成时间" align="center" prop="stockInTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.stockInTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="进仓单id" align="center" prop="stockInId" />-->
      <el-table-column label="商品分类" align="center" prop="productCategoryName" width="200" />
      <el-table-column label="商品名称" align="center" prop="productName" width="200" />
      <el-table-column label="供应商" align="center" prop="supplier" width="90" />
      <el-table-column label="规格" align="center" prop="productSku" />
      <el-table-column label="计量单位" align="center" prop="unit" />
<!--      <el-table-column label="商品进货币种" align="center" prop="inCurrency" width="120" />-->
      <el-table-column label="商品进货价" align="center" prop="inPrice" width="100"  v-if="showCostPrice" :formatter="inPriceFormat"/>
<!--      <el-table-column label="商品成本价币种" align="center" prop="costPriceCurrency" width="120" />-->
      <el-table-column label="商品成本价" align="center" prop="costPrice" width="100"  v-if="false" />
      <el-table-column label="单支成本价" align="center" prop="singleCostPrice" width="100"   v-if="false" />
      <el-table-column label="商品类型" align="center">
        <template slot-scope="scope"> {{scope.row.warehouseProductType | formatWarehouseProductType}}</template>
      </el-table-column>
      <el-table-column label="状态" width="80" align="center">
        <template slot-scope="scope">{{scope.row.status | formatStatus}}</template>
      </el-table-column>
      <el-table-column label="清算状态" align="center" >
        <template slot-scope="scope"> {{scope.row.settleStatus | formatSettleStatus}}</template>
      </el-table-column>
      <el-table-column label="货位号" align="center" prop="itemNo" width="150" />
      <el-table-column label="商品编号" align="center" prop="productId" />
      <el-table-column label="RFID" align="center" prop="rfid" width="150" />
      <el-table-column label="商品编码" align="center" prop="productCode" width="150" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="更新时间" align="center" prop="updateTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.updateTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="进仓时间" align="center" prop="stockInTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.stockInTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="销售时间" align="center" prop="salesTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.salesTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="打印状态" align="center" prop="warehouseProductsStatus" width="100px">
        <template slot-scope="scope">
          <span>{{ scope.row.printStatus | formatRfidPrintStatus }}</span>
        </template>
      </el-table-column>
<!--      <el-table-column label="月结单号" align="center" prop="monthlyInvoiceNo" />-->
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="180">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-printer"
            v-if="scope.row.printStatus !== -1 && scope.row.status !== 3 && scope.row.warehouseProductType !== 3"
            @click="retypeRfid(scope.row)"
            v-hasPermi="['erp:warehouseProducts:retypeRfid']"
          >重打RFID标签</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-refresh"
            @click="handleReplace(scope.row)"
            v-if="((scope.row.status === 1 || scope.row.status === 2) && scope.row.isReplace === 0)"
            v-hasPermi="['erp:rfid:chooseWarehouseProduct']"
          >冻结替换</el-button>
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

    <!-- 添加或修改【请填写功能名称】对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="仓库ID" prop="warehouseId">
          <el-input v-model="form.warehouseId" placeholder="请输入仓库ID" />
        </el-form-item>
        <el-form-item label="入仓单完成时间" prop="stockInTime">
          <el-date-picker clearable size="small" style="width: 200px"
            v-model="form.stockInTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="选择入仓单完成时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="进仓单id" prop="stockInId">
          <el-input v-model="form.stockInId" placeholder="请输入进仓单id" />
        </el-form-item>
        <el-form-item label="商品id" prop="productId">
          <el-input v-model="form.productId" placeholder="请输入商品id" />
        </el-form-item>
        <el-form-item label="规格id" prop="skuStockId">
          <el-input v-model="form.skuStockId" placeholder="请输入规格id" />
        </el-form-item>
        <el-form-item label="计量单位id" prop="unitId">
          <el-input v-model="form.unitId" placeholder="请输入计量单位id" />
        </el-form-item>
        <el-form-item label="RFID" prop="rfid">
          <el-input v-model="form.rfid" placeholder="请输入RFID" />
        </el-form-item>
        <el-form-item label="RFID" prop="memberId">
          <el-input v-model="form.memberId" placeholder="请输入RFID" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 查看可以换的仓库商品列表 -->
    <el-dialog title="选择替换仓库商品" :visible.sync="replaceProductOpen" append-to-body width="70%">
      <replace-product-components v-if="replaceProductOpen" @replace="replace" :detail="replaceProductList"/>
      <span slot="footer" class="dialog-footer"/>
    </el-dialog>

    <!-- 查看可以换的仓库商品列表 -->
    <el-dialog title="查看子仓库数量" :visible.sync="countProductOpen" append-to-body width="70%">
      <count-by-sub-warehouse v-if="countProductOpen"/>
      <span slot="footer" class="dialog-footer"/>
    </el-dialog>

    <!-- 选择标签类型 -->
    <el-dialog title="选择标签类型" :visible.sync="selectLabelTypeOpen" append-to-body width="30%">
      <el-form ref="printForm" :model="printParams" :rules="labelRules">
        <el-form-item label="标签类型" label-width="120px" prop="labelType">
          <el-select v-model="printParams.labelType" placeholder="请选择标签类型" clearable style="width: 240px">
            <el-option
              v-for="o in labelTypeOptions"
              :key="o.code"
              :label="o.name"
              :value="parseInt(o.code)"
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
          <p>{{hint}}</p>
          <div style="text-align: right; margin: 0">
            <el-button size="mini" type="text" @click="visible = false">取消</el-button>
            <el-button type="primary" size="mini" @click="printRfid()" >确定</el-button>
          </div>
          <el-button slot="reference" type="primary">确定</el-button>
        </el-popover>
      </div>
    </el-dialog>

    <el-dialog title="选择子仓库" :visible.sync="selectSubWarehouseOpen" append-to-body width="360px">
      <el-form ref="subWarehouseForm" :model="subWarehouseForm" :rules="subWarehouseRules">
        <el-form-item label="子仓库" prop="warehouseSubId">
          <el-select v-model="subWarehouseForm.warehouseSubId" placeholder="请选择子仓库">
            <el-option
              v-for="dict in editWarehouseSubOptions"
              :key="dict.key"
              :label="dict.value"
              :value="parseInt(dict.key)"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer" style="text-align:center">
        <el-button @click="selectSubWarehouseOpen = false">取 消</el-button>
        <el-button type="primary" @click="handleEdit()" >确定</el-button>
      </div>
    </el-dialog>
    <el-dialog title="导入货位号" :visible.sync="importItemNoOpen" append-to-body width="400px">
      <el-form label-width="120px" :model="form">
        <el-form-item label="导入货位号">
          <el-upload  action="#" ref="files"
                      :limit=1
                      accept=".xls,.xlsx"
                      :before-upload="beforeUpload"
                      :http-request="requestUpload">
            <el-button slot="trigger" size="small" type="primary">选取文件</el-button>
          </el-upload>
          <div style="color: #c03639">限.xls,.xlsx格式文件</div>
          <div style="color: #c03639">注：尚未入仓的商品将不更新货位号</div>
        </el-form-item>
        </el-form>
      <div slot="footer" class="dialog-footer" style="text-align:center">
        <el-button @click="importItemNoOpen = false">取 消</el-button>
        <el-button type="primary" @click="handleImportItemNo()" >确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listProducts, getProducts, delProducts, addProducts, updateProducts, exportProducts, retypeRfid, importItemNo } from "@/api/erp/warehouseProducts";
import {WarehouseProductsStatusEnum, SettleStatusEnum, WarehouseProductTypeEnum} from "@/enums/erp/WarehouseProductsStatusEnum"
import Template from "../../shop/template";
import {checkShowCostPrice, listWarehouse} from '@/api/erp/warehouse'
import replaceProductComponents from "@/views/erp/components/warehouseProductReplaceListComponent";
import CountBySubWarehouse from "@/views/erp/warehouseProducts/countBySubWarehouse";
import { LabelTypeEnum, RfidPrintStatusEnum } from '@/enums/erp/rfidEnum'
import {listWarehouseSub } from "@/api/erp/warehouseSub"
import { queryTotalPrintStatus } from '@/api/erp/rfid'

export default {
  name: "WarehouseProducts",
  components: {
    Template,
    replaceProductComponents,
    CountBySubWarehouse
  },
  data() {
    const checkSubWarehouse = (rule, value, callback) => {
      if (this.subWarehouseCheck) {
        if (value === null || value === undefined || value === '') {
          callback(new Error("子仓库不能为空"));
        }
        callback();
      }
    };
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
      // 【请填写功能名称】表格数据
      productsList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 状态枚举
      selectStatusOptions: WarehouseProductsStatusEnum,
      selectSettleStatusOptions: SettleStatusEnum,
      warehouseProductType: WarehouseProductTypeEnum,
      warehouseIdOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        warehouse: null,
        stockInTime: null,
        stockInId: null,
        productId: null,
        productName: null,
        productSku: null,
        unitId: null,
        rfid: null,
        productCode: null,
        status: null,
        inCurrency: null,
        costPriceCurrency: null,
        settleStatus: null,
        warehouseProductType: null,
        warehouseId: null,
        supplier: null,
        warehouseSubId: null,
        itemNo: null,
      },
      //冻结替换窗口
      replaceProductOpen: false,
      //统计子仓库窗口
      countProductOpen: false,
      //冻结替换仓库商品列表
      replaceProductList: null,
      // 表单参数
      form: {},
      // 表单校验
      rules: {
      },
      //重打标签参数
      printParams: {
        labelType: null,
        ids: [],
      },
      //标签类型
      labelTypeOptions: LabelTypeEnum,
      //选择标签类型窗口
      selectLabelTypeOpen: false,
      visible: false,
      hint: '',
      isBatchReplay: false,
      labelRules: {
        labelType:[
          {required: true, message: "标签类型不能为空", trigger: "change"}
        ]
      },
      //子仓库字典
      warehouseSubOptions: [],

      //修改子仓库字典
      editWarehouseSubOptions:[],
      //修改子仓库弹窗
      selectSubWarehouseOpen: false,
      subWarehouseForm:{
        id:null,
        warehouseSubId: null
      },
      subWarehouseRules:{
        warehouseSubId: [
          {required: true, trigger: "change", validator: checkSubWarehouse}
        ]
      },
      subWarehouseCheck: false,
      importItemNoOpen: false,
      files:null,
      //图片遮罩层
      loadingImg: true,
      showCostPrice : false
    };
  },
  created() {
    //获取仓库类型
    this.getDicts('sys_warehouse_type').then(response => {
      this.warehouseTypeOptions = response.data
      //获取仓库列表
      this.getWarehouseOptions(this.warehouseTypeOptions)
    })
    this.getList();
    this.toCheckShowCostPrice();
  },
  filters: {
    formatStatus(code) {
      for (const o of WarehouseProductsStatusEnum) {
        if (o.code === code) {
          return o.name;
        }
      }
    },
    formatWarehouseProductType(code) {
      for (const o of WarehouseProductTypeEnum) {
        if (o.code === code) {
          return o.name;
        }
      }
    },
    formatSettleStatus(code) {
      for (const o of SettleStatusEnum) {
        if (o.code === code) {
          return o.name;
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
  },
  methods: {
    /** 查询【请填写功能名称】列表 */
    getList() {
      this.loading = true;
      listProducts(this.queryParams).then(response => {
        console.log(response)
        this.productsList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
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
        warehouse: null,
        stockInTime: null,
        stockInId: null,
        productId: null,
        productName: null,
        productSku: null,
        unitId: null,
        rfid: null,
        productCode: null,
        createTime: null,
        updateTime: null,
        status: null,
        inCurrency: null,
        costPriceCurrency: null,
        settleStatus: null,
        warehouseProductType: null,
        warehouseId: null,
        supplier: null,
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
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加【请填写功能名称】";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getProducts(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改【请填写功能名称】";
      });
    },
    isShow(row){
      if(row.status === 1 || row.status === 2 || row.isReplace==0){
        return true
      }
      if (row.isReplace == 0) {
        return true
      }
      if (row.warehouseProductType !== 3) {
        return true
      }


      (scope.row.status === 1 || scope.row.status === 2 || scope.row.isReplace==0) && scope.row.status != 0 && scope.row.warehouseProductType !== 3;
    },
    //未入仓不显示商品进货价
    inPriceFormat(row,colum) {
      if (row.status== -1 ){
       return  row.inPrice = ''
      }else{
        return  row.inPrice
      }
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateProducts(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addProducts(this.form).then(response => {
              this.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm('是否确认删除【请填写功能名称】编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delProducts(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    // 打开加载层
    openLoading() {
      this.loadingImg = this.$loading({
        lock: true,
        text: this.$t('tablecol.common_read'),
        spinner: "el-icon-loading",
        background: "rgba(0, 0, 0, 0.7)"
      });
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有仓库商品明细数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportProducts(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    },
    /** 导出仓库总资产表按钮操作 */
    handleTotalExport() {
      const queryParams = {
        statuss:[WarehouseProductsStatusEnum[1].code,
          WarehouseProductsStatusEnum[2].code,
          WarehouseProductsStatusEnum[3].code,
          WarehouseProductsStatusEnum[6].code]
      }
      this.$confirm('是否确认导出仓库总资产表?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return exportProducts(queryParams);
      }).then(response => {
        this.download(response.msg);
      })
    },
    /** 导入报表按钮操作 */
    handleImportItemNo() {
      let that = this;
      let formData = new FormData();
      formData.append("file", this.files);
      this.$confirm('是否确认导入所有仓库商品明细数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        that.openLoading();
        importItemNo(formData).then(response => {
          that.loadingImg.close();
          that.msgSuccess(response.msg);
          that.importItemNoOpen = false;
          that.getList();
        });
      })
    },
    // 上传预处理
    beforeUpload(file) {
      // this.openLoading();
      // console.log(file)
      // var fileMaxSize = parseFloat(this.fileMaxSize);
      // console.log("filesize:",this.fileMaxSize)
      // if (file.type.indexOf("image/") == -1) {
      //   this.msgError(this.$t('tablecol.cms_posterNews_uploadError'));
      // }else if(file.size > fileMaxSize * 1024 * 1024){
      //   this.msgError(this.$t('tablecol.cms_posterNews_uploadTip')+fileMaxSize.toString() + "M");
      // } else {
      //   const reader = new FileReader();
      //   reader.readAsDataURL(file);
      //   reader.onload = () => {
      //     this.options.img = reader.result;
      //   };
      // }
      // this.loadingImg.close();
    },
    // 覆盖默认的上传行为
    requestUpload(file) {
      console.log("files:" + file)
      this.files = file.file;
    },
    retypeRfid(row) {
      this.printParams.ids = [];
      queryTotalPrintStatus().then(response => {
        if (response.code === 200) {
          if (row.printLabelType) {
            this.printParams.labelType = row.printLabelType
          } else {
            this.printParams.labelType = this.labelTypeOptions[0].code
          }
          this.selectLabelTypeOpen = true
          this.printParams.ids.push(row.id);
          this.hint = '是否确认重打商品编号为"' + row.productId + '"的RFID标签?'
        }
      })
    },
    printRfid() {
      this.$refs['printForm'].validate(valid => {
        if (valid) {
          retypeRfid(this.printParams).then(response => {
            if (response.code === 200) {
              this.getList();
              this.msgSuccess("提交成功");
              this.selectLabelTypeOpen = false;
              if (this.isBatchReplay === true) {
                this.$refs.multipleTable.clearSelection()
              }
              this.isBatchReplay = false;
            }
          })
        }
      })
      this.visible = false;
    },
    toCheckShowCostPrice() {
      var that = this;
      checkShowCostPrice().then(response => {
        if (response.data) {
          that.showCostPrice = true;
        }
      });
    },
    //获取仓库列表
    getWarehouseOptions(warehouseTypeOptions) {
      var warehouseQueryParams = { pageNum: 0, pageSize: 99999999 }
      listWarehouse(warehouseQueryParams).then(response => {
        var warehouseList = response.rows
        var len = warehouseList.length
        var optionObj = null
        var optionArr = []
        var enableArr = []
        for (var i = 0; i < len; i++) {
          optionObj = {}
          optionObj.key = warehouseList[i].id
          optionObj.value = warehouseList[i].name
          optionObj.type = warehouseList[i].type
          for (var a = 0; a < warehouseTypeOptions.length; a++) {
            if (warehouseTypeOptions[a].dictValue == optionObj.type) {
              optionObj.typeName = warehouseTypeOptions[a].dictLabel
            }
          }
          if (warehouseList[i].status == 1) {//有效
            enableArr.push(optionObj)
          }
          optionArr.push(optionObj)
        }
        this.enableWarehouseIdOptions = enableArr
        this.warehouseIdOptions = optionArr
        this.getWarehouseSubOptions(this.warehouseIdOptions);
      })
    },
    cleanValue(value){
      this.queryParams.productId = value.replace(/[^\d]/g,'');
      return value.replace(/[^\d]/g,'');
    },
    cleanStockInValue(value) {
      this.queryParams.stockInId = value.replace(/[^\d]/g,'');
      return value.replace(/[^\d]/g,'');
    },
    handleReplace(row){
      this.replaceProductList = {};
      this.replaceProductList.productId = row.productId;
      this.replaceProductList.productName = row.productName;
      this.replaceProductList.productCode = row.productCode;
      this.replaceProductList.warehouseId = row.warehouseId;
     // this.replaceProductList.warehouseSubId = row.warehouseSubId;
      this.replaceProductList.oldWarehouseProductId = row.id;
      this.replaceProductOpen = true;
    },
    replace(data) {
      this.replaceProductOpen = data;
      this.getList();
    },
    getRowKeys(row) {
      return row.id
    },
    checkboxSelect(row, rowIndex) {
      if (row.printStatus !== -1 && row.status !== 3 && row.warehouseProductType !== 3) {
        return true
      } else {
        return false
      }
    },
    handleBatchReplay() {
      this.printParams.ids = [];
      queryTotalPrintStatus().then(response => {
        if (response.code === 200) {
          this.printParams.labelType = this.labelTypeOptions[0].code
          this.selectLabelTypeOpen = true
          this.printParams.ids = this.ids;
          this.isBatchReplay = true;
          this.hint = '是否确认批量重打选中的RFID标签?'
        }
      })
    },
    getWarehouseSubOptions(warehouseIdOptions) {
      listWarehouseSub().then(response => {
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
          }
          this.warehouseSubOptions = optionArr;
        }
      })
    },

    getEditWarehouseSubOptions(warehouseId) {
      listWarehouseSub({warehouseId: warehouseId}).then(response => {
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
            optionArr.push(optionObj);
          }
          this.editWarehouseSubOptions = optionArr;
        }
      })
    },
    handleEditSubWarehouse(row) {
      console.log(row)
      this.getEditWarehouseSubOptions(row.warehouseId);
      this.selectSubWarehouseOpen = true;
      this.subWarehouseForm.id = row.id;
      this.subWarehouseForm.warehouseSubId = null;
      if (row.warehouseSubId != null) {
        this.subWarehouseForm.warehouseSubId = row.warehouseSubId;
      } else {
        this.subWarehouseForm.warehouseSubId = this.editWarehouseSubOptions[0].key
      }
    },
    handleCountSubWarehouse(row) {
      console.log(row)
      this.countProductOpen = true;
    },
    handleEdit() {
      this.subWarehouseCheck = true;
      this.$refs['subWarehouseForm'].validate(valid => {
        if (valid) {
          updateProducts(this.subWarehouseForm).then(response => {
            this.selectSubWarehouseOpen = false;
            this.subWarehouseCheck = false;
            this.msgSuccess("修改成功")
            this.getList();
          })
        }
      })
    }
  }
};
</script>

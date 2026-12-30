<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
       <el-form-item label="原仓库" prop="fromWarehouseName">
         <el-select v-model="queryParams.fromWarehouseId" filterable="" placeholder="请选择仓库" size="small">
           <el-option
             v-for="item in warehouseIdOptions"
             :key="item.key"
             :label="item.value"
             :value="parseInt(item.key)">
             <span style="float: left">{{ item.value }}</span>
             <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName}}</span>
           </el-option>
        </el-select>
         <el-form-item label="原子仓库" prop="fromWarehouseSubId" label-width="100px" >
           <el-select v-model="queryParams.fromWarehouseSubId" placeholder="请选择子仓库" filterable  clearable size="small">
             <el-option
               v-for="item in warehouseSubIdOptions"
               :key="item.key"
               :label="item.value"
               :value="parseInt(item.key)"
             >
               <span style="float: left">{{ item.value }}</span>
               <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName }}</span>
             </el-option>
           </el-select>
         </el-form-item>
      </el-form-item>
      <el-form-item label="新仓库" prop="toWarehouseName">
        <el-select v-model="queryParams.toWarehouseId" filterable="" placeholder="请选择仓库" size="small">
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
      <el-form-item label="新子仓库" prop="fromWarehouseSubId" label-width="100px" >
        <el-select v-model="queryParams.toWarehouseSubId" placeholder="请选择子仓库" filterable  clearable size="small">
          <el-option
            v-for="item in warehouseSubIdOptions"
            :key="item.key"
            :label="item.value"
            :value="parseInt(item.key)"
          >
            <span style="float: left">{{ item.value }}</span>
            <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName }}</span>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="创建时间" prop="transferTime" label-width="100">
        <el-date-picker
          v-model="transferDaterange"
          size="small"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </el-form-item>
      <el-form-item label="审核时间" prop="approveTime" label-width="100">
        <el-date-picker
          v-model="approveDaterange"
          size="small"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['erp:transfer:add']"
        >新增</el-button>
      </el-col>
      <!-- <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['erp:transfer:remove']"
        >删除</el-button>
      </el-col> -->
      <!-- <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['erp:transfer:export']"
        >导出</el-button>
      </el-col> -->
    </el-row>

    <el-table v-loading="loading" :data="transferList" @selection-change="handleSelectionChange">
      <!-- <el-table-column type="selection" width="55" align="center"  /> -->
      <el-table-column label="调拔单编号" align="center" prop="id"  width="90" />
      <el-table-column label="原仓库" align="center" prop="fromWarehouseId" :formatter="fromWarehouseIdFormat" />
      <el-table-column label="原子仓库" align="center" prop="fromWarehouseSubId" :formatter="fromWarehouseSubIdFormat" />
      <el-table-column label="新仓库" align="center" prop="toWarehouseId" :formatter="toWarehouseIdFormat" />
      <el-table-column label="新子仓库" align="center" prop="toWarehouseSubId" :formatter="toWarehouseSubIdFormat" />
      <el-table-column label="创建时间" align="center" prop="transferTime" width="180" :formatter="approveTimeFormat">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.transferTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat" width="80">
        <template slot-scope="scope">
          <span>{{ scope.row.status | formatTransferStatus }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作人" align="center" prop="creatorName"  />
      <el-table-column label="审核时间" align="center" prop="approveTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="审核人" align="center" prop="approverName"  />

      <el-table-column label="拒绝理由" align="center" prop="rejectReason"  />
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row, 0)"
            v-hasPermi="['erp:transfer:edit']"
            v-if="scope.row.status === 0"
          >修改</el-button>
          <el-button size="mini" type="text"
            icon="el-icon-delete"
            v-if="scope.row.status === 0"
            @click="handleDelete(scope.row)"
            v-hasPermi="['erp:transfer:remove']"
          >删除</el-button>
          <el-button size="mini" type="text"
            icon="el-icon-upload"
            v-if="scope.row.status === 0"
            @click="handleUpdate(scope.row, 1)"
            v-hasPermi="['erp:transfer:approve']"
          > 审批</el-button>
          <el-button size="mini" type="text"
            icon="el-icon-close"
            v-if="scope.row.status === 1"
            v-has-permi="['erp:transfer:cancel']"
            @click="handleCancel(scope.row)"
          >取消</el-button>
          <el-button size="mini" type="text"
            icon="el-icon-view"
            v-if="scope.row.status > 0"
            @click="handleUpdate(scope.row, 2)"
            v-hasPermi="['erp:transfer:list']"
          > 查看</el-button>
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


    <!-- 添加或修改调拨单对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="90%" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px" :inline="true">
         <el-form-item label="从" prop="fromWarehouseId">
           <el-select v-model="form.fromWarehouseId" placeholder="请选择仓库" @change="fromWarehouseChange"  filterable clearable :disabled="actionType === 2 || actionType === 3 "  >
             <el-option
               v-for="item in enableWarehouseIdOptions"
               :key="item.key"
               :label="item.value"
               :value="parseInt(item.key)">
               <span style="float: left">{{ item.value }}</span>
               <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName}}</span>
             </el-option>
           </el-select>
        </el-form-item>
        <el-form-item label="子仓库" prop="fromWarehouseSubId" label-width="100px" >
          <el-select v-model="form.fromWarehouseSubId" placeholder="请选择子仓库" filterable :disabled="actionType === 2 || actionType === 3" clearable>
            <el-option
              v-for="item in fromWarehouseSubIdShowOptions"
              :key="item.key"
              :label="item.value"
              :value="parseInt(item.key)"
            >
              <span style="float: left">{{ item.value }}</span>
              <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="到" prop="toWarehouseId">
          <el-select v-model="form.toWarehouseId" placeholder="请选择目标仓库" @change="toWarehouseChange"  filterable  :disabled="actionType === 2 || actionType === 3"  >
            <el-option
              v-for="item in enableWarehouseIdOptions"
              :key="item.key"
              :label="item.value"
              :value="parseInt(item.key)">
              <span style="float: left">{{ item.value }}</span>
              <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName}}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="新子仓库" prop="toWarehouseSubId" label-width="100px" >
          <el-select v-model="form.toWarehouseSubId" placeholder="请选择子仓库" filterable clearable :disabled="actionType === 2 || actionType === 3 ">
            <el-option
              v-for="item in toWarehouseSubIdShowOptions"
              :key="item.key"
              :label="item.value"
              :value="parseInt(item.key)"
            >
              <span style="float: left">{{ item.value }}</span>
              <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <!-- el-form-item label="调拨时间" prop="transferTime">
          <el-date-picker clearable size="small" style="width: 200px"
            v-model="form.transferTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="选择调拨时间">
          </el-date-picker>
        </el-form-item -->
        <el-form-item label="审核时间" prop="approveTime" v-if="form.status > 0">
          <el-date-picker
            clearable size="small"
            style="width: 200px"
            :readonly="actionType === 2 || actionType === 3 "
            v-model="form.approveTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="选择审核时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="审核人" prop="approver" v-if="form.status > 0" >
          <el-input :readonly="actionType === 2 || actionType === 3 "  v-model="form.approverName" placeholder="请输入审核人" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input :readonly="actionType === 2 || actionType === 3 " type="textarea" v-model="form.remark" placeholder="请输入备注" style="width:500px" maxlength="200"  :autosize="{ minRows: 2, maxRows: 4}" />
        </el-form-item>
        <el-form-item label="拒绝理由" prop="rejectReason" v-if="form.status === 2" >
          <el-input :readonly="actionType === 2 || actionType === 3 " type="textarea" v-model="form.rejectReason" style="width:500px" maxlength="200"  :autosize="{ minRows: 2, maxRows: 4}" />
        </el-form-item>

        <el-row :gutter="10" class="mb8"  v-if="actionType < 2">
          <el-col :span="1.5">
            <el-button type="primary" icon="el-icon-plus" size="mini"
              @click="handleAddDetail"
            >新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button  icon="el-icon-refresh" size="mini"
              @click="handleResetForm"
            >重置</el-button>
          </el-col>
        </el-row>

        <el-table v-loading="loading" :data="form.stockTransferDetail"  @selection-change="handleDetailSelectionChange" >
          <!-- el-table-column type="selection" width="55" align="center" / -->
          <el-table-column label="Detail ID" align="center" prop="id" v-if="false"/>
          <el-table-column label="商品编号" align="center" prop="productId" >
            <template v-slot="scope">
              {{scope.row.productId}}
            </template>
          </el-table-column>
          <el-table-column label="商品" align="center" width="460" prop="productName" >
            <template v-slot="scope">
              {{scope.row.productName}}
            </template>
          </el-table-column>
          <el-table-column label="规格" align="center" width="220" prop="skuStockName" :formatter="skuProductNameFormat"   />
          <el-table-column label="库存" align="center" width="220" prop="stockQuantity"   />
          <el-table-column label="单位" align="center" prop="unitId" width="100" :formatter="unitIdFormat" />
          <el-table-column label="调拨数量" align="center" prop="transferTime"  >
            <template slot-scope="scope">
             <el-input-number style="width: 150px;"
               @change="checkInput(scope.row,scope.$index)"
               :disabled="actionType === 2 || actionType === 3 " v-model="scope.row.transferNumber" :min="1"   label="请输入调拨数量" size="samll"></el-input-number>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" width="150px" v-if="actionType < 2 || actionType === 3">
          <template slot-scope="scope" >
            <el-button
              type="danger"
              @click="handleDeleteDetail(scope.$index)"
              v-if="actionType < 2"
            >删除</el-button>
            <el-button
            size="mini"
            type="text"
            icon="el-icon-search"
            @click="checkRfidList(scope.row)"
            v-if="actionType === 3"
            >查看仓库商品列表</el-button>
          </template>
        </el-table-column>
         </el-table>

      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-if="actionType < 2" v-preventReClick >保 存</el-button>
        <el-button type="primary" @click="approveStockTransfer" v-if="actionType === 2" v-preventReClick >审批通过</el-button>
        <el-button type="danger" @click="rejectStockTransfer" icon="el-icon-delete" v-if="actionType === 2" v-preventReClick >拒 绝</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog title="请输入拒绝理由" :visible.sync="rejectReasonDialogOpen" width="20%" center append-to-body>
      <el-input type="textarea" v-model="rejectReasonText" placeholder="请输入"
               maxlength="100"  :autosize="{ minRows: 2, maxRows: 4}" />
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitReject" >确 定</el-button>
        <el-button @click="cancelRejectReason">取 消</el-button>
      </div>
    </el-dialog>


     <!-- <el-dialog title="选择商品" :visible.sync="productOpen" width="60" center append-to-body>
      <product-query ref="productDialog"   @setProduct="setProduct"  >
      </product-query>
    </el-dialog> -->

     <el-dialog title="选择原子仓库库存" :visible.sync="productOpen"  append-to-body width="50%">
        <inventoryComponents-dialog   v-if="productOpen" @setInventory="setProduct" :logo="form.fromWarehouseSubId" ></inventoryComponents-dialog>
      </el-dialog>

    <el-dialog title="调拨仓库商品列表" :visible.sync="productRfidOpen"  append-to-body width="65%">
      <product-rfid-components
        v-if="productRfidOpen"
        type="transfer"
        :detail="detail"
      />
      <span slot="footer" class="dialog-footer"/>
    </el-dialog>

  </div>
</template>
<script>
import {
  listTransfer,
  delTransfer,
  addTransfer,
  updateTransfer,
  exportTransfer,
  getTransferDetailsData,
  approveTransfer,
  cancel
} from '@/api/erp/transfer'
// import { listWareHouse } from '@/api/erp/stockIn'
import { listWarehouse} from "@/api/erp/warehouse";
import {listWarehouseSub} from "@/api/erp/warehouseSub";
import { listAllUnit } from '@/api/erp/unit'
import { getErpDetailListSizeLimit } from '@/api/erp/stockOut'
import WarehouseQuery from '@/views/erp/components/WarehouseQuery'
//import ProductQuery from '@/views/erp/components/ProductQuery';
//import inventoryComponents from '@/views/erp/components/inventoryComponents'
import inventoryComponents from '@/views/erp/components/subInventoryComponents'
import productRfidComponents from '@/views/erp/components/productRfidListComponents'
import { StockTransferStatusEnum } from '@/enums/erp/ErpStockTransferEnum'


const emptyRow = {id: 0, productId: null, productName: null, skuStockId: null, skuStockName: null, unitId:null, transferNumber:0,stockQuantity:0};

const emptyForm = {
        id: 0,
        transferTime: null,
        creator: null,
        creatorName: null,
        approveTime: null,
        approver: null,
        approverName: null,
        status: 0,
        rejectReason: null,
        remark: null,
        fromWarehouseId: null,
        fromWarehouseSubId: null,
        fromWarehouseName: null,
        fromWarehouseType:null,
        toWarehouseId: null,
        toWarehouseSubId: null,
        toWarehouseName: null,
        toWarehouseType: null,
        stockTransferDetail: [emptyRow]};

export default {
  name: "TransferIndex",
  components: {
    WarehouseQuery,
    "inventoryComponents-dialog": inventoryComponents,
    productRfidComponents
  },
  data() {
    return {
      detail: {
        id: Number,
        productId: Number,
        productName: String,
        productSkuName: String,
        stockQuantity: Number
      },
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      detailIds: [],
      // 非单个禁用
      single: true,
      detailSingle: true,
      // 非多个禁用
      multiple: true,
      detailMultiple:true,
      // 显示搜索条件
      showSearch: true,
      detailShowSearch: true,
      warehouseOpen: false,
      toWarehouseOpen : false,
      formWarehouseOpen : false,
      formToWarehouseOpen : false,
      warehouseQueryParams : {status: 1},
      productOpen : false,
      productRfidOpen : false,
      //是否进入审批页面
      // 0 : toAdd : 1 : toUpdate, 2 : toArpprove ,3 : toView
      actionType : 0,
      rejectReasonDialogOpen : false,
      rejectReasonText : '',
      // 总条数
      total: 0,
      transferDaterange :[],
      approveDaterange :[],
       // 调拨单表格数据
      transferList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 新仓库ID字典
      idOptions: [],
      // 调拨时间字典
      transferTimeOptions: [],
      // 操作人字典
      creatorOptions: [],
      // 审核时间字典
      approveTimeOptions: [],
      // 审核人字典
      approverOptions: [],
      // 状态：0->创建；1->已批准；2->拒绝；字典
      statusOptions: StockTransferStatusEnum,
      // 拒绝理由字典
      rejectReasonOptions: [],
      // 附言字典
      remarkOptions: [],
      // 原仓库ID字典
      fromWarehouseIdOptions: [],
      // 新仓库ID字典
      toWarehouseIdOptions: [],
      // 仓库ID字典
      warehouseIdOptions: [],
      // 启用的仓库ID字典
      enableWarehouseIdOptions: [],
      //子仓库字典
      warehouseSubIdOptions: [],
      fromWarehouseSubIdShowOptions:[],
      toWarehouseSubIdShowOptions:[],

      unitIdOptions : [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        transferTime: null,
        creator: null,
        approveTime: null,
        approver: null,
        status: null,
        rejectReason: null,
        fromWarehouseId: null,
        fromWarehouseSubId: null,
        fromWarehouseName :null,
        toWarehouseId: null,
        toWarehouseSubId: null,
        toWarehouseName: null,
        transferTimeBegin: null,
        transferTimeEnd: null,
        approveTimeBegin: null,
        approveTimeEnd: null,
      },
      // 表单参数
      form: {fromWarehouseId: null,
        toWarehouseId: null,
        fromWarehouseSubId: null,
        toWarehouseSubId: null,stockTransferDetail: []},
      //明细子表
      selectedRowIndex : null,
      // 表单校验
      rules: {
        fromWarehouseId: [{required: true, message: '请选择原仓库', trigger:'blur'}],
        fromWarehouseSubId: [{required: true, message: '请选择原子仓库', trigger:'blur'}],
        toWarehouseId: [{required: true, message: '请选择新仓库', trigger:'blur'}],
        toWarehouseSubId: [{required: true, message: '请选择新子仓库', trigger:'blur'}],
      },
      //明细列表记录数最大条数限制
      detailListLimit : 50,
      //当前选中的明细id
      transferDetailId: null,
      //提交check
      submitCheck: true,
    };
  },
  created() {


    // this.getDicts("erp_stock_transfer_status").then(response => {
    //   this.statusOptions = response.data;
    // });
    //获取仓库类型
    this.getDicts("sys_warehouse_type").then(response => {
      this.warehouseTypeOptions = response.data;


      //获取仓库列表
      this.getWarehouseOptions(this.warehouseTypeOptions);
    });

    this.getWarehouseOptions();
    this.getUnitOptions();

    this.getList();

    this.getErpDetailListSizeLimit();
  },
  filters: {
    formatTransferStatus(code) {
      for (const o of StockTransferStatusEnum) {
        if (o.code === code) {
          return o.name
        }
      }
    }
  },
  methods: {
    /** 查询调拨单列表 */
    getList() {
      this.loading = true;
      var transferDateRangeObj = {};
      transferDateRangeObj = this.addDateRange(transferDateRangeObj, this.transferDaterange);
      this.queryParams.transferTimeBegin = transferDateRangeObj.beginTime;
      this.queryParams.transferTimeEnd = transferDateRangeObj.endTime;

      var approveDateRangeObj = {};
      approveDateRangeObj = this.addDateRange(approveDateRangeObj, this.approveDaterange);
      this.queryParams.approveTimeBegin = approveDateRangeObj.beginTime;
      this.queryParams.approveTimeEnd = approveDateRangeObj.endTime;


      listTransfer(this.queryParams).then(response => {
        this.transferList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 调拨时间字典翻译
    transferTimeFormat(row, column) {
      return row.transferTime;
    },
    // 审核时间字典翻译
    approveTimeFormat(row, column) {
      return row.approveTime;
    },
    // 状态：0->创建；1->已批准；2->拒绝；字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    // 原仓库ID字典翻译
    fromWarehouseIdFormat(row, column) {
     return this.getWarehouseNameById(row.fromWarehouseId);
    },
    fromWarehouseSubIdFormat(row, column) {
      return this.getWarehouseSubNameById(row.fromWarehouseSubId);
    },
    // 新仓库ID字典翻译
    toWarehouseIdFormat(row, column) {
      return this.getWarehouseNameById(row.toWarehouseId);
    },
    toWarehouseSubIdFormat(row, column) {
      return this.getWarehouseSubNameById(row.toWarehouseSubId);
    },
    // 单位id字典翻译
    unitIdFormat(row, column) {
      if (this.unitIdOptions) {
          var keyArr = Object.keys(this.unitIdOptions);
          var valueArr = Object.values(this.unitIdOptions);
          var unitLen = keyArr.length;
          for (var i = 0; i < unitLen; i ++) {
            if (keyArr[i] == row.unitId) {
              return valueArr[i];
            }
          }
      }
      return row.unitId;
    },
    skuProductNameFormat(row, column) {
      var spData = '';
      if (row.skuStockName) {
        var obj = eval(row.skuStockName);
        for (var i=0; i<obj.length;i++) {
            spData = spData +  obj[i].key + ': ' + obj[i].value + ' ';
        }
      }
      return spData;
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
        transferTime: null,
        creator: null,
        approveTime: null,
        approver: null,
        status: 0,
        rejectReason: null,
        remark: null,
        fromWarehouseId: null,
        toWarehouseId: null,
        fromWarehouseSubId: null,
        toWarehouseSubId: null,
        stockTransferDetail: [],
        fromWarehouseName: '',
        toWarehouseName: '',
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
      this.queryParams.fromWarehouseId = null;
      this.queryParams.toWarehouseId = null;
      this.queryParams.fromWarehouseSubId = null;
      this.queryParams.toWarehouseSubId = null;
      this.approveDaterange = [];
      this.transferDaterange= [];
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    handleDetailSelectionChange(selection) {
      this.detailIds = selection.map(item => item.id)
      this.detailSingle = selection.length!==1
      this.detailMultiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.actionType = 0;
      this.title = "添加调拨单";

      this.form = emptyForm;
      this.form.stockTransferDetail = [];
      this.form.fromWarehouseName = '';
      this.form.fromWarehouseId = null;
      this.form.fromWarehouseSubId = null;
      this.form.toWarehouseName = '';
      this.form.toWarehouseId = null;
      this.form.toWarehouseSubId = null;
      this.fromWarehouseSubIdShowOptions = [];
      this.toWarehouseSubIdShowOptions = [];
    },
    /** 修改按钮操作 */
    // type = 0 toUdpate, actionType =1 toApprove ,2 =toView
    handleUpdate(row, type) {

      this.reset();
      const id = row.id || this.ids
      if (type === 0) {
          this.actionType = 1;
      } else if (type === 2) {
          this.actionType = 3;
      } else {
          this.actionType = 2;
      }
      getTransferDetailsData(id).then(response => {
        console.info('getTransferDetailsData', response.data)
        this.form.fromWarehouseId = response.data.fromWarehouseId;
        this.form.toWarehouseId = response.data.toWarehouseId;
        this.fromWarehouseChange();
        this.toWarehouseChange();
        this.form = response.data


        this.open = true;
        this.title = "修改调拨单-调拔单编号：" + this.form.id ;
        if (type === 2) {
            this.title = "调拨单号：" + this.form.id;
        } else if (type === 1){
            this.title = "审批-调拨单编号：" + this.form.id;
        }
      });
    },
    /** 提交按钮 */
    submitForm() {
        this.$refs["form"].validate(valid => {
          if (valid) {
              if (this.form.fromWarehouseSubId == this.form.toWarehouseSubId) {
                this.msgInfo('原子仓库与新子仓库不能一样，请重新选择。');
                return;
              }

              if (this.form.stockTransferDetail.length == 0) {
                  this.msgInfo('请至少选择一种商品。');
                  return;
              }
              for (var i = 0; i < this.form.stockTransferDetail.length; i++) {
                if (this.form.stockTransferDetail[i].productId == null) {
                  this.msgInfo('商品不能为空');
                  return false;
                }
                if (this.form.stockTransferDetail[i].transferNumber < 1 || !this.form.stockTransferDetail[i].transferNumber) {
                    this.msgInfo('商品调拔数量最小为1');
                    return;
                }
                if (this.form.stockTransferDetail[i].transferNumber > this.form.stockTransferDetail[i].stockQuantity) {
                  this.msgInfo('商品调拔数量不能大于可用库存');
                  return;
                }
              }

                if (this.form.id != 0) {
                    updateTransfer(this.form).then(response => {
                      this.msgSuccess("修改成功");
                      this.open = false;
                      this.getList();
                    });
                } else {
                  var addObj  ={};
                  addObj.fromWarehouseId = this.form.fromWarehouseId;
                  addObj.toWarehouseId = this.form.toWarehouseId;
                  addObj.fromWarehouseSubId = this.form.fromWarehouseSubId;
                  addObj.toWarehouseSubId = this.form.toWarehouseSubId;
                  addObj.remark = this.form.remark;
                  addObj.stockTransferDetail = this.form.stockTransferDetail;
                  addTransfer(addObj).then(response => {
                    this.msgSuccess("新增成功");
                    this.open = false;
                    this.getList();
                  });

                }
          }
        });
    },
    //审批通过调拔单
    approveStockTransfer () {
      var data = {};
      data.id = this.form.id;
      data.status = 1;// 1: 审批通过， 2:拒绝
      approveTransfer(data).then(response => {
          if(response.data && response.data.msg){
              this.msgError(response.data.msg);
              return;
          }
          this.msgSuccess("审批成功");
          this.open = false;
          this.getList();
      });
    },
    // 拒绝调拔单
    rejectStockTransfer() {
        this.rejectReasonDialogOpen = true;
        this.rejectReasonText ='';
    },
    submitReject() {
      var data = {};
      data.rejectReason = this.rejectReasonText;
      data.id = this.form.id;
      data.status = 2;// 1: 审批通过， 2:拒绝
      approveTransfer(data).then(response => {
              this.msgSuccess("审批成功");
              this.open = false;
               this.rejectReasonDialogOpen = false;
              this.getList();

      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm('是否确认删除调拨单编号为' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delTransfer(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    handleCancel(row){
      const ids = row.id || ids;
      this.$confirm('是否确认取消调拨单编号为' + ids + '的数据项？', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return cancel(ids);
      }).then(() => {
        this.getList();
        this.msgSuccess("取消成功");
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有调拨单数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportTransfer(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    },
    handleQueryWareHouse() {
       this.warehouseOpen = true;
    },
    handleQueryToWareHouse() {
       this.toWarehouseOpen = true;
    },
    cancelRejectReason () {
      this.rejectReasonDialogOpen = false;
      this.rejectReasonText ='';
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
        this.warehouseSubIdOptions = [];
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
          this.warehouseSubIdOptions = optionArr;
        }
      })
    },
    handleAddDetail(){

      if (this.form.fromWarehouseId == '' || this.form.fromWarehouseId == null) {
        this.msgInfo("请先选择原仓库");
        return;
      }

      if (this.form.fromWarehouseSubId == '' || this.form.fromWarehouseSubId == null) {
        this.msgInfo("请先选择原子仓库");
        return;
      }


      if (this.form.stockTransferDetail.length >= this.detailListLimit) {
           this.msgInfo("商品不能超过" + this.detailListLimit +"种。");
           return;
      }
      //var newRow = {id: null, productId: null, productName: null, skuStockId: null, skuStockName: null, unitId:null, transferNumber:0};
      if (this.form.stockTransferDetail == null) {
          this.form.stockTransferDetail=[];
      }
      this.productOpen = true;
      //this.form.stockTransferDetail.push(newRow);
    },
    handleDeleteDetailAll(){

    },
    handleFormWareHouse() {
        this.warehouseQueryParams.status = 1;
        this.formWarehouseOpen = true;
    },
    handleFormToWareHouse() {
        this.warehouseQueryParams.status = 1;
        this.formToWarehouseOpen = true;
    },
    handleQueryDetailProduct(index, row){
     //this.selectedRowIndex = index;
      this.productOpen = true;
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
      if (this.warehouseSubIdOptions) {
        for (let i = 0; i < this.warehouseSubIdOptions.length; i++) {
          if (warehouseSubId == this.warehouseSubIdOptions[i].key) {
            return this.warehouseSubIdOptions[i].value;
          }
        }
      }
      return warehouseSubName;
    },

    checkProductExists(data) {
      let result = false
      if (this.form.stockTransferDetail.length > 0) {
        this.form.stockTransferDetail.forEach(item=>{
          if (data.skuStockId !== null) {
            if (data.skuStockId == item.skuStockId && data.productId == item.productId) {
              result = true
            }
          }else{
            if ( data.productId == item.productId) {
              result = true
            }
          }
        })
      }
      return result
    },
    setProduct(data){
      if (data) {
      let result =   this.checkProductExists(data)
        if (result) {
          this.msgError("当前商品已存在与列表中，请重新选择！")
          return
        }else{
          const obj = {}
          obj.productId = data.productId;
          obj.productName = data.productName;
          obj.skuStockId = data.skuStockId;
          obj.skuStockName = data.productSku;
          obj.unitId = data.unitId;
          obj.unitName = data.unitName;
          obj.stockQuantity =data.stockQuantity;
          obj.transferNumber = 0;
          this.form.stockTransferDetail.push(obj)
          this.productOpen = false;
        }
      }
    },
    //删除明细按钮
    handleDeleteDetail(index){
        this.$delete(this.form.stockTransferDetail,index);
    },
    getUnitOptions() {
      listAllUnit().then(response => {
           this.unitIdOptions = response.data;
      });
    },
    handleResetForm(){
      this.reset();
    },
     getErpDetailListSizeLimit() {
        getErpDetailListSizeLimit().then(response => {

          this.detailListLimit = response.data;
            console.info('getErpDetailListSizeLimit', this.detailListLimit);
        });
     },
    checkRfidList(row) {
      this.detail.id = row.id
      this.detail.productId = row.productId
      this.detail.productName = row.productName
      this.detail.productSkuName = this.skuProductNameFormat(row)
      this.productRfidOpen = true
    },
    checkInput(row, index) {
      console.log(row)
      if (this.form.stockTransferDetail[index].transferNumber > row.stockQuantity) {
        this.msgError('调拨数量不能大于库存');
        return;
      }
      this.form.stockTransferDetail[index].transferNumber = row.transferNumber;
    },
    fromWarehouseChange() {
      console.log('fromWarehouseChange', this.form.fromWarehouseId);
      this.fromWarehouseSubIdShowOptions = [];
      this.form.stockTransferDetail = [];
      this.form.fromWarehouseSubId = null;
      let warehouseId = this.form.fromWarehouseId;
      for (let i = 0; i < this.warehouseSubIdOptions.length; i++){
        if (warehouseId == this.warehouseSubIdOptions[i].warehouseId) {
          this.fromWarehouseSubIdShowOptions.push(this.warehouseSubIdOptions[i]);
        }
      }



    },
    toWarehouseChange() {
      console.log('toWarehouseChange', this.form.toWarehouseId);
      this.toWarehouseSubIdShowOptions = [];
      this.form.stockTransferDetail = [];
      this.form.toWarehouseSubId = null;
      let warehouseId = this.form.toWarehouseId;
      for (let i = 0; i < this.warehouseSubIdOptions.length; i++){
        if (warehouseId == this.warehouseSubIdOptions[i].warehouseId) {
          this.toWarehouseSubIdShowOptions.push(this.warehouseSubIdOptions[i]);
        }
      }

    }
  }
};
</script>

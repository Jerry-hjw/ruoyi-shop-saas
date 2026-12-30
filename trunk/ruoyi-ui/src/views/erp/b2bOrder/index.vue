<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="110px">
      <el-form-item label="内部销售单编号" prop="b2bOrderId" >
        <el-input
          v-model="queryParams.b2bOrderId"
          placeholder="请输入内部销售单编号"
          clearable
          @blur="cleanValue(queryParams.b2bOrderId)"
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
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
        <el-select v-model="queryParams.warehouseSubId" placeholder="请选择子仓库" filterable>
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
      <el-form-item label="平台" prop="toPlatformId">
        <el-select v-model="queryParams.toPlatformId" placeholder="请选择平台" clearable size="small">
          <el-option
            v-for="dict in platformIdOptions"
            :key="dict.platformId"
            :label="dict.platformName"
            :value="dict.platformId"
          />
        </el-select>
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
      <el-form-item label="创建时间" prop="createTimeRange">
        <el-date-picker
          v-model="createTimeRange"
          size="small"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </el-form-item>
      <el-form-item label="审核时间" prop="approveTimeRange">
        <el-date-picker
          v-model="approveTimeRange"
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
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['erp:b2bOrder:add']"
        >新增</el-button>
      </el-col>
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="内部销售单号" align="center" prop="id" />
      <el-table-column label="仓库" align="center" prop="warehouseName" />
      <el-table-column label="子仓库" align="center" prop="warehouseSubName" />
      <!-- <el-table-column label="客户" align="center" prop="customerName" width="100" /> -->
      <el-table-column label="平台" align="center" prop="toPlatformName" width="100" />
      <el-table-column label="操作人" align="center" prop="creator" :formatter="creatorFormat" width="100" />
      <el-table-column label="审核人" align="center" prop="approve" :formatter="approveFormat" width="100" />
      <el-table-column label="创建时间" align="center" prop="approveTime" width="150">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="审核时间" align="center" prop="approveTime" width="150">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat" />
      <el-table-column label="备注" align="center" prop="remark"/>
      <el-table-column label="拒绝理由" align="center" prop="rejectReason" />
      <el-table-column label="完成时间" align="center" prop="completeTime" width="150">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.completeTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="180">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-show="scope.row.status === 0"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['erp:b2bOrder:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            v-show="scope.row.status === 0"
            icon="el-icon-upload"
            @click="handleJudge(scope.row)"
            v-hasPermi="['erp:b2bOrder:approve']"
          >审批
          </el-button>
          <el-button
            size="mini"
            type="text"
            v-show="!(scope.row.status === 0)"
            icon="el-icon-view"
            @click="handleView(scope.row)"
            v-hasPermi="['erp:b2bOrder:query']"
          >查看
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-show="scope.row.status === 0"
            v-hasPermi="['erp:b2bOrder:remove']"
          >删除</el-button>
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

    <!-- 添加或修改【内部销售单】对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="70%" append-to-body>
      <el-form ref="b2bOrderForm" :model="b2bOrderForm" :rules="b2bOrderFormRules" label-width="110px" :inline="true">
        <el-form-item label="选择仓库" prop="warehouseId">
          <el-select
            v-model="b2bOrderForm.warehouseId"
            placeholder="请选择仓库"
            @change="warehouseChange"
            filterable
            clearable
            :disabled="isNeedDisable"
          >
            <el-option
              v-for="item in enableWarehouseIdOptions"
              :key="item.key"
              :label="item.value"
              :value="parseInt(item.key)"
            >
              <span style="float: left">{{ item.value }}</span>
              <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="选择子仓库" prop="warehouseSubId" label-width="110px">
          <el-select
            v-model="b2bOrderForm.warehouseSubId"
            placeholder="请选择子仓库"
            @change="warehouseSubChange"
            filterable
            clearable
            :disabled="isNeedDisable"
          >
            <el-option
              v-for="item in warehouseSubIdShowOptions"
              :key="item.key"
              :label="item.value"
              :value="parseInt(item.key)"
            >
              <span style="float: left">{{ item.value }}</span>
              <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="选择平台" prop="toPlatformId">
          <el-select
            v-model="b2bOrderForm.toPlatformId"
            placeholder="请选择平台"
            @change="toPlatformChange"
            filterable
            clearable
            :disabled="isNeedDisable"
          >
            <el-option
              v-for="item in platformIdOptions"
              :key="item.platformId"
              :label="item.platformName"
              :value="parseInt(item.platformId)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="选择贸易类型" prop="toWarehouseType" v-if="isSelectTradType">
          <el-select
            v-model="b2bOrderForm.toWarehouseType"
            placeholder="请选择贸易类型"
            @change="toTradeTypeChange"
            filterable
            clearable
            :disabled="isNeedDisable"
          >
            <el-option
              v-for="item in tradeTypeOptions"
              :key="item.type"
              :label="item.name"
              :value="parseInt(item.type)"
            />
          </el-select>
        </el-form-item>
        <el-form-item style="width:97%" label="备注">
          <el-input
            style="width:500px"
            type="textarea"
            :disabled="isNeedDisable "
            v-model="b2bOrderForm.remark"
            placeholder="请输入备注"
            maxlength="200"
            clearable
            :autosize="{ minRows: 2, maxRows: 4}"
          />
        </el-form-item>
        <el-form-item style="width:97%" label="拒绝理由" v-if="status === 2" prop="rejectReason">
          <el-input style="width:500px" type="textarea" v-if="status === 2" :disabled="true"
                    v-model="b2bOrderForm.rejectReason" maxlength="100" placeholder="请输入拒绝理由"
                    :autosize="{ minRows: 2, maxRows: 4}"
          />
        </el-form-item>
      </el-form>
      <div style="margin-top: 20px"></div>
      <el-button
        type="primary"
        icon="el-icon-plus"
        v-if="(status === 0 && isUpdateB2bOrder) || status===''"
        size="mini"
        @click="handleStockOutAdd"
        v-hasPermi="['erp:b2bOrder:edit', 'erp:b2bOrder:add']"
      >新增
      </el-button>

      <!-- 添加修改或者是审批的弹框 -->
      <el-table v-loading="loading" :data="tableData"
                show-summary
                :summary-method="getSummaries"
                @selection-change="handleSelectionChange">
        <el-table-column label="商品编号" align="center" prop="productId">
          <template slot-scope="scope">
            {{ scope.row.productId }}
          </template>
        </el-table-column>
        <el-table-column label="商品" align="center" prop="productName" width="200">
          <template v-slot="scope">
            <span>{{ scope.row.productName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="规格" align="center" prop="skuStockId" :formatter="skuStockIdFormat" width="120"/>
        <el-table-column label="可用库存" align="center" prop="stockQuantity" width="110"/>
        <el-table-column label="单位" align="center" prop="unitId" :formatter="unitFormat"/>
        <el-table-column label="成本价" align="center" prop="costPrice" width="120"/>
        <el-table-column label="内部销售价" align="center" prop="price" width="120">
          <template slot-scope="scope" >
            <el-input
              @input="handleInput(scope.row,scope.$index)"
              :disabled="isNeedDisable"
              v-model="scope.row.price" >
            </el-input>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="130" align="center" prop="quantity">
          <template slot-scope="scope">
            <el-input-number style="width: 120px"
              @change="checkInput(scope.row,scope.$index)"
              :disabled="isNeedDisable"
              v-model="scope.row.quantity"
              :min="1"
            />
          </template>
        </el-table-column>
        <el-table-column label="小计"  align="center" prop="sumPrice" width="120" :key="2"/>
        <el-table-column
          v-if="(status === '' || isUpdateB2bOrder)"
          label="操作"
          align="center"
          :key="3"
        >
          <template slot-scope="scope">
            <el-button
              v-if="status === '' || isUpdateB2bOrder"
              type="danger"
              @click="handleDeleteTable(scope.$index)"
            >删除
            </el-button>
          </template>

        </el-table-column>
      </el-table>
      <div slot="footer" v-if="status === '' && !isUpdateB2bOrder" class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button type="primary" @click="submitForm('b2bOrderForm')" v-preventReClick :loading="submitLoading">确 定</el-button>
      </div>
      <div slot="footer" v-if="isUpdateB2bOrder" class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button type="primary" @click="submitForm('b2bOrderForm')" v-preventReClick :loading="submitLoading">保 存</el-button>
      </div>
      <div slot="footer" v-if="status === 0 && !isUpdateB2bOrder" class="dialog-footer">
        <el-button type="danger" @click="rejectVisible = true" v-preventReClick>拒 绝</el-button>
        <el-button type="primary" @click="auditPassForm" v-preventReClick>审 核 通 过</el-button>
      </div>
    </el-dialog>

    <el-dialog title="选择库存" :visible.sync="selectDialogVisible" append-to-body width="60%">
      <inventoryComponents-dialog v-if="selectDialogVisible" @setInventory="setInventory" :logo="b2bOrderForm"></inventoryComponents-dialog>
    </el-dialog>

    <el-dialog title="选择仓库" :visible.sync="warehouseQueryVisible" append-to-body width="50%">
      <warehouseQuery-dialog @setWarehouse="setWarehouse" :logo="warehouseQueryParams" v-bind:z-index="1"
                             ref="warehouseQuery"
      ></warehouseQuery-dialog>
    </el-dialog>

    <el-dialog title="填写拒绝理由" :visible.sync="rejectVisible" append-to-body width="70%">
      <el-input
        type="textarea"
        maxlength="100"
        :autosize="{ minRows: 2, maxRows: 4}"
        placeholder="请输入拒绝原因"
        v-model="rejectTextarea"
      >
      </el-input>
      <div slot="footer" class="dialog-footer">
        <el-button @click="rejectVisible = false">取 消</el-button>
        <el-button type="primary" @click="rejectForm">保 存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listOrder, getOrder, delOrder, addOrder, exportOrder, auditPass, reviewReject } from "@/api/erp/b2bOrder";
import { listWarehouse, listPlatform } from '@/api/erp/warehouse'
import unitDialog from '@/views/erp/components/unit.vue'
import detailDialog from '@/views/erp/components/ProductQuery.vue'
import warehouseQuery from '@/views/erp/components/WarehouseQuery.vue'
import inventoryComponents from '@/views/erp/components/BuildB2bOrderInventoryComponent.vue'
import inventoryHistoryComponents from '@/views/erp/components/inventoryHistoryComponents'
import eventBus from "../../../api/erp/eventBus";
import { listUser } from '@/api/system/user'
import {B2bOrderStatusEnum} from "@/enums/erp/B2bOrderEnum"
import {PayTypeEnum} from "@/enums/shop/orderEnum"
import { listCustomer } from "@/api/erp/customer";
import {listWarehouseSub} from "@/api/erp/warehouseSub";
import {toFixed} from "@/utils/common";
import {priceFormat} from "@/utils/amount";
import Template from "@/views/shop/template/index.vue";
export default {
  name: "B2bOrder",
  components: {
    Template,
    'detail-dialog': detailDialog,
    'warehouseQuery-dialog': warehouseQuery,
    'unitDialog-dialog': unitDialog,
    'inventoryComponents-dialog': inventoryComponents,
    'inventory_history_components': inventoryHistoryComponents,
  },
  data() {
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
      //状态
      status: '',
      b2bOrderId: '',
      isMask: false,
      warehouseQueryParams: { status: 1,  },
      // 【请填写功能名称】表格数据
      orderList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      reCheckOpen:false,
      // 主键id字典
      idOptions: [],
      // 仓库id字典
      warehouseIdOptions: [],
      enableWarehouseIdOptions: [],

      warehouseSubIdOptions: [],
      warehouseSubIdShowOptions:[],

      platformIdOptions: [],
      tradeTypeOptions:[],
      //客户字典
      customerOptions: [],
      // 支付方式字典
      paymentTypeOptions: [],
      // 状态(0:已创建，1:已审批，2:已拒绝，3:已完成)字典
      statusOptions: B2bOrderStatusEnum,
      //支付方式字典
      payTypeOptions: PayTypeEnum,
      // 备注字典
      remarkOptions: [],
      // 拒绝理由字典
      rejectReasonOptions: [],
      // 完成时间字典
      completeTimeOptions: [],
      // 操作员id字典
      operatorOptions: [],
      // 终端编号id字典
      terminalNumberIdOptions: [],
      //调解table
      tableData: [],
      reCheckTableData:[],
      //用户
      userOptions: [],
      //显示仓库弹框
      warehouseQueryVisible: false,
      selectDialogVisible: false,
      isNeedDisable: false,
      // 查询参数
      queryParams: {
        b2bOrderId:null,
        pageNum: 1,
        pageSize: 10,
        warehouseId: null,
        customerId: null,
        toPlatformId: null,
        creator: null,
        approve: null,
        approveTime: null,
        paymentType: null,
        status: null,
        rejectReason: null,
        completeTime: null,
        operator: null,
        terminalNumberId: null,
        approverBeginTime: null,
        approverEndTime: null,
        createBeginTime: null,
        createEndTime: null,
      },
      // 表单参数
      form: {},
      //调解单表单参数
      b2bOrderForm: {
        remark: '',
        warehouseId: '',
        warehouseSubId: '',
        toPlatformId: '',
        warehouseName: '',
        warehouseSubName: '',
        customerId: '',
        paymentType: '',
        slaveWarehouseId: '',
        productType: 0,
        toWarehouseType: '',
      },
      //表单校验
      b2bOrderFormRules: {
        warehouseId: [
          { required: true, message: '请选择仓库', trigger: 'change' }
        ],
        warehouseSubId: [
          { required: true, message: '请选择子仓库', trigger: 'change' }
        ],
        slaveWarehouseId: [
          { required: true, message: '请选择仓库', trigger: 'change' }
        ],
        toPlatformId: [
          { required: true, message: '请选择平台', trigger: 'change' }
        ],
        toWarehouseType: [
          { required: true, message: '请选择贸易类型', trigger: 'change' }
        ]
      },
      //复核
      reCheckForm:{
        remark: '',
        warehouseId: '',
        warehouseSubId: '',
        toPlatformId: '',
        warehouseName: '',
        warehouseSubName: '',
        customerId: '',
        paymentType: '',
        slaveWarehouseId: '',
        productType: 0,
        toWarehouseType: 0,
      },
      //表单校验
      reCheckRules: {
        warehouseId: [
          { required: true, message: '请选择仓库', trigger: 'change' }
        ],
        warehouseSubId: [
          { required: true, message: '请选择子仓库', trigger: 'change' }
        ],
        slaveWarehouseId: [
          { required: true, message: '请选择仓库', trigger: 'change' }
        ],
        toPlatformId: [
          { required: true, message: '请选择平台', trigger: 'change' }
        ],
        toWarehouseType: [
          { required: true, message: '请选择贸易类型', trigger: 'change' }
        ]
      },
      //是否显示选择贸易类型
      isSelectTradType: false,
      //是否显示修改按钮
      isUpdateB2bOrder: '',
      //拒绝理由
      rejectTextarea: '',
      rejectVisible: false,
      //创建时间
      createTimeRange: [],
      //审核时间
      approveTimeRange: [],
      // 表单校验
      rules: {
      },
      submitLoading: false,
    };
  },
  created() {
    //获取仓库类型
    this.getDicts('sys_warehouse_type').then(response => {
      this.warehouseTypeOptions = response.data
      //获取仓库列表
      this.getWarehouseOptions(this.warehouseTypeOptions)
    })
    listCustomer().then(response => {

      this.customerOptions = response.rows
    })
    //获取平台列表
    this.getPlatformOptions()
    this.getList();
    listUser().then(response => {
      this.userOptions = response.rows
    })
  },
  methods: {
    //获取商品和规格值
    setInventory(data) {
      if (data) {
        let result = this.checkProductExists(data)
        if (result) {
          this.msgError("当前商品已存在与列表中，请重新选择！")
          return
        } else {
          const obj = {}
          obj.productId = data.productId
          obj.productName = data.productName
          obj.skuStockId = data.skuStockId
          obj.productSku = data.productSku
          obj.stockQuantity = data.stockQuantity
          obj.lockQuantity = data.lockQuantity
          obj.unitId = data.unitId
          obj.unitName = data.unitName
          obj.warehouseId = data.warehouseId
          obj.warehouseName = data.warehouseName
          obj.costPrice = data.unitCost
          obj.quantity = 0
          obj.price = 0
          obj.inStockCost = 0
          this.tableData.push(obj)
          this.selectDialogVisible = false
        }
      }

    },
    checkProductExists(data) {
      let result = false
      if (this.tableData.length > 0) {
        this.tableData.forEach(item=>{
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


    //调节数量选择
    handleChange(index, value) {
      alert(value)
      this.tableData[this.tableRowIndex].quantity = value
    },
    /** 查询【请填写功能名称】列表 */
    getList() {
      this.loading = true;
      this.addDateRange(this.createTimeRange, this.approveTimeRange);
      listOrder(this.queryParams).then(response => {
        this.orderList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 主键id字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 仓库id字典翻译
    warehouseIdFormat(row, column) {
      if (this.warehouseIdOptions) {
        let len = this.warehouseIdOptions.length
        for (let i = 0; i < len; i++) {
          if (this.warehouseIdOptions[i].key == row.warehouseId) {
            return this.warehouseIdOptions[i].value
          }
        }
        return row.warehouseId
      }

      return this.selectDictLabel(this.warehouseIdOptions, row.warehouseId)
    },
    // 操作人(sys_user)字典翻译
    creatorFormat(row, column) {
      if (this.userOptions) {
        let values = this.userOptions.length
        for (let i = 0; i < values; i++) {
          if (this.userOptions[i].id == row.creator) {
            return this.userOptions[i].userName
          }
        }
        return row.creator
      }
    },
    // 审核人(sys_user)字典翻译
    approveFormat(row, column) {
      if (this.userOptions) {
        let values = this.userOptions.length
        for (let i = 0; i < values; i++) {
          if (this.userOptions[i].id == row.approve) {
            return this.userOptions[i].userName
          }
        }
        return row.approver
      }
    },
    // 审核时间字典翻译
    approveTimeFormat(row, column) {
      return this.selectDictLabel(this.approveTimeOptions, row.approveTime);
    },
    // 支付方式字典翻译
    paymentTypeFormat(row, column) {
      for (const o of PayTypeEnum) {
        if (o.code === row.paymentType) {
          return o.name;
        }
      }
    },
    // 状态(0:已创建，1:已审批，2:已拒绝，3:已完成)字典翻译
    statusFormat(row, column) {
      for (const o of B2bOrderStatusEnum) {
        if (o.code === row.status) {
          return o.name;
        }
      }
    },
    //单位字典翻译
    unitFormat(row, column) {
      return row.unitName
    },
    //规格id字典翻译
    skuStockIdFormat(row, column) {
      // return row.productSku[0].value;
      let sku = ''
      if (row.productSku) {
        if (row.productSku === null || row.productSku === '') {
          return ''
        }
        let sp = JSON.parse(row.productSku)
        if (sp) {
          for (let i = 0; i < sp.length; i++) {
            sku = sku + '   ' + sp[i].key + ':' + sp[i].value
          }
        }
        return sku
      } else {
        return sku
      }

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
        warehouseId: null,
        customerId: null,
        createTime: null,
        creator: null,
        approve: null,
        approveTime: null,
        paymentType: null,
        status: 0,
        remark: null,
        rejectReason: null,
        completeTime: null,
        operator: null,
        terminalNumberId: null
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
      this.approveTimeRange = [];
      this.createTimeRange = [];
      this.queryParams.approverBeginTime = '';
      this.queryParams.approverEndTime = '';
      this.queryParams.createBeginTime = '';
      this.queryParams.createEndTime = '';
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
      this.b2bOrderFormReset();
      this.isUpdateB2bOrder = false;
      this.isSelectTradType = false;
      this.isNeedDisable = false;
      this.submitLoading = false;
      this.tableData = []
      this.open = true;
      //先设置open 为 true 再使用nextTick
      this.$nextTick(() => {
        this.$refs.b2bOrderForm.clearValidate()
      })
      this.title = "添加【内部销售单】";
      // this.emptyTbale();
    },
    //删除按钮
    handleDeleteTable(index) {
      this.$delete(this.tableData, index)
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.isNeedDisable = false
      this.submitLoading = false;
      this.b2bOrderFormReset()
      this.emptyTbale()
      this.isUpdateB2bOrder = true
      this.getB2bOrderDetail(row);
      this.title = "修改【内部销售单】";
    },
    //审核按钮操作
    handleJudge(row) {
      this.isNeedDisable = true
      this.b2bOrderFormReset()
      this.emptyTbale()
      this.isUpdateB2bOrder = false
      this.getB2bOrderDetail(row);
      this.title = '审核【内部销售单】'
    },
    handleView(row) {
      this.isNeedDisable = true
      this.b2bOrderFormReset()
      this.emptyTbale()
      this.isUpdateB2bOrder = false
      this.getB2bOrderDetail(row);
      this.title = '查看【内部销售单】'
    },
    /** 提交按钮 */
    submitForm(b2bOrderForm) {
      this.$refs[b2bOrderForm].validate(valid => {
        if (valid) {
          let productList = []
          let len = this.tableData.length
          let productObj = {}
          let record = null
          if (len === 0) {
            this.msgInfo('请至少选择一种商品。');
            return;
          }
          for (let i = 0; i < len; i++) {
            record = this.tableData[i]
            if (record.productId == null || record.productId === '') {
              this.msgInfo('商品不能为空');
              return;
            }
            if (record.quantity > record.stockQuantity) {
              this.msgError("数量不能大于可用库存");
              return;
            }
            if (record.quantity > record.stockQuantity) {
              this.msgError("数量不能大于可用库存");
              return;
            }
            if (record.quantity > record.stockQuantity) {
              this.msgError("数量不能大于可用库存");
              return;
            }

            if (Number(record.price) <= 0 ){
              this.msgError("内部销售价不能小于等于0");
              return
            }
            if (Number(record.price) < Number(record.costPrice)){
              this.msgError("内部销售价不能小于成本价");
              return
            }
            if (Number(record.price)>= 99999999){
              that.msgError("内部销售价不能超过99999999。");
              return
            }

            productObj = {
              productId: record.productId,
              skuStockId: record.skuStockId,
              costPrice: record.costPrice,
              price: record.price,
              quantity: record.quantity,
              unitId: record.unitId
            }
            productList.push(productObj)
          }
          let params = new URLSearchParams()
          params.append('remark', this.b2bOrderForm.remark)
          params.append('b2bOrderId', this.b2bOrderId)
          params.append('warehouseId', this.b2bOrderForm.warehouseId)
          params.append('warehouseSubId', this.b2bOrderForm.warehouseSubId)
          params.append("toPlatformId", this.b2bOrderForm.toPlatformId)
          params.append("toWarehouseType", this.isSelectTradType ? this.b2bOrderForm.toWarehouseType : 2)
          params.append('b2bOrder', JSON.stringify(productList))
          this.submitLoading = true;
          addOrder(params).then(response => {
            this.msgSuccess(response.msg)
            this.open = false
            this.getList()
            setTimeout(() => {
              this.submitLoading = false;
            }, 3000)
          }).catch(response=>{
            this.submitLoading = false
          })
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm('是否确认删除【内部销售单】编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delOrder(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有【请填写功能名称】数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportOrder(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    },
    //曾加调节数
    handleStockOutAdd() {
      if (this.tableData.length >= this.detailListLimit) {
        this.msgInfo('商品不能超过' + this.detailListLimit + '种。')
        return
      }
      if (!this.b2bOrderForm.warehouseId) {
        this.msgError('需要选择仓库后才能进行该操作')
        return
      }
      if (!this.b2bOrderForm.warehouseSubId) {
        this.msgError('需要选择子仓库后才能进行该操作')
        return
      }
      //
      //eventBus.$emit('selectProduct', this.tableData)
      //this.tableRowIndex = index
      this.selectDialogVisible = true



      /*this.tableData.push(
        {
          //商品id
          productId: '',
          //商品名称
          productName: '',
          //规格
          skuStockId: '',
          //规格名称
          productSku: '',
          //库存数量
          stockQuantity: '',
          //销售数量
          quantity: 0,
          //会员价
          price: 0,
          //单位
          unitId: '',
          //单位名称
          unitName: '',
          //仓库id
          warehouseId: '',
          warehouseSubId: '',
          //仓库名称
          warehouseName: '',
          warehouseSubName: '',
          costPrice: 0,
          inStockCost:0,
          sumPrice:0
        }
      )*/
    },
    //清空弹框table
    emptyTbale() {
      this.tableData = [{
        //商品id
        productId: '',
        //商品名称
        productName: '',
        //规格
        skuStockId: '',
        //规格名称
        productSku: '',
        //库存数量
        stockQuantity: '',
        //销售数量
        quantity: 0,
        //会员价
        price: 0,
        //入仓成本价
        inStockCost:0 ,
        //单位
        unitId: '',
        //单位名称
        unitName: '',
        //仓库id
        warehouseId: '',
        warehouseSubId: '',
        //仓库名称
        warehouseName: '',
      }]
    },
    handleSelectProduct(index) {
      if (!this.b2bOrderForm.warehouseSubId) {
        this.msgError('需要选择子仓库后才能进行该操作')
        return
      }
      eventBus.$emit('selectProduct', this.tableData)
      this.tableRowIndex = index
      this.selectDialogVisible = true
      // this.isMask = true
    },
    //选择仓库弹框
    handleSelectWarehouse() {
      this.warehouseQueryVisible = true
    },
    //获取仓库信息
    setWarehouse(data) {
      // this.b2bOrderForm.warehouseType = data.type;
      if (this.b2bOrderForm.warehouseId) {
        if (this.b2bOrderForm.warehouseId != data.id) {
          this.emptyTbale()
          this.b2bOrderForm.warehouseId = data.id
          this.b2bOrderForm.warehouseName = data.name
          this.myid.id = data.id
        }
      } else {
        this.b2bOrderForm.warehouseId = data.id
        this.b2bOrderForm.warehouseName = data.name
        this.myid.id = data.id
      }
      this.warehouseQueryVisible = false
    },
    formWarehouseChange(value) {
      this.tableData = []
    },
    toPlatformChange(value) {
      this.tableData = []
      this.b2bOrderForm.toWarehouseType = ''
      this.isSelectTradType = value == 1
    },
    toTradeTypeChange(value) {
    },
    //表单重置
    b2bOrderFormReset() {
      this.resetForm('b2bOrderForm')
      this.b2bOrderForm.approveTime = ''
      this.b2bOrderForm.approver = ''
      this.b2bOrderForm.creator = ''
      this.b2bOrderForm.productName = ''
      this.b2bOrderForm.rejectReason = ''
      this.b2bOrderForm.remark = ''
      this.b2bOrderForm.toPlatformId = ''
      this.status = ''
      this.b2bOrderForm.warehouseId = ''
      this.b2bOrderForm.warehouseSubId = ''
      this.b2bOrderForm.warehouseName = ''
      this.b2bOrderForm.warehouseSubName = ''
      this.b2bOrderForm.paymentType = ''
      this.b2bOrderId = ''
      this.b2bOrderForm.customerId = ''
      this.b2bOrderForm.slaveWarehouseId = ''
      this.b2bOrderForm.toWarehouseType = ''
      this.b2bOrderForm.clearValidate
    },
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
    //获取平台列表
    getPlatformOptions() {
      let queryParam = {pageNum : 1, pageSize : 999999};
      listPlatform(queryParam).then(response => {
        this.platformIdOptions = response.data
      })
      this.tradeTypeOptions = [{"type":1,"name":"一般贸易"},{"type":0,"name":"跨境电商"}]
    },
    //大仓库变动的时候
    warehouseChange() {
      this.tableData = [];
      this.warehouseSubIdShowOptions = [];
      this.b2bOrderForm.warehouseSubId = null;
      let warehouseId = this.b2bOrderForm.warehouseId;
      this.warehouseSubIdShowOptions = this.warehouseSubIdOptions.filter(item=>item.warehouseId === warehouseId)

      /*for (let i = 0; i < this.warehouseSubIdOptions.length; i++){
        if (warehouseId == this.warehouseSubIdOptions[i].warehouseId) {
          this.warehouseSubIdShowOptions.push(this.warehouseSubIdOptions[i]);
        }
      }*/
      if (this.warehouseSubIdShowOptions.length > 0) {
        this.b2bOrderForm.warehouseSubId = this.warehouseSubIdShowOptions[0].id;
      }

    },
    warehouseSubChange() {
      this.tableData = [];
    },
    //拒绝
    rejectForm() {
      this.rejectVisible = false
      let params = new URLSearchParams()
      params.append('b2bOrderId', this.b2bOrderId)
      params.append('rejectReason', this.rejectTextarea)
      reviewReject(params).then(response => {
        this.msgSuccess('添加成功')
        this.open = false
        this.getList()
      })
    },


    /**
     * checkPrice(value) {
      value = value.replace(/[^\d.]/g,'') //只能输入数字 与 .
      value = value.match(/^\d*(\.?\d{0,2})/g)[0] //只能输入两位小数
      return value;
    },
     * @param row
     * @param index
     */
    //控制输入框只能输入数字
    handleInput(row,index){

     let  price = row.price.replace(/[^\d.]/g,'') //只能输入数字 与 .
      price = price.match(/^\d*(\.?\d{0,2})/g)[0] //只能输入两位小数
      this.tableData[index].price = price
      if (isNaN(this.tableData[index].price)|| Number(this.tableData[index].price)<= 0) {
        this.msgError('内部销售价只能输入大于0的数字。');
        this.tableData[index].price = 0;
        return;
      } else if (this.tableData[index].price > 99999999) {
        this.msgError('内部销售价不能超过99999999。');
        this.tableData[index].price = 99999999;
        return;
      }
      this.tableData[index].price = row.price;
      if (this.tableData[index].quantity>0) {
        this.tableData[index].sumPrice = this.tableData[index].quantity * this.tableData[index].price
      }
    },
    //控制输入框只能输入数字（入仓成本价）
    handleInputInStockCost(row,index){
      if (isNaN(this.reCheckTableData[index].inStockCost) || Number(this.reCheckTableData[index].inStockCost)<= 0) {
        this.msgError('入仓成本价只能输入大于0的数字。');
        this.reCheckTableData[index].inStockCost = 0;
        return;
      } else if (this.reCheckTableData[index].inStockCost > 99999999) {
        this.msgError('入仓成本价不能超过99999999。');
        this.reCheckTableData[index].inStockCost = 99999999;
        return;
      }
      this.reCheckTableData[index].inStockCost = row.inStockCost;
    },
    //控制输入框只能输入数字
    handleInputCostPrice(row,index){
      if (isNaN(this.tableData[index].costPrice)) {
        this.msgError('成本价价只能输入大于0的数字。');
        this.tableData[index].costPrice = 0;
        return;
      } else if (this.tableData[index].costPrice > 99999999) {
        this.msgError('成本价不能超过99999999。');
        this.tableData[index].costPrice = 99999999;
        return;
      }
      this.tableData[index].costPrice = row.costPrice;
    },
    checkInput(row, index) {
      if (isNaN(this.tableData[index].quantity)) {
        this.msgError('数量只能输入大于0的数字。');
        this.tableData[index].quantity = 0;
        return;
      } else if (this.tableData[index].quantity > row.stockQuantity) {
        this.msgError('数量不能大于可用库存');
        return;
      }
      this.tableData[index].quantity = row.quantity;
      if (this.tableData[index].price>0) {
        this.tableData[index].sumPrice = this.tableData[index].quantity * this.tableData[index].price
      }
    },
    //查询出user
    getUser(value) {
      if (this.userOptions) {
        let values = this.userOptions.length
        for (let i = 0; i < values; i++) {
          if (this.userOptions[i].id == value) {
            return this.userOptions[i].userName
          }
        }
        return value
      }
    },
    //审核通过
    auditPassForm() {
      let params = new URLSearchParams()
      params.append("id", this.b2bOrderId)
      params.append('b2bOrderId', this.b2bOrderId)
      params.append('warehouseId', this.b2bOrderForm.warehouseId)
      params.append('warehouseSubId', this.b2bOrderForm.warehouseSubId)
      auditPass(params).then(response => {
        this.msgSuccess('审核成功')
        this.open = false
        this.getList()
      })
    },
    getB2bOrderDetail(row) {
      getOrder(row.id).then(response => {
        // this.myid.id = response.data.warehouseId;
        console.log('response',response)
        this.b2bOrderId = row.id;
        this.b2bOrderForm.approveTime = response.data.approveTime
        this.b2bOrderForm.approveOpt = this.getUser(response.data.approve)
        this.b2bOrderForm.reCheckTime = response.data.reCheckTime
        this.b2bOrderForm.reChecker = this.getUser(response.data.reChecker)
        this.b2bOrderForm.createOpt = this.getUser(response.data.creator)
        this.b2bOrderForm.rejectReason = response.data.rejectReason == null ? '' : response.data.rejectReason
        this.b2bOrderForm.remark = response.data.remark == null ? '' : response.data.remark
        this.status = response.data.status
        this.b2bOrderForm.paymentType = response.data.paymentType
        this.b2bOrderForm.customerId = response.data.customerId == null ? '' : response.data.customerId
        this.b2bOrderForm.warehouseId = response.data.warehouseId
         this.b2bOrderForm.toPlatformId = response.data.toPlatformId
        this.b2bOrderForm.toWarehouseType = response.data.toWarehouseType
        this.warehouseChange();
        this.b2bOrderForm.warehouseSubId = response.data.warehouseSubId

        this.tableData = JSON.parse(response.data.b2bOrder)
        this.open = true
        this.isSelectTradType = response.data.toPlatformId === 1
        this.initSumPrice()
      });
    },
    initSumPrice() {
      if (this.tableData && this.tableData.length > 0) {
        let item;
        for (let i = 0; i < this.tableData.length; i++) {
           item = this.tableData[i]
          if (item.price > 0 && item.quantity > 0) {
            item.sumPrice = this.toFixedPrice(item.price * item.quantity ,2)
          }

        }
      }
    },
    //时间
    addDateRange(createTimeRange, dateRange2) {
      if (null != createTimeRange && '' != createTimeRange) {
        this.queryParams.createBeginTime = createTimeRange[0]
        this.queryParams.createEndTime = createTimeRange[1]
      }
      if (null != dateRange2 && '' != dateRange2) {
        this.queryParams.approveBeginTime = dateRange2[0]
        this.queryParams.approveEndTime = dateRange2[1]
      }
    },
    cleanValue(value){
      this.queryParams.b2bOrderId = value.replace(/[^\d]/g,'');
      return value.replace(/[^\d]/g,'');
    },
    toFixedPrice(value) {
      return toFixed(value)
    },
    priceFormat(val) {
      return priceFormat(val)
    },
    getSummaries(param) {
      const { columns, data } = param;
      const sums = [];
      columns.forEach((column, index) => {
        if (index === 0) {
          sums[index] = '合计';
          return;
        }
        if (index !== 3 && index !== 5 && index !== 6 && index !== 7 && index !== 8 ) {
          return;
        }
        const values = data.map(item => Number(item[column.property]));
        if (!values.every(value => isNaN(value))) {
          sums[index] = values.reduce((prev, curr) => {
            const value = Number(curr);
            if (!isNaN(value)) {
              return prev + curr;
            } else {
              return prev;
            }
          }, 0);
          // sums[index] += ' 元';
        } else {
          sums[index] = '';
        }

        if ( index ===5 || index ===6 || index===8) {
          sums[index] =  this.priceFormat(sums[index]);
        }
      });

      return sums;
    },

  }
};
</script>

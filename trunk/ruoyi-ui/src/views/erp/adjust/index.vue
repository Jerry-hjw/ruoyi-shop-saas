<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="仓库" prop="warehouseId">
        <el-select v-model="queryParams.warehouseId" placeholder="请选择仓库"   filterable>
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
        <el-select v-model="queryParams.warehouseSubId" filterable="" placeholder="请选择子仓库">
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
      <el-form-item label="调节时间" prop="indateRange">
        <el-date-picker
          v-model="indateRange"
          size="small"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </el-form-item>
      <el-form-item label="审核时间" prop="approvedateRange">
        <el-date-picker
          v-model="approvedateRange"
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
          v-hasPermi="['erp:adjust:add']"
        >新增
        </el-button>
      </el-col>

      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="adjustList" @selection-change="handleSelectionChange2">
      <!-- <el-table-column type="selection" width="55" align="center" /> -->
      <el-table-column label="调节单编号" align="center" prop="id" width="100"/>
      <el-table-column label="仓库" align="center" prop="warehouseId" :formatter="warehouseIdFormat"/>
      <el-table-column label="子仓库" align="center" prop="warehouseSubId" :formatter="warehouseSubIdFormat" />
      <el-table-column label="调节时间" align="center" prop="transferTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.transferTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作人" align="center" prop="creator" :formatter="creatorFormat"/>
      <el-table-column label="审核时间" align="center" prop="approveTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="审核人" align="center" prop="approver" :formatter="approverFormat"/>
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          <span>{{ scope.row.status | formatStockAdjustStatus }}</span>
        </template>
      </el-table-column>
      <el-table-column label="拒绝理由" align="center" prop="rejectReason" :formatter="rejectReasonFormat"/>
      <el-table-column label="备注" align="center" prop="remark" :formatter="remarkFormat"/>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            v-if="scope.row.status === 0"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['erp:adjust:edit']"
          >修改
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-close"
            v-if="scope.row.status === 3"
            @click="handleCancel(scope.row)"
            v-has-permi="['erp:adjust:cancel']"
          >取消</el-button>
          <el-button
            size="mini"
            type="text"
            v-if="scope.row.status > 0"
            icon="el-icon-view"
            @click="handleView(scope.row)"
            v-hasPermi="['erp:adjust:edit']"
          >查看
          </el-button>
          <el-button
            size="mini"
            type="text"
            v-if="scope.row.status === 0"
            icon="el-icon-upload"
            @click="handleJudge(scope.row)"
            v-hasPermi="['erp:adjust:approve']"
          >审批
          </el-button>
          <el-button
            size="mini"
            type="text"
            v-if="scope.row.status === 0 || scope.row.status === ''"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['erp:adjust:remove']"
          >删除
          </el-button>
          <el-button
            size="mini"
            type="text"
            v-if="scope.row.status === 1"
            icon="el-icon-view"
            @click="handleInventoryHistory(scope.row)"
          >库存流水
          </el-button>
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
    <!-- 添加修改或者是审批的弹框 -->
    <el-dialog :title="title" :visible.sync="open" width="70%" append-to-body>
      <el-form ref="stockInForm" :model="stockInForm" :rules="stockInFormRules" label-width="80px" :inline="true">
        <el-form-item label="选择仓库" prop="warehouseId">
          <el-select
            v-model="stockInForm.warehouseId"
            placeholder="请选择仓库"
            filterable
            disabled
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
        <el-form-item label="子仓库" prop="warehouseSubId">
          <el-select v-model="stockInForm.warehouseSubId" placeholder="请选择子仓库" filterable disabled>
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
        <el-form-item
          label="操作人"
          v-if="status === 1 || status === 2 "
          prop="createOpt"
        >
          <el-input
            v-model="stockInForm.createOpt"
            v-if="status === 1 || status === 2 "
            :disabled="true"
            placeholder="请输入操作人"
            :formatter="creatorFormat"
          />
        </el-form-item>
        <el-form-item
          label="审核时间"
          v-if="status === 1 || status === 2"
          prop="approveTime"
        >
          <el-date-picker
            clearable
            size="small"
            style="width: 200px"
            :disabled="true"
            v-model="stockInForm.approveTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="选择审核时间"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="审核人" v-if="status === 1 || status === 2" prop="approveOpt">
          <el-input v-model="stockInForm.approveOpt" :disabled="true"/>
        </el-form-item>
        <el-form-item style="width:97%" label="备注">
          <el-input
            style="width:500px"
            oninput="value=value.replace(/\s+/g,'')"
            type="textarea"
            :disabled="isNeedDisable "
            v-model="stockInForm.remark"
            placeholder="请输入备注"
            maxlength="200"
            :autosize="{ minRows: 2, maxRows: 4}"
          />
        </el-form-item>
        <el-form-item style="width:97%" label="拒绝理由" v-if="status === 2" prop="rejectReason">
          <el-input style="width:500px" type="textarea" v-if="status === 2" :disabled="true"
                    v-model="stockInForm.rejectReason" maxlength="100" placeholder="请输入拒绝理由"
                    :autosize="{ minRows: 2, maxRows: 4}"
          />
        </el-form-item>
      </el-form>
      <el-dialog title="选择库存" :visible.sync="selectDialogVisible" append-to-body width="50%">
        <inventoryComponents-dialog v-if="selectDialogVisible" @setInventory="setInventory" :logo="queryStockQuerys" :warehouseSubId="stockInForm.warehouseSubId"
                                    ref="detailDialog"
        ></inventoryComponents-dialog>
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
          :onkeyup="rejectTextarea = rejectTextarea.replace(/\s+/g,'')"
          placeholder="请输入拒绝原因"
          v-model="rejectTextarea"
        >
          v-model="rejectTextarea">
        </el-input>
        <div slot="footer" class="dialog-footer">
          <el-button @click="rejectVisible = false">取 消</el-button>
          <el-button type="primary" @click="rejectForm">保 存</el-button>
        </div>
      </el-dialog>

      <div style="margin-top: 20px"></div>
      <el-button
        type="primary"
        icon="el-icon-plus"
        v-if="(status === 0 && isUpdateStockIn) || status===''"
        size="mini"
        @click="handleStockOutAdd"
        v-hasPermi="['erp:adjust:edit', 'erp:adjust:add']"
      >新增
      </el-button>

      <!-- 添加修改或者是审批的弹框 -->
      <el-table v-loading="loading" :data="tableData" @selection-change="handleSelectionChange">
        <!--        <el-table-column type="selection" width="55" align="center" />-->
        <el-table-column label="商品编号" align="center" prop="productId">
          <template slot-scope="scope">
            {{ scope.row.productId }}
          </template>
        </el-table-column>
        <el-table-column label="商品" align="center" prop="productId" >
          <template v-slot="scope">
            <span>{{ scope.row.productName }}</span>
          </template>

<!--          <template slot-scope="scope">
            <span v-show="!((status === 0 && isUpdateStockIn) || status === '') ">{{ scope.row.productName }}</span>
            <span v-show="(status === 0 && isUpdateStockIn) || status === '' "
                  @click="handleSelectProduct(scope.$index)" STYLE="cursor:pointer "
            >{{ scope.row.productName }}</span>
            <i STYLE="cursor:pointer " v-show="(status === 0 && isUpdateStockIn) || status === '' " slot="suffix"
               @click="handleSelectProduct(scope.$index)" class="el-input__icon el-icon-search"
            />
          </template>-->
        </el-table-column>
        <el-table-column label="规格" align="center" prop="skuStockId" :formatter="skuStockIdFormat"/>
        <el-table-column label="单位" align="center" prop="unitId" :formatter="unitFormat" width="180"/>
        <el-table-column label="库存（可用）" align="center" prop="stockQuantity" :formatter="stockQuantityFormat" width="110"/>

        <el-table-column label="调节库存（可用）" width="220px" align="center" prop="adjustQty">
          <template slot-scope="scope">
            <el-input-number
              v-if="!isNeedDisable"
              :disabled="isNeedDisable"
              :max="Number(1999999999)"
              v-model="scope.row.adjustQty"
              :min="-scope.row.stockQuantity"
              label="描述文字"
            />
            <span v-else>
              {{ scope.row.adjustQty }}
            </span>
          </template>
        </el-table-column>
        <el-table-column
          v-if="status === 1 || (status === '' || isUpdateStockIn)"
          label="操作"
          align="center"
        >
          <template slot-scope="scope">
            <el-button
              v-if="status === '' || isUpdateStockIn"
              type="danger"
              @click="handleDeleteTable(scope.$index)"
            >删除
            </el-button>
            <el-button
              v-if="status === 1"
              size="mini"
              type="text"
              icon="el-icon-search"
              @click="openRfidList(scope.row)"
            >查看仓库商品列表
            </el-button>
          </template>

        </el-table-column>
      </el-table>
      <div slot="footer" v-if="status === '' && !isUpdateStockIn" class="dialog-footer">
        <el-button type="primary" @click="submitForm('stockInForm')" v-preventReClick :loading="submitLoading">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
      <div slot="footer" v-if="isUpdateStockIn" class="dialog-footer">
        <el-button type="primary" @click="updateForm('stockInForm')" v-preventReClick :loading="submitLoading">保 存</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
      <div slot="footer" v-if="status === 0 && !isUpdateStockIn" class="dialog-footer">
        <el-button type="danger" @click="rejectVisible = true" v-preventReClick>拒 绝</el-button>
        <el-button type="primary" @click="storageForm" v-preventReClick>审 核 通 过</el-button>
      </div>
    </el-dialog>


    <!--库存流水  -->
    <el-dialog :title="title" :visible.sync="inventoryHistoryOpen" append-to-body width="90%">
      <inventory_history_components
        :logo="inventoryHistoryQueryParams"
        v-bind:z-index="1"
        ref="inventoryHistoryDialog"
      />
      <span slot="footer" class="dialog-footer"/>
    </el-dialog>
    <!--  新增选择仓库弹窗-->
    <el-dialog title="创建调节单" :visible.sync="createOpen" width="400px" append-to-body>
              <el-form ref="form" :model="form"   :inline="true">
                <el-form-item label="仓库" prop="warehouseId" label-width="100px">
                  <el-select v-model="createForm.warehouseId" placeholder="请选择仓库"  filterable @change="warehouseChange" >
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
                <el-form-item label="子仓库" prop="onlyWarehouseSubId" label-width="100px">
                  <el-select v-model="createForm.onlyWarehouseSubId" placeholder="请选择子仓库"  filterable clearable>
                    <el-option
                      v-for="item in onlyWarehouseSubOptions"
                      :key="item.key"
                      :label="item.value"
                      :value="parseInt(item.key)">
                      <span style="float: left">{{ item.value }}</span>
                      <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName}}</span>
                    </el-option>
                  </el-select>
                </el-form-item>
              </el-form>
              <div slot="footer" class="dialog-footer">
                <el-button type="primary" @click="submitCreate()" v-preventReClick >下一步</el-button>
                <el-button  @click="cancelCreate">取 消</el-button>
              </div>
    </el-dialog>

    <!-- 查看RFID列表 -->
    <el-dialog title="调节仓库商品列表" :visible.sync="productRfidOpen" append-to-body width="70%">
      <product-rfid-components
        v-if="productRfidOpen"
        type="adjust"
        :detail="detail"
      />
      <span slot="footer" class="dialog-footer"/>
    </el-dialog>

  </div>
</template>

<script>
import {
  listAdjust,
  delAdjust,
  exportAdjust,
  addStockAdjust,
  updateByStockAdjust,
  addStorage,
  rejectStockIn,
  cancel,
} from '@/api/erp/adjust'
import { listWarehouse } from '@/api/erp/warehouse'
import { getErpDetailListSizeLimit } from '@/api/erp/stockOut'
import unitDialog from '@/views/erp/components/unit.vue'
import detailDialog from '@/views/erp/components/ProductQuery.vue'
import warehouseQuery from '@/views/erp/components/WarehouseQuery.vue'
import inventoryComponents from '@/views/erp/components/inventoryComponents.vue'
import inventoryHistoryComponents from '@/views/erp/components/inventoryHistoryComponents'
import { listUser } from '@/api/system/user'
import eventBus from '../../../api/erp/eventBus'
import { ErpStockAdjustStatusEnum } from '@/enums/erp/ErpStockAdjustEnum'
import productRfidComponents from '@/views/erp/components/productRfidListComponents'
import {listWarehouseSub} from "@/api/erp/warehouseSub";

export default {
  name: 'AdjustIndex',
  components: {
    'detail-dialog': detailDialog,
    'warehouseQuery-dialog': warehouseQuery,
    'unitDialog-dialog': unitDialog,
    'inventoryComponents-dialog': inventoryComponents,
    'inventory_history_components': inventoryHistoryComponents,
    productRfidComponents
  },
  data() {
    return {
      detail: {
        id: Number,
        productId: Number,
        productName: String,
        productSkuName: String
      },
      productRfidOpen: false,
      isNeedDisable: false,
      //状态
      status: '',
      //调解table
      tableData: [],
      //显示仓库弹框
      warehouseQueryVisible: false,
      selectDialogVisible: false,
      //子仓库
      warehouseSubOptions: [],
      onlyWarehouseSubOptions:[],
      //查询出用户信息
      userOptions: [],
      //调节时间
      indateRange: [],
      //审核时间
      approvedateRange: [],
      //选择仓库弹窗
      createOpen:false,
      // 遮罩层
      loading: true,
      // 选中数组
      //id
      adjustId: '',
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      myid: { id: '' },
      isMask: false,
      // 总条数
      total: 0,
      // 调节单表格数据
      adjustList: [],
      // 查询条件
      inventoryHistoryQueryParams: {},
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 附言字典
      idOptions: [],
      // 仓库ID字典
      warehouseIdOptions: [],
      enableWarehouseIdOptions: [],
      // 调节时间字典
      transferTimeOptions: [],
      // 操作人字典
      creatorOptions: [],
      // 审核时间字典
      approveTimeOptions: [],
      // 审核人字典
      approverOptions: [],
      // 状态：0->创建；1->已批准；2->拒绝；字典
      statusOptions: ErpStockAdjustStatusEnum,
      inventoryHistoryOpen: false,
      // 拒绝理由字典
      rejectReasonOptions: [],
      // 附言字典
      remarkOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        warehouseId: null,
        warehouseSubId: null,
        transferTime: null,
        creator: null,
        approveTime: null,
        approver: null,
        status: null,
        rejectReason: null,
        id: null
      },
      warehouseQueryParams: { satus: 1 },
      // 表单参数
      form: {},
      //仓库选择
      createForm:{
        warehouseId:null,
        onlyWarehouseSubId:null
      },
      // 库存流水
      inventoryHistory: {},
      //调解单表单参数
      stockInForm: {
        remark: '',
        content: '',
        warehouseId: '',
        warehouseName: ''
      },
      //表单校验
      stockInFormRules: {
        warehouseId: [
          { required: true, message: '请选择仓库', trigger: 'blur' }
        ]

      },
      //仓库类型
      warehouseTypeOptions:[
        {
          value:0,
          label:'保税仓'
        },
        {
          value:1,
          label:'国内仓'
        },
        {
          value:2,
          label:'海外仓'
        }
      ],
      // 表单校验
      rules: {},
      //拒绝理由
      rejectVisible: false,
      //拒绝原因
      rejectTextarea: '',
      //是否显示修改按钮
      isUpdateStockIn: '',
      //明细列表记录数最大条数限制
      detailListLimit: 50,
      isView: false,
      submitLoading: false,
      queryStockQuerys:{},
    }
  },
  created() {

    //获取仓库类型
    this.getDicts('sys_warehouse_type').then(response => {
      this.warehouseTypeOptions = response.data
      //获取仓库列表
      this.getWarehouseOptions(this.warehouseTypeOptions)
    })

    this.getList()
    listUser().then(response => {
      this.userOptions = response.rows
    })

    this.getErpDetailListSizeLimit()

  },
  filters: {
    formatStockAdjustStatus(code) {
      for (const o of ErpStockAdjustStatusEnum) {
        if (o.code === code) {
          return o.name
        }
      }
    }
  },
  methods: {
    openRfidList(row) {
      console.log(row)
      this.detail.id = row.adjustDetailId
      this.detail.productId = row.productId
      this.detail.productName = row.productName
      this.detail.productSkuName = this.skuStockIdFormat(row)
      this.productRfidOpen = true
    },
    //删除按钮
    handleDeleteTable(index) {
      this.$delete(this.tableData, index)
    },
    //拒绝
    rejectForm() {
      this.stockInForm.rejectTextarea = this.rejectTextarea
      this.rejectVisible = false
      let params = new URLSearchParams()
      params.append('adjustId', this.adjustId)
      params.append('rejectReason', this.rejectTextarea)
      rejectStockIn(params).then(response => {
        this.msgSuccess('添加成功')
        this.open = false
        this.getList()
      })
    },
/*    handleSelectProduct(index) {
      if (!this.stockInForm.warehouseId) {
        this.msgError('需要选择仓库后才能进行该操作')
        return
      }
      // eventBus.$emit('warehouse', this.tableData)
      this.queryStockQuerys.warehouseId = this.stockInForm.warehouseId
      this.queryStockQuerys.warehouseSubId = this.stockInForm.warehouseSubId
      //this.tableRowIndex = index
      this.selectDialogVisible = true
      // this.isMask = true
    },*/
    //新增
    handleStockOutAdd() {
      if (this.tableData.length >= this.detailListLimit) {
        this.msgInfo('商品不能超过' + this.detailListLimit + '种。')
        return
      }
      // eventBus.$emit('warehouse', this.tableData)
      this.queryStockQuerys.warehouseId = this.stockInForm.warehouseId
      this.queryStockQuerys.warehouseSubId = this.stockInForm.warehouseSubId
      // this.tableRowIndex = index
      this.selectDialogVisible = true
      // this.isMask = true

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
          //冻结数量
          lockQuantity: '',
          //调节数量
          adjustQty: 0,
          //调节冻结数量
          lockAdjustNumber: 0,
          //单位
          unitId: '',
          //单位名称
          unitName: '',
          //仓库id
          warehouseId: '',
          //仓库名称
          warehouseName: ''
        }
      )*/
    },
    warehouseChange(value) {
      console.log('warehouseChange value',value)
      let sLen = this.warehouseSubOptions.length
      this.onlyWarehouseSubOptions = []
      this.form.onlyWarehouseSubId=null
      for (let i = 0; i < sLen; i++) {
        if (value == this.warehouseSubOptions[i].warehouseId) {
          this.onlyWarehouseSubOptions.push(this.warehouseSubOptions[i])
        }
      }
      // this.$forceUpdate();
    },
    getWarehouseSubOptions(warehouseIdOptions) {
      let queryParam = {pageNum : 1, pageSize : 999999};
      listWarehouseSub(queryParam).then(response => {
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
            optionObj.warehouseId = warehouseSubList[i].warehouseId;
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
        //冻结数量
        lockQuantity: '',
        //调节冻结数量
        lockAdjustNumber: 0,
        //调节数量
        adjustQty: 0,
        //单位
        unitId: '',
        //单位名称
        unitName: '',
        //仓库id
        warehouseId: '',
        //仓库名称
        warehouseName: ''
      }]
    },
    //选择仓库弹框
    handleSelectWarehouse() {
      this.warehouseQueryVisible = true
    },
    //获取仓库信息
    setWarehouse(data) {
      // this.stockInForm.warehouseType = data.type;
      if (this.stockInForm.warehouseId) {
        if (this.stockInForm.warehouseId != data.id) {
          this.emptyTbale()
          this.stockInForm.warehouseId = data.id
          this.stockInForm.warehouseName = data.name
          this.myid.id = data.id
        }
      } else {
        this.stockInForm.warehouseId = data.id
        this.stockInForm.warehouseName = data.name
        this.myid.id = data.id
      }
      this.warehouseQueryVisible = false
    },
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
          obj.lockAdjustNumber = 0
          obj.adjustQty = 0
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
      this.tableData[this.tableRowIndex].adjustQty = value
    },
    /** 查询调节单列表 */
    getList() {
      this.loading = true
      listAdjust(this.addDateRange(this.queryParams, this.indateRange, this.approvedateRange)).then(response => {
        this.adjustList = response.rows
        console.log('getList',this.adjustList)
        this.total = response.total
        this.loading = false
      })
    },
    //商品字典
    producFormat(row, column) {
      return row.productName
    },
    //库存字典翻译
    stockQuantityFormat(row, column) {
      return row.stockQuantity
    },
    //冻结字典翻译
    lockQuantityFormat(row, column) {
      return row.lockQuantity
    },

    // 附言字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id)
    },
    // 仓库ID字典翻译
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
    //子仓库ID字典翻译
    warehouseSubIdFormat(row, column) {
      if (this.warehouseSubOptions){
        let len = this.warehouseSubOptions.length;
        for (let i=0;i<len;i++){
          if (this.warehouseSubOptions[i].key == row.warehouseSubId){
            return this.warehouseSubOptions[i].value;
          }
        }
        return row.warehouseSubId;
      }

      return this.selectDictLabel(this.warehouseIdOptions, row.warehouseId);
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
    // 调节时间字典翻译
    transferTimeFormat(row, column) {
      return this.selectDictLabel(this.transferTimeOptions, row.transferTime)
    },
    // 操作人字典翻译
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
    // 审核时间字典翻译
    approveTimeFormat(row, column) {
      return this.selectDictLabel(this.approveTimeOptions, row.approveTime)
    },
    // 审核人字典翻译
    approverFormat(row, column) {
      if (this.userOptions) {
        let values = this.userOptions.length
        for (let i = 0; i < values; i++) {
          if (this.userOptions[i].id == row.approver) {
            return this.userOptions[i].userName
          }
        }
        return row.approver
      }
    },
    //单位字典翻译
    unitFormat(row, column) {
      return row.unitName
    },
    // 拒绝理由字典翻译
    rejectReasonFormat(row, column) {
      return row.rejectReason
    },
    // 附言字典翻译
    remarkFormat(row, column) {
      if (row.remark === 'undefined') {
        return ''
      }
      return row.remark
    },
    //时间
    addDateRange(params, dateRange, dateRange2) {
      var search = params
      search.inBeginTime = ''
      search.inEndTime = ''
      if (null != dateRange && '' != dateRange) {
        search.inBeginTime = dateRange[0]
        search.inEndTime = dateRange[1]
      }
      var search = params
      search.approverBeginTime = ''
      search.approverEndTime = ''
      if (null != dateRange2 && '' != dateRange2) {
        search.approverBeginTime = dateRange2[0]
        search.approverEndTime = dateRange2[1]
      }
      return search
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    cancelHistoryDialog() {
      this.inventoryHistoryOpen = false
    },
    //表单重置
    stockInFormReset() {
      //this.resetForm('stockInForm')
      this.stockInForm.approveTime = ''
      this.stockInForm.approver = ''
      this.stockInForm.creator = ''
      this.stockInForm.productName = ''
      this.stockInForm.rejectReason = ''
      this.stockInForm.remark = ''
      this.status = ''
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        warehouseId: null,
        transferTime: null,
        creator: null,
        approveTime: null,
        approver: null,
        status: 0,
        rejectReason: null,
        remark: ''
      }
      this.resetForm('form')
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm('queryForm')
      this.indateRange = []
      this.approvedateRange = []
      this.handleQuery()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    //表格
    handleSelectionChange2() {

    },
    /** 新增按钮操作 */
    handleAdd() {
      this.createForm={warehouseId:null,onlyWarehouseSubId:null};
      this.createOpen = true;
    },
    //保存
    submitCreate(){
      if (this.createForm.warehouseId == null){
        this.msgInfo('请选择仓库。');
        return;
      }
      if (this.createForm.onlyWarehouseSubId == null){
        this.msgInfo('请选择子仓库。');
        return;
      }
      // this.stockInForm = {};
      this.tableData = [];

      this.stockInForm.warehouseId = this.createForm.warehouseId;
      this.stockInForm.warehouseSubId = this.createForm.onlyWarehouseSubId;

      var len = this.warehouseIdOptions.length;
      for (var i=0;i<len;i++){
        if (this.stockInForm.warehouseId == this.warehouseIdOptions[i].key){
          this.stockInForm.warehouseType = this.warehouseIdOptions[i].type;
          break;
        }
      }
      this.isView = false
      this.isNeedDisable = false
      this.submitLoading = false
      this.stockInFormReset()
      this.isUpdateStockIn = false
      this.myid.id = ''
      this.createOpen = false;
      this.open = true
      this.title = '创建调节单'
      //this.emptyTbale()


    },

    //取消
    cancelCreate(){
      this.createOpen = false;
    },

    /** 修改按钮操作 */
    handleUpdate(row) {
      this.isView = false
      this.isNeedDisable = false
      this.submitLoading = false
      this.stockInFormReset()
      this.emptyTbale()
      // this.reset();
      this.myid.id = row.warehouseId
      this.adjustId = row.id
      this.isUpdateStockIn = true
      this.stockInForm.approveTime = row.approveTime
      this.stockInForm.approveOpt = this.getUser(row.approver)
      this.stockInForm.createOpt = this.getUser(row.creator)
      this.stockInForm.productName = row.productName
      this.stockInForm.rejectReason = row.rejectReason
      this.stockInForm.remark = row.remark
      this.status = row.status
      this.stockInForm.warehouseId = row.warehouseId
      this.stockInForm.warehouseName = row.warehouseName
      console.log(row.stockAdjust)
      this.tableData = JSON.parse(row.stockAdjust)
      this.open = true
      this.title = '修改调节单'
    },
    //查看
    handleView(row) {
      this.isView = true
      this.isNeedDisable = true

      this.stockInFormReset()
      this.isUpdateStockIn = false
      this.emptyTbale()
      this.myid.id = row.warehouseId
      this.adjustId = row.id
      this.stockInForm.approveTime = row.approveTime
      this.stockInForm.approveOpt = this.getUser(row.approver)
      this.stockInForm.createOpt = this.getUser(row.creator)
      this.stockInForm.productName = row.productName
      this.stockInForm.rejectReason = row.rejectReason
      this.stockInForm.remark = row.remark
      this.status = row.status
      this.stockInForm.warehouseId = row.warehouseId
      this.stockInForm.warehouseSubId = row.warehouseSubId
      this.tableData = JSON.parse(row.stockAdjust)
      this.open = true
      this.title = '查看调节单'
    },
    //审核按钮操作
    handleJudge(row) {
      this.isView = false
      this.isNeedDisable = true

      this.stockInFormReset()
      this.isUpdateStockIn = false
      this.emptyTbale()
      // this.reset();
      this.myid.id = row.warehouseId
      this.adjustId = row.id
      this.stockInForm.approveTime = row.approveTime
      this.stockInForm.approveOpt = this.getUser(row.approver)
      this.stockInForm.createOpt = this.getUser(row.creator)
      this.stockInForm.productName = row.productName
      this.stockInForm.rejectReason = row.rejectReason
      this.stockInForm.remark = row.remark
      this.status = row.status
      this.stockInForm.warehouseId = row.warehouseId
      this.stockInForm.warehouseSubId = row.warehouseSubId
      this.tableData = JSON.parse(row.stockAdjust)
      this.open = true
      this.title = '调节审核'
    },
    check() {
      if (this.tableData <= 0) {
        this.msgError('请选添加商品库存')
        return false
      }
      let isHasProduct = false
      for (let i = 0; i < this.tableData.length; i++) {
        if (this.tableData[i].productName.length > 0) {
          isHasProduct = true
        }
        if (!isHasProduct) {
          this.msgError('至少选择一种商品')
          return false
        }
        if (this.tableData[i].adjustQty === 0) {
          this.msgError('【' + this.tableData[i].productName + '】：调节可用库存数量不能为0')
          return false
        }

        // if (this.tableData[i].lockAdjustNumber) {
        // } else {
        //   if (this.tableData[i].lockAdjustNumber != 0) {
        //     this.msgError('商品名称为:[' + this.tableData[i].productName + ']冻结库存调节不能为空')
        //     return false
        //   }
        // }
        // if (this.tableData[i].adjustQty === 0 && this.tableData[i].lockAdjustNumber === 0) {
        //   this.msgError('名称:【' + this.tableData[i].productName + '】的商品可用库存数量和冻结数量不能同时为0')
        //   return false
        // }
      }
      return true
    },
    /** 提交按钮 */
    submitForm(stockInForm) {
      this.$refs[stockInForm].validate((valid) => {
        if (valid) {
          if (this.check() === false) {
            return
          }
          let productList = []
          let len = this.tableData.length
          let productObj = {}
          let record = null
          for (let i = 0; i < len; i++) {
            record = this.tableData[i]
            productObj = {
              productId: record.productId,
              skuStockId: record.skuStockId,
              adjustQty: record.adjustQty,
              lockAdjustNumber: record.lockAdjustNumber,
              constituteAdjustNumber: record.constituteAdjustNumber,
              unitId: record.unitId
            }
            productList.push(productObj)
          }
          let params = new URLSearchParams()
          params.append('remark', this.stockInForm.remark)
          params.append('warehouseID', this.stockInForm.warehouseId)
          params.append('warehouseSubId', this.stockInForm.warehouseSubId)
          // params.append('stockAdjust', JSON.stringify(this.tableData));
          params.append('stockAdjust', JSON.stringify(productList))
          this.submitLoading = true;
          addStockAdjust(params).then(response => {
            this.msgSuccess('添加成功')
            this.open = false
            this.getList()
            setTimeout(() => {
              this.submitLoading = false;
            }, 3000)
          })
        }
      })
    },
    // 修改调节单
    updateForm(stockInForm) {
      this.$refs[stockInForm].validate((valid) => {
        if (valid) {
          if (this.check() === false) {
            return
          }

          let proudctList = []
          let len = this.tableData.length
          let productObj = {}
          let record = null
          for (var i = 0; i < len; i++) {
            record = this.tableData[i]
            productObj = {
              productId: record.productId,
              skuStockId: record.skuStockId,
              adjustQty: record.adjustQty,
              lockAdjustNumber: record.lockAdjustNumber,
              unitId: record.unitId
            }

            proudctList.push(productObj)
          }
          let params = new URLSearchParams()
          params.append('remark', this.stockInForm.remark)
          params.append('adjustId', this.adjustId)
          params.append('warehouseID', this.stockInForm.warehouseId)
          // params.append('stockAdjust',JSON.stringify(this.tableData));
          params.append('stockAdjust', JSON.stringify(proudctList))
          this.submitLoading = true;
          updateByStockAdjust(params).then(response => {
            this.msgSuccess('修改成功')
            this.open = false
            this.getList()
            setTimeout(() => {
              this.submitLoading = false;
            }, 3000)
          })
        }
      })
    },
    //同意调节
    storageForm() {
      let params = new URLSearchParams()
      params.append('adjustId', this.adjustId)
      addStorage(params).then(response => {
        this.msgSuccess('调节成功')
        this.open = false
        this.getList()
      })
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
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$confirm('是否确认删除调节单编号为"' + ids + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delAdjust(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    handleCancel(row){
      const ids = row.id || ids;
      this.$confirm('是否确认取消调节单编号为' + ids + '的数据项？', "警告", {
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
    /** 查看库存流水 */
    handleInventoryHistory(row) {
      const ids = row.id || this.ids
      this.inventoryHistoryOpen = true

      this.title = '调节单编号：' + row.id + '   - 库存流水'
      var queryInventoryHistoryParams = {}
      queryInventoryHistoryParams.sourceType = 4
      queryInventoryHistoryParams.sourceId = row.id
      queryInventoryHistoryParams.warehouseSubId = row.warehouseSubId
      this.inventoryHistoryQueryParams = queryInventoryHistoryParams

    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams
      this.$confirm('是否确认导出所有调节单数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportAdjust(queryParams)
      }).then(response => {
        this.download(response.msg)
      })
    },
    /*formWarehouseChange(value) {
      this.tableData = []
    },*/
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
    getErpDetailListSizeLimit() {
      getErpDetailListSizeLimit().then(response => {

        this.detailListLimit = response.data
        console.info('getErpDetailListSizeLimit', this.detailListLimit)
      })
    }
  }
}
</script>

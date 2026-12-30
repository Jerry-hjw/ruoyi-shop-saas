<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="市场调查单编号" prop="id">
        <el-input
          v-model="queryParams.id"
          placeholder="请输入市场调查单编号"
          @blur="cleanValue(queryParams.id)"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="queryParams.supplierId" placeholder="请选择供应商" filterable clearable>
            <el-option
              v-for="item in supplierOptions"
              :key="item.id"
              :label="item.name"
              :value="parseInt(item.id)"
            >
              <span style="float: left">{{ item.name }}</span>
              <span style="float: right; color: #8492a6; font-size: 11px">{{ item.code }}</span>
            </el-option>
          </el-select>
      </el-form-item>
        <el-form-item label="报价币种" prop="currency">
          <el-select v-model="queryParams.currency" placeholder="请选择报价币种"
          >
            <el-option
              v-for="item in currencyOptions"
              :key="item.currencyCode"
              :label="item.currencyName"
              :value="item.currencyCode"
            >
              <span style="float: left">{{ item.currencyName }}</span>
              <span style="float: right; color: #8492a6; font-size: 11px">{{ item.currencyCode }}</span>
            </el-option>
          </el-select>
        </el-form-item>
      <el-form-item label="状态" prop="status" label-width="90">
        <el-select v-model="queryParams.status" placeholder="状态" clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>
      </el-form-item>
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
      <el-form-item label="报价月份" prop="quotationMonth">
        <el-date-picker
          v-model="queryParams.quotationMonth"
          type="month"
          value-format="yyyy-MM"
          placeholder="选择月">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="有效天数" prop="days">
        <el-input
          v-model="queryParams.days"
          placeholder="请输入有效天数"
          clearable
          size="small"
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
          @click="handleSelectWarehouseType"
          v-hasPermi="['erp:quotation:add']"
        >新增
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>
    <el-table v-loading="loading" :data="tableData" style="width: 100%">
      <el-table-column label="报价单编号" align="center" prop="id"/>
      <el-table-column label="供应商" align="center" prop="supplierId" :formatter="supplierIdFormat"/>
      <el-table-column label="报价币种" align="center" prop="currency" :formatter="ccyFormat"/>
      <el-table-column label="报价月份" align="center" prop="approveTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.quotationMonth, '{y}-{m}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="有效天数" align="center" prop="days" />
      <el-table-column label="创建人" align="center" prop="creator" :formatter="creatorFormat"/>
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="审批人" align="center" prop="approver" :formatter="approverFormat"/>
      <el-table-column label="审批时间" align="center" prop="approveTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat"/>
      <el-table-column label="备注" align="center" prop="remark"/>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="230">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            v-if="scope.row.status==0 "
            @click="handleApprove(scope.row)"
            v-hasPermi="['erp:quotation:approve']"
          >审批
          </el-button>
          <el-button
            size="mini"
            type="text"
            v-if="scope.row.status==0 "
            icon="el-icon-view"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['erp:quotation:edit']"
          >编辑
          </el-button>
        <el-button
          size="mini"
          type="text"
          v-if="!(scope.row.status==0) "
          icon="el-icon-view"
          @click="handleView(scope.row)"
          v-hasPermi="['erp:quotation:query']"
        >查看
        </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            v-if="scope.row.status==0 "
            @click="handleDelete(scope.row)"
            v-hasPermi="['erp:quotation:remove']"
          >删除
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
    <br><br><br>

<!-- 选择仓库类型   -->
    <el-dialog title="选择仓库类型" :visible.sync="selectWarehouseTypeOpen" append-to-body width="360px">
      <el-form ref="typeForm" :model="typeForm" :rules="warehouseTypeRules">
        <el-form-item label="仓库类型" prop="warehouseType">
          <el-select v-model="typeForm.warehouseType" placeholder="请选择仓库类型">
            <el-option
              v-for="dict in warehouseTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="parseInt(dict.dictValue)"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer" style="text-align:center">
        <el-button @click="selectWarehouseTypeOpen = false">取 消</el-button>
        <el-button type="primary" @click="handleAdd()">下一步</el-button>
      </div>
    </el-dialog>

    <!-- 报价单 -->
    <el-dialog :title="title" :visible.sync="open" width="80%" append-to-body :before-close="handleClose">
      <el-form ref="form" :model="form" :rules="rules"  :inline="true">
        <el-row>
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="form.supplierId" placeholder="请选择供应商"
                     :disabled="(flag == 'approve' || flag == 'view')"
          >
            <el-option
              v-for="item in enableSupplierOptions"
              :key="item.id"
              :label="item.name"
              :value="parseInt(item.id)"
            >
              <span style="float: left">{{ item.name }}</span>
              <span style="float: right; color: #8492a6; font-size: 11px">{{ item.code }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="报价币种" prop="currency">
          <el-select v-model="form.currency" placeholder="请选择报价币种"
                     :disabled="(flag == 'approve' || flag == 'view')"
                     @change="currencyChange"
          >
            <el-option
              v-for="item in currencyOptions"
              :key="item.currencyCode"
              :label="item.currencyName"
              :value="item.currencyCode"
            >
              <span style="float: left">{{ item.currencyName }}</span>
              <span style="float: right; color: #8492a6; font-size: 11px">{{ item.currencyCode }}</span>
            </el-option>
          </el-select>
        </el-form-item>
          <el-form-item :label="rateName" prop="rate">
            <el-input-number v-model="form.rate" maxlength="20" placeholder="请输入汇率"
                             :step="0.01" :precision="6"
                             @change="exchangeRateChange(null)" @blur="exchangeRateChange(null)"
                             :disabled="flag === 'approve' || flag === 'view' || isDisable"
                             controls-position="right"
                             :max=99999999
            />
          </el-form-item>

          <el-form-item label="报价月份" prop="quotationMonth">
            <el-date-picker
              v-model="form.quotationMonth"
              type="month"
              :disabled="flag === 'approve' || flag === 'view'"
              value-format="yyyy-MM"
              placeholder="选择月">
            </el-date-picker>
          </el-form-item>

          <el-form-item label="有效天数" prop="days">
            <el-input-number
              :disabled="flag === 'approve' || flag === 'view'"
              v-model="form.days"
              style="width: 150px"
              :min="0" :max="99999"
              label="请输入有效天数"/>
          </el-form-item>

              <el-form-item label="创建人" v-if="flag === 'creator' || flag === 'view'" prop="creator">
                <el-input v-model="form.creator" :disabled="true"/>
              </el-form-item>
          <el-form-item label="创建时间" v-if="flag === 'creator' || flag === 'view'" prop="createTime">
            <el-date-picker clearable style="width: 200px"
                            :disabled="true"
                            v-model="form.createTime"
                            type="datetime"
                            value-format="yyyy-MM-dd HH:mm:ss"
            >
            </el-date-picker>
          </el-form-item>
              <el-form-item label="审核人" v-if=" flag === 'view'" prop="approver">
                <el-input v-model="form.approver" :disabled="true" />
              </el-form-item>
              <el-form-item label="审核时间" v-if=" flag === 'view'" prop="approveTime">
                <el-date-picker clearable style="width: 200px"
                                :disabled="true"
                                v-model="form.approveTime"
                                type="datetime"
                                value-format="yyyy-MM-dd HH:mm:ss"
                >
                </el-date-picker>
              </el-form-item>
        </el-row>

          <!-- 创建：只有上传 -->

            <el-row v-if="flag === 'create'">
              <el-form-item label="附件" prop="Attachment">
                <el-upload
                  ref="Attachment"
                  class="upload-demo"
                  :headers="{ 'Authorization': token }"
                  :action="action"
                  :on-preview="handlePreview"
                  :on-remove="handleRemove"
                  :on-change="uploadOnChange"
                  :on-success="uploadSuccess"
                  :before-remove="beforeRemove"
                  :limit="1"
                  :on-exceed="handleExceed"
                  :before-upload="beforeUpload"
                  :file-list="fileList"
                  :auto-upload="false"
                >
                  <el-button slot="trigger" size="small" type="text">选取文件</el-button>
                </el-upload>
              </el-form-item>
        </el-row>

        <div v-if="flag == 'update'">
          <el-row >
            <el-form-item label="附件" prop="Attachment">
              <el-upload
                ref="updateAttachment"
                class="upload-demo"
                :headers="{ 'Authorization': token }"
                :action="action"
                :on-preview="handlePreview"
                :on-remove="handleRemove"
                :on-change="uploadOnChange"
                :on-success="uploadSuccess"
                :before-remove="beforeRemove"
                :limit="1"
                :on-exceed="handleExceed"
                :before-upload="beforeUpload"
                :file-list="fileList"
                :auto-upload="false"
              >
                <el-button slot="trigger" size="small" type="text">选取文件</el-button>
              </el-upload>
            </el-form-item>
          </el-row>
          <el-row >
            <el-form-item label="附件">
              <el-button size="small" type="text" @click="downloadAttachmentFile" v-hasPermi="['erp:quotation:file']">下载附件</el-button>
            </el-form-item>
          </el-row>
        </div>


        <!-- 查看 只有下载 -->
        <el-row v-if="flag == 'approve'|| flag== 'view' ">
          <el-form-item label="附件">
            <el-button size="small" type="text" @click="downloadAttachmentFile" v-hasPermi="['erp:quotation:file']">下载附件</el-button>
          </el-form-item>
        </el-row>
            <el-row>
              <el-form-item label="备注" prop="remark">
                <el-input
                  style="width:500px"
                  type="textarea"
                  :disabled="flag === 'view' || flag === 'approve'"
                  v-model="form.remark"
                  placeholder="请输入备注"
                  maxlength="200"
                  :autosize="{ minRows: 2, maxRows: 4}"
                />
              </el-form-item>
            </el-row>
        <el-row>
          <el-form-item style="width:97%" label="拒绝理由" v-if=" status == 2" prop="rejectReason">
            <el-input style="width:500px" type="textarea" :disabled="true" v-model="form.rejectReason" maxlength="100"
                      placeholder="请输入拒绝理由" :autosize="{ minRows: 2, maxRows: 4}"
            />
          </el-form-item>
        </el-row>
      </el-form>
      <el-row  class="mb8"  >
          <el-button
            type="primary"
            icon="el-icon-plus"
            v-show="!(flag === 'view')"
            size="mini"
            @click="handleQuotationAdd"
            v-hasPermi="['erp:quotation:add']"
          >新 增
          </el-button>
        </el-row>

      <el-table v-loading="loading" :data="quotationData"   max-height="350"  :row-class-name="tableRowClassName">
        <el-table-column label="序号" align="center" type="index" :index="(listQuery.pageNum - 1) * listQuery.pageSize + 1"></el-table-column>
        <el-table-column label="商品编号" align="center" prop="productId" width="90"></el-table-column>
        <el-table-column label="商品" align="center" prop="productName" >
<!--          <template slot-scope="scope">
            <span v-show="(flag=== 'view' )">{{ scope.row.productName }}</span>
            <span v-show="!((flag === 'view'))"
                  @click="handleSelectProduct(scope.$index)" STYLE="cursor:pointer "
            >{{ scope.row.productName }}</span>
            <i STYLE="cursor:pointer " v-show="!((flag === 'view'))" slot="suffix"
               @click="handleSelectProduct(scope.$index)" class="el-input__icon el-icon-search"
            ></i>
          </template>-->
        </el-table-column>
        <el-table-column label="规格" align="center" prop="spData" :formatter="skuProductNameFormat" width="150"/>
        <el-table-column :label="purchasePriceLabel" align="center" prop="beforePrice" width="150">
          <template slot-scope="scope">
            <el-input
              @input="handleInput($event,scope.$index)"
              @change="exchangeRateChange(scope.$index)"
              @blur="exchangeRateChange(scope.$index)"
              :disabled="flag === 'approve' || flag === 'view'"
              v-model="scope.row.beforePrice"
            >
            </el-input>
          </template>
        </el-table-column>

        <el-table-column :label="priceLabel" align="center" prop="price" width="150">
          <template slot-scope="scope" >
            <span>{{ scope.row.price }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" align="center" width="160">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="danger"
              v-if="flag === 'create' || flag === 'update'"
              @click="handleDeleteTable(scope.row)"
            >删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <pagination
        v-show="tableDataTotal>0"
        :total="tableDataTotal"
        :page.sync="listQuery.pageNum"
        :limit.sync="listQuery.pageSize"
        @pagination="getTableData"
      />

      <div slot="footer" class="dialog-footer" style="margin-top: 50px;">

          <template  v-if="flag === 'create' || flag === 'update'" >
            <el-button type="primary" @click="submitForm('form')" v-preventReClick :loading="submitLoading">保 存</el-button>
            <el-button @click="cancel">取 消</el-button>
          </template>
          <template v-if="flag === 'approve'" >
            <el-button type="danger" @click="rejectVisible = true" v-preventReClick>拒 绝</el-button>
            <el-button type="primary" @click="storageForm" v-preventReClick>审 核 通 过</el-button>
            <el-button @click="open=false">取 消</el-button>
          </template>
      </div>


    </el-dialog>

    <el-dialog title="选择商品" :visible.sync="selectDialogVisible" append-to-body width="50%">
      <detail-dialog v-if="isMask" @setProduct="setProduct" :logo="productQueryParams" v-bind:z-index="1"
      ></detail-dialog>
    </el-dialog>

    <el-dialog title="填写拒绝理由" :visible.sync="rejectVisible" append-to-body width="40%">
      <!-- :onkeyup="rejectTextarea = rejectTextarea.replace(/\s+/g,'')" -->
      <el-input
        type="textarea"
        :autosize="{ minRows: 2, maxRows: 4}"
        maxlength="100"

        placeholder="请输入拒绝原因"
        v-model="form.rejectTextarea"
      >
      </el-input>
      <div slot="footer" class="dialog-footer">
        <el-button @click="rejectVisible = false">取 消</el-button>
        <el-button type="primary" @click="rejectForm">确 定</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>

import {queryList, queryDetail, addQuotation, delQuotation, approveQuotation} from '@/api/erp/quotation'
import {listSupplierForOptions} from "@/api/erp/supplier";
import {getCurrencies} from "@/api/tx/currency";
import { getToken } from '@/utils/auth'
import PurchaseProductQuery from "@/views/erp/components/PurchaseProductQuery";
import Dict from "@/views/system/dict";
import {listUser} from "@/api/system/user";
import {getSysConfigByConfigKey} from "@/api/system/config";
import {ErpQuotationStatus} from "@/enums/erp/ErpQuotationEnum";

const defaultListQuery = {
  pageNum: 1,
  pageSize: 10,
  keyword: null,
  warehouseType:1,
  id: null,
  productSn: null,
  productType:null
};

export default {
  name: "quotation",
  components: {
    Dict,
    'detail-dialog': PurchaseProductQuery
  },
  data() {
    var checkExchangeRate = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('汇率不能为空'))
      } else if (isNaN(value)) {
        callback(new Error('汇率只能输入数字'))
      } else if (value <= 0) {
        callback(new Error('汇率不能小于0或等于0'))
      } else {
        callback()
      }
    }
    let checkDays = (rule, value, callback) => {
      if (this.form.discountType == 0) {
        if (value === '') {
          callback(new Error('整单折扣百分比不能为空'))
        } else if (isNaN(value)) {
          callback(new Error('整单折扣百分比只能输入数字'))
        } else if (value <= 0) {
          callback(new Error('整单折扣百分比不能小于0或等于0'))
        }else if (value > 100) {
          callback(new Error('整单折扣百分比不能大于100'))
        } else {
          callback()
        }
      }else{
        callback()
      }
    }
    return {
      listQuery: Object.assign({}, defaultListQuery),
      tableDataTotal:0 ,
      tableData:[],
      quotationData:[],
      quotaList:[] ,
      token:null,
      fileList: [],
      file: null,
      isDisable:false ,
      //仓库类型字典
      warehouseTypeOptions: [],
      selectDialogVisible: false,
      isMask: false,
      status:null ,
      //拒绝弹窗
      rejectVisible:false,
      approveStatus: null,
      productQueryParams: {},
      baseCurrency: process.env.VUE_APP_BASE_CURRENCY,
      // 状态字典
      statusOptions: ErpQuotationStatus,
      typeForm: {
        warehouseType: null
      },
      warehouseTypeRules: {
        warehouseType: [
          { required: true, message: '仓库类型不能为空', trigger: 'change' }
        ]
      },
      //100条数据
      detailListLimit:1000,
      action: null,
      flag:null,
      purchasePriceLabel: '报价',
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        id: null,
        supplierId: null,
        createBeginTime: null,
        createEndTime: null,
        warehouseType: null,
        currency:null ,
        status:null ,
        quotationMonth:null,
        days:null
      },
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      //操作人字典
      userOptions: {},
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      form:{},
      //供应商列表
      supplierOptions: [],
      //状态正常的供应商列表
      enableSupplierOptions: [],
      submitLoading: false,
      currencyOptions: null,
      createTimeRange: [],
      defaultCurrencyName: process.env.VUE_APP_PLATFORM_TYPE !== 'CN' ? `${localStorage.getItem("currencyName")}` : '人民币',
      priceLabel: process.env.VUE_APP_PLATFORM_TYPE !== 'CN' ? `采购单价（${localStorage.getItem("currencyName")}）` : '采购单价（人民币）',
      rateName: '汇率',
      formType: '',
      selectWarehouseTypeOpen:false,
      rules: {
        supplierId: [
          { required: true, message: '请选择供应商', trigger: 'change' }
        ],
        currency: [
          { required: true, message: '币种不能为空', trigger: 'blur' }
        ],
        quotationMonth: [
          { required: true, message: '报价月份不能为空', trigger: 'blur' }
        ],
        rate: [
          { validator: checkExchangeRate, trigger: 'blur' }
        ],
        days: [
          {validator: checkDays, trigger: 'blur'}
        ],
      },
    }
  },

  created(){
    this.token = getToken()
    this.action = process.env.VUE_APP_BASE_API + '/erp/quotation/uploadFile'

    getSysConfigByConfigKey({ 'configType': 'file.config', 'configKey': 'file.max.size' }).then(response => {
        this.fileMaxSize = Number(response.msg)
      }
    )
    //获取供应商列表
    this.getSupplierListOptions()
    //获取报价币种
    this.getCurrencyOptions()
    //获取操作人
    listUser().then(response => {
      this.userOptions = response.rows
    })
    //获取仓库类型
    this.getDicts('sys_warehouse_type').then(response => {
      this.warehouseTypeOptions = response.data
      if (process.env.VUE_APP_PLATFORM_TYPE !== 'CN') {
        this.warehouseTypeOptions = this.warehouseTypeOptions.filter((item) => {
          if (item.dictValue === "2") {
            return true;
          }
        })
      } else {
        this.warehouseTypeOptions = this.warehouseTypeOptions.filter((item) => {
          if (item.dictValue !== "2") {
            return true;
          }
        })
      }
    })
    this.getList();
  },
  methods: {
    getList(){
      this.addDateRange(this.createTimeRange)
      this.loading = true
      queryList(this.queryParams).then(response => {
        this.tableData= response.rows
        this.total = response.total
        this.loading = false
        console.log("this.table",this.tableData)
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

    /*handleSizeChange(val) {
      this.listQuery.pageNum = 1;
      this.listQuery.pageSize = val;
     // this.getTableData()
    },
    handleCurrentChange(val) {
      //this.logo.pageNum = null;
      this.listQuery.pageNum = val;
     // this.getTableData();
    },*/
    getTableData() {
      this.tableDataTotal = this.quotaList.length
      let newArr = this.quotaList
      let currentPage = this.listQuery.pageNum
      let totalPage = Math.ceil(this.tableDataTotal/this.listQuery.pageSize)
      let list = []
      const start = (currentPage - 1)*this.listQuery.pageSize
      const end = this.listQuery.pageSize * currentPage
      list = newArr.slice(start,end)


      this.quotationData = list

    },

    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$confirm('是否确认删除【市场调查单】编号为"' + ids + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delQuotation(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },

    warehouseTypeFormat(row, column) {
      let values = this.warehouseTypeOptions.length
      if (row.warehouseType != null) {
        for (let i = 0; i < values; i++) {
          if (this.warehouseTypeOptions[i].dictValue === row.warehouseType.toString()) {
            return this.warehouseTypeOptions[i].dictLabel
          }
        }
      }
    },

    // 状态字典翻译
    statusFormat(row, column) {
      for (const o of ErpQuotationStatus) {
        if (o.code === row.status) {
          return o.name
        }
      }
    },

    exchangeRateChange(index) {
      if (this.form.rate) {
        if (index != null) {
          if (this.quotationData[index].beforePrice) {
            this.quotationData[index].price = Number(this.quotationData[index].beforePrice * this.form.rate).toFixed(2)
          }
        } else {
          if (this.form.rate && this.quotaList) {
            //debugger
            var len = this.quotaList.length
            var detail = null
            for (var i = 0; i < len; i++) {
              detail = this.quotaList[i]
              if (detail.beforePrice) {
                detail.price = Number(detail.beforePrice * this.form.rate).toFixed(2)

              }
            }
          }
          this.getTableData()
        }
      }
    },

    getSupplierListOptions() {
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

    //时间
    addDateRange(createTimeRange) {
      if (createTimeRange != null && createTimeRange !== '') {
        this.queryParams.createBeginTime = createTimeRange[0]
        this.queryParams.createEndTime = createTimeRange[1]
      }
    },
    cleanValue(value) {
      this.queryParams.id = value.replace(/[^\d]/g, '')
      return value.replace(/[^\d]/g, '')
    },
    //下载附件
    downloadAttachmentFile() {
      const id = this.form.id
      this.$confirm('是否确认下载附件【市场调查单编号：' + id + '】', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        window.location.href = process.env.VUE_APP_BASE_API + '/erp/quotation/downloadAccessory?quotationId=' + id
      })
    },
    //选择商品
    handleSelectProduct(index) {
      console.log("index",index)
      this.productQueryParams = { pageNum: 1, warehouseType: this.form.warehouseType }
      this.tableRowIndex = index
      console.log("this.tableRowIndex",this.tableRowIndex)
      this.selectDialogVisible = true
      this.isMask = true
    },

    //控制输入框只能输入数字
    handleInput(value, index) {
      let str = (value && value.split("")) || [];
      let reg1 = /\d/;
      let reg2 = /\./;
      // let reg3 = /^-?\d/;
      var btn = true
      var val = ''
      // 第一个字符不能为小数点
      if (str[0] == ".") {
        val = "";
        btn = false
      }
      if(btn){
//        isNan
        // 过滤掉除数字和小数点外的字符
        value = str.filter((e) => reg1.test(e) || reg2.test(e));
        // 匹配小数点后只能有两位小数
        let valJoin = value.join("");
        val = valJoin.match(/^\d*(\.?\d{0,2})/g)[0] || null;
      }
      this.quotationData[index].beforePrice = val;
    },

    //控制输入框只能输入数字
   /* handleInput(row,index){
      if (isNaN(this.quotationData[index].beforePrice)|| Number(this.quotationData[index].beforePrice)<= 0) {
        this.msgError('报价只能输入大于0的数字。');
        this.quotationData[index].beforePrice = 0;
        return;
      } else if (this.quotationData[index].beforePrice > 99999999) {
        this.msgError('报价不能超过99999999。');
        this.quotationData[index].beforePrice = 99999999;
        return;
      }quotationData
      this.quotationData[index].beforePrice = row.beforePrice;
    },*/
    //获取商品和规格值
    setProduct(data) {
      if (this.quotationData.length > 0) {
        const len = this.quotationData.length
        let rowObj = null
        for (let i = 0; i < len; i++) {
          rowObj = this.quotationData[i]
          if (data.productSku) {
            if (data.product.id === rowObj.productId
              && data.productSku.id === rowObj.skuStockId) {
              this.msgError(data.product.name + '己在列表中')
              return
            }
          } else {
            if (data.product.id === rowObj.productId) {
              this.msgError(data.product.name + '己在列表中')
              return
            }
          }
        }
      }
      let item = {}
      item.productId = data.product.id
      item.productName = data.product.name
      if (data.productSku) {
        item.skuStockId = data.productSku.id
        item.spData = data.productSku.spDataName
      } else {
        item.skuStockId = null
        item.spData = ''
        item.price = data.product.costPrice
      }
      this.quotaList.push(item)
      this.getTableData()

      this.selectDialogVisible = false
    },
    handleSelectWarehouseType() {
      this.formType = 'create'
      this.selectWarehouseTypeOpen = true
      this.$nextTick(() => {
        this.$refs['typeForm'].resetFields()
      })
      this.rateName = '汇率'
    },
    handleClose(done) {
      this.file = null
      if (this.$refs.Attachment) {
        this.$refs.Attachment.clearFiles()
      }
      done()
    },
    /** 提交按钮 */
    submitForm(formName) {
      this.$refs[formName].validate(valid => {
        if (valid) {
          if (this.quotationData === null || this.quotationData === '' || this.quotationData.length <= 0 || this.quotationData < 0) {
            this.msgError('至少选择一种商品！')
            return
          }

          if (this.form.rate == 0) {
            this.msgError('汇率不能为0！')
            return
          }
          if (this.form.days == 0) {
            this.msgError('有效天数不能为0！')
            return
          }
          if (!this.form.quotationMonth ||this.form.quotationMonth == '') {
            this.msgError('请输入报价月份')
            return
          }
          let productIdIsNull = 0
          console.log('quotationData', this.quotationData)
          for (let i = 0; i < this.quotationData.length; i++) {
            if (this.quotationData[i].productId == null || this.quotationData[i].productId === '') {
              this.msgInfo('请选择商品')
              return false
            }

            if (this.quotationData[i].productName!=null && this.quotationData[i].productName !=''){
              productIdIsNull = 1
              if (Number(this.quotationData[i].beforePrice) <= 0) {
                this.msgError('商品编号为[' + this.quotationData[i].productId + ']的商品，报价必须大于0')
                return
              }
              if (Number(this.quotationData[i].beforePrice ) > 99999999) {
                this.msgError('商品编号为[' + this.quotationData[i].productId + ']的商品，报价不能超过99999999')
                return
              }
              if (this.quotationData[i].beforePrice == '') {
                this.msgError('商品编号为[' + this.quotationData[i].productId + ']的商品，报价不能超过99999999')
                return
              }
            }
          }
          if (productIdIsNull === 0) {
            this.msgError('至少选择一种商品！')
            return
          }
          //this.form.shopProductList = this.quotationData
          this.submitLoading = true

          let formData = new FormData()
          formData.append('supplierId', this.form.supplierId)
          formData.append('currency', this.form.currency)
          formData.append('rate', this.form.rate)
          formData.append('days', this.form.days)
          formData.append('quotationMonth', this.form.quotationMonth)
          formData.append('shopProductListJson', JSON.stringify(this.quotaList))
          if (this.form.remark && this.form.remark !== 'undefined') {
            formData.append('remark', this.form.remark)
          }

          formData.append('warehouseType', this.form.warehouseType)
          if (this.form.id != null) {
            formData.append('id', this.form.id)
            // 上传前文件校验
            if (this.file) {
              if (this.file.size > this.fileMaxSize * 1024 * 1024) {
                this.msgError('上传文件不能大于' + this.fileMaxSize + 'M')
                this.submitLoading = false
                return
              }
              if (this.file.raw.type !== 'image/jpeg' && this.file.raw.type !== 'image/jpg' && this.file.raw.type !== 'image/png'
                && this.file.raw.type !== 'image/gif' && this.file.raw.type !== 'application/pdf') {
                this.msgError('只能上传 JPG，PNG 或 PDF 后缀的文件')
                this.submitLoading = false
                return
              }
              formData.append('file', this.file.raw)
            }
            addQuotation(formData).then(response => {
              this.open = false
              this.msgSuccess('修改成功')
              this.getList()
              setTimeout(() => {
                this.submitLoading = false
              }, 3000)
            }).catch(response => {
              this.submitLoading = false
            })
          }else {
            // 新增
            // 上传前文件校验  accessory
            if (!this.file) {
              this.msgError('请上传附件');
              this.submitLoading = false;
              return;
            }
            if (this.file.size > this.fileMaxSize * 1024 * 1024) {
              this.msgError('上传文件不能大于' + this.fileMaxSize + 'M')
              this.submitLoading = false
              return
            }
            if (this.file.raw.type !== 'image/jpeg' && this.file.raw.type !== 'image/jpg' && this.file.raw.type !== 'image/png'
              && this.file.raw.type !== 'image/gif' && this.file.raw.type !== 'application/pdf') {
              this.msgError('只能上传 JPG，PNG 或 PDF 后缀的文件')
              this.submitLoading = false
              return
            }
            formData.append('file', this.file.raw)
            addQuotation(formData).then(response => {
              this.open = false
              this.msgSuccess('新增成功')
              this.getList()
              setTimeout(() => {
                this.submitLoading = false
              }, 3000)
            }).catch(response => {
                this.submitLoading = false
              })
          }

        }
      })
    },

    //删除按钮
    handleDeleteTable(row) {

      /*if ((row.productId != null && row.productId != '') || row.productSkuId != null) {
        this.$delete(this.quotaList, row.productId || row.productSkuId);
        console.log('row11')
      }else{
        this.$delete(this.quotaList, row.tableIndex);
        console.log('row22')
      }*/

      this.quotaList.splice(row.index, 1)
      if(this.quotationData.length == 1) {
        const currenPage = this.listQuery.pageNum
        this.listQuery.pageNum = currenPage > 1 ? currenPage - 1 : currenPage
      }
      this.getTableData()
    },
    tableRowClassName({ row, rowIndex}) {
      row.index =  (this.listQuery.pageNum - 1) * this.listQuery.pageSize + rowIndex
    },

    skuProductNameFormat(row, column) {
      let spData = ''
      if (row.spData) {
        try {
          const obj = eval(row.spData)
          for (let i = 0; i < obj.length; i++) {
            spData = spData + obj[i].key + ': ' + obj[i].value + ' '
          }
          if (spData) {
            return spData
          } else {
            return row.spData
          }
        } catch (error) {
          return row.spData
        }
      }
    },


    //获取报价币别
    getCurrencyOptions() {
      getCurrencies().then(response => {
        this.currencyOptions = response.data

      })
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
    handleQuotationAdd(){
      if (this.form.warehouseType == null) {
        this.msgInfo('请先选择仓库类型')
        return
      }
      //直接打开数据选择框
      this.productQueryParams = { pageNum: 1, warehouseType: this.form.warehouseType }
      this.selectDialogVisible = true
      this.isMask = true

    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm('queryForm')
      this.createTimeRange = []
      this.handleQuery()
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.$refs['typeForm'].validate(valid => {
        if (valid) {
          this.reset()
          this.quotationData = []
          this.quotaList = []
          this.form = { title: '', warehouseType: this.typeForm.warehouseType,days:0}
          console.log("this.form",this.form)
          this.open = true
          this.submitLoading = false
          this.selectWarehouseTypeOpen = false
          this.purchasePriceLabel = '报价单价'
          this.title = '创建报价单'
          this.file =null
          this.flag = 'create'
          this.tableDataTotal = 0
          this.$nextTick(()=>{
            this.$refs.Attachment.clearFiles()
          })
        }
      })

    },
    handleApprove(row) {
      this.reset()
      this.quotationData = []
      const id = row.id
      this.getQuotationDetail(id)
      this.title = '审批报价单'
      this.flag = 'approve'
      console.log('handleApprove',this.form)
    },
    handleUpdate(row) {
      this.reset()
      /* this.$nextTick(()=>{
        this.$refs.updateAttachment.clearFiles()
      }) */
      this.quotationData = []
      const id = row.id
      this.getQuotationDetail(id)
      this.title = '修改报价单'
      this.flag = 'update'
      this.open = true;
      console.log('handleUpdate',this.form)
    },
    /** 查看按钮 */
    handleView(row) {
      this.reset()
      this.quotationData = []
      const id = row.id
      console.log('handleView',row)
     this.getQuotationDetail(id)
      this.title = '查看报价单'
      this.flag = 'view'
    },

    //批准
    storageForm() {
      if (!this.form.rate || this.form.rate == 0  ) {
        this.msgError('请检查汇率！')
        return
      }
      if (!this.form.days || this.form.days == 0) {
        this.msgError('请检查有效天数！')
        return
      }
      if (!this.form.quotationMonth ||this.form.quotationMonth == '') {
        this.msgError('请检查报价月份')
        return
      }
      if (this.tableData === null || this.tableData === '' || this.tableData.length <= 0) {
        this.msgError('商品数量不能为空!,请修改商品数量')
        return
      }
      this.approveStatus = 1
      let params = {
        id: this.form.id,
        approveStatus: this.approveStatus,
        rejectReason: this.form.rejectReason
      }
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      approveQuotation(params).then(response=>{
        loading.close()
        this.msgSuccess('审核成功')
        this.open = false
        this.getList()
      }).catch(() => {
        loading.close()
      })

    },

    //拒绝
    rejectForm() {
      if (this.form.rejectTextarea === undefined || !this.form.rejectTextarea.trim()) {
        this.msgError('拒绝理由不能为空')
        return
      }
      this.form.rejectReason = this.form.rejectTextarea
      this.approveStatus = 2
      let params = {
        id: this.form.id,
        approveStatus: this.approveStatus,
        rejectReason: this.form.rejectReason
      }
      approveQuotation(params).then(response=>{
        this.msgSuccess('拒绝成功')
        this.open = false
        this.rejectVisible = false
        this.getList()
      })
    },
    getQuotationDetail(id) {
      let that = this
      queryDetail(id).then(response=>{
        that.form.id = response.data.id
        that.form.supplierId = response.data.supplierId
        that.form.currency = response.data.currency
        that.form.remark = response.data.remark
        that.form.rejectReason = response.data.rejectReason
        that.form.accessory = response.data.accessory
        that.form.rate = response.data.rate
        that.form.creator = this.getUser(response.data.creator)
        that.form.approver = this.getUser(response.data.approver)
        that.form.createTime = response.data.createTime
        that.form.approveTime = response.data.approveTime
        that.form.quotationMonth = response.data.quotationMonth
        that.form.days = response.data.days
        that.form.warehouseType = response.data.warehouseType
        that.status = response.data.status
        that.quotaList=response.data.shopProductList
        that.quotationData = response.data.shopProductList
        // this.tableDataTotal = response.data.shopProductList.length;
        that.open = true
        if(this.flag == 'update') {
          this.$nextTick(()=>{
            this.$refs.updateAttachment.clearFiles()
          })
        }
        that.currencyChange()
        that.getTableData()
      })
    },


    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    handleRemove(file, fileList) {
      this.file = null
    },
    handlePreview(file) {
      console.log('handlePreview file', file)
    },
    handleExceed(files, fileList) {
      // console.log('handleExceed file', file)
      // console.log('handleExceed fileList', fileList)
      this.$message.warning(`只能上传一个文件`)
    },
    async uploadOnChange(file) {
      this.file = file
    },
    uploadSuccess(response) {
      // console.log('response', response)
    },
    async beforeUpload(file) {
      // console.log('beforeUpload: ', file.file)
      // this.file = await compressPicture(file.file, 'blob', this.compressRadio)
      // console.log('beforeUpload ED: ', this.file)
    },
    beforeRemove(file, fileList) {
      return this.$confirm(`是否确定移除 ${file.name}`)
    },
    // 操作人字典翻译
    creatorFormat(row, column) {
      if (this.userOptions) {
        let values = this.userOptions.length
        for (let i = 0; i < values; i++) {
          if (this.userOptions[i].id === row.creator) {
            return this.userOptions[i].userName
          }
        }
        return row.creator
      }
    },
    approverFormat(row, column) {
      if (this.userOptions) {
        let values = this.userOptions.length
        for (let i = 0; i < values; i++) {
          if (this.userOptions[i].id === row.approver) {
            return this.userOptions[i].userName
          }
        }
        return row.approver
      }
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


    // 表单重置
    reset() {
      this.form = {
        id: null,
        supplierId: null,
        currency: null,
        rate:null,
        remark:null,
        days:null ,
        quotationMonth:null,
      }
//      this.resetForm('form')
    },
    currencyChange() {
      if (this.form.currency) {
        if (String(this.baseCurrency.trim()) == String(this.form.currency.trim())) {
          this.form.rate = 1
          this.isDisable = true
        }else{
        //  this.form.rate = 0
          this.isDisable = false
        }
        for (const o of this.currencyOptions) {
          if (o.currencyCode === this.form.currency) {
            this.purchasePriceLabel = '报价（' + o.currencyName + ')'
            this.rateName = '汇率（' + o.currencyName + '/' + this.defaultCurrencyName + '）'
            return
          }
        }
      } else {
        this.purchasePriceLabel = '报价'
      }
    },
  }
}
</script>

<style scoped>
  .pagination-container{
    align:left;
  }

</style>

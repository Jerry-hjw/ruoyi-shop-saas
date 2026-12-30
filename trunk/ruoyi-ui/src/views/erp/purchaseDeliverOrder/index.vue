<template>
    <div class="app-container">
      <el-form :model="queryParams" ref="queryParams" :inline="true"  label-width="auto">
        <el-form-item label="送货单编号" prop="id">
          <el-input
            v-model="queryParams.id"
            placeholder="请输入送货单编号"
            clearable
            size="small"
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>
        <el-form-item label="采购单编号" prop="id">
          <el-input
            v-model="queryParams.purchaseOrderId"
            placeholder="请输入采购单编号"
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
        <el-form-item label="审核时间" prop="approveTimeRange">
          <el-date-picker
            v-model="approveTimeRange"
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
            @click="handleSelectPurchaseOrder"
            v-hasPermi="['erp:delivery:add']"
          >新增送货单
          </el-button>
        </el-col>
      </el-row>
      <el-table v-loading="loading" :data="tableData" >
        <el-table-column label="送货单编号" align="center" prop="id"/>
        <el-table-column label="采购单编号" align="center" prop="purchaseOrderId"/>
        <el-table-column label="标题" align="center" prop="title"/>
        <el-table-column label="供应商" align="center" prop="supplierId" :formatter="supplierIdFormat"/>
        <el-table-column label="本次汇率" align="center" prop="exchangeRate" />
        <el-table-column label="创建时间" align="center" prop="createTime" width="180">
          <template slot-scope="scope">
            <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作人" align="center" prop="creator" :formatter="creatorFormat"/>
        <el-table-column label="审核时间" align="center" prop="approveTime" width="180">
          <template slot-scope="scope">
            <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="审核人" align="center" prop="approve" :formatter="approveFormat"/>
        <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat"/>
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="230">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="text"
              v-show="scope.row.status === 0"
              icon="el-icon-upload"
              @click="handleApprove(scope.row)"
              v-hasPermi="['erp:delivery:approve']"
            >审批
            </el-button>
            <el-button
              size="mini"
              type="text"
              icon="el-icon-edit"
              v-show="scope.row.status === 0"
              @click="handleUpdate(scope.row)"
              v-hasPermi="['erp:delivery:edit']"
            >修改
            </el-button>
            <el-button
              size="mini"
              type="text"
              v-show="scope.row.status !== 0"
              icon="el-icon-view"
              @click="handleView(scope.row)"
              v-hasPermi="['erp:delivery:view']"
            >查看
            </el-button>
            <el-button
              size="mini"
              type="text"
              icon="el-icon-delete"
              v-show="scope.row.status === 0"
              @click="handleDelete(scope.row)"
              v-hasPermi="['erp:delivery:delete']"
            >删除
            </el-button>
            <el-button
              size="mini"
              type="text"
              icon="el-icon-close"
              v-show="scope.row.status === 1"
              @click="handleCancel(scope.row)"
              v-has-permi="['erp:delivery:cancel']"
            >取消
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
      <el-dialog title="选择采购单" :visible.sync="open" width="70%" append-to-body>
        <div>
          <el-card class="filter-container" shadow="never">
            <div>
              <i class="el-icon-search"></i>
              <span>筛选搜索</span>
              <el-button
                style="float:right"
                type="primary"
                @click="handleSelectSearch()"
                size="small">
                查询搜索
              </el-button>
              <el-button
                style="float:right;margin-right: 15px"
                @click="handleResetSearch()"
                size="small">
                重置
              </el-button>
            </div>
            <div style="margin-top: 15px">
              <el-form :inline="true" :model="listQueryForm" ref="listQueryForm" size="small"  label-width="140px" >
                <el-form-item label="采购单号：">
                  <el-input
                    v-model="listQueryForm.id" class="input-width" placeholder="请输入采购单号"></el-input>
                </el-form-item>
                <el-form-item label="标题：">
                  <el-input
                    v-model="listQueryForm.title" class="input-width" placeholder="请输入标题"></el-input>
                </el-form-item>
                <el-form-item label="仓库类型" prop="warehouseType">
                  <el-select v-model="listQueryForm.warehouseType" placeholder="请选择仓库类型">
                    <el-option
                      v-for="dict in warehouseTypeOptions"
                      :key="dict.dictValue"
                      :label="dict.dictLabel"
                      :value="parseInt(dict.dictValue)"
                    ></el-option>
                  </el-select>
                </el-form-item>
              </el-form>
            </div>
          </el-card>
          <div class="table-container">
            <el-table :data="purchaseOrderList" ref="productTable" v-loading="loading"
                      max-heigth="700">
              <el-table-column label="采购单号" align="center" prop="id"/>
              <el-table-column label="标题" align="center" prop="title"/>
              <el-table-column label="仓库类型" align="center" prop="warehouseType" :formatter="warehouseTypeFormat"/>
              <el-table-column label="供应商" align="center" prop="supplierId" :formatter="supplierIdFormat"/>
              <el-table-column label="客户订单号" align="center" prop="purchaseOrderSn" width="100px"/>
              <el-table-column label="操作人" align="center" prop="creator" :formatter="creatorFormat"/>
              <el-table-column label="创建时间" align="center" prop="createTime" width="180">
                <template slot-scope="scope">
                  <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
                </template>
              </el-table-column>
              <el-table-column label="审核人" align="center" prop="approve" :formatter="approveFormat"/>
              <el-table-column label="审核时间" align="center" prop="approveTime" width="180">
                <template slot-scope="scope">
                  <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
                </template>
              </el-table-column>
              <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat"/>
              <el-table-column label="操作" align="center" class-name="small-padding fixed-width " width="150">
                <template slot-scope="scope">
                  <el-button
                    size="mini"
                    type="text"
                    icon="el-icon-edit"
                    @click="selectPurchaseOrder(scope.row)"
                  >选择
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-container">
              <el-pagination
                background
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
                layout="total, sizes,prev, pager, next,jumper"
                :page-size="listQueryForm.pageSize"
                :page-sizes="[5,10,15]"
                :current-page.sync="listQueryForm.pageNum"
                :total="purchaseOrderTotal">
              </el-pagination>
            </div>
          </div>
          <div style="clear: both;"></div>
        </div>
      </el-dialog>

      <el-dialog :title="deliveryTitle" :visible.sync="purchaseOrderDeliverOpen" width="60%" >
        <el-form :inline="true" :model="deliverOrderForm" :rules="rules" ref="deliverOrderForm" size="small" label-width="140px" >
          <el-row>
            <el-form-item label="送货单编号：" prop="id">
              <template>
                {{deliverOrderForm.id}}
              </template>
            </el-form-item>
            <el-form-item label="采购单编号：" prop="purchaseOrderId">
              <template>
                {{deliverOrderForm.purchaseOrderId}}
              </template>
            </el-form-item>
            <el-form-item label="供应商：" prop="supplierId">
              <template>
                {{getSupplier(deliverOrderForm.supplierId)}}
              </template>
            </el-form-item>
            <el-form-item label="采购单参考汇率：" prop="purchaseRate">
              <template>
                {{deliverOrderForm.purchaseRate}}
              </template>
            </el-form-item>
          </el-row>
          <el-row>
            <el-form-item label="标题" prop="title">
              <el-input :disabled="deliverOrderForm.action === 'view'||deliverOrderForm.action === 'approve'"
                v-model="deliverOrderForm.title"  placeholder="请输入标题"></el-input>
            </el-form-item>
            <el-form-item label="本次汇率" prop="exchangeRate">
              <el-input :disabled="deliverOrderForm.action === 'view'||deliverOrderForm.action === 'approve'"
                v-model="deliverOrderForm.exchangeRate"  placeholder="请输入本次汇率"></el-input>
            </el-form-item>
          </el-row>
          <!-- 创建：只有上传 -->
          <div v-if="deliverOrderForm.action === 'create'">
            <el-row>
              <el-form-item label="附件" prop="remark">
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
          </div>

          <!-- update 有上传 有下载 -->
          <div v-if="deliverOrderForm.action === 'update'">
            <el-row>
              <el-form-item label="附件" prop="remark">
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
            <el-row v-if="downFlag">
              <div class="downFile_row">
                <div class="left_file">
                  <i class="el-icon-document"></i>
                  <span>{{ downFile }}</span>
                </div>
                <div class="right_control" @click="handleHidden">
                  <i class="el-icon-close"></i>
                </div>

              </div>
            </el-row>
            <el-row v-if="downFlag">
              <el-form-item label="          ">
                <el-button size="small" type="text" @click="downloadAttachmentFile"  v-hasPermi="['erp:delivery:file']" >下载附件</el-button>
              </el-form-item>
            </el-row>
          </div>

          <!-- 审批/查看 只有下载 -->
          <el-row v-if="deliverOrderForm.action === 'view' || deliverOrderForm.action === 'approve'">
            <el-form-item label="附件">
              <el-button size="small" type="text" @click="downloadAttachmentFile" v-hasPermi="['erp:delivery:file']" >下载附件</el-button>
            </el-form-item>
          </el-row>
          <el-row>
            <el-form-item style="width:97%" label="拒绝理由" v-if="deliverOrderForm.status === 2" prop="rejectReason">
              <el-input style="width:500px" type="textarea" :disabled="true" v-model="deliverOrderForm.rejectReason" maxlength="100"
                        placeholder="请输入拒绝理由" :autosize="{ minRows: 2, maxRows: 4}"
              />
            </el-form-item>
          </el-row>
        </el-form>
        <div>
          <span>{{'商品信息'}}</span>
        </div>
        <el-table :data="deliverOrderTable"   v-loading="loading">
          <el-table-column label="商品编号" align="center" prop="productId" width="90"/>
          <el-table-column label="商品名称" align="left" prop="productName" width="200"/>
          <el-table-column label="规格" align="center" prop="spData" :formatter="skuProductNameFormat" width="100"/>
          <el-table-column label="单位" align="center" prop="unitId" :formatter="unitFormat" width="90"/>
          <el-table-column label="包装数量" align="center" prop="packingQty" width="90"/>
          <el-table-column label="采购数量" align="center" prop="purchaseQuantity" width="90"/>
          <el-table-column label="已送货数量" align="center" prop="deliveryQuantity" width="100">
            <template slot-scope="scope">
              {{scope.row.deliveryQuantity||0}}
            </template>
          </el-table-column>
          <el-table-column label="本次送货数量" align="center" prop="deliveryQty" width="180">
            <template slot-scope="scope" >
              <el-input-number v-model="scope.row.deliveryQty"
                               size="small"
                               :disabled="deliverOrderForm.action === 'view'||deliverOrderForm.action === 'approve'"
                               width="100px" :min="0" :max="deliverOrderForm.action === 'view'||deliverOrderForm.action === 'approve' ? 99999999 : scope.row.purchaseQuantity- scope.row.deliveryQuantity" ></el-input-number>
            </template>
          </el-table-column>
          <el-table-column label="数量小计" align="center" prop="num" width="120">
            <template slot-scope="scope">
              {{ scope.row.packingQty * scope.row.deliveryQty }}
            </template>
          </el-table-column>
          <el-table-column label="已进仓数量" align="center" prop="completeQty" width="100"/>
        </el-table>
        <div slot="footer" v-if="!(deliverOrderForm.action == 'view'||deliverOrderForm.action == 'approve')" class="dialog-footer">
          <el-button type="primary" @click="submitForm('deliverOrderForm')" v-preventReClick :loading="submitLoading">保 存</el-button>
          <el-button @click="purchaseOrderDeliverOpen=false">取 消</el-button>
        </div>
        <div slot="footer" v-if="deliverOrderForm.action == 'approve' " class="dialog-footer">
          <el-button type="danger" @click="rejectVisible = true" v-preventReClick>拒 绝</el-button>
          <el-button type="primary" @click="storageForm" v-preventReClick>审 核 通 过</el-button>
          <el-button @click="purchaseOrderDeliverOpen=false">取 消</el-button>
        </div>
        <div style="clear: both;"></div>
      </el-dialog>

      <el-dialog title="填写拒绝理由" :visible.sync="rejectVisible" append-to-body width="40%">
        <!-- :onkeyup="rejectTextarea = rejectTextarea.replace(/\s+/g,'')" -->
        <el-input
          type="textarea"
          :autosize="{ minRows: 2, maxRows: 4}"
          maxlength="100"

          placeholder="请输入拒绝原因"
          v-model="deliverOrderForm.rejectTextarea"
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
import {PurchaseOrderPayStatus, PurchaseOrderStatus} from "@/enums/erp/PurchaseOrderEnum";
import {
  addPurchaseDeliveryOrder,
  deletePurchaseDeliveryOrderById,
  findList,
  getPurchaseDeliveryOrderDetail,
  approvePurchaseDeliveryOrder, cancelDeliver
} from "@/api/erp/purchaseDeliveryOrder"
import {listUnit} from "@/api/erp/unit";
import {listUser} from "@/api/system/user";
import {listSupplierForOptions} from "@/api/erp/supplier";
import {cancel, getOrder, listOrder} from "@/api/erp/purchaseOrder";
import {getToken} from "@/utils/auth";
import {getSysConfigByConfigKey} from "@/api/system/config";

export default {
  name: "purchaseDeliveryOrder",
  components:{

  },
  data() {
    let checkExchangeRate = (rule, value, callback) => {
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
    return{
      // 遮罩层
      loading: true,
      queryForm:{},
      token: null,
      action: null,
      fileList: [],
      file: null,
      fileMaxSize: Number,
      //供应商列表
      supplierOptions: [],
      //状态正常的供应商列表
      enableSupplierOptions: [],
      // 状态字典
      statusOptions: PurchaseOrderStatus,
      tableData: [],
      //单位集合
      untilList: {},
      //操作人字典
      userOptions: {},
      open:false,
      title: null,
      listQueryForm:{
        pageNum:1,
        pageSize:5,
        id:null,
        title:null,
        warehouseType:null
      },
      //采购单
      purchaseOrderList:[],
      //送货单
      deliverOrderForm:{
        title:null,
        exchangeRate:null
      },
      deliverOrderTable:[],
      //采购送货单
      purchaseOrderDeliverOpen:false,
      //拒绝弹窗
      rejectVisible:false,
      approveStatus: null,
      //状态字典
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        id: null,
        supplierId: null,
        purchaseOrderId: null,
        approveTime: null,
        status: null,
        createBeginTime: null,
        createEndTime: null,
        approveBeginTime: null,
        approveEndTime: null,
        warehouseType: null,
        title: null,
      },
      purchaseOrderTotal:null,
      total:0,
      // 表单参数
      form: {},
      selectDialogVisible: false,
      isMask: false,
      createTimeRange: [],
      approveTimeRange: [],
      deliveryTitle:'',
      //仓库类型字典
      warehouseTypeOptions: [],
      submitLoading: false,
      rules: {
        title: [
          {required: true, message: '请输入标题', trigger: 'blur'}
        ],
        exchangeRate: [
          {validator: checkExchangeRate, trigger: 'blur'}
        ],
      },
      downFile: null,
      downFlag: true
    }
  },
  created() {
    this.token = getToken()
    this.action = process.env.VUE_APP_BASE_API + '/erp/purchaseDeliveryOrder/uploadFile'

    getSysConfigByConfigKey({'configType': 'file.config', 'configKey': 'file.max.size'}).then(response => {
        this.fileMaxSize = Number(response.msg)
      }
    )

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
    //获取供应商列表
    this.getSupplierListOptions()
    listUnit(this.listQuery).then(response => {
      this.untilList = response.rows
    })
    listUser().then(response => {
      this.userOptions = response.rows
    })
    this.getList()
  },
  filters: {
    formatPurchaseOrderPayStatus(code) {
      for (const o of PurchaseOrderPayStatus) {
        if (o.code === code) {
          return o.name
        }
      }
    }
  },
  methods:{

    downloadAttachmentFile() {
      const id = this.deliverOrderForm.id
      this.$confirm('是否确认下载附件【采购送货单编号：' + id + '】', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function () {
        window.location.href = process.env.VUE_APP_BASE_API + '/erp/purchaseDeliveryOrder/downloadAttachment?purchaseOrderDeliveryId=' + id
      })
    },

    handlePreview(file) {
      console.log('handlePreview file', file)
    },
    handleExceed(files, fileList) {
      // console.log('handleExceed file', file)
      // console.log('handleExceed fileList', fileList)
      this.$message.warning(`只能上传一个文件`)
    },
    handleRemove(file, fileList) {
      this.file = null
      // console.log('handleRemove file', file)
      // console.log('handleRemove fileList', fileList)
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
          if (this.userOptions[i].id === row.createBy) {
            return this.userOptions[i].userName
          }
        }
        return row.creator
      }
    },
    // 审核人字典翻译
    approveFormat(row, column) {
      if (this.userOptions) {
        let values = this.userOptions.length
        for (let i = 0; i < values; i++) {
          if (this.userOptions[i].id === row.approveBy) {
            return this.userOptions[i].userName
          }
        }
        return row.approveBy
      }
    },
    //选择商品查询
    handleSelectSearch(){
      this.listQueryForm.pageNum = 1;
      this.listQueryForm.pageSize = 5;
      this.getPurchaseOrderList()
    },

    handleResetSearch() {
      this.listQueryForm={
        pageNum:1,
        pageSize:5,
        id:null,
        title:null,
        warehouseType:null
      }
      this.getPurchaseOrderList()
    },
    //批准
    storageForm() {
      if (this.deliverOrderTable === null || this.deliverOrderTable === '' || this.deliverOrderTable.length <= 0) {
        this.msgError('商品数量不能为空!,请修改商品数量')
        return
      }
      for (let i = 0; i < this.deliverOrderTable.length; i++) {
        if (this.deliverOrderTable[i].productId == null || this.deliverOrderTable[i].productId === '') {
          this.msgInfo('请选择商品，不允许审核通过')
          return false
        }
        if ( this.deliverOrderTable[i].deliveryQty && this.deliverOrderTable[i].deliveryQty ==0) {
          this.msgInfo('本次送货数量不能为0！')
          return false
        }
        if (this.deliverOrderTable[i].purchaseQuantity <  this.deliverOrderTable[i].deliveryQty ) {
          this.msgInfo('本次送货数量不能大于采购数')
          return false
        }
      }
      this.approveStatus = 1
      this.id = this.form.id
      let params = {
        id: this.deliverOrderForm.id,
        approveStatus: this.approveStatus,
        rejectReason: this.deliverOrderForm.rejectReason
      }
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      approvePurchaseDeliveryOrder(params).then(response => {
        loading.close()
        this.msgSuccess('审核成功')
        this.purchaseOrderDeliverOpen = false
        this.getList()
      }).catch(() => {
        loading.close()
      })
    },
    //拒绝
    rejectForm() {
      if (this.deliverOrderForm.rejectTextarea === undefined || !this.deliverOrderForm.rejectTextarea.trim()) {
        this.msgError('拒绝理由不能为空')
        return
      }
      this.deliverOrderForm.rejectReason = this.deliverOrderForm.rejectTextarea
      this.id = this.form.id
      this.approveStatus = 2
      let params = {
        id: this.deliverOrderForm.id,
        approveStatus: this.approveStatus,
        rejectReason: this.deliverOrderForm.rejectReason
      }
      approvePurchaseDeliveryOrder(params).then(response => {
        this.msgSuccess('拒绝成功')
        this.purchaseOrderDeliverOpen = false
        this.rejectVisible = false
        this.getList()
      })
        .catch(err => {
          this.$message.error(err.message)
        })
    },
    test(val) {
      this.deliverOrderTable.forEach(item=>{
      })

    },
    reSetListQueryForm() {
      this.listQueryForm={
        pageNum:1,
        pageSize:5,
        id:null,
        title:null,
        warehouseType:null
      }
      this.getPurchaseOrderList()
},
    handleSelectPurchaseOrder() {
      //this.formType = 'create'
      this.open= true
      //获取采购单列表
      this.getPurchaseOrderList()
    },
    handleAdd() {

    },
    getPurchaseOrderList() {
      this.loading=true
      //选择已审核过并且未完成送货的采购单
      this.listQueryForm.queryType = 1
      listOrder(this.listQueryForm).then(response=>{
        let tmpList = response.rows
        tmpList.map(item=>{
         item.createBy =  item.creator
          item.approveBy =  item.approve
        })
        this.purchaseOrderList = response.rows
        this.purchaseOrderTotal = response.total
        this.loading= false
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
    getWarehouseName(value) {
      let wLen = this.warehouseTypeOptions.length
      if (wLen != null && wLen > 0) {
        for (let item of this.warehouseTypeOptions) {
          if (value == item.dictValue) {
            return item.dictLabel
          }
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
          this.supplierOptions.push({id: supplier.id, code: supplier.code, name: supplier.name})
          if (supplier.status === 1) {
            this.enableSupplierOptions.push({id: supplier.id, code: supplier.code, name: supplier.name})
          }
        }
      })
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
    //单位字典翻译
    unitFormat(row, column) {
      if (row.unitId) {
        //显示单位
        for (let n = 0; n < this.untilList.length; n++) {
          if (this.untilList[n].id === parseInt(row.unitId)) {
            return this.untilList[n].name
          }
        }
      }
      return ''
    },
    getList() {
      this.loading = true
      this.addDateRange(this.createTimeRange, this.approveTimeRange, this.completeTimeRange)
      findList(this.queryParams).then(response=>{
        this.tableData = response.rows
        this.total = response.total
        this.loading = false
      })

    },
    //修改
    handleUpdate(row) {
      let id = row.id
      if (this.$refs.Attachment) {
        this.$refs.Attachment.clearFiles()
      }
      getPurchaseDeliveryOrderDetail(id).then( response=>{
        this.deliverOrderForm = response.data
        this.deliverOrderTable = response.data.erpPurchaseOrderDeliveryDetailList
        this.deliverOrderForm.action = 'update'
        this.deliveryTitle = '修改【采购送货单】'

        if(this.deliverOrderForm.attachmentPath && this.deliverOrderForm.attachmentPath != '') {
          let exten = this.getFileExtension(this.deliverOrderForm.attachmentPath)
          this.downFile =  this.deliverOrderForm.id + '.' + exten;
          this.downFlag = true
        }
      })
      this.purchaseOrderDeliverOpen = true

    },

    getFileExtension(file) {
      let index = file.lastIndexOf('.');
      let exten = file.substr(index + 1);
      return exten;
    },
    handleHidden() {
      this.file = null
      this.downFlag = false
      this.deliverOrderForm.attachmentPath = null

    },
    handleApprove(row) {
      let id = row.id
      getPurchaseDeliveryOrderDetail(id).then( response=>{
        this.deliverOrderForm = response.data
        this.deliverOrderTable = response.data.erpPurchaseOrderDeliveryDetailList
        this.deliverOrderForm.action = 'approve'
        this.deliveryTitle = '审核【采购送货单】'
      })
      this.purchaseOrderDeliverOpen = true
    },
    handleCancel(row) {
      const ids = row.id || ids
      this.$confirm('是否确认取消采购送货单编号为' + ids + '的数据项？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function () {
        return cancelDeliver(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('取消成功')
      })
    },
    handleView(row) {
      let id = row.id
      getPurchaseDeliveryOrderDetail(id).then( response=>{
        this.deliverOrderForm = response.data
        this.deliverOrderTable = response.data.erpPurchaseOrderDeliveryDetailList
        this.deliverOrderForm.action = 'view'
        this.deliveryTitle = '查看【采购送货单】'

      })
      this.purchaseOrderDeliverOpen = true
    },
    handleDelete(row) {
      const id = row.id
      this.$confirm('是否确认删除【采购单】编号为"' + id + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function () {
        return deletePurchaseDeliveryOrderById(id)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })


      /*deletePurchaseDeliveryOrderById(row.id).then(response=>{

      })*/

    },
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
    getSupplier(id){
      if (this.supplierOptions) {
        let len = this.supplierOptions.length
        for (let i = 0; i < len; i++) {
          if (this.supplierOptions[i].id == id) {
            return this.supplierOptions[i].name
          }
        }
        return id
      }
      return ''
    },
    // 状态字典翻译
    statusFormat(row, column) {
      for (const o of PurchaseOrderStatus) {
        if (o.code === row.status) {
          return o.name
        }
      }
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    selectPurchaseOrder(row) {
      //送货单
      this.purchaseOrderDeliverOpen = true
      this.$nextTick(()=>{
        this.$refs.deliverOrderForm.resetFields()
      })
      this.deliverOrderTable = []
      const id = row.id
      let that = this
      getOrder(id).then(response => {
        let item = response.data
        that.deliverOrderForm.purchaseOrderId = item.id
        that.deliverOrderForm.supplierId = item.supplierId

        that.deliverOrderForm.purchaseRate = response.data.exchangeRate
        let qty = 0
        item.purchaseOrderDetailList.map(item=>{
          item.packingQty = item.packingQty == null ? 1 : item.packingQty
          item.deliveryQty = qty
         item.completeQty =  0
          item.deliveryQty = 0
        })
        that.deliverOrderTable = item.purchaseOrderDetailList
        that.deliverOrderForm.action = 'create'
        that.deliveryTitle = '创建【采购送货单】'
      })

    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        supplierId: null,
        purchaseOrderSn: null,
        creator: null,
        approve: null,
        approveTime: null,
        createTime: null,
        status: 0,
        rejectReason: null,
        remark: null,
        completeTime: null,
        createBeginTime: null,
        createEndTime: null,
        approveBeginTime: null,
        approveEndTime: null,
        completeBeginTime: null,
        completeEndTime: null,
        originalSupplier: null,
        currency: null,
        exchangeRate: null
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
      this.queryParams={
        pageNum:1,
        pageSize: 10,
       id:null,
        purchaseOrderId: null,
        supplierId: null,
        status: null
      }
      this.createTimeRange = []
      this.approveTimeRange = []
      this.completeTimeRange = []
      this.getList()
    },
    cleanValue(value) {
      this.queryParams.id = value.replace(/[^\d]/g, '')
      return value.replace(/[^\d]/g, '')
    },
    handleSizeChange(val) {
      this.listQueryForm.pageNum = 1;
      this.listQueryForm.pageSize = val;
      this.getPurchaseOrderList();
    },
    handleCurrentChange(val) {
      this.listQueryForm.pageNum = val;
      this.getPurchaseOrderList();
    },
    //时间
    addDateRange(createTimeRange, approveTimeRange, completeTimeRange) {
      if (createTimeRange != null && createTimeRange !== '') {
        this.queryParams.createBeginTime = createTimeRange[0]
        this.queryParams.createEndTime = createTimeRange[1]
      }
      if (approveTimeRange != null && approveTimeRange !== '') {
        this.queryParams.approveBeginTime = approveTimeRange[0]
        this.queryParams.approveEndTime = approveTimeRange[1]
      }
      if (completeTimeRange != null && completeTimeRange !== '') {
        this.queryParams.completeBeginTime = completeTimeRange[0]
        this.queryParams.completeEndTime = completeTimeRange[1]
      }
    },

    submitForm(){
      this.$refs['deliverOrderForm'].validate(valid => {
        if (valid) {
          if (!this.deliverOrderForm.title && this.deliverOrder.title =='') {
            this.msgError('标题不能为空')
            return
          }

          if (this.deliverOrderForm.exchangeRate == 0) {
            this.msgError('本次汇率不能为0！')
            return
          }
          if (!this.deliverOrderTable.length > 0) {
            this.msgError('至少选择一种商品！')
            return
          }
          let isSave= false
          if (this.deliverOrderTable.length > 0) {
            this.deliverOrderTable.forEach(item=>{
              if (item.deliveryQty > 0) {
                isSave= true
              }
              let qty = item.purchaseQuantity - item.completeDeliveryQty
              if (item.deliveryQty>qty) {
                this.msgError('本次送货数不能大于可进货数量!')
                return
              }
            })
          }
          if (!isSave) {
            this.msgError('商品送货数量至少送一件！')
            return
          }

          this.deliverOrderForm.purchaseOrderDeliveryDetailList = this.deliverOrderTable;
          this.submitLoading = true

          let formData = new FormData()
          formData.append('purchaseOrderId', this.deliverOrderForm.purchaseOrderId)
          formData.append('purchaseRate', this.deliverOrderForm.purchaseRate)
          formData.append('supplierId', this.deliverOrderForm.supplierId)
          formData.append('exchangeRate', this.deliverOrderForm.exchangeRate)
          formData.append('title', this.deliverOrderForm.title)
          formData.append('purchaseOrderDetailListJson', JSON.stringify(this.deliverOrderTable))
          if (this.deliverOrderForm.id != null) {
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

            }else{
              if (!this.deliverOrderForm.attachmentPath || this.deliverOrderForm.attachmentPath == '') {
                this.msgError('请上传附件');
                this.submitLoading = false;
                return;
              }
              formData.append('attachmentPath', this.deliverOrderForm.attachmentPath)
            }

            formData.append('id', this.deliverOrderForm.id)
            addPurchaseDeliveryOrder(formData).then(response => {
              this.purchaseOrderDeliverOpen = false
              this.open = false
              this.msgSuccess('修改成功')
              this.getList()
              setTimeout(() => {
                this.submitLoading = false
              }, 3000)
            })
          }else{
            // 上传前文件校验
            if (!this.file) {
              this.msgError('请上传附件')
              this.submitLoading = false
              return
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
            addPurchaseDeliveryOrder(formData).then(response => {
              this.purchaseOrderDeliverOpen = false
              this.open = false
              this.msgSuccess('新增成功')
              this.getList()
              setTimeout(() => {
                this.submitLoading = false
              }, 3000)
            })
          }
        }
      })

        }


  },



}
</script>

<style scoped>
.downFile_row {
  display: flex;
  align-items: center;
  font-size: 12px;
  cursor: pointer;
  max-width: 150px;
  margin-left: 100px;
  /* background: #ccc; */
}
.downFile_row:hover {
  background: rgb(245,247,250);
}
.downFile_row i {
  font-size: 16px;
}
.downFile_row .left_file {
  flex: 1;
}
.downFile_row .left_file i {
  margin-right: 10px;
}
.downFile_row .right_control {
  text-align: center;
  padding: 0 10px;
}
</style>

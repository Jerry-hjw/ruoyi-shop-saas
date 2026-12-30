<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="100px">
      <el-form-item label="付款单编号" prop="id">
        <el-input
          v-model="queryParams.id"
          placeholder="请输入付款单编号"
          clearable
          size="small"
          @input="checkQueryNum(queryParams.id,'id')"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="采购单编号" prop="purchaseOrderId">
        <el-input
          v-model="queryParams.purchaseOrderId"
          placeholder="请输入采购单"
          clearable
          size="small"
          @input="checkQueryNum(queryParams.purchaseOrderId,'purchaseOrderId')"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="币种" prop="currency">
        <el-select v-model="queryParams.currency" placeholder="请选择转出币种" clearable size="small">
          <el-option
            v-for="dict in currencyOptions"
            :key="dict.currencyCode"
            :label="dict.currencyName"
            :value="dict.currencyCode"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="计划编号" prop="paymentPlanId">
        <el-input
          v-model="queryParams.paymentPlanId"
          placeholder="请输入计划编号"
          clearable
          size="small"
          @input="checkQueryNum(queryParams.paymentPlanId,'paymentPlanId')"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="创建时间" prop="createTimeRange">
        <el-date-picker clearable size="small" style="width: 240px"
                        v-model="createTimeRange"
                        type="daterange"
                        value-format="yyyy-MM-dd"
                        range-separator="-"
                        start-placeholder="开始日期"
                        end-placeholder="结束日期"
                        placeholder="选择审批时间 ">
        </el-date-picker>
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
          v-hasPermi="['erp:purchasePaymentApply:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['erp:purchasePaymentApply:export']"
        >导出
        </el-button>
      </el-col>
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="purchasePaymentApplyList" @selection-change="handleSelectionChange">
<!--      <el-table-column type="selection" width="55" align="center" />-->
      <el-table-column label="付款编号" align="center" prop="id" />
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat" />
      <el-table-column label="采购单编号" align="center" prop="purchaseOrderId"  />
      <el-table-column label="付款计划编号" align="center" prop="paymentPlanId"  />
      <el-table-column prop="orderType" label="采购单类型" align="center" width="120" :formatter="orderTypeFormat" />
      <el-table-column label="付款账号名称" align="center" prop="capitalPoolName" width="200" />
      <el-table-column label="币种" align="center" prop="currency" :formatter="currencyFormat" />
      <el-table-column label="本次付款金额" align="center" prop="payAmount"  >
        <template slot-scope="scope">
          <span>{{formatAmount(scope.row.payAmount)}}</span>
        </template>
      </el-table-column>
      <el-table-column label="手续费" align="center" prop="fee"  >
        <template slot-scope="scope">
          <span>{{formatAmount(scope.row.fee)}}</span>
        </template>
      </el-table-column>
      <el-table-column :label="`${currencyName}金额`" align="center" prop="amountHkd"  >
        <template slot-scope="scope">
          <span>{{formatAmount(scope.row.amountHkd)}}</span>
        </template>
      </el-table-column>
      <el-table-column :label="`基于${defaultCurrency}汇率`" align="center" prop="exchangeRate"  :formatter="rateFormat"/>
      <el-table-column label="申请人" align="center" prop="creatorName"  />
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="200" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-show="scope.row.status < 2"
            @click="handleUpdate(scope.row,'edit')"
            v-hasPermi="['erp:purchasePaymentApply:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-show="scope.row.status == 1"
            @click="handleUpdate(scope.row,'approve')"
            v-hasPermi="['erp:purchasePaymentApply:approve']"
          >审批</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-show="scope.row.status  == 2"
            @click="handleUpdate(scope.row,'upload')"
            v-hasPermi="['erp:purchasePaymentApply:upload']"
          >上传凭证</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            v-show="scope.row.status  == 3"
            @click="handleUpdate(scope.row,'audit')"
            v-hasPermi="['erp:purchasePaymentApply:auditor']"
          >复核</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleUpdate(scope.row,'view')"
            v-hasPermi="['erp:purchasePaymentApply:view']"
          >查看</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-show="scope.row.status  <2"
            v-hasPermi="['erp:purchasePaymentApply:remove']"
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

    <!-- 添加或修改采购支付管理对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="870px" append-to-body class="formDialog">
      <el-form ref="form" :model="form" :rules="rules" label-width="130px"  class="inline_form colorForm">
        <el-row>
          <el-col :span="12">
            <el-form-item label="采购单" prop="purchaseOrderId">
              <div class="colorBox">{{form.purchaseOrderId}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="付款计划编号" prop="paymentPlanId">
              <div class="colorBox">{{form.paymentPlanId}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="计划付款金额" prop="planAmount">
              <div class="colorBox">{{priceFormat(form.planAmount)}}&nbsp;&nbsp;{{form.currency}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="待付款金额" prop="unPayAmount">
              <div class="colorBox">{{priceFormat(form.unPayAmount)}}&nbsp;&nbsp;{{form.currency}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="付款账号名称" prop="capitalPoolId">
              <el-select v-model="form.capitalPoolId"
                         filterable
                         @change="handleSelect"
                         placeholder="请选择账号">
                <el-option
                  v-for="item in planAccountOptions"
                  :key="item.id"
                  :label="item.accountName"
                  :value="item.id">
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="可用余额" prop="balance">
              <div class="colorBox">{{priceFormat(form.balance)}}&nbsp;&nbsp;{{form.currency}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="本次付款金额" prop="payAmount">
          <el-input v-model="form.payAmount"
                    @input="checkInput(form.payAmount,'payAmount')"
                    placeholder="请输入本次付款金额" style="width: 200px">
            <template slot="append">{{form.currency}}</template>
          </el-input>
        </el-form-item>

        <el-row>
          <el-col :span="20">
            <el-form-item label="备注" prop="remark" >
              <el-input v-model="form.remark" type="textarea" style="width: 550px"
                        placeholder="请输入内容" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="申请人" prop="creatorName" v-if="form.creatorName !=null">
              <div class="colorBox">{{form.creatorName}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="创建时间 " prop="createTime" class="flexEnd" v-if="form.createTime !=null">
              <div class="colorBox">{{parseTime(form.createTime, '{y}-{m}-{d} {h}:{i}:{s}')}}</div>
            </el-form-item>
          </el-col>
        </el-row>

      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>
        <el-button @click="cancel">关 闭</el-button>
      </div>
    </el-dialog>


    <el-dialog :title="title" :visible.sync="auditVisible" width="870px" append-to-body class="formDialog">
      <el-form ref="form" :model="form" :rules="formType == 'upload' ? rules2 : {}"  label-width="130px" class="inline_form colorForm">
        <el-row>
          <el-col :span="12">
            <el-form-item label="采购单" prop="purchaseOrderId">
              <div class="colorBox">{{form.purchaseOrderId}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="付款计划编号" prop="paymentPlanId">
              <div class="colorBox">{{form.paymentPlanId}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="计划付款金额" prop="planAmount">
              <div class="colorBox">{{priceFormat(form.planAmount)}}&nbsp;&nbsp;{{form.currency}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="待付款金额" prop="unPayAmount">
              <div class="colorBox">{{priceFormat(form.unPayAmount )}}&nbsp;&nbsp;{{form.currency}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="付款账号名称" prop="capitalPoolName">
              <div class="colorBox">{{form.capitalPoolName}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="可用余额" prop="balance">
              <div class="colorBox">{{ priceFormat(form.balance)}}&nbsp;&nbsp;{{form.currency}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="本次付款金额" prop="payAmount">
              <div class="colorBox">{{ priceFormat(form.payAmount)}}&nbsp;&nbsp;{{form.currency}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="form.status>=2">
            <el-form-item label="手续费" prop="fee" >
              <div v-if="formType == 'upload'">
                <el-input v-model="form.fee"
                          @input="checkInput(form.fee,'fee')"
                          placeholder="请输入手续费" style="width: 200px;" >
                  <template slot="append">{{form.currency}}</template>
                </el-input>
              </div>
              <div class="colorBox" v-else>
                {{ priceFormat(form.fee)}}&nbsp;&nbsp;{{form.currency}}
              </div>
            </el-form-item>

          </el-col>
        </el-row>

        <el-form-item label="合计付款金额" prop="sumPrice" v-if="form.status == 3 || form.status == 4" >
          <div class="colorBox">{{priceFormat(form.payAmount+form.fee)}} &nbsp;&nbsp;{{form.currency}}</div>
        </el-form-item>


        <el-form-item label="附件" prop="" v-show="form.payCertificate" v-hasPermi="['erp:purchasePaymentApply:download']">
          <el-button type="primary" size="small" icon="el-icon-download" @click="downloadFile(form)">查看附件</el-button>
        </el-form-item>

        <el-form-item label="附件" prop="payCertificate" v-show="formType == 'upload'" v-hasPermi="['erp:purchasePaymentApply:upload']">
          <div class="upload_box">
            <el-upload
              ref="Attachment"
              class="upload-demo"
              action="#"
              :on-remove="handleRemove"
              :on-change="uploadOnChange"
              :before-remove="beforeRemove"
              :limit="1"
              :on-exceed="handleExceed"
              :file-list="fileList"
              :auto-upload="false"
            >
              <el-button slot="trigger" size="small" type="primary" icon="el-icon-upload">上传凭证</el-button>
            </el-upload>
            <span class="only_text">(只能上传 JPG,JPEG,PNG 或 PDF 后缀的文件)</span>
          </div>
        </el-form-item>


        <el-form-item label="拒绝原因" prop="rejectReason" v-if=" form.status == 5 ">
          <div class="colorBox remark">{{ form.rejectReason }}</div>
        </el-form-item>

        <el-row>
          <el-form-item label="备注" prop="remark" >
            <div class="colorBox remark">{{ form.remark }}</div>
          </el-form-item>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="申请人" prop="creatorName" v-if="form.creatorName !=null">
              <div class="colorBox">{{form.creatorName}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="创建时间 " prop="createTime" class="flexEnd" v-if="form.createTime !=null">
              <div class="colorBox">{{parseTime(form.createTime, '{y}-{m}-{d} {h}:{i}:{s}')}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="审批人" prop="approveName" v-if="form.approveName !=null">
              <div class="colorBox">{{form.approveName}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="审批时间 " prop="approveTime" class="flexEnd" v-if="form.approveTime !=null">
              <div class="colorBox">{{parseTime(form.approveTime, '{y}-{m}-{d} {h}:{i}:{s}')}}</div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="执行人" prop="audit" v-if="form.payerName !=null">
              <div class="colorBox">{{form.payerName}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="执行时间 " prop="paymentTime" class="flexEnd" v-if="form.paymentTime !=null">
              <div class="colorBox">{{parseTime(form.paymentTime, '{y}-{m}-{d} {h}:{i}:{s}')}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="复核人" prop="audit" v-if="form.auditorName !=null">
              <div class="colorBox">{{form.auditorName}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="复核时间 " prop="auditTime" class="flexEnd" v-if="form.auditTime !=null">
              <div class="colorBox">{{parseTime(form.auditTime, '{y}-{m}-{d} {h}:{i}:{s}')}}</div>
            </el-form-item>
          </el-col>
      </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <template v-if="formType != 'view'">
          <el-button type="primary" @click="uploadPic" v-preventReClick v-show="formType === 'upload' " v-hasPermi="['erp:purchasePaymentApply:upload']">付 款</el-button>
          <el-button type="danger" @click="doCancel" v-preventReClick v-show="form.status == 2 || form.status == 3" v-hasPermi="['erp:purchasePaymentApply:cancel']">中 止</el-button>
          <el-button type="primary" @click="finish" v-preventReClick v-show="formType === 'audit' " v-hasPermi="['erp:purchasePaymentApply:auditor']">复 核 完 成</el-button>
          <el-button type="danger" @click="rejectVisible = true" v-preventReClick v-show="formType === 'approve' " v-hasPermi="['erp:purchasePaymentApply:approve']">拒 绝</el-button>
          <el-button type="primary" @click="storageForm" v-preventReClick v-show="formType === 'approve'" v-hasPermi="['erp:purchasePaymentApply:approve']">审 批 通 过</el-button>
        </template>
        <el-button @click="cancel">关 闭</el-button>
      </div>
    </el-dialog>

    <!-- 拒绝对话框 -->
    <el-dialog title="填写拒绝理由" :visible.sync="rejectVisible" append-to-body width="500px">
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
    <el-dialog title="查看附件" :visible.sync="imgVisible" width="600px" class="visibleImg" append-to-body>
      <el-image :src="imgSrc" style="height: 400px;width: 400px">
        <div slot="error" class="image-slot">
          <img style="height: 400px;width: 400px" :src="defaultImageUrl">
        </div>
      </el-image>
    </el-dialog>
    <queryPurchasePlan v-if="queryPurchasePlanVisible" @setPurchasePlan="setPurchasePlan" ></queryPurchasePlan>
  </div>
</template>

<script>
import {
  addPurchasePaymentApply,
  delPurchasePaymentApply,
  doApprove,
  doAuditor,
  doCancel,
  doUpload, exportPurchasePaymentApply,
  getPurchasePaymentApply,
  listPurchasePaymentApply,
  updatePurchasePaymentApply
} from "@/api/erp/purchasePaymentApply";
import {getCurrencies} from "@/api/tx/currency";
import {getPool, listPool} from "@/api/erp/capitalPool";
import {listOrder} from "@/api/erp/purchaseOrder";
import {getPlanListByPurchaseId} from "@/api/erp/paymentPlan";
import {getBalanceById, priceFormat, toFixeds} from "@/utils/amount";
import {purchasePaymentApplyStatusOptions} from "@/enums/erp/ErpPurchasePaymentApplyEnums";
import defaultIcon from "@/assets/default_images/load_failure.jpg";
import PurchaseOrderAndPlanComponent from "@/views/erp/components/PurchaseOrderAndPlanComponent"
import {PurchaseOrderTypeEnum} from "@/enums/erp/PurchaseOrderTypeEnum";

export default {
  name: "PurchasePaymentApply",
  components: {
    'queryPurchasePlan':PurchaseOrderAndPlanComponent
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
      // 采购支付管理表格数据
      purchasePaymentApplyList: [],
      paymentPlanOptions:[],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      rejectVisible: false,
      auditVisible: false,
      imgVisible: false,
      queryPurchasePlanVisible:false,
      imgSrc: null,
      fileList: [],
      file: null,
      defaultImageUrl: defaultIcon,
      purchaseIdOptions:[],
      defaultCurrency: process.env.VUE_APP_BASE_CURRENCY,
      currencyName: process.env.VUE_APP_BASE_CURRENCY,
      // 币种字典
      currencyOptions: [],
      // 状态，0待提交，1待审批，2待付款，3已付款 ，4已中止字典
      statusOptions: purchasePaymentApplyStatusOptions,
      accountOptions:[],
      planAccountOptions:[],
      createTimeRange:[],
      orderTypeOptions: PurchaseOrderTypeEnum,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        purchaseOrderId: null,
        currency: null,
        paymentPlanId: null,
        status: null,
        createTime: null,
        approver: null,
        approveTime: null,
        capitalPoolId: null,
        paymentTime: null,
        payer: null,
        payCertificate: null,
        auditTime: null,
        auditor: null,
        exchangeRate: null,
        amountHkd: null,
        rejectReason: null,
        createTimeBegin: null,
        createTimeEnd :null
      },
      // 表单参数
      form: {},
      formType:'',
      // 表单校验
      rules: {
        purchaseOrderId: [
          { required: true, message: "采购单编号不能为空", trigger: "blur" }
        ],
        paymentPlanId:[
          { required: true, message: "付款计划编号", trigger: "blur" }
        ],
        payAmount: [
          { required: true, message: "本次付款金额不能为空", trigger: "blur" },
          { validator: (rule, value, callback) => {
            console.log('value1',typeof value,value)
              console.log('value2',typeof this.form.unPayAmount,this.form.unPayAmount)
              if(!value || value ==0) {
                callback(new Error("本次付款金额不能为0"))
              }else if (value > this.form.unPayAmount){
                callback(new Error("本次付款金额不能大于待付款金额"))
              }else{
                callback();
              }
            }, trigger: "blur"}
        ],
        capitalPoolId: [
          { required: true, message: "付款账号不能为空", trigger: "blur" }
        ],
      },
      rules2:{
        fee: [
          { required: true, message: "手续费不能为空", trigger: "blur" },
        ],
      },

    };
  },
  created() {
    this.getCurrencyOptions()
    this.getList();
    this.getPoolOptions()
  },
  methods: {
    orderTypeFormat(row, column) {
      let values = this.orderTypeOptions.length
      if (row.orderType != null) {
        for (let i = 0; i < values; i++) {
          if (this.orderTypeOptions[i].code === row.orderType) {
            return this.orderTypeOptions[i].name
          }
        }
      }
    },
    /** 查询采购支付管理列表 */
    getList() {
      this.loading = true;
      this.addRange()
      listPurchasePaymentApply(this.queryParams).then(response => {
        this.purchasePaymentApplyList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    setPurchasePlan(data) {
      this.queryPurchasePlanVisible = false
      this.reset()
      if (data) {
        this.form.purchaseOrderId = data.purchaseOrderId;
        this.form.paymentPlanId = data.paymentPlanId
        this.form.currency = data.currency
        this.form.planAmount = data.planAmount
        this.form.orderType = data.orderType
        this.form.unPayAmount = Number(data.unPayAmount)
        this.planAccountOptions = this.accountOptions.filter(item=>item.currency===data.currency);
        this.open=true
        this.title='添加采购支付'
      }
    },


    // 币种字典翻译
    currencyFormat(row, column) {
      if(row.currency != null) {
        for (const option of this.currencyOptions) {
          if(row.currency === option.currencyCode) {
            return option.currencyName
          }
        }
      }
    },
    rateFormat(row,column) {
      return this.toFixeds(row[column.property], 6)
    },

    formatAmount(num) {
      if (num > 0) {
        num = String(num).split(".");
        let znum = (num[0] || 0).toString(), result = '';
        while (znum.length > 3) {
          result = ',' + znum.slice(-3) + result;
          znum = znum.slice(0, znum.length - 3);
        }
        if (znum) {
          result = znum + result;
        }

        let fnum = num[1]
        if (fnum) {
          if (fnum.length == 1) {
            fnum = fnum + "0";
          }
        } else {
          fnum = '00';
        }
        return result + '.' + fnum
      }
      return ''
    },
    // 状态，0待提交，1待审批，2待付款，3已付款 ，4已中止字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    //获取币别
    getCurrencyOptions() {
      getCurrencies().then(response => {
        this.currencyOptions = response.data
        console.log('res',response)
      })
    },
    getPoolOptions() {
      this.accountOptions= []
      listPool().then(res=>{
        this.accountOptions = res.rows.map(item=>{
          let obj={}
          obj.id = item.id
          obj.accountName = item.accountName
          obj.currency = item.currency
          return obj;
        })
        this.planAccountOptions = this.accountOptions
      })
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.auditVisible = false
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        purchaseOrderId: null,
        payAmount: null,
        currency: null,
        paymentPlanId: null,
        creator: null,
        balance:0,
        status: 0,
        remark: null,
        createTime: null,
        approver: null,
        approveTime: null,
        capitalPoolId: null,
        paymentTime: null,
        payer: null,
        payCertificate: null,
        auditTime: null,
        auditor: null,
        exchangeRate: null,
        amountHkd: null,
        rejectReason: null
      };
      this.resetForm("form")
    },
    resetForm(formName) {
      this.file = null
      this.fileList = []
      if(this.$refs[formName] !== undefined) {
        this.$refs[formName].resetFields();
      }
    },
    checkQueryNum(value, column) {
      value = value.replace(/[^\d]/g,'')
      return this.queryParams[column] = value
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.resetRange()
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },

    handleSelect(item) {
      getBalanceById(item,this.form)
    },
    addRange() {
      if (this.createTimeRange != null && this.createTimeRange !== '' && this.createTimeRange.length > 0) {
        this.queryParams.createTimeBegin = this.createTimeRange[0];
        this.queryParams.createTimeEnd = this.createTimeRange[1];
      }
    },
    resetRange() {
      this.createTimeRange = []
      this.queryParams.createTimeBegin = null;
      this.queryParams.createTimeEnd = null;
    },
    checkInput(value, column) {
      this.form[column] = value.replace(/[^\d.]/g, ''); //除数字 与 . 外不能输入
      this.form[column] = value.match(/^\d*(\.?\d{0,2})/g)[0] //限制两位小数
    },
    /** 新增按钮操作 */
    handleAdd(){
      this.queryPurchasePlanVisible = true
    },

    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有采购付款单数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return exportPurchasePaymentApply(queryParams);
      }).then(response => {
        this.download(response.msg);
      })
    },

    bankChange(value) {
      if (value) {
        const obj = this.paymentPlanOptions.filter(item=> item.id ==value )[0]
        this.planAccountOptions = this.accountOptions.filter(item=>item.currency===obj.currency);
      }else{
        this.planAccountOptions= this.accountOptions
      }
      console.log('planAccountOptions', this.planAccountOptions)
    },

    /** 修改按钮操作 */
    handleUpdate(row ,action) {
      this.reset();
      const id = row.id || this.ids
      this.formType = action

      getPurchasePaymentApply(id).then(response => {
        this.form = response.data;
        if(action != 'edit') {
          this.auditVisible = true
        }else{
          this.open = true;
        }
        if (action == 'edit') {
          this.title = "修改采购支付";
          this.planAccountOptions = this.accountOptions.filter(item=>item.currency===this.form.currency);
        }else if (action == 'approve'){
          this.title = "审批采购支付";
        }else if (action == 'upload'){
          this.title = "上传凭证";
          this.form.exchangeAmountTo = this.form.planExchangeAmountTo
        }else if (action == 'audit'){
          this.title = "复核采购支付";
        }else if (action == 'view'){
          this.title = "查看采购支付";
        }
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.payAmount > this.form.unPayAmount) {
            this.msgError("本次付款金额大于待付款金额，请检查是否存在处理中的付款单！");
            return;
          }

          if (this.form.payAmount > this.form.balance || this.form.balance<=0) {
            this.msgError("账户可用余额不足，请重新选择账号！");
            return;
          }

          let data = {
            purchaseOrderId : this.form.purchaseOrderId,
            paymentPlanId : this.form.paymentPlanId,
            capitalPoolId : this.form.capitalPoolId,
            payAmount : this.form.payAmount,
            currency : this.form.currency,
            remark : this.form.remark,
            orderType : this.form.orderType,
          };
          if (this.form.id != null) {
            data.id = this.form.id
            updatePurchasePaymentApply(data).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addPurchasePaymentApply(data).then(response => {
              this.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    uploadPic() {
      let formData = new FormData();
      formData.append("id",this.form.id)
      formData.append("fee",this.form.fee)
      // 上传前文件校验
      if (!this.file) {
        this.msgError('请上传凭证');
        return;
      }else{
        if (this.file.size > this.fileMaxSize * 1024 * 1024) {
          this.msgError('上传文件不能大于' + this.fileMaxSize + 'M')
          /*  this.submitLoading = false*/
          return
        }
        if (this.file.raw.type !== 'image/jpeg' && this.file.raw.type !== 'image/jpg' && this.file.raw.type !== 'image/png'
          && this.file.raw.type !== 'image/gif' && this.file.raw.type !== 'application/pdf') {
          this.msgError('只能上传 JPG，PNG 或 PDF 后缀的文件')
          /*this.submitLoading = false*/
          return
        }
        formData.append('file', this.file.raw);
      }
      if(this.form.fee == 0) {
        this.$confirm('本次付款手续费0，是否确认付款？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(()=>{
          doUpload(formData).then(res=>{
            this.auditVisible = false
            this.msgSuccess('上传成功')
            this.getList()
          })
        })
      }else{
        doUpload(formData).then(res=>{
          this.auditVisible = false
          this.msgSuccess('上传成功')
          this.getList()
        })
      }

    },
    downloadFile(form) {
        const type =  form.payCertificate.split(".")[1]

      if (type == "pdf") {
        const id = form.id;
        window.location.href = process.env.VUE_APP_BASE_API + '/erp/purchasePaymentApply/downloadCertificate?id=' + id
      }else{
        this.imgVisible = true
        this.imgSrc = process.env.VUE_APP_BASE_API+form.payCertificate
      }


      /*this.$confirm('是否确认下载附件', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function () {

      })*/
    },
    doCancel() {
      const data = {
        id:this.form.id
      }
      doCancel(data).then(res=>{
        this.msgSuccess('中止成功')
        this.auditVisible=false
        this.getList()
      })
    },
    finish() {
      const data = {
        id:this.form.id
      }
      doAuditor(data).then(res=>{
        this.msgSuccess('复核成功')
        this.auditVisible=false
        this.getList()
      })
    },

    //批准
    storageForm() {
      if (this.form.payAmount > this.form.unPayAmount) {
        this.msgError("本次付款金额大于待付款金额，请检查是否存在处理中的付款单！");
        return;
      }

      let data = {
        id: this.form.id,

        approveStatus: 1
      }

      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      doApprove(data).then(response=>{
        loading.close()
        this.msgSuccess('审核成功')
        this.auditVisible = false
        this.getList()
      }).catch(() => {
        loading.close()
      })

    },

    rejectForm() {
      if (this.form.rejectTextarea === undefined || !this.form.rejectTextarea.trim()) {
        this.msgError('拒绝理由不能为空')
        return
      }
      this.form.rejectReason = this.form.rejectTextarea
      let data = {
        id: this.form.id,
        approveStatus: 2,
        rejectReason: this.form.rejectReason
      }
      doApprove(data).then(response => {
        this.msgSuccess('拒绝成功')
        this.auditVisible = false
        this.rejectVisible = false
        this.getList()
      })
    },


    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm('是否确认删除采购支付编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delPurchasePaymentApply(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    priceFormat(val) {
      return priceFormat(val)
    },
    // 强制保留几位小数，不足补0 (如果直接用toFixed方法无效)
    toFixeds(val, pre) {
      return toFixeds(val, 6)
    },
    /* 上传附件相关 */
    handleExceed(files, fileList) {
      this.$message.warning(`只能上传一个文件`)
    },
    async uploadOnChange(file) {
      this.file = file
    },
    beforeRemove(file, fileList) {
      return this.$confirm(`是否确定移除 ${file.name}`)
    },
    handleRemove(file, fileList) {
      this.file = null
    },
  }
};
</script>


<style scoped lang="scss">
.my-autocomplete {
  li {
    line-height: normal;
    padding: 7px;
    .name {
      text-overflow: ellipsis;
      overflow: hidden;
    }
    .addr {
      font-size: 12px;
      color: #b4b4b4;
    }

    .highlighted .addr {
      color: #ddd;
    }
  }
}

.visibleImg {
  ::v-deep .el-dialog__body{
    text-align: center!important;
  }
}

.customize_input {
  ::v-deep .el-input{
    // width: 160px!important;
    .el-input__inner {
      width: 160px;

    }
    .el-input-group__append {
      padding: 0 5px!important;
    }
  }
}

.colorBox.remark {
  width: 650px;
  min-height: 60px;
}
::v-deep .flexEnd {
  display: flex;
  justify-content: flex-end;
  .el-form-item__content {
    margin-left: 0!important;
  }
}

.colorBox.exchangeAmountFrom {
  width: 235px;
}
.planExchangeRate {
  .colorBox {
    border: none !important;
    border-radius: 6px!important;
  }
  .prepend,.append{
    background: #f2f2f2!important;
    border: none!important;
  }
  .prepend {
    min-width: 75px;
  }
}

.formDialog .colorForm {
  padding: 10px 10px 10px 0!important;
}

.upload_box {
  display: flex;
  .upload-demo {
    ::v-deep .el-upload-list__item {
      width: fit-content!important;
      padding-right: 30px!important;

      .el-upload-list__item-name {
        width: fit-content!important;
      }
      .el-icon-close {
        opacity: 1;
      }
    }
  }
  .only_text {
    white-space: nowrap;
    position: absolute;
    left: 110px;
    height: 30px;
    font-size: 12px;
    color: red;
  }
}




</style>

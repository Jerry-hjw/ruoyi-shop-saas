<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="100px">
        <el-form-item label="转账编号" prop="fromAccountId">
          <el-input
            v-model="queryParams.id"
            placeholder="请输入转账编号"
            @input="checkInput(queryParams.id,'id')"
            clearable
            size="small"
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>
      <el-form-item label="转出账号" prop="fromAccountId">
        <el-select v-model="queryParams.fromAccountId" placeholder="请选择转出账号" clearable size="small">
          <el-option
            v-for="dict in accountOptions"
            :key="dict.id"
            :label="dict.accountName"
            :value="dict.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="转出银行" prop="fromBankId">
        <el-select v-model="queryParams.fromBankId" placeholder="请选择转出银行" clearable size="small">
          <el-option
            v-for="dict in bankOptions"
            :key="dict.id"
            :label="dict.name"
            :value="dict.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="转入账号" prop="toAccountId">
        <el-select v-model="queryParams.toAccountId" placeholder="请选择转入账号" clearable size="small">
          <el-option
            v-for="dict in accountOptions"
            :key="dict.id"
            :label="dict.accountName"
            :value="dict.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="转入银行" prop="toBankId">
        <el-select v-model="queryParams.toBankId" placeholder="请选择转出银行" clearable size="small">
          <el-option
            v-for="dict in bankOptions"
            :key="dict.id"
            :label="dict.name"
            :value="dict.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="币种" prop="currency">
        <el-select v-model="queryParams.currency" placeholder="请选择币种" clearable size="small">
          <el-option
            v-for="dict in currencyOptions"
            :key="dict.currencyCode"
            :label="dict.currencyName"
            :value="dict.currencyCode"
          />
        </el-select>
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

      <el-form-item label="申请时间 " prop="createTimeRange">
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
          v-hasPermi="['erp:capitalTransfer:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['erp:capitalDw:export']"
        >导出</el-button>
      </el-col>
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="transferList" @selection-change="handleSelectionChange">
<!--      <el-table-column type="selection" width="55" align="center" />-->
      <el-table-column label="转账编号" align="center" prop="id" width="80"/>
      <el-table-column label="转出账号名称" align="center" prop="fromAccountName"  width="150"/>
      <el-table-column label="转出银行" align="center" prop="fromBankName"  width="100"/>
      <el-table-column label="转出银行账号" align="center" prop="fromAccountNo" width="130" />
      <el-table-column label="币种" align="center" prop="currency"  :formatter="currencyFormat"/>
      <el-table-column label="转账金额" align="center" prop="tranferAmount"  />
      <el-table-column label="转入账号名称" align="center" prop="toAccountName" width="150" />
      <el-table-column label="转入银行" align="center" prop="toBankName" width="110" />
      <el-table-column label="转入银行账号" align="center" prop="toAccountNo"  width="130"/>
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat" />
      <el-table-column label="申请人" align="center" prop="creatorName" />
      <el-table-column label="申请时间 " align="center" prop="createTime" width="180">
        <template v-slot="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>

      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="200">
        <template v-slot="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-show="scope.row.status < 2"
            @click="handleUpdate(scope.row,'edit')"
            v-hasPermi="['erp:capitalTransfer:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-show="scope.row.status == 1"
            @click="handleUpdate(scope.row,'approve')"
            v-hasPermi="['erp:capitalTransfer:approve']"
          >审批</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-upload"
            v-show="scope.row.status  == 2"
            @click="handleUpdate(scope.row,'upload')"
            v-hasPermi="['erp:capitalTransfer:upload']"
          >上传凭证</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-show="scope.row.status == 3"
            @click="handleUpdate(scope.row ,'audit')"
            v-hasPermi="['erp:capitalTransfer:auditor']"
          >复核</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            v-hasPermi="['erp:capitalTransfer:view']"
            @click="handleUpdate(scope.row,'view')"
          >查看</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['erp:capitalTransfer:remove']"
            v-show="scope.row.status<2"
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

    <!-- 添加或修改资金池：转账对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="700px" append-to-body class="formDialog" @closed="cancel">
      <!-- 新增、修改 -->
      <el-form ref="form" :model="form" :rules="rules" label-width="120px" class="inline_form colorForm">
        <el-row ref="row1" class="row1">
          <el-col :span="12">
            <el-form-item label="转出账号名称" prop="fromAccountName">
                <el-select v-model="form.fromAccountName"
                filterable
                @change="handleSelect1"
                placeholder="请选择转出账号">
                  <el-option v-for="item in accountOptions"
                  :key="item.id"
                  :label="item.accountName"
                  :value="item.id"
                  />
                </el-select>

            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="转出账号可用余额" prop="fromBalance" label-width="150px">
              <div class="colorBox">{{ priceFormatter(form.fromBalance)}}</div>
            </el-form-item>
          </el-col>
        </el-row>
        <!-- 转换箭头 -->
        <!-- <el-row>
          <el-col :span="3" :offset="4" style="padding: 5px 0;">
            <el-button type="default" size="small" icon="el-icon-sort" @click="changePosition"
            style="position:absolute;z-index:10;transform:translateY(-25px);padding: 2px 3px;font-size: 18px;"></el-button>
          </el-col>
        </el-row> -->

        <el-row ref="row2" class="row2">
          <el-col :span="12">
            <el-form-item label="转入账号名称" prop="toAccountName">
                <el-select v-model="form.toAccountName"
                filterable
                @change="handleSelect2"
                :disabled="!form.fromAccountName"
                no-match-text=""
                placeholder="请选择转入账号">
                  <el-option v-for="item in toAccountOptions"
                  :key="item.id"
                  :label="item.accountName"
                  :value="item.id"
                  />
                  <span slot="empty"></span>
                </el-select>

            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="转入账号可用余额" prop="toBalance" label-width="150px">
              <div class="colorBox">{{ priceFormatter(form.toBalance)}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="币种" prop="currency">
          <div class="colorBox">{{ currencyFormat(form) }}</div>
        </el-form-item>
        <el-form-item label="转帐金额" prop="tranferAmount">
          <el-input v-model="form.tranferAmount" @input="cleanValue" placeholder="请输入转帐金额"/>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
            <el-input v-model="form.remark" type="textarea" style="width: 500px;"
              :autosize="{ minRows: 4, maxRows: 6}"
                       placeholder="请输入内容" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick >提 交</el-button>
        <el-button @click="cancel">关 闭</el-button>
      </div>
    </el-dialog>

    <!-- 审批、复核、查看 -->
    <el-dialog :title="title" :visible.sync="auditVisible" width="700px" append-to-body class="formDialog">
      <el-form ref="form" :model="form"  label-width="120px" class="inline_form colorForm">
        <el-row>
          <el-col :span="12">
            <el-form-item label="转出账号名称" prop="fromAccountName">
              <div class="colorBox">{{form.fromAccountName}}</div>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="转出账号可用余额" prop="fromBalance" label-width="130px">
              <div class="colorBox">{{formatAmount(form.fromBalance)}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row ref="row2" class="row2">
          <el-col :span="12">
            <el-form-item label="转入账号名称" prop="toAccountName">
              <div  class="colorBox">{{ form.toAccountName }}</div>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="转入账号可用余额" prop="toBalance" label-width="130px">
              <div class="colorBox">{{formatAmount(form.toBalance)}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="币种" prop="currency">
          <div class="colorBox">{{ currencyFormat(form) }}</div>
        </el-form-item>
        <el-form-item label="转帐金额" prop="tranferAmount">

          <div  class="colorBox">{{ priceFormatter(form.tranferAmount) }}</div>

        </el-form-item>
        <el-row>
          <el-form-item label="附件" prop="" v-show="form.transferCertificate" v-hasPermi="['erp:capitalTransfer:download']">
            <el-button type="primary"  size="small" icon="el-icon-download" @click="downloadFile(form)">下载附件</el-button>
          </el-form-item>
          <el-form-item label="凭证" prop="transferCertificate"
                        v-show="formType == 'upload' "
                        v-hasPermi="['erp:capitalTransfer:upload']">
              <div class="upload_box">
                <el-upload
                  ref="Attachment"
                  class="upload-demo"
                  :headers="{ 'Authorization': token }"
                  :action="action"
                  :on-remove="uploadOnRemove"
                  :on-change="uploadOnChange"
                  :auto-upload="false"
                  :limit="1"
                  :file-list="fileList"
                  :on-exceed="handleExceed"
                >
                  <!-- <i class="el-icon-plus"></i> -->
                  <el-button slot="trigger" icon="el-icon-upload" size="small" type="primary">选取文件</el-button>
                </el-upload>
                <span class="only_text">(只能上传 JPG,JPEG,PNG 或 PDF 后缀的文件)</span>
              </div>
          </el-form-item>
        </el-row>
        <el-form-item label="备注" prop="remark">
          <div class="colorBox remark">{{ form.remark }}</div>
        </el-form-item>
        <el-row v-if="form.rejectReason">
          <el-form-item label="拒绝原因" prop="rejectReason">
          <div class="colorBox remark">{{ form.rejectReason }}</div>
        </el-form-item>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="申请人" prop="creator" v-if="form.creatorName !=null">
              <div class="colorBox">{{form.creatorName}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="申请时间 " prop="createTime" v-if="form.createTime !=null">
              <div class="colorBox">{{parseTime(form.createTime, '{y}-{m}-{d} {h}:{i}:{s}')}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="审批人" prop="approver" v-if="form.approveName !=null">
              <div class="colorBox">{{form.approveName}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="审批时间 " prop="approveTime" v-if="form.approveTime !=null">
              <div class="colorBox">{{parseTime(form.approveTime, '{y}-{m}-{d} {h}:{i}:{s}')}}</div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="执行人:" prop="executor" v-if="form.executorName" >
              <div class="colorBox">{{ form.executorName }}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="执行时间:" prop="executionTime" v-if="form.executionTime">
              <div class="colorBox">{{parseTime(form.executionTime, '{y}-{m}-{d} {h}:{i}:{s}')}}</div>
            </el-form-item>
          </el-col>
        </el-row>
        <!-- <el-row>
          <el-form-item label="复核人" prop="auditor" v-if="form.status == 4">
            <div class="colorBox">{{ peopleFormat(form,"auditor") }}</div>
          </el-form-item>
          <el-form-item label="复核时间" prop="auditTime" v-if="form.status == 4">
            <div class="colorBox">{{ parseTime(form.auditTime, '{y}-{m}-{d} {h}:{i}:{s}')}}</div>
          </el-form-item>
        </el-row>
        <el-row> -->
        <el-row>
          <el-col :span="12">
            <el-form-item label="复核人" prop="auditorName" v-if="form.auditorName !=null || form.status == 4">
              <div class="colorBox">{{ form.auditorName}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="复核时间 " prop="auditTime" v-if="form.auditTime !=null || form.status == 4">
              <div class="colorBox">{{ parseTime(form.auditTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</div>
            </el-form-item>
          </el-col>
        </el-row>
        <!-- <el-form-item label="拒绝原因" prop="rejectReason" v-if=" form.status == 5 ">
          <div v-if="formType === 'edit'">
            <el-input v-model="form.rejectReason" placeholder="请输入拒绝原因" style="width: 400px;" disabled/>
          </div>
          <div v-else>
            <div class="colorBox"> {{form.rejectReason}} </div>
          </div>
        </el-form-item> -->


      </el-form>
      <div slot="footer" class="dialog-footer">
        <template v-if="formType != 'view'">
          <el-button type="danger" @click="doCancel"  v-preventReClick v-hasPermi="['erp:capitalTransfer:cancel']" v-show="form.status == 2 || form.status == 3">中 止</el-button>
          <el-button type="primary" @click="uploadPic" v-preventReClick v-hasPermi="['erp:capitalTransfer:upload']" v-show="formType === 'upload' " >转 账</el-button>
          <el-button type="primary" @click="finish" v-preventReClick v-show="formType === 'audit' " v-hasPermi="['erp:capitalTransfer:auditor']">复 核 完 成</el-button>
          <el-button type="danger" @click="rejectVisible = true" v-preventReClick v-show="formType === 'approve' " v-hasPermi="['erp:capitalTransfer:approve']">拒 绝</el-button>
          <el-button type="primary" @click="storageForm" v-preventReClick v-show="formType === 'approve'" v-hasPermi="['erp:capitalTransfer:approve']">审 批 通 过</el-button>
        </template>
        <el-button @click="cancel">关 闭</el-button>
      </div>
    </el-dialog>

    <!-- 拒绝对话框 -->
    <el-dialog title="填写拒绝理由" :visible.sync="rejectVisible" append-to-body width="700px">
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
  </div>
</template>

<script>
import { listTransfer, getTransfer, delTransfer,doApprove, addTransfer, updateTransfer, exportTransfer,doAuditor, doUpload ,doCancel} from "@/api/erp/capitalTransfer";
import { StatusOptions } from "@/enums/erp/capitalTransferEnum";
import {getCurrencies} from '@/api/tx/currency'
import {getToken} from '@/utils/auth'
import {listUser} from '@/api/system/user'
import {listPool} from "@/api/erp/capitalPool";
import defaultIcon from "@/assets/default_images/load_failure.jpg"
import {listOptions} from "@/api/tx/txBankInfo";
import { toFixeds, priceFormat, handleSelectOne,handleSelectTwo } from "@/utils/amount"
export default {
  name: "CapitalTransfer",
  components: {
  },
  data() {
    var validateAmount = (rule, value, callback) => {
      if(value == 0) {
        callback(new Error('转账金额不能为0'));
      }else {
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
      // 资金池：转账表格数据
      transferList: [],
      // 弹出层标题
      title: "",
      formType:'',
      // 是否显示弹出层
      open: false,
      rejectVisible: false,
      auditVisible: false,
      imgVisible: false,
      imgSrc: null,
      flag: false,
      // 账号
      accountOptions:[],
      accountOp1: [],
      accountOp2: [],
      bankOptions: [],
      // 到账号字典
      toAccountOptions: [],
      // 转帐币别字典
      currencyOptions: [],
      statusOptions: StatusOptions,
      // 申请人字典
      creatorOptions: [],
      userOptions: [],
      // 上传附件
      action: '',
      uploadAction: null,
      file: null,
      fileList: [],
      defaultImageUrl: defaultIcon,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        id:null,
        fromAccountId: null,
        toAccountId: null,
        currency: null,
        fromBankId:null,
        toBankId:null,
        tranferAmount: null,
        status: null,
        creator: null,
        createTimeBegin: null,
        createTimeEnd: null,
        approver: null,
        approveTime: null,
        auditTime: null,
        approveTimeBegin: null,
        approveTimeEnd: null,
        auditTimeBegin: null,
        auditTimeEnd: null,
        rejectReason: null,
        transferCertificate: null
      },
      auditTimeRange: [],
      approveTimeRange: [],
      createTimeRange: [],
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        fromAccountId: [
          { required: true, message: "源账号不能为空", trigger: "blur" }
        ],
        fromAccountName: { required: true, type: "string", message: '转出账号名称不能为空', trigger: 'blur'},
        toAccountId: [
          { required: true, message: "到账号不能为空", trigger: "blur" }
        ],
        toAccountName: { required: true, message: '转入账号名称不能为空', trigger: 'blur'},
        rejectReason: [
          { required: true, message: "拒绝原因不能为空", trigger: "blur" }
        ],
        // currency: { required: true, message: '币别不能为空', trigger: 'blur'},
        tranferAmount: [
          { required: true, message: '转账金额不能为空', trigger: 'blur'},
          { validator: validateAmount, trigger: 'blur'}
        ],
      }
    };
  },
  created() {
    this.getCurrencyOptions()
    this.getPoolOptions()
    // 银行列表
    listOptions().then(response => {
      this.bankOptions = response.rows
    })
    this.getList();
    this.token = getToken()
    this.uploadAction = process.env.VUE_APP_BASE_API + '/erp/settle/uploadFile'

    listUser().then(response => {
      this.userOptions = response.rows
    })

  },
  methods: {
    /** 查询资金池：转账列表 */
    getList() {
      this.loading = true;
      this.addRange()
      listTransfer(this.queryParams).then(response => {
        this.transferList = response.rows;
        this.transferList.map(v => {
          v.tranferAmount = priceFormat(v.tranferAmount)
        })
        this.total = response.total;
        this.loading = false;
      });
    },
    querySearch1(queryString, cb) {
      let restaurants = this.accountOptions
      let results = queryString ? restaurants.filter(this.createFilter(queryString)) : restaurants;
      // 调用 callback 返回建议列表的数据
      cb(results);
    },
    createFilter(queryString) {
      return (restaurant) => {
        return (restaurant.accountName.toLowerCase().indexOf(queryString.toLowerCase()) === 0);
      };
    },
    async handleSelect1(code) {
      const item = this.accountOptions.filter(v => v.id == code)[0]
      handleSelectOne(code,this.form)

      this.toAccountOptions = this.accountOptions.filter(v =>
        v.currency === item.currency && v.id !== item.id)
    },
    handleIconClick1(ev) {
      this.form.fromAccountId = null
      this.form.fromAccountNo = null
      this.form.fromAccountName = null
      this.form.fromBankName = null
      this.form.currency = null
      this.toAccountOptions = this.accountOptions
    },

    querySearch2(queryString, cb) {
      let restaurants = this.toAccountOptions
      let results = queryString ? restaurants.filter(this.createFilter(queryString)) : restaurants;
      // 调用 callback 返回建议列表的数据
      cb(results);
    },


    handleSelect2(code) {
      const item = this.accountOptions.filter(v => v.id == code)[0]
      /* this.form.toAccountId = item.id
      this.form.toAccountNo = item.accountNo
      this.form.toAccountName = item.accountName
      this.form.toBankName = item.bankName
      this.form.toBalance = item.balance */
      handleSelectTwo(code, this.form,false)
    },
    handleIconClick2(ev) {
      this.form.toAccountId = null
      this.form.toAccountNo = null
      this.form.toAccountName = null
      this.form.toBankName = null
    },
    getPoolOptions() {
      this.accountOptions= []
      listPool().then(res=>{
        const list = res.rows
        let tempList = []
        list.map(item=>{
          let obj={}
          obj.id = item.id
          obj.accountNo = item.accountId
          obj.accountName = item.accountName
          obj.bankName = item.bankName
          obj.currency = item.currency
          obj.balance = item.balance
          tempList.push(obj)
        })
        this.accountOptions = tempList
        this.toAccountOptions = tempList

      })
    },

    // 限制输入
    cleanValue(value) {
      this.form.tranferAmount = value.replace(/[^\d.]/g,'') //只能输入数字 与 .
      this.form.tranferAmount = value.match(/^\d*(\.?\d{0,2})/g)[0] //只能输入两位小数
      return this.form.tranferAmount
    },

    priceFormatter(val) {
      return priceFormat(val)
    },

    // 币别字典翻译
    currencyFormat(row, column) {
      if(row.currency != null) {
        for (const option of this.currencyOptions) {
          if(row.currency === option.currencyCode) {
            return option.currencyName
          }
        }
      }
    },
    // 状态：0-创建,1-拒绝,2-成功字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    //获取币别
    getCurrencyOptions() {
      getCurrencies().then(response => {
        this.currencyOptions = response.data
      })
    },
    addRange() {
      if (this.createTimeRange != null && this.createTimeRange !== '' && this.createTimeRange.length > 0) {
        this.queryParams.createTimeBegin = this.createTimeRange[0]
        this.queryParams.createTimeEnd = this.createTimeRange[1]
      }

      if(this.approveTimeRange.length != 0) {
        this.queryParams.approveTimeBegin = this.approveTimeRange[0]
        this.queryParams.approveTimeEnd = this.approveTimeRange[1]
      }
      if(this.auditTimeRange.length != 0) {
        this.queryParams.auditTimeBegin = this.auditTimeRange[0]
        this.queryParams.auditTimeEnd = this.auditTimeRange[1]
      }
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.auditVisible = false
      this.$refs.form.resetFields()
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        fromAccountId: null,
        toAccountId: null,
        currency: null,
        tranferAmount: null,
        status: 0,
        remark: null,
        creator: null,
        createTime: null,
        approver: null,
        approveTime: null,
        rejectReason: null,
        transferCertificate: null
      };
      this.resetForm("form");
    },
    resetForm(formName) {
      this.fileList = []
      this.file = null
      if(this.$refs[formName] !== undefined) {
        this.$refs[formName].resetFields();
      }
    },
    checkInput(value,column) {
      value = value.replace(/[^\d]/g, '')
      return this.queryParams[column]=value.replace(/[^\d]/g, '')
    },

    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.$refs.queryForm.resetFields();
      this.queryParams.id = null
      this.resetRange()
      this.handleQuery();
    },
    resetRange() {
      this.createTimeRange = []
      this.approveTimeRange = []
      this.auditTimeRange = []
      this.queryParams.createTimeBegin = null;
      this.queryParams.createTimeEnd = null;
      this.queryParams.approveTimeBegin = null;
      this.queryParams.approveTimeEnd = null;
      this.queryParams.auditTimeBegin = null;
      this.queryParams.auditTimeEnd = null;
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    downloadFile(form) {
      const id = form.id
      this.$confirm('是否确认下载附件', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function () {
        window.location.href = process.env.VUE_APP_BASE_API + '/erp/capitalTransfer/downloadCertificate?id=' + id
      })
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "转账申请";
      this.formType = 'edit'
    },

    handleUpdate(row,action) {
      this.reset();
      this.formType = action
      getTransfer(row.id).then(response => {
        this.form = response.data;
        // console.log('form',this.form)
        if(action !== 'edit') {
          this.auditVisible = true
        }else{
          this.open = true;
        }

        if (action == 'edit') {
          this.title = "转账修改";
        }else if (action == 'approve'){
          this.title = "转账审批";
        }else if (action == 'upload'){
          this.title = "上传凭证";
        }else if (action == 'audit'){
          this.title = "转账复核";
        }else if (action == 'view'){
          this.title = "转账查看";
        }
        this.toAccountOptions = this.toAccountOptions.filter(v =>
          v.currency === this.form.currency && v.accountId !== this.form.fromAccountId)

      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
         let item =  this.accountOptions.filter(v=>v.id === this.form.fromAccountId )[0]
          if (this.form.currency !== item.currency) {
            this.msgError("转出与转入账号的币种不一致,请重新选择转出账号！");
            return
          }
          if (this.form.fromAccountId === item.accountId) {
            this.msgError("转出与转入账号相同,请重新选择转出账号！");
            return
          }
          if (this.form.tranferAmount > item.balance) {
            this.msgError("转出金额大于转出账号可用余额！");
            return
          }
          if (this.form.id != null) {
            updateTransfer(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addTransfer(this.form).then(response => {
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
      // 上传前文件校验
      if (this.file) {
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
        formData.append('file', this.file.raw)
      }else{
        this.msgError('请上传凭证')
        return;
      }
      doUpload(formData).then(res=>{
        this.auditVisible = false
        this.msgSuccess('上传成功')
        this.getList()
      })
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
      this.$confirm('是否确认删除转账编号为"' + ids + '"的数据项?', "警告", {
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
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有资金池：转账数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportTransfer(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    },


    // 删除上传文件
    uploadOnRemove() {
      this.file = null;
    },
    uploadOnChange(file) {
      this.file = file
    },

    handleExceed() {
      this.$message.warning(`只能上传一个文件`)
    }

  }
};
</script>
<style lang="scss" scoped>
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


/* .upload-demo {
  ::v-deep .el-upload{
    width: 100px;
    height: 100px;
    line-height: 100px;
  }
  ::v-deep .el-upload-list__item {
    width: 100px;
    height: 100px;
  }
} */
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
.visibleImg {
  ::v-deep .el-dialog__body{
    text-align: center!important;
  }
}
.colorBox.remark {
  width: 495px;
  min-height: 60px;
}
.row1,.row2{
  transition: all .5s;
}
</style>


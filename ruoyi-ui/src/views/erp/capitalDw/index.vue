<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="存款编号" prop="fromAccountId">
        <el-input
          v-model="queryParams.id"
          placeholder="请输入存款编号"
          @input="checkInput(queryParams.id)"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="账号" prop="accountId">
        <el-select v-model="queryParams.accountId" placeholder="请选择账号" clearable size="small">
          <el-option
            v-for="dict in accountOptions"
            :key="dict.id"
            :label="dict.accountName"
            :value="dict.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="银行" prop="accountId">
        <el-select v-model="queryParams.bankId" placeholder="请选择银行" clearable size="small">
          <el-option
            v-for="dict in bankOptions"
            :key="dict.id"
            :label="dict.name"
            :value="dict.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="币别" prop="currency">
        <el-select v-model="queryParams.currency" placeholder="请选择币别" clearable size="small">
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
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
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
      <el-form-item label="原始单号" prop="sourceOrderId">
        <el-input
          v-model="queryParams.sourceOrderId"
          placeholder="请输入原始单号"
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
          @click="handleAdd"
          v-hasPermi="['erp:capitalDw:add']"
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

    <el-table v-loading="loading" :data="adjustList" @selection-change="handleSelectionChange">
      <el-table-column label="存款编号" align="center" prop="id" width="100"/>
      <el-table-column label="账号名称" align="center" prop="accountName" width="150" />
      <el-table-column label="银行名称" align="center" prop="bankName" width="120" />
      <el-table-column label="银行账号" align="center" prop="accountNo" width="130"/>
      <el-table-column label="币别" align="center" prop="currency" :formatter="currencyFormat" width="110"/>
      <el-table-column label="存入金额" align="center" prop="amount" :formatter="valueFormat" width="150"/>
      <el-table-column :label="`基于${getCurrency()}汇率`" align="center" prop="exchangeRateHkd" :formatter="valueFormat"  width="150"/>
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat" width="110"/>

      <el-table-column label="申请人" align="center" prop="creator" :formatter="creatorFormat" width="130"/>
      <el-table-column label="申请时间 " align="center" prop="createTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="原始单号" align="center" prop="sourceOrderId"  width="160"/>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" >
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-show="scope.row.status < 2"
            @click="handleUpdate(scope.row,'update')"
            v-hasPermi="['erp:capitalDw:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-show="scope.row.status == 1"
            @click="handleUpdate(scope.row,'approve')"
            v-hasPermi="['erp:capitalDw:approve']"
          >审批</el-button>

          <el-button
            size="mini"
            type="text"
            icon="el-icon-upload"
            v-show="scope.row.status  == 2"
            @click="handleUpdate(scope.row,'upload')"
            v-hasPermi="['erp:capitalDw:upload']"
          >存入</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-show="scope.row.status == 3"
            @click="handleUpdate(scope.row,'auditor')"
            v-hasPermi="['erp:capitalDw:auditor']"
          >复核</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleUpdate(scope.row,'view')"
            v-hasPermi="['erp:capitalDw:view']"
          >查看</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-show="scope.row.status<2"
            v-hasPermi="['erp:capitalDw:remove']"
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


    <!-- 添加或修改资金池：存款/提现单对话框 \ 审批-->
    <el-dialog :title="title" :visible.sync="open" width="700px" append-to-body class="formDialog" @close="cancel">
      <!-- 新增、修改 -->
      <el-form ref="form" :model="form" inline :rules="rules" label-width="100px" class="inline_form">
          <el-form-item label="账号名称" prop="accountName">
            <el-select
              v-model="form.accountName"
              placeholder="请选择账号"
              @change="handleSelect"
              filterable
            >
              <el-option
                v-for="dict in accountOptions"
                :key="dict.id"
                :label="dict.accountName"
                :value="dict.id"
              />
            </el-select>

          </el-form-item>

          <el-form-item label="银行名称:"  prop="bankName">
            {{ form.bankName }}
          </el-form-item>
          <el-form-item label="银行账号:"  prop="accountNo">
            {{ form.accountNo }}
          </el-form-item>
          <el-form-item label="币别:" prop="currency" >
            {{ currencyFormat(form) }}
          </el-form-item>
          <el-form-item label="存入金额" prop="amount">
            <el-input v-model="form.amount" placeholder="请输入存款金额" @input="cleanValue" />
          </el-form-item>
          <el-row>
            <el-form-item label="汇率:"  prop="exchangeRateHkd" v-if="form.currency != getCurrency() && form.accountName" class="rateStyle">
              <div class="rateBox">
                <div class="prepend">1 {{ form.currency }} = </div>
                <el-input-number v-model="form.exchangeRateHkd" maxlength="20" placeholder="请输入汇率"
                                :step="0.01" :precision="6"
                                controls-position="right"
                                :max=99999999 />
                <div class="append">{{getCurrency()}}</div>
              </div>
            </el-form-item>
          </el-row>
          <el-row>
            <el-form-item label="备注" prop="remark">
              <el-input v-model="form.remark" type="textarea" :autosize="{minRows: 4, maxRows: 6}" style="width: 510px;" placeholder="请输入内容"/>
            </el-form-item>
          </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">关 闭</el-button>
      </div>
    </el-dialog>

    <!-- 审批、上传附件、查看 -->
    <el-dialog :title="title" :visible.sync="auditVisible" append-to-body width="670px" class="formDialog" @close="cancel">
      <el-form ref="form" :model="form" inline  label-width="100px" class="inline_form colorForm">
        <el-form-item label="账号名称:" prop="accountName">
          <div class="colorBox">{{ form.accountName }}</div>
        </el-form-item>
        <el-form-item label="银行名称:"  prop="bankName" >
          <div class="colorBox">{{  form.bankName  }}</div>
        </el-form-item>
        <el-form-item label="银行账号:"  prop="accountNo" >
          <div class="colorBox">{{ form.accountNo }}</div>
        </el-form-item>
        <el-form-item label="币别:" prop="currency">
          <div class="colorBox">{{ currencyFormat(form) }}</div>
        </el-form-item>

        <el-form-item label="存入金额:" prop="amount">
          <div class="colorBox">{{ priceFormatter(form.amount) }} {{ form.currency }}</div>
        </el-form-item>
        <el-row>
          <el-form-item label="汇率:"  prop="exchangeRateHkd" class="rateStyle" v-if="form.currency != getCurrency()">
            <div class="rateBox">
                  <div class="prepend">1 {{ form.currency }} = </div>
                  <div class="colorBox">{{  toFixeds(form.exchangeRateHkd, 6) }}</div>
                  <div class="append">{{getCurrency()}}</div>
                </div>
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="附件:" prop="transferCertificate" v-show="form.transferCertificate"  v-hasPermi="['erp:capitalDw:download']">
              <el-button type="primary" size="small"  icon="el-icon-download" @click="downloadFile(form)">下载附件</el-button>
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="上传凭证:" prop="transferCertificate" v-show="formType == 'upload'" v-hasPermi="['erp:capitalDw:upload']">
            <div class="upload_box">
                <el-upload
                  ref="Attachment"
                  class="upload-demo"
                  :headers="{ 'Authorization': token }"
                  action="#"
                  :on-remove="uploadOnRemove"
                  :on-change="uploadOnChange"
                  :auto-upload="false"
                  :limit="1"
                  :file-list="fileList"
                  :on-exceed="handleExceed"
                >
                  <!-- <i class="el-icon-plus"></i> -->
                  <el-button slot="trigger" size="small" icon="el-icon-upload" type="primary">选取文件</el-button>
                </el-upload>
                <span class="only_text">(只能上传 JPG,JPEG,PNG 或 PDF 后缀的文件)</span>
            </div>
          </el-form-item>
        </el-row>

        <el-row>
          <el-form-item label="备注:" prop="remark">
            <div class="colorBox remark">{{  form.remark  }}</div>
          </el-form-item>
        </el-row>

        <el-row v-if="form.rejectReason">
          <el-form-item label="拒绝原因:" prop="rejectReason">
            <div class="colorBox remark">{{  form.rejectReason  }}</div>
          </el-form-item>
        </el-row>

        <el-form-item label="申请人:" prop="creator">
            <div class="colorBox">{{ creatorFormat(form) }}</div>
        </el-form-item>
        <el-form-item label="申请时间:" prop="createTime"  >
          <div class="colorBox">{{parseTime(form.createTime, '{y}-{m}-{d} {h}:{i}:{s}')}}</div>
        </el-form-item>


        <el-form-item label="审批人:" prop="approver" v-if="form.status > 1" >
          <div class="colorBox">{{ approverFormat(form) }}</div>
        </el-form-item>
        <el-form-item label="审批时间:" prop="approveTime" v-if="form.status > 1">
          <div class="colorBox">{{parseTime(form.approveTime, '{y}-{m}-{d} {h}:{i}:{s}')}}</div>
        </el-form-item>

        <el-form-item label="执行人:" prop="executor" v-if="form.executorName" >
          <div class="colorBox">{{ form.executorName }}</div>
        </el-form-item>
        <el-form-item label="执行时间:" prop="executionTime" v-if="form.executionTime">
          <div class="colorBox">{{parseTime(form.executionTime, '{y}-{m}-{d} {h}:{i}:{s}')}}</div>
        </el-form-item>

        <el-form-item label="复核人:" prop="auditor" v-if="form.auditorName" >
          <div class="colorBox">{{ form.auditorName }}</div>
        </el-form-item>
        <el-form-item label="复核时间:" prop="auditTime" v-if="form.auditTime">
          <div class="colorBox">{{parseTime(form.auditTime, '{y}-{m}-{d} {h}:{i}:{s}')}}</div>
        </el-form-item>

      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="danger" @click="doCancel" v-preventReClick v-show="(form.status == 2 || form.status == 3) && formType != 'view'" v-hasPermi="['erp:capitalDw:cancel']">中 止</el-button>
        <el-button type="primary" @click="uploadPic" v-preventReClick v-show="form.status == 2 && formType != 'view'" v-hasPermi="['erp:capitalDw:upload']">存 入</el-button>
        <el-button type="primary" @click="finish" v-preventReClick v-show="form.status == 3 && formType != 'view'" v-hasPermi="['erp:capitalDw:auditor']">复 核 通 过</el-button>
        <el-button type="danger" @click="rejectVisible = true" v-preventReClick v-show="form.status == 1 && formType != 'update' && formType != 'view'" v-hasPermi="['erp:capitalDw:approve']">拒 绝</el-button>
        <el-button type="primary" @click="storageForm" v-preventReClick v-show="form.status == 1 && formType != 'update' && formType != 'view'" v-hasPermi="['erp:capitalDw:approve']">审 核 通 过</el-button>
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
        <el-button @click="rejectVisible = false">关 闭</el-button>
        <el-button type="primary" @click="rejectForm">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="查看凭证" :visible.sync="imgVisible" class="visibleImg" append-to-body width="600px">
      <el-image :src="imgSrc" style="height: 400px;width: 400px">
        <div slot="error" class="image-slot">
          <el-image style="height: 400px;width: 400px" :src="defaultIcon" />
        </div>
      </el-image>
    </el-dialog>
  </div>
</template>

<script>
import {
  listAdjust,
  getAdjust,
  delAdjust,
  addAdjust,
  updateAdjust,
  exportAdjust,
  doApprove,
  doUpload, doAuditor, doCancel
} from "@/api/erp/capitalDw";
import { erpStatusOptions,erpAdjustTypeOptions } from '@/enums/erp/ErpcapitalDwstatusEnums';
import {getCurrencies} from '@/api/tx/currency'
import {listPool} from "@/api/erp/capitalPool";
import {getToken} from '@/utils/auth'
import {listUser} from "@/api/system/user";
import { listOptions } from '@/api/tx/txBankInfo'
import {getSysConfigByConfigKey} from "@/api/system/config";
import defaultIcon from "@/assets/default_images/load_failure.jpg"
import { priceFormat,toFixeds, handleSelectOne } from "@/utils/amount"
export default {
  name: "CapitalDw",
  components: {
  },
  data() {
    var validateRate = (rule, value, callback) => {
      if (value === 0 ) {
        callback(new Error('汇率不能为0'));
      } else if(value === 1){
        callback(new Error('汇率不能为1'));
      }else {
        callback();
      }
    };

    var validateAmount = (rule, value, callback) => {
      if(value == 0) {
        callback(new Error('存入金额不能为0'));
      }else{
        callback();
      }
    }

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
      // 资金池：存款/提现单表格数据
      adjustList: [],
      // 弹出层标题
      title: "",
      flag:'',
      // 是否显示弹出层
      open: false,
      rejectVisible: false,
      imgVisible: false,
      auditVisible: false,
      imgSrc: null,
      defaultIcon,
      // id字典
      idOptions: [],
      // 发生日期 字典
      settleDayOptions: [],
      // 类型：1.充值,2.提现字典
      adjustTypeOptions: erpAdjustTypeOptions,
      // 账号名称字典
      accountOptions: [],
      // 币别字典
      currencyOptions: [],
      // 状态：0-创建,1-拒绝,2-成功字典
      statusOptions: erpStatusOptions,

      bankOptions: [],
      // 操作人字典
      userOptions: [],
      action: process.env.VUE_APP_BASE_API + '/erp/capitalDW/upload',
      fileList: [],
      file: null,
      token: null,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        settleDay: null,
        adjustType: 1,
        id:null,
        bankId:null,
        accountId: null,
        currency: null,
        status: null,
        auditor: null,
        createTimeBegin: null,
        createTimeEnd: null,
        sourceOrderId: null,
      },
      auditTimeRange: [],
      approveTimeRange: [],
      createTimeRange: [],
      // 表单参数
      form: {},
      formType: '',

      // 表单校验
      rules: {
        accountName: [
          { required: true, message: "账号名称不能为空", trigger: "blur" }
        ],
        currency: [
          // { required: true, message: "币别不能为空", trigger: "blur" }
        ],
        amount: [
          { required: true, message: "金额不能为空", trigger: "blur"},
          { validator: validateAmount, trigger: "blur"}
        ],
        exchangeRateHkd: [
          { required: true, message: "汇率不能为空", trigger: "blur"},
          { validator: validateRate,trigger: 'blur'}
        ],
        rejectReason: [
          { required: true, message: "拒绝原因不能为空", trigger: "blur" }
        ],
      }

    };
  },
  created() {
    this.getList();
    // 币别列表
    this.getCurrencyOptions();

    // 银行列表
    listOptions().then(response => {
      this.bankOptions = response.rows
    })

    //获取操作人
    listUser().then(response => {
      this.userOptions = response.rows
    })
    getSysConfigByConfigKey({ 'configType': 'file.config', 'configKey': 'file.max.size' }).then(response => {
        this.fileMaxSize = Number(response.msg)
      }
    )
    this.getPoolOptions()
  },
  methods: {
    /** 查询资金池：存款/提现单列表 */
    getList() {
      this.loading = true;
      this.addRange();
      listAdjust(this.queryParams).then(response => {
        this.adjustList = response.rows;
        /* this.adjustList.map(v => {
          v.exchangeRateHkd = toFixeds(v.exchangeRateHkd, 6)
          v.amount = this.priceFormatter(v.amount)
        }) */
        this.total = response.total;
        this.loading = false;
      });
    },
    querySearch(queryString, cb) {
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
    async handleSelect(code) {
      const item = this.accountOptions.filter(v => v.id == code)[0]
      // console.log('item', item)
      this.form.bankName = item.bankName;
      this.form.accountNo = item.accountNo;
      this.form.accountId = item.id;
      this.form.accountName = item.accountName
      this.form.currency = item.currency
      if(item.currency == this.getCurrency()) {
        this.form.exchangeRateHkd = 1
      }else{
        this.form.exchangeRateHkd = 0
      }
    },
    handleIconClick(ev) {
      this.form.accountId = null
      this.form.accountName = null
      this.form.bankName = null
      this.form.currency =null
    },
    getPoolOptions() {
      listPool().then(res=>{
        const list = res.rows
        this.accountOptions =[]
        list.map(item=>{
          let obj={}
          obj.id = item.id
          obj.accountNo = item.accountId
          obj.accountName = item.accountName
          obj.bankName = item.bankName
          obj.currency = item.currency
          this.accountOptions.push(obj)
        })
      })
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },

    // 类型：1.充值,2.提现字典翻译
    adjustTypeFormat(row, column) {
      for (const option of this.adjustTypeOptions) {
        if(row.adjustType && row.adjustType === option.code) {
          return option.name
        }
      }
    },

    accountFormat(row,column) {
      if(row.accountId) {
        for (const item of this.accountOptions) {
          if(row.accountId == item.id) {
            return column.property == "bankName" ? item.bankName : item.accountName
          }
        }
      }
    },
    priceFormatter(val) {
      return priceFormat(val)
    },
    toFixeds(val) {
      return toFixeds(val,6)
    },
    //数值过滤
    valueFormat(row,column) {
      let col = column.property
      let fixedArr = ['exchangeRateHkd']
      let amountArr = ['amount']
      if(fixedArr.indexOf(col) != -1) {
        return this.toFixeds(row[col])
      }
      if(amountArr.indexOf(col) != -1) {
        return this.priceFormatter(row[col])
      }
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

    // 状态：0-创建,1-拒绝,2-成功字典翻译
    statusFormat(row, column) {
      if(row.status != null) {
        for (const option of this.statusOptions) {
          // return row.status === option.code ? option.name : ''
          if (row.status === option.code) {
            return option.name
          }
        }
      }
    },
    bankFormat(row) {
      if(row.accountId != null) {
        for (const option of this.bankOptions) {
          if(row.accountId === option.id) {
            return option.name
          }
        }
      }
    },
    // 审核人字典翻译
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
    peopleFormat(row,column) {
      if (this.userOptions) {
        let values = this.userOptions.length
        for (let i = 0; i < values; i++) {
          if(typeof column == 'object') {
              if (this.userOptions[i].id === row[column.property]) {
                  return this.userOptions[i].userName
              }
          }else{
              if (this.userOptions[i].id === row[column]) {
                  return this.userOptions[i].userName
              }
          }

        }
      }
    },

    checkInput(value) {
      this.queryParams.id = value.replace(/[^\d]/g,'')
      return this.queryParams.id
    },
    // 复核人字典翻译
    auditorFormat(row, column) {
      return this.selectDictLabel(this.auditorOptions, row.auditor);
    },
    //获取币别
    getCurrencyOptions() {
      getCurrencies().then(response => {
        this.currencyOptions = response.data
      })
    },
    timeFormat(time) {
      let d = new Date(time);
      let y = d.getFullYear();
      let M = Number(d.getMonth()+ 1)  > 9 ? Number(d.getMonth()+ 1)  : '0' + Number(d.getMonth() + 1);
      let dd = d.getDate() > 9 ? d.getDate() : '0' + d.getDate()
      return `${y}-${M}-${dd}`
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
      /* this.$refs["form"].resetFields()
      this.$refs["form"].clearValidate() */
      this.reset();
      this.auditVisible = false
      this.open = false;
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        settleDay: null,
        adjustType: 1,
        accountId: null,
        accountNo: null,
        currency: null,
        amount: null,
        status: 0,
        remark: null,
        creator: null,
        createTime: null,
        approver: null,
        auditor: null,
        approveTime: null,
        auditTime: null,
        rejectReason: null,
        transferCertificate: null,
        exchangeRateHkd: null,
        amountHkd: null
      };
      this.resetForm("form")
    },
    resetForm(formName) {
      this.fileList = []
      this.file = null
      if(this.$refs[formName] !== undefined) {
        this.$refs[formName].resetFields();
      }
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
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
    /** 重置按钮操作 */
    resetQuery() {
      this.$refs.queryForm.resetFields()
      this.queryParams.id = null
      this.queryParams.bankId = null
      this.resetRange()
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /*cleanInput(value) {
      this.queryParams.accountId = value.replace(/[^\d]/g,'')
      return this.queryParams.accountId
    },*/
    // 限制输入
    cleanValue(value) {
      this.form.amount = value.replace(/[^\d.]/g,'') //只能输入数字 与 .
      this.form.amount = value.match(/^\d*(\.?\d{0,2})/g)[0] //只能输入两位小数
      if(this.form.amount > 100000000) {
        this.form.amount = 100000000
      }
      return this.form.amount
    },
    changeRate(val) {
      this.form.exchangeRateHkd = val.replace(/[^\d.]/g,'')
      return this.form.exchangeRateHkd
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "新增";
      this.formType = 'create'
    },
    /** 修改按钮操作 */
    handleUpdate(row ,action) {
      this.reset();
      this.formType = action
      const id = row.id
      getAdjust(id).then(response => {
        this.form = response.data;
        // this.changeAccountName(this.form.accountId)
        console.log('form', this.form)
        if(action === 'update') {
          this.open = true
        }else{
          this.auditVisible = true;
        }
        if (action == 'upload') {
          this.title = "存入";
        }else if (action == 'approve'){
          this.title = "审批";
        }else if(action == 'auditor'){
          this.title = "复核";
        }else if (action === 'update'){
          this.title = "修改"
        }else if (action === 'view'){
          this.title = "查看"
        }
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateAdjust(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addAdjust(this.form).then(response => {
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
        if (this.file.raw.type != 'image/jpeg' && this.file.raw.type != 'image/jpg' && this.file.raw.type != 'image/png'
          && this.file.raw.type != 'image/gif' && this.file.raw.type != 'application/pdf') {
          this.msgError('只能上传 JPG,GIF,JPEG,PNG 或 PDF 后缀的文件')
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
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm('是否确认删除存款单编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delAdjust(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },

    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有存款单数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportAdjust(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    },


    changeAccountName(value) {
      let account = this.accountOptions.filter(v => v.accountId == value)[0]
      this.form.bankName = account.bankName;
       this.form.accountId = account.id;
      this.form.accountName = account.accountName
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

    // 查看附件
    downloadFile(form) {
      const id = form.id
      this.$confirm('是否确认下载附件', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function () {
        window.location.href = process.env.VUE_APP_BASE_API + '/erp/capitalDW/downloadCertificate?id=' + id
      })
    },

    async uploadOnChange(file) {
      this.file = file
    },
    uploadOnRemove(file, fileList) {
      this.file = null
    },
    handleExceed() {
      this.$message.warning(`只能上传一个文件`)
    },

    /*inputAmount(el,name) {
      this.form[name] = getInputValue(el)
    }*/
  },

}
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
.upload-demo {
  /* ::v-deep .el-upload{
    width: 100px;
    height: 100px;
    line-height: 100px;
  } */

  /* ::v-deep .el-upload-list {
    position: absolute!important;
  } */
  /* ::v-deep .el-upload-list__item {
    width: 100px;
    height: 100px;
  } */
}

/* .inline_form {
  ::v-deep .el-form-item__content {
    width: 200px;
  }
} */
.visibleImg {
  ::v-deep .el-dialog__body{
    text-align: center!important;
  }
}

.colorBox.remark {
  width: 470px;
  min-height: 50px;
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

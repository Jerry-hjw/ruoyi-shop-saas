<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="100px">
      <el-form-item label="换汇编号" prop="fromAccountId">
        <el-input
          v-model="queryParams.id"
          placeholder="请输入换汇编号"
          @input="checkInput(queryParams.id)"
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

      <el-form-item label="转出币种" prop="currencyFrom">
        <el-select v-model="queryParams.currencyFrom" placeholder="请选择转出币种" clearable size="small">
          <el-option
            v-for="dict in currencyOptions"
            :key="dict.currencyCode"
            :label="dict.currencyName"
            :value="dict.currencyCode"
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

      <el-form-item label="转入币种" prop="currencyTo">
        <el-select v-model="queryParams.currencyTo" placeholder="请选择转入币种" clearable size="small">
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
          v-hasPermi="['erp:exchangeApply:add']"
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

    <el-table v-loading="loading" :data="applyList" @selection-change="handleSelectionChange">
<!--      <el-table-column type="selection" width="55" align="center" />-->
      <el-table-column label="换汇编号" align="center" prop="id" />
      <el-table-column label="换出账号名称" align="center" prop="fromAccountName" width="150"/>
<!--      <el-table-column label="换出银行" align="center" prop="fromBankName" />
      <el-table-column label="换出银行账号" align="center" prop="fromAccountNo" width="150"/>-->
      <el-table-column label="换出币种" align="center" prop="currencyFrom"  :formatter="currencyFromFormat" width="80"/>
      <el-table-column label="换入账号名称" align="center" prop="toAccountName"  width="150"/>
<!--      <el-table-column label="换入银行" align="center" prop="toBankName" />
      <el-table-column label="换入银行账号" align="center" prop="toAccountNo" width="150"/>-->
      <el-table-column label="换入币种" align="center" prop="currencyTo"  :formatter="currencyToFormat"  width="80"/>
      <el-table-column label="预计换出金额" align="center" prop="planExchangeAmountFrom"  width="110">
        <template slot-scope="scope">
          <span>{{formatAmount(scope.row.planExchangeAmountFrom)}}</span>
        </template>
      </el-table-column>
      <el-table-column label="预计换入金额" align="center" prop="planExchangeAmountTo"  width="120">
        <template slot-scope="scope">
          <span>{{formatAmount(scope.row.planExchangeAmountTo)}}</span>
        </template>
      </el-table-column>
      <el-table-column label="预计汇率" align="center" prop="planExchangeRate" :formatter="rateFormat" width="80" />

      <el-table-column label="实际换出金额" align="center" prop="exchangeAmountFrom"  width="120">
      <template slot-scope="scope">
        <span>{{formatAmount(scope.row.exchangeAmountFrom)}}</span>
      </template>
      </el-table-column>
      <el-table-column label="实际换入金额" align="center" prop="exchangeAmountTo"  width="120">
        <template slot-scope="scope">
          <span>{{formatAmount(scope.row.exchangeAmountTo)}}</span>
        </template>
      </el-table-column>
      <el-table-column label="实际汇率" align="center" prop="exchangeRate" :formatter="rateFormat" width="80"/>
      <el-table-column :label="`基于${baseCurrency}汇率`" align="center" prop="exchangeRateHkd" :formatter="rateFormat"  width="110"/>
      <el-table-column :label="`${currencyName}金额`" align="center" prop="exchangeAmountHKD"  width="110">
        <template slot-scope="scope">
          <span>{{formatAmount(scope.row.exchangeAmountHKD)}}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat" width="120"/>
      <el-table-column label="申请人" align="center" prop="creatorName" />
      <el-table-column label="申请时间 " align="center" prop="createTime" width="150">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>


      <el-table-column label="操作" align="center"  width="200" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-show="scope.row.status < 2"
            @click="handleUpdate(scope.row,'edit')"
            v-hasPermi="['erp:exchangeApply:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-show="scope.row.status == 1"
            @click="handleUpdate(scope.row,'approve')"
            v-hasPermi="['erp:exchangeApply:approve']"
          >审批</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-show="scope.row.status  == 2"
            @click="handleUpdate(scope.row,'upload')"
            v-hasPermi="['erp:exchangeApply:upload']"
          >上传凭证</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            v-show="scope.row.status  == 3"
            @click="handleUpdate(scope.row,'audit')"
            v-hasPermi="['erp:exchangeApply:auditor']"
          >复核</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleUpdate(scope.row,'view')"
            v-hasPermi="['erp:exchangeApply:view']"
          >查看</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-show="scope.row.status  <2"
            v-hasPermi="['erp:exchangeApply:remove']"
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

    <!-- 新增、修改 -->
    <el-dialog :title="title" :visible.sync="open" width="870px" append-to-body class="formDialog">
      <el-form ref="form" :model="form" :rules="rules" label-width="130px" class="inline_form colorForm">
        <el-row>
          <el-col :span="12">
            <el-form-item label="转出账号名称" prop="fromAccountName">
                <el-select
                  v-model="form.fromAccountName"
                  placeholder="请选择账号"
                  @change="handleSelect1"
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
          </el-col>

          <el-col :span="12">
            <el-form-item label="转出账号可用余额" prop="fromBalance" class="flexEnd">
              <div class="colorBox">{{priceformat(form.fromBalance)}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="转入账号名称" prop="toAccountName">
                <el-select
                  v-model="form.toAccountName"
                  placeholder="请选择账号"
                  @change="handleSelect2"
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
          </el-col>

          <el-col :span="12">
            <el-form-item label="转入账号可用余额" prop="toBalance" class="flexEnd">
              <div class="colorBox">{{priceformat(form.toBalance)}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="预计换出金额" prop="planExchangeAmountFrom">
              <el-input v-model="form.planExchangeAmountFrom"
                        @input="amountChange(form.planExchangeAmountFrom, 'planExchangeAmountFrom')"
                        :disabled="formType != 'edit'"
                        placeholder="请输入预计换出金额" style="width: 200px">
                <template slot="append">{{form.currencyFrom}}</template>
              </el-input>

<!--              <div >
                <div class="colorBox">{{ priceformat(form.planExchangeAmountFrom) || 0 }} {{form.currencyFrom}}</div>
              </div>-->
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计换入金额" prop="planExchangeAmountTo" class="flexEnd">
                <el-input v-model="form.planExchangeAmountTo"
                          @input="amountChange(form.planExchangeAmountTo, 'planExchangeAmountTo')"
                          :disabled="formType != 'edit'"
                          placeholder="请输入预计换入金额" style="width: 200px">
                  <template slot="append">{{form.currencyTo}}</template>
                </el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="预计汇率" prop="planExchangeRate" class="rateStyle">
          <div class="rateBox planExchangeRate">
            <div class="prepend">1 {{ form.currencyFrom }} = </div>
            <div class="colorBox">{{  toFixeds(form.planExchangeRate, 6) }}</div>
            <div class="append">{{form.currencyTo}}</div>
          </div>


<!--          <div class="rateBox">
              <div class="prepend">1 {{ form.currencyFrom }} = </div>
              <el-input-number v-model="form.planExchangeRate"
                               maxlength="20"
                               placeholder="请输入汇率"
                               :step="0.01"
                               :precision="6"
                               controls-position="right"
                               @change="rateChange('planExchangeRate')"
                               :max=99999999 />
              <div class="append">{{form.currencyTo}}</div>
          </div>-->
        </el-form-item>

        <el-row>
          <el-form-item label="备注" prop="remark" >
            <el-input v-model="form.remark" type="textarea" style="width: 400px;"
                      placeholder="请输入内容" />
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
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick >提 交</el-button>
        <el-button @click="cancel">关 闭</el-button>
      </div>
    </el-dialog>

    <!-- 审批、完成换汇对话框 -->
    <el-dialog :title="title" :visible.sync="auditVisible" width="870px" append-to-body class="formDialog">
      <el-form ref="form" :rules="formType == 'upload' ? rules2 : {}" :model="form"  label-width="130px" class="inline_form colorForm">
        <el-row>
          <el-col :span="12">
            <el-form-item label="转出账号名称" prop="fromAccountName">
              <div class="colorBox">{{form.fromAccountName}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="转出账号可用余额" prop="fromBalance" class="flexEnd">
              <div class="colorBox">{{formatAmount(form.fromBalance)}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="转入账号名称" prop="toAccountName">
              <div class="colorBox">{{form.toAccountName}}</div>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="转入账号可用余额" prop="toBalance" class="flexEnd">
              <div class="colorBox">{{formatAmount(form.toBalance)}}</div>
            </el-form-item>
          </el-col>
        </el-row>


        <el-row>
          <el-col :span="12">
            <el-form-item label="预计换出金额" prop="planExchangeAmountFrom">
              <div >
                <div class="colorBox">{{ formatAmount(form.planExchangeAmountFrom) || 0 }}&nbsp;&nbsp;{{form.currencyFrom}}</div>
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计换入金额" prop="planExchangeAmountTo" class="flexEnd">
              <div class="colorBox">{{formatAmount(form.planExchangeAmountTo)}}&nbsp;&nbsp;{{form.currencyTo}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="预计汇率" prop="planExchangeRate" class="rateStyle">
            <div class="rateBox planExchangeRate">
              <div class="prepend">1 {{ form.currencyFrom }} = </div>
              <div class="colorBox">{{  toFixeds(form.planExchangeRate, 6) }}</div>
              <div class="append">{{form.currencyTo}}</div>
            </div>
        </el-form-item>

        <el-row>
          <el-col :span="12">
            <el-form-item class="customize_input" label="实际换出金额" prop="exchangeAmountFrom" v-if="form.status >= 2">
              <div v-if="formType === 'upload'">
                <el-input v-model="form.exchangeAmountFrom"
                          @input="amountChange(form.exchangeAmountFrom, 'exchangeAmountFrom')"
                          placeholder="请输入实际换出金额" style="width: 200px;" >
                  <template slot="append">{{form.currencyFrom}}</template>
                </el-input>
              </div>
              <div v-else>
                <div class="colorBox exchangeAmountFrom">{{ priceformat(form.exchangeAmountFrom)}}&nbsp;&nbsp;{{form.currencyFrom}}</div>
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item class="customize_input flexEnd" label="实际换入金额"  prop="exchangeAmountTo" v-if="form.status >= 2">
              <div v-if="formType === 'upload'">
                <el-input v-model="form.exchangeAmountTo"
                          @input="amountChange(form.exchangeAmountTo, 'exchangeAmountTo')"
                          placeholder="请输入实际换入金额" style="width: 200px;" >
                  <template slot="append">{{form.currencyTo}}</template>
                </el-input>
              </div>
              <div v-else>
                <div class="colorBox">{{ priceformat(form.exchangeAmountTo) }}&nbsp;&nbsp;{{form.currencyTo}}</div>
              </div>
            </el-form-item>
          </el-col>
        </el-row>



        <el-row>
            <el-form-item label="实际汇率" prop="exchangeRate" v-if="form.status >= 2 " class="rateStyle">
<!--              <div v-if="formType === 'upload'" class="rateBox">
                <div class="prepend">1 {{ form.currencyFrom }} = </div>
                <el-input-number v-model="form.exchangeRate"
                                 maxlength="20"
                                 placeholder="请输入汇率"
                                 :step="0.01"
                                 :precision="6"
                                 controls-position="right"
                                 @change="rateChange('exchangeRate')"
                                 :max=99999999 />
                <div class="append">{{form.currencyTo}}</div>
              </div>
              <div v-else class="rateBox planExchangeRate">
                <div class="prepend">1 {{ form.currencyFrom }} = </div>
                <div class="colorBox">{{  toFixeds(form.exchangeRate, 6) }}</div>
                <div class="append">{{form.currencyTo}}</div>
              </div>-->

              <div  class="rateBox planExchangeRate">
                <div class="prepend">1 {{ form.currencyFrom }} = </div>
                <div class="colorBox">{{  toFixeds(form.exchangeRate, 6) }}</div>
                <div class="append">{{form.currencyTo}}</div>
              </div>
            </el-form-item>
        </el-row>

        <el-row v-if="(form.status === 2 || form.status === 3 || form.status === 4)  && ( form.currencyFrom !== baseCurrency && form.currencyTo !== baseCurrency)">
          <el-col :span="14" >
            <el-form-item :label="`基于${baseCurrency}汇率`" prop="exchangeRateHkd"  class="rateStyle">
              <div v-if="formType === 'upload'" class="rateBox">
                <div class="prepend">1 {{form.currencyFrom}} = </div>
                <el-input-number v-model="form.exchangeRateHkd"
                                 maxlength="20"
                                 placeholder="请输入汇率"
                                 :step="0.01"
                                 :precision="6"
                                 controls-position="right"
                                 @change="rateChange('exchangeRateHkd')"
                                 :max=99999999 />
                <div class="append">{{baseCurrency}}</div>
              </div>
              <div v-else class="rateBox planExchangeRate">
                <div class="prepend">1 {{form.currencyFrom}} = </div>
                <div class="colorBox">{{  toFixeds(form.exchangeRateHkd, 6) }}</div>
                <div class="append">{{baseCurrency}}</div>
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="10">
            <el-form-item :label="`${currencyName}金额`" label-width="100px" class="flexEnd">
              <div class="colorBox">{{formatAmount(form.exchangeAmountHKD)}}</div>
            </el-form-item> 
          </el-col>
        </el-row>



        <el-form-item label="附件" prop="" v-show="form.exchangeCertificate" v-hasPermi="['erp:exchangeApply:download']">
          <el-button type="primary" size="small" icon="el-icon-download" @click="downloadFile(form)">下载附件</el-button>
        </el-form-item>

        <el-form-item label="附件" prop="exchangeCertificate" v-show="formType == 'upload'" v-hasPermi="['erp:exchangeApply:upload']">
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
        <el-form-item label="备注" prop="remark">
          <div class="colorBox remark">{{ form.remark }}</div>
        </el-form-item>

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
            <el-form-item label="换汇人" prop="audit" v-if="form.exchangeOperateName !=null">
              <div class="colorBox">{{form.exchangeOperateName}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="换汇时间 " prop="auditTime" class="flexEnd" v-if="form.exchangeTime !=null">
              <div class="colorBox">{{parseTime(form.exchangeTime, '{y}-{m}-{d} {h}:{i}:{s}')}}</div>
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
          <el-button type="primary" @click="uploadPic" v-preventReClick v-show="formType === 'upload' " v-hasPermi="['erp:exchangeApply:upload']">换 汇</el-button>
          <el-button type="danger" @click="doCancel" v-preventReClick v-hasPermi="['erp:exchangeApply:cancel']" v-show="form.status == 2 || form.status == 3">中 止</el-button>
          <el-button type="primary" @click="finish" v-preventReClick v-show="formType === 'audit' " v-hasPermi="['erp:exchangeApply:auditor']">复 核 完 成</el-button>
          <el-button type="danger" @click="rejectVisible = true" v-preventReClick v-show="formType === 'approve' " v-hasPermi="['erp:exchangeApply:approve']">拒 绝</el-button>
          <el-button type="primary" @click="storageForm" v-preventReClick v-show="formType === 'approve'" v-hasPermi="['erp:exchangeApply:approve']">审 批 通 过</el-button>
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
    <el-dialog title="查看附件" :visible.sync="imgVisible" width="400px" class="visibleImg" append-to-body>
      <el-image :src="imgSrc" style="height: 200px;width: 200px">
        <div slot="error" class="image-slot">
          <img style="height: 200px;width: 200px" :src="defaultImageUrl">
        </div>
      </el-image>
    </el-dialog>
  </div>
</template>

<script>
import {
  listExchangeApply,
  getExchangeApply,
  addExchangeApply,
  updateExchangeApply,
  delExchangeApply,
  doAuditor,
  doUpload,
  doApprove,
  doCancel,
  exportApply
} from "@/api/erp/exchangeApply";
import {listUser} from '@/api/system/user'
import {getCurrencies} from '@/api/tx/currency'
import {exchangeApplyStatusOptions} from "@/enums/erp/ErpExchangeApplyEnum";
import defaultIcon from "@/assets/default_images/load_failure.jpg";
import {listPool} from "@/api/erp/capitalPool";
import {listOptions} from "@/api/tx/txBankInfo";
import { toFixeds,priceFormat,handleSelectOne,handleSelectTwo } from "@/utils/amount"
import Big from "big.js"
export default {
  name: "exchangeApply",
  components: {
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
      // 采购支付表格数据
      applyList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      rejectVisible: false,
      auditVisible: false,
      imgVisible: false,
      imgSrc: null,
      // 币种字典
      currencyOptions: [],
      // 申请人字典
      creatorOptions: [],
      // 状态，0待提交，1待审批，2待付款，3已付款 ，4已中止字典
      statusOptions: exchangeApplyStatusOptions,
      baseCurrency: process.env.VUE_APP_BASE_CURRENCY,
      currencyName: localStorage.getItem("currencyName"),
      // 账号
      accountOptions:[],
      bankOptions:[],
      // 审批时间字典
      userOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        id:null,
        fromAccountId: null,
        toAccountId: null,
        fromBankId:null,
        toBankId:null,
        planExchangeRate: null,
        planExchangeAmountFrom: null,
        planExchangeAmountTo: null,
        exchangeRate: null,
        exchangeAmountFrom: null,
        exchangeAmountTo: null,
        currencyFrom: null,
        currencyTo: null,
        exchangeRateHkd: null,
        creator: null,
        status: null,
        approver: null,
        createTimeBegin: null,
        createTimeEnd: null,
        auditTime: null,
        approveTime: null,
        approveTimeBegin: null,
        approveTimeEnd: null,
        auditTimeBegin: null,
        auditTimeEnd: null,
        exchangeTimeBegin: null,
        exchangeTimeEnd: null,
        payer: null,
        payCertificate: null,
        auditor: null,
        amountHkd: null,
        rejectReason: null
      },
      createTimeRange: [],
      approveTimeRange: [],
      auditTimeRange: [],
      exchangeTimeRange:[],
      // 表单参数
      form: {},
      fileList: [],
      file: null,
      defaultImageUrl: defaultIcon,
      formType:'',
      // 表单校验
      rules: {
        fromAccountName: [
          { required: true, message: "转出账号名称不能为空", trigger: "blur"}
        ],
        toAccountName: [
          { required: true, message: "转入账号名称不能为空", trigger: "blur" }
        ],
        rejectReason: [
          { required: true, message: "拒绝原因不能为空", trigger: "blur" }
        ],
        planExchangeAmountFrom:[
          { required: true, message: "预计换出金额不能为空", trigger: "blur" }
        ],
        planExchangeAmountTo:[
          { required: true, message: "预计换入金额不能为空", trigger: "blur" },
        ],
        exchangeRate:[
          { required: true, message: "实际汇率汇率不能为空", trigger: "blur" }
        ],
        planExchangeRate:[
          { required: true, message: "计划换汇汇率不能为空", trigger: "blur" },
          { validator: (rule, value, callback) => {
            if(!value) {
              callback(new Error("预计汇率不能为0"))
            }else if (value===1){
              callback(new Error("预计汇率不能为1"))
            }else {
                callback();
              }
          }, trigger: "blur"}
        ],
        exchangeRateHkd:[
          { required: true, message: `基于${this.baseCurrency}汇率不能为空`, trigger: "blur" },
          { validator: (rule, value, callback) => {
              if(!value) {
                callback(new Error(`基于${this.baseCurrency}汇率不能为0`))
              }else if (value===1){
                callback(new Error(`基于${this.baseCurrency}汇率不能为1`))
              }else {
                callback();
              }
            }, trigger: 'blur' }
        ],

      },
      rules2: {
        exchangeAmountFrom: [
          { required: true, message: '实际换出金额不能为空', trigger: 'blur'},
          { validator: (rule,value,callback) => {
            if(!value || value == 0) {
              callback(new Error("实际换出金额不能为0"))
            }else {
              callback();
            }
          },trigger: 'blur'}
        ],
        exchangeAmountTo: [
          { required: true, message: '实际换入金额不能为空', trigger: 'blur'},
          { validator: (rule,value,callback) => {
            if(value == 0) {
              callback(new Error("实际换入金额不能为0"))
            }else {
              callback();
            }
          }, trigger: "blur"}
        ],
        exchangeRate: [
          { required: true, message: '实际汇率不能为空',trigger: "blur"},
          { validator: (rule, value, callback) => {
            if(!value) {
              callback(new Error("实际汇率不能为0"))
            }else if (value===1){
              callback(new Error("实际汇率不能为1"))
            }else {
              callback();
            }
          }, trigger: 'blur' }
        ]
      }
    };
  },
  created() {
    this.getCurrencyOptions()
    this.getList();
    this.getPoolOptions()
    // 银行列表
    listOptions().then(response => {
      this.bankOptions = response.rows
    })
    listUser().then(response => {
      this.userOptions = response.rows
    })
  },
  methods: {
    /** 查询采购支付列表 */
    getList() {
      this.loading = true;
      this.addRange()
      listExchangeApply(this.queryParams).then(response => {
        this.applyList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },

    handleSelect1(item) {
      const obj =  this.accountOptions.filter(i=>item===i.id)[0]
      handleSelectOne(obj.id, this.form)

    },

    handleSelect2(item) {
     const obj =  this.accountOptions.filter(i=>item===i.id)[0]
     handleSelectTwo(obj.id, this.form)
    },
    getPoolOptions() {
      this.accountOptions= []
      listPool().then(res=>{
        const list = res.rows
        let tempList = []
        list.map(item=>{
          let obj={}
          obj.id = item.id
        //  obj.accountNo = item.accountId
          obj.accountName = item.accountName
         // obj.bankName = item.bankName
          obj.currency = item.currency
          obj.balance = item.balance
          tempList.push(obj)
        })
        this.accountOptions = tempList

      })
    },

    downloadFile(form) {
      const id = form.id
      this.$confirm('是否确认下载附件', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function () {
        window.location.href = process.env.VUE_APP_BASE_API + '/erp/exchangeApply/downloadCertificate?id=' + id
      })
    },

    /*formatAmount(number) {
      return !(number + '').includes('.')
        ? // 就是说1-3位后面一定要匹配3位
        (number + '').replace(/\d{1,3}(?=(\d{3})+$)/g, (match) => {
          return match + ',';
        })
        : (number + '').replace(/\d{1,3}(?=(\d{3})+(\.))/g, (match) => {
          return match + ',';
        });
    },*/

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

    rateFormat(row,column) {
      return this.toFixeds(row[column.property], 6)
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },

    // 币种字典翻译
    currencyFromFormat(row, column) {
      if(row.currencyFrom != null) {
        for (const option of this.currencyOptions) {
          if(row.currencyFrom === option.currencyCode) {
            return option.currencyName
          }
        }
      }
    },

    currencyToFormat(row, column) {
      if(row.currencyTo != null) {
        for (const option of this.currencyOptions) {
          if(row.currencyTo === option.currencyCode) {
            return option.currencyName
          }
        }
      }
    },

    // 状态，0待提交，1待审批，2待付款，3已付款 ，4已中止字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },

    // 付款时间字典翻译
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
      if(this.exchangeTimeRange.length != 0) {
        this.queryParams.exchangeTimeBegin = this.exchangeTimeRange[0]
        this.queryParams.exchangeTimeEnd = this.exchangeTimeRange[1]
      }
    },
    // 根据字段进行输入限制
    cleanValue(value) {
      value = value.replace(/[^\d]/g,'');
      return value;
    },
    amountChange(val, column) {
      let value
      if(val) {
        value = val.replace(/[^\d.]/g, ''); //除数字 与 . 外不能输入
        value = val.match(/^\d*(\.?\d{0,2})/g)[0] //限制两位小数
      }else{
        value = 0
      }
      if (column === 'planExchangeAmountFrom' && value > 0) {
        //&& (!(this.form.planExchangeAmountFrom>0)|| !this.form.planExchangeAmountFrom)
        if (this.form.planExchangeAmountTo > 0 ) {
          this.form.planExchangeRate = Number( this.form.planExchangeAmountTo / value).toFixed(6)
         // this.form.planExchangeRate = Number(value / this.form.planExchangeAmountTo).toFixed(6)
        }
        this.form.planExchangeAmountFrom = value
      }else if (column === 'planExchangeAmountTo' && value > 0) {
      //&& (!(this.form.planExchangeAmountFrom>0)|| !this.form.planExchangeAmountFrom)
        if (this.form.planExchangeAmountFrom > 0 ) {
          this.form.planExchangeRate = Number( value / this.form.planExchangeAmountFrom ).toFixed(6)
        }
        this.form.planExchangeAmountTo = value
      }else if (column === 'exchangeAmountFrom' && value > 0){
      if( this.form.exchangeAmountTo > 0) {
        this.form.exchangeRate = Number( this.form.exchangeAmountTo /  value ).toFixed(6)
        this.form.exchangeAmountFrom = value
        if(this.form.exchangeRateHkd > 0 ) {
          this.form.exchangeAmountHKD = Number(this.form.exchangeAmountFrom * this.form.exchangeRateHkd).toFixed(2);
        }
      }
      }else if (column === 'exchangeAmountTo' && value > 0) {
        if( this.form.exchangeAmountFrom > 0) {
          this.form.exchangeRate = Number( value / this.form.exchangeAmountFrom ).toFixed(6)
          this.form.exchangeAmountTo = value
        }
      }
    },
    rateChange(column) {
      if (column === 'planExchangeRate') {
        if (this.form.planExchangeRate > 0) {
          if ( this.form.planExchangeAmountTo > 0) {
            if(this.form.planExchangeRate > 0) {
              this.form.planExchangeAmountFrom = Number(this.form.planExchangeAmountTo / this.form.planExchangeRate).toFixed(2);
            }else{
              this.form.planExchangeAmountFrom = 0
            }
          }
        }
      }else if (column === 'exchangeRate'){
        // js 中 任何数除以0都会返回infinity(无穷大)，所以要判断
        if(this.form.exchangeRate > 0) {
          this.form.exchangeAmountFrom = Number(this.form.exchangeAmountTo / this.form.exchangeRate).toFixed(2);
        }else{
          this.form.exchangeAmountFrom = 0
        }
      }else if (column === 'exchangeRateHkd'){
        if(this.form.exchangeRateHkd > 0 && this.form.exchangeAmountFrom > 0) {
          this.form.exchangeAmountHKD = Number(this.form.exchangeAmountFrom * this.form.exchangeRateHkd).toFixed(2);
        }else {
          this.form.exchangeAmountHKD = 0
        }
      }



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
        fromAccountId: null,
        toAccountId: null,
        fromBankId:null,
        toBankId:null,
        planExchangeRate: null,
        planExchangeAmountFrom: null,
        planExchangeAmountTo: null,
        exchangeRate: null,
        exchangeAmountFrom: null,
        exchangeAmountTo: null,
        currencyFrom: null,
        currencyTo: null,
        exchangeRateHkd: null,
        creator: null,
        createTime: null,
        approver: null,
        approveTime: null,
        exchangeOperater: null,
        exchangeTime: null,
        exchangeCertificate: null,
        status: 0,
        remark: null,
        rejectReason: null
      };
      this.resetForm("form");
    },
    resetForm(formName) {
      this.fileList = [];
      this.file = null
      if(this.$refs[formName] !== undefined) {
        this.$refs[formName].resetFields();
      }
    },
    resetRange() {
      this.createTimeRange = []
      this.approveTimeRange = []
      this.auditTimeRange = []
      this.exchangeTimeRange = []
      this.queryParams.createTimeBegin = null;
      this.queryParams.createTimeEnd = null;
      this.queryParams.approveTimeBegin = null;
      this.queryParams.approveTimeEnd = null;
      this.queryParams.auditTimeBegin = null;
      this.queryParams.auditTimeEnd = null;
      this.queryParams.exchangeTimeBegin = null;
      this.queryParams.exchangeTimeEnd = null;
    },
    checkInput(value) {
      this.queryParams.id = value.replace(/[^\d]/g,'')
      return this.queryParams.id
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.$refs.queryForm.resetFields()
      this.queryParams.id = null
      this.resetRange()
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
      this.formType = 'edit'
      this.title = "添加换汇";
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有换汇单数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return exportApply(queryParams);
      }).then(response => {
        this.download(response.msg);
      })
    },
    /** 修改按钮操作 */
    handleUpdate(row,action) {
      this.reset();
      const id = row.id
      this.formType = action
      getExchangeApply(id).then(response => {
        this.form = response.data;
        console.log('detail',this.form)
        if(action != 'edit') {
          this.auditVisible = true
        }else{
          this.open = true;
        }
        if (action == 'edit') {
          this.title = "换汇修改";
        }else if (action == 'approve'){
          this.title = "换汇审批";
        }else if (action == 'upload'){
          this.title = "上传凭证";
          this.form.exchangeAmountTo = this.form.planExchangeAmountTo
        }else if (action == 'audit'){
          this.title = "换汇复核";
        }else if (action == 'view'){
          this.title = "换汇查看";
        }

        if (this.form.exchangeRateHkd > 0) {
          this.rateChange('exchangeRateHkd')
        }
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.currencyTo !== this.baseCurrency.trim() && this.form.exchangeRateHkd === 0) {
            this.msgError(`请输入基于${this.baseCurrency}换汇汇率`)
            return
          }
          if (this.form.fromAccountId === this.form.toAccountId) {
            this.msgError("换汇账号相同，请重新选择！")
            return
          }
          if (this.form.fromBalance < this.form.planExchangeAmountFrom) {
            this.msgError("预计转出金额大于转出账号可用余额！")
            return
          }

          if (this.form.currencyFrom === this.form.currencyTo) {
            this.msgError("币种相同不可换汇！")
            return
          }

          if (this.form.id != null) {
            updateExchangeApply(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addExchangeApply(this.form).then(response => {
              this.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },

    uploadPic() {
      if (!this.form.exchangeRate) {
        this.msgError('请输入实际支付汇率');
        return;
      }
      if (!this.form.exchangeAmountFrom) {
        this.msgError('请检查实际换出金额金额');
        return;
      }


      if((this.form.status === 2 || this.form.status === 3 || this.form.status === 4)  && ( this.form.currencyFrom !== this.baseCurrency && this.form.currencyTo !== this.baseCurrency)){
        if(this.formType == 'upload' && !this.form.exchangeRateHkd) {
          this.msgError(`请输入基于${this.baseCurrency}汇率`);
          return;
        }
      }



      let formData = new FormData();
      formData.append("id",this.form.id)
      formData.append("exchangeRate",this.form.exchangeRate)
      formData.append("exchangeAmountFrom",this.form.exchangeAmountFrom)
      formData.append("exchangeAmountTo",this.form.exchangeAmountTo)
      if (this.form.exchangeRateHkd > 0) {
        formData.append("exchangeRateHkd",this.form.exchangeRateHkd)
      }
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
      this.$confirm('是否确认删除换汇编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delExchangeApply(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    // 强制保留几位小数，不足补0 (如果直接用toFixed方法无效)
    toFixeds(val, pre) {
      return toFixeds(val, 6)
    },
    priceformat(val) {
      return priceFormat(val)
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

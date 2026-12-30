<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="内部采购单号" prop="id">
        <el-input
          v-model="queryParams.id"
          placeholder="请输入内部采购单号"
          @blur="cleanValue(queryParams.id)"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="标题" prop="title">
        <el-input
          v-model="queryParams.title"
          placeholder="请输入标题"
          clearable
          size="small"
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
      <el-form-item label="内部销售单号" prop="purchaseOrderSn">
        <el-input
          v-model="queryParams.purchaseOrderSn"
          placeholder="请输入内部销售单号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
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
      <el-form-item label="完成时间" prop="completeTimeRange" label-width="90">
        <el-date-picker
          v-model="completeTimeRange"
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
      <el-form-item label="仓库类型" prop="warehouseType" label-width="90">
        <el-select v-model="queryParams.warehouseType" placeholder="请选择仓库类型">
          <el-option
            v-for="dict in warehouseTypeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="parseInt(dict.dictValue)"
          ></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="付款状态" prop="payStatus" label-width="90">
        <el-select v-model="queryParams.payStatus" placeholder="状态" clearable size="small">
          <el-option
            v-for="dict in purchaseOrderPayStatusOptions"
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
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange">
      <!--      <el-table-column type="selection" width="55" align="center" />-->
      <el-table-column label="内部采购单号" align="center" prop="id" width="100px"/>
      <el-table-column label="标题" align="center" prop="title"/>
      <el-table-column label="仓库类型" align="center" prop="warehouseType" :formatter="warehouseTypeFormat"/>
      <el-table-column label="供应商" align="center" prop="supplierId" :formatter="supplierIdFormat"/>
      <el-table-column label="原平台" align="center" prop="fromPlatformId" :formatter="platformTypeFormat" width="100px"/>
      <el-table-column label="内部销售单号" align="center" prop="purchaseOrderSn" width="100px"/>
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
      <el-table-column label="付款状态" align="center" prop="payStatus" :formatter="statusPayFormat"/>
      <el-table-column label="拒绝理由" align="center" prop="rejectReason"/>
      <el-table-column label="备注" align="center" prop="remark"/>
      <el-table-column label="完成时间" align="center" prop="completeTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.completeTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="230">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            v-show="scope.row.status === 0"
            icon="el-icon-upload"
            @click="handleConfirm(scope.row)"
            v-hasPermi="['erp:b2bPurchaseOrder:confirm']"
          >确认
          </el-button>
          <el-button
            size="mini"
            type="text"
            v-show="scope.row.status === 1"
            icon="el-icon-upload"
            @click="handleApprove(scope.row)"
            v-hasPermi="['erp:b2bPurchaseOrder:approve']"
          >审批
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-show="scope.row.status === 1"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['erp:b2bPurchaseOrder:edit']"
          >修改
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            v-show="( (scope.row.status ===1 || scope.row.status ===3 || scope.row.status ===4) && scope.row.payStatus !==2 ) "
            @click="handleEditPayment(scope.row)"
            v-hasPermi="['erp:paymentPlan:edit']"
          >编辑付款计划
          </el-button>

          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            v-show="(scope.row.status ===1 || scope.row.status ===3 || scope.row.status ===4)"
            @click="handlePayment(scope.row)"
            v-hasPermi="['erp:paymentPlan:view']"
          >查看付款计划
          </el-button>
          <el-button
            size="mini"
            type="text"
            v-show="scope.row.status !== 0"
            icon="el-icon-view"
            @click="handleView(scope.row)"
            v-hasPermi="['erp:b2bPurchaseOrder:query']"
          >查看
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

    <!-- 采购单 -->
    <el-dialog :title="title" :visible.sync="open" width="70%" append-to-body @close="dialogClose">
      <el-form ref="form" :model="form" :rules="rules" label-width="auto"  label-position="left" :inline="true" class="demo-dynamic">
        <el-row>
          <el-form-item label="标题" prop="title">
            <el-input v-model="form.title" maxlength="200" style="width:500px;" placeholder="请输入标题"
                      :disabled="form.action === 'view' || form.action === 'approve' || form.action === 'confirm'"
            />
          </el-form-item>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="仓库类型" prop="warehouseType">
              <template slot-scope="scope">
                {{ getWarehouseName(form.warehouseType) }}
              </template>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="供应商" prop="supplierId">
              <el-select v-model="form.supplierId" placeholder="请选择供应商"  style="width: 150px"
                         :disabled="form.action === 'view' || form.action === 'approve' || form.action === 'confirm'"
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
          </el-col>
          <el-col :span="8">
            <el-form-item label="原平台" prop="fromPlatformId">
              <template slot-scope="scope">
                {{ getPlatformType(form.fromPlatformId) }}
              </template>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="内部销售单号" prop="purchaseOrderSn">
              <el-input v-model="form.purchaseOrderSn" maxlength="50" placeholder="请输入内部销售单号" style="width: 150px"
                        :disabled="true"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="交易币种" prop="currency">
              {{ getCurrencyName(form.currency) }}
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="结算币种" prop="settlementCcy">
              <template >
                <span >{{ defaultCurrencyName }}</span>
              </template>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="8">
            <el-form-item :label=rateName prop="exchangeRate">
              <el-input-number v-model="form.exchangeRate" maxlength="20" placeholder="请输入汇率" :step="0.01" :precision="6"
                               @change="handleAmountChange($event, 'exchangeRate')"
                               :disabled="form.action === 'view' || form.action === 'approve' || form.action === 'confirm' || isDisable"
                                controls-position="right"
                               :max=99
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="杂费金额" prop="incidentalAmount">
              <el-input v-model="form.incidentalAmount"  maxlength="50" placeholder="请输入杂费" style="width: 200px"
              oninput="value=value.replace(/[^\d.]/g,'');value = value.match(/^\d*(\.?\d{0,2})/g)[0];"
              @change="handleAmountChange($event, 'incidentalAmount')"
              :disabled="form.action === 'view' || form.action === 'approve' || form.action === 'confirm'">
                  <template slot="append">{{ baseCurrency }}</template>
              </el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row v-if="form.action === 'view'">
          <el-col :span="8">
            <el-form-item label="应付金额" prop="payableAmount">
              {{priceFormat(form.payableAmount)}}&nbsp;{{form.currency}}
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item :label="`已付${currencyName}金额`" prop="payedAmountHkd">
              {{priceFormat(form.payedAmountHkd)}}&nbsp;{{baseCurrency}}
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="汇兑损益" prop="exchangeGl">
              <div v-if="form.exchangeGl<=0" style="color: red;">
                <span>{{priceFormat(form.exchangeGl)}}&nbsp;{{baseCurrency}}</span>
              </div>
              <div v-else style="color: blue;">
                <span>{{priceFormat(form.exchangeGl)}}&nbsp;{{baseCurrency}}</span>
              </div>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 创建：只有上传 -->
        <div v-if="formType === 'create'">
          <el-row>
            <el-form-item label="杂费附件" prop="remark">
              <el-upload
                ref="Incidental"
                class="upload-demo"
                :headers="{ 'Authorization': token }"
                :action="action"
                :on-preview="handleIncidentalPreview"
                :on-remove="handleIncidentalRemove"
                :on-change="uploadIncidentalOnChange"
                :on-success="uploadIncidentalSuccess"
                :before-remove="beforeIncidentalRemove"
                :limit="5"
                :on-exceed="handleIncidentalExceed"
                :before-upload="beforeIncidentalUpload"
                :file-list="incidentalFileList"
                :auto-upload="false"
                multiple>
                <el-button slot="trigger" size="small" type="text">选取文件</el-button>
              </el-upload>
            </el-form-item>
          </el-row>
        </div>

        <!-- update 有上传 有下载 -->
        <div v-if="formType === 'update'">
          <el-row>
            <el-form-item label="杂费附件" prop="remark">
              <el-upload
                ref="Incidental"
                class="upload-demo"
                :headers="{ 'Authorization': token }"
                :action="action"
                :on-preview="handleIncidentalPreview"
                :on-remove="handleIncidentalRemove"
                :on-change="uploadIncidentalOnChange"
                :on-success="uploadIncidentalSuccess"
                :before-remove="beforeIncidentalRemove"
                :limit="5"
                :on-exceed="handleIncidentalExceed"
                :before-upload="beforeIncidentalUpload"
                :file-list="incidentalFileList"
                :auto-upload="false"
                multiple>
                <el-button slot="trigger" size="small" type="text">选取文件</el-button>
              </el-upload>
            </el-form-item>
          </el-row>
          <el-form-item>
            <div class="files-row">
              <div v-for="(item,index) in allIncidentalFiles">
                <el-row v-if="downFlag">
                  <div class="downFile_row">
                    <div class="left_file">
                      <i class="el-icon-document"></i>
                      <span>{{ item }}</span>
                    </div>
                    <div class="right_control" @click="handleIncidentalHidden(index)">
                      <i class="el-icon-close"></i>
                    </div>
                  </div>
                </el-row>
                <el-row v-if="downFlag">
                  <el-form-item label="          ">
                    <el-button size="small" type="text" @click="downloadIncidentalAttachmentFile(index)" v-hasPermi="['erp:b2bPurchaseOrder:file']"  >下载附件</el-button>
                  </el-form-item>
                </el-row>
              </div>
            </div>
          </el-form-item>
        </div>

        <!-- 审批/查看 只有下载 -->
        <div v-if="formType === 'check'">
          <el-form-item label="杂费附件"/>
          <el-form-item >
            <div class="files-row">
              <div v-for="(item,index) in allIncidentalFiles" >
                <div class="downFile_row" v-if="downFlag">
                  <div class="left_file">
                    <i class="el-icon-document"></i>
                    <span>{{ item }}</span>
                  </div>
                </div>
                <el-row>
                  <el-form-item>
                    <el-button size="small" type="text" @click="downloadIncidentalAttachmentFile(index)" v-hasPermi="['erp:b2bPurchaseOrder:file']"  >下载附件</el-button>
                  </el-form-item>
                </el-row>
              </div>
            </div>
          </el-form-item>
        </div>

        <!-- 创建：只有上传 -->
        <div v-if="formType === 'create'">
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
                :limit="5"
                :on-exceed="handleExceed"
                :before-upload="beforeUpload"
                :file-list="fileList"
                :auto-upload="false"
                multiple>
                <el-button slot="trigger" size="small" type="text">选取文件</el-button>
              </el-upload>
            </el-form-item>
          </el-row>
        </div>

        <!-- update 有上传 有下载 -->
        <div v-if="formType === 'update'">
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
                :limit="5"
                :on-exceed="handleExceed"
                :before-upload="beforeUpload"
                :file-list="fileList"
                :auto-upload="false"
                multiple>
                <el-button slot="trigger" size="small" type="text">选取文件</el-button>
              </el-upload>
            </el-form-item>
          </el-row>
          <el-form-item>
            <div class="files-row">
              <div v-for="(item ,index) in allUploadFiles">
                <el-row v-if="downFlag">
                  <div class="downFile_row">
                    <div class="left_file">
                      <i class="el-icon-document"></i>
                      <span>{{ item }}</span>
                    </div>
                    <div class="right_control" @click="handleHidden(index)">
                      <i class="el-icon-close"></i>
                    </div>
                  </div>
                </el-row>
                <el-row v-if="downFlag">
                  <el-form-item label="          ">
                    <el-button size="small" type="text" @click="downloadAttachmentFile(index)" v-hasPermi="['erp:b2bPurchaseOrder:file']"  >下载附件</el-button>
                  </el-form-item>
                </el-row>
              </div>
            </div>
          </el-form-item>
        </div>

        <!-- 审批/查看 只有下载 -->
        <div v-if="formType === 'check'">
          <el-form-item label="附件"/>
          <el-form-item >
            <div class="files-row">
              <div v-for="(item ,index) in allUploadFiles" >
                <div class="downFile_row" v-if="downFlag">
                  <div class="left_file">
                    <i class="el-icon-document"></i>
                    <span>{{ item }}</span>
                  </div>
                </div>
                <el-row>
                  <el-form-item>
                    <el-button size="small" type="text" @click="downloadAttachmentFile(index)" v-hasPermi="['erp:b2bPurchaseOrder:file']" >下载附件</el-button>
                  </el-form-item>
                </el-row>
              </div>
            </div>
          </el-form-item>
        </div>

        <el-row>
          <el-form-item label="备注" prop="remark">
            <el-input
              style="width:500px"
              type="textarea"
              :disabled="form.action === 'view' || form.action === 'approve' || form.action === 'confirm'"
              v-model="form.remark"
              placeholder="请输入备注"
              maxlength="200"
              :autosize="{ minRows: 2, maxRows: 4}"
            />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item style="width:97%" label="拒绝理由" v-if="form.status === 2" prop="rejectReason">
            <el-input style="width:500px" type="textarea" :disabled="true" v-model="form.rejectReason" maxlength="100"
                      placeholder="请输入拒绝理由" :autosize="{ minRows: 2, maxRows: 4}"
            />
          </el-form-item>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="操作人" v-if="form.action !== 'create' && form.action === 'view'" prop="creatorStr">
              <el-input v-model="form.creatorStr" :disabled="true" placeholder="请输入操作人" :formatter="creatorFormat"/>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="操作时间" v-if="form.action === 'view'" prop="createTime">
              <el-date-picker clearable style="width: 200px"
                              :disabled="true"
                              v-model="form.createTime"
                              type="datetime"
                              value-format="yyyy-MM-dd HH:mm:ss"
                              placeholder="操作时间"
              >
              </el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="审核人" v-if="form.action === 'view'" prop="approveStr">
              <el-input v-model="form.approveStr" :disabled="true"/>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="审核时间" v-if="form.action === 'view'" prop="approveTime">
              <el-date-picker clearable style="width: 200px"
                              :disabled="true"
                              v-model="form.approveTime"
                              type="datetime"
                              value-format="yyyy-MM-dd HH:mm:ss"
                              placeholder="选择审核时间"
              >
              </el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <!--   view  update approve created -->
      <el-row :gutter="10" class="mb8">
        <el-button type="primary" size="mini" v-if="form.action === 'view'||form.action === 'update'"
                   @click="toExpectReport()"
        >导出报表
        </el-button>
      </el-row>

      <div style="margin-top: 20px"></div>

      <!--      //添加修改或者是审批的弹框 表格-->
      <el-table v-loading="loading" :data="tableData"   max-height="350"
      >
        <el-table-column label="商品编号" align="center" prop="productId" width="90"/>
        <el-table-column label="商品名称" align="center" prop="productName" width="200"/>
        <el-table-column label="规格" align="center" prop="spData"  width="100"/>
        <el-table-column label="单位" align="center" prop="unitId" :formatter="unitFormat" width="90"/>
        <el-table-column label="包装数量" align="center" prop="packingQty" width="90"/>
        <el-table-column label="采购数量" align="center" prop="quantity" width="90"/>
        <el-table-column label="数量小计" align="center" prop="num" width="90">
          <template slot-scope="scope">
            {{ scope.row.packingQty * scope.row.quantity }}
          </template>
        </el-table-column>
        <!--   单价     -->
        <el-table-column :label="unitPriceLabel" align="center" prop="price" width="120" :formatter="priceFormat1"/>
        <!--   小计金额     -->
        <el-table-column :label="settlementBeforeLabel" align="center" prop="sumPrice" width="120" :formatter="priceFormat1"/>
        <!--   小计金额（本币）     -->
        <el-table-column :label="settlementLabel" align="center" prop="sumTransactionAmount" width="120" :formatter="priceFormat1"/>
        <!--   关税     -->
        <el-table-column :label="tariffAmountLabel" align="center"  width="120" prop="tariffAmount" :formatter="priceFormat1"/>
        <!--   小计关税     -->
        <el-table-column :label="tariffSumAmountLabel" align="center" prop="sumTariffAmount" width="120" :formatter="priceFormat1"/>
        <!--   杂费     -->
        <el-table-column :label="incidentalAmountLabel" align="center"  width="120" prop="incidentalAmountSum" :formatter="priceFormat1"/>
        <!--   小计杂费     -->
        <el-table-column :label="sumIncidentalAmountLabel" align="center" prop="sumIncidentalAmount" width="120" :formatter="priceFormat1"/>
        <!--   成本单价     -->
        <el-table-column :label="costPriceLabel" align="center" prop="costPrice" width="120" :formatter="priceFormat1"/>

        <el-table-column label="操作" align="center" width="160">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="primary"
              v-if="(form.action === 'create' || form.action === 'update')"
              @click="handleUpdateProduct(scope.row,scope.$index)"
            >修改
            </el-button>
            <el-button
              size="mini"
              type="primary"
              v-if="(form.action === 'approve' || form.action === 'view' || form.action === 'confirm')"
              @click="handleCheckTable(scope.row)"
            >查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div slot="footer" >

        <div class="sumAmount">
          <div class="footer-left">
            <p>
              <span>总箱数：{{sumBox}}</span>
              <span>总瓶数：{{sumBottle}}</span>
            </p>
            <p>
              <span>总交易金额：{{priceFormat1(null,null,sumOtherAmount,null)}} {{form.currency}} </span>
              <span>总交易金额：{{priceFormat1(null,null,sumLocalAmount,null)}} {{baseCurrency}}</span>
              <span>关税小计：{{priceFormat1(null,null,sumSingleTariff,null)}}{{baseCurrency}}</span>
              <span>总关税：{{priceFormat1(null,null,sumTariff,null)}}{{baseCurrency}}</span>
            </p>
            <p>
              <span>杂费小计：{{priceFormat1(null,null,sumSingleIncidental,null)}}{{baseCurrency}}</span>
              <span>总杂费：{{priceFormat1(null,null,sumIncidental,null)}}{{baseCurrency}}</span>
              <span>总成本金额：{{priceFormat1(null,null,sumCostPrice,null)}}{{baseCurrency}}</span>
            </p>
          </div>
          <div v-if="form.action === 'create' || form.action === 'update'">
            <el-button type="primary" @click="submitForm('form')" v-preventReClick :loading="submitLoading">保 存</el-button>
            <el-button @click="cancel">取 消</el-button>
          </div>
          <div v-if="form.status === 1 && form.action === 'approve' ">
            <el-button type="primary" @click="storageForm" v-preventReClick>审 核 通 过</el-button>
            <el-button @click="cancel">取 消</el-button>
          </div>
          <div v-if="form.status === 0 && form.action === 'confirm' ">
            <el-button type="danger" @click="rejectVisible = true" v-preventReClick>拒 绝</el-button>
            <el-button type="primary" @click="confirmForm" v-preventReClick>确 认</el-button>
            <el-button @click="cancel">取 消</el-button>
          </div>
        </div>
      </div>
    </el-dialog>

    <!--  审批拒绝弹窗    -->
    <el-dialog title="填写拒绝理由" :visible.sync="rejectVisible" append-to-body width="50%">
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

    <detail-dialog v-if="isMask" @setProduct="setProduct" :logo="productQueryParams" v-bind:z-index="1"
    ></detail-dialog>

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
      <div slot="footer" >
        <el-button @click="selectWarehouseTypeOpen = false">取 消</el-button>
        <el-button type="primary" @click="handleAdd()">下一步</el-button>
      </div>
    </el-dialog>

    <!-- 付款信息窗口-->
    <el-dialog :title="paymentTitle" :visible.sync="paymentOpen" :width="'75%'" append-to-body
               :before-close="handlePayFormClose" class="formDialog">
      <el-form ref="paymentApplyForm" :model="paymentApplyForm" label-width="120px" class="inline_form colorForm">
        <el-row>
          <el-col :xl="8" :lg="12" :md="12" :sm="12" :xs="12">
            <el-form-item label="内部采购单号" prop="purchaseOrderId">
              <div class="colorBox">{{paymentApplyForm.purchaseOrderId}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :xl="8" :lg="12" :md="12" :sm="24" :xs="24">
            <el-form-item label="交易币种" prop="currency">
              <div class="colorBox">{{paymentApplyForm.currency}}</div>
            </el-form-item>
          </el-col>
          <el-col :xl="8" :lg="12"  :md="12" :sm="24" :xs="24">
            <el-form-item label="总交易金额" prop="totalAmount">
              <div class="colorBox">{{priceFormat(paymentApplyForm.totalAmount)}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row v-if="paymentType == 'edit'">
          <el-col :xl="8" :lg="12" :md="12" :sm="24" :xs="24">
            <el-form-item label="已计划付款金额" prop="paymentAmountPlan">
              <div class="colorBox">{{priceFormat(paymentApplyForm.paymentAmountPlan)}}</div>
            </el-form-item>
          </el-col>
          <el-col :xl="8" :lg="12" :md="12" :sm="24" :xs="24">
            <el-form-item label="未计划付款金额" prop="unPaymentAmountPlan">
              <div class="colorBox" :class="{'unPayment':paymentApplyForm.unPaymentAmountPlan > 0}" v-if="paymentApplyForm.unPaymentAmountPlan > 0">
                {{priceFormat(paymentApplyForm.unPaymentAmountPlan)}}
              </div>
              <div class="colorBox" v-else>
                {{priceFormat(paymentApplyForm.unPaymentAmountPlan)}}
              </div>

            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <el-row class="mt5 mb5">
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          v-show="paymentType !=='view'"
          v-hasPermi="['erp:paymentPlan:add']"
          @click="handlePaymentPlan(null,'create',null)"
        >新 增
        </el-button>
      </el-row>
      <el-table :data="planData.filter(item=>item.delFlag===0)"
                :summary-method="getSummaries"
                :show-summary="paymentType == 'view'">

        <div v-if="paymentType !=='view'" >
          <el-table-column  prop="paymentId" label=序号 align="center" width="50">
            <template slot-scope="scope">
              <span>{{scope.$index+1}}</span>
            </template>
          </el-table-column>
        </div>
        <div v-if="paymentType ==='view'" >
          <el-table-column prop="id" label=计划编号 align="center" width="80" >
            <template slot-scope="scope">
              <span>{{scope.row.id}}</span>
            </template>
          </el-table-column>
        </div>
        <el-table-column prop="planPayDate" label="计划付款日期" align="center">
          <template slot-scope="scope">
            <span>{{parseTime(scope.row.planPayDate,'{y}-{m}-{d}')}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态"  v-if="paymentType == 'view'" align="center" width="100" >
          <template slot-scope="scope">
            {{paymentStatusFormat(scope.row)}}
          </template>
        </el-table-column>
        <el-table-column prop="payAmount" label="计划付款金额" align="center" width="100">
          <template slot-scope="scope">
            <span>{{priceFormat(scope.row.payAmount)}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="unPayAmount" label="待付款金额" align="center" width="110" >
          <template slot-scope="scope">
            <span>{{priceFormat(scope.row.unPayAmount)}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="applyAmount" label="已申请付款金额" align="center" width="120" >
          <template slot-scope="scope">
            <span>{{priceFormat(scope.row.applyAmount)}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="payedAmount" label="已付款金额" align="center" width="110" >
          <template slot-scope="scope">
            <span>{{priceFormat(scope.row.payedAmount)}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="fee" label="手续费" align="center" >
          <template slot-scope="scope">
            <span>{{priceFormat(scope.row.fee)}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="sumPrice" label="合计付款金额" align="center" >
          <template slot-scope="scope">
            <span>{{priceFormat(scope.row.sumPrice)}}</span>
          </template>
        </el-table-column>

        <el-table-column prop="exchangeHkd" :label=exchangeHkdLabel align="center" :formatter="rateFormat" width="120" />
        <el-table-column prop="amountHkd" :label=amountHkdLabel align="center" width="130" >
          <template slot-scope="scope">
            <span>{{priceFormat(scope.row.amountHkd)}}</span>
          </template>
        </el-table-column>
        <el-table-column align="center" label="操作" >
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="primary"
              v-show="paymentType !== 'view' && (scope.row.ifExists ===0 || scope.row.ifExists === 1 && scope.row.status!==2) "
              v-hasPermi="['erp:paymentPlan:edit']"
              @click="handlePaymentPlan(scope.row,'update',scope.row.unionId)"
            >编辑
            </el-button>
            <el-button
              size="mini"
              type="danger"
              v-hasPermi="['erp:paymentPlan:remove']"
              v-show="paymentType !== 'view' && scope.row.ifExists ===0 "
              @click="delPaymentPlan(scope.row.unionId)"
            >删除
            </el-button>
            <el-button
              size="mini"
              type="primary"
              v-show="paymentType === 'view'"
              v-hasPermi="['erp:paymentPlan:view']"
              @click="handlePlanView(scope.row)"
            >查看付款计划
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div slot="footer"  >
        <el-button type="primary" @click="submitPayment" v-if="paymentType == 'edit'" v-preventReClick :loading="submitLoading">保 存</el-button>
        <el-button @click="paymentOpen=false">关 闭</el-button>
      </div>

    </el-dialog>


    <el-dialog :title="paymentPlanTitle" :visible.sync="paymentPlanOpen" width="800px" append-to-body class="formDialog">
      <el-form ref="paymentPlanForm" :model="paymentPlanForm" :rules="paymentPlanFormRules" label-width="130px" class="inline_form colorForm">
        <el-row>
          <el-col :span="12">
            <el-form-item label="内部采购单号" prop="purchaseOrderId">
              <div class="colorBox">{{paymentPlanForm.purchaseOrderId}}</div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="交易币种" prop="currency">
              <div class="colorBox">{{paymentPlanForm.currency}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="总交易金额" prop="totalAmount">
              <div class="colorBox">{{priceFormat(paymentPlanForm.totalAmount)}}</div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="已计划付款金额" prop="paymentAmountPlan">
              <div class="colorBox">{{priceFormat(paymentPlanForm.paymentAmountPlan)}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="未计划付款金额" prop="unPaymentAmountPlan">
              <div class="colorBox">{{priceFormat(paymentPlanForm.unPaymentAmountPlan)}}</div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="已申请付款金额" prop="applyAmount">
              <div class="colorBox">{{priceFormat(paymentPlanForm.applyAmount)}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="已付款金额" prop="payedAmount">
              <div class="colorBox">{{priceFormat(paymentPlanForm.payedAmount)}}</div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="本次计划付款金额" prop="payAmount">
              <el-input
                placeholder="请输入本次计划付款金额"
                style="width: 160px"
                v-model="paymentPlanForm.payAmount"
                @input="checkPrice"
                clearable>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="计划付款日期" prop="planPayDate">
              <el-date-picker
                style="width: 160px"
                v-model="paymentPlanForm.planPayDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="选择日期">
              </el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="16">
            <el-form-item label="备注" prop="remark">
              <el-input
                type="textarea"
                :autosize="{ minRows: 2, maxRows: 4}"
                style="width: 540px"
                placeholder="请输入备注"
                v-model="paymentPlanForm.remark">
              </el-input>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <div slot="footer">
        <el-button type="primary" @click="savePaymentPlanForm" v-preventReClick :loading="submitLoading">保 存</el-button>
        <el-button @click="paymentPlanOpen=false">关 闭</el-button>
      </div>
    </el-dialog>

    <el-dialog title="查看付款计划" :visible.sync="applyOpen" width=800px append-to-body class="formDialog">
      <el-form ref="applyForm" :model="applyForm"  label-width="130px" class="inline_form colorForm">
        <el-row>
          <el-col :span="12">
            <el-form-item label="内部采购单号" prop="purchaseOrderId">
              <div class="colorBox">{{applyForm.purchaseOrderId}}</div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="交易币种" prop="currency">
              <div class="colorBox">{{applyForm.currency}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="总交易金额" prop="totalAmount">
              <div class="colorBox">{{priceFormat(applyForm.totalAmount)}}</div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="已计划付款金额" prop="applyAmount">
              <div class="colorBox">{{priceFormat(applyForm.totalAmount-applyForm.payAmount)}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="本次计划付款金额" prop="payAmount">
              <div class="colorBox">{{priceFormat(applyForm.payAmount)}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col >
            <el-form-item label="计划付款日期" prop="planPayDate">
              <div class="colorBox">{{parseTime(applyForm.planPayDate,'{y}-{m}-{d}')}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="已付款金额" prop="payedAmount">
              <div class="colorBox">{{priceFormat(applyForm.payedAmount)}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="未付款金额" prop="unPayAmount">
              <div class="colorBox">{{priceFormat(applyForm.unPayAmount)}}</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item :label="`基于${baseCurrency}的汇率`" prop="exchangeHkd">
              <div class="colorBox">{{applyForm.exchangeHkd}}</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="`${currencyName}付款金额`" prop="amountHkd">
              <div class="colorBox">{{priceFormat(applyForm.amountHkd)}}</div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="16">
            <el-form-item label="备注" prop="remark">
              <div class="colorBox">{{applyForm.remark}}</div>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer">
        <el-button @click="applyOpen=false">关 闭</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>

import {
  editOrder,
  approveOrder,
  rejectConfirm,
  getOrder,
  listOrder,
  exportReport,
  confirm,
} from '@/api/erp/b2bPurchaseOrder'
import {listSupplierForOptions} from '@/api/erp/supplier'
import B2bPurchaseOrderProductQuery from '@/views/erp/components/B2bPurchaseOrderProductQuery.vue'
import {listUnit} from '@/api/erp/unit'
import {listUser} from '@/api/system/user'
import {B2bPurchaseOrderPayStatus, B2bPurchaseOrderStatus, B2bPurchasePlatformType} from '@/enums/erp/B2bPurchaseOrderEnum.js'
import {getCurrencies} from '@/api/tx/currency.js'
import {getToken} from '@/utils/auth'
import {getSysConfigByConfigKey} from '@/api/system/config'
import {toFixed} from "@/utils/common";
import Big from "big.js";
import {savePurchasePlan} from "@/api/erp/purchasePaymentPlan";
import {getDetailByPurchaseId} from "@/api/erp/paymentPlan";
import {ErpPaymentPlanStatusOptions} from "@/enums/erp/ErpPayMentPlanEnums";
import {priceFormat} from "@/utils/amount";


export default {
  name: 'b2bPurchaseOrder',
  components: {
    'detail-dialog': B2bPurchaseOrderProductQuery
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
    var checkPayAmount = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('付款金额不能为空'))
      } else if (isNaN(value)) {
        callback(new Error('付款金额只能输入数字'))
      } else if (value <= 0) {
        callback(new Error('付款金额不能小于0.01或等于0'))
      } else {
        callback()
      }
    }

    const checkPlanPayAmount =(rule, value, callback) => {
      if (value === '') {
        callback(new Error('本次付款金额不能为空'))
      } else if (isNaN(value)) {
        callback(new Error('本次付款金额只能输入数字'))
      } else if (value <= 0) {
        callback(new Error('本次付款金额小于0.01或等于0'))
      } else if (value > this.paymentPlanForm.totalAmount) {
        callback(new Error('本次付款金额大于总交易金额'))
      }else if(value < this.paymentPlanForm.applyAmount){
        callback(new Error('本次付款金额小于已申请付款金额'))
      }else{
        callback();
      }
    }



    const checkPlanPayDate =(rule, value, callback) => {
      if(value){
        let endTime = new Date(value).getTime()
        let beginTime = new Date().getTime()
        if (endTime< beginTime) {
          callback(new Error("计划付款时间不能小于等于当天"));
        }
      }
      callback();
    }

    return {
      formType: '',
      isShowPayForm: true,
      fileData: {
        purchaseOrderPaymentId: Number
      },
      token: null,
      action: null,
      fileList: [],
      incidentalFileList: [],
      compressRadio: Number,
      fileMaxSize: Number,

      payDetail: {
        list: [],

        needToPayTotal: 0,
        defaultNeedToPayTotal: 0,

        currentPayAmount: 0,
        payedAmount: 0,
        needToPayAmount: 0,
        defaultPayedAmount: 0,
        defaultNeedToPayAmount: 0,
        defaultExchangeRate: 0,
        actualExchangeRate: null,
        defaultCurrency: '',
        defaultPayCurrency: process.env.VUE_APP_PLATFORM_TYPE !== 'CN' ? process.env.VUE_APP_BASE_CURRENCY : 'CNY',
        payStatus: null,

        payCurrencyName: '',
        exchangeRateLabel: '汇率',
        actualExchangeRateLabel: '实际汇率',
        defaultPayAmountLabel: '付款金额',
        payAmountLabel: '付款金额',
        defaultExchangeRateLabel: '汇率'
      },
      rateName: '汇率',
      currencyName: localStorage.getItem("currencyName"),
      defaultCurrencyName: process.env.VUE_APP_PLATFORM_TYPE !== 'CN' ? localStorage.getItem("currencyName") : '人民币',
      priceLabel: process.env.VUE_APP_PLATFORM_TYPE !== 'CN' ? `采购单价（${localStorage.getItem("currencyName")}）` : '采购单价（人民币）',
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
      orderList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 主键id字典
      idOptions: [],
      //供应商列表
      supplierOptions: [],
      //状态正常的供应商列表
      enableSupplierOptions: [],
      // 状态字典
      statusOptions: B2bPurchaseOrderStatus,
      paymentStatusOptions: ErpPaymentPlanStatusOptions,
      //弹出框数据
      tableData: [],
      //单位集合
      untilList: {},
      //操作人字典
      userOptions: {},
      tableDataIndex:null,
      //总瓶数
      sumBottle:0,
      //总箱数
      sumBox:0,
      //总外币小计金额
      sumOtherAmount:0,
      //总本地币别结算金额
      sumLocalAmount:0,
      //杂费小计
      sumSingleIncidental:0,
      //总杂费
      sumIncidental:0,
      incidentalAmountSum:0,
      sumSingleTariff:0,
      //总关税小计
      sumTariffAmount:0,
      //总关税
      sumTariff:0,
      //成本单价
      costPrice: 0,
      //成本单价总和
      sumCostPrice:0,
      //状态字典
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        id: null,
        supplierId: null,
        purchaseOrderSn: null,
        creator: null,
        approve: null,
        approveTime: null,
        status: null,
        rejectReason: null,
        completeTime: null,
        createBeginTime: null,
        createEndTime: null,
        approveBeginTime: null,
        approveEndTime: null,
        completeBeginTime: null,
        completeEndTime: null,
        warehouseType: null,
        title: null,
        payStatus: null,
      },
      // 表单参数
      form: {

      },
      // 表单校验
      rules: {
        title: [
          {required: true, message: '请输入标题', trigger: 'blur'}
        ],
        supplierId: [
          {required: true, message: '请选择供应商', trigger: 'change'}
        ],
        purchaseOrderSn: [
          {required: true, message: '内部采购单号不能为空', trigger: 'blur'}
        ],
        currency: [
          {required: true, message: '币种不能为空', trigger: 'blur'}
        ],
        exchangeRate: [
          {validator: checkExchangeRate, trigger: 'blur'}
        ],
      },
      payRules: {
        currency: [
          {required: true, message: '币种不能为空', trigger: 'blur'}
        ],
        exchangeRate: [
          {validator: checkExchangeRate, trigger: 'blur'}
        ],
        defaultAmount: [
          {validator: checkPayAmount, trigger: 'blur'}
        ]
      },
      selectDialogVisible: false,
      isMask: false,
      isUpdateAndView:false,
      productQueryParams: {},
      //明细列表记录数最大条数限制
      detailListLimit: 100,
      //审核拒绝弹窗
      rejectVisible: false,
      approveStatus: null,
      id: null,
      createTimeRange: [],
      approveTimeRange: [],
      completeTimeRange: [],
      submitLoading: false,
      purchaseId: null,
      currencyOptions: [],
      baseCurrency: process.env.VUE_APP_BASE_CURRENCY,
      //仓库类型字典
      warehouseTypeOptions: [],
      //原平台类型字典
      platformTypeOptions: B2bPurchasePlatformType,
      typeForm: {
        warehouseType: null
      },
      warehouseTypeRules: {
        warehouseType: [
          {required: true, message: '仓库类型不能为空', trigger: 'change'}
        ]
      },
      paymentPlanFormRules:{
        payAmount:[
          {validator: checkPlanPayAmount, trigger: 'blur'}
        ],
        planPayDate:[
          {validator: checkPlanPayDate, trigger: 'blur'}
        ]
      },
      selectWarehouseTypeOpen: false,
      paymentTitle: null,
      paymentOpen: false,
      paymentForm: {},
      paymentList: null,
      purchasePriceLabel: '交易金额',
      discountLabel: '折扣金额',
      unitPriceLabel:'小计金额',
      settlementBeforeLabel:'小计金额',
      settlementLabel: '小计金额（'+process.env.VUE_APP_BASE_CURRENCY+')',
      tariffAmountLabel:'关税',
      tariffSumAmountLabel:'小计关税',
      incidentalAmountLabel:'杂费',
      sumIncidentalAmountLabel:'小计杂费',
      costPriceLabel:'成本单价',
      currentRowId: '',
      addButtonDisable: false,
      purchaseOrderPayStatusOptions: B2bPurchaseOrderPayStatus,
      isDisable:false,
      discountPercentage:0,

      downFile: null,
      allUploadFiles:[],
      allIncidentalFiles:[],
      downFlag: true,
      applyData:[],
      planData:[],
      paymentApplyForm:{},
      paymentPlanOpen:false,
      applyOpen:false,
      paymentPlanForm:{},
      applyForm:{},
      paymentPlanTitle:'',
      paymentType:'',
      //process.env.VUE_APP_BASE_CURRENCY
      exchangeHkdLabel:`基于${process.env.VUE_APP_BASE_CURRENCY}的汇率`,
      amountHkdLabel:`付款金额（${process.env.VUE_APP_BASE_CURRENCY}）`,

    }
  },
  created() {
    this.token = getToken()
    this.action = process.env.VUE_APP_BASE_API + '/erp/settle/uploadFile'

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
    this.getCurrencyOptions()

    this.getList()
  },

  filters: {
    formatPurchaseOrderPayStatus(code) {
      for (const o of B2bPurchaseOrderPayStatus) {
        if (o.code === code) {
          return o.name
        }
      }
    }
  },
  methods: {
    downloadFile(row) {
      this.$confirm('是否确认下载付款凭证【付款单编号：' + row.id + '】', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function () {
        window.location.href = process.env.VUE_APP_BASE_API + '/erp/purchaseOrder/downloadPayCertificate?purchaseOrderPaymentId=' + row.id
      })
    },

    downloadAttachmentFile(index) {
      let paths = this.form.attachmentPath.split(",")
      let path = paths.find((v,i) => i === index)
      const id = this.form.id
      this.$confirm('是否确认下载附件【内部采购单号：' + id + '】', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function () {
        window.location.href = process.env.VUE_APP_BASE_API + '/erp/b2bPurchaseOrder/downloadAttachment?b2bPurchaseOrderId=' + id + "&" + "path=" + path + "&" + "downloadType=0"
      })
    },
    downloadIncidentalAttachmentFile(index) {
      let paths = this.form.incidentalAttachmentPath.split(",")
      let path = paths.find((v,i) => i === index)
      const id = this.form.id
      this.$confirm('是否确认下载杂费附件【内部采购单号：' + id + '】', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function () {
        window.location.href = process.env.VUE_APP_BASE_API + '/erp/b2bPurchaseOrder/downloadAttachment?b2bPurchaseOrderId=' + id + "&" + "path=" + path + "&" + "downloadType=1"
      })
    },
    resetSummary(){
      this.sumOtherAmount = 0
      this.sumLocalAmount=0
      this.sumTariffAmount = 0
      this.sumSingleTariff = 0
      this.sumTariff = 0
      this.sumSingleIncidental = 0
      this.sumIncidental = 0
      this.costPrice = 0
      this.sumCostPrice = 0
      this.sumBottle = 0
      this.sumBox = 0
    },

    summary() {
      this.resetSummary()
      if (this.tableData.length > 0) {
        this.tableData.forEach((item, index) => {
          //总交易金额
          this.sumOtherAmount = this.sumOtherAmount + Number(item.sumPrice)
          //总交易金额
          this.sumLocalAmount = this.sumLocalAmount + Number(item.sumTransactionAmount)
          //总瓶数
          this.sumBottle = this.sumBottle + Number(item.quantity) * Number(item.packingQty)
          //单支关税小计
          this.sumSingleTariff = this.sumSingleTariff + Number(item.tariffAmount)
          //总关税
          this.sumTariff = this.sumTariff + Number(item.tariffAmount) * Number(item.quantity)
          //杂费小计
          this.sumSingleIncidental = this.sumSingleIncidental + Number(item.incidentalAmountSum)
          //总杂费
          this.sumIncidental = this.sumIncidental + Number(item.sumIncidentalAmount)
          //总成本金额
          this.sumCostPrice = this.sumCostPrice + Number(item.sumTariffAmount)+ Number(item.sumIncidentalAmount)+ Number(item.sumTransactionAmount)
          }
        )
      }
      //总箱数
      // const xList =  this.tableData.filter(i=>i.productIsRemovable == 1).map(i=>Number(i.quantity))
      const mapArr = this.tableData.filter(t => +t.isRemovable === 1).map(i => +i.quantity);
      let  box  = mapArr.reduce((start,end)=>start+end,0)
      this.sumBox = box ? box : 0;
    },

    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    dialogClose() {
      this.allUploadFiles = []
      this.allIncidentalFiles = []
    },
    handleRemove(file) {
    },


    //------------上送杂费附件---------
    handleIncidentalRemove(file,fileList) {
      //fileList.remove()
    },
    handleIncidentalPreview(file) {
      console.log('handlePreview file', file)
    },
    handleIncidentalExceed(files, fileList) {
      this.$message.warning(`最多只能上传5个文件`)
    },
    async uploadIncidentalOnChange(file, fileList) {
      console.log('incidentalFileList',fileList)
      this.incidentalFileList = fileList
    },
    uploadIncidentalSuccess(response) {
      // console.log('response', response)
    },
    async beforeIncidentalUpload(file) {
    },
    beforeIncidentalRemove(file, fileList) {
      return this.$confirm(`是否确定移除 ${file.name}`)
    },
    //------------上送杂费附件---------


    handlePreview(file) {
      console.log('handlePreview file', file)
    },
    handleExceed(files, fileList) {
      this.$message.warning(`最多只能上传5个文件`)
    },
    async uploadOnChange(file, fileList) {
      console.log('fileList',fileList)
      this.fileList = fileList
    },
    uploadSuccess(response) {
      // console.log('response', response)
    },
    async beforeUpload(file) {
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
    // 审核人字典翻译
    approveFormat(row, column) {
      if (this.userOptions) {
        let values = this.userOptions.length
        for (let i = 0; i < values; i++) {
          if (this.userOptions[i].id === row.approve) {
            return this.userOptions[i].userName
          }
        }
        return row.approver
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
    getPlatformType(value) {
      for (const o of this.platformTypeOptions) {
        if (o.code === value) {
          return o.name
        }
      }
    },
    getCurrencyName(value){
      for (const o of this.currencyOptions) {
        if (o.currencyCode === value) {
          return o.currencyName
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
    //添加出库记录，增加行数
    handleStockOutAdd() {
      if (this.tableData.length >= this.detailListLimit) {
        this.msgError('商品不能超过' + this.detailListLimit + '种')
        return
      }
      /*if (!this.form.discountType) {
        this.msgInfo('请选择折扣类型')
        return
      }*/
      if (!this.form.currency) {
        this.msgError('请选择交易币种')
        return
      }
      if (!this.form.exchangeRate) {
        this.msgError('请选择汇率')
        return
      }
      /*if (this.form.discountType == 2) {
        this.msgInfo('请选择折扣类型')
        return
      }*/
      if (this.form.discountType == 0 && this.form.discountPercentage == 0) {
        this.msgError('请选择整单折扣百分比')
        return
      }
      if (this.form.discountType == 0) {
        this.discountPercentage = this.form.discountPercentage
      }else {
        this.discountPercentage = 0
      }

      //直接跳转选择商品页面
      this.productQueryParams = {
        pageNum: 1,
        action: 'created',
        warehouseType: this.form.warehouseType,
        currency: this.form.currency,
        discountType: this.form.discountType,
        discountPercentage: this.discountPercentage,
        exchangeRate: this.form.exchangeRate,
      };
      if (this.tableData.length > 0) {
        this.productQueryParams.tableDataList = this.tableData
      }
      //this.tableRowIndex = index
      /*this.selectDialogVisible = true;*/
      this.isMask = true

    },

    /** 查询【请填写功能名称】列表 */
    getList() {
      this.loading = true
      this.addDateRange(this.createTimeRange, this.approveTimeRange, this.completeTimeRange)
      listOrder(this.queryParams).then(response => {
        this.orderList = response.rows
        this.total = response.total
        this.loading = false
      })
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
    // 状态字典翻译
    statusFormat(row, column) {
      for (const o of B2bPurchaseOrderStatus) {
        if (o.code === row.status) {
          return o.name
        }
      }
    },
    //原平台类型
    platformTypeFormat(row, column){
      for(const o of B2bPurchasePlatformType){
        if (o.code === row.fromPlatformId) {
          return o.name
        }
      }
    },
    statusPayFormat(row, column) {
      for (const o of B2bPurchaseOrderPayStatus) {
        if (o.code === row.payStatus) {
          return o.name
        }
      }
    },
    planStatusFormat(row, column) {
      for (const o of B2bPurchaseOrderPayStatus) {
        if (o.code === row.status) {
          return o.name
        }
      }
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
        exchangeRate: null,
        payableAmount:null,
        exchangeGl:null,
        payedAmountHkd:null,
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
      this.createTimeRange = []
      this.approveTimeRange = []
      this.completeTimeRange = []
      this.handleQuery()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },

    /** 修改按钮操作 */
    handleUpdate(row) {
      this.formType = 'update'
      this.fileList = []
      this.incidentalFileList = []
      if (this.$refs.Attachment) {
        this.$refs.Attachment.clearFiles()
      }
      if (this.$refs.Incidental) {
        this.$refs.Incidental.clearFiles()
      }
      this.reset()
      this.tableData = []
      const id = row.id || this.ids
      this.submitLoading = false
      this.purchaseId = row.id
      let that = this
      getOrder(id).then(response => {
        if (response.data.originalSupplier == 'undefined') {
          response.data.originalSupplier = '';
        }
        that.form = response.data
        that.form.creatorStr = that.getUser(response.data.creator)
        that.tableData  = response.data.purchaseOrderDetailList
        that.form.action = 'update'
        that.open = true
        this.downFlag = true
        that.title = '修改【内部采购单】'
        that.currencyChange()
        this.handleAmountChange()

        if(this.form.incidentalAttachmentPath && this.form.incidentalAttachmentPath !== '') {
          let paths = this.form.incidentalAttachmentPath.split(",")
          for (let i = 0; i < paths.length; i++) {
            if (paths[i] && paths[i] !== '') {
              let exten = this.getFileExtension(paths[i])
              this.downFile = "杂费附件-内部采购单【"+ this.form.id + '】'+exten;
              this.allIncidentalFiles.push(this.downFile);
            }
          }
        }

        if(this.form.attachmentPath && this.form.attachmentPath !== '') {
          let paths = this.form.attachmentPath.split(",")
          for (let i = 0; i < paths.length; i++) {
            if (paths[i] && paths[i] !== '') {
              let exten = this.getFileExtension(paths[i])
              this.downFile = "附件-内部采购单【"+ this.form.id + '】'+exten;
              this.allUploadFiles.push(this.downFile);
            }
          }
        }
      })
    },

    getFileExtension(file) {
      let index = file.lastIndexOf('.');
      let exten = file.substr(index);
      return exten;
    },
    handleHidden(index) {
      // this.downFlag = false
      // this.form.attachmentPath = null
      let paths = this.form.attachmentPath.split(",")
      paths.splice(index,1)
      this.form.attachmentPath = paths.join(',')
      this.allUploadFiles.splice(index,1)

    },
    handleIncidentalHidden(index) {
      let paths = this.form.incidentalAttachmentPath.split(",")
      paths.splice(index,1)
      console.log('paths',paths)
      this.form.incidentalAttachmentPath = paths.join(',')
      console.log('this.form.incidentalAttachmentPath',this.form.incidentalAttachmentPath)
      this.allIncidentalFiles.splice(index,1)
      // this.downFlag = false
      // this.form.incidentalAttachmentPath = null
    },

    resetPaymentApplyForm() {
      this.paymentPlanForm={
        purchaseOrderId: null ,
        currency: null ,
        totalAmount: null ,
        paymentAmountPlan:null,
        unPaymentAmountPlan: null ,
        payAmount: null ,
        applyAmount:null,
        payedAmount:null,
        planPayDate:null,
        remark:null,
        unionId:null
      }
    },
    handleEditPayment(row) {
      this.resetApplyForm()
      this.paymentTitle = `编辑付款计划【内部采购单号${row.id}】`
      this.paymentType = 'edit'
      getDetailByPurchaseId(row.id, 1).then(res=>{
        const data = res.data
        console.log('data',data)
        this.paymentApplyForm = data
        this.planData = data.planList;
        this.planData.forEach((v,i)=> {
          v.unionId = 'u' + i
        })
        this.paymentOpen = true
      })

    },


    /**查看付款计划 /编辑付款计划 按钮*/
    handlePayment(row) {
      this.resetApplyForm()
      this.paymentTitle = `查看付款计划【内部采购单号${row.id}】`
      this.paymentType = 'view'
      getDetailByPurchaseId(row.id, 1).then(res=>{
        const data = res.data
        console.log('data',data)
        this.paymentApplyForm = data
        this.planData = data.planList;
        this.paymentOpen = true
      })
    },


    /** 审批按钮 */
    handleApprove(row) {
      this.formType = 'check'
      this.reset()
      this.fileList = []
      this.incidentalFileList = []
      if (this.$refs.Attachment) {
        this.$refs.Attachment.clearFiles()
      }
      if (this.$refs.Incidental) {
        this.$refs.Incidental.clearFiles()
      }
      this.tableData = []
      const id = row.id || this.ids
      getOrder(id).then(response => {
        if (response.data.originalSupplier == 'undefined') {
          response.data.originalSupplier = '';
        }
        this.form = response.data
        this.form.creatorStr = this.getUser(response.data.creator)
        this.tableData = response.data.purchaseOrderDetailList
        this.form.action = 'approve';
        this.open = true
        this.title = '审批【内部采购单】'
        this.currencyChange()
        this.handleAmountChange()

        if(this.form.incidentalAttachmentPath && this.form.incidentalAttachmentPath !== '') {
          let paths = this.form.incidentalAttachmentPath.split(",")
          for (let i = 0; i < paths.length; i++) {
            if (paths[i] && paths[i] !== '') {
              let exten = this.getFileExtension(paths[i])
              this.downFile = "杂费附件-内部采购单【"+ this.form.id + '】' + exten;
              this.allIncidentalFiles.push(this.downFile);
            }
          }
        }

        if(this.form.attachmentPath && this.form.attachmentPath !== '') {
          let paths = this.form.attachmentPath.split(",")
          for (let i = 0; i < paths.length; i++) {
            if (paths[i] && paths[i] !== '') {
              let exten = this.getFileExtension(paths[i])
              this.downFile = "附件-内部采购单【"+ this.form.id + '】' + exten;
              this.allUploadFiles.push(this.downFile);
            }
          }
        }
      })
    },

    /** 确认按钮 */
    handleConfirm(row) {
      this.formType = 'check'
      this.reset()
      this.fileList = []
      this.incidentalFileList = []
      if (this.$refs.Attachment) {
        this.$refs.Attachment.clearFiles()
      }
      if (this.$refs.Incidental) {
        this.$refs.Incidental.clearFiles()
      }
      this.tableData = []
      const id = row.id || this.ids
      getOrder(id).then(response => {
        if (response.data.originalSupplier == 'undefined') {
          response.data.originalSupplier = '';
        }
        this.form = response.data
        this.form.creatorStr = this.getUser(response.data.creator)
        this.tableData = response.data.purchaseOrderDetailList
        this.form.action = 'confirm';
        this.open = true
        this.title = '确认【内部采购单】'
        this.currencyChange()
        this.handleAmountChange()

        if(this.form.incidentalAttachmentPath && this.form.incidentalAttachmentPath !== '') {
          let paths = this.form.incidentalAttachmentPath.split(",")
          for (let i = 0; i < paths.length; i++) {
            if (paths[i] && paths[i] !== '') {
              let exten = this.getFileExtension(paths[i])
              this.downFile = "杂费附件-内部采购单【"+ this.form.id + '】' + exten;
              this.allIncidentalFiles.push(this.downFile);
            }
          }
        }

        if(this.form.attachmentPath && this.form.attachmentPath !== '') {
          let paths = this.form.attachmentPath.split(",")
          for (let i = 0; i < paths.length; i++) {
            if (paths[i] && paths[i] !== '') {
              let exten = this.getFileExtension(paths[i])
              this.downFile = "附件-内部采购单【"+ this.form.id + '】' + exten;
              this.allUploadFiles.push(this.downFile);
            }
          }
        }
      })
    },

    /** 查看按钮 */
    handleView(row) {
      this.formType = 'check'
      this.reset()
      this.tableData = []
      const id = row.id || this.ids
      this.purchaseId = row.id
      getOrder(id).then(response => {
        if (response.data.originalSupplier == 'undefined') {
          response.data.originalSupplier = '';
        }
        this.form = response.data
        this.form.creatorStr = this.getUser(response.data.creator)
        this.form.approveStr = this.getUser(response.data.approve)
        this.tableData = response.data.purchaseOrderDetailList
        this.form.action = 'view'
        this.open = true
        this.title = '查看【内部采购单】'
        this.currencyChange()
        this.handleAmountChange()

        if(this.form.incidentalAttachmentPath && this.form.incidentalAttachmentPath !== '') {
          let paths = this.form.incidentalAttachmentPath.split(",")
          for (let i = 0; i < paths.length; i++) {
            if (paths[i] && paths[i] !== '') {
              let exten = this.getFileExtension(paths[i])
              this.downFile = "杂费附件-内部采购单【"+ this.form.id + '】' + exten;
              this.allIncidentalFiles.push(this.downFile);
            }
          }
        }

        if(this.form.attachmentPath && this.form.attachmentPath !== '') {
          let paths = this.form.attachmentPath.split(",")
          for (let i = 0; i < paths.length; i++) {
            if (paths[i] && paths[i] !== '') {
              let exten = this.getFileExtension(paths[i])
              this.downFile = "附件-内部采购单【"+ this.form.id + '】' + exten;
              this.allUploadFiles.push(this.downFile);
            }
          }
        }
      })
    },
    /** 提交按钮 */
    submitForm() {
      // console.log('his.form.attachmentPath', this.form.attachmentPath);return;
      this.$refs['form'].validate(valid => {
        if (valid) {
          if (this.form.title == 0) {
            this.msgError('标题不能为空！')
            return
          }

          if (this.form.exchangeRate == 0) {
            this.msgError('汇率不能为0！')
            return
          }
          if (this.tableData === null || this.tableData === '' || this.tableData.length <= 0 || this.tableData < 0) {
            this.msgError('至少选择一种商品！')
            return
          }
          this.form.purchaseOrderDetailList = this.tableData;
          this.submitLoading = true
          let formData = new FormData()
          formData.append('action', this.form.action)
          formData.append('currency', this.form.currency)
          formData.append('exchangeRate', this.form.exchangeRate)
          formData.append('purchaseOrderDetailListJson', JSON.stringify(this.tableData))
          formData.append('purchaseOrderSn', this.form.purchaseOrderSn)
          if (this.form.remark && this.form.remark !== 'undefined') {
            formData.append('remark', this.form.remark)
          }
          formData.append('supplierId', this.form.supplierId)
          formData.append('title', this.form.title)
          formData.append('warehouseType', this.form.warehouseType)
          if (this.form.originalSupplier && this.form.originalSupplier !== 'undefined') {
            formData.append('originalSupplier', this.form.originalSupplier)
          }
          formData.append('incidentalAmount', this.form.incidentalAmount)
          // 修改
          if (this.form.id != null) {
            // 上传前文件校验杂费附件
            if (this.incidentalFileList.length > 0) {
             /* let fileNum = 0
              if (this.form.incidentalAttachmentPath || this.form.incidentalAttachmentPath !== '') {
                fileNum += this.form.incidentalAttachmentPath.split(",").length
              }*/

              for (const file of this.incidentalFileList) {
                if (file.size > this.fileMaxSize * 1024 * 1024) {
                  this.msgError('上传的杂费文件不能大于' + this.fileMaxSize + 'M')
                  this.submitLoading = false
                  return
                }

                if (file.raw.type !== 'image/jpeg' && file.raw.type !== 'image/jpg' && file.raw.type !== 'image/png'
                  && file.raw.type !== 'image/gif' && file.raw.type !== 'application/pdf') {
                  this.msgError('杂费附件只能上传 JPG，PNG 或 PDF 后缀的文件')
                  this.submitLoading = false
                  return
                }

                formData.append('incidentalFiles', file.raw)
              }
              if (this.form.incidentalAttachmentPath) {
                formData.append('incidentalAttachmentPath', this.form.incidentalAttachmentPath)
              }
            } else {
              formData.append('incidentalAttachmentPath', this.form.incidentalAttachmentPath)
            }

            // 上传前文件校验附件
            if (this.fileList.length > 0) {
              /*let pathNum = 0
              if (this.form.attachmentPath || this.form.attachmentPath !== '') {
                pathNum += this.form.attachmentPath.split(",").length
              }*/
              for (const file of this.fileList) {
                if (file.size > this.fileMaxSize * 1024 * 1024) {
                  this.msgError('上传文件不能大于' + this.fileMaxSize + 'M')
                  this.submitLoading = false
                  return
                }

                if (file.raw.type !== 'image/jpeg' && file.raw.type !== 'image/jpg' && file.raw.type !== 'image/png'
                  && file.raw.type !== 'image/gif' && file.raw.type !== 'application/pdf') {
                  this.msgError('附件只能上传 JPG，PNG 或 PDF 后缀的文件')
                  this.submitLoading = false
                  return
                }

                formData.append('files', file.raw)
              }
              if (this.form.attachmentPath) {
                formData.append('attachmentPath', this.form.attachmentPath)
              }
            } else {
              if (!this.form.attachmentPath || this.form.attachmentPath === ''){
                this.msgError('请上传附件')
                this.submitLoading = false
                return
              } else {
                formData.append('attachmentPath', this.form.attachmentPath)
              }
            }
            console.log('exchangeRate',this.form.exchangeRate)
            console.log('incidentalAmount',this.form.incidentalAmount)
            formData.append('id', this.form.id)
            editOrder(formData).then(response => {
              this.open = false
              this.msgSuccess('修改成功')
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
    handleDeleteTable(index) {
      this.$delete(this.tableData, index)
      this.summary()
    },
    setProductQueryParams(row) {
      this.productQueryParams = {
        purchaseOrderId:this.form.id,
        productId: row.productId,
        warehouseType: this.form.warehouseType,
        currency: this.form.currency,
        exchangeRate: this.form.exchangeRate,
        purchaseQuantity: row.quantity,
        tariffAmount: row.tariffAmount,
        price: row.price ,
        productSkuId:row.productSkuId,
        productIsRemovable:row.isRemovable,
        incidentalAmount:row.incidentalAmount,
        incidentalAmountSum:row.incidentalAmountSum,
        sumIncidentalAmount: row.sumIncidentalAmount
      }
    },
    // 修改某个商品
    handleUpdateProduct(row,index) {
      console.log('row', row);
      this.tableDataIndex = index
      this.setProductQueryParams(row)
      this.productQueryParams.action = 'update'
      this.isMask = true
      // this.isUpdateAndView=true
    },
    // 查看某个商品
    handleCheckTable(row){
      this.setProductQueryParams(row)
      this.productQueryParams.action = 'view'
      this.isMask=true
      //this.isUpdateAndView =true;
      /*this.selectDialogVisible =true
      this.isMask=true*/
    },

    dataCalculations(){
      if (this.tableData && this.tableData.length > 0) {
        for (let i = 0; i < this.tableData.length; i++) {
          let item = this.tableData[i];
          //小计金额
          item.sumPrice = (new Big(item.price).times(new Big(item.quantity))).toFixed(2);
          //小计金额（本币）
          item.sumTransactionAmount = (new Big(item.price).times(new Big(item.quantity)).times(new Big(this.form.exchangeRate)).toFixed(2));
          // item.sumPurchasePrice = (new Big(item.sumPrice).times(new Big(this.form.exchangeRate))).toFixed(2)
          item.sumTariffAmount = (new Big(item.tariffAmount).times(new Big(item.quantity))).toFixed(2);
          item.costPrice = (new Big(item.tariffAmount).plus(new Big(item.incidentalAmountSum)).plus(new Big(item.sumTransactionAmount).div(new Big(item.quantity)))).toFixed(2);
        }
      }
    },
    /**
     * sumTariffAmount 小计关税（本币）
     * sumIncidentalAmount: tableData某一项的小计杂费(当前平台币别)
     * sumTransactionAmount 小计金额（本币）
     */

    priceFormat1(row, cloumn,val, index){
      if (!isNaN(val)) {
        return Number(val).toFixed(2)
      }
      return val
    },

    toFixedPrice(value,num){
      if (value){
        return toFixed(value,num)
      }
      return 0;
    },
    //获取商品和规格值
    setProduct(data) {
      //this.selectDialogVisible = false
      // this.isUpdateAndView= false
      this.isMask =false
      if (data) {
        if (this.tableData.length > 0 && this.tableDataIndex!=null) {
          this.tableData.map((item,index)=>{
            if (index == this.tableDataIndex) {
              if (data.productSkuId != null) {
                item.productSkuId = Number(data.productSkuId);
                item.spData =data.spDataName
              }
              item.price = Number(data.price)
              item.transactionPrice = Number(data.transactionPrice)
              item.purchaseQuantity = Number(data.purchaseQuantity)
              item.tariffAmount = Number(data.tariffAmount)
              item.incidentalAmount = Number(data.incidentalAmount)
              item.discountPercentage = Number(data.discountPercentage)
              item.productIsRemovable = data.productIsRemovable
            }
          })
        }else{
          this.tableData.push(data);
        }
        this.dataCalculations()
        this.summary()
      }
    },

    //查询出user
    getUser(value) {
      if (this.userOptions) {
        let values = this.userOptions.length
        for (let i = 0; i < values; i++) {
          if (this.userOptions[i].id === value) {
            return this.userOptions[i].userName
          }
        }
        return value
      }
    },
    paymentStatusFormat(row, column) {
      return this.selectDictLabel(this.paymentStatusOptions, row.status);
    },
    //批准
    storageForm() {
      if (this.tableData === null || this.tableData === '' || this.tableData.length <= 0) {
        this.msgError('商品数量不能为空!,请修改商品数量')
        return
      }
      for (let i = 0; i < this.tableData.length; i++) {
        if (this.tableData[i].productId == null || this.tableData[i].productId === '') {
          this.msgInfo('请选择商品，不允许审核通过')
          return false
        }
      }
      this.approveStatus = 3
      this.id = this.form.id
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
      approveOrder(params).then(response => {
        loading.close()
        this.msgSuccess('审核成功')
        this.open = false
        this.getList()
      }).catch(() => {
        loading.close()
      })
    },
    //确认
    confirmForm() {
      if (this.tableData === null || this.tableData === '' || this.tableData.length <= 0) {
        this.msgError('商品数量不能为空!,请修改商品数量')
        return
      }
      // for (let i = 0; i < this.tableData.length; i++) {
      //   if (this.tableData[i].productId == null || this.tableData[i].productId === '') {
      //     this.msgInfo('请选择商品，不允许审核通过')
      //     return false
      //   }
      // }
      this.approveStatus = 1
      this.id = this.form.id
      let params = {
        id: this.form.id,
      }
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      confirm(params).then(response => {
        loading.close()
        this.msgSuccess('确认成功')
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
      this.id = this.form.id
      this.approveStatus = 2
      let params = {
        id: this.form.id,
        approveStatus: this.approveStatus,
        rejectReason: this.form.rejectReason
      }
      rejectConfirm(params).then(response => {
        this.msgSuccess('拒绝成功')
        this.open = false
        this.rejectVisible = false
        this.getList()
      })
    },
    cleanValue(value) {
      this.queryParams.id = value.replace(/[^\d]/g, '')
      return value.replace(/[^\d]/g, '')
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
    //导出采购单报表
    toExpectReport() {
      exportReport(this.purchaseId).then(response => {
        this.download(response.msg)
        this.msgSuccess('导出成功')
      })
    },
    getCurrencyOptions() {
      getCurrencies().then(response => {
        this.currencyOptions = response.data
      })
    },
    priceFormat(val) {
      return priceFormat(val)
    },
    rateFormat(row,column) {
      return this.toFixeds(row[column.property], 6)
    },

    handlePaymentAdd() {
      this.resetPaymentApplyForm()
      this.paymentPlanForm.purchaseOrderId =  this.paymentApplyForm.purchaseOrderId
      this.paymentPlanForm.currency =  this.paymentApplyForm.currency
      this.paymentPlanForm.totalAmount =  this.paymentApplyForm.totalAmount
      this.paymentPlanForm.paymentAmountPlan =  this.paymentApplyForm.paymentAmountPlan
      this.paymentPlanForm.unPaymentAmountPlan =  this.paymentApplyForm.unPaymentAmountPlan
      this.paymentPlanTitle = '新增付款计划'
      this.paymentPlanOpen = true

    },

    handlePaymentPlan(row,action,index) {
      this.resetPaymentApplyForm()
      this.paymentPlanForm.purchaseOrderId =  this.paymentApplyForm.purchaseOrderId
      this.paymentPlanForm.currency =  this.paymentApplyForm.currency
      this.paymentPlanForm.totalAmount =  this.paymentApplyForm.totalAmount

      if (action === 'create'){
        this.paymentPlanForm.paymentAmountPlan =  this.paymentApplyForm.paymentAmountPlan
        this.paymentPlanForm.unPaymentAmountPlan =  this.paymentApplyForm.unPaymentAmountPlan
        this.paymentPlanTitle = '新增付款计划'
      }else if (action === 'update') {
        let paymentAmountPlan =  Number(this.paymentApplyForm.paymentAmountPlan - row.payAmount)

        this.paymentPlanForm.paymentAmountPlan = paymentAmountPlan<=0 ? 0 : paymentAmountPlan
        this.paymentPlanForm.unPaymentAmountPlan = (Number(this.paymentApplyForm.unPaymentAmountPlan) + Number(row.payAmount)).toFixed(2)
        this.paymentPlanForm.planPayDate = row.planPayDate
        this.paymentPlanForm.payAmount = row.payAmount
        this.paymentPlanForm.applyAmount = row.applyAmount
        this.paymentPlanForm.payedAmount = row.payedAmount
        this.paymentPlanForm.remark = row.remark
        this.paymentPlanForm.unionId = index
        this.paymentPlanTitle = '编辑付款计划'
      }
      this.paymentPlanOpen = true
    },
    delPaymentPlan(code) {
      console.log('code',code)
      this.planData.forEach((item,i)=>{
        if (item.unionId === code) {
          item.delFlag = 1
        }
      })
      this.planDataCount()
    },


    handlePlanView(row) {
      this.applyForm = row
      this.applyForm.totalAmount =  this.paymentApplyForm.totalAmount
      this.applyForm.currency =  this.paymentApplyForm.currency
      this.applyOpen = true
    },

    resetApplyForm() {
      this.paymentApplyForm={
        purchaseOrderId: null ,
        currency: null ,
        totalAmount: null ,
        paymentAmountPlan: null ,
        unPaymentAmountPlan: null ,
      }
      this.planData = []
    },

    submitPayment() {

      if (this.planData.length<=0) {
        this.msgError("请创建采购支付计划！")
        return
      }

      let data =  new FormData();
      data.append("orderType", 1)
      data.append('purchaseOrderId', this.paymentApplyForm.purchaseOrderId)
      data.append('purchasePaymentPlanListStr',JSON.stringify(this.planData) )
      console.log('purchasePaymentPlanListStr',this.planData)
      if(this.paymentApplyForm.unPaymentAmountPlan > 0) {
        this.$confirm('您还有金额未设置付款计划, 是否继续?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          savePurchasePlan(data).then(res => {
            this.paymentOpen = false
            this.$message({
              type: 'success',
              message: '保存成功'
            });
            this.getList()
          })
        }).catch(() => {
          this.$message({
            type: 'info',
            message: '已取消'
          });
        });
      }else{
        savePurchasePlan(data).then(res => {
          this.msgSuccess("保存成功");
          this.paymentOpen = false
          this.getList()
        })
      }
    },

    currencyChange() {
      if (this.form.currency) {
        if (String(this.baseCurrency.trim()) == String(this.form.currency.trim())) {
          this.form.exchangeRate = 1
          this.isDisable = true
        }else{
          this.isDisable = false
        }
        this.unitPriceLabel = '单价(' + this.form.currency.trim() + ')'
        this.settlementBeforeLabel = '小计金额(' + this.form.currency.trim() + ')'
        this.tariffAmountLabel='关税('+ this.baseCurrency.trim() + ')'
        this.tariffSumAmountLabel ='小计关税('+ this.baseCurrency.trim() + ')'
        this.incidentalAmountLabel='杂费('+ this.baseCurrency.trim() + ')'
        this.sumIncidentalAmountLabel ='小计杂费('+ this.baseCurrency.trim() + ')'
        this.costPriceLabel ='成本单价('+ this.baseCurrency.trim() + ')'
        for (const o of this.currencyOptions) {
          if (o.currencyCode === this.form.currency) {
            this.rateName = '汇率（' + o.currencyName + '/' + this.defaultCurrencyName + '）'
            // '汇率（' + o.currencyName + '/' + this.defaultCurrencyName + '）'

            return
          }
        }
      } else {
        this.purchasePriceLabel = '交易金额'
      }
    },


    //杂费金额 或者 汇率变化 handle 处理函数
    handleAmountChange(value = 0, prop = '') {
      /*
        value : 杂费金额 或者 汇率
        tableData: 表格数据
        packingQty: 包装数量
        quantity: 采购数量
        sumPrice: 旧小计金额
        sumTransactionAmount: 小计金额(当前平台币别)
        incidentalAmountSum: tableData某一项的杂费(当前平台币别)
        sumIncidentalAmount: tableData某一项的小计杂费(当前平台币别)

        tableData每一项的杂费与小计杂费 计算公式为: 杂费金额 / (每一项项的包装数量 * 该项的采购数量) * 该项的采购数量
        tableData每一项的小计金额(当前平台币别) 计算公式为: 该项旧小计金额 * 汇率
      */
      let count = 0, totalAmount = 0;
      let amount = 0,amount2 = 0,amount3=0;
      this.tableData.forEach(t => {
        count += +(t.packingQty * t.quantity)
      })
      this.tableData.forEach((t, i) => {
        if(prop === 'incidentalAmount') {
          amount = +(value / count * t.packingQty).toFixed(2) //杂费
          totalAmount = +(amount * t.quantity).toFixed(2) //小计杂费
          // let amount = Big(new Big(t.packingQty).times(t.quantity).times(value)).toFixed(2)
          t.incidentalAmountSum = amount;
          t.sumIncidentalAmount = totalAmount;
        } else if(prop === 'exchangeRate') {
          // let amount = Big(new Big(t.sumPrice).times(value)).toFixed(2)
          amount = +(t.sumPrice * value).toFixed(2)
          t.sumTransactionAmount = amount;
        } else {
          amount = +(this.form.incidentalAmount / count * t.packingQty).toFixed(2) //杂费
          totalAmount = +(amount * t.quantity).toFixed(2) //小计杂费
          amount2 = +(t.sumPrice * this.form.exchangeRate).toFixed(2) //小计金额(当前平台币别)
          /* let amount1 = Big(new Big(t.packingQty).times(t.quantity).times(this.form.incidentalAmount)).toFixed(2)
          let amount2 = Big(new Big(t.sumPrice).times(this.form.exchangeRate)).toFixed(2); */
          t.incidentalAmountSum = amount;
          t.sumIncidentalAmount = totalAmount;
          t.sumTransactionAmount = amount2;
          // t.sumCostPrice = amount3;
        }
        //成本单价（本币）=交易单价（本币） + 关税（本币） + 杂费（本币）
        amount3 = +(t.tariffAmount+t.incidentalAmountSum+(t.sumTransactionAmount/t.quantity)).toFixed(2)
        t.costPrice = amount3;
      })
      // 改变统计金额
      this.summary()
    },

    // 根据字段进行输入限制
    checkPrice(value) {
      value = value.replace(/[^\d.]/g,'') //只能输入数字 与 .
      value = value.match(/^\d*(\.?\d{0,2})/g)[0] //只能输入两位小数
      return value;
    },
    savePaymentPlanForm() {
      this.$refs.paymentPlanForm.validate(valid => {
        if (valid) {
          const obj = this.paymentPlanForm
          let data = {
            payAmount: obj.payAmount,
            planPayDate: obj.planPayDate,
            remark: obj.remark,
            ifExists: 0,
            delFlag: 0,
          }
          if (this.planData && this.planData.length > 0 && obj.unionId != null) {
            this.planData.forEach((item, index) => {
              if (item.unionId == obj.unionId) {
                this.planData[index].payAmount = obj.payAmount
                this.planData[index].unPayAmount = Number((Number(this.planData[index].payAmount) - Number(this.planData[index].applyAmount)).toFixed(2))
                this.planData[index].planPayDate = obj.planPayDate
                this.planData[index].remark = obj.remark
              }
            });
          } else {
            let len = this.planData.length
            data.unionId= len>0?`u${len}`:'u0'
            this.planData.push(data);
          }
          this.planDataCount()
          this.paymentPlanOpen = false
        }
      });

    },
    planDataCount() {
      if (this.planData.length > 0) {
        const value =  this.planData.filter(i=>i.delFlag===0).map(i=> Number(i.payAmount));
        const val = value.reduce((start,end)=> start + end,0)
        this.paymentApplyForm.paymentAmountPlan = val
        this.paymentApplyForm.unPaymentAmountPlan = Number((this.paymentApplyForm.totalAmount - val).toFixed(2))
      }else{
        this.paymentApplyForm.paymentAmountPlan = 0
        this.paymentApplyForm.unPaymentAmountPlan = this.paymentApplyForm.totalAmount
      }
    },
    handlePayFormClose(done) {
      this.resetApplyForm()
      done()
    },

    tableRowClassName({row, rowIndex}) {
      row.index = rowIndex
    },
    /* handleClose(done) {
       if (this.$refs.Attachment) {
         this.$refs.Attachment.clearFiles()
       }
       done()
     },*/
    getSummaries(param) {
      const { columns, data } = param;
      const sums = [];
      columns.forEach((column, index) => {
        if (index === 0) {
          sums[index] = '合计';
          return;
        }

        if (index===1 || index===2 || index===9  || index===11) {
          sums[index] = '';
          return;
        }


        const values = data.map(item => Number(item[column.property]));
        if (!values.every(value => isNaN(value))) {
          sums[index] = values.reduce((prev, curr) => {
            const value = Number(curr);
            if (!isNaN(value)) {
              return  prev + curr;
            } else {
              return prev;
            }
          }, 0);
          // sums[index];
        }

        if (index!==1 && index!==2 && index!==9  && index!==11) {
          sums[index] =  this.priceFormat(sums[index]);
        }
        /*if (index === 10) {
          sums[index] = sums[index]+' HKD'
        }*/
      });



      return sums;
    }

  }
}
</script>
<style scoped lang="scss">
.dialog-footer{
  /* vertical-align:middle;*/
  text-align: left;
  line-height: 23px;
  display: flex;
  align-items: center;
  justify-content: space-between;

}
.sumAmount{
  display: flex;
  align-items: center;
  justify-content: space-between;
  .footer-left {
    text-align: left;
    p {
      margin: 5px 0;
      line-height: 1.5;
      box-sizing: border-box;
      span {
        margin-right: 20px;
      }
    }
  }
  &>div:nth-child(2) {
    display: flex;
  }
}

::v-deep .el-form-item__label-wrap {
  margin-left: 0px !important;
}
::v-deep .demo-dynamic {
  padding-left: 50px;
}
.files-row{
  display: flex;
  div:nth-of-type(n+2) {
    margin-left: 30px;
  }
}
.downFile_row {
  display: flex;
  align-items: center;
  font-size: 12px;
  cursor: pointer;
  max-width: 280px;
  /* background: #ccc; */
  &:hover {
    background: rgb(245,247,250);
  }
  i {
    font-size: 16px;
  }
  .left_file {
    flex: 1;
    i {
      margin-right: 10px;
    }
  }

  .right_control {
    text-align: center;
    padding: 0 10px;
  }
}

.unPayment {
  color: red;
  font-weight: bold;
}
</style>




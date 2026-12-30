<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="100px">
      <el-form-item label="进仓单编号" prop="id" >
        <el-input
          v-model="queryParams.id"
          placeholder="请输入进仓单编号"
          clearable
          @blur="cleanValue(queryParams.id)"
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="标题" prop="title" >
        <el-input
          v-model="queryParams.title"
          placeholder="请输入标题"
          clearable
          size="small"
        />
      </el-form-item>
      <el-form-item label="仓库" prop="warehouseId">
        <el-select v-model="queryParams.warehouseId" placeholder="请选择仓库" filterable clearable>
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
      <el-form-item label="供应商" prop="supplierId">
        <el-select v-model="queryParams.supplierId" placeholder="请选择供应商" filterable clearable>
          <el-option
            v-for="item in supplierOptions"
            :key="item.id"
            :label="item.name"
            :value="parseInt(item.id)">
            <span style="float: left">{{ item.name }}</span>
            <span style="float: right; color: #8492a6; font-size: 11px">{{ item.code}}</span>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="进仓类型" prop="inType">
        <el-select v-model="queryParams.inType" placeholder="请选择进仓类型" clearable size="small">
          <el-option
            v-for="dict in stockInTypeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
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
      <el-form-item label="采购送货单号" prop="deliveryInBillNumber">
        <el-input
          v-model="queryParams.deliveryInBillNumber"
          placeholder="请输入采购送货单号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="创建时间" prop="indateRange">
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
          v-hasPermi="['erp:in:add']"
        >新增</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="inList" >
      <!-- <el-table-column type="selection" width="55" align="center" /> -->
      <el-table-column label="进仓单编号" align="center" prop="id" />
      <el-table-column label="标题" align="center" prop="title" />
      <el-table-column label="仓库" align="center" prop="warehouseId" :formatter="warehouseIdFormat" />
      <el-table-column label="子仓库" align="center" prop="warehouseSubId" :formatter="warehouseSubIdFormat"/>
      <el-table-column label="供应商" align="center" prop="supplierId" :formatter="supplierIdFormat" />
      <el-table-column label="进仓类型" align="center" prop="inType" >
        <template slot-scope="scope">
          <span>{{scope.row.inType |inTypeStatus}}</span>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="inTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.inTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作人" align="center" prop="creator" :formatter="creatorFormat">
      </el-table-column>
      <el-table-column label="审核时间" align="center" prop="approveTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="审核人" align="center" prop="approver" :formatter="approverFormat" >
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat">
        <template slot-scope="scope">
          <span>{{ scope.row.status | formatStatus }}</span>
        </template>
      </el-table-column>
      <el-table-column label="拒绝理由" align="center" prop="rejectReason" >
        <template slot-scope="scope">
          <span>{{scope.row.rejectReason}}</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark"  >
        <template slot-scope="scope">
          <span>{{scope.row.remark}}</span>
        </template>
      </el-table-column>
      <el-table-column label="采购送货单号" align="center" prop="deliveryInBillNumber"  >
        <template slot-scope="scope">
          <span>{{scope.row.deliveryInBillNumber}}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="150">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            v-if="scope.row.status === 0"
            icon="el-icon-upload"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['erp:in:approver']"
          >审批</el-button>
          <el-button
            size="mini"
            type="text"
            v-if="scope.row.status === 0"
            icon="el-icon-edit"
            @click="handleUpdate2(scope.row)"
            v-hasPermi="['erp:in:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-close"
            v-if="scope.row.status === 1"
            @click="handleCancel(scope.row)"
            v-has-permi="['erp:in:cancel']"
          >取消</el-button>
          <el-button
            size="mini"
            type="text"
            v-if="scope.row.status != 0"
            icon="el-icon-view"
            @click="handleView(scope.row)"
            v-hasPermi="['erp:in:list']"
          >查看</el-button>
          <el-button
            size="mini"
            type="text"
            v-if="scope.row.status === 0 || scope.row.status === ''"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['erp:in:remove']"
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



    <!-- 添加修改或者是审批的弹框 -->
    <el-dialog :title="title" :visible.sync="open" width="80%" append-to-body>

      <el-form ref="stockInForm" :model="stockInForm" :rules="stockInFormRules" label-width="100px" :inline="true">
        <el-row>
          <el-form-item label="标题" prop="title" label-width="100px" >
              <el-input v-model="stockInForm.title" maxlength="200" style="width:500px" placeholder="请输入标题"
                        :disabled="stockInForm.action == 'view' || stockInForm.action =='approve'"  />
          </el-form-item>
        </el-row>
        <el-form-item label="仓库" prop="warehouseName" label-width="100px">
          <el-select v-model="stockInForm.warehouseId" placeholder="请选择仓库" disabled filterable>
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
        <el-form-item label="子仓库" prop="warehouseSubId" label-width="100px" >
          <el-select v-model="stockInForm.warehouseSubId" placeholder="请选择子仓库" disabled filterable>
            <el-option
              v-for="item in warehouseSubOptions"
              :key="item.key"
              :label="item.value"
              :value="parseInt(item.key)">
              <span style="float: left">{{ item.value }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="进仓类型" prop="inType">
          <el-select  v-model="stockInForm.inType" disabled  placeholder="请选择进仓类型"><!-- :disabled="status === 1 || status === 2 || (status === 0 && !isUpdateStockIn) " -->
            <el-option
              v-for="dict in inTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="parseInt(dict.dictValue)">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item  :label="labelName" prop="dnid" label-width="140px">
          <el-input v-model="stockInForm.dnid" maxlength="50" placeholder="请输入"
              :disabled="(stockInForm.action != 'update'  && stockInForm.action !='create') || (stockInForm.inType == 1 || stockInForm.inType == 3 || stockInForm.inType == 4 || stockInForm.inType === 0 || stockInForm.inType === 5 || stockInForm.inType === 6)"  />
        </el-form-item>
        <el-form-item label="供应商" prop="supplierId" v-if="stockInForm.inType == 0 || stockInForm.inType === 4 || stockInForm.inType === 5"><!--只有采购有供应商 -->
          <el-select  v-model="stockInForm.supplierId"   placeholder="请选择供应商"  :disabled="stockInForm.action == 'view' || stockInForm.action =='approve' || stockInForm.inType === 0 || stockInForm.inType === 4" >
            <el-option
              v-for="item in enableSupplierOptions"
              :key="item.id"
              :label="item.name"
              :value="parseInt(item.id)">
              <span style="float: left">{{ item.name }}</span>
              <span style="float: right; color: #8492a6; font-size: 11px">{{ item.code}}</span>
             </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="操作人" v-if="stockInForm.action !='create'" prop="createOpt">
          <el-input v-model="stockInForm.createOpt" :disabled="true" placeholder="请输入操作人" :formatter="creatorFormat" />
        </el-form-item>
        <el-form-item label="审核时间"  v-if="stockInForm.action == 'view'" label-width="100px" prop="approveTime" >
          <el-date-picker clearable size="small" style="width: 150px"
                          :disabled="true"
                          v-model="stockInForm.approveTime"
                          type="date"
                          value-format="yyyy-MM-dd"
                          placeholder="选择审核时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="审核人" v-if="stockInForm.action == 'view'" prop="approveOpt" label-width="100px" >
          <el-input v-model="stockInForm.approveOpt" :disabled="true" />
        </el-form-item >
        <el-form-item label="备注" style="width:97%"  prop="remark" label-width="100px">
          <el-input
            style="width:500px"
            type="textarea"
            :disabled="stockInForm.action == 'view' || stockInForm.action =='approve'"
            v-model="stockInForm.remark"
            placeholder="请输入备注"
            maxlength="200"
            :autosize="{ minRows: 2, maxRows: 4}" />
        </el-form-item><!-- :onkeyup="stockInForm.remark = stockInForm.remark.replace(/\s+/g,'')" -->
        <el-form-item style="width:97%"  label="拒绝理由" v-if="status === 2" prop="rejectReason" label-width="100px" >
          <el-input  style="width:500px" type="textarea" :disabled="true" v-model="stockInForm.rejectReason" maxlength="100" placeholder="请输入拒绝理由"  :autosize="{ minRows: 2, maxRows: 4}" />
        </el-form-item>
      </el-form>
      <el-row :gutter="10" class="mb8" v-if="stockInForm.action === 'view'">
        <el-button type="primary" size="mini"
                   @click="toExpectReport()"
        >导出报表
        </el-button>
        <el-button type="primary" size="mini"
                   @click="toExpectReportRfid()"
        >导出仓库明细
        </el-button>
        <el-button
          size="mini"
          type="primary"
          @click="handlePrintRfid()"
          v-if="(stockInForm.inType === 0 || stockInForm.inType === 5) && status === 1 && printRfidShow"
        >打印标签
        </el-button>
      </el-row>

      <el-dialog title="填写拒绝理由" :visible.sync="rejectVisible"   append-to-body width="50%"><!-- :onkeyup="rejectTextarea = rejectTextarea.replace(/\s+/g,'')" -->
        <el-input
          type="textarea"
          :autosize="{ minRows: 2, maxRows: 4}"
          maxlength="100"

          placeholder="请输入拒绝原因"
          v-model="rejectTextarea">
        </el-input>
        <div slot="footer" class="dialog-footer">
          <el-button  @click="rejectVisible = false">取 消</el-button>
          <el-button type="primary" @click="rejectForm">确 定</el-button>
        </div>
      </el-dialog>

      <div style="margin-top: 20px"></div>
      <el-button
        type="primary"
        icon="el-icon-plus"
        v-if="!((stockInForm.action =='view' || stockInForm.action=='approve' ) || (stockInForm.inType === 0 || stockInForm.inType == 1 || stockInForm.inType == 3 || stockInForm.inType === 4 || stockInForm.inType === 5 || stockInForm.inType === 6))"
        size="mini"
        @click="handleStockOutAdd"
        v-hasPermi="['erp:in:add']"
      >新 增</el-button>

      <!--      //添加修改或者是审批的弹框-->
      <el-table v-loading="loading" :data="tableData" @selection-change="handleSelectionChange">
        <!--        <el-table-column type="selection" width="55" align="center" />-->
        <el-table-column label="商品编号" align="center" prop="productId" width="90">
          <template slot-scope="scope">
            {{scope.row.productId}}
          </template>
        </el-table-column>
        <el-table-column label="商品" align="center" prop="productName" width="350">
          <template slot-scope="scope">
            <span v-show="(stockInForm.action =='view' || stockInForm.action=='approve' ) || (stockInForm.inType === 0 || stockInForm.inType == 1 || stockInForm.inType == 3 || stockInForm.inType === 4 || stockInForm.inType === 5 || stockInForm.inType === 6 )" >{{scope.row.productName}}</span>
            <span v-show="!((stockInForm.action =='view' || stockInForm.action=='approve' ) || (stockInForm.inType === 0 || stockInForm.inType == 1 || stockInForm.inType == 3 || stockInForm.inType === 4 || stockInForm.inType === 5 || stockInForm.inType === 6))"  @click="handleSelectProduct(scope.$index)" STYLE="cursor:pointer " >{{scope.row.productName}}</span>
            <i STYLE="cursor:pointer "  v-show="!((stockInForm.action =='view' || stockInForm.action=='approve' ) || (stockInForm.inType === 0 || stockInForm.inType == 1 || stockInForm.inType == 3 || stockInForm.inType === 4 || stockInForm.inType === 5 || stockInForm.inType === 6))" slot="suffix" @click="handleSelectProduct(scope.$index)" class="el-input__icon el-icon-search"></i>
          </template>
        </el-table-column>
        <el-table-column label="规格" align="center" prop="spData" :formatter="skuProductNameFormat" width="200" />
        <el-table-column label="单位" align="center" prop="unitId"  :formatter="unitFormat">
        </el-table-column>
        <el-table-column label="可进数量" align="center" prop="productCount" v-if="stockInForm.inType === 0" />
        <el-table-column label="进仓数量" align="center" prop="inNumber">
          <template slot-scope="scope">
            <el-input-number v-model="scope.row.inNumber" width="140" size="small"
                :disabled="stockInForm.action =='view' || stockInForm.action =='approve' || (stockInForm.inType == 1 || stockInForm.inType == 3 || stockInForm.inType === 4 || stockInForm.inType === 5 || stockInForm.inType === 6)"
                :min="min" :max="(stockInForm.action =='view' || stockInForm.action =='approve') ? 9999999999 : scope.row.productCount" ></el-input-number>
          </template>
        </el-table-column>
        <el-table-column label="操作"   align="center">
          <template slot-scope="scope">
            <el-button
              type="danger"
              v-if="(stockInForm.action =='create' || stockInForm.action =='update') && (stockInForm.inType === 2)"
              @click="handleDeleteTable(scope.$index)"
            >删除</el-button>
            <el-button
              size="mini"
              type="text"
              icon="el-icon-search"
              v-if="stockInForm.action == 'view'"
              @click="openRfidList(scope.row)"
            >查看仓库商品列表
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div slot="footer" v-if='stockInForm.action == "create"' class="dialog-footer">
        <el-button  @click="goBackCreate()">上一步</el-button>
        <el-button type="primary" @click="submitForm('stockInForm')" v-preventReClick >保 存</el-button><!--create stockIn -->
        <el-button  @click="cancel">取 消</el-button>
      </div>
      <div slot="footer" v-if="stockInForm.action =='update'" class="dialog-footer">
        <el-button type="primary" @click="updateForm('stockInForm')" v-preventReClick >保 存</el-button><!--update stockIn -->
        <el-button  @click="cancel">取 消</el-button>
      </div>
      <div slot="footer" v-if="status === 0 && stockInForm.action == 'approve' " class="dialog-footer">
        <el-button type="danger"  @click="rejectVisible = true" v-preventReClick >拒 绝</el-button>
        <el-button type="primary" @click="storageForm" v-preventReClick >审 核 通 过</el-button>
        <el-button  @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

     <el-dialog title="选择商品" :visible.sync="selectDialogVisible" append-to-body width="50%">
        <detail-dialog  v-if="isMask" @setProduct="setProduct" :logo="productQueryParams"  v-bind:z-index="1" ref="detailDialog"></detail-dialog>
      </el-dialog>

      <el-dialog title="选择仓库" :visible.sync="warehouseQueryVisible"  append-to-body width="50%">
        <warehouseQuery-dialog  @setWarehouse="setWarehouse" :logo="warehouseQueryParams" v-bind:z-index="1" ref="warehouseQuery"></warehouseQuery-dialog>
      </el-dialog>

    <el-dialog title="创建进仓单" :visible.sync="createOpen" width="400px" append-to-body>
      <el-form ref="form" :model="form"   :inline="true">
        <el-form-item label="仓库" prop="warehouseId" label-width="100px">
          <el-select v-model="form.warehouseId" placeholder="请选择仓库"  filterable @change="warehouseChange" >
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
          <el-select v-model="form.onlyWarehouseSubId" placeholder="请选择子仓库"  filterable clearable>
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
        <el-form-item label="进仓类型" prop="inType" label-width="100px">
          <el-select  v-model="form.inType"  >
            <el-option
              v-for="dict in inTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :disabled ="dict.disabled"
              :value="parseInt(dict.dictValue)" />
          </el-select>
        </el-form-item>
        <el-form-item label="退货单号" prop="deliveryInBillNumber" label-width="100px" v-if="form.inType==1"><!--退货进仓 -->
          <el-input placeholder="请输入退货单号" readonly :disabled="form.inType == 2" style="cursor:pointer;"
                    @focus="shopRefundOrderQuery" maxlength="50"  v-model="form.deliveryInBillNumber">
            <i slot="suffix" class="el-input__icon el-icon-search" @click="shopRefundOrderQuery"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="提货单编号" prop="deliveryInBillNumber" label-width="100px" v-if="form.inType==3"><!--自提进仓 -->
          <el-input placeholder="请输入提货单编号" readonly  style="cursor:pointer;"
                    @focus="takeDeilveryQuery" maxlength="50"  v-model="form.deliveryInBillNumber">
            <i slot="suffix" class="el-input__icon el-icon-search" @click="takeDeilveryQuery"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="内部采购单号" prop="deliveryOutBillNumber" label-width="100px" v-if="form.inType===4">
          <el-input placeholder="请输入内部采购单编号" readonly style="cursor:pointer;"
                    @focus="b2bOrderQuery" maxlength="50"  v-model="form.deliveryOutBillNumber">
            <i slot="suffix" class="el-input__icon el-icon-search" @click="b2bOrderQuery"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="采购送货单号" prop="purchaseDeliveryOrderNumber" label-width="100px" v-if="form.inType===0">
          <el-input placeholder="请输入采购送货单号" readonly style="cursor:pointer;"
                    @focus="purchaseOrderQuery" maxlength="50"  v-model="form.purchaseDeliveryOrderNumber">
            <i slot="suffix" class="el-input__icon el-icon-search" @click="purchaseOrderQuery"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="拆装单号" prop="disassembleNumber" label-width="100px" v-if="form.inType===5">
          <el-input placeholder="请输入拆装单号" readonly style="cursor:pointer;"
                    @focus="compositeDisassembleQuery" maxlength="50"  v-model="form.disassembleNumber">
            <i slot="suffix" class="el-input__icon el-icon-search" @click="compositeDisassembleQuery"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="退货单号" prop="deliveryInBillNumber" label-width="100px" v-if="form.inType===6">
          <el-input placeholder="请输入退货单号" readonly style="cursor:pointer;"
                    @focus="offlineRefundOrderQuery" maxlength="50"  v-model="form.deliveryInBillNumber">
            <i slot="suffix" class="el-input__icon el-icon-search" @click="offlineRefundOrderQuery"></i>
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitCreate()" v-preventReClick >下一步</el-button>
        <el-button  @click="cancelCreate">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog title="选择退货单" :visible.sync="applyOpen"  append-to-body width="80%">
      <shop-order-apply-component v-if="applyOpen" :queryParams=applyQueryParams @setApply="setApply"  ></shop-order-apply-component>
    </el-dialog>

    <el-dialog title="选择提货单" :visible.sync="takeDeilveryOpen"  append-to-body width="75%">
         <shop-order-take-delivery-component  v-if="takeDeilveryOpen" @setTakeDelivery="setTakeDelivery"
            :queryParams=takeDeliveryQueryParams ></shop-order-take-delivery-component>
    </el-dialog>

    <el-dialog title="选择内部采购单" :visible.sync="b2bOrderOpen" append-to-body width="75%">
      <b2b-order-query-component v-if="b2bOrderOpen" @setB2bPurchaseOrder="setB2bPurchaseOrder" :queryParams=b2bOrderQueryParams></b2b-order-query-component>
    </el-dialog>

    <el-dialog title="选择采购送货单" :visible.sync="purchaseDeliveryOrderOpen" append-to-body width="75%">
      <purchase-delivery-order-component v-if="purchaseDeliveryOrderOpen" @setPurchaseDeliveryOrder="setPurchaseDeliveryOrder" :queryParams=purchaseOrderQueryParams></purchase-delivery-order-component>
    </el-dialog>


    <el-dialog title="选择复合商品拆装单" :visible.sync="compositeDisassembleOpen" append-to-body width="75%">
      <composite-disassemble v-if="compositeDisassembleOpen" @setCompositeDisassemble="setCompositeDisassemble" :queryParams=compositeDisassembleQueryParams></composite-disassemble>
    </el-dialog>

    <el-dialog title="选择线下销售退货单" :visible.sync="offlineSalesRefundOpen" append-to-body width="75%">
      <offline-sales-refund v-if="offlineSalesRefundOpen" @setOfflineSalesRefund="setOfflineSalesRefund" :queryParams=offlineRefundOrderQueryParams></offline-sales-refund>
    </el-dialog>


    <!-- 查看RFID列表 -->
    <el-dialog title="进仓单仓库商品列表" :visible.sync="productRfidOpen"  append-to-body width="70%">
      <product-rfid-components v-if="productRfidOpen" type="stockIn" :detail="productRfidDetail"/>
      <span slot="footer" class="dialog-footer"/>
    </el-dialog>

    <el-dialog title="选择标签类型" :visible.sync="selectLabelTypeOpen" append-to-body width="30%">
      <el-form ref="printForm" :model="printParams" :rules="labelRules">
        <el-form-item label="标签类型" label-width="120px" prop="labelType">
          <el-select v-model="printParams.labelType" placeholder="请选择标签类型" clearable style="width: 240px;">
      <!-- printParams.labelType   -->
            <el-option
              v-for="dict in labelTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="dict.dictValue"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="selectLabelTypeOpen = false">取 消</el-button>
        <el-popover
          placement="top"
          width="160"
          v-model="visible"
          style="padding-left: 10px">
          <p>是否确认打印RFID标签?</p>
          <div style="text-align: right; margin: 0">
            <el-button size="mini" type="text" @click="visible = false">取消</el-button>
            <el-button type="primary" size="mini" @click="printRfid()" >确定</el-button>
          </div>
          <el-button slot="reference" type="primary">确定</el-button>
        </el-popover>
      </div>
    </el-dialog>

  </div>
</template>

<script>
  import { listIn,  delIn, createStockIn, getStockInById,getSkuList,rejectStockIn,addStorage,updateByStockIn, cancel, expectReport} from "@/api/erp/stockIn";
  import { getErpDetailListSizeLimit} from "@/api/erp/stockOut";
  import {listWarehouse} from "@/api/erp/warehouse";
  import {listUnit } from "@/api/erp/unit";
  import unitDialog from "@/views/erp/components/unit.vue";
  import productQuery from "@/views/erp/components/StockInProductQuery.vue";
  import warehouseQuery from "@/views/erp/components/WarehouseQuery.vue";
  import { listUser} from "@/api/system/user";
  import {getSinglProductList2} from "@/api/shop/productCombin";
  import shopOrderApplyComponent from "@/views/erp/components/shopOrderApplyComponent";
  import shopTakeDeliveryComponent from '@/views/erp/components/shopOrderTakeDeliveryComponent';
  import productRfidComponents from '@/views/erp/components/productRfidListComponents';
  import {listSupplierForOptions} from '@/api/erp/supplier';
  import { StockInStatusEnum } from '@/enums/erp/ErpStockInEnum'
  import b2bPurchaseOrderComponent from '@/views/erp/components/B2bPurchaseOrderComponent'

  import PurchaseDeliveryOrderComponent from '@/views/erp/components/PurchaseDeliveryOrderComponent'
  import {listWarehouseSub } from "@/api/erp/warehouseSub";

  import { toPrintRfid, queryTotalPrintStatus } from '@/api/erp/rfid'
  import compositeDisassembleComponent from '@/views/erp/components/CompositeDisassembleComponent'
  import { exportProducts } from '@/api/erp/warehouseProducts'
  import offlineSalesRefundOrder from "@/views/erp/components/offlineSalesRefundOrder";
  import {getConfigValue} from "@/api/system/config";


  export default {
    name: "StockInIndex",
    components: {
      "detail-dialog": productQuery,
      "warehouseQuery-dialog": warehouseQuery,
      "unitDialog-dialog": unitDialog,
      "shop-order-apply-component": shopOrderApplyComponent,
      "shop-order-take-delivery-component": shopTakeDeliveryComponent,
      productRfidComponents,
      "b2b-order-query-component": b2bPurchaseOrderComponent,
      "purchase-delivery-order-component":PurchaseDeliveryOrderComponent,
      "composite-disassemble": compositeDisassembleComponent,
      "offline-sales-refund": offlineSalesRefundOrder
    },
    data() {
      var checkWarehouseName = (rule, value, callback) => {
        // alert(this.stockInForm.warehouseId)

        if (this.stockInForm.warehouseId ==='') {
          return callback(new Error('请选择仓库'));
        }
        return callback()

      };
      return {
        // 遮罩层
        loading: true,
        // 选中数组
        ids: [],
        // 非单个禁用
        isMask:false,
        //进仓时间
        inTime:'',
        //进仓表id
        stockInId:'',
        //操作人
        createOpt:'',
        //审核时间
        approveTime:'',
        //审核人
        approveOpt:'',
        //送货单号名称
        labelName:'',
        //状态
        status:'',
        //送货单
        dnid: null,
        //拒绝理由
        rejectReason: null,
        inType: null,
        //单元名称
        unitName:'',
        //仓库名称
        warehouseName:'',
        //单位集合
        untilList:'',
        warehouseType:'',
        //显示仓库弹框
        warehouseQueryVisible:false,
        single: true,
        // 非多个禁用
        multiple: true,
        // 显示搜索条件
        showSearch: true,
        //显示单位弹框
        untilVisible:false,
        //操作人
        userOptions:[],
        //入仓类型
        inTypeOptions:[],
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
        //仓库弹出仓查询参数
        warehouseQueryParams:{},
        //商品id
        productId:null,
        //表格行的下标
        tableRowIndex:'',
        //确定按钮的显示
        isAddStockIn:false,
        //规格弹框
        selectDialogAttribute:false,
        selectDialogVisible:false,
        //查询商品弹出框的查询条件
        productQueryParams:{},
        // 总条数
        total: 0,
        //弹出框数据
        tableData:[],
        // 【请填写功能名称】表格数据
        inList: [{}],
        // 弹出层标题
        title: "",
        // 是否显示弹出层
        open: false,
        // 进仓ID字典
        idOptions: [],
        // 全部仓库ID字典
        warehouseIdOptions: [],
        enableWarehouseIdOptions:[],
        onlyWarehouseSubOptions:[],
        // 出仓时间字典
        outTimeOptions: [],
        //商品集合
        productList:[],
        // 操作人字典
        creatorOptions: [],
        // 审核时间字典
        approveTimeOptions: [],
        // 审核人字典
        approverOptions: [],
        // 状态：0->创建；1->已批准；2->拒绝；字典
        statusOptions: StockInStatusEnum,
        //查询规格表
        skuList:[],
        //显示拒绝理由
        rejectVisible:false,
        // 拒绝理由字典
        rejectReasonOptions: [],
        //拒绝后弹框填写的拒绝原因
        rejectTextarea:'',
        // 附言字典
        remarkOptions: [],
        // 出仓送货单号字典
        deliveryOutBillNumberOptions: [],
        // 进仓类型字典
        stockInTypeOptions: [],
        // 进仓ID字典
        stockInIdOptions: [],
        // 创建时间字典
        createTimeOptions: [],
        //控制拒绝后的信息
        isReject:false,
        indateRange:[],
        approvedateRange:[],
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          warehouseId: null,
          warehouseSubId: null,
          status: null,
          deliveryInBillNumber: null,
          inType:null,
          stockInType: null,
          stockInId: null,
          type: null,
        },
        //详情表单参数
        stockInForm:{
          remark: null,
          warehouseName: null,
          inType: null,
          supplierId:null,
          slaveStockOutId: null,
          warehouseSubId: null,
          title:null,
        },
        //表单验证
        stockInFormRules:{
          title: [
            {required: true, message: "标题不能为空", trigger: "blur"}
          ],
          inType: [
            {required: true, message: "采购送货单号不能为空", trigger: "blur"}
          ],
          dnid:[
            {required: true, message: "不能为空", trigger: "blur"}
          ],
          supplierId:[{required: true, message: "供应商不能为空", trigger: "blur"}],
          warehouseSubId: [
            {required: true, message: "子仓库不能为空", trigger: "change"}
          ]
        },
        // 表单参数
        form: {warehouseId:null,onlyWarehouseSubId:null, inType:null, deliveryInBillNumber:null, supplierId: null, fromPlatformId: null},
        //创建 对话框
        createOpen: false,
        deliveryInBillNumberTitle : '采购送货单号',
        //退货单选择框
        applyOpen : false,
        applyQueryParams : {warehouseId: null, status: null},
        // 表单校验
        rules: {},
        //提货单查询窗口
        takeDeilveryOpen : false,
        takeDeliveryQueryParams : {warehouseId: null, status:null,stockOutStatus:1},
        //明细列表记录数最大条数限制
        detailListLimit : 50,
        productRfidOpen : false,
        productRfidDetail : null,
        //供应商列表
        supplierOptions:[],
        //状态正常的供应商列表
        enableSupplierOptions:[],
        //内部采购弹窗
        b2bOrderOpen: false,
        //内部采购弹窗搜索条件
        // b2bOrderQueryParams: {warehouseId: null, status:1, stockOutStatus:1, slaveWarehouseId: null},
        b2bOrderQueryParams: {warehouseId: null, slaveWarehouseId: null},
        //采购单弹窗
        purchaseOrderOpen: false,
        //采购送货单
        purchaseDeliveryOrderOpen:false,
        purchaseOrderQueryParams: {status: 1, warehouseType: null},
        min: 1,
        //子仓库字典
        warehouseSubOptions: [],
        //打印参数
        printParams: {
          labelType: null,
          productCode: null,
          stockInId: null,
        },
        labelRules: {
          labelType:[
            {required: true, message: "标签类型不能为空", trigger: "change"}
          ]
        },
        //选择标签类型窗口
        selectLabelTypeOpen: false,
        visible: false,
        labelTypeOptions: null,
        printRfidShow: true,

        //复合商品窗口
        compositeDisassembleOpen: false,
        compositeDisassembleQueryParams:{status: 1},
        offlineRefundOrderQueryParams: {warehouseId: null, status: 2, sourceType: 2, queryType: 1},
        offlineSalesRefundOpen: false,
        /*subWarehouseShow: true,*/
        //加盟商仓库ID
        franchiseeWarehouseId:null,

      };
    },
    created() {
      //获取打印标签类型
      this.getDicts("sys_rfid_label_type").then(response => {
        this.labelTypeOptions = response.data;
        this.printParams.labelType = this.labelTypeOptions[0].dictValue
      });

          //获取进仓单状态
      // this.getDicts("erp_stock_in_status").then(response => {
      //   this.statusOptions = response.data;
      // });

      if (this.$route.query.type == 8) {
        this.queryParams.inType = "3"
        this.queryParams.type = 8
      }

      this.getList();

      //获取仓库类型
      this.getDicts("sys_warehouse_type").then(response => {
        this.warehouseTypeOptions = response.data;
        //获取仓库列表
        this.getWarehouseOptions(this.warehouseTypeOptions);
      });



      this.getDicts("erp_stock_in_type").then(response => {
        this.inTypeOptions = response.data;
        //国内仓开启进仓线下销售退货
        // if (process.env.VUE_APP_PLATFORM_TYPE !== 'SG') {
          this.inTypeOptions = this.inTypeOptions.filter((item) => {
            // if (item.dictValue !== "6") {
              return true
            // }
          })
        // }
        this.stockInTypeOptions = response.data;
      });

      listUser().then(response => {
        this.userOptions = response.rows;
      });
      // getSinglProductList2
      /* getSinglProductList2(this.listQuery).then(response => {
        this.productList = response.rows;
      }); */
      /* getSkuList().then(response => {
        this.skuList = response.data;
      }); */
      listUnit(this.listQuery).then(response => {
        this.untilList = response.rows;
      });

      //获取加盟商id
      getConfigValue('franchisee.warehouse.id').then(response=>{
        // console.log('getConfigKeyUnverified',response.msg)
        this.franchiseeWarehouseId = response.msg
      })

      this.getErpDetailListSizeLimit();
      //获取供应商列表
      this.getSupplierListOptions();
    },
    filters:{
      formatStatus(code) {
        for (const o of StockInStatusEnum) {
          if (code === o.code) {
            return o.name;
          }
        }
      },
      createdStatus(value){
        if (value === 0){
          return"已创建";
        }else if (value === 1){
          return "已批准"
        }else if (value === 2){
          return "已拒绝"
        }
      },
      inTypeStatus(value){
        if (value === 0){
          return"采购送货";
        }else if (value === 1){
          return "退货"
        }else if (value === 2){
          return "其他"
        } else if (value === 3){
          return "自提退仓"
        } else if (value === 4){
          return "内部采购"
        } else if (value === 5) {
          return "复合商品拆装"
        } else if (value === 6) {
          return "线下销售退货"
        }
      }
    },
    methods: {
      statusFormat(row, column) {
        return this.selectDictLabel(this.statusOptions, row.status);
      },
      //清空商品详情
      emptyWarehouse(){
       // alert("")
        // if (value){
        //   this.$confirm('切换仓库会导致以下商品被清空', "警告", {
        //     confirmButtonText: "确定",
        //     cancelButtonText: "取消",
        //     type: "warning"
        //   }).then(function() {
        //     return delIn(ids);
        //   }).then(() => {
        //     this.getList();
        //     this.msgSuccess("删除成功");
        //   })
        // }
      },
      /** 查询【请填写功能名称】列表 */
      getList() {
        this.loading = true;
        listIn(this.addDateRange(this.queryParams,this.indateRange,this.approvedateRange)).then(response => {
          this.inList = response.rows;
          console.log('this.inList',this.inList)
          this.total = response.total;
          this.loading = false;
        });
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
      //获取仓库信息
      setWarehouse(data){
        if (data.status === 0) {
          this.msgError(data.name + '是无效的，请重新选择！');
          return;
        }
        this.stockInForm.warehouseType = data.type;
        if (this.stockInForm.warehouseName){
          if (this.stockInForm.warehouseName != data.name){
            this.tableData = [
              {
                productId:null,
                skuStockId: null,
                modelName:'',
                productName:'',
                unitName:'',
                inNumber:'',
                price:'0',
                unitId:null,
                productSn: '',
              }
            ]
            this.stockInForm.warehouseId = data.id;
            this.stockInForm.warehouseName = data.name;
          }
        }else {
          this.stockInForm.warehouseId = data.id;
          this.stockInForm.warehouseName = data.name;
        }
        this.warehouseQueryVisible = false;

      },
      handleSelectWarehouse(){
        this.warehouseQueryParams.status=1;
        this.warehouseQueryVisible = true;
      },
      //获取商品和规格值
      setProduct(data){
        if (this.tableData.length > 0 ) {
          var len = this.tableData.length;
          var rowObj = null;
          for (var i= 0; i < len;i++) {
            rowObj = this.tableData[i];
            if (data.productSku) {
              if (data.product.id == rowObj.productId
                && data.productSku.id == rowObj.skuStockId) {
                this.msgError(data.product.name + "己在列表中。");
                return;

              }
            } else {
              if (data.product.id == rowObj.productId) {
                this.msgError(data.product.name + "己在列表中。");
                return;

              }
            }

          }
        }
        console.log('set product ', data.product);
        console.log('set product sku ', data.productSku);
        /* this.tableData[ this.tableRowIndex].productId = data.product.id;
        this.tableData[ this.tableRowIndex].productName = data.product.name;
        if (data.productSku) {
          this.tableData[ this.tableRowIndex].skuStockId = data.productSku.id;
          this.tableData[ this.tableRowIndex].spData = data.productSku.spDataName;
          this.tableData[this.tableRowIndex].price = data.productSku.costPrice ? data.productSku.costPrice : 0;
        } else {
          this.tableData[ this.tableRowIndex].skuStockId = null;
          this.tableData[ this.tableRowIndex].spData = '';
          this.tableData[this.tableRowIndex].price = data.product.costPrice ? data.product.costPrice : 0;
        }


        this.tableData[ this.tableRowIndex].unitId = data.product.unit; */

        let obj = {
          productId: data.product.id,
          productName: data.product.name,
          unitId: data.product.unit,
          inNumber: 1
        }
        if(data.productSku) {
          obj.skuStockId = data.productSku.id;
          obj.spData = data.productSku.spDataName;
          obj.price = data.productSku.costPrice ? data.productSku.costPrice : 0;
        }else {
          obj.skuStockId = null
          obj.spData = ''
          obj.price = data.product.costPrice ? data.product.costPrice : 0;
        }
        this.tableData.push(obj)
        this.selectDialogVisible =  false;
      },
      //添加出库记录，增加行数
      handleStockOutAdd(){

        if (this.tableData.length >= this.detailListLimit) {
           this.msgInfo("商品不能超过" + this.detailListLimit +"种。");
           return;
        }
        if(this.form.inType !== 2) {
          this.tableData.push(
            {
              productId:'',
              productName:'',
              skuStockId:'',
              unitName:'',
              spData:'',
              inNumber:'',
              price:'0',
              unitId:''
            }
          )
        } else {
          this.handleSelectProduct()
        }
      },
      //选择商品
      handleSelectProduct(index){
        // this.getDialogList();
        // this.$refs.detailDialog.dialogVisible = false;
        //
        // this.$refs.detailDialog.close;
        this.productQueryParams = {};
        if (this.stockInForm.warehouseId ==='') {

          this.msgError("请先选择仓库！");
          return;
        }
        this.productQueryParams.warehouseType = this.stockInForm.warehouseType;
        console.log('handleSelectProduct   ' + this.productQueryParams.warehouseType);
        // this.tableRowIndex = index;
        this.selectDialogVisible = true;
        this.isMask = true;
      },
      //选择商品table 数据
      handleSelectionChange(selection) {
        this.multipleSelection = selection;
      },
      handleSelectDialogConfirm(){
        this.selectDialogVisible =  false;
      },
      // 仓库ID字典翻译
      warehouseIdFormat(row, column) {
        if (this.warehouseIdOptions){
          let len = this.warehouseIdOptions.length;
          for (let i=0;i<len;i++){
            if (this.warehouseIdOptions[i].key == row.warehouseId){
              return this.warehouseIdOptions[i].value;
            }
          }
          return row.warehouseId;
        }

        return this.selectDictLabel(this.warehouseIdOptions, row.warehouseId);
      },
      // 子仓库ID字典翻译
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
      supplierIdFormat(row, column) {
        if (this.supplierOptions){
          let len = this.supplierOptions.length;
          for (let i=0;i<len;i++){
            if (this.supplierOptions[i].id == row.supplierId){
              return this.supplierOptions[i].name;
            }
          }
          return row.supplierId;
        }
        return '';
      },
      // 操作人字典翻译
      creatorFormat(row, column) {
        if (this.userOptions){
          let values=this.userOptions.length;
          for (let i=0;i<values;i++){
            if (this.userOptions[i].id == row.creator){
              return this.userOptions[i].userName
            }
          }
          return row.creator;
        }
      },
      // 审核人字典翻译
      approverFormat(row, column) {
        if (this.userOptions){
          let values=this.userOptions.length;
          for (let i=0;i<values;i++){
            if (this.userOptions[i].id == row.approver){
              return this.userOptions[i].userName
            }
          }
          return row.approver;
        }
      },
      skuProductNameFormat(row, column) {
        var spData = '';
        if (row.spData) {
          try{
            var obj = eval(row.spData);
            for (var i=0; i<obj.length;i++) {
              spData = spData +  obj[i].key + ': ' + obj[i].value + ' ';
            }

            if (spData) {
              return spData;
            } else {
              return row.spData;
            }
          } catch(error){
            return row.spData;
          }
        }


      },
      //单位字典翻译
      unitFormat(row, column){
        if (row.unitId) {
          //显示单位
          for (let n=0;n<this.untilList.length;n++){
            if (this.untilList[n].id == row.unitId){
              return  this.untilList[n].name;
            }
          }

        }

        return  '';
      },
      // 取消按钮
      cancel() {
        this.open = false;
        this.reset();
      },
      addDateRange(params, dateRange,dateRange2) {
        var search = params;
        search.inBeginTime = "";
        search.inEndTime = "";
        if (null != dateRange && '' != dateRange) {
          search.inBeginTime = dateRange[0];
          search.inEndTime = dateRange[1];
        }
        var search = params;
        search.approverBeginTime = "";
        search.approverEndTime = "";
        if (null != dateRange2 && '' != dateRange2) {
          search.approverBeginTime = dateRange2[0];
          search.approverEndTime = dateRange2[1];
        }
        return search;
      },
      // 表单重置
      resetStockInForm(){
        this.stockInForm = {
          approveOpt:null,
          approveTime:null,
          createOpt:null,
          dnid:null,
          inTime:null,
          inType:null,
          rejectReason:null,
          remark:null,
          warehouseId:null,
          warehouseName:null,
          warehouseType:null,
          supplierId : null
        }
      },
      reset() {
        this.form = {
          id: null,
          warehouseId: null,
          inTime: null,
          inTimeEnd: null,
          creator: null,
          approveTime: null,
          approveTimeEnd: null,
          approver: null,
          status: 0,
          rejectReason: null,
          remark: null,
          deliveryOutBillNumber: null,
          stockInType: null,
          stockInId: null,
          createTime: null
        };
        this.resetForm("form");
        this.queryParams.inTimeEnd = null;
        this.queryParams.approveTimeEnd = null;
      },
      /** 搜索按钮操作 */
      handleQuery() {
        this.queryParams.pageNum = 1;
        this.getList();
      },
      /** 重置按钮操作 */
      resetQuery() {
        this.resetForm("queryForm");
        this.indateRange = [];
        this.approvedateRange = [];
        this.queryParams.type = null;
        this.queryParams.inType = null;
        this.handleQuery();
      },
      // 多选框选中数据
     /* handleSelectionChange(selection) {
        this.ids = selection.map(item => item.id)
        this.single = selection.length!==1
        this.multiple = !selection.length
      },*/
      /** 新增按钮操作 */
      handleAdd() {

        this.form={warehouseId:null,onlyWarehouseSubId:null, inType:null,deliveryInBillNumber : null};
        this.createOpen = true;
      },
      //查看进仓
      handleView(row){
        this.reset();
        const id = row.id || this.ids
        this.stockInId = id;
        this.stockInForm.action='view';
        this.printRfidShow = true;
        let that = this;
        getStockInById(id).then(response => {
          //表单重置
          that.stockInForm.title = response.data.title;
          that.stockInForm.approveOpt = this.getUser(response.data.approveOpt);
          that.stockInForm.approveTime = response.data.approveTime;
          that.stockInForm.createOpt = this.getUser(response.data.createOpt);
          that.stockInForm.dnid = response.data.dnid;
          that.stockInForm.inTime = response.data.inTime;
          that.stockInForm.inType = response.data.inType;
          that.stockInForm.rejectReason = response.data.rejectReason;
          that.stockInForm.remark = response.data.remark;
          that.status = response.data.status;
          that.stockInForm.warehouseId = response.data.warehouseID;
          that.stockInForm.warehouseName =  response.data.warehouseName;
          that.stockInForm.warehouseType = response.data.type;
          that.stockInForm.supplierId = response.data.supplierId;
          that.stockInForm.purchaseOrderSn = response.data.purchaseOrderSn;
          that.stockInForm.warehouseSubId  = response.data.warehouseSubId;
          that.tableData = JSON.parse(response.data.stockInDetails) ;
          console.log('JSON.parse(response.data.stockInDetails', response.data.stockInDetails);
          console.info('response.data.printCount ' + response.data.printCount);
          if (response.data.printCount === 0) {
            that.printRfidShow = false
          }

          if (that.tableData){
            for (let i=0;i<that.tableData.length;i++){
              if (that.tableData[i].inNumber - that.tableData[i].printCount > 0) {
                that.printRfidShow = true;
              }
              //显示商品名称
              for (let j=0;j<that.productList.length;j++){
                if (that.productList[j].id == that.tableData[i].productId){
                  that.tableData[i].productName = that.productList[j].name;
                  //显示规格
                  for (let k=0;k<that.skuList.length;k++){
                    if (that.skuList[k].id == this.tableData[i].skuStockId){
                      let sp = JSON.parse(that.skuList[k].spData);
                      let sku='';
                      if (sp){
                        for (let l=0;l<sp.length;l++){
                          sku =sku+"   "+ sp[l].key +":"+sp[l].value;
                        }
                        that.tableData[i].spData = sku;
                      }
                    }
                  }
                }
              }
            }
          }
          if (that.stockInForm.inType === 0) {
            this.labelName = '采购送货单号'
          } else if (that.stockInForm.inType === 4) {
            this.labelName = '内部采购单号'
          } else if (that.stockInForm.inType === 2) {
            this.labelName = '其他单号'
          } else if (that.stockInForm.inType === 1) { //退货进仓
            this.labelName = '退货单号'
          } else if (that.stockInForm.inType === 3) { //自提退货
            this.labelName = '提货单号'
          } else if (that.stockInForm.inType === 5) {
            this.labelName = '拆装单号'
          }
          // this.form = response.data;
           console.info('this.printRfidShow ' + this.printRfidShow + '   ' + this.stockInForm.inType + '   ' + this.status + '  ' + this.stockInForm.action);
          that.open = true;
          that.title = "查看进仓单";
        });
      },
      /** 审核按钮操作 */
      handleUpdate(row) {
        this.reset();
        const id = row.id || this.ids
        this.stockInId = id;
        this.stockInForm.action = 'approve';
        getStockInById(id).then(response => {
          //表单重置
          console.log('handleUpdate;;;',response.data)
          this.stockInForm.title = response.data.title;
          this.stockInForm.approveOpt = this.getUser(response.data.approveOpt);
          this.stockInForm.approveTime = response.data.approveTime;
          this.stockInForm.createOpt = this.getUser(response.data.createOpt);
          this.stockInForm.dnid = response.data.dnid;
          this.stockInForm.inTime = response.data.inTime;
          this.stockInForm.inType = response.data.inType;
          this.stockInForm.rejectReason = response.data.rejectReason;
          this.stockInForm.remark = response.data.remark;
          this.status = response.data.status;
          this.stockInForm.warehouseId = response.data.warehouseID;
          this.stockInForm.warehouseName =  response.data.warehouseName;
          this.stockInForm.warehouseType = response.data.type;
          this.stockInForm.supplierId = response.data.supplierId;
          this.tableData = JSON.parse(response.data.stockInDetails) ;
          this.stockInForm.purchaseOrderSn = response.data.purchaseOrderSn;
          this.stockInForm.warehouseSubId  = response.data.warehouseSubId;
          // if (this.tableData){
          //   for (let i=0;i<this.tableData.length;i++){
          //     //显示商品名称
          //     for (let j=0;j<this.productList.length;j++){
          //       if (this.productList[j].id == this.tableData[i].productId){
          //         this.tableData[i].productName = this.productList[j].name;
          //         //显示规格
          //         for (let k=0;k<this.skuList.length;k++){
          //           if (this.skuList[k].id == this.tableData[i].modelNo){
          //             let sp = JSON.parse(this.skuList[k].spData);
          //             let sku='';
          //             if (sp){
          //               for (let l=0;l<sp.length;l++){
          //                 sku =sku+"   "+ sp[l].key +":"+sp[l].value;
          //               }
          //               this.tableData[i].modelName = sku;
          //             }
          //           }
          //         }
          //       }
          //     }
          //   }
          // }
          if (this.stockInForm.inType === 0) {
            this.labelName = '采购送货单号'
          } else if (this.stockInForm.inType === 4) {
            this.labelName = '内部采购单号'
          } else if (this.stockInForm.inType === 2) {
            this.labelName = '其他单号'
          } else if (this.stockInForm.inType === 1) {
            this.labelName = '退货单号'
          } else if (this.stockInForm.inType === 5) {
            this.labelName = '拆装单号'
          }
          // this.form = response.data;
          this.open = true;
          this.title = "审批";
        });
      },
      //修改
      handleUpdate2(row){
        // this.reset();
        this.stockInForm = {dnid: '', remark:'',supplierId:null, title: null, warehouseSubId:null};
        const id = row.id || this.ids
        this.stockInId = id;
        this.stockInForm.dnid = null;
        this.stockInForm.action='update';
        getStockInById(id).then(response => {
          this.stockInForm.title = response.data.title;
          this.stockInForm.approveOpt = this.getUser(response.data.approveOpt);
          this.stockInForm.approveTime = response.data.approveTime;
          this.stockInForm.createOpt = this.getUser(response.data.createOpt);
          this.stockInForm.dnid = response.data.dnid;
          this.stockInForm.inTime = response.data.inTime;
          this.stockInForm.inType = response.data.inType;
          this.stockInForm.rejectReason = response.data.rejectReason;
          this.stockInForm.remark = response.data.remark;
          this.stockInForm.status = response.data.status;
          this.stockInForm.warehouseId = response.data.warehouseID;
          this.stockInForm.warehouseName =  response.data.warehouseName;
          this.stockInForm.warehouseType = response.data.type;
          this.stockInForm.supplierId = response.data.supplierId;
          this.tableData = JSON.parse(response.data.stockInDetails) ;
          this.stockInForm.purchaseOrderSn = response.data.purchaseOrderSn;
          this.stockInForm.warehouseSubId  = response.data.warehouseSubId;
          console.log('handle update in type : ',this.tableData);
          console.log('handle update in type : ' + this.stockInForm.inType);

          if (this.stockInForm.inType === 0) {
            this.labelName = '采购送货单号'
          } else if (this.stockInForm.inType === 4) {
            this.labelName = '内部采购单号'
          } else if (this.stockInForm.inType === 2) {
            this.labelName = '其他单号'
          } else if (this.stockInForm.inType === 1) {
            this.labelName = '退货单号'
          } else if (this.stockInForm.inType === 5) {
            this.labelName = '拆装单号'
          }

          if (this.stockInForm.inType === 0) {
            this.min = 0;
          }
          // this.form = response.data;
          this.open = true;
          this.title = "修改";
        });
      },
      //修改按钮
      updateForm(stockInForm){
        this.$refs[stockInForm].validate((valid) => {
          if (valid){


            //采购进仓
            if (this.stockInForm.inType == 0 && this.stockInForm.supplierId == null){
              this.msgInfo('请选择供应商。');
              return;
            }

            if (this.tableData === null || this.tableData === '' || this.tableData.length<=0 || this.tableData < 0){
              this.msgError("至少选择一种商品！");
              return;
            }

            var productIdIsNull=0;
            let inNumberIsNull = 0;
            for (var i = 0;i<this.tableData.length;i++){
              if (this.tableData[i].productName.length>0){
                productIdIsNull = 1;
                /*if (this.tableData[i].price){
                  if(this.tableData[i].price == 0){
                    this.msgError("商品编号为["+this.tableData[i].productId+"]的商品，采购价不能为0！");
                    return;
                  }
                }else {
                  if(this.tableData[i].price == 0) {
                    this.msgError("Id为[" + this.tableData[i].productId + "]的商品，采购价不能为0！");
                    return;
                  }
                  this.msgError("商品编号为[" + this.tableData[i].productId + "]的商品，采购价不能为空！");
                  return;
                }*/
                if (this.stockInForm.inType === 4) {
                  if (!this.tableData[i].inCostPrice || this.tableData[i].inCostPrice <= 0) {
                    this.msgError('进仓成本价只能输入大于0的数字')
                    return
                  }
                }

                if (this.stockInForm.inType === 0) {
                  if (this.tableData[i].inNumber === 0 || this.tableData[i].inNumber === '') {
                    inNumberIsNull++;
                  }
                }else {
                  if (this.tableData[i].inNumber) {

                  } else {
                    if (this.tableData[i].inNumber != 0) {
                      this.msgError("商品编号为[" + this.tableData[i].productId + "]的商品，进仓数量不能为空！");
                      return;
                    }
                  }
                }

              }
            }
            if (productIdIsNull === 0){
              this.msgError("至少选择一种商品！");
              return;
            }

            if (inNumberIsNull === this.tableData.length) {
              this.msgError("至少要有一件商品进仓数量不为0！");
              return;
            }

            if (this.stockInForm.inType === 0) {
              let record = null
              for (let i = 0; i < this.tableData.length; i++) {
                record = this.tableData[i]
                if (record.inNumber > record.productCount) {
                  this.msgError("进仓不能大于可用数量");
                  return;
                }
              }
            }

            if (this.stockInForm.dnid == null  || this.stockInForm.dnid ==''){
              if (this.stockInForm.inType == 0) {
                this.msgInfo("请输入采购送货单号。");
              } else if (this.stockInForm.inType == 2) {
                this.msgInfo("请输入其他单号。");
              }

              return;
            }
            if (this.stockInForm.remark == null || this.stockInForm.remark.trim()  == '') {
              this.stockInForm.remark == '';
            }

            var updateObj = {stockInId : this.stockInId};
            updateObj.warehouseID = this.stockInForm.warehouseId;
            updateObj.inType = this.stockInForm.inType;
            updateObj.dnid  = this.stockInForm.dnid;
            updateObj.remark = this.stockInForm.remark;
            updateObj.stockInDetailList = this.tableData;
            updateObj.supplierId = this.stockInForm.supplierId;
            updateObj.warehouseSubId = this.stockInForm.warehouseSubId;
            updateObj.title = (this.stockInForm.title ? this.stockInForm.title : '');
            /*
            console.info('this.stockInForm.remark  ' + this.stockInForm.remark );
            let params = new URLSearchParams();
            params.append('stockInId', this.stockInId);
            params.append('warehouseID', this.stockInForm.warehouseId);
            params.append('inTime', this.parseTime(this.stockInForm.inTime, '{y}-{m}-{d}'));
            // params.append('createOpt', this.stockInForm.createOpt);
            params.append('approveTime',  this.parseTime(this.stockInForm.approveTime, '{y}-{m}-{d}'));
            params.append('status', this.status);
            params.append('rejectReason', this.stockInForm.rejectReason);
            params.append('remark', this.stockInForm.remark);
            params.append('dnid', this.stockInForm.dnid);
            params.append('inType', this.stockInForm.inType);
            params.append('stockInDetails',JSON.stringify(this.tableData));
            */
            const loading = this.$loading({
              lock: true,
              text: 'Loading',
              spinner: 'el-icon-loading',
              background: 'rgba(0, 0, 0, 0.7)'
            });
            updateByStockIn(updateObj).then(response => {
              loading.close();
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            }).catch(() => {
              loading.close();
            });
          }
        });

      },
      /** 提交按钮 */
      submitForm(stockInForm) {
        this.$refs[stockInForm].validate((valid) => {
          if (valid){

             if (this.stockInForm.inType == 0 && this.stockInForm.supplierId == null) {
              this.msgInfo('请选择供应商。');
              return;
            }
            if (this.stockInForm.dnid == null  || this.stockInForm.dnid ==''){
              if (this.stockInForm.inType == 0) {
                this.msgInfo("请输入采购送货单号。");
              } else if (this.stockInForm.inType == 2) {
                this.msgInfo("请输入其他单号。");
              }

              return;
            }

            if (this.tableData === null || this.tableData === '' || this.tableData.length<=0 || this.tableData < 0){
              this.msgError("至少选择一种商品！");
              return;
            }
            var productIdIsNull=0;
            let inNumberIsNull = 0;
            for (var i = 0; i < this.tableData.length; i++) {
              if (this.tableData[i].productName.length > 0) {
                productIdIsNull = 1;
                /*if (this.tableData[i].price) {
                  if (this.tableData[i].price === '0') {
                    this.msgError("商品编号为[" + this.tableData[i].productId + "]的商品，采购价不能为0！");
                    return;
                  }
                } else {
                  if (this.tableData[i].price === '0') {
                    this.msgError("商品编号为[" + this.tableData[i].productId + "]的商品，采购价不能为0！");
                    return;
                  }
                  this.msgError("商品编号为[" + this.tableData[i].productId + "]的商品，采购价不能为空！");
                  return;
                }*/

                if (this.stockInForm.inType === 4) {
                  if (!this.tableData[i].inCostPrice || this.tableData[i].inCostPrice <= 0) {
                    this.msgError('进仓成本价只能输入大于0的数字')
                    return
                  }
                }

                if (this.stockInForm.inType === 0) {
                  if (this.tableData[i].inNumber === 0 || this.tableData[i].inNumber === '') {
                    inNumberIsNull++;
                  }
                }else {
                  if (this.tableData[i].inNumber) {

                  } else {
                    if (this.tableData[i].inNumber != 0) {
                      this.msgError("商品编号为[" + this.tableData[i].productId + "]的商品，进仓数量不能为空！");
                      return;
                    }
                  }
                }
              }
            }
            if (productIdIsNull === 0){
              this.msgError("至少选择一种商品！");
              return;
            }
            if (this.stockInForm.dnid == null || this.stockInForm.dnid== '' ) {
              this.msgInfo("请输入采购送货单号。");
              return;
            }

            if (inNumberIsNull === this.tableData.length) {
              this.msgError("至少要有一件商品进仓数量不为0！");
              return;
            }

            if (this.stockInForm.inType === 0) {
              let record = null
              for (let i = 0; i < this.tableData.length; i++) {
                record = this.tableData[i]
                if (record.inNumber > record.productCount) {
                  this.msgError("进仓不能大于可用数量");
                  return;
                }
              }
            }

            var addObj = {};
            addObj.warehouseID = this.stockInForm.warehouseId;
            addObj.inType = this.stockInForm.inType;
            addObj.dnid = this.stockInForm.dnid;
            addObj.remark = this.stockInForm.remark;
            let temp = this.tableData
            addObj.stockInDetailList = temp;
            addObj.supplierId = this.stockInForm.supplierId;
            addObj.slaveStockOutId = this.stockInForm.slaveStockOutId;
            addObj.skuStockId = this.stockInForm.skuStockId;
            addObj.warehouseSubId = this.stockInForm.warehouseSubId;
            addObj.innerPlatformId = this.stockInForm.innerPlatformId;
            addObj.title = (this.stockInForm.title ? this.stockInForm.title : '');
            const loading = this.$loading({
              lock: true,
              text: 'Loading',
              spinner: 'el-icon-loading',
              background: 'rgba(0, 0, 0, 0.7)'
            });
            createStockIn(addObj).then(response => {
              loading.close();
              this.msgSuccess("创建成功");
              this.open = false;
              this.getList();

            }).catch(() => {
              loading.close();
            });


          }
        })

      },
      /** 删除按钮操作 */
      handleDelete(row) {
        const ids = row.id || this.ids;
        this.$confirm('是否确认删除进仓编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delIn(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
      },
      //取消按钮
      handleCancel(row){
        const ids = row.id || ids;
        this.$confirm('是否确认取消进仓单编号为' + ids + '的数据项？', "警告", {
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
      //删除按钮
      handleDeleteTable(index){
        this.$delete(this.tableData,index);
      },
      //拒绝
      rejectForm(){
        if (this.rejectTextarea === ''){
          this.msgError("拒绝理由不能为空");
          return;
        }
        this.stockInForm.rejectReason = this.rejectTextarea;
        let params = new URLSearchParams();
        params.append('stockInId', this.stockInId);
        params.append('rejectReason', this.stockInForm.rejectReason);
        rejectStockIn(params).then(response => {
          this.msgSuccess("拒绝成功");
          this.open = false;
          this.rejectVisible = false;
          this.getList();
        });

      },
      //批准
      storageForm(){
        if (this.tableData === null || this.tableData === '' || this.tableData.length<=0){
          this.msgError("商品数量不能为空!,请修改商品数量");
          return;
        }
        let params = new URLSearchParams();
        params.append('stockInId', this.stockInId);
        const loading = this.$loading({
          lock: true,
          text: 'Loading',
          spinner: 'el-icon-loading',
          background: 'rgba(0, 0, 0, 0.7)'
        });
        addStorage(params).then(response => {
          loading.close();
          this.msgSuccess("入库成功");
          this.open = false;
          this.getList();
        }).catch(() => {
          loading.close();
        });
      },
      //查询出user
      getUser(value){
        if (this.userOptions){
          let values=this.userOptions.length;
          for (let i=0;i<values;i++){
            if (this.userOptions[i].id ==value){
              return this.userOptions[i].userName
            }
          }
          return value;
        }
      },
      submitCreate(){
        if (this.form.warehouseId == null){
          this.msgInfo('请选择仓库。');
          return;
        }
        if (this.form.onlyWarehouseSubId == null){
          this.msgInfo('请选择子仓库。');
          return;
        }

        if (this.form.inType == null){
          this.msgInfo('请选择进仓类型。');
          return;
        }

        if (this.form.inType == 1 && this.form.deliveryInBillNumber == null) {
          this.msgInfo('请输入退货单号。');
          return;
        }

        if (this.form.inType == 3 && this.form.deliveryInBillNumber == null) {
          this.msgInfo('请输入提货单编号。');
          return;
        }

        if (this.form.inType == 4 && this.form.deliveryOutBillNumber == null) {
          this.msgInfo('请输入内部采购单号。');
          return;
        }

        if (this.form.inType === 5 && this.form.disassembleNumber == null) {
          this.msgInfo('请输入拆装单号。');
          return;
        }

        if (this.form.inType === 0 && this.form.deliveryInBillNumber == null) {
          this.msgInfo('请输入采购送货单号。');
          return;
        }

        if (this.form.inType === 6 && this.form.deliveryInBillNumber == null) {
          this.msgInfo('请输入退货单号。');
          return;
        }


        this.createOpen = false;
        this.open = true;
        /*this.subWarehouseShow = true;*/

        this.stockInForm = {warehouseId:null, inType:null, dnid:'',remark:'', supplierId: null, title: ""};
        this.tableData = [];

        this.stockInForm.warehouseId = this.form.warehouseId;
        this.stockInForm.warehouseSubId = this.form.onlyWarehouseSubId;
        this.stockInForm.inType = this.form.inType;
        this.stockInForm.innerPlatformId = this.form.fromPlatformId
        if (this.stockInForm.inType === 4){
          this.stockInForm.dnid = this.form.deliveryOutBillNumber;
        } else{
          this.stockInForm.dnid = this.form.deliveryInBillNumber;
        }

          var len = this.warehouseIdOptions.length;
        for (var i=0;i<len;i++){
          if (this.stockInForm.warehouseId == this.warehouseIdOptions[i].key){
            this.stockInForm.warehouseType = this.warehouseIdOptions[i].type;
            break;
          }
        }


        this.stockInForm.action = "create";

        //退货或自提
        if (this.stockInForm.inType === 0 || this.stockInForm.inType == 1 || this.stockInForm.inType == 3
          || this.stockInForm.inType === 4 || this.stockInForm.inType === 5 || this.stockInForm.inType === 6){
          var len = this.form.stockInDetailList.length;
          var detail = null;
          console.log("this.form.stockInDetailList", this.form.stockInDetailList)
          for (var i=0; i<len;i++) {
            var item = this.form.stockInDetailList[i];
            detail = {};
            detail.productId = item.productId;
            detail.productName = item.productName
            detail.skuStockId = item.productSkuId;
            if (this.stockInForm.inType === 0) {
              detail.inNumber = 0;
              detail.productCount = item.productCount;
              detail.price = item.price;
            } else if (this.stockInForm.inType === 4){
              detail.inNumber = item.productCount;
              detail.price = item.transactionPrice;
              detail.inCostPrice = item.transactionPrice+item.tariffAmount+item.incidentalAmount;
            }else {
              detail.inNumber = item.productCount;
              detail.price = item.unitCost;
            }
            detail.unitId = item.erpUnitId;
            detail.spData = item.productAttr;
            detail.productSn = item.productSn;
            detail.unitName = item.unitName;
            detail.rfidList = item.rfidList;
            detail.productAttributeCategory = item.productAttributeCategory;
            detail.productCategory = item.productCategory;
            detail.isRemovable = item.isRemovable;
            detail.isCollection = item.isCollection;
            detail.productRfid = item.productRfid;
            if(item.productCombin) {
              detail.productCombin = item.productCombin;
            }
            detail.specType = item.specType;
            detail.codeOriginWineryUuid = item.codeOriginWineryUuid;
            detail.codeOriginWineryCode = item.codeOriginWineryCode;
            detail.codeOriginWineryName = item.codeOriginWineryName;
            detail.capacity = item.capacity;
            detail.year = item.year;
            detail.subTitle = item.subTitle
            detail.brandName = item.brandName
            this.tableData.push(detail);
          }
        }

        if (this.stockInForm.inType == 0) {
          this.labelName = '采购送货单号'
        } else if (this.stockInForm.inType === 4) {
          this.labelName = '内部采购单号'
        } else if (this.stockInForm.inType == 2) {
          this.labelName = '其他单号'
        } else if (this.stockInForm.inType == 1 || this.stockInForm.inType === 6) {
          this.labelName = '退货单号'
        } else if (this.stockInForm.inType == 3) {
          this.labelName = '提货单编号'
        } else if (this.stockInForm.inType === 5) {
          this.labelName = '拆装单号'
        }

        if (this.stockInForm.inType === 0) {
          this.stockInForm.supplierId = this.form.supplierId;
          //this.stockInForm.purchaseOrderSn = this.form.purchaseOrderSn;
          this.min = 0;
        }

        if (this.stockInForm.inType === 4) {
          this.stockInForm.slaveStockOutId = this.form.slaveStockOutId;
          // this.stockInForm.supplierId = 5;
        }
        if (this.stockInForm.inType === 5 || this.stockInForm.inType === 4) {
          this.stockInForm.supplierId = this.form.supplierId;
        }

        /*if (this.stockInForm.warehouseType === 0 && this.stockInForm.inType === 4) {
          this.subWarehouseShow = false;
        }*/
        // this.form = response.data;
        this.open = true;
        this.title = "创建进仓单";
        this.status = 0;

        //          var addObj = {};
        // addObj.warehouseID = this.form.warehouseId;
        // addObj.inType = this.form.inType;
        // addObj.dnid  = this.form.deliveryInBillNumber;
        // addObj.stockInDetailList = this.form.stockInDetailList;

        // createStockIn(addObj).then(response => {
        //             this.msgSuccess("创建成功");
        //             this.createOpen = false;
        //             this.getList();

        //  });
      },
      cancelCreate(){
        this.createOpen = false;
      },
      shopRefundOrderQuery(){
        if (this.form.warehouseId == null) {
          this.msgInfo("请先选择仓库");
          return;
        }
        this.applyQueryParams.warehouseId = this.form.warehouseId;
        this.applyQueryParams.status = 2;//商品寄回
        this.applyQueryParams.forStockIn = 1;//商品寄回
        this.applyOpen = true;
      },
      setApply(data) {
        this.form.stockInDetailList = [];

        var len = data.productList.length;
        var detail = null;
        for (var i=0; i<len;i++) {
          var item = data.productList[i];
          // detail = {};
          // detail.productId = item.productId;
          // detail.productName = item.productName;
          // detail.skuStockId = item.productSkuId;
          // detail.inNumber = item.productCount;
          // detail.unitId = item.erpUnitId;
          // detail.price = item.unitCost;
          this.form.stockInDetailList.push(item);
        }
        this.form.deliveryInBillNumber = data.orderSn;
        this.applyOpen = false;
      },
      warehouseChange(value) {
        console.log('warehouseChange value',value)
        var len = this.warehouseIdOptions.length;
        for (var i=0;i<len;i++) {
          if (value == this.warehouseIdOptions[i].key) {
              this.form.warehouseType = this.warehouseIdOptions[i].type;
              break;
          }
        }
        var tlen = this.inTypeOptions.length;

        if (this.form.warehouseType == 2 ) {//海外仓
          for (var i=0;i<tlen;i++) {
              if (this.inTypeOptions[i].dictValue == 1) {//退货
                    this.inTypeOptions[i].disabled = true;
              } else {
                    this.inTypeOptions[i].disabled = false;
              }
          }
        }  else {
          for (var i=0;i<tlen;i++) {
              if (this.inTypeOptions[i].dictValue == 3) {//自提退仓
                    this.inTypeOptions[i].disabled = true;
              } else {
                    this.inTypeOptions[i].disabled = false;
              }
          }
        }
        if(value == this.franchiseeWarehouseId){ //加盟仓
          for (var i=0;i<tlen;i++) {
            if (this.inTypeOptions[i].dictValue == 0 ||this.inTypeOptions[i].dictValue == 1 ||this.inTypeOptions[i].dictValue == 3){
              this.inTypeOptions[i].disabled = true
            }else {
              this.inTypeOptions[i].disabled = false
            }
          }
        }
        let sLen = this.warehouseSubOptions.length
        this.onlyWarehouseSubOptions = []
        this.form.onlyWarehouseSubId=null
        for (let i = 0; i < sLen; i++) {
          if (value == this.warehouseSubOptions[i].warehouseId) {
            this.onlyWarehouseSubOptions.push(this.warehouseSubOptions[i])
          }
        }
        this.form.inType = null;
        this.form.deliveryInBillNumber = null;
        this.form.deliveryOutBillNumber = null;
        this.form.purchaseDeliveryOrderNumber = null;
        this.form.disassembleNumber = null;
        this.form.stockInDetailList = [];

        // this.$forceUpdate();
      },
      takeDeilveryQuery(){
        if(this.form.warehouseId == null) {
          this.msgInfo('请先选择仓库。');
          return;
        }
        this.takeDeliveryQueryParams.status = 2;//只查已取消状态
        this.takeDeliveryQueryParams.warehouseId = this.form.warehouseId;
      //  this.takeDeliveryQueryParams.stockOutStatus = [0,3];//已出仓的
        this.takeDeliveryQueryParams.StockOutStatusList = [1,2];//剔除未出仓和已退仓的
        //this.takeDeliveryQueryParams.queryType  = 1 //进仓
        this.takeDeliveryQueryParams.type = 1 //进仓
        this.takeDeilveryOpen = true;
      },
      setTakeDelivery(data) {
       this.form.stockInDetailList = [];
        var len = data.productList.length;
        var product = null;
        console.log('take delivery item list ', data.productList);
        for (var i=0;i<len;i++) {
            product = {productId: data.productList[i].productId};
            product.productName = data.productList[i].productName;
            product.productSkuId = data.productList[i].productSkuId;
            product.productAttr = data.productList[i].productAttr;
            product.productCount = data.productList[i].outQty;
            // product.productCount = data.productList[i].takeCount;
            product.erpUnitId = data.productList[i].erpUnitId;
            product.unitCost = data.productList[i].unitCost;
            product.unitName = null;

            this.form.stockInDetailList.push(product);

        }
        console.log('this.form.stockInDetailList',this.form.stockInDetailList)

        this.form.deliveryInBillNumber = data.id;
        this.takeDeilveryOpen  = false;
      },
      goBackCreate(){
        this.open = false;
        this.createOpen = true;
      },
      /** 导出按钮操作 */
      handleExport() {
        const queryParams = this.queryParams;
        this.$confirm('是否确认导出所有进仓单数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportOut(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
      },
      getErpDetailListSizeLimit() {
        getErpDetailListSizeLimit().then(response => {

          this.detailListLimit = response.data;
            // console.info('getErpDetailListSizeLimit', this.detailListLimit);
        });
     },openRfidList(row) {
        this.productRfidDetail=  {};
        this.productRfidDetail.id = row.stockInId;
        this.productRfidDetail.productId = row.productId;
        this.productRfidDetail.skuStockId = row.skuStockId;
        this.productRfidDetail.productName = row.productName;
        this.productRfidDetail.stockInId = row.stockInId;
        this.productRfidDetail.productSkuName = this.skuProductNameFormat(row);
        this.productRfidOpen = true;
     },
      getSupplierListOptions() {
        console.log('go listSupplierForOptions');

        listSupplierForOptions().then(response => {
          var list = response.rows;
          var len = list.length;

          var supplier = {};
          for (var i=0;i<len;i++) {
            supplier  = list[i];
            this.supplierOptions.push({id: supplier.id, code: supplier.code, name: supplier.name});
            if (supplier.status === 1) {
              this.enableSupplierOptions.push({id: supplier.id, code: supplier.code, name: supplier.name});
            }
          }
        });

     },
      cleanValue(value){
        this.queryParams.id = value.replace(/[^\d]/g,'');
        return value.replace(/[^\d]/g,'');
      },

      b2bOrderQuery(){
        this.b2bOrderQueryParams.status = 3 //已确认状态
        this.b2bOrderQueryParams.warehouseType = this.form.warehouseType;
        this.b2bOrderOpen = true;
      },

      purchaseOrderQuery() {
        this.purchaseOrderQueryParams.status = 1; //查询已审批的采购单
        this.purchaseOrderQueryParams.warehouseType = this.form.warehouseType;
        // this.purchaseOrderOpen = true;
        this.purchaseDeliveryOrderOpen = true
      },
      setPurchaseDeliveryOrder(data) {
        console.log('setPurchaseDeliveryOrder',data)
        this.form.stockInDetailList = [];
        var len = data.erpPurchaseOrderDeliveryDetailList.length;
        var product = null;
        console.log('purchaseOrder item list ', data.productList);
        for (var i=0;i<len;i++) {
          let item = data.erpPurchaseOrderDeliveryDetailList[i]
          product = {productId: item.productId};
          product.productName = item.productName;
          product.productSkuId = item.productSkuId;
          product.productAttr = item.spData;
          product.productCount = item.productCount;
          product.erpUnitId = item.unitId;
          product.unitCost = item.unitCost;
          product.unitName = item.unitName;
          product.price = item.price;
          this.form.stockInDetailList.push(product);
        }
        this.form.deliveryInBillNumber = data.id;
        this.form.purchaseDeliveryOrderNumber = data.id;
        this.form.purchaseOrderSn = data.purchaseOrderSn;
        this.form.supplierId = data.supplierId;
        // this.purchaseOrderOpen  = false;
        this.purchaseDeliveryOrderOpen = false
      },
      setB2bPurchaseOrder(data) {
        this.form.stockInDetailList = [];
        var len = data.productList.length;
        var product = null;
        console.log('b2bPurchaseOrder  ', data);
        for (var i=0;i<len;i++) {
          product = {productId: data.productList[i].productId};
          product.productName = data.productList[i].productName;
          product.productSkuId = data.productList[i].productSkuId;
          product.productAttr = data.productList[i].spData;
          product.productCount = data.productList[i].quantity;
          product.erpUnitId = data.productList[i].unitId;
          product.unitCost = data.productList[i].price;
          product.specType = data.productList[i].specType
          product.unitName = data.productList[i].unitName;
          product.price = data.productList[i].price;
          product.transactionPrice = data.productList[i].transactionAmount
          product.productSn = data.productList[i].productSn;
          product.rfidList = data.productList[i].rfidList;
          product.tariffAmount = data.productList[i].tariffAmount;
          product.incidentalAmount = data.productList[i].incidentalAmount;
          this.form.stockInDetailList.push(product);
        }
        this.form.deliveryOutBillNumber = data.id;
        this.form.fromPlatformId = data.fromPlatformId;
        this.form.purchaseOrderSn = data.purchaseOrderSn;
        this.form.supplierId = data.supplierId;
        this.b2bOrderOpen = false
      },
      //导出进仓单报表
      toExpectReport() {
        expectReport(this.stockInId).then(response => {
          this.download(response.msg);
          this.msgSuccess("导出成功");
        })
      },
      /** 导出按钮操作 */
      toExpectReportRfid() {
        const that = this
        this.$confirm('是否确认导出所有仓库商品明细数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportProducts({"stockInId":that.stockInId});
        }).then(response => {
          this.download(response.msg);
        })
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

      handlePrintRfid() {
       queryTotalPrintStatus().then(response => {
         if (response.code === 200) {
           this.printParams.stockInId = this.stockInId;
           this.selectLabelTypeOpen = true;
           this.printParams.labelType = this.labelTypeOptions[0].code;
         }
       })
      },
      printRfid() {
        this.$refs['printForm'].validate(valid => {
          if (valid) {
            toPrintRfid(this.printParams).then(response => {
              if (response.code === 200) {
                this.getList()
                this.msgSuccess('提交成功')
                this.selectLabelTypeOpen = false;
              }
            })
          }
        })
        this.visible = false;
      },
      unPrintedNumberFormat(row,column) {
        if (isNaN(row.inNumber) == false && isNaN(row.printCount) == false) {
          return row.inNumber - row.printCount;
        }
        return null;
      },
      compositeDisassembleQuery() {
        this.compositeDisassembleQueryParams.status = 1;
        this.compositeDisassembleOpen = true;
      },
      offlineRefundOrderQuery() {
        if (this.form.warehouseId == null) {
          this.msgInfo("请先选择仓库");
          return;
        }
        this.offlineRefundOrderQueryParams.warehouseId = this.form.warehouseId;
        this.offlineRefundOrderQueryParams.status = 2;//商品寄回
        this.offlineRefundOrderQueryParams.sourceType = 2;//线下销售的提货单
        this.offlineSalesRefundOpen = true;
      },
      setCompositeDisassemble(data) {
        console.log(data)
        this.form.stockInDetailList = [];
        var len = data.productList.length;
        var product = null;
        console.log('Disassemble item list ', data.productList);
        for (var i=0;i<len;i++) {
          product = {productId: data.productList[i].productId};
          product.productName = data.productList[i].productName;
          product.productSkuId = data.productList[i].productSkuId;
          product.productAttr = data.productList[i].skuName;
          product.productCount = data.productList[i].quantity;
          product.erpUnitId = data.productList[i].unitId;
          product.unitName = data.productList[i].unitName;
          product.unitCost = data.productList[i].price;

          this.form.stockInDetailList.push(product);
        }
        this.form.deliveryInBillNumber = data.id;
        this.form.disassembleNumber = data.id;
        this.form.supplierId = data.supplierId;
        this.compositeDisassembleOpen  = false;
      },
      setOfflineSalesRefund(data) {
        this.form.stockInDetailList = [];

        var len = data.productList.length;
        for (var i=0; i<len;i++) {
          var item = data.productList[i];
          this.form.stockInDetailList.push(item);
        }
        this.form.deliveryInBillNumber = data.orderSn;
        this.offlineSalesRefundOpen = false;
      },
    }
  };
</script>

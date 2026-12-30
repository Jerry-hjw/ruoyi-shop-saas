<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="出仓编号" prop="id" label-width="90">
        <el-input
          v-model="queryParams.id"
          placeholder="请输入出仓编号"
          clearable
          @blur="cleanValue(queryParams.id)"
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
            :value="parseInt(item.key)">
            <span style="float: left">{{ item.value }}</span>
            <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName}}</span>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="子仓库" prop="warehouseSubId">
        <el-select v-model="queryParams.warehouseSubId" filterable="" placeholder="请选择仓库">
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
      <el-form-item label="出仓类型" prop="stockOutType">
        <el-select v-model="queryParams.stockOutType" placeholder="请选择出仓类型" clearable size="small">
          <el-option
            v-for="dict in outTypeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="出仓日期" prop="outDateRange">
        <el-date-picker
          v-model="outDateRange"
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
      <el-form-item label="原始单号" prop="deliveryOutBillNumber">
        <el-input
          v-model="queryParams.deliveryOutBillNumber"
          placeholder="请输原始单号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" v-hasPermi="['erp:out:list']" @click="handleQuery">搜索</el-button>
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
          v-hasPermi="['erp:out:add']"
        >新 增</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="outList" >
      <!-- <el-table-column type="selection" width="55" align="center" /> @selection-change="handleSelectionChange" -->
      <el-table-column label="出仓编号" align="center" prop="id" width="90" />
      <el-table-column label="仓库名称" align="center" prop="warehouseName"  width="120" />
      <el-table-column label="子仓库名称" align="center" prop="warehouseSubName"  width="120" />
      <el-table-column label="出仓类型" align="center" prop="stockOutType" :formatter="typeFormat"  width="90"  />
      <el-table-column label="出仓日期" align="center" prop="outTime" width="160">
        <template slot-scope="scope">
          <!-- <span>{{ parseTime(scope.row.outTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>  -->
          <span>{{ parseTime(scope.row.outTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
       <el-table-column label="原始单号" align="center" prop="deliveryOutBillNumber" width="160" />
        <el-table-column label="创建时间" align="center" prop="createTime" width="160" >
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作人" align="center" prop="creatorName" width="100"></el-table-column>
      <el-table-column label="审核时间" align="center" prop="approveTime" width="160">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="审核人" align="center" prop="approverName" width="100" ></el-table-column>
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat" width="80">
        <template slot-scope="scope">
          <span>{{ scope.row.status | formatStockOutStatus }}</span>
        </template>
      </el-table-column>
      <el-table-column label="拒绝理由" align="center" prop="rejectReason" >
        <template slot-scope="scope">
          <span>{{scope.row.rejectReason}}</span>
        </template>
      </el-table-column>
      <!-- <el-table-column label="附言" align="center" prop="remark"  >
        <template slot-scope="scope">
          <span>{{scope.row.remark}}</span>
        </template>
      </el-table-column> -->


      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            v-if="scope.row.status === 0"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row, 'approve')"
            v-hasPermi="['erp:out:approve']"
          >审批</el-button>
          <el-button
            size="mini"
            type="text"
            v-if="scope.row.status === 0"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row, 'edit')"
            v-hasPermi="['erp:out:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-close"
            v-if="scope.row.status == 1"
            @click="handleCancel(scope.row)"
            v-has-permi="['erp:out:cancel']"
          >取消</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-if="scope.row.status != 0 "
            @click="handleUpdate(scope.row, 'view')"
            v-hasPermi="['erp:out:list']"
          >查看</el-button>
          <el-button
            size="mini"
            type="text"
            v-if="scope.row.status === 0 || scope.row.status === ''"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['erp:out:remove']"
          >删除</el-button>
          <el-button
            size="mini"
            type="text"
            v-show="(scope.row.status === 1 || scope.row.status === 3) && scope.row.stockOutType === 0 "
            icon="el-icon-edit"
            @click="handleExpressInfo(scope.row)"
            v-hasPermi="['erp:out:edit']"
          >物流信息</el-button>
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

    <!--销售：送货单号， 物流公司，物流单号 ，不能加减商品-->
    <!--其他：没有送货单号， 没有物流公司，没有物流单号 ，可以加减商品-->

    <!-- 添加修改或者是审批的弹框 -->
    <el-dialog title="创建出仓单" :visible.sync="createFormOpen" v-if="createFormOpen" width="400px"  append-to-body>
      <el-form ref="createForm" :model="createForm"   :inline="true">
        <el-form-item label="仓库" prop="warehouseId" label-width="100px">
          <el-select v-model="createForm.warehouseId" placeholder="请选择仓库" @change="warehouseChange" filterable  >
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
        <el-form-item label="子仓库" prop="warehouseSubId" label-width="100px">
          <el-select v-model="createForm.onlyWarehouseSubId" placeholder="请选择子仓库" filterable  >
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
        <el-form-item label="出仓类型" prop="outType" label-width="100px">
          <el-select v-model="createForm.outType" placeholder="请选择出仓类型" clearable size="small" >
            <el-option
              v-for="dict in outTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :disabled ="dict.disabled"
              :value="parseInt(dict.dictValue)"
            />
          </el-select>
        </el-form-item>
         <el-form-item label="送货单号" prop="deliveryOutBillNumber" label-width="100px" v-if="createForm.outType==0">
            <el-input placeholder="请输入送货单号" readonly :disabled="createForm.warehouseId == null" style="cursor:pointer;"
               @focus="shopOrderQuery" maxlength="50"  v-model="createForm.deliveryOutBillNumber">
               <i slot="suffix" class="el-input__icon el-icon-search" @click="shopOrderQuery"></i>
            </el-input>
        </el-form-item>
        <el-form-item label="提货单编号" prop="deliveryOutBillNumber" label-width="100px" v-if="createForm.outType==2">
            <el-input placeholder="请输入提货单编号" readonly :disabled="createForm.warehouseId == null" style="cursor:pointer;"
               @focus="takeDeilveryQuery" maxlength="50"  v-model="createForm.deliveryOutBillNumber">
               <i slot="suffix" class="el-input__icon el-icon-search" @click="takeDeilveryQuery"></i>
            </el-input>
        </el-form-item>
        <el-form-item label="内部销售单号" prop="deliveryOutBillNumber" label-width="100px" v-if="createForm.outType==4">
          <el-input placeholder="请输入内部销售单编号" readonly :disabled="createForm.warehouseId == null" style="cursor:pointer;"
                    @focus="b2bOrderQuery" maxlength="50"  v-model="createForm.deliveryOutBillNumber">
            <i slot="suffix" class="el-input__icon el-icon-search" @click="b2bOrderQuery"></i>
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitCreate()" v-preventReClick >下一步</el-button>
        <el-button  @click="cancelCreate">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 添加修改或者是审批的弹框 国内-->
    <el-dialog :title="title" :visible.sync="open" width="70%" append-to-body>
      <el-form ref="stockOutForm" :model="stockOutForm"  :inline="true" >
        <el-form-item label="仓库" prop="warehouseId" label-width="100px">
          <el-select v-model="stockOutForm.warehouseId" placeholder="请选择仓库"  size="small" disabled >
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
          <el-select v-model="stockOutForm.warehouseSubId" placeholder="请选择子仓库" disabled filterable   >
            <el-option
              v-for="item in warehouseSubOptions"
              :key="item.key"
              :label="item.value"
              :value="parseInt(item.key)">
              <span style="float: left">{{ item.value }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="出仓类型" prop="stockOutType" label-width="100px">
          <el-select v-model="stockOutForm.stockOutType" placeholder="请选择出仓类型" clearable size="small" disabled>
            <el-option
              v-for="dict in outTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="parseInt(dict.dictValue)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="送货单号" prop="deliveryOutBillNumber" label-width="100px"
                      v-if="stockOutForm.stockOutType === 0">
          <el-input placeholder="请输入送货单号"   v-model="stockOutForm.deliveryOutBillNumber" disabled >
            <!-- <i slot="suffix" class="el-input__icon el-icon-search" ></i> -->
          </el-input>
        </el-form-item>
        <el-form-item label=" 提货单编号" prop="deliveryOutBillNumber" label-width="100px"
                      v-if="stockOutForm.stockOutType === 2">
          <el-input    v-model="stockOutForm.deliveryOutBillNumber" disabled >
          </el-input>
        </el-form-item>
        <el-form-item label="发货单编号" prop="orderDeliveryId" label-width="100px" v-if="stockOutForm.stockOutType === 0">
          <el-input    v-model="stockOutForm.orderDeliveryId" disabled ></el-input>
        </el-form-item>
        <el-form-item label="操作人" v-if="stockOutForm.id != null" prop="creatorName" label-width="100px">
          <el-input v-model="stockOutForm.creatorName" v-if="stockOutForm.id != null" :disabled="true"  />
        </el-form-item>
        <el-form-item label="创建时间" v-if="stockOutForm.id != null" prop="createTime" label-width="100px">
          <el-input v-model="stockOutForm.createTime" v-if="stockOutForm.id != null" :disabled="true"  />
        </el-form-item>
        <el-form-item label="审核人" v-if="stockOutForm.status === 1 || stockOutForm.status === 2" prop="approverName" label-width="100px" >
          <el-input v-model="stockOutForm.approverName" :disabled="true" />
        </el-form-item >
        <el-form-item label="审核时间"  v-if="stockOutForm.status === 1 || stockOutForm.status === 2" prop="approveTime" label-width="100px" >
          <el-input v-model="stockOutForm.approveTime" :disabled="true" />
        </el-form-item>
        <el-row >
          <el-form-item label="附言"   prop="remark" label-width="100px" >
            <el-input type="textarea" :disabled="action ==='view' || action==='approve' || action==='editExpress'" v-model="stockOutForm.remark" placeholder="请输入附言" maxlength="200"  style="width:500px" :autosize="{ minRows: 2, maxRows: 4}" />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="拒绝理由" v-if="stockOutForm.status === 2" prop="rejectReason" label-width="100px" >
            <el-input type="textarea" v-if="stockOutForm.status === 2" :disabled="true" v-model="stockOutForm.rejectReason" maxlength="100" placeholder="请输入拒绝理由" style="width:500px"  :autosize="{ minRows: 2, maxRows: 4}" />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="附件" v-if="stockOutForm.stockOutType === 1" prop="file1" label-width="100px" ><!-- 其他 -->
            <span v-if="stockOutForm.otherFile ==null && (action =='approve' || action =='view')">无</span>
            <a :href="getFilePath(stockOutForm.otherFile)" target="_blank" v-if="stockOutForm.otherFile !=null"
               style="color:#46a6ff;font-weight:bold;" >点击下载文件</a>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
            <a   v-if="stockOutForm.otherFile !=null  && action !='approve' && action !='view'"
                 @click="deleteFile"
                 style="color:#ff4949;font-weight:bold;" >删除文件</a>
            <el-upload action="#"
                       :limit = 1
                       :show-file-list="true"
                       :on-exceed="checkFileList"
                       :before-upload="beforeUpload"
                       :http-request="requestUpload"
                       v-if="this.stockOutForm.otherFile == null && action !='approve' && action !='view'">
              <el-button size="small" type="primary" >点击上传文件</el-button>
              <div slot="tip" class="el-upload__tip" >只能上传图片文件或PDF文件</div>
            </el-upload>
          </el-form-item>
        </el-row>
      </el-form>

      <el-row :gutter="10" class="mb8" v-if="this.title !== '创建出仓单'">
        <el-button type="primary" size="mini" @click="toExpectReport()"
        >导出报表
        </el-button>
        <el-button
          v-if="stockOutForm.stockOutType === 0"
          type="primary" size="mini" @click="exportShippingForm(stockOutForm.orderDeliveryId)"
        >导出送货单
        </el-button>
      </el-row>

      <div style="margin-top: 20px"></div>
      <el-button
        type="primary"
        icon="el-icon-plus"
        v-if="(action=='add' || action=='edit') && stockOutForm.stockOutType == 1"
        size="mini"
        @click="handleStockOutAdd"
      >新 增</el-button>

      <!--      //添加修改或者是审批的弹框-->
      <el-table v-loading="loading" :data="stockOutForm.stockOutDetailList" :key="tableKey" @selection-change="handleSelectionChange">
        <!--        <el-table-column type="selection" width="55" align="center" />-->
        <el-table-column label="商品编号" align="center" prop="productId" width="90" />
        <el-table-column label="商品" align="center" prop="productName" >
          <template slot-scope="scope">
            <span v-show="!(action == 'edit') ||  stockOutForm.stockOutType != 1" >{{scope.row.productName}}</span>
            <span v-show="action == 'edit' && stockOutForm.stockOutType == 1 "  @click="handleSelectProduct(scope.$index,scope.row)" STYLE="cursor:pointer " >{{scope.row.productName}}</span>
            <i STYLE="cursor:pointer " v-show="action == 'edit' && stockOutForm.stockOutType == 1"   slot="suffix" @click="handleSelectProduct(scope.$index,scope.row)" class="el-input__icon el-icon-search"></i>
          </template>
        </el-table-column>
        <el-table-column label="规格" align="center" prop="spData" width="180" :formatter="skuProductNameFormat" />
        <el-table-column label="单位" align="center" prop="unitId"  :formatter="unitIdFormat" width="90" > </el-table-column>
        <el-table-column label="可用库存" v-if="stockOutForm.stockOutType == 0" align="center" prop="subStockQty" :formatter="availQtyFormat" width="90"   />
        <el-table-column :label="stockQtyLabel" align="center" prop="stockQty" width="90" :formatter="stockQtyFormat" />
        <el-table-column label="待出仓数量" align="center" prop="toOutQty" v-if="stockOutForm.stockOutType == 0" width="180" />
        <el-table-column label="出仓数量" align="center" prop="outQty" width="180" >
          <template slot-scope="scope">
            <span style="float: center" v-if="stockOutForm.stockOutType != 1 && stockOutForm.stockOutType != 0">{{ scope.row.outQty}}</span>
            <el-input-number v-model="scope.row.outQty" :disabled="action!='add' && action!='edit'" size="small"
                             v-if="stockOutForm.stockOutType == 1 || stockOutForm.stockOutType == 0" value=1
                             width="100px" :min="0" :max="99999999" ></el-input-number>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="125" >
          <template slot-scope="scope">
            <el-button
              type="danger"
              v-if="(action=='add' || action=='edit') && stockOutForm.stockOutType == 1"
              @click="handleDeleteTable(scope.$index)"
            >删除</el-button>
            <el-button
              size="mini"
              type="text"
              icon="el-icon-search"
              v-if="action =='view'"
             @click="openRfidList(scope.row)"
            >查看仓库商品列表
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div slot="footer" v-if='action =="add"' class="dialog-footer">
        <!-- <el-button type="primary" @click="submitStockOut()" v-preventReClick >提 交</el-button> -->

        <el-button type="success" @click="submitStockOut()" v-preventReClick >保 存</el-button>
        <el-button  @click="cancel">取 消</el-button>
      </div>
      <div slot="footer" v-if='action =="edit"' class="dialog-footer">
        <!-- <el-button type="primary" @click="submitStockOut()" v-preventReClick >提 交</el-button> -->
<!--        <el-button   @click="goBackCreate" style="visibility:hidden"   v-if="true" >TEST</el-button>-->
        <el-button   @click="goBackCreate"   v-if="true && action!='edit'" >上一步</el-button>
        <el-button  type="primary" @click="submitStockOut()" v-preventReClick >保 存</el-button>
        <el-button   @click="cancel" >取 消</el-button>
      </div>
      <div slot="footer" v-if="action=='approve'" class="dialog-footer">
        <el-button type="danger"  @click="rejectStockOut" v-preventReClick >拒 绝</el-button>
        <el-button type="primary" @click="approveStockOut" v-preventReClick >审批通过</el-button>
        <el-button  @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 添加修改或者是审批的弹框 海外-->
    <el-dialog :title="title" :visible.sync="overseasOpen" width="70%" append-to-body>
      <el-form ref="stockOutForm" :model="stockOutFormOv"  :inline="true" >
        <el-form-item label="仓库" prop="warehouseId" label-width="100px">
          <el-select v-model="stockOutFormOv.warehouseId" placeholder="请选择仓库"  size="small" disabled >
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
          <el-select v-model="stockOutFormOv.warehouseSubId" placeholder="请选择子仓库" disabled filterable   >
            <el-option
              v-for="item in warehouseSubOptions"
              :key="item.key"
              :label="item.value"
              :value="parseInt(item.key)">
              <span style="float: left">{{ item.value }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="出仓类型" prop="stockOutType" label-width="100px">
          <el-select v-model="stockOutFormOv.stockOutType" placeholder="请选择出仓类型" clearable size="small" disabled>
            <el-option
              v-for="dict in outTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="parseInt(dict.dictValue)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label=" 提货单编号" prop="deliveryOutBillNumber" label-width="100px"
                      v-if="stockOutFormOv.stockOutType === 2">
          <el-input    v-model="stockOutFormOv.deliveryOutBillNumber" disabled >
          </el-input>
        </el-form-item>
        <el-form-item label="操作人" v-if="stockOutFormOv.id != null" prop="creatorName" label-width="100px">
          <el-input v-model="stockOutFormOv.creatorName" v-if="stockOutFormOv.id != null" :disabled="true"  />
        </el-form-item>
        <el-form-item label="创建时间" v-if="stockOutFormOv.id != null" prop="createTime" label-width="100px">
          <el-input v-model="stockOutFormOv.createTime" v-if="stockOutFormOv.id != null" :disabled="true"  />
        </el-form-item>
        <el-form-item label="审核人" v-if="stockOutFormOv.status === 1 || stockOutFormOv.status === 2" prop="approverName" label-width="100px" >
          <el-input v-model="stockOutFormOv.approverName" :disabled="true" />
        </el-form-item >
        <el-form-item label="审核时间"  v-if="stockOutFormOv.status === 1 || stockOutFormOv.status === 2" prop="approveTime" label-width="100px" >
          <el-input v-model="stockOutFormOv.approveTime" :disabled="true" />
        </el-form-item>
        <el-row >
          <el-form-item label="附言"   prop="remark" label-width="100px" >
            <el-input type="textarea" :disabled="action ==='view' || action==='approve' || action==='editExpress'" v-model="stockOutFormOv.remark" placeholder="请输入附言" maxlength="200"  style="width:500px" :autosize="{ minRows: 2, maxRows: 4}" />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="拒绝理由" v-if="stockOutFormOv.status === 2" prop="rejectReason" label-width="100px" >
            <el-input type="textarea" v-if="stockOutFormOv.status === 2" :disabled="true" v-model="stockOutFormOv.rejectReason" maxlength="100" placeholder="请输入拒绝理由" style="width:500px"  :autosize="{ minRows: 2, maxRows: 4}" />
          </el-form-item>
        </el-row>
        <el-row>
          <el-form-item label="附件" v-if="stockOutFormOv.stockOutType === 1" prop="file1" label-width="100px" ><!-- 其他 -->
            <span v-if="stockOutFormOv.otherFile ==null && (action =='approve' || action =='view')">无</span>
            <a :href="getFilePath(stockOutFormOv.otherFile)" target="_blank" v-if="stockOutFormOv.otherFile !=null"
               style="color:#46a6ff;font-weight:bold;" >点击下载文件</a>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
            <a   v-if="stockOutFormOv.otherFile !=null  && action !='approve' && action !='view'"
                 @click="deleteFile"
                 style="color:#ff4949;font-weight:bold;" >删除文件</a>
            <el-upload action="#"
                       :limit = 1
                       :show-file-list="true"
                       :on-exceed="checkFileList"
                       :before-upload="beforeUpload"
                       :http-request="requestUpload"
                       v-if="this.stockOutFormOv.otherFile == null && action !='approve' && action !='view'">
              <el-button size="small" type="primary" >点击上传文件</el-button>
              <div slot="tip" class="el-upload__tip" >只能上传图片文件或PDF文件</div>
            </el-upload>
          </el-form-item>
        </el-row>
      </el-form>

      <el-row :gutter="10" class="mb8" v-if="this.title !== '创建出仓单'">
        <el-button type="primary" size="mini" @click="toExpectReport()"
        >导出报表
        </el-button>
      </el-row>

      <div style="margin-top: 20px"></div>

      <!--      //添加修改或者是审批的弹框-->
      <el-table v-loading="loading" :data="stockOutFormOv.stockOutDetailList" @selection-change="handleSelectionChange">
        <el-table-column label="商品编号" align="center" prop="productId" width="90" />
        <el-table-column label="商品" align="center" prop="productName" >
          <template slot-scope="scope">
            <span v-show="!(action == 'edit') ||  stockOutFormOv.stockOutType != 1" >{{scope.row.productName}}</span>
            <span v-show="action == 'edit' && stockOutFormOv.stockOutType == 1 "  @click="handleSelectProduct(scope.$index,scope.row)" STYLE="cursor:pointer " >{{scope.row.productName}}</span>
            <i STYLE="cursor:pointer " v-show="action == 'edit' && stockOutFormOv.stockOutType == 1"   slot="suffix" @click="handleSelectProduct(scope.$index,scope.row)" class="el-input__icon el-icon-search"></i>
          </template>
        </el-table-column>
        <el-table-column label="规格" align="center" prop="spData" width="180" :formatter="skuProductNameFormat" />
        <el-table-column label="单位" align="center" prop="unitId"  :formatter="unitIdFormat" width="90" > </el-table-column>
        <el-table-column label="可用库存" align="center" prop="stockQty"  width="110" />
        <el-table-column label="冻结库存" align="center" prop="lockQty" width="90"  />
        <el-table-column label="待提货数量" align="center" prop="toOutQty"  width="110" >
        </el-table-column>
        <el-table-column label="出仓数量" align="center" prop="outQty" width="180" >
          <template slot-scope="scope">
            <el-input-number v-model="scope.row.outQty" :disabled="action!='add' && action!='edit'" size="small"
                             v-if="stockOutFormOv.stockOutType == 2" value=1
                             width="100px" :min="0" :max="99999999" ></el-input-number>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="125" >
          <template slot-scope="scope">
            <el-button
              type="danger"
              v-if="(action=='add' || action=='edit') && stockOutFormOv.stockOutType == 1"
              @click="handleDeleteTable(scope.$index)"
            >删除</el-button>
            <el-button
              size="mini"
              type="text"
              icon="el-icon-search"
              v-if="action =='view'"
              @click="openRfidList(scope.row)"
            >查看仓库商品列表
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div slot="footer" v-if='action =="add"' class="dialog-footer">
        <el-button type="success" @click="submitStockOut()" v-preventReClick >保 存</el-button>
        <el-button  @click="cancel">取 消</el-button>
      </div>
      <div slot="footer" v-if='action =="edit"' class="dialog-footer">
        <el-button  type="primary" @click="submitStockOut()" v-preventReClick >保 存</el-button>
        <el-button   @click="cancel" >取 消</el-button>
      </div>
      <div slot="footer" v-if="action=='approve'" class="dialog-footer">
        <el-button type="danger"  @click="rejectStockOut" v-preventReClick >拒 绝</el-button>
        <el-button type="primary" @click="approveStockOut" v-preventReClick >审批通过</el-button>
        <el-button  @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog title="选择库存商品" :visible.sync="productOpen"  append-to-body width="50%">
      <inventoryComponents-dialog   v-if="productOpen" @setInventory="setProduct" :logo="selectProductQueryParams"  ></inventoryComponents-dialog>
    </el-dialog>

    <el-dialog title="请输入拒绝理由" :visible.sync="rejectReasonDialogOpen" width="20%" center append-to-body>
      <el-input type="textarea" v-model="rejectReasonText" placeholder="请输入"
                maxlength="100"  :autosize="{ minRows: 2, maxRows: 4}" />
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitReject" >确 定</el-button>
        <el-button @click="cancelRejectReason">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog title="选择待发货的发货单" :visible.sync="shopOrderOpen"  append-to-body width="75%">
      <shop-order-deliver-component   v-if="shopOrderOpen" @setShopOrder="setShopOrder" :queryParams=shopOrderQueryParams ></shop-order-deliver-component>
    </el-dialog>

    <el-dialog title="选择待取货的提货单" :visible.sync="takeDeilveryOpen"  append-to-body width="75%">
      <shop-order-take-delivery-component  v-if="takeDeilveryOpen" @setTakeDelivery="setTakeDelivery"
                                           :queryParams=takeDeliveryQueryParams ></shop-order-take-delivery-component>
    </el-dialog>

    <el-dialog title="选择内部销售单" :visible.sync="b2bOrderOpen" append-to-body width="75%">
      <b2b-order-component v-if="b2bOrderOpen" @setB2bOrder="setB2bOrder" :queryParams=b2bOrderQueryParams></b2b-order-component>
    </el-dialog>


    <!-- 新增上传图片 -->
    <el-dialog :title="expressInfoTitle" :visible.sync="expressInfoShow"  append-to-body width="400px" @close="closeDialog">
      <el-form>
        <el-form-item label="出仓日期" prop="outTime" label-width="100px" >
          <el-date-picker
            v-model="expressInfo.outTime"
            style="width:220px;"
            type="date"
            clearable
            :editable = "false"
            :disabled = 'isEditExpress == false'
            :default-value="new Date()"
            format="yyyy-MM-dd"
            placeholder="选择日期">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="物流公司" prop="expressCompany" label-width="100px" >
          <el-select v-model="expressInfo.expressCompany" class="input-width" placeholder="请选择物流公司"
                     :disabled = 'isEditExpress == false'
                     style="width:220px;"
                     clearable filterable  >
            <el-option v-for="item in expressCompanyOptions"
                       :key="item.id"
                       :label="item.companyName"
                       :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="物流单号" prop="expressNo" label-width="100px" >
          <el-input placeholder="请输入送货单号" maxlength="20"
                    style="width:220px;"
                    :disabled = 'isEditExpress == false'
                    v-model="expressInfo.expressNo"/>
        </el-form-item>
        <!-- this.expressInfo.expressNo && -->
        <el-form-item label="打包图片"  label-width="100px" v-if="uploadFiles.length != 0">
          <div class="pictureImg" >
            <div class="img-item" v-for="(item,index) in uploadFiles" :key="index">
              <!-- <img :src="getFilePath(item)" alt="图片"> -->

              <el-image :src="getFileUrl(item)" class="img-item" style="width: 80px; height: 80px;" @click="handleImgPreView(index)">
                <div slot="error" class="image-slot">
                  <img style="width: 80px; height: 80px;" :src="defaultImageUrl" @click="handleImgPreView(index)">
                </div>
              </el-image>


            </div>
          </div>
        </el-form-item>

        <el-form-item label="上传打包图片" prop="expressNo" label-width="100px" v-if="dialogInfo.expressNo == null">
          <el-upload
            class="upload-demo"
            ref="uploads"
            action="#"
            :before-upload="beforeUploads"
            :http-request="requestUploads"
            :file-list="fileLists"
            show-file-list
            multiple
            :limit="3"
            :on-change="onChangeImg"
            :on-remove="handleRemoves"
            :on-exceed="uploadExceed"
            list-type="picture">
            <el-button size="small" type="primary">点击上传</el-button>
          </el-upload>

        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="handleCancelDialog">取 消</el-button>
        <el-button type="primary" @click="submitExpress()" v-preventReClick v-if="isEditExpress == true" >保 存</el-button>
      </div>
    </el-dialog>

    <!-- 查看RFID列表 -->
    <el-dialog title="出仓单仓库商品列表" :visible.sync="productRfidOpen" append-to-body width="70%">
      <product-rfid-components v-if="productRfidOpen" type="stockOut" :detail="productRfidDetail"/>
      <span slot="footer" class="dialog-footer"/>
    </el-dialog>


    <!-- 预览大图 -->
    <el-dialog v-if="previewImg" :visible.sync="previewImg" width="40%" destroy-on-close  append-to-body center title="预览大图" style="height: 1000px;">
      <el-carousel :autoplay="false" height="500px" trigger="click" :initial-index="initialIndex" indicator-position="outside">
        <el-carousel-item v-for="item in uploadFiles" :key="item">
          <el-image :src="getFileUrl(item)" class="img-item" style="width: 100%; height: 100%;">
            <div slot="error" class="image-slot">
              <img style="width: 100%; height: 100%;" :src="defaultImageUrl" >
            </div>
          </el-image>
        </el-carousel-item>
      </el-carousel>
    </el-dialog>

  </div>
</template>

<script>
import {
  listOut,
  addStockOut,
  updateStockOut,
  approveStockOut,
  delStockOut,
  getStockOutById,
  editExpress,
  getErpDetailListSizeLimit,
  cancel,
  expectReport, getStockOutOvById, cancelOv,
  getWaybillInfo
} from '@/api/erp/stockOut'
import { listWarehouse} from "@/api/erp/warehouse";
import {companyAllOptoins} from '@/api/shop/order'
import warehouseQuery from "@/views/erp/components/WarehouseQuery.vue";
import inventoryComponents from '@/views/erp/components/inventoryComponents';
import shopOrderComponent from '@/views/erp/components/shopOrderComponent';
import shopOrderDeliverComponent from '@/views/erp/components/shopOrderDeliverComponent';
import shopTakeDeliveryComponent from '@/views/erp/components/shopOrderTakeDeliveryComponent';
import {listAllUnit} from "@/api/erp/unit";
import {getConfigValue, getSysConfigByConfigKey} from "@/api/system/config";
import productRfidComponents from '@/views/erp/components/productRfidListComponents'
import { StockOutStatusEnum } from '@/enums/erp/ErpStockOutEnum'
import b2bOrderComponent from '@/views/erp/components/B2bOrderComponent'
import {listWarehouseSub} from "@/api/erp/warehouseSub";
import defaultIcon from '@/assets/default_images/load_failure.jpg'

const emptyRow = {id: 0, productId: null, productName: null, skuStockId: null, spData: null, unitId:null, outQty:0,stockQuantity:0};

const emptyForm =  {id: null,
  warehouseId: null,
  warehouseSubId: null,
  creator: null,
  creatorName: null,
  createTime: null,
  approveTime: null,
  approver: null,
  approverName: null,
  outTime: null,
  expressCompany: null,
  expressNo: null,
  deliveryOutBillNumber: null,
  status: null,
  stockOutType: null,
  rejectReason: null,
  remark: null,
  stockOutDetailList: []};

export default {
  name: "StockOutIndex",
  components: {
    "warehouseQuery-dialog": warehouseQuery,
    "inventoryComponents-dialog": inventoryComponents,
    "shop-order-component": shopOrderComponent,
    "shop-order-deliver-component": shopOrderDeliverComponent,
    "shop-order-take-delivery-component": shopTakeDeliveryComponent,
    productRfidComponents,
    "b2b-order-component": b2bOrderComponent,
  },
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      //出仓单列表
      outList :[],
      // 非单个禁用
      isMask:false,
      //出仓表id
      stockOutId:'',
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
      stockQtyLabel :'库存数',
      productOpen :false,
      //表格行的下标
      tableRowIndex:'',
      //规格弹框
      selectDialogAttribute:false,
      selectDialogVisible:false,
      //创建出仓单
      onlyWarehouseSubOptions:[],
      createForm:{warehouseId:null, onlyWarehouseSubId:null,outType: null,deliveryOutBillNumber:null},
      createFormOpen:false,
      // 总条数
      total: 0,
      // 弹出层标题
      title: "",
      // 是否显示弹出层--国内
      open: false,
      // 是否显示弹出层--海外
      overseasOpen: false,
      // 出仓ID字典
      idOptions: [],
      // 仓库ID字典
      warehouseIdOptions: [],
      // 启用的仓库ID字典
      enableWarehouseIdOptions: [],
      //子仓库字典
      warehouseSubOptions: [],
      //物流公司列表
      expressCompanyOptions:[],
      // 出仓时间字典
      outTimeOptions: [],
      //操作名称
      action:null,
      // 状态：0->创建；1->已批准；2->拒绝；字典
      statusOptions: StockOutStatusEnum,
      warehouseTypeOptions:[],
      rejectReasonDialogOpen : false,
      rejectReasonText : '',
      //订货单,
      shopOrderOpen: false,
      //提货单
      takeDeilveryOpen: false,
      // 单位字典
      unitIdOptions: [],
      // 出仓类型字典
      outTypeOptions: [],
      //控制拒绝后的信息
      isReject:false,
      outDateRange:[],
      approvedateRange:[],
      shopOrderQueryParams : {warehouseId: null,warehouseSubId: null, status:1},
      takeDeliveryQueryParams : {warehouseId: null,warehouseSubId:null, status:0},
      selectProductQueryParams:{warehouseId: null,warehouseSubId:null},
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        warehouseId: null,
        warehouseSubId:null,
        status: null,
        deliveryInBillNumber: null,
        inType:null,
        stockInType: null,
        stockOutId: null,
        id: null,
      },
      //详情表单参数
      stockOutForm: Object.assign({},emptyForm),
      //详情表单参数--海外
      stockOutFormOv:Object.assign({},emptyForm),
      //物流信息对话框
      expressInfoShow: false,
      expressInfo : {},
      expressInfoTitle : '',
      //仓库类型
      warehouseType:process.env.VUE_APP_PLATFORM_TYPE === 'CN' ? 0 : 1,
      //能否编辑物流信息
      isEditExpress : false,
      //明细列表记录数最大条数限制
      detailListLimit : 50,
      fileList :[],
      uploadFile : null,
      //RFID 列表窗口
      productRfidOpen : null,
      //RFID 列表窗口 参数
      productRfidDetail : null,
      fileMaxSize : 1,
      //内部销售弹窗
      b2bOrderOpen: false,
      //内部销售弹窗搜索条件
      b2bOrderQueryParams: {warehouseId: null,warehouseSubId: null, status:3},
      //加盟商仓库ID
      franchiseeWarehouseId:null,
      //表单验证
     stockOutFormRules:{
        warehouseSubId: [
          {required: true, message: "子仓库不能为空", trigger: "change"}
        ]

      },


      // 上传图片
      /* dialogImageUrl: '',
      dialogVisible: false, */
      fileLists: [],
      disabled: false,
      pictureImgBase64: null,
      // 选择的图片数组
      uploadFiles: [],
      //用于判断是否显示上传按钮
      dialogInfo: {
        expressNo: null,
        status: null
      },
      previewImg: false,
      initialIndex: 0,
      tableKey : 0,
      defaultImageUrl: defaultIcon


    };
  },

  created() {


    this.getDicts("erp_stock_out_type").then(response => {
      this.outTypeOptions = response.data;
    });

    listAllUnit().then(response => {
      this.unitIdOptions = response.data;
    });

    //获取物流公司列表
    let formData = new FormData();
    companyAllOptoins(formData).then(response=>{
      this.expressCompanyOptions=response.rows;
    });

    //获取仓库类型
    this.getDicts("sys_warehouse_type").then(response => {
      this.warehouseTypeOptions = response.data;
      //获取仓库列表
      this.getWarehouseOptions(this.warehouseTypeOptions);
    });
    //获取加盟商id
    getConfigValue('franchisee.warehouse.id').then(response=>{
      this.franchiseeWarehouseId = response.msg
    })
    this.getList();

    this.getErpDetailListSizeLimit();

    this.getFileMaxSize({"configType": "erp.config", "configKey": "erp.stock.out.file.max.size"});

  },
  filters: {
    formatStockOutStatus(code) {
      for (const o of StockOutStatusEnum) {
        if (o.code === code) {
          return o.name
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
        return"采购";
      }else if (value === 1){
        return "退货"
      }else if (value === 2){
        return "其他"
      }
    }
  },
  methods: {
    // 上传图片
      handleRemoves(file, fileList) {
        console.log(fileList)
      },

      // 限制上传个数
      uploadExceed(file) {
        console.log("file", file)
        this.msgError("最多上传3张图片")
      },

      // 覆盖默认的上传行为
      requestUploads(file, fileList) {

        // this.expressInfo.pictureFiles = this.$refs.uploads.uploadFiles
      },
      onChangeImg(file,fileList) {
        // console.log("fileList", fileList)
        this.expressInfo.pictureFiles = fileList
      },

      beforeUploads(file) {
        const fileMaxSize = this.fileMaxSize;
        if (file.type != "image/jpeg" && file.type != "image/jpg" && file.type != "image/png") {
          this.msgError('文件上传错误，请上传图片类型为,如：JPG，PNG后缀的文件。');
        } else if (file.size > fileMaxSize * 1024 * 1024) {
          this.msgError('上传图片不能大于' + fileMaxSize.toString() + "M");
        } else {
          const reader = new FileReader();
          reader.readAsDataURL(file);
          reader.onload = () => {
            this.pictureImgBase64 = reader.result;
          };
        }
      },

      closeDialog() {
        this.fileLists = [];
        this.uploadFiles = []
      },

      // 预览图片
      handleImgPreView(index) {
        this.initialIndex = index
        this.previewImg = true
      },


    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    typeFormat(row, column) {
      return this.selectDictLabel(this.outTypeOptions, row.stockOutType);
    },
    /** 查询出仓单列表 */
    getList() {
      this.loading = true;
      listOut(this.addDateRange(this.queryParams,this.outDateRange,this.approvedateRange)).then(response => {
        this.outList = response.rows;
        console.log('getList()',this.outList)
        this.total = response.total;
        this.loading = false;
      });
    },
    setWarehouseType(value){
      this.value = value;
    },
    //获取仓库信息
    setWarehouse(newValue){
      if (this.stockOutForm.warehouseId){
        if (this.stockOutForm.warehouseId != newValue){
          this.stockOutForm.stockOutDetailList = [];
          this.stockOutForm.warehouseId = newValue;

        }
      }else {
        this.stockOutForm.warehouseId = newValue;
      }
    },
    handleSelectWarehouse(){
      this.warehouseQueryVisible = true;
    },
    //获取商品和规格值
    setProduct(data){
      var len = this.stockOutForm.stockOutDetailList.length;
      var detail = null;
      for (var i=0;i<len;i++) {
        detail = this.stockOutForm.stockOutDetailList[i];
        if (data.productId == this.stockOutForm.stockOutDetailList[i].productId
          && data.skuStockId == this.stockOutForm.stockOutDetailList[i].skuStockId) {
          this.msgError("此商品已存在列表中，不能重复选择。");
          return;
        }
      }
      /* this.stockOutForm.stockOutDetailList[this.tableRowIndex].productId = data.productId;

      this.stockOutForm.stockOutDetailList[this.tableRowIndex].productName = data.productName;
      this.stockOutForm.stockOutDetailList[this.tableRowIndex].skuStockId = data.skuStockId;
      this.stockOutForm.stockOutDetailList[this.tableRowIndex].spData = data.productSku;
      this.stockOutForm.stockOutDetailList[this.tableRowIndex].unitId = data.unitId;
      this.stockOutForm.stockOutDetailList[this.tableRowIndex].unitName = data.unitName;
      this.stockOutForm.stockOutDetailList[this.tableRowIndex].stockQty =data.stockQuantity;
      this.stockOutForm.stockOutDetailList[this.tableRowIndex].outQty = 1; */
      let { productId, productName, skuStockId, unitId, unitName } = data
      let obj = {
        productId,
        productName,
        skuStockId,
        unitId,
        unitName,
        spData: data.productSku,
        stockQty: data.stockQuantity,
        outQty: 1
      }
      this.stockOutForm.stockOutDetailList.push(obj)
      this.productOpen =  false;

      // 这一行代码是为了强制刷新table组件显示，不能删除
      this.tableKey = this.tableKey + 1;

    },
    //添加出库记录，增加行数
    handleStockOutAdd(){
      if (this.stockOutForm.stockOutDetailList.length >= this.detailListLimit) {
        this.msgInfo("商品不能超过" + this.detailListLimit +"种。");
        return;
      }
      if(this.createForm.outType !== 1) {
        this.stockOutForm.stockOutDetailList.push({});
      } else {
        this.handleSelectProduct()
      }
    },
    //选择商品
    handleSelectProduct(index){

      // this.tableRowIndex = index;
      this.selectProductQueryParams={}
      this.selectProductQueryParams.warehouseId= this.stockOutForm.warehouseId
      this.selectProductQueryParams.warehouseSubId=this.stockOutForm.warehouseSubId
      this.productOpen = true;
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
        let KeyArr = Object.keys(this.warehouseIdOptions)
        let varlueArr = Object.values(this.warehouseIdOptions)
        let len = KeyArr.length;
        for (let i=0;i<len;i++){
          if (KeyArr[i] == row.warehouseId){
            return varlueArr[i];
          }
        }
        return row.warehouseId;
      }

      return this.selectDictLabel(this.warehouseIdOptions, row.warehouseId);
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

    // 单位id字典翻译
    unitIdFormat(row, column) {
      if (this.unitIdOptions) {
        var keyArr = Object.keys(this.unitIdOptions);
        var valueArr = Object.values(this.unitIdOptions);
        var unitLen = keyArr.length;
        for (var i = 0; i < unitLen; i ++) {
          if (keyArr[i] == row.unitId) {
            return valueArr[i];
          }
        }
      }
      return row.unitId;
    },
    // 取消按钮
    cancel() {
      console.log('this.warehouseType',this.warehouseType)
      console.log('this.stockOutFormOv.stockOutType',this.stockOutFormOv.stockOutType)
      this.overseasOpen = false;
      this.open = false;
      this.resetstockOutFormOv();
      this.resetstockOutForm();
     /* if (this.warehouseType === 1 && this.stockOutFormOv.stockOutType == 2) {
        this.overseasOpen = false;
        this.resetstockOutFormOv();
      }else {
        this.open = false;
        this.resetstockOutForm();
      }*/

    },
    addDateRange(params, dateRange,dateRange2) {
      var search = params;
      search.outTimeBegin = "";
      search.outTimeEnd = "";
      if (null != dateRange && '' != dateRange) {
        search.outTimeBegin = dateRange[0];
        search.outTimeEnd = dateRange[1];
      }
      var search = params;
      search.approveTimeBegin = "";
      search.approveTimeEnd = "";
      if (null != dateRange2 && '' != dateRange2) {
        search.approveTimeBegin = dateRange2[0];
        search.approveTimeEnd = dateRange2[1];
      }
      return search;
    },
    // 表单重置
    resetstockOutForm(){
      this.stockOutForm = emptyForm;
      this.resetForm("stockOutForm");
    },
    // 表单重置
    resetstockOutFormOv(){
      this.stockOutFormOv = emptyForm;
      this.resetForm("stockOutFormOv");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.outDateRange = [];
      this.approvedateRange = [],
        this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChangeA(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {

      this.resetstockOutForm();
      this.resetstockOutFormOv();
      this.resetForm("createForm");
      this.createForm = {warehouseId:null,onlyWarehouseSubId:null, stockOutType:null, deliveryOutBillNumber:null};
      this.createFormOpen = true;

    },
    /** 修改按钮操作 */
    handleUpdate(row, action) {
      if (this.warehouseType == 1 && row.stockOutType == 2) {
        //   this.$refs.stockOutForm.resetFields();
        this.resetstockOutForm();
        this.action = action;
        this.stockOutId = row.id;
        // this.stockOutForm = emptyForm;
        // this.stockOutForm.stockOutDetailList = emptyRow;
        // getStockOutById(row.id).then(response => {
        getStockOutOvById(row.id).then(response => {
          this.stockOutFormOv = response.data;

          this.stockOutFormOv.stockOutDetailList.forEach((item,i)=>{
            item.toOutQty = item.takeCount - item.outedQty
          })

          this.overseasOpen = true;
          this.title="出仓单编号：" + row.id;
          this.$forceUpdate();
        });
      }else{
        //   this.$refs.stockOutForm.resetFields();
        this.resetstockOutForm();
        this.action = action;
        this.stockOutId = row.id;
        getStockOutById(row.id).then(response => {
          this.stockOutForm = response.data;
          console.info('getStockOutBy id other file ', this.stockOutForm.otherFile);
          console.info('getStockOutBy ', this.stockOutForm);
          if(this.stockOutForm.stockOutType == 0 || this.stockOutForm.stockOutType == 2
            || this.stockOutForm.stockOutType == 4){
            this.stockQtyLabel="冻结库存";
          }else {
            this.stockQtyLabel="库存数量";
          }
          this.open = true;
          this.title="出仓单编号：" + row.id;
          this.$forceUpdate();
        });
      }
    },

    /** 提交按钮 */
    submitForm(action) {

      let that = this;
      let formData = new FormData();
      this.$refs["stockOutForm"].validate(valid => {
        if (valid) {

          if (this.warehouseType == 1 && this.stockOutFormOv.stockOutType == 2) {

            var len = this.stockOutFormOv.stockOutDetailList.length;
            for (let i = 0; i < len; i++) {
              if (action === 'submit' && this.stockOutFormOv.stockOutDetailList[i].productId == null) {
                this.msgInfo('商品不能为空');
                return false;
              }
              if (this.stockOutFormOv.stockOutDetailList[i].outQty == null) {
                this.msgInfo('请输入商品出仓数量');
                return;
              }
              if (this.stockOutFormOv.stockOutDetailList.length == 1) {
                if (this.stockOutFormOv.stockOutDetailList[i].outQty == 0) {
                  this.msgInfo('请输入商品出仓数量');
                  return;
                }
              }
              if (this.stockOutFormOv.stockOutDetailList[i].outQty > this.stockOutFormOv.stockOutDetailList[i].toOutQty) {
                this.msgInfo('商品出仓数量不能大于待提货数量。');
                return;
              }

              if (this.stockOutFormOv.stockOutDetailList[i].outQty > (this.stockOutFormOv.stockOutDetailList[i].lockQty + this.stockOutFormOv.stockOutDetailList[i].stockQty)) {
                this.msgInfo('商品出仓数量不能大于库存数量。');
                return;
              }

            }
            const loading = this.$loading({
              lock: true,
              text: 'Loading',
              spinner: 'el-icon-loading',
              background: 'rgba(0, 0, 0, 0.7)'
            });
            if (this.stockOutFormOv.id) {
              formData.append("id", this.stockOutFormOv.id);
            }
            if (this.stockOutFormOv.deliveryOutBillNumber) {
              formData.append("deliveryOutBillNumber", this.stockOutFormOv.deliveryOutBillNumber);
            }
            if (this.stockOutFormOv.orderDeliveryId) {
              formData.append("orderDeliveryId", this.stockOutFormOv.orderDeliveryId);
            }

            formData.append("warehouseId", this.stockOutFormOv.warehouseId);
            formData.append("warehouseSubId", this.stockOutFormOv.warehouseSubId);
            formData.append("stockOutType", this.stockOutFormOv.stockOutType);

            formData.append("status", 0);
            formData.append("uploadFile", that.uploadFile);
            if (that.stockOutFormOv.remark) {
              formData.append("remark", this.stockOutFormOv.remark);
            }
            if (that.stockOutFormOv.otherFile) {
              formData.append("otherFile", that.stockOutFormOv.otherFile);
            }

            var detailList = [];
            var detailObj = null;
            var len = this.stockOutFormOv.stockOutDetailList.length;
            for (var i = 0; i < len; i++) {
              detailObj = this.stockOutFormOv.stockOutDetailList[i];

              detailList.push({
                id: detailObj.id,
                stockOutId: detailObj.stockOutId,
                productId: detailObj.productId,
                skuStockId: detailObj.skuStockId,
                takeCount: detailObj.takeCount,
                outQty: detailObj.outQty == null ? 0 : detailObj.outQty,
                unitId: detailObj.unitId
              });
            }
            formData.append("detailListJson", JSON.stringify(detailList));
            if (formData.get("id")) {
              updateStockOut(formData).then(response => {
                loading.close();
                that.msgSuccess("修改成功");
                that.overseasOpen = false;
                that.getList();
              }).catch(() => {
                loading.close();
              });
            } else {
              addStockOut(formData).then(response => {
                loading.close();
                that.msgSuccess("创建成功");
                that.overseasOpen = false;
                that.getList();
              }).catch(() => {
                loading.close();
              });
            }

          } else {
            var len = this.stockOutForm.stockOutDetailList.length;
            if (action === 'submit' && len == 0) {
              this.msgInfo('请至少选择一种商品。');
              return;
            }
            if (this.stockOutForm.stockOutType == 0 && this.stockOutForm.stockOutDetailList.length == 1 && this.stockOutForm.stockOutDetailList[0].outQty == 0) {
              this.msgInfo('出仓数量不能为0');
              return;
            }

            for (var i = 0; i < len; i++) {
              if (action === 'submit' && this.stockOutForm.stockOutDetailList[i].productId == null) {
                this.msgInfo('商品不能为空');
                return false;
              }
              if (this.stockOutForm.stockOutDetailList[i].outQty == null) {
                this.msgInfo('请输入商品出仓数量');
                return;
              }
              //销售出仓 出仓数量可以为 0
              if (this.stockOutForm.stockOutType != 0 && this.stockOutForm.stockOutDetailList[i].outQty < 1) {
                this.msgInfo('商品出仓数量不能小于1');
                return;
              }
              if (this.stockOutForm.stockOutType == 1) {//其他
                if (this.stockOutForm.stockOutDetailList[i].outQty > this.stockOutForm.stockOutDetailList[i].stockQty) {
                  this.msgInfo('商品出仓数量不能大于库存数量。');
                  return;
                }
              } else {
                if (this.stockOutForm.stockOutType == 0) {//销售出仓
                  let availQty = 0;
                  if (this.stockOutForm.stockOutDetailList[i].subStockQty != undefined && this.stockOutForm.stockOutDetailList[i].subStockQty != null) {
                    availQty = this.stockOutForm.stockOutDetailList[i].subStockQty
                  }
                  if (this.stockOutForm.stockOutDetailList[i].stockQty != undefined && this.stockOutForm.stockOutDetailList[i].stockQty != null) {
                    availQty = this.stockOutForm.stockOutDetailList[i].stockQty
                  }
                  if (this.stockOutForm.stockOutDetailList[i].outQty > (this.stockOutForm.stockOutDetailList[i].lockQty + availQty)) {
                    this.msgInfo('销售类型出仓时，商品出仓数量不能大于可用库存加上冻结库存的数量。');
                    return;
                  }
                  if (this.stockOutForm.stockOutDetailList[i].outQty > (this.stockOutForm.stockOutDetailList[i].toOutQty)) {
                    this.msgInfo('销售类型出仓时，商品出仓数量不能大于待出仓数量。');
                    return;
                  }
                } else {
                  if (this.stockOutForm.stockOutDetailList[i].outQty > this.stockOutForm.stockOutDetailList[i].lockQty) {
                    this.msgInfo('商品出仓数量不能大于冻结库存。');
                    return;
                  }
                }

              }

            }
            if (this.stockOutForm.id) {
              formData.append("id", this.stockOutForm.id);
            }
            if (this.stockOutForm.deliveryOutBillNumber) {
              formData.append("deliveryOutBillNumber", this.stockOutForm.deliveryOutBillNumber);
            }
            if (this.stockOutForm.orderDeliveryId) {
              formData.append("orderDeliveryId", this.stockOutForm.orderDeliveryId);
            }

            formData.append("warehouseId", this.stockOutForm.warehouseId);
            formData.append("warehouseSubId", this.stockOutForm.warehouseSubId);
            formData.append("stockOutType", this.stockOutForm.stockOutType);

            formData.append("status", 0);
            formData.append("uploadFile", that.uploadFile);
            if (that.stockOutForm.remark) {
              formData.append("remark", this.stockOutForm.remark);
            }
            if (that.stockOutForm.otherFile) {
              formData.append("otherFile", that.stockOutForm.otherFile);
            }


            var detailList = [];
            var detailObj = null;
            var len = this.stockOutForm.stockOutDetailList.length;
            for (var i = 0; i < len; i++) {
              detailObj = this.stockOutForm.stockOutDetailList[i];

              detailList.push({
                id: detailObj.id,
                stockOutId: detailObj.stockOutId,
                productId: detailObj.productId,
                skuStockId: detailObj.skuStockId,
                //takeCount:detailObj.takeCount,
                outQty: detailObj.outQty == null ? 0 : detailObj.outQty,
                unitId: detailObj.unitId
              });
            }
            formData.append("detailListJson", JSON.stringify(detailList));
            const loading = this.$loading({
              lock: true,
              text: 'Loading',
              spinner: 'el-icon-loading',
              background: 'rgba(0, 0, 0, 0.7)'
            });


            if (formData.get("id")) {
              updateStockOut(formData).then(response => {
                loading.close();
                that.msgSuccess("修改成功");
                that.open = false;
                that.getList();
              }).catch(() => {
                loading.close();
              });
            } else {
              addStockOut(formData).then(response => {
                loading.close();
                that.msgSuccess("创建成功");
                that.open = false;
                that.getList();
              }).catch(() => {
                loading.close();
              });
            }
          }
        }
      });

    },


    submitCreate(){
        console.log('createForm.outType', this.createForm.outType);
        if (this.createForm.warehouseId == null){
          this.msgInfo('请选择仓库。');
          return;
        }
        if (this.createForm.onlyWarehouseSubId == null){
          this.msgInfo('请选择子仓库。');
          return;
        }

        if (this.createForm.outType == null){
          this.msgInfo('请选择出仓类型。');
          return;
        }
      if (this.createForm.outType == 0 && this.createForm.deliveryOutBillNumber == null){
        this.msgInfo('请输入送货单号。');
        return;
      }
        if (this.createForm.outType == 2 && this.createForm.deliveryOutBillNumber == null){
          this.msgInfo('请输入提货单编号。');
          return;
        }

      if (this.createForm.outType == 4 && this.createForm.deliveryOutBillNumber == null){
        this.msgInfo('请输入内部销售单编号。');
        return;
      }
        if (this.createForm.outType == 4 && this.createForm.deliveryOutBillNumber == null){
          this.msgInfo('请输入内部销售单编号。');
          return;
        }

        this.title = "创建出仓单";

        this.action ='edit';

        //如果是海外自提，单独打开一个页面
        if (this.warehouseType ==1 &&this.createForm.outType==2){
          this.stockOutFormOv.id = null;
          this.stockOutFormOv.outTime = null;
          this.stockOutFormOv.warehouseId = this.createForm.warehouseId;
          this.stockOutFormOv.warehouseSubId = this.createForm.onlyWarehouseSubId;
          this.stockOutFormOv.stockOutType = this.createForm.outType;

          this.stockOutFormOv.deliveryOutBillNumber = this.createForm.deliveryOutBillNumber;
          this.stockOutFormOv.orderDeliveryId = this.createForm.deliveryId;
          this.stockOutFormOv.status=0;
          this.stockOutFormOv.stockOutDetailList = [];
          this.stockOutFormOv.expressCompany = null;
          this.stockOutFormOv.expressNo = null;
          this.stockOutFormOv.remark = null;
          this.stockOutFormOv.otherFile = null;
          this.uploadFile = null;
            var len = this.createForm.stockOutDetailList.length;

            var product = null;
            var item = null;
            console.log('this.createForm.stockOutDetailList',this.createForm.stockOutDetailList)
            for (var i=0;i<len;i++) {
              item = this.createForm.stockOutDetailList[i];
              console.log('item',item)
              product = {productId: item.productId};
              product.productName = item.productName;
              product.skuStockId = item.skuStockId;
              product.spData = item.spData;
              product.takeCount = item.takeCount;
              product.stockQty = item.stockQty;
              product.lockQty = item.lockQty;
              product.outQty = 0
              product.toOutQty = item.takeCount - item.outQty
              product.unitId = item.unitId;
              product.unitName = null;
              //product.subStockQty = item.subStockQty;
              // product.toOutQty = (item.takeCount - item.outQty)
              // product.outQty = item.outQty
              this.stockOutFormOv.stockOutDetailList.push(product);
              console.log('this.stockOutFormOv',this.stockOutFormOv)
            }

          this.createFormOpen = false;
          this.overseasOpen = true;
        }else{
        this.stockOutForm.id = null;
        this.stockOutForm.outTime = null;
        this.stockOutForm.warehouseId = this.createForm.warehouseId;
        this.stockOutForm.warehouseSubId = this.createForm.onlyWarehouseSubId;
        this.stockOutForm.stockOutType = this.createForm.outType;

        this.stockOutForm.deliveryOutBillNumber = this.createForm.deliveryOutBillNumber;
        this.stockOutForm.orderDeliveryId = this.createForm.deliveryId;
        this.stockOutForm.status=0;
        this.stockOutForm.stockOutDetailList = [];
        this.stockOutForm.expressCompany = null;
        this.stockOutForm.expressNo = null;
        this.stockOutForm.remark = null;
        this.stockOutForm.otherFile = null;
        this.uploadFile = null;
        if (this.createForm.outType === 0 || this.createForm.outType === 2 || this.createForm.outType === 4) {
          var len = this.createForm.stockOutDetailList.length;

          var product = null;
          var item = null;
          for (var i=0;i<len;i++) {
            item = this.createForm.stockOutDetailList[i];
            product = {productId: item.productId};
            product.productName = item.productName;
            product.skuStockId = item.skuStockId;
            product.spData = item.spData;
            product.outQty = item.outQty;
            product.toOutQty = item.toOutQty;
            product.unitId = item.unitId;
            product.unitName = null;
            product.lockQty = item.stockQty;
            product.subStockQty = item.subStockQty;
            this.stockOutForm.stockOutDetailList.push(product);
          }
          if(this.stockOutForm.stockOutType == 0 || this.stockOutForm.stockOutType == 2
            || this.stockOutForm.stockOutType == 4) {
            this.stockQtyLabel="冻结库存";
          }else {
            this.stockQtyLabel="库存数量";
          }
        }
          this.createFormOpen = false;
          this.open = true;
      }

    },
    /**  提交操作 */
    submitStockOut() {
      return this.submitForm('submit');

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
            for (let a = 0; a < this.warehouseIdOptions.length; a++) {
              if (this.warehouseIdOptions[a].key === warehouseSubList[i].warehouseId) {
                optionObj.typeName = this.warehouseIdOptions[a].value
              }
            }
            optionArr.push(optionObj);
          }
          this.warehouseSubOptions = optionArr;
        }
      })
    },

    approveStockOut() {
      console.log('this.warehouseType',this.warehouseType)
      console.log('this.stockOutFormOv.stockOutType',this.stockOutFormOv.stockOutType)
      if (this.warehouseType == 1 && this.stockOutFormOv.stockOutType == 2) {
        var obj = {id: this.stockOutFormOv.id, status: 1,stockOutType:this.stockOutFormOv.stockOutType};
      }else {
        var obj = {id: this.stockOutForm.id, status: 1,stockOutType:0};
      }
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      });
      console.log('obj',obj)
      approveStockOut(obj).then(response => {
        loading.close();
        this.msgSuccess("审批成功");
        this.open = false;
        this.overseasOpen = false;
        this.getList();
      }).catch(() => {
        loading.close();
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm('是否确认删除出仓单编号为"' + ids + '"的数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return delStockOut(ids);
      }).then(() => {
        this.getList();
        this.msgSuccess("删除成功");
      })
    },
    //取消按钮
    handleCancel(row){
      const ids = row.id ||ids
      let query ={
        id : ids ,
        stockOutType: row.stockOutType
      }
      this.$confirm('是否确认取消出仓单编号为' + ids + '的数据项？', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return cancelOv(query);
      }).then(() => {
        this.getList();
        this.msgSuccess("取消成功");
      })
    },
    //删除按钮
    handleDeleteTable(index){
      this.$delete(this.stockOutForm.stockOutDetailList,index);
/*      if (this.warehouseType == 1 && this.stockOutFormOv.stockOutType==2) {
        this.$delete(this.stockOutFormOv.stockOutDetailList,index);
      }else {
        this.$delete(this.stockOutForm.stockOutDetailList,index);
      }*/

    },
    //拒绝
    rejectForm(){
      if (this.rejectTextarea === ''){
        this.msgError("拒绝理由不能为空");
        return;
      }
      this.stockOutForm.rejectReason = this.rejectTextarea;
      let params = new URLSearchParams();
      params.append('stockInId', this.stockInId);
      params.append('rejectReason', this.stockOutForm.rejectReason);
      rejectStockIn(params).then(response => {
        this.msgSuccess("拒绝成功");
        this.open = false;
        this.rejectVisible = false;
        this.getList();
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

        let wLen = this.warehouseIdOptions.length;
       /* for (let i=0;i<wLen;i++) {
          if (value == this.warehouseIdOptions[i].key) {
            this.warehouseType = this.warehouseIdOptions[i].type;
            break;
          }
        }*/

        this.getWarehouseSubOptions(this.warehouseIdOptions);
      });
    },
    skuProductNameFormat(row, column) {
      var spData = '';
      if (row.spData) {
        try {
          var obj = eval(row.spData);
          for (var i=0; i<obj.length;i++) {
            spData = spData +  obj[i].key + ': ' + obj[i].value + ' ';
          }
        } catch (error) {
          console.log('sku id error', error);
          return row.spData;
        }

      }
      return spData;
    },
    stockQtyFormat(row, column){
      if (this.stockOutForm.stockOutType == 0 || this.stockOutForm.stockOutType == 2
        || this.stockOutForm.stockOutType == 4) {
        return row.lockQty;
      }else {
        return row.stockQty;
      }
    },
    availQtyFormat(row, column) {
       if (row.subStockQty != undefined && row.subStockQty != null) {
         return row.subStockQty;
       }
      if (row.stockQty != undefined && row.stockQty != null) {
        return row.stockQty;
      }
    },
    rejectStockOut() {
      this.rejectReasonDialogOpen = true;
      this.rejectReasonText ='';
    },
    submitReject() {
      var data = {};
      data.rejectReason = this.rejectReasonText;

      if (this.warehouseType == 1 && this.stockOutFormOv.stockOutType == 2) {
        data.id = this.stockOutFormOv.id;
        data.stockOutType = this.stockOutFormOv.stockOutType;

      }else {
        data.id = this.stockOutForm.id;
        data.stockOutType = this.stockOutForm.stockOutType;
      }

      data.status = 2;// 1: 审批通过， 2:拒绝
      let that = this;
      approveStockOut(data).then(response => {
        that.msgSuccess("审批成功");

        this.open = false;
        this.overseasOpen = false;
        that.rejectReasonDialogOpen = false;
        that.getList();

      });
    },
    cancelRejectReason() {
      this.rejectReasonDialogOpen = false;
    },
    shopOrderQuery(){
      if(this.createForm.warehouseId == null){
        this.msgInfo('请先选择仓库。');
        return;
      }
      if(this.createForm.onlyWarehouseSubId == null){
        this.msgInfo('请先选择子仓库。');
        return;
      }
      this.shopOrderQueryParams.status = 7;//只查待发货状态
      this.shopOrderQueryParams.warehouseId = this.createForm.warehouseId;
      this.shopOrderQueryParams.warehouseSubId = this.createForm.onlyWarehouseSubId;
      this.shopOrderQueryParams.warehouseType = this.createForm.warehouseType;
      this.shopOrderOpen = true;
    },
    setShopOrder(data) {

      this.createForm.stockOutDetailList = [];
      var len = data.productList.length;
      var product = null;
      for (var i=0;i<len;i++) {
        product = {productId: data.productList[i].productId};
        product.productName = data.productList[i].productName;
        product.skuStockId = data.productList[i].productSkuId;
        product.spData = data.productList[i].productAttr;
        product.outQty = data.productList[i].toOutQty;//出仓数量为送货单的未出仓数量
        product.toOutQty = data.productList[i].toOutQty;
        product.stockQty = data.productList[i].lockQty;
        product.subStockQty = data.productList[i].stockQuantity;//可用库存
        product.unitId = data.productList[i].erpUnitId;
        product.unitName = null;
        console.log('setShopOrder product', product)
        this.createForm.stockOutDetailList.push(product);
      }

      this.createForm.deliveryOutBillNumber = data.orderSn;
      this.createForm.deliveryId = data.deliveryId;
      this.shopOrderOpen  = false;
    },
    takeDeilveryQuery(){
      if(this.createForm.warehouseId == null) {
        this.msgInfo('请先选择仓库。');
        return;
      }
      if(this.createForm.onlyWarehouseSubId == null) {
        this.msgInfo('请选择子仓库。');
        return;
      }
      this.takeDeliveryQueryParams.status = 0;//只查待取货状态
      this.takeDeliveryQueryParams.warehouseId = this.createForm.warehouseId;
      this.takeDeliveryQueryParams.warehouseSubId = this.createForm.onlyWarehouseSubId;
      this.takeDeliveryQueryParams.StockOutStatusList = [0,1];//未出仓的 ,出仓中
      //this.takeDeliveryQueryParams.queryType  = 2 //出仓
      this.takeDeliveryQueryParams.type = 0; //出仓
      this.takeDeilveryOpen = true;
    },
    setTakeDelivery(data) {
      this.createForm.stockOutDetailList = [];
      console.log('setTakeDelivery',data)
      var len = data.productList.length;
      var product = null;
      console.log('this.warehouseType',this.warehouseType)
      console.log('this.createForm.outType',this.createForm.outType)
      if (this.warehouseType == 1 && this.createForm.outType == 2) {
        for (var i=0;i<len;i++) {
          product = {productId: data.productList[i].productId};
          product.productName = data.productList[i].productName;
          product.skuStockId = data.productList[i].productSkuId;
          product.spData = data.productList[i].productAttr;
          product.takeCount = data.productList[i].takeCount;
          product.outQty = data.productList[i].outQty;
          product.stockQty = data.productList[i].stockQty;
          product.lockQty = data.productList[i].lockQty;
          product.unitId = data.productList[i].erpUnitId;
          product.unitName = null;
          this.createForm.stockOutDetailList.push(product);
        }
      }else{
        for (var i=0;i<len;i++) {
          product = {productId: data.productList[i].productId};
          product.productName = data.productList[i].productName;
          product.skuStockId = data.productList[i].productSkuId;
          product.spData = data.productList[i].productAttr;
          product.outQty = data.productList[i].outQty;
          product.stockQty = data.productList[i].lockQty;
          product.unitId = data.productList[i].erpUnitId;
          product.unitName = null;
          this.createForm.stockOutDetailList.push(product);
        }
      }
      console.log('this.createForm',this.createForm)

      this.createForm.deliveryOutBillNumber = data.id;
      this.takeDeilveryOpen  = false;
    },
    warehouseChange(value) {
      var len = this.warehouseIdOptions.length;
      for (var i=0;i<len;i++) {
        if (value == this.warehouseIdOptions[i].key) {
          this.createForm.warehouseType = this.warehouseIdOptions[i].type;
          break;
        }
      }
      var tlen = this.outTypeOptions.length;
      if (this.createForm.warehouseType == 2 ) {//海外仓
        for (var i=0;i<tlen;i++) {
          if (this.outTypeOptions[i].dictValue == 0
            || this.outTypeOptions[i].dictValue == 3) {//销售
            this.outTypeOptions[i].disabled = true;
          } else {
            this.outTypeOptions[i].disabled = false;
          }
        }
      }else {
        for (var i=0;i<tlen;i++) {
          if (this.outTypeOptions[i].dictValue == 2
            || this.outTypeOptions[i].dictValue == 3) {//自提
            this.outTypeOptions[i].disabled = true;
          } else {
            this.outTypeOptions[i].disabled = false;
          }
        }
      }

     if(value == this.franchiseeWarehouseId){ //加盟仓
        for (var i=0;i<tlen;i++) {
          if (this.outTypeOptions[i].dictValue == 0 || this.outTypeOptions[i].dictValue == 2 || this.outTypeOptions[i].dictValue == 3 ){
            this.outTypeOptions[i].disabled = true
          }else {
            this.outTypeOptions[i].disabled = false
          }
        }
      }
      let sLen = this.warehouseSubOptions.length
      this.onlyWarehouseSubOptions=[]
      this.createForm.onlyWarehouseSubId=null
      for (let i = 0; i < sLen; i++) {
        if (value == this.warehouseSubOptions[i].warehouseId) {
          this.onlyWarehouseSubOptions.push(this.warehouseSubOptions[i])
        }
      }

      this.createForm.stockOutDetailList = [];

      this.$forceUpdate();
    },
    cancelCreate(){
      this.createFormOpen = false;
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有出仓单数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return exportOut(queryParams);
      }).then(response => {
        this.download(response.msg);
      })
    },
    handleExpressInfo(row) {
      console.log("row", row);
      this.expressInfoTitle='物流信息-出仓单编号: ' + row.id;
      this.expressInfoShow =true;
      if (row.expressNo == null) {
        this.isEditExpress = true;
      } else {
        this.isEditExpress = false;
      }
      this.expressInfo = {id:row.id, outTime: row.outTime, expressCompany: row.expressCompany, expressNo: row.expressNo};
      this.dialogInfo = {expressNo: row.expressNo, status: row.status }
      this.uploadFiles = []
      getWaybillInfo(row.id).then(response=>{
        if(response.data) {
          console.log('response',response)
          if(response.data.waybillNumber) {
            var waybillNumber = JSON.parse(response.data.waybillNumber);
             console.log(waybillNumber)
            if(waybillNumber.length != 0) {
                if(waybillNumber[0].pic) {
                  let picArr = waybillNumber[0].pic;
                  picArr.forEach(v => {
                    this.uploadFiles.push(v);
                  })
                }
            }
          }
        }

      })
    },

    getFileUrl(data) {
      return data ? process.env.VUE_APP_BASE_API + data:null;
    },

    handleCancelDialog() {
      this.fileLists = [];
      this.expressInfoShow = false;
    },
    submitExpress() {
      var outTimeStr = this.parseTime(this.expressInfo.outTime, '{y}-{m}-{d} {h}:{i}:{s}');
      let formData = new FormData();
      formData.append('id', this.expressInfo.id);
      formData.append('outTime', outTimeStr);
      formData.append('expressCompany',this.expressInfo.expressCompany);
      formData.append('expressNo', this.expressInfo.expressNo);

      // 如果有上传图片
      if(this.expressInfo.pictureFiles) {
        for (let i = 0; i < this.expressInfo.pictureFiles.length; i++) {
          formData.append('file',this.expressInfo.pictureFiles[i].raw)
        }
      }


      editExpress(formData).then(response => {
        this.msgSuccess("保存成功");
        this.expressInfoShow = false;
        this.getList();
      });

    },



    goBackCreate() {
      this.open = false;
      this.createFormOpen = true;
    },
    getErpDetailListSizeLimit() {
      getErpDetailListSizeLimit().then(response => {

        this.detailListLimit = response.data;
      });
    },
    handleRemove(file, fileList) {
      console.log(file, fileList);
    },
    handlePreview(file) {
      console.log(file);
    },
    handleExceed(files, fileList) {
      this.$message.warning(`只能上传一个文件！`);
    },
    beforeRemove(file, fileList) {
      return this.$confirm(`确认删除此文件： ${ file.name } ？`);
    },
    handleFileSelect(file, fileList){

      console.info('get file :   ' + file.name);
      this.uploadFile = file.file;
    },
    getFileMaxSize(query) {
      getSysConfigByConfigKey(query).then(response => {
          if (response.msg != "" && response.msg != null) {
            this.fileMaxSize = response.msg
          } else {
            this.fileMaxSize = 1;//默认1MB
          }
        }
      );
    },
    openLoading() {
      this.loadingImg = this.$loading({
        lock: true,
        text: '拼命读取中',
        spinner: "el-icon-loading",
        background: "rgba(0, 0, 0, 0.7)"
      });
    },
    requestUpload(file) {
      console.info('request upload.....');
      this.uploadFile = file.file;
    },
    beforeUpload(file) {
      console.info('beforeUpload..............');
      this.openLoading();
      const fileMaxSize = this.fileMaxSize;
      console.info('file type: ' + file.type);
      if (file.type != "image/jpeg" && file.type != "image/jpg" && file.type != "image/png"
        && file.type != "image/gif"  && file.type != "application/pdf") {
        this.msgError('文件上传错误，请上传图片类型为,如：JPG，PNG后缀的文件或PDF文件。');
        this.loadingImg.close();
        return false;
      } else  if (file.size > fileMaxSize * 1024 * 1024) {
        this.msgError('上传文件不能大于' + fileMaxSize.toString() + "M");
        this.loadingImg.close();
        return false;
      }
      this.loadingImg.close();
    },getFilePath(data) {
      return process.env.VUE_APP_BASE_API + data;
    },deleteFile() {
      var that = this;
      this.$confirm('确定删除此文件吗？确定后需点击保存按钮将删除此文件！', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        that.stockOutForm.otherFile = null;
        that.uploadFile = null;
      });
    },checkFileList(files, fileList){
      console.info('checkFileList fileList', fileList);
      console.info('checkFileList', files);
      this.msgInfo("只能上传一个文件，请先删除之前选中的文件再进行上传！");
    }, openRfidList(row) {

      this.productRfidDetail=  {};
      this.productRfidDetail.id = row.stockOutId;
      this.productRfidDetail.detailId = row.id;
      this.productRfidDetail.productId = row.productId;
      this.productRfidDetail.skuStockId = row.skuStockId;
      this.productRfidDetail.productName = row.productName;
      this.productRfidDetail.productSkuName = this.skuProductNameFormat(row);
      this.productRfidOpen = true;
    },
    b2bOrderQuery(){
      if(this.createForm.warehouseId == null) {
        this.msgInfo('请先选择仓库。');
        return;
      }
      if(this.createForm.onlyWarehouseSubId == null) {
        this.msgInfo('请选择子仓库。');
        return;
      }
      //查询内部销售已确认的
      this.b2bOrderQueryParams.statusList = [3];
      this.b2bOrderQueryParams.warehouseId = this.createForm.warehouseId;
      this.b2bOrderQueryParams.warehouseSubId = this.createForm.onlyWarehouseSubId;
      this.b2bOrderQueryParams.isStockOut = 0;//未出仓的
      this.b2bOrderOpen = true;
    },
    setB2bOrder(data) {

      this.createForm.stockOutDetailList = [];
      var len = data.productList.length;
      var product = null;
      for (var i=0;i<len;i++) {
        product = {productId: data.productList[i].productId};
        product.productName = data.productList[i].productName;
        product.skuStockId = data.productList[i].skuStockId;
        product.spData = data.productList[i].productSku;
        product.outQty = data.productList[i].quantity;
        product.unitId = data.productList[i].unitId;
        product.stockQty = data.productList[i].lockQuantity;
        product.unitName = null;

        this.createForm.stockOutDetailList.push(product);
      }
      this.createForm.deliveryOutBillNumber = data.id;
      this.createForm.warehouseSubId = data.warehouseSubId;
      this.b2bOrderOpen  = false;
    },
    //导出出仓单报表
    toExpectReport() {
      expectReport(this.stockOutId).then(response => {
        this.download(response.msg);
        this.msgSuccess("导出成功");
      })
    },
    exportShippingForm(orderDeliveryId) {
      window.location.href = process.env.VUE_APP_BASE_API + `/shop/order/exportShippingForm/${orderDeliveryId}`
    },
    cleanValue(value){
      this.queryParams.id = value.replace(/[^\d]/g,'');
      return value.replace(/[^\d]/g,'');
    },
  },
};
</script>

<style scoped>
/* /deep/.el-upload-list__item {
  width: 118px;
  height: 65px;
}

/deep/ .el-upload--picture-card {
  width: 116px;
  height: 65px;
  line-height: 65px;
} */
/deep/ .el-upload-list--picture .el-upload-list__item-thumbnail {
  width: 118px!important;
}
/deep/ .el-upload-list__item .el-icon-close {
  display: block;
}

.pictureImg {
  display: flex;
  justify-content: flex-start;
  flex-wrap: wrap;
}
.pictureImg .img-item {
    width: 80px;
    height: 80px;
    border-radius: 6px;
    overflow: hidden;
    /* border: 1px solid #c0ccda; */
    box-sizing: border-box;
    margin: 0 8px 8px 0;
}
.pictureImg .img-item img {
  width: 100%;
  height: 100%;

}
</style>

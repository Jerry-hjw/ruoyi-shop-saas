<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto" >
      <el-form-item label="调价单编号" prop="id">
        <el-input
          v-model="queryParams.id"
          placeholder="请输入调价单编号"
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
          @keyup.enter.native="handleQuery"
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
          v-hasPermi="['shop:changeProductPrice:add']"
        >新增
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="changeProductPriceList" >
      <el-table-column label="调价单编号" align="center" prop="id"/>
      <el-table-column label="标题" align="center" prop="title"/>
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          <span>{{ scope.row.status | formatProductChangePriceStatus }}</span>
        </template>
      </el-table-column>
      <!--      <el-table-column label="拒绝理由" align="center" prop="rejectReason"/>-->
      <el-table-column label="创建人" align="center" prop="creatorName"/>
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="审核人" align="center" prop="checkerName"/>
      <el-table-column label="审核时间" align="center" prop="approveTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark"/>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" >
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleView(scope.row, 'approve')"
            v-if="scope.row.status == 0"
            v-hasPermi="['shop:changeProductPrice:check']"
          >审核
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleView(scope.row, 'update')"
            v-if="scope.row.status == 0"
            v-hasPermi="['shop:changeProductPrice:update']"
          >修改
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleView(scope.row, 'view')"
            v-hasPermi="['shop:changeProductPrice:view']"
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

    <!-- 采购单 -->
<!--    <el-dialog :title="title" :visible.sync="open" width="80%" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="auto" :inline="true">
        <el-row>
          <el-form-item label="标题" prop="title">
            <template v-if="form.action === 'view' || form.action === 'approve'">
              <span class="mr20">{{form.title || '无'}}</span>
            </template>
            <template v-else>
              <el-input v-model="form.title" maxlength="200" style="width:500px;" placeholder="请输入标题"
                        :disabled="form.action === 'view' || form.action === 'approve'"
              />
            </template>
          </el-form-item>
        &lt;!&ndash; </el-row>
        <el-row> &ndash;&gt;
          <el-form-item label="仓库类型" prop="warehouseType">
            &lt;!&ndash; <template v-if="typeForm.warehouseType >= 0 && warehouseTypeOptions[typeForm.warehouseType]">
              {{warehouseTypeOptions[typeForm.warehouseType].dictLabel}}
            </template> &ndash;&gt;
            <template v-if="form.action === 'view' || form.action === 'approve' || form.action === 'update'">
              {{formatWarehouseType(form.warehouseType)}}
            </template>
            <template v-else-if="typeForm.warehouseType >= 0 ">
              {{formatWarehouseType(typeForm.warehouseType)}}
            </template>
          </el-form-item>
        &lt;!&ndash; </el-row>
        <el-row> &ndash;&gt;
          <el-form-item label="备注" prop="remark">
            <template v-if="form.action === 'view' || form.action === 'approve'">
              {{form.remark || '无'}}
            </template>
            <template v-else>
              <el-input
                style="width:500px"
                type="textarea"
                :disabled="form.action === 'view' || form.action === 'approve'"
                v-model="form.remark"
                placeholder="请输入备注"
                maxlength="200"
                :autosize="{ minRows: 2, maxRows: 4}"
              />
            </template>

          </el-form-item>
        </el-row>
      </el-form>

      <div style="margin-top: 10px"></div>
      <el-button
        type="primary"
        icon="el-icon-plus"
        v-show="!(form.action === 'view' || form.action=== 'approve')"
        size="mini"
        @click="handleStockOutAdd"
        v-hasPermi="['shop:changeProductPrice:add']"
      >新 增
      </el-button>
      <div style="margin-top: 10px"></div>
      &lt;!&ndash;  添加修改或者是审批的弹框&ndash;&gt;
      <el-table
        v-loading="loading"
        :data="tableData"
        @selection-change="handleSelectionChange"
        max-height="350"
        row-key="productId"
        :default-expand-all="true"
        :tree-props="{children: 'compositeModelList'}"
      >
        <el-table-column label="商品编号" align="center" prop="productId" width="110">
        </el-table-column>
        <el-table-column label="商品" align="center" prop="productName">
          <template slot-scope="scope">
            <el-tag type="danger" size="mini" v-if="scope.row.isRemovable" style="margin-right:5px">复合商品</el-tag>
            <span>{{ scope.row.productName }}</span>
          </template>
        </el-table-column>

        <el-table-column label="规格" align="center" prop="skuName"  width="100">
          <template slot-scope="scope">
            <template v-if="form.action === 'view' || form.action=== 'approve' || form.action === 'update'">
              {{scope.row.skuName}}
            </template>
            <template v-else-if="form.action === 'create' ">
              {{scope.row.skuName}}
            </template>
          </template>
        </el-table-column>
&lt;!&ndash;        <el-table-column label="成本价" align="center" prop="unitCost"  width="90">
        </el-table-column>&ndash;&gt;
&lt;!&ndash;        <el-table-column label="最高进货价" align="center" prop="inPrice" width="90">
        </el-table-column>&ndash;&gt;
        <el-table-column label-class-name="deleteLine" label="零售价" align="center" prop="originalPrice" width="130">
          <template slot-scope="scope">
            <template v-if="form.action === 'view' || form.action === 'approve' || scope.row.compositeProductId">
              {{sumPrice(scope.row.originalPrice,scope.row.productNum || 1)}}
            </template>
            <template v-else>
              <span>{{scope.row.originalPrice||0}}</span>
            </template>
            <div v-if="scope.row.productId">
              <div v-if="scope.row.originalPriceBefore>0">
                <s>{{sumPrice(scope.row.originalPriceBefore || 0,scope.row.productNum || 1)}}</s> → {{sumPrice(scope.row.originalPrice,scope.row.productNum || 1)}}
              </div>
              差额：
              <template v-if="scope.row.originalPriceBefore>0">
                <span :class="calculateTheDifference(scope.row.originalPrice || 0,scope.row.originalPriceBefore || 0)>0?'color-success':'color-danger'">
                  {{sumPrice(calculateTheDifference(scope.row.originalPrice || 0,scope.row.originalPriceBefore || 0),(scope.row.productNum || 1))}}
                </span>
              </template>
              <template v-else>
                <span class="color-danger">0</span>
              </template>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="会员价" align="center" prop="price" width="130">
          <template slot-scope="scope">
            <template v-if="form.action === 'view' || form.action === 'approve' || scope.row.compositeProductId">
              {{sumPrice(scope.row.price,scope.row.productNum || 1)}}
            </template>
            <template v-else>
              <span>{{scope.row.price||0}}</span>
            </template>
            <div v-if="scope.row.productId">
              <div v-if="scope.row.priceBefore>0">
                <s>{{sumPrice(scope.row.priceBefore || 0,scope.row.productNum || 1)}}</s> → {{sumPrice(scope.row.price,scope.row.productNum || 1)}}
              </div>
              差额：
              <template v-if="scope.row.priceBefore>0">
                <span :class="calculateTheDifference(scope.row.price || 0,scope.row.priceBefore || 0)>0?'color-success':'color-danger'">
                  {{sumPrice(calculateTheDifference(scope.row.price || 0,scope.row.priceBefore || 0),scope.row.productNum || 1)}}
                </span>
              </template>
              <template v-else>
                <span class="color-danger">0</span>
              </template>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="初级加盟价" align="center" prop="agentPrice" width="130">
          <template slot-scope="scope">
            <template v-if="form.action === 'view' || form.action === 'approve' || scope.row.compositeProductId">
              {{sumPrice(scope.row.agentPrice,scope.row.productNum || 1)}}
            </template>
            <template v-else>
              <span>{{scope.row.agentPrice||0}}</span>
            </template>
            <div v-if="scope.row.productId">
              <div v-if="scope.row.agentPriceBefore>0">
                <s>{{sumPrice(scope.row.agentPriceBefore || 0,scope.row.productNum || 1)}}</s> → {{sumPrice(scope.row.agentPrice,scope.row.productNum || 1)}}
              </div>
              差额：
              <template v-if="scope.row.agentPriceBefore>0">
                <span :class="calculateTheDifference(scope.row.agentPrice || 0,scope.row.agentPriceBefore || 0)>0?'color-success':'color-danger'">
                  {{sumPrice(calculateTheDifference(scope.row.agentPrice || 0,scope.row.agentPriceBefore || 0),scope.row.productNum || 1)}}
                </span>
              </template>
              <template v-else>
                <span class="color-danger">0</span>
              </template>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="高级加盟价" align="center" prop="secAgentPrice" width="130">
          <template slot-scope="scope">
            <template v-if="form.action === 'view' || form.action === 'approve' || scope.row.compositeProductId">
              {{sumPrice(scope.row.secAgentPrice,scope.row.productNum || 1)}}
            </template>
            <template v-else>
              <span>{{scope.row.secAgentPrice||0}}</span>
            </template>
            <div v-if="scope.row.productId">
              <div v-if="scope.row.secAgentPriceBefore>0">
                <s>{{sumPrice(scope.row.secAgentPriceBefore || 0,scope.row.productNum || 1)}}</s> → {{sumPrice(scope.row.secAgentPrice,scope.row.productNum || 1)}}
              </div>
              差额：
              <template v-if="scope.row.secAgentPriceBefore>0">
                <span :class="calculateTheDifference(scope.row.secAgentPrice || 0,scope.row.secAgentPriceBefore || 0)>0?'color-success':'color-danger'">
                  {{sumPrice(calculateTheDifference(scope.row.secAgentPrice || 0,scope.row.secAgentPriceBefore || 0),scope.row.productNum || 1)}}
                </span>
              </template>
              <template v-else>
                <span class="color-danger">0</span>
              </template>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="区域加盟价" align="center" prop="regionalAgentPrice" width="130">
          <template slot-scope="scope">
            <template v-if="form.action === 'view' || form.action === 'approve' || scope.row.compositeProductId">
              {{sumPrice(scope.row.regionalAgentPrice,scope.row.productNum || 1)}}
            </template>
            <template v-else>
              <span>{{scope.row.regionalAgentPrice||0}}</span>
            </template>
            <div v-if="scope.row.productId">
              <div v-if="scope.row.regionalAgentPriceBefore>0">
                <s>{{sumPrice(scope.row.regionalAgentPriceBefore || 0,scope.row.productNum || 1)}}</s> → {{sumPrice(scope.row.regionalAgentPrice,scope.row.productNum || 1)}}
              </div>
              差额：
              <template v-if="scope.row.regionalAgentPriceBefore>0">
                <span :class="calculateTheDifference(scope.row.regionalAgentPrice || 0,scope.row.regionalAgentPriceBefore || 0)>0?'color-success':'color-danger'">
                  {{sumPrice(calculateTheDifference(scope.row.regionalAgentPrice || 0,scope.row.regionalAgentPriceBefore || 0),scope.row.productNum || 1)}}
                </span>
              </template>
              <template v-else>
                <span class="color-danger">0</span>
              </template>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="省级加盟价" align="center" prop="provincialAgentPrice" width="130">
          <template slot-scope="scope">
            <template v-if="form.action === 'view' || form.action === 'approve' || scope.row.compositeProductId">
              {{sumPrice(scope.row.provincialAgentPrice,scope.row.productNum || 1)}}
            </template>
            <template v-else>
              <span>{{scope.row.provincialAgentPrice||0}}</span>
            </template>
            <div v-if="scope.row.productId">
              <div v-if="scope.row.provincialAgentPriceBefore>0">
                <s>{{sumPrice(scope.row.provincialAgentPriceBefore || 0,scope.row.productNum || 1)}}</s> → {{sumPrice(scope.row.provincialAgentPrice,scope.row.productNum || 1)}}
              </div>
              差额：
              <template v-if="scope.row.provincialAgentPriceBefore>0">
                <span :class="calculateTheDifference(scope.row.provincialAgentPrice || 0,scope.row.provincialAgentPriceBefore || 0)>0?'color-success':'color-danger'">
                  {{sumPrice(calculateTheDifference(scope.row.provincialAgentPrice || 0,scope.row.provincialAgentPriceBefore || 0),scope.row.productNum || 1)}}
                </span>
              </template>
              <template v-else>
                <span class="color-danger">0</span>
              </template>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="总部利润价" align="center" prop="totalProfitPrice" width="130">
          <template slot-scope="scope">
            <template v-if="form.action === 'view' || form.action === 'approve' || scope.row.compositeProductId">
              {{sumPrice(scope.row.totalProfitPrice,scope.row.productNum || 1)}}
            </template>
            <template v-else>
              <span>{{scope.row.totalProfitPrice||0}}</span>
            </template>
            <div v-if="scope.row.productId">
              <div v-if="scope.row.totalProfitPriceBefore>0">
                <s>{{sumPrice(scope.row.totalProfitPriceBefore || 0,scope.row.productNum || 1)}}</s> → {{sumPrice(scope.row.totalProfitPrice,scope.row.productNum || 1)}}
              </div>
              差额：
              <template v-if="scope.row.totalProfitPriceBefore>0">
                <span :class="calculateTheDifference(scope.row.totalProfitPrice || 0,scope.row.totalProfitPriceBefore || 0)>0?'color-success':'color-danger'">
                  {{sumPrice(calculateTheDifference(scope.row.totalProfitPrice || 0,scope.row.totalProfitPriceBefore || 0),scope.row.productNum || 1)}}
                </span>
              </template>
              <template v-else>
                <span class="color-danger">0</span>
              </template>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="总部利润" align="center" prop="totalProfit" width="130">
          <template slot-scope="scope">
            <template v-if="form.action === 'view' || form.action === 'approve' || scope.row.compositeProductId">
              {{sumPrice(scope.row.totalProfit,scope.row.productNum || 1)}}
            </template>
            <template v-else>
              <span>{{scope.row.totalProfit||0}}</span>
            </template>
            <div v-if="scope.row.productId">
              <div v-if="scope.row.totalProfitBefore>0">
                <s>{{sumPrice(scope.row.totalProfitBefore || 0,scope.row.productNum || 1)}}</s> → {{sumPrice(scope.row.totalProfit,scope.row.productNum || 1)}}
              </div>
              差额：
              <template v-if="scope.row.totalProfitBefore>0">
                <span :class="calculateTheDifference(scope.row.totalProfit || 0,scope.row.totalProfitBefore || 0)>0?'color-success':'color-danger'">
                  {{sumPrice(calculateTheDifference(scope.row.totalProfit || 0,scope.row.totalProfitBefore || 0),scope.row.productNum || 1)}}
                </span>
              </template>
              <template v-else>
                <span class="color-danger">0</span>
              </template>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="操作" align="center" width="160" >
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="primary"
              v-if="(form.action === 'create' || form.action === 'update')"
              @click="handleChangePriceForm(scope.row,scope.$index,'edit')"
            >修改
            </el-button>
            <el-button
              size="mini"
              type="danger"
              v-if="(form.action === 'create' || form.action === 'update')&& !scope.row.compositeProductId"
              @click="handleDeleteTable(scope.$index)"
            >删除
            </el-button>
            <el-button
              size="mini"
              type="primary"
              v-if="(form.action === 'approve' || form.action === 'view')"
              @click="handleChangePriceForm(scope.row,scope.$index,'view')"
            >查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div slot="footer"  class="dialog-footer">
        <template v-if="form.action === 'create' || form.action === 'update'" >
          <el-button type="primary" @click="submitForm('form')" v-preventReClick :loading="submitLoading">保 存</el-button>
          <el-button @click="cancel">取 消</el-button>
        </template>
        <template v-if="form.status === 0 && form.action === 'approve' ">
          <el-button type="danger" @click="rejectForm" v-preventReClick>拒 绝</el-button>
          <el-button type="primary" @click="storageForm" v-preventReClick>审 核 通 过</el-button>
          <el-button @click="cancel">取 消</el-button>
        </template>
      </div>
    </el-dialog>-->

<!--选择商品    -->
<!--    <el-dialog title="选择商品" :visible.sync="selectDialogVisible" append-to-body width="1500px">
      <detail-dialog  @setProduct="setProduct" :logo="productQueryParams"  v-bind:z-index="1"
      ></detail-dialog>
    </el-dialog>-->

    <!-- 单独调价单弹出框     -->
<!--    <product-info v-if="productInfoVisible" :value="productInfoData" @setProductInfo="setProductInfo" @openClose="openClose">
    </product-info>-->

    <change-product-price-form
      v-if="changePriceVisible"
      :changePriceData="changePriceData"
      @backListView="backListView">
    </change-product-price-form>

    <!-- 导入 -->
    <el-dialog title="导入商品" :visible.sync="importItemNoOpen" append-to-body width="400px">
      <el-form label-width="120px" :model="form">
        <el-form-item label="导入商品">
          <el-upload  action="#" ref="files"
                      :limit=1
                      accept=".xls,.xlsx"
                      :before-upload="beforeUpload"
                      :http-request="requestUpload">
            <el-button slot="trigger" size="small" type="primary">选取文件</el-button>
          </el-upload>
          <div style="color: #c03639">限.xls,.xlsx格式文件</div>
          <!-- <div style="color: #c03639">注：尚未入仓的商品将不更新货位号</div> -->
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer" style="text-align:center">
        <el-button @click="importItemNoOpen = false">取 消</el-button>
        <el-button type="primary" @click="handleImportItemNo()" >确定</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import {
  addChangeProductPrice,
  delChangeProductPrice,
  exportChangeProductPrice,
  getChangeProductPrice,
  importChangeProductPrice,
  listChangeProductPrice,
  updateChangeProductPrice,
  updateChangeProductPriceOrder
} from '@/api/shop/changeProductPrice'
import {productChangePriceStatus} from '@/enums/shop/productChangePriceEnum'
import priceChangeProductQuery from '@/views/erp/components/PriceChangeProductQuery.vue'
import {toFixed} from '@/utils/common'
import Template from "@/views/shop/template";
import Dict from "@/views/system/dict";
import changeProductPriceInfoDialog from "@/views/shop/changeProductPrice/changeProductPriceInfoDialog.vue";
import ShopChangeProductPriceDialog from "@/views/erp/components/ShopChangeProductPriceDialog.vue";


export default {
  name: 'ChangeProductPrice',
  components: {
    Dict,
    Template,
    'detail-dialog': priceChangeProductQuery,
    'product-info':changeProductPriceInfoDialog,
    'change-product-price-form':ShopChangeProductPriceDialog
  },
  data() {
    return {
      statusOptions: productChangePriceStatus,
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
      // 改价单表格数据
      changeProductPriceList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        id:null,
        pageNum: 1,
        pageSize: 10,
        title: null,
        status: null
      },
      // 表单参数
      form: {},
      changePriceForm:{
        type: 0
      },
      tempForm:{},
      // 表单校验
      rules: {
        title: [
          { required: true, message: '请输入标题', trigger: 'blur' }
        ],
      },

      //仓库类型字典
      warehouseTypeOptions: [],
      typeForm: {
        warehouseType: null
      },
      warehouseTypeRules: {
        warehouseType: [
          { required: true, message: '仓库类型不能为空', trigger: 'change' }
        ]
      },
      selectWarehouseTypeOpen: false,
      //弹出框数据
      tableData: [],
      selectDialogVisible: false,
      productInfoVisible:false,
      changePriceVisible:false,
      productInfoData:{},
      changePriceData:{},
      productQueryParams: {},
      submitLoading: false,
      //审核拒绝弹窗
      rejectVisible: false,
      createTimeRange:[],
      approveTimeRange:[],
      importItemNoOpen: false,
      loadingImg:true,
      tableDataLength:0,
    }
  },
  created() {
    this.getWarehouseOptions()
  },
  filters: {
    formatProductChangePriceStatus(code) {
      for (const o of productChangePriceStatus) {
        if (o.code === code) {
          return o.name
        }
      }
    },
  },
  mounted() {
    if (this.$route.params.id) {
      this.queryParams.id = this.$route.params.id
      this.$route.query.id = null
    }
    this.getList();
  },

  methods: {
    /** 查询改价单列表 */
    getList() {
      this.loading = true
      this.addDateRange(this.createTimeRange, this.approveTimeRange)
      listChangeProductPrice(this.queryParams).then(response => {
        this.changeProductPriceList = response.rows
        this.total = response.total
        this.loading = false
      })
    },

    //获取仓库类型
    getWarehouseOptions() {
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
    },

    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },

    // 表单重置
    reset() {
      this.form = {
        index:null,
        agentPrice: null,
        inPrice: null,
        originalPrice: null,
        price: null,
        productId: null,
        productName: null,
        productSn: null,
        productUnit: null,
        provincialAgentPrice: null,
        regionalAgentPrice: null,
        secAgentPrice: null,
        skuStockId: null,
        skuName: null,
        unitCost: null,
        priceBefore: null,
        originalPriceBefore: null,
        agentPriceBefore: null,
        secAgentPriceBefore: null,
        regionalAgentPriceBefore: null,
        provincialAgentPriceBefore: null,
        totalProfitPrice:null,
        totalProfitPriceBefore:null,
        totalProfit: null,
        totalProfitBefore: null,
        compositeModelList:[],
      }
      this.resetForm('form')
      this.resetForm('changePriceForm')
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      // this.queryParams ={}
      this.resetForm('queryForm')
      this.createTimeRange = []
      this.approveTimeRange = []
      this.handleQuery()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.$refs['typeForm'].validate(valid => {
        if (valid) {
          this.changePriceData={}
          this.changePriceData={
            action:'create',
            warehouseType: this.typeForm.warehouseType
          }
          this.changePriceVisible = true
          this.selectWarehouseTypeOpen = false
          /*this.reset()
          this.title = '新增调价单'
          this.tableData = []
          this.form = { action: 'create', title: '', warehouseType: this.typeForm.warehouseType }
          this.open = true
          this.submitLoading = false
          this.selectWarehouseTypeOpen = false*/
        }
      })
    },
    // /** 修改按钮操作 */
    // handleUpdate(row) {
    //   this.reset()
    //   const id = row.id || this.ids
    //   getChangeProductPrice(id).then(response => {
    //     this.form = response.data
    //     this.open = true
    //     this.title = '修改改价单'
    //   })
    // },
    /** 提交按钮 */
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          for(let i of this.tableData){
            if(!i.productId){
              this.$message('请选择商品')
              return false
            }
          }
          if(this.tableData.length<=0){
            this.$message('请选择商品')
            return false
          }
          if (this.form.title == 0) {
            this.msgError('标题不能为空！')
            return
          }
          var messageInner = '';
          for(let i of this.tableData){

            if(i.inPrice>0){
              if(i.provincialAgentPrice<i.inPrice){
                messageInner+=`商品：${i.productName} 的 省级加盟价小于最高进货价。</br>`
              }
            }
            if(i.compositeModelList && i.compositeModelList.length>0){
              for(let item of i.compositeModelList){
                if(item.inPrice>0){
                  if(this.sumPrice(item.provincialAgentPrice,item.productNum || 1)<item.inPrice){
                    messageInner+=`商品：${item.productName} 的 省级加盟价小于最高进货价。</br>`
                  }
                }
              }
            }
            if (Number(i.originalPrice) > 0 && Number(i.totalProfit>0)) {
              if (Number(i.originalPrice) < Number(i.totalProfit)) {
                messageInner+=`商品：${i.productName} 的 零售价小于总部利润。</br>`
              }
            }
          }
          if(messageInner){
            this.$confirm(messageInner, '', {
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              dangerouslyUseHTMLString: true,
              type: 'warning'
            }).then(() => {
              this.updateChangeProductPriceFunction()
            }).catch(() => {

            });
          }else{
            this.updateChangeProductPriceFunction()
          }
        }
      })
    },
    userObj(item) {
      let obj =null
      if (item.tempDistributionForm.deleteFlag !== 1) {
        obj =  item.tempDistributionForm
      }
      return obj;
    },
    updateChangeProductPriceFunction(){

      this.tableData.map(item=>{
        console.log('item',item)
        item.distributorPromotion = item.tempDistributionForm;
        /*const obj = this.userObj(item)
        if (obj != null && JSON.stringify(obj) !='{}') {
          item.distributorPromotion = obj;
        }*/
      })

      this.form.productChangePriceModelList = this.tableData
      if (this.form.id != null) {
        updateChangeProductPrice(this.form).then(response => {
          this.msgSuccess('修改成功')
          this.open = false
          this.getList()
        })
      } else {
        addChangeProductPrice(this.form).then(response => {
          this.msgSuccess('新增成功')
          this.open = false
          this.getList()
        })
      }
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$confirm('是否确认删除改价单编号为"' + ids + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delChangeProductPrice(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams
      this.$confirm('是否确认导出所有改价单数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportChangeProductPrice(queryParams)
      }).then(response => {
        this.download(response.msg)
      })
    },
    handleSelectWarehouseType() {
      this.selectWarehouseTypeOpen = true
      this.$nextTick(() => {
        this.$refs['typeForm'].resetFields()
      })
    },

    handleStockOutAdd() {
      this.productQueryParams = { pageNum: 1, warehouseType: this.form.warehouseType }
      if (this.tableData.length > 0) {
        this.productQueryParams.tableDataList = this.tableData
      }
      this.selectDialogVisible = true
    },
    handleChangePriceForm(row,index,action){
      if (row.type == null) {
        row.type = 0
      }

      this.productInfoData = {
        data:JSON.parse(JSON.stringify(row)),
        formType:action,
        warehouseType:this.form.warehouseType ,
        warehouseOptions:this.warehouseTypeOptions,
      };
      //this.productInfoIndex = index
      //打开调价单商品窗口
      this.productInfoVisible = true
    },


    forTableData(obj) {
      this.tableData.map((item, index) => {
        //复合商品 套装
        if (obj.productType != 0 && item.productId == obj.productId) {
          this.$set(this.tableData, index, obj)
          //单品
        } else if (obj.productType == 0 && item.productId == obj.productId) {
          if (obj.skuStockId) {
            if (item.skuStockId == obj.skuStockId) {
              this.$set(this.tableData, index, obj)
            }
          } else {
            this.$set(this.tableData, index, obj)
          }
        }
      })
      let combinList = this.tableData.filter(item => (item.relateSkuStockId != null || item.relateProductId != null))
      if (combinList && combinList.length>0){
      combinList.map(item => {
        if (item.relateSkuStockId){
          if (item.relateSkuStockId == obj.skuStockId && obj.productId == item.relateProductId) {
            item.originalPrice = obj.originalPrice * item.combinQty;
            item.price = obj.price * item.combinQty;
            item.agentPrice = obj.agentPrice * item.combinQty;
            item.secAgentPrice = obj.secAgentPrice * item.combinQty;
            item.regionalAgentPrice = obj.regionalAgentPrice * item.combinQty;
            item.provincialAgentPrice = obj.provincialAgentPrice * item.combinQty;
            item.totalProfitPrice = obj.totalProfitPrice * item.combinQty;
            item.totalProfit = this.toFixedPrice(obj.totalProfit * item.combinQty,2)
            item.type = obj.type
          }
        }else{
          if (obj.productId == item.relateProductId) {
            item.originalPrice = obj.originalPrice * item.combinQty;
            item.price = obj.price * item.combinQty;
            item.agentPrice = obj.agentPrice * item.combinQty;
            item.secAgentPrice = obj.secAgentPrice * item.combinQty;
            item.regionalAgentPrice = obj.regionalAgentPrice * item.combinQty;
            item.provincialAgentPrice = obj.provincialAgentPrice * item.combinQty;
            item.totalProfitPrice = obj.totalProfitPrice * item.combinQty;
            item.totalProfit = this.toFixedPrice(obj.totalProfit * item.combinQty,2)
            item.type = obj.type
          }
        }
      })
    }
    },

    toFixedPrice(value,num){
      if (value){
        return toFixed(value,num)
      }
      return 0;
    },


    handleDeleteTable(index) {
      this.$delete(this.tableData, index)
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

    setProductInfo(data) {
      if(data) {
        this.forTableData(data)
        this.productInfoVisible = false
      }

    },
    openClose() {
      this.productInfoVisible = false
    },

    //获取商品和规格值
    setProduct(data){
      if(data){
        console.log('data',data)
        let that = this
        if (this.tableData && this.tableData.length>0){
          if (!Array.isArray(data)) {
            this.beforePrice(data)
            that.tableData.push(data)
          }else{
            data.forEach(item=>{
              console.log('item',item)
              if (!this.checkTableDataExist(this.tableData, item)) {
                this.beforePrice(item)
                that.tableData.push(item)
              }

            })
          }
        }else{
          this.tableData = []
          if (!Array.isArray(data)){
            this.beforePrice(data)
            that.tableData.push(data)
          }else{
            data.forEach(item=>{
              if (!this.checkTableDataExist(this.tableData, item)) {
                this.beforePrice(item)
                that.tableData.push(item)
              }
            })
          }

        }
      }
      this.selectDialogVisible = false
    },
    checkTableDataExist(tableDataList, data) {
        for (let i = 0;i <tableDataList.length; i++) {
          let record = tableDataList[i];
          if (data.skuStockId) {
            if (record.skuStockId == data.skuStockId && record.productId == data.productId) {
              return true;
            }
          } else {
            if (record.productId == data.productId) {
              return true;
            }
          }
        }
        return false;
    },
    beforePrice(data){
      data.priceBefore = data.price
      data.originalPriceBefore = data.originalPrice
      data.agentPriceBefore = data.agentPrice
      data.secAgentPriceBefore = data.secAgentPrice
      data.regionalAgentPriceBefore = data.regionalAgentPrice
      data.provincialAgentPriceBefore = data.provincialAgentPrice
      data.totalProfitPriceBefore = data.totalProfitPrice
      data.totalProfitBefore = data.totalProfit
    },

    //批准
    storageForm() {
      this.approveStatus = 2
      this.id = this.form.id
      let params = {
        id: this.form.id,
        status : this.approveStatus,
        // rejectReason: this.form.rejectReason
      }
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      updateChangeProductPriceOrder(params).then(response => {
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
      // if (this.form.rejectTextarea === undefined || !this.form.rejectTextarea.trim()) {
      //   this.msgError('拒绝理由不能为空')
      //   return
      // }
      // this.form.rejectReason = this.form.rejectTextarea
      this.id = this.form.id
      this.approveStatus = 1
      let params = {
        id: this.form.id,
        status: this.approveStatus,
        // rejectReason: this.form.rejectReason
      }
      updateChangeProductPriceOrder(params).then(response => {
        this.msgSuccess('拒绝成功')
        this.open = false
        this.rejectVisible = false
        this.getList()
      })
    },

    handleView(row, action){
      this.changePriceData = {}
      this.changePriceData.id = row.id
      this.changePriceData.action =action
      this.changePriceVisible = true

    },
    addDateRange(createTimeRange, approveTimeRange) {
      if (createTimeRange != null && createTimeRange !== '') {
        this.queryParams.createTimeBegin = createTimeRange[0]
        this.queryParams.createTimeEnd = createTimeRange[1]
      }
      if (approveTimeRange != null && approveTimeRange !== '') {
        this.queryParams.approveTimeBegin = approveTimeRange[0]
        this.queryParams.approveTimeEnd = approveTimeRange[1]
      }
    },
    // 上传预处理
    beforeUpload(file) {
    },
    // 覆盖默认的上传行为
    requestUpload(file) {
      this.files = file.file;
    },
    /** 导入报表按钮操作 */
    handleImportItemNo() {
      let that = this;
      let formData = new FormData();
      formData.append("file", this.files);
      formData.append("warehouseType", this.typeForm.warehouseType);
      this.$confirm('是否确认导入所有商品明细数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        that.openLoading();
        importChangeProductPrice(formData).then(response => {
          console.log('importChangeProductPrice response', response)
          that.loadingImg.close();
          that.msgSuccess(response.msg);
          that.importItemNoOpen = false;
          var tableData = []
          let prohibitOverwrite = ['compositeModelList','unitCost','inPrice','productName']
          if(response.data.productModelFinalList.length > 0){
            for(let data of response.data.productModelFinalList){
              data.index = that.tableDataLength
              data.priceBefore = data.priceBefore || data.price
              data.originalPriceBefore = data.originalPriceBefore || data.originalPrice
              data.agentPriceBefore = data.agentPriceBefore || data.agentPrice
              data.secAgentPriceBefore = data.secAgentPriceBefore || data.secAgentPrice
              data.regionalAgentPriceBefore = data.regionalAgentPriceBefore || data.regionalAgentPrice
              data.provincialAgentPriceBefore = data.provincialAgentPriceBefore || data.provincialAgentPrice
              data.totalProfitPriceBefore = data.totalProfitPriceBefore || data.totalProfitPrice
              data.totalProfitBefore = data.totalProfitBefore || data.totalProfit
              if(data.compositeModelList && data.compositeModelList.length>0){
                for(let i of data.compositeModelList){
                  for(let item in data){
                    if(!prohibitOverwrite.includes(item)){
                      i[item] = data[item]
                    }
                  }
                  i.productId = i.compositeProductId
                  // delete i.compositeModelList
                  // delete i.unitCost
                  // delete i.inPrice
                }
              }
              that.tableDataLength++
            }
            tableData = response.data.productModelFinalList
          }
          that.tableData = tableData
          if(response.data.compositeProductList.length > 0){
            var html= ''
            for(let i of response.data.compositeProductList){
              html+=`${i.name}<br />`
            }
            that.$alert(`
              ${html}
              这些商品为复合商品无法导入！
            `, '复合商品无法导入', {
              confirmButtonText: '确定',
              dangerouslyUseHTMLString: true,
              callback: action => {

              }
            });
          }

        }).catch(res => {
          that.loadingImg.close();
          // that.msgSuccess(res);
          that.importItemNoOpen = false;
          that.tableData = []
        });
      })
    },
    // 打开加载层
    openLoading() {
      this.loadingImg = this.$loading({
        lock: true,
        text: this.$t('tablecol.common_read'),
        spinner: "el-icon-loading",
        background: "rgba(0, 0, 0, 0.7)"
      });
    },
    formatWarehouseType(value){
      for(let i of this.warehouseTypeOptions){
        if(value === parseInt(i.dictValue)){
          return i.dictLabel
        }
      }
    },


    calculateTheDifference(val1,val2){
      return Number(val1) - Number(val2)
    },
    sumPrice(val1,val2){
       return Number(val1).toFixed(0)
    },
    getDetailRowKey(row){
      if (row.id) {
        return row.id;
      } else {
        return row.productId + 'A'
      }

    } ,
    backListView() {
      this.changePriceVisible = false
      this.getList()
    },

  }
}
</script>
<style scoped>
.color-success:before{
  content: "+";
  err: '&#12288;'
}
</style>

<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-row>
        <el-form-item label="商品名称" prop="productName">
          <el-input
            v-model="queryParams.productName"
            placeholder="请输入商品名称"
            clearable
            size="small"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
          <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-row>
      <!-- <el-form-item Style="width: 100%;margin-bottom:0px" prop="warehouseId">   </el-form-item> -->
      <el-row>
        <el-form-item label="盘点单号">
          <el-input
            :disabled="true"
            v-model="checkId"
            clearable
            size="small"
          />
        </el-form-item>
        <el-form-item v-if="creatorName" label="创建人" prop="warehouseId">
          <el-input
            :disabled="true"
            v-model="creatorName"
            clearable
            size="small"
          />
        </el-form-item>
        <el-form-item v-if="checkTime" label="创建时间" prop="warehouseId">
          <el-input
            :disabled="true"
            v-model="checkTime"
            clearable
            size="small"
          />
        </el-form-item>
      </el-row>
      <el-row>
        <el-form-item label="仓库编号" prop="warehouseId">
          <el-input
            :disabled="true"
            v-model="warehouseId"
            clearable
            size="small"
          />
        </el-form-item>
        <el-form-item label="仓库" prop="warehouseName">
          <el-input
            :disabled="true"
            v-model="warehouseName"
            clearable
            size="small"
          />
        </el-form-item>
        <el-form-item label="子仓库编号" prop="warehouseSubId">
          <el-input
            :disabled="true"
            v-model="warehouseSubId"
            clearable
            size="small"
          />
        </el-form-item>
        <el-form-item label="子仓库" prop="warehouseSubName">
          <el-input
            :disabled="true"
            v-model="warehouseSubName"
            clearable
            size="small"
          />
        </el-form-item>
      </el-row>
      <el-row>
        <el-form-item v-if="approverName" label="审核人" prop="warehouseId">
          <el-input
            :disabled="true"
            v-model="approverName"
            clearable
            size="small"
          />
        </el-form-item>
        <el-form-item v-if="approveTime" label="审核时间" prop="warehouseId">
          <el-input
            :disabled="true"
            v-model="approveTime"
            clearable
            size="small"
          />
        </el-form-item>
      </el-row>
      <el-row>
        <el-form-item label="备注" prop="warehouseId">
          <el-input
            style="width:400px"
            type="textarea"
            :disabled="true"
            v-model="remark"
            placeholder="请输入备注"
            maxlength="200"
            :autosize="{ minRows: 2, maxRows: 4}"
          />
        </el-form-item>
        <el-form-item v-if="rejectReason" label="拒绝理由" prop="warehouseId">
          <el-input
            style="width:400px"
            type="textarea"
            :disabled="true"
            v-model="rejectReason"
            placeholder="请输入备注"
            maxlength="200"
            :autosize="{ minRows: 2, maxRows: 4}"
          />
        </el-form-item>
      </el-row>
      <el-row>
        <el-form-item label="只显示有盈亏记录" prop="onlyShowDifferent">
          <el-switch v-model="queryParams.onlyShowDifferent" @change="handleOnlyShowDifferent"/>
        </el-form-item>
      </el-row>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          size="mini"
          @click="openAllRfidList"
          v-hasPermi="['erp:check:query']"
        >仓库商品列表
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          v-if="(status === '0' || status === '') && approve === '0'"
          type="success"
          size="mini"
          @click="handlePreservation"
          v-hasPermi="['erp:check:edit']"
        >保存
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          size="mini"
          v-if="this.checkList.length > 0"
          @click="handleExport"
          v-hasPermi="['erp:check:export']"
        >导出
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          v-if="approve === '1' "
          type="success"
          size="mini"
          @click="handleApproval"
          v-hasPermi="['erp:check:approve']"
        >审核通过
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          v-if="approve === '1' "
          type="danger"
          size="mini"
          @click="handleRefuse"
          v-hasPermi="['erp:check:approve']"
        >拒绝
        </el-button>
      </el-col>
      <div class="top-right-btn">
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-tag>总数量：{{ checkQuantity.allNeedCheck }}</el-tag>
          </el-col>
          <el-col :span="1.5">
            <el-tag>已盘点数：{{ checkQuantity.checked }}</el-tag>
          </el-col>
          <el-col :span="1.5">
            <el-tag>未盘点数：{{ checkQuantity.notCheck }}</el-tag>
          </el-col>
          <el-col :span="1.5">
            <el-button
              v-if="Number(this.$route.query.status) === 1"
              icon="el-icon-refresh"
              size="mini"
              @click="initCheckQuantity"
            >刷新盘点数
            </el-button>
          </el-col>
        </el-row>
      </div>
    </el-row>

    <el-table v-loading="loading" :data="checkList" @selection-change="handleSelectionChange">
      <el-table-column label="仓库" align="center" prop="warehouseName" v-if="false"/>
      <el-table-column label="仓库ID" align="center" prop="warehouseId" v-if="false"/>
      <el-table-column label="商品编号" align="center" prop="productId"/>
      <el-table-column label="商品" align="center" prop="productName" width="400px"/>
      <el-table-column label="规格ID" align="center" prop="skuStockId" v-if="false"/>
      <el-table-column label="规格" align="center" prop="skuStockName"  width="200px"/>
      <el-table-column label="单位Id" align="center" prop="unitId" v-if="false"/>
      <el-table-column label="单位" align="center" prop="unitName" width="80px"/>

      <el-table-column label="理论库存数" align="center" prop="theoryQuantity" width="100px"/>
      <el-table-column label="盘点库存数" align="center" prop="actualQuantity" width="100px">
        <template slot-scope="scope">
          {{ scope.row.actualQuantity ? scope.row.actualQuantity : 0 }}
        </template>
      </el-table-column>
      <el-table-column label="盘盈盘亏" align="center" prop="differentlQuantity" width="100px">
        <template slot-scope="scope">
          <span v-if="scope.row.differentlQuantity && scope.row.differentlQuantity !== 0" style="color:red;font-weight: bold">
            {{ scope.row.differentlQuantity ? scope.row.differentlQuantity : 0 }}
          </span>
          <span v-else>
            {{ scope.row.differentlQuantity ? scope.row.differentlQuantity : 0 }}
          </span>
        </template>
      </el-table-column>

      <el-table-column label="理论库存数（冻结）" align="center" prop="theoryLockQuantity" width="150px"/>
      <el-table-column label="盘点库存数（冻结）" align="center" prop="actualLockQuantity" width="150px">
        <template slot-scope="scope">
          {{ scope.row.actualLockQuantity ? scope.row.actualLockQuantity : 0 }}
        </template>
      </el-table-column>
      <el-table-column label="盘盈盘亏（冻结）" align="center" prop="differentLockQuantity" width="150px">
        <template slot-scope="scope">
          <span v-if="scope.row.differentLockQuantity && scope.row.differentLockQuantity !== 0" style="color:red;font-weight: bold">
            {{ scope.row.differentLockQuantity ? scope.row.differentLockQuantity : 0 }}
          </span>
          <span v-else>
            {{ scope.row.differentLockQuantity ? scope.row.differentLockQuantity : 0 }}
          </span>
        </template>
      </el-table-column>

      <el-table-column label="理论库存数（套装）" align="center" prop="theoryConstituteQuantity" width="150px"/>
      <el-table-column label="盘点库存数（套装）" align="center" prop="actualConstituteQuantity" width="150px">
        <template slot-scope="scope">
          {{ scope.row.actualConstituteQuantity ? scope.row.actualConstituteQuantity : 0 }}
        </template>
      </el-table-column>
      <el-table-column label="盘盈盘亏（套装）" align="center" prop="differentConstituteQuantity" width="150px">
        <template slot-scope="scope">
            <span v-if="scope.row.differentConstituteQuantity && scope.row.differentConstituteQuantity !== 0" style="color:red;font-weight: bold">
            {{ scope.row.differentConstituteQuantity ? scope.row.differentConstituteQuantity : 0 }}
          </span>
          <span v-else>
              {{ scope.row.differentConstituteQuantity ? scope.row.differentConstituteQuantity : 0 }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="总库存" align="center" prop="stockCount" width="150px"/>

      <el-table-column label="库存总额" align="center" prop="sumPrice" width="150px">
      </el-table-column>

      <el-table-column label="操作" align="center" width="150px">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-search"
            @click="openRfidList(scope.row)"
            v-hasPermi="['erp:check:edit']"
          >查看仓库商品列表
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

    <br>
    <br>
    <br>

    <!--    商品查询弹框-->
    <el-dialog title="选择商品" :visible.sync="selectProductDialogVisible" append-to-body width="50%">
      <detail-dialog @setProduct="setProduct" v-bind:z-index="1" ref="detailDialog"></detail-dialog>
    </el-dialog>

    <!--    填写拒绝理由-->
    <el-dialog title="填写拒绝理由" :visible.sync="rejectVisible" append-to-body width="50%">
      <el-input
        type="textarea"
        :autosize="{ minRows: 2, maxRows: 4}"
        maxlength="100"
        :onkeyup="rejectTextarea = rejectTextarea.replace(/\s+/g,'')"
        placeholder="请输入拒绝原因"
        v-model="rejectTextarea"
      >
      </el-input>
      <div slot="footer" class="dialog-footer">
        <el-button @click="rejectVisible = false">取 消</el-button>
        <el-button type="primary" @click="rejectForm">确 定</el-button>
      </div>
    </el-dialog>

    <!-- 添加或修改盘点单对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-dialog title="选择库存" :visible.sync="selectDialogVisible" append-to-body width="50%">
        <inventoryComponents-dialog @setInventory="setInventory" :logo="myid.id" ref="detailDialog"/>
      </el-dialog>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <!--        <el-form-item label="仓库" v-if="!form.warehouseId" prop="warehouseId">-->
        <!--          <el-input  @focus="handleSelectWarehouse()" v-model="form.warehouseId" placeholder="请选择仓库" >-->
        <!--            <i slot="suffix"  @click="handleSelectWarehouse()" class="el-input__icon el-icon-search"></i>-->
        <!--          </el-input>-->
        <!--        </el-form-item>-->
        <el-form-item label="仓库" prop="warehouseName">
          <el-input @focus="handleSelectWarehouse()" v-model="form.warehouseName" placeholder="请选择仓库">
            <i slot="suffix" @click="handleSelectWarehouse()" class="el-input__icon el-icon-search"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            maxlength="200"
            type="textarea"
            :autosize="{ minRows: 2, maxRows: 4}"
            placeholder="请输入备注"
            v-model="form.remark"
          >
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>创 建</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog
      :title="checkResponse.hint"
      :visible.sync="checkResponse.dialogOpen"
      width="700px"
      append-to-body
      :close="resetCheckResponse"
    >
      <h3>{{ checkResponse.label }}</h3>
      <el-input
        readonly
        type="textarea"
        :rows="20"
        v-model="checkResponse.message"
      >
      </el-input>
    </el-dialog>

    <!-- 查看RFID列表 -->
    <el-dialog title="盘点仓库商品列表" :visible.sync="productRfidOpen" append-to-body width="80%">
      <product-rfid-components v-if="productRfidOpen" type="check" :detail="detail"/>
      <span slot="footer" class="dialog-footer"/>
    </el-dialog>

    <!-- 查看RFID列表（所有） -->
    <el-dialog title="盘点仓库商品列表" :visible.sync="allProductRfidOpen" append-to-body width="90%">
      <product-rfid-components v-if="allProductRfidOpen" type="check" :checkId="Number(checkId)"/>
      <span slot="footer" class="dialog-footer"/>
    </el-dialog>

  </div>
</template>

<script>
import {
  getCheck,
  refresh,
  delCheck,
  addCheck,
  updateCheck,
  getDetailAllList,
  preservation,
  approval,
  refuse,
  exportCheckDetail,
  checkComplete,
  getCheckQuantity
} from '@/api/erp/check'
import inventoryComponents from '@/views/erp/components/inventoryComponents.vue'
import productRfidComponents from '@/views/erp/components/productRfidListComponents'
import detailDialog from '@/views/erp/components/ProductQuery.vue'

export default {
  name: 'CheckDetails',
  components: {
    'detail-dialog': detailDialog,
    'inventoryComponents-dialog': inventoryComponents,
    productRfidComponents
  },
  data() {
    return {
      checkResponse: {
        dialogOpen: false,
        label: '',
        message: '',
        messageList: [],
        hint: ''
      },
      detail: {
        id: Number,
        productId: Number,
        productName: String,
        productSkuName: String
      },
      productRfidOpen: false,
      allProductRfidOpen: false,
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      //仓库id
      myid: { id: '' },
      // 非多个禁用
      multiple: true,
      //盘点单id
      checkId: '',
      //盘点时间
      checkTime: '',
      //审核时间
      approveTime: '',
      //拒绝理由
      rejectReason: '',
      //附言
      remark: '',
      //审核人
      approverName: '',
      // 显示搜索条件
      showSearch: true,
      //是否只显示有盈亏的记录
      queryDiff: false,
      isQueryChange: false,
      //仓库编号
      warehouseId: '',
      warehouseSubId: '',
      //仓库
      warehouseName: '',
      warehouseSubName: '',
      //盘点人
      creatorName: '',
      //控制拒接理由弹框
      rejectVisible: false,
      //是否是审批
      approve: '',
      status: '',
      // 总条数
      total: 0,
      // 当前页盘点单表格数据
      checkList: [],
      //明细列表 无分页
      detailAllList: [],
      //商品弹出层
      selectProductDialogVisible: false,
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      //拒绝理由
      rejectTextarea: '',
      open: false,
      // 盘点单ID字典
      idOptions: [],
      //控制库存弹框
      selectDialogVisible: false,
      // 仓库ID字典
      warehouseIdOptions: [],
      // 盘点时间字典
      checkTimeOptions: [],
      // 操作人字典
      creatorOptions: [],
      // 审核时间字典
      approveTimeOptions: [],
      // 审核人字典
      approverOptions: [],
      // 状态：0->创建；1->已批准；2->拒绝；字典
      statusOptions: [
        {
          dictValue: 0,
          dictLabel: '已创建'
        },
        {
          dictValue: 1,
          dictLabel: '已批准'
        },
        {
          dictValue: 2,
          dictLabel: '已拒绝'
        }
      ],
      // 拒绝理由字典
      rejectReasonOptions: [],
      // 附言字典
      remarkOptions: [],
      // 调节单id字典
      adjustIdOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        id: null,
        productName: null,
        productId: null,
        productSkuId: null,
        warehouseId: null,
        status: null,
        checkId: null,
        onlyShowDifferent: false
      },
      checkQuantity: {
        checked: 0,
        notCheck: 0,
        allNeedCheck: 0
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        warehouseName: [
          { required: true, message: '仓库不能为空', trigger: 'change' }
        ]
      }
    }
  },
  beforeRouteLeave(to, from, next) {
    if (to.name === 'Check') {
      to.meta.isUseCache = true
    }
    next()
  },
  created() {
    this.checkId = this.$route.query.id
    this.status = this.$route.query.status
    this.approve = this.$route.query.approve
    this.warehouseId = this.$route.query.warehouseId
    this.warehouseSubId = this.$route.query.warehouseSubId
    this.warehouseName = this.$route.query.warehouseName
    this.warehouseSubName = this.$route.query.warehouseSubName
    this.remark = this.$route.query.remark
    this.creatorName = this.$route.query.creatorName
    this.checkTime = this.$route.query.checkTime
    this.approverName = this.$route.query.approverName
    this.approveTime = this.$route.query.approveTime
    this.rejectReason = this.$route.query.rejectReason
    this.queryParams.id = this.checkId
    this.getList()
    if (this.approve == 1) {
      this.getDetailList()
    }
    this.initCheckQuantity()
  },
  filters: {
    formatDifferentStock(theory, actual) {
      let theoryStock = theory ? theory : 0
      let actualStock = actual ? actual : 0
      return actualStock - theoryStock
    }
  },
  methods: {
    initCheckQuantity() {
      getCheckQuantity(this.checkId).then(response => {
        this.checkQuantity.allNeedCheck = response.data.allNeedCheckQuantity
        this.checkQuantity.checked = response.data.checkedQuantity
        this.checkQuantity.notCheck = response.data.notCheckQuantity
      })
    },
    openRfidList(row) {
      this.detail.id = row.id
      this.detail.productId = row.productId
      this.detail.productName = row.productName
      this.detail.productSkuName = row.skuStockName
      // this.detail.productSkuName = this.skuStockIdFormat(row)
      this.productRfidOpen = true
    },
    openAllRfidList(row) {
      this.allProductRfidOpen = true
    },
    handleOnlyShowDifferent() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 查询盘点单列表 */
    getList() {
      console.log('getList queryParams', this.queryParams)
      this.loading = true
      getCheck(this.queryParams).then(response => {
        console.log(response)
        this.checkList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    getDetailList() {

      getDetailAllList(this.checkId).then(response => {
        console.log('detail list size  ', response.data.length)
        this.detailAllList = response.data

      })
    },
    //盘点数量控制
    handleChange(row) {
      if (row.actualQuantity < 0) {
        this.msgError('盘点库存不能负数')
      }
      console.log('handleChange.......')

      row.actualQuantity = row.actualQuantity.replace(/[^\d]/g, '')
      if (row.theoryQuantity < row.actualQuantity) {
        row.differentlQuantity = row.actualQuantity - row.theoryQuantity
      } else if (row.theoryQuantity > row.actualQuantity) {
        row.differentlQuantity = row.theoryQuantity - row.actualQuantity
      } else {
        row.differentlQuantity = 0
      }
    },
    //刷新库存
    refreshCheck() {
      let params = new URLSearchParams()
      params.append('id', this.queryParams.id)
      refresh(params).then(response => {
        this.msgSuccess('刷新成功')
        this.getList()
      })
    },
    //返回
    approveReturn() {
      this.$router.push({
        path: '/erp/check/index',
        query: {}
      })
    },
    //拒绝
    rejectForm() {
      this.rejectVisible = false
      let params = new URLSearchParams()
      params.append('id', this.queryParams.id)
      params.append('remark', this.rejectTextarea)
      refuse(params).then(response => {

        this.msgSuccess('拒绝成功')
        this.$router.push({
          path: '/erp/check/index',
          query: {}
        })
      })
    },
    //获取商品信息
    setProduct(data) {
      this.queryParams.productName = data.product.name
      this.queryParams.productId = data.product.id
      this.queryParams.productSkuId = data.productSku.id
      this.selectProductDialogVisible = false
    },
    //打开商品
    handleQueryproduct() {
      this.selectProductDialogVisible = true
    },
    //打开拒绝弹框
    handleRefuse() {
      this.rejectVisible = true
      this.rejectTextarea = ''
    },
    //保存盘点单内容
    handlePreservation() {

      var detailList = []
      var len = this.checkList.length
      var item = null
      for (var i = 0; i < len; i++) {

        if (this.checkList[i].actualQuantity == null
          || this.checkList[i].actualQuantity == '') {
          this.checkList[i].actualQuantity = null
        }

        if (this.checkList[i].differentlQuantity == null
          || this.checkList[i].differentlQuantity == '') {

          this.checkList[i].differentlQuantity = null
        }
        item = {
          id: this.checkList[i].id,
          actualQuantity: this.checkList[i].actualQuantity,
          differentlQuantity: this.checkList[i].differentlQuantity
        }
        detailList.push(item)

      }

      let params = new URLSearchParams()
      params.append('checkDatailJson', JSON.stringify(detailList))

      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      preservation(params).then(response => {

        loading.close()
        if (!this.isQueryChange) {
          this.msgSuccess('保存成功')
        }
        this.isQueryChange = false

        this.getList()
      }).catch(() => {
        loading.close()
      })
    },
    saveAndGetList() {
      var detailList = []
      var len = this.checkList.length
      var item = null
      for (var i = 0; i < len; i++) {

        if (this.checkList[i].actualQuantity == null
          || this.checkList[i].actualQuantity == '') {
          this.checkList[i].actualQuantity = null
        }

        if (this.checkList[i].differentlQuantity == null
          || this.checkList[i].differentlQuantity == '') {

          this.checkList[i].differentlQuantity = null
        }
        item = {
          id: this.checkList[i].id,
          actualQuantity: this.checkList[i].actualQuantity,
          differentlQuantity: this.checkList[i].differentlQuantity
        }
        detailList.push(item)
      }

      let params = new URLSearchParams()
      params.append('checkDatailJson', JSON.stringify(detailList))

      preservation(params).then(response => {
        if (!this.isQueryChange) {
          // this.msgSuccess("保存成功");
        }
        this.isQueryChange = false

        this.getList()
      })
    },
    //评审
    handleApproval() {
      // console.log(this.detailAllList)
      if (!this.detailAllList || this.detailAllList.length === 0) {
        this.msgError('库存为空不可审批')
        return
      }
      checkComplete(this.checkId).then(response => {
        console.log('getCheckQuantity', response)
        if (response.data) {
          this.doApprove()
        } else {
          this.$confirm('尚有商品未盘点，是否继续', '警告', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }).then(() => {
            this.doApprove()
          })
        }
      })
    },
    doApprove() {
      let params = new URLSearchParams()
      params.append('id', this.queryParams.id)
      //params.append('checkDatailJson', JSON.stringify(that.checkList));
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      approval(params).then(response => {
        loading.close()
        console.log('approval response', response)
        if (response.msg === '冻结缺失') {
          this.checkResponse.label = '商品编码'
          this.checkResponse.hint = '存在【冻结】缺失的商品，请先进行【冻结替换】'
          this.checkResponse.dialogOpen = true
          this.checkResponse.messageList = response.data
          this.setCheckResponseMessage(response.data, 4)
        } else if (response.msg === '组装缺失') {
          this.checkResponse.label = '商品货号'
          this.checkResponse.hint = '存在【已被组装】缺失的商品，请先进行【拆装】'
          this.checkResponse.dialogOpen = true
          this.checkResponse.messageList = response.data
          this.setCheckResponseMessage(response.data, 4)
        } else {
          this.msgSuccess('评审成功')
          this.$router.push({
            path: '/erp/check/index',
            query: {}
          })
        }
      }).catch(() => {
        loading.close()
      })
    },
    setCheckResponseMessage(messageList, rowLn) {
      let message = ''
      let num = 0
      for (const o of messageList) {
        ++num
        if (num === rowLn) { // 每4个换行
          message = message + o + '\n'
          num = 0
        } else {
          message = message + o + '   '
        }
      }
      this.checkResponse.message = message
    },
    resetCheckResponse(done) {
      if (done) {
        done()
      }
      this.checkResponse.label = ''
      this.checkResponse.hint = ''
      this.checkResponse.messageList = []
    },
    //控制盘点表新增
    handleSelectWarehouse() {
      this.selectDialogVisible = true
    },
    setInventory(data) {
      this.form.warehouseId = data.warehouseId
      this.form.warehouseName = data.warehouseName
      this.selectDialogVisible = false
    },
    // 盘点单ID字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id)
    },
    //盘盈盘亏 aaaa
    differentlQuantityFormat(row, column) {
      console.log('differentlQuantityFormat..........actualQuantity') + row.actualQuantity
      console.info('differentlQuantityFormat..........differentlQuantity  ' + row.differentlQuantity)
      if (row.actualQuantity != null && row.differentlQuantity != null
        && row.actualQuantity != undefined && row.differentlQuantity != undefined
        && isNaN(row.actualQuantity) == false && isNaN(row.differentlQuantity) == false) {
        if (row.theoryQuantity < row.actualQuantity) {
          return '+' + row.differentlQuantity
        } else if (row.theoryQuantity > row.actualQuantity) {
          if (row.differentlQuantity < 0) {
            return row.differentlQuantity
          }
          return '-' + row.differentlQuantity
        } else {
          return 0
        }
      } else {
        return 0
      }

    },
    // 仓库ID字典翻译
    warehouseIdFormat(row, column) {
      return this.selectDictLabel(this.warehouseIdOptions, row.warehouseId)
    },
    // 盘点时间字典翻译
    checkTimeFormat(row, column) {
      return this.selectDictLabel(this.checkTimeOptions, row.checkTime)
    },
    // 操作人字典翻译
    creatorFormat(row, column) {
      return this.selectDictLabel(this.creatorOptions, row.creator)
    },
    // 审核时间字典翻译
    approveTimeFormat(row, column) {
      return this.selectDictLabel(this.approveTimeOptions, row.approveTime)
    },
    //规格字典翻译
    skuStockIdFormat(row, column) {
      // return row.productSku[0].value;
      let sku = ''
      if (row.skuStockName === null || row.skuStockName === '') {
        return ''
      }
      let sp = JSON.parse(row.skuStockName)
      if (sp) {
        for (let i = 0; i < sp.length; i++) {
          sku = sku + '   ' + sp[i].key + ':' + sp[i].value
        }
      }
      return sku
    },
    // 审核人字典翻译
    approverFormat(row, column) {
      return this.selectDictLabel(this.approverOptions, row.approver)
    },
    // 状态：0->创建；1->已批准；2->拒绝；字典翻译
    statusFormat(row, column) {
      if (row.status === 0) {
        return '已创建'
      } else if (row.status === 1) {
        return '已审批'
      } else if (row.status === 2) {
        return '已拒绝'
      }
      // return this.selectDictLabel(this.statusOptions, row.status);
    },
    // 拒绝理由字典翻译
    rejectReasonFormat(row, column) {
      return this.selectDictLabel(this.rejectReasonOptions, row.rejectReason)
    },
    // 附言字典翻译
    remarkFormat(row, column) {
      return this.selectDictLabel(this.remarkOptions, row.remark)
    },
    // 调节单id字典翻译
    adjustIdFormat(row, column) {
      return this.selectDictLabel(this.adjustIdOptions, row.adjustId)
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        warehouseId: null,
        warehouseName: null,
        checkTime: null,
        creator: null,
        approveTime: null,
        approver: null,
        status: 0,
        rejectReason: null,
        remark: null,
        adjustId: null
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
      this.queryParams.productName = ''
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
      this.reset()
      this.open = true
      this.title = '创建盘点单'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getCheck(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改盘点单'
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateCheck(this.form).then(response => {
              this.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            addCheck(this.form).then(response => {
              this.msgSuccess('新增成功')
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$confirm('是否确认删除盘点单编号为"' + ids + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delCheck(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const that = this
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      this.$confirm('是否确认导出盘点单数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        const params = {
          id: that.checkId,
          onlyShowDifferent: that.queryParams.onlyShowDifferent
        }
        return exportCheckDetail(params)
      }).then(response => {
        loading.close()
        this.download(response.msg)
      }).catch(() => {
        loading.close()
      })
    },
    detailShowChange() {
      this.isQueryChange = true
      this.getList()
    }
  }
}
</script>

<template>
  <div class="app-container">
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:detail:export']"
        >导出
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          @click="handleApprove()"
          v-hasPermi="['system:detail:export']"
          v-if="!view && settle.status === 0"
        >审核通过
        </el-button>
        <el-button
          type="danger"
          icon="el-icon-edit"
          size="mini"
          @click="handleReject()"
          v-hasPermi="['system:detail:export']"
          v-if="!view && settle.status === 0"
        >审核拒绝
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="settleList">
      <el-table-column label="月结单号" align="center" prop="settleSn"/>
      <el-table-column label="月结周期" align="center">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.settleTimeBegin, '{y}-{m}-{d}') }}</span>
          <span> - </span>
          <span>{{ parseTime(scope.row.settleTimeEnd, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="供应商编号" align="center" prop="supplierId"/>
      <el-table-column label="供应商名称" align="center" prop="supplierName"/>
      <el-table-column label="应付总金额" align="center" prop="settleAmountTotal"/>
    </el-table>

    <br>
    <br>
    <br>

    <el-table v-loading="loading" :data="detailList">
      <!--      <el-table-column type="selection" width="55" align="center"/>-->
      <el-table-column label="订单号" align="center" prop="orderSn"/>
      <el-table-column label="商品编号" align="center" prop="productSn"/>
      <el-table-column label="酒微仓公仓编号" align="center" prop="productCode" width="200px"/>
      <el-table-column label="商品名称" align="center" prop="productName" width="350px"/>
      <el-table-column label="规格名称" align="center" prop="skuName" width="200px"/>
      <el-table-column label="采购单价" align="center" prop="inPrice" width="100px"/>
      <el-table-column label="商品单价" align="center" prop="productPrice" width="100px"/>
      <el-table-column label="销售数量" align="center" width="100px">1</el-table-column>
      <el-table-column label="清算金额" align="center" prop="settleAmount" width="100px"/>
      <el-table-column label="订单时间" align="center" prop="receiveTime" width="200px">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.receiveTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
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

    <el-dialog title="上传凭证" :visible.sync="dialogVisible" width="600px" append-to-body>
      <div>
        <el-upload
          ref="upload"
          class="upload-demo"
          :headers="{ 'Authorization': token }"
          :data="getFileData()"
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
          <el-button slot="trigger" size="small" type="success">选取文件</el-button>
        </el-upload>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button style="margin-left: 10px;" size="small" type="primary" @click="submitUpload">确认</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import { exportSettleDetail, approve, getSettleDetailsData, listSettleDetails, downloadFile } from '@/api/erp/settle'
import { getToken } from '@/utils/auth'

export default {
  name: 'SupplierMonthlySettleDetails',
  components: {},
  data() {
    return {
      token: null,
      action: null,
      fileList: [],
      file: null,

      dialogVisible: false,
      settle: {
        supplierName: String,
        settleSn: String,
        settleTimeBegin: Date,
        settleTimeEnd: Date,
        status: Number,
        id: Number,
        supplierId: Number,
        settleAmountTotal: Number,
        remittanceCertificate: String
      },
      settleList: [],
      settleData: {},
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
      detailList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 主键id字典
      idOptions: [],
      // 主键id字典
      supplierMonthlySettleIdOptions: [],
      // 主键id字典
      orderIdOptions: [],
      // 主键id字典
      supplierIdOptions: [],
      // 商品进货价格字典
      inPriceOptions: [],
      // 税费字典
      taxOptions: [],
      // 抵付金额字典
      offsetAmountOptions: [],
      // 创建时间字典
      orderCreateTimeOptions: [],
      // 是否现场出库，0-NO，1 YES字典
      isOutStockImmediatelyOptions: [],
      // 操作类型字典
      operateTypeOptions: [],
      // 是否上报成功，0-NO，1 YES字典
      isApplySuccessOptions: [],
      // 上报时间字典
      applyTimeOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        supplierMonthlySettleId: null,
        orderId: null,
        supplierId: null,
        inPrice: null,
        tax: null,
        offsetAmount: null,
        orderCreateTime: null,
        isOutStockImmediately: null,
        operateType: null,
        isApplySuccess: null,
        applyTime: null
      },
      //页面查看标识
      view: false,
      // 表单参数
      form: {},
      // 表单校验
      rules: {},
      approveRoute: false,
      fileData: {
        settleId: ''
      },
      // 文件最大容量，单位M
      fileMaxSize: 3
    }
  },
  beforeRouteLeave(to, from, next) {
    if (to.name === 'SupplierMonthlySettle') {
      if (this.approveRoute) {
        to.meta.isUseCache = false
      } else {
        to.meta.isUseCache = true
      }
    }
    next()
  },
  created() {
    this.initParams()
    this.getSettle()
    this.getList()
  },
  methods: {
    downloadFile() {
      const that = this
      this.$confirm('是否确认下载供应商：【' + this.settle.supplierName + '】月结凭证', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        window.location.href = process.env.VUE_APP_BASE_API + '/erp/settle/downloadFile?settleId=' + that.$route.query.id
      })
    },
    getFileData() {
      this.fileData.settleId = this.$route.query.id
      return this.fileData
    },
    async submitUpload() {
      if (this.file == null) {
        this.msgInfo('请选取文件');
        return
      }

      // 上传前文件校验
      if (this.file.size > this.fileMaxSize * 1024 * 1024) {
        this.msgError('上传文件不能大于' + this.fileMaxSize + "M");
        return;
      }

      if (this.file.raw.type !== 'image/jpeg' && this.file.raw.type !== 'image/jpg' && this.file.raw.type !== 'image/png'
        && this.file.raw.type !== 'image/gif' && this.file.raw.type !== 'application/pdf') {
        this.msgError('文件上传错误。请上传文件类型为：JPG，PNG后缀的文件或PDF文件')
        this.loadingImg.close()
        return
      }

      await this.$refs.upload.submit()

      this.dialogVisible = false

      this.handleQuery()
    },
    handleRemove(file, fileList) {
      this.file = null
      console.log('handleRemove file', file)
      console.log('handleRemove fileList', fileList)
    },
    handlePreview(file) {
      console.log('handlePreview file', file)
    },
    handleExceed(files, fileList) {
      console.log('handleExceed file', file)
      console.log('handleExceed fileList', fileList)
      this.$message.warning(`只能上传一个文件`)
    },
    uploadOnChange(file) {
      console.log('uploadOnChange', file)
      this.file = file
    },
    uploadSuccess(response) {
      console.log('response', response)
    },
    beforeUpload(file) {
    },
    beforeRemove(file, fileList) {
      return this.$confirm(`是否确定移除 ${file.name}`)
    },
    initParams() {
      // 上传文件相关
      this.token = getToken()
      this.action = process.env.VUE_APP_BASE_API + '/erp/settle/uploadFile'

      //
      this.queryParams.supplierMonthlySettleId = this.$route.query.id
      this.settle.supplierName = this.$route.query.supplierName
      this.view = this.$route.query.view
    },
    getSettle() {
      getSettleDetailsData(Number(this.$route.query.id)).then(response => {
        console.log("Settle", response)
        this.settle.id = response.data.id
        this.settle.status = response.data.status
        this.settle.settleSn = response.data.settleSn
        this.settle.settleTimeBegin = response.data.settleTimeBegin
        this.settle.settleTimeEnd = response.data.settleTimeEnd
        this.settle.supplierId = response.data.supplierId
        this.settle.settleAmountTotal = response.data.settleAmountTotal
        this.settle.remittanceCertificate = response.data.remittanceCertificate
      })
      this.settleList[0] = this.settle
    },
    /** 查询【请填写功能名称】列表 */
    getList() {
      this.loading = true
      listSettleDetails(this.queryParams).then(response => {
        this.detailList = response.rows
        this.total = response.total
        this.loading = false

        console.log(response.rows)
      })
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
        supplierMonthlySettleId: null,
        orderId: null,
        supplierId: null,
        inPrice: null,
        tax: null,
        offsetAmount: null,
        orderCreateTime: null,
        isOutStockImmediately: null,
        operateType: null,
        isApplySuccess: null,
        applyTime: null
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
      this.title = '添加【请填写功能名称】'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getDetail(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改【请填写功能名称】'
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateDetail(this.form).then(response => {
              this.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            addDetail(this.form).then(response => {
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
      this.$confirm('是否确认删除【请填写功能名称】编号为"' + ids + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delDetail(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams
      this.$confirm('是否确认导出供应商：【' + this.settle.supplierName + '】月结报表', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportSettleDetail(queryParams)
      }).then(response => {
        console.log('handleExport r', response)
        this.download(response.msg)
      })
    },
    handleUpload() {
      this.dialogVisible = true
    },
    handleApprove() {
      this.$confirm('是否确认【通过】该月结单', '警告', {
        distinguishCancelAndClose: true,
        confirmButtonText: '审核通过',
        cancelButtonText: '取消',
      }).then(() => {
        let params = {
          id: this.queryParams.supplierMonthlySettleId,
          isApprove: true
        }
        approve(params).then(response => {
          if (response.code === 200) {
            this.msgSuccess('审批成功')
            this.approveRoute = true
            this.$router.push({
              path: '/supplier/supplierMonthlySettle'
            })
          }
        })
      }).catch(action => {
      })
    },
    handleReject() {
      this.$confirm('是否确认【拒绝】该月结单', '警告', {
        distinguishCancelAndClose: true,
        confirmButtonText: '审核拒绝',
        cancelButtonText: '取消',
      }).then(() => {
        let params = {
          id: this.queryParams.supplierMonthlySettleId,
          isApprove: false
        }
        approve(params).then(response => {
          if (response.code === 200) {
            this.msgSuccess('已拒绝')
            this.approveRoute = true
            this.$router.push({
              path: '/supplier/supplierMonthlySettle'
            })
          }
        })
      }).catch(action => {
      })
    }
  }
}
</script>

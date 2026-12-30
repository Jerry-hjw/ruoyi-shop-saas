<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="清算单编号" prop="settleSn">
        <el-input
          v-model="queryParams.settleSn"
          placeholder="请输入清算单编号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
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
      <el-form-item label="审核状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择审核状态" clearable size="small">
          <el-option
            v-for="dict in statusOptions"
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
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="primary"-->
<!--          icon="el-icon-plus"-->
<!--          size="mini"-->
<!--          @click="handleAdd"-->
<!--          v-hasPermi="['system:settle:add']"-->
<!--        >新增-->
<!--        </el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="success"-->
<!--          icon="el-icon-edit"-->
<!--          size="mini"-->
<!--          :disabled="single"-->
<!--          @click="handleUpdate"-->
<!--          v-hasPermi="['system:settle:edit']"-->
<!--        >修改-->
<!--        </el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="danger"-->
<!--          icon="el-icon-delete"-->
<!--          size="mini"-->
<!--          :disabled="multiple"-->
<!--          @click="handleDelete"-->
<!--          v-hasPermi="['system:settle:remove']"-->
<!--        >删除-->
<!--        </el-button>-->
<!--      </el-col>-->
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExportMonthly"
          v-hasPermi="['supplier:monthly:export']"
        >按月导出
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="settleList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="主键id" align="center" prop="id" v-if="false"/>
      <el-table-column label="清算单编号" align="center" prop="settleSn"/>
      <el-table-column label="供应商" align="center" prop="supplierName"/>
      <el-table-column label="月结周期" align="center" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.settleTimeBegin, '{y}-{m}-{d}') }}</span>
          <span> - </span>
          <span>{{ parseTime(scope.row.settleTimeEnd, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="应付总金额" align="center" prop="settleAmountTotal"/>
      <el-table-column label="审核状态" align="center">
        <template slot-scope="scope">
          {{ scope.row.status | formatStatusEnum }}
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            v-if="scope.row.status === 0"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleApproval(scope.row)"
            v-hasPermi="['supplier:monthly:approval']"
          >审批
          </el-button>
          <el-button
            v-if="scope.row.status === 3"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpload(scope.row)"
            v-hasPermi="['supplier:monthly:upload']"
          >上传凭证
          </el-button>
          <el-button
            v-if="scope.row.status === 1 && scope.row.settleAmountTotal !== 0"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="downloadFile(scope.row)"
            v-hasPermi="['supplier:monthly:download']"
          >下载凭证
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleView(scope.row)"
            v-hasPermi="['supplier:monthly:viewDetail']"
          >查看
          </el-button>
          <el-button
            v-if="scope.row.status === 2 && !scope.row.newSettleSn"
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="reSettle(scope.row)"
            v-hasPermi="['supplier:monthly:settle']"
          >再次月结
          </el-button>
          <!--          <el-button-->
          <!--            size="mini"-->
          <!--            type="text"-->
          <!--            icon="el-icon-edit"-->
          <!--            @click="handleUpdate(scope.row)"-->
          <!--            v-hasPermi="['system:settle:edit']"-->
          <!--          >修改-->
          <!--          </el-button>-->
          <!--          <el-button-->
          <!--            size="mini"-->
          <!--            type="text"-->
          <!--            icon="el-icon-delete"-->
          <!--            @click="handleDelete(scope.row)"-->
          <!--            v-hasPermi="['system:settle:remove']"-->
          <!--          >删除-->
          <!--          </el-button>-->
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

    <!-- 添加或修改【请填写功能名称】对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="清算单编号" prop="settleSn">
          <el-input v-model="form.settleSn" placeholder="请输入清算单编号"/>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 上传凭证 -->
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

    <!-- 按月导出月结报表 -->
    <el-dialog title="导出月结报表" :visible.sync="isShowExportMonthly" width="500px" append-to-body>
      <div>
        <el-form>
          <el-form-item label="结算月份">
            <el-select
              v-model="settleMonth"
              placeholder="请选择结算月份"
              clearable
              filterable
              size="small"
            >
              <el-option
                v-for="item in supplierSettleMonthSelect"
                :key="item.value"
                :label="item.name"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-form>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button
          style="margin-left: 10px;"
          size="small"
          type="warning"
          @click="exportMonthly"
        >
          导出
        </el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import {
  listSettle,
  getSettle,
  delSettle,
  addSettle,
  updateSettle,
  exportBySettleMonth,
  reSettle,
  getSupplierSettleMonthSelect,
} from '@/api/erp/settle'
import { ErpSupplierMonthlySettleStatusEnum } from '@/enums/erp/ErpSupplierMonthlySettleEnum'
import { listSupplierForOptions } from '@/api/erp/supplier'
import { getToken } from '@/utils/auth'

export default {
  name: 'SupplierMonthlySettle',
  components: {},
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
      // 【请填写功能名称】表格数据
      settleList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 主键id字典
      idOptions: [],
      // 清算单编号字典
      settleSnOptions: [],
      // 供应商ID字典
      supplierIdOptions: [],
      // 创建时间字典
      createTimeOptions: [],
      // 清算开始时间字典
      settleTimeBeginOptions: [],
      // 清算结束时间字典
      settleTimeEndOptions: [],
      // 总清算金额字典
      settleAmountTotalOptions: [],
      //供应商列表
      supplierOptions:[],
      //审核状态字典
      statusOptions: ErpSupplierMonthlySettleStatusEnum,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        settleSn: null,
        supplierId: null,
        settleTimeBegin: null,
        settleTimeEnd: null,
        settleAmountTotal: null,
        status: null,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {},

      token: null,
      action: null,
      fileList: [],
      file: null,
      dialogVisible: false,
      fileData: {
        settleId: ''
      },
      // 文件最大容量，单位M
      fileMaxSize: 3,
      supplierSettleMonthSelect: [],
      isShowExportMonthly: false,
      settleMonth: null
    }
  },
  created() {

  },
  activated() {
    if (!this.$route.meta.isUseCache) {
      this.getSupplierSettleMonthSelect()
      this.getSupplierListOptions()
      this.resetQuery()
    }
  },
  beforeRouteLeave(to, from, next) {
    if (from.name === 'SupplierMonthlySettle') {
      from.meta.isUseCache = false
    }
    next()
  },
  filters: {
    formatStatusEnum(code) {
      for (const o of ErpSupplierMonthlySettleStatusEnum) {
        if (o.code === code) {
          return o.name
        }
      }
    }
  },
  methods: {
    init() {
      this.getList();
      //获取供应商列表
      this.getSupplierListOptions();
    },
    /** 查询【请填写功能名称】列表 */
    getList() {
      this.loading = true
      listSettle(this.queryParams).then(response => {
        this.settleList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    handleUpload(row) {
      this.file = null
      this.fileList = []
      this.dialogVisible = true
      this.token = getToken()
      this.action = process.env.VUE_APP_BASE_API + '/erp/settle/uploadFile'
      this.settleId = row.id
    },
    downloadFile(row) {
      const that = this
      this.$confirm('是否确认下载供应商：【' + row.supplierName + '】月结凭证', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        window.location.href = process.env.VUE_APP_BASE_API + '/erp/settle/downloadFile?settleId=' + row.id
      })
    },
    getFileData() {
      this.fileData.settleId = this.settleId
      return this.fileData
    },
    async submitUpload() {
      console.log('submitUpload file', this.file)

      if (this.file == null) {
        this.msgInfo('请选取文件');
        return
      }

      // 上传前文件校验
      if (this.file.size > this.fileMaxSize * 1024 * 1024) {
        this.msgError('上传文件不能大于' + this.fileMaxSize + 'M')
        return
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
      console.log('handleExceed file', files)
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
    handleApproval(row) {
      this.$router.push({
        path: '/erp/supplierMonthlySettle/details',
        query: {
          id: row.id,
          supplierName: row.supplierName,
          // status: row.status,
          // supplierId: row.supplierId,
          // settleSn: row.settleSn,
          // settleTimeBegin: row.settleTimeBegin,
          // settleTimeEnd: row.settleTimeEnd,
          // settleAmountTotal: row.settleAmountTotal
        }
      })
    },
    handleView(row) {
      this.$router.push({
        path: '/erp/supplierMonthlySettle/details',
        query: {
          id: row.id,
          supplierName: row.supplierName,
          view: true
        }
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
        settleSn: null,
        supplierId: null,
        createTime: null,
        settleTimeBegin: null,
        settleTimeEnd: null,
        settleAmountTotal: null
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
      getSettle(id).then(response => {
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
            updateSettle(this.form).then(response => {
              this.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            addSettle(this.form).then(response => {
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
        return delSettle(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    /** 导出按钮操作 */
    exportMonthly() {
      if (!this.settleMonth) {
        this.msgInfo('请选择结算月份')
        return
      }

      const queryParams = {
        settleMonth : this.settleMonth
      }
      this.$confirm('是否确认导出【所选月供应商月结】数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportBySettleMonth(queryParams)
      }).then(response => {
        this.download(response.msg)
      })
    },
    handleExportMonthly() {
      this.isShowExportMonthly = true
      this.settleMonth = null
    },
    getSupplierListOptions() {
      listSupplierForOptions().then(response => {
        const list = response.rows;
        const len = list.length;
        let supplier = {};
        for (let i = 0; i < len; i++) {
          supplier = list[i];
          this.supplierOptions.push({id: supplier.id, code: supplier.code, name: supplier.name});
        }
      });
    },
    getSupplierSettleMonthSelect() {
      getSupplierSettleMonthSelect().then(response => {
        this.supplierSettleMonthSelect = response.data
        console.log(response)
      })
    },
    reSettle(row) {
      this.$confirm('是否确认再次月结', '警告', {
        distinguishCancelAndClose: true,
        confirmButtonText: '审核通过',
        cancelButtonText: '取消',
      }).then(() => {
        let params = {
          id: row.id
        }
        reSettle(params).then(response => {
          if (response.code === 200) {
            this.msgSuccess('审批成功')
            this.getSupplierListOptions()
            this.resetQuery()
          }
        })
      })
    }
  }
}
</script>

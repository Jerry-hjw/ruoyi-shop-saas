<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="总月结单号" prop="settleSn">
        <el-input
          v-model="queryParams.settleSn"
          placeholder="请输入总月结单号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="结算时间" prop="dateRange">
        <el-date-picker
          v-model="dateRange"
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
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="success"-->
<!--          icon="el-icon-s-tools"-->
<!--          size="mini"-->
<!--          @click="settle"-->
<!--          v-hasPermi="['shop:rebateMonthlySettleTotal:settle']"-->
<!--        >结算-->
<!--        </el-button>-->
<!--      </el-col>-->
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['shop:rebateMonthlySettleTotal:export']"
        >导出
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="rebateMonthlySettleTotalList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" v-if="false"/>
      <el-table-column label="主键id" align="center" prop="id" v-if="false"/>
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          {{ scope.row.status | formatStatus }}
        </template>
      </el-table-column>
      <el-table-column label="总月结单号" align="center" prop="settleSn"/>
      <!--      <el-table-column label="新结算单编号（总）" align="center" prop="newSettleSn"/>-->
      <el-table-column label="月结月份" align="center">
        <template slot-scope="scope">
          <span>{{
              parseTime(scope.row.settleTimeBegin, '{y}-{m}-{d}') + ' ~ ' + parseTime(getYesterday(scope.row.settleTimeEnd), '{y}-{m}-{d}')
            }}</span>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="总金额" align="center" prop="amountTotal"/>
      <el-table-column label="总结算金额" align="center" prop="settleAmountTotal"/>
      <el-table-column label="审批人" align="center" prop="checkerName"/>
      <el-table-column label="审批时间" align="center" prop="checkTime">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.checkTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            v-if="scope.row.status === 0"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleView(scope.row,true)"
            v-hasPermi="['shop:rebateMonthlySettleTotal:approve']"
          >审批
          </el-button>
          <el-button
            v-if="scope.row.status === 2 && !scope.row.newSettleSn"
            size="mini"
            type="text"
            icon="el-icon-s-tools"
            @click="handleSettleAgain(scope.row)"
            v-hasPermi="['shop:rebateMonthlySettleTotal:settle']"
          >再次结算
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleView(scope.row,false)"
            v-hasPermi="['shop:rebateMonthlySettleTotal:view']"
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

    <el-dialog :title="title" :visible.sync="settleListOpen" append-to-body width="90%">
      <settle-list
        :key="timer"
        :settle-total-object="currentSettleTotal"
        :is-approve-total="isApprove"
        @finish-approve="finishApprove"
      />
      <span slot="footer" class="dialog-footer"/>
    </el-dialog>

  </div>
</template>

<script>
import {
  listRebateMonthlySettleTotal,
  getRebateMonthlySettleTotal,
  delRebateMonthlySettleTotal,
  addRebateMonthlySettleTotal,
  updateRebateMonthlySettleTotal,
  exportRebateMonthlySettleTotal,
  exportRebateMonthlySettleTotalSettle,
  exportRebateMonthlySettleTotalSettleAgain
} from '@/api/shop/rebateMonthlySettleTotal'
import SettleList from '@/views/shop/allianceRebateMonthlySettle/index'
import { AllianceRebateMonthlySettleStatus } from '@/enums/shop/allianceMonthlySettleEnum'

export default {
  name: 'RebateMonthlySettleTotal',
  components: {
    SettleList
  },
  data() {
    return {
      timer: new Date().getTime(),
      isApprove: false,
      currentSettleTotal: null,
      settleListOpen: false,
      dateRange: [],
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
      // 加盟商月结（总）表格数据
      rebateMonthlySettleTotalList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        settleSn: null,
        newSettleSn: null,
        settleAmountTotal: null,
        amountTotal: null,
        status: null,
        settleTimeBegin: null,
        settleTimeEnd: null,
        settleMonth: null,
        checkerId: null,
        checkTime: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        status: [
          { required: true, message: '状态不能为空', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.getList()
  },
  filters: {
    formatStatus(code) {
      for (const o of AllianceRebateMonthlySettleStatus) {
        if (o.code === code) {
          return o.name
        }
      }
    }
  },
  methods: {
    /** 查询加盟商月结（总）列表 */
    getList() {
      this.loading = true
      listRebateMonthlySettleTotal(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
        this.rebateMonthlySettleTotalList = response.rows
        this.total = response.total
        this.loading = false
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
        newSettleSn: null,
        settleAmountTotal: null,
        amountTotal: null,
        status: 0,
        settleTimeBegin: null,
        settleTimeEnd: null,
        settleMonth: null,
        checkerId: null,
        checkTime: null,
        createTime: null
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
      this.dateRange = []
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
      this.title = '添加加盟商月结（总）'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getRebateMonthlySettleTotal(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改加盟商月结（总）'
      })
    },
    handleView(row, isApprove) {
      this.currentSettleTotal = row
      this.isApprove = isApprove
      if (isApprove) {
        this.title = '审批【总结算单号：' + row.settleSn + '】'
      } else {
        this.title = '查看【总结算单号：' + row.settleSn + '】'
      }
      this.settleListOpen = true
      this.timer = new Date().getTime()
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateRebateMonthlySettleTotal(this.form).then(response => {
              this.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            addRebateMonthlySettleTotal(this.form).then(response => {
              this.msgSuccess('新增成功')
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    getYesterday(today) {
      if (!today) {
        return
      }

      const dateStringArray = today.split(' ')

      const yearMonthDayArray = dateStringArray[0].split('-')
      const hourMinuteSecondArray = dateStringArray[1].split(':')

      const year = Number(yearMonthDayArray[0])
      const month = Number(yearMonthDayArray[1]) - 1
      const day = Number(yearMonthDayArray[2])

      const hour = Number(hourMinuteSecondArray[0])
      const minute = Number(hourMinuteSecondArray[1])
      const second = Number(hourMinuteSecondArray[2])

      return new Date(year, month, day - 1, hour, minute, second)
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$confirm('是否确认删除加盟商总结算编号为"' + ids + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delRebateMonthlySettleTotal(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams
      this.$confirm('是否确认导出【总加盟商月结】数据项', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportRebateMonthlySettleTotal(queryParams)
      }).then(response => {
        this.download(response.msg)
      })
    },
    finishApprove(isFinish) {
      if (isFinish) {
        this.settleListOpen = false
        this.msgSuccess('审批成功')
        this.getList()
      }
    },
    settle() {
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      exportRebateMonthlySettleTotalSettle().then(response => {
        this.msgSuccess('结算成功')
        this.getList()
      }).then(response => {
        loading.close()
        this.download(response.msg)
      }).catch(() => {
        loading.close()
      })
    },
    handleSettleAgain(row) {
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      exportRebateMonthlySettleTotalSettleAgain(row.id).then(response => {
        this.msgSuccess('结算成功')
        this.getList()
      }).then(response => {
        loading.close()
        this.download(response.msg)
      }).catch(() => {
        loading.close()
      })
    }
  }
}
</script>

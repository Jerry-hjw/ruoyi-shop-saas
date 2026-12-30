<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="月结单号" prop="settleSn">
        <el-input
          v-model="queryParams.settleSn"
          placeholder="请输入月结单号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="加盟商" prop="franchiseeId">
        <el-select v-model="queryParams.franchiseeId" placeholder="请选择加盟商" filterable clearable size="small">
          <el-option
            v-for="dict in allianceList"
            :key="dict.id"
            :label="dict.memberPhone + ' - ' + dict.name"
            :value="dict.id"
          />
        </el-select>
      </el-form-item>
      <!--      <el-form-item label="审核状态" prop="status">-->
      <!--        <el-select v-model="queryParams.status" placeholder="请选择审核状态" filterable clearable size="small">-->
      <!--          <el-option-->
      <!--            v-for="dict in AllianceRebateMonthlySettleStatus"-->
      <!--            :key="dict.code"-->
      <!--            :label="dict.name"-->
      <!--            :value="dict.code"-->
      <!--          />-->
      <!--        </el-select>-->
      <!--      </el-form-item>-->
      <!--      <el-form-item label="结算时间" prop="dateRange">-->
      <!--        <el-date-picker-->
      <!--          v-model="dateRange"-->
      <!--          size="small"-->
      <!--          style="width: 240px"-->
      <!--          value-format="yyyy-MM-dd"-->
      <!--          type="daterange"-->
      <!--          range-separator="-"-->
      <!--          start-placeholder="开始日期"-->
      <!--          end-placeholder="结束日期"-->
      <!--        />-->
      <!--      </el-form-item>-->
      <!--      <el-form-item label="结算月份" prop="settleMonth">-->
      <!--        <el-select v-model="queryParams.settleMonth" placeholder="请选择结算月份" filterable clearable size="small">-->
      <!--          <el-option-->
      <!--            v-for="item in settleMonthSelect"-->
      <!--            :key="item.value"-->
      <!--            :label="item.name"-->
      <!--            :value="item.value"-->
      <!--          />-->
      <!--        </el-select>-->
      <!--      </el-form-item>-->
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <!--      <el-col :span="1.5">-->
      <!--        <el-button-->
      <!--          type="warning"-->
      <!--          icon="el-icon-download"-->
      <!--          size="mini"-->
      <!--          @click="handleExportMonthly"-->
      <!--          v-hasPermi="['shop:rebateMonthlySettle:export']"-->
      <!--        >按月导出-->
      <!--        </el-button>-->
      <!--      </el-col>-->
      <div v-if="isApproveTotal">
        <el-col :span="1.5">
          <el-button
            type="success"
            size="mini"
            @click="handleApprove(1)"
          >审批通过
          </el-button>
          <el-button
            type="danger"
            size="mini"
            @click="handleApprove(2)"
          >审批拒绝
          </el-button>
        </el-col>
      </div>
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="exportMonthly(false)"
          v-hasPermi="['shop:rebateMonthlySettleTotal:export']"
        >导出
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="settleTotalList">
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          {{ scope.row.status | formatStatus }}
        </template>
      </el-table-column>
      <el-table-column label="总月结单号" align="center" prop="settleSn"/>
      <!--      <el-table-column label="新结算单编号（总）" align="center" prop="newSettleSn"/>-->
      <el-table-column label="月结月份" align="center">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.settleTimeBegin, '{y}-{m}-{d}') + ' ~ ' + parseTime(getYesterday(scope.row.settleTimeEnd), '{y}-{m}-{d}') }}</span>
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
    </el-table>

    <el-table v-loading="loading" :data="rebateMonthlySettleList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" v-if="false"/>
      <el-table-column label="主键id" align="center" prop="id" v-if="false"/>
      <el-table-column label="月结单号" align="center" prop="settleSn" width="180"/>
      <el-table-column label="加盟商类型" align="center" prop="franchiseeType">
        <template slot-scope="scope">
          {{ scope.row.franchiseeType | formatFranchiseeType}}
        </template>
      </el-table-column>
      <el-table-column label="加盟商" align="center" prop="franchiseeName" width="250"/>
      <el-table-column label="订单总金额" align="center" prop="amountTotal"/>
      <el-table-column label="基本分润比例" align="center" prop="baseProfitPercent">
        <template slot-scope="scope">
          {{ scope.row.baseProfitPercent + '%' }}
        </template>
      </el-table-column>
      <el-table-column label="超额分润比例" align="center" prop="superProfitPercent">
        <template slot-scope="scope">
          {{ scope.row.superProfitPercent + '%' }}
        </template>
      </el-table-column>
      <el-table-column label="结算金额" align="center" prop="settleAmountTotal"/>
      <el-table-column label="所属区域" align="center" prop="location"/>
      <!--      <el-table-column label="银行名称" align="center" prop="bankName"/>-->
      <!--      <el-table-column label="银行账户" align="center" prop="bankAccountNo"/>-->
      <!--      <el-table-column label="结算时间" align="center" width="180">-->
      <!--        <template slot-scope="scope">-->
      <!--          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>-->
      <!--        </template>-->
      <!--      </el-table-column>-->
      <!--      <el-table-column label="状态" align="center" prop="status">-->
      <!--        <template slot-scope="scope">-->
      <!--          {{ scope.row.status | formatStatus }}-->
      <!--        </template>-->
      <!--      </el-table-column>-->
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <!--          <el-button-->
          <!--            size="mini"-->
          <!--            type="text"-->
          <!--            @click="settleAgain(scope.row)"-->
          <!--            v-if="scope.row.status === 2 && scope.row.newSettleSn == null"-->
          <!--            v-hasPermi="['shop:rebateMonthlySettle:edit']"-->
          <!--          >再次月结-->
          <!--          </el-button>-->
          <!--          <el-button-->
          <!--            size="mini"-->
          <!--            type="text"-->
          <!--            @click="handleViewDetail(scope.row, true)"-->
          <!--            v-if="scope.row.status === 0"-->
          <!--            v-hasPermi="['shop:rebateMonthlySettle:approve']"-->
          <!--          >审批-->
          <!--          </el-button>-->
          <el-button
            icon="el-icon-view"
            size="mini"
            type="text"
            @click="handleViewDetail(scope.row, false)"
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
                v-for="item in settleMonthSelect"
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
          @click="exportMonthly(true)"
        >
          导出
        </el-button>
      </div>
    </el-dialog>

    <el-dialog :title="title" :visible.sync="detailOpen" append-to-body width="70%">
      <settle-detail
        :settle-object="this.currentSettle"
        :is-approve="isApprove"
        :key="timer"
      />
      <span slot="footer" class="dialog-footer"/>
    </el-dialog>

  </div>
</template>

<script>
import {
  listRebateMonthlySettle,
  getRebateMonthlySettle,
  delRebateMonthlySettle,
  addRebateMonthlySettle,
  updateRebateMonthlySettle,
  exportRebateMonthlySettle,
  getAllianceSettledMonth,
  rebateMonthlySettleAgain,
  rebateMonthlySettleApprove
} from '@/api/shop/rebateMonthlySettle'
import { toFixed } from '@/utils/common'
import { AllianceRebateMonthlySettleStatus } from '@/enums/shop/allianceMonthlySettleEnum'
import SettleDetail from '@/views/shop/allianceRebateMonthlySettle/detail'
import { getAllFranchisee } from '@/api/shop/franchisee'
import { rebateMonthlySettleApproveTotal } from '@/api/shop/rebateMonthlySettleTotal'
import { FranchiseeType } from '@/enums/shop/franchiseeEnum'

export default {
  name: 'AllianceRebateMonthlySettle',
  props: {
    settleTotalObject: Object,
    isApproveTotal: Boolean
  },
  components: {
    SettleDetail
  },
  data() {
    return {
      allianceList: [],
      settleTotalList: [],
      dateRange: [],
      timer: new Date().getTime(),
      currentSettle: null,
      isApprove: false,
      detailOpen: false,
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
      // 加盟商月结表格数据
      rebateMonthlySettleList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      AllianceRebateMonthlySettleStatus: AllianceRebateMonthlySettleStatus,
      isShowExportMonthly: false,
      settleMonthSelect: [],
      settleMonth: Number,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        settleSn: null,
        franchiseeId: null,
        settleAmountTotal: null,
        status: null,
        settleTimeBegin: null,
        settleTimeEnd: null,
        settleMonth: null,
        allianceRebateId: null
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
    this.initSettleTotalList()
    this.getSettleMonthSelect()
    this.getList()
    this.getAllianceList()
  },
  filters: {
    formatStatus(code) {
      for (const o of AllianceRebateMonthlySettleStatus) {
        if (o.code === code) {
          return o.name
        }
      }
    },
    formatFranchiseeType(code) {
      for (const o of FranchiseeType) {
        if (o.code === code) {
          return o.name
        }
      }
    }
  },
  methods: {
    initSettleTotalList() {
      this.settleTotalList = []
      this.settleTotalList.push(this.settleTotalObject)
    },
    /** 查询加盟商月结列表 */
    getList() {
      this.loading = true
      this.queryParams.allianceRebateMonthlySettleTotalId = this.settleTotalObject.id
      listRebateMonthlySettle(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
        this.rebateMonthlySettleList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    getAllianceList() {
      getAllFranchisee().then(response => {
        console.log('getAllianceList', response)
        this.allianceList = response.data
      })
    },
    finishApprove(isFinish) {
      if (isFinish) {
        this.detailOpen = false
        this.msgSuccess('审批成功')
        this.getList()
      }
    },
    exportMonthly(isExportByMonth) {
      let queryParams
      if (isExportByMonth) {
        queryParams = {
          settleMonth: this.settleMonth
        }
        if (!this.settleMonth) {
          this.msgInfo('请选择结算月份')
          return
        }
      } else {
        queryParams = this.queryParams
      }

      this.$confirm('是否确认导出【加盟商月结汇总】报表', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportRebateMonthlySettle(queryParams)
      }).then(response => {
        this.download(response.msg)
      })
    },
    settleAgain(row) {
      const params = {
        oldSettleId: row.id
      }
      rebateMonthlySettleAgain(params).then(response => {
        this.msgSuccess('审批成功')
        this.getList()
      })
    },
    getSettleMonthSelect() {
      getAllianceSettledMonth().then(response => {
        this.settleMonthSelect = response.data
      })
    },
    toFixedAmount(value) {
      return toFixed(value)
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
        franchiseeId: null,
        settleAmountTotal: null,
        status: 0,
        settleTimeBegin: null,
        settleTimeEnd: null,
        settleMonth: null,
        allianceRebateId: null,
        createTime: null
      }
      this.resetForm('form')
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
    handleExportMonthly() {
      this.isShowExportMonthly = true
      this.settleMonth = null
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
      this.title = '添加加盟商月结'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getRebateMonthlySettle(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改加盟商月结'
      })
    },
    handleViewDetail(row, isApprove) {
      this.currentSettle = row
      this.isApprove = isApprove
      if (isApprove) {
        this.title = '审批【结算单号：' + row.settleSn + '】'
      } else {
        this.title = '查看【结算单号：' + row.settleSn + '】'
      }
      this.timer = new Date().getTime()
      this.detailOpen = true
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateRebateMonthlySettle(this.form).then(response => {
              this.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            addRebateMonthlySettle(this.form).then(response => {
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
      this.$confirm('是否确认删除加盟商月结编号为"' + ids + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delRebateMonthlySettle(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    handleApprove(status) {
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })

      const data = {
        totalSettleId: Number(this.settleTotalObject.id),
        status: status
      }

      rebateMonthlySettleApproveTotal(data).then(response => {
        if (response.code === 200) {
          this.$emit('finish-approve', true)
        }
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

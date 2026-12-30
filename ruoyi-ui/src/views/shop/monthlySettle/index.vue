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
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" filterable clearable size="small">
          <el-option
            v-for="dict in MonthlySettleStatusEnum"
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
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['shop:monthlySettle:export']"
        >导出
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="monthlySettleList">
      <el-table-column label="主键id" align="center" prop="id" v-if="false"/>
      <el-table-column label="月结单号" align="center" prop="settleSn"/>
      <el-table-column :label="`线上交易总金额（${getCurrency()}）`" align="center" prop="onlineTradeAmountTotal"/>
      <el-table-column :label="`线上退款总金额（${getCurrency()}）`" align="center" prop="onlineRefundAmountTotal"/>
      <el-table-column :label="`线下交易总金额（${getCurrency()}）`" align="center" prop="offlineTradeAmountTotal"/>
      <el-table-column :label="`线下月结实收金额（${getCurrency()}）`" align="center" prop="offlineMonthlyActualAmount"/>
      <el-table-column :label="`线下月结应收金额（${getCurrency()}）`" align="center" prop="offlineMonthlyReceiveAmount"/>
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          <span>{{ scope.row.status | formatMonthlySettleStatus }}</span>
        </template>
      </el-table-column>
      <el-table-column label="月结时间" align="center"  width="180">
        <template slot-scope="scope">
          <span>
            {{
              parseTime(scope.row.settleBeginTime, '{y}-{m}-{d}') + ' ~ ' + parseTime(getYesterday(scope.row.settleEndTime), '{y}-{m}-{d}')
            }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            v-if="scope.row.status === 0"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleOpenDetail(scope.row, 'check')"
            v-hasPermi="['shop:monthlySettle:check']"
          >审批
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleOpenDetail(scope.row, 'view')"
            v-hasPermi="['shop:monthlySettle:view']"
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

    <el-dialog :title="title" :visible.sync="detailOpen" append-to-body width="90%">
      <monthly-settle-detail
        :key="timer"
        :settle="currentSettle"
        :is-check="isCheck"
        @finish-check="handleFinishCheck"
      />
    </el-dialog>

  </div>
</template>

<script>
import {
  listMonthlySettle,
  getMonthlySettle,
  delMonthlySettle,
  addMonthlySettle,
  updateMonthlySettle,
  exportMonthlySettle
} from '@/api/shop/monthlySettle'
import { MonthlySettleStatusEnum } from '@/enums/shop/monthlySettleEnum'
import MonthlySettleDetail from '@/views/shop/monthlySettle/details'

export default {
  name: 'MonthlySettle',
  components: { MonthlySettleDetail },
  data() {
    return {
      isCheck: false,
      timer: new Date().getTime(),
      currentSettle: null,
      detailOpen: false,
      MonthlySettleStatusEnum: MonthlySettleStatusEnum,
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
      // 商城月结表格数据
      monthlySettleList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        settleSn: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {}
    }
  },
  created() {
    this.getList()
  },
  filters: {
    formatMonthlySettleStatus(code) {
      for (const o of MonthlySettleStatusEnum) {
        if (o.code === code) {
          return o.name
        }
      }
    }
  },
  methods: {
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },
    /** 查询商城月结列表 */
    getList() {
      this.loading = true
      listMonthlySettle(this.queryParams).then(response => {
        this.monthlySettleList = response.rows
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
        onlineTradeAmountTotal: null,
        onlineRefundAmountTotal: null,
        offlineTradeAmountTotal: null,
        offlineMonthlyActualAmount: null,
        offlineMonthlyReceiveAmount: null,
        allPayType: null,
        status: 0,
        settleTime: null,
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
      this.title = '添加商城月结'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getMonthlySettle(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改商城月结'
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateMonthlySettle(this.form).then(response => {
              this.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            addMonthlySettle(this.form).then(response => {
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
      this.$confirm('是否确认删除商城月结编号为"' + ids + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delMonthlySettle(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams
      this.$confirm('是否确认导出【商城月结】数据项', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportMonthlySettle(queryParams)
      }).then(response => {
        this.download(response.msg)
      })
    },
    handleOpenDetail(row, type) {
      if (type === 'check') {
        this.title = '审批【月结单号：' + row.settleSn + '】'
        this.isCheck = true
      } else {
        this.title = '查看【月结单号：' + row.settleSn + '】'
        this.isCheck = false
      }
      this.detailOpen = true
      this.currentSettle = row
      this.timer = new Date().getTime()
    },
    handleFinishCheck(response) {
      if (response) {
        this.detailOpen = false
        this.msgSuccess('审批成功')
        this.getList()
      }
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
  }
}
</script>

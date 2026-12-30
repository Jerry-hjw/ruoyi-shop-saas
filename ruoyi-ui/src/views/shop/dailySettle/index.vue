<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="日结单号" prop="settleSn">
        <el-input
          v-model="queryParams.settleSn"
          placeholder="请输入日结单号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" filterable clearable size="small">
          <el-option
            v-for="dict in DailySettleStatusEnum"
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
          v-hasPermi="['shop:dailySettle:export']"
        >导出
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="dailySettleList">
      <el-table-column label="主键id" align="center" prop="id" v-if="false"/>
      <el-table-column label="日结单号" align="center" prop="settleSn"/>
      <el-table-column :label="`线上交易总金额（${getCurrency()}）`" align="center" prop="onlineTradeAmountTotal"/>
      <el-table-column :label="`线上退款总金额（${getCurrency()}）`" align="center" prop="onlineRefundAmountTotal"/>
      <el-table-column :label="`线下交易总金额（${getCurrency()}）`" align="center" prop="offlineTradeAmountTotal"/>
      <el-table-column :label="`线下日结实收金额（${getCurrency()}）`" align="center" prop="offlineDailyActualAmount"/>
      <el-table-column :label="`线下月结应收金额（${getCurrency()}）`" align="center" prop="offlineMonthlyReceiveAmount"/>
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          <span>{{ scope.row.status | formatDailySettleStatus }}</span>
        </template>
      </el-table-column>
      <el-table-column label="日结时间" align="center" prop="settleTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.settleTime, '{y}-{m}-{d}') }}</span>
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
            v-hasPermi="['shop:dailySettle:check']"
          >审批
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleOpenDetail(scope.row, 'view')"
            v-hasPermi="['shop:dailySettle:view']"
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
      <daily-settle-detail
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
  listDailySettle,
  getDailySettle,
  delDailySettle,
  addDailySettle,
  updateDailySettle,
  exportDailySettle
} from '@/api/shop/dailySettle'
import { DailySettleStatusEnum } from '@/enums/shop/dailySettleEnum'
import DailySettleDetail from '@/views/shop/dailySettle/details'

export default {
  name: 'DailySettle',
  components: { DailySettleDetail },
  data() {
    return {
      isCheck: false,
      timer: new Date().getTime(),
      currentSettle: null,
      detailOpen: false,
      DailySettleStatusEnum: DailySettleStatusEnum,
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
      // 商城日结表格数据
      dailySettleList: [],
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
    formatDailySettleStatus(code) {
      for (const o of DailySettleStatusEnum) {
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
    /** 查询商城日结列表 */
    getList() {
      this.loading = true
      listDailySettle(this.queryParams).then(response => {
        this.dailySettleList = response.rows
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
        offlineDailyActualAmount: null,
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
      this.title = '添加商城日结'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getDailySettle(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改商城日结'
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateDailySettle(this.form).then(response => {
              this.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            addDailySettle(this.form).then(response => {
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
      this.$confirm('是否确认删除商城日结编号为"' + ids + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delDailySettle(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams
      this.$confirm('是否确认导出【商城日结】数据项', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportDailySettle(queryParams)
      }).then(response => {
        this.download(response.msg)
      })
    },
    handleOpenDetail(row, type) {
      if (type === 'check') {
        this.title = '审批【日结单号：' + row.settleSn + '】'
        this.isCheck = true
      } else {
        this.title = '查看【日结单号：' + row.settleSn + '】'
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
    }
  }
}
</script>

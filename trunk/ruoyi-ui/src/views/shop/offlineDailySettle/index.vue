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
            v-for="dict in OfflineDailySettleStatusEnum"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="日结时间">
        <el-date-picker
          v-model="settleDateRange"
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
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['shop:offlineDailySettle:export']"
        >导出
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleCreate"
          v-hasPermi="['shop:offlineDailySettle:create']"
        >生成结算记录
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="offlineDailySettleList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" v-if="false"/>
      <el-table-column label="主键id" align="center" prop="id" v-if="false"/>
      <el-table-column label="日结单号" align="center" prop="settleSn"/>
      <el-table-column label="日结时间" align="center" prop="settleTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.settleTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="销售点名称" align="center" prop="saleLocation"/>
      <el-table-column :label="`交易总金额（${getCurrency()}）`" align="center" prop="tradeAmountTotalHkd"/>
      <el-table-column :label="`日结实收金额（${getCurrency()}）`" align="center" prop="dailyActualSettleAmountHkd"/>
      <el-table-column label="日结实收金额（MOP）" align="center" prop="dailyActualSettleAmountMop" v-if="getCurrency().trim()!='CNY' && getCurrency().trim()!=='SGD'"/>
      <el-table-column :label="`月结应收（${getCurrency()}）`" align="center" prop="monthlyActualSettleAmountHkd"/>
      <el-table-column label="转账凭证" align="center" prop="voucherPic" width="100px">
        <template slot-scope="scope">
          <span v-if="scope.row.voucherPic">
            <el-image :src="getFilePath(scope.row.voucherPic)" :preview-src-list="[getFilePath(scope.row.voucherPic)]">
              <div slot="error" class="image-slot">
                <img style="height: 80px;width: 80px" :src="defaultImageUrl">
              </div>
            </el-image>

          </span>

        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          {{ scope.row.status | formatOfflineDailySettleStatus }}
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
            v-hasPermi="['shop:offlineDailySettle:check']"
          >审批
          </el-button>
          <el-button
            v-if="scope.row.status === 1"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleOpenDetail(scope.row, 'confirmPay')"
            v-hasPermi="['shop:offlineDailySettle:confirmPay']"
          >确认收款
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleOpenDetail(scope.row, 'view')"
            v-hasPermi="['shop:offlineDailySettle:view']"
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

    <el-dialog :title="title" :visible.sync="detailOpen" append-to-body width="95%">
      <offline-daily-settle-detail
        :key="timer"
        :is-check="isCheck"
        :is-confirm-pay="isConfirmPay"
        :settle="currentSettle"
        @finish-check="handleFinishCheck"
        @finish-confirm-pay="handleConfirmPay"
      />
    </el-dialog>

  </div>
</template>

<script>
import {
  listOfflineDailySettle,
  getOfflineDailySettle,
  delOfflineDailySettle,
  addOfflineDailySettle,
  updateOfflineDailySettle,
  exportOfflineDailySettle,
  createRecord
} from '@/api/shop/offlineDailySettle'
import OfflineDailySettleDetail from '@/views/shop/offlineDailySettle/details'
import { OfflineDailySettleStatusEnum } from '@/enums/shop/OfflineDailySettleEnum'
import defaultIcon from '@/assets/default_images/load_failure.jpg'

export default {
  name: 'OfflineDailySettle',
  components: { OfflineDailySettleDetail },
  data() {
    return {
      OfflineDailySettleStatusEnum: OfflineDailySettleStatusEnum,
      isCheck: false,
      isConfirmPay: false,
      currentSettle: null,
      timer: new Date().getTime(),
      detailOpen: false,
      settleDateRange: [],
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
      // 线下销售及到店付款日结表格数据
      offlineDailySettleList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        settleSn: null,
        tradeAmountTotal: null,
        dailyActualSettleAmountHkd: null,
        dailyActualSettleAmountMop: null,
        monthlyActualSettleAmount: null,
        status: null,
        settleTime: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        status: [
          { required: true, message: '状态不能为空', trigger: 'blur' }
        ]
      },
      defaultImageUrl: defaultIcon,
    }
  },
  created() {
    this.getList()
  },
  filters: {
    formatOfflineDailySettleStatus(code) {
      for (const o of OfflineDailySettleStatusEnum) {
        if (code === o.code) {
          return o.name
        }
      }
    }
  },
  methods: {
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },
    /** 查询线下销售及到店付款日结列表 */
    getList() {
      this.loading = true
      listOfflineDailySettle(this.addDateRange(this.queryParams, this.settleDateRange)).then(response => {
        console.log(response.rows)
        console.log(response.rows.length)
        for(var i=0;i<response.rows.length;i++) {

          for(var j=0;j<response.rows[i].payTypeModelList.length;j++) {
            console.log('currency:' + response.rows[i].payTypeModelList[j].currency)
          }
        }

        this.offlineDailySettleList = response.rows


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
        tradeAmountTotal: null,
        dailyActualSettleAmountHkd: null,
        dailyActualSettleAmountMop: null,
        monthlyActualSettleAmount: null,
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
      this.settleDateRange = []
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
      this.title = '添加线下销售及到店付款日结'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getOfflineDailySettle(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改线下销售及到店付款日结'
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateOfflineDailySettle(this.form).then(response => {
              this.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            addOfflineDailySettle(this.form).then(response => {
              this.msgSuccess('新增成功')
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    handleOpenDetail(row, type) {
      if (type === 'check') {
        this.title = '审批【日结单号：' + row.settleSn + '】'
        this.isCheck = true
        this.isConfirmPay = false
      } else if (type === 'view') {
        this.title = '查看【日结单号：' + row.settleSn + '】'
        this.isCheck = false
        this.isConfirmPay = false
      } else {
        this.title = '确认收款【日结单号：' + row.settleSn + '】'
        this.isCheck = false
        this.isConfirmPay = true
      }
      this.detailOpen = true
      this.currentSettle = row
      this.timer = new Date().getTime()
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$confirm('是否确认删除线下销售及到店付款日结编号为"' + ids + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delOfflineDailySettle(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    addDateRange(params, settleDateRange) {
      let search = params
      search.settleTimeBegin = null
      search.settleTimeEnd = null
      if (settleDateRange != null && settleDateRange.length > 0) {
        search.settleTimeBegin = settleDateRange[0]
        search.settleTimeEnd = settleDateRange[1]
      }
      return search
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams
      this.$confirm('是否确认导出【线下销售及到店付款日结】数据项', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportOfflineDailySettle(queryParams)
      }).then(response => {
        this.download(response.msg)
      })
    },
    handleCreate() {
      this.$confirm('是否确认生成当天结算记录?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        createRecord().then(response => {
          this.getList()
          this.msgSuccess('生成成功')
        })
      })
    },
    handleFinishCheck(response) {
      if (response) {
        this.detailOpen = false
        this.msgSuccess('审批成功')
        this.getList()
      }
    },
    handleConfirmPay(response) {
      if (response) {
        this.detailOpen = false
        this.msgSuccess('确认收款成功')
        this.getList()
      }
    },
    getFilePath(data){
      return data?process.env.VUE_APP_BASE_API + data:null;
    },
  }
}
</script>

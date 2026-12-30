<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="订单编号" prop="orderSn">
        <el-input
          v-model="queryParams.orderSn"
          placeholder="请输入订单编号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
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
          v-if="isCheck"
          type="success"
          size="mini"
          @click="handleCheck(1)"
        >审批通过
        </el-button>
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['shop:monthlySettle:view']"
        >导出
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="settleList">
      <el-table-column label="主键id" align="center" prop="id" v-if="false"/>
      <el-table-column label="月结单号" align="center" prop="settleSn"/>
      <el-table-column :label="`线下交易总金额（${getCurrency()}）`" align="center" prop="offlineTradeAmountTotal"/>
      <el-table-column :label="`线下月结实收金额（${getCurrency()}）`" align="center" prop="offlineMonthlyActualAmount"/>
      <el-table-column :label="`线下月结应收金额（${getCurrency()}）`" align="center" prop="offlineMonthlyReceiveAmount"/>
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          <span>{{ scope.row.status | formatMonthlySettleStatus }}</span>
        </template>
      </el-table-column>
      <el-table-column label="月结时间" align="center" width="180">
        <template slot-scope="scope">
          <span>
            {{
              parseTime(scope.row.settleBeginTime, '{y}-{m}-{d}') + ' ~ ' + parseTime(getYesterday(scope.row.settleEndTime), '{y}-{m}-{d}')
            }}
          </span>
        </template>
      </el-table-column>
    </el-table>

    <el-table v-loading="loading" :data="settle.monthlySettlePayTypeModelList">
      <el-table-column label="线上交易 / 线上退款" align="center" prop="type">
        <template slot-scope="scope">
          <span>{{ scope.row.type === 'TRADE' ? '线上交易' : '线上退款' }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="`总金额（${getCurrency()}）`" align="center" prop="onlineAmountTotal"/>
      <el-table-column :label="`银联UPOP（${getCurrency()}）`" align="center" prop="__REDACTED_BRAND__" v-if="getCurrency().trim() !== 'SGD'"/>
      <el-table-column :label="`银行汇款（${getCurrency()}）`" align="center" prop="bank"/>
      <el-table-column :label="`微信（${getCurrency()}）`" align="center" prop="wechat" v-if="getCurrency().trim()=='CNY'"/>
      <el-table-column :label="`支票（${getCurrency()}）`" align="center" prop="cheque" v-if="getCurrency().trim()!='CNY'"/>
    </el-table>

    <br>

    <el-table v-loading="loading" :data="monthlySettleDetailList">
      <el-table-column label="主键id" align="center" prop="id" v-if="false"/>
      <el-table-column label="订单编号" align="center" prop="orderSn" width="155">
        <template slot-scope="scope">
          <span :style="scope.row.isMonthly === 1 ? 'color: red' : ''">{{ scope.row.orderSn }}</span>
        </template>
      </el-table-column>
      <el-table-column label="订单来源" align="center" prop="sourceType">
        <template slot-scope="scope">
          <span :style="scope.row.isMonthly === 1 ? 'color: red' : ''">{{ scope.row.sourceType | formatOrderSourceType }}</span>
        </template>
      </el-table-column>
      <el-table-column label="支付方式" align="center" prop="payType">
        <template slot-scope="scope">
          <span :style="scope.row.isMonthly === 1 ? 'color: red' : ''">{{ scope.row.payType | formatOrderPayType }}</span>
        </template>
      </el-table-column>
      <el-table-column label="订单状态" align="center" prop="orderStatus">
        <template slot-scope="scope">
          <span :style="scope.row.isMonthly === 1 ? 'color: red' : ''">{{ scope.row.orderStatus | formatOrderStatus }}</span>
        </template>
      </el-table-column>
      <el-table-column label="商品总额" align="center" prop="productPriceTotal">
        <template slot-scope="scope">
          <span :style="scope.row.isMonthly === 1 ? 'color: red' : ''">{{ scope.row.productPriceTotal }}</span>
        </template>
      </el-table-column>
      <el-table-column label="会员折扣" align="center" prop="memberDiscountRate">
        <template slot-scope="scope">
          <span :style="scope.row.isMonthly === 1 ? 'color: red' : ''">{{ scope.row.memberDiscountRate }}</span>
        </template>
      </el-table-column>
      <el-table-column label="优惠券抵扣金额" align="center" prop="couponAmount" width="120">
        <template slot-scope="scope">
          <span :style="scope.row.isMonthly === 1 ? 'color: red' : ''">{{ scope.row.couponAmount }}</span>
        </template>
      </el-table-column>
      <el-table-column label="积分抵扣金额" align="center" prop="integrationAmount">
        <template slot-scope="scope">
          <span :style="scope.row.isMonthly === 1 ? 'color: red' : ''">{{ scope.row.integrationAmount }}</span>
        </template>
      </el-table-column>
      <el-table-column label="实收金额" align="center" prop="payAmount">
      <template slot-scope="scope">
        <span :style="scope.row.isMonthly === 1 ? 'color: red' : ''">{{ scope.row.payAmount }}</span>
      </template>
      </el-table-column>
      <el-table-column label="退款金额" align="center" prop="returnAmount">
        <template slot-scope="scope">
          <span :style="scope.row.isMonthly === 1 ? 'color: red' : ''">{{ scope.row.returnAmount }}</span>
        </template>
      </el-table-column>
      <el-table-column label="利润" align="center" prop="profit">
        <template slot-scope="scope">
          <span :style="scope.row.isMonthly === 1 ? 'color: red' : ''">{{ scope.row.profit }}</span>
        </template>
      </el-table-column>
      <el-table-column label="订单时间" align="center" prop="orderCreateTime" width="180">
        <template slot-scope="scope">
          <span :style="scope.row.isMonthly === 1 ? 'color: red' : ''">{{ parseTime(scope.row.orderCreateTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="会员手机号码" align="center" prop="memberPhone">
        <template slot-scope="scope">
          <span :style="scope.row.isMonthly === 1 ? 'color: red' : ''">{{ scope.row.memberPhone }}</span>
        </template>
      </el-table-column>
      <el-table-column label="会员账号" align="center" prop="memberUsername">
        <template slot-scope="scope">
          <span :style="scope.row.isMonthly === 1 ? 'color: red' : ''">{{ scope.row.memberUsername == null?"非会员":scope.row.memberUsername }}</span>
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

  </div>
</template>

<script>
import {
  listMonthlySettleDetail,
  getMonthlySettleDetail,
  delMonthlySettleDetail,
  addMonthlySettleDetail,
  updateMonthlySettleDetail,
  exportMonthlySettleDetail
} from '@/api/shop/monthlySettleDetail'
import { MonthlySettleStatusEnum } from '@/enums/shop/monthlySettleEnum'
import { monthlySettleCheck } from '@/api/shop/monthlySettle'
import { OrderStatusEnum, PayTypeEnum, SourceType } from '@/enums/shop/orderEnum'

export default {
  name: 'MonthlySettleDetail',
  props: {
    settle: Object,
    isCheck: Boolean
  },
  components: {},
  data() {
    return {
      settleList: [],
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
      // 商城月结详情表格数据
      monthlySettleDetailList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {}
    }
  },
  created() {
    this.initSettleList()
    this.initPayTypeModelList()
    this.getList()
  },
  filters: {
    formatOrderStatus(code) {
      for (const o of OrderStatusEnum) {
        if (code === o.code) {
          return o.name
        }
      }
    },
    formatMonthlySettleStatus(code) {
      for (const o of MonthlySettleStatusEnum) {
        if (o.code === code) {
          return o.name
        }
      }
    },
    formatOrderPayType(code) {
      for (const o of PayTypeEnum) {
        if (code === o.code) {
          return o.name
        }
      }
    },
    formatOrderSourceType(code) {
      for (const o of SourceType) {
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
    initPayTypeModelList() {
      console.log(this.settle.monthlySettlePayTypeModelList);
      for (const o of this.settle.monthlySettlePayTypeModelList) {
        if (o.type === 'TRADE') {
          o.onlineAmountTotal = this.settle.onlineTradeAmountTotal
        } else if (o.type === 'REFUND') {
          o.onlineAmountTotal = this.settle.onlineRefundAmountTotal
        }
      }
    },
    initSettleList() {
      this.settleList.push(this.settle)
    },
    /** 查询商城月结详情列表 */
    getList() {
      this.loading = true
      this.queryParams.monthlySettleId = this.settle.id
      listMonthlySettleDetail(this.queryParams).then(response => {
        this.monthlySettleDetailList = response.rows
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
        monthlySettleId: null,
        orderSn: null,
        sourceType: null,
        payType: null,
        orderStatus: 0,
        productPriceTotal: null,
        memberDiscountRate: null,
        couponAmount: null,
        integrationAmount: null,
        payAmount: null,
        returnAmount: null,
        profit: null,
        orderCreateTime: null,
        memberId: null,
        memberPhone: null,
        memberUsername: null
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
      this.title = '添加商城月结详情'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getMonthlySettleDetail(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改商城月结详情'
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateMonthlySettleDetail(this.form).then(response => {
              this.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            addMonthlySettleDetail(this.form).then(response => {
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
      this.$confirm('是否确认删除商城月结详情编号为"' + ids + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delMonthlySettleDetail(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams
      this.$confirm('是否确认导出【商城月结】报表', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportMonthlySettleDetail(queryParams)
      }).then(response => {
        this.download(response.msg)
      })
    },
    handleCheck(status) {
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })

      // status 状态：0->待审批；1->待审批；；
      const params = {
        id: this.settle.id,
        status: status
      }
      monthlySettleCheck(params).then(response => {
        if (response.code === 200) {
          this.$emit('finish-check', true)
        }
      }).then(response => {
        loading.close()
        this.download(response.msg)
      }).catch(() => {
        loading.close()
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
    }
  }
}
</script>

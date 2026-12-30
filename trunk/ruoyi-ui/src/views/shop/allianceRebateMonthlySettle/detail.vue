<template>
  <div class="app-container">
    <el-row :gutter="10" class="mb8">
      <!--      <div v-if="isApprove">-->
      <!--        <el-col :span="1.5">-->
      <!--          <el-button-->
      <!--            type="success"-->
      <!--            size="mini"-->
      <!--            @click="handleApprove(1)"-->
      <!--            v-hasPermi="['shop:rebateMonthlySettle:approve']"-->
      <!--          >审批通过-->
      <!--          </el-button>-->
      <!--          <el-button-->
      <!--            type="danger"-->
      <!--            size="mini"-->
      <!--            @click="handleApprove(2)"-->
      <!--            v-hasPermi="['shop:rebateMonthlySettle:approve']"-->
      <!--          >审批拒绝-->
      <!--          </el-button>-->
      <!--        </el-col>-->
      <!--      </div>-->
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport()"
          v-hasPermi="['shop:rebateMonthlySettleTotal:export']"
        >导出
        </el-button>
      </el-col>
    </el-row>
    <el-table v-loading="loading" :data="settleList">
      <el-table-column type="selection" width="55" align="center" v-if="false"/>
      <el-table-column label="主键id" align="center" prop="id" v-if="false"/>
      <el-table-column label="结算单编号" align="center" prop="settleSn" width="180"/>
      <el-table-column label="加盟商类型" align="center" prop="franchiseeType">
        <template slot-scope="scope">
          {{ scope.row.franchiseeType | formatFranchiseeType }}
        </template>
      </el-table-column>
      <el-table-column label="加盟商" align="center" prop="franchiseeName" width="250"/>
      <el-table-column label="订单总金额" align="center" prop="amountTotal" width="100"/>
      <el-table-column label="基本分润比例" align="center" prop="baseProfitPercent" width="100">
        <template slot-scope="scope">
          {{ scope.row.baseProfitPercent + '%' }}
        </template>
      </el-table-column>
      <el-table-column label="超额分润比例" align="center" prop="superProfitPercent" width="100">
        <template slot-scope="scope">
          {{ scope.row.superProfitPercent + '%' }}
        </template>
      </el-table-column>
      <el-table-column label="结算金额" align="center" prop="settleAmountTotal" width="100"/>
      <el-table-column label="所属区域" align="center" prop="location"/>
      <!--      <el-table-column label="银行名称" align="center" prop="bankName"/>-->
      <!--      <el-table-column label="银行账户" align="center" prop="bankAccountNo"/>-->
    </el-table>
    <!-- 详情 list -->
    <el-table v-loading="loading" :data="rebateMonthlySettleDetailList">
      <el-table-column label="订单编号" align="center" prop="orderSn" width="160"/>
      <el-table-column label="订单来源" align="center" prop="sourceType">
        <template slot-scope="scope">
          {{ scope.row.sourceType | formatOrderSourceType }}
        </template>
      </el-table-column>
      <el-table-column label="支付方式" align="center" prop="payType">
        <template slot-scope="scope">
          {{ scope.row.payType | formatOrderPayType }}
        </template>
      </el-table-column>
      <el-table-column label="订单状态" align="center" prop="status">
        <template slot-scope="scope">
          {{ scope.row.status | formatOrderStatus }}
        </template>
      </el-table-column>
      <el-table-column label="商品总额" align="center" prop="totalAmount"/>
      <el-table-column label="会员折扣" align="center" prop="discountRate"/>
      <el-table-column label="优惠券金额" align="center" prop="couponAmount"/>
      <el-table-column label="积分抵扣" align="center" prop="integrationAmount"/>
      <el-table-column label="实收金额" align="center" prop="payAmount"/>
      <el-table-column label="是否退款" align="center">
        <template slot-scope="scope">
          {{ scope.row.refundType | formatRefundType }}
        </template>
      </el-table-column>
      <el-table-column label="退款金额" align="center" prop="returnAmount"/>
      <el-table-column label="订单时间" align="center" prop="createTime" width="150"/>
    </el-table>
    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

  </div>
</template>

<script>
import {
  exportRebateMonthlySettle, exportRebateMonthlySettleDetailList,
  getRebateMonthlySettleDetailList,
  rebateMonthlySettleApprove
} from '@/api/shop/rebateMonthlySettle'
import { AllianceRebateMonthlySettleStatus } from '@/enums/shop/allianceMonthlySettleEnum'
import { OrderStatusEnum, PayTypeEnum, SourceType } from '@/enums/shop/orderEnum'
import { FranchiseeType } from '@/enums/shop/franchiseeEnum'

export default {
  name: 'AllianceRebateMonthlySettleDetail',
  components: {},
  props: {
    settleObject: Object,
    isApprove: Boolean
  },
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
      settleList: [],
      // 加盟商月结表格数据
      rebateMonthlySettleDetailList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      AllianceRebateMonthlySettleStatus: AllianceRebateMonthlySettleStatus,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        settleId: null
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
  filters: {
    formatRefundType(code) {
      if (code) {
        return '是'
      } else {
        return '否'
      }
    },
    formatOrderStatus(code) {
      for (const o of OrderStatusEnum) {
        if (code === o.code) {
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
    },
    formatFranchiseeType(code) {
      for (const o of FranchiseeType) {
        if (o.code === code) {
          return o.name
        }
      }
    }
  },
  created() {
    this.initSettleList()
    this.getList()
  },
  methods: {
    initSettleList() {
      this.settleList = []
      this.settleList.push(this.settleObject)
    },
    /** 查询加盟商月结列表 */
    getList() {
      this.loading = true
      this.queryParams.settleId = Number(this.settleObject.id)
      getRebateMonthlySettleDetailList(this.queryParams).then(response => {
        this.rebateMonthlySettleDetailList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams
      this.$confirm('是否确认导出【加盟商月结明细】报表', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportRebateMonthlySettleDetailList(queryParams)
      }).then(response => {
        this.download(response.msg)
      })
    },
    handleApprove(status) {
      const data = {
        id: Number(this.settleObject.id),
        status: status
      }
      rebateMonthlySettleApprove(data).then(response => {
        if (response.code === 200) {
          this.$emit('finish-approve', true)
        }
      })
    }
  }
}
</script>

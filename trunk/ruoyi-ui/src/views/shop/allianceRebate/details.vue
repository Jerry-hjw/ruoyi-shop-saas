<template>
  <div class="app-container">
    <el-row>
      <el-col :span="24" class="card-box">
        <el-card>
          <div slot="header">
            <span>Rebate详情</span>
          </div>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <table cellspacing="0" style="width: 100%;">
              <tr v-if="false">
                <td>
                  <div class="cell">分润比例【超级】:</div>
                </td>
                <td>
                  <div class="cell">{{ rebateData.id }}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">单月销售金额【从】:</div>
                </td>
                <td>
                  <div class="cell">{{ rebateData.saleAmountFrom }}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">单月销售金额【到】:</div>
                </td>
                <td>
                  <div class="cell">{{ rebateData.saleAmountTo }}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">分润比例【基本】:</div>
                </td>
                <td>
                  <div class="cell">{{ rebateData.baseProfitPercent }}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">分润比例【超级】:</div>
                </td>
                <td>
                  <div class="cell">{{ rebateData.superProfitPercent }}</div>
                </td>
              </tr>
            </table>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>


<script>
import { getRebateDetailsData } from '@/api/shop/allianceRebate'

export default {
  name: 'RebateDetails',
  data() {
    return {
      rebateData: {}
    }
  },

  created() {
    var id = this.$route.params.id
    this.openLoading()
    this.getList(id)
  },
  methods: {
    /** 查询服务器信息 */
    getList(id) {
      getRebateDetailsData(id).then(response => {
        this.rebateData = response.data
        this.loading.close()
      })
    },
    // 打开加载层
    openLoading() {
      this.loading = this.$loading({
        lock: true,
        text: '拼命读取中',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
    }
  }
}
</script>

<template>
  <div class="app-container">
    <el-row>
      <el-col :span="24" class="card-box">
        <el-card>
          <div slot="header">
            <span>Disassemble详情</span>
          </div>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <table cellspacing="0" style="width: 100%;">
              <tr v-if="false">
                <td>
                  <div class="cell">仓库ID:</div>
                </td>
                <td>
                  <div class="cell">{{ disassembleData.id }}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">复合商品ID:</div>
                </td>
                <td>
                  <div class="cell">{{ disassembleData.compositeProductId }}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">單位ID:</div>
                </td>
                <td>
                  <div class="cell">{{ disassembleData.uintId }}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">操作人ID:</div>
                </td>
                <td>
                  <div class="cell">{{ disassembleData.operatorId }}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">单位成本:</div>
                </td>
                <td>
                  <div class="cell">{{ disassembleData.unitCost }}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">审核状态:</div>
                </td>
                <td>
                  <div class="cell">{{ disassembleData.status }}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">仓库ID:</div>
                </td>
                <td>
                  <div class="cell">{{ disassembleData.warehouseId }}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">仓库ID:</div>
                </td>
                <td>
                  <div class="cell">{{ disassembleData.compositeWarehouseProductId }}</div>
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
import { getDisassembleDetailsData } from '@/api/erp/disassemble'

export default {
  name: 'DisassembleDetails',
  data() {
    return {
      disassembleData: {}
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
      getDisassembleDetailsData(id).then(response => {
        this.disassembleData = response.data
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

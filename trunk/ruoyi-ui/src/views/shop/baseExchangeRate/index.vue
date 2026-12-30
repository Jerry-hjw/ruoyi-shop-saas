<template>
  <div class="app-container">
    <el-button type="cyan" icon="el-icon-search" size="mini" @click="getList">刷新</el-button>
    <el-table v-loading="loading" :data="baseExchangeRateList">
      <el-table-column label="编号" align="center" prop="id" width="80"/>
      <el-table-column label="目标币种" align="center" prop="targetCurrency"/>
      <el-table-column label="基础币种" align="center" prop="sourceCurrency"/>
      <el-table-column label="汇率" align="center" prop="exchangeRate" :formatter="rateFormat" />
      <el-table-column label="更新时间" align="center" prop="updateTime">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.updateTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
import { getList } from "@/api/shop/baseExchangeRate";
import { toFixeds } from "@/utils/amount"
export default {
  name: "BaseExchangeRateIndex",
  components: {
  },
  data() {
    return {
      loading: true,
      baseExchangeRateList: [],
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询【请填写功能名称】列表 */
    getList() {
      this.loading = true;
      getList().then(response => {
        this.baseExchangeRateList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    rateFormat(row,column) {
      return this.toFixeds(row[column.property], 6)
    },
    // 强制保留几位小数，不足补0 (如果直接用toFixed方法无效)
    toFixeds(val, pre) {
      return toFixeds(val, 6)
    },
  }
};
</script>

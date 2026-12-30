<template>
  <div class="app-container">
    <div class="app-container">
    <el-table v-loading="loading" :data="rowList">
      <el-table-column label="仓库" align="center" prop="warehouse"/>
      <el-table-column label="子仓库" align="center" prop="warehouseSubName"/>
      <el-table-column label="数量" align="center" prop="count"/>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />
    </div>
  </div>
</template>

<script>
import { productCountBySubWarehouse } from "@/api/erp/warehouseProducts";

export default {
  name: "CountBySubWarehouse",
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
      // 库存历史（流水）表格数据
      rowList: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
      },
    };
  },
  filters: {

  },
  created() {
    this.getList();

  },
    watch: {

  },
  methods: {
    /** 查询库存历史（流水）列表 */
    getList() {
      this.loading = true;
      productCountBySubWarehouse(this.queryParams).then(response => {
        console.log(response.rows)
        this.rowList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
  }
};
</script>

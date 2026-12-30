<template>
  <div class="app-container" style="height:500px;">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="仓库名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入仓库名称"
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


    <el-table v-loading="loading" :data="warehouseList"
        ref="warehouseTable"
        highlight-current-row
         @current-change="handleCurrentChange"
        max-heigth="300" >
      <el-table-column label="状态" align="center" prop="id" v-if="false"/>
      <el-table-column label="单位名称" align="center" prop="name" />
      <el-table-column label="基础单位" align="center" prop="basicUnit" />
      <el-table-column label="副单位" align="center" prop="otherUnit"/>
      <el-table-column label="比例" align="center" prop="ratio"/>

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
import { listUnit } from "@/api/erp/unit";

export default {
  name: "Warehouse",
  components: {
  },
  props: {
      sourseField: {
        type: String,
        default: null
      }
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
      // 仓库表格数据
      warehouseList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 地区字典
      areaOptions: [],
      // 仓库类型：0->国内仓；1->保税仓；2->海外仓字典
      typeOptions: [],
      // 状态：0->停用；1->有效字典
      statusOptions: [],
      // 创建时间字典
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: null,
        areaId: null,
        type: null,
        status: null,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
      }
    };
  },
  created() {
    this.getList();

    this.getDicts("sys_warehouse_type").then(response => {
      this.typeOptions = response.data;
    });
    this.getDicts("sys_warehouse_status").then(response => {
      this.statusOptions = response.data;
    });

  },
  methods: {
    /** 查询仓库列表 */
    getList() {
      this.loading = true;
      listUnit(this.queryParams).then(response => {
        this.warehouseList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 创建时间字典翻译
    idFormat(row, column) {
      return row.id;
    },
    // 地区format
    areaFormat(row, column) {
      var keyArr = Object.keys(this.areaOptions);
      var valueArr = Object.values(this.areaOptions);
      var areaLen = keyArr.length;
      for (var i = 0; i < areaLen; i ++) {
        if (keyArr[i] == row.areaId) {
          return valueArr[i];
        }
      }
      return '';
    },
    // 仓库类型：0->国内仓；1->保税仓；2->海外仓字典翻译
    typeFormat(row, column) {
      return this.selectDictLabel(this.typeOptions, row.type);
    },
    // 状态：0->停用；1->有效字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    // 创建时间字典翻译
    createTimeFormat(row, column) {
      return row.createTime;
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        name: null,
        areaId: null,
        remark: null,
        type: null,
        status: 0,
        createTime: null
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    handleRowSelect(row){

    },
    setCurrent(row) {
      this.$refs.warehouseTable.setCurrentRow(row);
    },
    handleCurrentChange(row) {
      //this.currentRow = row;
      this.$emit("setUntil", row);

    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    }
  }
};
</script>

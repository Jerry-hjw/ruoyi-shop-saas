<template>
  <div class="app-container">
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

    <div class="app-container">
    <el-table v-loading="loading" :data="warehouseList"
        ref="warehouseTable"
        highlight-current-row
         @row-click="handleCurrentChange"
        max-heigth="300" >
      <el-table-column label="状态" align="center" prop="id" v-if="false"/>
      <el-table-column label="名称" align="center" prop="name" />
      <el-table-column label="类型" align="center" prop="type" :formatter="typeFormat" width="90px"  />
      <el-table-column label="地址" align="center" prop="address" />
      <el-table-column label="联系人" align="center" prop="contactsName" />
      <el-table-column label="联系电话" align="center" prop="contactsTel" width="120px" />
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat" width="80px" />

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
import { listWarehouse,  getProvinceList } from "@/api/erp/warehouse";

export default {
  name: "Warehouse",
  components: {
  },
  props: ['logo'],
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
      
      // 仓库类型：0->国内仓；1->保税仓；2->海外仓字典
      typeOptions: [],
      // 状态：0->停用；1->有效字典
      statusOptions: [],
      // 创建时间字典
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: null,
        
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
  watch: {
    logo(val, newval) {
      console.log('watch logo  ' + logo);
      this.getList();
     
    }
  },
  created() {
   
  },
  mounted(){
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
      if (this.logo != null && this.logo != undefined) {
         this.queryParams.status = this.logo.status;
      }
     
      listWarehouse(this.queryParams).then(response => {
        this.warehouseList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },

    // 创建时间字典翻译
    idFormat(row, column) {
      return row.id;
    },

    // 仓库类型：0->国内仓；1->保税仓；2->海外仓 字典翻译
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
      this.$emit("setWarehouse", row);

    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    }
  }
};
</script>

<template>
  <div class="app-container" style="height:100%;">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="商品编号" prop="productId">
        <el-input
          v-model="queryParams.productId"
          placeholder="请输入商品编号"
          clearable
          onkeyup="this.value=this.value.replace(/[^\d]/g,'');"
          size="small"
         >
        </el-input>
      </el-form-item>
      <el-form-item label="商品名称" prop="productName">
        <el-input
          v-model="queryParams.productName"
          placeholder="请输入商品名称"
          clearable
          size="small"
         >

        </el-input>
      </el-form-item>
      <el-form-item label="规格" prop="productSkuName">
        <el-input
          v-model="queryParams.productSkuName"
          placeholder="请输入规格"

          size="small"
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
                @current-change="handleCurrentChange">
        <el-table-column label="id" align="center" prop="id" v-if="false"/>
        <el-table-column label="仓库" align="center" prop="warehouseId" :formatter="warehouseFormat" />
        <el-table-column label="子仓库" align="center" prop="warehouseSubName" />
        <el-table-column label="商品编号" align="center" prop="productId"  />
        <el-table-column label="商品" align="center" prop="productId" :formatter="productFormat" />
        <el-table-column label="规格" align="center" prop="skuStockId" :formatter="skuStockFormat" />
        <el-table-column label="库存数" align="center" prop="stockQuantity"  />
        <el-table-column label="冻结数" align="center" prop="lockQuantity"  />
        <el-table-column label="上次盘点数" align="center" prop="lockQuantity" v-if="false"  />
        <el-table-column label="单位" align="center" prop="lockQuantity" :formatter="unitFormat" />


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
import { listInventory } from "@/api/erp/inventory";
import { listInventory as listSubInventor } from "@/api/erp/warehouseSubInventory";

//import { listInventory } from "@/api/erp/warehouseSubInventory";
import eventBus from "../../../api/erp/eventBus";



export default {
  name: "Warehouse",
  props: ['logo'],
  data() {
    return {
      //商品名称
      productName:'',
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
        productId: null,
        warehouseId: null,
        warehouseSubId: null,
        skuStockId: null,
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
  watch: {
    logo(val, newval) {
      //监听传输过来的值
      this.getList();
    }
  },
  methods: {
    /** 查询仓库列表 */
    getList() {
      this.queryParams.warehouseId = this.logo.warehouseId
      this.queryParams.warehouseSubId = this.logo.warehouseSubId
      this.loading = true;
      console.log('this.queryParams',this.queryParams)
      listSubInventor(this.queryParams).then(response => {
        this.warehouseList = response.rows;
        console.log('warehouseList',this.warehouseList)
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
    //商品字典翻译
    productFormat(row, column){
      return row.productName;
    },
    //规格
    skuStockFormat(row, column){
      let sp = JSON.parse(row.productSku);
      let sku='';
      if (sp) {
        for (let l = 0; l < sp.length; l++) {
          sku = sku + "   " + sp[l].key + ":" + sp[l].value;
        }
      }
      return sku;
    },
    //单位
    unitFormat(row, column){
      return row.unitName
    },
    //添加单位id
    warehouseFormat(row, column){
      return row.warehouseName;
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
      console.log(row)
      //this.currentRow = row;
      this.$emit("setInventory", row);

    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    }
  }
};
</script>

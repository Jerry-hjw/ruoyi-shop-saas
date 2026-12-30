<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
        <el-form-item label="组装单编号" prop="id" label-width="90">
          <el-input
            v-model="queryParams.id"
            placeholder="请输入组装单编号"
            clearable
            size="small"
            onkeyup="this.value=this.value.replace(/[^\d]/g,'');"
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>
        <el-form-item label="创建时间" prop="indateRange">
          <el-date-picker
            v-model="indateRange"
            size="small"
            style="width: 240px"
            value-format="yyyy-MM-dd"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          />
        </el-form-item>

      <el-form-item label="审核状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择审核状态" clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['erp:constitute:add']"
        >新建组装单</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          v-if="false"
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['erp:constitute:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          v-if="false"
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['erp:constitute:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          v-if="false"
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['erp:constitute:export']"
        >导出</el-button>
      </el-col>
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="constituteList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" v-if="false" />
      <el-table-column label="组装单编号" align="center" prop="id" width="90" />
      <el-table-column label="仓库类型" align="center" prop="warehouseType" :formatter="warehouseTypeFormat" width="90" />
      <el-table-column label="仓库编号" align="center" prop="warehouseId" width="90" />
      <el-table-column label="仓库" align="center" prop="warehouseName" width="100" />
      <el-table-column label="子仓库" align="center" prop="warehouseSubName" width="100" />
      <el-table-column label="组合商品编号" align="center" prop="combineId" width="100" />
      <el-table-column label="组合商品" align="center" prop="productName"  />
      <el-table-column label="组合数量" align="center" prop="constituteQty" width="90" />
<!--      <el-table-column label="商品总数" align="center" prop="constituteQty" />-->
      <el-table-column label="单位" align="center"  prop="unitName" width="80" />
      <el-table-column label="创建时间" align="center" prop="constituteTime" width="150">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.constituteTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="创建人" align="center" prop="createName" width="80"  />
      <el-table-column label="单位成本" align="center" prop="unitCost" width="80"  />
      <el-table-column label="审核状态" align="center" prop="status"  :formatter="statusFormat" width="80"  />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="150">
        <template slot-scope="scope">
          <el-button
            v-if="scope.row.status === 0"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['erp:constitute:edit']"
          >修改</el-button>
          <el-button
            v-if="scope.row.status === 0"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleApproval(scope.row)"
            v-hasPermi="['erp:constitute:approve']"
          >审批</el-button>
          <el-button
            v-if="scope.row.status === 1 || scope.row.status === 2"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleApproval(scope.row)"
            v-hasPermi="['erp:constitute:list']"
          >查看</el-button>
          <el-button
            v-if="scope.row.status === 0"
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['erp:constitute:remove']"
          >删除</el-button>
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
    <!--  新增选择仓库弹窗-->
    <el-dialog title="选择仓库" :visible.sync="warehouseQueryVisible" append-to-body width="500px">
      <warehouse-dialog @setWarehouse="setWarehouse" :logo="constitute" v-bind:z-index="1"
                             ref="warehouseSelect"
      ></warehouse-dialog>
    </el-dialog>

  </div>
</template>

<script>
import { listConstitute, getConstitute, delConstitute, addConstitute, updateConstitute, exportConstitute } from "@/api/erp/constitute";
import warehouseSelect from '@/views/erp/components/warehouseComponent.vue'

export default {
  name: "Constitute",
  components: {
    'warehouse-dialog': warehouseSelect,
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
      constituteParams:{
        type:'',
        warehouseId:'',
        warehouseSubId:'',
        warehouseType:'',
        warehouseName:'',
        combineId:'',
        productName:'',
        constituteQty:'',
        uintId:'',
        unitName:'',
        unitCost:''
      },
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 【请填写功能名称】表格数据
      constituteList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      // open: false,
      // 审核状态字典
      idOptions: [],
      // 类型：0->组装；1->拆装字典
      typeOptions: [],
      indateRange:[],
      // 组合商品ID字典
      combineIdOptions: [],
      // 組合數量字典
      constituteQtyOptions: [],
      // 單位ID字典
      uintIdOptions: [],
      // 操作時間字典
      constituteTimeOptions: [],
      // 操作人字典
      createOptOptions: [],
      // 单位成本字典
      unitCostOptions: [],
      //显示仓库弹框
      warehouseQueryVisible: false,
      // 审核状态字典
      statusOptions: [
        {
          dictValue:0,
          dictLabel:'已创建'
        },
        {
          dictValue:1,
          dictLabel:'已审批'
        },
        {
          dictValue:2,
          dictLabel:'已拒绝'
        }
      ],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        type: 1,
        combineId: null,
        constituteQty: null,
        uintId: null,
        constituteTime: null,
        createOpt: null,
        unitCost: null,
        status: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        type: [
          { required: true, message: "类型：0->组装；1->拆装不能为空", trigger: "change" }
        ],
      },
      constitute:'constitute'
    };
  },
  activated() {
    if (!this.$route.meta.isUseCache) {
      this.getList();

      this.resetQuery();
    }
  },
  beforeRouteLeave(to, from, next) {
    if (from.name === 'Constitute') {
      from.meta.isUseCache = false;
    }
    next();
  },
  created() {
    // this.getList();
  },

  methods: {
    /** 查询【请填写功能名称】列表 */
    getList() {
      this.loading = true;
      listConstitute(this.addDateRange(this.queryParams,this.indateRange)).then(response => {
        this.constituteList = response.rows;
        console.log('this.constituteList',this.constituteList)
        this.total = response.total;
        this.loading = false;
      });
    },
    // 类型：0->组装；1->拆装字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 类型：0->组装；1->拆装字典翻译
    typeFormat(row, column) {
      return this.selectDictLabel(this.typeOptions, row.type);
    },
    // 组合商品ID字典翻译
    combineIdFormat(row, column) {
      return this.selectDictLabel(this.combineIdOptions, row.combineId);
    },
    //获取仓库信息
    setWarehouse(data) {
      if (data){
        //跳转到组装页面
        console.log('setWarehouse',data)
        this.constituteParams = {};
        this.constituteParams.warehouseId = data.warehouseId
        this.constituteParams.warehouseName = data.warehouseName
        this.constituteParams.warehouseSubId = data.warehouseSubId
        this.constituteParams.warehouseSubName = data.warehouseSubName
        this.constituteParams.warehouseType = data.warehouseType
        this.constituteParams.type = 0;
        this.constituteParams.pageTitle = "创建组装单";
        this.$router.push({
          path: '/erp/constitute/details',
          query: this.constituteParams
        });
      }
      this.warehouseQueryVisible = false
    },
    //仓库类型
    warehouseTypeFormat(row, column){
      if (row.warehouseType === '0'){
        return '保税仓';
      }else if (row.warehouseType === '1'){
        return '国内仓';
      }else if (row.warehouseType === '2'){
        return '海外仓';
      }else{
        return  '';
      }
    },
    // 組合數量字典翻译
    constituteQtyFormat(row, column) {
      return this.selectDictLabel(this.constituteQtyOptions, row.constituteQty);
    },
    // 單位ID字典翻译
    uintIdFormat(row, column) {
      return this.selectDictLabel(this.uintIdOptions, row.uintId);
    },
    // 操作時間字典翻译
    constituteTimeFormat(row, column) {
      return this.selectDictLabel(this.constituteTimeOptions, row.constituteTime);
    },
    // 操作人字典翻译
    createOptFormat(row, column) {
      return this.selectDictLabel(this.createOptOptions, row.createOpt);
    },
    // 单位成本字典翻译
    unitCostFormat(row, column) {
      return this.selectDictLabel(this.unitCostOptions, row.unitCost);
    },
    // 审核状态字典翻译
    statusFormat(row, column) {
      if (row.status === 0){
        return '已创建';
      }else if (row.status === 1){
        return '已审批';
      }else if (row.status === 2){
        return '已拒绝';
      }
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    // 取消按钮
    cancel() {
      // this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        type: null,
        combineId: null,
        constituteQty: null,
        uintId: null,
        constituteTime: null,
        createOpt: null,
        unitCost: null,
        status: 0
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.indateRange=[];
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.warehouseQueryVisible = true
    },

    /*handleAdd() {



      this.reset();

      //跳转到组装页面
      this.constituteParams = {};
      this.constituteParams.type = 0;
      this.constituteParams.pageTitle = "创建组装单";
      this.$router.push({
        path: '/erp/constitute/details',
        query: this.constituteParams
      });
    },*/
    addDateRange(params, dateRange) {
      var search = params;
      search.inBeginTime = "";
      search.inEndTime = "";
      if (null != dateRange && '' != dateRange) {
        search.inBeginTime = dateRange[0];
        search.inEndTime = dateRange[1];
      }
      return search;
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      this.constituteParams.type = 1;
      this.constituteParams.id = row.id;
      this.constituteParams.warehouseId = row.warehouseId;
      this.constituteParams.warehouseName = row.warehouseName;
      this.constituteParams.warehouseSubId = row.warehouseSubId;
      this.constituteParams.warehouseSubName = row.warehouseSubName;
      this.constituteParams.combineId = row.combineId;
      this.constituteParams.productName = row.productName;
      this.constituteParams.constituteQty = row.constituteQty;
      this.constituteParams.uintId = row.uintId;
      this.constituteParams.unitName = row.unitName;
      this.constituteParams.unitCost = row.unitCost;
      this.constituteParams.warehouseType = row.warehouseType;
      this.constituteParams.status = row.status;
      this.constituteParams.pageTitle = "编辑组装单（组装单编号：" + row.id + "）";
      //跳转的详情页
      this.$router.push({
        path: '/erp/constitute/details',
        query: this.constituteParams
      });
    },
    //点击审批
    handleApproval(row){
      this.reset();
      if (row.status === 1 || row.status === 2){
        this.constituteParams.type = 3;//己审批或拒绝
        this.constituteParams.pageTitle = "组装单编号：" + row.id ;
      }else {
        this.constituteParams.type = 2;//编辑状态
        this.constituteParams.pageTitle = "审批组装单（组装单编号：" + row.id + "）";
      }

      this.constituteParams.id = row.id;
      this.constituteParams.status = row.status;
      this.constituteParams.warehouseId = row.warehouseId;
      this.constituteParams.warehouseSubId = row.warehouseSubId;
      this.constituteParams.warehouseName = row.warehouseName;
      this.constituteParams.warehouseSubName = row.warehouseSubName;
      this.constituteParams.combineId = row.combineId;
      this.constituteParams.productName = row.productName;
      this.constituteParams.constituteQty = row.constituteQty;
      this.constituteParams.uintId = row.uintId;
      this.constituteParams.unitName = row.unitName;
      this.constituteParams.unitCost = row.unitCost;
      this.constituteParams.warehouseType = row.warehouseType;


      //跳转的详情页
      this.$router.push({
        path: '/erp/constitute/details',
        query: this.constituteParams
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateConstitute(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addConstitute(this.form).then(response => {
              this.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm('是否确认删除组装单编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delConstitute(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有【请填写功能名称】数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportConstitute(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    }
  }
};
</script>

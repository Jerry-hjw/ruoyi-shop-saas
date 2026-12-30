<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      ref="queryForm"
      :inline="true"
      v-show="showSearch"
      label-width="68px"
    >
      <el-form-item label="单位名称" prop="name" label-width="100px" >
        <el-input
          v-model="queryParams.name"
          placeholder="请输入单位名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="创建时间" prop="createTime" label-width="100px" >
        <el-date-picker
          v-model="createTimeDaterange"
          size="small"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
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
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['erp:unit:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
        v-if="false"
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['erp:unit:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          v-if="false"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['erp:unit:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleOperate"
        >执行</el-button>
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="test1"
        >test1</el-button>
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="test2"
        >test2</el-button>


      </el-col>
      <!-- <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['erp:unit:export']"
        >导出</el-button>
      </el-col> -->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="unitList" @selection-change="handleSelectionChange">
      <!-- <el-table-column type="selection" width="55" align="center" /> -->
      <el-table-column label="状态" align="center" prop="id" v-if="false" />
      <el-table-column label="单位名称" align="center" prop="name" :formatter="nameFormat" />
      <el-table-column label="基础单位" align="center" prop="basicUnit" :formatter="basicUnitFormat" />
      <el-table-column label="副单位" align="center" prop="otherUnit" v-if="false" :formatter="otherUnitFormat" />
      <el-table-column label="创建时间" align="center" prop="createTime" >
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="比例" align="center" prop="ratio" v-if="false" :formatter="ratioFormat" />
      <el-table-column
        label="状态"
        align="center"
        prop="deleteStatus"
        :formatter="deleteStatusFormat"
      />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['erp:unit:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['erp:unit:remove']"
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

    <!-- 添加或修改计量单位对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="单位名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入单位名称" />
        </el-form-item>
        <el-form-item label="基础单位" prop="basicUnit">
          <el-input v-model="form.basicUnit" placeholder="请输入基础单位" />
        </el-form-item>
<!--        <el-form-item label="副单位" prop="otherUnit">
          <el-input v-model="form.otherUnit" placeholder="请输入副单位" />
        </el-form-item>-->
<!--        <el-form-item label="比例" prop="ratio">
          <el-input v-model="form.ratio" placeholder="请输入比例" />
        </el-form-item>-->
        <el-form-item label="状态" prop="deleteStatus">
          <el-radio-group v-model="form.deleteStatus">
            <el-radio
              v-for="dict in deleteStatusOptions"
              :key="dict.dictValue"
              :label="parseInt(dict.dictValue)"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>

        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  listUnit,
  getUnit,
  delUnit,
  addUnit,
  updateUnit,
  exportUnit, doOperate, doTest1, doTest2
} from "@/api/erp/unit";

export default {
  name: "UnitIndex",
  components: {},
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
      // 计量单位表格数据
      unitList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      createTimeDaterange: [],
      // 删除状态：0->未删除；1->已删除字典
      idOptions: [],
      // 单位名称字典
      nameOptions: [],
      // 基础单位字典
      basicUnitOptions: [],
      // 副单位字典
      otherUnitOptions: [],
      // 比例字典
      ratioOptions: [],
      // 删除状态：0->未删除；1->已删除字典
      deleteStatusOptions: [],
      // 创建时间字典
      createTimeOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: null,
        basicUnit: null,
        otherUnit: null,
        ratio: null,
        deleteStatus: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        name :  [{required:true, message: '请输入单位名称', trigger:'blur'},{max:25,message: '不能超过25个字符',trigger:'blur'}],
        basicUnit :  [{required:true, message: '请输入基础单位', trigger:'blur'},{max:25,message: '不能超过25个字符',trigger:'blur'}],
        deleteStatus: [
          {
            required: true,
            message: "请选择状态",
            trigger: "blur"
          }
        ]
      }
    };
  },
  created() {
    this.getDicts("erp_unit_status").then(response => {
      this.deleteStatusOptions = response.data;
    });

    this.getList();

  },
  watch:{
    'form.deleteStatus':function(newValue, oldValue){
      this.form.deleteStatus = newValue;
     }

  },
  methods: {
    /** 查询计量单位列表 */
    getList() {
      this.loading = true;
      var timeRangeObj = {};
      timeRangeObj = this.addDateRange(timeRangeObj, this.createTimeDaterange);
      this.queryParams.createTimeBegin = timeRangeObj.beginTime;
      this.queryParams.createTimeEnd = timeRangeObj.endTime;
      listUnit(this.queryParams).then(response => {
        this.unitList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 删除状态：0->未删除；1->已删除字典翻译
    idFormat(row, column) {
      return row.id;
    },
    // 单位名称字典翻译
    nameFormat(row, column) {
      return row.name;
    },
    // 基础单位字典翻译
    basicUnitFormat(row, column) {
      return row.basicUnit;
    },
    // 副单位字典翻译
    otherUnitFormat(row, column) {
      return row.otherUnit;
    },
    // 比例字典翻译
    ratioFormat(row, column) {
      return row.ratio;
    },
    // 删除状态：0->未删除；1->已删除字典翻译
    deleteStatusFormat(row, column) {
      return this.selectDictLabel(this.deleteStatusOptions, row.deleteStatus);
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
        basicUnit: null,
        otherUnit: null,
        ratio: null,
        deleteStatus: 0,
        createTime: null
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
      this.createTimeDaterange = [];
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;

      this.title = "添加计量单位";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids;

      getUnit(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改计量单位";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateUnit(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addUnit(this.form).then(response => {
              this.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    handleOperate() {
      doOperate().then(response=>{
        console.log('handleOperate',response)
      })
    },
    test1() {
      doTest1().then(response=>{
        console.log('test1',response)
      })
    },

    test2() {
      doTest2().then(response=>{
        console.log('test2',response)
      })
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm(
        '是否确认删除计量单位编号为"' + ids + '"的数据项?',
        "警告",
        {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }
      )
        .then(function() {
          return delUnit(ids);
        })
        .then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        });
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm("是否确认导出所有计量单位数据项?", "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      })
        .then(function() {
          return exportUnit(queryParams);
        })
        .then(response => {
          this.download(response.msg);
        });
    }
  }
};
</script>

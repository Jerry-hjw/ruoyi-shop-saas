<template>
  <div class="app-container">
    <!--    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">-->
    <!--      <el-form-item label="状态" prop="status">-->
    <!--        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable size="small">-->
    <!--          <el-option-->
    <!--            v-for="dict in statusOptions"-->
    <!--            :key="dict.dictValue"-->
    <!--            :label="dict.dictLabel"-->
    <!--            :value="dict.dictValue"-->
    <!--          />-->
    <!--        </el-select>-->
    <!--      </el-form-item>-->
    <!--      <el-form-item label="查询分类属性名" prop="name">-->
    <!--        <el-input-->
    <!--          v-model="queryParams.name"-->
    <!--          placeholder="请输入查询分类属性名"-->
    <!--          clearable-->
    <!--          size="small"-->
    <!--          @keyup.enter.native="handleQuery"-->
    <!--        />-->
    <!--      </el-form-item>-->
    <!--      <el-form-item>-->
    <!--        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>-->
    <!--        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>-->
    <!--      </el-form-item>-->
    <!--    </el-form>-->

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['system:attribute:add']"
        >新增
        </el-button>
      </el-col>
      <!--      <el-col :span="1.5">-->
      <!--        <el-button-->
      <!--          type="success"-->
      <!--          icon="el-icon-edit"-->
      <!--          size="mini"-->
      <!--          :disabled="single"-->
      <!--          @click="handleUpdate"-->
      <!--          v-hasPermi="['system:attribute:edit']"-->
      <!--        >修改-->
      <!--        </el-button>-->
      <!--      </el-col>-->
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:attribute:remove']"
        >删除
        </el-button>
      </el-col>
      <!--      <el-col :span="1.5">-->
      <!--        <el-button-->
      <!--          type="warning"-->
      <!--          icon="el-icon-download"-->
      <!--          size="mini"-->
      <!--          @click="handleExport"-->
      <!--          v-hasPermi="['system:attribute:export']"-->
      <!--        >导出-->
      <!--        </el-button>-->
      <!--      </el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="attributeList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="主键id" align="center" prop="id" v-if="false"/>
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat"/>
      <el-table-column label="查询分类属性名" align="center" prop="name"/>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:attribute:edit']"
          >修改
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:attribute:remove']"
          >删除
          </el-button>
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

    <!-- 添加或修改查询分类属性对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="auto">
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio
              v-for="dict in statusOptions"
              :key="dict.dictValue"
              :label="parseInt(dict.dictValue)"
            >{{dict.dictLabel}}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="查询分类属性名" prop="name">
          <el-input v-model="form.name" placeholder="请输入查询分类属性名"/>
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
    listAttribute,
    getAttribute,
    delAttribute,
    addAttribute,
    updateAttribute,
    exportAttribute
  } from "@/api/shop/searchCategoryAttribute";

  export default {
    name: "Attribute",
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
        // 查询分类属性表格数据
        attributeList: [],
        // 弹出层标题
        title: "",
        // 是否显示弹出层
        open: false,
        // 主键id字典
        idOptions: [],
        // 查询分类id字典
        searchCategoryIdOptions: [],
        // 状态字典
        statusOptions: [],
        // 查询分类属性名字典
        nameOptions: [],
        // 创建时间字典
        createTimeOptions: [],
        // 查询参数
        queryParams: {
          searchCategoryId: null,
          pageNum: 1,
          pageSize: 10,
          status: null,
          name: null,
        },
        // 表单参数
        form: {
          searchCategoryId: null,
        },
        // 表单校验
        rules: {}
      };
    },
    created() {
      this.queryParams.searchCategoryId = this.$route.params.id;

      this.getList();
      this.getDicts("${column.dictType}").then(response => {
        this.idOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.searchCategoryIdOptions = response.data;
      });
      this.getDicts("common_status").then(response => {
        this.statusOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.nameOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.createTimeOptions = response.data;
      });
    },
    methods: {
      /** 查询查询分类属性列表 */
      getList() {
        this.loading = true;
        listAttribute(this.queryParams).then(response => {
          this.attributeList = response.rows;
          this.total = response.total;
          this.loading = false;
        });
      },
      // 主键id字典翻译
      idFormat(row, column) {
        return this.selectDictLabel(this.idOptions, row.id);
      },
      // 查询分类id字典翻译
      searchCategoryIdFormat(row, column) {
        return this.selectDictLabel(this.searchCategoryIdOptions, row.searchCategoryId);
      },
      // 状态字典翻译
      statusFormat(row, column) {
        return this.selectDictLabel(this.statusOptions, row.status);
      },
      // 查询分类属性名字典翻译
      nameFormat(row, column) {
        return this.selectDictLabel(this.nameOptions, row.name);
      },
      // 创建时间字典翻译
      createTimeFormat(row, column) {
        return this.selectDictLabel(this.createTimeOptions, row.createTime);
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
          searchCategoryId: null,
          status: 0,
          name: null,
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
        this.handleQuery();
      },
      // 多选框选中数据
      handleSelectionChange(selection) {
        this.ids = selection.map(item => item.id)
        this.single = selection.length !== 1
        this.multiple = !selection.length
      },
      /** 新增按钮操作 */
      handleAdd() {
        this.reset();
        this.open = true;
        this.title = "添加查询分类属性";
      },
      /** 修改按钮操作 */
      handleUpdate(row) {
        this.reset();
        const id = row.id || this.ids
        getAttribute(id).then(response => {
          this.form = response.data;
          this.open = true;
          this.title = "修改查询分类属性";
        });
      },
      /** 提交按钮 */
      submitForm() {
        this.form.searchCategoryId = this.$route.params.id;
        this.$refs["form"].validate(valid => {
          if (valid) {
            if (this.form.id != null) {
              updateAttribute(this.form).then(response => {
                this.msgSuccess("修改成功");
                this.open = false;
                this.getList();
              });
            } else {
              addAttribute(this.form).then(response => {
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
        this.$confirm('是否确认删除查询分类属性编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function () {
          return delAttribute(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
      },
      /** 导出按钮操作 */
      handleExport() {
        const queryParams = this.queryParams;
        this.$confirm('是否确认导出所有查询分类属性数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function () {
          return exportAttribute(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
      }
    }
  };
</script>

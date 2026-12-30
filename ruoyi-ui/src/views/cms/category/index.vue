<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item :label="this.$t('tablecol.cms_category_name')" prop="parentId">
        <el-input
          v-model="queryParams.name"
          :placeholder="this.$t('tablecol.cms_category_nameTips')"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item :label="this.$t('tablecol.cms_category_status')" prop="status">
        <el-select v-model="queryParams.status" :placeholder="this.$t('tablecol.cms_category_status')" filterable clearable size="small">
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
          class="filter-item"
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['cms:category:add']"
        >新增</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table
      v-loading="loading"
      :data="categoryList"
      row-key="id"
      :tree-props="{children: 'children', hasChildren: 'hasChildren'}"
    >
<!--      default-expand-all-->

      <el-table-column :label="this.$t('tablecol.cms_category_name')" align="center" prop="name"  />
      <el-table-column :label="this.$t('tablecol.cms_category_status')" align="center" prop="status" :formatter="statusFormat" />
      <el-table-column :label="this.$t('tablecol.cms_category_updateBy')" align="center" prop="updateBy"  />
      <el-table-column :label="this.$t('tablecol.cms_category_updateTime')" align="center" prop="updateTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.updateTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="this.$t('tablecol.cms_category_remark')" align="center" prop="remark"  />
      <el-table-column label="显示顺序" align="center" prop="orderNum" sortable/>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['cms:category:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['cms:category:remove']"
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
    <!-- 添加或修改文章分类对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-row v-show="false">
          <el-col :span="24">
            <el-form-item label="上级类别">
             <treeselect
               v-model="form.parentId"
                :options="categoryOptions"
               :normalizer="normalizer"
                :show-count="true"
                placeholder="主类目"
             />
           </el-form-item>
         </el-col>
        </el-row>
        <el-form-item :label="this.$t('tablecol.cms_category_name')" prop="name">
          <el-input v-model="form.name" :placeholder="this.$t('tablecol.cms_category_nameTips')" />
        </el-form-item>
        <el-form-item :label="this.$t('tablecol.cms_category_orderNum')" prop="orderNum">
          <el-input-number v-model="form.orderNum" :placeholder="this.$t('tablecol.cms_category_orderNumTips')" controls-position="right" :min="0" :max="10000"/>
        </el-form-item>
        <el-form-item :label="this.$t('tablecol.cms_category_status')">
          <el-radio-group v-model="form.status">
            <el-radio
              v-for="dict in statusOptions"
              :key="dict.dictValue"
              :label="dict.dictValue"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="this.$t('tablecol.cms_category_remark')" prop="remark">
          <el-input v-model="form.remark" type="textarea" :placeholder="this.$t('tablecol.cms_category_remarkTips')" />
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
import { listCategory, getCategory, delCategory, addCategory, updateCategory, exportCategory } from "@/api/cms/category";
import Treeselect from "@riophae/vue-treeselect";
import "@riophae/vue-treeselect/dist/vue-treeselect.css";

export default {
  name: "CmsCategoryIndex",
  components: {
    Treeselect
  },
  data() {
    return {
      // 遮罩层
      loading: true,
      // 显示搜索条件
      showSearch: true,
      // 文章分类表格数据
      categoryList: [],
      // 文章分类树选项
      categoryOptions: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 总条数
      total: 0,
      // 类别ID字典
      idOptions: [],
      // 类别名称字典
      nameOptions: [],
      // 上级类别ID字典
      parentIdOptions: [],
      // 显示顺序字典
      orderNumOptions: [],
      // 类别状态字典
      statusOptions: [],
      // 创建者字典
      createByOptions: [],
      // 创建时间字典
      createTimeOptions: [],
      // 更新者字典
      updateByOptions: [],
      // 更新时间字典
      updateTimeOptions: [],
      // 备注字典
      remarkOptions: [],
      // 查询参数
      queryParams: {
        name: null,
        parentId: null,
        orderNum: null,
        status: "",
        updateBy: null,
        updateTime: null,
        remark: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
          name: [
              { required: true, message: "类别名字不能为空", trigger: "blur" },
              { max:25, message: "类别名字不能超过25个字符", trigger: "blur"}
          ],
          orderNum: [
              { required: true, message: "显示顺序不能为空", trigger: "blur" }
          ],
          status:[
              { required: true, message: "必须选择状态", trigger: "blur" }
          ],
          remark:[
            { max: 100, message: "最多不能超过100个字符", trigger: "blur"}
          ]
      }
    };
  },
  created() {
    this.getList();
    this.getDicts("cms_category_status").then(response => {
      this.statusOptions = response.data;
    });
  },
  methods: {
    /** 查询文章分类列表 */
    getList() {
      this.loading = true;
      listCategory(this.queryParams).then(response => {
        this.categoryList = this.handleTree(response.data, "id");
        this.total = response.total;
        this.loading = false;
      });
    },
    /** 转换文章分类数据结构 */
    normalizer(node) {
      if (node.children && !node.children.length) {
        delete node.children;
      }
      return {
        id: node.id,
        label: node.name,
        children: node.children
      };
    },
	/** 查询类别下拉树结构 */
    getTreeselect() {
      listCategory().then(response => {
        this.categoryOptions = [];
        const data = { id: 0, name: "主类目", children: [] };
        data.children = this.handleTree(response.data, "id");
        console.log(this.handleTree(response.data, "id"))
        this.categoryOptions.push(data);
      });
    },
    // 类别ID字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 类别名称字典翻译
    nameFormat(row, column) {
      return this.selectDictLabel(this.nameOptions, row.name);
    },
    // 类别状态字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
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
        parentId: null,
        orderNum: null,
        status: "0",
        createBy: null,
        createTime: null,
        updateBy: null,
        updateTime: null,
        remark: null
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.queryParams.name = null;
      this.resetForm("queryForm");
      this.handleQuery();
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
	  this.getTreeselect();
      this.open = true;
      this.title = "添加文章分类";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
	  this.getTreeselect();
      if (row != null) {
        this.form.parentId = row.id;
      }
      getCategory(row.id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改文章分类";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateCategory(this.form).then(response => {
                if (response.code === 200) {
                    this.msgSuccess("修改成功");
                    this.open = false;
                    this.getList();
                }
            });
          } else {
            addCategory(this.form).then(response => {
                if (response.code === 200) {
                    this.msgSuccess("新增成功");
                    this.open = false;
                    this.getList();
                }
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      this.$confirm('是否确认删除文章分类名称为"' + row.name + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delCategory(row.id);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
      statusFormat(row, column) {
          return this.selectDictLabel(this.statusOptions, row.status);
      }
  }
};
</script>

<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="品牌名称" prop="brandName">
        <el-input
          v-model="queryParams.brandName"
          placeholder="请输入品牌名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="推荐状态" prop="recommendStatus">
        <el-select v-model="queryParams.recommendStatus" placeholder="请选择推荐状态" filterable clearable size="small">
          <el-option
            v-for="dict in recommendStatusOptions"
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
          v-hasPermi="['shop:home_brand:add']"
        >新增</el-button>
      </el-col>
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="success"-->
<!--          icon="el-icon-edit"-->
<!--          size="mini"-->
<!--          :disabled="single"-->
<!--          @click="handleUpdate"-->
<!--          v-hasPermi="['shop:home_brand:edit']"-->
<!--        >修改</el-button>-->
<!--      </el-col>-->
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['shop:home_brand:remove']"
        >删除</el-button>
      </el-col>
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="warning"-->
<!--          icon="el-icon-download"-->
<!--          size="mini"-->
<!--          @click="handleExport"-->
<!--          v-hasPermi="['shop:home_brand:export']"-->
<!--        >导出</el-button>-->
<!--      </el-col>-->
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="home_brandList" @selection-change="handleSelection">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="序号" align="center" prop="id"/>
<!--      <el-table-column fixed label="序号" width="80px" align="center"> <template scope="scope"> <span>{{scope.$index + 1}} </span> </template> </el-table-column>-->
      <el-table-column label="品牌名称" align="center" prop="brandName" />
      <el-table-column label="推荐状态" align="center" prop="recommendStatus">
        <template slot-scope="scope">
          <el-switch
            @change="handleRecommendStatusStatusChange(scope.$index, scope.row)"
            :active-value="1"
            :inactive-value="0"
            v-model="scope.row.recommendStatus">
          </el-switch>
        </template>
      </el-table-column>
      <el-table-column label="排序" align="center" prop="sort" >
        <template slot-scope="scope">
          <el-input v-model="scope.row.sort" style="width: 100px" @change="sortChange(scope.$index, scope.row,$event)"></el-input>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['shop:home_brand:remove']"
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

    <!-- 添加首页推荐品牌对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form :model="queryBrandParams" ref="queryForm" :inline="true" label-width="68px">
        <el-form-item label="品牌名称" prop="name">
          <el-input
            v-model="queryBrandParams.name"
            placeholder="请输入品牌名称"
            clearable
            size="small"
            @keyup.enter.native="handleQueryBrand"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQueryBrand">搜索</el-button>
<!--          <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>-->
        </el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="brandList" :row-key="getRowKeyOfTarget" @selection-change="handleSelectionChange" ref="multipleTable" border>
        <el-table-column type="selection" :reserve-selection="true" width="55" align="center" />
        <el-table-column label="名字" align="center" prop="name"  />
        <el-table-column label="数量" align="center" prop="productCount" />
        <el-table-column label="评价数" align="center" prop="productCommentCount"  />
      </el-table>
      <pagination
        v-show="totalBrand>0"
        :total="totalBrand"
        :page.sync="queryBrandParams.pageNum"
        :limit.sync="queryBrandParams.pageSize"
        @pagination="getBrandList"
      />

      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="addHome_brand">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listHome_brand, getHome_brand, delHome_brand, addHome_brand, updateHome_brand, updateHomeBrandSort, exportHome_brand, updateRecommendStatus } from "@/api/shop/home_brand";
import {listRecommendBrand} from "@/api/shop/brand";
export default {
  name: "Home_brand",
  data() {
    return {
      getRowKeyOfTarget(row) {
        return row.id;
      },
      // 商城產品品牌表格数据
      brandList: [],
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      //选中商品的名称
      name:[],
      brandName:[],
      brandId:[],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      totalBrand: 0,
      // 首页推荐品牌表格数据
      home_brandList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 推荐状态字典
      recommendStatusOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        brandName: null,
        recommendStatus: null,
      },
      queryBrandParams: {
        pageNum: 1,
        pageSize: 10,
        name: null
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
    this.getDicts("shop_recommend_status").then(response => {
      this.recommendStatusOptions = response.data;
    });
  },
  activated() {
    this.getList();
    this.getDicts("shop_recommend_status").then(response => {
      this.recommendStatusOptions = response.data;
    });
  },
  methods: {
    /** 查询首页推荐品牌列表 */
    getList() {
      this.loading = true;
      listHome_brand(this.queryParams).then(response => {
        this.home_brandList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
      updateRecommendStatusStatus(ids,status){
          this.$confirm('是否要修改推荐状态?', '提示', {
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              type: 'warning'
          }).then(() => {
              console.log(ids)
              let params={
                id:ids,
                recommendStatus:status
              }
              console.log(params)
              updateRecommendStatus(params).then(response=>{
                  this.getList();
                  this.$message({
                      type: 'success',
                      message: '修改成功!'
                  });
              });
          }).catch(() => {
              this.$message({
                  type: 'success',
                  message: '已取消操作!'
              });
              this.getList();
          });
      },
      /** 查询商城產品品牌列表 */
      getBrandList() {
          // this.loading = true;
        listRecommendBrand(this.queryBrandParams).then(response => {
              this.brandList = response.rows;
              this.totalBrand = response.total;
              // this.loading = false;
          });
      },
    // 推荐状态字典翻译
    recommendStatusFormat(row, column) {
      return this.selectDictLabel(this.recommendStatusOptions, row.recommendStatus);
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
        brandId: null,
        brandName: null,
        recommendStatus: null,
        sort: null
      };
      // this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    handleQueryBrand() {
      this.queryBrandParams.pageNum = 1;
      this.getBrandList();
    },
      handleRecommendStatusStatusChange(index,row){
          this.updateRecommendStatusStatus(row.id,row.recommendStatus);
      },
      sortChange(index,row,obj){
          updateHomeBrandSort({sort:obj,id:row.id}).then(response=>{
              this.getList();
          });
      },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.names = selection.map(item => item.name)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    handleSelection(selection){
      this.brandId = selection.map(item => item.id)
      this.brandName = selection.map(item => item.brandName)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
        this.getBrandList();
      this.open = true;
      this.title = "添加首页推荐品牌";
    },
    addHome_brand(row) {
      const ids = row.id || this.ids;
      const names = row.name || this.names;
      if (ids == null || ids == ''){
        this.$message({
          message: '请选择一条数据',
          type: 'warning',
          duration: 1000
        });
        return;
      }
      this.$confirm('是否确认增加首页推荐品牌名称为"' + names + '"的品牌吗?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return addHome_brand(ids);
      }).then(() => {
        this.msgSuccess("增加成功");
        this.open = false;
        this.$refs.multipleTable.clearSelection();
        this.getList();
      })
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.brandId
      getHome_brand(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改首页推荐品牌";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateHome_brand(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addHome_brand(this.form).then(response => {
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
      const ids = row.id || this.brandId;
      const names = row.brandName || this.brandName;
      this.$confirm('是否确认删除首页推荐品牌称号为"' + names + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delHome_brand(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有首页推荐品牌数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportHome_brand(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    }
  }
};
</script>
<style scoped>
  .dialog-footer{
    margin-top: 30px;
  }
</style>

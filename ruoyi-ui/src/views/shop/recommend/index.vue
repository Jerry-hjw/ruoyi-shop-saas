<template>
  <div class="app-container">
    <el-card class="filter-container" shadow="never">
      <div>
        <i class="el-icon-search"></i>
        <span>筛选搜索</span>
        <el-button
          style="float:right"
          type="primary"
          @click="handleQuery()"
          size="small">
          查询搜索
        </el-button>
        <el-button
          style="float:right;margin-right: 15px"
          @click="resetQuery()"
          size="small">
          重置
        </el-button>
      </div>
      <div style="margin-top: 15px">
        <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px" style="padding-left: 60px">
          <el-form-item label="商品名称" prop="productName">
            <el-input
              v-model="queryParams.productName"
              placeholder="请输入商品名称"
              clearable
              size="small"
              @keyup.enter.native="handleQuery"
            />
          </el-form-item>
          <el-form-item label="推荐状态" prop="recommendStatus">
            <el-select v-model="queryParams.recommendStatus" placeholder="全部" clearable class="input-width">
              <el-option v-for="item in recommendStatusOptions"
                         :key="item.value"
                         :label="item.label"
                         :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="仓库类型" prop="warehouseType">
            <el-select v-model="queryParams.warehouseType" placeholder="全部" clearable class="input-width">
              <el-option v-for="item in warehouseTypeOptions"
                         :key="item.value"
                         :label="item.label"
                         :value="item.value"></el-option>
            </el-select>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
<!--    <el-row :gutter="10" class="mb8">-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="primary"-->
<!--          icon="el-icon-plus"-->
<!--          size="mini"-->
<!--          @click="handleAdd"-->
<!--          v-hasPermi="['recommend:product:add']"-->
<!--        >新增</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="success"-->
<!--          icon="el-icon-edit"-->
<!--          size="mini"-->
<!--          :disabled="single"-->
<!--          @click="handleUpdate"-->
<!--          v-hasPermi="['recommend:product:edit']"-->
<!--        >修改</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="danger"-->
<!--          icon="el-icon-delete"-->
<!--          size="mini"-->
<!--          :disabled="multiple"-->
<!--          @click="handleDelete"-->
<!--          v-hasPermi="['recommend:product:remove']"-->
<!--        >删除</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="warning"-->
<!--          icon="el-icon-download"-->
<!--          size="mini"-->
<!--          @click="handleExport"-->
<!--          v-hasPermi="['recommend:product:export']"-->
<!--        >导出</el-button>-->
<!--      </el-col>-->
<!--	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>-->
<!--    </el-row>-->
    <el-card class="operate-container" shadow="never">
      <i class="el-icon-tickets"></i>
      <span>数据列表</span>
      <el-button size="mini" class="btn-add" @click="handleSelectProduct()">选择商品</el-button>
    </el-card>
    <el-table v-loading="loading" :data="productList"  @selection-change="handleSelectionChange" style="width: 100%"  border>
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="排序" align="center" prop="id" v-if="false"/>
      <el-table-column label="商品编号" width="100" align="center" prop="productId" :formatter="productIdFormat" >
        <template slot-scope="scope">{{scope.row.productId}}</template>
      </el-table-column>
      <el-table-column label="商品名称" width="800" align="center" prop="productName" :formatter="productNameFormat" >
        <template slot-scope="scope">{{scope.row.productName}}</template>
      </el-table-column>
      <el-table-column label="仓库类型" align="center">
        <template slot-scope="scope">{{scope.row.warehouseType | formatWarehouseType}}</template>
      </el-table-column>
      <el-table-column label="是否推荐" align="center" width="100" prop="recommendStatus">
        <template slot-scope="scope">
          <el-switch
            @change="handleRecommendStatusStatusChange(scope.$index, scope.row)"
            :active-value="1"
            :inactive-value="0"
            v-model="scope.row.recommendStatus">
          </el-switch>
        </template>
      </el-table-column>
      <el-table-column label="排序" width="200" align="center" prop="sort" :formatter="sortFormat" >
        <template slot-scope="scope">
          <el-input-number controls-position="right" v-model.trim="scope.row.sort" style="width: 150px" @change="sortChange(scope.$index, scope.row,$event)"></el-input-number>
        </template>
<!--        <template slot-scope="scope">{{scope.row.sort}}</template>-->
      </el-table-column>
      <el-table-column label="状态" width="160" align="center">
        <template slot-scope="scope">{{scope.row.recommendStatus | formatStatus}}</template>
      </el-table-column>
      <el-table-column label="操作" width="180" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['recommend:product:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>


<!--    <div class="batch-operate-container">-->
<!--      <el-select-->
<!--        size="small"-->
<!--        v-model="operateType" placeholder="批量操作">-->
<!--        <el-option-->
<!--          v-for="item in operates"-->
<!--          :key="item.value"-->
<!--          :label="item.label"-->
<!--          :value="item.value">-->
<!--        </el-option>-->
<!--      </el-select>-->
<!--      <el-button-->
<!--        style="margin-left: 20px"-->
<!--        class="search-button"-->
<!--        @click="handleBatchOperate()"-->
<!--        type="primary"-->
<!--        size="small">-->
<!--        确定-->
<!--      </el-button>-->
<!--    </div>-->
    <pagination
      @pagination="getList"
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
    />
    <el-dialog title="选择商品" :visible.sync="selectDialogVisible" width="50%">
      <el-input v-model="dialogData.listQuery.name"
                style="width: 250px;margin-bottom: 20px"
                size="small"
                placeholder="商品名称搜索">
        <el-button slot="append" icon="el-icon-search" @click="handleSelectSearch()"></el-button>
      </el-input>
      <el-button icon="el-icon-refresh" size="small" style="margin-left: 10px" round @click="resetProduct()">重置</el-button>
      <el-table :data="dialogData.list"
                @selection-change="handleDialogSelectionChange" :row-key="getRowKeyOfTarget" ref="multipleTable"  border>
        <el-table-column type="selection"  :reserve-selection="true" width="60" align="center"></el-table-column>
        <el-table-column label="商品名称" align="center">
          <template slot-scope="scope">{{scope.row.name}}</template>
        </el-table-column>
        <el-table-column label="货号" width="160" align="center">
          <template slot-scope="scope">NO.{{scope.row.productSn}}</template>
        </el-table-column>
        <el-table-column label="价格" width="120" align="center">
          <template slot-scope="scope">{{getCurrency()}} {{scope.row.price}}</template>
        </el-table-column>
      </el-table>
      <div class="pagination-container">
        <el-pagination
          background
          @size-change="handleDialogSizeChange"
          @current-change="handleDialogCurrentChange"
          layout="prev, pager, next"
          :current-page.sync="dialogData.listQuery.pageNum"
          :page-size="dialogData.listQuery.pageSize"
          :page-sizes="[5,10,15]"
          :total="dialogData.total">
        </el-pagination>
      </div>
      <div style="clear: both;"></div>
      <div slot="footer">
        <el-button  size="small" @click="selectDialogVisible = false">取 消</el-button>
        <el-button  size="small" type="primary" @click="handleSelectDialogConfirm()">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="选择仓库类型" :visible.sync="choiceWarehouseType" append-to-body width="500px">
      <el-form>
        <el-form-item>
          <el-checkbox-group v-model="type">
            <el-checkbox v-for="warehouse in warehouseType"
                         :key="warehouse.type"
                         :label="warehouse.type">{{warehouse.label}}</el-checkbox>
          </el-checkbox-group>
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
import { listProduct, getProduct, delProduct, addProduct, updateProduct, exportProduct ,updateProducts,createProduct,fetchProductList,searchWarehouseType} from "@/api/shop/shop_home_recommend_product";
// import {fetchList as fetchProductList} from '@/api/shop/product';

const defaultRecommendOptions = [
  {
    label: '未推荐',
    value: 0
  },
  {
    label: '推荐中',
    value: 1
  }
];
export default {
  name: "RecommendIndex",
  data() {
    return {
      getRowKeyOfTarget(row) {
        return row.id;
      },
      type: [],
      choiceWarehouseType: false,
      warehouseType: [],
      warehouseTypeOptions: [
        {
          label: '保税仓',
          value: 0
        },
        {
          label: '国内仓',
          value: 1
        },
        {
          label: '海外仓',
          value: 2
        }
      ],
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
      // 人气推荐商品表格数据
      productList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 排序字典
      idOptions: [],
      // 商品编号字典
      productIdOptions: [],
      // 商品名称字典
      productNameOptions: [],
      // 推荐状态字典
      recommendStatusOptions:Object.assign({}, defaultRecommendOptions),
      multipleSelection:[],
      dialogData:{
        list: null,
        total: null,
        multipleSelection:[],
        listQuery:{
          keyword: null,
          pageNum: 1,
          pageSize: 5
        }
      },
      //批量操作内容
      operates:[
        {
          label: '设置为推荐',
          value: 0
        },{
          label: '取消推荐',
          value: 1
        },{
          label: '删除',
          value: 2
        }
      ],
      operateType:null,
      // 排序字典
      sortOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        productId: null,
        productName: null,
        recommendStatus: null,
        sort: null
      },
      selectDialogVisible:false,
      dialogData:{
        list: null,
        total: null,
        multipleSelection:[],
        listQuery:{
          keyword: null,
          name: null,
          pageNum: 1,
          pageSize: 5
        }
      },
      sortDialogVisible:false,
      sortDialogData:{sort:0,id:null},
      // 表单参数
      form: {},
      // 表单校验
      rules: {
      }
    };
  },
  created() {
    this.getList();
  },
  activated() {
    this.getList();
  },
  filters: {
    formatStatus(value){
      if (value=='1'){
        return '推荐中';
      }else if (value=='0'){
        return '未推荐';
      }
    },
    formatWarehouseType(value){
      if (value === 0){
        return '保税仓';
      }else if (value === 1){
        return '国内仓';
      }else {
        return '海外仓';
      }
    }
  },
  methods: {
    handleSizeChange(val) {
      this.queryParams.pageNum = 1;
      this.queryParams.pageSize = val;
      this.getList();
    },
    handleCurrentChange(val) {
      this.queryParams.pageNum = val;
      this.getList();
    },
    resetProduct(){
      this.dialogData.listQuery.name = null;
      this.getDialogList();
    },
    /** 查询人气推荐商品列表 */
    getList() {
      this.loading = true;
      console.log("this.queryParams:" +JSON.stringify(this.queryParams))
      listProduct(this.queryParams).then(response => {
        this.loading = false;
        this.productList = response.rows;
        this.total = response.total;
      });
    },
    // 排序字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 商品编号字典翻译
    productIdFormat(row, column) {
      return this.selectDictLabel(this.productIdOptions, row.productId);
    },
    // 商品名称字典翻译
    productNameFormat(row, column) {
      return this.selectDictLabel(this.productNameOptions, row.productName);
    },
    // 推荐状态字典翻译
    // recommendStatusFormat(row, column) {
    //   return this.selectDictLabel(this.recommendStatusOptions, row.recommendStatus);
    // },

    //排序输入框
    sortChange(index,row,obj){
      if (obj == null || obj == undefined){
        this.msgError('排列不能为空');
        return false;
      }
      updateProduct({sort:obj,id:row.id}).then(response=>{
        this.getList();
      });
    },
    //选择商品
    handleSelectProduct(){
      this.selectDialogVisible=true;
      this.dialogData.listQuery.name = null;
      this.getDialogList();
    },

    // 排序字典翻译
    sortFormat(row, column) {
      return this.selectDictLabel(this.sortOptions, row.sort);
    },
    //是否推荐按钮
    handleRecommendStatusStatusChange(index,row){
      this.updateRecommendStatusStatus(row.id,row.recommendStatus);
    },
    // 取消按钮
    // cancel() {
    //   this.open = false;
    //   this.reset();
    // },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        productId: null,
        productName: null,
        recommendStatus: 0,
        sort: null
      };
      this.resetForm("form");
    },
    //控制商品查询弹出框
    handleEditSort(index,row){
      this.sortDialogVisible=true;
    },
    handleUpdateSort(){
      this.$confirm('是否要修改排序?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        updateNewProductSort(this.sortDialogData).then(response=>{
          this.sortDialogVisible=false;
          this.getList();
          this.$message({
            type: 'success',
            message: '删除成功!'
          });
        });
      })
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      // this.queryParams.warehouseType = null;
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.multipleSelection = selection;
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加人气推荐商品";
    },
    /** 提交按钮 */
    submitForm() {
      // this.$refs["form"].validate(valid => {
      //   if (valid) {
      //     if (this.form.id != null) {
      //       updateProduct(this.form).then(response => {
      //         this.msgSuccess("修改成功");
      //         this.open = false;
      //         this.getList();
      //       });
      //     } else {
      //       addProduct(this.form).then(response => {
      //         this.msgSuccess("新增成功");
      //         this.open = false;
      //         this.getList();
      //       });
      //     }
      //   }
      // });
      let selectProducts = [];
      if (this.type && this.type.length == 0){
        this.msgError("请选择仓库");
        return false;
      }
      for (let i = 0; i < this.type.length; i++) {
        selectProducts.push({
          productId:this.dialogData.multipleSelection[0].id,
          productName:this.dialogData.multipleSelection[0].name,
          warehouseType: this.type[i]
        });
      }
      this.$confirm('使用要进行添加操作?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        createProduct(selectProducts).then(response=>{
          this.selectDialogVisible=false;
          this.$refs.multipleTable.clearSelection();
          this.$message({
            type: 'success',
            message: '添加成功!'
          });
          this.getList();
          this.choiceWarehouseType = false;
        });
      });
    },
    cancel() {
      this.$refs.multipleTable.clearSelection();
      this.selectDialogVisible=false;
      this.choiceWarehouseType = false;
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm('是否确认删除人气推荐商品编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delProduct(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    getDialogList(){
      fetchProductList(this.dialogData.listQuery).then(response=>{
        this.dialogData.list=response.rows;
        this.dialogData.total=response.total;
      })
    },
    updateRecommendStatusStatus(ids,status){
      this.$confirm('是否要修改推荐状态?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        updateProduct({recommendStatus:status,id:ids}).then(response=>{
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
    //批量修改
    updates(ids,status){
      this.$confirm('是否要修改推荐状态?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        updateProducts(status,ids).then(response=>{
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
    handleBatchOperate(){
      if (this.multipleSelection < 1) {
        this.$message({
          message: '请选择一条记录',
          type: 'warning',
          duration: 1000
        });
        return;
      }
      let ids = [];
      for (let i = 0; i < this.multipleSelection.length; i++) {
        ids.push(this.multipleSelection[i].id);
      }
      if (this.operateType === 0) {
        //设为推荐
        this.updates(ids,1)
      } else if (this.operateType === 1) {
        //取消推荐
        this.updates(ids,0)
      } else if(this.operateType===2){
        //删除
        this.delProduct(ids);
      }else {
        this.$message({
          message: '请选择批量操作类型',
          type: 'warning',
          duration: 1000
        });
      }
    },
    handleSelectDialogConfirm(){
      if (this.dialogData.multipleSelection < 1) {
        this.$message({
          message: '请选择一条记录',
          type: 'warning',
          duration: 1000
        });
        return;
      }
      // let selectProducts = [];
      // for (let i = 0; i < this.dialogData.multipleSelection.length; i++) {
      //   selectProducts.push({
      //     productId:this.dialogData.multipleSelection[i].id,
      //     productName:this.dialogData.multipleSelection[i].name
      //   });
      // }
      // this.$confirm('使用要进行添加操作?', '提示', {
      //   confirmButtonText: '确定',
      //   cancelButtonText: '取消',
      //   type: 'warning'
      // }).then(() => {
      //   createProduct(selectProducts).then(response=>{
      //     this.selectDialogVisible=false;
      //     this.$refs.multipleTable.clearSelection();
      //     this.$message({
      //       type: 'success',
      //       message: '添加成功!'
      //     });
      //     this.getList();
      //   });
      // });
      searchWarehouseType(this.dialogData.multipleSelection[0].id).then(response => {
        this.warehouseType = response.data;
        if (this.warehouseType && this.warehouseType.length > 0){
          // this.type.push(this.warehouseType[0].type);
          this.type = [];
          this.choiceWarehouseType = true;
        }else {
          this.selectDialogVisible=false;
          this.msgInfo("商品已添加,不能再添加");
        }
      })
    },
    handleDialogSelectionChange(val){
      this.dialogData.multipleSelection = val;
      if (val.length > 1) {
        this.$refs.multipleTable.clearSelection();
        this.$refs.multipleTable.toggleRowSelection(val.pop());
      }
    },
    handleDialogSizeChange(val) {
      this.dialogData.listQuery.pageNum = 1;
      this.dialogData.listQuery.pageSize = val;
      this.getDialogList();
      this.getList();
    },
    //选择商品分页
    handleDialogCurrentChange(val) {
      this.dialogData.listQuery.pageNum = val;
      this.getDialogList();
      this.getList();
    },
    //选择商品查询
    handleSelectSearch(){
      this.dialogData.listQuery.pageNum = 1;
      this.getDialogList();
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    }
  }
};
</script>
<style scoped>
  .btn-add{
    float:right;
  }
</style>

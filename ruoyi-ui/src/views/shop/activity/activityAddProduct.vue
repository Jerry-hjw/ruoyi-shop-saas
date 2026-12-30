<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="精品商品" prop="seckillTimeProductId">
        <el-input
          v-model="queryParams.productName"
          placeholder="请选择精品商品"
          clearable
          size="small"
          @click.native="handleSelectProduct()"
        />
      </el-form-item>
<!--      <el-form-item label="货物ID" prop="skuStockId">-->
<!--        <el-input-->
<!--          v-model="queryParams.skuStockId"-->
<!--          placeholder="请输入货物ID"-->
<!--          clearable-->
<!--          size="small"-->
<!--          @keyup.enter.native="handleQuery"-->
<!--        />-->
<!--      </el-form-item>-->
<!--      <el-form-item label="秒杀商品分配总库存" prop="count">-->
<!--        <el-input-->
<!--          v-model="queryParams.count"-->
<!--          placeholder="请输入秒杀商品分配总库存"-->
<!--          clearable-->
<!--          size="small"-->
<!--          @keyup.enter.native="handleQuery"-->
<!--        />-->
<!--      </el-form-item>-->
<!--      <el-form-item label="	秒杀商品现有库存" prop="surplusStock">-->
<!--        <el-input-->
<!--          v-model="queryParams.surplusStock"-->
<!--          placeholder="请输入	秒杀商品现有库存"-->
<!--          clearable-->
<!--          size="small"-->
<!--          @keyup.enter.native="handleQuery"-->
<!--        />-->
<!--      </el-form-item>-->
<!--      <el-form-item label="每人限购数量" prop="limitCount">-->
<!--        <el-input-->
<!--          v-model="queryParams.limitCount"-->
<!--          placeholder="请输入每人限购数量"-->
<!--          clearable-->
<!--          size="small"-->
<!--          @keyup.enter.native="handleQuery"-->
<!--        />-->
<!--      </el-form-item>-->
<!--      <el-form-item label="排序" prop="sort">-->
<!--        <el-input-number-->
<!--          v-model="queryParams.sort"-->
<!--          placeholder="请输入排序"-->
<!--          clearable-->
<!--          size="small"-->
<!--          @keyup.enter.native="handleQuery"-->
<!--          :min="0"-->
<!--        />-->
<!--      </el-form-item>-->
<!--      <el-form-item>-->
<!--        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>-->
<!--        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>-->
<!--      </el-form-item>-->
    </el-form>

<!--    <el-row :gutter="10" class="mb8">-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="primary"-->
<!--          icon="el-icon-plus"-->
<!--          size="mini"-->
<!--          @click="handleAdd"-->
<!--          v-hasPermi="['shop:secondkillSku:add']"-->
<!--        >新增</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="success"-->
<!--          icon="el-icon-edit"-->
<!--          size="mini"-->
<!--          :disabled="single"-->
<!--          @click="handleUpdate"-->
<!--          v-hasPermi="['shop:secondkillSku:edit']"-->
<!--        >修改</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="danger"-->
<!--          icon="el-icon-delete"-->
<!--          size="mini"-->
<!--          :disabled="multiple"-->
<!--          @click="handleDelete"-->
<!--          v-hasPermi="['shop:secondkillSku:remove']"-->
<!--        >删除</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="warning"-->
<!--          icon="el-icon-download"-->
<!--          size="mini"-->
<!--          @click="handleExport"-->
<!--          v-hasPermi="['shop:secondkillSku:export']"-->
<!--        >导出</el-button>-->
<!--      </el-col>-->
<!--      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>-->
<!--    </el-row>-->

    <el-table v-loading="loading" :data="activitySkuList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="ID" align="center" prop="id" v-if="false"/>
      <el-table-column label="规格名称" align="center" prop="spData" />
      <el-table-column label="价格" align="center" prop="price" />
      <el-table-column label="商品剩余库存" align="center" prop="stock"  />
      <el-table-column label="活动价格" align="center" prop="limitCount" >
        <template slot-scope="scope">
          <el-input-number style="width: 150px" v-model="scope.row.currentPrice" :min="0" controls-position="right" required></el-input-number>
        </template>
      </el-table-column>
      <el-table-column label="精品商品现有库存" align="center" prop="surplusStock"  />
      <el-table-column label="精品商品分配总库存" align="center" prop="count" >
        <template slot-scope="scope">
          <el-input-number style="width: 150px" v-model="scope.row.count" :min="0" controls-position="right" @change="countChange(scope.row)"></el-input-number>
        </template>
      </el-table-column>
<!--      <el-table-column label="活动商品数量" align="center" prop="count" />-->
      <el-table-column label="每人限购数量" align="center" prop="limitCount" >
        <template slot-scope="scope">
          <el-input-number style="width: 150px" v-model="scope.row.limitCount" :min="0" :max="10000" controls-position="right"></el-input-number>
        </template>
      </el-table-column>
      <el-table-column label="排序" align="center" prop="sort" >
        <template slot-scope="scope">
          <el-input-number style="width: 150px" v-model="scope.row.sort" :min="0" :max="10000" controls-position="right"></el-input-number>
        </template>
      </el-table-column>
      <el-table-column label="默认价格" align="center" prop="recommendStatus">
        <template slot-scope="scope">
          <el-switch
            active-value='1'
            inactive-value='0'
            v-model="scope.row.showPriceSkuStatus"
            @change="showPriceSkuStatus(scope.row)">
          </el-switch>
        </template>
      </el-table-column>
<!--      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">-->
<!--        <template slot-scope="scope">-->
<!--          <el-button-->
<!--            size="mini"-->
<!--            type="text"-->
<!--            icon="el-icon-edit"-->
<!--            @click="handleUpdate(scope.row)"-->
<!--            v-hasPermi="['shop:secondkillSku:edit']"-->
<!--          >修改</el-button>-->
<!--          <el-button-->
<!--            size="mini"-->
<!--            type="text"-->
<!--            icon="el-icon-delete"-->
<!--            @click="handleDelete(scope.row)"-->
<!--            v-hasPermi="['shop:secondkillSku:remove']"-->
<!--          >删除</el-button>-->
<!--        </template>-->
<!--      </el-table-column>-->
    </el-table>
    <div slot="footer" class="dialog-footer" style="margin-top: 10px">
      <el-button type="primary" @click="handleSave">保 存</el-button>
      <el-button @click="back">返 回</el-button>
    </div>
    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <el-dialog title="选择商品" :visible.sync="selectDialogVisible" append-to-body width="50%">
      <el-input v-model="dialogData.listQuery.name"
                style="width: 250px;margin-bottom: 20px"
                size="small"
                placeholder="商品名称搜索">
        <el-button slot="append" icon="el-icon-search" @click="handleSelectSearch()"></el-button>
      </el-input>
      <el-table :data="dialogData.list"
                @selection-change="handleDialogSelectionChange" border ref="tb">
        <el-table-column type="selection" width="60" align="center"></el-table-column>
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

    <!-- 添加或修改秒杀活动产品系列对话框 -->
<!--    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>-->
<!--      <el-form ref="form" :model="form" :rules="rules" label-width="80px">-->
<!--        <el-form-item label="限时购产品ID" prop="seckillTimeProductId">-->
<!--          <el-input v-model="form.seckillTimeProductId" placeholder="请输入限时购产品ID" />-->
<!--        </el-form-item>-->
<!--        <el-form-item label="货物ID" prop="skuStockId">-->
<!--          <el-input v-model="form.skuStockId" placeholder="请输入货物ID" />-->
<!--        </el-form-item>-->
<!--        <el-form-item label="精品商品分配总库存" prop="count">-->
<!--          <el-input v-model="form.count" placeholder="请输入精品商品分配总库存" />-->
<!--        </el-form-item>-->
<!--        <el-form-item label="	精品商品现有库存" prop="surplusStock">-->
<!--          <el-input v-model="form.surplusStock" placeholder="请输入精品商品现有库存" />-->
<!--        </el-form-item>-->
<!--        <el-form-item label="每人限购数量" prop="limitCount">-->
<!--          <el-input v-model="form.limitCount" placeholder="请输入每人限购数量" />-->
<!--        </el-form-item>-->
<!--        <el-form-item label="排序" prop="sort">-->
<!--          <el-input v-model="form.sort" placeholder="请输入排序" />-->
<!--        </el-form-item>-->
<!--      </el-form>-->
<!--      <div slot="footer" class="dialog-footer">-->
<!--        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>-->
<!--        <el-button @click="cancel">取 消</el-button>-->
<!--      </div>-->
<!--    </el-dialog>-->
  </div>
</template>

<script>
  import { listActivitySku, getActivitySku, delActivitySku, addActivitySku, updateActivitySku, exportActivitySku, searchActivitySku,saveActivitySku,searchIfHaveActivityProduct} from "@/api/shop/activitySku";
  import {fetchList as fetchProductList} from '@/api/shop/product';

  export default {
    name: "SecondkillSku",
    data() {
      return {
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
        selectDialogVisible: false,
        // 遮罩层
        loading: true,
        skuForm:[],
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
        // 秒杀活动产品系列表格数据
        activitySkuList: [],
        // 弹出层标题
        title: "",
        // 是否显示弹出层
        open: false,
        // ID字典
        idOptions: [],
        // 限时购产品ID字典
        seckillTimeProductIdOptions: [],
        // 货物ID字典
        skuStockIdOptions: [],
        // 秒杀商品分配总库存字典
        countOptions: [],
        // 	秒杀商品现有库存字典
        surplusStockOptions: [],
        // 每人限购数量字典
        limitCountOptions: [],
        // 排序字典
        sortOptions: [],
        // 创建时间字典
        createTimeOptions: [],
        activityId: 0,
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          seckillTimeProductId: null,
          skuStockId: null,
          count: null,
          surplusStock: null,
          limitCount: null,
          sort: 0,
          productName: null
        },
        // 表单参数
        form: {},
        // 表单校验
        rules: {
        }
      };
    },
    created() {
      // this.getList();
      this.activityId = this.$route.params.id;
      this.loading = false;
      this.getDicts("${column.dictType}").then(response => {
        this.idOptions = response.data;
      });
    },
    methods: {

      showPriceSkuStatus(row){
        if (row.showPriceSkuStatus === '1'){
          for (let i = 0; i < this.activitySkuList.length; i++) {
            if(row.id != this.activitySkuList[i].id){
              this.activitySkuList[i].showPriceSkuStatus = '0';
            }else {
              this.activitySkuList[i].showPriceSkuStatus = '1';
            }
          }
        }
      },
      back(){
        this.$router.go(-1);//返回上一层
      },
      countChange(row){
        row.surplusStock = row.count;
        if (row.count > row.stock){
          this.msgError("精品商品分配总库存不能大于商品剩余库存");
          row.count = row.stock;
          row.surplusStock = row.stock;
        }
      },
      limitCountChange(row){
        if (row.limitCount > row.count){
          this.msgError("每人限购数量不能大于精品商品分配总库存");
          row.limitCount = row.count;
        }
      },
      handleSave(){
        if (this.skuForm.length < 1) {
          this.$message({
            message: '请选择一条记录',
            type: 'warning',
            duration: 1000
          });
          return;
        }
        for (let i = 0; i < this.skuForm.length; i++) {
          if (this.skuForm[i].count > this.skuForm[i].stock){
            this.$message({
              message: '精品商品分配总库存不能大于商品剩余库存',
              type: "error",
              duration: 2000
            })
            return;
          }
          if (this.skuForm[i].count == null || this.skuForm[i].count == undefined){
            this.msgError("精品商品分配总库存不能为空");
            return false;
          }
          if (this.skuForm[i].currentPrice == null || !this.skuForm[i].currentPrice){
            this.msgError("活动价格不能为空");
            return false;
          }
          if (this.skuForm[i].sort == null){
            this.msgError("排序不能为空");
            return false;
          }
          if (this.skuForm[i].limitCount == null || !this.skuForm[i].limitCount){
            this.msgError("每人限购数量不能为空");
            return false;
          }
          const num = this.skuForm[i].count - this.skuForm[i].saveCount;
          this.skuForm[i].surplusStock = this.skuForm[i].surplusStock + num;
          if (this.skuForm[i].surplusStock < 0){
            this.$message({
              message: '精品商品现有库存不能小于0',
              type: "error",
              duration: 2000
            })
            this.skuForm[i].surplusStock = this.skuForm[i].surplusStock - num;
            return;
          }
        }
        const productId = this.form.productId;
        this.skuForm[0].activityId = this.activityId;
        this.skuForm[0].productId = productId;
        searchIfHaveActivityProduct(productId,this.activityId).then(response=>{
          const b = response.data;
          let value = true;
          if (!b) {
            for (let i = 0; i < this.skuForm.length; i++) {
              if (this.skuForm[i].showPriceSkuStatus === '1') {
                value = false;
              }
            }
            if (value) {
              this.msgError("首次增加必须选择默认价格!");
              return;
            }else {
              saveActivitySku(this.skuForm).then(response=>{
                searchActivitySku(this.form.productId,this.activityId).then(response=>{
                  this.activitySkuList = response.rows;
                  this.total = response.total;
                })
                this.$message({
                  type: 'success',
                  message: '添加成功'
                });
              })
            }
          }else {
            saveActivitySku(this.skuForm).then(response=>{
              searchActivitySku(this.form.productId,this.activityId).then(response=>{
                this.activitySkuList = response.rows;
                this.total = response.total;
              })
              this.$message({
                type: 'success',
                message: '添加成功'
              });
            })
          }
        })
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
        searchActivitySku(this.dialogData.multipleSelection[0].id,this.activityId).then(response=>{
          this.selectDialogVisible=false;
          this.form.productId = this.dialogData.multipleSelection[0].id;
          this.queryParams.productName = this.dialogData.multipleSelection[0].name;
          this.dialogData.multipleSelection=[];
          this.activitySkuList = response.rows;
          // for (let i = 0; i < this.activitySkuList.length; i++) {
          //   this.activitySkuList[i].count = 0;
          //   this.activitySkuList[i].surplusStock = 0;
          //   this.activitySkuList[i].limitCount = 0;
          //   this.activitySkuList[i].sort = 0;
          // }
          // for (let i = 0; i < this.secondkillSkuList.length; i++) {
          //   this.secondkillSkuList[i].showPriceSkuStatus = '1';
          // }
          // console.log("secondkillSkuList-Add:" + JSON.stringify(this.secondkillSkuList));
          this.total = response.total;
          // for (let i = 0; i < this.secondkillSkuList.length; i++) {
          //   this.secondkillSkuList[i].count = 0;
          //   this.secondkillSkuList[i].limitCount = 0;
          //   this.secondkillSkuList[i].sort = 0;
          // }
          // this.$message({
          //   type: 'success',
          // });
        });
      },
      handleDialogSizeChange(val) {
        this.dialogData.listQuery.pageNum = 1;
        this.dialogData.listQuery.pageSize = val;
        this.getDialogList();
      },
      //选择商品分页
      handleDialogCurrentChange(val) {
        this.dialogData.listQuery.pageNum = val;
        this.getDialogList();
      },
      handleDialogSelectionChange(val){
        this.dialogData.multipleSelection = val;
        if (val.length > 1) {
          this.$refs.tb.clearSelection();
          this.$refs.tb.toggleRowSelection(val.pop());
        }
      },
      getDialogList(){
        fetchProductList(this.dialogData.listQuery).then(response=>{
          this.dialogData.list=response.rows;
          this.dialogData.total=response.total;
        })
      },
      //选择商品查询
      handleSelectSearch(){
        this.dialogData.listQuery.pageNum = 1;
        this.getDialogList();
      },
      //选择商品
      handleSelectProduct(){
        this.selectDialogVisible=true;
        this.getDialogList();
      },
      /** 查询秒杀活动产品系列列表 */
      getList() {
        this.loading = true;
        listActivitySku(this.queryParams).then(response => {
          this.activitySkuList = response.rows;
          this.total = response.total;
          this.loading = false;
        });
      },
      // ID字典翻译
      idFormat(row, column) {
        return this.selectDictLabel(this.idOptions, row.id);
      },
      // 限时购产品ID字典翻译
      seckillTimeProductIdFormat(row, column) {
        return this.selectDictLabel(this.seckillTimeProductIdOptions, row.seckillTimeProductId);
      },
      // 货物ID字典翻译
      skuStockIdFormat(row, column) {
        return this.selectDictLabel(this.skuStockIdOptions, row.skuStockId);
      },
      // 秒杀商品分配总库存字典翻译
      countFormat(row, column) {
        return this.selectDictLabel(this.countOptions, row.count);
      },
      // 	秒杀商品现有库存字典翻译
      surplusStockFormat(row, column) {
        return this.selectDictLabel(this.surplusStockOptions, row.surplusStock);
      },
      // 每人限购数量字典翻译
      limitCountFormat(row, column) {
        return this.selectDictLabel(this.limitCountOptions, row.limitCount);
      },
      // 排序字典翻译
      sortFormat(row, column) {
        return this.selectDictLabel(this.sortOptions, row.sort);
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
          seckillTimeProductId: null,
          skuStockId: null,
          count: null,
          surplusStock: null,
          limitCount: null,
          sort: null,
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
        this.single = selection.length!==1
        this.multiple = !selection.length
        this.skuForm = selection
      },
      /** 新增按钮操作 */
      handleAdd() {
        this.reset();
        this.open = true;
        this.title = "添加秒杀活动产品系列";
      },

      /** 修改按钮操作 */
      handleUpdate(row) {
        this.reset();
        const id = row.id || this.ids
        getActivitySku(id).then(response => {
          this.form = response.data;
          this.open = true;
          this.title = "修改秒杀活动产品系列";
        });
      },
      /** 提交按钮 */
      submitForm() {
        this.$refs["form"].validate(valid => {
          if (valid) {
            if (this.form.id != null) {
              updateActivitySku(this.form).then(response => {
                this.msgSuccess("修改成功");
                this.open = false;
                this.getList();
              });
            } else {
              addActivitySku(this.form).then(response => {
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
        this.$confirm('是否确认删除秒杀活动产品系列编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delActivitySku(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
      },
      /** 导出按钮操作 */
      handleExport() {
        const queryParams = this.queryParams;
        this.$confirm('是否确认导出所有秒杀活动产品系列数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportActivitySku(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
      },
      getCurrency(){
        return process.env.VUE_APP_BASE_CURRENCY;
      }
    }
  };
</script>

<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="用户名称" prop="memberName">
        <el-input
          v-model="queryParams.memberName"
          placeholder="请输入用户名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="商品名称" prop="productName">
        <el-input
          v-model="queryParams.productName"
          placeholder="请输入商品名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="评论星级" prop="commentStar">
        <el-select v-model="queryParams.commentStar" placeholder="请选择评论星级" clearable size="small">
          <el-option v-for="type in commentStarOptions"
                     :value="type.value"
                     :key="type.value"
                     :label="type.label"></el-option>
        </el-select>
      </el-form-item>

      <el-form-item label="评论时间">
        <el-date-picker
          v-model="dateRange"
          size="small"
          style="width: 240px"
          value-format="yyyy-MM-dd HH:mm:ss"
          type="daterange"
          range-separator="-"
          start-placeholder="开始时间"
          end-placeholder="结束时间">
        </el-date-picker>
      </el-form-item>

      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="commentList" @selection-change="handleSelectionChange">
<!--      <el-table-column type="selection" width="55" align="center" />-->
      <el-table-column label="ID" align="center" prop="id" v-if="false"/>
      <el-table-column label="评论内容" width="400" align="center" prop="commentContent"  />
      <el-table-column label="评论时间" align="center" prop="createTime"  />
      <el-table-column label="评论星级" align="center" prop="commentStar">
        <template slot-scope="scope">{{scope.row.commentStar | commentStarFormat}}</template>
      </el-table-column>
      <el-table-column label="用户名称" align="center" prop="memberName"  />
      <el-table-column label="商品名称" align="center" prop="productName"  />
<!--      <el-table-column label="商品价格" align="center" prop="productPrice" >-->
<!--        <template slot-scope="scope">{{scope.row.productPrice ? '￥' + scope.row.productPrice:''}}</template>-->
<!--      </el-table-column>-->
      <el-table-column label="审核状态" align="center" prop="auditStatus" >
        <template slot-scope="scope">{{scope.row.auditStatus | auditStatusFormat}}</template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-if="scope.row.auditStatus == 0"
            v-hasPermi="['shop:comment:edit']"
          >审核</el-button>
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

    <!-- 添加或修改商品评论对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="评论内容" prop="commentContent">
          <el-input v-model="form.commentContent" type="textarea" placeholder="请输入评论内容" disabled/>
        </el-form-item>
        <el-form-item label="评论时间" prop="createTime">
          <el-input v-model="form.createTime" placeholder="请输入评论时间" disabled/>
        </el-form-item>
        <el-form-item label="评论星级" prop="commentStar">
          <el-input v-model="form.commentStar" placeholder="请输入评论星级" disabled/>
        </el-form-item>
        <el-form-item label="用户名称" prop="memberName">
          <el-input v-model="form.memberName" placeholder="请输入用户名称" disabled/>
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="form.productName" type="textarea" placeholder="请输入商品名称" disabled/>
        </el-form-item>
<!--        <el-form-item label="商品价格" prop="productPrice">
          <el-input v-model="form.productPrice" placeholder="请输入商品价格" disabled>
            <template slot="prepend">￥</template>
          </el-input>
        </el-form-item>-->
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="approve(1)">同意</el-button>
        <el-button @click="approve(2)">拒绝</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listComment, getComment, delComment, addComment, updateComment, exportComment } from "@/api/shop/comment";
import Editor from '@/components/Editor';
import Template from "../template/index";

export default {
  name: "CommentIndex",
  components: {
    Template,
    Editor,
  },
  data() {
    return {
      dateRange: [],
      commentStarOptions: [{value:1,label:'1级'},{value:2,label:'2级'},{value:3,label:'3级'},{value:4,label:'4级'},{value:5,label:'5级'}],
      memberNameOptions:[],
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
      // 商品评论表格数据
      commentList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 审核状态字典
      idOptions: [],
      // 商品ID字典
      productIdOptions: [],
      // 用户ID字典
      memberIdOptions: [],
      // 活动类型字典
      typeOptions: [],
      // 仓库类型字典
      warehouseTypeOptions: [],
      // 精选活动商品ID字典
      activityProductIdOptions: [],
      // 秒杀活动商品ID字典
      seckillProductIdOptions: [],
      // 评论内容字典
      commentContentOptions: [],
      // 审核状态字典
      auditStatusOptions: [],
      // 评论时间字典
      createTimeOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        productId: null,
        memberId: null,
        type: null,
        warehouseType: null,
        activityProductId: null,
        seckillProductId: null,
        commentContent: null,
        commentStar: null,
        auditStatus: null,
        productName:null,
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

  },
  filters:{
    commentStarFormat(value){
      let str = '评价星级:';
      if (value == 1){
        str += '1级';
      }else if (value == 2){
        str += '2级';
      }else if (value == 3){
        str += '3级';
      }else if (value == 4){
        str += '4级';
      }else {
        str += '5级';
      }
      return str;
    },
    auditStatusFormat(value){
      if (value == 0){
        return '未审核';
      }else if (value == 1){
        return '审核成功';
      }else {
        return '审核不通过';
      }
    }
  },
  methods: {
    /** 查询商品评论列表 */
    getList() {
      this.loading = true;
      listComment(this.addDateRange(this.queryParams,this.dateRange)).then(response => {
        this.commentList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 评论时间字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 商品ID字典翻译
    productIdFormat(row, column) {
      return this.selectDictLabel(this.productIdOptions, row.productId);
    },
    // 用户ID字典翻译
    memberIdFormat(row, column) {
      return this.selectDictLabel(this.memberIdOptions, row.memberId);
    },
    // 活动类型字典翻译
    typeFormat(row, column) {
      return this.selectDictLabel(this.typeOptions, row.type);
    },
    // 仓库类型字典翻译
    warehouseTypeFormat(row, column) {
      return this.selectDictLabel(this.warehouseTypeOptions, row.warehouseType);
    },
    // 精选活动商品ID字典翻译
    activityProductIdFormat(row, column) {
      return this.selectDictLabel(this.activityProductIdOptions, row.activityProductId);
    },
    // 秒杀活动商品ID字典翻译
    seckillProductIdFormat(row, column) {
      return this.selectDictLabel(this.seckillProductIdOptions, row.seckillProductId);
    },
    // 评论内容字典翻译
    commentContentFormat(row, column) {
      return this.selectDictLabel(this.commentContentOptions, row.commentContent);
    },
    // 评论星级字典翻译
    commentStarFormat(row, column) {
      return this.selectDictLabel(this.commentStarOptions, row.commentStar);
    },
    // 审核状态字典翻译
    auditStatusFormat(row, column) {
      return this.selectDictLabel(this.auditStatusOptions, row.auditStatus);
    },
    // 评论时间字典翻译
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
        productId: null,
        memberId: null,
        type: null,
        warehouseType: null,
        activityProductId: null,
        seckillProductId: null,
        commentContent: null,
        commentStar: null,
        auditStatus: 0,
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
      this.dateRange = [];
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
      this.reset();
      this.open = true;
      this.title = "添加商品评论";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getComment(id).then(response => {
        this.form = response.data[0];
        this.open = true;
        this.title = "修改商品评论";
      });
    },
    approve(auditStatus){
      this.form.auditStatus = auditStatus;
      updateComment(this.form).then(response => {
        if (auditStatus == 1){
          this.msgSuccess("审核状态修改成功");
          this.open = false;
          this.getList();
        }else {
          this.msgSuccess("审核状态修改成功");
          this.open = false;
          this.getList();
        }
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateComment(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addComment(this.form).then(response => {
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
      this.$confirm('是否确认删除商品评论编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delComment(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有商品评论数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportComment(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    }
  }
};
</script>

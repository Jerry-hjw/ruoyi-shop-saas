<template>
  <div class="app-container">
<!--    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">-->
<!--      <el-form-item label="退货类型" prop="name">-->
<!--        <el-input-->
<!--          v-model="queryParams.name"-->
<!--          placeholder="请输入退货类型"-->
<!--          clearable-->
<!--          size="small"-->
<!--          @keyup.enter.native="handleQuery"-->
<!--        />-->
<!--      </el-form-item>-->
<!--      <el-form-item label="退货类型" prop="sort">-->
<!--        <el-input-->
<!--          v-model="queryParams.sort"-->
<!--          placeholder="请输入退货类型"-->
<!--          clearable-->
<!--          size="small"-->
<!--          @keyup.enter.native="handleQuery"-->
<!--        />-->
<!--      </el-form-item>-->
<!--      <el-form-item label="状态：0-&gt;不启用；1-&gt;启用" prop="status">-->
<!--        <el-select v-model="queryParams.status" placeholder="请选择状态：0-&gt;不启用；1-&gt;启用" clearable size="small">-->
<!--          <el-option-->
<!--            v-for="dict in statusOptions"-->
<!--            :key="dict.dictValue"-->
<!--            :label="dict.dictLabel"-->
<!--            :value="dict.dictValue"-->
<!--          />-->
<!--        </el-select>-->
<!--      </el-form-item>-->
<!--      <el-form-item>-->
<!--        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>-->
<!--        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>-->
<!--      </el-form-item>-->
<!--    </el-form>-->

    <el-card class="operate-container" shadow="never">
      <i class="el-icon-tickets"></i>
      <span>数据列表</span>
      <el-button size="mini" class="btn-add" @click="handleAdd()">添加</el-button>
    </el-card>


    <el-table v-loading="loading" :data="orderReturnReasonList" @selection-change="handleSelectionChange" border>
<!--      <el-table-column type="selection" width="55" align="center" />-->
      <el-table-column label="状态：0-&gt;不启用；1-&gt;启用" align="center" prop="id" v-if="false"/>
      <el-table-column label="编号" align="center" prop="id" :formatter="nameFormat" >
        <template slot-scope="scope">{{scope.row.id}}</template>
      </el-table-column>      <el-table-column label="原因类型" align="center" prop="name" :formatter="nameFormat" >
          <template slot-scope="scope">{{scope.row.name}}</template>
      </el-table-column>
      <el-table-column label="排序" align="center" prop="sort" :formatter="sortFormat" >
        <template slot-scope="scope">{{scope.row.sort}}</template>
      </el-table-column>
      <el-table-column label="是否可用" align="center" prop="status" :formatter="statusFormat">
        <template slot-scope="scope">
          <el-switch
            @change="handleRecommendStatusStatusChange(scope.$index, scope.row)"
            :active-value="1"
            :inactive-value="0"
            v-model="scope.row.status">
          </el-switch>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" :formatter="sortFormat" >
          <template slot-scope="scope"> <span>{{ parseTime(scope.row.createTime) }}</span></template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['shop:orderReturnReason:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['shop:orderReturnReason:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

<!--    批量操作-->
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
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改退货原因对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="原因类型" prop="name">
          <el-input v-model="form.name" placeholder="原因类型" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input v-model="form.sort" placeholder="请输入序号" />
        </el-form-item>
        <el-form-item label="是否启用"  prop="status">
            <el-switch
              v-model="form.status"
              :active-value="1"
              :inactive-value="0"
              >
            </el-switch>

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
import { listOrderReturnReason, getOrderReturnReason, delOrderReturnReason, addOrderReturnReason, updateOrderReturnReason, exportOrderReturnReason } from "@/api/shop/orderReturnReason";
import Treeselect from "@riophae/vue-treeselect";
import "@riophae/vue-treeselect/dist/vue-treeselect.css";
import { updateSecondkillActivity } from '@/api/shop/secondkillActivity'
export default {
  name: "OrderReturnReasonIndex",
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
      // 退货原因表格数据
      orderReturnReasonList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 状态：0-&gt;不启用；1-&gt;启用字典
      idOptions: [],
      // 退货类型字典
      nameOptions: [],
      // 退货类型字典
      sortOptions: [],
      // 状态：0-&gt;不启用；1-&gt;启用字典
      statusOptions: [
        {
          label: '不启用',
          value: 0
        },{
          label: '启用',
          value: 1
        }
      ],
      //复选框选择值
      multipleSelection:[],
      //批量操作下拉框选项
      operates:[
        {
          label: '删除',
          value: 0
        }
      ],
      operateType:null,
      // 添加时间字典
      createTimeOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: null,
        sort: null,
        status: null,
      },
      // 表单参数
      form: {

      },
      // 表单校验
      rules: {
        name: [
          { required: true, message: '请输入原因类型', trigger: 'blur' },
          { max: 100, message: '最大长度为100个字符', trigger: 'blur' }
        ],
        sort:[
          { required: true, message: '排序不可以为空', trigger: 'blur'},
          // { max: 10, message: '不能超过10位数', trigger: 'blur'}
          {validator: (rule, value, callback) =>{
            if(value > 10) {
              callback(new Error('不能超过10位数'))
            } else {
              callback();
            }
          }, trigger: 'blur' }
        ]
      }
    };
  },
  created() {
    this.getList();
    this.getDicts("${column.dictType}").then(response => {
      this.idOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.nameOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.sortOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.statusOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.createTimeOptions = response.data;
    });
  },
  filters: {
    // formatStatus(value){
    //   if (value=='0'){
    //     return '不启用';
    //   }else if (value=='1'){
    //     return '启用';
    //   }
    // },
  },
  methods: {
    /** 查询退货原因列表 */
    getList() {
      this.loading = true;
      listOrderReturnReason(this.queryParams).then(response => {
        this.orderReturnReasonList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 添加时间字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 退货类型字典翻译
    nameFormat(row, column) {
      return this.selectDictLabel(this.nameOptions, row.name);
    },
    // 退货类型字典翻译
    sortFormat(row, column) {
      return this.selectDictLabel(this.sortOptions, row.sort);
    },
    // 状态：0-&gt;不启用；1-&gt;启用字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    // 添加时间字典翻译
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
        name: null,
        sort: null,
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
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.multipleSelection=selection;
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.form.sort=0;
      this.form.status=1;
      this.open = true;
      this.title = "添加退货原因";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getOrderReturnReason(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改退货原因";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateOrderReturnReason(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addOrderReturnReason(this.form).then(response => {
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
      this.$confirm('是否确认删除退货原因编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delOrderReturnReason(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    //是否可用按钮切换事件
    handleRecommendStatusStatusChange(index,row){
      this.updateRecommendStatusStatus(row.id,row.status);
    },
    updateRecommendStatusStatus(ids,status){
      this.$confirm('是否要修改推荐状态?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        updateOrderReturnReason({status:status,id:ids}).then(response=>{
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
    //批量操作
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
      if(this.operateType===0){
        this.$confirm("是否确认删除", "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          delOrderReturnReason(ids).then(response=>{

          });
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
      }else {
        this.$message({
          message: '请选择批量操作类型',
          type: 'warning',
          duration: 1000
        });
      }
    },
    parseTime(time, fm) { // 解析时间  time: 时间戳或者实践对象 fm: 格式 默认是{y}-{m}-{d} {h}:{i}:{s}
      if (arguments.length === 0) {
        return null
      }
      const format = fm || '{y}-{m}-{d} {h}:{i}:{s}'
      let date
      if (typeof time === 'object') {
        date = time
      } else {
        if (('' + time).length === 10) time = parseInt(time) * 1000
        date = new Date(time)
      }
      const formatObj = {
        y: date.getFullYear(),
        m: date.getMonth() + 1,
        d: date.getDate(),
        h: date.getHours(),
        i: date.getMinutes(),
        s: date.getSeconds(),
        a: date.getDay()
      }
      const time_str = format.replace(/{(y|m|d|h|i|s|a)+}/g, (result, key) => {
        let value = formatObj[key]
        if (key === 'a') return ['一', '二', '三', '四', '五', '六', '日'][value - 1]
        if (result.length > 0 && value < 10) {
          value = '0' + value
        }
        return value || 0
      })
      return time_str
    }
  }
};
</script>
<style scoped>
  .btn-add{
    float:right;
  }
  .operate-container{
    margin-bottom: 20px;
  }
</style>

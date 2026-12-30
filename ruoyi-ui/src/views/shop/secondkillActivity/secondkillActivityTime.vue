<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="开始时间" prop="beginTime">
        <el-time-picker clearable size="small" style="width: 200px"
          v-model="queryParams.beginTime"
          type="date"
          value-format="HH:mm:ss"
          placeholder="选择开始时间">
        </el-time-picker>
      </el-form-item>
      <el-form-item label="结束时间" prop="endTime">
        <el-time-picker clearable size="small" style="width: 200px"
          v-model="queryParams.endTime"
          type="date"
          value-format="HH:mm:ss"
          placeholder="选择结束时间">
        </el-time-picker>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable size="small">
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
          v-hasPermi="['shop:secondkillActivityTime:add']"
          :disabled="audit != 0"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['shop:secondkillActivityTime:edit']"
        >修改</el-button>
      </el-col>
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="danger"-->
<!--          icon="el-icon-delete"-->
<!--          size="mini"-->
<!--          :disabled="multiple"-->
<!--          @click="handleDelete"-->
<!--          v-hasPermi="['shop:secondkillActivityTime:remove']"-->
<!--        >删除</el-button>-->
<!--      </el-col>-->
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="secondkillActivityTimeList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="ID" align="center" prop="id" v-if="false"/>
      <el-table-column label="名称" align="center" prop="name" />
      <el-table-column label="开始时间" align="center" prop="beginTime" :formatter="beginTimeFormat"/>
      <el-table-column label="结束时间" align="center" prop="endTime" />
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat"/>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['shop:secondkillActivityTime:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['shop:secondkillActivityTime:remove']"
            :disabled="audit != 0"
          >删除</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit-outline"
            @click="toSecondkillActivityTimeProduct(scope.row)"
            >商品列表</el-button>
          <el-button
            v-if="scope.row.status === stopped"
            size="mini"
            type="text"
            icon="el-icon-check"
            @click="handleChangeStatus(scope.row, begun)"
          >继续</el-button>
          <el-button
            v-if="scope.row.status === begun"
            size="mini"
            type="text"
            icon="el-icon-close"
            @click="handleChangeStatus(scope.row, stopped)"
          >暂停</el-button>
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

    <!-- 添加或修改秒殺活動時間对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入名稱" :disabled="audit != 0"/>
        </el-form-item>
        <el-form-item label="开始时间" prop="beginTime">
          <el-time-picker clearable size="small" style="width: 200px"
            v-model="form.beginTime"
            type="date"
            value-format="HH:mm:ss"
            placeholder="选择开始时间" :disabled="audit != 0">
          </el-time-picker>
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-time-picker clearable size="small" style="width: 200px"
            v-model="form.endTime"
            type="date"
            value-format="HH:mm:ss"
            placeholder="选择结束时间" :disabled="audit != 0">
          </el-time-picker>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick :disabled="audit != 0">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listSecondkillActivityTime, getSecondkillActivityTime, delSecondkillActivityTime, addSecondkillActivityTime, updateSecondkillActivityTime, exportSecondkillActivityTime } from "@/api/shop/secondkillActivityTime";
import { getSecondkillActivity } from "@/api/shop/secondkillActivity";

export default {
  name: "SecondkillActivityTime",
  data() {
    const endTimeVal = (rule, value, callback) => {
      if(value == "" || typeof value == 'undefined' || value == null){
        callback(new Error('结束时间不能为空'));
      }else{
        const endTime = value.replace(new RegExp(":","g"),"");
        const beginTime = this.form.beginTime.replace(new RegExp(":","g"),"");
        if (parseInt(beginTime) >= parseInt(endTime)) {
          callback(new Error('开始时间不能大于结束时间'));
        }
      }

      callback();
    };
    return {
      audit: 0,
      notStart: '0',
      //开启
      begun: '1',
      // 已暫停
      stopped: '2',
      // 已结束
      endStatus: '3',
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      names: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 秒殺活動時間表格数据
      secondkillActivityTimeList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // ID字典
      idOptions: [],
      // 名稱字典
      nameOptions: [],
      // 開始時間字典
      beginTimeOptions: [],
      // 結束時間字典
      endTimeOptions: [],
      // 状态字典
      statusOptions: [],
      // 秒殺活動字典
      activityIdOptions: [],
      // 創建時間字典
      createTimeOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: null,
        beginTime: null,
        endTime: null,
        status: null,
        activityId: null,
        activityId: null,
        beginTimeStr: null,
        endTimeStr: null,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        name: [{
          required: true,
          message: '名称不能为空和不能超过50个字符串',
          trigger: 'blur',
          max: 50
        }],
        beginTime: [{
          required: true,
          message: '开始时间不能为空',
          trigger: 'blur'
        }],
        endTime: [{
          required: true,
          validator:endTimeVal,
          trigger: 'blur'
        }]
      },
    };
  },
  beforeRouteLeave (to, from, next) {
    if (from.name === 'secondkillActivityTime'){
      from.meta.isUseCache = false;
    }
    if (to.name === 'SeckillActivity') {
      to.meta.isUseCache = true;
    }
    next();
  },
  // list组价的activated钩子
  activated() {
    // isUseCache为false时才重新刷新获取数据
    // 因为对list使用keep-alive来缓存组件，所以默认是会使用缓存数据的
    if (!this.$route.meta.isUseCache) {
      this.getList();
      this.getDicts("second_activity_time").then(response => {
        this.statusOptions = response.data;
      });
      this.resetQuery();
    }
  },
  created() {
    // this.getList();
    // this.getDicts("second_activity_time").then(response => {
    //   this.statusOptions = response.data;
    // });
  },
  methods: {
    handleChangeStatus(row,status){
      let params = {
        id: row.id,
        status: status
      };
      let formData = new FormData();
      formData.append("id",row.id);
      formData.append("status",status);
      let statusMsg;
      if (status === this.begun) {
        statusMsg = "已开始"
      } else {
        statusMsg = "已暂停"
      }
      const ids = row.id || this.ids;
      this.$confirm("是否确认将秒杀活动时间段编号为" + ids + "的状态改为:" + statusMsg + '?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return updateSecondkillActivityTime(params);
      }).then(() => {
        this.getList();
        this.msgSuccess("修改成功");
      })
    },
    toSecondkillActivityTimeProduct(row){
      const id = row.id;
      this.$router.push({
        path: `/secondkillActivity/secondkillActivityTimeProduct/${id}`
      })
    },
    /** 查询秒殺活動時間列表 */
    getList() {
      this.loading = true;
      this.queryParams.activityId = this.$route.params.id;
      this.queryParams.endTimeStr = this.queryParams.endTime;
      this.queryParams.beginTimeStr = this.queryParams.beginTime;
      listSecondkillActivityTime(this.queryParams).then(response => {
        this.secondkillActivityTimeList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
      getSecondkillActivity(this.queryParams.activityId).then(response => {
        this.audit = response.data.auditStatus;
      })
    },
    // ID字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 名稱字典翻译
    nameFormat(row, column) {
      return this.selectDictLabel(this.nameOptions, row.name);
    },
    // 開始時間字典翻译
    beginTimeFormat(row, column) {
      if(row.beginTime == null || !row.beginTime){
        return "00:00:00"
      }
      return row.beginTime;
    },
    // 結束時間字典翻译
    endTimeFormat(row, column) {
      return this.selectDictLabel(this.endTimeOptions, row.endTime);
    },
    // 状态字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    // 秒殺活動字典翻译
    activityIdFormat(row, column) {
      return this.selectDictLabel(this.activityIdOptions, row.activityId);
    },
    // 創建時間字典翻译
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
        beginTime: null,
        endTime: null,
        status: null,
        activityId: null,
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
      this.names = selection.map(item => item.name)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加秒杀活动时间";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getSecondkillActivityTime(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改秒杀活动时间";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateSecondkillActivityTime(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            this.form.activityId = this.$route.params.id;
            addSecondkillActivityTime(this.form).then(response => {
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
      const names = row.name || this.names
      this.$confirm('是否确认删除秒杀活动时间名称为"' + names + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delSecondkillActivityTime(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有秒杀活动时间数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportSecondkillActivityTime(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    }
  }
};
</script>

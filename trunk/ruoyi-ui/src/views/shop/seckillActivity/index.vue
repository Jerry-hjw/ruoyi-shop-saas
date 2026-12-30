<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="標題" prop="title">
        <el-input
          v-model="queryParams.title"
          placeholder="请输入標題"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="開始時間" prop="beginTime">
        <el-date-picker clearable size="small" style="width: 200px"
          v-model="queryParams.beginTime"
          type="datetime"
          value-format="yyyy-MM-dd HH:mm:ss"
          placeholder="选择開始時間">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="結束時間" prop="endTime">
        <el-date-picker clearable size="small" style="width: 200px"
          v-model="queryParams.endTime"
          type="datetime"
          value-format="yyyy-MM-dd HH:mm:ss"
          placeholder="选择結束時間">
        </el-date-picker>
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
      <el-form-item label="排序" prop="sort">
        <el-input
          v-model="queryParams.sort"
          placeholder="请输入排序"
          clearable
          size="small"
          type="number"
          @keyup.enter.native="handleQuery"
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
          v-hasPermi="['shop:seckillActivity:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['shop:seckillActivity:remove']"
        >删除</el-button>
      </el-col>
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="seckillActivityList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="ID" align="center" prop="id" v-if="false"/>
      <el-table-column label="標題" align="center" prop="title"  />
      <el-table-column label="開始時間" align="center" prop="beginTime" width="180"/>

      <el-table-column label="結束時間" align="center" prop="endTime" width="180"/>
      <el-table-column label="LOGO" align="center" prop="logo" >
        <template slot-scope="scope">
          <span><img style="width:180px;height:100px;" :src=getFilePath(scope.row.logo)></span>
        </template>
      </el-table-column>
      <el-table-column label="活動大圖" align="center" prop="bigPic" >
        <template slot-scope="scope">
          <span><img style="width:180px;height:100px;" :src=getFilePath(scope.row.bigPic)></span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat"/>
      <el-table-column label="排序" align="center" prop="sort" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            v-if="scope.row.status != endStatus && scope.row.status != begun"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['shop:seckillActivity:edit']"
          >修改</el-button>
          <el-button
            v-if="scope.row.status != begun"
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['shop:seckillActivity:remove']"
          >删除</el-button>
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
          >结束</el-button>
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

    <!-- 添加或修改seckillActivity对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="標題" prop="title">
          <el-input v-model="form.title" placeholder="请输入標題" />
        </el-form-item>
        <el-form-item label="開始時間" prop="beginTime">
          <el-date-picker clearable size="small" style="width: 200px"
            v-model="form.beginTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="选择開始時間">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="結束時間" prop="endTime">
          <el-date-picker clearable size="small" style="width: 200px"
            v-model="form.endTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="选择結束時間">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="LOGO">
          <el-upload  action="#"
                      :show-file-list="false"
                      :before-upload="beforeUploadLogoImg"
                      :http-request="requestUploadLogoImg">
            <img v-if="logoImg" :src="logoImg" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
          </el-upload>
        </el-form-item>
        <el-form-item label="活動大圖" prop="bigPic">
          <el-upload  action="#"
                      :show-file-list="false"
                      :before-upload="beforeUploadBigPicImg"
                      :http-request="requestUploadBigPicImg">
            <img v-if="bigPicImg" :src="bigPicImg" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
          </el-upload>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input v-model="form.sort" placeholder="请输入排序" type="number"/>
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
import { listSeckillActivity, getSeckillActivity, delSeckillActivity, addSeckillActivity, updateSeckillActivity, exportSeckillActivity,changeStatus } from "@/api/shop/seckillActivity";

export default {
  name: "SeckillActivity",
  data() {
    return {
      begun: '1',
      // 已暫停
      stopped: '2',
      // 已结束
      endStatus: '3',
      logoImg: undefined,
      bigPicImg: undefined,
      logoFiles:null,
      bigPicFiles:null,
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
      // seckillActivity表格数据
      seckillActivityList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // ID字典
      idOptions: [],
      // 標題字典
      titleOptions: [],
      // 開始時間字典
      beginTimeOptions: [],
      // 結束時間字典
      endTimeOptions: [],
      // LOGO字典
      logoOptions: [],
      // 活動大圖字典
      bigPicOptions: [],
      // 状态字典
      statusOptions: [],
      // 排序字典
      sortOptions: [],
      // 創建時間字典
      createTimeOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        title: null,
        beginTime: null,
        endTime: null,
        logo: null,
        bigPic: null,
        status: null,
        sort: null,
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
    this.getDicts("seckill_activity_status").then(response => {
      this.statusOptions = response.data;

    });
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
        statusMsg = "已開始"
      } else {
        statusMsg = "已結束"
      }
      const ids = row.id || this.ids;
      this.$confirm("是否確認將秒殺活動編號為" + ids + "的状态改為:" + statusMsg + '?', "警告", {
        confirmButtonText: "確定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return updateSeckillActivity(formData);
      }).then(() => {
        this.getList();
        this.msgSuccess("修改成功");
      })
    },
    openLoading() {
      this.loadingImg = this.$loading({
        lock: true,
        text: this.$t('tablecol.common_read'),
        spinner: "el-icon-loading",
        background: "rgba(0, 0, 0, 0.7)"
      });
    },
    getFilePath(data){
      return data?process.env.VUE_APP_BASE_API + data:null;
    },
    beforeUploadLogoImg(file) {
      this.openLoading();
      var fileMaxSize = parseFloat(this.fileMaxSize);
      if (file.type.indexOf("image/") == -1) {
        this.msgError(this.$t('tablecol.cms_posterNews_uploadError'));
      }else if(file.size > fileMaxSize * 1024 * 1024){
        this.msgError(this.$t('tablecol.cms_posterNews_uploadTip')+fileMaxSize.toString() + "M");
      } else {
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = () => {
          this.logoImg = reader.result;
        };
      }
      this.loadingImg.close();
    },
    requestUploadLogoImg(file) {
      this.logoFiles = file.file;
    },
    beforeUploadBigPicImg(file) {
      this.openLoading();
      var fileMaxSize = parseFloat(this.fileMaxSize);
      if (file.type.indexOf("image/") == -1) {
        this.msgError(this.$t('tablecol.cms_posterNews_uploadError'));
      }else if(file.size > fileMaxSize * 1024 * 1024){
        this.msgError(this.$t('tablecol.cms_posterNews_uploadTip')+fileMaxSize.toString() + "M");
      } else {
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = () => {
          this.bigPicImg = reader.result;
        };
      }
      this.loadingImg.close();
    },
    requestUploadBigPicImg(file) {
      this.bigPicFiles = file.file;
    },
    /** 查询seckillActivity列表 */
    getList() {
      this.loading = true;
      listSeckillActivity(this.queryParams).then(response => {
        this.seckillActivityList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // ID字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 標題字典翻译
    titleFormat(row, column) {
      return this.selectDictLabel(this.titleOptions, row.title);
    },
    // 開始時間字典翻译
    beginTimeFormat(row, column) {
      return this.selectDictLabel(this.beginTimeOptions, row.beginTime);
    },
    // 結束時間字典翻译
    endTimeFormat(row, column) {
      return this.selectDictLabel(this.endTimeOptions, row.endTime);
    },
    // LOGO字典翻译
    logoFormat(row, column) {
      return this.selectDictLabel(this.logoOptions, row.logo);
    },
    // 活動大圖字典翻译
    bigPicFormat(row, column) {
      return this.selectDictLabel(this.bigPicOptions, row.bigPic);
    },
    // 状态字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    // 排序字典翻译
    sortFormat(row, column) {
      return this.selectDictLabel(this.sortOptions, row.sort);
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
        title: null,
        beginTime: null,
        endTime: null,
        logo: null,
        bigPic: null,
        status: "0",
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
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.logoImg = undefined;
      this.bigPicImg = undefined;
      this.logoFiles = null;
      this.bigPicFiles = null;
      this.open = true;
      this.title = "添加秒殺活動";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      this.logoFiles = null;
      this.bigPicFiles = null;
      const id = row.id || this.ids
      getSeckillActivity(id).then(response => {
        this.form = response.data;
        this.logoImg = this.getFilePath(this.form.logo);
        this.bigPicImg = this.getFilePath(this.form.bigPic);
        this.open = true;
        this.title = "修改秒殺活動";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        let formData = new FormData();
        formData.append("title",this.form.title);
        formData.append("beginTime",this.form.beginTime);
        formData.append("endTime",this.form.endTime);
        formData.append("sort",this.form.sort);
        formData.append("logoFiles",this.logoFiles);
        formData.append("bigPicFiles",this.bigPicFiles);
        if (valid) {
          if (this.form.id != null) {
            formData.append("id",this.form.id);
            updateSeckillActivity(formData).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addSeckillActivity(formData).then(response => {
              console.log("this.form.id(add):" + this.form.id);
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
      this.$confirm('是否确认删除秒殺活動编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delSeckillActivity(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有秒殺活動数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportSeckillActivity(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    }
  }
};
</script>

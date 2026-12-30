<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
<!--      <el-form-item label="海报保存地址" prop="filePath">-->
<!--        <el-input-->
<!--          v-model="queryParams.filePath"-->
<!--          placeholder="请输入海报保存地址"-->
<!--          clearable-->
<!--          size="small"-->
<!--          @keyup.enter.native="handleQuery"-->
<!--        />-->
<!--      </el-form-item>-->
<!--      <el-form-item label="消息内容" prop="message">-->
<!--        <el-input-->
<!--          v-model="queryParams.message"-->
<!--          placeholder="请输入消息内容"-->
<!--          clearable-->
<!--          size="small"-->
<!--          @keyup.enter.native="handleQuery"-->
<!--        />-->
<!--      </el-form-item>-->
      <el-form-item :label="$t('tablecol.cms_posterNews_order')" prop="sequence">
        <el-input
          v-model="queryParams.sequence"
          :placeholder="$t('tablecol.cms_posterNews_orderTips')"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item :label="$t('tablecol.cms_news_status')" prop="status">
        <el-select v-model="queryParams.status" :placeholder="$t('tablecol.common_choice')" filterable clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
<!--      <el-form-item label="发布时间" prop="beginTime">-->
<!--        <el-date-picker clearable size="small" style="width: 200px"-->
<!--          v-model="queryParams.beginTime"-->
<!--          type="date"-->
<!--          value-format="yyyy-MM-dd"-->
<!--          placeholder="选择发布时间">-->
<!--        </el-date-picker>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="下架时间" prop="endTime">-->
<!--        <el-date-picker clearable size="small" style="width: 200px"-->
<!--          v-model="queryParams.endTime"-->
<!--          type="date"-->
<!--          value-format="yyyy-MM-dd"-->
<!--          placeholder="选择下架时间">-->
<!--        </el-date-picker>-->
<!--      </el-form-item>-->
      <el-form-item :label="$t('tablecol.cms_news_on')" prop="releaseTimes">
        <el-date-picker type="datetimerange" v-model="releaseTimes" format="yyyy-MM-dd HH:mm:ss"
                        value-format="yyyy-MM-dd HH:mm:ss" :style="{width: '100%'}" :start-placeholder="$t('tablecol.cms_posterNews_onStart')"
                        :end-placeholder="$t('tablecol.cms_posterNews_onEnd')" :range-separator="$t('tablecol.cms_posterNews_to')" clearable></el-date-picker>
      </el-form-item>
      <el-form-item :label="$t('tablecol.cms_news_off')" prop="offShelfTimes">
        <el-date-picker type="datetimerange" v-model="offShelfTimes" format="yyyy-MM-dd HH:mm:ss"
                        value-format="yyyy-MM-dd HH:mm:ss" :style="{width: '100%'}" :start-placeholder="$t('tablecol.cms_posterNews_offStart')"
                        :end-placeholder="$t('tablecol.cms_posterNews_offEnd')" :range-separator="$t('tablecol.cms_posterNews_to')" clearable></el-date-picker>
      </el-form-item>
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">{{$t('tablecol.common_search')}}</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">{{$t('tablecol.common_reset')}}</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['cms:posterNews:add']"
        >{{$t('tablecol.common_add')}}</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['cms:posterNews:edit']"
        >{{$t('tablecol.common_edit')}}</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['cms:posterNews:remove']"
        >{{$t('tablecol.common_delete')}}</el-button>
      </el-col>
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="warning"-->
<!--          icon="el-icon-download"-->
<!--          size="mini"-->
<!--          @click="handleExport"-->
<!--          v-hasPermi="['system:posterNews:export']"-->
<!--            >导出</el-button>-->
<!--      </el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>


    <el-table v-loading="loading" :data="posterNewsList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column :label="$t('tablecol.cms_news_number')" align="center" prop="id" />
<!--      <el-table-column label="海报" align="center" prop="filePath" />-->
      <el-table-column :label="$t('tablecol.cms_posterNews_message')" align="center" prop="message"/>
      <el-table-column :label="$t('tablecol.cms_posterNews_order')" align="center" prop="sequence"/>
      <el-table-column :label="$t('tablecol.common_status')" align="center" :formatter="statusFormat" prop="status"/>
      <el-table-column :label="$t('tablecol.cms_news_on')" align="center" prop="beginTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.beginTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="$t('tablecol.cms_news_off')" align="center" prop="endTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.endTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="$t('tablecol.cms_posterNews_picture')" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <span><img style="width:180px;height:100px;" :src=getFilePath(scope.row.filePath)></span>
        </template>
      </el-table-column>
      <el-table-column :label="$t('tablecol.common_operation')" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
<!--          <el-button-->
<!--            size="mini"-->
<!--            type="text"-->
<!--            icon="el-icon-edit"-->
<!--            @click="editCropper(scope.row)"-->
<!--            v-hasPermi="['cms:posterNews:preview']"-->
<!--          >预览</el-button>-->
          <el-button
            v-if="scope.row.status === stopped"
            size="mini"
            type="text"
            icon="el-icon-check"
            @click="handleChangeStatus(scope.row, begun)"
            v-hasPermi="['cms:posterNews:changeStatus']"
          >{{$t('tablecol.cms_news_continue')}}</el-button>
          <el-button
            v-if="scope.row.status === begun"
            size="mini"
            type="text"
            icon="el-icon-close"
            @click="handleChangeStatus(scope.row, stopped)"
            v-hasPermi="['cms:posterNews:changeStatus']"
          >{{$t('tablecol.cms_news_stop')}}</el-button>
          <el-button
            v-if="scope.row.status !== begun && scope.row.status !== endStatus"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['cms:posterNews:edit']"
          >{{$t('tablecol.common_edit')}}</el-button>
          <el-button
            v-if="scope.row.status !== begun"
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['cms:posterNews:remove']"
          >{{$t('tablecol.common_delete')}}</el-button>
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

    <!-- 添加或修改【请填写功能名称】对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item :label="$t('tablecol.cms_posterNews_upload')" prop="filePaths" id="filePaths">
          <input type="hidden" v-model="form.filePaths" value="1"/>
          <el-upload  action="#" ref="filePaths"
                      :show-file-list="false"
                      :before-upload="beforeUpload"
                      :on-success="handleAvatarSuccess"
                      :http-request="requestUpload">
            <img v-if="options.img" :src="options.img" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
          </el-upload>
          <div style="color: #c03639">{{this.$t('tablecol.cms_posterNews_uploadBeforeTips')}}{{ fileMaxSize }}{{this.$t('tablecol.cms_posterNews_uploadAfterTips')}}</div>
        </el-form-item>
        <el-form-item :label="$t('tablecol.cms_posterNews_order')" prop="sequence">
          <el-input v-model="form.sequence" :placeholder="$t('tablecol.cms_posterNews_orderTips')" />
        </el-form-item>
        <el-form-item :label="$t('tablecol.cms_posterNews_message')" prop="message">
          <el-input v-model="form.message" :placeholder="$t('tablecol.cms_posterNews_messageTips')" />
        </el-form-item>
        <el-form-item :label="$t('tablecol.cms_news_on')" prop="beginTime" v-if="form.status != 2">
          <el-date-picker type="datetime" v-model="form.beginTime" format="yyyy-MM-dd HH:mm:ss"
                          value-format="yyyy-MM-dd HH:mm:ss" :style="{width: '100%'}" :placeholder="$t('tablecol.cms_news_onTips')" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item :label="$t('tablecol.cms_news_off')" prop="endTime">
          <el-date-picker type="datetime" v-model="form.endTime" format="yyyy-MM-dd HH:mm:ss"
                          value-format="yyyy-MM-dd HH:mm:ss" :style="{width: '100%'}" :placeholder="$t('tablecol.cms_news_offTips')" clearable>
          </el-date-picker>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>{{$t('tablecol.common_sure')}}</el-button>
        <el-button @click="cancel">{{$t('tablecol.common_cancel')}}</el-button>
      </div>
    </el-dialog>

    <el-dialog :title="title" :visible.sync="imgPreview"  width="650px" append-to-body @opened="modalOpened">
      <div class="">
        <img :src="options.filePath" width="600px" height="300px"/>
      </div>
    </el-dialog>

  </div>
</template>

<script>
  import {
    listPosterNews,
    getPosterNews,
    delPosterNews,
    addPosterNews,
    updatePosterNews,
    exportPosterNews,
    changeStatus
  } from "@/api/cms/posterNews";
  import {getConfigTypeList, getSysConfigByConfigKey} from "@/api/system/config";
import store from "@/store";

export default {
  name: "PosterNews",
  data() {
    const endTimeVal = (rule, value, callback) => {
      if(value == "" || typeof value == 'undefined'){
        callback(new Error(this.$t('tablecol.cms_posterNews_endTimeNoEmpty')));
      }else{
        var endTime = value.replace(new RegExp("-","g"),"").replace(new RegExp(" ","g"),"").replace(new RegExp(":","g"),"");
        var beginTime = this.form.beginTime.replace(new RegExp("-","g"),"").replace(new RegExp(" ","g"),"").replace(new RegExp(":","g"),"");
        console.log("endTime",endTime)
        console.log("beginTime",beginTime)
        if (parseInt(beginTime) >= parseInt(endTime)) {
          callback(new Error(this.$t('tablecol.cms_posterNews_endTimeVal')));
        }
      }

      callback();
    };
    return {
      // 已開始
      begun: '1',
      // 已暫停
      stopped: '2',
      // 已结束
      endStatus: '3',
      // 遮罩层
      loading: true,
      //图片遮罩层
      loadingImg: true,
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
      // 【请填写功能名称】表格数据
      posterNewsList: [],
      // 街市消息状态数据字典
      statusOptions: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      imgPreview: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        filePath: undefined,
        message: undefined,
        sequence: undefined,
        status: undefined,
        beginTime: "",
        endTime: "",
        releaseTimeBegin: "",
        offShelfTimeBegin: "",
        releaseTimeEnd: "",
        offShelfTimeEnd: "",
      },
      releaseTimes: undefined,
      offShelfTimes: undefined,
      options: {
        img: store.getters.avatar, //裁剪图片的地址
        // autoCrop: true, // 是否默认生成截图框
        // autoCropWidth: 200, // 默认生成截图框宽度
        // autoCropHeight: 200, // 默认生成截图框高度
        // fixedBox: true // 固定截图框大小 不允许改变
      },
      files:null,
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        sequence: [{
          required: true,
          message: this.$t('tablecol.cms_posterNews_sequenceNoEmpty'),
          trigger: 'blur'
        }],
        message: [{
          max: 100,
          message: this.$t('tablecol.common_max_remark_100'),
          trigger: "blur"
        }],
        beginTime: [{
          required: true,
          message: this.$t('tablecol.cms_posterNews_beginTimeNoEmpty'),
          trigger: 'blur'
        }],
        endTime: [{
          required: true,
          validator:endTimeVal,
          trigger: 'blur'
        }],
        filePaths: [{
          required: true,
          message: this.$t('tablecol.common_pictureNoEmpty'),
          trigger: 'blur'
        }]
      },
      fileMaxSize:"1"
    };
  },
  created() {
    this.queryParams.status = '1';
    this.getList();
    this.getDicts("cms_poster_status").then(response => {
      this.statusOptions = response.data;
      this.queryParams.status = this.statusOptions[1].dictValue;
    });
    this.getSysConfigByConfigKey({"configType":"file.config","configKey":"file.max.size"});
  },
  methods: {
    /** 修改狀態 **/
    handleChangeStatus(row, newStatus) {
      let params = {
        id: row.id,
        newStatus: newStatus
      };

      let statusMsg;
      if (newStatus === this.begun) {
        statusMsg = this.$t('tablecol.cms_news_doing')
      } else {
        statusMsg = this.$t('tablecol.cms_news_stopping')
      }
      const ids = row.id || this.ids;
      this.$confirm(this.$t('tablecol.cms_posterNews_stopTips') + ids + this.$t('tablecol.cms_news_stopTip') + statusMsg + '?', this.$t('tablecol.common_warning'), {
        confirmButtonText: this.$t('tablecol.common_sure'),
        cancelButtonText: this.$t('tablecol.common_cancel'),
        type: "warning"
      }).then(function() {
        return changeStatus(params);
      }).then(() => {
        this.getList();
        this.msgSuccess(this.$t('tablecol.common_editSuc'));
      })
    },
    /** 查询【请填写功能名称】列表 */
    getList() {
      this.loading = true;
      if(this.releaseTimes != undefined){
        this.queryParams.releaseTimeBegin = this.releaseTimes[0]
        this.queryParams.releaseTimeEnd = this.releaseTimes[1]
      }
      if(this.offShelfTimes != undefined){
        this.queryParams.offShelfTimeBegin = this.offShelfTimes[0]
        this.queryParams.offShelfTimeEnd = this.offShelfTimes[1]
      }
      console.log("this.queryParams:",this.queryParams)
      console.log(this.queryParams)
      listPosterNews(this.queryParams).then(response => {
        this.posterNewsList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        id: undefined,
        filePath: undefined,
        filePaths: undefined,
        message: '',
        sequence: undefined,
        status: "0",
        createTime: undefined,
        beginTime: undefined,
        endTime: undefined,
        releaseTimes:undefined,
        offShelfTimes:undefined,

      };
      this.resetForm("form");
      if(this.files != null){
        this.$refs.filePaths.clearFiles();
      }
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.queryParams.releaseTimeBegin = undefined;
      this.queryParams.releaseTimeEnd = undefined;
      this.queryParams.offShelfTimeBegin = undefined;
      this.queryParams.offShelfTimeEnd = undefined;
      this.beginTime = undefined;
      this.releaseTimes = undefined;
      this.offShelfTimes = undefined;
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!=1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.options.img = '';
      this.title = this.$t('tablecol.cms_posterNews_add');
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      this.files = null;
      getPosterNews(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.options.img = process.env.VUE_APP_BASE_API + response.data.filePath;
        this.title = this.$t('tablecol.cms_posterNews_edit');
      });

    },
    /** 提交按钮 */
    submitForm: function() {
      let formData = new FormData();
      if(!this.form.message){
        this.form.message = '';
      }
      formData.append("message", this.form.message);
      formData.append("sequence", this.form.sequence);
      formData.append("status", this.form.status);
      formData.append("beginTime", this.form.beginTime);
      formData.append("endTime", this.form.endTime);
      formData.append("filePaths", this.files);

      this.rules.filePaths[0].required = false;
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != undefined) {
            formData.append("idStr", this.form.id);
            for (var value of formData.values()){
              console.log(typeof value + ":" + value)
            }
            updatePosterNews(formData).then(response => {
              if (response.code === 200) {
                this.msgSuccess(this.$t('tablecol.common_editSuc'));
                this.open = false;
                this.getList();
              }
            });
          } else {
            if(this.files == null){
              this.msgError(this.$t('tablecol.common_pictureNoEmpty'));
              return false;
            }
            addPosterNews(formData).then(response => {
              if (response.code === 200) {
                this.msgSuccess(this.$t('tablecol.common_addSuccess'));
                this.open = false;
                this.getList();
              }
            });
          }
          this.files = null;
        }
      });
      this.rules.filePaths[0].required = true;
    },
    /** 刪除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm(this.$t('tablecol.cms_posterNews_delete') + ids + this.$t('tablecol.common_deleteTipsAfter'), this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function() {
          return delPosterNews(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess(this.$t('tablecol.common_deleteSuccess'));
        }).catch(function() {});
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm(this.$t('tablecol.cms_posterNews_export'), this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function() {
          return exportPosterNews(queryParams);
        }).then(response => {
          this.download(response.msg);
        }).catch(function() {});
    },
    //
    editCropper(options) {
      if(options.filePath.indexOf(process.env.VUE_APP_BASE_API) == -1){
        options.filePath = process.env.VUE_APP_BASE_API + options.filePath;
      }
      this.options = options;
      this.imgPreview = true;
    },
    // 打开弹出层结束时的回调
    modalOpened() {
      this.visible = true;
    },
    // 打开加载层
    openLoading() {
      this.loadingImg = this.$loading({
        lock: true,
        text: this.$t('tablecol.common_read'),
        spinner: "el-icon-loading",
        background: "rgba(0, 0, 0, 0.7)"
      });
    },
    // 上传预处理
    beforeUpload(file) {
      this.openLoading();
      console.log(file)
      var fileMaxSize = parseFloat(this.fileMaxSize);
      console.log("filesize:",this.fileMaxSize)
      if (file.type.indexOf("image/") == -1) {
        this.msgError(this.$t('tablecol.cms_posterNews_uploadError'));
      }else if(file.size > fileMaxSize * 1024 * 1024){
        this.msgError(this.$t('tablecol.cms_posterNews_uploadTip')+fileMaxSize.toString() + "M");
      } else {
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = () => {
          this.options.img = reader.result;
        };
      }
      this.loadingImg.close();
    },
    // 覆盖默认的上传行为
    requestUpload(file) {
      console.log("files:" + file)
      this.files = file.file;
    },
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    handleAvatarSuccess(res, file) {
      this.options.img = URL.createObjectURL(file.raw);
    },
    getSysConfigByConfigKey(query){
      getSysConfigByConfigKey(query).then(response => {
        if(response.msg != ""){
          console.log(response.msg)
          this.fileMaxSize = response.msg
        }
        }
      );
    },
    getFilePath(data){
      return data?process.env.VUE_APP_BASE_API + data:null;
    }
  }
};
</script>

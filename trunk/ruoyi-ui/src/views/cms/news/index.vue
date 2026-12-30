<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" v-show="showSearch" :inline="true" label-width="68px">
      <el-form-item :label="$t('tablecol.market_street_name')" prop="streetId">
        <el-select v-model="queryParams.streetId" :placeholder="$t('tablecol.common_choice')" filterable clearable size="small">
          <el-option
            v-for="dict in streets"
            :key="dict.id"
            :value="dict.id"
            :label="dict.nameZh"
          />
        </el-select>
      </el-form-item>
      <el-form-item :label="$t('tablecol.cms_news_title')" prop="title">
        <el-input
          v-model="queryParams.title"
          :placeholder="$t('tablecol.cms_news_titleTips')"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item :label="$t('tablecol.cms_news_status')" prop="status">
        <el-select v-model="queryParams.status" :placeholder="$t('tablecol.common_choice')" filterable clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item :label="$t('tablecol.cms_news_on')" prop="beginTime">
        <el-date-picker clearable size="small" style="width: 200px"
          v-model="queryParams.beginTime"
          type="datetime"
          value-format="yyyy-MM-dd HH:mm:ss"
          :placeholder="$t('tablecol.cms_news_onTips')">
        </el-date-picker>
      </el-form-item>
      <el-form-item :label="$t('tablecol.cms_news_off')" prop="endTime">
        <el-date-picker clearable size="small" style="width: 200px"
          v-model="queryParams.endTime"
          type="datetime"
          value-format="yyyy-MM-dd HH:mm:ss"
          :placeholder="$t('tablecol.cms_news_offTips')">
        </el-date-picker>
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
          v-hasPermi="['cms:news:add']"
        >{{$t('tablecol.common_add')}}</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['cms:news:edit']"
        >{{$t('tablecol.common_edit')}}</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['cms:news:remove']"
        >{{$t('tablecol.common_delete')}}</el-button>
      </el-col>
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="warning"-->
<!--          icon="el-icon-download"-->
<!--          size="mini"-->
<!--          @click="handleExport"-->
<!--          v-hasPermi="['cms:news:export']"-->
<!--        >{{$t('tablecol.common_export')}}</el-button>-->
<!--      </el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="newsList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column :label="$t('tablecol.cms_news_number')" align="center" prop="id" />
      <el-table-column :label="$t('tablecol.cms_news_titleZh')" align="center" prop="title" :show-overflow-tooltip="true" width="120px"/>
      <el-table-column :label="$t('tablecol.cms_news_titleEn')" align="center" prop="titleEn" :show-overflow-tooltip="true" width="120px"/>
      <el-table-column :label="$t('tablecol.cms_news_titlePt')" align="center" prop="titlePt" :show-overflow-tooltip="true" width="120px"/>
      <el-table-column :label="$t('tablecol.market_street_name')" align="center" prop="streetId"  width="120px"/>
      <el-table-column :label="$t('tablecol.cms_news_contentZh')" align="center" prop="message"  :show-overflow-tooltip="true" width="120px"/>
      <el-table-column :label="$t('tablecol.cms_news_contentEn')" align="center" prop="messageEn"  :show-overflow-tooltip="true" width="120px"/>
      <el-table-column :label="$t('tablecol.cms_news_contentPt')" align="center" prop="messagePt"  :show-overflow-tooltip="true" width="120px"/>
      <el-table-column :label="$t('tablecol.cms_news_status')" align="center" :formatter="statusFormat" prop="status" />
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
      <el-table-column :label="$t('tablecol.cms_news_updateTime')" align="center" prop="updateTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.updateTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="$t('tablecol.cms_news_updateBy')" align="center" prop="updateBy" :show-overflow-tooltip="true" width="120px"/>
      <el-table-column :label="$t('tablecol.common_operation')" align="center" class-name="small-padding fixed-width" width="200px">
        <template slot-scope="scope">
          <el-button
            v-if="scope.row.status === stopped"
            size="mini"
            type="text"
            icon="el-icon-check"
            @click="handleChangeStatus(scope.row, begun)"
            v-hasPermi="['cms:news:changeStatus']"
          >{{$t('tablecol.cms_news_continue')}}</el-button>
          <el-button
            v-if="scope.row.status === begun"
            size="mini"
            type="text"
            icon="el-icon-close"
            @click="handleChangeStatus(scope.row, stopped)"
            v-hasPermi="['cms:news:changeStatus']"
          >{{$t('tablecol.cms_news_stop')}}</el-button>
          <el-button
            v-if="scope.row.status !== begun && scope.row.status !== endStatus"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['cms:news:edit']"
          >{{$t('tablecol.common_edit')}}</el-button>
          <el-button
            v-if="scope.row.status !== begun"
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['cms:news:remove']"
          >{{$t('tablecol.common_delete')}}</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleDetails(scope.row)"
            v-has-permi="['cms:news:details']"
          >{{$t('tablecol.common_detail')}}</el-button>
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
    <el-dialog :title="title" :visible.sync="open" width="780px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item :label="$t('tablecol.cms_news_add')" style="display: none">
          <el-radio-group v-model="form.status">
            <el-radio
              v-for="dict in statusOptions"
              :key="dict.code"
              :label="dict.name"
            >{{dict.name}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="$t('tablecol.market_street_name')" prop="streetId" label-width="91px">
          <el-select v-model="form.streetId" :placeholder="$t('tablecol.common_choice')" filterable clearable size="small">
            <el-option
              v-for="dict in streets"
              :key="dict.id"
              :value="dict.id"
              :label="dict.nameZh"
            />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('tablecol.cms_news_on')" prop="beginTime" v-if="form.status != 2" label-width="91px">
          <el-date-picker clearable size="small" style="width: 200px"
                          v-model="form.beginTime"
                          type="datetime"
                          value-format="yyyy-MM-dd HH:mm:ss"
                          :placeholder="$t('tablecol.cms_news_onTips')">
          </el-date-picker>
        </el-form-item>
        <el-form-item :label="$t('tablecol.cms_news_off')" prop="endTime" label-width="91px">
          <el-date-picker clearable size="small" style="width: 200px"
                          v-model="form.endTime"
                          type="datetime"
                          value-format="yyyy-MM-dd HH:mm:ss"
                          :placeholder="$t('tablecol.cms_news_offTips')">
          </el-date-picker>
        </el-form-item>
        <el-form-item :label="$t('tablecol.cms_news_titleZh')" prop="title" label-width="100px">
          <el-input v-model="form.title" :placeholder="$t('tablecol.cms_news_titleTips')" />
        </el-form-item>
        <el-form-item :label="$t('tablecol.cms_news_titleEn')" prop="titleEn" label-width="100px">
          <el-input v-model="form.titleEn" :placeholder="$t('tablecol.cms_news_titleTips')" />
        </el-form-item>

        <el-form-item :label="$t('tablecol.cms_news_titlePt')" prop="titlePt" label-width="100px">
          <el-input v-model="form.titlePt" :placeholder="$t('tablecol.cms_news_titleTips')" />
        </el-form-item>

        <el-form-item :label="$t('tablecol.cms_news_contentZh')" prop="message" label-width="100px">
          <editor v-model="form.message" :placeholder="$t('tablecol.cms_news_contentTips')" />
        </el-form-item>

        <el-form-item :label="$t('tablecol.cms_news_contentEn')" prop="messageEn" label-width="100px" style="margin-top: 90px">
          <editor v-model="form.messageEn" :placeholder="$t('tablecol.cms_news_contentTips')" />
        </el-form-item>
        <el-form-item :label="$t('tablecol.cms_news_contentPt')" prop="messagePt" label-width="100px" style="margin-top: 90px">
          <editor v-model="form.messagePt" :placeholder="$t('tablecol.cms_news_contentTips')" />
        </el-form-item>
      </el-form>
      <br/>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>{{$t('tablecol.common_sure')}}</el-button>
        <el-button @click="cancel">{{$t('tablecol.common_cancel')}}</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import {
    listNews,
    getNews,
    delNews,
    addNews,
    updateNews,
    exportNews,
    getStreetsNameList,
    getNewsEnum,
    changeStatus
  } from "@/api/cms/news";
  import Editor from '@/components/Editor';
export default {
  name: "News",
  components: {
    Editor
  },
  data() {
    const endTimeVal = (rule, value, callback) => {
      if(value == "" || typeof value == 'undefined' || value == null){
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
      newsList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 主键id字典
      idOptions: [],
      // 消息内容字典
      messageOptions: [],
      // 消息状态字典
      statusOptions: [],
      // 创建时间字典
      createTimeOptions: [],
      // 发布时间字典
      beginTimeOptions: [],
      // 下架时间字典
      endTimeOptions: [],
      // 消息标题字典
      titleOptions: [],
      // 所属街市字典
      streetIdOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        message: null,
        status: null,
        beginTime: null,
        endTime: null,
        title: null,
        streetId: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        title: [
          {
            required: true,
            message: this.$t('tablecol.cms_news_titleNoEmpty'),
            trigger: 'blur'
          },
          {max: 100, message: this.$t('tablecol.common_max_remark_100'), trigger: "blur"}
        ],
        titleEn: [
          {
            required: true,
            message: this.$t('tablecol.cms_news_titleNoEmpty'),
            trigger: 'blur'
          },
          {max: 100, message: this.$t('tablecol.common_max_remark_100'), trigger: "blur"}
        ],
        titlePt: [
          {
            required: true,
            message: this.$t('tablecol.cms_news_titleNoEmpty'),
            trigger: 'blur'
          },
          {max: 100, message: this.$t('tablecol.common_max_remark_100'), trigger: "blur"}
        ],
        message: [
          {
            required: true,
            message: this.$t('tablecol.cms_news_messageNoEmpty'),
            trigger: 'blur'
          },
          {max: 4000, message: this.$t('tablecol.common_max_remark_4000'), trigger: "blur"}
        ],
        messageEn: [
          {
            required: true,
            message: this.$t('tablecol.cms_news_messageNoEmpty'),
            trigger: 'blur'
          },
          {max: 4000, message: this.$t('tablecol.common_max_remark_4000'), trigger: "blur"}
        ],
        messagePt: [
          {
            required: true,
            message: this.$t('tablecol.cms_news_messageNoEmpty'),
            trigger: 'blur'
          },
          {max: 4000, message: this.$t('tablecol.common_max_remark_4000'), trigger: "blur"}
        ],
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
        streetId: [{
          required: true,
          message: this.$t('tablecol.cms_posterNews_streetIdNoEmpty'),
          trigger: 'blur'
        }]
      },
      streets: []
    };
  },
  created() {
    this.getNewsEnum();
    this.queryParams.status = '1';
    this.getList();
    this.getStreetsNameList();
    console.log(JSON.stringify(this.statusOptions))
    // this.getDicts("cms_news_status").then(response => {
    //   this.statusOptions = response.data;
    //   this.queryParams.status = this.statusOptions[1].dictValue;
    // });

  },
  methods: {

    handleDetails(row){
      var id = row.id;
      this.$router.push({
        path:`/news/details/${id}`
      })
    },
    /** 查询【请填写功能名称】列表 */
    getList() {
      this.loading = true;
      listNews(this.queryParams).then(response => {
        this.newsList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    getStreetsNameList() {
      this.loading = true;
      getStreetsNameList().then(response => {
        // console.log("response:" + JSON.stringify(response.data[0]));
          this.streets = response.data;
        }
      );
    },
    // 主键id字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 消息内容字典翻译
    messageFormat(row, column) {
      return this.selectDictLabel(this.messageOptions, row.message);
    },
    // 消息状态字典翻译
    statusFormat(row, column) {
      return this.formatStatus(this.statusOptions, row.status);
    },
    // 创建时间字典翻译
    createTimeFormat(row, column) {
      return this.selectDictLabel(this.createTimeOptions, row.createTime);
    },
    // 发布时间字典翻译
    beginTimeFormat(row, column) {
      return this.selectDictLabel(this.beginTimeOptions, row.beginTime);
    },
    // 下架时间字典翻译
    endTimeFormat(row, column) {
      return this.selectDictLabel(this.endTimeOptions, row.endTime);
    },
    // 消息标题字典翻译
    titleFormat(row, column) {
      return this.selectDictLabel(this.titleOptions, row.title);
    },
    // 所属街市字典翻译
    streetIdFormat(row, column) {
      return this.selectDictLabel(this.streetIdOptions, row.streetId);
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
        message: null,
        status: "0",
        createTime: null,
        beginTime: null,
        endTime: null,
        title: null,
        streetId: null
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
      this.open = true;
      this.title = this.$t('tablecol.cms_news_add');
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getNews(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = this.$t('tablecol.cms_news_edit');
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateNews(this.form).then(response => {
              this.msgSuccess(this.$t('tablecol.common_editSuc'));
              this.open = false;
              this.getList();
            });
          } else {
            addNews(this.form).then(response => {
              this.msgSuccess(this.$t('tablecol.common_addSuccess'));
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 刪除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm(this.$t('tablecol.cms_news_delete') + ids + this.$t('tablecol.common_deleteTipsAfter'), this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function() {
          return delNews(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess(this.$t('tablecol.common_deleteSuccess'));
        })
    },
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
      this.$confirm(this.$t('tablecol.cms_news_stopTips') + ids + this.$t('tablecol.cms_news_stopTip') + statusMsg + '?', this.$t('tablecol.common_warning'), {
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
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm(this.$t('tablecol.cms_news_export'), this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function() {
          return exportNews(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    },
    getNewsEnum() {
      getNewsEnum().then(response => {
          this.statusOptions = response.data;
        this.queryParams.status = this.statusOptions[1].code;
        }
      );
    },
    formatStatus(obj,code) {
      for(let i=0;i<obj.length;i++){
        if(obj[i].code == code){
          // console.log("name:",obj[i].name)
          return obj[i].name;
        }
      }
    },
  }
};
</script>

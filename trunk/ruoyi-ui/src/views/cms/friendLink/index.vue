<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item :label="$t('tablecol.cms_friendLink_name')" prop="name">
        <el-input
          v-model="queryParams.name"
          :placeholder="$t('tablecol.cms_friendLink_nameTips')"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item :label="$t('tablecol.cms_friendLink_link')" prop="link">
        <el-input
          v-model="queryParams.link"
          :placeholder="$t('tablecol.cms_friendLink_linkTips')"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item :label="$t('tablecol.cms_friendLink_description')" prop="description">
        <el-input
          v-model="queryParams.description"
          :placeholder="$t('tablecol.cms_friendLink_descriptionTips')"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item :label="$t('tablecol.common_status')" prop="status">
        <el-select v-model="queryParams.status" :placeholder="$t('tablecol.common_choice')" filterable clearable size="small" filterable>
          <el-option
            v-for="dict in statusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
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
          v-hasPermi="['cms:friendLink:add']"
        >{{$t('tablecol.common_add')}}</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['cms:friendLink:edit']"
        >{{$t('tablecol.common_edit')}}</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['cms:friendLink:remove']"
        >{{$t('tablecol.common_delete')}}</el-button>
      </el-col>
     <!-- <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['cms:friendLink:export']"
        >导出</el-button>
      </el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="friendLinkList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column :label="$t('tablecol.system_configType_number')" align="center" prop="id" sortable/>
      <el-table-column :label="$t('tablecol.cms_friendLink_name')" align="center" prop="name" />
      <el-table-column :label="$t('tablecol.cms_friendLink_link')" align="center" prop="link" />
      <el-table-column :label="$t('tablecol.cms_friendLink_description')" align="center" prop="description" />
      <el-table-column :label="$t('tablecol.common_status')" align="center" prop="status" >
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.status"
            active-value="0"
            inactive-value="1"
            @change="handleStatusChange(scope.row)"
          ></el-switch>
        </template>
      </el-table-column>
      <el-table-column :label="$t('tablecol.system_menu_order')" align="center" prop="sort" />
      <el-table-column label="LOGO" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <span>
            <el-image :src="getFilePath(scope.row.logo)" style="height: 80px;width: 80px">
              <div slot="error" class="image-slot">
              <img style="height: 80px;width: 80px" :src="defaultImageUrl">
              </div>
            </el-image>
          </span>
        </template>
      </el-table-column>
      <el-table-column :label="$t('tablecol.common_operation')" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['cms:friendLink:edit']"
          >{{$t('tablecol.common_edit')}}</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['cms:friendLink:remove']"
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

    <!-- 添加或修改【请填写功能名稱】对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="LOGO" prop="filePath">
          <el-upload  action="#" ref="filePath"
                      :show-file-list="false"
                      :before-upload="beforeUpload"
                      :on-success="handleAvatarSuccess"
                      :http-request="requestUpload">
            <img v-if="options.img" :src="options.img" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
          </el-upload>
          <div style="color: #C03639">{{this.$t('tablecol.cms_friendLink_proposalBefore')}}{{ fileMaxSize }}{{this.$t('tablecol.cms_friendLink_proposalAfter')}}</div>
        </el-form-item>
        <el-form-item :label="$t('tablecol.cms_friendLink_name')" prop="name">
          <el-input v-model="form.name" :placeholder="$t('tablecol.cms_friendLink_nameTips')" />
        </el-form-item>
        <el-form-item :label="$t('tablecol.cms_friendLink_link')" prop="link">
          <el-input v-model="form.link" :placeholder="$t('tablecol.cms_friendLink_link')" />
        </el-form-item>
        <el-form-item :label="$t('tablecol.system_menu_order')" prop="sort">
          <el-input v-model="form.sort" :placeholder="$t('tablecol.system_menu_orderTips')"/>
        </el-form-item>
        <el-form-item :label="$t('tablecol.cms_friendLink_description')" prop="description">
          <el-input v-model="form.description" :placeholder="$t('tablecol.cms_friendLink_descriptionTips')" />
        </el-form-item>
        <el-form-item :label="$t('tablecol.common_status')">
          <el-radio-group v-model="form.status">
            <el-radio
              v-for="dict in statusOptions"
              :key="dict.dictValue"
              :label="dict.dictValue"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>{{$t('tablecol.common_sure')}}</el-button>
        <el-button @click="cancel">{{$t('tablecol.common_cancel')}}</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listFriendLink, getFriendLink, delFriendLink, addFriendLink, updateFriendLink, exportFriendLink, changeRoleStatus } from "@/api/cms/friendLink";
import store from "@/store";
import {getSysConfigByConfigKey} from "@/api/system/config";
import {trigger} from "../../../utils/generator/config";
import defaultIcon from '@/assets/default_images/load_failure.jpg'

export default {
  name: "FriendLinkIndex",
  data() {
    return {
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
      // 【请填写功能名稱】表格数据
      friendLinkList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 狀態字典
      statusOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: undefined,
        link: undefined,
        description: undefined,
        logo: undefined,
        status: undefined,
        sort: 0
      },
      options: {
        img: store.getters.avatar, //裁剪图片的地址
      },
      files: null,
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        description: [
          {max: 100, message: this.$t('tablecol.common_max_remark_100'), trigger: "blur"}
        ],
        name: [
          {required:true, message:"网站名称不能为空",trigger: 'blur'},
          {max: 100,message: "最大不能超过100个字符",trigger: 'blur'}
        ],
        link: [
          {required:true,message:this.$t('tablecol.cms_friendLink_linkNoTrue'), pattern:"(https?|ftp|file)://[-A-Za-z0-9+&@#/%?=~_|!:,.;]+[-A-Za-z0-9+&@#/%=~_|]",trigger:"blur",max:100}
        ],
        sort: [
          {required:true,message:this.$t('tablecol.cms_friendLink_sortNoEmpty') ,trigger:"blur",pattern: "^[0-9]{0,4}$"}
        ],
        filePath: [
          {required:true,message:'LOGO不能为空', trigger:'blur'}
        ]
      },
      fileMaxSize:"1",
      defaultImageUrl: defaultIcon,
    };
  },
  created() {
    this.getList();
    this.getDicts("sys_normal_disable").then(response => {
      this.statusOptions = response.data;
    });
    this.getSysConfigByConfigKey({"configType":"file.config","configKey":"file.max.size"});
  },
  methods: {
    /** 查询【请填写功能名稱】列表 */
    getList() {
      this.loading = true;
      listFriendLink(this.queryParams).then(response => {
        this.friendLinkList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 狀態字典翻译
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
        id: undefined,
        name: undefined,
        link: undefined,
        description: undefined,
        logo: undefined,
        status: "0",
        sort: 0,
        filePath: undefined,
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
      this.single = selection.length!=1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.options.img = '';
      this.title = this.$t('tablecol.cms_friendLink_add');
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      this.files = null;
      const id = row.id || this.ids
      getFriendLink(id).then(response => {
        this.form = response.data;
        if (this.form.sort == 0 || this.form.sort){
          this.form.sort = this.form.sort + "";
        }
        this.open = true;
        this.options.img = process.env.VUE_APP_BASE_API + response.data.logo;
        this.title = this.$t('tablecol.cms_friendLink_edit');
      });
    },
    /** 提交按钮 */
    submitForm: function() {
      let formData = new FormData();
      if(!this.form.name){
        this.form.name = '';
      }
      if(!this.form.description){
        this.form.description = '';
      }
      formData.append("name", this.form.name);
      formData.append("link", this.form.link);
      formData.append("description", this.form.description);
      formData.append("status", this.form.status);
      formData.append("sort", this.form.sort);
      this.rules.filePath[0].required = false;
      if (!this.files){
        this.msgError("LOGO不能为空");
        return false;
      }
      formData.append("filePath", this.files);
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != undefined) {
            formData.append("id", this.form.id);
            updateFriendLink(formData).then(response => {
              if (response.code === 200) {
                this.msgSuccess(this.$t('tablecol.common_editSuc'));
                this.open = false;
                this.getList();
              }
            });
          } else {
            addFriendLink(formData).then(response => {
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
      this.rules.filePath[0].required = true;
    },
    /** 刪除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm(this.$t('tablecol.cms_friendLink_delete') + ids + this.$t('tablecol.common_deleteTipsAfter'), this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function() {
          return delFriendLink(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess(this.$t('tablecol.common_deleteSuccess'));
        }).catch(function() {});
    },
    /** 导出按钮操作 */
    // handleExport() {
    //   const queryParams = this.queryParams;
    //   this.$confirm('是否确认导出所有【请填写功能名稱】数据项?', "警告", {
    //       confirmButtonText: "确定",
    //       cancelButtonText: "取消",
    //       type: "warning"
    //     }).then(function() {
    //       return exportFriendLink(queryParams);
    //     }).then(response => {
    //       this.download(response.msg);
    //     }).catch(function() {});
    // },
    // 角色狀態修改
    handleStatusChange(row) {
      let formData = new FormData();
      formData.append("id", row.id);
      formData.append("status", row.status);
      let text = row.status === "0" ? "启用" : "停用";
      this.$confirm(this.$t('tablecol.common_choice') + '"' + text + '""' + row.name + '"'+this.$t('tablecol.cms_friendLink_link')+'?', "警告", {
        confirmButtonText: this.$t('tablecol.common_yes'),
        cancelButtonText: this.$t('tablecol.common_no'),
        type: "warning"
      }).then(function() {
        return updateFriendLink(formData);
      }).then(() => {
        this.msgSuccess(text + "成功");
      }).catch(function() {
        row.status = row.status === "0" ? "1" : "0";
      });
    },
    handleAvatarSuccess(res, file) {
      this.options.img = URL.createObjectURL(file.raw);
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

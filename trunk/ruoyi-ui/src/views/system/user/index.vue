<template>
  <div class="app-container">
    <el-row :gutter="20">
      <!--部门数据-->
      <el-col :span="4" :xs="24" v-show="isOpenDept">
        <div class="head-container">
          <el-input
            v-model="deptName"
            :placeholder="$t('tablecol.system_user_depTips')"
            clearable
            size="small"
            prefix-icon="el-icon-search"
            style="margin-bottom: 20px"
          />
        </div>
        <div class="head-container">
          <el-tree
            :data="deptOptions"
            :props="defaultProps"
            :expand-on-click-node="false"
            :filter-node-method="filterNode"
            ref="tree"
            default-expand-all
            @node-click="handleNodeClick"
          />
        </div>
      </el-col>
      <!--用户数据-->
      <el-col :span="20" :xs="24">
        <el-form :model="queryParams" ref="queryForm" v-show="showSearch" :inline="true">
          <el-form-item :label="$t('tablecol.system_user_userName')" prop="userName" >
            <el-input
              v-model="queryParams.userName"
              :placeholder="$t('tablecol.system_user_userNameTips')"
              clearable
              size="small"
              style="width: 240px"
              @keyup.enter.native="handleQuery"
            />
          </el-form-item>
          <el-form-item :label="$t('tablecol.system_user_phoneNumber')" prop="phonenumber" >
            <el-input
              v-model="queryParams.phonenumber"
              :placeholder="$t('tablecol.system_user_phoneNumberTips')"
              clearable
              size="small"
              style="width: 240px"
              @keyup.enter.native="handleQuery"
            />
          </el-form-item>
          <el-form-item :label="$t('tablecol.system_user_role')">
            <el-select v-model="roleIdsStr" filterable multiple :placeholder="$t('tablecol.common_choice')" prop="roleIdsStr">
              <el-option
                v-for="item in roleOptions"
                :key="item.id"
                :label="item.roleName"
                :value="item.id"
              ></el-option>
            </el-select>
          </el-form-item>
          <el-form-item :label="$t('tablecol.common_status')" prop="status">
            <el-select
              v-model="queryParams.status"
              :placeholder="$t('tablecol.system_user_statusTips')"
              clearable
              size="small"
              style="width: 240px"
              filterable
            >
              <el-option
                v-for="dict in statusOptions"
                :key="dict.dictValue"
                :label="dict.dictLabel"
                :value="dict.dictValue"
              />
            </el-select>
          </el-form-item>
          <el-form-item :label="$t('tablecol.common_createTime')" >
            <el-date-picker
              v-model="dateRange"
              size="small"
              style="width: 240px"
              value-format="yyyy-MM-dd"
              type="daterange"
              range-separator="-"
              :start-placeholder="$t('tablecol.common_beginDate')"
              :end-placeholder="$t('tablecol.common_endDate')"
            ></el-date-picker>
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
              v-hasPermi="['system:user:add']"
            >{{$t('tablecol.common_add')}}</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="success"
              icon="el-icon-edit"
              size="mini"
              :disabled="single"
              @click="handleUpdate"
              v-hasPermi="['system:user:edit']"
            >{{$t('tablecol.common_edit')}}</el-button>
          </el-col>
<!--          <el-col :span="1.5">-->
<!--            <el-button-->
<!--              type="danger"-->
<!--              icon="el-icon-delete"-->
<!--              size="mini"-->
<!--              :disabled="multiple"-->
<!--              @click="handleDelete"-->
<!--              v-hasPermi="['system:user:remove']"-->
<!--            >{{$t('tablecol.common_delete')}}</el-button>-->
<!--          </el-col>-->
<!--          <el-col :span="1.5">-->
<!--            <el-button-->
<!--              type="info"-->
<!--              icon="el-icon-upload2"-->
<!--              size="mini"-->
<!--              @click="handleImport"-->
<!--              v-hasPermi="['system:user:import']"-->
<!--            >{{$t('tablecol.common_import')}}</el-button>-->
<!--          </el-col>-->
<!--          <el-col :span="1.5">-->
<!--            <el-button-->
<!--              type="warning"-->
<!--              icon="el-icon-download"-->
<!--              size="mini"-->
<!--              @click="handleExport"-->
<!--              v-hasPermi="['system:user:export']"-->
<!--            >{{$t('tablecol.common_export')}}</el-button>-->
<!--          </el-col>-->
          <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table v-loading="loading" :data="userList" @selection-change="handleSelectionChange">
          <el-table-column type="selection" width="50" align="center"  />
          <el-table-column :label="$t('tablecol.system_user_userNumber')" align="center" prop="id" width="150"/>
          <el-table-column :label="$t('tablecol.system_user_userName')" align="center" prop="userName" :show-overflow-tooltip="true" width="150" />
          <el-table-column :label="$t('tablecol.system_user_userNickname')" align="center" prop="nickName" :show-overflow-tooltip="true" width="150" />
          <el-table-column :label="$t('tablecol.system_user_dep')" align="center" prop="dept.deptName" :show-overflow-tooltip="true" v-if="isOpenDept" width="150"/>
          <el-table-column :label="$t('tablecol.system_user_phoneNumber')" align="center" prop="phonenumber" width="120" />
          <el-table-column :label="$t('tablecol.common_status')" align="center" width="100">
            <template slot-scope="scope">
              <el-switch
                v-model="scope.row.status"
                active-value="0"
                inactive-value="1"
                @change="handleStatusChange(scope.row)"
              ></el-switch>
            </template>
          </el-table-column>
          <el-table-column :label="$t('tablecol.common_createTime')" align="center" prop="createTime" width="160">
            <template slot-scope="scope">
              <span>{{ parseTime(scope.row.createTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column
            :label="$t('tablecol.common_operation')"
            align="center"
            class-name="small-padding fixed-width"
          >
            <template slot-scope="scope">
              <el-button
                size="mini"
                type="text"
                icon="el-icon-edit"
                @click="handleUpdate(scope.row)"
                v-hasPermi="['system:user:edit']"
              >{{$t('tablecol.common_edit')}}</el-button>
<!--              <el-button-->
<!--                v-if="scope.row.id !== 1"-->
<!--                size="mini"-->
<!--                type="text"-->
<!--                icon="el-icon-delete"-->
<!--                @click="handleDelete(scope.row)"-->
<!--                v-hasPermi="['system:user:remove']"-->
<!--              >{{$t('tablecol.common_delete')}}</el-button>-->
              <el-button
                size="mini"
                type="text"
                icon="el-icon-key"
                @click="handleResetPwd(scope.row)"
                v-hasPermi="['system:user:resetPwd']"
                v-if="isOpenSystemUserPassword"
              >{{$t('tablecol.common_reset')}}</el-button>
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
      </el-col>
    </el-row>

    <!-- 添加或修改参数配置对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-row>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.system_user_userNickname')" prop="nickName">
              <el-input v-model="form.nickName" :placeholder="$t('tablecol.system_user_userNicknameTips')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.system_user_role')" prop="roleIds">
              <el-select v-model="form.roleIds" filterable multiple :placeholder="$t('tablecol.common_choice')">
                <el-option
                  v-for="item in roleOptions"
                  :key="item.id"
                  :label="item.roleName"
                  :value="item.id"
                  :disabled="item.status == 1"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.system_user_phoneNumber')" prop="phonenumber">
              <el-input v-model="form.phonenumber" :placeholder="$t('tablecol.system_user_phoneNumberTips')" maxlength="60" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.system_user_email')" prop="email">
              <el-input v-model="form.email" :placeholder="$t('tablecol.system_user_emailTips')" maxlength="50" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item v-if="form.id == undefined" :label="$t('tablecol.system_user_userName')" prop="userName">
              <el-input v-model="form.userName" :placeholder="$t('tablecol.system_user_userNameTips')" />
            </el-form-item>
          </el-col>
          <el-col :span="12" v-show="isOpenSystemUserPassword">
            <el-form-item v-if="form.id == undefined" :label="$t('tablecol.system_user_passwordUser')" prop="password" v-show="isOpenSystemUserPassword">
              <el-input v-model="form.password" :placeholder="$t('tablecol.system_user_passwordTips')" type="password"/>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.system_user_sex')" v-if="isOpenSex">
              <el-select v-model="form.sex" filterable :placeholder="$t('tablecol.common_choice')">
                <el-option
                  v-for="dict in sexOptions"
                  :key="dict.dictValue"
                  :label="dict.dictLabel"
                  :value="dict.dictValue"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.common_status')">
              <el-radio-group v-model="form.status">
                <el-radio
                  v-for="dict in statusOptions"
                  :key="dict.dictValue"
                  :label="dict.dictValue"
                >{{dict.dictLabel}}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item :label="$t('tablecol.system_user_department')" v-if="isOpenPosition">
              <el-select v-model="form.postIds" filterable multiple :placeholder="$t('tablecol.common_choice')">
                <el-option
                  v-for="item in postOptions"
                  :key="item.postId"
                  :label="item.postName"
                  :value="item.postId"
                  :disabled="item.status == 1"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="isOpenDept">
            <el-form-item :label="$t('tablecol.system_user_department')" prop="deptId">
              <treeselect v-model="form.deptId" :options="deptOptions" :disable-branch-nodes="true" :show-count="true" :placeholder="$t('tablecol.system_user_departmentTips')" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item :label="$t('tablecol.common_remark')" prop="remark">
              <el-input v-model="form.remark" type="textarea" :placeholder="$t('tablecol.system_user_content')"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>{{$t('tablecol.common_sure')}}</el-button>
        <el-button @click="cancel">{{$t('tablecol.common_cancel')}}</el-button>
      </div>
    </el-dialog>

    <!-- 用户导入对话框 -->
    <el-dialog :title="upload.title" :visible.sync="upload.open" width="400px" append-to-body>
      <el-upload
        ref="upload"
        :limit="1"
        accept=".xlsx, .xls"
        :headers="upload.headers"
        :action="upload.url + '?updateSupport=' + upload.updateSupport"
        :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress"
        :on-success="handleFileSuccess"
        :auto-upload="false"
        drag
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">
          {{$t('tablecol.common_uploadTips')}}
          <em>{{$t('tablecol.common_upload')}}</em>
        </div>
        <div class="el-upload__tip" slot="tip">
          <el-checkbox v-model="upload.updateSupport" />{{$t('tablecol.common_downloadTips')}}
          <el-link type="info" style="font-size:12px" @click="importTemplate">{{$t('tablecol.common_download')}}</el-link>
        </div>
        <div class="el-upload__tip" style="color:red" slot="tip">{{$t('tablecol.common_tip')}}</div>
      </el-upload>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitFileForm">{{$t('tablecol.common_sure')}}</el-button>
        <el-button @click="upload.open = false">{{$t('tablecol.common_cancel')}}</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listUser, getUser, delUser, addUser, updateUser, exportUser, resetUserPwd, changeUserStatus, importTemplate ,getOpenSystemUserPassword} from "@/api/system/user";
import { getToken } from "@/utils/auth";
import { treeselect } from "@/api/system/dept";
import Treeselect from "@riophae/vue-treeselect";
import "@riophae/vue-treeselect/dist/vue-treeselect.css";

export default {
  name: "User",
  components: { Treeselect },
  data() {
    return {

      //是否开启使用系统用户密码
      isOpenSystemUserPassword: undefined,

      // 是否開啟部門模塊
      isOpenDept: false,
      // 是否开启岗位模块
      isOpenPosition: false,
      //是否开启性别选项
      isOpenSex:false,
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
      // 用户表格数据
      userList: null,
      // 弹出层标题
      title: "",
      // 部门树选项
      deptOptions: undefined,
      // 是否显示弹出层
      open: false,
      // 部门名称
      deptName: undefined,
      // 默认密码
      initPassword: undefined,
      // 日期范围
      dateRange: [],
      // 状态数据字典
      statusOptions: [],
      // 性别状态字典
      sexOptions: [],
      // 岗位选项
      postOptions: [],
      // 角色选项
      roleOptions: [],

      roleIdsStr:[],
      // 表单参数
      form: {},
      defaultProps: {
        children: "children",
        label: "label"
      },
      // 用户导入参数
      upload: {
        // 是否显示弹出层（用户导入）
        open: false,
        // 弹出层标题（用户导入）
        title: "",
        // 是否禁用上传
        isUploading: false,
        // 是否更新已经存在的用户数据
        updateSupport: 0,
        // 设置上传的请求头部
        headers: { Authorization: "Bearer " + getToken() },
        // 上传的地址
        url: process.env.VUE_APP_BASE_API + "/system/user/importData"
      },
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        userName: undefined,
        phonenumber: undefined,
        status: undefined,
        deptId: undefined
      },
    };
  },
  watch: {
    // 根据名称筛选部门树
    deptName(val) {
      this.$refs.tree.filter(val);
    }
  },
  created() {
    this.getList();
    this.getTreeselect();
    this.getOpenSystemUserPassword();
    this.handleInit()
    this.getDicts("sys_normal_disable").then(response => {
      this.statusOptions = response.data;
    });
    this.getDicts("sys_user_sex").then(response => {
      this.sexOptions = response.data;
    });
    this.getConfigKey("sys.user.initPassword").then(response => {
      this.initPassword = response.msg;
    });
    this.getConfigKey("sys.user.isOpenDept").then(response => {
      this.isOpenDept = response.msg === 'true';
    });
    this.getConfigKey("sys.user.isOpenPosition").then(response => {
      this.isOpenPosition = response.msg === 'true';
    });
    this.getConfigKey("sys.user.isOpenSex").then(response => {
      this.isOpenSex = response.msg === 'true';
    });
  },
  computed: {
    rules(){
      let validatePhone = (rule, value, callback) => {
        if (!value) {
          return callback(new Error('手机号不能为空'));
        }else if (/[^0-9\-.]+/.test(value)) {
          return callback(new Error('请正确填写手机号'));
        }
        return callback()
      };
      /** 自定义校验 */
        // 根据 是否開啟部門模塊 判断是否开启部门校验
      let deptValidate = (rule, value, callback) => {
        // 若沒開啟部門模塊，則直接通過校驗
        if (this.isOpenDept === false) {
          callback();
        } else {
          if (value === '' || value == null) {
            callback(new Error(this.$t('tablecol.system_user_departmentNoEmpty')));
          } else {
            callback();
          }
        }
      };
      return{
        userName: [
          { required: true, message: this.$t('tablecol.system_user_userNameNoEmpty'), trigger: "blur" },
          { max: 30, message: this.$t('tablecol.system_user_userNameLength'), trigger: "blur" },
        ],
        nickName: [
          { required: true, message: this.$t('tablecol.system_user_userNickNameNoEmpty'), trigger: "blur" },
          { max: 30, message: this.$t('tablecol.system_user_nickNameLength'), trigger: "blur" },
        ],
        phonenumber: [
          { required: true, message: "手机号码不能为空", trigger: "blur" },
          { validator: validatePhone, trigger: 'blur' },
          { max: 64, message: "最大长度不能超过64", trigger: "blur" }
        ],
        deptId: [
          { validator: deptValidate, trigger: "blur" }
        ],
        password: [
          { required: this.isOpenSystemUserPassword, message: this.$t('tablecol.system_user_userPasswordNoEmpty'), trigger: "blur" },
          { min: 8, max: 16, message: this.$t('tablecol.system_user_userPasswordLength'), trigger: "blur" },
          { pattern: '^(?![0-9]+$)(?![a-z]+$)(?![A-Z]+$)[0-9A-Za-z]{8,16}$', message: this.$t('tablecol.system_user_userPasswordFormatError'), trigger: "blur" }
        ],
        // email: [
        //   { required: true, message: this.$t('tablecol.system_user_emailNoEmpty'), trigger: "blur" },
        //   {
        //     type: "email",
        //     message: this.$t('tablecol.system_user_correctEmail'),
        //     trigger: ["blur", "change"]
        //   }
        // ],
        // phonenumber: [
        //   { required: true, message: this.$t('tablecol.system_user_phoneNumberNoEmpty'), trigger: "blur" },
        //   { min: 8, max: 11, message: this.$t('tablecol.system_user_correctPhoneNumber'), trigger: "blur" },
        //   {
        //     pattern: "^\\d+$",
        //     message: this.$t('tablecol.system_user_correctPhoneNumber'),
        //     trigger: "blur"
        //   }
        // ],
        remark: [
          {max: 200, message: this.$t('tablecol.common_max_remark_200'), trigger: "blur"}
        ],
        roleIds:[
          {required: true, message: this.$t('tablecol.system_user_roleNoEmpty'), trigger: "blur"},
        ]
      }
    }
  },
  methods: {
    getOpenSystemUserPassword(){
      getOpenSystemUserPassword().then(response => {
        this.isOpenSystemUserPassword = response.msg;
        }
      );
    },

    /** 查询用户列表 */
    getList() {
      this.loading = true;
      var roleIdStr = "";
      for (var i = 0;i < this.roleIdsStr.length; i++){
        console.log(this.roleIdsStr[i]);
        if (i == this.roleIdsStr.length - 1){
          roleIdStr += this.roleIdsStr[i]
        }else {
          roleIdStr += this.roleIdsStr[i] + ",";
        }
      }
      this.queryParams.roleIdStr = roleIdStr;
      listUser(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
          this.userList = response.rows;
          this.total = response.total;
          this.loading = false;
        }
      );
    },
    /** 查询部门下拉树结构 */
    getTreeselect() {
      treeselect().then(response => {
        this.deptOptions = response.data;
      });
    },
    // 筛选节点
    filterNode(value, data) {
      if (!value) return true;
      return data.label.indexOf(value) !== -1;
    },
    // 节点单击事件
    handleNodeClick(data) {
      this.queryParams.deptId = data.id;
      this.getList();
    },
    // 用户状态修改
    handleStatusChange(row) {
      let text = row.status === "0" ? this.$t('tablecol.common_enable') : this.$t('tablecol.common_disable');
      this.$confirm(this.$t('tablecol.common_editBefore') + text + row.userName + this.$t('tablecol.system_user_editAfter'), this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function() {
          return changeUserStatus(row.id, row.status);
        }).then(() => {
          this.msgSuccess(text + this.$t('tablecol.common_sure'));
        }).catch(function() {
          row.status = row.status === "0" ? "1" : "0";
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
        deptId: undefined,
        userName: undefined,
        nickName: undefined,
        password: undefined,
        phonenumber: undefined,
        email: undefined,
        sex: undefined,
        status: "0",
        remark: undefined,
        postIds: [],
        roleIds: [],
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.page = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.roleIdsStr = [];
      this.dateRange = [];
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
      this.single = selection.length != 1;
      this.multiple = !selection.length;
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.getTreeselect();
      getUser().then(response => {
        this.postOptions = response.posts;
        this.roleOptions = response.roles;
        this.open = true;
        this.title = this.$t('tablecol.system_user_addUser');
      });
    },

    //初始化
    handleInit() {
      this.reset();
      this.getTreeselect();
      getUser().then(response => {
        this.postOptions = response.posts;
        this.roleOptions = response.roles;
      });
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      this.getTreeselect();
      const id = row.id || this.ids;
      getUser(id).then(response => {
        this.form = response.data;
        this.postOptions = response.posts;
        this.roleOptions = response.roles;
        this.form.postIds = response.postIds;
        this.form.roleIds = response.roleIds;
        this.open = true;
        this.title = this.$t('tablecol.system_user_editUser');
        this.form.password = "";
      });
    },
    /** 重置密码按钮操作 */
    handleResetPwd(row) {
      this.$prompt(this.$t('tablecol.common_enterBefore') + row.userName + this.$t('tablecol.common_enterPasswordAfter'), this.$t('tablecol.common_tips'), {
        confirmButtonText: this.$t('tablecol.common_sure'),
        cancelButtonText: this.$t('tablecol.common_cancel')
      }).then(({ value }) => {
        console.log(value)
        if(value == "" || value == null){
          this.msgError(this.$t('tablecol.system_user_userPasswordNoEmpty'));
          return false;
        }
        if(value.length < 8 || value.length >16){
          this.msgError(this.$t('tablecol.system_user_userPasswordLength'));
          return false;
        }
        var reg = "^(?![0-9]+$)(?![a-z]+$)(?![A-Z]+$)[0-9A-Za-z]{8,16}$";
        if(!new RegExp(reg, 'i').test(value)){
          this.msgError(this.$t('tablecol.system_user_userPasswordFormatError'));
          return false;
      }
          resetUserPwd(row.id, value).then(response => {
            if (response.code === 200) {
              this.msgSuccess(this.$t('tablecol.common_editSuc'));
            }
          });
        }).catch(() => {});
    },
    /** 提交按钮 */
    submitForm: function() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != undefined) {
            updateUser(this.form).then(response => {
              if (response.code === 200) {
                this.msgSuccess(this.$t('tablecol.common_editSuc'));
                this.open = false;
                this.getList();
              }
            });
          } else {
            addUser(this.form).then(response => {
              if (response.code === 200) {
                this.msgSuccess(this.$t('tablecol.common_addSuccess'));
                this.open = false;
                this.getList();
              }
            });
          }
        }
      });
    },
    /** 刪除按钮操作 */
    handleDelete(row) {
      const userIds = row.id || this.ids;
      this.$confirm(this.$t('tablecol.system_user_deleteTips') + userIds + this.$t('tablecol.common_deleteTipsAfter'), this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function() {
          return delUser(userIds);
        }).then(() => {
          this.getList();
          this.msgSuccess(this.$t('tablecol.common_deleteSuccess'));
        }).catch(function() {});
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm(this.$t('tablecol.system_user_exportTips'), this.$t('tablecol.common_warning'), {
          confirmButtonText: this.$t('tablecol.common_sure'),
          cancelButtonText: this.$t('tablecol.common_cancel'),
          type: "warning"
        }).then(function() {
          return exportUser(queryParams);
        }).then(response => {
          this.download(response.msg);
        }).catch(function() {});
    },
    /** 导入按钮操作 */
    handleImport() {
      this.upload.title = this.$t('tablecol.system_user_userImport');
      this.upload.open = true;
    },
    /** 下载模板操作 */
    importTemplate() {
      importTemplate().then(response => {
        this.download(response.msg);
      });
    },
    // 文件上传中处理
    handleFileUploadProgress(event, file, fileList) {
      this.upload.isUploading = true;
    },
    // 文件上传成功处理
    handleFileSuccess(response, file, fileList) {
      this.upload.open = false;
      this.upload.isUploading = false;
      this.$refs.upload.clearFiles();
      this.$alert(response.msg, this.$t('tablecol.common_importResult'), { dangerouslyUseHTMLString: true });
      this.getList();
    },
    // 提交上传文件
    submitFileForm() {
      this.$refs.upload.submit();
    }
  }
};
</script>

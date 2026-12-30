<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="用户名" prop="username">
        <el-input
          v-model="queryParams.username"
          placeholder="请输入用户名"
          clearable
          size="small"
        />
      </el-form-item>
      <el-form-item label="手机号码" prop="phone">
        <el-input
          v-model="queryParams.phone"
          placeholder="请输入手机号码"
          clearable
          size="small"
          maxlength="60"
        />
      </el-form-item>
      <el-form-item label="昵称" prop="nickname">
        <el-input
          v-model="queryParams.nickname"
          placeholder="请输入昵称"
          clearable
          size="small"
        />
      </el-form-item>
      <el-form-item label="分销商">
            <el-select v-model="queryParams.distributorCode" class="input-width" placeholder="全部" size="small" filterable clearable>
              <el-option v-for="item in newDistributorList"
                         :key="item.id"
                         :label="item.name"
                         :value="item.distributorCode">
                <span style="float: left">{{ item.name }}</span>
                <span style="float: right; color: #8492a6; font-size: 11px">{{ item.memberPhone}}</span>
              </el-option>
            </el-select>
      </el-form-item>
      <el-form-item label="销售员">
        <el-select v-model="queryParams.promoterCode" class="input-width" placeholder="全部" size="small" filterable clearable>
          <el-option v-for="item in promoterList"
                     :key="item.id"
                     :label="item.name"
                     :value="item.promotionCode">
            <span style="float: left">{{ item.name }}</span>
            <span style="float: right; color: #8492a6; font-size: 11px">{{ item.phone}}</span>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="注册时间" prop="dateRange">
        <el-date-picker
          v-model="dateRange"
          size="small"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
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
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['shop:member:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="memberList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="会员编号" align="center" prop="id" />
      <el-table-column label="头像" align="center" prop="icon" width="180">
        <template slot-scope="scope">
          <span>
            <!-- <img style="width:180px;height:100px;" :src="getFilePath(scope.row.icon)"> -->
            <el-image :src="getFilePath(scope.row.icon)" style="width:180px;height:100px;">
              <div slot="error" class="image-slot">
                <img style="height: 80px;width: 80px" :src="defaultImageUrl">
              </div>
            </el-image>

          </span>

        </template>
      </el-table-column>
      <el-table-column label="用户名" align="center" prop="username" />
      <el-table-column label="区号" align="center" prop="areaCode" />
      <el-table-column label="手机号码" align="center" prop="phone" />
     <el-table-column label="昵称" align="center" prop="nickname" />
      <el-table-column label="性别" align="center" prop="gender" :formatter="genderFormat"/>
      <el-table-column label="会员等级" align="center" prop="memberLevelId" :formatter="memberLevelIdFormat" />
      <el-table-column label="分销商" align="center" prop="distributorName" />
      <el-table-column label="销售员" align="center" prop="promoterName" />
      <el-table-column label="注册时间" align="center" prop="createTime" width="150"/>
      <el-table-column label="状态" align="center">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.status"
            active-value="1"
            inactive-value="0"
            @change="handleStatusChange(scope.row)"
          ></el-switch>
        </template>
      </el-table-column>
      <el-table-column label="手动认证" align="center" v-if="checkPermi(['shop:member:manualVerify'])">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.isManualInput"
            active-value="1"
            inactive-value="0"
            @change="handleManualInputChange(scope.row)"
          ></el-switch>
        </template>
      </el-table-column>
      <el-table-column label="月结会员" align="center" v-if="checkPermi(['shop:member:settleMember'])">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.isMonthly"
            :active-value=1
            :inactive-value=0
            @change="handleMonthlyChange(scope.row)"
          ></el-switch>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
<!--          <el-button-->
<!--            size="mini"-->
<!--            type="text"-->
<!--            icon="el-icon-edit"-->
<!--            @click="handleUpdate(scope.row)"-->
<!--            v-hasPermi="['shop:member:edit']"-->
<!--          >修改</el-button>-->
          <!--          <el-button-->
          <!--            size="mini"-->
          <!--            type="text"-->
          <!--            icon="el-icon-delete"-->
          <!--            @click="handleDelete(scope.row)"-->
          <!--            v-hasPermi="['shop:member:remove']"-->
          <!--          >删除</el-button>-->
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleDetails(scope.row)"
            v-hasPermi="['shop:member:list']"
          >详细</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="toViewOrder(scope.row)"
            v-hasPermi="['shop:member:list']"
          >会员订单</el-button>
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

    <br><br><br>

    <!-- 添加或修改商城会员对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="用户名" prop="username" v-if="isReadOnly == false">
          <el-input v-model="form.username" placeholder="请输入用户名"/>
        </el-form-item>
        <el-form-item label="手机号码" prop="phone" v-if="isReadOnly == false">
          <el-input v-model="form.phone" placeholder="请输入手机号码" />
        </el-form-item>
        <el-form-item label="用户名:" prop="username" v-if="isReadOnly == true">
          <span class="fontStyle">{{form.username}}</span>
        </el-form-item>
        <el-form-item label="手机号码:" prop="phone" v-if="isReadOnly == true">
          <span class="fontStyle">{{form.phone}}</span>
        </el-form-item>
<!--        <el-form-item label="昵称" prop="nickname">-->
<!--          <el-input v-model="form.nickname" placeholder="请输入昵称" />-->
<!--        </el-form-item>-->
        <el-form-item label="性别" prop="gender">
          <el-select v-model="form.gender" placeholder="请选择性别" filterable>
            <el-option
              v-for="dict in genderOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="parseInt(dict.dictValue)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="会员等级" prop="memberLevelId">
          <el-select v-model="form.memberLevelId" placeholder="请选择会员等级" filterable :disabled="isSearch">
            <el-option
              v-for="obj in levelList"
              :key="obj.id"
              :label="obj.name"
              :value="parseInt(obj.id)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio
              v-for="dict in statusOptions"
              :key="dict.dictValue"
              :label="dict.dictValue"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="头像" prop="icon">
          <el-upload  action="#"
                      :show-file-list="false"
                      :before-upload="beforeUploadIconImg"
                      :http-request="requestUploadIconImg">
            <img v-if="iconImg" :src="iconImg" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
            <div slot="tip" class="el-upload__tip">建议尺寸 200 x 200</div>
          </el-upload>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.fontStyle{
  color: #1e1e1e;font-size: 20px
}
</style>

<script>
import {
  listMember,
  getMember,
  delMember,
  addMember,
  updateMember,
  exportMember,
  changeMemberStatus,
  changeMemberProfile,
  changeManualInput
} from '@/api/shop/member'
import { getSysConfigByConfigKey } from '@/api/system/config'
import { listAllLevel } from '@/api/shop/memberLevel'
import defaultIcon from '@/assets/default_images/load_failure.jpg'
import { formatDate } from '@/utils/date'
import { checkPermi, checkRole } from '@/utils/permission'
import { getSelectList } from '@/api/shop/distributor'
import {getAllPromoter} from "@/api/shop/order";

export default {
  name: "MemberIndex",
  data() {
    var validatePhone = (rule, value, callback) => {
      if (!value) {
        return callback(new Error('手机号不能为空'));
      }else if (/[^0-9\-.]+/.test(value)) {
        return callback(new Error('请正确填写手机号'));
      }
      return callback();
    };
    return {
      dateRange: [],
      levelList: [],
      distributorList:[],
      newDistributorList:[],
      //促销员
      promoterList: [],
      isReadOnly: false,
      iconImg: undefined,
      iconFiles: null,
      isSearch: false,
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      type: null,
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 商城会员表格数据
      memberList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // ID字典
      idOptions: [],
      // 会员等级字典
      memberLevelIdOptions: [],
      // 用户名字典
      usernameOptions: [],
      // 密码字典
      passwordOptions: [],
      // 昵称字典
      nicknameOptions: [],
      // 手机号码字典
      phoneOptions: [],
      // 性别字典
      genderOptions: [],
      // 帐号启用状态:0-&gt;禁用；1-&gt;启用字典
      statusOptions: [],
      // 注册时间字典
      createTimeOptions: [],
      // 更新时间字典
      updateTimeOptions: [],
      // 头像字典
      iconOptions: [],
      // 生日字典
      birthdayOptions: [],
      // 所做城市字典
      cityOptions: [],
      // 职业字典
      jobOptions: [],
      // 个性签名字典
      personalizedSignatureOptions: [],
      // 用户来源字典
      sourceTypeOptions: [],
      // 积分字典
      integrationOptions: [],
      // 成长值字典
      growthOptions: [],
      // 剩余抽奖次数字典
      luckeyCountOptions: [],
      // 历史积分数量字典
      historyIntegrationOptions: [],
      defaultImageUrl: defaultIcon,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        username: null,
        nickname: null,
        phone: null,
        distributorCode: null,
        promoterCode: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        username: [
          { required: true, message: "用户名不能为空", trigger: "blur" },
          { min: 1, max: 60, message: '最大长度为 60 个字符', trigger: 'blur' }
        ],
        phone: [
          { required: true, message: "手机号码不能为空", trigger: "blur" },
          { min: 1, max: 20, message: '最大长度为 20 个字符', trigger: 'blur' },
          { validator: validatePhone, trigger: 'blur' }
        ],
        nickname: [
          { required: true, message: "昵称不能为空", trigger: "blur" },
          { min: 1, max: 60, message: '最大长度为 60 个字符', trigger: 'blur' }
        ],
        gender: [
          { required: true, message: "性别不能为空", trigger: "blur" }
        ],
        memberLevelId: [
          { required: true, message: "会员等级不能为空", trigger: "blur" }
        ],
        status: [
          { required: true, message: "状态不能为空", trigger: "blur" }
        ],
        icon: [
          { required: true, trigger: "blur"}
        ]
      },
      fileMaxSize:1
    };
  },
  // list组价的activated钩子
  activated() {
    // isUseCache为false时才重新刷新获取数据
    // 因为对list使用keep-alive来缓存组件，所以默认是会使用缓存数据的
    if (!this.$route.meta.isUseCache) {
      this.type = this.$route.query.type;
      this.dateRange = [];
      if (this.type == 6){
        let now = new Date();
        this.dateRange.push(formatDate(now, 'yyyy-MM-dd'));
        this.dateRange.push(formatDate(now, 'yyyy-MM-dd'));
      }else if(this.type == 7){
        let now = new Date();
        now.setDate(now.getDate() - 1)
        this.dateRange.push(formatDate(now, 'yyyy-MM-dd'));
        this.dateRange.push(formatDate(now, 'yyyy-MM-dd'));
      }else if(this.type == 8){
        let now = new Date();
        let zero = new Date();
        zero.setDate(1)
        this.dateRange.push(formatDate(zero, 'yyyy-MM-dd'));
        this.dateRange.push(formatDate(now, 'yyyy-MM-dd'));
      }
      this.initLevelList();
      this.getDicts("shop_member_gender").then(response => {
        this.genderOptions = response.data;
      });
      // memberLevel().then(response => {
      //   this.memberLevelIdOptions = response.data;
      // });
      this.getDicts("shop_member_status").then(response => {
        this.statusOptions = response.data;
      });
      this.getSysConfigByConfigKey({"configType": "file.config", "configKey": "file.max.size"});
      this.getAllDistributorList();
      this.getPromoterList();
      this.getList();
      if (this.type == null){
        this.resetQuery();
      }
    }
  },
  beforeRouteLeave(to, from, next) {
    if (from.name === 'MemberIndex') {
      from.meta.isUseCache = false;
    }
    next();
  },
  created() {
    // this.initLevelList();
    // this.getList();
    // this.getDicts("shop_member_gender").then(response => {
    //   this.genderOptions = response.data;
    // });
    // // memberLevel().then(response => {
    // //   this.memberLevelIdOptions = response.data;
    // // });
    // this.getDicts("shop_member_status").then(response => {
    //   this.statusOptions = response.data;
    // });
    // this.getSysConfigByConfigKey({"configType":"file.config","configKey":"file.max.size"});
  },
  methods: {
    checkPermi,
    checkRole,
    toViewOrder(row){
      const id = row.id;
      this.$router.push({
        path: `/member/order/${id}`,
      })
    },
    openLoading() {
      this.loadingImg = this.$loading({
        lock: true,
        text: '拼命读取中',
        spinner: "el-icon-loading",
        background: "rgba(0, 0, 0, 0.7)"
      });
    },
    getFilePath(data){
      return data?process.env.VUE_APP_BASE_API + data:null;
    },
    beforeUploadIconImg(file) {
      this.openLoading();
      const fileMaxSize = parseFloat(this.fileMaxSize);
      if (file.type.indexOf("image/") == -1) {
        this.msgError('文件上传错误，请上传图片类型为,如：JPG，PNG后缀的文件。');
        this.loadingImg.close();
        return false;
      }else if(file.size > fileMaxSize * 1024 * 1024){
        this.msgError('上传图片不能大于'+fileMaxSize.toString() + "M");
        this.loadingImg.close();
        return false;
      } else {
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = () => {
          this.iconImg = reader.result;
        };
      }
      this.loadingImg.close();
    },
    requestUploadIconImg(file) {
      this.iconFiles = file.file;
    },
    handleStatusChange(row) {
      let text = row.status === "1" ? '启用' : '禁用';
      this.$confirm('确认要' + text + row.username + '会员吗?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: "warning"
      }).then(function() {
        return changeMemberStatus(row.id, row.status);
      }).then(() => {
        this.msgSuccess(text + '成功');
      }).catch(function() {
        row.status = row.status === "1" ? "0" : "1";
      });
    },
    handleMonthlyChange(row) {
      let text = row.isMonthly === 1 ? '启用' : '禁用';
      this.$confirm('确认要' + text + row.username + '会员月结支付吗?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: "warning"
      }).then(function() {
        return changeMemberProfile({id:row.id, isMonthly:row.isMonthly});
      }).then(() => {
        this.msgSuccess(text + '成功');
      }).catch(function() {
        row.isMonthly = row.isMonthly === 1 ? 0 : 1;
      });
    },
    handleManualInputChange(row) {
      let text = row.isManualInput === "1" ? '启用' : '禁用';
      this.$confirm('确认要' + text + '会员手动认证吗?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: "warning"
      }).then(function() {
        return changeManualInput(row.id, row.isManualInput);
      }).then(() => {
        this.msgSuccess(text + '成功');
      }).catch(function() {
        row.isManualInput = row.isManualInput === "1" ? "0" : "1";
      });
    },
    handleDetails(row){
      const id = row.id;
      this.$router.push({
        path:`/member/details/${id}`
      })
    },
    initLevelList() {
      this.loading = true;
      listAllLevel().then(response => {
        this.levelList = response.data;
      });
    },

    getAllDistributorList() {
      getSelectList().then(response => {
        this.distributorList = response.data;
        this.newDistributorList = response.data;
        console.log('this.newDistributorList',this.newDistributorList)
      })
    },
    //获取促销员下拉框列表
    getPromoterList() {
      this.listLoading = true;
      getAllPromoter().then(response => {
        this.listLoading = false;
        this.promoterList = response.rows;
        console.log('this.promoterList',this.promoterList)
      })
    },
    /** 查询商城会员列表 */
    getList() {
      this.loading = true;
      // console.log("this.dateRange:" + this.dateRange)
      console.log('this.queryParams',this.queryParams)
      listMember(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
        // console.log("listMember:::",response)
        this.memberList = response.rows;
          //console.log(" this.memberList",this.memberList)
        for (let i = 0; i < this.memberList.length; i++) {
          this.memberList[i].status = this.memberList[i].status.toString();
          if (this.memberList[i].isManualInput) {
            this.memberList[i].isManualInput = this.memberList[i].isManualInput.toString();
          }
         // this.memberList[i].distributorName = this.getDistributorName(this.memberList[i].distributorId)
        }
        this.total = response.total;
        this.loading = false;
      });
    },

    //获取分销商名称
    getDistributorName(id) {
      if(id) {
          var d = this.distributorList.filter(v => {
            return v.id == id
          })
      }
      return d ? d[0].name : "";
    },
    // ID字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 会员等级字典翻译
    memberLevelIdFormat(row, column) {
      // return this.selectDictLabel(this.memberLevelIdOptions, row.memberLevelId);
      for (let i = 0; i< this.levelList.length;i++) {
        if (this.levelList[i].id === row.memberLevelId) {
          return this.levelList[i].name;
        }
      }
    },
    // 用户名字典翻译
    usernameFormat(row, column) {
      return this.selectDictLabel(this.usernameOptions, row.username);
    },
    // 分销商字典翻译
    distributorIdFormat(row, column) {
      if (this.distributorList && this.distributorList.length > 0) {
        for (let i = 0; i < this.distributorList.length; i++) {
          if (this.distributorList[i].id === row.distributorId) {
            return this.distributorList[i].name;
          }
        }
      }

    },
    // 促销员字典翻译
    promoterIdFormat(row, column) {
      if (this.promoterList && this.promoterList.length > 0) {
        for (let i = 0; i < this.promoterList.length; i++) {
          if (this.promoterList[i].id == row.promoterId) {
            return this.promoterList[i].name;
          }
        }
      }
    },

    // 密码字典翻译
    passwordFormat(row, column) {
      return this.selectDictLabel(this.passwordOptions, row.password);
    },
    // 昵称字典翻译
    nicknameFormat(row, column) {
      return this.selectDictLabel(this.nicknameOptions, row.nickname);
    },
    // 手机号码字典翻译
    phoneFormat(row, column) {
      return this.selectDictLabel(this.phoneOptions, row.phone);
    },
    // 性别字典翻译
    genderFormat(row, column) {
      return this.selectDictLabel(this.genderOptions, row.gender);
    },
    // 帐号启用状态:0-&gt;禁用；1-&gt;启用字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    // 注册时间字典翻译
    createTimeFormat(row, column) {
      return this.selectDictLabel(this.createTimeOptions, row.createTime);
    },
    // 更新时间字典翻译
    updateTimeFormat(row, column) {
      return this.selectDictLabel(this.updateTimeOptions, row.updateTime);
    },
    // 头像字典翻译
    iconFormat(row, column) {
      return this.selectDictLabel(this.iconOptions, row.icon);
    },
    // 生日字典翻译
    birthdayFormat(row, column) {
      return this.selectDictLabel(this.birthdayOptions, row.birthday);
    },
    // 所做城市字典翻译
    cityFormat(row, column) {
      return this.selectDictLabel(this.cityOptions, row.city);
    },
    // 职业字典翻译
    jobFormat(row, column) {
      return this.selectDictLabel(this.jobOptions, row.job);
    },
    // 个性签名字典翻译
    personalizedSignatureFormat(row, column) {
      return this.selectDictLabel(this.personalizedSignatureOptions, row.personalizedSignature);
    },
    // 用户来源字典翻译
    sourceTypeFormat(row, column) {
      return this.selectDictLabel(this.sourceTypeOptions, row.sourceType);
    },
    // 积分字典翻译
    integrationFormat(row, column) {
      return this.selectDictLabel(this.integrationOptions, row.integration);
    },
    // 成长值字典翻译
    growthFormat(row, column) {
      return this.selectDictLabel(this.growthOptions, row.growth);
    },
    // 剩余抽奖次数字典翻译
    luckeyCountFormat(row, column) {
      return this.selectDictLabel(this.luckeyCountOptions, row.luckeyCount);
    },
    // 历史积分数量字典翻译
    historyIntegrationFormat(row, column) {
      return this.selectDictLabel(this.historyIntegrationOptions, row.historyIntegration);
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
        memberLevelId: null,
        username: null,
        password: null,
        nickname: null,
        phone: null,
        gender: null,
        status: "1",
        createTime: null,
        updateTime: null,
        icon: null,
        birthday: null,
        city: null,
        job: null,
        personalizedSignature: null,
        sourceType: null,
        integration: null,
        growth: null,
        luckeyCount: null,
        historyIntegration: null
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
      this.queryParams.username = '';
      this.queryParams.nickname = '';
      this.queryParams.phone = '';
      this.queryParams.distributorCode = '';
      this.queryParams.promoterCode = '';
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
      this.iconImg = undefined;
      this.isReadOnly = false;
      this.iconFiles = null;
      this.open = true;
      this.title = "添加商城会员";
      this.isSearch = false;
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      this.isReadOnly = true;
      this.iconImg = undefined;
      this.iconFiles = undefined;
      const id = row.id || this.ids
      getMember(id).then(response => {
        this.form = response.data;
        this.form.status = this.form.status.toString();
        this.open = true;
        this.iconImg = process.env.VUE_APP_BASE_API + response.data.icon;
        this.title = "修改商城会员";
        this.isSearch = true;
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.rules.icon[0].required = false;
      this.$refs["form"].validate(valid => {
        let formData = new FormData();
        formData.append("username",this.form.username);
        formData.append("phone",this.form.phone);
        formData.append("nickname",this.form.nickname);
        formData.append("memberLevelId",this.form.memberLevelId);
        formData.append("status",this.form.status);
        formData.append("iconFiles",this.iconFiles);
        formData.append("gender",this.form.gender);
        if (valid) {
          if (this.form.id != null) {
            if (this.iconImg == null){
              this.msgError("头像不能为空");
              return false;
            }
            formData.append("id",this.form.id);
            updateMember(formData).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            if (this.iconImg == null){
              this.msgError("头像不能为空");
              return false;
            }
            addMember(formData).then(response => {
              this.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
      this.rules.icon[0].required = true;
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm('是否确认删除商城会员编号为"' + ids + '"的数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return delMember(ids);
      }).then(() => {
        this.getList();
        this.msgSuccess("删除成功");
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有商城会员数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return exportMember(queryParams);
      }).then(response => {
        this.download(response.msg);
      })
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
  }
};
</script>

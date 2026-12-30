<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="加盟商姓名" prop="name" label-width="90px">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入加盟商姓名"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="审核状态" prop="auditStatus">
        <el-select v-model="queryParams.auditStatus" placeholder="请选择审核状态" clearable size="small">
          <el-option
            v-for="dict in auditStatusOptions"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="加盟商状态" prop="status" label-width="90px">
        <el-select v-model="queryParams.status" placeholder="请选择加盟商状态" clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="加盟商类型" prop="type" label-width="90px">
        <el-select v-model="queryParams.type" placeholder="请选择加盟商类型" clearable size="small">
          <el-option
            v-for="dict in typeOptions"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="是否直属加盟" prop="isDirectlyUnder" label-width="100px">
        <el-select v-model="queryParams.isDirectlyUnder" placeholder="请选择是否直属加盟" clearable size="small">
          <el-option
            v-for="dict in isDirectlyUnderOptions"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="联系电话" prop="phone" label-width="90px">
        <el-input
          v-model="queryParams.phone"
          placeholder="请输入联系电话"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="审核时间" prop="applyDateRange">
        <el-date-picker
          v-model="auditDateRange"
          size="small"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </el-form-item>
      <el-form-item label="会员注册号码" prop="memberPhone" label-width="100px">
        <el-input
          v-model="queryParams.memberPhone"
          placeholder="请输入会员注册号码"
          clearable
          size="small"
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
          v-hasPermi="['shop:franchisee:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['shop:franchisee:export']"
        >导出</el-button>
      </el-col>
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="franchiseeList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" v-if="false"/>
      <el-table-column label="主键id" align="center" prop="id" v-if="false"/>
      <el-table-column label="加盟商姓名" align="center" prop="name"  width="250"/>
      <el-table-column label="会员注册号码" align="center" prop="memberPhone"  width="110"/>
      <el-table-column label="加盟商类型" align="center" prop="type" :formatter="typeFormat" width="90"/>
      <el-table-column label="省份" align="center" prop="province" width="70"/>
      <el-table-column label="市区" align="center" prop="urbanDistrict" width="70"/>
      <el-table-column label="是否直属加盟" align="center" prop="isDirectlyUnder" :formatter="isDirectlyUnderFormat" />
      <el-table-column label="联系电话" align="center" prop="phone" width="110"/>
      <el-table-column label="邮箱" align="center" prop="email"  />
      <el-table-column label="创建人" align="center" prop="creator" :formatter="creatorFormat" width="70"/>
      <el-table-column label="加盟商状态" align="center" prop="status" width="85">
        <template slot-scope="scope">
          <el-switch
            :disabled="scope.row.auditStatus === 0 || scope.row.auditStatus === 2"
            v-model="scope.row.status"
            active-value="1"
            inactive-value="0"
            @change="handleShowChange(scope.row)"
          ></el-switch>
        </template>
      </el-table-column>
      <el-table-column label="审核状态" align="center" prop="auditStatus" :formatter="auditStatusFormat" width="80"/>
      <el-table-column label="审核人" align="center" prop="approve" :formatter="approveFormat" width="80"/>
      <el-table-column label="审核时间" align="center" prop="approvedTime" width="150">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.approvedTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-upload"
            @click="handleAudit(scope.row)"
            v-show="scope.row.auditStatus === 0"
            v-hasPermi="['shop:franchisee:audit']"
          >审核</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-show="scope.row.auditStatus === 0"
            v-hasPermi="['shop:franchisee:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            v-show="scope.row.auditStatus !== 0"
            @click="handleView(scope.row)"
            v-hasPermi="['shop:franchisee:query']"
          >查看</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['shop:franchisee:remove']"
          >删除</el-button>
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
    <!-- 添加或修改【请填写功能名称】对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="700px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px" :disabled="formDisabled">
        <el-collapse v-model="activeNames">
          <el-collapse-item class="titleFont" title="加盟商信息录入" name="1">
            <el-form-item label="加盟商姓名" prop="name">
              <el-input v-model="form.name" placeholder="请输入加盟商姓名"/>
            </el-form-item>
            <el-form-item label="会员" prop="memberId">
              <el-select v-model="form.memberId" placeholder="请选择会员" :filter-method="filterData" :disabled="memberDisabled" filterable clearable @change="changeVal($event)">
                <el-option
                  v-for="item in newMemberOptions"
                  :key="item.code"
                  :label="item.name"
                  :value="parseInt(item.code)"
                  :disabled="item.disabled">
                  <span style="float: left">{{ item.name }}</span>
                  <span style="float: right; color: #8492a6; font-size: 11px">{{ item.phone}}</span>
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="加盟商类型" prop="type" >
              <el-select v-model="form.type" placeholder="请选择加盟商类型" clearable @change="typeChange">
                <el-option
                  v-for="item in typeOptions"
                  :key="item.code"
                  :label="item.name"
                  :value="parseInt(item.code)"
                ></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="省份" prop="provinceId" v-if="provinceShow" ref="province">
              <el-select v-model="form.provinceId" placeholder="请选择省份" clearable>
                <el-option
                  v-for="item in provinceOptions"
                  :key="item.code"
                  :label="item.name"
                  :value="parseInt(item.code)"
                  :disabled="item.disabled"
                ></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="市区" prop="urbanDistrictId" v-if="urbanDistrictShow" ref="city">
              <el-cascader
                v-model="form.urbanDistrictId" placeholder="请选择市区"
                :options="cityOptions"
                :props="{emitPath: false}"
                filterable
              ></el-cascader>
            </el-form-item>
            <el-form-item label="是否直属加盟" prop="isDirectlyUnder" v-if="isDirectlyUnderShow" ref="under" label-width="48">
              <el-select v-model="form.isDirectlyUnder" placeholder="请选择是否直属加盟" clearable>
                <el-option
                  v-for="dict in isDirectlyUnderOptions"
                  :key="dict.code"
                  :label="dict.name"
                  :value="parseInt(dict.code)"
                ></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="证件类型" prop="certificatesType">
              <el-select filterable v-model="form.certificatesType" placeholder="请选择证件类型" clearable
                         style="width:200px;">
                <el-option
                  v-for="type in certificatesTypeOptions"
                  :key="type.code"
                  :label="type.name"
                  :value="parseInt(type.code)"
                ></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="证件号码" prop="certificatesNo">
              <el-input v-model="form.certificatesNo" placeholder="请输入证件号码" style="width:200px;"/>
            </el-form-item>
            <el-form-item label="证件正面" prop="identityPicPositive" ref="pos">
              <el-upload action="#"
                         :show-file-list="false"
                         :before-upload="beforeUpload1"
                         :http-request="requestUpload1">
                <img v-if="form.identityPicPositive" :src="form.identityPicPositive" width="120px">
                <i v-else class="el-icon-plus el-upload--picture-card"></i>
              </el-upload>
            </el-form-item>
            <el-form-item label="证件反面" prop="identityPicNegative" ref="negative">
              <el-upload action="#"
                         :show-file-list="false"
                         :before-upload="beforeUpload2"
                         :http-request="requestUpload2">
                <img v-if="form.identityPicNegative" :src="form.identityPicNegative" width="120px">
                <i v-else class="el-icon-plus el-upload--picture-card"></i>
              </el-upload>
            </el-form-item>
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入联系电话"/>
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱"/>
            </el-form-item>
          </el-collapse-item>
          <el-collapse-item class="titleFont" title="银行卡信息录入" name="2">
            <el-form-item label="所属银行" prop="bankName">
              <el-input v-model="form.bankName" placeholder="请输入所属银行"/>
            </el-form-item>
            <el-form-item label="卡号" prop="cardNumber">
              <el-input v-model="form.cardNumber" placeholder="请输入卡号"/>
            </el-form-item>
            <el-form-item label="持卡人姓名" prop="cardName">
              <el-input v-model="form.cardName" placeholder="请输入持卡人姓名"/>
            </el-form-item>
          </el-collapse-item>
        </el-collapse>
      </el-form>
      <div slot="footer" class="dialog-footer" v-if="buttonShow">
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
      <div slot="footer" class="dialog-footer" v-if="auditButtonShow">
        <el-button type="primary" @click="auditFranchisee(1)" :loading="passLoading">审核通过</el-button>
        <el-button @click="auditFranchisee(2)" :loading="rejectLoading">审核拒绝</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listFranchisee, getFranchisee, delFranchisee, addFranchisee, updateFranchisee,
         exportFranchisee, getMember, getProvinceList, getCityList, getAreaList, auditFranchisee, changeStatus } from "@/api/shop/franchisee";
import defaultIcon from "@/assets/default_images/load_failure.jpg";
import {FranchiseeType, FranchiseeAuditStatus, FranchiseeIsDirectlyUnder, CertificatesTypeOptions, FranchiseeStatus } from '@/enums/shop/franchiseeEnum'
import { listUser} from "@/api/system/user";
export default {
  name: "Franchisee",
  components: {
  },
  data() {
    const changeVals = (rule,memberId,callback) => {
      for(var i=0;i<this.memberOptions.length;i++) {
        if(memberId==this.memberOptions[i].code) {
          if(!this.memberOptions[i].distributorId) {
            callback(new Error("当前用户不是分销商!"));
             return false;
          }
        }
      }
      callback();
    };

    const cardVal = (rule,value,callback) => {
      if (value === null || value === undefined || value === ''){
        callback(new Error("证件号码不能为空"));
      }else {
        if (this.form.certificatesType === 1) {
          const reg = /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/;
          if (!reg.test(value)) {
            callback(new Error("身份证格式不正确"));
          }
        }
      }
      callback();
    };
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
      // 【请填写功能名称】表格数据
      franchiseeList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 审核状态字典
      auditStatusOptions: FranchiseeAuditStatus,
      // 加盟商状态字典
      statusOptions: FranchiseeStatus,
      // 加盟商类型字典
      typeOptions: FranchiseeType,
      // 是否直属加盟字典
      isDirectlyUnderOptions: FranchiseeIsDirectlyUnder,
      // 证件类型字典
      certificatesTypeOptions: CertificatesTypeOptions,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: null,
        auditStatus: null,
        status: null,
        type: null,
        isDirectlyUnder: null,
        certificatesType: null,
        certificatesNo: null,
        identityPicPositive: null,
        identityPicNegative: null,
        phone: null,
        email: null,
        creator: null,
        approve: null,
        approvedTime: null,
        provinceId: null,
        urbanDistrictId: null,
        memberId: null,
        applyBeginTime: null,
        applyEndTime:null,
        memberPhone: null,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        name:[
          {required: true,message:'名称不能为空',trigger:'blur'},
          { min: 1, max: 100, message: '最大长度为 100 个字符', trigger: 'blur' }
        ],
        memberId: [
          {required: true,trigger:'change', validator: changeVals}

        ],
        type: [
          {required: true, message:'加盟商类型不能为空', trigger:'change'}
        ],
        provinceId: [
          {required: true, message:'省份不能为空', trigger:'change'}
        ],
        urbanDistrictId: [
          {required: true, message:'市区不能为空', trigger:'change'}
        ],
        identityPicPositive: [
          {required: true,message:'证件正面照片不能为空',trigger:'blur'}
        ],
        identityPicNegative: [
          {required: true,message:'证件反面照片不能为空',trigger:'blur'}
        ],
        certificatesType: [
          {required: true, message:'证件类型不能为空', trigger:'change'}
        ],
        certificatesNo: [
          {required: true, trigger:'blur', validator: cardVal},
          { min: 1, max: 50, message: '最大长度为 50 个字符', trigger: 'blur' }
        ],
        phone: [
          {required: true, message: '联系电话不能为空', trigger:'blur'},
          { min: 1, max: 20, message: '最大长度为 20 个字符', trigger: 'blur' }
        ],
        email: [
          { max: 50, message: '最大长度为 50 个字符', trigger: 'blur' }
        ],
        bankName: [
          {required: true, message: '所属银行不能不为空', trigger:'blur'},
          { min: 1, max: 50, message: '最大长度为 50 个字符', trigger: 'blur' }
        ],
        cardNumber: [
          {required: true, message: '卡号不能为空', trigger:'blur'},
          { min: 1, max: 50, message: '最大长度为 50 个字符', trigger: 'blur' }
        ],
        cardName: [
          {required: true, message: '持卡人姓名不能为空', trigger:'blur'},
          { min: 1, max: 50, message: '最大长度为 50 个字符', trigger: 'blur' }
        ],
        isDirectlyUnder: [
          {required: true, message:'是否直属加盟商不能为空', trigger:'change'}
        ]
      },
      identityPicPositiveImg: null,
      identityPicNegativeImg: null,
      identityPicPositiveFile: null,
      identityPicNegativeFile: null,
      defaultImageUrl: defaultIcon,
      activeNames: ['1','2'],
      provinceShow: false,
      urbanDistrictShow: false,
      isDirectlyUnderShow: false,
      memberOptions: [],
      provinceOptions: [],
      cityOptions: [],
      urbanDistrictId: null,
      provinceId: null,
      areaOptions: [],
      memberId: null,
      formDisabled: false,
      buttonShow: true,
      auditButtonShow: false,
      userOptions:[],
      auditDateRange: [],
      newMemberOptions: [],
      submitLoading: false,
      passLoading: false,
      rejectLoading: false,
      memberDisabled: false,
    };
  },
  created() {
    this.getList();
    this.getAreaOptions();
    listUser().then(response => {
      this.userOptions = response.rows;
    });
  },
  methods: {
    /** 查询【请填写功能名称】列表 */
    getList() {
      this.loading = true;
      this.addDateRange(this.auditDateRange);
      listFranchisee(this.queryParams).then(response => {
        this.franchiseeList = response.rows;
        console.log(this.franchiseeList)
        for (let i = 0; i < this.franchiseeList.length; i++) {
          this.franchiseeList[i].status = this.franchiseeList[i].status.toString();
          if (this.franchiseeList[i].urbanDistrict === '市辖区') {
            this.franchiseeList[i].urbanDistrict = this.franchiseeList[i].cityName;
          }
          if (this.franchiseeList[i].cityName) {
            this.franchiseeList[i].province = this.franchiseeList[i].cityName;
          }
        }
        this.total = response.total;
        this.loading = false;
      });
    },
    // 审核状态字典翻译
    auditStatusFormat(row, column) {
      for (const o of FranchiseeAuditStatus) {
        if (row.auditStatus === o.code) {
          return o.name;
        }
      }
    },
    // 加盟商状态字典翻译
    statusFormat(row, column) {
      for (const o of FranchiseeStatus) {
        if (row.status === o.code) {
          return o.name
        }
      }
    },
    // 加盟商类型字典翻译
    typeFormat(row, column) {
      for (const o of FranchiseeType) {
        if (row.type === o.code) {
          return o.name
        }
      }
    },
    // 是否直属加盟字典翻译
    isDirectlyUnderFormat(row, column) {
      for (const o of FranchiseeIsDirectlyUnder) {
        if (row.isDirectlyUnder === o.code) {
          return o.name
        }
      }
    },
    // 创建人id字典翻译
    creatorFormat(row, column) {
      for (const o of this.userOptions) {
        if (row.creator === o.id) {
          return o.userName;
        }
      }
    },
    // 审核人id字典翻译
    approveFormat(row, column) {
      for (const o of this.userOptions) {
        if (row.approve === o.id) {
          return o.userName;
        }
      }
    },
    // 省份id字典翻译
    provinceIdFormat(row, column) {
      for (const o of this.areaOptions) {
        if (row.provinceId === o.id) {
          return o.name
        }
      }
    },
    // 市区id字典翻译
    urbanDistrictIdFormat(row, column) {
      for (const o of this.areaOptions) {
        if (row.urbanDistrictId === o.id) {
          return o.name
        }
      }
    },
    // 会员id字典翻译
    memberIdFormat(row, column) {
      return this.selectDictLabel(this.memberIdOptions, row.memberId);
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
        auditStatus: 0,
        status: 0,
        type: null,
        isDirectlyUnder: null,
        certificatesType: null,
        certificatesNo: null,
        identityPicPositive: null,
        identityPicNegative: null,
        phone: null,
        email: null,
        creator: null,
        createTime: null,
        approve: null,
        approvedTime: null,
        provinceId: null,
        urbanDistrictId: null,
        memberId: null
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
      this.auditDateRange = [];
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
      this.provinceShow = false;
      this.urbanDistrictShow = false;
      this.isDirectlyUnderShow = false;
      this.submitLoading = false;
      this.formDisabled = false;
      this.buttonShow = true;
      this.auditButtonShow = false;
      this.memberDisabled = false;
      this.identityPicPositiveImg = null;
      this.identityPicNegativeImg = null;
      this.urbanDistrictId = null;
      this.provinceId = null;
      this.provinceOptions = [];
      this.cityOptions = [];
      this.activeNames = ['1','2'];
      this.getMemberOptions(0);
      this.open = true;
      this.title = "添加【加盟商】";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      this.provinceShow = false;
      this.urbanDistrictShow = false;
      this.isDirectlyUnderShow = false;
      this.buttonShow = true;
      this.auditButtonShow = false;
      const id = row.id || this.ids;
      this.formDisabled = false;
      this.activeNames = ['1','2'];
      this.submitLoading = false;
      this.memberDisabled = true;
      getFranchisee(id).then(response => {
        this.form = response.data;
        this.form.identityPicPositive = this.getFilePath(this.form.identityPicPositive);
        this.form.identityPicNegative = this.getFilePath(this.form.identityPicNegative);
        if (response.data.type === 2) {
          this.urbanDistrictId = this.form.urbanDistrictId;
        }
        if (response.data.type === 3) {
          this.provinceId = this.form.provinceId;
        }
        this.memberId = response.data.memberId;
        this.getMemberOptions(this.memberId);
        if (this.form.type === 2) {
          this.getCityOptions(this.urbanDistrictId)
          this.urbanDistrictShow = true;
        } else if (this.form.type === 0 || this.form.type === 1) {
          this.getCityOptions(1)
          this.urbanDistrictShow = true;
        }
        if (this.form.type === 3) {
          this.getProvinceOptions(this.provinceId);
          this.provinceShow = true;
        }
        if (this.form.type != 3 && this.form.type != 2) {
          this.isDirectlyUnderShow = true;
        }
        this.open = true;
        this.title = "修改【加盟商】";
      });
    },
    /** 审核按钮 */
    handleAudit(row) {
      this.reset();
      this.provinceShow = false;
      this.urbanDistrictShow = false;
      this.isDirectlyUnderShow = false;
      const id = row.id || this.ids;
      this.formDisabled = true;
      this.buttonShow = false;
      this.auditButtonShow = true;
      this.activeNames = ['1'];
      this.passLoading = false;
      this.rejectLoading = false;
      getFranchisee(id).then(response => {
        this.form = response.data;
        this.form.identityPicPositive = this.getFilePath(this.form.identityPicPositive);
        this.form.identityPicNegative = this.getFilePath(this.form.identityPicNegative);
        this.urbanDistrictId = this.form.urbanDistrictId;
        this.provinceId = this.form.provinceId;
        this.getMemberOptions(this.form.memberId);
        if (this.form.type === 2) {
          this.getCityOptions(this.urbanDistrictId)
          this.urbanDistrictShow = true;
        } else if (this.form.type === 0 || this.form.type === 1) {
          this.getCityOptions(1)
          this.urbanDistrictShow = true;
        }
        if (this.form.type === 3) {
          this.getProvinceOptions(this.provinceId);
          this.provinceShow = true;
        }
        if (this.form.type != 3 && this.form.type != 2) {
          this.isDirectlyUnderShow = true;
        }
        this.open = true;
        this.title = "审核【加盟商】";
      });
    },
    /** 查看按钮 */
    handleView(row) {
      this.reset();
      this.provinceShow = false;
      this.urbanDistrictShow = false;
      this.isDirectlyUnderShow = false;
      const id = row.id || this.ids;
      this.formDisabled = true;
      this.buttonShow = false;
      this.auditButtonShow = false;
      this.activeNames = ['1'];
      getFranchisee(id).then(response => {
        this.form = response.data;
        this.form.identityPicPositive = this.getFilePath(this.form.identityPicPositive);
        this.form.identityPicNegative = this.getFilePath(this.form.identityPicNegative);
        this.urbanDistrictId = this.form.urbanDistrictId;
        this.provinceId = this.form.provinceId;
        this.getMemberOptions(this.form.memberId);
        if (this.form.type === 2) {
          this.getCityOptions(this.urbanDistrictId)
          this.urbanDistrictShow = true;
        } else if (this.form.type === 0 || this.form.type === 1) {
          this.getCityOptions(1)
          this.urbanDistrictShow = true;
        }
        if (this.form.type === 3) {
          this.getProvinceOptions(this.provinceId);
          this.provinceShow = true;
        }
        if (this.form.type != 3 && this.form.type != 2) {
          this.isDirectlyUnderShow = true;
        }
        this.open = true;
        this.title = "查看【加盟商】";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          this.submitLoading = true;
          if (this.form.id != null) {
            let formData = new FormData()
            formData.append("id", this.form.id);
            formData.append("name", this.form.name);
            formData.append("memberId", this.form.memberId);
            formData.append("type", this.form.type);
            if (this.form.isDirectlyUnder != null) {
              formData.append("isDirectlyUnder", this.form.isDirectlyUnder)
            }
            if (this.form.urbanDistrictId != null) {
              formData.append("urbanDistrictId", this.form.urbanDistrictId);
            }
            if (this.form.provinceId != null) {
              formData.append("provinceId", this.form.provinceId);
            }
            formData.append("certificatesType", this.form.certificatesType);
            formData.append("certificatesNo", this.form.certificatesNo);
            if (this.identityPicPositiveFile) {
              formData.append("identityPicPositiveFile", this.identityPicPositiveFile);
            }
            if (this.identityPicNegativeFile) {
              formData.append("identityPicNegativeFile", this.identityPicNegativeFile);
            }
            formData.append("phone", this.form.phone);
            if (this.form.email != null) {
              formData.append("email", this.form.email);
            }
            formData.append("bankName", this.form.bankName);
            formData.append("cardNumber", this.form.cardNumber);
            formData.append("cardName", this.form.cardName);
            updateFranchisee(formData).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
              setTimeout(() => {
                this.submitLoading = false
              }, 3000)
            }).catch(err => {
              this.submitLoading = false
            });
          } else {
            let formData = new FormData()
            formData.append("name", this.form.name);
            formData.append("memberId", this.form.memberId);
            formData.append("type", this.form.type);
            if (this.form.isDirectlyUnder != null) {
              formData.append("isDirectlyUnder", this.form.isDirectlyUnder)
            }
            if (this.form.urbanDistrictId != null) {
              formData.append("urbanDistrictId", this.form.urbanDistrictId);
            }
            if (this.form.provinceId != null) {
              formData.append("provinceId", this.form.provinceId);
            }
            formData.append("certificatesType", this.form.certificatesType);
            formData.append("certificatesNo", this.form.certificatesNo);
            if (this.identityPicPositiveFile) {
              formData.append("identityPicPositiveFile", this.identityPicPositiveFile);
            }
            if (this.identityPicNegativeFile) {
              formData.append("identityPicNegativeFile", this.identityPicNegativeFile);
            }
            formData.append("phone", this.form.phone);
            if (this.form.email != null) {
              formData.append("email", this.form.email);
            }
            formData.append("bankName", this.form.bankName);
            formData.append("cardNumber", this.form.cardNumber);
            formData.append("cardName", this.form.cardName);
            addFranchisee(formData).then(response => {
              this.msgSuccess("新增成功");
              this.open = false;
              this.getList();
              setTimeout(() => {
                this.submitLoading = false
              }, 3000)
            }).catch(err => {
              this.submitLoading = false
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm('是否确认删除【加盟商】编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delFranchisee(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有【加盟商】数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportFranchisee(queryParams);
        }).then(response => {
          this.download(response.msg);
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
    beforeUpload1(file) {
      this.openLoading();
      var fileMaxSize = parseFloat(this.fileMaxSize);
      console.log("fileMaxSize:" + fileMaxSize)
      if (file.type.indexOf("image/") === -1) {
        this.msgError('文件上传错误，请上传图片类型为,如：JPG，PNG后缀的文件。');
        this.loadingImg.close();
        return false;
      }else if(file.size > fileMaxSize * 1024 * 1024){
        this.msgError('上传图片不能大于' + fileMaxSize + 'M');
        this.loadingImg.close();
        return false;
      } else {
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = () => {
          this.form.identityPicPositive = reader.result;
          if (this.$refs.pos) {
            this.$refs.pos.clearValidate();
          }
        };
      }
      this.loadingImg.close();
    },
    beforeUpload2(file) {
      this.openLoading();
      var fileMaxSize = parseFloat(this.fileMaxSize);
      if (file.type.indexOf("image/") === -1) {
        this.msgError('文件上传错误，请上传图片类型为,如：JPG，PNG后缀的文件。');
        this.loadingImg.close();
        return false;
      }else if(file.size > fileMaxSize * 1024 * 1024){
        this.msgError('上传图片不能大于' + fileMaxSize + 'M');
        this.loadingImg.close();
        return false;
      } else {
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = () => {
          this.form.identityPicNegative = reader.result;
          if (this.$refs.negative) {
            this.$refs.negative.clearValidate();
          }
        };
      }
      this.loadingImg.close();
    },
    requestUpload1(file) {
      this.identityPicPositiveFile = file.file;
    },
    requestUpload2(file) {
      this.identityPicNegativeFile = file.file;
    },
    getFilePath(data ,isPreview){
      if(data){
        if(isPreview){
          return [process.env.VUE_APP_BASE_API + data]
        }else{
          return process.env.VUE_APP_BASE_API + data;
        }
      }else{
        return null
      }
    },
    getMemberOptions(type) {
      getMember(type).then(response => {
        let options = null;
        let optionArr = [];
        for (let i = 0; i < response.data.length; i++) {
          options = {};
          options.code = response.data[i].id;
          options.phone = response.data[i].phone;
          options.name = response.data[i].username;
          options.disabled = response.data[i].disabled
          options.distributorId = response.data[i].distributorId
          options.merberid = response.data[i].merberid
          optionArr.push(options);
        }
        this.memberOptions = optionArr;
        this.newMemberOptions = this.memberOptions;
      })
    },
    typeChange() {
      this.form.urbanDistrictId = null;
      this.form.provinceId = null
      if (this.form.type === 2 && this.urbanDistrictId == null) {
        this.getCityOptions(2)
      } else if (this.form.type === 2 && this.urbanDistrictId != null) {
        this.getCityOptions(this.urbanDistrictId)
      }else if (this.form.type === 0 || this.form.type === 1) {
        this.getCityOptions(1)
      }
      if (this.form.type === 3 && this.provinceId != null) {
        this.getProvinceOptions(this.provinceId);
      }else if (this.form.type === 3 && this.provinceId == null) {
        this.getProvinceOptions(0)
      }
      if (this.form.type === 3) {
        this.provinceShow = true;
        this.urbanDistrictShow = false;
        this.form.urbanDistrictId = null;
        if (this.$refs.city) {
          this.$refs.city.clearValidate();
        }
      } else {
        this.urbanDistrictShow = true;
        this.provinceShow = false;
        this.form.provinceId = null;
        if (this.$refs.province) {
          this.$refs.province.clearValidate();
        }
      }
      if (this.form.type === 0 || this.form.type === 1) {
        this.isDirectlyUnderShow = true;
      } else {
        this.isDirectlyUnderShow = false;
        this.form.isDirectlyUnder = null;
        if (this.$refs.under) {
          this.$refs.under.clearValidate();
        }
      }
      if (this.form.type === "") {
        this.provinceShow = false;
        this.urbanDistrictShow = false;
        this.isDirectlyUnderShow = false;
        this.form.urbanDistrictId = null;
        this.form.provinceId = null
        this.form.isDirectlyUnder = null;
        if (this.$refs.province) {
          this.$refs.city.clearValidate();
          this.$refs.province.clearValidate();
          this.$refs.under.clearValidate();
        }
      }
    },
    getProvinceOptions(type) {
      getProvinceList(type).then(response => {
        let options = null;
        let optionArr = [];
        for (let i = 0; i < response.data.length; i++) {
          options = {};
          options.code = response.data[i].id;
          options.name = response.data[i].name;
          options.disabled = response.data[i].disabled;
          optionArr.push(options);
        }
        this.provinceOptions = optionArr;
      })
    },
    getCityOptions(type) {
      getCityList(type).then(response => {
        let options = null;
        let optionArr = [];
        for (let i = 0; i < response.data.length; i++) {
          options = {};
          options.value = response.data[i].id;
          options.label = response.data[i].name;
          options.disabled = response.data[i].disabled;
          let cityOptionArr = [];
          for (let j = 0; j < response.data[i].cityModelList.length; j++) {
            let cityOptions = {};
            cityOptions.value = response.data[i].cityModelList[j].id;
            cityOptions.label = response.data[i].cityModelList[j].name;
            cityOptions.disabled = response.data[i].cityModelList[j].disabled;
            cityOptionArr.push(cityOptions)
          }
          options.children = cityOptionArr;
          optionArr.push(options);
        }
        this.cityOptions = optionArr;
      })
    },
    getAreaOptions() {
      getAreaList().then(response => {
        this.areaOptions = response.data;
      })
    },
    auditFranchisee(status) {
      let formData = new FormData()
      formData.append("id", this.form.id);
      formData.append("status", status);
      if (status === 1) {
        this.passLoading = true;
      } else {
        this.rejectLoading = true
      }
      auditFranchisee(formData).then(response => {
        this.msgSuccess("审核成功");
        this.open = false;
        this.getList();
        setTimeout(() => {
          this.passLoading = false;
          this.rejectLoading = false;
        }, 3000)
      })
    },
    //时间
    addDateRange(dateRange2) {
      if (null != dateRange2 && '' !== dateRange2) {
        this.queryParams.applyBeginTime = dateRange2[0]
        this.queryParams.applyEndTime = dateRange2[1]
      }
    },
    handleShowChange(row){
      let text = row.status === "1" ? "开启" : "关闭";
      this.$confirm("确认要" + text + row.name + "的状态吗", "警告", {
        confirmButtonText: "确认",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        let formData = new FormData()
        formData.append("id", row.id);
        formData.append("status", row.status);
        return changeStatus(formData);
      }).then(() => {
        this.msgSuccess(text + "成功");
      }).catch(function() {
        row.status = row.status === "0" ? "1" : "0";
      });
    },
    filterData(val) {
      if (val) {
        this.newMemberOptions = this.memberOptions.filter((item) => {
          if (!!~item.name.indexOf(val) || !!~item.name.toUpperCase().indexOf(val.toUpperCase()) ||
            !!~item.phone.indexOf(val)) {
            return true
          }
        })
      } else {
        this.newMemberOptions = this.memberOptions;
      }
    },
    changeVal(memberId) {
      this.getMemberOptions(0)
      // if (callback === false) {
      //   console.log("this.memberId");
      //   console.log(this.memberId);
      //   if (this.memberId) {
      //     this.getMemberOptions(this.memberId);
      //   } else {
      //     this.getMemberOptions(0)
      //   }
      // }
    }
  }
};
</script>
<style>
.titleFont /deep/ .el-collapse-item__header {
    font-size: 18px;
    font-weight: 500;
}
</style>

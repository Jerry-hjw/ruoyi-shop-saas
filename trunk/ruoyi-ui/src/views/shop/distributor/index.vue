<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="分销商名称" prop="name" label-width="auto">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入分销商名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
<!--      <el-form-item label="类型" prop="type">-->
<!--        <el-select v-model="queryParams.type" placeholder="请选择分销商类型" clearable size="small">-->
<!--          <el-option-->
<!--            v-for="dict in typeOptions"-->
<!--            :key="dict.dictValue"-->
<!--            :label="dict.dictLabel"-->
<!--            :value="dict.dictValue"-->
<!--          />-->
<!--        </el-select>-->
<!--      </el-form-item>-->
      <el-form-item label="会员注册号码" prop="memberPhone" label-width="100px">
        <el-input
          v-model="queryParams.memberPhone"
          placeholder="请输入会员注册号码"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="分销商编码" prop="distributorCode" label-width="90px">
        <el-input
          v-model="queryParams.distributorCode"
          placeholder="请输入分销商编码"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="联系电话" prop="contactsPhone" label-width="90px">
        <el-input
          v-model="queryParams.contactsPhone"
          placeholder="请输入联系电话"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="审核状态" prop="auditStatus" label-width="90px">
        <el-select v-model="queryParams.auditStatus" placeholder="请选择分销商状态" filterable clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="分销商类型" prop="distributorType" label-width="90px">
        <el-select v-model="queryParams.distributorType" placeholder="请选择分销商类型" filterable clearable size="small">
          <el-option
            v-for="dict in distributorTypeOptions"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
<!--      <el-form-item label="审批人账号" prop="approvedBy">-->
<!--        <el-input-->
<!--          v-model="queryParams.approvedBy"-->
<!--          placeholder="请输入审批人账号"-->
<!--          clearable-->
<!--          size="small"-->
<!--          @keyup.enter.native="handleQuery"-->
<!--        />-->
<!--      </el-form-item>-->
<!--      <el-form-item label="佣金分成比例" prop="shareRatio">-->
<!--        <el-input-->
<!--          v-model="queryParams.shareRatio"-->
<!--          placeholder="请输入佣金分成比例"-->
<!--          clearable-->
<!--          size="small"-->
<!--          @keyup.enter.native="handleQuery"-->
<!--        />-->
<!--      </el-form-item>-->
      <el-form-item label="申请时间" prop="applyDateRange">
        <el-date-picker
          v-model="applyDateRange"
          size="small"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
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
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="primary"-->
<!--          icon="el-icon-plus"-->
<!--          size="mini"-->
<!--          @click="handleAdd"-->
<!--          v-hasPermi="['shop:distributor:add']"-->
<!--        >新增</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="success"-->
<!--          icon="el-icon-edit"-->
<!--          size="mini"-->
<!--          :disabled="single"-->
<!--          @click="handleUpdate"-->
<!--          v-hasPermi="['shop:distributor:edit']"-->
<!--        >修改</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="danger"-->
<!--          icon="el-icon-delete"-->
<!--          size="mini"-->
<!--          :disabled="multiple"-->
<!--          @click="handleDelete"-->
<!--          v-hasPermi="['shop:distributor:remove']"-->
<!--        >删除</el-button>-->
<!--      </el-col>-->
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['shop:distributor:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="distributorList" @selection-change="handleSelectionChange">
<!--      <el-table-column type="selection" width="55" align="center" />-->
      <el-table-column label="申请编号" align="center" prop="id" width="80px"/>
      <el-table-column label="分销商名称" align="center" prop="name" width="100px"/>
      <el-table-column label="会员注册号码" align="center" prop="memberPhone" width="110px"/>
      <el-table-column label="联系电话" align="center" prop="contactsPhone" width="110px"/>
      <el-table-column label="分销商类型" align="center" prop="distributorType" width="90px">
        <template slot-scope="scope">{{scope.row.distributorType | distributorTypeFormat}}</template>
      </el-table-column>
      <el-table-column label="分销商编码" align="center" prop="distributorCode" width="90px"/>
      <el-table-column label="分成比例" align="center" prop="shareRatio" width="80px">
        <template slot-scope="scope">
          <span>{{scope.row.shareRatio +'%'}}</span>
        </template>
      </el-table-column>
      <!--      <el-table-column label="分销商类型" align="center" prop="type" :formatter="typeFormat" />-->
      <el-table-column label="上级分销商" align="center" prop="secDistributorName" />
      <el-table-column label="审批人" align="center" prop="approvedName" />
      <el-table-column label="会员等级" align="center" prop="memberLevelName" width="80px"/>
      <el-table-column label="审核状态" align="center" prop="auditStatus" :formatter="statusFormat" width="100px"/>
      <el-table-column label="申请时间" align="center" prop="createTime"/>
      <el-table-column label="审批时间" align="center" prop="auditTime"/>
      <el-table-column label="状态" align="center" prop="status" width="70">
        <template slot-scope="scope">
          <el-switch
            :disabled="scope.row.auditStatus == 0 || scope.row.auditStatus == 2"
            v-model="scope.row.status"
            active-value="1"
            inactive-value="0"
            @change="handleShowChange(scope.row)"
          ></el-switch>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="300">
        <template slot-scope="scope">
          <el-button
            v-if="scope.row.auditStatus == 0"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row,1)"
            v-hasPermi="['shop:withdrawRecord:approve']"
          >审批</el-button>
          <el-button
            v-if="scope.row.auditStatus == 0 || scope.row.auditStatus == 1"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row,0)"
            v-hasPermi="['shop:distributor:edit']"
          >修改</el-button>
          <el-button
            v-if="scope.row.auditStatus == 1 || scope.row.auditStatus == 2"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row,2)"
            v-hasPermi="['shop:distributor:edit']"
          >查看</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="toViewMember(scope.row)"
            v-hasPermi="['shop:distributor:edit']"
          >查看推荐会员</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="toViewOrder(scope.row)"
            v-hasPermi="['shop:distributor:edit']"
          >分销商订单</el-button>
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

    <!-- 添加或修改分销商对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="120px" >

        <el-form-item label="分销商类型" prop="distributorType">
          <!--          <el-input :disabled="form.auditStatus == 1|| form.auditStatus == 2 || approver" placeholder="请输入分销商类型" style="width:200px;" value="企业/组织" v-if="form.distributorType == 0"/>-->
          <!--          <el-input :disabled="form.auditStatus == 1|| form.auditStatus == 2 || approver" placeholder="请输入分销商类型" style="width:200px;" value="个人" v-else/>-->
          <el-select filterable :disabled="true" v-model="form.distributorType" placeholder="请选择分销商类型" style="width:200px;">
            <el-option
              v-for="type in distributorTypeOptions"
              :key="type.value"
              :label="type.label"
              :value="type.value"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="会员账号" prop="shopMemberId">
          <el-select filterable @change="$forceUpdate()" :disabled="buttonType!=3" v-model="form.memberId" placeholder="关联会员账号" style="width:200px;">
            <el-option
              v-for="(value, key) in shopMemberOptions"
              :key="key"
              :label="value"
              :value="parseInt(key)"
              style="width: 198px"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="姓名" prop="name" v-if="form.distributorType == 1">
          <el-input :disabled="(buttonType!=3&&buttonType!=1)" v-model="form.name" placeholder="请输入分销商名称" style="width:200px;" />
        </el-form-item>
        <el-form-item label="单位名称" prop="name" v-if="form.distributorType == 0">
          <el-input :disabled="(buttonType!=3&&buttonType!=1)" v-model="form.name" placeholder="请输入单位名称" style="width:200px;" />
        </el-form-item>
        <el-form-item label="单位性质" prop="companyType" v-if="form.distributorType == 0">
          <el-select filterable :disabled="(buttonType!=3&&buttonType!=1)" v-model="form.companyType" placeholder="请选择单位性质" style="width:200px;">
            <el-option
              v-for="type in companyTypeOptions"
              :key="type.value"
              :label="type.label"
              :value="type.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="证件类型" prop="certificatesType" v-if="form.distributorType == 0">
          <el-select filterable @change="$forceUpdate()" :disabled="(buttonType!=3&&buttonType!=1)" v-model="form.certificatesType" placeholder="请选择证件类型" style="width:200px;">
            <el-option
              v-for="type in certificatesTypeOptions"
              :key="type.value"
              :label="type.label"
              :value="type.value"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="证件类型" prop="certificatesTypePerson" v-if="form.distributorType == 1">
          <el-select filterable @change="$forceUpdate()" :disabled="(buttonType!=3&&buttonType!=1)" v-model="form.certificatesTypePerson" placeholder="请选择证件类型" style="width:200px;">
            <el-option
              v-for="type in certificatesTypePersonOptions"
              :key="type.value"
              :label="type.label"
              :value="type.value"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="证件号码" prop="certificatesNo">
          <el-input v-model="form.certificatesNo" placeholder="请输入证件号码" :disabled="(buttonType!=3&&buttonType!=1)" style="width:200px;"/>
        </el-form-item>
        <el-form-item label="证件正面"  prop="identityPicPositive" v-if="form.distributorType == 1 && (buttonType!=3&&buttonType!=1)">
            <el-image
              style="height: 120px;width:120px"
              :src="getFilePath(form.identityPicPositive)"
              :preview-src-list="getFilePath(form.identityPicPositive, true)">
              <div slot="error" class="image-slot">
                <img :src="defaultImageUrl" style="height: 100px; width: 150px" alt="">
              </div>
            </el-image>
        </el-form-item>
        <el-form-item label="证件正面"  prop="identityPicPositive" v-if="form.distributorType == 1 && !(buttonType!=3&&buttonType!=1)">
          <el-upload  action="#"
                      :show-file-list="false"
                      :before-upload="beforeUpload1"
                      :http-request="requestUpload1">
            <img v-if="identityPicPositiveImg" :src="identityPicPositiveImg" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
          </el-upload>
        </el-form-item>
        <el-form-item label="证件反面" prop="identityPicNegative" v-if="form.distributorType == 1 && (buttonType!=3&&buttonType!=1)">
            <el-image
              style="height: 120px;width:120px"
              :src="getFilePath(form.identityPicNegative)"
              :preview-src-list="getFilePath(form.identityPicNegative, true)">
              <div slot="error" class="image-slot">
                <img :src="defaultImageUrl" style="height: 100px; width: 150px" alt="">
              </div>
            </el-image>
        </el-form-item>
        <el-form-item label="证件反面" prop="identityPicNegative" v-if="form.distributorType == 1 && !(buttonType!=3&&buttonType!=1)">
            <el-upload  action="#"
                        :show-file-list="false"
                        :before-upload="beforeUpload2"
                        :http-request="requestUpload2">
              <img v-if="identityPicNegativeImg" :src="identityPicNegativeImg" width="120px">
              <i v-else class="el-icon-plus el-upload--picture-card"></i>
            </el-upload>
        </el-form-item>
        <el-form-item label="证件照片" prop="certificatesPic" v-if="form.distributorType == 0 && (form.auditStatus == 1|| form.auditStatus == 2 || approver)">
            <img  :src="getFilePath(form.certificatesPic)" width="120px">
        </el-form-item>
        <el-form-item label="证件照片" prop="certificatesPic" v-if="form.distributorType == 0 && !approver && isSearch">
          <el-upload  action="#"
                      :show-file-list="false"
                      :before-upload="beforeUpload"
                      :http-request="requestUpload">
            <img  v-if="certificatesPicImg" :src="certificatesPicImg" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
          </el-upload>
        </el-form-item>
        <el-form-item label="联系人" prop="contactsPerson" v-if="form.distributorType == 0">
          <el-input v-model="form.contactsPerson" :disabled="(buttonType!=3&&buttonType!=1)" style="width:200px;"/>
        </el-form-item>
        <el-form-item label="联系电话" prop="contactsPhone">
          <el-input v-model="form.contactsPhone" :disabled="(buttonType!=3&&buttonType!=1)" style="width:200px;"/>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" :disabled="(buttonType!=3&&buttonType!=1)" style="width:200px;"/>
        </el-form-item>
        <el-form-item label="上级分销商" prop="email" v-if="form.secDistributor">
          <el-input v-model="form.secDistributor.name" :disabled="true" style="width:200px;"/>
        </el-form-item>
<!--        <el-form-item label="分销商等级" prop="type">-->
<!--          <el-select filterable :disabled="form.auditStatus == 2 || disabled || isView"  v-model="form.type" placeholder="请选择分销商类型">-->
<!--            <el-option-->
<!--              v-for="dict in typeOptions"-->
<!--              :key="dict.dictValue"-->
<!--              :label="dict.dictLabel"-->
<!--              :value="parseInt(dict.dictValue)"-->
<!--            ></el-option>-->
<!--          </el-select>-->
<!--        </el-form-item>-->
<!--        <el-form-item label="状态">-->
<!--          <el-radio-group v-model="form.status">-->
<!--            <el-radio-->
<!--              :disabled="true"-->
<!--              v-for="dict in statusOptions"-->
<!--              :key="dict.dictValue"-->
<!--              :label="parseInt(dict.dictValue)"-->
<!--            >{{dict.dictLabel}}</el-radio>-->
<!--          </el-radio-group>-->
<!--        </el-form-item>-->

<!--        <el-form-item label="分销商编码" prop="distributorCode">-->
<!--          <el-input :disabled="form.status === 1|| form.status === 2 || approver" v-model="form.distributorCode" placeholder="请输入分销商编码，会员或经销商申请时的推荐码" style="width:300px;" />-->
<!--        </el-form-item>-->
        <el-form-item label="分成比例" prop="shareRatio">
          <el-input :disabled="form.auditStatus == 2 || disabled || isView" v-model="form.shareRatio" placeholder="请输入分成比例" style="width:200px;" >
            <template slot="append">%</template>
          </el-input>
          <div class="el-upload__tip">系统设置的最大分成比例为 {{distributorProfitMax}}%</div>
        </el-form-item>
        <el-form-item label="推荐会员等级" prop="memberLevelId">
          <el-select filterable v-model="form.memberLevelId" placeholder="请选择会员等级" :disabled="form.auditStatus == 2 || disabled || isView" style="width:200px;">
            <el-option
              v-for="dict in memberLevelIdOptions"
              :key="dict.id"
              :label="dict.name"
              :value="parseInt(dict.id)"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" v-if="(form.auditStatus == 0 || form.auditStatus == 1 || isAdd) && !approver && isSearch " class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
      <div slot="footer" v-if="approver" class="dialog-footer">
        <el-button type="primary" @click="approval('1')">同 意</el-button>
        <el-button type="danger" @click="approval('2')">拒 绝</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listDistributor, getDistributor, delDistributor, addDistributor, updateDistributor, approveDistributor, exportDistributor, listShopMember,changeStatus, memberLevelOptions } from "@/api/shop/distributor";
import Template from "../template/index";
import {getOrderSetting, updateOrderSetting} from '@/api/shop/orderSetting';
import {getSysConfigByConfigKey} from "@/api/system/config";
import defaultIcon from "@/assets/default_images/load_failure.jpg";

export default {
  name: "Distributor",
  components: {
    Template
  },
  data() {
    const validatorShareRatio = (rule,value,callback) => {
      if (value == null || value == undefined || value == '' || value == 0){
        callback(new Error("分成比例不能为空或0"));
      }else {
        const reg = /(^[0-9]{1,2}$)|(^[0-9]{1,2}[\.]{1}[0-9]{1,2}$)/;
        if (!reg.test(value)){
          callback(new Error("分成比例只能是数值，限2位小数"));
        }
        if (parseFloat(value) > parseFloat(this.distributorProfitMax)){
          callback(new Error("分成比例不能超过系统设置的最大分成比例"))
        }
      }
      callback();
    };
    return {
      defaultImageUrl: defaultIcon,
      buttonType:null,//0:修改，1：审批，2：查看，3：新增
      isView: false,
      isViewEditPic: true,
      isAdd:false,
      applyDateRange: [],
      auditDateRange: [],
      identityPicPositiveImg: null,
      identityPicNegativeImg: null,
      certificatesPicImg: null,

      identityPicPositiveFile: null,
      identityPicNegativeFile: null,
      certificatesPicFile: null,
      distributorProfitMax: null,
      fileMaxSize: 1,

      // 遮罩层
      loading: true,
      isSearch: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      //判断是否是审批状态
      approver:false,
      disabled:false,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 分销商表格数据
      distributorList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 分销商编码，会员或经销商申请时的推荐码字典
      idOptions: [],
      memberLevelIdOptions: [],
      // 分销商名称字典
      nameOptions: [],
      // 经销商类型：1 - 一级分销商, 2 - 二级分销商字典
      typeOptions: [],
      // 分销商状态： 0 - 待审批，1- 审批通过, 2 - 审批不通过字典
      statusOptions: [],
      //会员选项列表
      shopMemberOptions:[],
      // 注册字典
      createTimeOptions: [],
      // 更新时间字典
      updateTimeOptions: [],
      // 更新人员字典
      updateByOptions: [],
      // 审批人ID字典
      approvedByOptions: [],
      // 佣金分成比例字典
      shareRatioOptions: [],
      // 分销商编码，会员或经销商申请时的推荐码字典
      distributorCodeOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: null,
        type: null,
        status: null,
        approvedBy: null,
        shareRatio: null,
        distributorCode: null,
        auditStatus: null,
        distributorType: null,
        contactsPhone: null,
        memberPhone: null,
      },
      distributorTypeOptions: [{value: 0,label: '企业/组织'},{value: 1,label: '个人'}],
      certificatesTypeOptions: [{value: 0,label: '营业执照'}],
      certificatesTypePersonOptions: [
        {value: 1,label: '中国居民身份证'},{value: 2,label: '护照'},
        {value: 3,label: '港澳台居民身份证'},{value: 4,label: '港澳居民往来大陆通行证'},
        {value: 5,label: '台湾居民往来大陆通行证'},{value: 6,label: '外国人永久居留身份证'},
        {value: 7,label: '港澳居民居住证'},{value: 8,label: '台湾居民居住证'}],
      companyTypeOptions: [{value: 0,label: '企业/组织'},{value: 1,label: '境外机构'}],
      // 表单参数
      form: {distributorType:1,email:null},
      // 表单校验
      rules: {
        certificatesTypePerson: [
          {required: true,message:'证件类型不能为空',trigger:'blur'}
        ],
        distributorType:[
          {required: true,message:'分销商类型不能为空',trigger:'blur'}
        ],
        shopMemberId:[
          {required: true,message:'关联会员账号不能为空',trigger:'blur'}
        ],
        name: [
          {required: true,message:'名称不能为空',trigger:'blur'},
          {max:25,message: '名称不能超过25个字符',trigger: 'blur'}
        ],
        certificatesType: [
          {required: true,message:'证件类型不能为空',trigger:'blur'}
        ],
        certificatesNo: [
          {required: true,message:'证件号码不能为空',trigger:'blur'}
        ],
        contactsPerson: [
          {required: true,message:'联系人不能为空',trigger:'blur'}
        ],
        contactsPhone: [
          {required: true,message:'联系电话不能为空',trigger:'blur'}
        ],
        // email: [
        //   {required: true,message:'邮箱不能为空',trigger:'blur'}
        // ],
        identityPicPositive: [
          {required: true,message:'身份证人像面不能为空',trigger:'blur'}
        ],
        identityPicNegative: [
          {required: true,message:'身份证国微面不能为空',trigger:'blur'}
        ],
        certificatesPic: [
          {required: true,message:'证件照片不能为空',trigger:'blur'}
        ],
        shareRatio: [
          {required: true,validator:validatorShareRatio,trigger:'blur'},
        ],
        memberLevelId: [
          {required: true, message: '会员等级不能为空',trigger:'blur'}
        ],
        companyType: [
          {required: true, message: '企业性质不能为空',trigger:'blur'}
        ],
        // type: [
        //   {required: true, message: '分销商等级不能为空',trigger:'blur'}
        // ]
      }
    };
  },
  activated() {
    if (!this.$route.meta.isUseCache) {
      this.getList();

      this.getDicts("distributor_type").then(response => {
        this.typeOptions = response.data;
        // console.log("typeOptions:" + JSON.stringify(this.typeOptions))
      });
      this.getDicts("distributor_status").then(response => {
        this.statusOptions = response.data;
      });
      this.getShopMemberOptions();
      this.getMemberLevelIdOptions();
      this.getDetail();
      this.getSysConfigByConfigKey({"configType":"file.config","configKey":"file.max.size"});
      this.resetQuery();
    }
  },
  beforeRouteLeave(to, from, next) {
    if (from.name === 'Distributor') {
      from.meta.isUseCache = false;
    }
    next();
  },
  created() {
    // this.getList();
    //
    // this.getDicts("distributor_type").then(response => {
    //   this.typeOptions = response.data;
    // });
    // this.getDicts("distributor_status").then(response => {
    //   this.statusOptions = response.data;
    // });
    // this.getShopMemberOptions();
    // this.getMemberLevelIdOptions();
    // this.getDetail();
  },
  filters:{
    distributorTypeFormat(value){
      if (value == 0){
        return '企业/组织';
      }else {
        return '个人';
      }
    }
  },
  methods: {
    getSysConfigByConfigKey(query){
      getSysConfigByConfigKey(query).then(response => {
          if(response.msg != ""){
            console.log(response.msg)
            this.fileMaxSize = response.msg
          }
        }
      );
    },
    addDateRange(params, applyDateRange, auditDateRange) {
      let search = params;
      search.applyBeginTime = null;
      search.applyEndTime = null;
      search.auditBeginTime = null;
      search.auditEndTime = null;
      if (applyDateRange != null && applyDateRange.length > 0) {
        search.applyBeginTime = applyDateRange[0];
        search.applyEndTime = applyDateRange[1];
      }
      if (auditDateRange != null && auditDateRange.length > 0) {
        search.auditBeginTime = auditDateRange[0];
        search.auditEndTime = auditDateRange[1];
      }
      return search;
    },
    getDetail() {
      getOrderSetting().then(response => {
        this.distributorProfitMax = response.data.distributorProfitMax;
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
    beforeUpload(file) {
      this.openLoading();
      var fileMaxSize = parseFloat(this.fileMaxSize);
      if (file.type.indexOf("image/") == -1) {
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
          this.certificatesPicImg = reader.result;
        };
      }
      this.loadingImg.close();
    },
    beforeUpload1(file) {
      this.openLoading();
      var fileMaxSize = parseFloat(this.fileMaxSize);
      console.log("fileMaxSize:" + fileMaxSize)
      if (file.type.indexOf("image/") == -1) {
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
          this.identityPicPositiveImg = reader.result;
        };
      }
      this.loadingImg.close();
    },
    beforeUpload2(file) {
      this.openLoading();
      var fileMaxSize = parseFloat(this.fileMaxSize);
      if (file.type.indexOf("image/") == -1) {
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
          this.identityPicNegativeImg = reader.result;
        };
      }
      this.loadingImg.close();
    },
    requestUpload(file) {
      this.certificatesPicFile = file.file;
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
    getMemberLevelIdOptions(){
      memberLevelOptions().then(response => {
        this.memberLevelIdOptions = response.data;
      })
    },
    toViewMember(row){
      const distributorCode = row.distributorCode;
      this.$router.push({
        path: `/shop/distributor/member/${distributorCode}`,
      })
    },
    toViewOrder(row){
      const id = row.id;
      this.$router.push({
        path: `/shop/distributor/order/${id}`,
      })
    },
    handleShowChange(row){
      let text = row.status === "1" ? "开启" : "关闭";
      this.$confirm("确认要" + text + row.name + "的状态吗", "警告", {
        confirmButtonText: "确认",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        const data = {
          id: row.id,
          status: row.status
        }
        return changeStatus(data);
      }).then(() => {
        this.msgSuccess(text + "成功");
      }).catch(function() {
        row.status = row.status === "0" ? "1" : "0";
      });
    },
    /** 查询分销商列表 */
    getList() {
      this.loading = true;
      const a = this.addDateRange(this.queryParams, this.applyDateRange, this.auditDateRange);
      console.log("a:" + JSON.stringify(a));
      listDistributor(this.addDateRange(this.queryParams,this.applyDateRange,this.auditDateRange)).then(response => {
        this.distributorList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 获取会员列表
    getShopMemberOptions() {
      var queryShopMemberParams = {};
      queryShopMemberParams.status = 1;//有效
      listShopMember(queryShopMemberParams).then(response => {
        console.log("listShopMember:",response)
        this.shopMemberOptions = response.data;
      });
    },

    // 分销商编码，会员或经销商申请时的推荐码字典翻译
    idFormat(row, column) {
      return row.id;
    },
    // 分销商名称字典翻译
    nameFormat(row, column) {
      return row.name;
    },
    // 经销商类型：1 - 一级分销商, 2 - 二级分销商字典翻译
    typeFormat(row, column) {
      return this.selectDictLabel(this.typeOptions, row.type);
    },
    // 分销商状态： 0 - 待审批，1- 审批通过, 2 - 审批不通过字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.auditStatus);
    },
    // 注册字典翻译
    createTimeFormat(row, column) {
      return row.createTime;
    },
    // 更新时间字典翻译
    updateTimeFormat(row, column) {
      return row.updateTime;
    },
    // 更新人员字典翻译
    updateByFormat(row, column) {
      return row.updateBy;
    },
    // 审批人ID字典翻译
    approvedByFormat(row, column) {
      return row.approvedBy;
    },
    // 佣金分成比例字典翻译
    shareRatioFormat(row, column) {
      return row.shareRatio;
    },
    // 分销商编码，会员或经销商申请时的推荐码字典翻译
    distributorCodeFormat(row, column) {
      return row.distributorCode;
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
        type: null,
        status: 0,
        createTime: null,
        updateTime: null,
        updateBy: null,
        approvedBy: null,
        shareRatio: null,
        distributorCode: null,
        distributorType: 1,
        certificatesTypePerson:null,
        certificatesType:null,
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
      this.applyDateRange = [];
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
      this.buttonType = 3
      this.reset();
      this.isSearch = true;
      this.open = true;
      this.certificatesPicImg = null;
      this.identityPicPositiveImg = null;
      this.identityPicNegativeImg = null;
      this.certificatesPicFile = null;
      this.identityPicPositiveFile = null;
      this.identityPicNegativeFile = null;
      // this.form.distributorType = this.distributorTypeOptions[1].value;
      this.approver = false;
      this.isAdd = true;
      this.title = "添加分销商";
      this.isViewEditPic = true;
    },
    /** 修改按钮操作 */
    handleUpdate(row,app) {
      this.buttonType = app;
      this.reset();
      this.approver = false;
      this.isAdd = false;
      this.isView = false;
      this.isViewEditPic = true;
      const id = row.id || this.ids
      getDistributor(id).then(response => {
        console.log(response)
        this.form = response.data;
        this.form.shareRatio = this.form.shareRatio + '';
        this.form.certificatesTypePerson = this.form.certificatesType;
        this.form.shopMemberId = response.userId;
        this.certificatesPicImg = this.getFilePath(this.form.certificatesPic);
        this.identityPicPositiveImg = this.getFilePath(this.form.identityPicPositive);
        this.identityPicNegativeImg = this.getFilePath(this.form.identityPicNegative);
        this.open = true;
        if (app === 1){
          this.isSearch = true;
          this.approver = true;
          this.title = "审批分销商";
        }else if (app === 2){
          this.isSearch = false;
          this.isView = true;
          this.title = "查看分销商内容";
        }else{
          this.isSearch = true;
          this.title = "修改分销商";
          if (this.form.auditStatus === 1) {
            this.isViewEditPic = false;
          }
        }

      });
    },
    /** 提交按钮 */
    submitForm() {
      this.rules.identityPicPositive[0].required = false;
      this.rules.identityPicNegative[0].required = false;
      this.rules.certificatesPic[0].required = false;
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            let formData = new FormData();
            formData.append("id",this.form.id);
            formData.append("distributorType",this.form.distributorType);
            formData.append("certificatesNo",this.form.certificatesNo);
            // formData.append("certificatesPic",this.form.certificatesPic);
            if(this.form.email){
              formData.append("email",this.form.email);
            }
            formData.append("shareRatio",this.form.shareRatio);
            formData.append("shopMemberId",this.form.shopMemberId);
            if(this.form.memberLevelId){
              formData.append("memberLevelId",this.form.memberLevelId);
            }
            formData.append("auditStatus",this.form.auditStatus);
            formData.append("type",this.form.type);
            formData.append("submitType",1);
            if (this.form.distributorType == 0){
              formData.append("certificatesPicFile",this.certificatesPicFile);
              formData.append("contactsPerson",this.form.contactsPerson);
              formData.append("contactsPhone",this.form.contactsPhone);
              formData.append("companyType",this.form.companyType);
              formData.append("certificatesType",this.form.certificatesType);
            }else {
              formData.append("identityPicPositiveFile",this.identityPicPositiveFile);
              formData.append("identityPicNegativeFile",this.identityPicNegativeFile);
              formData.append("certificatesType",this.form.certificatesTypePerson);
              formData.append("contactsPhone",this.form.contactsPhone);
            };
            updateDistributor(formData).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            let formData = new FormData();
            if (this.form.distributorType == 0){
              if (this.certificatesPicFile == null){
                this.msgError("证件照片不能为空");
                this.rules.identityPicPositive[0].required = true;
                this.rules.identityPicNegative[0].required = true;
                this.rules.certificatesPic[0].required = true;
                return false;
              }
            }else {
              if (this.identityPicPositiveFile == null){
                this.msgError("身份证人像面不能为空");
                this.rules.identityPicPositive[0].required = true;
                this.rules.identityPicNegative[0].required = true;
                this.rules.certificatesPic[0].required = true;
                return false;
              }
              if (this.identityPicNegativeFile == null){
                this.msgError("身份证国微面不能为空");
                this.rules.identityPicPositive[0].required = true;
                this.rules.identityPicNegative[0].required = true;
                this.rules.certificatesPic[0].required = true;
                return false;
              }
            }
            formData.append("distributorType",this.form.distributorType);
            formData.append("certificatesNo",this.form.certificatesNo);
            // formData.append("certificatesPic",this.form.certificatesPic);
            if(this.form.email){
              formData.append("email",this.form.email);
            }
            formData.append("shareRatio",this.form.shareRatio);
            formData.append("shopMemberId",this.form.shopMemberId);
            if(this.form.memberLevelId){
              formData.append("memberLevelId",this.form.memberLevelId);
            }
            formData.append("name",this.form.name);
            formData.append("type",this.form.type);
            if (this.form.distributorType == 0){
              formData.append("certificatesPicFile",this.certificatesPicFile);
              formData.append("contactsPerson",this.form.contactsPerson);
              formData.append("contactsPhone",this.form.contactsPhone);
              formData.append("companyType",this.form.companyType);
              formData.append("certificatesType",this.form.certificatesType);
            }else {
              formData.append("identityPicPositiveFile",this.identityPicPositiveFile);
              formData.append("identityPicNegativeFile",this.identityPicNegativeFile);
              formData.append("certificatesType",this.form.certificatesTypePerson);
              formData.append("contactsPhone",this.form.contactsPhone);
            }
            addDistributor(formData).then(response => {
              this.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
        this.rules.identityPicPositive[0].required = true;
        this.rules.identityPicNegative[0].required = true;
        this.rules.certificatesPic[0].required = true;
      });
    },
    approval(auditStatus){
      this.rules.identityPicPositive[0].required = false;
      this.rules.identityPicNegative[0].required = false;
      this.rules.certificatesPic[0].required = false;
      // this.rules.memberLevelId[0].required = false;
      if(auditStatus == 2 ){
        this.submitApproval(auditStatus);
      }else{
        this.$refs["form"].validate(valid => {
          if(valid){
            this.submitApproval(auditStatus);
          }
        })
      }
      this.rules.identityPicPositive[0].required = true;
      this.rules.identityPicNegative[0].required = true;
      this.rules.certificatesPic[0].required = true;
      this.rules.memberLevelId[0].required = true;
    },
    submitApproval(auditStatus){
      console.log("this.form:",this.form)
      let formatData = new FormData();
      this.form.auditStatus = auditStatus;
      formatData.append("id",this.form.id);
      formatData.append("auditStatus",auditStatus);
      formatData.append("shareRatio",this.form.shareRatio);
      formatData.append("certificatesNo",this.form.certificatesNo);
      if(this.form.memberLevelId){
        formatData.append("memberLevelId",this.form.memberLevelId);
      }
      formatData.append("shopMemberId",this.form.shopMemberId);
      formatData.append("name",this.form.name);
      formatData.append("type",this.form.type);
      if(this.form.email){
        formatData.append("email",this.form.email);
      }
      formatData.append("type",this.form.type);
      formatData.append("submitType",0);
      if (this.form.distributorType == 0){
        formatData.append("certificatesPicFile",this.certificatesPicFile);
        formatData.append("contactsPerson",this.form.contactsPerson);
        formatData.append("contactsPhone",this.form.contactsPhone);
        formatData.append("companyType",this.form.companyType);
        formatData.append("certificatesType",this.form.certificatesType);
      }else {
        formatData.append("identityPicPositiveFile",this.identityPicPositiveFile);
        formatData.append("identityPicNegativeFile",this.identityPicNegativeFile);
        formatData.append("certificatesType",this.form.certificatesTypePerson);
        formatData.append("contactsPhone",this.form.contactsPhone);
      };
      approveDistributor(formatData).then(response => {
        if (auditStatus == 1){
          this.msgSuccess("审核成功");
        }else {
          this.msgSuccess("拒绝分销商申请成功");
        }
        this.open = false;
        this.getList();
      })
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm('是否确认删除分销商编号为"' + ids + '"的数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return delDistributor(ids);
      }).then(() => {
        this.getList();
        this.msgSuccess("删除成功");
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有分销商数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return exportDistributor(queryParams);
      }).then(response => {
        this.download(response.msg);
      })
    }
  }
};
</script>

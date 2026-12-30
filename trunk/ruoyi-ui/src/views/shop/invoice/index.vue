<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="订单编号" prop="orderSn">
        <el-input
          v-model="queryParams.orderSn"
          placeholder="请输入订单编号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="下单时间">
        <el-date-picker
          v-model="dateRange"
          size="small"
          style="width: 240px"
          value-format="yyyy-MM-dd HH:mm:ss"
          type="daterange"
          range-separator="-"
          start-placeholder="开始时间"
          end-placeholder="结束时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="开票状态" prop="status">
        <el-select v-model="queryParams.billStatus" placeholder="请选择开票状态" clearable size="small">
          <el-option
            v-for="dict in billStatusOptions"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
<!--      <el-form-item label="订单类型" prop="orderType">-->
<!--        <el-select v-model="queryParams.orderType" placeholder="请选择订单类型" clearable size="small">-->
<!--          <el-option-->
<!--            v-for="dict in orderTypeOptions"-->
<!--            :key="dict.value"-->
<!--            :label="dict.label"-->
<!--            :value="dict.value"-->
<!--          />-->
<!--        </el-select>-->
<!--      </el-form-item>-->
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
<!--          v-hasPermi="['shop:invoice:add']"-->
<!--        >新增</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="success"-->
<!--          icon="el-icon-edit"-->
<!--          size="mini"-->
<!--          :disabled="single"-->
<!--          @click="handleUpdate"-->
<!--          v-hasPermi="['shop:invoice:edit']"-->
<!--        >修改</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="danger"-->
<!--          icon="el-icon-delete"-->
<!--          size="mini"-->
<!--          :disabled="multiple"-->
<!--          @click="handleDelete"-->
<!--          v-hasPermi="['shop:invoice:remove']"-->
<!--        >删除</el-button>-->
<!--      </el-col>-->
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['shop:invoice:export']"
        >导出</el-button>
      </el-col>
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="invoiceList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="订单id" align="center" prop="id" v-if="false"/>
      <el-table-column label="订单编号" align="center" prop="orderSn" :show-overflow-tooltip="true"/>
      <el-table-column label="订单总额" align="center" prop="totalAmount" >
        <template slot-scope="scope">{{getCurrency()}} {{scope.row.totalAmount}}</template>
      </el-table-column>
<!--      <el-table-column label="发票金额" align="center" prop="billAmount"  >-->
<!--        <template slot-scope="scope">{{scope.row.billAmount ? '￥' + scope.row.billAmount : ''}}</template>-->
<!--      </el-table-column>-->
      <el-table-column label="抬头类型" align="center" prop="billHeaderType"/>
      <el-table-column label="发票抬头" align="center" prop="billHeaderContent" />
<!--      <el-table-column label="发票税率" align="center" prop="billTaxRate" >-->
<!--        <template slot-scope="scope">{{scope.row.billTaxRate ? scope.row.billTaxRate + '%' : ''}}</template>-->
<!--      </el-table-column>-->
      <el-table-column label="开票状态" align="center">
        <template slot-scope="scope">{{scope.row.billStatus | formatBillStatus}}</template>
      </el-table-column>
      <el-table-column label="手机号码" align="center" prop="billReceiverPhone" width="180"/>
      <el-table-column label="邮箱" align="center" prop="billReceiverEmail" width="180"/>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-if="scope.row.billStatus === 0"
            @click="handleUpdate(scope.row)"
          >开票</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleViewOrder(scope.row)"
          >查看订单</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-if="scope.row.billStatus === 1"
            @click="handleUpdate(scope.row)"
          >查看发票</el-button>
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

    <!-- 添加或修改订单发票对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="发票类型" prop="billType">
          <el-input disabled v-model="form.billType" />
        </el-form-item>
        <el-form-item label="抬头类型" prop="billHeaderType">
          <el-input disabled v-model="form.billHeaderType" />
        </el-form-item>
        <el-form-item label="发票抬头" prop="billHeader">
          <el-input disabled v-model="form.billHeader"/>
        </el-form-item>
        <el-form-item label="手机号码" prop="billReceiverPhone">
          <el-input disabled v-model="form.billReceiverPhone"/>
        </el-form-item>
        <el-form-item label="邮箱" prop="billReceiverPhone">
          <el-input disabled v-model="form.billReceiverEmail"/>
        </el-form-item>

        <el-form-item label="税号" prop="billTax" v-if="form.billHeaderType == '企业'">
          <el-input disabled v-model="form.billTax"/>
        </el-form-item>
        <el-form-item label="开户银行" prop="billDepositBank" v-if="form.billHeaderType == '企业'">
          <el-input disabled v-model="form.billDepositBank"/>
        </el-form-item>
        <el-form-item label="银行账号" prop="billDepositAccount" v-if="form.billHeaderType == '企业'">
          <el-input disabled v-model="form.billDepositAccount"/>
        </el-form-item>
        <el-form-item label="企业地址" prop="billEnterpriseAddress" v-if="form.billHeaderType == '企业'">
          <el-input disabled v-model="form.billEnterpriseAddress"/>
        </el-form-item>
        <el-form-item label="企业电话" prop="billEnterpriseTelephone" v-if="form.billHeaderType == '企业'">
          <el-input disabled v-model="form.billEnterpriseTelephone"/>
        </el-form-item>

        <el-form-item label="开票状态" prop="billStatus">
          <el-radio-group v-model="form.billStatus" :disabled="billStatus == 1">
            <el-radio v-for="dict in billStatusOptions"
                      :key="dict.value"
                      :label="dict.value">{{dict.label}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item prop="billRemark" label="备注" v-if="billStatus == 0 && form.billStatus == 1">
          <el-input type="textarea" placeholder="请输入备注" v-model="form.billRemark"/>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listInvoice, getInvoice, delInvoice, addInvoice, updateInvoice, exportInvoice } from "@/api/shop/invoice";
import Template from "../template/index";

export default {
  name: "Invoice",
  components: {
    Template
  },
  data() {
    return {
      // 日期范围
      dateRange: [],

      billStatus: 0,

      orderTypeOptions: [
        {
          label: '正常订单',
          value: 0
        },
        {
          label: '秒杀订单',
          value: 1
        }
      ],
      statusOptions: [
        {
          label: '待付款',
          value: 0
        },
        {
          label: '待发货',
          value: 1
        },
        {
          label: '已发货',
          value: 2
        },
        {
          label: '已完成',
          value: 3
        },
        {
          label: '已关闭',
          value: 4
        }
      ],
      billStatusOptions: [
        {
          label: '未开票',
          value: 0
        },
        {
          label: '已开票',
          value: 1
        },
      ],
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
      // 订单发票表格数据
      invoiceList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 订单id字典
      idOptions: [],
      // 订单id字典
      memberIdOptions: [],
      // 订单id字典
      couponIdOptions: [],
      // 订单编号字典
      orderSnOptions: [],
      // 下单时间字典
      createTimeOptions: [],
      // 用户帐号字典
      memberUsernameOptions: [],
      // 订单总额字典
      totalAmountOptions: [],
      // 应付金额字典
      payAmountOptions: [],
      // 运费金额字典
      freightAmountOptions: [],
      // 促销优化金额字典
      promotionAmountOptions: [],
      // 积分抵扣金额字典
      integrationAmountOptions: [],
      // 优惠券抵扣金额字典
      couponAmountOptions: [],
      // 管理员后台调整订单使用的折扣金额字典
      discountAmountOptions: [],
      // 支付方式：0-&gt;未支付；1-&gt;支付宝；2-&gt;微信字典
      payTypeOptions: [],
      // 订单来源：0-&gt;PC订单；1-&gt;app订单字典
      sourceTypeOptions: [],
      // 订单状态：0-&gt;待付款；1-&gt;待发货；2-&gt;已发货；3-&gt;已完成；4-&gt;已关闭；5-&gt;无效订单字典
      // statusOptions: [],
      // 订单类型：0-&gt;正常订单；1-&gt;秒杀订单字典
      // orderTypeOptions: [],
      // 物流公司(配送方式)字典
      deliveryCompanyOptions: [],
      // 物流单号字典
      deliverySnOptions: [],
      // 自动确认时间字典
      autoConfirmDayOptions: [],
      // 可以获得的积分字典
      integrationOptions: [],
      // 可以活动的成长值字典
      growthOptions: [],
      // 活动信息字典
      promotionInfoOptions: [],
      // 发票类型：0-&gt;不开发票；1-&gt;电子发票；2-&gt;纸质发票字典
      billTypeOptions: [],
      // 发票抬头字典
      billHeaderOptions: [],
      // 发票内容字典
      billContentOptions: [],
      // 收票人电话字典
      billReceiverPhoneOptions: [],
      // 收票人邮箱字典
      billReceiverEmailOptions: [],
      // 收货人姓名字典
      receiverNameOptions: [],
      // 收货人电话字典
      receiverPhoneOptions: [],
      // 收货人邮编字典
      receiverPostCodeOptions: [],
      // 省份/直辖市字典
      receiverProvinceOptions: [],
      // 城市字典
      receiverCityOptions: [],
      // 区字典
      receiverRegionOptions: [],
      // 详细地址字典
      receiverDetailAddressOptions: [],
      // 订单备注字典
      noteOptions: [],
      // 确认收货状态：0-&gt;未确认；1-&gt;已确认字典
      confirmStatusOptions: [],
      // 删除状态：0-&gt;未删除；1-&gt;已删除字典
      deleteStatusOptions: [],
      // 下单时使用的积分字典
      useIntegrationOptions: [],
      // 支付时间字典
      paymentTimeOptions: [],
      // 发货时间字典
      deliveryTimeOptions: [],
      // 确认收货时间字典
      receiveTimeOptions: [],
      // 评价时间字典
      commentTimeOptions: [],
      // 修改时间字典
      modifyTimeOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        orderSn: null,
        createTime: null,
        status: null,
        orderType: null,
        billAmount: null,
        billTaxRate: null,
        billStatus: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        billRemark: [{ required: true, message: '备注不能为空', trigger: 'blur'}]
      }
    };
  },
  filters: {
    formatStatus(value) {
      if (value === 1) {
        return '待发货';
      } else if (value === 2) {
        return '已发货';
      } else if (value === 3) {
        return '已收货';
      } else if (value === 4) {
        return '已取消';
      } else if (value === 5) {
        return '已完成';
      } else if (value === 6) {
        return '已退款';
      } else {
        return '待付款';
      }
    },
    formatSourceType(value) {
      if (value === 1) {
        return 'APP订单';
      } else {
        return 'PC订单';
      }
    },
    formatPayType(value) {
      if (value === 1) {
        return '支付宝';
      } else if (value === 2) {
        return '微信';
      } else if (value === 3) {
        return '银行汇款';
      } else {
        return '未支付';
      }
    },
    formatOrderType(value) {
      if (value === 0){
        return '正常订单';
      }else {
        return '秒杀订单';
      }
    },
    formatBillType(value) {
      if (value === 0){
        return '不开发票';
      }else if (value === 1){
        return '电子发票';
      }else {
        return '纸质发票';
      }
    },
    formatBillStatus(value) {
      if (value === 0){
        return '未开票';
      }else {
        return '已开票';
      }
    }
  },
  activated() {
    if (!this.$route.meta.isUseCache) {
      this.getList();
      this.resetQuery();
    }
  },
  beforeRouteLeave(to, from, next) {
    if (from.name === 'Invoice') {
      from.meta.isUseCache = false;
    }
    next();
  },
  created() {
    // this.getList();
  },
  methods: {

    handleViewOrder(row){
      this.$router.push({path:'/shop/order/orderDetail',query:{id:row.id}})
    },
    /** 查询订单发票列表 */
    getList() {
      this.loading = true;
      listInvoice(this.addDateRange(this.queryParams,this.dateRange)).then(response => {
        this.invoiceList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 订单id字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 订单id字典翻译
    memberIdFormat(row, column) {
      return this.selectDictLabel(this.memberIdOptions, row.memberId);
    },
    // 订单id字典翻译
    couponIdFormat(row, column) {
      return this.selectDictLabel(this.couponIdOptions, row.couponId);
    },
    // 订单编号字典翻译
    orderSnFormat(row, column) {
      return this.selectDictLabel(this.orderSnOptions, row.orderSn);
    },
    // 下单时间字典翻译
    createTimeFormat(row, column) {
      return this.selectDictLabel(this.createTimeOptions, row.createTime);
    },
    // 用户帐号字典翻译
    memberUsernameFormat(row, column) {
      return this.selectDictLabel(this.memberUsernameOptions, row.memberUsername);
    },
    // 订单总额字典翻译
    totalAmountFormat(row, column) {
      return this.selectDictLabel(this.totalAmountOptions, row.totalAmount);
    },
    // 应付金额字典翻译
    payAmountFormat(row, column) {
      return this.selectDictLabel(this.payAmountOptions, row.payAmount);
    },
    // 运费金额字典翻译
    freightAmountFormat(row, column) {
      return this.selectDictLabel(this.freightAmountOptions, row.freightAmount);
    },
    // 促销优化金额字典翻译
    promotionAmountFormat(row, column) {
      return this.selectDictLabel(this.promotionAmountOptions, row.promotionAmount);
    },
    // 积分抵扣金额字典翻译
    integrationAmountFormat(row, column) {
      return this.selectDictLabel(this.integrationAmountOptions, row.integrationAmount);
    },
    // 优惠券抵扣金额字典翻译
    couponAmountFormat(row, column) {
      return this.selectDictLabel(this.couponAmountOptions, row.couponAmount);
    },
    // 管理员后台调整订单使用的折扣金额字典翻译
    discountAmountFormat(row, column) {
      return this.selectDictLabel(this.discountAmountOptions, row.discountAmount);
    },
    // 支付方式：0-&gt;未支付；1-&gt;支付宝；2-&gt;微信字典翻译
    payTypeFormat(row, column) {
      return this.selectDictLabel(this.payTypeOptions, row.payType);
    },
    // 订单来源：0-&gt;PC订单；1-&gt;app订单字典翻译
    sourceTypeFormat(row, column) {
      return this.selectDictLabel(this.sourceTypeOptions, row.sourceType);
    },
    // 订单状态：0-&gt;待付款；1-&gt;待发货；2-&gt;已发货；3-&gt;已完成；4-&gt;已关闭；5-&gt;无效订单字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    // 订单类型：0-&gt;正常订单；1-&gt;秒杀订单字典翻译
    orderTypeFormat(row, column) {
      return this.selectDictLabel(this.orderTypeOptions, row.orderType);
    },
    // 物流公司(配送方式)字典翻译
    deliveryCompanyFormat(row, column) {
      return this.selectDictLabel(this.deliveryCompanyOptions, row.deliveryCompany);
    },
    // 物流单号字典翻译
    deliverySnFormat(row, column) {
      return this.selectDictLabel(this.deliverySnOptions, row.deliverySn);
    },
    // 自动确认时间字典翻译
    autoConfirmDayFormat(row, column) {
      return this.selectDictLabel(this.autoConfirmDayOptions, row.autoConfirmDay);
    },
    // 可以获得的积分字典翻译
    integrationFormat(row, column) {
      return this.selectDictLabel(this.integrationOptions, row.integration);
    },
    // 可以活动的成长值字典翻译
    growthFormat(row, column) {
      return this.selectDictLabel(this.growthOptions, row.growth);
    },
    // 活动信息字典翻译
    promotionInfoFormat(row, column) {
      return this.selectDictLabel(this.promotionInfoOptions, row.promotionInfo);
    },
    // 发票类型：0-&gt;不开发票；1-&gt;电子发票；2-&gt;纸质发票字典翻译
    billTypeFormat(row, column) {
      return this.selectDictLabel(this.billTypeOptions, row.billType);
    },
    // 发票抬头字典翻译
    billHeaderFormat(row, column) {
      return this.selectDictLabel(this.billHeaderOptions, row.billHeader);
    },
    // 发票内容字典翻译
    billContentFormat(row, column) {
      return this.selectDictLabel(this.billContentOptions, row.billContent);
    },
    // 收票人电话字典翻译
    billReceiverPhoneFormat(row, column) {
      return this.selectDictLabel(this.billReceiverPhoneOptions, row.billReceiverPhone);
    },
    // 收票人邮箱字典翻译
    billReceiverEmailFormat(row, column) {
      return this.selectDictLabel(this.billReceiverEmailOptions, row.billReceiverEmail);
    },
    // 收货人姓名字典翻译
    receiverNameFormat(row, column) {
      return this.selectDictLabel(this.receiverNameOptions, row.receiverName);
    },
    // 收货人电话字典翻译
    receiverPhoneFormat(row, column) {
      return this.selectDictLabel(this.receiverPhoneOptions, row.receiverPhone);
    },
    // 收货人邮编字典翻译
    receiverPostCodeFormat(row, column) {
      return this.selectDictLabel(this.receiverPostCodeOptions, row.receiverPostCode);
    },
    // 省份/直辖市字典翻译
    receiverProvinceFormat(row, column) {
      return this.selectDictLabel(this.receiverProvinceOptions, row.receiverProvince);
    },
    // 城市字典翻译
    receiverCityFormat(row, column) {
      return this.selectDictLabel(this.receiverCityOptions, row.receiverCity);
    },
    // 区字典翻译
    receiverRegionFormat(row, column) {
      return this.selectDictLabel(this.receiverRegionOptions, row.receiverRegion);
    },
    // 详细地址字典翻译
    receiverDetailAddressFormat(row, column) {
      return this.selectDictLabel(this.receiverDetailAddressOptions, row.receiverDetailAddress);
    },
    // 订单备注字典翻译
    noteFormat(row, column) {
      return this.selectDictLabel(this.noteOptions, row.note);
    },
    // 确认收货状态：0-&gt;未确认；1-&gt;已确认字典翻译
    confirmStatusFormat(row, column) {
      return this.selectDictLabel(this.confirmStatusOptions, row.confirmStatus);
    },
    // 删除状态：0-&gt;未删除；1-&gt;已删除字典翻译
    deleteStatusFormat(row, column) {
      return this.selectDictLabel(this.deleteStatusOptions, row.deleteStatus);
    },
    // 下单时使用的积分字典翻译
    useIntegrationFormat(row, column) {
      return this.selectDictLabel(this.useIntegrationOptions, row.useIntegration);
    },
    // 支付时间字典翻译
    paymentTimeFormat(row, column) {
      return this.selectDictLabel(this.paymentTimeOptions, row.paymentTime);
    },
    // 发货时间字典翻译
    deliveryTimeFormat(row, column) {
      return this.selectDictLabel(this.deliveryTimeOptions, row.deliveryTime);
    },
    // 确认收货时间字典翻译
    receiveTimeFormat(row, column) {
      return this.selectDictLabel(this.receiveTimeOptions, row.receiveTime);
    },
    // 评价时间字典翻译
    commentTimeFormat(row, column) {
      return this.selectDictLabel(this.commentTimeOptions, row.commentTime);
    },
    // 修改时间字典翻译
    modifyTimeFormat(row, column) {
      return this.selectDictLabel(this.modifyTimeOptions, row.modifyTime);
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
        memberId: null,
        couponId: null,
        orderSn: null,
        createTime: null,
        memberUsername: null,
        totalAmount: null,
        payAmount: null,
        freightAmount: null,
        promotionAmount: null,
        integrationAmount: null,
        couponAmount: null,
        discountAmount: null,
        payType: null,
        sourceType: null,
        status: null,
        orderType: null,
        deliveryCompany: null,
        deliverySn: null,
        autoConfirmDay: null,
        integration: null,
        growth: null,
        promotionInfo: null,
        billType: null,
        billHeader: null,
        billContent: null,
        billReceiverPhone: null,
        billReceiverEmail: null,
        receiverName: null,
        receiverPhone: null,
        receiverPostCode: null,
        receiverProvince: null,
        receiverCity: null,
        receiverRegion: null,
        receiverDetailAddress: null,
        note: null,
        confirmStatus: 0,
        deleteStatus: 0,
        useIntegration: null,
        paymentTime: null,
        deliveryTime: null,
        receiveTime: null,
        commentTime: null,
        modifyTime: null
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
      this.dateRange = [];
      this.queryParams.billStatus = null;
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
      this.title = "添加订单发票";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids;
      getInvoice(id).then(response => {
        this.form = response.data;
        this.billStatus = this.form.billStatus;
        this.open = true;
        if (row.billStatus == 0){
          this.title = "开票";
        }else {
          this.title = "查看发票"
        }

      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateInvoice(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addInvoice(this.form).then(response => {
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
      this.$confirm('是否确认删除订单发票编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delInvoice(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有订单发票数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportInvoice(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    }
  }
};
</script>

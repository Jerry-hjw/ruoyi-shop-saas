<template>
  <div class="app-container">


    <el-card class="filter-container" shadow="never">
      <div>
        <i class="el-icon-search"></i>
        <span>筛选搜索</span>
        <el-button
          style="float:right"
          type="primary"
          @click="handleQuery()"
          size="small">
          查询搜索
        </el-button>
        <el-button
          style="float:right;margin-right: 15px"
          @click="resetQuery()"
          size="small">
          重置
        </el-button>
      </div>
      <div style="margin-top: 15px">
        <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
          <el-form-item label="退款单号" prop="orderSn">
            <el-input
              v-model="queryParams.orderSn"
              placeholder="退款单号"
              clearable
              size="small"
              @keyup.enter.native="handleQuery"
            />
          </el-form-item>
          <el-form-item label="申请状态" prop="status">
            <el-select v-model="queryParams.status" placeholder="全部" size="small">
            <el-option v-for="item in statusOptions"
                       :key="item.code"
                       :label="item.name"
                       :value="item.code">
            </el-option>
            </el-select>
          </el-form-item>
<!--          <el-form-item label="申请时间" prop="createTime">-->
<!--            <el-date-picker clearable size="small" style="width: 200px"-->
<!--                            v-model="queryParams.createTime"-->
<!--                            type="date"-->
<!--                            value-format="yyyy-MM-dd"-->
<!--                            placeholder="选择申请时间">-->
<!--            </el-date-picker>-->
<!--          </el-form-item>-->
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
<!--          <el-form-item label="操作人员" prop="handleMan">
            <el-input
              v-model="queryParams.handleMan"
              placeholder="操作人员"
              clearable
              size="small"
              @keyup.enter.native="handleQuery"
            />
          </el-form-item>-->
<!--          <el-form-item label="处理时间" prop="handleTime">-->
<!--            <el-date-picker clearable size="small" style="width: 200px"-->
<!--                            v-model="queryParams.handleTime"-->
<!--                            type="date"-->
<!--                            value-format="yyyy-MM-dd"-->
<!--                            placeholder="选择处理时间">-->
<!--            </el-date-picker>-->
<!--          </el-form-item>-->
          <el-form-item label="处理时间" prop="handleDateRange">
            <el-date-picker
              v-model="handleDateRange"
              size="small"
              style="width: 240px"
              value-format="yyyy-MM-dd"
              type="daterange"
              range-separator="-"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
            />
          </el-form-item>
<!--          <el-form-item>-->
<!--            <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>-->
<!--            <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>-->
<!--          </el-form-item>-->
        </el-form>
      </div>
    </el-card>

<!--    <el-row :gutter="10" class="mb8">-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="primary"-->
<!--          icon="el-icon-plus"-->
<!--          size="mini"-->
<!--          @click="handleAdd"-->
<!--          v-hasPermi="['shop:orderReturnApply:add']"-->
<!--        >新增</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="success"-->
<!--          icon="el-icon-edit"-->
<!--          size="mini"-->
<!--          :disabled="single"-->
<!--          @click="handleUpdate"-->
<!--          v-hasPermi="['shop:orderReturnApply:edit']"-->
<!--        >修改</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="danger"-->
<!--          icon="el-icon-delete"-->
<!--          size="mini"-->
<!--          :disabled="multiple"-->
<!--          @click="handleDelete"-->
<!--          v-hasPermi="['shop:orderReturnApply:remove']"-->
<!--        >删除</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="warning"-->
<!--          icon="el-icon-download"-->
<!--          size="mini"-->
<!--          @click="handleExport"-->
<!--          v-hasPermi="['shop:orderReturnApply:export']"-->
<!--        >导出</el-button>-->
<!--      </el-col>-->
<!--	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>-->
<!--    </el-row>-->

    <el-card class="operate-container" shadow="never">
      <i class="el-icon-tickets"></i>
      <span>数据列表</span>
      <el-button
        class="btn-add"
        @click="handleExport()"
        size="mini">
        导出报表
      </el-button>
      <el-button
        class="btn-add"
        v-hasPermi="['shop:orderReturnApply:offlineSalesRefund']"
        @click="handleOfflineSalesRefund()"
        size="mini">
        线下销售退款
      </el-button>
    </el-card>
    <el-table v-loading="loadding" :data="orderReturnApplyList" @selection-change="handleSelectionChange" border>
<!--      <el-table-column type="selection" width="55" align="center" />-->
      <el-table-column label="收货备注" align="center" prop="id" v-if="false"/>
      <el-table-column label="退款单号" align="center" prop="orderSn" :formatter="orderSnFormat" >
        <template slot-scope="scope">{{scope.row.orderSn}}</template>
      </el-table-column>
<!--      <el-table-column label="申请时间" align="center" prop="createTime">-->
<!--        <template slot-scope="scope">-->
<!--          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>-->
<!--        </template>-->
<!--      </el-table-column>-->
      <el-table-column label="申请时间" align="center" prop="createTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime2(scope.row.createTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="用户姓名" align="center">
        <template slot-scope="scope">{{scope.row.username}}</template>
      </el-table-column>
      <el-table-column label="退款金额" align="center" prop="returnAmount" :formatter="returnNameFormat">
        <template slot-scope="scope">{{scope.row|formatReturnAmount}}</template>
      </el-table-column>
      <el-table-column label="申请状态" align="center" prop="status" :formatter="returnPhoneFormat">
        <template slot-scope="scope">{{scope.row.status|formatStatus}}</template>
      </el-table-column>
<!--      <el-table-column label="申请状态：0-&gt;待处理；1-&gt;退货中；2-&gt;已完成；3-&gt;已拒绝" align="center" prop="status" :formatter="statusFormat" />-->
      <el-table-column label="处理时间" align="center" prop="handleTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.handleTime, '{y}-{m}-{d}') |formatHandleTime}}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
<!--        <el-button plain>朴素按钮</el-button>-->
        <template slot-scope="scope">
          <el-button
            type="plain"
            @click="handleViewOrder(scope.$index, scope.row)"
            v-hasPermi="['shop:orderReturnApply:edit']"
          >查看详情</el-button>
          <el-button
            type="plain"
            @click="showRefundView(scope.row)"
            v-if="scope.row.status === 6"
          >退款</el-button>
          <el-button
            type="plain"
            @click="queryRefund(scope.row)"
            v-if="scope.row.status === 6 && (scope.row.payType == 4 || scope.row.payType == 15 || scope.row.payType == 20 || scope.row.payType == 21 || scope.row.payType == 22)"
          >手工查询</el-button>
        </template>
      </el-table-column>
    </el-table>


    <!--    批量操作-->
<!--    <div class="batch-operate-container">-->
<!--      <el-select-->
<!--        size="small"-->
<!--        v-model="operateType" placeholder="批量操作">-->
<!--        <el-option-->
<!--          v-for="item in operates"-->
<!--          :key="item.value"-->
<!--          :label="item.label"-->
<!--          :value="item.value">-->
<!--        </el-option>-->
<!--      </el-select>-->
<!--      <el-button-->
<!--        style="margin-left: 20px"-->
<!--        class="search-button"-->
<!--        @click="handleBatchOperate()"-->
<!--        type="primary"-->
<!--        size="small">-->
<!--        确定-->
<!--      </el-button>-->
<!--    </div>-->
<!--    分页标签-->
    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="订单id" prop="orderId">
          <el-input v-model="form.orderId" placeholder="请输入订单id" />
        </el-form-item>
        <el-form-item label="收货地址表id" prop="companyAddressId">
          <el-input v-model="form.companyAddressId" placeholder="请输入收货地址表id" />
        </el-form-item>
        <el-form-item label="退货商品id" prop="productId">
          <el-input v-model="form.productId" placeholder="请输入退货商品id" />
        </el-form-item>
        <el-form-item label="订单编号" prop="orderSn">
          <el-input v-model="form.orderSn" placeholder="请输入订单编号" />
        </el-form-item>
        <el-form-item label="会员用户名" prop="memberUsername">
          <el-input v-model="form.memberUsername" placeholder="请输入会员用户名" />
        </el-form-item>
        <el-form-item label="退款金额" prop="returnAmount">
          <el-input v-model="form.returnAmount" placeholder="请输入退款金额" />
        </el-form-item>
        <el-form-item label="退货人姓名" prop="returnName">
          <el-input v-model="form.returnName" placeholder="请输入退货人姓名" />
        </el-form-item>
        <el-form-item label="退货人电话" prop="returnPhone">
          <el-input v-model="form.returnPhone" placeholder="请输入退货人电话" />
        </el-form-item>
        <el-form-item label="申请状态：0-&gt;待处理；1-&gt;退货中；2-&gt;已完成；3-&gt;已拒绝">
          <el-radio-group v-model="form.status">
            <el-radio
              v-for="dict in statusOptions"
              :key="dict.code"
              :label="parseInt(dict.code)"
            >{{dict.name}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处理时间" prop="handleTime">
          <el-date-picker clearable size="small" style="width: 200px"
            v-model="form.handleTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="选择处理时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="商品图片" prop="productPic">
          <el-input v-model="form.productPic" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品品牌" prop="productBrand">
          <el-input v-model="form.productBrand" placeholder="请输入商品品牌" />
        </el-form-item>
        <el-form-item label="商品销售属性：颜色：红色；尺码：xl;" prop="productAttr">
          <el-input v-model="form.productAttr" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="退货数量" prop="productCount">
          <el-input v-model="form.productCount" placeholder="请输入退货数量" />
        </el-form-item>
        <el-form-item label="商品单价" prop="productPrice">
          <el-input v-model="form.productPrice" placeholder="请输入商品单价" />
        </el-form-item>
        <el-form-item label="商品实际支付单价" prop="productRealPrice">
          <el-input v-model="form.productRealPrice" placeholder="请输入商品实际支付单价" />
        </el-form-item>
        <el-form-item label="原因" prop="reason">
          <el-input v-model="form.reason" placeholder="请输入原因" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="凭证图片，以逗号隔开" prop="proofPics">
          <el-input v-model="form.proofPics" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="处理备注" prop="handleNote">
          <el-input v-model="form.handleNote" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="处理人员" prop="handleMan">
          <el-input v-model="form.handleMan" placeholder="请输入处理人员" />
        </el-form-item>
        <el-form-item label="收货人" prop="receiveMan">
          <el-input v-model="form.receiveMan" placeholder="请输入收货人" />
        </el-form-item>
        <el-form-item label="收货时间" prop="receiveTime">
          <el-date-picker clearable size="small" style="width: 200px"
            v-model="form.receiveTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="选择收货时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="收货备注" prop="receiveNote">
          <el-input v-model="form.receiveNote" type="textarea" placeholder="请输入内容" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 是否退邮费弹窗 -->
    <el-dialog title="退款" v-loading="loadding" :visible.sync="dialogFormVisible"  width="30%">
      <el-form ref="pictureForm" :rules="pictureRules">
        <el-form-item label="是否退运费" >
          <el-radio v-model="radio" :disabled="disabled" label="1">是</el-radio>
          <el-radio v-model="radio" :disabled="disabled" label="2">否</el-radio>
        </el-form-item>
        <el-form-item label="收款凭证" prop="pictureImg" v-if="pictureImgShow">
          <el-upload action="#"
                     :show-file-list="false"
                     :before-upload="beforeUpload"
                     :http-request="requestUpload">
            <img v-if="pictureImg" :src="pictureImg" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
          </el-upload>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="refundCancel">取 消</el-button>
<!--        <el-button type="primary" @click="dialogFormVisible = false">确 定</el-button>-->
        <el-popover placement="top-start" width="250" v-model="visible">
          <p>{{ tip }}</p>
          <div style="text-align: right; margin: 0">
            <el-button size="mini" type="text" @click="visible = false">取消</el-button>
            <el-button type="primary" size="mini" @click="toRefund">确定</el-button>
          </div>
          <el-button type="primary" slot="reference" >确 定</el-button>
        </el-popover>
      </div>
    </el-dialog>
    <el-dialog title="选择线下销售单" :visible.sync="offlineSalesOrderOpen" append-to-body width="75%">
      <offline-sales-order-component v-if="offlineSalesOrderOpen" @setOfflineSalesOrder="setOfflineSalesOrder" :queryParams=offlineSalesOrderQueryParams></offline-sales-order-component>
    </el-dialog>
    <el-dialog title="线下销售退货详情" :visible.sync="offlineSalesDetailOpen" append-to-body width="80%">
      <offline-sales-Refund-component v-if="offlineSalesDetailOpen" @setOfflineSalesDetailCancel="setOfflineSalesDetailCancel" @setOfflineSalesDetail="setOfflineSalesDetail"  :offlineSalesDetail=offlineSalesOrderDetail></offline-sales-Refund-component>
    </el-dialog>
  </div>
</template>

<script>
import { listOrderReturnApply, getOrderReturnApply, delOrderReturnApply, addOrderReturnApply, updateOrderReturnApply, exportOrderReturnApply, refund, queryRefund } from "@/api/shop/orderReturnApply";
import { toFixed } from '@/utils/common'
import {PayTypeEnum,RefundStatusEnum} from '@/enums/shop/orderEnum'
import offlineSalesOrderComponent from "@/views/shop/order/components/offlineSalesOrderComponent";
import offlineSalesRefundComponent from "@/views/shop/order/components/offlineSalesRefundComponent";
export default {
  name: "OrderReturnApply",
  components: {
    offlineSalesOrderComponent,
    "offline-sales-Refund-component" : offlineSalesRefundComponent
  },
  data() {
    return {
      type: null,
      // 遮罩层
      loadding: true,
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
      // 订单退货申请表格数据
      orderReturnApplyList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 收货备注字典
      idOptions: [],
      // 订单id字典
      orderIdOptions: [],
      // 收货地址表id字典
      companyAddressIdOptions: [],
      // 退货商品id字典
      productIdOptions: [],
      // 订单编号字典
      orderSnOptions: [],
      // 申请时间字典
      createTimeOptions: [],
      // 会员用户名字典
      memberUsernameOptions: [],
      // 退款金额字典
      returnAmountOptions: [],
      // 退货人姓名字典
      returnNameOptions: [],
      // 退货人电话字典
      returnPhoneOptions: [],
      // 申请状态：0-&gt;待处理；1-&gt;退货中；2-&gt;已完成；3-&gt;已拒绝字典
      statusOptions: Object.assign({}, RefundStatusEnum),
      // 处理时间字典
      handleTimeOptions: [],
      // 商品图片字典
      productPicOptions: [],
      // 商品名称字典
      productNameOptions: [],
      // 商品品牌字典
      productBrandOptions: [],
      // 商品销售属性：颜色：红色；尺码：xl;字典
      productAttrOptions: [],
      // 退货数量字典
      productCountOptions: [],
      // 商品单价字典
      productPriceOptions: [],
      // 商品实际支付单价字典
      productRealPriceOptions: [],
      // 原因字典
      reasonOptions: [],
      // 描述字典
      descriptionOptions: [],
      // 凭证图片，以逗号隔开字典
      proofPicsOptions: [],
      // 处理备注字典
      handleNoteOptions: [],
      // 处理人员字典
      handleManOptions: [],
      // 收货人字典
      receiveManOptions: [],
      // 收货时间字典
      receiveTimeOptions: [],
      // 收货备注字典
      receiveNoteOptions: [],
      multipleSelection:[],
      operateType:null,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        id:null,
        orderSn:null,
        status:null,
        createTime:null,
        handleMan:null,
        handleTime:null,
        type: null,

      },
      //批量操作内容
      operates:[
        {
          label: '批量删除',
          value: 0
        }
      ],
      // 表单参数
      form: {},
      // 表单校验
      rules: {
      },
      radio: '1',
      dialogFormVisible: false,
      visible: false,
      orderId: '',
      orderObj:{},
      tip: '',
      id: '',
      applyDateRange: [],
      handleDateRange: [],
      disabled: false,
      offlineSalesOrderOpen: false,
      offlineSalesOrderQueryParams:{sourceType: 2, status: 5},
      offlineSalesDetailOpen: false,
      offlineSalesOrderDetail: {},
      pictureImg: null,
      pictureFiles: null,
      pictureImgShow: true,
      pictureRules: {
        pictureImg: [
          {required: true,message:'凭证照片不能为空',trigger:'blur'}
        ],
      },
    };
  },
  activated() {
    this.type = this.$route.query.type;
    if (!this.$route.meta.isUseCache) {
      if (this.type == null){
        this.resetQuery();
      }
      this.getDicts("${column.dictType}").then(response => {
        this.idOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.orderIdOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.companyAddressIdOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.productIdOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.orderSnOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.createTimeOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.memberUsernameOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.returnAmountOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.returnNameOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.returnPhoneOptions = response.data;
      });
      // this.getDicts("${column.dictType}").then(response => {
      //   this.statusOptions = response.data;
      // });
      this.getDicts("${column.dictType}").then(response => {
        this.handleTimeOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.productPicOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.productNameOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.productBrandOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.productAttrOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.productCountOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.productPriceOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.productRealPriceOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.reasonOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.descriptionOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.proofPicsOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.handleNoteOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.handleManOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.receiveManOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.receiveTimeOptions = response.data;
      });
      this.getDicts("${column.dictType}").then(response => {
        this.receiveNoteOptions = response.data;
      });
    }

    if (this.type != null){
      if (this.type == 4){
        this.queryParams.type = 4;
      }
    }
    this.getList();
  },
  beforeRouteLeave(to, from, next) {
    if (from.name === 'Apply') {
      from.meta.isUseCache = false;
    }
    next();
  },
  created() {
    // this.getList();
    // this.getDicts("${column.dictType}").then(response => {
    //   this.idOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.orderIdOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.companyAddressIdOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.productIdOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.orderSnOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.createTimeOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.memberUsernameOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.returnAmountOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.returnNameOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.returnPhoneOptions = response.data;
    // });
    // // this.getDicts("${column.dictType}").then(response => {
    // //   this.statusOptions = response.data;
    // // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.handleTimeOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.productPicOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.productNameOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.productBrandOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.productAttrOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.productCountOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.productPriceOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.productRealPriceOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.reasonOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.descriptionOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.proofPicsOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.handleNoteOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.handleManOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.receiveManOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.receiveTimeOptions = response.data;
    // });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.receiveNoteOptions = response.data;
    // });
  },
  filters: {
    formatStatus(value){
      for(const obj of RefundStatusEnum){
        if(obj.code === value){
          return obj.name
        }
      }
    },
    formatHandleTime(value){
      if (value==null){
        return '';
      }else {
        return value;
      }
    },
      formatReturnAmount(obj){
      var price = obj.returnAmount;
        if (price==null){
          return process.env.VUE_APP_BASE_CURRENCY + ' ' + '0.0';
        }
      if(obj.freight != null){
        return process.env.VUE_APP_BASE_CURRENCY + ' ' + (price+obj.freight).toFixed(2);
      }
        return process.env.VUE_APP_BASE_CURRENCY + ' ' +(price).toFixed(2);
    },
    getUsername(row) {
      if (row.member) {
        return row.member.username;
      }
    }
  },
  methods: {
    addDateRange(params, applyDateRange, handleDateRange) {
      console.log(applyDateRange)
      let search = params;
      search.applyBeginTime = null;
      search.applyEndTime = null;
      search.handleBeginTime = null;
      search.handleEndTime = null;
      if (applyDateRange != null && applyDateRange.length > 0) {
        search.applyBeginTime = applyDateRange[0];
        search.applyEndTime = applyDateRange[1];
      }
      if (handleDateRange != null && handleDateRange.length > 0) {
        search.handleBeginTime = handleDateRange[0];
        search.handleEndTime = handleDateRange[1];
      }
      return search;
    },
    /** 查询订单退货申请列表 */
    getList() {
      this.loadding = true;
      listOrderReturnApply(this.addDateRange(this.queryParams, this.applyDateRange, this.handleDateRange)).then(response => {
        this.orderReturnApplyList = response.rows;
        this.total = response.total;
        this.loadding = false;
      });
    },
    // 收货备注字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 订单id字典翻译
    orderIdFormat(row, column) {
      return this.selectDictLabel(this.orderIdOptions, row.orderId);
    },
    // 收货地址表id字典翻译
    companyAddressIdFormat(row, column) {
      return this.selectDictLabel(this.companyAddressIdOptions, row.companyAddressId);
    },
    // 退货商品id字典翻译
    productIdFormat(row, column) {
      return this.selectDictLabel(this.productIdOptions, row.productId);
    },
    // 订单编号字典翻译
    orderSnFormat(row, column) {
      return this.selectDictLabel(this.orderSnOptions, row.orderSn);
    },
    // 申请时间字典翻译
    createTimeFormat(row, column) {
      return this.selectDictLabel(this.createTimeOptions, row.createTime);
    },
    // 会员用户名字典翻译
    memberUsernameFormat(row, column) {
      return this.selectDictLabel(this.memberUsernameOptions, row.memberUsername);
    },
    // 退款金额字典翻译
    returnAmountFormat(row, column) {
      return this.selectDictLabel(this.returnAmountOptions, row.returnAmount);
    },
    // 退货人姓名字典翻译
    returnNameFormat(row, column) {
      return this.selectDictLabel(this.returnNameOptions, row.returnName);
    },
    // 退货人电话字典翻译
    returnPhoneFormat(row, column) {
      return this.selectDictLabel(this.returnPhoneOptions, row.returnPhone);
    },
    // 申请状态：0-&gt;待处理；1-&gt;退货中；2-&gt;已完成；3-&gt;已拒绝字典翻译
    // statusFormat(row, column) {
    //   return this.selectDictLabel(this.statusOptions, row.status);
    // },
    // 处理时间字典翻译
    handleTimeFormat(row, column) {
      return this.selectDictLabel(this.handleTimeOptions, row.handleTime);
    },
    // 商品图片字典翻译
    productPicFormat(row, column) {
      return this.selectDictLabel(this.productPicOptions, row.productPic);
    },
    // 商品名称字典翻译
    productNameFormat(row, column) {
      return this.selectDictLabel(this.productNameOptions, row.productName);
    },
    // 商品品牌字典翻译
    productBrandFormat(row, column) {
      return this.selectDictLabel(this.productBrandOptions, row.productBrand);
    },
    // 商品销售属性：颜色：红色；尺码：xl;字典翻译
    productAttrFormat(row, column) {
      return this.selectDictLabel(this.productAttrOptions, row.productAttr);
    },
    // 退货数量字典翻译
    productCountFormat(row, column) {
      return this.selectDictLabel(this.productCountOptions, row.productCount);
    },
    // 商品单价字典翻译
    productPriceFormat(row, column) {
      return this.selectDictLabel(this.productPriceOptions, row.productPrice);
    },
    // 商品实际支付单价字典翻译
    productRealPriceFormat(row, column) {
      return this.selectDictLabel(this.productRealPriceOptions, row.productRealPrice);
    },
    // 原因字典翻译
    reasonFormat(row, column) {
      return this.selectDictLabel(this.reasonOptions, row.reason);
    },
    // 描述字典翻译
    descriptionFormat(row, column) {
      return this.selectDictLabel(this.descriptionOptions, row.description);
    },
    // 凭证图片，以逗号隔开字典翻译
    proofPicsFormat(row, column) {
      return this.selectDictLabel(this.proofPicsOptions, row.proofPics);
    },
    // 处理备注字典翻译
    handleNoteFormat(row, column) {
      return this.selectDictLabel(this.handleNoteOptions, row.handleNote);
    },
    // 处理人员字典翻译
    handleManFormat(row, column) {
      return this.selectDictLabel(this.handleManOptions, row.handleMan);
    },
    // 收货人字典翻译
    receiveManFormat(row, column) {
      return this.selectDictLabel(this.receiveManOptions, row.receiveMan);
    },
    // 收货时间字典翻译
    receiveTimeFormat(row, column) {
      return this.selectDictLabel(this.receiveTimeOptions, row.receiveTime);
    },
    // 收货备注字典翻译
    receiveNoteFormat(row, column) {
      return this.selectDictLabel(this.receiveNoteOptions, row.receiveNote);
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        orderSn:null,
        status:null,
        createTime:null,
        handleMan:null,
        handleTime:null
      };
      this.resetForm("form");
    },
    refundCancel(){
      this.dialogFormVisible = false;
      this.radio = '1'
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
      this.handleDateRange= [];
      this.queryParams.type = null;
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
      this.title = "添加订单退货申请";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getOrderReturnApply(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改订单退货申请";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateOrderReturnApply(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addOrderReturnApply(this.form).then(response => {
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
      this.$confirm('是否确认删除订单退货申请编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delOrderReturnApply(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    parseTime2(time, fm) { // 解析时间  time: 时间戳或者实践对象 fm: 格式 默认是{y}-{m}-{d} {h}:{i}:{s}
      if (arguments.length === 0) {
        return null
      }
      const format = fm || '{y}-{m}-{d} {h}:{i}:{s}'
      let date
      if (typeof time === 'object') {
        date = time
      } else {
        if (('' + time).length === 10) time = parseInt(time) * 1000
        date = new Date(time)
      }
      const formatObj = {
        y: date.getFullYear(),
        m: date.getMonth() + 1,
        d: date.getDate(),
        h: date.getHours(),
        i: date.getMinutes(),
        s: date.getSeconds(),
        a: date.getDay()
      }
      const time_str = format.replace(/{(y|m|d|h|i|s|a)+}/g, (result, key) => {
        let value = formatObj[key]
        if (key === 'a') return ['一', '二', '三', '四', '五', '六', '日'][value - 1]
        if (result.length > 0 && value < 10) {
          value = '0' + value
        }
        return value || 0
      })
      return time_str
    },
  handleViewOrder(index, row){
    this.$router.push({path:'/shop/order/apply/applyOrderDetail',query:{id:row.id}})
  },

  showRefundView(row){
    console.log(row);
    if ((row.freight != null && row.freight === 0) || row.payType == PayTypeEnum[7].code || row.sourType === 2) {
      this.radio = '2';
      this.disabled = true;
    }
    if (row.payType === 4 || row.payType === 5
      || row.payType === 6 || row.payType === 15
      || row.payType === 20 || row.payType === 21
      || row.payType === 22
      //|| row.payType === 7   暂时将UPOP支付退款当成线下支付退款一样处理
    ){
      this.pictureImgShow = false
    }else{
      this.pictureImgShow = true
    }

    this.pictureImg = null;
    this.pictureFiles = null;
    this.dialogFormVisible = true;
    this.orderId = row.orderId;
    this.orderObj = row;
    this.id = row.id;
    this.tip = "是否确认对订单号为"+ row.orderSn +"的订单进行退款？"
  },
    // 打开加载层
    openLoading() {
      this.loading = this.$loading({
        lock: true,
        text: "拼命读取中",
        spinner: "el-icon-loading",
        background: "rgba(0, 0, 0, 0.7)"
      });
    },
    getDaysDiff(date1, date2) {
      const oneDay = 24 * 60 * 60 * 1000; // 一天的毫秒数
      const timeDiff = Math.abs(date2.getTime() - date1.getTime()); // 时间戳差异
      const diffDays = Math.round(timeDiff / oneDay); // 天数差异
      return diffDays;
    },

  isSameDate(first,second){
    return first.getFullYear() === second.getFullYear() &&
    first.getMonth() === second.getMonth() &&
    first.getDate() === second.getDate();
  },
    //检查upop支付时间
    checkDate(){
      //当前时间
      var now = new Date();
      var nowNum = Date.parse(now);
      //支付时间
      var payTime = new Date(this.orderObj.paymentTime);
      var payTimeNum = Date.parse(payTime);
      //upop结算时间
      var mytime = Date.parse(new Date(new Date(payTime.getTime()).setHours(22,59,59)));
      //先判断支付时间与当前时间是否为同一天
      if(this.isSameDate(now,payTime)){
        //当当前时间与支付时间为同一天时，如果支付时间大于upop结算时间则返回TRUE
        if(payTimeNum > mytime){
          return true;
        }else{
          //当支付时间小于UPOP结算时间时，判断当前时间是否小于upop结算时间，如果是则返回true，反之则false
          if(nowNum<mytime){
            return true;
          }else{
            return false;
          }
        }
      }else{
        //当支付时间与当前时间不为同一天时，判断支付时间时候小于upop结算时间，若果是则返回false
        if(payTimeNum > mytime){
          //当支付时间大于upop时，取得upop的下一天为结算时间
          mytime = mytime + 1000*60*60*24;
          //如果当前时间小于upop结算时间，则返回true，反之则false
          if(nowNum<mytime){
            return true;
          }else{
            return false;
          }
        }else{
          return false;
        }
      }
    },

    toRefund() {
      const flag = this.orderObj.payType === PayTypeEnum[4].code || this.orderObj.payType === PayTypeEnum[5].code
        || this.orderObj.payType === PayTypeEnum[6].code || this.orderObj.payType === PayTypeEnum[15].code || this.orderObj.payType === PayTypeEnum[20].code
        || this.orderObj.payType === PayTypeEnum[21].code || this.orderObj.payType === PayTypeEnum[22].code
      //  || this.orderObj.payType === PayTypeEnum[7].code  UPOP支付退款暂时当线下支付一样处理
      if (!flag && this.pictureImg == null) {
        this.msgError("凭证图片不能为空");
        return;
      }
      this.openLoading();
      console.log(this.orderObj);
      if (this.orderObj.payType == PayTypeEnum[7].code && 3 < 2) {
        // UPOP支付退款暂时当线下支付一样处理  如要恢复，则将 3 < 2 条件去掉即可
        let formData = new FormData()
        formData.append("id", this.id);
        formData.append("orderId", this.orderId);
        formData.append("isRefund", this.radio);
        console.log(this.checkDate());
        if (!this.checkDate()) {
          this.$confirm('非当天的交易需要手动进行退款，请确认是否已退款完成？', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }).then(() => {
            refund(formData).then(response => {
              this.msgSuccess("退款成功");
              this.visible = false;
              this.dialogFormVisible = false;
              this.getList();
              this.loading.close();
            }).catch(err => {
              this.visible = false;
              this.dialogFormVisible = false;
              this.getList();
              this.loading.close();
            });
          }).catch(() => {
            this.loading.close();
          });
          return;
        } else {
          if (this.orderObj.refundType == 1) {
            this.$confirm('银联支付交易不支持部分退款，需要手动退款。请确认退款是否已完成？', '提示', {
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              type: 'warning'
            }).then(() => {
              refund(formData).then(response => {
                this.msgSuccess("退款成功");
                this.visible = false;
                this.dialogFormVisible = false;
                this.getList();
                this.loading.close();
              }).catch(err => {
                this.visible = false;
                this.dialogFormVisible = false;
                this.getList();
                this.loading.close();
              });
            }).catch(() => {
              this.loading.close();
            });
            return;
          }
        }
      }
      let formData = new FormData();
      formData.append("id", this.id);
      formData.append("orderId", this.orderId);
      formData.append("isRefund", this.radio);
      if (this.pictureFiles) {
        formData.append("pictureFile", this.pictureFiles);
      }
      refund(formData).then(response => {
        this.msgSuccess("退款成功");
        this.visible = false;
        this.dialogFormVisible = false;
        this.getList();
        this.loading.close();
      }).catch(err => {
        this.visible = false;
        this.dialogFormVisible = false;
        this.getList();
        this.loading.close();
      });
    },
    queryRefund(row){
      console.log(row)
      queryRefund({orderId: row.orderId}).then(response => {
        this.msgSuccess(response.msg);
        this.visible = false;
        this.dialogFormVisible = false;
        this.getList();
      }).catch(err =>{
        this.visible = false;
        this.dialogFormVisible = false;
        this.getList();
      });
    },
  // 多选框选中数据
  /*handleSelectionChange(selection) {
    this.multipleSelection = selection;
  },*/
    handleBatchOperate(){
      if (this.multipleSelection < 1) {
        this.$message({
          message: '请选择一条记录',
          type: 'warning',
          duration: 1000
        });
        return;
      }
      let ids = [];
      for (let i = 0; i < this.multipleSelection.length; i++) {
        ids.push(this.multipleSelection[i].id);
      }
      if (this.operateType === 0) {
        //设为推荐
        delOrderReturnApply(ids).then(response=>{
          this.getList();
          this.$message({
            type: 'success',
            message: '删除成功!'
          });
        });
      }else {
        this.$message({
          message: '请选择批量操作类型',
          type: 'warning',
          duration: 1000
        });
      }
    },
    handleExport() {
      exportOrderReturnApply(this.listQuery).then(response => {
        this.download(response.msg);
      });
    },
    toFixed(value){
      return toFixed(value)
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },
    handleOfflineSalesRefund() {
      this.offlineSalesOrderOpen = true
    },
    setOfflineSalesOrder(data) {
      console.log(data)
      this.offlineSalesOrderDetail = data;
      this.offlineSalesDetailOpen = true;
    },
    setOfflineSalesDetail() {
      this.offlineSalesDetailOpen = false;
      this.offlineSalesOrderOpen = false;
      this.getList();
    },
    setOfflineSalesDetailCancel() {
      this.offlineSalesDetailOpen = false;
    },
    beforeUpload(file) {
      this.openLoading();
      const fileMaxSize = this.fileMaxSize;
      if (file.type != "image/jpeg" && file.type != "image/jpg" && file.type != "image/png") {
        this.msgError('文件上传错误，请上传图片类型为,如：JPG，PNG后缀的文件。');
      } else if (file.size > fileMaxSize * 1024 * 1024) {
        this.msgError('上传图片不能大于' + fileMaxSize.toString() + "M");
      } else {
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = () => {
          this.pictureImg = reader.result;
        };
      }
      this.loading.close();
    },
    // 覆盖默认的上传行为
    requestUpload(file) {
      this.pictureFiles = file.file;
    },
  }
};
</script>
<style scoped>
.el-dialog{
  display: flex;
  flex-direction: column;
  margin:0 !important;
  position:absolute;
  top:50%;
  left:50%;
  transform:translate(-50%,-50%);
}

</style>

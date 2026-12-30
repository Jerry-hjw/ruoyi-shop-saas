<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="订单编号" prop="orderSn">
        <el-input
          v-model="queryParams.orderSn"
          placeholder="请输入订单编号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="商品编号" prop="productSn">
        <el-input
          v-model="queryParams.productSn"
          placeholder="请输入商品编号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="商品名称" prop="productName">
        <el-input
          v-model="queryParams.productName"
          placeholder="请输入商品名称"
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
          v-if="isCheck"
          type="success"
          size="mini"
          @click="handleCheck(1)"
        >审批通过
        </el-button>
        <el-button
          v-if="isConfirmPay"
          type="success"
          size="mini"
          @click="handleTransfer"
        >确认收款
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['shop:offlineDailySettle:export']"
        >导出
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="settleList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" v-if="false"/>
      <el-table-column label="主键id" align="center" prop="id" v-if="false"/>
      <el-table-column label="日结单号" align="center" prop="settleSn"/>
      <el-table-column label="日结时间" align="center" prop="settleTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.settleTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="销售点名称" align="center" prop="saleLocation"/>
      <el-table-column :label="`交易总金额（${getCurrencys()}）`" align="center" prop="tradeAmountTotalHkd"/>
      <!--      <el-table-column label="日结实收金额（SGD）" align="center" prop="dailyActualSettleAmountHkd"/>-->
      <!--      <el-table-column label="日结实收金额（MOP）" align="center" prop="dailyActualSettleAmountMop"/>-->
      <el-table-column :label="`月结应收（${getCurrencys()}）`" align="center" prop="monthlyActualSettleAmountHkd"/>
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          {{ scope.row.status | formatOfflineDailySettleStatus }}
        </template>
      </el-table-column>
    </el-table>
    <el-table v-loading="loading" :data="settle.payTypeModelList" @selection-change="handleSelectionChange">
      <el-table-column label="日结实收金额" align="center" prop="dailyActualSettleAmount"/>
      <el-table-column label="币种" align="center" prop="currency"/>

      <el-table-column label="现金" align="center" prop="cash">
        <template slot-scope="scope">
          {{ scope.row.cash < 0 ? '-' : scope.row.cash }}
        </template>
      </el-table-column>
      <el-table-column label="支票" align="center" prop="cheque">
        <template slot-scope="scope">
          {{ scope.row.cheque < 0 ? '-' : scope.row.cheque }}
        </template>
      </el-table-column>
      <el-table-column label="支付宝" align="center" prop="alipay">
        <template slot-scope="scope">
          {{ scope.row.alipay < 0 ? '-' : scope.row.alipay }}
        </template>
      </el-table-column>
      <el-table-column label="微信" align="center" prop="wechat">
        <template slot-scope="scope">
          {{ scope.row.wechat < 0 ? '-' : scope.row.wechat }}
        </template>
      </el-table-column>
      <el-table-column label="银行汇款" align="center" prop="bank" v-if="getCurrencys().trim()!=`CNY`">
        <template slot-scope="scope">
          {{ scope.row.bank < 0 ? '-' : scope.row.bank }}
        </template>
      </el-table-column>
      <!--        <el-table-column label="联动支付-收银台" align="center" prop="umfDesk"/>-->
      <!--        <el-table-column label="联动支付-微信公众号支付" align="center" prop="umfWxPublic" width="100"/>-->
      <!--        <el-table-column label="联动支付-银行卡支付" align="center" prop="umfBankCard"/>-->
      <!--        <el-table-column label="银联UPOP" align="center" prop="__REDACTED_BRAND__"/>-->
      <el-table-column label="银行卡" align="center" prop="bankCard" v-if="getCurrencys().trim()!=`CNY`">
        <template slot-scope="scope">
          {{ scope.row.bankCard < 0 ? '-' : scope.row.bankCard }}
        </template>
      </el-table-column>
      <el-table-column label="ICBCepay" align="center" prop="icbcEPay" v-if="getCurrencys().trim()!=`CNY`">
        <template slot-scope="scope">
          {{ scope.row.icbcEPay < 0 ? '-' : scope.row.icbcEPay }}
        </template>
      </el-table-column>
      <el-table-column label="Mpay" align="center" prop="mpay" v-if="getCurrencys().trim()!=`CNY`">
        <template slot-scope="scope">
          {{ scope.row.mpay < 0 ? '-' : scope.row.mpay }}
        </template>
      </el-table-column>
      <el-table-column label="VISA" align="center" prop="visa">
        <template slot-scope="scope" >
          {{ scope.row.visa < 0 ? '-' : scope.row.visa }}
        </template>
      </el-table-column>
      <el-table-column label="MASTER" align="center" prop="master">
        <template slot-scope="scope">
          {{ scope.row.master < 0 ? '-' : scope.row.master }}
        </template>
      </el-table-column>
      <el-table-column label="Uepay" align="center" prop="uePay" v-if="getCurrencys().trim()!=`CNY`">
        <template slot-scope="scope">
          {{ scope.row.uePay < 0 ? '-' : scope.row.uePay }}
        </template>
      </el-table-column>
      <el-table-column label="BOCpay" align="center" prop="bocPay" v-if="getCurrencys().trim()!=`CNY`">
        <template slot-scope="scope">
          {{ scope.row.bocPay < 0 ? '-' : scope.row.bocPay }}
        </template>
      </el-table-column>
      <el-table-column label="澳门通咭" align="center" prop="macauPass" v-if="getCurrencys().trim()!=`CNY`">
        <template slot-scope="scope">
          {{ scope.row.macauPass < 0 ? '-' : scope.row.macauPass }}
        </template>
      </el-table-column>
      <!--        <el-table-column label="月结" align="center" prop="monthly">-->
      <!--          <template slot-scope="scope">-->
      <!--            {{ scope.row.monthly < 0 ? '-' : scope.row.monthly }}-->
      <!--          </template>-->
      <!--        </el-table-column>-->
      <el-table-column label="银联" align="center" prop="unionPay">
        <template slot-scope="scope">
          {{ scope.row.unionPay < 0 ? '-' : scope.row.unionPay }}
        </template>
      </el-table-column>
    </el-table>

    <br>

    <el-table v-loading="loading" :data="offlineDailySettleDetailList">
      <el-table-column type="selection" width="55" align="center" v-if="false"/>
      <el-table-column label="主键id" align="center" prop="id" v-if="false"/>
      <el-table-column label="订单编号" align="center" prop="orderSn" width="160">
        <template slot-scope="scope">
          <span :style="scope.row.sort === 0 ? 'color: red' : ''">{{ scope.row.orderSn }}</span>
        </template>
      </el-table-column>
      <el-table-column label="商品编号" align="center" prop="productSn" width="130">
        <template slot-scope="scope">
          <span :style="scope.row.sort === 0 ? 'color: red' : ''">{{ scope.row.productSn }}</span>
        </template>
      </el-table-column>
      <el-table-column label="商品名称" align="center" prop="productName" width="450">
        <template slot-scope="scope">
          <span :style="scope.row.sort === 0 ? 'color: red' : ''">{{ scope.row.productName }}</span>
        </template>
      </el-table-column>
      <el-table-column label="销售数量" align="center" prop="saleQuantity" width="80">
        <template slot-scope="scope">
          <span :style="scope.row.sort === 0 ? 'color: red' : ''">{{ scope.row.saleQuantity }}</span>
        </template>
      </el-table-column>
      <el-table-column label="商品单价" align="center" prop="productPrice">
        <template slot-scope="scope">
          <span :style="scope.row.sort === 0 ? 'color: red' : ''">{{ scope.row.productPrice }}</span>
        </template>
      </el-table-column>
      <el-table-column label="会员等级折扣金额" align="center" prop="memberDiscountAmount" width="130">
        <template slot-scope="scope">
          <span :style="scope.row.sort === 0 ? 'color: red' : ''">{{ scope.row.memberDiscountAmount }}</span>
        </template>
      </el-table-column>
      <el-table-column label="总金额" align="center" prop="totalAmount">
        <template slot-scope="scope">
          <span :style="scope.row.sort === 0 ? 'color: red' : ''">{{ scope.row.totalAmount }}</span>
        </template>
      </el-table-column>
      <el-table-column label="订单来源" align="center" prop="sourceType" width="80">
        <template slot-scope="scope">
          <span :style="scope.row.sort === 0 ? 'color: red' : ''">{{ scope.row.sourceType | formatOrderSourceType }}</span>
        </template>
      </el-table-column>
      <el-table-column label="支付方式" align="center" prop="payType" width="85">
        <template slot-scope="scope">
          <span :style="scope.row.sort === 0 ? 'color: red' : ''">{{ scope.row.payType | formatOrderPayType }}</span>
        </template>
      </el-table-column>
      <el-table-column label="会员手机号码" align="center" prop="memberPhone" width="110">
        <template slot-scope="scope">
          <span :style="scope.row.sort === 0 ? 'color: red' : ''">{{ scope.row.memberPhone }}</span>
        </template>
      </el-table-column>
      <el-table-column label="会员账号" align="center" prop="memberUsername">
        <template slot-scope="scope">
          <span :style="scope.row.sort === 0 ? 'color: red' : ''">{{ scope.row.memberUsername == null?"非会员":scope.row.memberUsername }}</span>
        </template>
      </el-table-column>
      <el-table-column label="交易时间" align="center" width="150">
        <template slot-scope="scope">
          <span :style="scope.row.sort === 0 ? 'color: red' : ''"
          >{{ parseTime(scope.row.orderCreateTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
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
    <el-dialog title="上传凭证" v-loading="loading" :visible.sync="dialogFormVisible"  width="30%" append-to-body>
      <el-form ref="pictureForm" :rules="pictureRules">
        <el-form-item label="收款凭证" prop="pictureImg">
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
        <el-button @click="handleCancel">取 消</el-button>
        <el-popover placement="top-start" width="250" v-model="visible">
          <p>{{ tip }}</p>
          <div style="text-align: right; margin: 0">
            <el-button size="mini" type="text" @click="visible = false">取消</el-button>
            <el-button type="primary" size="mini" @click="handleConfirmPay(2)">确定</el-button>
          </div>
          <el-button type="primary" slot="reference" >确 定</el-button>
        </el-popover>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  listOfflineDailySettleDetail,
  getOfflineDailySettleDetail,
  delOfflineDailySettleDetail,
  addOfflineDailySettleDetail,
  updateOfflineDailySettleDetail,
  exportOfflineDailySettleDetail,
  listOfflineDailySettleCheck,
  listOfflineDailySettleConfirmPay
} from '@/api/shop/offlineDailySettleDetail'
import { PayTypeEnum, SourceType } from '@/enums/shop/orderEnum'
import { OfflineDailySettleStatusEnum } from '@/enums/shop/OfflineDailySettleEnum'
import defaultIcon from '@/assets/default_images/load_failure.jpg'
import {getCurrency} from "../../../api/tx/currency";

export default {
  name: 'OfflineDailySettleDetail',
  props: {
    settle: Object,
    isCheck: Boolean,
    isConfirmPay: Boolean
  },
  components: {},
  data() {
    return {
      settleList: [],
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
      // 线下销售及到店付款日结详情表格数据
      offlineDailySettleDetailList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        offlineDailySettleId: null,
        orderSn: null,
        productId: null,
        productSn: null,
        productName: null,
        saleQuantity: null,
        productPrice: null,
        memberDiscountAmount: null,
        totalAmount: null,
        sourceType: null,
        payType: null,
        memberId: null,
        memberPhone: null,
        memberUsername: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        productSn: [
          { required: true, message: '商品编号不能为空', trigger: 'blur' }
        ],
        productName: [
          { required: true, message: '商品名称不能为空', trigger: 'blur' }
        ]
      },
      dialogFormVisible: false,
      visible: false,
      pictureImg: null,
      pictureFiles: null,
      tip: '',
      recordId: null,
      pictureRules: {
        pictureImg: [
          {required: true,message:'凭证照片不能为空',trigger:'blur'}
        ],
      },
      defaultImageUrl: defaultIcon,
      pictureList: [],
    }
  },
  created() {
    this.initSettleList()
    this.initPayTypeModelList()
    this.getList()
  },
  filters: {
    formatOrderPayType(code) {
      for (const o of PayTypeEnum) {
        if (code === o.code) {
          return o.name
        }
      }
    },
    formatOrderSourceType(code) {
      for (const o of SourceType) {
        if (code === o.code) {
          return o.name
        }
      }
    },
    formatOfflineDailySettleStatus(code) {
      for (const o of OfflineDailySettleStatusEnum) {
        if (code === o.code) {
          return o.name
        }
      }
    }
  },
  methods: {
    getCurrencys(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },
    initPayTypeModelList() {
      const currency = this.getCurrencys().trim()
      if (currency == 'HKD') {
        for (const o of this.settle.payTypeModelList) {
          if (o.currency !== 'CNY') {
            o.dailyActualSettleAmount = this.settle.dailyActualSettleAmountHkd
          } else if (o.currency === 'MOP') {
            o.dailyActualSettleAmount = this.settle.dailyActualSettleAmountMop
          }
        }
      } else {
        var tmp = [];

        for (var i = 0; i < this.settle.payTypeModelList.length; i++) {
          if (this.settle.payTypeModelList[i].currency == 'MOP') {
            this.settle.payTypeModelList[i].currency = currency
            tmp.push(this.settle.payTypeModelList[i]);
          } else if (this.settle.payTypeModelList[i].currency == currency) {
            tmp.push(this.settle.payTypeModelList[i]);
          }
        }

        this.settle.payTypeModelList = tmp;
        for (const o of this.settle.payTypeModelList) {
          if (o.currency !== currency) {
            o.dailyActualSettleAmount = this.settle.dailyActualSettleAmountHkd
          } else if (o.currency === currency) {
            o.dailyActualSettleAmount = this.settle.dailyActualSettleAmountMop
          }
        }
      }


      /*if(this.getCurrencys().trim()=='CNY') {
        var tmp=[];

        for(var i=0;i<this.settle.payTypeModelList.length;i++) {
            if(this.settle.payTypeModelList[i].currency=='MOP') {
              this.settle.payTypeModelList[i].currency='CNY'
              tmp.push(this.settle.payTypeModelList[i]);
            }else if(this.settle.payTypeModelList[i].currency=='CNY') {
              tmp.push(this.settle.payTypeModelList[i]);
            }
          }

          this.settle.payTypeModelList = tmp;
          for (const o of this.settle.payTypeModelList) {
            if (o.currency !== 'CNY') {
              o.dailyActualSettleAmount = this.settle.dailyActualSettleAmountHkd
            } else if (o.currency === 'CNY') {
              o.dailyActualSettleAmount = this.settle.dailyActualSettleAmountMop
            }
          }
      }else if (this.getCurrencys().trim()=='HKD'){
        for (const o of this.settle.payTypeModelList) {
          if (o.currency !== 'CNY') {
            o.dailyActualSettleAmount = this.settle.dailyActualSettleAmountHkd
          } else if (o.currency === 'MOP') {
            o.dailyActualSettleAmount = this.settle.dailyActualSettleAmountMop
          }
        }
      }else if (this.getCurrencys().trim() == 'SGD') {
        var tmp=[];

        //国内商城只接收MOP or CNY
        for(var i=0;i<this.settle.payTypeModelList.length;i++) {
          if(this.settle.payTypeModelList[i].currency=='MOP') {
            this.settle.payTypeModelList[i].currency='SGD'
            tmp.push(this.settle.payTypeModelList[i]);
          }else if(this.settle.payTypeModelList[i].currency=='SGD') {
            tmp.push(this.settle.payTypeModelList[i]);
          }
        }

        //使用 dailyActualSettleAmountMop 作为日结实收金额
        this.settle.payTypeModelList = tmp;
        for (const o of this.settle.payTypeModelList) {
          if (o.currency !== 'SGD') {
            o.dailyActualSettleAmount = this.settle.dailyActualSettleAmountHkd
          } else if (o.currency === 'SGD') {
            o.dailyActualSettleAmount = this.settle.dailyActualSettleAmountMop
          }
        }
      }*/


    },
    handleCheck(status) {
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })

      // status 状态：0->待审批；1->待收款；2->已完成；
      const params = {
        id: this.settle.id,
        status: status
      }
      listOfflineDailySettleCheck(params).then(response => {
        if (response.code === 200) {
          this.$emit('finish-check', true)
        }
      }).then(response => {
        loading.close()
        this.download(response.msg)
      }).catch(() => {
        loading.close()
      })
    },
    handleConfirmPay(status) {
      if (this.pictureImg == null) {
        this.msgError("凭证图片不能为空");
        return;
      }
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })

      // status 状态：0->待审批；1->待收款；2->已完成；
      let formData = new FormData();
      formData.append("id",this.settle.id);
      formData.append("status",status);
      formData.append("pictureFile", this.pictureFiles);
      listOfflineDailySettleConfirmPay(formData).then(response => {
        if (response.code === 200) {
          this.dialogFormVisible = false;
          this.visible = false;
          this.$emit('finish-confirm-pay', true)
        }
      }).then(response => {
        this.dialogFormVisible = false;
        this.visible = false;
        loading.close()
        this.download(response.msg)
      }).catch(() => {
        this.dialogFormVisible = false;
        this.visible = false;
        loading.close()
      })
    },
    initSettleList() {
      this.settleList.push(this.settle)
      console.log('list',this.settleList)
    },
    /** 查询线下销售及到店付款日结详情列表 */
    getList() {
      this.loading = true
      this.queryParams.offlineDailySettleId = this.settle.id
      listOfflineDailySettleDetail(this.queryParams).then(response => {
        this.offlineDailySettleDetailList = response.rows
        this.total = response.total
        this.loading = false

      })

    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        offlineDailySettleId: null,
        orderSn: null,
        productId: null,
        productSn: null,
        productName: null,
        saleQuantity: null,
        productPrice: null,
        memberDiscountAmount: null,
        totalAmount: null,
        sourceType: null,
        payType: null,
        memberId: null,
        memberPhone: null,
        memberUsername: null
      }
      this.resetForm('form')
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm('queryForm')
      this.handleQuery()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '添加线下销售及到店付款日结详情'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getOfflineDailySettleDetail(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改线下销售及到店付款日结详情'
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateOfflineDailySettleDetail(this.form).then(response => {
              this.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            addOfflineDailySettleDetail(this.form).then(response => {
              this.msgSuccess('新增成功')
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$confirm('是否确认删除线下销售及到店付款日结详情编号为"' + ids + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delOfflineDailySettleDetail(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const that = this
      that.queryParams.offlineDailySettleId = this.settle.id
      this.$confirm('是否确认导出【线下销售及到店付款日结】报表', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportOfflineDailySettleDetail(that.queryParams)
      }).then(response => {
        this.download(response.msg)
      })
    },
    // 打开加载层
    openLoading() {
      this.loadding = this.$loading({
        lock: true,
        text: "拼命读取中",
        spinner: "el-icon-loading",
        background: "rgba(0, 0, 0, 0.7)"
      });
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
      this.loadding.close();
    },
    // 覆盖默认的上传行为
    requestUpload(file) {
      this.pictureFiles = file.file;
    },
    handleTransfer() {
      this.pictureImg = null;
      this.pictureFiles = null;
      this.dialogFormVisible = true;
      this.tip = '是否确认将日结单号为' + this.settle.settleSn   + '的状态改为已完成?'
    },
    handleCancel() {
      this.dialogFormVisible = false;
    },
  }
}
</script>

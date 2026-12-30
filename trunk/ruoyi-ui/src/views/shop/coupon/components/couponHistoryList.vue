<template>
  <div>
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="使用状态" prop="status">
        <el-select v-model="queryParams.useStatus" filterable clearable size="small">
          <el-option
            v-for="dict in options.useStatus"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="领取方式" prop="status">
        <el-select v-model="queryParams.fetchType" filterable clearable size="small">
          <el-option
            v-for="dict in options.fetchType"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="订单号码" prop="orderSn">
        <el-input
          v-model="queryParams.orderSn"
          placeholder="请输入订单号码"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
        <el-button icon="el-icon-s-ticket" v-if="isButtonShow" size="mini" @click="showExclusive" v-has-permi="['show:exclusive']">发放优惠券</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="historyList">
      <el-table-column label="优惠码" align="center" prop="couponCode" :sortable='false'/>
      <el-table-column label="领取会员" align="center" prop="phone" :sortable='false'/>
      <el-table-column label="领取方式" align="center" prop="getType" :sortable='false' :formatter="getTypeFormat" />
      <el-table-column label="领取时间" align="center">
        <template slot-scope="scope">
          <span>
            {{ scope.row.createTime ? parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') : '' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="当前状态" align="center" prop="useStatus" :sortable='false' :formatter="useStatusFormat"/>
      <el-table-column label="使用时间" align="center">
        <template slot-scope="scope">
          <span>
            {{ scope.row.useTime ? parseTime(scope.row.useTime, '{y}-{m}-{d} {h}:{i}:{s}') : '' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="订单号码" align="center" :sortable='false'>
        <template slot-scope="scope">
          <span>
            {{ scope.row.orderSn ? scope.row.orderSn : '' }}
          </span>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList(queryParams)"
    />
    <!-- 优惠券后台发放功能 -->
    <el-dialog title="优惠券后台发放" :visible.sync="show" width="500px" append-to-body>
      <el-form ref="exclusiveForm" :model="exclusiveForm" :rules="exclusiveRules" label-width="120px" >
      <el-form-item label="会员账号: " prop="phone">
        <el-select filterable @change="$forceUpdate()" v-model="exclusiveForm.phone" placeholder="关联会员账号" style="width:220px;">
          <el-option
            v-for="(value, key) in shopMemberOptions"
            :key="key"
            :label="value"
            :value="parseInt(key)"
            style="width: 220px"
          ></el-option>
        </el-select>
      </el-form-item>
        <el-form-item label="发放数量: " prop="number">
          <el-input-number :placeholder="'剩余数量: ' + this.couponData.count + '  限领: '+ this.couponData.perLimit" style="width:220px;" type="number" :max="this.couponData.count" min="1" v-model.number="exclusiveForm.number"/>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>
        <el-button @click="exclusiveCancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {getCouponDetailsData, getCouponHistoryList, grantExclusiveCoupon, listCoupon} from "@/api/shop/coupon";
import {listShopMember} from "@/api/shop/distributor";

export default {
  name: "History",
  props: {
    couponId: String,
    couponData: Object,
  },
  watch: {
    couponData: function(newVal, oldVal){
      this.isShowGrantExclusiveCouponButton();
    }
  },
  data() {
    return {
      shopMemberOptions: [],
      exclusiveForm: {},
      exclusiveRules: {
        phone: [
          { required: true, message: "会员账号不能为空", trigger: "blur" },
        ],
        number: [
          { required: true, message: "发放数量不能为空", trigger: "blur" },
        ]
      },
      show: false,
      isButtonShow: false,
      isShow: false,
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
      // 优惠券使用、领取历史表格数据
      historyList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      options: {
        fetchType: [],
        useStatus: []
      },
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        couponId: this.couponId,
        memberId: null,
        couponCode: null,
        memberNickname: null,
        fetchType: null,
        useStatus: null,
        useTime: null,
        orderId: null,
        orderSn: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {}
    };
  },
  activated() {
    this.getShopMemberOptions();
  },
  created() {
    this.getList();
    this.getDicts("coupon_use_status").then(response => {
      this.options.useStatus = response.data;
    });
    this.getDicts("coupon_fetch_type").then(response => {
      this.options.fetchType = response.data;
    });
  },
  methods: {
    /** 查询优惠券使用、领取历史列表 */
    getList() {
      this.loading = true;
      getCouponHistoryList(this.queryParams).then(response => {
        this.historyList = response.rows;
        console.log("historyList:" + JSON.stringify(this.historyList));
        this.total = response.total;
        this.loading = false;
      });
    },
    useStatusFormat(row, column) {
      return this.selectDictLabel(this.options.useStatus, row.useStatus);
    },
    getTypeFormat(row, column) {
      return this.selectDictLabel(this.options.fetchType, row.fetchType);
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
        couponId: this.couponId,
        memberId: null,
        couponCode: null,
        memberNickname: null,
        getType: null,
        createTime: null,
        useStatus: null,
        useTime: null,
        orderId: null,
        orderSn: null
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
      this.queryParams.useStatus = null;
      this.queryParams.fetchType = null;
      this.handleQuery();
    },
    // 获取会员列表
    getShopMemberOptions() {
      var queryShopMemberParams = {};
      queryShopMemberParams.status = 1;//有效
      listShopMember(queryShopMemberParams).then(response => {
        this.shopMemberOptions = response.data;
      });
    },
    // 是否显示发放优惠券按钮
    isShowGrantExclusiveCouponButton(){
      console.log('xxxxxxxxxxxxxxxxxxthis.couponData', this.couponData )
      let now = new Date().getTime();
      console.log('xxxxxxxxxxxxxxxxxxthis.now', now )
      let endDate = new Date(this.couponData.endTime || new Date()).getTime();
      console.log('xxxxxxxxxxxxxxxxxxthis.endDate', endDate )
      if (this.couponData.auditStatus === 1 && this.couponData.status === 1 && now < endDate) {
        console.log('xxxxxxxxxxxxxxxxxxthis. diaooooooooooo' )
          this.isButtonShow = true
      }

    },

    exclusiveCancel(){
      this.show = false;
      this.exclusiveReset();
    },
    // 表单重置
    exclusiveReset() {
      this.exclusiveForm = {};
      this.resetForm("exclusiveForm");
    },
    showExclusive() {
      this.show = true
      this.getShopMemberOptions();
    },
    submitForm(){
      if (this.exclusiveForm.number === 0) {
        this.msgError("至少发放一张优惠券")
        return;
      }
      if (this.couponData.count === 0) {
        this.msgError("已经没有优惠券可以发放了")
        return;
      }
      if (this.exclusiveForm.number > this.couponData.count) {
        this.msgError("优惠券不足")
        return;
      }
      if (this.exclusiveForm.number > this.couponData.perLimit) {
        this.msgError("该优惠券每人限领 "+this.couponData.perLimit+" 张")
        return;
      }
      this.$refs["exclusiveForm"].validate(valid => {
        if (!this.exclusiveForm.number) return;
        const message = '手机号码: ' + (this.shopMemberOptions[this.exclusiveForm.phone] ? this.shopMemberOptions[this.exclusiveForm.phone].split("-")[0] : this.shopMemberOptions[this.exclusiveForm.phone])+
        '     会员名: ' + (this.shopMemberOptions[this.exclusiveForm.phone] ? this.shopMemberOptions[this.exclusiveForm.phone].split("-")[1] : this.shopMemberOptions[this.exclusiveForm.phone]);
        this.$confirm(message,
          '确定为该会员发放 ' + this.exclusiveForm.number + ' 张优惠券吗?', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
         return grantExclusiveCoupon({phone: this.shopMemberOptions[this.exclusiveForm.phone].split("-")[0], number: this.exclusiveForm.number, couponId: this.couponId})
        }).then(()=>{
          this.getList()
          this.msgSuccess("为会员发放优惠券成功");
          this.exclusiveReset();
          this.show = false;
           getCouponDetailsData(this.queryParams.couponId).then(response => {
            this.couponData.publishCount = response.data.publishCount;
            this.couponData.receiveCount = response.data.receiveCount;
            this.couponData.count = response.data.count;
          });
        })
      })
    }
  },
};
</script>

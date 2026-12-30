<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="商品编号" prop="productId">
        <el-input
          v-model="queryParams.productId"
          placeholder="请输入商品编号"
          clearable
          size="small"
          @blur="cleanValue(queryParams.productId)"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="商品名称" prop="productName" label-width="100px">
        <el-input
          v-model="queryParams.productName"
          placeholder="请输入商品名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="商品货号" prop="productSn" label-width="100px">
        <el-input
          v-model="queryParams.productSn"
          placeholder="请输入商品货号"
          clearable
          size="small"
        />
      </el-form-item>
      <el-form-item label="分销方式" prop="promotionType" label-width="100px">
        <el-select v-model="queryParams.promotionType" placeholder="请选择分销方式" clearable size="small">
          <el-option
            v-for="dict in promotionTypeOptions"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>
      </el-form-item>
<!--      <el-form-item label="审核时间" prop="approveTime">
        <el-date-picker clearable size="small" style="width: 200px"
          v-model="queryParams.approveTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="选择审核时间">
        </el-date-picker>
      </el-form-item>-->
      <el-form-item label="状态" prop="status" label-width="100px">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="审核状态" prop="approvalStatus" label-width="100px">
        <el-select v-model="queryParams.approvalStatus" placeholder="请选择审核状态" clearable size="small">
          <el-option
            v-for="dict in approvalStatusOptions"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="仓库类型" prop="warehouseType" >
        <el-select v-model="queryParams.warehouseType" placeholder="仓库类型" clearable size="small">
          <el-option
            v-for="dict in warehouseTypeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="parseInt(dict.dictValue)"
          ></el-option>
        </el-select>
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
          v-hasPermi="['shop:distributorPromotion:add']"
        >新增</el-button>
      </el-col>
<!--      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:promotion:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:promotion:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:promotion:export']"
        >导出</el-button>
      </el-col>-->
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="promotionList" @selection-change="handleSelectionChange">
<!--      <el-table-column type="selection" width="55" align="center" />-->
      <el-table-column label="编号" align="center" prop="id"/>
      <el-table-column label="商品编号" align="center" prop="productId" />
      <el-table-column label="商品名称" align="center" prop="productName" width="180"/>
      <el-table-column label="商品货号" align="center" prop="productSn" width="120"/>
      <el-table-column label="仓库类型" align="center" prop="warehouseType" :formatter="warehouseTypeFormat" />
      <el-table-column label="分销方式" align="center" prop="promotionType" :formatter="promotionTypeFormat" width="120" />
      <el-table-column label="开始时间" align="center" prop="beginTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.beginTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="结束时间" align="center" prop="endTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.endTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="分成金额" align="center" prop="shareAmount" />
      <el-table-column label="分成比例" align="center" prop="shareRatio" :formatter="shareRatioStr"/>
      <el-table-column label="审核时间" align="center" prop="approveTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="创建人" align="center" prop="creator" :formatter="creatorFormat" />
      <el-table-column label="审核人" align="center" prop="approve" :formatter="approveFormat"/>
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat" />
      <el-table-column label="审核状态" align="center" prop="approvalStatus" :formatter="approvalStatusFormat" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="160">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-show="scope.row.approvalStatus === 0 && scope.row.sourceType != 1"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['shop:distributorPromotion:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-upload"
            v-show="scope.row.approvalStatus === 0 && scope.row.sourceType != 1"
            @click="handleAudit(scope.row)"
            v-hasPermi="['shop:distributorPromotion:audit']"
          >审批</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            v-show="scope.row.approvalStatus === 0 && scope.row.sourceType != 1"
            @click="handleDelete(scope.row)"
            v-hasPermi="['shop:distributorPromotion:remove']"
          >删除</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-circle-close"
            v-show="scope.row.approvalStatus === 1 && scope.row.status !== 2 && scope.row.status !== 3"
            @click="handleDeactivate(scope.row)"
            v-hasPermi="['shop:distributorPromotion:deactivate']"
          >停用</el-button>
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
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="仓库类型" prop="warehouseType">
          <el-select v-model="form.warehouseType" placeholder="请选择仓库类型" @change="warehouseTypeChange">
            <el-option
              v-for="dict in warehouseTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="parseInt(dict.dictValue)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="商品" prop="productName" ref="productName">
          <el-input v-model="form.productName" placeholder="请选择商品" @click.native="handleSelectProduct" readonly/>
        </el-form-item>
        <el-form-item>
        <el-button
          size="mini"
          type="text"
          icon="el-icon-edit"
          @click="handleGetProductPrice(form)"
          v-hasPermi="['shop:distributorPromotion:getProductPrice']"
        >查看商品价格</el-button>
        </el-form-item>
        <el-form-item label="分销方式" prop="promotionType">
          <el-select v-model="form.promotionType" placeholder="请选择分销方式" @change="promotionTypeChange">
            <el-option
              v-for="dict in promotionTypeOptions"
              :key="dict.code"
              :label="dict.name"
              :value="parseInt(dict.code)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" prop="beginTime">
          <el-date-picker clearable size="small" style="width: 200px"
            v-model="form.beginTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="选择开始时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker clearable size="small" style="width: 200px"
            v-model="form.endTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            default-time="23:59:59"
            placeholder="选择结束时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="分成金额" prop="shareAmount" v-if="shareAmountShow">
          <el-input v-model="form.shareAmount" placeholder="请输入分成金额" />
        </el-form-item>
        <el-form-item label="分成比例" prop="shareRatio" v-if="shareRatioShow" >
          <el-input v-model="form.shareRatio" placeholder="请输入分成比例" >
            <template slot="append">%</template>
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog title="选择商品" :visible.sync="selectProductOpen"  append-to-body width="50%">
      <product-component v-if="selectProductOpen" :queryParams=selectProductParams @setProduct="setProduct"  ></product-component>
    </el-dialog>
    <el-dialog title="填写拒绝理由" :visible.sync="rejectVisible"   append-to-body width="50%">
      <el-input
        type="textarea"
        :autosize="{ minRows: 2, maxRows: 4}"
        maxlength="100"

        placeholder="请输入拒绝原因"
        v-model="rejectTextarea">
      </el-input>
      <div slot="footer" class="dialog-footer">
        <el-button  @click="rejectVisible = false">取 消</el-button>
        <el-button type="primary" @click="rejectForm" v-preventReClick >确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="查看商品价格" :visible.sync="productPriceVisible"  append-to-body width="20%">
      <el-form ref="form" :model="productObj" :rules="rules" label-width="100px">
        <el-form-item label="会员价">
          <el-input v-model="productObj.price" disabled/>
        </el-form-item>
      </el-form>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="初级加盟价">
          <el-input v-model="productObj.agentPrice" disabled/>
        </el-form-item>
      </el-form>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="高级加盟价">
          <el-input v-model="productObj.secAgentPrice" disabled/>
        </el-form-item>
      </el-form>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="区域加盟价">
          <el-input v-model="productObj.regionalAgentPrice" disabled/>
        </el-form-item>
      </el-form>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="省级加盟价">
          <el-input v-model="productObj.provincialAgentPrice" disabled/>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button  @click="productPriceVisible = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listPromotion, getPromotion, delPromotion, addPromotion, updatePromotion, exportPromotion, audit, deactivate,getProductPrice } from "@/api/shop/distributorPromotion";
import {StatusOptions,  PromotionOptions, ApprovalStatusOptions } from "@/enums/shop/distributorPromotionEnum";
import productComponent from "./components/productComponent";
import { listUser } from "@/api/system/user";

export default {
  name: "DistributorPromotion",
  components: {
    productComponent
  },
  data() {
    const endTimeVal = (rule,value,callback) => {
      if (value === null || value === undefined || value === ''){
        callback(new Error("结束时间不能为空"));
      }else {
        const endTime = value.replace(new RegExp("-","g"),"").replace(new RegExp(" ","g"),"").replace(new RegExp(":","g"),"");
        const beginTime = this.form.beginTime.replace(new RegExp("-","g"),"").replace(new RegExp(" ","g"),"").replace(new RegExp(":","g"),"");
        if (parseInt(beginTime) > parseInt(endTime)){
          callback(new Error("结束时间不能大于开始时间"));
        }
      }
      callback();
    };
    const beginTimeVal = (rule,value,callback) => {
      if (value === null || value === undefined || value === ''){
        callback(new Error("开始时间不能为空"));
      }else {
        const endTime = this.form.endTime.replace(new RegExp("-","g"),"").replace(new RegExp(" ","g"),"").replace(new RegExp(":","g"),"");
        const beginTime = value.replace(new RegExp("-","g"),"").replace(new RegExp(" ","g"),"").replace(new RegExp(":","g"),"");
        if (parseInt(beginTime) > parseInt(endTime)){
          callback(new Error("结束时间不能大于开始时间"));
        }
      }
      callback();
    };

    const checkShareAmount = (rule, value, callback) => {
      if (this.shareAmountShow === true) {
        if (value === null || value === undefined || value === '') {
          callback(new Error("分成金额不能为空"));
        } else {
          if (value > this.productPrice) {
            callback(new Error("该商品销售价格为：" + this.productPrice + ", 分成金额不能大于该销售价"))
          }
        }
        callback();
      }
    };

    const checkShareRatio = (rule, value, callback) => {
      if (this.shareRatioShow === true) {
        if (value === null || value === undefined || value === '') {
          callback(new Error("分成比例不能为空"));
        } else {
          if (value > 100) {
            callback(new Error("分成比例不能大于100%"))
          }
        }
        callback();
      }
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
      promotionList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 分销方式字典
      promotionTypeOptions: PromotionOptions,
      // 状态字典
      statusOptions: StatusOptions,
      // 仓库类型字典
      warehouseTypeOptions: [],
      //审核类型字典
      approvalStatusOptions: ApprovalStatusOptions,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        productId: null,
        promotionType: null,
        beginTime: null,
        endTime: null,
        shareAmount: null,
        shareRatio: null,
        approveTime: null,
        creator: null,
        approve: null,
        status: null,
        warehouseType: null,
        approvalStatus: null,
        productName: null,
        productSn: null,
      },
      // 表单参数
      form: {
        productId: null,
        promotionType: null,
        shareAmount: null,
        shareRatio: null,
        warehouseType: null,
        productName: null,
        beginTime: null,
        endTime: null,
      },
      productObj: {
        price:null,
        agentPrice:null,
        secAgentPrice:null,
        regionalAgentPrice:null,
        provincialAgentPrice:null,
      },
      // 表单校验
      rules: {
        warehouseType: [
          {required: true, message:"请选择仓库类型", trigger: "change"}
        ],
        promotionType: [
          {required: true, message:"请选择分销方式", trigger: "change"}
        ],
        productName: [
          {required: true, message: "请选择商品", trigger: "change"}
        ],
        beginTime: [
          {required: true, trigger: "change", validator: beginTimeVal}
        ],
        endTime: [
          {required: true, trigger: "change", validator: endTimeVal}
        ],
        shareAmount: [
          {required: true, trigger: "blur", validator: checkShareAmount}
        ],
        shareRatio: [
          {required: true, trigger: "blur", validator: checkShareRatio}
        ]
      },
      selectProductOpen: false,
      selectProductParams: {},
      shareAmountShow: false,
      shareRatioShow: false,
      rejectTextarea: '',
      rejectVisible: false,
      productPriceVisible: false,
      //操作人
      userOptions:[],
      //商品价格
      productPrice: null,
    };
  },
  created() {
    this.getList();
    listUser().then(response => {
      this.userOptions = response.rows;
    });
    this.getWarehouseTypeList()
  },
  methods: {
    /** 查询【请填写功能名称】列表 */
    getList() {
      this.loading = true;
      listPromotion(this.queryParams).then(response => {
        this.promotionList = response.rows;
        console.log('this.promotionList',this.promotionList)
        this.total = response.total;
        this.loading = false;
      });
    },

    // 分销方式字典翻译
    promotionTypeFormat(row, column) {
      for (const o of PromotionOptions) {
        if (row.promotionType === o.code) {
          return o.name;
        }
      }
    },
    // 状态字典翻译
    statusFormat(row, column) {
      for (const o of StatusOptions) {
        if (row.status === o.code) {
          return o.name;
        }
      }
    },
    // 仓库字典翻译
    warehouseTypeFormat(row, column) {
      let values = this.warehouseTypeOptions.length
      if (row.warehouseType != null) {
        for (let i = 0; i < values; i++) {
          if (this.warehouseTypeOptions[i].dictValue === row.warehouseType.toString()) {
            return this.warehouseTypeOptions[i].dictLabel
          }
        }
      }
    },
    approvalStatusFormat(row, column) {
      for (const o of ApprovalStatusOptions) {
        if (row.approvalStatus === o.code) {
          return o.name;
        }
      }
    },
    // 操作人字典翻译
    creatorFormat(row, column) {
      if (this.userOptions){
        let values=this.userOptions.length;
        for (let i=0;i<values;i++){
          if (this.userOptions[i].id == row.creator){
            return this.userOptions[i].userName
          }
        }
        return row.creator;
      }
    },
    // 审核人字典翻译
    approveFormat(row, column) {
      if (this.userOptions){
        let values=this.userOptions.length;
        for (let i=0;i<values;i++){
          if (this.userOptions[i].id == row.approve){
            return this.userOptions[i].userName
          }
        }
        return row.approve;
      }
    },
    shareRatioStr(row, column) {
      if (row.shareRatio!=null) {
        return row.shareRatio + "%"
      }
    },
    getWarehouseTypeList() {
      //获取仓库类型
      this.getDicts('sys_warehouse_type').then(response => {
        this.warehouseTypeOptions = response.data

        if (process.env.VUE_APP_PLATFORM_TYPE !== 'CN') {
          this.warehouseTypeOptions = this.warehouseTypeOptions.filter((item) => {
            if (item.dictValue === "2") {
              return true;
            }
          })
        } else {
          this.warehouseTypeOptions = this.warehouseTypeOptions.filter((item) => {
            if (item.dictValue !== "2") {
              return true;
            }
          })
        }
      })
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
        productId: null,
        promotionType: null,
        beginTime: null,
        endTime: null,
        shareAmount: null,
        shareRatio: null,
        createTime: null,
        approveTime: null,
        creator: null,
        approve: null,
        status: 0,
        warehouseType: null,
        productName: null,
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
      this.shareAmountShow = false;
      this.shareRatioShow = false;
      this.open = true;
      this.title = "添加【分销商促销】";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      this.shareAmountShow = false;
      this.shareRatioShow = false;
      const id = row.id || this.ids
      getPromotion(id).then(response => {
        this.form = response.data;
        if (this.form.promotionType === 0) {
          this.shareAmountShow = true
        } else if (this.form.promotionType === 1) {
          this.shareRatioShow = true
        }
        this.productPrice = response.data.productPrice;
        this.open = true;
        this.title = "修改【分销商促销】";
      });
    },
    /** 修改按钮操作 */
    handleGetProductPrice(row) {
      console.log(row);
      if(row.productId == null){
        this.msgError("请先选择商品");
        return ;
      }
      var formObj = {
        productId:row.productId,
        warehouseType:row.warehouseType,
      }
      getProductPrice(formObj).then(response => {
        this.productObj = response.data;
        this.productPriceVisible = true;
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updatePromotion(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addPromotion(this.form).then(response => {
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
      this.$confirm('是否确认删除分销商促销编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delPromotion(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    handleDeactivate(row) {

      this.$confirm('是否确认停用分销商促销编号为"' + row.id + '"的数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(() => {
        deactivate(row.id).then(response => {
          this.msgSuccess("已停用");
          this.getList();
        });
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有【请填写功能名称】数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportPromotion(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    },
    //选择商品
    handleSelectProduct(){
      console.log(this.form.warehouseType)
      if (this.form.warehouseType == null) {
        this.msgError("请选择仓库类型")
        return;
      }
      this.selectProductOpen=true;
      this.selectProductParams.warehouseType = this.form.warehouseType
    },
    setProduct(data) {
      this.form.productId = data.id
      this.form.productName = data.name
      this.selectProductOpen = false;
      this.productPrice = data.price;
      console.log(data)
    },
    promotionTypeChange(){
      if (this.form.promotionType === 0) {
        this.shareAmountShow = true
        this.shareRatioShow = false
        this.form.shareRatio = null
        this.$refs['form'].clearValidate('shareRatio');
      } else if (this.form.promotionType === 1) {
        this.shareRatioShow = true
        this.shareAmountShow = false
        this.form.shareAmount = null
        this.$refs['form'].clearValidate('shareAmount');
      }
    },
    handleAudit(row) {
      this.reset();
      this.$confirm('是否审批通过当前分销商促销？', '分销商促销审批', {
        distinguishCancelAndClose: true,
        confirmButtonText: '审批通过',
        cancelButtonText: '审批拒绝'
      }).then(() => {
        this.form.id = row.id;
        this.form.approvalStatus = 1;
        audit(this.form).then(response => {
            this.msgSuccess("审批通过")
            this.getList();
          })
        }).catch(action => {
          if (action === 'cancel') {
            this.form.id = row.id;
            this.rejectVisible = true;
          }
        });
    },
    rejectForm() {
      if (this.rejectTextarea === '') {
        this.msgError("拒绝理由不能为空")
        return;
      }
      this.form.approvalStatus = 2;
      this.form.rejectReason = this.rejectTextarea;
      audit(this.form).then(response => {
        this.msgSuccess("已拒绝")
        this.rejectVisible = false;
        this.getList();
      })
    },
    cleanValue(value){
      this.queryParams.productId = value.replace(/[^\d]/g,'');
      return value.replace(/[^\d]/g,'');
    },
    warehouseTypeChange() {
      this.form.productId = null;
      this.form.productName = null;
    },
  }
};
</script>

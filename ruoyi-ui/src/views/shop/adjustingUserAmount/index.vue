<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="分销商" prop="accountName">
        <el-input
          v-model="queryParams.accountName"
          placeholder="请输入分销商"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>


      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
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
          v-hasPermi="['shop:adjustingUserAmount:add']"
        >新增</el-button>
      </el-col>

	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="adjustingUserAmountList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="调整单编号" align="center" prop="id" >
        <template slot-scope="scope">
          <span>{{ scope.row.id | formatId }}</span>
        </template>
      </el-table-column>
      <el-table-column label="分销商" align="center" prop="accountName"  />
      <el-table-column label="调整类型" align="center" prop="subAccountType" >
      <template slot-scope="scope">
        <span>{{ scope.row.subAccountType | formatSubAccountType }}</span>
      </template>
      </el-table-column>

      <el-table-column label="调整金额" align="center" prop="amount"  />

      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          <span>{{ scope.row.status | formatStatus }}</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark"  />
      <el-table-column label="创建人" align="center" prop="creatorName"  />
      <el-table-column label="创建时间" align="center" prop="createTime"  >
      <template slot-scope="scope">
        <span>{{ scope.row.createTime | dataFormat('yyyy-MM-dd hh:mm:ss') }}</span>
      </template>
      </el-table-column>
      <!--el-table-column label="拒绝理由" align="center" prop="rejectReason"  /-->
      <el-table-column label="审核人" align="center" prop="approverName"  />
      <el-table-column label="审核时间" align="center" prop="approveTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d} {hh}:{mm}:{ss}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleAudit(scope.row, 'approve')"
            v-if="scope.row.status == 0"
            v-hasPermi="['shop:adjustingUserAmount:audit']"
          >审核
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-if="scope.row.status == 0"
            v-hasPermi="['shop:adjustingUserAmount:edit']"
          >修改</el-button>
          <!--el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['shop:adjustingUserAmount:remove']"
          >删除</el-button-->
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

    <!-- 添加或修改账户调整申请对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="分销商" prop="accountId">
          <el-select v-model="form.accountId" placeholder="请选择分销商" :filter-method="filterData" :disabled="memberDisabled" filterable clearable @change="changeVal($event)">
            <el-option
              v-for="item in newMemberOptions"
              :key="item.code"
              :label="item.distributorName"
              :value="parseInt(item.code)"
              :disabled="item.disabled">
              <span style="float: left">{{ item.distributorName }}</span>
              <span style="float: right; color: #8492a6; font-size: 11px">{{ item.phone}}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="可用金额" >
          <el-input-number v-model="form.distributorAvailableAmount"  :min="0"  :controls="false" size="medium" :disabled="distributorAvailableAmountDisabled"/>
        </el-form-item>

        <el-form-item label="操作类型" prop="subAccountType">
          <el-select v-model="form.subAccountType" placeholder="请选择操作类型"  :disabled="subAccountTypeDisabled" >
            <el-option
              v-for="dict in subAccountTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="parseInt(dict.dictValue)"
            ></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="调整金额" prop="amount">
          <el-input v-model="form.amount" placeholder="请输入调整金额" size="medium" :controls="false" :disabled="amountDisabled"/>
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注" :disabled="remarkDisabled" />
        </el-form-item>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <template v-if="form.action === 'create' || form.action === 'update'" >
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </template>
        <template v-if="form.status === 0 && form.action === 'approve' ">
          <el-button type="danger" @click="rejectForm" v-preventReClick>拒 绝</el-button>
          <el-button type="primary" @click="storageForm" v-preventReClick>审 核 通 过</el-button>
          <el-button @click="cancel">取 消</el-button>
        </template>
      </div>

    </el-dialog>


  </div>
</template>

<script>
import { getMember } from "@/api/shop/franchisee";
import {  listAdjustingUserAmount, getAdjustingUserAmount, delAdjustingUserAmount, addAdjustingUserAmount, updateAdjustingUserAmount, exportAdjustingUserAmount } from "@/api/shop/adjustingUserAmount";

export default {
  name: "AdjustingUserAmount",
  components: {
  },
  data() {
    return {
      memberOptions: [],
      memberDisabled: false,
      subAccountTypeDisabled: false,
      amountDisabled: false,
      remarkDisabled: false,
      distributorAvailableAmountDisabled:true,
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
      // 账户调整申请表格数据
      adjustingUserAmountList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // ID字典
      idOptions: [],
      // 分销商字典
      accountIdOptions: [],
      // 账户金额类型字典
      subAccountTypeOptions: [
        {dictValue:0,dictLabel:'减少'},
        {dictValue:1,dictLabel:'增加'},
        {dictValue:2,dictLabel:'冻结'},
        {dictValue:3,dictLabel:'解冻'},
      ],
      // 调整金额字典
      amountOptions: [],
      // 状态：0待审批；1已拒绝；2已完成字典
      statusOptions: [{dictValue:0,dictLabel:'待审批'},{dictValue:1,dictLabel:'已拒绝'},{dictValue:2,dictLabel:'已完成'}],
      // 拒绝理由字典
      rejectReasonOptions: [],
      // 附言字典
      remarkOptions: [],
      // 创建时间字典
      createTimeOptions: [],
      // 更新时间字典
      updateTimeOptions: [],
      newMemberOptions: [],
      // 操作人字典
      creatorOptions: [],
      // 审核时间字典
      approveTimeOptions: [],
      // 审核人字典
      approverOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        accountId: null,
        subAccountType: null,
        amount: null,
        status: null,
        rejectReason: null,
        creator: null,
        approveTime: null,
        approver: null
      },
      accountId:null,
      memberId:null,
      amount:null,
      // 表单参数
      form: {
        amount:null
      },
      // 表单校验
      rules: {
        accountId: [
          { required: true, message: '请选择分销商', trigger: 'blur' }
        ],
        amount: [
          { required: true, message: '请输入金额', trigger: 'blur' },
          {max:100000000, message: "请输入金额", trigger: "blur"}
        ],
      }
    };
  },

  created() {
    this.getList();
    this.getDicts("${column.dictType}").then(response => {
      this.idOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.accountIdOptions = response.data;
    });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.subAccountTypeOptions = response.data;
    // });
    this.getDicts("${column.dictType}").then(response => {
      this.amountOptions = response.data;
    });
    // this.getDicts("${column.dictType}").then(response => {
    //   this.statusOptions = response.data;
    // });
    this.getDicts("${column.dictType}").then(response => {
      this.rejectReasonOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.remarkOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.createTimeOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.updateTimeOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.creatorOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.approveTimeOptions = response.data;
    });
    this.getDicts("${column.dictType}").then(response => {
      this.approverOptions = response.data;
    });
  },
  filters: {
    formatId(id) {
      return 'A-'+id;
    },
    formatSubAccountType(code){
      let type = [{dictValue:0,dictLabel:'减少'},{dictValue:1,dictLabel:'增加'}]
      for (const o of type) {
        if (o.dictValue === code) {
          return o.dictLabel
        }
      }
    },
    formatStatus(code) {
      let statusOptions = [{dictValue:0,dictLabel:'待审批'},{dictValue:1,dictLabel:'已拒绝'},{dictValue:2,dictLabel:'已完成'}]
      for (const o of statusOptions) {
        if (o.dictValue === code) {
          return o.dictLabel
        }
      }
    },
    dataFormat(value, fmt) {
      let getDate = new Date(value);
      let o = {
        'M+': getDate.getMonth() + 1,
        'd+': getDate.getDate(),
        'h+': getDate.getHours(),
        'm+': getDate.getMinutes(),
        's+': getDate.getSeconds(),
        'q+': Math.floor((getDate.getMonth() + 3) / 3),
        'S': getDate.getMilliseconds()
      };
      if (/(y+)/.test(fmt)) {
        fmt = fmt.replace(RegExp.$1, (getDate.getFullYear() + '').substr(4 - RegExp.$1.length))
      }
      for (let k in o) {
        if (new RegExp('(' + k + ')').test(fmt)) {
          fmt = fmt.replace(RegExp.$1, (RegExp.$1.length === 1) ? (o[k]) : (('00' + o[k]).substr(('' + o[k]).length)))
        }
      }
      return fmt;
    },
  },
  methods: {
    getMemberOptions(type) {
      if(!type) {
        type = 1
      }
      getMember(type).then(response => {
        let options = null;
        let optionArr = [];
        for (let i = 0; i < response.data.length; i++) {
          if(response.data[i].distributorId && response.data[i].distributorName) {
            options = {};
            options.code = response.data[i].id;
            options.phone = response.data[i].phone;
            options.name = response.data[i].username;
            // options.disabled = response.data[i].disabled
            options.distributorId = response.data[i].distributorId
            options.distributorName = response.data[i].distributorName
            options.distributorAvailableAmount = response.data[i].distributorAvailableAmount
            options.merberid = response.data[i].merberid
            optionArr.push(options);

          }

        }
        this.memberOptions = optionArr;
        this.newMemberOptions = this.memberOptions;
      })
    },
    /** 查询账户调整申请列表 */
    getList() {
      this.loading = true;
      listAdjustingUserAmount(this.queryParams).then(response => {
        this.adjustingUserAmountList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
      this.getMemberOptions();
    },
    // ID字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 分销商字典翻译
    accountIdFormat(row, column) {
      return this.selectDictLabel(this.accountIdOptions, row.accountId);
    },
    // 账户金额类型字典翻译
    // subAccountTypeFormat(row, column) {
    //   return this.selectDictLabel(this.subAccountTypeOptions, row.subAccountType);
    // },
    // 调整金额字典翻译
    amountFormat(row, column) {
      return this.selectDictLabel(this.amountOptions, row.amount);
    },
    // 状态：0待审批；1已拒绝；2已完成字典翻译
    // statusFormat(row, column) {
    //   return this.selectDictLabel(this.statusOptions, row.status);
    // },
    // 拒绝理由字典翻译
    rejectReasonFormat(row, column) {
      return this.selectDictLabel(this.rejectReasonOptions, row.rejectReason);
    },
    // 附言字典翻译
    remarkFormat(row, column) {
      return this.selectDictLabel(this.remarkOptions, row.remark);
    },
    // 创建时间字典翻译
    createTimeFormat(row, column) {
      return this.selectDictLabel(this.createTimeOptions, row.createTime);
    },
    // 更新时间字典翻译
    updateTimeFormat(row, column) {
      return this.selectDictLabel(this.updateTimeOptions, row.updateTime);
    },
    // 操作人字典翻译
    creatorFormat(row, column) {
      return this.selectDictLabel(this.creatorOptions, row.creator);
    },
    // 审核时间字典翻译
    approveTimeFormat(row, column) {
      return this.selectDictLabel(this.approveTimeOptions, row.approveTime);
    },
    // 审核人字典翻译
    approverFormat(row, column) {
      return this.selectDictLabel(this.approverOptions, row.approver);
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
        accountId: null,
        memberId:null,
        subAccountType: 0,
        amount: null,
        status: 0,
        rejectReason: null,
        remark: null,
        createTime: null,
        updateTime: null,
        creator: null,
        approveTime: null,
        approver: null,
        action: null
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
      this.open = true;
      this.title = "添加账户调整申请";
      this.getMemberOptions(0);
      this.form.action = 'create'
      this.memberDisabled=false;
      this.subAccountTypeDisabled=false;
      this.amountDisabled=false;
      this.remarkDisabled=false;
      this.distributorAvailableAmountDisabled=true;
    },
    /** 修改按钮操作 */
    handleUpdate(row) {

      this.reset();
      const id = row.id || this.ids
      const accountId = row.accountId
      getAdjustingUserAmount(id).then((response) => {
        this.form = response.data;
        this.open = true;
        this.title = "修改账户调整申请";
        this.getMemberOptions(this.memberId);
        this.form.action ='update'
        this.memberDisabled=false;
        this.subAccountTypeDisabled=false;
        this.amountDisabled=false;
        this.remarkDisabled=false;
        this.distributorAvailableAmountDisabled=true;
        this.setDistributorAvailableAmount(accountId);
      });
      this.memberDisabled = true;
    },
    /** 提交按钮 */
    submitForm() {


      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateAdjustingUserAmount(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addAdjustingUserAmount(this.form).then(response => {
              this.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 审核按钮 */
    handleAudit(row) {
      this.reset();
      const id = row.id || this.ids

      console.log('row.accountId:'+row.accountId)
      // for(let i=0;i<this.newMemberOptions.length;i++) {
      //   if(this.newMemberOptions[i].code==row.accountId) {
      //     this.form.distributorAvailableAmount = this.newMemberOptions[i].distributorAvailableAmount;
      //     console.log('set distributorAvailableAmount ='+this.form.distributorAvailableAmount)
      //   }
      // }
      const accountId = row.accountId
      getAdjustingUserAmount(id).then((response) => {
        this.form = response.data;
        this.memberDisabled=true;
        this.subAccountTypeDisabled=true;
        this.amountDisabled=true;
        this.remarkDisabled=true;
        this.distributorAvailableAmountDisabled=true;
        this.open = true;
        this.title = "审核";
        this.getMemberOptions(this.memberId);
        this.form.action =  'approve'
        this.setDistributorAvailableAmount(accountId);
      });
    },
    //拒绝
    rejectForm() {
      this.id = this.form.id
      let params = {
        id: this.form.id,
        status: 1,
      }
      updateAdjustingUserAmount(params).then(response => {
        this.msgSuccess("修改成功");
        this.open = false;
        this.getList();
      });

    },
    //批准
    storageForm() {
      this.status =
      this.id = this.form.id
      let params = {
        id: this.form.id,
        status : 2
      }
      const loading = this.$loading({
        lock: true,
        text: 'Loading',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      updateAdjustingUserAmount(params).then(response => {
        loading.close()
        this.msgSuccess('审核成功')
        this.open = false
        this.getList()
      }).catch(() => {
        loading.close()
      })
    },
    /** 删除按钮操作 */
    // handleDelete(row) {
    //   const ids = row.id || this.ids;
    //   this.$confirm('是否确认删除账户调整申请编号为"' + ids + '"的数据项?', "警告", {
    //       confirmButtonText: "确定",
    //       cancelButtonText: "取消",
    //       type: "warning"
    //     }).then(function() {
    //       return delAdjustingUserAmount(ids);
    //     }).then(() => {
    //       this.getList();
    //       this.msgSuccess("删除成功");
    //     })
    // },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有账户调整申请数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportAdjustingUserAmount(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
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
      for(let i=0;i<this.newMemberOptions.length;i++) {
        if(this.newMemberOptions[i].code==memberId) {
          this.form.distributorAvailableAmount = this.newMemberOptions[i].distributorAvailableAmount;
        }
      }
      this.getMemberOptions(0)
    },
    setDistributorAvailableAmount(accountId) {
      var that = this;
      for(let i=0;i<that.newMemberOptions.length;i++) {
        if(that.newMemberOptions[i].code==accountId) {

          console.log("set start")
          that.form.distributorAvailableAmount = that.newMemberOptions[i].distributorAvailableAmount;
          console.log("set end" + that.form.distributorAvailableAmount)
        }
      }
    }
  }
};
</script>

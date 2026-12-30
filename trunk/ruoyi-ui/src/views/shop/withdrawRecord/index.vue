<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="会员名称" prop="userName">
        <el-input
          v-model="queryParams.userName"
          placeholder="请输入会员名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="会员手机号" prop="phone">
        <el-input
          v-model="queryParams.phone"
          placeholder="请输入会员手机号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
<!--      <el-form-item label="提现时间" prop="withdrawTime">-->
<!--        <el-date-picker clearable size="small" style="width: 200px"-->
<!--          v-model="queryParams.withdrawTime"-->
<!--          type="date"-->
<!--          value-format="yyyy-MM-dd"-->
<!--          placeholder="选择提现时间">-->
<!--        </el-date-picker>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="身份证" prop="owerCard">-->
<!--        <el-input-->
<!--          v-model="queryParams.owerCard"-->
<!--          placeholder="请输入身份证"-->
<!--          clearable-->
<!--          size="small"-->
<!--          @keyup.enter.native="handleQuery"-->
<!--        />-->
<!--      </el-form-item>-->
      <el-form-item label="银行卡" prop="bankCard">
        <el-input
          v-model="queryParams.bankCard"
          placeholder="请输入银行卡"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="提现状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择提现状态" clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="提现时间">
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
<!--          v-hasPermi="['shop:withdrawRecord:add']"-->
<!--        >新增</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="success"-->
<!--          icon="el-icon-edit"-->
<!--          size="mini"-->
<!--          :disabled="single"-->
<!--          @click="handleUpdate"-->
<!--          v-hasPermi="['shop:withdrawRecord:edit']"-->
<!--        >修改</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="danger"-->
<!--          icon="el-icon-delete"-->
<!--          size="mini"-->
<!--          :disabled="multiple"-->
<!--          @click="handleDelete"-->
<!--          v-hasPermi="['shop:withdrawRecord:remove']"-->
<!--        >删除</el-button>-->
<!--      </el-col>-->
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['shop:withdrawRecord:export']"
        >导出</el-button>
      </el-col>
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="withdrawRecordList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="ID" align="center" prop="id" v-if="false"/>
      <el-table-column label="会员名称" align="center" prop="userName"  />
      <el-table-column label="会员手机号" align="center" prop="phone"  />
      <el-table-column label="账号名称" align="center" prop="accountName"  />
<!--      <el-table-column label="身份证" align="center" prop="owerCard"  />-->
      <el-table-column label="银行名称" align="center" prop="bankName"/>
      <el-table-column label="银行卡" align="center" prop="bankCard" width="180px" />
      <el-table-column label="流水编号" align="center" prop="serialNo" />
      <el-table-column label="提现金额" align="center" prop="withdrawAmount"  />
      <el-table-column label="转账凭证" align="center" prop="voucherPic" width="80px">
        <template slot-scope="scope">
          <span v-if="scope.row.voucherPic">
            <!-- <img style="width:180px;height:100px;" :src="getFilePath(scope.row.icon)"> -->
            <el-image :src="getFilePath(scope.row.voucherPic)" :preview-src-list="[getFilePath(scope.row.voucherPic)]">
              <div slot="error" class="image-slot">
                <img style="height: 80px;width: 80px" :src="defaultImageUrl">
              </div>
            </el-image>

          </span>

        </template>
      </el-table-column>
      <el-table-column label="提现时间" align="center" prop="withdrawTime" width="180"/>
<!--      <el-table-column label="提现手续费" align="center" prop="withdrawCharge"  />-->
      <el-table-column label="提现状态" align="center" prop="status" :formatter="statusFormat" width="120"/>
<!--      <el-table-column label="到账金额" align="center" prop="arrivalAmount"  />-->
      <el-table-column label="备注" align="center" prop="note"  />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
<!--          <el-button-->
<!--            size="mini"-->
<!--            type="text"-->
<!--            icon="el-icon-edit"-->
<!--            @click="handleUpdate(scope.row)"-->
<!--            v-hasPermi="['shop:withdrawRecord:edit']"-->
<!--          >修改</el-button>-->
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleChangeStatus(scope.row,1)"
            v-hasPermi="['shop:withdrawRecord:edit']"
            v-if="scope.row.status == 0"
          >审核</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleOpenNote(scope.row,3)"
            v-hasPermi="['shop:withdrawRecord:edit']"
            v-if="scope.row.status == 0"
          >拒绝</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleTransfer(scope.row)"
            v-hasPermi="['shop:withdrawRecord:edit']"
            v-if="scope.row.status == 1"
          >确认转账</el-button>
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

    <!-- 添加或修改商城提现对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="提现状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择提现状态">
            <el-option
              v-for="dict in statusOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="parseInt(dict.dictValue)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="提现金额" prop="withdrawAmount">
          <el-input v-model="form.withdrawAmount" placeholder="请输入提现金额" />
        </el-form-item>
        <el-form-item label="提现时间" prop="withdrawTime">
          <el-date-picker clearable size="small" style="width: 200px"
            v-model="form.withdrawTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="选择提现时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="提现手续费" prop="withdrawCharge">
          <el-input v-model="form.withdrawCharge" placeholder="请输入提现手续费" />
        </el-form-item>
        <el-form-item label="身份证" prop="owerCard">
          <el-input v-model="form.owerCard" placeholder="请输入身份证" />
        </el-form-item>
        <el-form-item label="银行卡" prop="bankCard">
          <el-input v-model="form.bankCard" placeholder="请输入银行卡" />
        </el-form-item>
        <el-form-item label="流水编号" prop="serialNo">
          <el-input v-model="form.serialNo" placeholder="请输入流水编号" />
        </el-form-item>
        <el-form-item label="到账金额" prop="arrivalAmount">
          <el-input v-model="form.arrivalAmount" placeholder="请输入到账金额" />
        </el-form-item>
        <el-form-item label="分销商ID" prop="distributorId">
          <el-input v-model="form.distributorId" placeholder="请输入分销商ID" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog title="备注拒绝原因"
               :visible.sync="isOpenNote"
               width="40%" @close="closeDialog">
      <el-form label-width="150px">
        <el-form-item label="操作备注：">
          <el-input v-model="markInfo.note" type="textarea" rows="3" :maxlength="100" @keyup.native="wordNum">
          </el-input>
          <div class="el-upload__tip">最多输入100个字符（{{wordTotal}} / {{wordSurplus}}）</div>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="isOpenNote = false">取 消</el-button>
        <el-button type="primary" @click="handleChange">确 定</el-button>
      </span>
    </el-dialog>
    <el-dialog title="上传凭证" v-loading="loading" :visible.sync="dialogFormVisible"  width="30%">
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
            <el-button type="primary" size="mini" @click="toTransfer">确定</el-button>
          </div>
          <el-button type="primary" slot="reference" >确 定</el-button>
        </el-popover>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listWithdrawRecord, getWithdrawRecord, delWithdrawRecord, addWithdrawRecord, updateWithdrawRecord, exportWithdrawRecord } from "@/api/shop/withdrawRecord";
import defaultIcon from '@/assets/default_images/load_failure.jpg'

export default {
  name: "WithdrawRecordIndex",
  components: {
  },
  data() {
    return {
      // 遮罩层
      loading: true,
      isOpenNote: false,
      markInfo: {},
      wordTotal: 100,
      wordSurplus: 0,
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
      // 商城提现表格数据
      withdrawRecordList: [],
      // 日期范围
      dateRange: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // ID字典
      idOptions: [],
      // 提现状态字典
      statusOptions: [],
      // 提现金额字典
      withdrawAmountOptions: [],
      // 提现时间字典
      withdrawTimeOptions: [],
      // 提现手续费字典
      withdrawChargeOptions: [],
      // 身份证字典
      owerCardOptions: [],
      // 银行卡字典
      bankCardOptions: [],
      // 流水编号字典
      serialNoOptions: [],
      // 到账金额字典
      arrivalAmountOptions: [],
      // 分销商ID字典
      distributorIdOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        status: null,
        withdrawAmount: null,
        withdrawTime: null,
        withdrawCharge: null,
        owerCard: null,
        bankCard: null,
        serialNo: null,
        arrivalAmount: null,
        distributorId: null,
        distributorName: null,
        userName: null,
        phone: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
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
    };
  },
  created() {
    this.getList();
    this.getDicts("shop_withdraw_record_status").then(response => {
      this.statusOptions = response.data;
    });

  },
  methods: {
    wordNum(){
      const length = this.markInfo.note.length;
      this.wordSurplus = 100 - length;
      this.wordTotal = length;
      console.log("HH")
    },
    closeDialog(){
      this.markInfo = {};
    },
    handleOpenNote(row){
      this.markInfo.id = row.id;
      this.markInfo.status = 3;
      this.markInfo.serialNo = row.serialNo;
      this.isOpenNote = true;
    },
    handleChangeStatus(row,status){
      let data = {
        id: row.id,
        status: status
      };
      let formData = new FormData();
      formData.append("id",row.id);
      formData.append("status",status);
      const ids = row.id || this.ids;
      let msg = '';
      if (row.status == 0){
        msg = "待转账";
      }else {
        msg = "已转账";
      }
      this.$confirm("是否确认将流水编号为" + row.serialNo   + '的状态改为' + msg + '?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return updateWithdrawRecord(formData);
      }).then(() => {
        this.getList();
        this.msgSuccess("修改成功");
      })
    },
    handleChange(){
      // let params = {
      //   id: row.id,
      //   status: status
      // };
      // let formData = new FormData();
      // formData.append("id",row.id);
      // formData.append("status",status);
      // const ids = row.id || this.ids;
      // let msg = '';
      // if (status == 0){
      //   msg = "待转账";
      // }else {
      //   msg = "已转账";
      // }
      // this.$confirm("是否确认将流水编号为"    + '的状态改为已拒绝?', "警告", {
      //   confirmButtonText: "确定",
      //   cancelButtonText: "取消",
      //   type: "warning"
      // }).then(function() {
      //   console.log("this.markInfo:" +JSON.stringify(this.markInfo))
      //   updateWithdrawRecord(this.markInfo);
      // }).then(() => {
      //   this.getList();
      //   this.msgSuccess("修改成功");
      // })
      let formData = new FormData();
      formData.append("id",this.markInfo.id);
      formData.append("status",this.markInfo.status);
      formData.append("note",this.markInfo.note)
      updateWithdrawRecord(formData).then(() => {
        this.getList();
        this.msgSuccess("修改成功");
        this.isOpenNote = false;
      });

    },
    /** 查询商城提现列表 */
    getList() {
      this.loading = true;
      listWithdrawRecord(this.addDateRange(this.queryParams,this.dateRange)).then(response => {
        console.log(response.rows)
        this.withdrawRecordList = response.rows;
        for (let i = 0; i < this.withdrawRecordList.length; i++) {
          if (this.withdrawRecordList[i].accountName == null) {
            this.withdrawRecordList[i].accountName = this.withdrawRecordList[i].distributorName
            if("undefined"==this.withdrawRecordList[i].note) {
              this.withdrawRecordList[i].note = ""
            }
          }
        }
        this.total = response.total;
        this.loading = false;
      });
    },
    // ID字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 提现状态字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    // 提现金额字典翻译
    withdrawAmountFormat(row, column) {
      return this.selectDictLabel(this.withdrawAmountOptions, row.withdrawAmount);
    },
    // 提现时间字典翻译
    withdrawTimeFormat(row, column) {
      return this.selectDictLabel(this.withdrawTimeOptions, row.withdrawTime);
    },
    // 提现手续费字典翻译
    withdrawChargeFormat(row, column) {
      return this.selectDictLabel(this.withdrawChargeOptions, row.withdrawCharge);
    },
    // 身份证字典翻译
    owerCardFormat(row, column) {
      return this.selectDictLabel(this.owerCardOptions, row.owerCard);
    },
    // 银行卡字典翻译
    bankCardFormat(row, column) {
      return this.selectDictLabel(this.bankCardOptions, row.bankCard);
    },
    // 流水编号字典翻译
    serialNoFormat(row, column) {
      return this.selectDictLabel(this.serialNoOptions, row.serialNo);
    },
    // 到账金额字典翻译
    arrivalAmountFormat(row, column) {
      return this.selectDictLabel(this.arrivalAmountOptions, row.arrivalAmount);
    },
    // 分销商ID字典翻译
    distributorIdFormat(row, column) {
      return this.selectDictLabel(this.distributorIdOptions, row.distributorId);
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
        status: null,
        withdrawAmount: null,
        withdrawTime: null,
        withdrawCharge: null,
        owerCard: null,
        bankCard: null,
        serialNo: null,
        arrivalAmount: null,
        distributorId: null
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
      this.title = "添加商城提现";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getWithdrawRecord(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改商城提现";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateWithdrawRecord(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addWithdrawRecord(this.form).then(response => {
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
      let title = '';
      if(row.status == 0){
        title = '待转账';
      }else if (row.status == 1){
        title = '已转账';
      }else if (row.status == 2){

      }
      this.$confirm('是否确认删除商城提现编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delWithdrawRecord(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有商城提现数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportWithdrawRecord(queryParams);
        }).then(response => {
          this.download(response.msg);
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
    handleCancel() {
      this.dialogFormVisible = false;
    },
    handleTransfer(row) {
      this.pictureImg = null;
      this.pictureFiles = null;
      this.dialogFormVisible = true;
      this.tip = '是否确认将流水编号为' + row.serialNo   + '的状态改为已转账?'
      this.recordId = row.id;
    },
    toTransfer() {
      if (this.pictureImg == null) {
        this.msgError("凭证图片不能为空");
        return;
      }
      let formData = new FormData();
      formData.append("id",this.recordId);
      formData.append("status",2);
      formData.append("pictureFile", this.pictureFiles);
      updateWithdrawRecord(formData).then(response => {
        this.msgSuccess("转账成功");
        this.dialogFormVisible = false;
        this.visible = false;
        this.getList();
      });
    },
    getFilePath(data){
      return data?process.env.VUE_APP_BASE_API + data:null;
    },
  }
};
</script>

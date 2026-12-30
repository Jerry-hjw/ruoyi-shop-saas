<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="标题" prop="title">
        <el-input
          v-model="queryParams.title"
          placeholder="请输入标题"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="开始时间" prop="beginTime">
        <el-date-picker clearable size="small" style="width: 200px"
          v-model="queryParams.beginTime"
          type="datetime"
          value-format="yyyy-MM-dd HH:mm:ss"
          placeholder="选择开始时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="结束时间" prop="endTime">
        <el-date-picker clearable size="small" style="width: 200px"
          v-model="queryParams.endTime"
          type="datetime"
          value-format="yyyy-MM-dd HH:mm:ss"
          placeholder="选择结束时间">
        </el-date-picker>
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
      <el-form-item label="排序" prop="sort">
        <el-input
          v-model="queryParams.sort"
          placeholder="请输入排序"
          clearable
          size="small"
          type="number"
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
          v-hasPermi="['shop:activity:add']"
        >新增</el-button>
      </el-col>
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="danger"-->
<!--          icon="el-icon-delete"-->
<!--          size="mini"-->
<!--          :disabled="multiple"-->
<!--          @click="handleDelete"-->
<!--          v-hasPermi="['shop:activity:remove']"-->
<!--        >删除</el-button>-->
<!--      </el-col>-->
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="seckillActivityList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="编号" align="center" prop="id"/>
      <el-table-column label="标题" align="center" prop="title"  />
      <el-table-column label="开始时间" align="center" prop="beginTime" width="180"/>
      <el-table-column label="结束时间" align="center" prop="endTime" width="180"/>

      <el-table-column label="LOGO" align="center" prop="logo" >
        <template slot-scope="scope">
          <span>
           <el-image :src=getFilePath(scope.row.logo) :fit="fit">
              <div slot="error" class="image-slot">
              <img style="width: 100px" :src="defaultImageUrl">
              </div>
            </el-image>
          </span>
        </template>
      </el-table-column>

      <el-table-column label="H5活动大图" align="center" prop="bigPic" >
        <template slot-scope="scope">
          <span>
          <el-image :src=getFilePath(scope.row.bigPic) :fit="fit">
              <div slot="error" class="image-slot">
              <img style="width: 100px" :src="defaultImageUrl">
              </div>
            </el-image>
          </span>
        </template>
      </el-table-column>

      <el-table-column label="PC活动大图" align="center" prop="bigPic" >
        <template slot-scope="scope">
          <span>
          <el-image :src=getFilePath(scope.row.pcBigPic) :fit="fit">
              <div slot="error" class="image-slot">
              <img style="width: 100px" :src="defaultImageUrl">
              </div>
            </el-image>
          </span>
        </template>
      </el-table-column>

      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat"/>
      <el-table-column label="审核状态" align="center" prop="auditStatus" :formatter="auditStatusFormat"/>
      <el-table-column label="排序" align="center" prop="sort" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="200px">
        <template slot-scope="scope">
          <el-button
            v-if="scope.row.status != endStatus && scope.row.status != begun && scope.row.auditStatus == 0"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['shop:activity:edit']"
          >修改</el-button>
          <el-button
            v-if="scope.row.auditStatus != 1"
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['shop:activity:remove']"
          >删除</el-button>
          <el-button
          v-if="scope.row.status === stopped"
          size="mini"
          type="text"
          icon="el-icon-check"
          @click="handleChangeStatus(scope.row, begun)"
          >继续</el-button>
          <el-button
            v-if="scope.row.status === begun"
            size="mini"
            type="text"
            icon="el-icon-close"
            @click="handleChangeStatus(scope.row, stopped)"
          >暂停</el-button>
          <el-button
            v-if="(scope.row.status === begun || scope.row.status === stopped || scope.row.status === '0') && scope.row.auditStatus == 1"
            size="mini"
            type="text"
            icon="el-icon-close"
            @click="handleChangeOffStatus(scope.row, offShelf)"
          >下架</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit-outline"
            @click="toActivityProduct(scope.row)"
          >商品列表</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-hasPermi="['shop:activity:approve']"
            @click="handleOpen(scope.row)"
            v-if="scope.row.auditStatus == 0"
          >审核</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-copy-document"
            v-hasPermi="['shop:activity:copy']"
            @click="handleCopy(scope.row)"
          >复制活动</el-button>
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

    <!-- 添加或修改seckillActivity对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" :disabled="form.auditStatus != 0"/>
        </el-form-item>
        <el-form-item label="开始时间" prop="beginTime">
          <el-date-picker clearable size="small" style="width: 200px"
            v-model="form.beginTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="选择开始时间" :disabled="form.auditStatus != 0">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker clearable size="small" style="width: 200px"
            v-model="form.endTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="选择结束时间" :disabled="form.auditStatus != 0"
            default-time="23:59:59"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="LOGO" prop="logo">
          <el-upload  action="#"
                      :show-file-list="false"
                      :before-upload="beforeUploadLogoImg"
                      :http-request="requestUploadLogoImg" :disabled="form.auditStatus != 0">
            <img v-if="logoImg" :src="logoImg" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
            <div slot="tip" class="el-upload__tip">建议尺寸 336 x 200</div>
          </el-upload>
        </el-form-item>
        <el-form-item label="H5活动大图" prop="bigPic">
          <el-upload  action="#"
                      :show-file-list="false"
                      :before-upload="beforeUploadBigPicImg"
                      :http-request="requestUploadBigPicImg" :disabled="form.auditStatus != 0">
            <img v-if="bigPicImg" :src="bigPicImg" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
            <div slot="tip" class="el-upload__tip">建议尺寸 700 x 400</div>
          </el-upload>
        </el-form-item>
        <el-form-item label="PC活动大图" prop="pcBigPic">
          <el-upload  action="#"
                      :show-file-list="false"
                      :before-upload="beforeUploadBigPicImgPc"
                      :http-request="requestUploadBigPicImgPc" :disabled="form.auditStatus != 0">
            <img v-if="pcBigPicImg" :src="pcBigPicImg" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
            <div slot="tip" class="el-upload__tip">建议尺寸 1920 x 350</div>
          </el-upload>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" placeholder="请输入排序" :min="0" :max="10000" controls-position="right" :disabled="form.auditStatus != 0"/>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick :disabled="form.auditStatus != 0">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog title="审核" :visible.sync="openAudit" width="400px" append-to-body>
      <!--      <el-form ref="form" :model="form" :rules="rules" label-width="80px">-->
      <!--        <el-form-item label="商品名称" prop="name">-->
      <!--          <el-input v-model="form.seckillTimeId" placeholder="请输入限时购ID" />-->
      <!--        </el-form-item>-->
      <!--        <el-form-item label="默认价格ID " prop="showPriceSkuId">-->
      <!--          <el-input v-model="form.showPriceSkuId" placeholder="请输入默认价格ID " />-->
      <!--        </el-form-item>-->
      <!--      </el-form>-->
      <div style="transform: translate(23%, 23%)">
        <el-button type="primary" @click="submitFormAudit(1)" v-preventReClick>审核通过</el-button>
        <el-button @click="submitFormAudit(2)">审核不通过</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  listActivity,
  getActivity,
  delActivity,
  addActivity,
  updateActivity,
  exportActivity,
  changeStatus,
  auditActivity,
  updateActivityOffShelf,
  copyActivity
} from '@/api/shop/activity'
import { getSysConfigByConfigKey } from '@/api/system/config'
import defaultIcon from '@/assets/default_images/load_failure.jpg'
import { compressPicture } from '@/components/Compress/CompressPicture'

export default {
  name: "activity",
  data() {
    const endTimeVal = (rule,value,callback) => {
      if (value == null || value == undefined || value == ''){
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
      if (value == null || value == undefined || value == ''){
        callback(new Error("开始时间不能为空"));
      }else {
        const endTime = this.form.endTime.replace(new RegExp("-","g"),"").replace(new RegExp(" ","g"),"").replace(new RegExp(":","g"),"");
        const beginTime = value.replace(new RegExp("-","g"),"").replace(new RegExp(" ","g"),"").replace(new RegExp(":","g"),"");
        if (parseInt(beginTime) > parseInt(endTime)){
          callback(new Error("结束时间不能小于开始时间"));
        }
      }
      callback();
    };
    return {
      auditStatusOptions: [
        {dictValue: 0,dictLabel: '未审核'},
        {dictValue: 1,dictLabel: '审核通过'},
        {dictValue: 2,dictLabel: '审核不通过'}
      ],
      defaultImageUrl: defaultIcon,
      fileMaxSize: '2',
      //未开始
      notStart: '0',
      auditForm: {},
      //已开始
      begun: '1',
      // 已暫停
      stopped: '2',
      // 已结束
      endStatus: '3',
      offShelf: '3',

      compressRadio: Number,

      logoImg: undefined,
      bigPicImg: undefined,
      pcBigPicImg: undefined,

      logoFiles:null,
      bigPicFiles:null,
      pcBigPicFiles: null,

      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      titles: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      openAudit: false,
      // seckillActivity表格数据
      seckillActivityList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // ID字典
      idOptions: [],
      // 標題字典
      titleOptions: [],
      // 開始時間字典
      beginTimeOptions: [],
      // 結束時間字典
      endTimeOptions: [],
      // LOGO字典
      logoOptions: [],
      // 活動大圖字典
      bigPicOptions: [],
      // 狀態字典
      statusOptions: [],
      // 排序字典
      sortOptions: [],
      // 創建時間字典
      createTimeOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        title: null,
        beginTime: null,
        endTime: null,
        logo: null,
        bigPic: null,
        status: null,
        sort: null,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        title: [
          { required: true, message: '标题不能为空', trigger: 'blur'},
          { max: 25, message: '标题不能超过25个字符', trigger: 'blur'}
        ],
        beginTime: [
          { required: true, trigger: 'blur',validator:beginTimeVal}
        ],
        endTime: [
          { required: true, trigger: 'blur',validator:endTimeVal}
        ],
        logo: [
          { required: true, trigger: 'blur'}
        ],
        bigPic: [
          { required: true, trigger: 'blur'}
        ],
        pcBigPic: [
          { required: true, trigger: 'blur'}
        ],
        sort: [
          { required: true, trigger: 'blur', message: '排序不能为空'}
        ]
      },
      fit: 'cover',
    };
  },
  created() {
    // this.getList();
    // this.getDicts("activity_status").then(response => {
    //   this.statusOptions = response.data;
    //     this.route
    // });
    // this.getFileMaxSize({"configType":"file.config","configKey":"file.max.size"});
  },

  activated() {
    if (!this.$route.meta.isUseCache) {
      this.getList();
      this.getDicts("activity_status").then(response => {
        this.statusOptions = response.data;
        this.route
      });
      this.getFileMaxSize({"configType":"file.config","configKey":"file.max.size"});
      getSysConfigByConfigKey({ 'configType': 'file.config', 'configKey': 'file.compress.radio' }).then(response => {
        this.compressRadio = Number(response.msg)
      })
      this.resetQuery();
    }
  },
  beforeRouteLeave(to, from, next) {
    console.log("form:" + from.name)
    if (from.name === 'Activity') {
      from.meta.isUseCache = false;
    }
    next();
  },
  methods: {
    submitFormAudit(auditStatus) {
      this.auditForm.auditStatus = auditStatus;
      let formData = new FormData();
      formData.append("id",this.auditForm.id);
      formData.append("auditStatus",auditStatus);
      if(auditStatus == 2){
        formData.append("status",3);
      }
      auditActivity(formData).then(response => {
        this.msgSuccess("修改成功");
        this.openAudit = false;
        this.getList();
      })
    },
    handleOpen(row){
      // this.openAudit = true;
      // getActivity(row.id).then(response => {
      //   this.auditForm = response.data;
      // })
      const ids = row.id || this.ids;
      const titles = row.title || this.titles;
      this.$confirm('正在审核精选活动标题为"' + titles + '"的数据项?', "审核", {
        distinguishCancelAndClose: true,
        confirmButtonText: "审核通过",
        cancelButtonText: "审核不通过",
        type: "warning"
      }).then(()=>{
        let formData = new FormData();
        formData.append("id",row.id);
        formData.append("auditStatus",1);
        auditActivity(formData).then(response => {
          if(response.code == 200){
            this.$message({
              message: '审核成功',
              type: 'success',
              duration: 1000
            });
            this.getList();
          }else{
            this.$message({
              message: response.msg,
              type: 'success',
              duration: 1000
            });
            this.getList();
          }
        })
      }).catch((action) => {
        if (action === 'cancel'){
          let formData = new FormData();
          formData.append("id",row.id);
          formData.append("auditStatus",2);
          auditActivity(formData).then(response => {
            if(response.code == 200){
              this.$message({
                message: '审核成功',
                type: 'success',
                duration: 1000
              });
              this.getList();
            }else{
              this.$message({
                message: response.msg,
                type: 'success',
                duration: 1000
              });
              this.getList();
            }
          })
        }
      })
    },
    auditStatusFormat(row,column) {
      return this.selectDictLabel(this.auditStatusOptions,row.auditStatus);
    },
    getFileMaxSize(query){
      getSysConfigByConfigKey(query).then(response => {
          if(response.msg != ""){
            this.fileMaxSize = response.msg
          }
        }
      );
    },
    toActivityProduct(row){
      const id = row.id;
      this.$router.push({
        path: `/activity/activityProduct/${id}`
      })
    },
    handleChangeStatus(row,status){
      let params = {
        id: row.id,
        status: status
      };
      let formData = new FormData();
      formData.append("id",row.id);
      formData.append("status",status);
      let statusMsg;
      if (status === this.begun) {
        statusMsg = "已开始"
      } else {
        statusMsg = "已暂停"
      }
      const ids = row.id || this.ids;
      this.$confirm("是否确认将精选活动编号为" + ids + "的状态改为:" + statusMsg + '?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(()=>{
        return updateActivity(formData);
      }).then(() => {
        this.getList();
        this.msgSuccess("修改成功");
      })
    },
    handleChangeOffStatus(row,status){
      let params = {
        id: row.id,
        status: status
      };
      let formData = new FormData();
      formData.append("id",row.id);
      formData.append("status",status);
      let statusMsg;
      if (status === this.offShelf) {
        statusMsg = "已下架"
      } else {
        statusMsg = "已暂停"
      }
      const ids = row.id || this.ids;
      this.$confirm("是否确认将精选活动编号为" + ids + "的状态改为:" + statusMsg + '?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(()=>{
        return updateActivityOffShelf(formData).then(response => {
          if(response.code == 200){
            this.$message({
              message: '下架成功',
              type: 'success',
              duration: 1000
            });
            this.getList();
          }else{
            this.$message({
              message: response.msg,
              type: 'success',
              duration: 1000
            });
            this.getList();
          }
        })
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
    beforeUploadLogoImg(file) {
      this.openLoading();
      const fileMaxSize = this.fileMaxSize;
      if (file.type != "image/jpeg" && file.type != "image/jpg" && file.type != "image/png") {
        this.msgError('文件上传错误，请上传图片类型为,如：JPG，PNG后缀的文件。');
      }else if(file.size > fileMaxSize * 1024 * 1024){
        this.msgError('上传图片不能大于'+fileMaxSize.toString() + "M");
      } else {
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = () => {
          this.logoImg = reader.result;
        };
      }
      this.loadingImg.close();
    },
    async requestUploadLogoImg(file) {
      this.logoFiles = await compressPicture(file.file, 'blob', this.compressRadio);
    },
    beforeUploadBigPicImg(file) {
      this.openLoading();
      const fileMaxSize = this.fileMaxSize;
      if (file.type != "image/jpeg" && file.type != "image/jpg" && file.type != "image/png") {
        this.msgError('文件上传错误，请上传图片类型为,如：JPG，PNG后缀的文件。');
      }else if(file.size > fileMaxSize * 1024 * 1024){
        this.msgError('上传图片不能大于'+fileMaxSize.toString() + "M");
      } else {
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = () => {
          this.bigPicImg = reader.result;
        };
      }
      this.loadingImg.close();
    },
    beforeUploadBigPicImgPc(file) {
      this.openLoading();
      const fileMaxSize = this.fileMaxSize;
      if (file.type != "image/jpeg" && file.type != "image/jpg" && file.type != "image/png") {
        this.msgError('文件上传错误，请上传图片类型为,如：JPG，PNG后缀的文件。');
      }else if(file.size > fileMaxSize * 1024 * 1024){
        this.msgError('上传图片不能大于'+fileMaxSize.toString() + "M");
      } else {
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = () => {
          this.pcBigPicImg = reader.result;
        };
      }
      this.loadingImg.close();
    },
    async requestUploadBigPicImg(file) {
      this.bigPicFiles = await compressPicture(file.file, 'blob', this.compressRadio);
    },
    async requestUploadBigPicImgPc(file) {
      this.pcBigPicFiles = await compressPicture(file.file, 'blob', this.compressRadio);
    },
    /** 查询seckillActivity列表 */
    getList() {
      this.loading = true;
      listActivity(this.queryParams).then(response => {
        this.seckillActivityList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // ID字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 標題字典翻译
    titleFormat(row, column) {
      return this.selectDictLabel(this.titleOptions, row.title);
    },
    // 開始時間字典翻译
    beginTimeFormat(row, column) {
      return this.selectDictLabel(this.beginTimeOptions, row.beginTime);
    },
    // 結束時間字典翻译
    endTimeFormat(row, column) {
      return this.selectDictLabel(this.endTimeOptions, row.endTime);
    },
    // LOGO字典翻译
    logoFormat(row, column) {
      return this.selectDictLabel(this.logoOptions, row.logo);
    },
    // 活動大圖字典翻译
    bigPicFormat(row, column) {
      return this.selectDictLabel(this.bigPicOptions, row.bigPic);
    },
    // 狀態字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    // 排序字典翻译
    sortFormat(row, column) {
      return this.selectDictLabel(this.sortOptions, row.sort);
    },
    // 創建時間字典翻译
    createTimeFormat(row, column) {
      return this.selectDictLabel(this.createTimeOptions, row.createTime);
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
        title: null,
        beginTime: null,
        endTime: null,
        logo: null,
        bigPic: null,
        status: "0",
        sort: null,
        createTime: null,
        auditStatus: 0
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
      this.titles = selection.map(item => item.title)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.logoImg = undefined;
      this.bigPicImg = undefined;
      this.pcBigPicImg = undefined;
      this.pcBigPicFiles = null;
      this.bigPicFiles = null;
      this.logoFiles = null;
      this.open = true;
      this.title = "添加精选活动";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      this.bigPicFiles = null;
      this.logoFiles = null;
      const id = row.id || this.ids
      getActivity(id).then(response => {
        this.form = response.data;
        this.logoImg = this.getFilePath(this.form.logo);
        this.bigPicImg = this.getFilePath(this.form.bigPic);
        this.pcBigPicImg = this.getFilePath(this.form.pcBigPic);
        this.open = true;
        this.title = "修改精选活动";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.rules.pcBigPic[0].required = false
      this.rules.bigPic[0].required = false
      this.rules.logo[0].required = false
      this.$refs['form'].validate(valid => {
        let formData = new FormData()
        formData.append('title', this.form.title)
        formData.append('beginTime', this.form.beginTime)
        formData.append('endTime', this.form.endTime)
        formData.append('sort', this.form.sort)
        formData.append('logoFiles', this.logoFiles)
        formData.append('bigPicFiles', this.bigPicFiles)
        formData.append('pcBigPicFiles', this.pcBigPicFiles)
        if (valid) {
          if (this.form.id != null) {
            formData.append('id', this.form.id)
            updateActivity(formData).then(response => {
              this.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            if (this.logoFiles == null) {
              this.msgError('LOGO不能为空')
              this.rules.pcBigPic[0].required = true
              this.rules.bigPic[0].required = true
              this.rules.logo[0].required = true
              return false
            }
            if (this.bigPicFiles == null) {
              this.msgError('专区大图不能为空')
              this.rules.pcBigPic[0].required = true
              this.rules.bigPic[0].required = true
              this.rules.logo[0].required = true
              return false
            }
            if (this.pcBigPicFiles == null) {
              this.msgError('PC图片不能为空')
              this.rules.pcBigPic[0].required = true
              this.rules.bigPic[0].required = true
              this.rules.logo[0].required = true
              return false
            }
            addActivity(formData).then(response => {
              this.msgSuccess('新增成功')
              this.open = false
              this.getList()
            })
          }
        }
      })
      this.rules.pcBigPic[0].required = true
      this.rules.bigPic[0].required = true
      this.rules.logo[0].required = true
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      const titles = row.title || this.titles;
      this.$confirm('是否确认删除精选活动标题为"' + titles + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(()=>{
          return delActivity(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有精选活动数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(()=>{
          return exportActivity(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    },
    getSysConfigByConfigKeyByCodeImage(){
      const query = {"configType":"default_image_config","configKey":"global.variable.image.config"};
      getSysConfigByConfigKey(query).then(response => {
          console.log("response:",response)
          if(response.msg != ""){
            this.defaultImageUrl = response.msg
          }
        }
      );
    },
    handleCopy(row) {
      this.$confirm('确定复制该精选活动?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        copyActivity(row.id).then(response => {
          this.getList();
          this.msgSuccess("复制成功");
        })
      })
    }
  }
};
</script>

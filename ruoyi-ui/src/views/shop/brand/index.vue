<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="品牌名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入品牌名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="首字母" prop="firstLetter">
        <el-input
          v-model="queryParams.firstLetter"
          placeholder="请输入首字母"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <!--      <el-form-item label="LOGO" prop="logo">-->
      <!--        <el-input-->
      <!--          v-model="queryParams.logo"-->
      <!--          placeholder="请输入LOGO"-->
      <!--          clearable-->
      <!--          size="small"-->
      <!--          @keyup.enter.native="handleQuery"-->
      <!--        />-->
      <!--      </el-form-item>-->
      <!--      <el-form-item label="專區大圖" prop="bigPic">-->
      <!--        <el-input-->
      <!--          v-model="queryParams.bigPic"-->
      <!--          placeholder="请输入專區大圖"-->
      <!--          clearable-->
      <!--          size="small"-->
      <!--          @keyup.enter.native="handleQuery"-->
      <!--        />-->
      <!--      </el-form-item>-->
      <el-form-item label="排序" prop="sort">
        <el-input
          v-model="queryParams.sort"
          placeholder="请输入排序"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="展示" prop="showStatus">
        <el-select v-model="queryParams.showStatus" placeholder="请选择展示" filterable clearable size="small">
          <el-option
            v-for="dict in showStatusOptions"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
<!--      <el-form-item label="制造商" prop="factoryStatus">-->
<!--        <el-select v-model="queryParams.factoryStatus" placeholder="请选择制造商" filterable clearable size="small">-->
<!--          <el-option-->
<!--            v-for="dict in factoryStatusOptions"-->
<!--            :key="dict.value"-->
<!--            :label="dict.label"-->
<!--            :value="dict.value"-->
<!--          />-->
<!--        </el-select>-->
<!--      </el-form-item>-->

      <!--      <el-form-item label="數量" prop="productCount">-->
      <!--        <el-input-->
      <!--          v-model="queryParams.productCount"-->
      <!--          placeholder="请输入數量"-->
      <!--          clearable-->
      <!--          size="small"-->
      <!--          @keyup.enter.native="handleQuery"-->
      <!--        />-->
      <!--      </el-form-item>-->
      <!--      <el-form-item label="評價數" prop="productCommentCount">-->
      <!--        <el-input-->
      <!--          v-model="queryParams.productCommentCount"-->
      <!--          placeholder="请输入評價數"-->
      <!--          clearable-->
      <!--          size="small"-->
      <!--          @keyup.enter.native="handleQuery"-->
      <!--        />-->
      <!--      </el-form-item>-->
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
          v-hasPermi="['shop:brand:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['shop:brand:edit']"
        >修改</el-button>
      </el-col>
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="danger"-->
<!--          icon="el-icon-delete"-->
<!--          size="mini"-->
<!--          :disabled="multiple"-->
<!--          @click="handleDelete"-->
<!--          v-hasPermi="['shop:brand:remove']"-->
<!--        >删除</el-button>-->
<!--      </el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="brandList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="ID" align="center" prop="id" v-if="false"/>
      <el-table-column label="首字母" align="center" prop="firstLetter"  />
      <el-table-column label="品牌名称" align="center" prop="name"  />
      <el-table-column label="LOGO" align="center" prop="logo"  class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <span>
            <el-image :src=getFilePath(scope.row.logo) style="width:100%;height:100px;">
              <div slot="error" class="image-slot">
              <img style="height:100px;" :src="defaultImageUrl">
              </div>
            </el-image>
          </span>
        </template>
      </el-table-column>
      <el-table-column label="H5专区大图" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <span>
            <el-image :src=getFilePath(scope.row.bigPic) style="width:100%;height:100px;">
              <div slot="error" class="image-slot">
              <img style=";height:100px;" :src="defaultImageUrl">
              </div>
            </el-image>
          </span>
        </template>
      </el-table-column>
      <el-table-column label="PC专区大图" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <span>
            <el-image :src=getFilePath(scope.row.pcBigPic) style="width:100%;height:100px;">
              <div slot="error" class="image-slot">
              <img style=";height:100px;" :src="defaultImageUrl">
              </div>
            </el-image>
          </span>
        </template>
      </el-table-column>
      <el-table-column label="展示" align="center" prop="showStatus" >
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.showStatus"
            active-value="1"
            inactive-value="0"
            @change="handleShowChange(scope.row)"
          ></el-switch>
        </template>
      </el-table-column>
<!--      <el-table-column label="制造商" align="center" prop="factoryStatus">-->
<!--        <template slot-scope="scope">-->
<!--          <el-switch-->
<!--            v-model="scope.row.factoryStatus"-->
<!--            active-value="1"-->
<!--            inactive-value="0"-->
<!--            @change="handleFactoryChange(scope.row)"-->
<!--          ></el-switch>-->
<!--        </template>-->
<!--      </el-table-column>-->
      <el-table-column label="排序" align="center" prop="sort" sortable/>
<!--      <el-table-column label="简介" align="center" prop="brandStory" :show-overflow-tooltip="true" width="200px"/>-->
      <el-table-column label="数量" align="center" prop="productCount"  />
<!--      <el-table-column label="评价数" align="center" prop="productCommentCount"  />-->
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['shop:brand:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['shop:brand:remove']"
          >删除</el-button>
<!--          <el-button-->
<!--            size="mini"-->
<!--            type="text"-->
<!--            @click="handleViewOrder(scope.$index,scope.row)"-->
<!--            v-hasPermi="['shop:brand:remove']"-->
<!--          >查看详情</el-button>-->
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleViewOrder(scope.$index,scope.row)"
            v-hasPermi="['shop:brand:list']"
          >详细</el-button>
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

    <br>
    <br>
    <br>

    <!-- 添加或修改商城產品品牌对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="品牌名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入品牌名称" />
        </el-form-item>
        <el-form-item label="首字母" prop="firstLetter">
          <el-input v-model="form.firstLetter" placeholder="请输入首字母" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number :min="0" v-model="form.sort" placeholder="请输入排序" :max="10000"/>
        </el-form-item>
        <el-form-item label="简介" prop="brandStory">
          <editor v-model="form.brandStory" placeholder="请输入简介" />
        </el-form-item>
        <el-form-item label="LOGO" style="margin-top: 100px" prop="logo">
          <el-upload  action="#"
                      :show-file-list="false"
                      :before-upload="beforeUpload"
                      :http-request="requestUpload">
            <img v-if="logoImg" :src="logoImg" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
            <div slot="tip" class="el-upload__tip">建议尺寸 200 x 200</div>
          </el-upload>
        </el-form-item>
        <el-form-item label="H5专区大图" prop="bigPic">
          <el-upload  action="#"
                      :show-file-list="false"
                      :before-upload="beforeUpload1"
                      :http-request="requestUpload1">
            <img v-if="bigPicImg" :src="bigPicImg" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
            <div slot="tip" class="el-upload__tip">建议尺寸 750 x 360</div>
          </el-upload>
        </el-form-item>
        <el-form-item label="PC专区大图" prop="pcBigPic">
          <el-upload  action="#"
                      :show-file-list="false"
                      :before-upload="beforeUploadPc"
                      :http-request="requestUploadPc">
            <img v-if="pcBigPicImg" :src="pcBigPicImg" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
            <div slot="tip" class="el-upload__tip">建议尺寸 1920 x 350</div>
          </el-upload>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listBrand, getBrand, delBrand, addBrand, updateBrand, exportBrand } from '@/api/shop/brand'
import Editor from '@/components/Editor'
import { getSysConfigByConfigKey } from '@/api/system/config'
import defaultIcon from '@/assets/default_images/load_failure.jpg'
import { compressPicture } from '@/components/Compress/CompressPicture'

  const showStatusOption = [
    {
      label: '是',
      value: 1
    },
    {
      label: '否',
      value: 0
    }
  ];

  const factoryStatusOption = [
    {
      label: '是',
      value: 1
    },
    {
      label: '否',
      value: 0
    }
  ];

  export default {
    name: "Brand",
    components: {
      Editor
    },
    data() {
      return {
        compressRadio: Number,
        defaultImageUrl: defaultIcon,
        logoFiles: null,
        bigPicFiles: null,
        pcBigPicFiles: null,
        logoImg: undefined,
        bigPicImg: undefined,
        pcBigPicImg: undefined,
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
        // 商城產品品牌表格数据
        brandList: [],
        // 弹出层标题
        title: "",
        // 是否显示弹出层
        open: false,
        // ID字典
        idOptions: [],
        // 首字母字典
        firstLetterOptions: [],
        // LOGO字典
        logoOptions: [],
        // 專區大圖字典
        bigPicOptions: [],
        // 故事字典
        brandStoryOptions: [],
        // 排序字典
        sortOptions: [],
        // 顯示字典
        showStatusOptions:Object.assign({}, showStatusOption),
        // 製造商字典
        factoryStatusOptions:Object.assign({}, factoryStatusOption),
        // 創建時間字典
        createTimeOptions: [],
        handleSelection:[],
        // 更新時間字典
        updateTimeOptions: [],
        // 名字字典
        nameOptions: [],
        // 數量字典
        productCountOptions: [],
        // 評價數字典
        productCommentCountOptions: [],
        files: null,
        files1: null,
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          firstLetter: null,
          logo: null,
          bigPic: null,
          brandStory: null,
          sort: null,
          showStatus: null,
          factoryStatus: null,
          name: null,
          productCount: null,
          productCommentCount: null
        },
        options: {
          img: '', //裁剪图片的地址
        },
        options1: {
          img: '',
        },
        // 表单参数
        form: {},
        // 表单校验
        rules: {
          name: [
            { required: true, message: '请输入品牌名称', trigger: 'blur' },
            { min: 1, max: 25, message: '最大长度为25个字符', trigger: 'blur' }
          ],
          firstLetter:[
            { required: true, message: '请输入首字母', trigger: 'blur' },
            {  max: 1, message: '最大长度为1个字符', trigger: 'blur' }
          ],
          sort:[
            { required: true, message: '请输入排序', trigger: 'blur' },
          ],
          logo:[
            { required: true }
          ],
          bigPic:[
            { required: true }
          ],
          pcBigPic:[
            { required: true }
          ]
        }
      };
    },
    activated() {
      if (!this.$route.meta.isUseCache) {
        this.getList()
        this.getSysConfigByConfigKey({ 'configType': 'file.config', 'configKey': 'file.max.size' })
        getSysConfigByConfigKey({ 'configType': 'file.config', 'configKey': 'file.compress.radio' }).then(response => {
          this.compressRadio = Number(response.msg)
        })
        this.resetQuery()
      }
    },
    beforeRouteLeave(to, from, next) {
      console.log("form:" + from.name);
      if (from.name === 'Brand') {
        from.meta.isUseCache = false;
      }
      next();
    },
    created() {
    },
    methods: {
      handleShowChange(row){
        this.$confirm('是否要修改展示状态?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          let formData = new FormData();
          formData.append("id",row.id);
          formData.append("showStatus",row.showStatus);
          updateBrand(formData).then(response=>{
            this.getList();
            // this.$message({
            //   type: 'success',
            //   message: '修改成功!'
            // });
          });
        }).catch(() => {
          // this.$message({
          //   type: 'success',
          //   message: '已取消操作!'
          // });
          this.getList();
        });
      },
      handleViewOrder(index, row){
        console.log(row)
        const id = row.id;
        this.$router.push({
          path:`/shop/brand/details/${id}`
        })
      },
      handleFactoryChange(row){
        this.$confirm('是否要修改制造商状态?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          let formData = new FormData();
          formData.append("id",row.id);
          formData.append("factoryStatus",row.factoryStatus);
          updateBrand(formData).then(response=>{
            this.getList();
            // this.$message({
            //   type: 'success',
            //   message: '修改成功!'
            // });
          });
        }).catch(() => {
          // this.$message({
          //   type: 'success',
          //   message: '已取消操作!'
          // });
          this.getList();
        });
      },

      getFilePath(data){
        return data?process.env.VUE_APP_BASE_API + data:null;
      },
      /** 查询商城產品品牌列表 */
      getList() {
        this.loading = true;
        listBrand(this.queryParams).then(response => {
          this.brandList = response.rows;
          this.total = response.total;
          this.loading = false;
        });
      },
      beforeUploadPc(file) {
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
            this.pcBigPicImg = reader.result;
          };
        }
        this.loadingImg.close();
      },
      beforeUpload(file) {
        this.openLoading();
        var fileMaxSize = parseFloat(this.fileMaxSize);
        console.log(this.fileMaxSize)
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
            this.logoImg = reader.result;
          };
        }
        this.loadingImg.close();
      },
      // 上传预处理
      beforeUpload1(file) {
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
            this.bigPicImg = reader.result;
          };
        }
        this.loadingImg.close();
      },
      // 覆盖默认的上传行为
      async requestUpload(file) {
        this.logoFiles = await compressPicture(file.file, 'blob', this.compressRadio)
      },
      async requestUpload1(file) {
        this.bigPicFiles = await compressPicture(file.file, 'blob', this.compressRadio)
      },
      async requestUploadPc(file) {
        this.pcBigPicFiles = await compressPicture(file.file, 'blob', this.compressRadio)
      },
      // ID字典翻译
      idFormat(row, column) {
        return this.selectDictLabel(this.idOptions, row.id);
      },
      // 首字母字典翻译
      firstLetterFormat(row, column) {
        return this.selectDictLabel(this.firstLetterOptions, row.firstLetter);
      },
      // LOGO字典翻译
      logoFormat(row, column) {
        return this.selectDictLabel(this.logoOptions, row.logo);
      },
      // 專區大圖字典翻译
      bigPicFormat(row, column) {
        return this.selectDictLabel(this.bigPicOptions, row.bigPic);
      },
      // 故事字典翻译
      brandStoryFormat(row, column) {
        return this.selectDictLabel(this.brandStoryOptions, row.brandStory);
      },
      // 排序字典翻译
      sortFormat(row, column) {
        return this.selectDictLabel(this.sortOptions, row.sort);
      },
      // 顯示字典翻译
      // showStatusFormat(row, column) {
      //   return this.selectDictLabel(this.showStatusOptions, row.showStatus);
      // },
      // 製造商字典翻译
      // factoryStatusFormat(row, column) {
      //   return this.selectDictLabel(this.factoryStatusOptions, row.factoryStatus);
      // },
      // 創建時間字典翻译
      createTimeFormat(row, column) {
        return this.selectDictLabel(this.createTimeOptions, row.createTime);
      },
      // 更新時間字典翻译
      updateTimeFormat(row, column) {
        return this.selectDictLabel(this.updateTimeOptions, row.updateTime);
      },
      // 名字字典翻译
      nameFormat(row, column) {
        return this.selectDictLabel(this.nameOptions, row.name);
      },
      // 數量字典翻译
      productCountFormat(row, column) {
        return this.selectDictLabel(this.productCountOptions, row.productCount);
      },
      // 評價數字典翻译
      productCommentCountFormat(row, column) {
        return this.selectDictLabel(this.productCommentCountOptions, row.productCommentCount);
      },
      openLoading() {
        this.loadingImg = this.$loading({
          lock: true,
          text: '拼命读取中',
          spinner: "el-icon-loading",
          background: "rgba(0, 0, 0, 0.7)"
        });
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
          firstLetter: null,
          logo: null,
          bigPic: null,
          pcBigPic: null,
          brandStory: null,
          sort: null,
          showStatus: 0,
          factoryStatus: 0,
          createTime: null,
          updateTime: null,
          name: null,
          productCount: null,
          productCommentCount: null,
          filePaths: undefined,
          filePaths1:undefined,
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
        this.handleSelection = selection;
        this.ids = selection.map(item => item.id)
        this.single = selection.length!==1
        this.multiple = !selection.length
      },
      /** 新增按钮操作 */
      handleAdd() {
        this.reset()
        this.logoImg = undefined
        this.bigPicImg = undefined
        this.pcBigPicImg = undefined
        this.logoFiles = null
        this.bigPicFiles = null
        this.pcBigPicFiles = null
        this.open = true
        this.title = '添加商城产品品牌'
      },
      /** 修改按钮操作 */
      handleUpdate(row) {
        this.reset()
        this.logoImg = undefined
        this.bigPicImg = undefined
        this.logoFiles = undefined
        this.bigPicFiles = undefined
        this.pcBigPicFiles = undefined
        const id = row.id || this.ids
        getBrand(id).then(response => {
          this.form = response.data
          if (this.form.brandStory == 'null') {
            this.form.brandStory = ''
          }
          this.logoImg = this.getFilePath(this.form.logo)
          this.bigPicImg = this.getFilePath(this.form.bigPic)
          this.pcBigPicImg = this.getFilePath(this.form.pcBigPic)
          this.open = true
          this.title = '修改商城产品品牌'
        })
      },
      /** 提交按钮 */
      submitForm() {
        let formData = new FormData()
        formData.append('firstLetter', this.form.firstLetter)
        formData.append('brandStory', this.form.brandStory)
        formData.append('sort', this.form.sort)
        formData.append('showStatus', this.form.showStatus)
        formData.append('factoryStatus', this.form.factoryStatus)
        formData.append('name', this.form.name)
        formData.append('logoFiles', this.logoFiles)
        formData.append('bigPicFiles', this.bigPicFiles)
        formData.append('pcBigPicFiles', this.pcBigPicFiles)
        this.rules.logo[0].required = false
        this.rules.bigPic[0].required = false
        this.rules.pcBigPic[0].required = false
        this.$refs['form'].validate(valid => {
          if (valid) {
            if (this.form.id != null) {
              formData.append('id', this.form.id)
              updateBrand(formData).then(response => {
                this.msgSuccess('修改成功')
                this.open = false
                this.getList()
              })
            } else {
              if (this.logoFiles == null) {
                this.msgError('LOGO不能为空')
                return false
              }
              if (this.bigPicFiles == null) {
                this.msgError('H5专区大图不能为空')
                return false
              }
              if (this.pcBigPicFiles == null) {
                this.msgError('PC专区大图不能为空')
                return false
              }
              addBrand(formData).then(response => {
                this.msgSuccess('新增成功')
                this.open = false
                this.getList()
              })
            }
          }
        })
        this.rules.logo[0].required = true
        this.rules.bigPic[0].required = true
        this.rules.pcBigPic[0].required = true
      },
      /** 删除按钮操作 */
      handleDelete(row) {
        const ids = row.id || this.ids;
        let handleSelectionName="";
        for (let i=0;i<this.handleSelection.length;i++){
          handleSelectionName+='['+this.handleSelection[i].name+']';
        }
        const name = row.name || handleSelectionName;
        this.$confirm('是否确认删除商城产品品牌名称为"' + name + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delBrand(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
      },
      /** 导出按钮操作 */
      handleExport() {
        const queryParams = this.queryParams;
        this.$confirm('是否确认导出所有商城产品品牌数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportBrand(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
      },
      getSysConfigByConfigKey(query){
        getSysConfigByConfigKey(query).then(response => {
            if(response.msg != ""){
              console.log(response.msg)
              this.fileMaxSize = response.msg
            }
          }
        );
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
      }
    }
  };
</script>


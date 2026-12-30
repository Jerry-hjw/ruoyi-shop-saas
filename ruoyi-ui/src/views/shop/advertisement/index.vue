<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="位置" prop="position">
        <el-select v-model="queryParams.position" placeholder="请选择位置" clearable size="small">
          <el-option
            v-for="dict in positionOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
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
<!--      <el-form-item label="开始时间" prop="beginTime">-->
<!--        <el-date-picker clearable size="small" style="width: 200px"-->
<!--                        v-model="queryParams.beginTime"-->
<!--                        type="date"-->
<!--                        value-format="yyyy-MM-dd"-->
<!--                        placeholder="选择开始时间">-->
<!--        </el-date-picker>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="结束时间" prop="endTime">-->
<!--        <el-date-picker clearable size="small" style="width: 200px"-->
<!--                        v-model="queryParams.endTime"-->
<!--                        type="date"-->
<!--                        value-format="yyyy-MM-dd"-->
<!--                        placeholder="选择结束时间">-->
<!--        </el-date-picker>-->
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
          v-hasPermi="['shop:advertisement:add']"
        >新增
        </el-button>
        <el-col :span="1.5">
          <el-button
            type="danger"
            icon="el-icon-delete"
            size="mini"
            :disabled="multiple"
            @click="handleDelete"
            v-hasPermi="['shop:advertisement:remove']"
          >删除
          </el-button>
        </el-col>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="advertisementList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="名称" align="center" prop="name"/>
      <el-table-column label="位置" align="center" prop="position" :formatter="positionFormat"/>
      <el-table-column label="排序" align="center" prop="sort"/>
      <el-table-column label="图片" width="200" align="center" prop="logo" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <span>
           <el-image :src=getFilePath(scope.row.picture) style="width:180px;height:100px;">
              <div slot="error" class="image-slot">
              <img style="width: 100px" :src="defaultImageUrl">
              </div>
            </el-image>
          </span>
        </template>
      </el-table-column>
<!--      <el-table-column label="PC图片" width="200" align="center" prop="logo" class-name="small-padding fixed-width">-->
<!--        <template slot-scope="scope">-->
<!--          <span>-->
<!--           <el-image :src=getFilePath(scope.row.pcPicture) style="width:180px;height:100px;">-->
<!--              <div slot="error" class="image-slot">-->
<!--              <img style="width: 100px" :src="defaultImageUrl">-->
<!--              </div>-->
<!--            </el-image>-->
<!--          </span>-->
<!--        </template>-->
<!--      </el-table-column>-->
<!--      <el-table-column label="开始时间" align="center" prop="beginTime" width="180" sortable>-->
<!--        <template slot-scope="scope">-->
<!--          <span>{{ parseTime(scope.row.beginTime, '{y}-{m}-{d}') }}</span>-->
<!--        </template>-->
<!--      </el-table-column>-->
<!--      <el-table-column label="结束时间" align="center" prop="endTime" width="180" sortable>-->
<!--        <template slot-scope="scope">-->
<!--          <span>{{ parseTime(scope.row.endTime, '{y}-{m}-{d}') }}</span>-->
<!--        </template>-->
<!--      </el-table-column>-->
<!--      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat"/>-->
      <el-table-column label="状态" width="140" align="center">
        <template slot-scope="scope">
          <p>
            <el-switch
              @change="handleStatusChange(scope.$index, scope.row)"
              :active-value="'0'"
              :inactive-value="'1'"
              v-model="scope.row.status">
            </el-switch>
          </p>
        </template>
      </el-table-column>
<!--      <el-table-column label="点击数" align="center" prop="clickNum"/>-->
<!--      <el-table-column label="生成订单" align="center" prop="orderNum"/>-->
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['shop:advertisement:edit']"
          >修改
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['shop:advertisement:remove']"
          >删除
          </el-button>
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

    <!-- 添加或修改商城广告对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入名称"/>
        </el-form-item>
        <el-form-item label="位置" prop="position">
          <el-select v-model="form.position" placeholder="请选择位置" @change="handlePositionChange">
            <el-option
              v-for="dict in positionOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="dict.dictValue"
            ></el-option>
          </el-select>
        </el-form-item>
<!--        <el-form-item label="开始时间" prop="beginTime">-->
<!--          <el-date-picker clearable size="small" style="width: 200px"-->
<!--                          v-model="form.beginTime"-->
<!--                          type="date"-->
<!--                          value-format="yyyy-MM-dd"-->
<!--                          placeholder="选择开始时间">-->
<!--          </el-date-picker>-->
<!--        </el-form-item>-->
<!--        <el-form-item label="结束时间" prop="endTime">-->
<!--          <el-date-picker clearable size="small" style="width: 200px"-->
<!--                          v-model="form.endTime"-->
<!--                          type="date"-->
<!--                          value-format="yyyy-MM-dd"-->
<!--                          placeholder="选择结束时间">-->
<!--          </el-date-picker>-->
<!--        </el-form-item>-->
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" placeholder="请输入排序" controls-position="right" :min="0" :max="10000"/>
        </el-form-item>
        <el-form-item label="种类" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio
              v-for="dict in typeOptions"
              :key="dict.dictValue"
              :label="dict.dictValue"
            >{{dict.dictLabel}}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.type === '0'" label="广告链接" prop="link">
          <el-input
            v-model="form.link"
            placeholder="请输入广告链接"
            @input="$forceUpdate()"
          />
        </el-form-item>
        <el-form-item v-if="form.type === '1'" label="广告品牌" prop="brand">
          <el-select
            v-model="form.brand"
            placeholder="请选择广告品牌"
            filterable
            @change="$forceUpdate()"
          >
            <el-option
              v-for="obj in shopBrandList"
              :key="obj.id"
              :label="obj.name"
              :value="obj.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.type === '2'" label="广告商品" prop="product">
          <el-cascader
            v-model="form.product"
            :options="options">
          </el-cascader>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入内容"/>
        </el-form-item>
        <el-form-item label="图片" prop="picture">
          <el-upload action="#"
                     :show-file-list="false"
                     :before-upload="beforeUpload"
                     :http-request="requestUpload">
            <img v-if="pictureImg" :src="pictureImg" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
            <div slot="tip" class="el-upload__tip">{{ this.pictureSizeAdvice }}</div>
          </el-upload>
        </el-form-item>
<!--        <el-form-item label="PC图片" prop="pcPicture">-->
<!--          <el-upload action="#"-->
<!--                     :show-file-list="false"-->
<!--                     :before-upload="beforeUploadPc"-->
<!--                     :http-request="requestUploadPc">-->
<!--            <img v-if="pictureImgPc" :src="pictureImgPc" width="120px">-->
<!--            <i v-else class="el-icon-plus el-upload&#45;&#45;picture-card"></i>-->
<!--            <div slot="tip" class="el-upload__tip">建议尺寸 1920 X 460</div>-->
<!--          </el-upload>-->
<!--        </el-form-item>-->
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  listAdvertisement,
  getAdvertisement,
  delAdvertisement,
  addAdvertisement,
  updateAdvertisement,
  exportAdvertisement,
  getShopBrand,
  getAdvertisementTrees,
  updateStatus
} from '@/api/shop/advertisement'
import Editor from '@/components/Editor'
import { getSysConfigByConfigKey } from '@/api/system/config'
import defaultIcon from '@/assets/default_images/load_failure.jpg'
import { compressPicture } from '@/components/Compress/CompressPicture'

  export default {
    name: "AdvertisementIndex",
    components: {
      Editor
    },
    data() {
      const endTimeVal = (rule, value, callback) => {
        if (value == "" || typeof value == 'undefined' || value == null) {
          callback(new Error('结束时间不能为空'));
        } else {
          const endTime = value.replace(new RegExp("-", "g"), "");
          const beginTime = this.form.beginTime.replace(new RegExp("-", "g"), "");
          if (parseInt(beginTime) >= parseInt(endTime)) {
            callback(new Error('开始时间不能大于结束时间'));
          }
        }
        callback();
      };
      const beginTimeVal = (rule, value, callback) => {
        if (value == "" || typeof value == 'undefined' || value == null) {
          callback(new Error('开始时间不能为空'));
        } else {
          const beginTime = value.replace(new RegExp("-", "g"), "");
          const endTime = this.form.endTime.replace(new RegExp("-", "g"), "");
          if (parseInt(beginTime) >= parseInt(endTime)) {
            callback(new Error('开始时间不能大于结束时间'));
          }
        }
        callback();
      };
      return {
        pictureSizeAdvice: '',
        compressRadio: Number,
        defaultImageUrl: defaultIcon,
        shopBrandList: [],
        options: [],
        pictureFiles: null,
        pictureFilesPc: null,
        pictureImg: undefined,
        pictureImgPc: undefined,
        // 遮罩层
        loading: true,
        // 选中数组
        ids: [],
        names: [],
        // 非单个禁用
        single: true,
        // 非多个禁用
        multiple: true,
        // 显示搜索条件
        showSearch: true,
        // 总条数
        total: 0,
        // 商城广告表格数据
        advertisementList: [],
        // 弹出层标题
        title: "",
        // 是否显示弹出层
        open: false,
        // 广告的id字典
        idOptions: [],
        // 名称字典
        nameOptions: [],
        // 位置字典
        positionOptions: [],
        // 开始时间字典
        beginTimeOptions: [],
        // 结束时间字典
        endTimeOptions: [],
        // 状态字典
        statusOptions: [],
        // 图片字典
        pictureOptions: [],
        // 排序字典
        sortOptions: [],
        // 种类字典
        typeOptions: [],
        // 内容字典
        typeContentOptions: [],
        // 备注字典
        remarkOptions: [],
        // 创建时间字典
        createTimeOptions: [],
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          name: null,
          position: null,
          beginTime: null,
          endTime: null,
          status: null,
          picture: null,
          sort: null,
          type: null,
          typeContent: null,
        },
        // 表单参数
        form: {},
        fileMaxSize: '2',
        // 表单校验
        rules: {
          name: [
            {required: true, message: "名称不能为空", trigger: "blur"},
            {max: 50, message: "名称不能超过50个字符", trigger: "blur"}
          ],
          position: [
            {required: true, message: "位置不能为空", trigger: "change"}
          ],
          beginTime: [
            {required: true, trigger: "blur", validator: beginTimeVal}
          ],
          endTime: [
            {required: true, trigger: "blur", validator: endTimeVal}
          ],
          sort: [
            {required: true, trigger: "blur", message: "排序不能为空"}
          ],
          link: [
            {required: true, trigger: "blur", message: "内容不能为空"}
          ],
          brand: [
            {required: true, trigger: "blur", message: "内容不能为空"}
          ],
          product: [
            {required: true, trigger: "change", message: "内容不能为空"}
          ],
          remark: [
            {required: true, trigger: "blur", message: "备注不能为空"}
          ],
          picture: [
            {required: true, trigger: "blur", message: "图片不能为空"}
          ],
          pcPicture: [
            {required: true, trigger: "blur", message: "图片不能为空"}
          ]
        }
      };
    },
    created() {
      this.getList();
      this.getDicts("shop_advertisement_position").then(response => {
        this.positionOptions = response.data;
      });
      this.getDicts("shop_advertisement_status").then(response => {
        this.statusOptions = response.data;
      });
      this.getDicts("shop_advertisement_type").then(response => {
        this.typeOptions = response.data;
      });
      getShopBrand().then(response => {
        this.shopBrandList = response.data;
      });
      getAdvertisementTrees().then(response => {
        this.options = response.data;
      });
      this.getFileMaxSize({"configType": "file.config", "configKey": "file.max.size"});
      getSysConfigByConfigKey({"configType":"file.config","configKey":"file.compress.radio"}).then(response => {
        this.compressRadio = Number(response.msg);
      })
    },
    methods: {
      getFileMaxSize(query) {
        getSysConfigByConfigKey(query).then(response => {
            if (response.msg != "") {
              this.fileMaxSize = response.msg
            }
          }
        );
      },
      openLoading() {
        this.loadingImg = this.$loading({
          lock: true,
          text: '拼命读取中',
          spinner: "el-icon-loading",
          background: "rgba(0, 0, 0, 0.7)"
        });
      },
      // 覆盖默认的上传行为
      async requestUpload(file) {
        console.log('requestUpload file before', file.file)
        this.pictureFiles = await compressPicture(file.file, 'blob', this.compressRadio)
        console.log('requestUpload file after', this.pictureFiles)
      },
      async requestUploadPc(file) {
        this.pictureFilesPc = await compressPicture(file.file, 'blob', this.compressRadio)
      },
      beforeUpload(file) {
        this.openLoading();
        const fileMaxSize = this.fileMaxSize;
        if (file.type != "image/jpeg" && file.type != "image/jpg" && file.type != "image/png") {
          this.msgError('文件上传错误，请上传图片类型为,如：JPG，PNG后缀的文件。');
          this.loadingImg.close();
          return false;
        } else if (file.size > fileMaxSize * 1024 * 1024) {
          this.msgError('上传图片不能大于' + fileMaxSize.toString() + "M");
          this.loadingImg.close();
          return false;
        } else {
          const reader = new FileReader();
          reader.readAsDataURL(file);
          reader.onload = () => {
            this.pictureImg = reader.result;
          };
        }
        this.loadingImg.close();
      },
      beforeUploadPc(file) {
        this.openLoading();
        const fileMaxSize = this.fileMaxSize;
        if (file.type != "image/jpeg" && file.type != "image/jpg" && file.type != "image/png") {
          this.msgError('文件上传错误，请上传图片类型为,如：JPG，PNG后缀的文件。');
          this.loadingImg.close();
          return false;
        } else if (file.size > fileMaxSize * 1024 * 1024) {
          this.msgError('上传图片不能大于' + fileMaxSize.toString() + "M");
          this.loadingImg.close();
          return false;
        } else {
          const reader = new FileReader();
          reader.readAsDataURL(file);
          reader.onload = () => {
            this.pictureImgPc = reader.result;
          };
        }
        this.loadingImg.close();
      },
      getFilePath(data) {
        return data?process.env.VUE_APP_BASE_API + data:null;
      },
      /** 查询商城广告列表 */
      getList() {
        this.loading = true;
        listAdvertisement(this.queryParams).then(response => {
          this.advertisementList = response.rows;
          this.total = response.total;
          this.loading = false;
        });
      },
      // 广告的id字典翻译
      idFormat(row, column) {
        return this.selectDictLabel(this.idOptions, row.id);
      },
      // 名称字典翻译
      nameFormat(row, column) {
        return this.selectDictLabel(this.nameOptions, row.name);
      },
      // 位置字典翻译
      positionFormat(row, column) {
        return this.selectDictLabel(this.positionOptions, row.position);
      },
      // 开始时间字典翻译
      beginTimeFormat(row, column) {
        return this.selectDictLabel(this.beginTimeOptions, row.beginTime);
      },
      // 结束时间字典翻译
      endTimeFormat(row, column) {
        return this.selectDictLabel(this.endTimeOptions, row.endTime);
      },
      // 状态字典翻译
      statusFormat(row, column) {
        return this.selectDictLabel(this.statusOptions, row.status);
      },
      // 图片字典翻译
      pictureFormat(row, column) {
        return this.selectDictLabel(this.pictureOptions, row.picture);
      },
      // 排序字典翻译
      sortFormat(row, column) {
        return this.selectDictLabel(this.sortOptions, row.sort);
      },
      // 种类字典翻译
      typeFormat(row, column) {
        return this.selectDictLabel(this.typeOptions, row.type);
      },
      // 内容字典翻译
      typeContentFormat(row, column) {
        return this.selectDictLabel(this.typeContentOptions, row.typeContent);
      },
      // 备注字典翻译
      remarkFormat(row, column) {
        return this.selectDictLabel(this.remarkOptions, row.remark);
      },
      // 创建时间字典翻译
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
          name: null,
          position: null,
          beginTime: null,
          endTime: null,
          status: null,
          picture: null,
          sort: null,
          remark: null,
          createTime: null,
          type: null,
          link: "",
          brand: null,
          product: null,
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
        this.names = selection.map(item => item.name)
        this.single = selection.length !== 1
        this.multiple = !selection.length
      },
      /** 新增按钮操作 */
      handleAdd() {
        this.reset()
        this.form.type = this.typeOptions[0].dictValue
        this.pictureImg = undefined
        this.pictureImgPc = undefined
        this.pictureFiles = null
        this.pictureFilesPc = null
        this.open = true
        this.title = '添加商城广告'
      },
      /** 修改按钮操作 */
      handleUpdate(row) {
        this.reset();
        this.pictureFiles = null;
        this.pictureFilesPc = null;
        const id = row.id || this.ids;
        getAdvertisement(id).then(response => {
          this.form = response.data;
          if (this.form.type === '0') {
            this.form.link = this.form.typeContent;
          } else if (this.form.type === '1') {
            this.form.brand = Number(this.form.typeContent);
          } else if (this.form.type === '2') {
            this.form.product = this.form.typeContent;
          }
          this.pictureImg = this.getFilePath(this.form.picture);
          this.pictureImgPc = this.getFilePath(this.form.pcPicture);
          this.open = true;
          this.title = "修改商城广告";
          this.initPictureSizeAdvice(this.form.position)
        });
      },
      handlePositionChange() {
        this.initPictureSizeAdvice(this.form.position)
      },
      initPictureSizeAdvice(position) {
        // PC首页轮播
        if (position === '0') {
          this.pictureSizeAdvice = '建议尺寸 1920 X 460'
        }
        // APP首页轮播
        if (position === '1') {
          this.pictureSizeAdvice = '建议尺寸 700 X 400'
        }
        // PC首页导航栏广告1
        if (position === '2') {
          this.pictureSizeAdvice = '建议尺寸 1200 X 130'
        }
        // PC首页导航栏广告2
        if (position === '3') {
          this.pictureSizeAdvice = '建议尺寸 1200 X 130'
        }

        // SMC APP首页轮播
        if (position === '4') {
          this.pictureSizeAdvice = '建议尺寸 700 x 320'
        }

      },
      /** 提交按钮 */
      submitForm() {
        const that = this

        that.rules.picture[0].required = false
        that.rules.pcPicture[0].required = false

        /*if (that.form.name == null || that.form.name.trim() === '') {
          this.msgError('名称不能为空格符')
          return false
        }*/

        let formData = new FormData()
        formData.append('type', this.form.type)
        if (that.form.type === '0') {
          that.form.typeContent = this.form.link
        } else if (that.form.type === '1') {
          that.form.typeContent = that.form.brand
        } else if (that.form.type === '2') {
          let valueArr = []
          if (that.form.product !== null) {
            let value = that.form.product.toString()
            valueArr = value.split(',')
            that.form.typeContent = valueArr[1]
          }
        }
        formData.append('typeContent', this.form.typeContent)
        formData.append('name', this.form.name)
        formData.append('position', this.form.position)
        formData.append('beginTime', this.form.beginTime)
        formData.append('endTime', this.form.endTime)
        formData.append('sort', this.form.sort)
        if (this.form.remark) {
          formData.append('remark', this.form.remark)
        }
        console.log('formData', formData)

        this.$refs['form'].validate(valid => {
          if (valid) {
            // 修改
            if (this.form.id != null) {
              formData.append('id', this.form.id)
              if (this.pictureFiles) {
                formData.append('pictureFiles', this.pictureFiles)
              }
              // if (this.pictureFilesPc) {
              //   formData.append('pictureFilesPc', this.pictureFilesPc)
              // }
              updateAdvertisement(formData).then(response => {
                that.msgSuccess('修改成功')
                that.open = false
                that.getList()
              })
            } else { // 新增
              if (this.pictureFiles == null) {
                this.msgError('图片不能为空')
                this.rules.picture[0].required = true
                return false
              }
              // if (this.pictureFilesPc == null) {
              //   this.msgError('PC图片不能为空')
              //   this.rules.pcPicture[0].required = true
              //   return false
              // }
              formData.append('pictureFiles', this.pictureFiles)
              // formData.append('pictureFilesPc', this.pictureFilesPc)
              addAdvertisement(formData).then(response => {
                that.msgSuccess('新增成功')
                that.open = false
                that.getList()
              })
            }
          }
        })
        this.rules.picture[0].required = true
        this.rules.pcPicture[0].required = true
      },
      /** 删除按钮操作 */
      handleDelete(row) {
        const ids = row.id || this.ids;
        const names = row.name || this.names;
        this.$confirm('是否确认删除商城广告名称为"' + names + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function () {
          return delAdvertisement(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
      },
      /** 导出按钮操作 */
      handleExport() {
        const queryParams = this.queryParams;
        this.$confirm('是否确认导出所有商城广告数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function () {
          return exportAdvertisement(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
      },
      //是否上架按钮
      handleStatusChange(index,row){
        console.log("updateStatus:",row)
        this.updateStatus(row.id,row.status);
      },
      updateStatus(id,status){
        this.$confirm('是否要修改状态?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          updateStatus({status:status,id:id}).then(response=>{
            this.getList();
            this.$message({
              type: 'success',
              message: '修改成功!'
            });
          });
        }).catch(() => {
          this.$message({
            type: 'success',
            message: '已取消操作!'
          });
          this.getList();
        });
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

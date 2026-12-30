<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="类型" prop="type">
        <el-select v-model="queryParams.type" placeholder="请选择类型" clearable size="small">
          <el-option
            v-for="dict in typeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="分类" prop="articleCategoryId">
        <el-cascader
          :options="queryParams.articleCategory.fetchedChildrenList"
          :props="queryParams.articleCategory.optionProps"
          v-model="queryParams.articleCategory.selected"
          @change="updateArticleCategoryId(true)"
          filterable
        >
        </el-cascader>
      </el-form-item>
      <el-form-item label="标题" prop="title">
        <el-input
          v-model="queryParams.title"
          placeholder="请输入标题"
          clearable
          size="small"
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
      <el-form-item label="创建时间" prop="dateRange">
        <el-date-picker
          v-model="dateRange"
          size="small"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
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
          v-hasPermi="['cms:article:add']"
        >新增
        </el-button>
      </el-col>
      <!--      <el-col :span="1.5">-->
      <!--        <el-button-->
      <!--          type="success"-->
      <!--          icon="el-icon-edit"-->
      <!--          size="mini"-->
      <!--          :disabled="single"-->
      <!--          @click="handleUpdate"-->
      <!--          v-hasPermi="['cms:article:edit']"-->
      <!--        >修改-->
      <!--        </el-button>-->
      <!--      </el-col>-->
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['cms:article:remove']"
        >删除
        </el-button>
      </el-col>
      <!--      <el-col :span="1.5">-->
      <!--        <el-button-->
      <!--          type="warning"-->
      <!--          icon="el-icon-download"-->
      <!--          size="mini"-->
      <!--          @click="handleExport"-->
      <!--          v-hasPermi="['cms:article:export']"-->
      <!--        >导出-->
      <!--        </el-button>-->
      <!--      </el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="articleList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="主键id" align="center" prop="id" v-if="false"/>
      <el-table-column label="类型" align="center" prop="type" :formatter="typeFormat"/>
      <el-table-column label="分类" align="center" prop="articleCategoryId">
        <template slot-scope="scope">
          {{ scope.row.articleCategoryId | initArticleCategoryNameById(articleCategory.originalList) }}
        </template>
      </el-table-column>
      <el-table-column label="标题" align="center" prop="title">
        <template slot-scope="scope">
          <span v-if="scope.row.title && scope.row.title.length <= 25">
            <span slot="reference">{{ scope.row.title | formatLongText }}</span>
          </span>
          <span v-else>
            <el-popover
              placement="top-start"
              title="标题"
              width="200"
              trigger="hover"
              :content="scope.row.title">
            <span slot="reference">{{ scope.row.title | formatLongText }}</span>
          </el-popover>
          </span>
        </template>
      </el-table-column>
      <el-table-column label="标题（英）" align="center" v-if="systemConfig.isOpenMultipleLanguage">
        <template slot-scope="scope">
          <span v-if="scope.row.titleEn && scope.row.titleEn.length <= 45">
            <span slot="reference">{{ scope.row.titleEn | formatLinkText }}</span>
          </span>
          <span v-else>
            <el-popover
              placement="top-start"
              title="标题（英）"
              width="200"
              trigger="hover"
              :content="scope.row.titleEn">
            <span slot="reference">{{ scope.row.titleEn | formatLinkText }}</span>
          </el-popover>
          </span>
        </template>
      </el-table-column>

<!--      <el-table-column label="内容 / 链接" align="center" prop="content">-->
<!--        <template slot-scope="scope">-->
<!--          <span v-if="scope.row.type === 0">-->
<!--            {{ scope.row.link | formatLinkText }}-->
<!--          </span>-->
<!--          <span v-if="scope.row.type === 1">-->
<!--            <a @click="showArticleHtmlContent(scope.row.content)">预览</a>-->
<!--&lt;!&ndash;            {{ scope.row.content | formatLongText }}&ndash;&gt;-->
<!--          </span>-->
<!--        </template>-->
<!--      </el-table-column>-->
<!--      <el-table-column label="内容（英）" align="center" v-if="systemConfig.isOpenMultipleLanguage">-->
<!--        <template slot-scope="scope">-->
<!--          <span v-if="scope.row.type === 0">-->
<!--            {{ scope.row.contentEn | formatLinkText }}-->
<!--          </span>-->
<!--          <span>-->
<!--            <a @click="showArticleHtmlContent(scope.row.contentEn)">预览</a>-->
<!--&lt;!&ndash;            {{ scope.row.contentEn | formatLongText }}&ndash;&gt;-->
<!--          </span>-->
<!--        </template>-->
<!--      </el-table-column>-->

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

      <el-table-column label="状态" align="center">
        <template slot-scope="scope">
          <p>
            <el-switch
              @change="handleStatusChange(scope.$index, scope.row)"
              :inactive-value="0"
              :active-value="1"
              v-model="scope.row.status">
            </el-switch>
          </p>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" sortable>
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            v-if="scope.row.type === 1"
            size="mini"
            type="text"
            icon="el-icon-search"
            @click="showArticleHtmlContent(scope.row.content)"
            v-hasPermi="['cms:article:edit']"
          >预览
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['cms:article:edit']"
          >修改
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['cms:article:remove']"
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

    <!-- 添加或修改文章对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="650px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="95px">
        <el-form-item label="分类" prop="articleCategoryId">
          <el-cascader
            :options="articleCategory.fetchedChildrenList"
            :props="articleCategory.optionProps"
            v-model="articleCategory.selected"
            @change="updateArticleCategoryId(false)"
            filterable
          >
          </el-cascader>
        </el-form-item>

        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题"/>
        </el-form-item>

        <el-form-item label="图片" prop="picture">
          <el-upload action="#"
                     :show-file-list="false"
                     :before-upload="beforeUpload"
                     :http-request="requestUpload">
            <img v-if="pictureImg" :src="pictureImg" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
            <div slot="tip" class="el-upload__tip">建议尺寸 700 x 260</div>
          </el-upload>
        </el-form-item>

        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio
              v-for="dict in typeOptions"
              :label="parseInt(dict.dictValue)"
            >{{dict.dictLabel}}
            </el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item v-show="form.type === 1" label="内容">
          <editor v-model="form.content" :min-height="192"/>
        </el-form-item>

        <el-form-item v-show="systemConfig.isOpenMultipleLanguage" label="标题（英）" prop="titleEn">
          <el-input v-model="form.titleEn" placeholder="请输入内容"/>
        </el-form-item>
        <el-form-item v-show="systemConfig.isOpenMultipleLanguage && form.type === 1" label="内容（英）">
          <editor v-model="form.contentEn" :min-height="192"/>
        </el-form-item>

        <el-form-item v-show="form.type === 0" label="链接" prop="link">
          <el-input v-model="form.link" :rows="5" type="textarea" placeholder="请输入链接"/>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 文章内容预览 -->
    <el-dialog
      title=""
      :visible.sync="dialogVisible"
      :fullscreen="true"
    >
      <p v-html="articleHtmlContent" class="ql-editor"/>
    </el-dialog>

  </div>
</template>

<script>
  import {getConfigKey} from "../../../api/system/config"
  import {listCategory} from "../../../api/cms/category";
  import {
    listArticle,
    getArticle,
    delArticle,
    addArticle,
    updateArticle,
    exportArticle,
    updateArticleStatus
  } from "../../../api/cms/article";
  import Editor from '../../../components/Editor';
  import 'quill/dist/quill.core.css'
  import 'quill/dist/quill.snow.css'
  import 'quill/dist/quill.bubble.css'
  import defaultIcon from "@/assets/default_images/load_failure.jpg";
  import {getSysConfigByConfigKey} from "@/api/system/config";

  export default {
    name: "ArticleIndex",
    components: {
      Editor,
    },
    filters: {
      formatLongText(value) {
        if (value === undefined || value === null || value === '') {
          return '';
        } else if (value.length > 25) {
          return value.substr(0, 25) + '...';
        } else {
          return value;
        }
      },
      formatLinkText(value) {
        if (value === undefined || value === null || value === '') {
          return '';
        } else if (value.length > 45) {
          return value.substr(0, 45) + '...';
        } else {
          return value;
        }
      },
      initArticleCategoryNameById(id, articleCategoryList) {
        for (const o of articleCategoryList) {
          if (o.id === id) {
            return o.name;
          }
        }
      }
    },
    data() {

      const validateTitleEn = (rule, value, callback) => {
        setTimeout(() => {
          if (this.systemConfig.isOpenMultipleLanguage) {
            if (!value) {
              return callback(new Error('标题不能为空'));
            } else if (value.length > 100) {
              return callback(new Error('最大长度为 100 个字符'));
            } else {
              return callback();
            }
          } else {
            return callback();
          }
        }, 0);
      };

      const validateLink = (rule, value, callback) => {
        setTimeout(() => {
          if (this.form.type === 0) {
            if (!value) {
              return callback(new Error('链接不能为空'));
            } else {
              return callback();
            }
          } else {
            return callback();
          }
        }, 0);
      };

      const validatePicture = (rule, value, callback) => {
        setTimeout(() => {
          if(this.pictureFiles === null && this.pictureImg === null) {
            return callback(new Error('图片不能为空'));
          } else {
            return callback();
          }
        }, 0);
      };

      const validateArticleCategoryId = (rule, value, callback) => {
        setTimeout(() => {
          if (this.form.type === 1) {
            if (!value) {
              return callback(new Error('请选择分类'));
            } else {
              return callback();
            }
          } else {
            return callback();
          }
        }, 0);
      };

      return {
        pictureFiles: null,
        pictureImg: undefined,

        dateRange: [],
        dialogVisible: false,
        articleHtmlContent: '',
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
        // 文章表格数据
        articleList: [],
        // 弹出层标题
        title: "",
        // 是否显示弹出层
        open: false,
        // 主键id字典
        idOptions: [],
        // 状态字典
        statusOptions: [],
        // 类型字典
        typeOptions: [],
        // 文章分类id字典
        articleCategoryIdOptions: [],
        // 标题字典
        titleOptions: [],
        // 标题字典
        titleEnOptions: [],
        // 内容字典
        contentOptions: [],
        // 内容字典
        contentEnOptions: [],
        // 更新人字典
        updateByOptions: [],
        // 更新时间字典
        updateTimeOptions: [],
        // 创建时间字典
        createTimeOptions: [],
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          type: null,
          status: null,
          title: null,
          articleCategoryId: null,
          articleCategory: {
            originalList: [],
            fetchedChildrenList: [],
            optionProps: {
              value: 'id',
              label: 'name',
              children: 'children'
            },
            selected: null
          },
        },
        defaultImageUrl: defaultIcon,
        // 表单参数
        form: {
          type: null,
          articleCategoryId: null,
          content: null,
          contentEn: null,
          link: null,
        },
        systemConfig: {
          isOpenMultipleLanguage: false
        },
        articleCategory: {
          originalList: [],
          fetchedChildrenList: [],
          optionProps: {
            value: 'id',
            label: 'name',
            children: 'children'
          },
          selected: null
        },
        // 表单校验
        rules: {
          title: [
            {
              required: true,
              message: "标题不能为空",
              trigger: "change"
            },
            {
              min: 1,
              max: 100,
              message: '最大长度为 100 个字符',
              trigger: 'change'
            }
          ],
          titleEn: [
            {
              required: true,
              validator: validateTitleEn,
              trigger: "change"
            },
          ],
          articleCategoryId: [
            {
              required: true,
              validator: validateArticleCategoryId,
              trigger: "change"
            }
          ],
          link: [
            {
              required: true,
              validator: validateLink,
              trigger: "change"
            }
          ],
          picture: [
            {
              required: true,
              validator: validatePicture,
            }
          ],
        },
      };
    },
    created() {
      this.initSystemConfig();
      this.initCategory();
      this.getList();
      this.getSysConfigByConfigKey({"configType":"file.config","configKey":"file.max.size"});
      this.getDicts("cms_article_status").then(response => {
        this.statusOptions = response.data;
      });
      this.getDicts("cms_article_type").then(response => {
        this.typeOptions = response.data;
      });
    },
    methods: {
      getSysConfigByConfigKey(query){
        getSysConfigByConfigKey(query).then(response => {
            if(response.msg != ""){
              console.log(response.msg)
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
      requestUpload(file) {
        this.pictureFiles = file.file;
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
      initSystemConfig() {
        getConfigKey('is.open.multiple.language').then(response => {
          this.systemConfig.isOpenMultipleLanguage = response.msg === 'true';
        })
      },
      initCategory() {
        listCategory().then(response => {
          let originalList = response.data;
          this.articleCategory.originalList = originalList;
          this.queryParams.articleCategory.originalList = originalList;
          this.articleCategory.fetchedChildrenList = this.handleTree(originalList, "id", "parentId");
          this.queryParams.articleCategory.fetchedChildrenList = this.handleTree(originalList, "id", "parentId");
        });
      },
      /** 查询文章列表 */
      getList() {
        this.loading = true;
        listArticle(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
          this.articleList = response.rows;
          this.total = response.total;
          this.loading = false;
        });
      },
      updateArticleCategoryId(isQuery) {
        const that = this;
        if (isQuery) {
          const categoryIdArr = that.queryParams.articleCategory.selected;
          that.queryParams.articleCategoryId = categoryIdArr[categoryIdArr.length - 1];
        } else {
          const categoryIdArr = that.articleCategory.selected;
          that.form.articleCategoryId = categoryIdArr[categoryIdArr.length - 1];
        }
      },
      handleStatusChange(index, row) {
        updateArticleStatus(row.id, row.status);
      },
      // 状态字典翻译
      statusFormat(row, column) {
        return this.selectDictLabel(this.statusOptions, row.status);
      },
      // 类型字典翻译
      typeFormat(row, column) {
        return this.selectDictLabel(this.typeOptions, row.type);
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
          status: 0,
          type: null,
          articleCategoryId: null,
          title: null,
          titleEn: null,
          content: null,
          contentEn: null,
          updateBy: null,
          updateTime: null,
          createTime: null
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
        this.queryParams.articleCategory.selected = null;
        this.dateRange = [];
        this.handleQuery();
      },
      // 多选框选中数据
      handleSelectionChange(selection) {
        this.ids = selection.map(item => item.id);
        this.titles = selection.map(item => item.title);
        this.single = selection.length !== 1;
        this.multiple = !selection.length;
      },
      /** 新增按钮操作 */
      handleAdd() {
        this.reset();
        this.open = true;
        this.form.type = 1; // 0链接 1文章
        this.articleCategory.selected = null;
        this.title = "添加文章";
        this.pictureImg = null;
        this.pictureFiles = nul;
      },
      showArticleHtmlContent(content) {
        this.dialogVisible = true;
        this.articleHtmlContent = content;
      },
      /** 修改按钮操作 */
      handleUpdate(row) {
        this.reset();
        const id = row.id || this.ids;
        getArticle(id).then(response => {
          this.form = response.data;
          if (this.form.articleCategoryId) {
            this.articleCategory.selected = this.form.articleCategoryId;
          }
          this.open = true;
          this.title = "修改文章";
          this.pictureImg = this.getFilePath(this.form.picture);
        });
      },
      getFilePath(data) {
        return data?process.env.VUE_APP_BASE_API + data:null;
      },
      /** 提交按钮 */
      submitForm() {
        const that = this;
        that.$refs["form"].validate(valid => {
          if (valid) {

            let formData = new FormData();

            formData.append("articleCategoryId", that.form.articleCategoryId);

            formData.append("type", that.form.type);

            formData.append("title", that.form.title);

            if (that.form.content !== null && that.form.content !== undefined) {
              formData.append("content", that.form.content);
            }

            formData.append("titleEn", that.form.titleEn);
            formData.append("contentEn", that.form.contentEn);

            if (that.form.link !== null && that.form.link !== undefined) {
              formData.append("link", that.form.link);
            }

            formData.append("picture", that.form.picture);
            formData.append("pictureFiles", this.pictureFiles);

            console.log('formData', formData);
            if (that.form.id != null) {
              formData.append("id", this.form.id);
              updateArticle(formData).then(response => {
                that.msgSuccess("修改成功");
                that.open = false;
                that.getList();
              });
            } else {
              addArticle(formData).then(response => {
                that.msgSuccess("新增成功");
                that.open = false;
                that.getList();
              });
            }
          }
        });
      },
      /** 删除按钮操作 */
      handleDelete(row) {
        const ids = row.id || this.ids;
        const title = row.title || this.titles;
        this.$confirm('是否确认删除标题为 "' + title + '" 的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function () {
          return delArticle(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
      },
      /** 导出按钮操作 */
      handleExport() {
        const queryParams = this.queryParams;
        this.$confirm('是否确认导出所有文章数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function () {
          return exportArticle(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
      }
    }
  };
</script>

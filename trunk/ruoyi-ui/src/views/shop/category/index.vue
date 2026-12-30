<template xmlns="http://www.w3.org/1999/html">
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="类别名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入商品类别名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <!--      <el-form-item label="是否显示在导航栏：0-&gt;不显示；1-&gt;显示" prop="navStatus">-->
      <!--        <el-select v-model="queryParams.navStatus" placeholder="请选择是否显示在导航栏：0-&gt;不显示；1-&gt;显示" clearable size="small">-->
      <!--          <el-option-->
      <!--            v-for="dict in navStatusOptions"-->
      <!--            :key="dict.dictValue"-->
      <!--            :label="dict.dictLabel"-->
      <!--            :value="dict.dictValue"-->
      <!--          />-->
      <!--        </el-select>-->
      <!--      </el-form-item>-->
      <el-form-item label="显示状态" prop="showStatus">
        <el-select v-model="queryParams.showStatus" placeholder="请选择显示状态" filterable clearable size="small">
          <el-option
            v-for="dict in showStatusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>

      <!--      <el-form-item label="分类级别" prop="categoryLevel">-->
      <!--        <el-input-->
      <!--          v-model="queryParams.categoryLevel"-->
      <!--          placeholder="请输入分类级别"-->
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
          class="filter-item"
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['shop:category:add']"
        >新增
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table
      v-loading="loading"
      :data="categoryList"
      row-key="id"
      :default-expand-all="false"
      :tree-props="{children: 'children', hasChildren: 'hasChildren'}"
    >
      <!--      <el-table-column label="编号" align="center" prop="length"  />-->
      <el-table-column label="商品类别名称" prop="name"/>
      <el-table-column label="分类级别" align="center" prop="categoryLevel"/>
      <!-- <el-table-column label="商品数量" align="center" prop="productCount" />-->
      <!--<el-table-column label="数量单位" align="center" prop="productUnit"  />-->
      <el-table-column label="显示在导航栏" align="center" prop="navStatus"><!--:formatter="navStatusFormat"-->
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.navStatus"
            active-value="1"
            inactive-value="0"
            active-color="#1890FF"
            inactive-color="#DCDFE6"
            @change="changeSwitch($event,scope.row,scope.$index)"
          >
          </el-switch>
        </template>
      </el-table-column>
      <el-table-column label="显示状态" align="center" prop="showStatus">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.showStatus"
            active-value="1"
            inactive-value="0"
            active-color="#1890FF"
            inactive-color="#DCDFE6"
            @change="changeSwitch($event,scope.row,scope.$index)"
          >
          </el-switch>
        </template>

      </el-table-column>
      <el-table-column label="排序" align="center" prop="sort"/>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['shop:category:edit']"
          >修改
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['shop:category:remove']"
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
    <!-- 添加或修改商品分类对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="类别名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品类别名称"/>
        </el-form-item>
        <el-form-item label="上级分类" prop="parentId">
          <!--          <treeselect v-model="form.parentId" :options="categoryOptions" :normalizer="normalizer" placeholder="请选择上级分类的编号" />-->
          <el-select v-model="form.parentId">
            <el-option
              :key="0"
              label="无上级分类"
              :value="0"
            >
            </el-option>
            <el-option
              v-for="item in categoryList"
              v-if="item.name !== form.name"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            >
            </el-option>
          </el-select>
        </el-form-item>
        <!--        <el-form-item label="数量单位" prop="productUnit">-->
        <!--          <el-input v-model="form.productUnit" placeholder="请输入数量单位" />-->
        <!--        </el-form-item>-->
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" placeholder="请输入排序" :min="0" :max="10000" controls-position="right"/>
        </el-form-item>
        <el-form-item label="显示状态" prop="showStatus">
          <el-radio-group v-model="form.showStatus">
            <el-radio
              v-for="dict in showStatusOptions"
              :key="dict.dictValue"
              :label="dict.dictValue"
            >{{ dict.dictLabel }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否在导航栏" prop="navStatus">
          <el-radio-group v-model="form.navStatus">
            <el-radio
              v-for="dict in navStatusOptions"
              :key="dict.dictValue"
              :label="dict.dictValue"
            >{{ dict.dictLabel }}
            </el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="是否酒类" prop="alcoholStatus">
          <el-radio-group :disabled="this.title !== '添加商品分类'" @change="()=>this.categoryCodeShow = (form.alcoholStatus == 1)" v-model="form.alcoholStatus">
            <el-radio
              v-for="dict in navAlcoholOptions"
              :key="dict.dictValue"
              :label="dict.dictValue"
            >{{ dict.dictLabel }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="酒类代码" prop="categoryCode" v-if="categoryCodeShow || form.alcoholStatus == 1">
          <el-input :disabled="this.title !== '添加商品分类'"  maxlength="2" v-model="form.categoryCode" placeholder="请输入商品酒类代码"/>
        </el-form-item>

        <el-form-item label="H5类别图标" prop="icon">
          <el-upload action="#"
                     :show-file-list="false"
                     :before-upload="beforeUpload"
                     :http-request="requestUpload">
            <img v-if="iconFileImg" :src="iconFileImg" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
            <div slot="tip" class="el-upload__tip">建议尺寸 200 x 200</div>
          </el-upload>
        </el-form-item>

        <el-form-item label="PC类别图标" prop="pcIcon">
          <el-upload action="#"
                     :show-file-list="false"
                     :before-upload="beforeUploadPc"
                     :http-request="requestUploadPc">
            <img v-if="pcIconFileImg" :src="pcIconFileImg" width="120px">
            <i v-else class="el-icon-plus el-upload--picture-card"></i>
            <div slot="tip" class="el-upload__tip">建议尺寸 240 X 640</div>
          </el-upload>
        </el-form-item>

        <el-form-item label="筛选属性" prop="parentAttributeId"
                      v-for="(filterProductAttr, index) in filterProductAttrList"
                      :label="index | filterLabelFilter"
                      :key="filterProductAttr.key">
          <el-cascader
            :options="shopProductAttributeTypeList"
            v-model="filterProductAttr.value"
            :props="{multiple: false ,value:'productAttributeId',label: 'name',emitPath:false}"
            :clearable="true"></el-cascader>
          <el-button style="margin-left: 20px" @click.prevent="removeFilterAttr(filterProductAttr)">删除</el-button>
        </el-form-item>
        <el-form-item>
          <el-button size="small" type="primary" @click="handleAddFilterAttr()">新增</el-button>
        </el-form-item>

        <el-form-item label="筛选品牌" prop="brandIdList">
          <el-tag
            v-for="tag in selectedBrandTagList"
            :key="tag.brandId"
            :disable-transitions="false"
          >
            {{ tag.brandName }}
          </el-tag>
          <el-button class="button-new-tag" size="small" @click="brandInputHandleOpen">添加品牌</el-button>
        </el-form-item>

        <el-form-item label="关键词" prop="keywords">
          <el-input v-model="form.keywords" placeholder="请输入类别关键词，多个以逗号隔开"/>
        </el-form-item>
        <el-form-item label="分类描述" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入内容"/>
        </el-form-item>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 添加品牌 dialog -->
    <el-dialog
      title="添加品牌"
      :visible.sync="showBrandInput"
      width="750px"
      append-to-body
    >
      <div>
        <el-row>
          <el-col :span="12">
            <b>品牌名称：</b>
            <el-input
              v-model="brandSearchValue"
              style="width: 280px"
              placeholder="请输品牌名称"
              clearable
              size="small"
            />
          </el-col>
          <el-col :span="12">
            <el-button type="cyan" icon="el-icon-search" size="mini" @click="searchBrand">搜索</el-button>
          </el-col>
        </el-row>
      </div>
      <div
        v-for="o of showBrandTagList"
      >
        <div style="margin-top: 20px">
          <svg-icon icon-class="marker" style="color: #606266"></svg-icon>
          <span class="font-small"><b>{{ o.firstLetter + '.' }}</b></span>
        </div>
        <div class="tag-group table-layout">
          <span
            v-for="io of o.list"
            v-show="io.isShow === true"
          >
              <el-tag
                style="margin-left: 10px; margin-top: 10px;"
                :type="io.isSelected ? '' : 'info'"
                @click="clickBrandTag(io)"
              >
                {{ io.brandName }}
              </el-tag>
          </span>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="brandInputHandleConfirm" v-preventReClick>确 定</el-button>
        <el-button @click="brandInputHandleCancel">取 消</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import {
  listAttributeType,
  listCategory,
  getCategory,
  delCategory,
  addCategory,
  updateCategory,
  changeStatus
} from '@/api/shop/category'
import { listBrand, listByCategoryId } from '@/api/shop/brand'
import Treeselect from '@riophae/vue-treeselect'
import '@riophae/vue-treeselect/dist/vue-treeselect.css'
import { getToken } from '@/utils/auth'
import { getSysConfigByConfigKey } from '@/api/system/config'
import { compressPicture } from '@/components/Compress/CompressPicture'

export default {
  name: "CategoryIndex",
  components: {
    Treeselect
  },
  data() {
    return {
      fileMaxSize: Number,
      compressRadio: Number,

      iconFile: null,
      iconFileImg: undefined,

      pcIconFile: null,
      pcIconFileImg: undefined,

      brandSearchValue: '',
      brandTagList: [],
      showBrandTagList: [],
      firstLetter: '',
      multipleBrandSelection: [],
      showBrandInput: false,
      selectedBrandTagList: [],
      filterProductAttrList: [{
        value: []
      }],
      //筛选属性列表
      shopProductAttributeTypeList: [],
      //图标地址
      fileList: [],
      headers: {Authorization: "Bearer " + getToken()},
      setIconAction: process.env.VUE_APP_BASE_API + "/shop/category/uploadImg",
      value: false,
      // 遮罩层
      loading: true,
      // 显示搜索条件
      showSearch: true,
      // 商品分类表格数据
      categoryList: [],
      // 商品分类树选项
      categoryOptions: [],
      // 总条数
      total: 0,
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 商品类别ID字典
      idOptions: [],
      // 商品类别名称字典
      nameOptions: [],
      // 上级分类的编号：0表示一级分类字典
      parentIdOptions: [],
      // 显示顺序字典
      sortOptions: [],
      // 是否显示在导航栏：0-&gt;不显示；1-&gt;显示字典
      navStatusOptions: [],
      // 是否酒类 0-&gt;不是；1-&gt;是
      navAlcoholOptions: [],
      // 显示状态：0-&gt;不显示；1-&gt;显示字典
      showStatusOptions: [],
      // 类别图标字典
      iconOptions: [],
      // 备注字典
      remarkOptions: [],
      // 关键字字典
      keywordsOptions: [],
      // 数量单位字典
      productUnitOptions: [],
      // 商品数量字典
      productCountOptions: [],
      // 分类级别：0-&gt;1级；1-&gt;2级字典
      levelOptions: [],
      // 商品分类创建时间字典
      createTimeOptions: [],
      // 查询参数
      queryParams: {
        // length:null,
        pageNum: 1,
        pageSize: 10,
        name: null,
        parentId: null,
        sort: null,
        navStatus: null,
        showStatus: null,
        icon: null,
        keywords: null,
        productUnit: null,
        productCount: null,
        level: null,
      },
      // 表单参数
      form: {
        brandList: []
      },
      //
      categoryCodeShow: false,
      // 表单校验
      rules: {
        name: [
          {required: true, message: "商品类别名称不能为空", trigger: "blur"},
          {max: 25, message: "商品类别名称不能超过25个字符", trigger: "blur"}
        ],
        // parentId: [
        //   { required: true, message: "上级分类的编号不能为空", trigger: "blur" }
        // ],
        sort: [
          {required: true, message: "显示顺序不能为空", trigger: "blur"}
        ],
        level: [
          {required: true, message: "分类级别", trigger: "blur"}
        ],
        // productUnit: [
        //   { required: true, message: "数量单位不能为空", trigger: "blur"},
        //   { max: 25, message: "数量单位不能超过25个字符", trigger: "blur"}
        // ],
        keywords: [
          {required: true, message: "关键词不能为空", trigger: "blur"},
          {max: 25, message: "关键词不能超过25个字符", trigger: "blur"}
        ],
        parentId: [
          {required: true, message: "上级分类不能为空", trigger: "blur"}
        ],
        showStatus: [
          {required: true, message: "显示状态不能为空", trigger: "blur"}
        ],
        navStatus: [
          {required: true, message: "是否在导航栏不能为空", trigger: "blur"}
        ],
        alcoholStatus: [
          {required: true, message: "是否酒类不能为空", trigger: "blur"}
        ],
        categoryCode: [
          {required: true, message: "酒类代码不能为空", trigger: "blur"},
          {pattern: /^[A-Za-z0-9_.]+$/, message: '只能输入数字和A-F的字母', trigger: 'blur'}
        ]
        // icon: [
        //   { required: true, message: "类别图标不能为空", trigger: "blur"}
        // ],
        // parentAttributeId: [
        //   { required: true, message: "筛选属性", trigger: "blur"}
        // ]
      }
    };
  },
  filters: {
    filterLabelFilter(index) {
      if (index === 0) {
        return '筛选属性';
      } else {
        return '';
      }
    }
  },
  created() {
    this.getList();
    this.initBrandTagList();
    this.getDicts("shup_nav_status").then(response => {
      this.navStatusOptions = response.data;
    });
    this.getDicts("shop_show_status").then(response => {
      this.showStatusOptions = response.data;
    });
    this.getDicts("shop_alcohol_status").then(response => {
      this.navAlcoholOptions = response.data;
    });
    getSysConfigByConfigKey({"configType":"file.config","configKey":"file.compress.radio"}).then(response => {
      this.compressRadio = Number(response.msg);
    })
    this.getSysConfigByConfigKey({"configType": "file.config", "configKey": "file.max.size"});
  },
  methods: {
    searchBrand() {
      if (this.brandSearchValue.trim().length > 0) {
        for (const o of this.showBrandTagList) {
          for (const innerO of o.list) {
            innerO.isShow = innerO.brandName.toUpperCase().indexOf(this.brandSearchValue.toUpperCase()) !== -1;
          }
        }
      } else {
        for (const o of this.showBrandTagList) {
          for (const innerO of o.list) {
            innerO.isShow = true;
          }
        }
      }
    },
    clickBrandTag(o) {
      o.isSelected = o.isSelected === false;
    },
    handleSelectionChange(val) {
      this.multipleBrandSelection = val;
    },
    brandInputHandleOpen() {
      if ((this.showBrandTagList && this.showBrandTagList.length > 0)
        && (this.selectedBrandTagList && this.selectedBrandTagList.length > 0)) {
        for (const o of this.showBrandTagList) {
          for (const innerO of o.list) {
            for (const s of this.selectedBrandTagList) {
              if (innerO.brandId === s.brandId) {
                innerO.isSelected = true;
                break;
              }
            }

          }
        }
      }
      this.showBrandInput = true;
    },
    brandInputHandleConfirm() {
      this.showBrandInput = false;
      this.selectedBrandTagList = [];
      for (const o of this.showBrandTagList) {
        for (const innerO of o.list) {
          if (innerO.isSelected === true) {
            this.selectedBrandTagList.push(innerO);
          }
        }
      }
    },
    brandInputHandleCancel() {
      this.showBrandInput = false;
      this.resetShowBrandTagList();
    },
    resetShowBrandTagList() {
      if (this.showBrandTagList && this.showBrandTagList.length > 0) {
        for (const o of this.showBrandTagList) {
          for (const innerO of o.list) {
            innerO.isSelected = false;
          }
        }
      }
    },
    handleClose(tag) {
      this.selectedBrandTagList.splice(this.selectedBrandTagList.indexOf(tag), 1);
    },
    initBrandTagList() {
      this.brandTagList = [];
      listBrand({sortByFirstLetter: true}).then(response => {
        const list = response.rows;

        if (list && list.length > 0) {
          list.push({
            index: 'finish'
          })

          let beforeFirstLetter = list[0].firstLetter;
          let innerList = [];

          for (const o of list) {
            if (o.firstLetter === beforeFirstLetter) {
              innerList.push({
                brandId: o.id,
                brandName: o.name,
                isSelected: false,
                isShow: true,
              })
            } else {
              if (innerList.length > 0) {
                this.brandTagList.push({
                  firstLetter: beforeFirstLetter,
                  list: innerList
                });
                innerList = [];
              }
              innerList.push({
                brandId: o.id,
                brandName: o.name,
                isSelected: false,
                isShow: true,
              })
            }
            beforeFirstLetter = o.firstLetter;
          }
          this.showBrandTagList = this.brandTagList;
        }
      });
    },
    handleAddFilterAttr() {
      if (this.filterProductAttrList.length === 3) {
        this.$message({
          message: '最多添加三个',
          type: 'warning',
          duration: 1000
        });
        return;
      }
      this.filterProductAttrList.push({
        value: null,
        key: Date.now()
      });
    },
    removeFilterAttr(productAttributeId) {
      if (this.filterProductAttrList.length === 1) {
        this.$message({
          message: '至少要留一个',
          type: 'warning',
          duration: 1000
        });
        return;
      }
      var index = this.filterProductAttrList.indexOf(productAttributeId);
      if (index !== -1) {
        this.filterProductAttrList.splice(index, 1)
      }
    },

    /** 查询商品分类列表 */
    getList() {
      this.loading = true;
      listCategory(this.queryParams).then(response => {
        this.categoryList = this.handleTree(response.data, "id", "parentId");
        this.loading = false;
      });
    },
    /** 查询商品属性列表 */
    getListAttributeType() {
      this.loading = true;
      listAttributeType(this.form.parentAttributeId).then(response => {
        this.shopProductAttributeTypeList = this.handleTree(response.data, "productAttributeId", "productCategoryId");
        this.loading = false;
      })
    },
    /** 转换商品分类数据结构 */
    normalizer(node) {
      if (node.children && !node.children.length) {
        delete node.children;
      }
      return {
        id: node.id,
        label: node.name,
        children: node.children
      };
    },
    /** 查询商品分类下拉树结构 */
    getTreeselect() {
      listCategory().then(response => {
        this.categoryOptions = this.handleTree(response.data, "id", "parentId");
      });
    },
    /** 查询筛选属性下拉树结构 */
    getAttributeTypeTreeselect() {
      listAttributeType().then(response => {
        // console.log("response.data:" + JSON.stringify(response.data));
        this.shopProductAttributeTypeList = this.handleTree(response.data, "productAttributeId", "productCategoryId");
      });
    },
    // 显示顺序字典翻译
    sortFormat(row, column) {
      return this.selectDictLabel(this.sortOptions, row.sort);
    },
    // 是否显示在导航栏：0-&gt;不显示；1-&gt;显示字典翻译
    navStatusFormat(row, column) {
      return this.selectDictLabel(this.navStatusOptions, row.navStatus);
    },
    // 是否酒类：0-&gt;不是；1-&gt;是
    navAlcoholStatusFormat(row, column) {
      return this.selectDictLabel(this.navAlcoholOptions, row.alcoholStatus);
    },
    // 显示状态：0-&gt;不显示；1-&gt;显示字典翻译
    showStatusFormat(row, column) {
      return this.selectDictLabel(this.showStatusOptions, row.showStatus);
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
      this.resetShowBrandTagList();
    },
    // 表单重置
    reset() {
      this.fileList = []
      this.categoryCodeShow = false
      this.form = {
        parentAttributeId: [],
        id: null,
        name: null,
        parentId: null,
        sort: null,
        navStatus: "0",
        showStatus: "0",
        alcoholStatus: "0",
        categoryCode: null,
        icon: null,
        remark: null,
        keywords: null,
        productUnit: null,
        productCount: null,
        categoryLevel: null,
        createTime: null
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.iconFile = null
      this.iconFileImg = undefined
      this.pcIconFile = null
      this.pcIconFileImg = undefined
      this.reset()
      this.selectedBrandTagList = []
      this.getListAttributeType()
      this.getTreeselect()
      this.form.parentId = 0
      this.filterProductAttrList = [{
        value: []
      }]
      this.open = true
      this.title = '添加商品分类'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      if (row.icon && row.icon !== '#') {
        this.iconFileImg = this.getFilePath(row.icon)
      } else {
        this.iconFileImg = undefined
      }
      if (row.pcIcon && row.pcIcon !== '#') {
        this.pcIconFileImg = this.getFilePath(row.pcIcon)
      } else {
        this.pcIconFileImg = undefined
      }

      // this.getTreeselect();
      this.getAttributeTypeTreeselect()
      // if (row != null) {
      //   this.form.parentId = row.id;
      // }

      getCategory(row.id).then(response => {
        this.form = response.data
        this.filterProductAttrList = []
        if (this.form.parentAttributeId) {
          for (let i = 0; i < this.form.parentAttributeId.length; i++) {
            this.filterProductAttrList.push({ value: this.form.parentAttributeId[i] })
          }
        } else {
          this.filterProductAttrList = [{
            value: []
          }]
        }
        this.open = true
        this.title = '修改商品分类'
      })

      listByCategoryId({ categoryId: row.id }).then(response => {
        this.selectedBrandTagList = response.data
      })
    },
    getFilePath(imgUrl) {
      return process.env.VUE_APP_BASE_API + imgUrl;
    },
    /** 提交按钮 */
    submitForm() {
      console.log('form', this.form)

      let formData = new FormData()
      if (this.form.alcoholStatus) {
        formData.append('alcoholStatus', this.form.alcoholStatus)
      }
      if (this.form.categoryCode) {
        formData.append('categoryCode', this.form.categoryCode)
      }
      if (this.form.keywords) {
        formData.append('keywords', this.form.keywords)
      }
      if (this.form.name) {
        formData.append('name', this.form.name)
      }
      if (this.form.navStatus) {
        formData.append('navStatus', this.form.navStatus)
      }
      if (this.form.parentId) {
        formData.append('parentId', this.form.parentId)
      }
      if (this.form.productUnit) {
        formData.append('productUnit', this.form.productUnit)
      }
      if (this.form.remark) {
        formData.append('remark', this.form.remark)
      }
      if (this.form.showStatus) {
        formData.append('showStatus', this.form.showStatus)
      }
      if (this.form.sort) {
        formData.append('sort', this.form.sort)
      }

      this.form.parentAttributeId = [];
      for (let i = 0; i < this.filterProductAttrList.length; i++) {
        if (this.filterProductAttrList[i].value) {
          this.form.parentAttributeId.push(this.filterProductAttrList[i].value);
        }
      }
      for (let i = 0; i < this.form.parentAttributeId.length; i++) {
        // if (!this.form.parentAttributeId[i]){
        //   this.$message({
        //     message: '筛选属性不能为空',
        //     type: 'warning',
        //     duration: 2000
        //   });
        //   return;
        // }
        for (let j = i + 1; j < this.form.parentAttributeId.length; j++) {
          const attr = this.form.parentAttributeId[i];
          if (attr == this.form.parentAttributeId[j]) {
            this.$message({
              message: '筛选属性不能存在相同的属性',
              type: 'warning',
              duration: 2000
            });
            return;
          }
        }
      }
      if (this.form.parentAttributeId[0] instanceof Array) {
        this.form.parentAttributeId = [];
      }
      if (this.form.parentAttributeId) {
        formData.append('parentAttributeId', this.form.parentAttributeId)
      }

      // this.rules.icon[0].required = false;
      this.form.brandList = this.getSelectedBrandIdArray();
      if (this.form.brandList) {
        formData.append('brandList', this.form.brandList)
      }
      if (this.form.brandIdList) {
        formData.append('brandIdList', this.form.brandIdList)
      }

      if (this.iconFile) {
        formData.append('iconFile', this.iconFile)
      }
      if (this.pcIconFile) {
        formData.append('pcIconFile', this.pcIconFile)
      }

      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            formData.append('id', this.form.id)
            updateCategory(formData).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
              this.resetShowBrandTagList();
            });
          } else {
            addCategory(formData).then(response => {
              this.msgSuccess("新增成功");
              this.open = false;
              this.getList();
              this.resetShowBrandTagList();
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      this.$confirm('是否确认删除商品分类名字为"' + row.name + '"的数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function () {
        return delCategory(row.id);
      }).then(() => {
        this.getList();
        this.msgSuccess("删除成功");
      })
    },
    getSelectedBrandIdArray() {
      let brandIdArray = [];
      if (this.selectedBrandTagList && this.selectedBrandTagList.length > 0) {
        for (let i = 0; i < this.selectedBrandTagList.length; i++) {
          brandIdArray[i] = this.selectedBrandTagList[i].brandId;
        }
      }
      return brandIdArray;
    },
    async requestUpload(file) {
      this.iconFile = await compressPicture(file.file, 'blob', this.compressRadio)
    },
    beforeUpload(file) {
      this.openLoading();
      if (file.type != "image/jpeg" && file.type != "image/jpg" && file.type != "image/png") {
        this.msgError('文件上传错误，请上传图片类型为,如：JPG，PNG后缀的文件。');
        this.loadingImg.close();
        return false;
      } else if (file.size > this.fileMaxSize * 1024 * 1024) {
        this.msgError('上传图片不能大于' + this.fileMaxSize + "M");
        this.loadingImg.close();
        return false;
      } else {
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = () => {
          this.iconFileImg = reader.result;
        };
      }
      this.loadingImg.close();
    },
    async requestUploadPc(file) {
      this.pcIconFile = await compressPicture(file.file, 'blob', this.compressRadio)
    },
    beforeUploadPc(file) {
      this.openLoading();
      if (file.type != "image/jpeg" && file.type != "image/jpg" && file.type != "image/png") {
        this.msgError('文件上传错误，请上传图片类型为,如：JPG，PNG后缀的文件。');
        this.loadingImg.close();
        return false;
      } else if (file.size > this.fileMaxSize * 1024 * 1024) {
        this.msgError('上传图片不能大于' + this.fileMaxSize + "M");
        this.loadingImg.close();
        return false;
      } else {
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = () => {
          this.pcIconFileImg = reader.result;
        };
      }
      this.loadingImg.close();
    },
    openLoading() {
      this.loadingImg = this.$loading({
        lock: true,
        text: '拼命读取中',
        spinner: "el-icon-loading",
        background: "rgba(0, 0, 0, 0.7)"
      });
    },
    //图片上传成功
    on_success(response, file, fileList) {
      this.fileList = [{name: file.url, url: process.env.VUE_APP_BASE_API + file.response.data}];
      console.log("this.fileList:" + JSON.stringify(this.fileList));
    },
    //图片上传预处理
    beforeAvatarUpload(file) {
      const isJPG = file.type === 'image/jpeg';
      const isPng = file.type === 'image/png';
      var fileMaxSize = parseFloat(this.fileMaxSize);
      const isLt2M = file.size / 1024 / 1024 < fileMaxSize;

      if (!isJPG && !isPng) {
        this.$message.error('上传图片只能是 JPG 或者是 PNG格式');
        return false;
      }
      if (!isLt2M) {
        this.$message.error('上传图片大小不能超过 ' + fileMaxSize + 'MB');
        return false;
      }
      if (isJPG) {
        return isJPG && isLt2M;
      } else if (isPng) {
        return isPng && isLt2M;
      }

    },
    //删除图片
    on_remove(file, fileList) {
      if (fileList.length <= 0) {
        this.form.icon = "#";
        this.fileList = [];
      }
    },
    changeSwitch(status, data, index) {

      changeStatus(data).then(response => {
        // console.log(response)
        if (response.code == 200) {
          this.$message({
            message: "状态修改成功",
            type: "success"
          });
        } else {
          let newData = data;
          newData.state = newData.state === "0" ? "1" : "0";
          this.categoryList[index] = newData;
        }
      })

    },
    getSysConfigByConfigKey(query) {
      getSysConfigByConfigKey(query).then(response => {
          if (response.msg != "") {
            this.fileMaxSize = Number(response.msg)
          }
        }
      );
    },
  }
};
</script>

<style scoped>

.el-tag + .el-tag {
  margin-left: 10px;
  margin-top: 10px;
}

.button-new-tag {
  margin-left: 10px;
  height: 32px;
  line-height: 30px;
  padding-top: 0;
  padding-bottom: 0;
}

.input-new-tag {
  width: 90px;
  margin-left: 10px;
  vertical-align: bottom;
}

.table-layout {
  margin-top: 10px;
  margin-left: 30px;
}

.new-tag {
  margin-right: 10px;
  margin-top: 10px;
}

</style>

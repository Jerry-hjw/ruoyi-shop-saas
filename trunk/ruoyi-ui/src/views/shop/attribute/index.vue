<template :key="this.$route.path + this.$route.query.id+this.$route.query.type">
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="属性名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入属性名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
<!--      <el-form-item label="筛选样式" prop="filterType">-->
<!--        <el-select v-model="queryParams.filterType" placeholder="请选择分类筛选样式" filterable clearable size="small">-->
<!--          <el-option-->
<!--            v-for="dict in filterTypeOptions"-->
<!--            :key="dict.dictValue"-->
<!--            :label="dict.dictLabel"-->
<!--            :value="dict.dictValue"-->
<!--          />-->
<!--        </el-select>-->
<!--      </el-form-item>-->
<!--      <el-form-item label="检索类型" prop="searchType">-->
<!--        <el-select v-model="queryParams.searchType" placeholder="请选择检索类型" filterable clearable size="small">-->
<!--          <el-option-->
<!--            v-for="dict in searchTypeOptions"-->
<!--            :key="dict.dictValue"-->
<!--            :label="dict.dictLabel"-->
<!--            :value="dict.dictValue"-->
<!--          />-->
<!--        </el-select>-->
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
          v-hasPermi="['shop:attribute:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['shop:attribute:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['shop:attribute:remove']"
        >删除</el-button>
      </el-col>
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="warning"-->
<!--          icon="el-icon-download"-->
<!--          size="mini"-->
<!--          @click="handleExport"-->
<!--          v-hasPermi="['shop:attribute:export']"-->
<!--        >导出</el-button>-->
<!--      </el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="attributeList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="序号" align="center" prop="id" />
<!--      <el-table-column fixed label="序号" width="80px" align="center"> <template scope="scope"> <span>{{scope.$index + 1}} </span> </template> </el-table-column>-->
      <el-table-column label="属性名称" align="center" prop="name" />
<!--      <el-table-column label="属性选择类型" align="center" prop="selectType" :formatter="selectTypeFormat" />-->
      <el-table-column label="属性录入方式" align="center" prop="inputType" :formatter="inputTypeFormat" v-if="this.$route.query.type==1"/>
      <el-table-column label="可选值列表" align="center" prop="inputList" />
      <el-table-column label="排序字段" align="center" prop="sort" />
<!--      <el-table-column label="分类筛选样式：1-&gt;普通；1-&gt;颜色" align="center" prop="filterType" :formatter="filterTypeFormat" />-->
<!--      <el-table-column label="检索类型；0-&gt;不需要进行检索；1-&gt;关键字检索；2-&gt;范围检索" align="center" prop="searchType" :formatter="searchTypeFormat" />-->
<!--      <el-table-column label="相同属性产品是否关联；0-&gt;不关联；1-&gt;关联" align="center" prop="relatedStatus" :formatter="relatedStatusFormat" />-->
      <el-table-column label="是否支持手动新增" align="center" prop="handAddStatus" :formatter="handAddStatusFormat" v-if="this.$route.query.type==0"/>
<!--      <el-table-column label="属性的类型；0-&gt;规格；1-&gt;参数" align="center" prop="type" :formatter="typeFormat" />-->
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['shop:attribute:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['shop:attribute:remove']"
          >删除</el-button>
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

    <!-- 添加或修改商品属性参数对话框 -->
    <el-dialog :title="title"  :visible.sync="open" width="680px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="150px">
        <el-form-item label="属性名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入属性名称" />
        </el-form-item>
        <el-form-item label="商品类型" prop="productAttributeCategoryId">
          <el-select v-model="form.productAttributeCategoryId" placeholder="请选择商品类型" filterable>
            <el-option
              v-for="dict in productAttributeCategoryIdOptions"
              :key="parseInt(dict.id)"
              :label="dict.name"
              :value="parseInt(dict.id)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="分类筛选样式" style="display: none">
          <el-radio-group v-model="form.filterType">
            <el-radio
              v-for="dict in filterTypeOptions"
              :key="parseInt(dict.dictValue)"
              :label="parseInt(dict.dictValue)"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="检索类型" style="display: none">
          <el-radio-group v-model="form.searchType">
            <el-radio
              v-for="dict in searchTypeOptions"
              :key="parseInt(dict.dictValue)"
              :label="parseInt(dict.dictValue)"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="商品属性关联" style="display: none">
                    <el-radio-group v-model="form.relatedStatus">
                      <el-radio
                        v-for="dict in relatedStatusOptions"
                        :key="parseInt(dict.dictValue)"
                        :label="parseInt(dict.dictValue)"
                      >{{dict.dictLabel}}</el-radio>
                    </el-radio-group>
                  </el-form-item>
        <el-form-item label="属性选择类型" style="display: none">
          <el-radio-group v-model="form.selectType">
            <el-radio
              v-for="dict in selectTypeOptions"
              :key="parseInt(dict.dictValue)"
              :label="parseInt(dict.dictValue)"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="属性录入方式" v-if="this.$route.query.type==0" style="display: none">
          <el-radio-group v-model="form.inputType">
            <el-radio
              v-for="dict in inputTypeOptions"
              :key="parseInt(dict.dictValue)"
              :label="parseInt(dict.dictValue)"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="属性录入方式" v-else>
          <el-radio-group v-model="form.inputType">
            <el-radio
              v-for="dict in inputTypeOptions"
              :key="parseInt(dict.dictValue)"
              :label="parseInt(dict.dictValue)"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否支持手动新增" v-if="this.$route.query.type==0">
          <el-radio-group v-model="form.handAddStatus">
            <el-radio
              v-for="dict in handAddStatusOptions"
              :key="parseInt(dict.dictValue)"
              :label="parseInt(dict.dictValue)"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="可选值列表" prop="inputList" v-if="form.handAddStatus===0 || form.inputType===1" required>
          <el-input v-model="form.inputList" type="textarea" placeholder="请输入可选值列表，多个以逗号隔开" />
        </el-form-item>
        <el-form-item label="是否支持手动新增" v-else style="display: none">
          <el-radio-group v-model="form.handAddStatus">
            <el-radio
              v-for="dict in handAddStatusOptions"
              :key="parseInt(dict.dictValue)"
              :label="parseInt(dict.dictValue)"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="排序字段" prop="sort" v-if="this.$route.query.type == 0">
          <el-input-number v-model="form.sort" placeholder="请输入排序字段：最高的可以单独上传图片" :min="0" controls-position="right" :max="10000"/>
        </el-form-item>
        <el-form-item label="排序字段" prop="sort" v-else >
          <el-input-number v-model="form.sort" placeholder="请输入排序字段" :min="0" controls-position="right" :max="10000"/>
        </el-form-item>
<!--        <el-form-item label="属性的类型">-->
<!--          <el-radio-group v-model="form.type">-->
<!--            <el-radio-->
<!--              v-for="dict in typeOptions"-->
<!--              :key="dict.dictValue"-->
<!--              :label="dict.dictValue"-->
<!--            >{{dict.dictLabel}}</el-radio>-->
<!--          </el-radio-group>-->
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
    import { listTypeName,listAttribute, getAttribute, delAttribute, addAttribute, updateAttribute, exportAttribute } from "@/api/shop/attribute";

    export default {
        // watch: {
        //     '$route' (to, from) {
        //         this.$router.go(0);
        //     },
        // },
        name: "Attribute",
        data() {
          const checkEmpty = (rule,value,callback) => {
            if (value.toString().trim() == ''){
              callback(new Error("属性名称不能为空"));
            }
          };
            return {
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
                // 商品属性参数表格数据
                attributeList: [],
                // 弹出层标题
                title: "",
                // 是否显示弹出层
                open: false,
                // ID字典
                idOptions: [],
                // 商品属性分类id字典
                productAttributeCategoryIdOptions: [],
                // 规格名或者参数名字典
                nameOptions: [],
                // 属性选择类型：0-&gt;唯一；1-&gt;单选；2-&gt;多选字典
                selectTypeOptions: [],
                // 属性录入方式：0-&gt;手工录入；1-&gt;从列表中选取字典
                inputTypeOptions: [],
                // 可选值列表，以逗号隔开字典
                inputListOptions: [],
                // 排序字段：最高的可以单独上传图片字典
                sortOptions: [],
                // 分类筛选样式：1-&gt;普通；1-&gt;颜色字典
                filterTypeOptions: [],
                // 检索类型；0-&gt;不需要进行检索；1-&gt;关键字检索；2-&gt;范围检索字典
                searchTypeOptions: [],
                // 相同属性产品是否关联；0-&gt;不关联；1-&gt;关联字典
                relatedStatusOptions: [],
                // 是否支持手动新增；0-&gt;不支持；1-&gt;支持字典
                handAddStatusOptions: [],
                // 属性的类型；0-&gt;规格；1-&gt;参数字典
                typeOptions: [],
                // 查询参数
                queryParams: {
                    productAttributeCategoryId : this.$route.query.id,
                    pageNum: 1,
                    pageSize: 10,
                    name: null,
                    filterType: null,
                    searchType: null,
                    type : this.$route.query.type,
                },
                // 表单参数
                form: {},
                // 表单校验
                rules: {
                    name: [
                      { required: true, message: "请输入属性名称", trigger: "blur"},
                      { max:20, message: "最多能输入20个字符", trigger: "blur" },
                      // { validator: checkEmpty}
                    ],
                  inputList: [
                    { required: true, message: "请输入可选值列表", trigger: "blur"},
                    { max:4000, message: "最多能输入4000个字符", trigger: "blur" }

          ],
                }
            };
        },
      beforeRouteLeave(to, from, next) {
        if (to.name === 'AttributeCate') {
          to.meta.isUseCache = true;
          from.meta.isUseCache = false;
        }
        next();
      },
      activated(){
        this.getParams();
        this.getList();
        this.getDicts("${column.dictType}").then(response => {
          this.idOptions = response.data;
        });
        this.getDicts("${column.dictType}").then(response => {
          this.nameOptions = response.data;
        });
        this.getDicts("shop_select_type").then(response => {
          this.selectTypeOptions = response.data;
        });
        this.getDicts("shop_input_type").then(response => {
          this.inputTypeOptions = response.data;
        });
        this.getDicts("${column.dictType}").then(response => {
          this.inputListOptions = response.data;
        });
        this.getDicts("${column.dictType}").then(response => {
          this.sortOptions = response.data;
        });
        this.getDicts("shop_attribute_filterType").then(response => {
          this.filterTypeOptions = response.data;
        });
        this.getDicts("shop_search_type").then(response => {
          this.searchTypeOptions = response.data;
        });
        this.getDicts("shop_related_status").then(response => {
          this.relatedStatusOptions = response.data;
        });
        this.getDicts("shop_hand_add_status").then(response => {
          this.handAddStatusOptions = response.data;
        });
        this.getDicts("shop_attribute_type").then(response => {
          this.typeOptions = response.data;
        });
      },
        created() {
            // this.getParams();
            // this.getList();
            // this.getDicts("${column.dictType}").then(response => {
            //     this.idOptions = response.data;
            // });
            // this.getDicts("${column.dictType}").then(response => {
            //     this.nameOptions = response.data;
            // });
            // this.getDicts("shop_select_type").then(response => {
            //     this.selectTypeOptions = response.data;
            // });
            // this.getDicts("shop_input_type").then(response => {
            //     this.inputTypeOptions = response.data;
            // });
            // this.getDicts("${column.dictType}").then(response => {
            //     this.inputListOptions = response.data;
            // });
            // this.getDicts("${column.dictType}").then(response => {
            //     this.sortOptions = response.data;
            // });
            // this.getDicts("shop_attribute_filterType").then(response => {
            //     this.filterTypeOptions = response.data;
            // });
            // this.getDicts("shop_search_type").then(response => {
            //     this.searchTypeOptions = response.data;
            // });
            // this.getDicts("shop_related_status").then(response => {
            //     this.relatedStatusOptions = response.data;
            // });
            // this.getDicts("shop_hand_add_status").then(response => {
            //     this.handAddStatusOptions = response.data;
            // });
            // this.getDicts("shop_attribute_type").then(response => {
            //     this.typeOptions = response.data;
            // });
        },
        methods: {
            getParams(){
                // this.queryParams.name = this.$route.query.name
                this.queryParams.type = this.$route.query.type
                this.queryParams.productAttributeCategoryId = this.$route.query.id
            },
            /** 查询商品属性参数列表 */
            getList() {
                this.loading = true;
              console.log("this.queryParams:" + JSON.stringify(this.queryParams))
                listAttribute(this.queryParams).then(response => {
                    this.attributeList = response.rows;
                    this.total = response.total;
                    this.loading = false;
                });
            },
            // ID字典翻译
            idFormat(row, column) {
                return this.selectDictLabel(this.idOptions, row.id);
            },
            // 商品属性分类id字典翻译
            productAttributeCategoryIdFormat(row, column) {
                return this.selectDictLabel(this.productAttributeCategoryIdOptions, row.productAttributeCategoryId);
            },
            // 规格名或者参数名字典翻译
            nameFormat(row, column) {
                return this.selectDictLabel(this.nameOptions, row.name);
            },
            // 属性选择类型：0-&gt;唯一；1-&gt;单选；2-&gt;多选字典翻译
            selectTypeFormat(row, column) {
                return this.selectDictLabel(this.selectTypeOptions, row.selectType);
            },
            // 属性录入方式：0-&gt;手工录入；1-&gt;从列表中选取字典翻译
            inputTypeFormat(row, column) {
                return this.selectDictLabel(this.inputTypeOptions, row.inputType);
            },
            // 可选值列表，以逗号隔开字典翻译
            inputListFormat(row, column) {
                return this.selectDictLabel(this.inputListOptions, row.inputList);
            },
            // 排序字段：最高的可以单独上传图片字典翻译
            sortFormat(row, column) {
                return this.selectDictLabel(this.sortOptions, row.sort);
            },
            // 分类筛选样式：1-&gt;普通；1-&gt;颜色字典翻译
            filterTypeFormat(row, column) {
                return this.selectDictLabel(this.filterTypeOptions, row.filterType);
            },
            // 检索类型；0-&gt;不需要进行检索；1-&gt;关键字检索；2-&gt;范围检索字典翻译
            searchTypeFormat(row, column) {
                return this.selectDictLabel(this.searchTypeOptions, row.searchType);
            },
            // 相同属性产品是否关联；0-&gt;不关联；1-&gt;关联字典翻译
            relatedStatusFormat(row, column) {
                return this.selectDictLabel(this.relatedStatusOptions, row.relatedStatus);
            },
            // 是否支持手动新增；0-&gt;不支持；1-&gt;支持字典翻译
            handAddStatusFormat(row, column) {
                return this.selectDictLabel(this.handAddStatusOptions, row.handAddStatus);
            },
            // 属性的类型；0-&gt;规格；1-&gt;参数字典翻译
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
                    productAttributeCategoryId: parseInt(this.$route.query.id),
                    name: null,
                    selectType: 0,
                    inputType: 0,
                    inputList: null,
                    sort: null,
                    filterType: 0,
                    searchType: 0,
                    relatedStatus: 0,
                    handAddStatus: 1,
                    type: parseInt(this.$route.query.type)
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
                this.single = selection.length!==1
                this.multiple = !selection.length
            },
            /** 异步查询所有商品类型 */
            getTypeList(){
                listTypeName().then(respose =>{
                    this.productAttributeCategoryIdOptions = respose.rows;
                })
            },
            /** 新增按钮操作 */
            handleAdd() {
                this.reset();
                this.getTypeList();
                this.open = true;
                this.title = "添加商品属性参数";
            },
            /** 修改按钮操作 */
            handleUpdate(row) {
                this.reset();
                this.getTypeList();
                const id = row.id || this.ids
                getAttribute(id).then(response => {
                    this.form = response.data;
                    this.open = true;
                    this.title = "修改商品属性参数";
                });
            },
            /** 提交按钮 */
            submitForm() {
              console.log("Ssss")
                this.$refs["form"].validate(valid => {
                  console.log(valid)
                    if (valid) {
                        if (this.form.id != null) {
                            updateAttribute(this.form).then(response => {
                                this.msgSuccess("修改成功");
                                this.open = false;
                                this.getList();
                            });
                        } else {
                            addAttribute(this.form).then(response => {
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
                const names = row.name || this.names;
                this.$confirm('是否确认删除商品属性名称为"' + names + '"的数据项?', "警告", {
                    confirmButtonText: "确定",
                    cancelButtonText: "取消",
                    type: "warning"
                }).then(function() {
                    return delAttribute(ids);
                }).then(() => {
                    this.getList();
                    this.msgSuccess("删除成功");
                })
            },
            /** 导出按钮操作 */
            handleExport() {
                const queryParams = this.queryParams;
                this.$confirm('是否确认导出所有商品属性参数数据项?', "警告", {
                    confirmButtonText: "确定",
                    cancelButtonText: "取消",
                    type: "warning"
                }).then(function() {
                    return exportAttribute(queryParams);
                }).then(response => {
                    this.download(response.msg);
                })
            }
        },
    };
</script>

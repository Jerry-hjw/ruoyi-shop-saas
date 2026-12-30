<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch">
      <el-form-item label="属性类型名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入属性类型名称"
          clearable
          size="small"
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
          v-hasPermi="['shop:attributeType:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['shop:attributeType:edit']"
        >修改</el-button>
      </el-col>
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="danger"-->
<!--          icon="el-icon-delete"-->
<!--          size="mini"-->
<!--          :disabled="multiple"-->
<!--          @click="handleDelete"-->
<!--          v-hasPermi="['shop:attributeType:remove']"-->
<!--        >删除</el-button>-->
<!--      </el-col>-->
      <el-col :span="1.5">
        <el-button
          :style="{ display: visibleExport }"
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['shop:attributeType:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="typeList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
<!--      <el-table-column fixed label="序号" width="80px" align="center"> <template scope="scope"> <span>{{scope.$index + 1}} </span> </template> </el-table-column>-->
      <el-table-column label="序号" align="center" prop="id"/>
      <el-table-column label="属性类型名称" align="center" prop="name" />
<!--      <el-table-column label="属性数量" align="center" prop="attributeCount"  />-->
<!--      <el-table-column label="参数数量" align="center" prop="paramCount"  />-->
      <el-table-column label="设置" align="center" >
        <template slot-scope="scope">
        <el-button size="mini" @click="gotolink(scope.row,0)">商品规格</el-button>
        <el-button size="mini" @click="gotolink(scope.row,1)">商品参数</el-button>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['shop:attributeType:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['shop:attributeType:remove']"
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

    <!-- 添加或修改产品属性分类对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules">
        <el-form-item label="属性类型名称" prop="name">
          <el-input v-model="form.name"  placeholder="请输入属性类型名称" style="width: 400px"/>
        </el-form-item>
<!--        <el-form-item label="属性数量" prop="attributeCount">-->
<!--          <el-input v-model="form.attributeCount" placeholder="请输入属性数量" />-->
<!--        </el-form-item>-->
<!--        <el-form-item label="参数数量" prop="paramCount">-->
<!--          <el-input v-model="form.paramCount" placeholder="请输入参数数量" />-->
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
    import { listType, getType, delType, addType, updateType, exportType } from "@/api/shop/attributeCate";

    export default {
        name: "attributeType",
        data() {
            return {
                //隐藏导出按钮
                visibleExport:'none',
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
                // 产品属性分类表格数据
                typeList: [],
                // 弹出层标题
                title: "",
                // 是否显示弹出层
                open: false,
                // ID字典
                idOptions: [],
                //多选框值
                handleSelection:[],
                // 属性类型名称字典
                nameOptions: [],
                // 属性数量字典
                attributeCountOptions: [],
                // 参数数量字典
                paramCountOptions: [],
                // 查询参数
                queryParams: {
                    pageNum: 1,
                    pageSize: 10,
                    name: null,
                },
                // 表单参数
                form: {},
                // 表单校验
                rules: {
                    name: [
                        { required: true, message: "属性类型名称不能为空和属性类型名称不能超过25个字符", trigger: "blur", max: 25 }
                    ],
                }
            };
        },
      activated() {
        if (!this.$route.meta.isUseCache) {
          this.getList();

          this.resetQuery();
        }
      },
      beforeRouteLeave(to, from, next) {
        if (from.name === 'AttributeCate') {
          from.meta.isUseCache = false;
        }
        next();
      },
        created() {
            // this.getList();
        },
        methods: {
            /** 查询产品属性分类列表 */
            getList() {
                this.loading = true;
                listType(this.queryParams).then(response => {
                    this.typeList = response.rows;
                    this.total = response.total;
                    this.loading = false;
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
                    name: null,
                    attributeCount: 0,
                    paramCount: 0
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
                this.ids = selection.map(item => item.id);
                this.names = selection.map(item => item.name);
                console.log("this.name:" + JSON.stringify(this.names));
                this.single = selection.length!==1
                this.multiple = !selection.length
                this.handleSelection = selection;
            },
            /** 新增按钮操作 */
            handleAdd() {
                this.reset();
                this.open = true;
                this.title = "添加产品属性分类";
            },
            /** 修改按钮操作 */
            handleUpdate(row) {
                this.reset();
                const id = row.id || this.ids
                getType(id).then(response => {
                    this.form = response.data;
                    this.open = true;
                    this.title = "修改产品属性分类";
                });
            },
            /** 提交按钮 */
            submitForm() {
                this.$refs["form"].validate(valid => {
                    if (valid) {
                        if (this.form.id != null) {
                            updateType(this.form).then(response => {
                                this.msgSuccess("修改成功");
                                this.open = false;
                                this.getList();
                            });
                        } else {
                            addType(this.form).then(response => {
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
                this.$confirm('是否确认删除属性类型名称为"' + names + '"的数据项?', "警告", {
                // let handleSelectionName="";
                // for (let i=0;i<this.handleSelection.length;i++){
                //   handleSelectionName+='['+this.handleSelection[i].name+']';
                // }
                // const name = row.name || handleSelectionName;
                // this.$confirm('是否确认删除属性类型名称为"' + name + '"的数据项?', "警告", {
                //     confirmButtonText: "确定",
                //     cancelButtonText: "取消",
                //     type: "warning"
                }).then(function() {
                    return delType(ids);
                }).then(() => {
                    this.getList();
                    this.msgSuccess("删除成功");
                })
            },
            /** 导出按钮操作 */
            handleExport() {
                const queryParams = this.queryParams;
                this.$confirm('是否确认导出所有产品属性分类数据项?', "警告", {
                    confirmButtonText: "确定",
                    cancelButtonText: "取消",
                    type: "warning"
                }).then(function() {
                    return exportType(queryParams);
                }).then(response => {
                    this.download(response.msg);
                })
            },
            //参数属性跳转方法
            gotolink(row,type){
                // this.$router.replace('/shop/Attribute')
                if (type === 0){
                  this.$router.push({
                    path:`attribute`,
                    query:{
                      id:row.id,
                      type:type
                    }
                  })
                }else {
                  this.$router.push({
                    path:`parameter`,
                    query:{
                      id:row.id,
                      type:type
                    }
                  })
                }

            }
        },

    };
</script>

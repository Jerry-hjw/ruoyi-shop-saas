<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="酒庄名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入酒庄名称"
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
          v-hasPermi="['shop:winery:add']"
        >新增
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table
      v-loading="loading"
      :data="wineryList"
      row-key="id"
      :default-expand-all="false"
      :tree-props="{children: 'children', hasChildren: 'hasChildren'}"
    >
      <el-table-column label="酒庄名称" prop="name" width="500px"/>
      <el-table-column label="酒庄英文名称" prop="englishName" width="500px"/>
      <el-table-column label="自定义编号" align="center" prop="code"/>
      <el-table-column label="级别" align="center" prop="level"/>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['shop:winery:edit']"
          >修改
          </el-button>
<!--          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['shop:winery:remove']"
            v-show="scope.row.level === 2"
          >删除
          </el-button>-->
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

    <!-- 添加或修改生产酒莊及系列编码对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="编码类型" prop="level">
          <el-select v-model="form.level" placeholder="请选择编码类型" filterable clearable class="input" @change="typeChange">
            <el-option
              v-for="dict in levelOptions"
              :key="dict.id"
              :label="dict.name"
              :value="dict.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="酒庄" prop="parentId" v-if="form.level==2">
          <el-select v-model="form.parentId" placeholder="请选择酒庄" filterable clearable class="input">
            <el-option
              v-for="dict in allParentWinery"
              :key="dict.id"
              :label="dict.code + ' - ' + dict.name"
              :value="dict.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入名称" class="input" clearable />
        </el-form-item>
        <el-form-item label="英文名称" prop="englishName" v-if="form.level==1">
          <el-input v-model="form.englishName" placeholder="请输入英文名称" clearable class="input"/>
        </el-form-item>
        <el-form-item label="编号" prop="code">
          <el-input v-model="form.code" placeholder="请输入编码" clearable class="input"/>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import {
  listWinery,
  getWinery,
  delWinery,
  addWinery,
  updateWinery,
  exportWinery,
  listAllParentWinery
} from '@/api/shop/winery'

export default {
  name: 'Winery',
  components: {},
  data() {
    const validateCode = (rule, value, callback) => {
      if (this.form.level === null || this.form.level === '') {
        return callback(new Error('编码类型不能为空'));
      }else if (this.form.level === 1) {
        if (!value) {
          return callback(new Error('编码不能为空'));
        }
        const re = /^[A-Z]{3}$/
        const rsCheck = re.test(value)
        if (!rsCheck) {
          callback(new Error('只能输入三位大写英文字母'))
        } else {
          callback()
        }

      }else if (this.form.level === 2) {
        if (!value) {
          return callback(new Error('编码不能为空'));
        }
        setTimeout(() => {
          if (value === '00' || value === '01' || value === '02' || value === '03' || value === '04' ||
            value === '05' || value === '06' || value === '07' || value === '08' || value === '09') {
            callback()
          }
          if (!Number(value)) {
            callback(new Error('只能输入两位正整数'))
          } else {
            const re = /^[0-9]*[1-9][0-9]*$/
            const rsCheck = re.test(value)
            if (!rsCheck) {
              callback(new Error('只能输入两位正整数'))
            } else if (Number(value) > 99 || Number(value) < 10) {
              callback(new Error('只能输入两位正整数'))
            } else {
              callback()
            }
          }
        }, 0)
      }
    }
    return {
      allParentWinery: [],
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
      // 生产酒莊及系列编码表格数据
      wineryList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        code: null,
        name: null,
        parentId: null,
        level: null,
        rfidCode: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        level:[
          { required: true, message:'酒庄类型不能为空', trigger: 'change' }
        ],
        code: [
          { required: true, validator: validateCode, trigger: 'blur' }
        ],
        name: [
          { required: true, message: '名称不能为空', trigger: 'blur' },
          { max: 50, message: '名称不能超过50个字符' }
        ],
        parentId: [
          { required: true, message: '酒庄不能为空', trigger: 'blur' }
        ]
      },
      levelOptions:[
        {
          id:1,
          name:"酒庄编码"
        },
        {
          id:2,
          name:"自定义编码"
        }
      ]
    }
  },
  created() {
    this.getList()
    this.initAllParentWinery()
  },
  methods: {
    initAllParentWinery() {
      listAllParentWinery().then(response => {
        this.allParentWinery = response.data
      })
    },
    /** 查询生产酒莊及系列编码列表 */
    getList() {
      this.loading = true
      listWinery(this.queryParams).then(response => {
        this.wineryList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        code: null,
        name: null,
        parentId: null,
        level: null,
        rfidCode: null,
        englishName:null
      }
      this.resetForm('form')
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm('queryForm')
      this.handleQuery()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset()
      this.form.level=1
      this.open = true
      this.title = '添加生产酒莊及系列编码'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getWinery(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改生产酒莊及系列编码'
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          const data = {
            level:this.form.level,
            name:this.form.name,
            englishName:this.form.englishName,
            code:this.form.code,
            parentId:this.form.level!=null?this.form.parentId:null
          }
          if (this.form.id != null) {
            data.id = this.form.id
            data.rfidCode = this.form.rfidCode
            updateWinery(data).then(response => {
              this.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            addWinery(data).then(response => {
              this.msgSuccess('新增成功')
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$confirm('是否确认删除【' + row.name + '】', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delWinery(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams
      this.$confirm('是否确认导出所有生产酒莊及系列编码数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportWinery(queryParams)
      }).then(response => {
        this.download(response.msg)
      })
    },
    typeChange(val) {
      console.log('val',val)
      if (val == 2) {
        this.form.englishName = null;
      }
      this.$nextTick(()=>{
        this.form.code = null
        this.$refs['form'].clearValidate('code');
      })
    },
  }
}
</script>
<style scoped>
.input{
  width:250px
}
</style>


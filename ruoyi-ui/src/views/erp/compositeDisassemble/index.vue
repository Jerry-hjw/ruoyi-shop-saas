<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="拆装单号" prop="id">
        <el-input
          v-model="queryParams.id"
          placeholder="请输入拆装单号"
          clearable
          size="small"
        />
      </el-form-item>
      <el-form-item label="仓库" prop="warehouseId">
        <el-select v-model="queryParams.warehouseId" placeholder="请选择仓库" size="small" filterable clearable>
          <el-option
            v-for="item in warehouseIdOptions"
            :key="item.key"
            :label="item.value"
            :value="parseInt(item.key)">
            <span style="float: left">{{ item.value }}</span>
            <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName}}</span>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="子仓库" prop="warehouseSubId">
        <el-select v-model="queryParams.warehouseSubId" filterable="" size="small" placeholder="请选择仓库">
          <el-option
            v-for="item in warehouseSubOptions"
            :key="item.key"
            :label="item.value"
            :value="parseInt(item.key)">
            <span style="float: left">{{ item.value }}</span>
            <span style="float: right; color: #8492a6; font-size: 11px">{{ item.typeName}}</span>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="审批状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择审批状态" clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="商品货号" prop="productCode">
        <el-input
          v-model="queryParams.productCode"
          placeholder="请输入商品货号"
          clearable
          size="small"
        />
      </el-form-item>
      <el-form-item label="RFID" prop="rfid">
        <el-input
          v-model="queryParams.rfid"
          placeholder="请输入RFID"
          clearable
          size="small"
        />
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
      <el-form-item label="商品名称" prop="productName">
        <el-input
          v-model="queryParams.productName"
          placeholder="请输入商品名称"
          clearable
          size="small"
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
          v-hasPermi="['erp:disassemble:add']"
        >新增拆装单
        </el-button>
      </el-col>
      <!--      <el-col :span="1.5">-->
      <!--        <el-button-->
      <!--          type="warning"-->
      <!--          icon="el-icon-download"-->
      <!--          size="mini"-->
      <!--          @click="handleExport"-->
      <!--          v-hasPermi="['erp:disassemble:export']"-->
      <!--        >导出-->
      <!--        </el-button>-->
      <!--      </el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="disassembleList" @selection-change="handleSelectionChange">
      <!--      <el-table-column type="selection" width="55" align="center"/>-->
      <el-table-column label="拆装单号" align="center" prop="id" width="80px"/>
      <el-table-column label="商品名称" align="center" prop="productName" width="250px">
        <template slot-scope="scope">
          <span  style="white-space: pre-wrap">{{scope.row.productName}}</span >
        </template>
      </el-table-column>
      <el-table-column label="仓库" align="center" prop="warehouseId" width="120px" :formatter="warehouseIdFormat" />
      <el-table-column label="子仓库" align="center" prop="warehouseSubId" width="120px" :formatter="warehouseSubIdFormat"/>
      <el-table-column label="规格名称" align="center" prop="skuName"/>
      <el-table-column label="RFID" align="center" prop="rfid" width="250px"/>
      <el-table-column label="商品货号" align="center" prop="productCode" width="200px"/>
      <el-table-column label="审批状态" align="center" prop="status" width="80px">
        <template slot-scope="scope">
          {{ scope.row.status | formatCompositeDisassembleEnum }}
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" width="350px"/>
      <el-table-column label="创建时间" align="center" prop="createTime" sortable width="150px">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="150px">
        <template slot-scope="scope">
          <!--          <el-button-->
          <!--            size="mini"-->
          <!--            type="text"-->
          <!--            icon="el-icon-edit"-->
          <!--            @click="handleUpdate(scope.row)"-->
          <!--            v-hasPermi="['erp:disassemble:edit']"-->
          <!--          >修改-->
          <!--          </el-button>-->

          <!-- 审核状态：【-1】已取消；【0】待审核；【1】审核通过；【2】已拒绝；【3】已完成 -->
          <!--          <el-button-->
          <!--            v-if="scope.row.status === 3 || scope.row.status === 1"-->
          <!--            size="mini"-->
          <!--            type="text"-->
          <!--            icon="el-icon-view"-->
          <!--            @click="handleView(scope.row)"-->
          <!--          >查看仓库商品列表-->
          <!--          </el-button>-->
          <el-button
            v-if="scope.row.status === 0"
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="openApprove(scope.row)"
            v-hasPermi="['erp:disassemble:approve']"
          >审批
          </el-button>
          <el-button
            v-if="scope.row.status === 0"
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['erp:disassemble:remove']"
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

    <!-- 添加或修改复合商品拆装单对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="70px">
        <el-form-item label="复合商品">
          <el-input v-model="form.productName"
                    placeholder="请输入复合商品"
                    clearable
                    @clear="reset"
                    @focus="selectCompositeProduct"
          />
        </el-form-item>
        <el-form-item label="RFID">
          <el-input v-model="form.rfid" disabled/>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 审核弹出框 -->
    <el-dialog title="复合商品拆装审批" :visible.sync="approveOpen" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="auto">
        <el-form-item label="复合商品">
          <el-input v-model="form.productName" placeholder="请输入复合商品" disabled/>
        </el-form-item>
        <el-form-item label="仓库">
          <el-input v-model="form.warehouseName"  disabled/>
        </el-form-item>
        <el-form-item label="子仓库">
          <el-input v-model="form.warehouseSubName" disabled/>
        </el-form-item>
        <el-form-item label="商品货号">
          <el-input v-model="form.productCode" placeholder="请输入复合商品" disabled/>
        </el-form-item>
        <el-form-item label="RFID">
          <el-input v-model="form.rfid" disabled/>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            :autosize="{ minRows: 4, maxRows: 6}"
            placeholder="请输入内容"
          >
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="success" @click="handleApprove(1)" v-preventReClick>通 过</el-button>
        <el-button type="danger" @click="handleApprove(2)" v-preventReClick>拒 绝</el-button>
      </div>
    </el-dialog>

    <el-dialog title="复合商品选择" :visible.sync="productRfidOpen" append-to-body width="80%">
      <composite-product-rfid-components @selected-object="handleSelectedObject" :key="timer"/>
      <span slot="footer" class="dialog-footer"/>
    </el-dialog>

    <!-- 查看RFID列表 -->
    <el-dialog title="复合商品拆装列表" :visible.sync="singleProductRfidOpen" append-to-body width="70%">
      <product-rfid-components v-if="singleProductRfidOpen" type="composite" :detail="detail"/>
      <span slot="footer" class="dialog-footer"/>
    </el-dialog>

  </div>
</template>

<script>
import {
  listDisassemble,
  getDisassemble,
  delDisassemble,
  addDisassemble,
  updateDisassemble,
  exportDisassemble, approveDisassemble
} from '@/api/erp/disassemble'
import productRfidComponents from '@/views/erp/components/productRfidListComponents'
import { ErpCompositeDisassembleStatusEnum } from '@/enums/erp/ErpCompositeDisassembleEnum'
import compositeProductRfidComponents
  from '@/views/erp/compositeDisassemble/components/compositeProductRfidListComponents'
import {listWarehouse} from "@/api/erp/warehouse";
import {listWarehouseSub} from "@/api/erp/warehouseSub";

export default {
  name: 'Disassemble',
  components: {
    compositeProductRfidComponents,
    productRfidComponents
  },
  data() {
    return {
      dateRange: [],
      detail: {
        id: Number,
        productId: Number,
        productName: String,
        productSkuName: String
      },
      timer: new Date().getTime(),
      productRfidOpen: false,
      singleProductRfidOpen: false,
      statusOptions: ErpCompositeDisassembleStatusEnum,
      // 遮罩层
      loading: true,
      warehouseIdOptions: [],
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
      // 复合商品拆装单表格数据
      disassembleList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      approveOpen: false,
      // 仓库ID字典
      idOptions: [],
      //子仓库字典
      warehouseSubOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        warehouseId:'',
        warehouseSubId:'',
        id: '',
        productCode: '',
        rfid: '',
        productName: '',
      },
      //仓库类型
      warehouseTypeOptions:[
        {
          value:0,
          label:'保税仓'
        },
        {
          value:1,
          label:'国内仓'
        },
        {
          value:2,
          label:'海外仓'
        }
      ],
      // 表单参数
      form: {
        productName: '',
        warehouseName:'',
        warehouseSubName:'',
        rfid: '',
        remark: ''
      },
      // 表单校验
      rules: {
        remark: [
          { max: 100, message: '最大不能超过100个字符', trigger: 'blur' }
        ]
      }
    }
  },
  created() {

    //获取仓库类型
    this.getDicts("sys_warehouse_type").then(response => {
      this.warehouseTypeOptions = response.data;
      //获取仓库列表
      this.getWarehouseOptions(this.warehouseTypeOptions);
    });
    this.getList()
  },
  filters: {
    formatCompositeDisassembleEnum(code) {
      for (const o of ErpCompositeDisassembleStatusEnum) {
        if (o.code === code) {
          return o.name
        }
      }
    }
  },
  methods: {
    handleSelectedObject(o) {
      console.log('handleSelectedObject', o)
      this.form.productName = o.productName
      this.form.rfid = o.rfid
      this.productRfidOpen = o.productRfidOpen
    },
    selectCompositeProduct() {
      this.timer = new Date().getTime()
      this.productRfidOpen = true
    },
    /** 查询复合商品拆装单列表 */
    getList() {
      this.loading = true
      listDisassemble(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
        console.log('listDisassemble getList', response.rows)
        this.disassembleList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    getWarehouseOptions(warehouseTypeOptions){
      var warehouseQueryParams = {pageNum:0, pageSize:99999999};
      listWarehouse(warehouseQueryParams).then(response => {
        var warehouseList = response.rows;
        var len = warehouseList.length;
        var optionObj = null;
        var optionArr = [];
        var enableArr = [];
        for (var i=0;i<len;i++) {
          optionObj = {};
          optionObj.key = warehouseList[i].id;
          optionObj.value = warehouseList[i].name;
          optionObj.type = warehouseList[i].type;
          for (var a=0;a < warehouseTypeOptions.length; a++) {
            if (warehouseTypeOptions[a].dictValue == optionObj.type) {
              optionObj.typeName = warehouseTypeOptions[a].dictLabel;
            }
          }
          if (warehouseList[i].status == 1) {//有效
            enableArr.push(optionObj);
          }
          optionArr.push(optionObj);
        }
        this.enableWarehouseIdOptions = enableArr;
        this.warehouseIdOptions = optionArr;
        this.getWarehouseSubOptions(this.warehouseIdOptions);
      });
    },
    getWarehouseSubOptions(warehouseIdOptions) {
      let queryParam = {pageNum : 1, pageSize : 999999};
      listWarehouseSub(queryParam).then(response => {
        const warehouseSubList = response.rows;
        const len = warehouseSubList.length;
        let optionObj = null;
        const optionArr = [];
        this.warehouseSubOptions = [];
        if (len > 0) {
          for (let i = 0; i < len; i++) {
            optionObj = {};
            optionObj.key = warehouseSubList[i].id;
            optionObj.value = warehouseSubList[i].name;
            optionObj.warehouseId = warehouseSubList[i].warehouseId;
            for (let a = 0; a < warehouseIdOptions.length; a++) {
              if (warehouseIdOptions[a].key === warehouseSubList[i].warehouseId) {
                optionObj.typeName = warehouseIdOptions[a].value
              }
            }
            optionArr.push(optionObj);
          }
          this.warehouseSubOptions = optionArr;
        }
      })
    },
    // 仓库ID字典翻译
    warehouseIdFormat(row, column) {
      if (this.warehouseIdOptions){
        let len = this.warehouseIdOptions.length;
        for (let i=0;i<len;i++){
          if (this.warehouseIdOptions[i].key == row.warehouseId){
            return this.warehouseIdOptions[i].value;
          }
        }
        return row.warehouseId;
      }

      return this.selectDictLabel(this.warehouseIdOptions, row.warehouseId);
    },
    // 子仓库ID字典翻译
    warehouseSubIdFormat(row, column) {
      if (this.warehouseSubOptions){
        let len = this.warehouseSubOptions.length;
        for (let i=0;i<len;i++){
          if (this.warehouseSubOptions[i].key == row.warehouseSubId){
            return this.warehouseSubOptions[i].value;
          }
        }
        return row.warehouseSubId;
      }

      return this.selectDictLabel(this.warehouseIdOptions, row.warehouseId);
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.form = {
        productName: null,
        rfid: null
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
      this.dateRange = []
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
      this.open = true
      this.title = '添加复合商品拆装单'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getDisassemble(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改复合商品拆装单'
      })
    },
    openApprove(row) {
      this.reset()
      this.form.id = row.id
      this.form.productName = row.productName
      this.form.warehouseName = row.warehouseName
      this.form.warehouseSubName = row.warehouseSubName
      this.form.rfid = row.rfid
      this.form.productCode = row.productCode
      this.approveOpen = true
    },
    handleApprove(status) {
      let message
      if (status === 1) {
        message = '审核成功'
      } else {
        message = '已拒绝'
      }

      this.$refs['form'].validate((valid) => {
        if (valid) {
          this.form.status = status
          approveDisassemble(this.form).then(response => {
            this.msgSuccess(message)
            this.approveOpen = false
            this.getList()
          })
        }
      })
    },
    /** 提交按钮 */
    submitForm() {
      if (!this.form.rfid || this.form.rfid === '') {
        this.msgInfo('请选择复合商品')
        return
      }
      addDisassemble(this.form).then(response => {
        this.msgSuccess('新增成功')
        this.open = false
        this.getList()
      })
    },
    handleView(row) {
      /*        id: Number,
        productId: Number,
        productName: String,
        productSkuName: String
      * */
      this.detail.id = row.id
      this.detail.productId = row.compositeProductId
      this.detail.productName = row.productName
      this.detail.productSkuName = row.skuName
      this.singleProductRfidOpen = true
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$confirm('是否确认删除【' + row.productName + ' ' + row.rfid + '】的拆装单', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delDisassemble(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams
      this.$confirm('是否确认导出所有复合商品拆装单数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportDisassemble(queryParams)
      }).then(response => {
        this.download(response.msg)
      })
    }
  }
}
</script>

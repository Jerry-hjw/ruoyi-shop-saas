<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="仓库名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入仓库名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="仓库类型" prop="type">
        <el-select v-model="queryParams.type" placeholder="请选择仓库类型" clearable size="small">
          <el-option
            v-for="dict in typeOptions"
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
      <el-form-item label="创建时间" prop="createTime" label-width="100">
        <el-date-picker
          v-model="createTimeDaterange"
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
          v-hasPermi="['erp:warehouse:add']"
        >新增</el-button>
      </el-col>

	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="warehouseList" @selection-change="handleSelectionChange">
      <!-- <el-table-column type="selection" width="55" align="center" /> -->
      <el-table-column label="仓库编号" align="center" prop="id" width="80" />
      <el-table-column label="仓库名称" align="center" prop="name" />
      <el-table-column label="仓库地址" align="center" prop="address" />
      <el-table-column label="联系人" align="center" prop="contactsName" />
      <el-table-column label="联系电话" align="center" prop="contactsTel" />
      <!-- <el-table-column label="仓库描述" align="center" prop="remark" /> -->
      <el-table-column label="Email" align="center" prop="email" />
      <el-table-column label="仓库类型" align="center" prop="type" :formatter="typeFormat" />
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat" />
      <el-table-column label="创建时间" align="center" prop="createTime" >
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['erp:warehouse:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            v-if="isShow(scope.row)"
            @click="handleUpdateArea(scope.row)"
            v-hasPermi="['erp:warehouse:edit']" >
            {{scope.row.type == 2 ? "提货地区" : "配送地区"}}
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            v-if="false"
            @click="handleDelete(scope.row)"
            v-hasPermi="['erp:warehouse:remove']"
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

    <!-- 添加或修改仓库对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="仓库名称" prop="name" >
          <el-input v-model="form.name" placeholder="请输入仓库名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="仓库类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择仓库类型">
            <el-option
              v-for="dict in typeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="parseInt(dict.dictValue)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="仓库编码" prop="code" v-text="">
          <el-input v-model="form.code" placeholder="请输入仓库编码" maxlength="2" :disabled="this.title === '修改仓库'"/>
        </el-form-item>
        <el-form-item label="联系人" prop="contactsName" >
          <el-input v-model="form.contactsName" placeholder="请输入联系人" maxlength="100" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactsTel" >
          <el-input v-model="form.contactsTel" placeholder="请输入联系电话" maxlength="100" />
        </el-form-item>
        <el-form-item label="Email" prop="email" >
          <el-input v-model="form.email" placeholder="请输入Email" maxlength="1000" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio
              v-for="dict in statusOptions"
              :key="dict.dictValue"
              :label="parseInt(dict.dictValue)"
            >{{dict.dictLabel}}</el-radio>
          </el-radio-group>
        </el-form-item>
         <el-form-item label="仓库地址" prop="addresss" >
          <el-input type="textarea" v-model="form.address" placeholder="请输入仓库地址" maxlength="300" />
        </el-form-item>
        <el-form-item label="仓库描述" prop="remark" >
          <el-input type="textarea" v-model="form.remark" placeholder="请输入仓库描述" maxlength="200" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>


    <!-- 配送地区弹出框 -->
    <el-dialog :title="warehouseAreaTitle" :visible.sync="warehouseAreaOpen" width="700px" append-to-body>
      <template>
        <el-transfer v-model="warehouseAreaList" :data="areaOptions"
          :props="{key: 'id', label: 'name'}"
          :button-texts="[ '撤消', '选中']"
          :titles="['地区', '已选地区']"
          filterable
          :filter-method="filterArea"
          filter-placeholder="搜索地区"
        >
        </el-transfer>
      </template>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitWarehouseArea">保 存</el-button>
        <el-button @click="cancelWarehouseArea">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog :title="warehouseAreaTitle" :visible.sync="overseaWarehouseOpen" width="400px" append-to-body>
      <el-form  :model="takeAreaForm" label-width="140px">
        <el-form-item prop="takeAreaId" label="提货地区">
          <el-select v-model="takeAreaForm.takeAreaId" placeholder="请选择提货地区">
            <el-option
                v-for="item in takeAreaOptions"
                :key="item.id"
                :label="item.name"
                :value="parseInt(item.id)"
              />
          </el-select>
        </el-form-item>
        <el-form-item prop="isMainWarehouse" label="是否是主提货地区" >
           <el-radio-group v-model="takeAreaForm.isMainWarehouse">
            <el-radio :label="1">是</el-radio>
            <el-radio :label="0">否</el-radio>
           </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="saveTakeArea">保 存</el-button>
        <el-button @click="cancelOversea">取 消</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import { listWarehouse, getWarehouse, delWarehouse, addWarehouse, updateWarehouse, exportWarehouse, getProvinceList,
getWarehouseArea, saveWarehouseArea, listUnuseArea, listTakeArea,saveTakeArea,
getTakeAreaByWarehouseId } from "@/api/erp/warehouse";
import {getConfigValue} from "@/api/system/config";

export default {
  name: "WarehouseIndex",
  components: {
  },
  data() {
    return {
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
      // 仓库表格数据
      warehouseList: [],
      //加盟商仓库ID
      franchiseeWarehouseId:null,
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 配送地区弹出层
      warehouseAreaOpen : false,
      //海外仓提货地区
      overseaWarehouseOpen: false,
      takeAreaForm : {warehouseId: null, takeAreaId:null, isMainWarehouse: 0},
      //操作行ID
      selectedId: null,
      // 仓库配送地区列表
      warehouseAreaList : [],
      // 配送地区仓库标题
      warehouseAreaTitle : null,
      createTimeDaterange: [],
      // 地区字典
      areaOptions: [],
      //未被仓库绑定的地区
      unuseAreaOptions: [],
      // 仓库类型：0->国内仓；1->保税仓；2->海外仓字典
      typeOptions: [],
      // 状态：0->停用；1->有效字典
      statusOptions: [],
      //提货地区选项
      takeAreaOptions:[],
      // 创建时间字典
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: null,
        areaId: null,
        type: null,
        status: null,
        createTimeBegin: null,
        createTimeEnd : null,
        code: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
         name: [{required:true, message: '请输入仓库名称', trigger:'blur'}],
         type: [{required:true, message: '请选择仓库类型', trigger:'blur'}],
         code: [{required:true, message: '请输入仓库编码', trigger:'blur'},{min: 2, max: 2, message: '编码只能为 2 个字符', trigger: 'change'}],
         // email: [{type: 'email', message:'Email 格式不对', trigger: 'blur'}]
      }
    };
  },
  created() {
    this.getList();

    this.getDicts("sys_warehouse_type").then(response => {
      this.typeOptions = response.data;
    });
    this.getDicts("sys_warehouse_status").then(response => {
      this.statusOptions = response.data;
    });

    //获取加盟商id
    getConfigValue('franchisee.warehouse.id').then(response=>{
      console.log('getConfigKeyUnverified',response.msg)
      this.franchiseeWarehouseId = response.msg
    })

    this.getAreaOptions();
    //获取提货地区列表
    listTakeArea(null).then(response =>{
       this.takeAreaOptions = response.rows;
    });
  },
  methods: {
    /** 查询仓库列表 */
    getList() {
      this.loading = true;
      var timeRangeObj = {};
       timeRangeObj = this.addDateRange(timeRangeObj, this.createTimeDaterange);
      this.queryParams.createTimeBegin = timeRangeObj.beginTime;
      this.queryParams.createTimeEnd = timeRangeObj.endTime;
      listWarehouse(this.queryParams).then(response => {
        this.warehouseList = response.rows;
        console.log("this.warehouseList",this.warehouseList)
        this.total = response.total;
        this.loading = false;
      });
    },

    isShow(row){
       if (row.type == 1 && row.id == this.franchiseeWarehouseId){
        return false
      }else {
         return true
       }
    },
    /** 省份列表 */
    getAreaOptions(){
        getProvinceList().then(response => {

          var keyArr = Object.keys(response.data);
          var valueArr = Object.values(response.data);
          var areaLen = keyArr.length;
          var areaObj = {};
          this.areaOptions = [];
          for (var i = 0; i < areaLen; i ++) {
            areaObj = {};
            areaObj.id = keyArr[i];
            areaObj.name =  valueArr[i];
            this.areaOptions.push(areaObj);
          }
        });
    },
    // 创建时间字典翻译
    idFormat(row, column) {
      return row.id;
    },
    // 地区format
    areaFormat(row, column) {
      var keyArr = Object.keys(this.areaOptions);
      var valueArr = Object.values(this.areaOptions);
      var areaLen = keyArr.length;
      for (var i = 0; i < areaLen; i ++) {
        if (keyArr[i] == row.areaId) {
          return valueArr[i];
        }
      }
      return '';
    },
    // 仓库类型：0->国内仓；1->保税仓；2->海外仓字典翻译
    typeFormat(row, column) {
      return this.selectDictLabel(this.typeOptions, row.type);
    },
    // 状态：0->停用；1->有效字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    // 创建时间字典翻译
    createTimeFormat(row, column) {
      return row.createTime;
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    cancelWarehouseArea(){
      this.warehouseAreaOpen = false;
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        name: null,
        areaId: null,
        remark: null,
        type: null,
        status: 0,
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
      this.handleQuery();
      this.createTimeDaterange = [];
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
      this.title = "添加仓库";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids;
      getWarehouse(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改仓库";
      });
    },
    /** 配送地区按钮操作 */
    handleUpdateArea(row) {
      if (row.type ==2) {//海外仓

           getTakeAreaByWarehouseId(row.id).then(response =>{
             this.warehouseAreaTitle = row.name + ' 提货地区';
              console.log('take area info ', response);
             if(response.data) {
                this.takeAreaForm.id = response.data.id;
                this.takeAreaForm.warehouseId = row.id;
                this.takeAreaForm.takeAreaId = response.data.takeAreaId;
                this.takeAreaForm.isMainWarehouse = response.data.isMainWarehouse;
             } else {
                this.takeAreaForm.id = null;
                this.takeAreaForm.warehouseId = row.id;
                this.takeAreaForm.takeAreaId = null;
                this.takeAreaForm.isMainWarehouse = 0;
             }
             this.overseaWarehouseOpen=true;



           });
           return;
      }
      const id = row.id || this.ids;
      this.selectedId = row.id;

      var that = this;

      var queryObj = {};
      queryObj.warehouseType = row.type;
      queryObj.level = 1;//只选择省一级地区
      listUnuseArea(queryObj).then(response => {

          var keyArr = Object.keys(response.data);
          var valueArr = Object.values(response.data);
          var areaLen = keyArr.length;
          var areaObj = {};
          that.unuseAreaOptions = [];
          for (var i = 0; i < areaLen; i ++) {
            areaObj = {};
            areaObj.id = keyArr[i];
            areaObj.name =  valueArr[i];
            that.unuseAreaOptions.push(areaObj);
          }


          for (var i=0; i< that.areaOptions.length;i++) {
            that.areaOptions[i].disabled  = true;
            for (var idx=0; idx< that.unuseAreaOptions.length;idx++) {
              if(that.areaOptions[i].id === that.unuseAreaOptions[idx].id) {
                 that.areaOptions[i].disabled = false;
              }
            }
          }
          getWarehouseArea(that.selectedId).then(response2 => {
            that.warehouseAreaTitle = row.name + ' 配送地区';
            that.warehouseAreaOpen = true;

            that.warehouseAreaList = [];
            var listArea = response2.data;
            var areaListLen = listArea.length;
            for (var i=0; i < areaListLen; i++) {
                that.warehouseAreaList.push(listArea[i].id + '');//ID需转为string ,否则不会选中
            }
            for (var ia=0; ia < that.areaOptions.length;ia++) {
               for (var ic=0; ic < areaListLen; ic++) {
                  if(that.areaOptions[ia].disabled == true
                     && that.areaOptions[ia].id == listArea[ic].id) {
                    that.areaOptions[ia].disabled = false;
                  }
                }
            }

          });

      });




    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateWarehouse(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addWarehouse(this.form).then(response => {
              this.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    // 保存配送地区
    submitWarehouseArea() {
       var warehouseArea = {};
       warehouseArea.warehouseId = this.selectedId;
       warehouseArea.areaIdList = this.warehouseAreaList;
       saveWarehouseArea(warehouseArea).then(response => {
          this.msgSuccess("修改成功");
          this.warehouseAreaOpen = false;
          //this.getList();
        });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm('是否确认删除仓库名称为"' + row.name + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delWarehouse(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有仓库数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportWarehouse(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    },
    //过滤地区
    filterArea(query, item){
      return item.name.indexOf(query) > -1;
    },
    saveTakeArea(){
      if (this.takeAreaForm.takeAreaId == null){
        this.msgInfo('请选择提货地区');
        return;
      }

        saveTakeArea(this.takeAreaForm).then(response => {
          this.msgSuccess("修改成功");
          this.overseaWarehouseOpen = false;
        });
    },
    cancelOversea(){
      this.overseaWarehouseOpen = false;
    }

  }
};
</script>

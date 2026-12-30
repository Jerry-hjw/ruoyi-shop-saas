<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="商品名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入商品名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
<!--      <el-form-item label="限时购ID" prop="seckillTimeId">-->
<!--        <el-input-->
<!--          v-model="queryParams.seckillTimeId"-->
<!--          placeholder="请输入限时购ID"-->
<!--          clearable-->
<!--          size="small"-->
<!--          @keyup.enter.native="handleQuery"-->
<!--        />-->
<!--      </el-form-item>-->
<!--      <el-form-item label="默认价格ID " prop="showPriceSkuId">-->
<!--        <el-input-->
<!--          v-model="queryParams.showPriceSkuId"-->
<!--          placeholder="请输入默认价格ID "-->
<!--          clearable-->
<!--          size="small"-->
<!--          @keyup.enter.native="handleQuery"-->
<!--        />-->
<!--      </el-form-item>-->
<!--      <el-form-item>-->
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
<!--      </el-form-item>-->
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['shop:secondkillProduct:add']"
          :disabled="auditStatus != 0"
        >新增商品</el-button>
      </el-col>
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="success"-->
<!--          icon="el-icon-edit"-->
<!--          size="mini"-->
<!--          :disabled="single"-->
<!--          @click="handleUpdate"-->
<!--          v-hasPermi="['shop:secondkillProduct:edit']"-->
<!--        >修改</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="danger"-->
<!--          icon="el-icon-delete"-->
<!--          size="mini"-->
<!--          :disabled="multiple"-->
<!--          @click="handleDelete"-->
<!--          v-hasPermi="['shop:secondkillProduct:remove']"-->
<!--        >删除</el-button>-->
<!--      </el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="secondkillProductList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="ID" align="center" prop="id" v-if="false"/>
      <el-table-column label="排序" align="center" prop="sort">
        <template slot-scope="scope"><el-input-number v-model="scope.row.sort" style="width: 100px" :min="0" :max="10000" controls-position="right" @change="sortChange(scope.row)" :disabled="auditStatus != 0"/></template>
      </el-table-column>
      <el-table-column label="图片" align="center" prop="pic">
        <template slot-scope="scope">
          <span>
            <el-image style="width:180px;height:100px;" :src="getFilePath(scope.row.pic)">
               <div slot="error" class="image-slot">
                <img style="width: 100px" :src="defaultImageUrl">
              </div>
            </el-image>
          </span>
        </template>
      </el-table-column>
      <el-table-column label="商品名称" align="center" prop="name" />
      <el-table-column label="默认价格" align="center" prop="price" />
      <el-table-column label="状态" align="center" prop="shelfStatus" >
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.shelfStatus"
            active-value="1"
            inactive-value="0"
            :disabled="switchDisabled"
            @change="handleShelfStatusChange(scope.row)"
          ></el-switch>
        </template>
      </el-table-column>
<!--      <el-table-column label="审核状态" align="center" prop="auditStatus" :formatter="auditStatusFormat"/>-->
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['shop:secondkillProduct:edit']"
          >{{auditStatus != 0 ? '查看':'修改'}}</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['shop:secondkillProduct:remove']"
            :disabled="auditStatus != 0"
          >删除</el-button>
<!--          <el-button-->
<!--            size="mini"-->
<!--            type="text"-->
<!--            icon="el-icon-view"-->
<!--            @click="handleView(scope.row.id)"-->
<!--            v-hasPermi="['market:activity:details']"-->
<!--          >查看</el-button>-->
<!--          <el-button-->
<!--            size="mini"-->
<!--            type="text"-->
<!--            icon="el-icon-edit"-->
<!--            v-hasPermi="['shop:secondkillProduct:edit']"-->
<!--            @click="handleOpen(scope.row)"-->
<!--            v-if="scope.row.auditStatus == 0"-->
<!--          >审核</el-button>-->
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

    <!-- 添加或修改秒杀活动产品对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
<!--      <el-form ref="form" :model="form" :rules="rules" label-width="80px">-->
<!--        <el-form-item label="产品ID" prop="productId">-->
<!--          <el-input v-model="form.productId" placeholder="请输入产品ID" />-->
<!--        </el-form-item>-->
<!--        <el-form-item label="限时购ID" prop="seckillTimeId">-->
<!--          <el-input v-model="form.seckillTimeId" placeholder="请输入限时购ID" />-->
<!--        </el-form-item>-->
<!--        <el-form-item label="默认价格ID " prop="showPriceSkuId">-->
<!--          <el-input v-model="form.showPriceSkuId" placeholder="请输入默认价格ID " />-->
<!--        </el-form-item>-->
<!--      </el-form>-->
      <div style="transform: translate(23%, 23%)">
        <el-button type="primary" @click="submitForm(1)" v-preventReClick>审核通过</el-button>
        <el-button @click="submitForm(2)">审核不通过</el-button>
      </div>
    </el-dialog>

    <el-dialog title="新增产品" :visible.sync="isOpenAdd" append-to-body width="100%" @close="refreshPage()">
      <add-product :aId="seckillTimeId" @refreshPage="refreshPage"></add-product>
    </el-dialog>
    <el-dialog title="修改产品" :visible.sync="isOpenEdit" append-to-body width="100%" @close="refreshPage()">
      <edit-product :pId="pId" @refreshPage="refreshPage" :auditStatus="auditStatus"></edit-product>
    </el-dialog>
    <el-dialog title="查看产品" :visible.sync="isOpenSearch" append-to-body width="100%">
      <search-product :pId="pId"></search-product>
    </el-dialog>
  </div>
</template>

<script>
  import { listSecondkillProduct, getSecondkillProduct, delSecondkillProduct, addSecondkillProduct,
    updateSecondkillProduct, exportSecondkillProduct, changeSort, changeShelfStatus } from "@/api/shop/secondkillProduct";
  import AddProduct from "@/views/shop/secondkillActivity/components/secondkillActivityTimeAddProduct.vue";
  import EditProduct from "@/views/shop/secondkillActivity/components/secondkillActivityTimeEditProduct.vue";
  import SearchProduct from "@/views/shop/secondkillActivity/components/secondkillActivityTimeSearchProduct.vue";
  import { getSecondkillActivity } from "@/api/shop/secondkillActivity";
  import { getSecondkillActivityTime } from "@/api/shop/secondkillActivityTime";
  import defaultIcon from "@/assets/default_images/load_failure.jpg"

  export default {
    name: "SecondkillProduct",
    components: {
      AddProduct,
      EditProduct,
      SearchProduct
    },
    data() {
      return {
        auditStatus: 0,
        defaultImageUrl: defaultIcon,
        // 遮罩层
        loading: true,
        seckillTimeId: 0,
        pId: 0,
        isOpenAdd: false,
        isOpenEdit: false,
        isOpenSearch: false,
        // 选中数组
        ids: [],
        names: [],
        auditForm: {},
        // 非单个禁用
        single: true,
        // 非多个禁用
        multiple: true,
        // 显示搜索条件
        showSearch: true,
        // 总条数
        total: 0,
        // 秒杀活动产品表格数据
        secondkillProductList: [],
        // 状态字典
        statusOptions: [],
        auditStatusOptions: [
          {dictValue: 0,dictLabel: '未审核'},
          {dictValue: 1,dictLabel: '审核通过'},
          {dictValue: 2,dictLabel: '审核不通过'}
        ],
        // 弹出层标题
        title: "",
        // 是否显示弹出层
        open: false,
        // ID字典
        idOptions: [],
        // 产品ID字典
        productIdOptions: [],
        // 限时购ID字典
        seckillTimeIdOptions: [],
        // 默认价格ID 字典
        showPriceSkuIdOptions: [],
        // 创建时间字典
        createTimeOptions: [],
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          productId: null,
          seckillTimeId: null,
          showPriceSkuId: null,
        },
        // 表单参数
        form: {},
        // 表单校验
        rules: {
        },
        switchDisabled: true,
      };
    },
    beforeRouteLeave (to, from, next) {
      if (to.name === 'secondkillActivityTime'){
        to.meta.isUseCache = true;
      }
      next();
    },
    created() {
      this.seckillTimeId = this.$route.params.id;
      this.getList();
      getSecondkillActivityTime(this.seckillTimeId).then(response => {
        if (response.data.status === '2') {
          this.switchDisabled = false;
        }
        const activityId = response.data.activityId;
        getSecondkillActivity(activityId).then(response => {
          this.auditStatus = response.data.auditStatus;
          console.log("auditStatus:" + this.auditStatus);
        })

      })
      this.getDicts("shop_product_publish_status").then(response => {
        this.statusOptions = response.data;
      });
    },
    methods: {
      handleOpen(row) {
        this.open = true;
        getSecondkillProduct(row.id).then(response => {
          this.auditForm = response.data;
        })
      },
      refreshPage() {
        this.isOpenAdd = false;
        this.isOpenEdit = false;
        this.getList();
      },
      handleView(id) {
        // this.$router.push({
        //   path: `/secondkillActivity/secondkillActivityTimeSearchProduct/${id}`
        // })
        this.pId = id;
        this.isOpenSearch = true;
      },
      sortChange(row) {
        let sort = row.sort;
        const id = row.id;
        if (sort == undefined || sort == null || typeof sort == "undefined") {
          this.msgError("排序不能为空");
          return;
        }
        changeSort(id, sort)
      },
      getFilePath(data) {
        return data?process.env.VUE_APP_BASE_API + data:null;
      },
      // 状态字典翻译
      statusFormat(row, column) {
        return this.selectDictLabel(this.statusOptions, row.publishStatus);
      },
      /** 查询秒杀活动产品列表 */
      getList() {
        this.loading = true;
        this.queryParams.seckillTimeId = this.seckillTimeId;
        listSecondkillProduct(this.queryParams).then(response => {
          this.secondkillProductList = response.rows;
          if (this.secondkillProductList.length === 1) {
            this.switchDisabled = true;
          }
          for (let i = 0; i < this.secondkillProductList.length; i++) {
            this.secondkillProductList[i].shelfStatus = this.secondkillProductList[i].shelfStatus.toString();
          }
          this.total = response.total;
          this.loading = false;
        });
      },
      // ID字典翻译
      idFormat(row, column) {
        return this.selectDictLabel(this.idOptions, row.id);
      },
      // 产品ID字典翻译
      productIdFormat(row, column) {
        return this.selectDictLabel(this.productIdOptions, row.productId);
      },
      auditStatusFormat(row, column) {
        return this.selectDictLabel(this.auditStatusOptions, row.auditStatus);
      },
      // 限时购ID字典翻译
      seckillTimeIdFormat(row, column) {
        return this.selectDictLabel(this.seckillTimeIdOptions, row.seckillTimeId);
      },
      // 默认价格ID 字典翻译
      showPriceSkuIdFormat(row, column) {
        return this.selectDictLabel(this.showPriceSkuIdOptions, row.showPriceSkuId);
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
          productId: null,
          seckillTimeId: null,
          showPriceSkuId: null,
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
        this.queryParams.name = null;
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
        // this.reset();
        // this.open = true;
        // this.title = "添加秒杀活动产品";
        // const seckillTimeId = this.$route.params.id;
        // this.$router.push({
        //   path: `/secondkillActivity/secondkillActivityTimeAddProduct/${seckillTimeId}`
        // })
        this.isOpenAdd = true;
      },
      /** 修改按钮操作 */
      handleUpdate(row) {
        // this.reset();
        // const id = row.id || this.ids
        // getSecondkillProduct(id).then(response => {
        //   this.form = response.data;
        //   this.open = true;
        //   this.title = "修改秒杀活动产品";
        // });
        // const id = row.id;
        // this.$router.push({
        //   path: `/secondkillActivity/secondkillActivityTimeEditProduct/${id}`
        // })
        this.pId = row.id;
        this.isOpenEdit = true;
      },
      /** 提交按钮 */
      submitForm(auditStatus) {
        this.auditForm.auditStatus = auditStatus;
        updateSecondkillProduct(this.auditForm).then(response => {
          this.msgSuccess("修改成功");
          this.open = false;
          this.getList();
        })
      },
      /** 删除按钮操作 */
      handleDelete(row) {
        const ids = row.id || this.ids;
        const names = row.name || this.names;
        this.$confirm('是否确认删除秒杀活动商品名称为"' + names + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function () {
          return delSecondkillProduct(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
      },
      /** 导出按钮操作 */
      handleExport() {
        const queryParams = this.queryParams;
        this.$confirm('是否确认导出所有秒杀活动产品数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function () {
          return exportSecondkillProduct(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
      },
      handleShelfStatusChange(row) {
        let text = row.shelfStatus === "1" ? '上架' : '下架';
        this.$confirm('确认要' + text + '该活动的商品?', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: "warning"
        }).then(function() {
          return changeShelfStatus(row.id, row.shelfStatus);
        }).then(() => {
          this.msgSuccess(text + '成功');
        }).catch(function() {
          row.shelfStatus = row.shelfStatus === "1" ? "0" : "1";
        });
      },
    }
  };
</script>

<style scoped>
  .app-container {
    width: 100%;
    margin: 20px auto;
    height: 50%;
  }
</style>

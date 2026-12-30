<!--<template>-->
<!--  <div class="app-container">-->
<!--    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="71px">-->
<!--      <el-form-item label="商品货号" prop="productSn">-->
<!--        <el-input-->
<!--          v-model="queryParams.productSn"-->
<!--          placeholder="请输入商品货号"-->
<!--          clearable-->
<!--          size="small"-->
<!--          @keyup.enter.native="handleQuery"-->
<!--        />-->
<!--      </el-form-item>-->
<!--      <el-form-item label="商品名称" prop="name">-->
<!--        <el-input-->
<!--          v-model="queryParams.productName"-->
<!--          placeholder="请输入商品名称"-->
<!--          clearable-->
<!--          size="small"-->
<!--          @keyup.enter.native="handleQuery"-->
<!--        />-->
<!--      </el-form-item>-->
<!--      <el-form-item label="SKU编号" prop="skuCode">-->
<!--        <el-input-->
<!--          v-model="queryParams.skuCode"-->
<!--          placeholder="请输入SKU编号"-->
<!--          clearable-->
<!--          size="small"-->
<!--          @keyup.enter.native="handleQuery"-->
<!--        />-->
<!--      </el-form-item>-->
<!--      <el-form-item>-->
<!--        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>-->
<!--        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>-->
<!--      </el-form-item>-->
<!--    </el-form>-->

<!--    <el-tabs v-model="activeName" type="card">-->
<!--      <el-tab-pane label="保税仓" name="bonded">-->
<!--        <bonded-stock-warn :key="bondedKey" :query-params="this.queryParams"/>-->
<!--      </el-tab-pane>-->
<!--      <el-tab-pane label="国内仓" name="domestic">-->
<!--        <domestic-stock-warn :key="domesticKey" :query-params="this.queryParams"/>-->
<!--      </el-tab-pane>-->
<!--      <el-tab-pane label="海外仓" name="overseas">-->
<!--        <overseas-stock-warn :key="overseasKey" :query-params="this.queryParams"/>-->
<!--      </el-tab-pane>-->
<!--    </el-tabs>-->

<!--  </div>-->
<!--</template>-->

<!--<script>-->
<!--  import {getProductStockWarnList, getWarehouseTypeList} from '@/api/shop/product'-->
<!--  import {getSysConfigByConfigKey} from "@/api/system/config";-->
<!--  import BondedStockWarn from "./components/bondedStockWarn";-->
<!--  import DomesticStockWarn from "./components/domesticStockWarn";-->
<!--  import OverseasStockWarn from "./components/overseasStockWarn";-->

<!--  export default {-->
<!--    name: "Product",-->

<!--    components: {-->
<!--      BondedStockWarn,-->
<!--      DomesticStockWarn,-->
<!--      OverseasStockWarn-->
<!--    },-->
<!--    data() {-->
<!--      return {-->
<!--        bondedKey: '',-->
<!--        domesticKey: '',-->
<!--        overseasKey: '',-->
<!--        activeName: 'bonded',-->
<!--        defaultImageUrl: '',-->
<!--        // 遮罩层-->
<!--        loading: true,-->
<!--        // 选中数组-->
<!--        ids: [],-->
<!--        // 非单个禁用-->
<!--        single: true,-->
<!--        // 非多个禁用-->
<!--        multiple: true,-->
<!--        // 显示搜索条件-->
<!--        showSearch: true,-->
<!--        // 总条数-->
<!--        total: 0,-->
<!--        // 商品信息表格数据-->
<!--        productStockWarnList: [-->
<!--          {-->
<!--            productSn: '',-->
<!--            productPic: '',-->
<!--            productName: '',-->
<!--            productSale: 0,-->
<!--            productStock: 0,-->
<!--            productLowStock: 0,-->
<!--            skuCode: '',-->
<!--            spec: '',-->
<!--            skuSale: 0,-->
<!--            skuStock: 0,-->
<!--            skuLowStock: 0,-->
<!--            skuPic: '',-->
<!--          }-->
<!--        ],-->
<!--        // 弹出层标题-->
<!--        title: "",-->
<!--        // 是否显示弹出层-->
<!--        open: false,-->
<!--        // 主键字典-->
<!--        idOptions: [],-->
<!--        // 品牌ID字典-->
<!--        brandIdOptions: [],-->
<!--        // 商品种类ID字典-->
<!--        productCategoryIdOptions: [],-->
<!--        // 模板ID字典-->
<!--        feightTemplateIdOptions: [],-->
<!--        // 商品属性类别ID字典-->
<!--        productAttributeCategoryIdOptions: [],-->
<!--        // 名称字典-->
<!--        nameOptions: [],-->
<!--        // 图片字典-->
<!--        picOptions: [],-->
<!--        // 货号字典-->
<!--        productSnOptions: [],-->
<!--        // 删除状态：0-&gt;未删除；1-&gt;已删除字典-->
<!--        deleteStatusOptions: [],-->
<!--        // 上架状态：0-&gt;下架；1-&gt;上架字典-->
<!--        publishStatusOptions: [],-->
<!--        // 新品状态:0-&gt;不是新品；1-&gt;新品字典-->
<!--        newStatusOptions: [],-->
<!--        // 推荐状态；0-&gt;不推荐；1-&gt;推荐字典-->
<!--        recommandStatusOptions: [],-->
<!--        // 审核状态：0-&gt;未审核；1-&gt;审核通过字典-->
<!--        verifyStatusOptions: [],-->
<!--        // 排序字典-->
<!--        sortOptions: [],-->
<!--        // 销量字典-->
<!--        saleOptions: [],-->
<!--        // 价格字典-->
<!--        priceOptions: [],-->
<!--        // 促销价格字典-->
<!--        promotionPriceOptions: [],-->
<!--        // 赠送的成长值字典-->
<!--        giftGrowthOptions: [],-->
<!--        // 赠送的积分字典-->
<!--        giftPointOptions: [],-->
<!--        // 限制使用的积分数字典-->
<!--        usePointLimitOptions: [],-->
<!--        // 副标题字典-->
<!--        subTitleOptions: [],-->
<!--        // 商品描述字典-->
<!--        descriptionOptions: [],-->
<!--        // 零售价字典-->
<!--        originalPriceOptions: [],-->
<!--        // 库存字典-->
<!--        stockOptions: [],-->
<!--        // 库存预警值字典-->
<!--        lowStockOptions: [],-->
<!--        // 单位字典-->
<!--        unitOptions: [],-->
<!--        // 商品重量，默认为克字典-->
<!--        weightOptions: [],-->
<!--        // 是否为预告商品：0-&gt;不是；1-&gt;是字典-->
<!--        previewStatusOptions: [],-->
<!--        // 以逗号分割的产品服务：1-&gt;无忧退货；2-&gt;快速退款；3-&gt;正品保证字典-->
<!--        serviceIdsOptions: [],-->
<!--        // 关键字字典-->
<!--        keywordsOptions: [],-->
<!--        // 注释字典-->
<!--        noteOptions: [],-->
<!--        // 画册图片，连产品图片限制为5张，以逗号分割字典-->
<!--        albumPicsOptions: [],-->
<!--        // 详情标题字典-->
<!--        detailTitleOptions: [],-->
<!--        // 详情说明字典-->
<!--        detailDescOptions: [],-->
<!--        // 产品详情网页内容字典-->
<!--        detailHtmlOptions: [],-->
<!--        // 移动端网页详情字典-->
<!--        detailMobileHtmlOptions: [],-->
<!--        // 促销开始时间字典-->
<!--        promotionStartTimeOptions: [],-->
<!--        // 促销结束时间字典-->
<!--        promotionEndTimeOptions: [],-->
<!--        // 活动限购数量字典-->
<!--        promotionPerLimitOptions: [],-->
<!--        // 促销类型：0-&gt;没有促销使用原价;1-&gt;使用促销价；2-&gt;使用会员价；3-&gt;使用阶梯价格；4-&gt;使用满减价格；5-&gt;限时购字典-->
<!--        promotionTypeOptions: [],-->
<!--        // 品牌名称字典-->
<!--        brandNameOptions: [],-->
<!--        // 商品分类名称字典-->
<!--        productCategoryNameOptions: [],-->
<!--        // 创建时间字典-->
<!--        createTimeOptions: [],-->
<!--        // 查询参数-->
<!--        queryParams: {-->
<!--          pageNum: 1,-->
<!--          pageSize: 10,-->
<!--          productSn: null,-->
<!--          productPic: null,-->
<!--          productName: null,-->
<!--          productSale: null,-->
<!--          productStock: null,-->
<!--          productLowStock: null,-->
<!--          skuCode: null,-->
<!--          spec: null,-->
<!--          skuSale: null,-->
<!--          skuStock: null,-->
<!--          skuLowStock: null,-->
<!--        },-->
<!--        // 表单参数-->
<!--        form: {},-->
<!--        // 表单校验-->
<!--        rules: {-->
<!--          name: [-->
<!--            {required: true, message: "名称不能为空", trigger: "blur"}-->
<!--          ],-->
<!--          productSn: [-->
<!--            {required: true, message: "货号不能为空", trigger: "blur"}-->
<!--          ],-->
<!--        },-->
<!--        warehouseTypeEnum: []-->
<!--      };-->
<!--    },-->
<!--    created() {-->
<!--      this.getList();-->
<!--      this.getWarehouseTypeList();-->
<!--    },-->
<!--    methods: {-->
<!--      /** 查询商品信息列表 */-->
<!--      getList() {-->
<!--        this.loading = true;-->
<!--        getProductStockWarnList(this.queryParams, 1).then(response => {-->
<!--          this.productStockWarnList = response.rows;-->
<!--          this.total = response.total;-->
<!--          this.loading = false;-->
<!--        });-->
<!--      },-->
<!--      // 取消按钮-->
<!--      cancel() {-->
<!--        this.open = false;-->
<!--        this.reset();-->
<!--      },-->
<!--      // 表单重置-->
<!--      reset() {-->
<!--        this.form = {-->
<!--          id: null,-->
<!--          brandId: null,-->
<!--          productCategoryId: null,-->
<!--          feightTemplateId: null,-->
<!--          productAttributeCategoryId: null,-->
<!--          name: null,-->
<!--          pic: null,-->
<!--          productSn: null,-->
<!--          deleteStatus: 0,-->
<!--          publishStatus: 0,-->
<!--          newStatus: 0,-->
<!--          recommandStatus: 0,-->
<!--          verifyStatus: 0,-->
<!--          sort: null,-->
<!--          sale: null,-->
<!--          price: null,-->
<!--          promotionPrice: null,-->
<!--          giftGrowth: null,-->
<!--          giftPoint: null,-->
<!--          usePointLimit: null,-->
<!--          subTitle: null,-->
<!--          description: null,-->
<!--          originalPrice: null,-->
<!--          stock: null,-->
<!--          lowStock: null,-->
<!--          unit: null,-->
<!--          weight: null,-->
<!--          previewStatus: 0,-->
<!--          serviceIds: null,-->
<!--          keywords: null,-->
<!--          note: null,-->
<!--          albumPics: null,-->
<!--          detailTitle: null,-->
<!--          detailDesc: null,-->
<!--          detailHtml: null,-->
<!--          detailMobileHtml: null,-->
<!--          promotionStartTime: null,-->
<!--          promotionEndTime: null,-->
<!--          promotionPerLimit: null,-->
<!--          promotionType: null,-->
<!--          brandName: null,-->
<!--          productCategoryName: null,-->
<!--          createTime: null-->
<!--        };-->
<!--        this.resetForm("form");-->
<!--      },-->
<!--      /** 搜索按钮操作 */-->
<!--      handleQuery() {-->
<!--        const time = new Date().getTime();-->
<!--        this.bondedKey = time;-->
<!--        this.domesticKey = time + 1;-->
<!--        this.overseasKey = time + 2;-->
<!--        this.queryParams.pageNum = 1;-->
<!--        this.getList();-->
<!--      },-->
<!--      /** 重置按钮操作 */-->
<!--      resetQuery() {-->
<!--        this.resetForm("queryForm");-->
<!--        this.queryParams.productName = null;-->
<!--        this.queryParams.productSn = null;-->
<!--        this.queryParams.skuCode = null;-->
<!--        this.handleQuery();-->
<!--      },-->
<!--      // 多选框选中数据-->
<!--      handleSelectionChange(selection) {-->
<!--        this.ids = selection.map(item => item.id)-->
<!--        this.single = selection.length !== 1-->
<!--        this.multiple = !selection.length-->
<!--      },-->
<!--      getFilePath(scope) {-->
<!--        let imgUrl;-->
<!--        if (scope.row.spec == null) {-->
<!--          imgUrl = scope.row.productPic-->
<!--        } else {-->
<!--          imgUrl = scope.row.skuPic;-->
<!--        }-->
<!--        return process.env.VUE_APP_BASE_API + imgUrl;-->
<!--      },-->
<!--      getWarehouseTypeList() {-->
<!--        getWarehouseTypeList().then(response => {-->
<!--          let list = response.data;-->
<!--          this.warehouseTypeEnum = list;-->
<!--          console.log("this.warehouseTypeEnum:", this.warehouseTypeEnum)-->
<!--        });-->
<!--      },-->
<!--      warehouseTypeFormat(row) {-->
<!--        var warehouseType = row.warehouseType;-->
<!--        for (var i = 0; i < this.warehouseTypeEnum.length; i++) {-->
<!--          if (warehouseType === this.warehouseTypeEnum[i].code) {-->
<!--            return this.warehouseTypeEnum[i].info;-->
<!--          }-->
<!--        }-->
<!--        return null;-->
<!--      },-->
<!--      getSysConfigByConfigKeyByCodeImage() {-->
<!--        const query = {"configType": "default_image_config", "configKey": "global.variable.image.config"};-->
<!--        getSysConfigByConfigKey(query).then(response => {-->
<!--            console.log("response:", response)-->
<!--            if (response.msg != "") {-->
<!--              this.defaultImageUrl = response.msg-->
<!--            }-->
<!--          }-->
<!--        );-->
<!--      }-->
<!--    }-->
<!--  };-->
<!--</script>-->

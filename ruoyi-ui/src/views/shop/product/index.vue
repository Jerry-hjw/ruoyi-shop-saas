<template> 
  <div class="app-container">
    <el-card class="filter-container" shadow="never">
      <div>
        <i class="el-icon-search"></i>
        <span>筛选搜索</span>
        <el-button
          style="float: right"
          @click="handleSearchList()"
          type="primary"
          size="small">
          查询结果
        </el-button>
        <el-button
          style="float: right;margin-right: 15px"
          @click="handleResetSearch()"
          size="small">
          重置
        </el-button>
      </div>
      <div style="margin-top: 15px">
        <el-form :inline="true" :model="listQuery" size="small" label-width="140px">
          <el-form-item label="商品名称：">
            <el-input style="width: 203px" v-model="listQuery.keyword" placeholder="商品名称"></el-input>
          </el-form-item>
          <el-form-item label="商品货号：">
            <el-input style="width: 203px" v-model="listQuery.productSn" placeholder="商品货号"></el-input>
          </el-form-item>
          <el-form-item label="商品分类：">
            <el-cascader
              clearable
              filterable
              v-model="selectProductCateValue"
              :options="productCateOptions" style="width: 203px">
            </el-cascader>
          </el-form-item>
          <el-form-item label="商品品牌：">
            <el-select v-model="listQuery.brandId" placeholder="请选择品牌" filterable clearable style="width: 203px">
              <el-option
                v-for="item in brandOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>
          <!--          <el-form-item label="上架状态：">-->
          <!--            <el-select v-model="listQuery.publishStatus" placeholder="全部" filterable clearable>-->
          <!--              <el-option-->
          <!--                v-for="item in publishStatusOptions"-->
          <!--                :key="item.value"-->
          <!--                :label="item.label"-->
          <!--                :value="item.value">-->
          <!--              </el-option>-->
          <!--            </el-select>-->
          <!--          </el-form-item>-->
          <el-form-item label="仓库类型：">
            <el-select v-model="listQuery.warehouseType" placeholder="全部" filterable clearable style="width: 203px">
              <el-option
                v-for="item in warehouseTypeEnum"
                :key="item.code"
                :label="item.info"
                :value="item.code">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="商品类型：">
            <el-select v-model="listQuery.productType" placeholder="全部" filterable clearable style="width: 203px">
              <el-option
                v-for="item in productType"
                :key="item.value"
                :label="item.label"
                :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="是否为复合商品：">
            <el-select v-model="listQuery.isRemovable" placeholder="全部" filterable clearable style="width: 203px">
              <el-option
                v-for="item in isRemovable"
                :key="item.value"
                :label="item.label"
                :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="上架情况：">
            <el-select v-model="listQuery.warehouseStatusType" placeholder="全部" filterable clearable style="width: 203px">
              <el-option
                v-for="item in warehouseStatusType"
                :key="item.code"
                :label="item.name"
                :value="item.code">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="商品编号：">
            <el-input style="width: 203px" v-model="listQuery.id"
                      placeholder="商品编号"
                      @blur="cleanValue(listQuery.id)"></el-input>
          </el-form-item>
          <!--          <el-form-item label="审核状态：">-->
          <!--            <el-select v-model="listQuery.verifyStatus" placeholder="全部" clearable>-->
          <!--              <el-option-->
          <!--                v-for="item in verifyStatusOptions"-->
          <!--                :key="item.value"-->
          <!--                :label="item.label"-->
          <!--                :value="item.value">-->
          <!--              </el-option>-->
          <!--            </el-select>-->
          <!--          </el-form-item>-->
        </el-form>
      </div>
    </el-card>
    <el-card class="operate-container" shadow="never">
      <i class="el-icon-tickets"></i>
      <span>数据列表</span>
      <el-button
        class="btn-add"
        @click="dialogVisibleEx = true"
        size="mini">
        导出报表
      </el-button>
      <el-button
        class="btn-add"
        @click="handleAddProduct()"
        v-hasPermi="['shop:product:add']"
        size="mini">
        添加
      </el-button>
    </el-card>
    <div class="table-container">
      <el-table ref="productTable"
                :data="list"
                style="width: 100%"
                @selection-change="handleSelectionChange"
                @sort-change="changeSort"
                v-loading="listLoading"
                border>
        <el-table-column type="selection" width="60" align="center"></el-table-column>
        <el-table-column label="编号" width="100" align="center">
          <template slot-scope="scope">{{scope.row.id}}</template>
        </el-table-column>
        <el-table-column label="商品图片" width="120" align="center" >
          <template slot-scope="scope"><!--<img style="height: 80px;width: 80px" :src="getFilePath(scope.row.pic)">-->
            <el-image :src="getFilePath(scope.row.pic)" style="height: 80px;width: 80px">
              <div slot="error" class="image-slot">
                <img style="height: 80px;width: 80px" :src="defaultImageUrl">
              </div>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column label="商品类型" width="100" align="center" prop="productType">
          <template slot-scope="scope">{{scope.row.productType | productTypeFilter}}</template>
        </el-table-column>
        <el-table-column label="商品名称" align="center">
          <template slot-scope="scope">
            <p style="white-space: pre-wrap">{{scope.row.name}}</p>
            <p>品牌：{{scope.row.brandName}}</p>
          </template>
        </el-table-column>
        <el-table-column label="货号" width="120" align="center">
          <template slot-scope="scope">
            <!-- <p>价格：{{getCurrency()}}{{scope.row.price}}</p> -->
            <p>货号：{{scope.row.productSn}}</p>
          </template>
        </el-table-column>
        <!--        <el-table-column label="标签" width="140" align="center">-->
        <!--          <template slot-scope="scope">-->
        <!--            <p>上架：-->
        <!--              <el-switch-->
        <!--                @change="handlePublishStatusChange(scope.$index, scope.row)"-->
        <!--                :active-value="1"-->
        <!--                :inactive-value="0"-->
        <!--                v-model="scope.row.publishStatus">-->
        <!--              </el-switch>-->
        <!--            </p>-->
        <!--            <p>新品：-->
        <!--              <el-switch-->
        <!--                @change="handleNewStatusChange(scope.$index, scope.row)"-->
        <!--                :active-value="1"-->
        <!--                :inactive-value="0"-->
        <!--                v-model="scope.row.newStatus">-->
        <!--              </el-switch>-->
        <!--            </p>-->
        <!--            <p>推荐：-->
        <!--              <el-switch-->
        <!--                @change="handleRecommendStatusChange(scope.$index, scope.row)"-->
        <!--                :active-value="1"-->
        <!--                :inactive-value="0"-->
        <!--                v-model="scope.row.recommandStatus">-->
        <!--              </el-switch>-->
        <!--            </p>-->
        <!--          </template>-->
        <!--        </el-table-column>-->
        <el-table-column label="排序" width="100" align="center" prop="sort" sortable>
          <template slot-scope="scope">{{scope.row.sort}}</template>
        </el-table-column>
        <el-table-column label="SKU库存" width="100" align="center" >
          <template slot-scope="scope">
            <el-button type="primary" icon="el-icon-edit" @click="handleShowSkuEditDialog(scope.$index, scope.row)" circle></el-button>
          </template>
        </el-table-column>
        <el-table-column label="销量" width="100" align="center" prop="sale" sortable>
          <template slot-scope="scope">
            <p>总销量：{{scope.row.sale}}</p>
            <p v-if="scope.row.belongWarehouse.indexOf('0') != -1">保税仓：{{scope.row.productType == 1 ? scope.row.sale:scope.row.bondSale}}</p>
            <p v-if="scope.row.belongWarehouse.indexOf('1') != -1">国内仓：{{scope.row.productType == 1 ? scope.row.sale:scope.row.domesticSale}}</p>
            <p v-if="scope.row.belongWarehouse.indexOf('2') != -1">海外仓：{{scope.row.productType == 1 ? scope.row.sale:scope.row.overseasSale}}</p>
          </template>
        </el-table-column>
        <el-table-column label="仓库类型" width="160" align="center" prop="belongWarehouse">
          <template slot-scope="scope">
<!--            <span> {{ scope.row.productType === 0 ? belongWarehouseFormat(scope.row) : warehouseTypeFormat(scope.row) }} </span>-->
            <p v-if="scope.row.belongWarehouse.indexOf('0') != -1">保税仓：{{belongWarehouseFormat(scope.row,0)}}</p>
            <p v-if="scope.row.belongWarehouse.indexOf('1') != -1">国内仓：{{belongWarehouseFormat(scope.row,1)}}</p>
            <p v-if="scope.row.belongWarehouse.indexOf('2') != -1">海外仓：{{belongWarehouseFormat(scope.row,2)}}</p>
          </template>
        </el-table-column>

        <!--        <el-table-column label="审核状态" width="100" align="center">-->
        <!--          <template slot-scope="scope">-->
        <!--            <p>{{scope.row.verifyStatus | verifyStatusFilter}}</p>-->
        <!--            <p>-->
        <!--              <el-button-->
        <!--                type="text"-->
        <!--                @click="handleShowVerifyDetail(scope.$index, scope.row)">审核详情-->
        <!--              </el-button>-->
        <!--            </p>-->
        <!--          </template>-->
        <!--        </el-table-column>-->
        <el-table-column label="操作" width="160" align="center">
          <template slot-scope="scope">
            <p>
              <!--              <el-button-->
              <!--                size="mini"-->
              <!--                @click="handleShowProduct(scope.$index, scope.row)">查看-->
              <!--              </el-button>-->
              <el-button
                size="mini"
                @click="handleUpdateProduct(scope.$index, scope.row)">编辑
              </el-button>
            </p>
            <p>
              <!--              <el-button-->
              <!--                size="mini"-->
              <!--                @click="handleShowProduct(scope.$index, scope.row)">查看-->
              <!--              </el-button>-->
              <el-button
                v-if="scope.row.specType == 0 && scope.row.productType == 0 && scope.row.isRemovable == 0"
                size="mini"
                @click="handleShowRemovableProduct(scope.$index, scope.row)">生成复合商品
              </el-button>
            </p>
            <p>
              <!--              <el-button-->
              <!--                size="mini"-->
              <!--                @click="handleShowLog(scope.$index, scope.row)">日志-->
              <!--              </el-button>-->
              <el-button
                size="mini"
                type="danger"
                @click="handleDelete(scope.$index, scope.row)">删除
              </el-button>
            </p>
            <p>
              <el-button
                size="mini"
                v-hasPermi="['shop:product:rebuildProductCode']"
                v-if="scope.row.productType === 0 && getAlcoholStatus(scope.row) === 1 && alcoholStatuses[scope.row.id] === 1"
                @click="rebuildProductCode(scope.$index, scope.row)">重新生成编码
              </el-button>
            </p>
            <p>
              <el-button
                size="mini"
                @click="showProductPriceHistory(scope.$index, scope.row)">调价历史
              </el-button>
            </p>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <!--    <div class="batch-operate-container">-->
    <!--      <el-select-->
    <!--        size="small"-->
    <!--        v-model="operateType" placeholder="批量操作">-->
    <!--        <el-option-->
    <!--          v-for="item in operates"-->
    <!--          :key="item.value"-->
    <!--          :label="item.label"-->
    <!--          :value="item.value">-->
    <!--        </el-option>-->
    <!--      </el-select>-->
    <!--      <el-button-->
    <!--        style="margin-left: 20px"-->
    <!--        class="search-button"-->
    <!--        @click="handleBatchOperate()"-->
    <!--        type="primary"-->
    <!--        size="small">-->
    <!--        确定-->
    <!--      </el-button>-->
    <!--    </div>-->
    <div class="pagination-container">
      <el-pagination class="mb20"
        background
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        layout="total, sizes,prev, pager, next,jumper"
        :page-size="listQuery.pageSize"
        :page-sizes="[5,10,15]"
        :current-page.sync="listQuery.pageNum"
        :total="total">
      </el-pagination>
    </div>
    <el-dialog
      title="编辑货品信息"
      :visible.sync="editSkuInfo.dialogVisible"
      width="1100">
      <span>商品货号：</span>
      <span>{{editSkuInfo.productSn}}</span>
      <el-input placeholder="按sku编号搜索" v-model="editSkuInfo.keyword" size="small" style="width: 50%;margin-left: 20px">
        <el-button slot="append" icon="el-icon-search" @click="handleSearchEditSku"></el-button>
      </el-input>
      <el-table style="width: 100%;margin-top: 20px"
                :data="editSkuInfo.stockList"
                border>
        <el-table-column
          label="仓库类型"
          align="center"
          prop="warehouseType"
          :formatter="warehouseTypeFormat">
        </el-table-column>
        <el-table-column
          label="SKU编号"
          v-if="skuCodeInputOrNot == 'true'"
          align="center"
          width="160">
          <template slot-scope="scope">
            <el-input v-model="scope.row.skuCode"></el-input>
          </template>
        </el-table-column>
        <el-table-column
          label="SKU编号"
          v-else
          align="center"
          width="160">
          <template slot-scope="scope">
            <el-input v-model="scope.row.skuCode" readonly></el-input>
          </template>
        </el-table-column>
        <el-table-column
          v-for="(item,index) in editSkuInfo.productAttr"
          :label="item.name"
          :key="item.id"
          align="center">
          <template slot-scope="scope">
            {{getProductSkuSp(scope.row,scope.$index)}}
          </template>
        </el-table-column>
        <el-table-column
          label="会员价"
          width="160"
          align="center">
          <template slot-scope="scope">
            <el-input-number :disabled=isOpenPrice :max=99999999 controls-position="right" v-model="scope.row.price" size="small"></el-input-number>
          </template>
        </el-table-column>
        <el-table-column
          label="初级加盟价"
          width="160"
          align="center">
          <template slot-scope="scope">
            <el-input-number :disabled=isOpenPrice :max=99999999 controls-position="right" v-model="scope.row.agentPrice" size="small"></el-input-number>
          </template>
        </el-table-column>
        <el-table-column
          label="高级加盟价"
          width="160"
          align="center">
          <template slot-scope="scope">
            <el-input-number :disabled=isOpenPrice :max=99999999 controls-position="right" v-model="scope.row.secAgentPrice" size="small"></el-input-number>
          </template>
        </el-table-column>
        <el-table-column
          label="区域加盟价"
          width="160"
          align="center">
          <template slot-scope="scope">
            <el-input-number :disabled=isOpenPrice :max=99999999 controls-position="right" v-model="scope.row.regionalAgentPrice" size="small"></el-input-number>
          </template>
        </el-table-column>
        <el-table-column
          label="省级加盟价"
          width="160"
          align="center">
          <template slot-scope="scope">
            <el-input-number :disabled=isOpenPrice :max=99999999 controls-position="right" v-model="scope.row.provincialAgentPrice" size="small"></el-input-number>
          </template>
        </el-table-column>
        <!--        <el-table-column-->
        <!--          label="成本价格"-->
        <!--          width="120"-->
        <!--          align="center">-->
        <!--          <template slot-scope="scope">-->
        <!--            <el-input v-model="scope.row.unitCost"></el-input>-->
        <!--          </template>-->
        <!--        </el-table-column>-->
        <el-table-column
          label="商品库存"
          width="100"
          align="center">
          <template slot-scope="scope">
            <el-input v-if="isOpenErp=='true'" disabled v-model="scope.row.stock"></el-input>
            <el-input v-else v-model="scope.row.stock"></el-input>
          </template>
        </el-table-column>
        <el-table-column
          label="库存预警值"
          width="160"
          align="center">
          <template slot-scope="scope">
            <el-input-number :max=99999999 controls-position="right" v-model="scope.row.lowStock" size="small" precision=0></el-input-number>
          </template>
        </el-table-column>
        <el-table-column
          label="商品上架"
          align="center">
          <template slot-scope="scope">
            <el-switch
              v-model="scope.row.status"
              :active-value="1"
              :inactive-value="0">
            </el-switch>
          </template>
        </el-table-column>
      </el-table>
      <span slot="footer" class="dialog-footer">
        <el-button @click="editSkuInfo.dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleEditSkuConfirm">确 定</el-button>
      </span>
    </el-dialog>
    <el-dialog
      title="编辑货品信息"
      :visible.sync="editNoSkuInfo.dialogVisible"
      width="1100">
      <el-table style="width: 100%;margin-top: 20px"
                :data="editNoSkuInfo.stockList"
                border>
        <el-table-column
          label="仓库类型"
          align="center"
          prop="warehouseType"
          :formatter="warehouseTypeFormat">
        </el-table-column>
        <el-table-column
          label="会员价"
          width="160"
          align="center">
          <template slot-scope="scope">
            <el-input-number :disabled=isOpenPrice :max=99999999 controls-position="right" v-model="scope.row.price" size="small"></el-input-number>
          </template>
        </el-table-column>
        <el-table-column
          label="初级加盟价"
          width="160"
          align="center">
          <template slot-scope="scope">
            <el-input-number :disabled=isOpenPrice :max=99999999 controls-position="right" v-model="scope.row.agentPrice" size="small"></el-input-number>
          </template>
        </el-table-column>
        <el-table-column
          label="高级加盟价"
          width="160"
          align="center">
          <template slot-scope="scope">
            <el-input-number :disabled=isOpenPrice :max=99999999 controls-position="right" v-model="scope.row.secAgentPrice" size="small"></el-input-number>
          </template>
        </el-table-column>
        <el-table-column
          label="区域加盟价"
          width="160"
          align="center">
          <template slot-scope="scope">
            <el-input-number :disabled=isOpenPrice :max=99999999 controls-position="right" v-model="scope.row.regionalAgentPrice" size="small"></el-input-number>
          </template>
        </el-table-column>
        <el-table-column
          label="省级加盟价"
          width="160"
          align="center">
          <template slot-scope="scope">
            <el-input-number :disabled=isOpenPrice :max=99999999 controls-position="right" v-model="scope.row.provincialAgentPrice" size="small"></el-input-number>
          </template>
        </el-table-column>
        <!--        <el-table-column-->
        <!--          label="成本价格"-->
        <!--          width="120"-->
        <!--          align="center">-->
        <!--          <template slot-scope="scope">-->
        <!--            <el-input v-model="scope.row.unitCost"></el-input>-->
        <!--          </template>-->
        <!--        </el-table-column>-->
        <el-table-column
          label="商品库存"
          width="100"
          align="center">
          <template slot-scope="scope">
            <el-input v-if="isOpenErp=='true'" disabled v-model="scope.row.stock"></el-input>
            <el-input v-else v-model="scope.row.stock"></el-input>
          </template>
        </el-table-column>
        <el-table-column
          label="库存预警值"
          width="160"
          align="center">
          <template slot-scope="scope">
            <el-input-number :max=99999999 controls-position="right" v-model="scope.row.lowStock" size="small" precision=0 ></el-input-number>
          </template>
        </el-table-column>
        <el-table-column
          label="商品上架"
          align="center">
          <template slot-scope="scope">
            <el-switch
              v-model="scope.row.status"
              :active-value="1"
              :inactive-value="0">
            </el-switch>
          </template>
        </el-table-column>
      </el-table>
      <span slot="footer" class="dialog-footer">
        <el-button @click="editNoSkuInfo.dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleEditNoSkuConfirm">确 定</el-button>
      </span>
    </el-dialog>
    <el-dialog :visible.sync="dialogVisibleRe" title="请选择仓库类型">
      <el-form size="medium" label-width="100px">
        <el-form-item label="仓库类型" prop="warehouseType">
          <el-radio-group v-model="warehouseTypeRe" size="medium">
            <el-radio v-for="(item, index) in warehouseTypeReEnum" :key="index" :label="item.code"
                      :disabled="item.disabled">{{item.info}}</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisibleRe = false">取消</el-button>
        <el-button type="primary" @click="handleCopyRemovableProduct">确定</el-button>
      </div>
    </el-dialog>
    <el-dialog :visible.sync="dialogVisibleEx" title="请选择仓库类型">
      <el-form size="medium" label-width="100px">
        <el-form-item label="仓库类型" prop="warehouseType">
          <el-radio-group v-model="warehouseTypeRe" size="medium">
            <el-radio  :label="-1"
                      >全部</el-radio>
            <el-radio v-for="(item, index) in warehouseTypeEnum" :key="index" :label="item.code"
                      :disabled="item.disabled">{{item.info}}</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisibleEx = false">取消</el-button>
        <el-button type="primary" @click="handleExport">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>
<script>
import {
  fetchList,
  updateDeleteStatus,
  updateNewStatus,
  updateRecommendStatus,
  updatePublishStatus,
  fetchSearch,
  getWarehouseTypeList,
  exportProduct,
  updateProductCode, getProductAlcoholStatus
} from '@/api/shop/product'
  import {fetchList as fetchSkuStockList,update as updateSkuStockList,listNoSpecByPid,updateNoSpecList} from '@/api/shop/skuStock'
  import {getSpecAndParamList} from '@/api/shop/productAttr'
  import {listBrand as fetchBrandList} from '@/api/shop/brand'
  import {fetchListWithChildren} from '@/api/shop/productCate'
  import { getSysConfigByConfigKey } from '@/api/system/config'
  import defaultIcon from "@/assets/default_images/load_failure.jpg"
  import Template from "../template/index";
  import {WarehouseStatusType} from "@/enums/shop/product"

  const defaultListQuery = {
    id: null,
    keyword: null,
    pageNum: 1,
    pageSize: 5,
    publishStatus: null,
    verifyStatus: null,
    productSn: null,
    productCategoryId: null,
    brandId: null,
    warehouseStatusType:null,
    isRemovable:null,
  };
  export default {
    name: "productList",
    components: {Template},
    data() {
      return {

        editSkuInfo:{
          dialogVisible:false,
          productId:null,
          productSn:'',
          productAttributeCategoryId:null,
          stockList:[],
          productAttr:[],
          keyword:null
        },
        alcoholStatuses: {},
        editNoSkuInfo:{
          dialogVisible:false,
          productId:null,
          warehouseType:0,
          price:0,
          stock:0,
          lowStock:0,
          status:0,
          stockList:[]
        },
        operates: [
          {
            label: "商品上架",
            value: "publishOn"
          },
          {
            label: "商品下架",
            value: "publishOff"
          },
          {
            label: "设为推荐",
            value: "recommendOn"
          },
          {
            label: "取消推荐",
            value: "recommendOff"
          },
          {
            label: "设为新品",
            value: "newOn"
          },
          {
            label: "取消新品",
            value: "newOff"
          },
          {
            label: "转移到分类",
            value: "transferCategory"
          },
          {
            label: "移入回收站",
            value: "recycle"
          }
        ],
        productType: [{label: "单品",value: 0},{label: "套装",value: 1}],
        isRemovable: [{label: "否",value: 0},{label: "是",value: 1}],
        operateType: null,
        listQuery: Object.assign({}, defaultListQuery),
        list: null,
        total: null,
        type: null,
        platformType: process.env.VUE_APP_PLATFORM_TYPE,
        listLoading: true,
        selectProductCateValue: null,
        multipleSelection: [],
        productCateOptions: [],
        brandOptions: [],
        defaultImageUrl: defaultIcon,
        publishStatusOptions: [{
          value: 1,
          label: '上架'
        }, {
          value: 0,
          label: '下架'
        }],
        verifyStatusOptions: [{
          value: 1,
          label: '审核通过'
        }, {
          value: 0,
          label: '未审核'
        }],
        warehouseTypeEnum:[],
        isOpenErp:null,
        isOpenPrice:false,
        skuCodeInputOrNot:null,
        prevPage:null,
        warehouseStatusType:WarehouseStatusType,
        warehouseTypeRe:process.env.VUE_APP_PLATFORM_TYPE === 'CN' ? 1:2,
        reId:null,
        dialogVisibleRe:false,
        dialogVisibleEx:false,
        warehouseTypeReEnum:[],
      }
    },
    beforeRouteEnter(to, from, next) {
      next(vm=>{          //  这里的vm指的就是vue实例，可以用来当做this使用
        console.log(from)
        vm.prevPage = from.name
      })
    },
    // list组价的activated钩子
    activated() {
      // isUseCache为false时才重新刷新获取数据
      // 因为对list使用keep-alive来缓存组件，所以默认是会使用缓存数据的
      console.log("activated:",this.$route.meta.isUseCache)
      console.log("this.prevPage:",this.prevPage)
      console.log("process.env.WAREHOUSE_TYPE:" + process.env.WAREHOUSE_TYPE)
      // this.getList();
      if (!this.$route.meta.isUseCache && this.prevPage != "updateProduct" && this.prevPage != "updateProductCombin") {
        this.getBrandList();
        this.getProductCateList();
        this.getWarehouseTypeList();
        this.getSysConfigByConfigKeyByIsOpenErp({"configType":"shop.product.config","configKey":"shop.erp.stock.isOpen"});
        this.getSysConfigByConfigKeyByIsOpenPrice({"configType":"shop.product.config","configKey":"shop.price.adjustment.isOpen"});
        this.getSysConfigByConfigKeyBySkuCodeInputOrNot({"configType":"shop.product.config","configKey":"product.skuCode.input.or.not"});
        this.handleResetSearch();

        this.type = this.$route.query.type;
        if(this.type != null) {
            if(this.platformType === 'CN') {
                // 1: // 国内仓、保税仓上架  2: 国内仓、保税仓下架
                this.listQuery.warehouseStatusType = this.type == 1 ? 0 : 1
            }else{
                // 1: 海外仓上架   2: // 海外仓下架
                this.listQuery.warehouseStatusType = this.type == 1 ? 2 : 3
            }
        }
        this.getList();

      }

    },
    beforeRouteLeave(to, from, next) {
      if (from.name === 'Product') {
        from.meta.isUseCache = false;
      }
      next();
    },

    created() {
      // this.getList();
      // this.getBrandList();
      // this.getProductCateList();
      // this.getWarehouseTypeList();
      // this.getSysConfigByConfigKeyByIsOpenErp({"configType":"shop.product.config","configKey":"shop.erp.stock.isOpen"})
      // this.getSysConfigByConfigKeyBySkuCodeInputOrNot({"configType":"shop.product.config","configKey":"product.skuCode.input.or.not"});
    },
    watch: {
      selectProductCateValue: function (newValue) {
        if (newValue != null && newValue.length == 2) {
          this.listQuery.productCategoryId = newValue[1];
        } else {
          this.listQuery.productCategoryId = null;
        }

      }
    },
    filters: {
      verifyStatusFilter(value) {
        if (value === 1) {
          return '审核通过';
        } else {
          return '未审核';
        }
      },
      productTypeFilter(value) {
        if (value === 0){
          return '单品';
        } else {
          return '套装';
        }
      }
    },
    methods: {
      changeSort(val){
        if (val){
          if (val.order === "descending"){
            this.listQuery.isAsc = 'desc';
            this.listQuery.orderByColumn = val.prop;
            this.getList();
          }else {
            this.listQuery.isAsc = 'asc';
            this.listQuery.orderByColumn = val.prop;
            this.getList();
          }
        }
      },
      getProductSkuSp(row, index) {
        let spData = JSON.parse(row.spData);
        if(spData!=null ){
          return spData[0].value;
        }else{
          return null;
        }
      },
      getList() {
        this.listLoading = true;
        fetchSearch(this.listQuery).then(response => {
          this.listLoading = false;
          console.log("product rows::::::::::::",response.rows)
          this.list = response.rows;
          this.type = this.$route.query.type;
          if(this.type != null) {
            if(this.platformType === 'CN') {
              // 国内仓
              if(this.type == 1) {
                // 国内仓、保税仓上架
                this.list = this.list.filter(v => v.domesticStatus != null && v.domesticStatus != 0 || v.bondStatus != null && v.bondStatus != 0)
              }else if(this.type == 2){
                // 国内仓、保税仓下架
                this.list = this.list.filter(v => v.domesticStatus != null && v.domesticStatus == 0 || v.bondStatus != null && v.bondStatus == 0)
              }
            }else{
              // 海外仓
              // 海外仓上架
              if(this.type == 1) {
                this.list = this.list.filter(v => v.overseasStatus != 0)
              }else if(this.type == 2) {
                // 海外仓下架
                this.list = this.list.filter(v => v.overseasStatus == 0)
              }
            }
          }
          this.total = response.total;
        });
      },
      getBrandList() {
        fetchBrandList({pageNum: 1, pageSize: 99999}).then(response => {
          this.brandOptions = [];
          let brandList = response.rows;
          for (let i = 0; i < brandList.length; i++) {
            this.brandOptions.push({label: brandList[i].name, value: brandList[i].id});
          }
        });
      },
      getProductCateList() {
        fetchListWithChildren().then(response => {
          let list = response.data;
          this.productCateOptions = [];
          for (let i = 0; i < list.length; i++) {
            let children = [];
            if (list[i].children != null && list[i].children.length > 0) {
              for (let j = 0; j < list[i].children.length; j++) {
                children.push({label: list[i].children[j].name, value: list[i].children[j].id});
              }
            }
            this.productCateOptions.push({label: list[i].name, value: list[i].id, children: children});
          }
        });
      },
      getWarehouseTypeList() {
        getWarehouseTypeList().then(response => {
          let list = response.data;
          this.warehouseTypeEnum = list;
          console.log("this.warehouseTypeEnum:",JSON.stringify(this.warehouseTypeEnum))
        });
      },
      handleShowSkuEditDialog(index,row){
        if(row.specType === 0){
          this.noSkuDialog(index,row);
        }else{
          this.skuDialog(index,row);
        }
      },
      skuDialog(index,row){
       
        this.editSkuInfo.dialogVisible=true;
        this.editSkuInfo.productId=row.id;
        this.editSkuInfo.productSn=row.productSn;
        this.editSkuInfo.productAttributeCategoryId = row.productAttributeCategoryId;
        this.editSkuInfo.keyword=null;
        fetchSkuStockList(row.id,{keyword:this.editSkuInfo.keyword}).then(response=>{

          this.editSkuInfo.stockList=response.rows;
         
        });
       
        if(row.selectedAttrSpecIds!=null){
          getSpecAndParamList(row.selectedAttrSpecIds).then(response=>{
            this.editSkuInfo.productAttr=response.data;
          });
        }
      },
      noSkuDialog(index,row){
        this.editNoSkuInfo.dialogVisible=true;
        this.editNoSkuInfo.productId=row.id;
        listNoSpecByPid(row.id).then(response=>{
          console.log(response)
          this.editNoSkuInfo.stockList=response.data;
        });
      },
      handleSearchEditSku(){
        fetchSkuStockList(this.editSkuInfo.productId,{keyword:this.editSkuInfo.keyword}).then(response=>{
          this.editSkuInfo.stockList=response.rows;
        });
      },
      handleEditSkuConfirm(){
        if(this.editSkuInfo.stockList==null||this.editSkuInfo.stockList.length<=0){
          this.$message({
            message: '暂无sku信息',
            type: 'warning',
            duration: 1000
          });
          return
        }
        console.log("this.editSkuInfo.stockList:",this.editSkuInfo.stockList)
        this.$confirm('是否要进行修改', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(()=>{
          updateSkuStockList(this.editSkuInfo.productId,this.editSkuInfo.stockList).then(response=>{
            this.$message({
              message: '修改成功',
              type: 'success',
              duration: 1000
            });
            this.editSkuInfo.dialogVisible=false;
            this.getList();
          });
        });
      },
      handleEditNoSkuConfirm(){
        if(this.editNoSkuInfo.stockList==null||this.editNoSkuInfo.stockList.length<=0){
          this.$message({
            message: '暂无sku信息',
            type: 'warning',
            duration: 1000
          });
          return
        }
        console.log("this.editSkuInfo.stockList:",this.editNoSkuInfo.stockList)
        this.$confirm('是否要进行修改', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(()=>{
          updateNoSpecList(this.editNoSkuInfo.productId,this.editNoSkuInfo.stockList).then(response=>{
            this.$message({
              message: '修改成功',
              type: 'success',
              duration: 1000
            });
            this.editNoSkuInfo.dialogVisible=false;
            this.getList();
          });
        });
      },
      handleSearchList() {
        this.listQuery.pageNum = 1;
        this.getList();
      },
      handleAddProduct() {
        this.$router.push({path:'/product/addProduct'});
      },
      handleExport() {
        this.dialogVisibleEx = false;
        console.log("this.warehouseTypeRe",this.warehouseTypeRe);
        var warehouseType = this.listQuery.warehouseType;
        if(this.warehouseTypeRe == -1){
          this.listQuery.warehouseType = null;
        }else{
          this.listQuery.warehouseType = this.warehouseTypeRe;
        }
        exportProduct(this.listQuery).then(response => {
          this.download(response.msg);
          this.listQuery.warehouseType = warehouseType;
        });
      },
      handleBatchOperate() {
        if(this.operateType==null){
          this.$message({
            message: '请选择操作类型',
            type: 'warning',
            duration: 1000
          });
          return;
        }
        if(this.multipleSelection==null||this.multipleSelection.length<1){
          this.$message({
            message: '请选择要操作的商品',
            type: 'warning',
            duration: 1000
          });
          return;
        }
        this.$confirm('是否要进行该批量操作?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          let ids=[];
          for(let i=0;i<this.multipleSelection.length;i++){
            ids.push(this.multipleSelection[i].id);
          }
          switch (this.operateType) {
            case this.operates[0].value:
              this.updatePublishStatus(1,ids);
              break;
            case this.operates[1].value:
              this.updatePublishStatus(0,ids);
              break;
            case this.operates[2].value:
              this.updateRecommendStatus(1,ids);
              break;
            case this.operates[3].value:
              this.updateRecommendStatus(0,ids);
              break;
            case this.operates[4].value:
              this.updateNewStatus(1,ids);
              break;
            case this.operates[5].value:
              this.updateNewStatus(0,ids);
              break;
            case this.operates[6].value:
              break;
            case this.operates[7].value:
              this.updateDeleteStatus(1,ids);
              break;
            default:
              break;
          }
          this.getList();
        });
      },
      handleSizeChange(val) {
        this.listQuery.pageNum = 1;
        this.listQuery.pageSize = val;
        this.getList();
      },
      handleCurrentChange(val) {
        this.listQuery.pageNum = val;
        this.getList();
      },
      handleSelectionChange(val) {
        this.multipleSelection = val;
      },
      handlePublishStatusChange(index, row) {
        let ids = [];
        ids.push(row.id);
        this.updatePublishStatus(row.publishStatus, ids);
      },
      handleNewStatusChange(index, row) {
        let ids = [];
        ids.push(row.id);
        this.updateNewStatus(row.newStatus, ids);
      },
      handleRecommendStatusChange(index, row) {
        let ids = [];
        ids.push(row.id);
        this.updateRecommendStatus(row.recommandStatus, ids);
      },
      handleResetSearch() {
        this.selectProductCateValue = [];
        this.listQuery = Object.assign({}, defaultListQuery);
      },
      handleDelete(index, row){
        this.$confirm('是否要删除编号为'+row.id+'的数据项?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          let ids = [];
          ids.push(row.id);
          this.updateDeleteStatus(1,ids);
        });
      },
      rebuildProductCode(index, row){
        this.$confirm('是否要为编号为'+row.id+'的数据项重新生成编码?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          updateProductCode({id: row.id}).then(() =>{
            this.getList();
            this.msgSuccess("重新生成编码成功");
          });
        });
      },
      getAlcoholStatus(row){
        var query = {};
        query.id = row.id;
        this.alcoholStatuses = !this.alcoholStatuses ? {} : this.alcoholStatuses;
         getProductAlcoholStatus(query).then(response => {
           this.$set(this.alcoholStatuses,row.id,response)
        })
        return 1
      },
      handleUpdateProduct(index,row){
        if(row.productType == 1){
          this.$router.push({path:'/shop/product/combin/update',query:{id:row.id}});
        }else{
          if(row.isRemovable == 1){
            this.$router.push({path:'/shop/product/combinRemovable/update',query:{id:row.id}});
          }else{
            this.$router.push({path:'/shop/product/update',query:{id:row.id}});
          }
        }
      },
      showProductPriceHistory(index,row){
            this.$router.push({path:'/product/history',query:{id:row.id}});
      },
      handleShowRemovableProduct(index,row){
        this.reId = row.id;
        // this.dialogVisibleRe = true;
        this.$router.push({path:'/shop/product/combinRemovable/update',query:{id:this.reId,warehouseType:this.warehouseTypeRe,indexType:1}});
        this.warehouseTypeReEnum = [];
        console.log("row.belongWarehouse:::",row.belongWarehouse);
        for(var obj of this.warehouseTypeEnum){
          if(row.belongWarehouse.indexOf(obj.code) != -1){
            this.warehouseTypeReEnum.push(obj);
          }
        }
      },
      handleCopyRemovableProduct(){
        this.dialogVisibleRe = false;
        this.$router.push({path:'/shop/product/combinRemovable/update',query:{id:this.reId,warehouseType:this.warehouseTypeRe,indexType:1}});
      },
      handleShowProduct(index,row){
        console.log("handleShowProduct",row);
      },
      handleShowVerifyDetail(index,row){
        console.log("handleShowVerifyDetail",row);
      },
      handleShowLog(index,row){
        console.log("handleShowLog",row);
      },
      updatePublishStatus(publishStatus, ids) {
        let params = new URLSearchParams();
        params.append('ids', ids);
        params.append('publishStatus', publishStatus);
        updatePublishStatus(params).then(response => {
          this.$message({
            message: '修改成功',
            type: 'success',
            duration: 1000
          });
        });
      },
      updateNewStatus(newStatus, ids) {
        let params = new URLSearchParams();
        params.append('ids', ids);
        params.append('newStatus', newStatus);
        updateNewStatus(params).then(response => {
          this.$message({
            message: '修改成功',
            type: 'success',
            duration: 1000
          });
        });
      },
      updateRecommendStatus(recommendStatus, ids) {
        let params = new URLSearchParams();
        params.append('ids', ids);
        params.append('recommendStatus', recommendStatus);
        updateRecommendStatus(params).then(response => {
          this.$message({
            message: '修改成功',
            type: 'success',
            duration: 1000
          });
        });
      },
      updateDeleteStatus(deleteStatus, ids) {
        let params = new URLSearchParams();
        params.append('ids', ids);
        params.append('deleteStatus', deleteStatus);
        updateDeleteStatus(params).then(response => {
          if(response.code == 200){
            this.$message({
              message: '删除成功',
              type: 'success',
              duration: 1000
            });
            this.getList();
          }else{
            this.$message({
              message: response.msg,
              type: 'success',
              duration: 1000
            });
          }
        });
      },
      getFilePath(data){
        if(data && data.indexOf("/profile") != -1){
          return process.env.VUE_APP_BASE_API + data;
        }
        return data;
      },
      belongWarehouseFormat(row,warehouseType) {
        if(row.productType === 1){
          return row.publishStatus == 0?"下架":"上架";
        }else{
          if(warehouseType === 0){
            return row.bondStatus == 0?"下架":"上架";
          }else if(warehouseType === 1){
            return row.domesticStatus == 0?"下架":"上架";
          }else{
            return row.overseasStatus == 0?"下架":"上架";
          }
        }
      },
      getWarehouseNameByType(warehouseType){
        for(var i = 0;i<this.warehouseTypeEnum.length;i++){
          if(warehouseType === this.warehouseTypeEnum[i].code){
            return this.warehouseTypeEnum[i].info;
          }
        }
        return null;
      },
      warehouseTypeFormat(row){
        var warehouseType = row.warehouseType;
        for(var i = 0;i<this.warehouseTypeEnum.length;i++){
          if(warehouseType === this.warehouseTypeEnum[i].code){
            return this.warehouseTypeEnum[i].info;
          }
        }
        return null;
      },
      getSysConfigByConfigKeyByIsOpenErp(query){
        getSysConfigByConfigKey(query).then(response => {
            if(response.msg != ""){
              console.log(response.msg)
              this.isOpenErp = response.msg
            }
          }
        );
      },
      getSysConfigByConfigKeyByIsOpenPrice(query){
        getSysConfigByConfigKey(query).then(response => {
            console.log("response:",response)
            if(response.msg != "" && response.msg === "true"){
              this.isOpenPrice = true
            }else{
              this.isOpenPrice = false
            }
          }
        );
      },
      getSysConfigByConfigKeyBySkuCodeInputOrNot(query){
        getSysConfigByConfigKey(query).then(response => {
            if(response.msg != ""){
              this.skuCodeInputOrNot = response.msg
              console.log("skuCodeInputOrNot:",this.skuCodeInputOrNot)
            }
          }
        );
      },
      getSysConfigByConfigKeyByCodeImage(){
        const query = {"configType":"default_image_config","configKey":"product.image"};
        getSysConfigByConfigKey(query).then(response => {
            if(response.msg != ""){
              this.defaultImageUrl = response.msg
            }
          }
        );
      },
      getCurrency(){
        return process.env.VUE_APP_BASE_CURRENCY;
      },
      cleanValue(value){
        this.listQuery.id = value.replace(/[^\d]/g,'');
        return value.replace(/[^\d]/g,'');
      },
    }
  }
</script>
<style scoped></style>



 <template>
  <div style="margin-top: 50px">
    <el-form :model="domesticWarehouse" :rules="rules" ref="productDomesticForm" label-width="120px" style="" size="small">
      <el-form-item label="商品规格：" v-if="value.specType === 1 ">
        <el-card shadow="never" class="cardBg">
          <div v-for="(productAttr,idx) in selectProductAttr" class="container">
            {{productAttr.name}}：
            <el-checkbox-group v-if="productAttr.handAddStatus===0" v-model="selectProductAttr[idx].values">
              <el-checkbox v-for="item in getInputListArr(productAttr.inputList)" :label="item" :key="item"
                           class="littleMarginLeft"></el-checkbox>
            </el-checkbox-group>
            <div v-else>
              <el-checkbox-group v-model="selectProductAttr[idx].values">
                <div v-for="(item,index) in selectProductAttr[idx].options" style="display: inline-block;margin-right: 10px;"
                     class="littleMarginLeft">
                  <el-checkbox :label="item" :key="item"></el-checkbox>
                  <el-button type="text" class="littleMarginLeft" style="margin-left: 10px;" @click="handleRemoveProductAttrValue(idx,index,item)">删除
                  </el-button>
                </div>
              </el-checkbox-group>
              <el-input v-model="addProductAttrValue[idx]" style="width: 160px;margin-left: 10px" maxlength="30" clearable></el-input>
              <el-button class="littleMarginLeft" @click="handleAddProductAttrValue(idx)">增加</el-button>
            </div>
          </div>
        </el-card>
        <el-table style="width: 100%;margin-top: 20px"
                  :data="value.skuStockDomesticList"
                  border>
          <el-table-column
          label="SKU编号"
          v-if="skuCodeInputOrNot == 'true'"
          width="160"
          align="center">
          <template slot-scope="scope">
            <el-input v-model="scope.row.skuCode"></el-input>
          </template>
        </el-table-column>
          <el-table-column
            label="SKU编号"
            v-else-if="skuCodeInputOrNot != 'true' && isEdit"
            width="160"
            align="center">
            <template slot-scope="scope">
              <el-input v-model="scope.row.skuCode" disabled></el-input>
            </template>
          </el-table-column>
          <el-table-column
            v-for="(item,index) in selectProductAttr"
            :label="item.name"
            :key="item.id"
            align="center"
            >
            <template slot-scope="scope">
              {{getProductSkuSp(scope.row,index,item.name)}}
            </template>
          </el-table-column>
          <el-table-column
            label="期酒价"
            width="130"
            align="center">
            <template slot-scope="scope">
              <el-input-number  controls-position="right" style="width: 100px" size="small" :controls="false" :max=99999999 v-model="scope.row.enPrimeurPrice"></el-input-number>
            </template>
          </el-table-column>
          <el-table-column
            label="会员价"
            width="130"
            align="center">
            <template slot-scope="scope">
              <el-input-number :disabled=isOpenPrice controls-position="right" style="width: 100px" size="small" :controls="false" :max=99999999 v-model="scope.row.price"></el-input-number>
            </template>
          </el-table-column>
          <el-table-column
            label="初级加盟价"
            width="130"
            align="center">
            <template slot-scope="scope">
              <el-input-number :disabled=isOpenPrice v-model="scope.row.agentPrice" controls-position="right" style="width: 100px" size="small" :controls="false" :max=99999999></el-input-number>
            </template>
          </el-table-column>
          <el-table-column
            label="高级加盟价"
            width="130"
            align="center">
            <template slot-scope="scope">
              <el-input-number :disabled=isOpenPrice v-model="scope.row.secAgentPrice" controls-position="right" style="width: 100px" size="small" :controls="false" :max=99999999></el-input-number>
            </template>
          </el-table-column>
          <el-table-column
            label="区域加盟价"
            width="130"
            align="center">
            <template slot-scope="scope">
              <el-input-number :disabled=isOpenPrice v-model="scope.row.regionalAgentPrice" controls-position="right" style="width: 100px" size="small" :controls="false" :max=99999999></el-input-number>
            </template>
          </el-table-column>
          <el-table-column
            label="省级加盟价"
            width="130"
            align="center">
            <template slot-scope="scope">
              <el-input-number :disabled=isOpenPrice v-model="scope.row.provincialAgentPrice" controls-position="right" style="width: 100px" size="small" :controls="false" :max=99999999></el-input-number>
            </template>
          </el-table-column>
          <el-table-column
            label="成本价"
            width="130"
            align="center">
            <template slot-scope="scope">
              <el-input-number v-model="scope.row.unitCostPrice" :disabled=isOpenPrice controls-position="right" style="width: 100px" size="small" :controls="false" :max=99999999></el-input-number>
            </template>
          </el-table-column>
          <el-table-column
            label="最高进货价"
            width="130"
            align="center">
            <template slot-scope="scope">
              <el-input-number v-model="scope.row.maxInPrice" :disabled=isOpenPrice controls-position="right" style="width: 100px" size="small" :controls="false" :max=99999999></el-input-number>
            </template>
          </el-table-column>
          <el-table-column
            label="商品库存"
            width="100"
            v-if="isOpenErp != 'true'"
            align="center">
            <template slot-scope="scope">
              <el-input v-model="scope.row.stock"></el-input>
            </template>
          </el-table-column>
          <el-table-column
            label="商品库存"
            width="100"
            v-if="isOpenErp == 'true' && isEdit"
            align="center">
            <template slot-scope="scope">
              <el-input v-model="scope.row.stock" disabled></el-input>
            </template>
          </el-table-column>
          <el-table-column
            label="库存预警值"
            width="100"
            align="center">
            <template slot-scope="scope">
              <el-input-number controls-position="right" style="width: 60px" size="small" :controls="false"  :max=99999999 v-model="scope.row.lowStock"></el-input-number>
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
          <el-table-column
            label="默认价格"
            align="center"
            prop="showPriceSkuStatus">
            <template slot-scope="scope">
              <el-switch
                active-value='1'
                inactive-value='0'
                v-model="scope.row.showPriceSkuStatus"
                @change="showPriceSkuStatus(scope.row)">
              </el-switch>
            </template>
          </el-table-column>
          <el-table-column
            label="操作"
            align="center">
            <template slot-scope="scope">
              <el-button
                type="text"
                @click="handleRemoveProductSku(scope.$index, scope.row)">删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-button
          type="primary"
          style="margin-top: 20px"
          @click="handleRefreshProductSkuList">刷新列表
        </el-button>
<!--        <el-button-->
<!--          type="primary"-->
<!--          style="margin-top: 20px"-->
<!--          @click="handleSyncProductSkuPrice">同步价格-->
<!--        </el-button>-->
<!--        <el-button-->
<!--          type="primary"-->
<!--          style="margin-top: 20px"-->
<!--          @click="handleSyncProductSkuStock">同步库存-->
<!--        </el-button>-->
      </el-form-item>
      <el-form-item label="属性图片：" v-if="hasAttrPic && value.specType === 1">
        <el-card shadow="never" class="cardBg">
          <div v-for="(item,index) in selectProductAttrPics">
            <div><span>{{item.name}}:</span></div>
            <single-upload v-model="item.pic"
                           style="width: 300px;display: inline-block;margin-left: 10px"></single-upload>
          </div>
        </el-card>
      </el-form-item>
<!--      <el-form-item label="商品参数：">-->
<!--        <el-card shadow="never" class="cardBg">-->
<!--          <div v-for="(item,index) in selectProductParam" :class="{littleMarginTop:index!==0}">-->
<!--            <div class="paramInputLabel">{{item.name}}:</div>-->
<!--            <el-select v-if="item.inputType===1" class="paramInput" v-model="selectProductParam[index].value" filterable>-->
<!--              <el-option-->
<!--                v-for="item in getParamInputList(item.inputList)"-->
<!--                :key="item"-->
<!--                :label="item"-->
<!--                :value="item">-->
<!--              </el-option>-->
<!--            </el-select>-->
<!--            <el-input v-else class="paramInput" v-model="selectProductParam[index].value"></el-input>-->
<!--          </div>-->
<!--        </el-card>-->
<!--      </el-form-item>-->
      <el-form-item label="零售价："prop="originalPrice" class="item">
        <el-input-number controls-position="right" :disabled=isOpenPrice v-model="domesticWarehouse.originalPrice" size="large" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="成本价：" class="item" v-if="isEdit">
        <el-input-number controls-position="right" :disabled=isOpenPrice v-model="domesticWarehouse.unitCostPrice" size="large" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="最高进货价：" class="item" v-if="isEdit">
        <el-input-number controls-position="right" :disabled=isOpenPrice v-model="domesticWarehouse.maxInPrice" size="large" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="会员价：" prop="price" v-if="value.specType === 0">
        <el-input-number controls-position="right" :disabled=isOpenPrice v-model="domesticWarehouse.price" size="large" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="初级加盟价：" prop="agentPrice" v-if="value.specType === 0">
        <el-input-number controls-position="right" :disabled=isOpenPrice v-model="domesticWarehouse.agentPrice" size="large" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="高级加盟价：" prop="secAgentPrice" v-if="value.specType === 0">
        <el-input-number controls-position="right" :disabled=isOpenPrice v-model="domesticWarehouse.secAgentPrice" size="large" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="区域加盟价：" prop="regionalAgentPrice" v-if="value.specType === 0">
        <el-input-number controls-position="right" :disabled=isOpenPrice v-model="domesticWarehouse.regionalAgentPrice" size="large" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="省级加盟价：" prop="provincialAgentPrice" v-if="value.specType === 0">
        <el-input-number controls-position="right" :disabled=isOpenPrice v-model="domesticWarehouse.provincialAgentPrice" size="large" :max=99999999></el-input-number>
      </el-form-item>
      <el-form-item label="库存预警值：" v-if="value.specType === 0 ">
        <el-input-number controls-position="right" v-model="domesticWarehouse.lowStock" size="large" :max=99999999 ></el-input-number>
      </el-form-item>
      <el-form-item label="商品库存：" v-if="isOpenErp != 'true'">
        <el-input v-model="domesticWarehouse.stock"></el-input>
      </el-form-item>
<!--      <el-form-item label="商品库存：" v-if="isOpenErp == 'true' && isEdit">-->
<!--        <el-input v-model="domesticWarehouse.stock" disabled></el-input>-->
<!--      </el-form-item>-->
      <el-form-item label="仓库商品上架：">
        <el-switch
          v-model="domesticWarehouse.status"
          :active-value="1"
          :inactive-value="0">
        </el-switch>
      </el-form-item>
      <el-form-item label="包邮：" v-show="false">
        <el-switch
          v-model="domesticWarehouse.transFee"
          :active-value="1"
          :inactive-value="0">
        </el-switch>
      </el-form-item>
      <el-form-item v-show="false" label="商品推荐：">
        <span style="margin-right: 10px">新品</span>
        <el-switch
          v-model="domesticWarehouse.newStatus"
          :active-value="1"
          :inactive-value="0">
        </el-switch>
        <span style="margin-left: 10px;margin-right: 10px">推荐</span>
        <el-switch
          v-model="domesticWarehouse.recommandStatus"
          :active-value="1"
          :inactive-value="0"
          @change="watchTransFee"
        >
        </el-switch>
      </el-form-item>
      <el-form-item label="运费模板：" v-if="domesticWarehouse.transFee === 1" v-show="false">
        <el-select
          v-model="domesticWarehouse.transportTemplateId"
          filterable
          placeholder="请选择运费模板">
          <el-option
            v-for="item in transportTemplateList"
            :key="item.id"
            :label="item.name"
            :value="item.id">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="税率模板：" prop="rateTemplateId">
        <el-select
          v-model="domesticWarehouse.rateTemplateId"
          filterable
          placeholder="请选择税率模板">
          <el-option
            v-for="item in rateTemplateList"
            :key="item.id"
            :label="item.name"
            :value="item.id">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item style="text-align: center">
        <el-button size="medium" @click="handlePrev">上一步</el-button>
        <el-button type="primary" size="medium" @click="handleNext('productDomesticForm')">下一步</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
  import {fetchListWithChildren} from '@/api/shop/productCate'
  import { listAllTemplate } from "@/api/shop/template";
  import { getSpecAndParamList } from '@/api/shop/productAttr'
  import SingleUpload from '@/components/Shop/Upload/singleUpload'
  import { listAllRateTemplate } from '@/api/shop/rateTemplate'
  import { checkIsWarehousing } from '@/api/shop/skuStock'


  export default {
    name: "ProductDomesticDetail",
    components: {SingleUpload},
    props: {
      value: Object,
      isOpenErp: String,
      isOpenPrice: Boolean,
      skuCodeInputOrNot: String,
      isEdit: {
        type: Boolean,
        default: false
      }
    },
    data() {
      return {
        warehouseTypeOptions:[],
        hasEditCreated:false,
        isShow:true,
        //选中商品分类的值
        selectProductCateValue: [],
        productCateOptions: [],
        brandOptions: [],
        rules: {
          name: [
            {required: true, message: '请输入商品名称', trigger: 'blur'},
            {min: 2, max: 140, message: '长度在 2 到 140 个字符', trigger: 'blur'}
          ],
          subTitle: [{required: true, message: '请输入商品副标题', trigger: 'blur'}],
          productCategoryId: [{required: true, message: '请选择商品分类', trigger: 'blur'}],
          brandId: [{required: true, message: '请选择商品品牌', trigger: 'blur'}],
          description: [{required: true, message: '请输入商品介绍', trigger: 'blur'}],
          requiredProp: [{required: true, message: '该项为必填项', trigger: 'blur'}],
          rateTemplateId: [{required: true, message: '请选择税率模板', trigger: 'blur'}],
          transportTemplateId:[{required: true, message: '请选择运费模板', trigger: 'blur'}],
          price: [{required: true, message: '请输入会员价', trigger: 'blur'}],
          agentPrice: [{required: true, message: '请输入初级加盟价', trigger: 'blur'}],
          secAgentPrice: [{required: true, message: '请输入高级加盟价', trigger: 'blur'}],
          regionalAgentPrice: [{required: true, message: '请输入区域加盟价', trigger: 'blur'}],
          provincialAgentPrice: [{required: true, message: '请输入省级加盟价', trigger: 'blur'}],
          originalPrice: [{required: true, message: '请输入零售价', trigger: 'blur'}],
        },
        transportTemplateList:[],
        rateTemplateList:[],
        //保税仓基本信息
        domesticWarehouse: {
          price:0,
          agentPrice:0,
          secAgentPrice:0,
          regionalAgentPrice:0,
          provincialAgentPrice:0,
          originalPrice:0,
          unitCostPrice:0,
          maxInPrice:0,
        },
        //选中的商品属性
        selectProductAttr: [],
        //选中的商品参数
        selectProductParam: [],
        // isOpenErp:null
        //可手动添加的商品属性
        selectProductAttrPics: [],
        //可手动添加的商品属性
        addProductAttrValue: [],
        //商品富文本详情激活类型
        activeHtmlName: 'pc',
        oldProductAttributeCategoryId:null,
        oldSkuValue: [],
        oldProductAttrPics:[]
      };
    },
    created() {
      this.getProductCateList();
      this.getDicts("sys_warehouse_type").then(response => {
        this.warehouseTypeOptions = response.data;
      });
      this.getTransportTemplateList();
      this.getRateTemplateList();
    },
    computed:{
      //是否有商品属性图片
      hasAttrPic() {
        if (this.selectProductAttrPics.length < 1) {
          return false;
        }
        return true;
      },
      //商品的编号
      productAttributeCategoryId(){
        return this.value.productAttributeCategoryId;
      },
      //商品的编号
      selectedAttrSpecIds(){
        return this.value.selectedAttrSpecIds;
      },
      //商品的编号
      selectedAttrParamIds(){
        return this.value.selectedAttrParamIds;
      },
      productId(){
        return this.value.id;
      },
    },
    watch: {
      productId:function (newValue) {
        if(!this.isEdit)return;
        if(this.hasEditCreated)return;
        if(!this.value.domesticWarehouse || !this.value.domesticWarehouse.id)return;
        if(newValue===undefined||newValue==null||newValue===0)return;
        this.handleEditCreated();
        this.watchTransFee(this.value.domesticWarehouse.transFee);
      },
      productAttributeCategoryId:function (newValue) {
        if(newValue == null || !newValue){
          return ;
        }
      },
      selectedAttrSpecIds:function (newValue) {
        if(newValue == null || !newValue || this.value.specType === 0){
          return ;
        }
        this.getProductAttrList(0, this.value.selectedAttrSpecIds,this.value.productAttributeCategoryId);
      },
      selectedAttrParamIds:function (newValue) {
        if(newValue == null || !newValue){
          return ;
        }
        this.getProductAttrList(1, this.value.selectedAttrParamIds,this.value.productAttributeCategoryId);
      },
      selectProductCateValue: function (newValue) {
        if (newValue != null && newValue.length === 2) {
          // alert(newValue[1])
          this.value.productCategoryId = newValue[1];
          this.value.productCategoryName= this.getCateNameById(this.value.productCategoryId);
        } else {
          this.value.productCategoryId = null;
          this.value.productCategoryName=null;
        }
      }
    },
    methods: {
      handleEditCreated() {
        this.domesticWarehouse = this.value.domesticWarehouse
        //根据商品属性分类id获取属性和参数
        // if(this.value.productAttributeCategoryId!=null){
        //   this.handleProductAttrChange(this.value.productAttributeCategoryId);
        // }
        for (let i = 0; i < this.value.skuStockDomesticList.length; i++) {
          if(this.domesticWarehouse.showPriceSkuId === this.value.skuStockDomesticList[i].id){
            this.value.skuStockDomesticList[i].showPriceSkuStatus = '1';
          }else {
            this.value.skuStockDomesticList[i].showPriceSkuStatus = '0';
          }
          this.value.skuStockDomesticList[i].spDataArr = this.spdataTospdataArr(this.value.skuStockDomesticList[i].spData);
        }
        this.hasEditCreated=true;
      },
      spdataTospdataArr(spdata){
        var spdataJson = JSON.parse(spdata);
        var spdataArr = [];
        for(var i = 0;i<spdataJson.length;i++){
          spdataArr.push(spdataJson[i].value);
        }
        return spdataArr;
      },
      getInputListArr(inputList) {
        return inputList.split(',');
      },
      handleRemoveProductAttrValue(idx, index,item) {

        this.selectProductAttr[idx].options.splice(index, 1);
        var obj = this.selectProductAttr[idx];
        for(var i = 0;i < obj.values.length;i++){
          if(item === obj.values[i]){
            obj.values.splice(i, 1);
          }
        }

        for(var j = 0;j < this.value.skuStockDomesticList.length;j++){
          let newSpData = [];
          let sku = this.value.skuStockDomesticList[j];
          let spData = JSON.parse(sku.spData);
          for(let z = 0; z < spData.length; z++){
            if(spData[z].value !== item){
              newSpData.push(spData[z]);
            }
          }
          this.value.skuStockDomesticList[j].spData = JSON.stringify(newSpData);
        }
        // this.selectProductAttr[idx].value.splice(index, 1);
      },
      getProductSkuSp(row, index,name) {
        let spData = JSON.parse(row.spData);
        for(var i = 0;i<spData.length;i++){
          if(spData[i].key === name){
            return spData[i].value;
          }
        }
        return null;
        // if(spData!=null&&index<spData.length){
        //   return spData[index].value;
        // }else{
        //   return null;
        // }
      },
      handleAddProductAttrValue(idx) {
        let options = this.selectProductAttr[idx].options;
        if (this.addProductAttrValue[idx] == null || this.addProductAttrValue[idx] == '') {
          this.$message({
            message: '属性值不能为空',
            type: 'warning',
            duration: 1000
          });
          return
        }
        if (options.indexOf(this.addProductAttrValue[idx]) !== -1) {
          this.$message({
            message: '属性值不能重复',
            type: 'warning',
            duration: 1000
          });
          return;
        }
        this.selectProductAttr[idx].options.push(this.addProductAttrValue[idx]);
        this.addProductAttrValue[idx] = null;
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
      getTransportTemplateList() {
        listAllTemplate().then(response => {
          this.transportTemplateList = response.data;
        });
      },
      getRateTemplateList() {
        listAllRateTemplate().then(response => {
          this.rateTemplateList = response.data;
        });
      },
      getCateNameById(id){
        let name=null;
        for(let i=0;i<this.productCateOptions.length;i++){
          for(let j=0;j<this.productCateOptions[i].children.length;j++){
            if(this.productCateOptions[i].children[j].value===id){
              name=this.productCateOptions[i].children[j].label;
              return name;
            }
          }
        }
        return name;
      },
      checkIsHaveShowPriceSkuStatus(){
        let showPriceSkuStatus = false;
        if(!this.value.skuStockDomesticList || this.value.skuStockDomesticList == null){
          return showPriceSkuStatus;
        }
        if(this.value.domesticWarehouse == null){
          this.value.domesticWarehouse = {};
        }
        for (let i = 0; i < this.value.skuStockDomesticList.length; i++) {
          if(this.value.skuStockDomesticList[i].showPriceSkuStatus === '1'){
            showPriceSkuStatus = true;
            this.value.domesticWarehouse.price = this.value.skuStockDomesticList[i].price;
            this.value.domesticWarehouse.agentPrice = this.value.skuStockDomesticList[i].agentPrice;
            this.value.domesticWarehouse.secAgentPrice = this.value.skuStockDomesticList[i].secAgentPrice;
            this.value.domesticWarehouse.regionalAgentPrice = this.value.skuStockDomesticList[i].regionalAgentPrice;
            this.value.domesticWarehouse.provincialAgentPrice = this.value.skuStockDomesticList[i].provincialAgentPrice;
          }
        }
        return showPriceSkuStatus;
      },
      handleNext(formName){
        if(this.value.specType === 1 && !this.checkIsHaveShowPriceSkuStatus()){
          this.$message({
            message: '请选择默认显示价格',
            type: 'error',
            duration:1000
          });
          return false;
        }
        /* if (this.value.specType == 1) {
          for (let i = 0; i < this.value.skuStockDomesticList.length; i++) {
            let item = this.value.skuStockDomesticList[i];

            if (item.enPrimeurPrice!=null && isNaN(item.enPrimeurPrice) == false && item.enPrimeurPrice <= 0) {
              console.info('xxxxxxxxxxxxx enPrimeurPrice < 0 ', item.enPrimeurPrice,typeof item.enPrimeurPrice);
              this.$message({
                message: '请输入大于0的期酒价',
                type: 'error',
                duration:1000
              });
              return false;
            }
          }
        } */

       /* this.value.skuStockBondedList.forEach(item=>{
          if (item.enPrimeurPrice <= 0) {
            this.$message({
              message: '请输入大于的期酒价',
              type: 'error',
              duration:1000
            });
            return false;
          }
        })*/
        this.$refs[formName].validate((valid) => {
          if (valid) {
            if(this.value.specType === 1){
              this.mergeProductAttrValue();
              this.mergeProductAttrPics();
            }else{
              this.mergeProductParam();
            }
            if(!this.isEdit){
              this.resetWarehouse();
            }
            this.value.domesticWarehouse = this.domesticWarehouse
            this.$emit('nextStep');
          } else {
            this.$message({
              message: '请输入正确的商品信息',
              type: 'error',
              duration:1000
            });
            return false;
          }
        });
      },
      resetWarehouse(){
        if(this.domesticWarehouse == null){
          this.domesticWarehouse = {};
        }
        this.domesticWarehouse.price = 0;
        this.domesticWarehouse.agentPrice = 0;
        this.domesticWarehouse.secAgentPrice = 0;
        this.domesticWarehouse.regionalAgentPrice = 0;
        this.domesticWarehouse.provincialAgentPrice = 0;
        this.domesticWarehouse.originalPrice = 0;
        this.domesticWarehouse.unitCostPrice = 0;
        this.domesticWarehouse.maxInPrice = 0;
      },
      handleBrandChange(val) {
        let brandName = '';
        for (let i = 0; i < this.brandOptions.length; i++) {
          if (this.brandOptions[i].value === val) {
            brandName = this.brandOptions[i].label;
            break;
          }
        }
        this.value.brandName = brandName;
      },
      getProductAttrList(type, ids,cid) {
        if(this.oldProductAttributeCategoryId == null){
          this.oldProductAttributeCategoryId = cid
        }
        getSpecAndParamList(ids).then(response => {
          let list = response.data;
          if (type === 0) {
            this.selectProductAttr = [];
            for (let i = 0; i < list.length; i++) {
              let options = [];
              let values = [];
              if (this.isEdit && cid === this.oldProductAttributeCategoryId && this.value.domesticWarehouse && this.value.domesticWarehouse.id) {
                if (list[i].handAddStatus === 1) {
                  //编辑状态下获取手动添加编辑属性
                  options = this.getEditAttrOptions(list[i].id);
                }
                //编辑状态下获取选中属性
                values = this.getEditAttrValues(list[i].name);
              }
              this.selectProductAttr.push({
                id: list[i].id,
                name: list[i].name,
                handAddStatus: list[i].handAddStatus,
                inputList: list[i].inputList,
                values: values,
                options: options
              });
            }
            if(this.isEdit && this.value.domesticWarehouse && this.value.domesticWarehouse.id){
              //编辑模式下刷新商品属性图片
              this.refreshProductAttrPics();
            }
          } else {
            this.selectProductParam = [];
            for (let i = 0; i < list.length; i++) {
              if(list[i] == null || list[i].id == null){
                continue;
              }
              let value=null;
              if(this.isEdit && this.value.domesticWarehouse && this.value.domesticWarehouse.id){
                //编辑模式下获取参数属性
                value= this.getEditParamValue(list[i].id);
              }
              this.selectProductParam.push({
                id: list[i].id,
                name: list[i].name,
                value: value,
                inputType: list[i].inputType,
                inputList: list[i].inputList
              });
            }
          }
        });
      },
      //获取属性的值
      getEditParamValue(id){
        for(let i=0;i<this.value.productAttributeValueDomesticList.length;i++){
          if(id===this.value.productAttributeValueDomesticList[i].productAttributeId){
            return this.value.productAttributeValueDomesticList[i].value;
          }
        }
      },
      //获取设置的可手动添加属性值
      getEditAttrOptions(id) {
        let options = [];
        for (let i = 0; i < this.value.productAttributeValueDomesticList.length; i++) {
          let attrValue = this.value.productAttributeValueDomesticList[i];
          if (attrValue.productAttributeId === id) {
            let strArr = attrValue.value.split(',');
            for (let j = 0; j < strArr.length; j++) {
              options.push(strArr[j]);
            }
            break;
          }
        }
        return options;
      },
      //获取选中的属性值
      getEditAttrValues(name) {
        let values = new Set();
        for(let i = 0; i < this.value.skuStockDomesticList.length; i++){
          let sku = this.value.skuStockDomesticList[i];
          let spData = JSON.parse(sku.spData);
          for(let j = 0; j < spData.length; j++){
            if(spData[j].key === name){
              values.add(spData[j].value);
            }
          }
        }
        return Array.from(values);
      },
      handleRefreshProductSkuList() {
        this.$confirm('刷新列表将导致sku信息重新生成，是否要刷新', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.refreshProductAttrPics(1);
          this.refreshProductSkuList();
        });
      },
      handleSyncProductSkuPrice(){
        this.$confirm('将同步第一个sku的价格到所有sku,是否继续', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          if(this.value.skuStockDomesticList!==null&&this.value.skuStockDomesticList.length>0){
            let tempSkuList = [];
            tempSkuList = tempSkuList.concat(tempSkuList,this.value.skuStockDomesticList);
            let price=this.value.skuStockDomesticList[0].price;
            for(let i=0;i<tempSkuList.length;i++){
              tempSkuList[i].price=price;
            }
            this.value.skuStockDomesticList=[];
            this.value.skuStockDomesticList=this.value.skuStockDomesticList.concat(this.value.skuStockDomesticList,tempSkuList);
          }
        });
      },
      handleSyncProductSkuStock(){
        this.$confirm('将同步第一个sku的库存到所有sku,是否继续', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          if(this.value.skuStockDomesticList!==null&&this.value.skuStockDomesticList.length>0){
            let tempSkuList = [];
            tempSkuList = tempSkuList.concat(tempSkuList,this.value.skuStockDomesticList);
            let stock=this.value.skuStockDomesticList[0].stock;
            let lowStock=this.value.skuStockDomesticList[0].lowStock;
            for(let i=0;i<tempSkuList.length;i++){
              tempSkuList[i].stock=stock;
              tempSkuList[i].lowStock=lowStock;
            }
            this.value.skuStockDomesticList=[];
            this.value.skuStockDomesticList=this.value.skuStockDomesticList.concat(this.value.skuStockDomesticList,tempSkuList);
          }
        });
      },
      refreshProductSkuList() {
        var attrs = [];
        var attrsName = [];
        var spDatas = [];
        for(var i = 0;i < this.selectProductAttr.length;i++){
          var attr = this.selectProductAttr[i];
          if(attr.values != null && attr.values.length > 0){
            attrsName.push(attr);
            attrs.push(attr.values);
          }
        }
        var re = this.doCombination(attrs);
        for(var i = 0;i < re.length;i++){
          let spData = [];
          for(var j = 0;j < re[i].length;j++){
            spData.push({key:attrsName[j].name,value:re[i][j]});
          }
          spDatas.push({
            spData: JSON.stringify(spData),
            spDataArr: re[i]
          });

        }
        if(this.value.skuStockDomesticList && this.value.skuStockDomesticList != null){
          for(var i = 0;i<this.value.skuStockDomesticList.length;i++){
            for(var j = 0;j<spDatas.length;j++){
              if(this.arrEuqalse(this.value.skuStockDomesticList[i].spDataArr,spDatas[j].spDataArr)){
                spDatas[j] = this.value.skuStockDomesticList[i];
              }
            }
          }
        }
        this.value.skuStockDomesticList = spDatas;
      },
      refreshProductAttrPics(type) {
        let selectProductAttrPicsOld = [];
        // this.selectProductAttrPics = [];
        var attrs = [];
        var attrsName = [];
        var spDatas = [];
        for(var i = 0;i < this.selectProductAttr.length;i++){
          var attr = this.selectProductAttr[i];
          if(attr.values != null && attr.values.length > 0){
            attrsName.push(attr);
            attrs.push(attr.values);
          }
        }
        var re = this.doCombination(attrs);
        if(re == null){
          return ;
        }
        for(var i = 0;i < re.length;i++){
          let pic=null;
          if(type == 1){
            pic=this.getProductSkuPic2(re[i]);
          }else {
            if(this.isEdit && this.value.domesticWarehouse && this.value.domesticWarehouse.id) {
              pic = this.getProductSkuPic(re[i]);
            }
          }
          selectProductAttrPicsOld.push({name: re[i], pic: pic})
        }
        this.selectProductAttrPics = selectProductAttrPicsOld;

      },
      //获取商品相关属性的图片
      getProductSkuPic(name){
        for(let i=0;i<this.value.skuStockDomesticList.length;i++){
          let spData = JSON.parse(this.value.skuStockDomesticList[i].spData);
          let f = 0;
          for(let j=0;j<spData.length;j++){
            if(name.indexOf(spData[j].value) != -1){
              f++;
            }
          }
          if(f === spData.length && this.value.skuStockDomesticList[i].pic && this.value.skuStockDomesticList[i].pic != 'null'){
            return process.env.VUE_APP_BASE_API + this.value.skuStockDomesticList[i].pic;
          }
        }
        return null;
      },
      getProductSkuPic2(re){
        for(var j = 0;j<this.selectProductAttrPics.length;j++){
          if(this.arrEuqalse(this.selectProductAttrPics[j].name,re)){
            if(this.selectProductAttrPics[j].pic && this.selectProductAttrPics[j].pic != 'null'){
              return this.selectProductAttrPics[j].pic;
            }
          }
        }
        return null;
      },
      //合并商品属性
      mergeProductAttrValue() {
        this.mergeProductParam();
        for (let i = 0; i < this.selectProductAttr.length; i++) {
          let attr = this.selectProductAttr[i];
          if (attr.handAddStatus === 1 && attr.options != null && attr.options.length > 0) {
            this.value.productAttributeValueDomesticList.push({
              productAttributeId: attr.id,
              value: this.getOptionStr(attr.options)
            });
          }
        }

      },
      mergeProductParam(){
        this.value.productAttributeValueDomesticList = [];
        for (let i = 0; i < this.selectProductParam.length; i++) {
          let param = this.selectProductParam[i];
          this.value.productAttributeValueDomesticList.push({
            productAttributeId: param.id,
            value: param.value
          });
        }
      },
      //合并商品属性图片
      mergeProductAttrPics() {
        for (let i = 0; i < this.selectProductAttrPics.length; i++) {
          for (let j = 0; j < this.value.skuStockDomesticList.length; j++) {
            if (this.arrEuqalse(this.value.skuStockDomesticList[j].spDataArr,this.selectProductAttrPics[i].name)) {
              this.value.skuStockDomesticList[j].pic = this.selectProductAttrPics[i].pic;
            }
          }
        }
      },
      getOptionStr(arr) {
        let str = '';
        for (let i = 0; i < arr.length; i++) {
          str += arr[i];
          if (i != arr.length - 1) {
            str += ',';
          }
        }
        return str;
      },
      handleRemoveProductSku(index, row) {
        let list = this.value.skuStockDomesticList;
        var obj = list[index];
        if(obj.id != null){
          checkIsWarehousing(obj.id).then(response => {
            if(response.code == 200){
              this.removeSku(list,index);
            }else{
              this.$message({
                message: response.msg,
                type: 'success',
                duration: 1000
              });
            }
          });
        }else{
          this.removeSku(list,index);
        }
      },
      removeSku(list,index){
        if (list.length === 1) {
          list.pop();
        } else {
          list.splice(index, 1);
        }
      },
      getParamInputList(inputList) {
        return inputList.split(',');
      },
      handlePrev() {
        if(this.value.specType === 1){
          this.mergeProductAttrValue();
          this.mergeProductAttrPics();
        }else{
          this.mergeProductParam();
        }
        this.value.domesticWarehouse = this.domesticWarehouse
        this.$emit('prevStep')
      },
      handleFinishCommit(){
        this.mergeProductAttrValue();
        this.mergeProductAttrPics();
        this.value.domesticWarehouse = this.domesticWarehouse
        this.$emit('finishCommit',this.isEdit);
      },
      doCombination(arr){
        if(arr == null || arr.length == 0){
          return [];
        }
        var count = arr.length - 1; //数组长度(从0开始)
        var tmp = [];
        var totalArr = [];// 总数组

        return doCombinationCallback(arr, 0);//从第一个开始
        //js 没有静态数据，为了避免和外部数据混淆，需要使用闭包的形式
        function doCombinationCallback(arr, curr_index) {
          for(var i = 0;i<arr[curr_index].length;i++) {
            tmp[curr_index] = arr[curr_index][i];//以curr_index为索引，加入数组
            //当前循环下标小于数组总长度，则需要继续调用方法
            if(curr_index < count) {
              doCombinationCallback(arr, curr_index + 1);//继续调用
            }else{
              totalArr.push(tmp);//(直接给push进去，push进去的不是值，而是值的地址)
            }

            //js  对象都是 地址引用(引用关系)，每次都需要重新初始化，否则 totalArr的数据都会是最后一次的 tmp 数据；
            var oldTmp = tmp;
            tmp = [];
            for(var j = 0;j<oldTmp.length;j++) {
              tmp.push(oldTmp[j]);
            }
          }
          return totalArr;
        }
      },
      arrEuqalse(arr1, arr2) {
        if (!arr1 || !arr2) {
          return false;
        }
        if (arr1.length != arr2.length) {
          return false;
        }
        for (var i = 0; i < arr2.length; i++) {
          if (arr1.indexOf(arr2[i]) == -1) {
            return false;
          }
        }
        for (var i = 0; i < arr1.length; i++) {
          if (arr2.indexOf(arr1[i]) == -1) {
            return false;
          }
        }
        return true;
      },
      showPriceSkuStatus(row){
        if (row.showPriceSkuStatus === '1'){
          for (let i = 0; i < this.value.skuStockDomesticList.length; i++) {
            if(row != this.value.skuStockDomesticList[i]){
              this.value.skuStockDomesticList[i].showPriceSkuStatus = '0';
            }else {
              this.value.skuStockDomesticList[i].showPriceSkuStatus = '1';
              this.domesticWarehouse.price = row.price;
              this.domesticWarehouse.agentPrice = row.agentPrice;
              this.domesticWarehouse.secAgentPrice = row.secAgentPrice;
              this.domesticWarehouse.regionalAgentPrice = row.regionalAgentPrice;
              this.domesticWarehouse.provincialAgentPrice = row.provincialAgentPrice;
            }
          }
        }
      },
      watchTransFee(value){
        if(value == 0){
          this.rules.transportTemplateId = [];
        }else{
          this.rules.transportTemplateId = [{required: true, message: '请选择运费模板', trigger: 'blur'}];
        }
      }
    }
  }
</script>

<style scoped>
.item /deep/ .el-form-item__label{
  text-decoration:line-through
}
</style>

<template> 
  <div class="app-container">
    <el-card class="filter-container" shadow="never">
      <div>
        <i class="el-icon-search"></i>
        <span>筛选搜索</span>
        <el-button
          style="float:right"
          type="primary"
          @click="handleSearchList()"
          size="small">
          查询搜索
        </el-button>
        <el-button
          style="float:right;margin-right: 15px"
          @click="handleResetSearch()"
          size="small">
          重置
        </el-button>
      </div>
      <div style="margin-top: 15px">
        <el-form :inline="true" :model="listQuery" size="small" label-width="140px">
          <el-form-item label="发货单编号：">
            <el-input v-model="listQuery.deliveryQueryId" class="input-width" placeholder="发货单编号"></el-input>
          </el-form-item>
          <el-form-item label="订单编号：">
            <el-input v-model="listQuery.orderSn" class="input-width" placeholder="订单编号"></el-input>
          </el-form-item>
          <el-form-item label="收货人手机号：">
            <el-input v-model="listQuery.receiverPhone" class="input-width" placeholder="收货人手机号"></el-input>
          </el-form-item>
          <el-form-item label="快递单号：">
            <el-input v-model="listQuery.deliverySn" class="input-width" placeholder="快递单号"></el-input>
          </el-form-item>
          <el-form-item label="快递公司：">
            <el-select v-model="listQuery.deliveryCompany" class="input-width" placeholder="全部" clearable>
              <el-option v-for="item in orderTypeOptions"
                         :key="item.id"
                         :label="item.companyName"
                         :value="item.id">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="发货单状态：">
            <el-select v-model="listQuery.status" class="input-width" placeholder="全部" clearable>
              <el-option v-for="item in deliveryStatusEnum"
                         :key="item.code"
                         :label="item.name"
                         :value="item.code">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="创建时间：">
            <el-date-picker
              class="input-width"
              v-model="listQuery.createTime"
              value-format="yyyy-MM-dd"
              type="date"
              placeholder="请选择时间">
            </el-date-picker>
            -
            <el-date-picker
              class="input-width"
              v-model="listQuery.createTimeEnd"
              value-format="yyyy-MM-dd"
              type="date"
              placeholder="请选择时间">
            </el-date-picker>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
    <el-card class="operate-container" shadow="never">
      <i class="el-icon-tickets"></i>
      <span>数据列表</span>
      <!--      <el-button size="mini" type="primary" class="btn-add" @click="batchDelivery()">批量发货</el-button>-->
      <el-button size="mini" type="primary" class="btn-add" @click="handleSelectProduct()">导出报表</el-button>
    </el-card>
    <div class="table-container">
      <el-table ref="orderTable"
                :data="shopOrderDeliveryList"
                style="width: 100%;"
                @selection-change="handleSelectionChange"
                v-loading="listLoading" border>
        <el-table-column type="selection" width="50" align="center" v-if="false"/>
        <el-table-column label="发货单编号" width="90" align="center">
          <template slot-scope="scope">{{ scope.row.deliveryId }}</template>
        </el-table-column>
        <el-table-column label="订单编号" width="160" align="center">
          <template slot-scope="scope">{{ scope.row.orderSn }}</template>
        </el-table-column>
        <el-table-column label="收货人姓名" width="120" align="center">
          <template slot-scope="scope">{{ scope.row.receiverName }}</template>
        </el-table-column>
        <el-table-column label="收货人手机号" width="120" align="center">
          <template slot-scope="scope">{{ scope.row.receiverPhone }}</template>
        </el-table-column>
        <el-table-column label="收货地址" width="300" align="center">
          <template slot-scope="scope">{{ scope.row.receiveAddress }}</template>
        </el-table-column>
        <el-table-column label="创建时间" width="180" align="center">
          <template slot-scope="scope">{{ scope.row.deliveryOrderCreateTime }}</template>
        </el-table-column>
        <el-table-column label="快递公司" align="center" width="150">
          <template slot-scope="scope">{{ scope.row.deliveryCompany }}</template>
        </el-table-column>
        <el-table-column label="快递单号" align="center">
          <template slot-scope="scope">{{ scope.row.deliverySn }}</template>
        </el-table-column>
        <el-table-column label="发货单状态" width="120" align="center">
          <template slot-scope="scope">{{ scope.row.deliveryStatus | formatStatus }}</template>
        </el-table-column>
        <el-table-column label="操作" width="250" align="center">
          <template slot-scope="scope">
            <el-button
              size="mini"
              @click="handleViewOrder(scope.$index, scope.row)"
            >查看订单
            </el-button>
            <el-button
              size="mini"
              @click="handleCloseOrder(scope.$index, scope.row)"
              v-show="scope.row.deliveryStatus === 8"
            >
              修改发货信息
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-container">
      <el-pagination
        background
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        layout="total, sizes,prev, pager, next,jumper"
        :current-page.sync="listQuery.pageNum"
        :page-size="listQuery.pageSize"
        :page-sizes="[5,10,15]"
        :total="total">
      </el-pagination>
    </div>
    <br><br><br>

    <!--    导入报表弹框-->
    <el-dialog :title="delivery.title" :visible.sync="delivery.open" width="500px" append-to-body>
      <div class="personalupload_top">
        <ul class="set1" id="advert_img" style="">
          <li>上传文件</li>
          <li>
            <span class="size13">
              <input v-model="mytext2" name="textfield" type="text" id="textfield1" readonly="readonly">
            </span>
            <el-button name="button" type="primary" id="button1" round>浏览</el-button>
            <!--              <button name="button" type="primary" id="button1">浏览</button>-->
            <span style="float:left;" class="file">
              <input
                name="receipts"
                v-on:change="handlePreview($event)"
                type="file"
                multiple="multiple"
                ref="file"
                id="receipts"
                size="45">
              </input>
            </span>
          </li>
        </ul>
        <div class="submit">
          <el-button class="button2" @click="submitButton()" type="primary">确认</el-button>
        </div>
      </div>
    </el-dialog>
    <el-dialog
      title="添加发货信息"
      :visible.sync="closeOrder.dialogVisible" width="50%"
    >
      <el-row :gutter="10" class="mb8">
        <el-button type="primary" @click="handleAdd" size="small">添加</el-button>
      </el-row>
      <el-row :gutter="10" class="mb8">
        <el-table ref="deliverOrderTable"
                  style="width: 100%;"
                  :data="tableData" border
        >
          <el-table-column label="配送方式" align="center">
            <template slot-scope="scope">
              <el-select v-model="scope.row.id" placeholder="请选择物流公司" disabled>
                <el-option v-for="item in orderTypeOptions"
                           :key="item.id"
                           :label="item.companyName"
                           :value="item.id"
                >
                </el-option>
              </el-select>
            </template>

          </el-table-column>
          <el-table-column label="物流单号" align="center">
            <template slot-scope="scope">
              <el-input size="small" v-model="scope.row.deliverySn" disabled></el-input>
            </template>
          </el-table-column>

          <el-table-column label="打包图片" align="center" >
              <template slot-scope="scope">
                <div class="img-item" >

                  <!-- <el-input size="small" v-model="scope.row.deliverySn"></el-input> -->
                  <template v-if="scope.row.pic && !scope.row.pic[0].hasOwnProperty('uid')">
                      <el-image v-for="(item,index) in scope.row.pic" :key="index"
                      :src="getFilePath(item)"
                      @click="getPreViewData(scope.row.pic,index)"
                      style="width: 50px; height: 50px;">
                        <div slot="error" class="image-slot">
                          <img style="width: 50px; height: 50px;" :src="defaultImageUrl" @click="getPreViewData(scope.row.pic,index)">
                        </div>
                      </el-image>
                  </template>
                  <template v-if="scope.row.uploadImgs && scope.row.uploadImgs.length != 0">
                      <el-image v-for="(item,index) in scope.row.uploadImgs" :key="index"
                        :src="item.url"
                        @click="getPreViewData(scope.row.uploadImgs,index)"
                        style="width: 50px; height: 50px;">
                          <div slot="error" class="image-slot">
                            <img style="width: 50px; height: 50px;" :src="defaultImageUrl" @click="getPreViewData(scope.row.uploadImgs,index)">
                          </div>
                      </el-image>
                  </template>
                  <template v-else></template>
                </div>
            </template>
          </el-table-column>

          <el-table-column label="操作" align="center" width="100px">
            <template slot-scope="scope">
              <el-button
                size="mini"
                type="text"
                icon="el-icon-delete"
                @click="handleDelete(scope.$index)"
                style="color:red;"
              >删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-row>
      <span slot="footer" class="dialog-footer">
        <el-button @click="closeOrder.dialogVisible = false" size="small">取 消</el-button>
        <el-button type="primary" @click="handleCloseOrderConfirm" size="small">确 定</el-button>
      </span>
    </el-dialog>

    <!-- 点击添加，弹出对话框 -->
    <el-dialog title="添加发货信息" :visible.sync="addExpressInfo"  append-to-body width="400px" @close="closeDialog">
      <el-form>
        <el-form-item label="配送方式" prop="expressCompany"  label-width="100px" >
            <el-select v-model="formObj.expressCompany"  placeholder="请选择物流公司" clearable >
                <el-option v-for="item in orderTypeOptions"
                    :key="item.id"
                    :label="item.companyName"
                    :value="item.id"
                >
                </el-option>
            </el-select>
        </el-form-item>

        <el-form-item label="物流单号" prop="expressNo"  label-width="100px" >
          <el-input v-model="formObj.expressNo" placeholder="请输入送货单号" maxlength="20" clearable
                    style="width:220px;"
                    />
        </el-form-item>


        <el-form-item label="上传打包图片" prop="uploadImgs" label-width="100px" >
          <el-upload
            class="upload-demo"
            ref="uploads"
            action="#"
            :before-upload="beforeUploads"
            :http-request="requestUploads"
            :file-list="fileList"
            show-file-list
            multiple
            :limit="3"
            :on-change="onChangeImg"
            :on-remove="handleRemove"
            :on-exceed="uploadExceed"
            list-type="picture">
            <el-button size="small" type="primary">点击上传</el-button>
          </el-upload>

        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="handleCloseDialog" size="small">取 消</el-button>
        <el-button type="primary" @click="handleComfirm" size="small">确 定</el-button>
      </div>
    </el-dialog>

    <!-- 预览大图 -->
    <el-dialog v-if="previewImg" :visible.sync="previewImg" width="40%" destroy-on-close  append-to-body center title="预览大图" style="height: 1000px;">
      <el-carousel :autoplay="false" height="500px" trigger="click" :initial-index="initialIndex" indicator-position="outside">
        <el-carousel-item v-for="item in preViewImgArr" :key="item">
          <el-image :src="item" class="img-item" style="width: 100%; height: 100%;">
            <div slot="error" class="image-slot">
              <img style="width: 100%; height: 100%;" :src="defaultImageUrl" >
            </div>
          </el-image>
        </el-carousel-item>
      </el-carousel>
    </el-dialog>

    <logistics-dialog v-model="logisticsDialogVisible"></logistics-dialog>
  </div>
</template>
<script>
import {
  deliverFetchList,
  getdDliverByOrderId,
  deleteOrder,
  warehouseDeliveryReport,
  batchDelivery,
  companyAll,
  uploadReceiptVoucher
} from '@/api/shop/order'
import LogisticsDialog from '@/views/shop/order/components/logisticsDialog';
import {DeliveryStatusEnum} from "@/enums/shop/orderEnum";
import defaultIcon from '@/assets/default_images/load_failure.jpg'

const defaultListQuery = {
  pageNum: 1,
  pageSize: 10,
  orderSn: null,
  warehouseType: 1,
  receiverKeyword: null,
  status: null,
  orderType: null,
  sourceType: null,
  createTime: null,
  deliveryQueryId: null
};

export default {
  name: "orderList",
  components: {LogisticsDialog},
  data() {
    return {
      listQuery: Object.assign({}, defaultListQuery),
      listLoading: true,
      shopOrderDeliveryList: [],
      list: null,
      total: null,
      file: null,
      showPrise: true,
      operateType: null,
      multipleSelection: [],
      companyName: null,
      orderTypeOption: '',
      tableData: [{}],
      delivery: {
        open: false,
        title: '',
        content: null,
      },
      closeOrder: {
        dialogVisible: false,
        content: null,
        orderIds: []
      },
      deliveryStatusEnum: DeliveryStatusEnum,
      mytext: [],
      mytext2: [],
      iputFile: null,
      orderTypeOptions: [],
      // 表单参数
      form: {},
      persons: Object.assign({}, defaultListQuery),
      logisticsDialogVisible: false,

      // 二级添加发货信息弹框
      addExpressInfo: false,
      formObj: {
        expressCompany: null,
        expressNo: null,
        uploadImgs: null
      },

      // 上传图片相关
      dialogImageUrl: '',
      dialogVisible: false,
      disabled: false,
      // 选择的图片数组
      uploadFiles: [],
      fileList: [],
      defaultImageUrl: defaultIcon,
      // 预览图片所需
      previewImg: false,
      preViewImgArr: [],
      initialIndex: 0

    }
  },
  activated() {
    if (!this.$route.meta.isUseCache) {
      let formData = new FormData();
      companyAll(formData).then(response => {
        this.orderTypeOptions = response.rows;
      });
      this.handleResetSearch();
      this.getList();
    }
  },
  beforeRouteLeave(to, from, next) {
    if (from.name === 'Deliver') {
      from.meta.isUseCache = false;
    }
    next();
  },
  created() {
    // let formData = new FormData();
    // companyAll(formData).then(response => {
    //   this.orderTypeOptions = response.rows;
    // });
    // this.getList();
  },
  filters: {
    addressFormat(o) {
      if (o != null) {
        return o.receiverProvince + '   ' + o.receiverCity + '   ' + o.receiverRegion + '   ' + o.receiverDetailAddress;
      }
    },
    formatStatus(code) {
      for (const o of DeliveryStatusEnum) {
        if (o.code === code) {
          return o.name;
        }
      }
    },
  },
  methods: {
    // 上传图片相关
    handleRemove(file, fileList) {
      console.log(fileList)
    },

    // 限制上传个数y
    uploadExceed(file) {
      this.msgError("最多上传3张图片")
    },

    // 覆盖默认的上传行为
    requestUploads(file, fileList) {
      // this.expressInfo.pictureFiles = this.$refs.uploads.uploadFiles
    },
    onChangeImg(file,fileList) {
      this.formObj.uploadImgs = fileList
    },

    beforeUploads(file) {
      const fileMaxSize = this.fileMaxSize;
      if (file.type != "image/jpeg" && file.type != "image/jpg" && file.type != "image/png") {
        this.msgError('文件上传错误，请上传图片类型为,如：JPG，PNG后缀的文件。');
      } else if (file.size > fileMaxSize * 1024 * 1024) {
        this.msgError('上传图片不能大于' + fileMaxSize.toString() + "M");
      } else {
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = () => {
          this.pictureImgBase64 = reader.result;
        };
      }
    },

    getFilePath(path) {
      return path ? process.env.VUE_APP_BASE_API + path : null
    },
    getPreViewData(arr,index) {
      let newArr = [];   //避免图片累加
      arr.forEach(v => {
        if(v.hasOwnProperty('uid')) {
          newArr.push(v.url)
          this.preViewImgArr = newArr
        }else{
          let url = this.getFilePath(v)
          newArr.push(url)
          this.preViewImgArr = newArr
        }
      })
      this.initialIndex = index
      this.previewImg = true
    },

    closeDialog() {
      this.formObj = {
        expressCompany: null,
        expressNo: null,
        uploadImgs: null
      }
      this.fileList = []
    },

    //点击取消二级弹窗
    handleCloseDialog() {
      this.formObj = {
        expressCompany: null,
        expressNo: null,
        uploadImgs: null
      }
      this.fileList = []
      this.addExpressInfo = false
    },

    //二级弹窗点击确定
    handleComfirm() {
      if(this.formObj.expressCompany == null) {
        this.msgError("请选择配送方式");
        return;
      }
      if(this.formObj.expressNo == null) {
        this.msgError("请输入物流单号");
        return;
      }
      let newObj = {};
      newObj.id = this.formObj.expressCompany;
      newObj.deliverySn = this.formObj.expressNo;
      if (this.formObj.uploadImgs){
        let arr = [];
        let picNameList = []
        this.formObj.uploadImgs.map(v => {
          arr.push(v.raw)
          picNameList.push(v.raw.name)
        })
        newObj.pic = arr
        newObj.picNameList = picNameList
        newObj.uploadImgs = this.formObj.uploadImgs
      }
      this.tableData.push(newObj)
      this.formObj.expressCompany = null;
      this.formObj.expressNo = null;
      this.formObj.uploadImgs = null
      this.fileList = [];
      this.addExpressInfo = false;
    },


    //删除按钮
    handleDelete(index) {
      console.log(index);
      this.$delete(this.tableData, index);
    },
    //点击添加按钮
    handleAdd() {
      // this.tableData.push({})
      this.addExpressInfo = true
    },
    handleResetSearch() {
      this.listQuery = Object.assign({}, defaultListQuery);
      this.getList();
    },
    handleSearchList() {
      this.listQuery.pageNum = 1;
      this.getList();
    },
    handleSelectionChange(val) {
      this.multipleSelection = val;
    },
    handleViewOrder(index, row) {
      this.$router.push({path: '/shop/order/deliver/orderDetail', query: {id: row.deliveryId}})
    },
    handleCloseOrder(index, row) {
      this.tableData = [];
      this.closeOrder.dialogVisible = true;
      console.log('this.orderTypeOptions',this.orderTypeOptions)
      if (row.waybillNumber != null) {
        this.tableData = JSON.parse(row.waybillNumber);
        this.tableData.forEach(item=>{
          item.id = Number(item.id)
        })
        console.log('handleCloseOrder',this.tableData)
      }
      this.closeOrder.orderIds = [row.deliveryId];
    },
    handleDeliveryOrder(index, row) {
      let listItem = this.covertOrder(row);
      this.$router.push({path: '/shop/order/deliverOrderList', query: {list: [listItem]}})
    },
    handleViewLogistics(index, row) {
      this.logisticsDialogVisible = true;
    },
    handleDeleteOrder(index, row) {
      let ids = [];
      ids.push(row.id);
      this.deleteOrder(ids);
    },
    handleBatchOperate() {
      if (this.multipleSelection == null || this.multipleSelection.length < 1) {
        this.$message({
          message: '请选择要操作的订单',
          type: 'warning',
          duration: 1000
        });
        return;
      }
      if (this.operateType === 1) {
        //批量发货
        let list = [];
        for (let i = 0; i < this.multipleSelection.length; i++) {
          if (this.multipleSelection[i].status === 1) {
            list.push(this.covertOrder(this.multipleSelection[i]));
          }
        }
        if (list.length === 0) {
          this.$message({
            message: '选中订单中没有可以发货的订单',
            type: 'warning',
            duration: 1000
          });
          return;
        }
        this.$router.push({path: '/shop/deliverOrderList', query: {list: list}})
      } else if (this.operateType === 2) {
        //关闭订单
        this.closeOrder.orderIds = [];
        for (let i = 0; i < this.multipleSelection.length; i++) {
          this.closeOrder.orderIds.push(this.multipleSelection[i].id);
        }
        this.closeOrder.dialogVisible = true;
      } else if (this.operateType === 3) {
        //删除订单
        let ids = [];
        for (let i = 0; i < this.multipleSelection.length; i++) {
          ids.push(this.multipleSelection[i].id);
        }
        this.deleteOrder(ids);
      }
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
/*    imageToBase64 (file) {
      let reader = new FileReader()
      reader.readAsDataURL(file)
      reader.onload = () => {
        console.log('file 转 base64结果：' + reader.result)
        return  reader.result
      }
      reader.onerror = function (error) {
        console.log('Error: ', error)
      }
    },*/
    handleCloseOrderConfirm() {
      /*if (this.tableData.length <= 0) {
        this.$message({
          message: '请先填写快递信息',
          type: 'warning',
          duration: 1000
        });
        return;
      }*/
      //删除空对象
      for (let i = 0; i < this.tableData.length; i++) {
        let obj = this.tableData[i];
        if (obj.id == null || obj.id === '') {
          this.tableData.splice(i, 1);
          i--
        }
      }

		let params = new FormData()
      params.append('orderId', this.closeOrder.orderIds);
      if (this.tableData && this.tableData.length > 0) {
        params.append('expressCompanyModel',JSON.stringify(this.tableData));
        console.log('expressCompanyModel',JSON.stringify(this.tableData))
        this.tableData.forEach(item=>{
          console.log('item',item)
          if (item.pic && item.pic.length>0){
            item.pic.forEach(pic=>{
              console.log('aaa',pic)
              params.append('files', pic);
            })
          }
        })
      }

      getdDliverByOrderId(params).then(response => {
        this.tableData = [];
        this.closeOrder.orderIds = [];
        this.closeOrder.dialogVisible = false
        this.$message({
          message: '修改成功',
          type: 'success',
          duration: 1000
        })
        this.getList();
      })
    },
    getList() {
      this.listLoading = true;
      deliverFetchList(this.listQuery).then(response => {
        this.shopOrderDeliveryList = response.rows;
        console.log('this.shopOrderDeliveryList',this.shopOrderDeliveryList)
        this.total = response.total;
        this.listLoading = false;
      });
    },
    getDeliveryCompanyNameById(id) {
      for (const o of this.orderTypeOptions) {
        if (o.id == id) {
          return o.companyName;
        }
      }
    },
    deleteOrder(ids) {
      this.$confirm('是否要进行该删除操作?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        let params = new URLSearchParams();
        params.append("ids", ids);
        deleteOrder(params).then(response => {
          this.$message({
            message: '删除成功！',
            type: 'success',
            duration: 1000
          });
          this.getList();
        });
      })
    },
    covertOrder(order) {
      let address = order.receiverProvince + order.receiverCity + order.receiverRegion + order.receiverDetailAddress;
      let listItem = {
        orderId: order.id,
        orderSn: order.orderSn,
        receiverName: order.receiverName,
        receiverPhone: order.receiverPhone,
        receiverPostCode: order.receiverPostCode,
        address: address,
        deliveryCompany: null,
        deliverySn: null
      };
      return listItem;
    },
    resolveBlob(res) {
      const link = document.createElement("a");//通过a标签
      link.style.display = "none";
      link.setAttribute("555555", "3.xls")
      document.body.removeChild(link);
    },
    handleSelectProduct() {
      warehouseDeliveryReport(this.listQuery).then(response => {
        this.download(response.msg);
      });
    },
    batchDelivery() {
      // this.reset();
      // const id = row.id || this.ids
      // getOrderReturnReason(id).then(response => {
      this.delivery.open = true;
      this.delivery.title = "批量发货";
      // });
    },
    handlePreview(e) {
      this.iputFile = e;
      const inputFileName = e.target.files[0].name;
      this.mytext2 = inputFileName;
      const fileType = inputFileName.split('.')[1];
      if (!(fileType == "xlsx" || fileType == "xls")) {
        this.$message({
          message: '上传文件类型只能是 xlsx 或者是 xls',
          type: 'warning'
        });
        this.mytext2 = null;
        this.$refs.file.value = ''
      }
    },
    submitButton() {
      if (this.iputFile == null) {
        this.$message({
          message: '请上传excel文件',
          type: 'warning'
        });
      } else {
        const inputFile = this.iputFile.target.files[0];
        let blob = new Blob([inputFile], {type: 'application/octer-stream'});
        let formData = new FormData();
        formData.append("receipts", blob);
        batchDelivery(formData).then(response => {
          this.$message({
            message: response.msg,
            type: 'success',
            duration: 1000
          });
          this.iputFile = null;
          this.mytext2 = "";
          this.$refs.file.value = ''
          this.delivery.open = false;
          this.getList();
        });
      }
    },
  }
}
</script>
<style scoped>
.input-width {
  width: 203px;
}

.btn-add {
  float: right;
  margin-left: 10px;
}

.file input {
  width: 261px;
  height: 27px;
  opacity: 0;
  filter: Alpha(Opacity=0);
  position: absolute;
  margin-left: -0px;
}

.size13 input {
  width: 200px;
  background: #FFF;
  height: 25px;
  line-height: 25px;
  padding-left: 5px;
  border: 1px solid #c3d7ef;
}

.filebtn {
  margin-left: 5px;
  width: 64px;
  height: 0px;
  border: 0px;
}

#button1 {
  margin-left: 5px;
  padding-bottom: 20px;
  /*width:64px;*/
  height: 20px;
  border: 0px;
}

.set1 li {
  margin-top: 15px;
  width: 100%;
  float: left;
  /*overflow:hidden;*/
}

.button2 {
  margin-top: 40px;
  font-size: 10px;
  margin-left: 400px;
  /*float: right;*/
}

/deep/ .el-upload-list--picture .el-upload-list__item-thumbnail {
  width: 118px!important;
}
/deep/ .el-upload-list__item .el-icon-close {
  display: block;
}

.img-item {
  display: flex;
  justify-content: space-evenly;
  flex-wrap: wrap;
}
</style>



<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Supplier详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">主键id:</div></td>
                                <td><div class="cell">{{supplierData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">供应商编号:</div>
                                </td><td><div class="cell">{{supplierData.code}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">供应商名称:</div>
                                </td><td><div class="cell">{{supplierData.name}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">联系人:</div>
                                </td><td><div class="cell">{{supplierData.contact}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">联系地址:</div>
                                </td><td><div class="cell">{{supplierData.contactAddress}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">手机:</div>
                                </td><td><div class="cell">{{supplierData.mobile}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">座机:</div>
                                </td><td><div class="cell">{{supplierData.phone}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">email:</div>
                                </td><td><div class="cell">{{supplierData.email}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">开户银行:</div>
                                </td><td><div class="cell">{{supplierData.depositBank}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">开户账号:</div>
                                </td><td><div class="cell">{{supplierData.depositAccount}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">应付款币种:</div>
                                </td><td><div class="cell">{{supplierData.payableCurrency}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">应付款余额:</div>
                                </td><td><div class="cell">{{supplierData.payableBalance}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">状态:</div>
                                </td><td><div class="cell">{{supplierData.status}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">备注:</div>
                                </td><td><div class="cell">{{supplierData.remark}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getSupplierDetailsData } from "@/api/erp/supplier";

    export default {
        name: "SupplierDetails",
        data() {
            return {
               supplierData:{}
            };
        },

        created() {
            var id = this.$route.params.id;
            this.openLoading();
            this.getList(id);
        },
        methods: {
            /** 查询服务器信息 */
            getList(id) {
                getSupplierDetailsData(id).then(response => {
                    this.supplierData = response.data;
                    this.loading.close();
                });
            },
            // 打开加载层
            openLoading() {
                this.loading = this.$loading({
                    lock: true,
                    text: "拼命读取中",
                    spinner: "el-icon-loading",
                    background: "rgba(0, 0, 0, 0.7)"
                });
            }
        }
    };
</script>

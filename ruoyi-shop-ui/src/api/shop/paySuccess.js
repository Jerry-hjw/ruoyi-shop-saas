import axios from '../../utils/request'
import {getEnv, getVersion, uuid} from "../api";

// 获取订单列表信息的api
export const getConfig = (warehouseType) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: { "warehouse_type" : warehouseType }
  };
  console.log("data:" +JSON.stringify(params))
  return axios.post(`${getEnv().apiServer}/config/getConfig`, params)
    .then(response => {
      return response.data
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

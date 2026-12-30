import axios from '../../utils/request'
import {getEnv, getVersion, uuid} from "../api";

// 联动银行卡支付页面数据
export const payByUpop = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/upop/payByUpop`, params)
    .then(response => {
      return response
    })
    .catch(function (error) {
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};


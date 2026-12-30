import axios from '../../utils/request'
import {getEnv, getVersion, uuid} from "../api";

// 获取首页显示的两个分类
export const getCateProductByHome = () => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: {}
  };
  return axios.post(`${getEnv().apiServer}/product/getCateProductByHome`, params)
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
// 通过关键字搜索
export const getHotKeyword = () => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: {}
  };
  return axios.post(`${getEnv().apiServer}/product/getHotKeyword`, params)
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

// 通过关键字搜索
export const getProductByKeyword = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/product/getProductByKeyword`, params)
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


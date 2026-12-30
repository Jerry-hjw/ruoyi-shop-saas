import axios from '../../utils/request'
import {getEnv, getVersion, uuid} from "../api";

// 查詢商品列表
export const getSearchProductList = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion(),
      "isNoloading":true
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/product/getSearchProduct`, params)
    .then(response => {
      return response
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

// 查詢商品列表（新品）
export const getNewProductList = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/home/getNewProductList`, params)
    .then(response => {
      return response
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

// 获取动态查询对象
export const getDynamicQueryObject = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/product/getDynamicQueryObject`, params)
    .then(response => {
      return response
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

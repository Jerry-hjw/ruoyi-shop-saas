import axios from '../../utils/request'
import {getEnv, getVersion, uuid} from "../api";

// 获取商品分類列表
export const getProductCategoryList = (parentId) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: {
      "parent_id": parentId
    }
  };
  return axios.post(`${getEnv().apiServer}/category/getProductCategoryList`, params)
    .then(response => {
      return response;
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

// 获取商品分類
export const getProductCategory = (id) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: {
      "id": id
    }
  };
  return axios.post(`${getEnv().apiServer}/category/getProductCategory`, params)
    .then(response => {
      return response;
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

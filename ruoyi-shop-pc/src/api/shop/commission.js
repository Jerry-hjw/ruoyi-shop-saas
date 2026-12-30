import axios from '../../utils/request'
import {getEnv, getVersion, uuid} from "../api";

// 获取简介
export const getCommissionProfile = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: {
      data
    }
  };
  return axios.post(`${getEnv().apiServer}/commission/getCommissionProfile`, params)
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

//获得佣金明细
export const getCommissionList = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/commission/getCommissionList`, params)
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

//获得佣金详细
export const getCommissionDetail = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/commission/getCommissionDetail`, params)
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

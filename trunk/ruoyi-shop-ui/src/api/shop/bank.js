import axios from '../../utils/request'
import {getEnv, getVersion, uuid} from "../api";

// 查询
export const getBankAccountList = (id) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: {
      id
    }
  };
  return axios.post(`${getEnv().apiServer}/bankAccount/getBankAccountList`, params)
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

// 增加
export const saveBankAccount = (data) => {
  console.log("data:" + JSON.stringify(data));
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/bankAccount/saveBankAccount`, params)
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

// 编辑
export const editBankAccount = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/bankAccount/editBankAccount`, params)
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


// 编辑
export const editBankAccountIsDefault = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/bankAccount/editBankAccountIsDefault`, params)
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

// 删除
export const deleteBankAccount = (id) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: {
      id
    }
  };
  return axios.post(`${getEnv().apiServer}/bankAccount/deleteBankAccount`, params)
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

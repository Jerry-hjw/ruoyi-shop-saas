package com.ruoyi.cms.model;

import java.io.Serializable;

public class UploadImgResultModel implements Serializable {

    /**
     * 错误码.
     * 0：沒錯誤
     */
    private Integer errno;

    /**
     * 具体的内容.
     * ["圖片地址1", "圖片地址2", "圖片地址3", ......]
     */
    private String[] data;

    public Integer getErrno() {
        return errno;
    }

    public void setErrno(Integer errno) {
        this.errno = errno;
    }

    public String[] getData() {
        return data;
    }

    public void setData(String[] data) {
        this.data = data;
    }

}

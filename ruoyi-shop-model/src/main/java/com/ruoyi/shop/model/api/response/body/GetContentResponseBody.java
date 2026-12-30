package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

/**
 * PrivacyPolicyResponseBody
 *
 * @author haojun.wu
 */
public class GetContentResponseBody extends ResponseBody {

    @ApiModelProperty(value = "頁面內容", required = true, example = "CHINESE - privacy.policy.content")
    private String content;

    @ApiModelProperty(value = "頁面标题", required = true, example = "CHINESE - 用户协议")
    private String title;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}

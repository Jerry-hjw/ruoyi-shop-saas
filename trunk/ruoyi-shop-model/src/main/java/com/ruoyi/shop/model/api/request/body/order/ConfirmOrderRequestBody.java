package com.ruoyi.shop.model.api.request.body.order;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import lombok.Data;

/**
 * GetContentRequestBody
 *
 * @author ruoyi
 */
@Data
public class ConfirmOrderRequestBody extends RequestBody {

    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}

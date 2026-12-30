package com.ruoyi.shop.model.api.response.body.address;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import lombok.Data;

import java.util.List;

@Data
public class ModifyReceiveAddressResponseBody extends ResponseBody {
    List<MemberReceiveAddressModel> getReceiveAddressLis;
}

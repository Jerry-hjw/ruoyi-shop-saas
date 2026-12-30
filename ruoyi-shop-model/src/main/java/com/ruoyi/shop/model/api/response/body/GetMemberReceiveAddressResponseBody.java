package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.shop.model.api.response.body.address.MemberReceiveAddressModel;
import lombok.Data;

import java.util.List;

@Data
public class GetMemberReceiveAddressResponseBody extends ResponseBody {
    List<MemberReceiveAddressModel> getReceiveAddressLis;
}

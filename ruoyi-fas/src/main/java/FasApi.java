import com.ruoyi.fas.util.AES;
import com.ruoyi.fas.util.CommonUtil;
import com.ruoyi.fas.util.TransUtil;
import model.CommonBean;

import java.util.UUID;

public class FasApi {
    public String trans106(String userName, String bankcard, String idcard) throws Exception {
        String merchkey = "__REDACTED_KEY__";
        AES aes = new AES(merchkey.getBytes(), merchkey.length());
        CommonBean trans = new CommonBean();
        trans.setTranscode("106");
        trans.setVersion("0100");
        trans.setOrdersn(UUID.randomUUID().toString().replaceAll("-", ""));
        trans.setDsorderid(System.currentTimeMillis() + "");
        // 使用相应的商户号即可
        trans.setMerchno("0000000000036500");
        trans.setUsername(aes.encrypt(userName));
        trans.setBankcard(aes.encrypt(bankcard));
        trans.setIdtype("01");
        trans.setIdcard(aes.encrypt(idcard));

        TransUtil tu = new TransUtil();
        byte[] reponse = tu.packet(trans, merchkey);
        // URL换成相应的环境 即可
//		String response = CommonUtil.post("http://__REDACTED_IP__/jxdata/api/auth/jm/execute.do", reponse);
        String response = CommonUtil.post("http://__REDACTED_IP__:9003/jxdata/api/auth/jm/execute.do", reponse);
        return response;
    }
}

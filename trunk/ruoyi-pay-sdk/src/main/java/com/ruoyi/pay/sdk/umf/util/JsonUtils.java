package com.ruoyi.pay.sdk.umf.util;

public class JsonUtils {

//    private static final ObjectMapper MAPPER = new ObjectMapper()
//            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
//            .setSerializationInclusion(JsonInclude.Include.NON_NULL);

    private JsonUtils() {
    }

    public static String toJson(Object object) {
//        try {
//            return MAPPER.writeValueAsString(object);
//        } catch (JsonProcessingException e) {
//            throw new RuntimeException(e);
//        }
        return GsonUtils.objectToJson(object);
    }

    public static <T> T fromJson(String json, Class<T> tClass) {
//        try {
//            return MAPPER.readValue(json, tClass);
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
        return GsonUtils.jsonToObject(json, tClass);
    }

}

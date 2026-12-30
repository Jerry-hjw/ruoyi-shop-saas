package com.ruoyi.foreign.api.utils;


public class LocationUtils {

    private static final double EARTH_RADIUS = 6378.137;

    /**
     * 通过经纬度获取距离(单位：米)
     *
     * @param lat1
     * @param lng1
     * @param lat2
     * @param lng2
     * @return
     */
    public static double getDistance(double lat1, double lng1, double lat2, double lng2) {

        double radLat1 = rad(lat1);
        double radLat2 = rad(lat2);
        double a = radLat1 - radLat2;
        double b = rad(lng1) - rad(lng2);
        double s = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2) + Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(b / 2), 2)));
        s = s * EARTH_RADIUS;
        s = Math.round(s * 10000d) / 10000d;
        // 转换成米
        s = Math.round(s * 1000d);

        return s;
    }

    private static double rad(double d) {
        return d * Math.PI / 180.0;
    }

    public static void main(String[] args) throws Exception {
        // 113.543824,22.213972
        // 113.556994,22.264958
        System.out.println(getDistance(22.20963917, 113.53223945, 22.259890, 113.551430));
        System.out.println(getDistance(22.213972, 113.543824, 22.264958, 113.556994));
    }

}

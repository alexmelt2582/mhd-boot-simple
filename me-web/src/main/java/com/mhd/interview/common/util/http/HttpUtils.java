package com.mhd.interview.common.util.http;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;

import java.net.HttpCookie;
import java.util.List;
import java.util.Map;

/**
 * Http 工具类
 *
 * @author zhao-hao-dong
 **/
public class HttpUtils {
    private HttpUtils() {
    }

    /**
     * HTTP post 请求
     * <p>
     * 为什么要封装该方法，因为 HttpUtil 默认封装的方法，没有允许传递 headers 参数
     *
     * @param url     URL
     * @param headers 请求头
     * @param form    请求体
     * @return 请求结果
     */
    public static String post(String url, Map<String, String> headers, Map<String, Object> form) {
        try (HttpResponse response = HttpRequest.post(url)
                .addHeaders(headers)
                .form(form)
                .execute()) {
            return response.body();
        }
    }

    /**
     * HTTP post 请求
     * <p>
     * 为什么要封装该方法，因为 HttpUtil 默认封装的方法，没有允许传递 headers 参数
     *
     * @param url     URL
     * @param headers 请求头
     * @param form    请求体
     * @return 请求结果
     */
    public static List<HttpCookie> postCookie(String url, Map<String, String> headers, Map<String, Object> form) {
        try (HttpResponse response = HttpRequest.post(url)
                .addHeaders(headers)
                .form(form)
                .execute()) {
            return response.getCookies();
        }
    }

    /**
     * HTTP get 请求
     * <p>
     * 为什么要封装该方法，因为 HttpUtil 默认封装的方法，没有允许传递 headers 参数
     *
     * @param url     URL
     * @param headers 请求头
     * @return 请求结果
     */
    public static String get(String url, Map<String, String> headers) {
        try (HttpResponse response = HttpRequest.get(url)
                .addHeaders(headers)
                .execute()) {
            return response.body();
        }
    }
}

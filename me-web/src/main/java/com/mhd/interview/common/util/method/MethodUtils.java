package com.mhd.interview.common.util.method;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Method 工具类
 *
 * @author zhao-hao-dong
 **/
public class MethodUtils {
    private MethodUtils() {
    }

    /**
     * 根据方法和传入的参数值，获取请求参数
     * <p>
     * 如果方法的参数中含有 MultipartFile 类型，自动忽略
     * <p>
     * 如果方法的参数中含有 RequestBody 注解，则直接将该参数的值作为请求参数，默认是 JSON 形式，不需要处理
     * <p>
     * 如果方法的参数中含有 RequestParam 注解，则使用注解中的 value 属性作为 key，否则使用参数名作为 key
     *
     * @param method 方法
     * @param args   参数值
     * @return 请求参数
     * @author zhao-hao-dong
     */
    public static String getParameter(Method method, Object[] args) {
        if (method == null || args == null) {
            throw new IllegalArgumentException("method or args is null");
        }
        List<Object> argList = new ArrayList<>();
        Parameter[] parameters = method.getParameters();
        for (int i = 0; i < parameters.length; i++) {
            // 过滤掉不能序列化的类型: MultiPartFile
            if (args[i] instanceof MultipartFile || args[i] instanceof HttpServletRequest || args[i] instanceof HttpServletResponse) {
                continue;
            }
            // 如果参数存在注解 RequestBody，则将该参数的值直接添加到 argList 中，默认是 JSON 形式，不需要处理
            RequestBody requestBody = parameters[i].getAnnotation(RequestBody.class);
            if (requestBody != null) {
                argList.add(args[i]);
            }
            // 如果参数存在注解 RequestParam，则判断该参数的值，如果 RequestParam 注解中的 value 属性不为空，则使用该属性的值作为 key，否则使用参数名作为 key
            RequestParam requestParam = parameters[i].getAnnotation(RequestParam.class);
            if (requestParam != null) {
                Map<String, Object> map = new HashMap<>(2);
                String key = parameters[i].getName();
                if (!StrUtil.isEmpty(requestParam.value())) {
                    key = requestParam.value();
                }
                map.put(key, args[i]);
                argList.add(map);
            }
            // 如果参数不存在注解 RequestBody 和 RequestParam，则将该参数的值直接添加到 argList 中
            if (requestBody == null && requestParam == null) {
                argList.add(args[i]);
            }
        }
        if (argList.isEmpty()) {
            return null;
        }
        return JSON.toJSONString(argList);
    }
}

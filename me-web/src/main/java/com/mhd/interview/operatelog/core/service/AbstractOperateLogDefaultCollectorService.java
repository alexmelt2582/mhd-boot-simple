package com.mhd.interview.operatelog.core.service;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.ArrayUtil;
import com.alibaba.fastjson2.JSON;
import com.mhd.interview.operatelog.core.annotation.OperateLog;
import com.mhd.interview.operatelog.core.enums.OperateResultEnum;
import lombok.extern.slf4j.Slf4j;
import com.mhd.interview.common.util.exception.ThrowableUtils;
import com.mhd.interview.common.util.ip.IpUtils;
import com.mhd.interview.common.util.method.MethodUtils;
import com.mhd.interview.operatelog.core.vo.OperateLogVO;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 操作日志收集器默认接口抽象类
 *
 * @author zhao-hao-dong
 **/
@Slf4j
public abstract class AbstractOperateLogDefaultCollectorService implements OperateLogCollectorService {
    @Override
    public OperateLogVO collectLog(ProceedingJoinPoint joinPoint, LocalDateTime startTime, Object result, Throwable exception) {
        // 获取方法签名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        // 获取方法对象
        Method method = signature.getMethod();
        // 获取注解对象
        OperateLog operateLog = method.getAnnotation(OperateLog.class);
        // 如果不记录日志，直接返回
        if (operateLog == null || !operateLog.enable()) {
            return null;
        }

        OperateLogVO operateLogVO = new OperateLogVO();
        try {
            //operateLogVO.setUserId();
            operateLogVO.setOperateModule(operateLog.module());
            operateLogVO.setOperateDescription(operateLog.description());
            // 如果注解中的类型不为空，则根据注解中类型填写操作类型。
            if (ArrayUtil.isNotEmpty(operateLog.type())) {
                operateLogVO.setOperateType(operateLog.type()[0].getType());
            }
            if (exception != null) {
                operateLogVO.setOperateResult(OperateResultEnum.ERROR.getCode());
                operateLogVO.setOperateExceptionDetail(ThrowableUtils.getStackTrace(exception).getBytes());
            } else {
                operateLogVO.setOperateResult(OperateResultEnum.SUCCESS.getCode());
            }
            // 方法路径
            String methodName = joinPoint.getTarget().getClass().getName() + "." + signature.getName() + "()";
            operateLogVO.setRequestMethod(methodName);
            if (operateLog.logArgs()) {
                operateLogVO.setRequestParams(MethodUtils.getParameter(method, joinPoint.getArgs()));
            }
            if (operateLog.logResultData()) {
                operateLogVO.setRequestResult(JSON.toJSONString(result));
            }
            operateLogVO.setRequestIp(IpUtils.getClientIp());
            operateLogVO.setRequestAddress(IpUtils.getCityInfo(operateLogVO.getRequestIp()));
            operateLogVO.setRequestBrowser(IpUtils.getBrowser());
            operateLogVO.setDuration(LocalDateTimeUtil.between(startTime, LocalDateTime.now()).toMillis());
            //operateLogVO.setOtherParams(new HashMap<>());
        } catch (Throwable ex) {
            log.error("[operateLog][默认收集日志时，发生异常，其中参数是 joinPoint({}) operateLog({}) result({}) exception({}) ]",
                    joinPoint, operateLog, result, exception, ex);
        }
        extractCollectLog(joinPoint, startTime, result, exception, operateLogVO);
        return operateLogVO;
    }

    public abstract void extractCollectLog(ProceedingJoinPoint joinPoint, LocalDateTime startTime, Object result, Throwable exception, OperateLogVO operateLogVO);
}

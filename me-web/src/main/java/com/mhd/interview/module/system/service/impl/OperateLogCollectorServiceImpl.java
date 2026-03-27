package com.mhd.interview.module.system.service.impl;

import com.mhd.interview.operatelog.core.service.AbstractOperateLogDefaultCollectorService;
import com.mhd.interview.operatelog.core.vo.OperateLogVO;
import com.mhd.interview.holder.LoginUserContextHolder;
import org.aspectj.lang.ProceedingJoinPoint;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * @author zhao-hao-dong
 **/
@Component
public class OperateLogCollectorServiceImpl extends AbstractOperateLogDefaultCollectorService {

    @Override
    public void extractCollectLog(ProceedingJoinPoint joinPoint, LocalDateTime startTime, Object result, Throwable exception, OperateLogVO operateLogVO) {
        // 根据 token 获取登录用户信息
        Long currentUserId = LoginUserContextHolder.getCurrentUserId();
        // 如果 currentUserId 为空，则代表目前是用户登录
        if (currentUserId != null) {
            operateLogVO.setUserId(currentUserId);
        } else {
            //// 如果是登录，从 request 中获取
            //HttpServletRequest request = ServletUtils.getRequest();
            //if (request == null) {
            //    operateLogVO = null;
            //    return;
            //}
            //SystemUserVO systemUserVO = BeanUtil.toBean(request.getAttribute(GlobalConstant.REQUEST_LOGIN_KEY), SystemUserVO.class);
            //if (systemUserVO != null && systemUserVO.getId() != null) {
            //    operateLogVO.setUserId(systemUserVO.getId());
            //} else {
            //    operateLogVO = null;
            //}
        }
    }
}

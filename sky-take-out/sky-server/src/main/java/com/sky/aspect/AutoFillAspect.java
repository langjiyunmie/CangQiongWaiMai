package com.sky.aspect;

import com.sky.annotation.AutoFill;
import com.sky.constant.AutoFillConstant;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;
import java.lang.reflect.Method;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * 自定义切面类，实现公共字段自动填充处理逻辑
 * 编写这个类时，查看 Method包是否导入错误，不是导入java的internal包，而是reflect下的包
 */
// 标识切面类
@Aspect
// 将生命周期交给Spring管理
@Component
// 需要日志工具标识信息
@Slf4j
public class AutoFillAspect {
    /**
     * 切入点
     */
    // "execution(* com.sky.mapper.*.*(..))" :匹配mapper包下的所有子包的所有方法
    // @annotation(com.sky.annotation.AutoFill) : 指定AutoFill注解
    @Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotation.AutoFill)")
    public void autoFillPointCut(){

    }
    /**
     * 前置通知，在通知中进行公共字段的填充
     * JoinPoint: 连接点，通知方法可以通过 JoinPoint 读取这次调用的运行时信息（方法名、目标对象、参数等）。
     */
    @Before("autoFillPointCut()")
    public void autoFill(JoinPoint joinPoint){
        log.info("开始进行公共字段自动填充。。。");

        // 获取到当前被拦截的方法上数据库操作类型
        MethodSignature signature =  (MethodSignature) joinPoint.getSignature();// 方法签名对象
        AutoFill autoFill = signature.getMethod().getAnnotation(AutoFill.class);// 获得方法上的注解对象
        OperationType operationType = autoFill.value();// 获得数据库操作类型

        // 获取到当前拦截的方法的参数--实体对象
        /*
         *  joinPoint.getArgs() 返回的是被拦截方法的运行时参数数组。长度等于该方法声明的参数个数（0..n），顺序与方法签名一致。
            例如方法 insert(User user)，args.length == 1，args[0] 是 User；
            方法 updateById(Long id, User user)，args.length == 2，args[0] 是 id，args[1] 是 User。
            因此：直接用 Object entity = args[0]; 只有在你确定被拦截的方法第一个参数就是要填充的实体时才安全。否则会拿到 ID、整型、String 等非实体类型并导致反射/强转异常或逻辑错误。

         *  最简单（但有前提）：如果你能保证 mapper 方法第一个参数总是实体，这样只需要 Object entity = args[0]; 即可
         * */
        Object[] args = joinPoint.getArgs();
        if(args == null || args.length == 0){
            return;
        }

        Object entity = args[0];

        // 准备赋值的数据
        LocalDateTime now = LocalDateTime.now();
        Long currendId = BaseContext.getCurrentId();

        // 根据当前不同的操作类型，为对应的属性通过反射来赋值
        if(operationType == OperationType.INSERT){
            // Insert方法有四个公共四段
            // 输入参数要用实现好的常量类，不容易输入错误  setCreateTime --> AutoFillConstant.SET_CREATE_TIME
            try {
                Method setCreateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class);
                Method setCreateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_USER,Long.class);
                Method setUpdateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                Method setUpdateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER,Long.class);
                // 通过反射为对象的属性赋值
                setCreateTime.invoke(entity,now);
                setCreateUser.invoke(entity,currendId);
                setUpdateTime.invoke(entity,now);
                setUpdateUser.invoke(entity,currendId);

            } catch (Exception e)  {
                e.printStackTrace();
            }
        } else if (operationType == OperationType.UPDATE){
            try {
                Method setUpdateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                Method setUpdateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_USER, Long.class);

                setUpdateTime.invoke(entity,now);
                setUpdateUser.invoke(entity,currendId);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }



    }
}

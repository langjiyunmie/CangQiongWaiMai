package com.sky.interceptor;

import com.alibaba.druid.sql.visitor.functions.If;
import com.sky.constant.JwtClaimsConstant;
import com.sky.context.BaseContext;
import com.sky.properties.JwtProperties;
import com.sky.result.PageResult;
import com.sky.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.logging.Log;
import org.aspectj.weaver.patterns.IToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * jwt令牌校验的拦截器
 */
@Component
@Slf4j
public class JwtTokenUserInterceptor implements HandlerInterceptor {
    @Autowired
    private JwtProperties jwtProperties;
    /*
    * 当客户端（如浏览器）发送一个请求到Spring MVC应用时，这个请求首先被DispatcherServlet接收。
    * DispatcherServlet会根据请求的URL找到对应的Handler（即Controller中的方法）以及拦截器（Interceptor）。
    * 在调用Controller方法之前，DispatcherServlet会调用拦截器的preHandle方法，并传入三个参数：
    * HttpServletRequest：封装了HTTP请求的信息，如请求头、参数、URL等。
    * HttpServletResponse：用于设置HTTP响应的信息，如状态码、响应头等。
    * Object handler：这是处理请求的处理器，通常是一个HandlerMethod对象（对应Controller中的一个方法）。*/
    public boolean preHandle(HttpServletRequest request,HttpServletResponse response,Object handler) throws Exception{
        //instanceof 是 Java 中的一个关键字，用于判断一个对象是否是一个特定类（或接口）的实例，
        //或者是否是其子类的实例。它返回一个布尔值：如果对象是指定类型的实例，则返回 true；否则返回 false。
        if(!( handler instanceof HandlerMethod)){
            /*
            因为拦截器配置可能会拦截到静态资源请求（比如CSS、JS、图片等）。对于静态资源，我们通常不需要进行JWT令牌校验，所以直接放行。
            也就是说，我们只关心进入Controller方法的请求，这些请求通常是我们定义的API接口，需要认证。而静态资源是直接返回文件，不需要认证。
            */
            return true;
        }
        // 1.从请求头中获取 token
        String token = request.getHeader(jwtProperties.getUserTokenName());
        try {
            log.info("jwt校验：{}", token);
            /*
            * 在JWT中，Claims有三种类型：
            * 注册声明（Registered claims）：这些是一组预定义的声明，不是强制性的，但推荐使用，包括iss（签发者）、exp（过期时间）、sub（主题）、aud（受众）等。
            * 公共声明（Public claims）：可以由使用JWT的人随意定义。
            * 私有声明（Private claims）：用于在同意使用它们的各方之间共享信息，既不是注册声明也不是公共声明。*/
            // JWT解析需要两个关键参数：密钥和令牌字符串
            Claims claims = JwtUtil.parseJWT(jwtProperties.getUserSecretKey(),token);
            //.toString()
            //将上一步得到的Object转换为String。这是因为我们不知道实际存储时是什么类型，但我们知道它应该可以表示为字符串。
            Long userId = Long.valueOf(claims.get(JwtClaimsConstant.USER_ID).toString());
            log.info("当前用户id: ",userId);
            BaseContext.setCurrentId(userId);
            return true;
        } catch (Exception e){
            // 不通过，响应401状态码
            response.setStatus(401);
            return false;
        }
    }
}
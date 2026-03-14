package com.Haoea.projectDemo.interceptor;

import com.Haoea.projectDemo.pojo.Result;
import com.Haoea.projectDemo.untils.JWTUtil;
import com.Haoea.projectDemo.untils.ThreadLoaclUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;
@Component
public class TokenInterceptor implements HandlerInterceptor {
//    @Autowired
//    RedisTemplate<String,String> redisTemplate;
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return true;
        }

        //获取存储在标签头上的token
        String token = request.getHeader("Authorization");
        try {
            //抛异常代表JWT数据有误
            Map<String, Object> stringObjectMap = JWTUtil.parseToken(token);

//            String s = redisTemplate.opsForValue().get("token");
//            if(s == null) {
//                throw new RuntimeException("token发生更改");
//            }

            //打印测试
            stringObjectMap.forEach( (k,v)->{
                System.out.println(k+":"+v);
            });
            //存储Token内容
            ThreadLoaclUtil.set(stringObjectMap);
            return true;
        } catch (Exception e) {
            response.setStatus(401);
            return false;

        }


    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler,
                                Exception ex) throws Exception {
        //表示页面渲染结束后，清除token的数据，防止内存泄漏
        ThreadLoaclUtil.remove();
    }
}

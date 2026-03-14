package com.Haoea.projectDemo.exception;

import ch.qos.logback.core.util.StringUtil;
import com.Haoea.projectDemo.pojo.Result;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(value = Exception.class)
    public Result registerExceptionHandler(Exception e) {
        e.printStackTrace();
        System.out.println("填写不规范");


//        方法	            null	    空字符串 ""	空白字符串 " "	有内容 "abc"
//        hasLength(str)	❌ false	❌ false	✅ true     	✅ true
//        isEmpty()	        ❌ NPE	    ✅ true  	❌ false	    ❌ false
//        isBlank()	        ❌ NPE	    ✅ true	    ✅ true     	❌ false
        return Result.error(StringUtils.hasLength(e.getMessage())?e.getMessage():"操作有误");
    }
}

package com.Haoea.projectDemo.pojo;

import lombok.Data;

@Data
public class Result<T>{
    private Integer code;
    private String msg;
    private T data;
    public Result(){
    }
    public Result(Integer code, String msg, T data){
        this.code = code;
        this.msg = msg;
        this.data = data;
    }
    public static <E> Result<E> success(E data){
        Result<E> result = new Result<E>(0,"success",data);
        return result;
    }
    public static Result success(){
        return new Result<>(0,"success",null);
    }
    public static Result<String> error(String msg){
        return new Result<>(1, msg, null);
    }
}

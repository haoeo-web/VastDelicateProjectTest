package com.Haoea.projectDemo.contrller;

import com.Haoea.projectDemo.Service.UserService;
import com.Haoea.projectDemo.pojo.Result;
import com.Haoea.projectDemo.pojo.User;
import com.Haoea.projectDemo.pojo.UserDTO.UserUpdateDTO;
import com.Haoea.projectDemo.untils.JWTUtil;
import com.Haoea.projectDemo.untils.ThreadLoaclUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.hibernate.validator.constraints.URL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
@Validated//启用参数校验
@Slf4j
public class UserController {

    @Autowired
    UserService userService;
//    @Autowired
//    RedisTemplate<String,String> redisTemplate;

    @PostMapping("/register")//pattern样式，regexp正则表达式,在这里是限定5到16个字符
    public Result register(@Pattern(regexp = "^\\S{2,16}$")String username,
                           @Pattern(regexp = "^\\S{2,16}$")String password) {
        User userMsg = userService.findUserByUsername(username);
        if (userMsg == null) {
            boolean register = userService.register(username, password);
            if (register) {
                System.out.println("注册成功!");

                return Result.success();
            }
            else {
                throw new RuntimeException();
            }
        }
        else {
            System.out.println("注册失败");
            return Result.error("用户名已存在！");
        }

    }
    @PostMapping("/login")
    public Result<String> login(@RequestParam @Pattern(regexp = "^\\S{2,16}$") String username,
                                @RequestParam @Pattern(regexp = "^\\S{2,16}$")String password) {
        User userMsgByUsername = userService.findUserByUsername(username);
            if(userMsgByUsername == null) {
                return Result.error("用户名错误");
            }
            if(!password.equals(userMsgByUsername.getPassword())) {
                return Result.error("密码错误");
            }
        String token=userService.userLogin(username, password);
        log.info("用户 {} 登录成功", username);
        System.out.println("#{s}");
        return Result.success(token);
    }

    @PatchMapping("/update")
    public Result<String> UpdateUser(@Valid @RequestBody User user) {
        System.out.println(user);
        String msg = userService.updateUserInfo(user);
        if(msg!=null){
            return Result.error(msg);
        }
        return Result.success("更新成功");
    }

    @PatchMapping("/updatePic")
    public Result<String> UpdatePic(@URL @RequestParam String url){
        userService.updatePic(url);
        return Result.success("头像更新成功");
    }

    @PatchMapping("/updatePass")
    public Result<String> UpdatePass(@RequestParam @NotBlank(message = "原始密码不能为空") String oldPass,
                                     @RequestParam @NotBlank(message = "新密码不能为空")String newPass,
                                     @RequestParam @NotBlank(message = "确认密码不能为空")String reNewPass,
                                     @RequestHeader("Authorization") String token){
        Map<String,Object> claims = ThreadLoaclUtil.get();
        String username= claims.get("username").toString();
        Integer id= (Integer) claims.get("id");

        User userByUsername = userService.findUserByUsername(username);

        if(!userByUsername.getPassword().equals(oldPass)){
            return Result.error("原始密码不正确");
        }

        if(!reNewPass.equals(newPass)){
            return Result.error("密码不一致");
        }

        if (oldPass.equals(newPass)) {
            return Result.error("新密码不能与旧密码相同");
        }

        userService.updatePass(newPass,id);
//        更新密码，删除原先的token记录
//        redisTemplate.opsForValue().getOperations().delete("token");
        return Result.success("密码更新成功");
    }

    @GetMapping("/userInfo")
    public Result<User> getUserInfo() {
        Map<String,Object> userInfo= ThreadLoaclUtil.get();
        String username=userInfo.get("username").toString();
        User user = userService.findUserByUsername(username);
        return Result.success(user);
    }

    @GetMapping
    public Result<User> getUserByUserById(@RequestParam int userId) {
        User userByUserId = userService.getUserById(userId);
        return Result.success(userByUserId);
    }
}

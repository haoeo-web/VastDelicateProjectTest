package com.Haoea.projectDemo.Service.Impl;

import com.Haoea.projectDemo.Mapper.UserMapper;
import com.Haoea.projectDemo.Service.UserService;
import com.Haoea.projectDemo.pojo.User;
import com.Haoea.projectDemo.untils.JWTUtil;
import com.Haoea.projectDemo.untils.ThreadLoaclUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    UserMapper userMapper;
//    @Autowired
//    RedisTemplate<String,String> redisTemplate;
    @Override
    public boolean register(String username, String password) {
        int i = userMapper.registerUser(username, password);
        return i > 0;
    }

    @Override
    public User findUserByUsername(String username) {
        User user = userMapper.findUserByUserName(username);
        return user;
    }


    @Override
    public String updateUserInfo(User user) {
        Map<String,Object> token= ThreadLoaclUtil.get();
        Integer id = (Integer) token.get("id");
        User userByUserName = userMapper.findUserByUserName(user.getUsername());
        if(userByUserName!=null&& userByUserName.getId()!=id){
            return "该用户名已存在！";
        }
        user.setUpdateTime(LocalDateTime.now());
        //获取token中的id值

        System.out.println(id);

        user.setId(id);

        userMapper.update(user);
        return null;
    }

    @Override
    public void updatePic(String url) {
        Map<String,Object> o = ThreadLoaclUtil.get();
        Integer id = (Integer) o.get("id");
        userMapper.updatePic(url,id);

    }

    @Override
    public void updatePass(String newPass,Integer id) {
        userMapper.updatePass(newPass,id);
    }

    @Override
    public String userLogin(String username, String password) {
        Map<String,Object> UserMap=new HashMap<>();
        UserMap.put("username",username);
        UserMap.put("id",findUserByUsername(username).getId());

        String token= JWTUtil.genJWT(UserMap);
        //持久化存储在redis，和token一样12h消失
//        redisTemplate.opsForValue().set("token",token,12, TimeUnit.HOURS);
        return token;
    }

    @Override
    public User getUserById(Integer id) {
        User userById = userMapper.getUserById(id);
        return userById;
    }

//    @Override
//    public Result checkEmpty(String username, String password) {
//        if(username == null||username.trim().isEmpty()) {
//            return Result.error("用户名不能为空");
//        }
//        if(password == null||password.trim().isEmpty()) {
//            return Result.error("密码不能为空");
//        }
//        return Result.success();
//    }
}

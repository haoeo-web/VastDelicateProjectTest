package com.Haoea.projectDemo.Mapper;

import com.Haoea.projectDemo.pojo.User;
import com.Haoea.projectDemo.pojo.UserDTO.UserUpdateDTO;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;

@Mapper
public interface UserMapper {

    @Select("select * from user where username=#{userName}")
    public User findUserByUserName(String userName);

    @Insert("insert into user(username,password,create_time,update_time)" +
            "values (#{username},#{password},now(),now())")
    public int registerUser(String username, String password);

    @Update("update user " +
            "set username=#{username}," +
            " nickname=#{nickname}," +
            "email=#{email}," +
            "update_time=#{updateTime} " +
            "where id=#{id}")
    public void update(User user);

    @Update("update user " +
            "set user_pic=#{url}," +
            "update_time=now() " +
            "where id=#{id}")
    public void updatePic(String url, Integer id);

    @Update("update user " +
            "set password=#{newPass}," +
            "update_time=now()" +
            "where id=#{id}")
    void updatePass(String newPass, Integer id);

    @Select("select * from user where id=#{userId}")
    User getUserById(int userId);
}

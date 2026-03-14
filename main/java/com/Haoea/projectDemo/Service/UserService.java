package com.Haoea.projectDemo.Service;


import com.Haoea.projectDemo.pojo.User;

public interface UserService {
    public boolean register(String username, String password);
    public User findUserByUsername(String username);
    public String updateUserInfo(User user);

    public void updatePic(String url);

    public void updatePass(String newPass,Integer id);

    public String userLogin(String username, String password);

    public User getUserById(Integer id);
//    public Result checkEmpty(String username, String password);
}

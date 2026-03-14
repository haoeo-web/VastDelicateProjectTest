package com.Haoea.projectDemo.pojo.UserDTO;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.time.LocalDateTime;

@Builder
//@Getter
//@Setter
//@ToString
@Data
public class UserUpdateDTO {
    @NotNull
    private Integer id;
    private String username;
    private String password;
    private String nickname;
    private String email;
    private String userPic;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
//    private UserUpdateDTO(Integer id, String username,
//                         String password, String nickname,
//                         String email, String userPic,
//                         LocalDateTime createTime,LocalDateTime updateTime) {
//        this.id = id;
//        this.username = username;
//        this.password = password;
//        this.nickname = nickname;
//        this.email = email;
//        this.userPic = userPic;
//        this.createTime = createTime;
//        this.updateTime = updateTime;
//    }

//    public static UserUpdateDTOBuilder builder(String email, String nickname) {
//        return new UserUpdateDTOBuilder(email, nickname);
//    }
//    @Data
//    public static class UserUpdateDTOBuilder{
//        private Integer id;
//        private String username;
//        private String password;
//        private String nickname;
//        private String email;
//        private String userPic;
//        private LocalDateTime createTime;
//        private LocalDateTime updateTime;
//        public UserUpdateDTOBuilder(String nickname,String email){
//            this.nickname = nickname;
//            this.email = email;
//        }
//        public UserUpdateDTOBuilder id(Integer id){
//            this.id = id;
//            return this;
//        }
//        public UserUpdateDTOBuilder username(String username){
//            this.username = username;
//            return this;
//        }
//        public UserUpdateDTOBuilder password(String password){
//            this.password = password;
//            return this;
//        }
//        public UserUpdateDTOBuilder userPic(String userPic){
//            this.userPic = userPic;
//            return this;
//        }
//        public UserUpdateDTOBuilder createTime(LocalDateTime createTime){
//            this.createTime = createTime;
//            return this;
//        }
//        public UserUpdateDTOBuilder updateTime(LocalDateTime updateTime){
//            this.updateTime = updateTime;
//            return this;
//        }
//
//        public UserUpdateDTO build(){
//            return new UserUpdateDTO(id,username,password,nickname,email,userPic,createTime,updateTime);
//        }
//    }
}

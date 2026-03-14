package com.Haoea.projectDemo.contrller;

import com.Haoea.projectDemo.Mapper.UserMapper;
import com.Haoea.projectDemo.pojo.Result;
import com.Haoea.projectDemo.untils.ThreadLoaclUtil;
import jakarta.servlet.http.Part;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
//npm install @vueup/vue-quill@latest --save
@RestController
@RequestMapping("/upload")
public class FileUplodController {
    @Autowired
    UserMapper userMapper;
    @PostMapping
    public Result<String> upload(MultipartFile file) throws IOException {
//        byte[] bytes = file.getBytes();获取文件内容字节数组
//        file.getOriginalFilename();获取原始文件名字
//        long size = file.getSize();获取文件大小（字节）
//        file.transferTo();将文件转至磁盘存储
        String uuid = UUID.randomUUID().toString();
        String fileExtension = getFileExtension(file);
        String filName=uuid+fileExtension;

        File file1=new File("D:\\web\\Web-Vue\\Vue-project-LargeEvent\\public\\articleImg\\"+filName);
        file.transferTo(file1);
        return Result.success(file1.getAbsolutePath());
    }

    @PostMapping("/Avatar")
    public Result<String> userAvatar(MultipartFile file) throws IOException {
        String uuid = UUID.randomUUID().toString();
        String fileExtension = getFileExtension(file);
        String filName=uuid+fileExtension;

        String headerUrl="D:/web/Web-Vue/Vue-project-LargeEvent/public";
        File file1=new File("D:\\web\\Web-Vue\\Vue-project-LargeEvent\\public\\avatarImg\\"+filName);
        file.transferTo(file1);
        String absolutePath = file1.getAbsolutePath();
        String ImgUrl = absolutePath.substring(headerUrl.length());
        Map<String,Object> map = ThreadLoaclUtil.get();
        Integer userId = (Integer) map.get("id");
        userMapper.updatePic(ImgUrl,userId);
        return Result.success(ImgUrl);
    }


    //获取文件后缀名       Extension（延伸，扩展）
    private String getFileExtension(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if(fileName.isEmpty()||fileName.trim().isEmpty()){
            return "";
        }
        int last=fileName.lastIndexOf(".");
        if(last>0&&last<fileName.length()-1){
            return fileName.substring(last);
        }
        return "";
    }


}

//D:\web\Web-Vue\Vue-project-LargeEvent\public\articleImg

import request from '../utils/request';
import { ElMessage } from 'element-plus'

export async function register(data) {
    const params = new URLSearchParams();
    for (const key in data) {
        if (key === "checkPass") {
            continue;
        }
        params.append(key, data[key]);
    }

    try {
        ElMessage.info("正在注册...");
        const result = await request.post('/user/register', params);
        ElMessage.success("注册成功");
        return result;
    } catch (err) {
        console.log("注册失败")
    }

}

export async function login(data) {
    const params = new URLSearchParams();
    for (const key in data) {
        params.append(key, data[key]);
    }

    try {
        ElMessage.info("正在登录...");
        const result = await request.post('/user/login', params);
        await new Promise(resolve => setTimeout(resolve, 1000));
        ElMessage.success('登录成功')
        return result;
        
    } catch (err) {
        console.log("登录失败")
    }


}

//获取用户信息
export async function userInfo(){
    try {
        const result = await request.get('/user/userInfo');
        return result;
    } catch (err) {
        console.log("获取用户信息失败")
    }
}

//更新头像
export async function updateAvatar(file) {
    try {
         const formData = new FormData();
    formData.append('file', file);  //这里的'file'需要和后端参数名一致
    const result = await request.post(`/upload/Avatar`, formData);
    return result;
    }catch (err) {
        console.log("更新头像失败")
        return Promise.reject(err)
    }
   
}
//更新用户信息
export async function updateUserInfo(data) {
    try {
        await request.patch('/user/update', data,{});
    }catch {
        console.log("更新用户信息失败")
        return Promise.reject(err)
    }
}
//更新密码
export async function updatePassword(data) {
    try{
        await request.patch('/user/updatePass', data,{});
    }catch (err) {
        console.log("更新密码失败")
        return Promise.reject(err)
        
    }
}


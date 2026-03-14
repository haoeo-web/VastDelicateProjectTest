import { ref } from 'vue'
import { defineStore } from 'pinia'
import Cookies from 'js-cookie'

//第一个参数是模块名称，具有唯一性
// 第二个参数是选项对象，
//defineStore会返回一个函数，该函数返回一个对象，包含了第二个参数的内容
// "id": 5,
//     "username": "zhangsan",
//         "nickname": "clx",
//             "email": "222222@qq.com",
//                 "userPic": "/articleImg/016674ad-36a0-4d43-8230-3b01e925a600.jpg",
export const userInfoStore = defineStore('userInfo', () => {
    const id = ref(null)
    const username = ref(null)
    const nickname = ref(null)
    const email = ref(null)
    const userPic = ref(null)
  
    const userInfo = ()=>{
        return {
            id:id.value,
            username:username.value,
            nickname:nickname.value,
            email:email.value,
            userPic:userPic.value
        }
    }

    const setUserInfo = (value) => {
        id.value = value.id
        username.value = value.username
        nickname.value = value.nickname
        email.value = value.email
        userPic.value = value.userPic
    }
    const removeUserInfo = () => {
        id.value = null
        username.value = null
        nickname.value = null
        email.value = null
        userPic.value = null
    }
    const setUpdataUserInfo = (value) => {
        username.value = value.username
        nickname.value = value.nickname
        email.value = value.email
    }
    return {
        id,
        username,
        nickname,
        email,
        userPic,
        setUpdataUserInfo,
        userInfo,
        setUserInfo,
        removeUserInfo
    }

},
    {
        // // 持久化选项localStorage(永久存储)，sessionStorage（会话级别，关闭浏览器后清除），cookie（浏览器关闭后清除）
        // storage:sessionStorage, // 存储在sessionStorage中
        // // 持久化
        persist:{
            storage:{
            setItem: (key, value) => {
                Cookies.set(key, value, { expires: new Date(new Date().getTime() + 1000 * 60 * 60) })// 60分钟过期
            },
            getItem: (key) => {
                return Cookies.get(key)
            },
            removeItem: (key) => {
                Cookies.remove(key)
            }
        }
        } 
      
        
       
    }

)
import { ref } from 'vue'
import { defineStore } from 'pinia'
import Cookies from 'js-cookie'

//第一个参数是模块名称，具有唯一性
// 第二个参数是选项对象，
//defineStore会返回一个函数，该函数返回一个对象，包含了第二个参数的内容

export const useTokenStore = defineStore('tokenStore', () => {
    // 定义状态
    const token = ref('')
    const setToken = (value) => {
        token.value = value
    }
    const removeToken = () => {
        token.value = ''
    }
    return {
        token,
        setToken,
        removeToken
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
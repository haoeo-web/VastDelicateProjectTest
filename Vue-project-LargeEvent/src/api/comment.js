import request from '@/utils/request.js'
import { ElMessage } from 'element-plus'

//获取指定文章评论列表
export async function getTopCommentList(id){
    try{
        let result = await request.get('/comment', { 
        params: { 
            articleId: id, 
        }
     })
     return result.data
    }catch(error){
        ElMessage.error(error.message)
        return []
    }
}
//获取指定评论的子评论列表
export async function getSonCommentList(parentCommentId){
    try{
        let result = await request.get(`/comment/${parentCommentId}`)
     return result.data
    }catch(error){
        ElMessage.error(error.message)
        return []
    }
}

//添加评论
export async function addComment(comment){
    try{
        let result = await request.post('/comment', 
            comment)
        return result.data
    }catch(error){
        ElMessage.error(error.message)
        return null
    }
}

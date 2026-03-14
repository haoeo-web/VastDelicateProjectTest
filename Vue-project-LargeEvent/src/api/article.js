import request from '@/utils/request.js'

//获取文章列表
export async function getArticleCategoryList() {
    try {
        const result = await request.get('/category')
        return result.data
    } catch (error) {
        console.log(error)
        return Promise.reject(error)

    }

}
//根据文章id获取文章详情
export async function getArticleDetail(articleId) {
    try {
        const result = await request.get('/article', {
            params: {
                id: articleId
            }
        })
        return result.data
    } catch (error) {
        console.log(error)
        return Promise.reject(error)
    }
}

//添加文章分类
export async function addArticleCategory(data) {
    try {

        const result = await request.post('/category/add', data)
        return result

    } catch (error) {
        return Promise.reject(error)
    }
}

//编辑文章分类
export async function updateArticleCategory(data) {
    try {
        const result = await request.put('/category', data)
        return result
    } catch (error) {
        return Promise.reject(error)
    }
}

//删除文章分类
export async function deleteArticleCategory(id) {
    try {
        const result = await request.delete('/category/delete', {
            params: {
                id
            }
        })
        return result
    } catch (error) {
        return Promise.reject(error)
    }
}

//根据页数获取文章列表
export async function getArticleListByPage(param) {
    try {
        const result = await request.get('/article/page', {
            // params: param
            params: param
        });


        console.log(result.data)
        return result.data
    } catch (error) {

        return Promise.reject(error)
    }
}
//根据页数获取帖子列表信息
export async function getPostByPage(param) {
    try {
        const result = await request.get('/article/post', {
            // params: param
            params: param
        });


        console.log(result.data)
        return result.data
    } catch (error) {

        return Promise.reject(error)
    }
}

//添加文章
export async function addArticle(json) {
    try {
        const result = await request.post('/article', json)
        return result.data
    }
    catch (error) {
        return Promise.reject(error)
    }
}

//删除文章
export async function deleteArticleService(articleId) {
    try {
        const result = await request.delete('/article', {
            params: {
                id: articleId
            }
        })
        return result.data
    } catch (error) {
        return Promise.reject(error)
    }
}

//编辑文章
export async function updateArticleService(json) {
    try {
        const result = await request.patch('/article', json)
        return result.data
    } catch (error) {
        return Promise.reject(error)
    }
}

//点赞
export async function likeCount(id) {
    try {
        await request.put(`/article/like?id=${id}`)

    } catch (error) {
        return Promise.reject(error)
    }

}

//浏览量
export async function viewCount(id) {
    try {
        await request.put(`/article/view?id=${id}`)

    } catch (error) {
        return Promise.reject(error)
    }

}
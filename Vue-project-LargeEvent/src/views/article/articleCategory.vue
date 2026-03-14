<template>
    <el-card>
        <template #header>
            <div class="header">
                <span>文章分类</span>
                <div class="extra">
                    <el-button type="primary" round @click="centerDialogVisible = true; dialogTitle = '新增分类';
                    handleDialogClose()">
                        <el-icon>
                            <Edit />
                        </el-icon>
                        新增分类
                    </el-button>
                </div>

            </div>
        </template>
        <el-table :data="categorys" style="width: 100%">
            <el-table-column prop="index" label="序号" width="100"></el-table-column>
            <el-table-column prop="categoryName" label="分类名称" width="220"></el-table-column>
            <el-table-column prop="categoryAlias" label="分类别名" width="220"></el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="220"></el-table-column>
            <el-table-column prop="updateTime" label="更新时间" width="220"></el-table-column>
            <el-table-column label="操作" width="150">
                <template #default="{ row }">
                    <el-button type="primary" circle @click="showDialog(row)">
                        <el-icon>
                            <Edit />
                        </el-icon>
                    </el-button>
                    <el-button type="danger" circle @click="deleteCategory(row)">
                        <el-icon>
                            <Delete />
                        </el-icon>
                    </el-button>
                </template>
            </el-table-column>

        </el-table>
    </el-card>






    <el-dialog v-model="centerDialogVisible" :title="dialogTitle" width="500" align-center @close="handleDialogClose()">
        <el-form ref="categoryFormRef" :model="categoryForm" label-width="100px" :rules="categoryRules"
            style="padding-right: 40px;">
            <el-form-item label="分类名称" prop="categoryName">
                <el-input maxlength="10" minlength="1" v-model="categoryForm.categoryName"></el-input>
            </el-form-item>
            <el-form-item label="分类别名" prop="categoryAlias">
                <el-input maxlength="10" minlength="1" v-model="categoryForm.categoryAlias"></el-input>
            </el-form-item>
        </el-form>
        <template #footer>
            <div class="dialog-footer">
                <el-button @click="centerDialogVisible = false">
                    取消
                </el-button>
                <el-button type="primary" @click="addAndUpdateCategory()">
                    确定
                </el-button>
            </div>
        </template>
    </el-dialog>

</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getArticleCategoryList, addArticleCategory, updateArticleCategory, deleteArticleCategory } from '@/api/article.js'
import { ElMessage, ElMessageBox } from 'element-plus'

const categorys = ref([
    // {
    //     "id": 1,
    //     "categoryName": "美食",
    //     "categoryAlias": "food",
    //     "createUser": "admin",
    //     "createTime": "2022-01-01 12:00:00",
    //     "updateTime": "2022-01-01 12:00:00"
    // },
])

//刷新数据库内的数据到页面列表
const articleCategory = async () => {
    categorys.value = [];

    try {
        let result = await getArticleCategoryList();
        for (let i = 0; i < result.length; i++) {
            
            categorys.value.push(result[i]);
            categorys.value[i].index = i + 1;
        }
        ElMessage.success('获取文章分类成功');
    }
    catch (error) {
        ElMessage.error('获取文章分类失败')
            ;
    }
}
//自动刷新页面列表
// 使用 onMounted 自动刷新
onMounted(() => {
    articleCategory();
})

const categoryFormRef = ref() // 表单引用，用于验证
let centerDialogVisible = ref(false)
const categoryForm = reactive({
    categoryName: '',
    categoryAlias: ''
})
// 表单验证规则
const categoryRules = {
    categoryName: [
        { required: true, message: '分类名称不能为空', trigger: 'blur' },
        { min: 1, max: 10, message: '分类名称长度在 1 到 10 个字符', trigger: 'blur' }
    ],
    categoryAlias: [
        { required: true, message: '分类别名不能为空', trigger: 'blur' },
        { min: 1, max: 10, message: '分类别名长度在 1 到 10 个字符', trigger: 'blur' }
    ]
}

// 弹窗标题
const dialogTitle = ref('')
//添加分类
const addCategory = async () => {
    // 表单验证
    if (!categoryFormRef.value) return// 这里只是检查引用是否存在，没有真正验证
    //TODO: 调用后台接口添加分类
    try {
        // 等待表单验证通过,空白会报错抛出
        await categoryFormRef.value.validate()

        const result = await addArticleCategory(categoryForm)
        console.log(result)
        ElMessage.success('添加分类成功');

        //TODO: 刷新页面列表
        articleCategory();
    } catch (error) {
        ElMessage.error('添加分类失败');
    }

    // 重置表单
    categoryFormRef.value.resetFields()

}

//编辑分类
const updateCategory = async () => {
    if(!categoryFormRef.value) return
    //TODO: 调用后台接口更新分类
    try {
        console.log(categoryForm.id)
        console.log(categoryForm.categoryAlias)
        console.log(categoryForm.categoryName)
        // 等待表单验证通过,空白会报错抛出
        await categoryFormRef.value.validate()
        // 调用后台接口更新分类
        const result = await updateArticleCategory(categoryForm)
        console.log(result)
        ElMessage.success('编辑分类成功');

        // 刷新页面列表
        articleCategory();

        if(categoryFormRef.value){
            categoryFormRef.value.resetFields()
        }


    } catch (error) {
        ElMessage.error('编辑分类失败');
    }
}

//判断是编辑还是新增
const addAndUpdateCategory = async () => {
    console.log(dialogTitle.value); 
    dialogTitle.value === '新增分类' ?await addCategory() : await updateCategory()
    centerDialogVisible.value = false
}

// 删除分类
const deleteCategory = async (row) => {
    // 弹窗确认删除
    ElMessageBox.confirm(
        '确定删除该分类吗？',// 弹窗内容
        '提示',// 弹窗标题
        {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning',
        }
    )
        .then(async() => {
            console.log(row.index)
            try{
                let result =await deleteArticleCategory(categorys.value[row.index - 1].id)
                console.log(result)
                ElMessage.success('删除分类成功');
                // 刷新页面列表
                articleCategory();
            }
            catch(error){
                ElMessage.error('删除分类失败')
            }
        })
        .catch(() => {
            ElMessage.info('取消删除');
        })
}

// 显示编辑对话框
const showDialog = (row) => {
    centerDialogVisible.value = true;
    dialogTitle.value = '编辑分类';
    categoryForm.categoryName = row.categoryName;
    categoryForm.categoryAlias = row.categoryAlias;
    categoryForm.id = categorys.value[row.index - 1].id;// 给表单添加id属性(自动扩展的)，用于更新分类
}
// 对话框关闭时的处理
const handleDialogClose = () => {
    // 清空表单和扩展属性
    // 重置表单字段
    categoryForm.categoryName = '';
    categoryForm.categoryAlias = '';

    // 删除扩展的id属性
    if (categoryForm.hasOwnProperty('id')) {
        delete categoryForm.id;
    }

    // 判断表单引用是否已经绑定到实际的表单组件
    if (categoryFormRef.value) {
        // 注意：这里不调用 resetFields()，因为我们已经手动重置了数据
        // 只需要清除验证状态
        categoryFormRef.value.clearValidate();// 只清除验证状态（红色错误提示），不重置数据
    }
}
</script>

<style scoped>
.header {
    width: 100%;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

:deep(.el-form-item__label) {
    font-size: 15px;
    /* 调整为你需要的大小 */
}
</style>
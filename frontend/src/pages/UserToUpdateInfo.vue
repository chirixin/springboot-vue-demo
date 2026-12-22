<template>
  <div style="padding: 24px">
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px">
      <h2 style="margin: 0">编辑个人信息</h2>
      <el-button @click="router.push('/user/toUserInfo')">返回</el-button>
    </div>

    <el-card style="max-width: 860px" v-if="member">
      <el-form label-width="140px">
        <!-- 头像上传区域 -->
        <el-form-item label="头像">
          <div style="display: flex; align-items: center; gap: 20px;">
            <el-avatar 
              v-if="member.avatar" 
              :src="member.avatar" 
              :size="80"
              style="border-radius: 50%; object-fit: cover;"
            />
            <el-avatar v-else :size="80" :icon="UserFilled" />
            <el-upload
              class="avatar-uploader"
              action=""
              :show-file-list="false"
              :before-upload="beforeAvatarUpload"
              :http-request="uploadAvatar"
            >
              <el-button type="primary">选择图片</el-button>
            </el-upload>
          </div>
        </el-form-item>

        <el-form-item label="会员账号/卡号">
          <el-input v-model="member.memberAccount" disabled />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="member.memberName" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="member.memberPassword" />
        </el-form-item>
        <el-form-item label="性别">
          <el-input v-model="member.memberGender" />
        </el-form-item>
        <el-form-item label="年龄">
          <el-input v-model="member.memberAge" />
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="member.memberPhone" />
        </el-form-item>
        <el-form-item label="身高">
          <el-input v-model="member.memberHeight" />
        </el-form-item>
        <el-form-item label="体重">
          <el-input v-model="member.memberWeight" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitForm">确认修改</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-else>加载中...</el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import api, { postForm, postFile } from '../api/client'
import { UserFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const member = ref(null)

// 加载会员信息
async function load() {
  const resp = await api.get('/api/user/toUpdateInfo')
  member.value = resp.data?.member || null
}

// 头像上传前校验
function beforeAvatarUpload(file) {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('头像只能是 JPG 或 PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('头像大小不能超过 2MB!')
    return false
  }
  return true
}

// 自定义头像上传方法
async function uploadAvatar(options) {
  const formData = new FormData()
  formData.append('file', options.file)
  try {
    const resp = await postFile('/api/user/uploadAvatar', formData)
    if (resp.data.success) {
      member.value.avatar = resp.data.avatar
      ElMessage.success('头像上传成功')
    } else {
      ElMessage.error(resp.data.message || '上传失败')
    }
  } catch (e) {
    ElMessage.error('网络错误，请重试')
    console.error(e)
  }
}

// 提交其他个人信息（不包含头像，头像已独立更新）
async function submitForm() {
  if (!member.value) return
  // 手机号校验（简单示例）
  const phone = String(member.value.memberPhone || '')
  if (!/^[1][3,4,5,7,8,9][0-9]{9}$/.test(phone)) {
    ElMessage.error('手机号码格式错误')
    return
  }
  try {
    await postForm('/api/user/updateInfo', member.value)
    ElMessage.success('信息更新成功')
    router.push('/user/toUserInfo')
  } catch (e) {
    ElMessage.error('更新失败')
  }
}

onMounted(() => {
  load().catch(() => {})
})
</script>
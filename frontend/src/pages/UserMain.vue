<template>
  <div style="padding: 24px; position: relative; min-height: 80vh;">
    <!-- 顶部：欢迎和退出（保持不变） -->
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;">
      <h2 style="margin: 0;">会员主页</h2>
      <el-button type="danger" @click="logout">退出登录</el-button>
    </div>

    <!-- 会员信息卡片（保持不变） -->
    <el-card style="margin-bottom: 20px;" v-if="member">
      <h3 style="margin: 0 0 12px 0;">{{ member.memberName }} 的个人信息</h3>
      <div style="display: grid; grid-template-columns: repeat(auto-fill, minmax(180px,1fr)); gap: 8px;">
        <div>账号：{{ member.memberAccount }}</div>
        <div>性别：{{ member.memberGender }}</div>
        <div>年龄：{{ member.memberAge }}</div>
        <div>身高：{{ member.memberHeight }} cm</div>
        <div>当前体重：{{ member.memberWeight }} kg</div>
        <div>剩余课时：{{ member.cardNextClass }}</div>
      </div>
    </el-card>

    <!-- ========== 新增：BMI 健康卡片 ========== -->
    <el-card style="margin-bottom: 20px;" v-if="member && member.memberHeight && member.memberWeight">
      <div style="display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 16px;">
        <!-- 左侧：BMI 数值 + 状态 -->
        <div style="display: flex; align-items: center; gap: 24px;">
          <div style="text-align: center;">
            <div style="font-size: 14px; color: #909399;">BMI</div>
            <div style="font-size: 32px; font-weight: bold;" :style="{ color: bmiColor }">
              {{ bmiValue }}
            </div>
          </div>
          <div>
            <div style="font-size: 18px; font-weight: 600;" :style="{ color: bmiColor }">
              {{ bmiStatus }}
            </div>
            <div style="font-size: 13px; color: #909399; margin-top: 4px;">
              健康范围：18.5 ~ 23.9
            </div>
          </div>
        </div>

        <!-- 右侧：建议 -->
        <div style="flex: 1; min-width: 200px; padding: 12px 16px; background: #f5f7fa; border-radius: 8px;">
          <div style="font-weight: 500; margin-bottom: 4px;">💡 建议</div>
          <div style="font-size: 14px; color: #606266;">
            {{ bmiAdvice }}
            <span v-if="bmiAdviceDetail" style="display: block; font-size: 13px; color: #909399; margin-top: 4px;">
              {{ bmiAdviceDetail }}
            </span>
          </div>
        </div>
      </div>

      <!-- 进度条：显示当前 BMI 在健康区间的位置 -->
      <div style="margin-top: 12px;">
        <el-progress
          :percentage="bmiProgress"
          :color="bmiProgressColor"
          :format="bmiProgressFormat"
          :stroke-width="8"
        />
        <div style="display: flex; justify-content: space-between; font-size: 12px; color: #909399; margin-top: 2px;">
          <span>偏瘦 ({{ bmiMin }})</span>
          <span>健康区间</span>
          <span>超重 ({{ bmiMax }})</span>
        </div>
      </div>

      <!-- 如果已设定目标，显示目标与BMI建议的一致性 -->
      <div v-if="hasGoal" style="margin-top: 12px; padding: 8px 12px; border-radius: 4px;" 
           :style="{ background: goalConsistent ? '#f0f9eb' : '#fdf6ec', color: goalConsistent ? '#67C23A' : '#E6A23C' }">
        <span v-if="goalConsistent">✅ 当前 {{ goalTypeText }} 目标与 BMI 建议一致</span>
        <span v-else>⚠️ 当前 {{ goalTypeText }} 目标与 BMI 建议不一致，建议调整</span>
      </div>
    </el-card>

    <!-- 如果缺少身高或体重数据，显示提示 -->
    <el-card style="margin-bottom: 20px;" v-else-if="member">
      <el-alert
        title="信息不完整"
        description="请先在「个人信息」中填写身高和体重数据，以便计算 BMI 健康指数。"
        type="warning"
        show-icon
        :closable="false"
      />
    </el-card>

    <!-- 目标管理卡片（保持不变） -->
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>🎯 目标管理</span>
          <div>
            <el-button v-if="hasGoal" type="primary" size="small" @click="editGoal = true">修改目标</el-button>
            <el-button v-if="hasGoal" type="danger" size="small" @click="clearGoal">清除目标</el-button>
          </div>
        </div>
      </template>

      <!-- 未设定目标时显示设置表单 -->
      <div v-if="!hasGoal || editGoal">
        <el-form label-width="120px" :model="goalForm">
          <el-form-item label="目标类型" required>
            <el-radio-group v-model="goalForm.goalType">
              <el-radio :label="1">减脂</el-radio>
              <el-radio :label="2">增肌</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="目标体重 (kg)" required>
            <el-input-number v-model="goalForm.targetWeight" :min="20" :max="300" />
          </el-form-item>
          <el-form-item label="目标达成日期" required>
            <el-date-picker
              v-model="goalForm.targetDate"
              type="date"
              placeholder="选择日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              :disabled-date="disablePastDate"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveGoal">保存目标</el-button>
            <el-button v-if="hasGoal" @click="editGoal = false">取消</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 已设定目标且非编辑状态时，展示进度和健康提示 -->
      <div v-else>
        <el-row :gutter="20">
          <el-col :span="12">
            <div><strong>目标类型：</strong>{{ goalTypeText }}</div>
            <div><strong>当前体重：</strong>{{ member.memberWeight }} kg</div>
            <div><strong>目标体重：</strong>{{ member.targetWeight }} kg</div>
            <div><strong>目标日期：</strong>{{ member.targetDate }}</div>
            <div><strong>剩余天数：</strong>{{ remainingDays }} 天</div>
            <div><strong>每周需{{ goalTypeText }}：</strong>{{ weeklyRate.toFixed(2) }} kg</div>
          </el-col>
          <el-col :span="12">
            <div style="margin-top: 8px;">
              <span>进度：</span>
              <el-progress :percentage="progressPercent" :color="progressColor" />
            </div>
            <div style="margin-top: 16px; padding: 12px; background: #f5f7fa; border-radius: 6px;">
              <strong>健康提示：</strong> {{ healthMessage }}
            </div>
          </el-col>
        </el-row>
      </div>
    </el-card>

    <!-- 右下角固定健康提示（保持不变） -->
    <div v-if="hasGoal && !editGoal" class="health-tip">
      <el-alert
        :title="healthMessage"
        :type="healthAlertType"
        show-icon
        :closable="false"
        effect="dark"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, computed } from 'vue'
import { useRouter, onBeforeRouteUpdate } from 'vue-router'
import api, { postForm } from '../api/client'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const member = ref(null)
const editGoal = ref(false)

// 目标表单
const goalForm = reactive({
  goalType: 1,
  targetWeight: null,
  targetDate: ''
})

// ========== BMI 计算逻辑 ==========

// BMI 健康范围（亚洲标准）
const bmiMin = 18.5
const bmiMax = 23.9

// 计算 BMI 值
const bmiValue = computed(() => {
  if (!member.value || !member.value.memberHeight || !member.value.memberWeight) return 0
  const heightM = member.value.memberHeight / 100
  return Number((member.value.memberWeight / (heightM * heightM)).toFixed(1))
})

// BMI 状态
const bmiStatus = computed(() => {
  const bmi = bmiValue.value
  if (bmi === 0) return '数据不足'
  if (bmi < 18.5) return '偏瘦'
  if (bmi <= 23.9) return '健康'
  if (bmi <= 27.9) return '超重'
  return '肥胖'
})

// BMI 颜色
const bmiColor = computed(() => {
  const status = bmiStatus.value
  if (status === '偏瘦') return '#E6A23C'
  if (status === '健康') return '#67C23A'
  if (status === '超重') return '#E6A23C'
  if (status === '肥胖') return '#F56C6C'
  return '#909399'
})

// BMI 建议
const bmiAdvice = computed(() => {
  const status = bmiStatus.value
  if (status === '偏瘦') return '建议增肌，增加体重至健康范围'
  if (status === '健康') return '保持当前体重，维持健康状态'
  if (status === '超重') return '建议减脂，降低体重至健康范围'
  if (status === '肥胖') return '建议减脂，体重已超出健康范围较多'
  return '请完善身高体重信息'
})

// BMI 建议详情（给出具体体重范围）
const bmiAdviceDetail = computed(() => {
  if (!member.value || !member.value.memberHeight) return ''
  const heightM = member.value.memberHeight / 100
  const targetMin = (bmiMin * heightM * heightM).toFixed(1)
  const targetMax = (bmiMax * heightM * heightM).toFixed(1)
  const status = bmiStatus.value
  if (status === '偏瘦') return `建议增重至 ${targetMin} ~ ${targetMax} kg`
  if (status === '健康') return `当前体重 ${member.value.memberWeight} kg，处于健康范围 (${targetMin} ~ ${targetMax} kg)`
  if (status === '超重' || status === '肥胖') return `建议减重至 ${targetMin} ~ ${targetMax} kg`
  return ''
})

// BMI 进度条百分比（将 BMI 映射到 0~100）
const bmiProgress = computed(() => {
  const bmi = bmiValue.value
  if (bmi === 0) return 0
  // 将 10~30 映射到 0~100
  const min = 10
  const max = 30
  const percent = ((bmi - min) / (max - min)) * 100
  return Math.min(Math.max(percent, 0), 100)
})

// BMI 进度条颜色
const bmiProgressColor = computed(() => {
  const status = bmiStatus.value
  if (status === '偏瘦') return '#E6A23C'
  if (status === '健康') return '#67C23A'
  if (status === '超重') return '#E6A23C'
  if (status === '肥胖') return '#F56C6C'
  return '#409EFF'
})

// BMI 进度条格式化
const bmiProgressFormat = (percentage) => {
  return `${bmiValue.value}`
}

// 判断当前目标是否与 BMI 建议一致
const goalConsistent = computed(() => {
  if (!hasGoal.value || !member.value) return false
  const status = bmiStatus.value
  const goalType = member.value.goalType
  // 偏瘦 → 应该增肌；超重/肥胖 → 应该减脂；健康 → 无需特别建议
  if (status === '偏瘦' && goalType === 2) return true
  if ((status === '超重' || status === '肥胖') && goalType === 1) return true
  if (status === '健康') return true // 健康状态任何目标都可以视为一致
  return false
})

// ========== 目标逻辑 ==========

// 判断是否已设定目标
const hasGoal = computed(() => {
  return member.value && member.value.targetWeight && member.value.targetDate && member.value.goalType
})

// 目标类型文字
const goalTypeText = computed(() => {
  if (!member.value) return ''
  return member.value.goalType === 1 ? '减脂' : '增肌'
})

// 剩余天数
const remainingDays = computed(() => {
  if (!member.value || !member.value.targetDate) return 0
  const now = new Date()
  const target = new Date(member.value.targetDate)
  const diff = Math.ceil((target - now) / (1000 * 60 * 60 * 24))
  return diff > 0 ? diff : 0
})

// 每周需减/增的重量 (kg)
const weeklyRate = computed(() => {
  if (!hasGoal.value) return 0
  const current = member.value.memberWeight
  const target = member.value.targetWeight
  const days = remainingDays.value
  if (days <= 0) return 0
  const weeks = days / 7
  const diff = Math.abs(current - target)
  return diff / weeks
})

// 进度百分比
const progressPercent = computed(() => {
  if (!hasGoal.value) return 0
  const init = member.value.initialGoalWeight || member.value.memberWeight
  const current = member.value.memberWeight
  const target = member.value.targetWeight
  const goalType = member.value.goalType
  if (goalType === 1) {
    if (init <= target) return 100
    const total = init - target
    const done = init - current
    return Math.min(Math.max((done / total) * 100, 0), 100)
  } else {
    if (init >= target) return 100
    const total = target - init
    const done = current - init
    return Math.min(Math.max((done / total) * 100, 0), 100)
  }
})

// 进度条颜色
const progressColor = computed(() => {
  const p = progressPercent.value
  if (p >= 100) return '#67C23A'
  if (p >= 60) return '#409EFF'
  if (p >= 30) return '#E6A23C'
  return '#F56C6C'
})

// 健康提示消息
const healthMessage = computed(() => {
  if (!hasGoal.value) return '请设定目标'
  const rate = weeklyRate.value
  const days = remainingDays.value
  if (days <= 0) return '目标日期已过，请调整目标'
  const type = member.value.goalType
  if (type === 1) {
    if (rate === 0) return '当前体重已达到目标，无需减脂'
    if (rate < 0.5) return `每周减重 ${rate.toFixed(2)} kg，速度偏慢，建议增加运动或控制饮食`
    if (rate > 1.0) return `每周减重 ${rate.toFixed(2)} kg，速度过快，可能影响健康，建议减缓`
    return `每周减重 ${rate.toFixed(2)} kg，速度健康，继续保持！`
  } else {
    if (rate === 0) return '当前体重已达到目标，无需增肌'
    if (rate < 0.2) return `每周增肌 ${rate.toFixed(2)} kg，速度偏慢，建议增加力量训练和蛋白质摄入`
    if (rate > 0.5) return `每周增肌 ${rate.toFixed(2)} kg，速度较快，注意脂肪增长，建议适当控制`
    return `每周增肌 ${rate.toFixed(2)} kg，速度健康，继续努力！`
  }
})

// 健康提示类型
const healthAlertType = computed(() => {
  if (!hasGoal.value) return 'info'
  const rate = weeklyRate.value
  const days = remainingDays.value
  if (days <= 0) return 'warning'
  const type = member.value.goalType
  if (type === 1) {
    if (rate === 0) return 'success'
    if (rate < 0.5) return 'warning'
    if (rate > 1.0) return 'error'
    return 'success'
  } else {
    if (rate === 0) return 'success'
    if (rate < 0.2) return 'warning'
    if (rate > 0.5) return 'error'
    return 'success'
  }
})

// 禁止选择过去的日期
const disablePastDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

// 加载会员信息
async function load() {
  const resp = await api.get('/api/toUserMain')
  const data = resp.data || {}
  member.value = data.member || null
  if (member.value) {
    goalForm.goalType = member.value.goalType || 1
    goalForm.targetWeight = member.value.targetWeight || null
    goalForm.targetDate = member.value.targetDate || ''
  }
}

// 保存目标
async function saveGoal() {
  if (!goalForm.goalType) {
    ElMessage.warning('请选择目标类型')
    return
  }
  if (!goalForm.targetWeight || goalForm.targetWeight <= 0) {
    ElMessage.warning('请输入有效目标体重')
    return
  }
  if (!goalForm.targetDate) {
    ElMessage.warning('请选择目标日期')
    return
  }
  const now = new Date()
  const target = new Date(goalForm.targetDate)
  if ((target - now) < 7 * 24 * 60 * 60 * 1000) {
    ElMessage.warning('目标日期至少应在7天以后')
    return
  }

  const updateData = {
    ...member.value,
    goalType: goalForm.goalType,
    targetWeight: goalForm.targetWeight,
    targetDate: goalForm.targetDate,
    initialGoalWeight: member.value.initialGoalWeight || member.value.memberWeight
  }

  try {
    await postForm('/api/user/updateInfo', updateData)
    ElMessage.success('目标保存成功')
    await load()
    editGoal.value = false
  } catch (e) {
    ElMessage.error('保存失败，请重试')
  }
}

// 清除目标
async function clearGoal() {
  try {
    await ElMessageBox.confirm('确定要清除当前目标吗？进度数据将丢失。', '提示', { type: 'warning' })
    const updateData = {
      ...member.value,
      goalType: null,
      targetWeight: null,
      targetDate: null,
      initialGoalWeight: null
    }
    await postForm('/api/user/updateInfo', updateData)
    ElMessage.success('目标已清除')
    await load()
    editGoal.value = false
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('清除失败，请重试')
    }
  }
}

// 退出登录
async function logout() {
  await postForm('/api/logout', {})
  router.push('/toUserLogin')
}

// 路由更新时重新加载
onBeforeRouteUpdate(() => {
  load().catch(() => {})
})

onMounted(() => {
  load().catch(() => {})
})
</script>

<style scoped>
.health-tip {
  position: fixed;
  bottom: 30px;
  right: 30px;
  width: 360px;
  max-width: 90%;
  z-index: 999;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
  border-radius: 8px;
  overflow: hidden;
}
</style>
<template>
  <div class="health-analysis">
    <el-card class="bmr-card">
      <div class="bmr-content">
        <div>
          <h3>基础代谢率 (BMR)</h3>
          <div class="bmr-value">{{ bmr }} kcal</div>
          <div v-if="member && member.goalType" class="bmr-tip">
            目标：{{ goalText }}，每日建议摄入 ≈ {{ recommendedCalories }} kcal
          </div>
          <div v-else class="bmr-tip">请先在“用户主页”设置目标，以便获取建议摄入量</div>
        </div>
        <div class="bmr-detail">
          <span>身高：{{ member?.memberHeight }} cm</span>
          <span>体重：{{ member?.memberWeight }} kg</span>
          <span>年龄：{{ member?.memberAge }} 岁</span>
          <span>性别：{{ member?.memberGender === '男' ? '男' : '女' }}</span>
        </div>
      </div>
    </el-card>

    <el-card class="chart-card">
      <div v-if="dataInsufficient" class="insufficient-tip">
        <el-alert title="数据不足" type="warning" :closable="false">
          <template #default>
            近30天有饮食记录的天数不足7天（当前 {{ recordDays }} 天），暂无法生成营养分析。
          </template>
        </el-alert>
      </div>
      <div v-else>
        <div id="diet-chart" style="width:100%; height:400px;"></div>
        <div class="chart-legend">
          <span class="legend-item" style="background:#5470c6;">蛋白质 {{ (proteinRatio * 100).toFixed(1) }}%</span>
          <span class="legend-item" style="background:#fac858;">碳水 {{ (carbsRatio * 100).toFixed(1) }}%</span>
          <span class="legend-item" style="background:#ee6666;">脂肪 {{ (fatRatio * 100).toFixed(1) }}%</span>
        </div>
      </div>
    </el-card>

    <el-card class="advice-card" v-if="!dataInsufficient">
      <h4>联动分析</h4>
      <div class="advice-list">
        <div v-for="(item, index) in adviceList" :key="index" class="advice-item">
          <span class="advice-icon" :class="item.type">{{ item.icon }}</span>
          <span>{{ item.text }}</span>
        </div>
      </div>
      <div v-if="adviceList.length === 0" style="color: #67C23A;">✓ 当前饮食与目标匹配良好，继续加油！</div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick } from 'vue';
import api from '../api/client';
import * as echarts from 'echarts';

const member = ref(null);
const monthlyData = ref(null);
const bmr = ref(0);
const recommendedCalories = ref(0);

// 图表数据
const proteinRatio = ref(0);
const carbsRatio = ref(0);
const fatRatio = ref(0);
const recordDays = ref(0);
const dataInsufficient = ref(false);

// 获取用户信息（包含身高体重年龄性别）
const fetchUser = async () => {
  const resp = await api.get('/api/toUserMain');
  if (resp.data?.success) {
    member.value = resp.data.member;
    if (member.value) {
      calculateBMR();
      if (member.value.goalType) {
        // 根据目标调整推荐热量：减脂 = BMR - 300~500，增肌 = BMR + 300~500（简单处理）
        const adjustment = member.value.goalType === 1 ? -400 : 400;
        recommendedCalories.value = Math.round(bmr.value + adjustment);
      }
    }
  }
};

// 计算BMR（Mifflin-St Jeor）
const calculateBMR = () => {
  const m = member.value;
  if (!m || !m.memberHeight || !m.memberWeight || !m.memberAge) return;
  const weight = m.memberWeight;
  const height = m.memberHeight;
  const age = m.memberAge;
  let bmrVal;
  if (m.memberGender === '男') {
    bmrVal = 10 * weight + 6.25 * height - 5 * age + 5;
  } else {
    bmrVal = 10 * weight + 6.25 * height - 5 * age - 161;
  }
  bmr.value = Math.round(bmrVal);
};

// 获取月度汇总
const fetchMonthlySummary = async () => {
  const resp = await api.get('/api/user/diet/monthlySummary');
  if (resp.data?.success) {
    const data = resp.data.data;
    monthlyData.value = data;
    recordDays.value = data.recordDays || 0;
    if (recordDays.value < 7) {
      dataInsufficient.value = true;
      return;
    }
    dataInsufficient.value = false;
    proteinRatio.value = data.proteinRatio || 0;
    carbsRatio.value = data.carbsRatio || 0;
    fatRatio.value = data.fatRatio || 0;
    // 渲染图表
    await nextTick();
    renderChart();
  }
};

// 渲染环形图
const renderChart = () => {
  const chartDom = document.getElementById('diet-chart');
  if (!chartDom) return;
  const myChart = echarts.init(chartDom);
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c}%'
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          position: 'outside',
          formatter: '{b}\n{d}%'
        },
        emphasis: {
          scale: false
        },
        data: [
          { value: (proteinRatio.value * 100).toFixed(1), name: '蛋白质' },
          { value: (carbsRatio.value * 100).toFixed(1), name: '碳水' },
          { value: (fatRatio.value * 100).toFixed(1), name: '脂肪' }
        ]
      }
    ]
  };
  myChart.setOption(option);
  window.addEventListener('resize', () => myChart.resize());
};

// 计算联动建议
const adviceList = computed(() => {
  const list = [];
  if (!member.value || !member.value.goalType) {
    list.push({ icon: '⚠️', text: '未设置目标，请前往“用户主页”设定目标以获取精准建议', type: 'warning' });
    return list;
  }
  const data = monthlyData.value;
  if (!data) return list;
  const avgCal = data.avgCalories || 0;
  const avgPro = data.avgProtein || 0;
  const goal = member.value.goalType;
  const bmrVal = bmr.value;
  const recCal = recommendedCalories.value;

  // 热量判断
  if (goal === 1) { // 减脂
    if (avgCal > recCal + 100) {
      list.push({ icon: '🔥', text: `日均热量 ${avgCal.toFixed(0)} kcal，高于建议摄入 ${recCal} kcal，建议减少摄入`, type: 'error' });
    } else if (avgCal < recCal - 100) {
      list.push({ icon: '⚠️', text: `日均热量 ${avgCal.toFixed(0)} kcal，低于建议摄入 ${recCal} kcal，可能影响基础代谢`, type: 'warning' });
    } else {
      list.push({ icon: '✅', text: `热量摄入合理（${avgCal.toFixed(0)} kcal / ${recCal} kcal）`, type: 'success' });
    }
  } else if (goal === 2) { // 增肌
    if (avgCal < recCal - 100) {
      list.push({ icon: '⚠️', text: `日均热量 ${avgCal.toFixed(0)} kcal，低于建议摄入 ${recCal} kcal，热量不足影响增肌`, type: 'error' });
    } else if (avgCal > recCal + 200) {
      list.push({ icon: '⚠️', text: `日均热量 ${avgCal.toFixed(0)} kcal，高于建议摄入 ${recCal} kcal，可能增加过多脂肪`, type: 'warning' });
    } else {
      list.push({ icon: '✅', text: `热量摄入合理（${avgCal.toFixed(0)} kcal / ${recCal} kcal）`, type: 'success' });
    }
  }

  // 蛋白质判断（建议增肌1.6~2.2g/kg体重，减脂1.2~1.6g/kg）
  const weight = member.value.memberWeight;
  let proTargetLow, proTargetHigh;
  if (goal === 1) {
    proTargetLow = weight * 1.2;
    proTargetHigh = weight * 1.6;
  } else {
    proTargetLow = weight * 1.6;
    proTargetHigh = weight * 2.2;
  }
  if (avgPro < proTargetLow) {
    list.push({ icon: '🥩', text: `日均蛋白质 ${avgPro.toFixed(1)} g，低于建议最低 ${proTargetLow.toFixed(1)} g，请增加优质蛋白摄入`, type: 'error' });
  } else if (avgPro > proTargetHigh) {
    list.push({ icon: '💪', text: `日均蛋白质 ${avgPro.toFixed(1)} g，高于建议最高 ${proTargetHigh.toFixed(1)} g，可适当调整`, type: 'info' });
  } else {
    list.push({ icon: '✅', text: `蛋白质摄入充足（${avgPro.toFixed(1)} g / 建议 ${proTargetLow.toFixed(1)}~${proTargetHigh.toFixed(1)} g）`, type: 'success' });
  }
  return list;
});

// 目标文字
const goalText = computed(() => {
  if (!member.value) return '';
  return member.value.goalType === 1 ? '减脂' : '增肌';
});

onMounted(() => {
  fetchUser();
  fetchMonthlySummary();
});
</script>

<style scoped>
.health-analysis {
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.bmr-card .bmr-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.bmr-value {
  font-size: 32px;
  font-weight: bold;
  color: #409eff;
}
.bmr-tip {
  color: #606266;
  margin-top: 8px;
}
.bmr-detail {
  display: flex;
  gap: 20px;
  color: #909399;
}
.chart-card {
  position: relative;
}
.insufficient-tip {
  padding: 20px;
  text-align: center;
}
.chart-legend {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-top: 12px;
}
.legend-item {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 12px;
  color: #fff;
}
.advice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.advice-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 6px;
}
.advice-icon {
  font-size: 20px;
}
.advice-icon.success { color: #67c23a; }
.advice-icon.warning { color: #e6a23c; }
.advice-icon.error { color: #f56c6c; }
.advice-icon.info { color: #409eff; }
</style>
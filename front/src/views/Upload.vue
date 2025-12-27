/**
 * 图片上传页面：调用后端占位接口进行卡路里估算
 */
<script setup>
import { ref } from 'vue'
import { api } from '../api'

const file = ref(null)
const result = ref(null)
const error = ref('')
const adding = ref(false)
const message = ref('')
const today = new Date().toISOString().slice(0, 10)

async function onFileChange(e) {
  file.value = e.target.files[0]
}

async function submit() {
  try {
    if (!file.value) return
    result.value = await api.estimateCalories(file.value)
    error.value = ''
    message.value = ''
  } catch (e) {
    error.value = '识别失败，请重试'
  }
}

async function addItemToToday(it) {
  try {
    adding.value = true
    const foods = await api.getFoods()
    const targetName = `${it.name}（识别）`
    let found = foods.find(f => (f.name || '').toLowerCase() === targetName.toLowerCase())
    if (!found) {
      found = await api.createFood({ name: targetName, unitName: '份', caloriesPerUnit: it.calories })
    }
    await api.addIntake(today, { foodItemId: found.id, amount: 1 })
    message.value = '已添加到今日饮食'
  } catch (e) {
    message.value = '添加失败，请稍后重试'
  } finally {
    adding.value = false
  }
}

async function addAllToToday() {
  if (!result.value || !Array.isArray(result.value.items)) return
  adding.value = true
  try {
    const foods = await api.getFoods()
    for (const it of result.value.items) {
      const targetName = `${it.name}（识别）`
      let found = foods.find(f => (f.name || '').toLowerCase() === targetName.toLowerCase())
      if (!found) {
        found = await api.createFood({ name: targetName, unitName: '份', caloriesPerUnit: it.calories })
        foods.push(found)
      }
      await api.addIntake(today, { foodItemId: found.id, amount: 1 })
    }
    message.value = '全部项目已添加到今日饮食'
  } catch (e) {
    message.value = '批量添加失败，请稍后重试'
  } finally {
    adding.value = false
  }
}
</script>

<template>
  <div class="container">
    <h1>图片识别估算卡路里</h1>
    <input type="file" accept="image/*" @change="onFileChange" />
    <button @click="submit">上传识别</button>
    <p v-if="error" class="error">{{ error }}</p>
    <div v-if="result" class="card">
      <p>文件：{{ result.filename }}</p>
      <ul>
        <li v-for="(it, idx) in result.items" :key="idx">
          {{ it.name }}：约 {{ it.calories }} kcal
          <button class="inline" :disabled="adding" @click="addItemToToday(it)">添加到今日</button>
        </li>
      </ul>
      <p>总计：约 {{ result.totalCalories }} kcal</p>
      <p class="note">{{ result.note }}</p>
      <button :disabled="adding" @click="addAllToToday">全部添加到今日饮食</button>
      <p v-if="message" class="msg">{{ message }}</p>
    </div>
  </div>
  </template>

<style scoped>
.container { max-width: 600px; margin: 0 auto; padding: 24px; }
.card { border: 1px solid #e5e7eb; border-radius: 8px; padding: 16px; margin-top: 12px; }
button { padding: 8px 12px; margin-top: 8px; }
.inline { padding: 4px 8px; margin-left: 8px; }
.error { color: #b91c1c; }
.note { color: #6b7280; }
.msg { color: #10b981; }
</style>

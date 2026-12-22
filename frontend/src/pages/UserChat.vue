<template>
  <div class="chat-page">
    <div class="chat-header">
      <h2 class="chat-title">聊天</h2>
      <div class="chat-subtitle">与你的健身房智能助手对话</div>
    </div>

    <el-card class="chat-card" shadow="never">
      <el-scrollbar ref="scrollbarRef" class="chat-scroll">
        <div class="chat-list">
          <div v-for="m in messages" :key="m.id" class="chat-row" :class="m.role">
            <div class="bubble">
              <div class="bubble-meta">{{ m.role === 'user' ? '我' : 'AI' }}</div>
              <!-- 修改点 1：v-html 渲染 Markdown -->
              <div class="bubble-text" v-html="renderMarkdown(m.text)"></div>
            </div>
          </div>
        </div>
      </el-scrollbar>

      <div class="chat-input">
        <el-input
          v-model="draft"
          type="textarea"
          :autosize="{ minRows: 2, maxRows: 4 }"
          placeholder="输入你想问的问题，例如：如何安排每周训练计划？"
          @keydown.enter.exact.prevent="send()"
        />
        <div class="chat-actions">
          <el-button :disabled="isSending || !draft.trim()" type="primary" @click="send()">
            {{ isSending ? '发送中…' : '发送' }}
          </el-button>
          <el-button :disabled="isSending || messages.length <= 1" @click="clearChat()">清空</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { nextTick, onMounted, ref } from 'vue'
import { postForm } from '../api/client'
// 修改点 2：导入 markdown-it
import MarkdownIt from 'markdown-it'

type ChatRole = 'user' | 'assistant'
type ChatMessage = {
  id: string
  role: ChatRole
  text: string
  createdAt: number
}

// 修改点 3：创建 markdown-it 实例，配置选项
const md = new MarkdownIt({
  html: false,        // 禁止 HTML 标签，防止 XSS
  breaks: true,       // 换行符转为 <br>
  linkify: true,      // 自动识别链接
})

// 修改点 4：渲染函数
function renderMarkdown(text: string): string {
  if (!text) return ''
  return md.render(text)
}

const draft = ref('')
const isSending = ref(false)
const scrollbarRef = ref<any>(null)
const messages = ref<ChatMessage[]>([
  {
    id: crypto.randomUUID(),
    role: 'assistant',
    text: '你好，我是系统内置的 AI 助手。你可以问我训练计划、饮食建议或课程安排相关的问题。',
    createdAt: Date.now()
  }
])

function pushMessage(role: ChatRole, text: string) {
  messages.value.push({
    id: crypto.randomUUID(),
    role,
    text,
    createdAt: Date.now()
  })
}

async function scrollToBottom() {
  await nextTick()
  if (scrollbarRef.value) {
    const wrap = scrollbarRef.value.wrapRef
    if (wrap) {
      wrap.scrollTop = wrap.scrollHeight
    }
  }
}

async function send() {
  const content = draft.value.trim()
  if (!content || isSending.value) return

  draft.value = ''
  pushMessage('user', content)
  isSending.value = true
  try {
    const resp = await postForm('/api/chat/query', { content, model: 'deepseek-chat' })
    const payload = resp.data
    if (payload?.success && payload?.reply) {
      pushMessage('assistant', payload.reply)
    } else {
      const msg = payload?.message || '后端未返回 reply'
      pushMessage('assistant', `接口返回错误：${msg}`)
    }
  } catch (e: any) {
    const msg = e?.response?.data?.message || e?.message || '请求失败'
    console.error('chat query failed:', e)
    pushMessage('assistant', `请求失败：${msg}`)
  } finally {
    isSending.value = false
    await scrollToBottom()
  }
}

function clearChat() {
  messages.value = [messages.value[0]].filter(Boolean) as ChatMessage[]
}

onMounted(() => {
  if (typeof crypto?.randomUUID !== 'function') {
    // 极少数环境不支持 randomUUID
  }
})
</script>

<style scoped>
.chat-page {
  padding: 24px;
}

.chat-header {
  margin-bottom: 12px;
}

.chat-title {
  margin: 0;
}

.chat-subtitle {
  color: #666;
  margin-top: 6px;
  font-size: 13px;
}

.chat-card {
  border: 1px solid #ebeef5;
}

.chat-scroll {
  height: min(60svh, 520px);
  padding: 8px 8px 0 8px;
}

.chat-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding-bottom: 8px;
}

.chat-row {
  display: flex;
}

.chat-row.user {
  justify-content: flex-end;
}

.chat-row.assistant {
  justify-content: flex-start;
}

.bubble {
  max-width: min(680px, 88%);
  padding: 10px 12px;
  border-radius: 12px;
  line-height: 1.5;
  border: 1px solid rgba(0, 0, 0, 0.06);
  background: #ffffff;
}

.chat-row.assistant .bubble {
  background: #f8f9fa;
}

.chat-row.user .bubble {
  background: #ecf5ff;
  border-color: rgba(64, 158, 255, 0.25);
}

.bubble-meta {
  font-size: 12px;
  color: rgba(0, 0, 0, 0.55);
  margin-bottom: 4px;
}

.chat-row.user .bubble-meta {
  text-align: right;
}

.chat-row.assistant .bubble-meta {
  text-align: left;
}

.bubble-text {
  white-space: pre-wrap;
  word-break: break-word;
}

/* 修改点 5：美化 Markdown 渲染的内容 */
.bubble-text :deep(h1),
.bubble-text :deep(h2),
.bubble-text :deep(h3) {
  margin: 8px 0 4px 0;
  font-size: 1.1em;
  font-weight: 600;
}

.bubble-text :deep(h1) { font-size: 1.3em; }
.bubble-text :deep(h2) { font-size: 1.2em; }
.bubble-text :deep(h3) { font-size: 1.1em; }

.bubble-text :deep(ul),
.bubble-text :deep(ol) {
  padding-left: 20px;
  margin: 4px 0;
}

.bubble-text :deep(li) {
  margin: 2px 0;
}

.bubble-text :deep(strong) {
  color: #409eff;      /* 加粗文字显示为蓝色，突出关键信息 */
}

.bubble-text :deep(code) {
  background: #f0f0f0;
  padding: 1px 4px;
  border-radius: 3px;
  font-size: 0.9em;
}

.bubble-text :deep(blockquote) {
  border-left: 3px solid #409eff;
  padding-left: 12px;
  margin: 8px 0;
  color: #666;
}

.chat-input {
  border-top: 1px solid #ebeef5;
  padding: 12px;
  display: grid;
  gap: 10px;
}

.chat-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}
</style>
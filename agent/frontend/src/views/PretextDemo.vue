<template>
  <div class="pretext-demo">
    <div class="demo-header">
      <h1>Pretext 文本布局演示</h1>
      <router-link to="/chat" class="btn-back">返回聊天</router-link>
    </div>

    <div class="demo-container">
      <!-- 演示 1: 文本高度测量 -->
      <section class="demo-section">
        <h2>1. 文本高度测量（无 DOM 操作）</h2>
        <div class="demo-content">
          <textarea
            v-model="demoText1"
            placeholder="输入文本..."
            rows="4"
            class="demo-textarea"
          ></textarea>
          <div class="demo-controls">
            <label>
              最大宽度: 
              <input v-model.number="maxWidth1" type="range" min="200" max="800" />
              {{ maxWidth1 }}px
            </label>
          </div>
          <div class="demo-result">
            <div class="result-item">
              <strong>测量高度:</strong> {{ height1 }}px
            </div>
            <div class="result-item">
              <strong>行数:</strong> {{ lineCount1 }}
            </div>
            <div class="result-preview" :style="{ width: maxWidth1 + 'px', height: height1 + 'px' }">
              {{ demoText1 }}
            </div>
          </div>
        </div>
      </section>

      <!-- 演示 2: 文本截断 -->
      <section class="demo-section">
        <h2>2. 智能文本截断</h2>
        <div class="demo-content">
          <textarea
            v-model="originalText"
            placeholder="输入长文本..."
            rows="4"
            class="demo-textarea"
          ></textarea>
          <div class="demo-controls">
            <label>
              最大行数: 
              <input v-model.number="maxLines" type="range" min="1" max="10" />
              {{ maxLines }}
            </label>
            <label>
              最大宽度: 
              <input v-model.number="maxWidth2" type="range" min="200" max="800" />
              {{ maxWidth2 }}px
            </label>
          </div>
          <div class="demo-result">
            <div class="result-item">
              <strong>是否溢出:</strong> 
              <span :class="isOverflowing ? 'text-warning' : 'text-success'">
                {{ isOverflowing ? '是' : '否' }}
              </span>
            </div>
            <div class="result-preview" :style="{ width: maxWidth2 + 'px' }">
              <p>{{ truncatedText }}</p>
              <button v-if="isOverflowing" @click="showFullText = !showFullText" class="btn-toggle">
                {{ showFullText ? '收起' : '展开全文' }}
              </button>
              <p v-if="showFullText" class="full-text">{{ originalText }}</p>
            </div>
          </div>
        </div>
      </section>

      <!-- 演示 3: 文本行分析 -->
      <section class="demo-section">
        <h2>3. 文本行分析</h2>
        <div class="demo-content">
          <textarea
            v-model="demoText3"
            placeholder="输入文本查看行分析..."
            rows="4"
            class="demo-textarea"
          ></textarea>
          <div class="demo-controls">
            <label>
              最大宽度: 
              <input v-model.number="maxWidth3" type="range" min="200" max="800" />
              {{ maxWidth3 }}px
            </label>
          </div>
          <div class="demo-result">
            <div class="result-item">
              <strong>总高度:</strong> {{ totalHeight }}px
            </div>
            <div class="result-item">
              <strong>总行数:</strong> {{ lines.length }}
            </div>
            <div class="lines-list">
              <div v-for="(line, index) in lines" :key="index" class="line-item">
                <span class="line-number">行 {{ index + 1 }}</span>
                <span class="line-text">{{ line.text }}</span>
                <span class="line-width">{{ Math.round(line.width) }}px</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 演示 4: 多语言支持 -->
      <section class="demo-section">
        <h2>4. 多语言支持</h2>
        <div class="demo-content">
          <div class="language-examples">
            <button @click="setLanguageExample('zh')" class="btn-lang">中文</button>
            <button @click="setLanguageExample('ar')" class="btn-lang">阿拉伯语</button>
            <button @click="setLanguageExample('emoji')" class="btn-lang">Emoji</button>
            <button @click="setLanguageExample('mixed')" class="btn-lang">混合</button>
          </div>
          <div class="demo-result">
            <div class="result-preview" style="width: 400px;">
              {{ languageText }}
            </div>
            <div class="result-item">
              <strong>行数:</strong> {{ languageLineCount }}
            </div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useTextMeasure, useTextTruncate, useTextLines } from '../composables/usePretext'

// 演示 1: 文本高度测量
const demoText1 = ref('这是一个文本高度测量的演示。Pretext 可以在不触发 DOM 重排的情况下，精确计算文本的高度和行数。支持中文、英文、阿拉伯语、emoji 等多种语言。')
const maxWidth1 = ref(600)
const height1 = ref(0)
const lineCount1 = ref(0)

const { measure: measure1 } = useTextMeasure({
  font: '14px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif',
  lineHeight: 22.4,
  maxWidth: maxWidth1.value
})

watch([demoText1, maxWidth1], () => {
  const result = measure1(demoText1.value)
  if (result) {
    height1.value = result.height
    lineCount1.value = result.lineCount
  }
}, { immediate: true })

// 演示 2: 文本截断
const maxWidth2 = ref(400)
const maxLines = ref(3)
const showFullText = ref(false)

const { originalText, truncatedText, isOverflowing } = useTextTruncate({
  font: '14px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif',
  lineHeight: 22.4,
  maxWidth: maxWidth2.value,
  maxLines: maxLines.value
})

originalText.value = '这是一段很长的文本，用于演示智能截断功能。当文本超过指定的行数时，Pretext 会自动截断并添加省略号。这个功能在显示消息预览、卡片内容等场景非常有用。你可以调整最大行数和宽度来查看不同的效果。'

// 演示 3: 文本行分析
const demoText3 = ref('Pretext 可以分析文本的每一行，包括行文本、行宽度等信息。这对于 Canvas 渲染、自定义布局等场景非常有用。')
const maxWidth3 = ref(500)

const { text: text3, lines, totalHeight } = useTextLines({
  font: '14px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif',
  lineHeight: 22.4,
  maxWidth: maxWidth3.value
})

watch([demoText3, maxWidth3], () => {
  text3.value = demoText3.value
}, { immediate: true })

// 演示 4: 多语言支持
const languageText = ref('Hello World! 你好世界！')
const languageLineCount = ref(0)

const languageExamples = {
  zh: '中文测试：春眠不觉晓，处处闻啼鸟。夜来风雨声，花落知多少。',
  ar: 'اختبار اللغة العربية: بدأت الرحلة في الصباح الباكر 🚀',
  emoji: 'Emoji 测试: 👋 🌍 🚀 ❤️ 🎉 🌟 ✨ 🔥 💡 🎨',
  mixed: 'AGI 春天到了. بدأت الرحلة 🚀 Hello World!'
}

const setLanguageExample = (lang) => {
  languageText.value = languageExamples[lang]
}

const { measure: measureLanguage } = useTextMeasure({
  font: '16px -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif',
  lineHeight: 24,
  maxWidth: 400
})

watch(languageText, () => {
  const result = measureLanguage(languageText.value)
  if (result) {
    languageLineCount.value = result.lineCount
  }
}, { immediate: true })
</script>

<style scoped>
.pretext-demo {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20px;
}

.demo-header {
  max-width: 1200px;
  margin: 0 auto 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.demo-header h1 {
  font-size: 28px;
  color: #333;
  margin: 0;
}

.btn-back {
  padding: 10px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  text-decoration: none;
  border-radius: 8px;
  transition: transform 0.3s;
}

.btn-back:hover {
  transform: translateY(-2px);
}

.demo-container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.demo-section {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.demo-section h2 {
  font-size: 20px;
  color: #333;
  margin: 0 0 20px;
  padding-bottom: 12px;
  border-bottom: 2px solid #667eea;
}

.demo-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.demo-textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 14px;
  font-family: inherit;
  resize: vertical;
}

.demo-textarea:focus {
  outline: none;
  border-color: #667eea;
}

.demo-controls {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.demo-controls label {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #666;
}

.demo-controls input[type="range"] {
  width: 200px;
}

.demo-result {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 16px;
}

.result-item {
  margin-bottom: 12px;
  font-size: 14px;
  color: #555;
}

.result-item strong {
  color: #333;
  margin-right: 8px;
}

.text-warning {
  color: #f56c6c;
  font-weight: 500;
}

.text-success {
  color: #67c23a;
  font-weight: 500;
}

.result-preview {
  margin-top: 16px;
  padding: 16px;
  background: white;
  border: 2px dashed #667eea;
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-wrap: break-word;
  overflow: hidden;
}

.btn-toggle {
  margin-top: 12px;
  padding: 6px 12px;
  background: #667eea;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 13px;
  cursor: pointer;
  transition: background 0.3s;
}

.btn-toggle:hover {
  background: #5568d3;
}

.full-text {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #e0e0e0;
}

.lines-list {
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.line-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  background: white;
  border-radius: 6px;
  font-size: 13px;
}

.line-number {
  color: #667eea;
  font-weight: 500;
  min-width: 50px;
}

.line-text {
  flex: 1;
  color: #333;
}

.line-width {
  color: #999;
  font-size: 12px;
}

.language-examples {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.btn-lang {
  padding: 8px 16px;
  background: white;
  border: 2px solid #667eea;
  color: #667eea;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-lang:hover {
  background: #667eea;
  color: white;
}
</style>

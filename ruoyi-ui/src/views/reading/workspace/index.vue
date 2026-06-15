<template>
  <div class="reading-workspace">
    <section class="workspace-hero">
      <div>
        <div class="eyebrow">READING STUDIO</div>
        <h1>阅读工作台</h1>
        <p>{{ heroSubtitle }}</p>
      </div>
      <div class="hero-status">
        <div class="status-step" :class="{ done: activeStudentId }">
          <span>1</span>
          <strong>选小朋友</strong>
        </div>
        <div class="status-line"></div>
        <div class="status-step" :class="{ done: activeTask }">
          <span>2</span>
          <strong>选任务</strong>
        </div>
        <div class="status-line"></div>
        <div class="status-step" :class="{ done: canSubmit }">
          <span>3</span>
          <strong>完成打卡</strong>
        </div>
      </div>
    </section>

    <div class="workspace-shell">
      <aside class="task-rail">
        <section class="reader-picker">
          <div class="section-title">
            <span>今天谁来读</span>
            <i class="el-icon-user"></i>
          </div>
          <el-select
            v-model="activeStudentId"
            class="reader-select"
            filterable
            placeholder="选择小朋友"
            @change="loadTasks"
          >
            <el-option
              v-for="student in studentOptions"
              :key="student.studentId"
              :label="student.studentName + ' / ' + student.gradeLevel"
              :value="student.studentId"
            />
          </el-select>
          <div v-if="activeStudent" class="reader-badge">
            <div class="avatar">{{ getInitial(activeStudent.studentName) }}</div>
            <div>
              <strong>{{ activeStudent.studentName }}</strong>
              <span>{{ activeStudent.gradeLevel }} {{ activeStudent.className }}</span>
            </div>
          </div>
        </section>

        <section class="task-list-panel">
          <div class="section-title">
            <span>今日任务</span>
            <el-tag size="mini" effect="plain">{{ taskList.length }} 个</el-tag>
          </div>
          <div v-if="taskList.length" class="task-list">
            <button
              v-for="task in taskList"
              :key="task.taskId"
              type="button"
              class="task-card"
              :class="{ active: activeTask && activeTask.taskId === task.taskId }"
              @click="selectTask(task)"
            >
              <span class="task-kind">{{ formatSubject(task.subject) }}</span>
              <strong>{{ task.taskTitle }}</strong>
              <small>
                <i class="el-icon-time"></i>
                {{ formatDue(task.dueType) }}
                <template v-if="task.dueDate"> · {{ task.dueDate }}</template>
              </small>
            </button>
          </div>
          <el-empty v-else :image-size="92" description="还没有可读任务" />
        </section>
      </aside>

      <main class="reader-stage">
        <el-empty v-if="!activeTask" :image-size="150" description="先在左边选一个阅读任务" />

        <template v-else>
          <section class="task-banner">
            <div>
              <div class="task-meta">
                <el-tag effect="dark" size="small">{{ formatSubject(article.subject || activeTask.subject) }}</el-tag>
                <span>{{ article.gradeLevel || activeTask.gradeLevel }}</span>
                <span>{{ article.estimateMinutes || 5 }} 分钟</span>
              </div>
              <h2>{{ article.title || activeTask.taskTitle }}</h2>
              <p>{{ activeTask.requirement || '认真读完这篇文章，完成后提交打卡。' }}</p>
            </div>
            <div class="score-token">
              <i class="el-icon-star-on"></i>
              <span>{{ expectedPoints }}</span>
              <small>预计积分</small>
            </div>
          </section>

          <section class="mode-panel">
            <button
              v-for="mode in modeOptions"
              :key="mode.value"
              type="button"
              class="mode-button"
              :class="{ active: submitForm.readMode === mode.value }"
              :disabled="mode.disabled"
              @click="setReadMode(mode.value)"
            >
              <i :class="mode.icon"></i>
              <span>{{ mode.label }}</span>
            </button>
          </section>

          <section v-if="article.demoText || article.demoAudioUrl" class="demo-strip">
            <div class="demo-copy">
              <strong>老师示范</strong>
              <span>{{ article.demoText || '听一听，再开始读。' }}</span>
            </div>
            <audio v-if="article.demoAudioUrl" :src="article.demoAudioUrl" controls />
          </section>

          <section v-if="submitForm.readMode !== 'silent'" class="voice-panel">
            <div class="play-controls">
              <el-button
                type="primary"
                icon="el-icon-video-play"
                :disabled="!canPlaySpeech"
                @click="playSpeech"
              >
                {{ submitForm.readMode === 'follow' ? '读这一句' : '开始听读' }}
              </el-button>
              <el-button icon="el-icon-video-pause" :disabled="!isSpeechPlaying" @click="pauseSpeech">暂停</el-button>
              <el-button icon="el-icon-refresh-right" :disabled="!isSpeechPaused" @click="resumeSpeech">继续</el-button>
              <el-button icon="el-icon-close" :disabled="speechState === 'idle'" @click="stopSpeech">停止</el-button>
              <el-button
                v-if="submitForm.readMode === 'follow'"
                type="success"
                icon="el-icon-right"
                :disabled="!canConfirmFollow"
                @click="confirmFollowSentence"
              >
                下一句
              </el-button>
            </div>
            <div class="voice-info">
              <span>{{ speechProgressText }}</span>
              <div v-if="submitForm.readMode === 'listen'" class="rate-control">
                <span>语速</span>
                <el-slider v-model="speechRate" :min="0.6" :max="1.4" :step="0.1" :show-tooltip="false" />
                <el-checkbox v-model="loopPlay">循环</el-checkbox>
              </div>
            </div>
          </section>

          <section class="reading-paper">
            <div class="paper-toolbar">
              <div>
                <strong>{{ readingStatus }}</strong>
                <span>{{ displayDuration }}</span>
              </div>
              <el-button
                v-if="submitForm.readMode === 'silent'"
                :type="timerRunning ? 'warning' : 'primary'"
                :icon="timerRunning ? 'el-icon-video-pause' : 'el-icon-video-play'"
                @click="toggleTimer"
              >
                {{ timerRunning ? '暂停计时' : '开始阅读' }}
              </el-button>
            </div>

            <div class="sentence-list">
              <p
                v-for="(sentence, index) in articleSentences"
                :key="index"
                class="sentence-line"
                :class="{
                  active: index === currentSentenceIndex,
                  read: currentSentenceIndex >= 0 && index < currentSentenceIndex,
                  clickable: submitForm.readMode !== 'silent'
                }"
                @click="playFromSentence(index)"
              >
                <span class="sentence-index">{{ index + 1 }}</span>
                <span>{{ sentence }}</span>
              </p>
              <p v-if="!articleSentences.length" class="muted">暂无正文内容</p>
            </div>
          </section>

          <section v-if="questions.length" class="question-panel">
            <div class="section-title">
              <span>小测验</span>
              <el-tag size="mini" type="success">{{ correctCount }} / {{ questions.length }}</el-tag>
            </div>
            <div class="question-list">
              <article v-for="(question, qIndex) in questions" :key="qIndex" class="question-item">
                <h3>{{ qIndex + 1 }}. {{ question.text }}</h3>
                <div class="answer-grid">
                  <button
                    v-for="(option, oIndex) in question.options"
                    :key="oIndex"
                    type="button"
                    class="answer-button"
                    :class="answerClass(qIndex, oIndex)"
                    @click="chooseAnswer(qIndex, oIndex)"
                  >
                    <span>{{ optionLetter(oIndex) }}</span>
                    {{ option }}
                  </button>
                </div>
              </article>
            </div>
          </section>

          <section class="finish-panel">
            <div class="finish-summary">
              <div>
                <strong>{{ displayDuration }}</strong>
                <span>阅读时长</span>
              </div>
              <div>
                <strong>{{ correctCount }} / {{ totalCount }}</strong>
                <span>答题结果</span>
              </div>
              <div>
                <strong>{{ pointsEarned }}</strong>
                <span>获得积分</span>
              </div>
            </div>

            <div class="upload-row">
              <el-input v-model="submitForm.audioUrl" placeholder="阅读录音 URL">
                <el-upload
                  slot="append"
                  :action="uploadUrl"
                  :headers="uploadHeaders"
                  :show-file-list="false"
                  :on-success="handleUploadSuccess"
                >
                  <el-button icon="el-icon-upload">上传录音</el-button>
                </el-upload>
              </el-input>
            </div>

            <el-button
              class="finish-button"
              type="success"
              icon="el-icon-check"
              :disabled="!canSubmit"
              @click="submitReading"
            >
              我读完了，提交打卡
            </el-button>
          </section>
        </template>
      </main>
    </div>
  </div>
</template>

<script>
import { getToken } from '@/utils/auth'
import { listStudent } from '@/api/reading/student'
import { listTask } from '@/api/reading/task'
import { getArticle } from '@/api/reading/article'
import { addCheckin } from '@/api/reading/checkin'

export default {
  name: 'ReadingWorkspace',
  data() {
    return {
      studentOptions: [],
      taskList: [],
      activeStudentId: undefined,
      activeTask: null,
      article: {},
      uploadUrl: process.env.VUE_APP_BASE_API + '/common/upload',
      uploadHeaders: { Authorization: 'Bearer ' + getToken() },
      submitForm: {
        readMode: 'follow',
        durationSeconds: 0,
        correctCount: 0,
        totalCount: 0,
        audioUrl: ''
      },
      selectedAnswers: [],
      elapsedSeconds: 0,
      timer: null,
      timerRunning: false,
      speechState: 'idle',
      currentSentenceIndex: -1,
      currentUtterance: null,
      speechSessionId: 0,
      speechRate: 1,
      speechPitch: 1,
      loopPlay: false,
      waitingFollow: false,
      voiceOptions: [],
      subjects: [
        { label: '语文', value: 'chinese' },
        { label: '英语', value: 'english' },
        { label: '数学', value: 'math' },
        { label: '科学', value: 'science' },
        { label: '历史', value: 'history' }
      ]
    }
  },
  computed: {
    activeStudent() {
      return this.studentOptions.find(item => item.studentId === this.activeStudentId)
    },
    heroSubtitle() {
      if (this.activeStudent && this.activeTask) {
        return this.activeStudent.studentName + ' 正在挑战《' + (this.article.title || this.activeTask.taskTitle) + '》'
      }
      return '把阅读、听读、跟读和答题放在一个清爽的台面上。'
    },
    canUseFollow() {
      return this.activeTask && this.activeTask.followRequired !== '1' && this.article.followEnabled !== '1'
    },
    modeOptions() {
      return [
        { label: '自己读', value: 'silent', icon: 'el-icon-reading', disabled: false },
        { label: '听一听', value: 'listen', icon: 'el-icon-headset', disabled: false },
        { label: '跟一句', value: 'follow', icon: 'el-icon-microphone', disabled: !this.canUseFollow }
      ]
    },
    articleSentences() {
      return this.splitSentences(this.article.content)
    },
    questions() {
      return this.parseJsonList(this.article.questionJson).filter(item => item && item.text && item.options && item.options.length)
    },
    totalCount() {
      return this.questions.length
    },
    correctCount() {
      return this.questions.reduce((sum, question, index) => {
        return sum + (Number(this.selectedAnswers[index]) === Number(question.answer) ? 1 : 0)
      }, 0)
    },
    pointsEarned() {
      return 10 + Number(this.correctCount || 0) * 5
    },
    expectedPoints() {
      return this.questions.length ? 10 + this.questions.length * 5 : 10
    },
    displayDuration() {
      const total = Number(this.elapsedSeconds || this.submitForm.durationSeconds || 0)
      const minutes = Math.floor(total / 60)
      const seconds = total % 60
      return String(minutes).padStart(2, '0') + ':' + String(seconds).padStart(2, '0')
    },
    readingStatus() {
      if (this.timerRunning || this.speechState === 'playing') return '正在阅读'
      if (this.elapsedSeconds > 0 || this.currentSentenceIndex >= 0) return '可以继续'
      return '准备开始'
    },
    speechSupported() {
      return typeof window !== 'undefined' && 'speechSynthesis' in window && 'SpeechSynthesisUtterance' in window
    },
    canPlaySpeech() {
      return this.speechSupported && this.articleSentences.length > 0 && this.speechState !== 'playing'
    },
    isSpeechPlaying() {
      return this.speechState === 'playing'
    },
    isSpeechPaused() {
      return this.speechState === 'paused'
    },
    speechProgressText() {
      if (!this.speechSupported) return '浏览器暂不支持朗读'
      if (!this.articleSentences.length) return '暂无可朗读内容'
      if (this.currentSentenceIndex < 0) return '从第一句开始'
      if (this.submitForm.readMode === 'follow' && this.waitingFollow) {
        return '第 ' + (this.currentSentenceIndex + 1) + ' 句读完了'
      }
      return '第 ' + (this.currentSentenceIndex + 1) + ' / ' + this.articleSentences.length + ' 句'
    },
    canConfirmFollow() {
      return this.submitForm.readMode === 'follow' && this.waitingFollow && this.currentSentenceIndex >= 0
    },
    canSubmit() {
      return Boolean(this.activeStudentId && this.activeTask)
    }
  },
  watch: {
    'submitForm.readMode'() {
      this.stopSpeech()
    }
  },
  created() {
    this.loadStudents()
    this.loadTasks()
  },
  mounted() {
    this.loadVoiceOptions()
    if (this.speechSupported) {
      window.speechSynthesis.onvoiceschanged = this.loadVoiceOptions
    }
  },
  beforeDestroy() {
    this.stopSpeech()
    this.stopTimer()
    if (this.speechSupported) {
      window.speechSynthesis.onvoiceschanged = null
    }
  },
  methods: {
    loadStudents() {
      listStudent({ pageNum: 1, pageSize: 300, status: '0' }).then(res => {
        this.studentOptions = res.rows || []
        if (this.studentOptions.length && !this.activeStudentId) {
          this.activeStudentId = this.studentOptions[0].studentId
        }
      })
    },
    loadTasks() {
      listTask({ pageNum: 1, pageSize: 300 }).then(res => {
        this.taskList = res.rows || []
      })
    },
    selectTask(row) {
      this.stopSpeech()
      this.stopTimer()
      this.activeTask = row
      this.article = {}
      this.elapsedSeconds = 0
      this.selectedAnswers = []
      this.submitForm = {
        readMode: row.followRequired === '1' ? 'listen' : 'follow',
        durationSeconds: 0,
        correctCount: 0,
        totalCount: 0,
        audioUrl: ''
      }
      getArticle(row.articleId).then(res => {
        this.article = res.data || {}
        if (!this.canUseFollow && this.submitForm.readMode === 'follow') {
          this.submitForm.readMode = 'listen'
        }
        this.currentSentenceIndex = -1
      })
    },
    setReadMode(mode) {
      if (mode === 'follow' && !this.canUseFollow) return
      this.submitForm.readMode = mode
      if (mode !== 'silent') {
        this.stopTimer()
      }
    },
    toggleTimer() {
      if (this.timerRunning) {
        this.stopTimer()
      } else {
        this.startTimer()
      }
    },
    startTimer() {
      if (this.timerRunning) return
      this.timerRunning = true
      this.timer = window.setInterval(() => {
        this.elapsedSeconds += 1
      }, 1000)
    },
    stopTimer() {
      if (this.timer) {
        window.clearInterval(this.timer)
      }
      this.timer = null
      this.timerRunning = false
    },
    formatDue(v) {
      return { today: '今天完成', week: '本周完成', custom: '指定日期' }[v] || v || '未设置'
    },
    formatSubject(v) {
      const item = this.subjects.find(i => i.value === v)
      return item ? item.label : (v || '阅读')
    },
    getInitial(name) {
      return name ? String(name).slice(0, 1) : '读'
    },
    splitSentences(text) {
      if (!text) return []
      const matches = String(text)
        .replace(/\r\n/g, '\n')
        .match(/[^。！？!?；;\n]+[。！？!?；;]?/g)
      return (matches || []).map(item => item.trim()).filter(Boolean)
    },
    parseJsonList(value) {
      if (!value) return []
      try {
        const parsed = JSON.parse(value)
        return Array.isArray(parsed) ? parsed : []
      } catch (e) {
        return []
      }
    },
    optionLetter(index) {
      return String.fromCharCode(65 + index)
    },
    chooseAnswer(questionIndex, optionIndex) {
      this.$set(this.selectedAnswers, questionIndex, optionIndex)
    },
    answerClass(questionIndex, optionIndex) {
      const selected = this.selectedAnswers[questionIndex]
      const question = this.questions[questionIndex] || {}
      return {
        selected: selected === optionIndex,
        right: selected === optionIndex && Number(question.answer) === optionIndex,
        wrong: selected === optionIndex && selected !== undefined && Number(question.answer) !== optionIndex
      }
    },
    loadVoiceOptions() {
      if (!this.speechSupported) return
      this.voiceOptions = window.speechSynthesis.getVoices() || []
    },
    getSelectedVoice() {
      return this.voiceOptions.find(item => item.voiceURI === this.article.speechVoiceUri)
    },
    playSpeech() {
      const startIndex = this.currentSentenceIndex >= 0 && this.currentSentenceIndex < this.articleSentences.length ? this.currentSentenceIndex : 0
      this.playFromSentence(startIndex)
    },
    playFromSentence(index) {
      if (!this.speechSupported || !this.articleSentences.length) return
      if (this.submitForm.readMode === 'silent') return
      this.stopTimer()
      this.speechSessionId += 1
      this.waitingFollow = false
      window.speechSynthesis.cancel()
      this.speakSentence(index, this.speechSessionId)
    },
    speakSentence(index, sessionId) {
      if (!this.speechSupported || index >= this.articleSentences.length) {
        this.finishSpeech()
        return
      }
      this.currentSentenceIndex = index
      this.speechState = 'playing'
      const utterance = new SpeechSynthesisUtterance(this.articleSentences[index])
      const voice = this.getSelectedVoice()
      if (voice) {
        utterance.voice = voice
        utterance.lang = voice.lang
      } else {
        utterance.lang = this.article.subject === 'english' ? 'en-US' : 'zh-CN'
      }
      utterance.rate = this.speechRate
      utterance.pitch = this.speechPitch
      utterance.onstart = () => {
        if (!this.timerRunning) this.startTimer()
      }
      utterance.onend = () => {
        if (this.speechState === 'playing' && sessionId === this.speechSessionId && this.submitForm.readMode === 'follow') {
          this.stopTimer()
          this.speechState = 'idle'
          this.currentUtterance = null
          this.waitingFollow = true
          return
        }
        if (this.speechState === 'playing' && sessionId === this.speechSessionId && this.submitForm.readMode === 'listen') {
          this.speakSentence(index + 1, sessionId)
        }
      }
      utterance.onerror = () => {
        if (sessionId !== this.speechSessionId) return
        this.stopTimer()
        this.speechState = 'idle'
        this.currentUtterance = null
        this.$modal.msgError('朗读播放失败，请检查浏览器语音支持')
      }
      this.currentUtterance = utterance
      window.speechSynthesis.speak(utterance)
    },
    confirmFollowSentence() {
      if (!this.canConfirmFollow) return
      const nextIndex = this.currentSentenceIndex + 1
      if (nextIndex >= this.articleSentences.length) {
        this.finishSpeech()
        return
      }
      this.playFromSentence(nextIndex)
    },
    pauseSpeech() {
      if (!this.speechSupported || this.speechState !== 'playing') return
      window.speechSynthesis.pause()
      this.stopTimer()
      this.speechState = 'paused'
    },
    resumeSpeech() {
      if (!this.speechSupported || this.speechState !== 'paused') return
      window.speechSynthesis.resume()
      this.startTimer()
      this.speechState = 'playing'
    },
    stopSpeech() {
      if (this.speechSupported) {
        this.speechSessionId += 1
        window.speechSynthesis.cancel()
      }
      this.stopTimer()
      this.speechState = 'idle'
      this.currentSentenceIndex = -1
      this.currentUtterance = null
      this.waitingFollow = false
    },
    finishSpeech() {
      if (this.submitForm.readMode === 'listen' && this.loopPlay && this.articleSentences.length) {
        this.playFromSentence(0)
        return
      }
      this.stopTimer()
      this.speechState = 'idle'
      this.currentUtterance = null
      this.waitingFollow = false
      this.currentSentenceIndex = this.articleSentences.length ? this.articleSentences.length - 1 : -1
    },
    handleUploadSuccess(res) {
      if (res && res.code === 200) {
        this.submitForm.audioUrl = res.url
        this.$modal.msgSuccess('上传成功')
      } else {
        this.$modal.msgError((res && res.msg) || '上传失败')
      }
    },
    submitReading() {
      if (!this.activeStudentId) return this.$modal.msgWarning('请先选择小朋友')
      if (!this.activeTask) return this.$modal.msgWarning('请先选择阅读任务')
      this.stopSpeech()
      this.stopTimer()
      const student = this.activeStudent || {}
      const durationSeconds = Number(this.elapsedSeconds || this.submitForm.durationSeconds || 0)
      const payload = {
        planId: this.activeTask.planId,
        taskId: this.activeTask.taskId,
        studentId: student.studentId,
        studentName: student.studentName,
        gradeLevel: student.gradeLevel,
        className: student.className,
        articleId: this.activeTask.articleId,
        subject: this.article.subject,
        checkinDate: this.parseTime(new Date(), '{y}-{m}-{d}'),
        completionStatus: 'done',
        readMode: this.submitForm.readMode,
        durationSeconds,
        correctCount: this.correctCount,
        totalCount: this.totalCount,
        pointsEarned: this.pointsEarned,
        audioUrl: this.submitForm.audioUrl
      }
      addCheckin(payload).then(() => {
        this.submitForm.durationSeconds = durationSeconds
        this.submitForm.correctCount = this.correctCount
        this.submitForm.totalCount = this.totalCount
        this.$modal.msgSuccess('阅读打卡已提交')
      })
    }
  }
}
</script>

<style scoped>
.reading-workspace {
  min-height: calc(100vh - 84px);
  padding: 18px;
  background: #eef7f6;
  color: #24312f;
}

.workspace-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  min-height: 150px;
  padding: 24px 28px;
  border: 1px solid #cfe3df;
  border-radius: 8px;
  background: #ffffff;
  box-shadow: 0 10px 28px rgba(30, 84, 78, 0.1);
}

.eyebrow {
  color: #2f7d72;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0;
}

.workspace-hero h1 {
  margin: 8px 0 10px;
  color: #1f2f2c;
  font-size: 34px;
  line-height: 1.15;
}

.workspace-hero p {
  max-width: 620px;
  margin: 0;
  color: #6b6259;
  font-size: 15px;
}

.hero-status {
  display: flex;
  align-items: center;
  min-width: 390px;
}

.status-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #8b8378;
  white-space: nowrap;
}

.status-step span {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #d7ebe7;
  color: #53716c;
  font-weight: 800;
  line-height: 40px;
  text-align: center;
}

.status-step.done span {
  background: #2f7d72;
  color: #fff;
}

.status-step strong {
  font-size: 13px;
}

.status-line {
  flex: 1;
  height: 2px;
  margin: 0 10px 24px;
  background: #d7e9e6;
}

.workspace-shell {
  display: grid;
  grid-template-columns: 340px minmax(0, 1fr);
  gap: 18px;
  margin-top: 18px;
}

.task-rail,
.reader-stage {
  min-width: 0;
}

.reader-picker,
.task-list-panel,
.task-banner,
.mode-panel,
.demo-strip,
.voice-panel,
.reading-paper,
.question-panel,
.finish-panel {
  border: 1px solid #d4e5e2;
  border-radius: 8px;
  background: #ffffff;
}

.reader-picker,
.task-list-panel {
  padding: 16px;
}

.task-list-panel {
  margin-top: 16px;
}

.section-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
  color: #233632;
  font-size: 16px;
  font-weight: 800;
}

.reader-select {
  width: 100%;
}

.reader-badge {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 14px;
  padding: 12px;
  border-radius: 8px;
  background: #e9f5f2;
}

.avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: #2f7d72;
  color: #fff;
  font-size: 22px;
  font-weight: 800;
  line-height: 48px;
  text-align: center;
}

.reader-badge strong,
.reader-badge span {
  display: block;
}

.reader-badge span {
  margin-top: 5px;
  color: #60716e;
  font-size: 13px;
}

.task-list {
  display: grid;
  gap: 10px;
}

.task-card {
  width: 100%;
  padding: 14px;
  border: 1px solid #d8e8e5;
  border-radius: 8px;
  background: #f8fcfb;
  color: #263633;
  cursor: pointer;
  text-align: left;
  transition: border-color 0.2s ease, box-shadow 0.2s ease, transform 0.2s ease;
}

.task-card:hover,
.task-card.active {
  border-color: #2f7d72;
  box-shadow: 0 8px 18px rgba(47, 125, 114, 0.14);
  transform: translateY(-1px);
}

.task-card strong,
.task-card small {
  display: block;
}

.task-card strong {
  margin: 8px 0;
  font-size: 16px;
  line-height: 1.35;
}

.task-card small {
  color: #62746f;
  font-size: 13px;
}

.task-kind {
  display: inline-block;
  padding: 4px 8px;
  border-radius: 8px;
  background: #ffe2a8;
  color: #7a4a09;
  font-size: 12px;
  font-weight: 700;
}

.reader-stage {
  display: grid;
  gap: 16px;
}

.task-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 22px;
  padding: 22px;
}

.task-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  color: #60716e;
  font-size: 13px;
}

.task-banner h2 {
  margin: 12px 0 8px;
  color: #1f2f2c;
  font-size: 30px;
  line-height: 1.2;
}

.task-banner p {
  margin: 0;
  color: #5f6864;
  font-size: 15px;
  line-height: 1.7;
}

.score-token {
  width: 108px;
  height: 108px;
  border-radius: 50%;
  background: #ffe2a8;
  color: #7a4a09;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
}

.score-token i {
  font-size: 22px;
}

.score-token span {
  margin-top: 4px;
  font-size: 28px;
  font-weight: 800;
  line-height: 1;
}

.score-token small {
  margin-top: 5px;
}

.mode-panel {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  padding: 14px;
}

.mode-button {
  min-height: 74px;
  border: 1px solid #d5e5e2;
  border-radius: 8px;
  background: #f8fcfb;
  color: #31413d;
  cursor: pointer;
  font-size: 17px;
  font-weight: 800;
}

.mode-button i {
  display: block;
  margin-bottom: 8px;
  font-size: 24px;
}

.mode-button.active {
  border-color: #2f7d72;
  background: #2f7d72;
  color: #fff;
}

.mode-button:disabled {
  cursor: not-allowed;
  opacity: 0.45;
}

.demo-strip {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px 16px;
}

.demo-copy {
  flex: 1;
  min-width: 0;
}

.demo-copy strong,
.demo-copy span {
  display: block;
}

.demo-copy span {
  margin-top: 5px;
  color: #626b66;
  line-height: 1.6;
}

.demo-strip audio {
  width: 260px;
}

.voice-panel {
  padding: 14px;
}

.play-controls {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.play-controls .el-button + .el-button {
  margin-left: 0;
}

.voice-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  margin-top: 12px;
  color: #5e6965;
}

.rate-control {
  display: grid;
  grid-template-columns: 34px 150px 70px;
  align-items: center;
  gap: 10px;
}

.reading-paper {
  overflow: hidden;
}

.paper-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding: 16px 18px;
  border-bottom: 1px solid #d7e9e6;
  background: #e7f5f1;
}

.paper-toolbar strong,
.paper-toolbar span {
  display: block;
}

.paper-toolbar span {
  margin-top: 4px;
  color: #756b61;
  font-size: 20px;
  font-weight: 800;
}

.sentence-list {
  padding: 18px;
  background: #ffffff;
}

.sentence-line {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin: 0 0 10px;
  padding: 12px 14px;
  border: 1px solid transparent;
  border-radius: 8px;
  color: #273633;
  font-size: 19px;
  line-height: 1.9;
  transition: background-color 0.2s ease, border-color 0.2s ease, color 0.2s ease;
}

.sentence-line.clickable {
  cursor: pointer;
}

.sentence-line.clickable:hover {
  border-color: #bddcd6;
  background: #f0faf7;
}

.sentence-line.active {
  border-color: #2f7d72;
  background: #e7f5f1;
  color: #1f5d55;
  font-weight: 800;
}

.sentence-line.read {
  color: #8b928f;
}

.sentence-index {
  flex: 0 0 32px;
  width: 32px;
  height: 32px;
  margin-top: 3px;
  border-radius: 50%;
  background: #e0eeeb;
  color: #55716c;
  font-size: 14px;
  font-weight: 800;
  line-height: 32px;
  text-align: center;
}

.sentence-line.active .sentence-index {
  background: #2f7d72;
  color: #fff;
}

.question-panel,
.finish-panel {
  padding: 18px;
}

.question-list {
  display: grid;
  gap: 14px;
}

.question-item {
  padding: 16px;
  border: 1px solid #d8e8e5;
  border-radius: 8px;
  background: #f8fcfb;
}

.question-item h3 {
  margin: 0 0 12px;
  color: #263633;
  font-size: 18px;
  line-height: 1.5;
}

.answer-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.answer-button {
  min-height: 56px;
  padding: 10px 12px;
  border: 1px solid #d8e8e5;
  border-radius: 8px;
  background: #fff;
  color: #293a36;
  cursor: pointer;
  font-size: 16px;
  font-weight: 700;
  text-align: left;
}

.answer-button span {
  display: inline-block;
  width: 28px;
  height: 28px;
  margin-right: 8px;
  border-radius: 50%;
  background: #e0eeeb;
  color: #55716c;
  line-height: 28px;
  text-align: center;
}

.answer-button.selected {
  border-color: #2f7d72;
  background: #edf8f5;
}

.answer-button.right {
  border-color: #2f7d72;
  background: #e5f6ef;
  color: #1f5d45;
}

.answer-button.wrong {
  border-color: #d56a52;
  background: #fff0eb;
  color: #9a3d29;
}

.finish-summary {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.finish-summary > div {
  padding: 14px;
  border-radius: 8px;
  background: #eef5f2;
  text-align: center;
}

.finish-summary strong,
.finish-summary span {
  display: block;
}

.finish-summary strong {
  color: #214541;
  font-size: 24px;
}

.finish-summary span {
  margin-top: 5px;
  color: #69736f;
}

.upload-row {
  margin-top: 14px;
}

.finish-button {
  width: 100%;
  min-height: 58px;
  margin-top: 14px;
  font-size: 18px;
  font-weight: 800;
}

.muted {
  color: #909399;
}

@media (max-width: 1180px) {
  .workspace-shell {
    grid-template-columns: 1fr;
  }

  .task-list {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .reading-workspace {
    padding: 10px;
  }

  .workspace-hero,
  .task-banner,
  .demo-strip,
  .voice-info {
    align-items: stretch;
    flex-direction: column;
  }

  .hero-status {
    min-width: 0;
    width: 100%;
  }

  .workspace-hero h1 {
    font-size: 28px;
  }

  .task-list,
  .mode-panel,
  .answer-grid,
  .finish-summary {
    grid-template-columns: 1fr;
  }

  .demo-strip audio {
    width: 100%;
  }

  .rate-control {
    grid-template-columns: 34px minmax(110px, 1fr) 70px;
  }

  .sentence-line {
    font-size: 17px;
  }
}
</style>

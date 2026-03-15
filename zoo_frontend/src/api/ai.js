const BASE = '/api'

/**
 * 解析 SSE 流：按行解析，去掉 "data:" 前缀，只把实际内容交给 onMessage；遇到 [DONE] 或流结束则调用 onDone
 */
function parseSSEChunk(buffer, onMessage, onDone) {
  let buf = buffer.buf
  const lines = buf.split(/\r?\n/)
  buffer.buf = lines.pop() ?? '' // 最后一段可能不完整，留到下次
  for (const line of lines) {
    const trimmed = line.trim()
    if (!trimmed) continue
    if (!trimmed.startsWith('data:')) continue
    const payload = trimmed.slice(5).replace(/^\s+/, '') // 去掉 "data:" 及可选空格
    if (payload === '[DONE]') {
      onDone?.()
      return true
    }
    if (payload) onMessage(payload)
  }
  return false
}

/**
 * 调用 AI 动物科普 SSE 流式接口，解析 SSE 格式后通过 onMessage 回调逐段接收纯文本；流结束或收到 [DONE] 时调用 onDone
 * @param {string} animalName 动物名称
 * @param {(chunk: string) => void} onMessage 每收到一段解析后的文本时调用
 * @param {() => void} [onDone] 流结束或收到 [DONE] 时调用
 * @returns {() => void} 返回取消函数，用于中止请求
 */
export function streamAnimalScience(animalName, onMessage, onDone) {
  const token = localStorage.getItem('token')
  const url = `${BASE}/ai/animal?animal=${encodeURIComponent(animalName)}`
  const controller = new AbortController()
  const buffer = { buf: '' }
  let finished = false
  function finish() {
    if (finished) return
    finished = true
    onDone?.()
  }
  fetch(url, {
    method: 'GET',
    headers: token ? { Authorization: `Bearer ${token}` } : {},
    signal: controller.signal,
  })
    .then((res) => {
      if (!res.ok) throw new Error(res.statusText)
      const reader = res.body.getReader()
      const decoder = new TextDecoder()
      function read() {
        return reader.read().then(({ done, value }) => {
          if (finished) return
          if (done) {
            if (buffer.buf.trim()) {
              const trimmed = buffer.buf.trim()
              if (trimmed.startsWith('data:')) {
                const payload = trimmed.slice(5).replace(/^\s+/, '')
                if (payload !== '[DONE]' && payload) onMessage(payload)
              }
            }
            finish()
            return
          }
          const text = decoder.decode(value, { stream: true })
          if (text) {
            buffer.buf += text
            if (parseSSEChunk(buffer, onMessage, finish)) return
          }
          return read()
        })
      }
      return read()
    })
    .catch((e) => {
      if (e.name !== 'AbortError') finish()
    })
  return () => {
    controller.abort()
    finish()
  }
}

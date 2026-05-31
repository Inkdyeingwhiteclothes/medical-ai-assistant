const THINK_TAG_PATTERN = /<\/?think\b[^>]*>/gi

function isOpenThinkTag(tag) {
  return /^<think\b[^>]*>$/i.test(tag)
}

function isCloseThinkTag(tag) {
  return /^<\/think\s*>$/i.test(tag)
}

function splitThinkContent(text, initialInThink = false) {
  const reasoningParts = []
  const contentParts = []
  let cursor = 0
  let inThink = initialInThink

  for (const match of text.matchAll(THINK_TAG_PATTERN)) {
    const tag = match[0]
    const index = match.index ?? 0
    const segment = text.slice(cursor, index)

    if (segment) {
      if (inThink) {
        reasoningParts.push(segment)
      } else {
        contentParts.push(segment)
      }
    }

    if (isOpenThinkTag(tag)) {
      inThink = true
    } else if (isCloseThinkTag(tag)) {
      inThink = false
    }

    cursor = index + tag.length
  }

  const trailing = text.slice(cursor)
  if (trailing) {
    if (inThink) {
      reasoningParts.push(trailing)
    } else {
      contentParts.push(trailing)
    }
  }

  return {
    reasoning: reasoningParts.join(''),
    content: contentParts.join(''),
    inThink,
  }
}

function splitSafeStreamText(text) {
  const lastOpen = text.lastIndexOf('<')
  const lastClose = text.lastIndexOf('>')

  if (lastOpen > lastClose) {
    return {
      safeText: text.slice(0, lastOpen),
      pending: text.slice(lastOpen),
    }
  }

  return {
    safeText: text,
    pending: '',
  }
}

export function parseThinkTaggedText(text) {
  if (!text) {
    return {
      reasoning: '',
      content: '',
    }
  }

  const parsed = splitThinkContent(text)
  return {
    reasoning: parsed.reasoning,
    content: parsed.content,
  }
}

export function createThinkStreamParser() {
  let pending = ''
  let inThink = false

  return {
    consume(chunk) {
      const combined = `${pending}${chunk || ''}`
      if (!combined) {
        return { reasoning: '', content: '' }
      }

      const { safeText, pending: nextPending } = splitSafeStreamText(combined)
      pending = nextPending

      if (!safeText) {
        return { reasoning: '', content: '' }
      }

      const parsed = splitThinkContent(safeText, inThink)
      inThink = parsed.inThink

      return {
        reasoning: parsed.reasoning,
        content: parsed.content,
      }
    },
    flush() {
      if (!pending) {
        return { reasoning: '', content: '' }
      }

      const parsed = splitThinkContent(pending, inThink)
      pending = ''
      inThink = parsed.inThink

      return {
        reasoning: parsed.reasoning,
        content: parsed.content,
      }
    },
  }
}

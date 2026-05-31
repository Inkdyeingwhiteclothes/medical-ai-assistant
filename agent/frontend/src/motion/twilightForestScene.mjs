export function createTwilightForestScene(canvas) {
  if (!canvas) {
    throw new Error('createTwilightForestScene requires a canvas element')
  }

  let ctx = null
  let width = 0
  let height = 0
  let dpr = 1
  let frameId = 0
  let resizeObserver = null
  let startTime = null
  let reducedMotion = false

  const forestLayers = [
    { baseY: 0.44, color: 'rgba(36, 67, 56, 0.2)', peak: 0.12, density: 15, width: 0.062, sway: 0.0016 },
    { baseY: 0.485, color: 'rgba(20, 49, 40, 0.3)', peak: 0.16, density: 21, width: 0.05, sway: 0.0022 },
    { baseY: 0.52, color: 'rgba(10, 28, 24, 0.42)', peak: 0.2, density: 28, width: 0.038, sway: 0.0028 }
  ]

  const shimmerSeeds = [
    { x: 0.45, y: 0.77, radius: 18, speed: 0.022, opacity: 0.06 },
    { x: 0.54, y: 0.81, radius: 22, speed: 0.018, opacity: 0.07 }
  ]

  const foregroundTrunks = [
    { x: 0.08, width: 0.02, lean: -0.022, top: -0.05, alpha: 0.9 },
    { x: 0.16, width: 0.013, lean: 0.014, top: -0.02, alpha: 0.78 },
    { x: 0.83, width: 0.015, lean: -0.012, top: -0.04, alpha: 0.8 },
    { x: 0.93, width: 0.026, lean: 0.012, top: -0.06, alpha: 0.94 }
  ]

  const resize = () => {
    const bounds = canvas.getBoundingClientRect()
    width = Math.max(1, bounds.width)
    height = Math.max(1, bounds.height)
    dpr = Math.min(window.devicePixelRatio || 1, 2)
    canvas.width = Math.round(width * dpr)
    canvas.height = Math.round(height * dpr)
    ctx = canvas.getContext('2d')
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0)
  }

  const drawSky = () => {
    const sky = ctx.createLinearGradient(0, 0, 0, height)
    sky.addColorStop(0, '#0e090d')
    sky.addColorStop(0.18, '#1c1218')
    sky.addColorStop(0.42, '#18211f')
    sky.addColorStop(0.72, '#173432')
    sky.addColorStop(1, '#224843')
    ctx.fillStyle = sky
    ctx.fillRect(0, 0, width, height)

    const vignette = ctx.createLinearGradient(0, 0, width, 0)
    vignette.addColorStop(0, 'rgba(1, 8, 7, 0.32)')
    vignette.addColorStop(0.12, 'rgba(5, 16, 14, 0.12)')
    vignette.addColorStop(0.24, 'rgba(0, 0, 0, 0)')
    vignette.addColorStop(0.76, 'rgba(0, 0, 0, 0)')
    vignette.addColorStop(0.88, 'rgba(5, 16, 14, 0.12)')
    vignette.addColorStop(1, 'rgba(1, 8, 7, 0.28)')
    ctx.fillStyle = vignette
    ctx.fillRect(0, 0, width, height)

    const ambientGlow = ctx.createRadialGradient(width * 0.52, height * 0.34, 0, width * 0.52, height * 0.34, width * 0.32)
    ambientGlow.addColorStop(0, 'rgba(232, 126, 74, 0.18)')
    ambientGlow.addColorStop(0.34, 'rgba(190, 98, 75, 0.09)')
    ambientGlow.addColorStop(0.68, 'rgba(92, 55, 66, 0.036)')
    ambientGlow.addColorStop(1, 'rgba(0, 0, 0, 0)')
    ctx.fillStyle = ambientGlow
    ctx.fillRect(0, 0, width, height)
  }

  const drawSunsetClouds = (t) => {
    const clouds = [
      { x: 0.34, y: 0.14, rx: 0.17, ry: 0.055, alpha: 0.19, drift: 0.0065, pulse: 0.018, speed: 0.09 },
      { x: 0.56, y: 0.18, rx: 0.22, ry: 0.07, alpha: 0.22, drift: 0.008, pulse: 0.022, speed: 0.075 },
      { x: 0.73, y: 0.13, rx: 0.16, ry: 0.05, alpha: 0.16, drift: 0.007, pulse: 0.016, speed: 0.085 },
      { x: 0.49, y: 0.27, rx: 0.18, ry: 0.05, alpha: 0.13, drift: 0.0055, pulse: 0.014, speed: 0.065 }
    ]

    ctx.save()
    ctx.globalCompositeOperation = 'screen'

    clouds.forEach((cloud, index) => {
      const shift = reducedMotion ? 0 : Math.sin(t * cloud.speed + index * 0.8) * width * cloud.drift
      const lift = reducedMotion ? 0 : Math.cos(t * (cloud.speed * 0.7) + index) * height * 0.004
      const scale = reducedMotion ? 1 : 1 + Math.sin(t * (cloud.speed * 0.9) + index * 1.4) * cloud.pulse
      const alphaBoost = reducedMotion ? 1 : 0.92 + ((Math.sin(t * (cloud.speed * 1.1) + index * 0.6) + 1) * 0.5) * 0.16
      const cx = width * cloud.x + shift
      const cy = height * cloud.y + lift
      const rx = width * cloud.rx * scale
      const ry = height * cloud.ry * (0.96 + (scale - 1) * 0.65)
      const cloudGlow = ctx.createRadialGradient(cx, cy, 0, cx, cy, rx)
      cloudGlow.addColorStop(0, `rgba(255, 174, 108, ${cloud.alpha * alphaBoost})`)
      cloudGlow.addColorStop(0.32, `rgba(242, 118, 76, ${cloud.alpha * 0.72 * alphaBoost})`)
      cloudGlow.addColorStop(0.68, `rgba(123, 62, 74, ${cloud.alpha * 0.22 * alphaBoost})`)
      cloudGlow.addColorStop(1, 'rgba(0, 0, 0, 0)')

      ctx.fillStyle = cloudGlow
      ctx.beginPath()
      ctx.ellipse(cx, cy, rx, ry, -0.1, 0, Math.PI * 2)
      ctx.fill()
    })

    const emberBand = ctx.createLinearGradient(0, height * 0.08, 0, height * 0.34)
    emberBand.addColorStop(0, 'rgba(255, 149, 94, 0)')
    emberBand.addColorStop(0.42, 'rgba(233, 110, 72, 0.16)')
    emberBand.addColorStop(1, 'rgba(0, 0, 0, 0)')
    ctx.fillStyle = emberBand
    ctx.fillRect(0, 0, width, height * 0.42)

    ctx.restore()
  }

  const drawTwilightCore = (t) => {
    const glowX = width * 0.54
    const glowY = height * 0.35
    const pulse = reducedMotion ? 0 : Math.sin(t * 0.2) * 0.5

    const sunRadius = width * 0.048
    const sunY = glowY + pulse * 0.15
    const horizonY = height * 0.536
    const sunDisc = ctx.createRadialGradient(glowX, sunY, 0, glowX, sunY, sunRadius)
    sunDisc.addColorStop(0, 'rgba(255, 226, 168, 1)')
    sunDisc.addColorStop(0.44, 'rgba(255, 182, 94, 0.98)')
    sunDisc.addColorStop(0.78, 'rgba(237, 123, 57, 0.94)')
    sunDisc.addColorStop(0.94, 'rgba(186, 83, 55, 0.84)')
    sunDisc.addColorStop(1, 'rgba(154, 63, 57, 0.18)')

    const sunHalo = ctx.createRadialGradient(glowX, sunY, sunRadius * 0.92, glowX, sunY, sunRadius * 1.95)
    sunHalo.addColorStop(0, 'rgba(255, 188, 106, 0.36)')
    sunHalo.addColorStop(0.28, 'rgba(245, 142, 76, 0.24)')
    sunHalo.addColorStop(0.58, 'rgba(182, 92, 68, 0.1)')
    sunHalo.addColorStop(1, 'rgba(0, 0, 0, 0)')
    ctx.save()
    ctx.beginPath()
    ctx.rect(0, 0, width, horizonY)
    ctx.clip()
    ctx.fillStyle = sunHalo
    ctx.beginPath()
    ctx.arc(glowX, sunY, sunRadius * 1.95, 0, Math.PI * 2)
    ctx.fill()
    ctx.fillStyle = sunDisc
    ctx.beginPath()
    ctx.arc(glowX, sunY, sunRadius, 0, Math.PI * 2)
    ctx.fill()
    ctx.restore()

    ctx.save()
    ctx.globalAlpha = 0.2
    ctx.strokeStyle = 'rgba(120, 56, 64, 0.5)'
    ctx.lineWidth = Math.max(1, width * 0.001)
    ctx.beginPath()
    ctx.rect(0, 0, width, horizonY)
    ctx.clip()
    ctx.beginPath()
    ctx.arc(glowX, sunY, sunRadius * 1.03, 0, Math.PI * 2)
    ctx.stroke()
    ctx.restore()

    ctx.save()
    ctx.globalCompositeOperation = 'screen'
    const nearHorizonGlow = ctx.createRadialGradient(glowX, height * 0.57, 0, glowX, height * 0.57, width * 0.05)
    nearHorizonGlow.addColorStop(0, 'rgba(236, 132, 73, 0.16)')
    nearHorizonGlow.addColorStop(0.45, 'rgba(126, 74, 72, 0.06)')
    nearHorizonGlow.addColorStop(1, 'rgba(0, 0, 0, 0)')
    ctx.fillStyle = nearHorizonGlow
    ctx.fillRect(0, 0, width, height)
    ctx.restore()
  }

  const drawMist = (t) => {
    ctx.save()
    ctx.globalCompositeOperation = 'screen'
    for (let index = 0; index < 4; index += 1) {
      const x = width * (0.24 + index * 0.15) + (reducedMotion ? 0 : Math.sin(t * 0.08 + index * 0.6) * width * 0.01)
      const y = height * (0.56 + index * 0.03)
      const mist = ctx.createRadialGradient(x, y, 0, x, y, width * 0.16)
      mist.addColorStop(0, 'rgba(240, 146, 82, 0.07)')
      mist.addColorStop(1, 'rgba(0, 0, 0, 0)')
      ctx.fillStyle = mist
      ctx.fillRect(0, 0, width, height)
    }
    ctx.restore()
  }

  const drawForestLayer = (layer, layerIndex, t) => {
    const baseY = height * layer.baseY
    const step = width / layer.density
    ctx.fillStyle = layer.color

    for (let index = 0; index <= layer.density; index += 1) {
      const drift = reducedMotion ? 0 : Math.sin(t * 0.22 + index * 0.6 + layerIndex) * width * layer.sway
      const x = index * step + drift
      const treeWidth = width * (layer.width + (index % 4) * 0.004)
      const peakY = baseY - height * (layer.peak + (index % 5) * 0.012)

      ctx.beginPath()
      ctx.moveTo(x - treeWidth * 0.5, baseY)
      ctx.quadraticCurveTo(x - treeWidth * 0.2, peakY + height * 0.08, x, peakY)
      ctx.quadraticCurveTo(x + treeWidth * 0.22, peakY + height * 0.08, x + treeWidth * 0.5, baseY)
      ctx.closePath()
      ctx.fill()

      ctx.fillRect(x - 1.5, baseY - height * 0.045, 3, height * 0.055)
    }
  }

  const drawForest = (t) => {
    forestLayers.forEach((layer, index) => drawForestLayer(layer, index, t))

    const canopyGlow = ctx.createLinearGradient(0, height * 0.34, 0, height * 0.57)
    canopyGlow.addColorStop(0, 'rgba(255, 172, 104, 0)')
    canopyGlow.addColorStop(0.36, 'rgba(224, 138, 86, 0.12)')
    canopyGlow.addColorStop(0.7, 'rgba(164, 103, 82, 0.08)')
    canopyGlow.addColorStop(1, 'rgba(0, 0, 0, 0)')
    ctx.save()
    ctx.globalCompositeOperation = 'screen'
    ctx.fillStyle = canopyGlow
    ctx.fillRect(0, height * 0.31, width, height * 0.3)
    ctx.restore()

    ctx.save()
    ctx.globalCompositeOperation = 'screen'
    for (let index = 0; index < 10; index += 1) {
      const x = width * (0.12 + index * 0.084)
      const y = height * (0.42 + (index % 3) * 0.018)
      const highlight = ctx.createRadialGradient(x, y, 0, x, y, width * 0.06)
      highlight.addColorStop(0, 'rgba(255, 182, 112, 0.12)')
      highlight.addColorStop(0.42, 'rgba(214, 132, 88, 0.05)')
      highlight.addColorStop(1, 'rgba(0, 0, 0, 0)')
      ctx.fillStyle = highlight
      ctx.beginPath()
      ctx.ellipse(x, y, width * 0.05, height * 0.11, 0, 0, Math.PI * 2)
      ctx.fill()
    }
    ctx.restore()

    ctx.fillStyle = 'rgba(155, 182, 171, 0.14)'
    ctx.fillRect(0, height * 0.537, width, 1.5)
  }

  const drawForegroundTrunks = () => {
    ctx.save()
    foregroundTrunks.forEach((trunk) => {
      const x = width * trunk.x
      const topX = x + width * trunk.lean
      const trunkWidth = width * trunk.width
      const trunkGradient = ctx.createLinearGradient(x, 0, x + trunkWidth, 0)
      trunkGradient.addColorStop(0, `rgba(8, 6, 6, ${trunk.alpha})`)
      trunkGradient.addColorStop(0.5, `rgba(28, 14, 10, ${trunk.alpha * 0.92})`)
      trunkGradient.addColorStop(1, `rgba(72, 31, 18, ${trunk.alpha * 0.78})`)
      ctx.fillStyle = trunkGradient
      ctx.beginPath()
      ctx.moveTo(x, height)
      ctx.lineTo(x + trunkWidth, height)
      ctx.lineTo(topX + trunkWidth * 0.72, height * trunk.top)
      ctx.lineTo(topX - trunkWidth * 0.28, height * trunk.top)
      ctx.closePath()
      ctx.fill()
    })
    ctx.restore()
  }

  const drawTransition = (t) => {
    const top = height * 0.525
    const bottom = height * 0.64

    const wetland = ctx.createLinearGradient(0, top, 0, bottom)
    wetland.addColorStop(0, 'rgba(72, 98, 80, 0.62)')
    wetland.addColorStop(0.34, 'rgba(42, 68, 58, 0.5)')
    wetland.addColorStop(1, 'rgba(14, 28, 25, 0)')
    ctx.fillStyle = wetland
    ctx.fillRect(0, top, width, bottom - top)

    ctx.save()
    ctx.globalAlpha = 0.34
    ctx.strokeStyle = 'rgba(121, 150, 140, 0.18)'
    ctx.lineWidth = 1.8
    ctx.beginPath()
    for (let x = 0; x <= width; x += 10) {
      const bend = reducedMotion ? 0 : Math.sin(x * 0.014 + t * 0.22) * 2.6
      const y = top + 9 + bend
      if (x === 0) ctx.moveTo(x, y)
      else ctx.lineTo(x, y)
    }
    ctx.stroke()
    ctx.restore()
  }

  const drawWater = (t) => {
    const waterTop = height * 0.56
    const water = ctx.createLinearGradient(0, waterTop, 0, height)
    water.addColorStop(0, 'rgba(38, 67, 58, 0.92)')
    water.addColorStop(0.24, 'rgba(30, 78, 75, 0.95)')
    water.addColorStop(0.58, 'rgba(34, 102, 101, 0.98)')
    water.addColorStop(1, 'rgba(24, 68, 77, 1)')
    ctx.fillStyle = water
    ctx.fillRect(0, waterTop, width, height - waterTop)

    const reflection = ctx.createRadialGradient(width * 0.52, waterTop + height * 0.08, 0, width * 0.52, waterTop + height * 0.08, width * 0.16)
    reflection.addColorStop(0, 'rgba(230, 153, 108, 0.16)')
    reflection.addColorStop(0.34, 'rgba(175, 112, 108, 0.08)')
    reflection.addColorStop(1, 'rgba(0, 0, 0, 0)')
    ctx.fillStyle = reflection
    ctx.beginPath()
    ctx.ellipse(width * 0.52, waterTop + height * 0.13, width * 0.11, height * 0.22, 0, 0, Math.PI * 2)
    ctx.fill()

    const sheen = ctx.createLinearGradient(0, waterTop, 0, height)
    sheen.addColorStop(0, 'rgba(255, 219, 182, 0.12)')
    sheen.addColorStop(0.22, 'rgba(255, 198, 164, 0.06)')
    sheen.addColorStop(0.58, 'rgba(187, 130, 118, 0.03)')
    sheen.addColorStop(1, 'rgba(255, 255, 255, 0)')
    ctx.fillStyle = sheen
    ctx.fillRect(0, waterTop, width, height - waterTop)

    ctx.save()
    ctx.globalCompositeOperation = 'screen'
    ctx.globalAlpha = 0.34
    for (let row = 0; row < 12; row += 1) {
      const y = waterTop + 12 + row * 20
      const bandWidth = width * (0.036 + row * 0.0046)
      const bandShift = reducedMotion ? 0 : Math.sin(t * 0.82 + row * 0.9) * 9
      const band = ctx.createLinearGradient(width * 0.52, y, width * 0.52, y + 10)
      band.addColorStop(0, 'rgba(0,0,0,0)')
      band.addColorStop(0.5, 'rgba(255,210,172,0.56)')
      band.addColorStop(1, 'rgba(0,0,0,0)')
      ctx.fillStyle = band
      ctx.beginPath()
      ctx.moveTo(width * 0.52 + bandShift, y)
      ctx.lineTo(width * 0.52 + bandShift + bandWidth, y + 4)
      ctx.lineTo(width * 0.52 + bandShift + bandWidth * 0.68, y + 10)
      ctx.lineTo(width * 0.52 + bandShift - bandWidth * 0.68, y + 10)
      ctx.lineTo(width * 0.52 + bandShift - bandWidth, y + 4)
      ctx.closePath()
      ctx.fill()
    }
    ctx.restore()

    ctx.save()
    ctx.globalAlpha = 0.16
    for (let row = 0; row < 15; row += 1) {
      const y = waterTop + 10 + row * 17
      const rippleBand = ctx.createLinearGradient(0, y, width, y + 8)
      rippleBand.addColorStop(0, 'rgba(0,0,0,0)')
      rippleBand.addColorStop(0.18, 'rgba(255,215,186,0.26)')
      rippleBand.addColorStop(0.5, 'rgba(173,124,125,0.08)')
      rippleBand.addColorStop(0.82, 'rgba(255,215,186,0.22)')
      rippleBand.addColorStop(1, 'rgba(0,0,0,0)')
      ctx.strokeStyle = rippleBand
      ctx.lineWidth = 1.5
      ctx.beginPath()
      for (let x = 0; x <= width; x += 8) {
        const sway = reducedMotion ? 0 : Math.sin(x * 0.021 + t * 0.78 + row * 0.95) * (1.6 + row * 0.09)
        if (x === 0) ctx.moveTo(x, y + sway)
        else ctx.lineTo(x, y + sway)
      }
      ctx.stroke()
    }
    ctx.restore()

    ctx.save()
    ctx.globalAlpha = 0.18
    ctx.fillStyle = 'rgba(255, 230, 202, 0.16)'
    ctx.beginPath()
    ctx.moveTo(0, waterTop + 2)
    for (let x = 0; x <= width; x += 10) {
      const ripple = reducedMotion ? 0 : Math.sin(x * 0.017 + t * 0.62) * 2.8
      ctx.lineTo(x, waterTop + ripple)
    }
    ctx.lineTo(width, waterTop + 20)
    ctx.lineTo(0, waterTop + 20)
    ctx.closePath()
    ctx.fill()
    ctx.restore()

    ctx.save()
    ctx.globalAlpha = 0.22
    ctx.strokeStyle = 'rgba(255, 225, 196, 0.4)'
    ctx.lineWidth = 1.1
    for (let row = 0; row < 13; row += 1) {
      const y = waterTop + 16 + row * 17
      ctx.beginPath()
      for (let x = 0; x <= width; x += 10) {
        const sway = reducedMotion ? 0 : Math.sin(x * 0.018 + t * 0.72 + row * 0.85) * (2 + row * 0.18)
        if (x === 0) ctx.moveTo(x, y + sway)
        else ctx.lineTo(x, y + sway)
      }
      ctx.stroke()
    }
    ctx.restore()

    shimmerSeeds.forEach((seed, index) => {
      const cycle = reducedMotion ? 0.42 : (t * seed.speed + index * 0.24) % 1
      const alpha = Math.max(0, (seed.opacity + 0.04) * (1 - cycle))
      const radius = seed.radius + cycle * width * 0.105
      const x = width * seed.x
      const y = height * seed.y

      ctx.strokeStyle = `rgba(255,226,198,${alpha})`
      ctx.lineWidth = 1.35
      ctx.beginPath()
      ctx.ellipse(x, y, radius * 1.9, radius * 0.42, 0, 0, Math.PI * 2)
      ctx.stroke()

      ctx.strokeStyle = `rgba(192,145,138,${alpha * 0.68})`
      ctx.beginPath()
      ctx.ellipse(x, y + 4, radius * 2.5, radius * 0.58, 0, 0, Math.PI * 2)
      ctx.stroke()
    })
  }

  const render = (timestamp) => {
    if (!ctx) return
    if (startTime === null) startTime = timestamp

    const t = (timestamp - startTime) / 1000

    ctx.clearRect(0, 0, width, height)
    drawSky()
    drawSunsetClouds(t)
    drawTwilightCore(t)
    drawMist(t)
    drawForest(t)
    drawTransition(t)
    drawWater(t)

    if (!reducedMotion) {
      frameId = window.requestAnimationFrame(render)
    }
  }

  const start = () => {
    reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
    resize()

    if (reducedMotion) render(0)
    else frameId = window.requestAnimationFrame(render)

    resizeObserver = new ResizeObserver(() => {
      resize()
      if (reducedMotion) render(0)
    })
    resizeObserver.observe(canvas)
  }

  const stop = () => {
    window.cancelAnimationFrame(frameId)
    resizeObserver?.disconnect()
  }

  return { start, stop }
}

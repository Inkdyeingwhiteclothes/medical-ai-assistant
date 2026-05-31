export function createHealingDawnScene(canvas) {
  if (!canvas) {
    throw new Error('createHealingDawnScene requires a canvas element')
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
    { baseY: 0.45, color: 'rgba(141, 173, 148, 0.16)', peak: 0.11, density: 18, width: 0.058, sway: 0.0036, speed: 0.44 },
    { baseY: 0.485, color: 'rgba(97, 131, 108, 0.22)', peak: 0.15, density: 25, width: 0.046, sway: 0.0048, speed: 0.56 },
    { baseY: 0.518, color: 'rgba(80, 112, 93, 0.3)', peak: 0.19, density: 27, width: 0.035, sway: 0.0062, speed: 0.7 }
  ]

  const reeds = Array.from({ length: 18 }, (_, index) => ({
    x: 0.05 + index * 0.055 + ((index % 3) - 1) * 0.012,
    height: 0.05 + (index % 5) * 0.008,
    side: index < 9 ? 'left' : 'right'
  }))

  const rippleSeeds = [
    { x: 0.28, y: 0.76, radius: 18, speed: 0.042, opacity: 0.1 },
    { x: 0.5, y: 0.8, radius: 22, speed: 0.031, opacity: 0.12 },
    { x: 0.72, y: 0.775, radius: 16, speed: 0.039, opacity: 0.09 }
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
    sky.addColorStop(0, '#b4aa95')
    sky.addColorStop(0.18, '#9d8f6b')
    sky.addColorStop(0.44, '#95a89c')
    sky.addColorStop(0.72, '#83a2a3')
    sky.addColorStop(1, '#6f94a0')
    ctx.fillStyle = sky
    ctx.fillRect(0, 0, width, height)

    const dawnBloom = ctx.createRadialGradient(width * 0.52, height * 0.2, 0, width * 0.52, height * 0.2, width * 0.075)
    dawnBloom.addColorStop(0, 'rgba(236, 214, 154, 0.2)')
    dawnBloom.addColorStop(0.16, 'rgba(232, 204, 144, 0.075)')
    dawnBloom.addColorStop(0.34, 'rgba(255, 255, 255, 0)')
    ctx.fillStyle = dawnBloom
    ctx.fillRect(0, 0, width, height)

  }

  const drawSun = (t) => {
    const sunX = width * 0.52
    const sunY = height * 0.2
    const pulse = reducedMotion ? 0 : Math.sin(t * 0.28) * 3

    const core = ctx.createRadialGradient(sunX, sunY, 0, sunX, sunY, width * 0.012)
    core.addColorStop(0, 'rgba(236, 214, 156, 0.18)')
    core.addColorStop(0.18, 'rgba(230, 206, 144, 0.065)')
    core.addColorStop(1, 'rgba(255, 255, 255, 0)')
    ctx.fillStyle = core
    ctx.fillRect(0, 0, width, height)

    const halo = ctx.createRadialGradient(sunX, sunY, width * 0.01, sunX, sunY, width * 0.036)
    halo.addColorStop(0, 'rgba(228, 204, 150, 0.08)')
    halo.addColorStop(0.18, 'rgba(228, 208, 158, 0.022)')
    halo.addColorStop(1, 'rgba(255, 255, 255, 0)')
    ctx.fillStyle = halo
    ctx.fillRect(0, 0, width, height)

    ctx.save()
    ctx.globalCompositeOperation = 'screen'
    for (let index = 0; index < 8; index += 1) {
      const spread = index - 4.5
      const topX = sunX + spread * width * 0.004 + (reducedMotion ? 0 : Math.sin(t * 0.24 + index) * width * 0.0015)
      const bottomX = topX + spread * width * 0.01
      const beamWidth = width * (0.0026 + Math.abs(spread) * 0.0005)
      const bottomY = height * 0.5
      const beam = ctx.createLinearGradient(topX, sunY, bottomX, bottomY)
      beam.addColorStop(0, 'rgba(230, 208, 164, 0.045)')
      beam.addColorStop(0.16, 'rgba(238, 228, 204, 0.014)')
      beam.addColorStop(1, 'rgba(255, 255, 255, 0)')
      ctx.fillStyle = beam
      ctx.beginPath()
      ctx.moveTo(topX, sunY + pulse)
      ctx.lineTo(topX + beamWidth, sunY + pulse)
      ctx.lineTo(bottomX + beamWidth * 0.55, bottomY)
      ctx.lineTo(bottomX, bottomY)
      ctx.closePath()
      ctx.fill()
    }
    ctx.restore()
  }

  const drawAtmosphere = (t) => {
    ctx.save()
    ctx.globalCompositeOperation = 'screen'

    const dawnMist = ctx.createRadialGradient(width * 0.52, height * 0.24, 0, width * 0.52, height * 0.34, width * 0.24)
    dawnMist.addColorStop(0, 'rgba(242, 218, 160, 0.13)')
    dawnMist.addColorStop(0.26, 'rgba(236, 206, 148, 0.08)')
    dawnMist.addColorStop(0.52, 'rgba(228, 214, 182, 0.035)')
    dawnMist.addColorStop(1, 'rgba(255, 255, 255, 0)')
    ctx.fillStyle = dawnMist
    ctx.fillRect(0, 0, width, height)

    for (let index = 0; index < 4; index += 1) {
      const x = width * (0.16 + index * 0.18) + (reducedMotion ? 0 : Math.sin(t * 0.09 + index * 0.7) * width * 0.02)
      const y = height * (0.42 + index * 0.022)
      const mist = ctx.createRadialGradient(x, y, 0, x, y, width * 0.12)
      mist.addColorStop(0, 'rgba(248, 234, 196, 0.11)')
      mist.addColorStop(0.38, 'rgba(236, 220, 188, 0.05)')
      mist.addColorStop(1, 'rgba(255, 255, 255, 0)')
      ctx.fillStyle = mist
      ctx.fillRect(0, 0, width, height)
    }
    ctx.restore()
  }

  const drawForestLayer = (layer, layerIndex, t) => {
    const baseY = height * layer.baseY
    const step = width / layer.density
    const layerOffset = step * (0.18 + layerIndex * 0.24)
    ctx.fillStyle = layer.color

    for (let index = 0; index <= layer.density; index += 1) {
      const leftBias = index < Math.ceil(layer.density * 0.35) ? step * ((index % 2 === 0 ? -0.18 : 0.14)) : 0
      const stagger = ((index % 3) - 1) * step * 0.12
      const drift = reducedMotion ? 0 : Math.sin(t * layer.speed + index * 0.7 + layerIndex) * width * layer.sway
      const x = index * step + layerOffset + leftBias + stagger + drift
      const treeWidth = width * (layer.width + (index % 4) * 0.004)
      const peakY = baseY - height * (layer.peak + (index % 5) * 0.012)

      ctx.beginPath()
      ctx.moveTo(x - treeWidth * 0.5, baseY)
      ctx.quadraticCurveTo(x - treeWidth * 0.2, peakY + height * 0.08, x, peakY)
      ctx.quadraticCurveTo(x + treeWidth * 0.22, peakY + height * 0.08, x + treeWidth * 0.5, baseY)
      ctx.closePath()
      ctx.fill()

      ctx.fillRect(x - 1.5, baseY - height * 0.04, 3, height * 0.05)
    }
  }

  const drawForest = (t) => {
    forestLayers.forEach((layer, index) => drawForestLayer(layer, index, t))

    const treeLineY = height * 0.535
    ctx.fillStyle = 'rgba(235, 227, 192, 0.22)'
    ctx.fillRect(0, treeLineY, width, 1.5)
  }

  const drawTransition = (t) => {
    const top = height * 0.54
    const bottom = height * 0.605

    const wetland = ctx.createLinearGradient(0, top, 0, bottom)
    wetland.addColorStop(0, 'rgba(214, 228, 206, 0.38)')
    wetland.addColorStop(0.3, 'rgba(190, 214, 192, 0.22)')
    wetland.addColorStop(0.72, 'rgba(171, 198, 188, 0.08)')
    wetland.addColorStop(1, 'rgba(213, 232, 223, 0)')
    ctx.fillStyle = wetland
    ctx.fillRect(0, top, width, bottom - top)

    ctx.save()
    ctx.globalAlpha = 0.24
    ctx.fillStyle = 'rgba(96, 125, 108, 0.4)'
    ctx.beginPath()
    ctx.moveTo(0, top + 8)
    for (let x = 0; x <= width; x += 12) {
      const bend = reducedMotion ? 0 : Math.sin(x * 0.013 + t * 0.3) * 4
      const shore = reducedMotion ? 0 : Math.sin(x * 0.0048 + 0.8) * 6
      ctx.lineTo(x, top + 10 + bend + shore)
    }
    ctx.lineTo(width, bottom)
    ctx.lineTo(0, bottom)
    ctx.closePath()
    ctx.fill()
    ctx.restore()

    ctx.save()
    ctx.globalCompositeOperation = 'screen'
    for (let index = 0; index < 3; index += 1) {
      const x = width * (0.2 + index * 0.18) + (reducedMotion ? 0 : Math.sin(t * 0.14 + index) * width * 0.016)
      const y = height * (0.585 + index * 0.014)
      const fog = ctx.createRadialGradient(x, y, 0, x, y, width * 0.08)
      fog.addColorStop(0, 'rgba(255, 255, 255, 0.045)')
      fog.addColorStop(1, 'rgba(255, 255, 255, 0)')
      ctx.fillStyle = fog
      ctx.fillRect(0, top, width, bottom - top + height * 0.01)
    }
    ctx.restore()

    ctx.save()
    ctx.globalAlpha = 0.18
    ctx.strokeStyle = 'rgba(243, 239, 211, 0.32)'
    ctx.lineWidth = 1.4
    ctx.beginPath()
    for (let x = 0; x <= width; x += 8) {
      const bend = reducedMotion ? 0 : Math.sin(x * 0.015 + t * 0.34) * 3.2
      const shore = reducedMotion ? 0 : Math.sin(x * 0.006 + 0.8) * 5.2
      const y = top + 9 + bend + shore
      if (x === 0) {
        ctx.moveTo(x, y)
      } else {
        ctx.lineTo(x, y)
      }
    }
    ctx.stroke()
    ctx.restore()
  }

  const drawReflection = (waterTop) => {
    const reflection = ctx.createRadialGradient(width * 0.52, waterTop + height * 0.12, 0, width * 0.52, waterTop + height * 0.12, width * 0.11)
    reflection.addColorStop(0, 'rgba(255, 248, 216, 0.16)')
    reflection.addColorStop(0.3, 'rgba(255, 250, 232, 0.08)')
    reflection.addColorStop(0.62, 'rgba(255, 255, 255, 0.025)')
    reflection.addColorStop(1, 'rgba(255, 255, 255, 0)')
    ctx.fillStyle = reflection
    ctx.beginPath()
    ctx.ellipse(width * 0.52, waterTop + height * 0.15, width * 0.075, height * 0.14, 0, 0, Math.PI * 2)
    ctx.fill()
  }

  const drawWater = (t) => {
    const waterTop = height * 0.56
    const water = ctx.createLinearGradient(0, waterTop, 0, height)
    water.addColorStop(0, 'rgba(228, 239, 229, 0.7)')
    water.addColorStop(0.14, 'rgba(202, 226, 216, 0.8)')
    water.addColorStop(0.38, 'rgba(160, 206, 210, 0.92)')
    water.addColorStop(0.72, 'rgba(103, 160, 175, 0.98)')
    water.addColorStop(1, 'rgba(76, 128, 145, 1)')
    ctx.fillStyle = water
    ctx.fillRect(0, waterTop, width, height - waterTop)

    const sheen = ctx.createLinearGradient(0, waterTop, 0, height)
    sheen.addColorStop(0, 'rgba(255, 255, 255, 0.08)')
    sheen.addColorStop(0.22, 'rgba(255, 255, 255, 0.035)')
    sheen.addColorStop(0.58, 'rgba(215, 243, 238, 0.018)')
    sheen.addColorStop(1, 'rgba(255, 255, 255, 0)')
    ctx.fillStyle = sheen
    ctx.fillRect(0, waterTop, width, height - waterTop)

    drawReflection(waterTop)

    ctx.save()
    ctx.globalCompositeOperation = 'screen'
    ctx.globalAlpha = 0.42
    for (let row = 0; row < 12; row += 1) {
      const y = waterTop + 12 + row * 20
      const bandWidth = width * (0.036 + row * 0.0046)
      const bandShift = reducedMotion ? 0 : Math.sin(t * 0.82 + row * 0.9) * 9
      const band = ctx.createLinearGradient(width * 0.52, y, width * 0.52, y + 10)
      band.addColorStop(0, 'rgba(255,255,255,0)')
      band.addColorStop(0.5, 'rgba(246,232,188,0.7)')
      band.addColorStop(1, 'rgba(255,255,255,0)')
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
    ctx.globalAlpha = 0.15
    for (let row = 0; row < 15; row += 1) {
      const y = waterTop + 10 + row * 17
      const rippleBand = ctx.createLinearGradient(0, y, width, y + 8)
      rippleBand.addColorStop(0, 'rgba(255,255,255,0)')
      rippleBand.addColorStop(0.18, 'rgba(255,255,255,0.34)')
      rippleBand.addColorStop(0.5, 'rgba(218,243,240,0.1)')
      rippleBand.addColorStop(0.82, 'rgba(255,255,255,0.28)')
      rippleBand.addColorStop(1, 'rgba(255,255,255,0)')
      ctx.strokeStyle = rippleBand
      ctx.lineWidth = 1.5
      ctx.beginPath()
      for (let x = 0; x <= width; x += 8) {
        const sway = reducedMotion ? 0 : Math.sin(x * 0.021 + t * 0.78 + row * 0.95) * (1.6 + row * 0.09)
        if (x === 0) {
          ctx.moveTo(x, y + sway)
        } else {
          ctx.lineTo(x, y + sway)
        }
      }
      ctx.stroke()
    }
    ctx.restore()

    ctx.save()
    ctx.globalAlpha = 0.2
    ctx.fillStyle = 'rgba(255, 255, 255, 0.1)'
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
    ctx.globalAlpha = 0.28
    ctx.strokeStyle = 'rgba(255, 255, 255, 0.62)'
    ctx.lineWidth = 1.2
    for (let row = 0; row < 13; row += 1) {
      const y = waterTop + 16 + row * 17
      ctx.beginPath()
      for (let x = 0; x <= width; x += 10) {
        const sway = reducedMotion ? 0 : Math.sin(x * 0.018 + t * 0.72 + row * 0.85) * (2 + row * 0.18)
        if (x === 0) {
          ctx.moveTo(x, y + sway)
        } else {
          ctx.lineTo(x, y + sway)
        }
      }
      ctx.stroke()
    }
    ctx.restore()

    rippleSeeds.forEach((seed, index) => {
      const cycle = reducedMotion ? 0.42 : (t * seed.speed + index * 0.24) % 1
      const alpha = Math.max(0, (seed.opacity + 0.05) * (1 - cycle))
      const radius = seed.radius + cycle * width * 0.105
      const x = width * seed.x
      const y = height * seed.y

      ctx.strokeStyle = `rgba(255,255,255,${alpha})`
      ctx.lineWidth = 1.5
      ctx.beginPath()
      ctx.ellipse(x, y, radius * 1.9, radius * 0.42, 0, 0, Math.PI * 2)
      ctx.stroke()

      ctx.strokeStyle = `rgba(219,244,240,${alpha * 0.78})`
      ctx.beginPath()
      ctx.ellipse(x, y + 4, radius * 2.5, radius * 0.58, 0, 0, Math.PI * 2)
      ctx.stroke()
    })
  }

  const drawReeds = (t) => {
    ctx.save()
    reeds.forEach((reed, index) => {
      const sideMultiplier = reed.side === 'left' ? 1 : -1
      const x = width * reed.x
      const rootY = height * 0.93
      const bend = reducedMotion ? 0 : Math.sin(t * 0.5 + index * 0.7) * 8 * sideMultiplier
      const tipX = x + bend
      const tipY = rootY - height * reed.height
      const midX = x + bend * 0.45 + sideMultiplier * 4
      const midY = rootY - height * reed.height * 0.48

      const blade = ctx.createLinearGradient(x, rootY, tipX, tipY)
      blade.addColorStop(0, 'rgba(104, 137, 112, 0.24)')
      blade.addColorStop(1, 'rgba(144, 177, 151, 0.06)')
      ctx.strokeStyle = blade
      ctx.lineWidth = 1.2
      ctx.beginPath()
      ctx.moveTo(x, rootY)
      ctx.quadraticCurveTo(midX, midY, tipX, tipY)
      ctx.stroke()
    })
    ctx.restore()
  }

  const render = (timestamp) => {
    if (!ctx) return
    if (startTime === null) startTime = timestamp

    const t = (timestamp - startTime) / 1000

    ctx.clearRect(0, 0, width, height)
    drawSky()
    drawSun(t)
    drawAtmosphere(t)
    drawForest(t)
    drawTransition(t)
    drawWater(t)
    drawReeds(t)

    if (!reducedMotion) {
      frameId = window.requestAnimationFrame(render)
    }
  }

  const start = () => {
    reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
    resize()

    if (reducedMotion) {
      render(0)
    } else {
      frameId = window.requestAnimationFrame(render)
    }

    resizeObserver = new ResizeObserver(() => {
      resize()
      if (reducedMotion) {
        render(0)
      }
    })
    resizeObserver.observe(canvas)
  }

  const stop = () => {
    window.cancelAnimationFrame(frameId)
    resizeObserver?.disconnect()
  }

  return { start, stop }
}

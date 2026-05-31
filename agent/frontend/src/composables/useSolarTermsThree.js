import * as THREE from 'three'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js'
import gsap from 'gsap'


export function useSolarTermsThree({ containerRef, terms, getSeason, onHover, onSelect }) {
  let scene = null
  let camera = null
  let renderer = null
  let controls = null
  let animationId = null
  let raycaster = null
  let mouse = null
  let globe = null
  let globeGeometry = null
  let globeMaterial = null
  let globeTexture = null
  let markerGeometry = null
  let termMeshes = []
  let markerGroup = null
  let starfieldGroup = null
  let starfieldLayers = []
  const seasonParticles = {
    spring: null,
    summer: null,
    autumn: null,
    winter: null
  }
  const termParticleMap = new Map()

  let hoveredTermId = null
  let selectedTermId = null

  const updateTermVisualStates = () => {
    if (!termMeshes.length) return
    termMeshes.forEach((mesh) => {
      const termId = mesh.userData.termId
      const isHovered = termId === hoveredTermId
      const isSelected = termId === selectedTermId
      let scale = 1
      if (isSelected) {
        scale = 1.5
      } else if (isHovered) {
        scale = 1.3
      }
      mesh.scale.set(scale, scale, scale)
      const material = mesh.material
      if (material && 'emissiveIntensity' in material) {
        material.emissiveIntensity = isSelected ? 0.7 : isHovered ? 0.4 : 0
      }
    })
  }

  const setHoveredTerm = (id) => {
    if (hoveredTermId === id) return
    hoveredTermId = id
    if (typeof onHover === 'function') onHover(id)
    updateTermVisualStates()
  }

  const setSelectedTerm = (id) => {
    if (selectedTermId === id) return
    selectedTermId = id
    if (typeof onSelect === 'function') onSelect(id)
    updateTermVisualStates()
  }

  const selectTerm = (id) => {
    setSelectedTerm(id)
  }

  const setControlsEnabled = (enabled) => {
    if (!controls) return
    controls.enabled = !!enabled
  }

  const focusTerm = (id, options = {}) => {
    if (!id) return
    if (!globe || !camera) return

    const duration = typeof options.duration === 'number' ? options.duration : 1.4

    const marker = termMeshes.find((m) => m?.userData?.termId === id)
    if (!marker) {
      selectTerm(id)
      return
    }

    // marker.position 是 globe 局部坐标系下的方向（在球面外一点）
    const markerLocalDir = marker.position.clone().normalize()
    const markerWorldDir = markerLocalDir.clone().applyQuaternion(globe.quaternion).normalize()
    const targetDir = camera.position.clone().normalize()

    // 计算把当前 marker 朝向旋到 camera 方向的增量旋转
    const delta = new THREE.Quaternion().setFromUnitVectors(markerWorldDir, targetDir)
    const targetQuat = delta.multiply(globe.quaternion.clone()).normalize()

    selectTerm(id)

    const tweenObj = {
      x: globe.quaternion.x,
      y: globe.quaternion.y,
      z: globe.quaternion.z,
      w: globe.quaternion.w
    }

    gsap.killTweensOf(tweenObj)
    gsap.to(tweenObj, {
      x: targetQuat.x,
      y: targetQuat.y,
      z: targetQuat.z,
      w: targetQuat.w,
      duration,
      ease: 'power2.inOut',
      onUpdate: () => {
        globe.quaternion.set(tweenObj.x, tweenObj.y, tweenObj.z, tweenObj.w).normalize()
      },
      onComplete: () => {
        globe.quaternion.copy(targetQuat)
      }
    })
  }

  const createTermParticleEffect = (term, marker) => {
    if (!marker) return

    const season = term.season

    let count = 40
    if (season === 'spring') count = 45
    else if (season === 'summer') count = 32
    else if (season === 'autumn') count = 36
    else if (season === 'winter') count = 40

    const geometry = new THREE.BufferGeometry()
    const positions = new Float32Array(count * 3)
    const velocities = new Float32Array(count)

    for (let i = 0; i < count; i++) {
      const i3 = i * 3

      if (season === 'spring') {
        const radius = 0.6
        const angle = Math.random() * Math.PI * 2
        positions[i3] = Math.cos(angle) * radius * (0.3 + Math.random() * 0.7)
        positions[i3 + 2] = Math.sin(angle) * radius * (0.3 + Math.random() * 0.7)
        positions[i3 + 1] = 0.6 + Math.random() * 1.2
        velocities[i] = 0.015 + Math.random() * 0.01
      } else if (season === 'summer') {
        const radius = 0.6 + Math.random() * 0.4
        const theta = Math.random() * Math.PI * 2
        const phi = Math.acos(2 * Math.random() - 1)
        positions[i3] = radius * Math.sin(phi) * Math.cos(theta)
        positions[i3 + 1] = Math.random() < 0.3 ? 0.8 + Math.random() * 0.8 : 0.2 * Math.cos(phi)
        positions[i3 + 2] = radius * Math.sin(phi) * Math.sin(theta)
        velocities[i] = 0.01 + Math.random() * 0.01
      } else if (season === 'autumn') {
        const radius = 0.8 + Math.random() * 0.5
        const angle = Math.random() * Math.PI * 2
        positions[i3] = Math.cos(angle) * radius
        positions[i3 + 2] = Math.sin(angle) * radius
        positions[i3 + 1] = 0.8 + Math.random() * 1.4
        velocities[i] = 0.012 + Math.random() * 0.012
      } else if (season === 'winter') {
        const radius = 0.5 + Math.random() * 0.4
        const angle = Math.random() * Math.PI * 2
        positions[i3] = Math.cos(angle) * radius
        positions[i3 + 2] = Math.sin(angle) * radius
        positions[i3 + 1] = 0.8 + Math.random() * 1.2
        velocities[i] = 0.008 + Math.random() * 0.008
      } else {
        const r = 0.4 + Math.random() * 0.8
        const theta = Math.random() * Math.PI * 2
        const phi = Math.acos(2 * Math.random() - 1)
        positions[i3] = r * Math.sin(phi) * Math.cos(theta)
        positions[i3 + 1] = r * Math.cos(phi)
        positions[i3 + 2] = r * Math.sin(phi) * Math.sin(theta)
        velocities[i] = 0.01 + Math.random() * 0.02
      }
    }

    geometry.setAttribute('position', new THREE.BufferAttribute(positions, 3))
    geometry.userData.velocities = velocities

    const materialConfigBySeason = {
      spring: { color: 0xa9d4ff, size: 0.06, opacity: 0.85 },
      summer: { color: 0xfff3c4, size: 0.12, opacity: 0.9 },
      autumn: { color: 0xffc37a, size: 0.14, opacity: 0.9 },
      winter: { color: 0xffffff, size: 0.1, opacity: 0.95 }
    }

    const config = materialConfigBySeason[season] || { color: 0xffffff, size: 0.1, opacity: 0.85 }

    const material = new THREE.PointsMaterial({
      color: config.color,
      size: config.size,
      transparent: true,
      opacity: config.opacity,
      depthWrite: false
    })

    const points = new THREE.Points(geometry, material)
    marker.add(points)

    termParticleMap.set(term.id, { points, season })
  }

  const createSolarTermMarkers = (radius, parent) => {
    if (!scene || !parent) return

    const markerRadius = 0.35
    if (!markerGeometry) {
      markerGeometry = new THREE.SphereGeometry(markerRadius, 16, 16)
    }
    const seasonColorMap = {
      spring: 0xfff4c3,
      summer: 0xffc2a1,
      autumn: 0xffe4a3,
      winter: 0xd0f0ff
    }

    terms.forEach((term, index) => {
      const angle = (index / terms.length) * Math.PI * 2
      const bandIndex = index % 4
      const bandOffset = (bandIndex - 1.5) * 0.4

      const r = radius
      const x = r * Math.cos(angle)
      const z = r * Math.sin(angle)
      const y = r * bandOffset * 0.5

      const material = new THREE.MeshStandardMaterial({
        color: seasonColorMap[term.season] || 0xffffff,
        roughness: 0.25,
        metalness: 0.35,
        emissive: 0xffffff,
        emissiveIntensity: 0
      })

      const marker = new THREE.Mesh(markerGeometry, material)
      marker.position.set(x, y, z)
      marker.lookAt(0, 0, 0)
      marker.userData.termId = term.id

      createTermParticleEffect(term, marker)

      termMeshes.push(marker)
      parent.add(marker)
    })
  }

  const createSeasonParticles = () => {
    if (!scene) return

    const createPoints = (count, color) => {
      const geometry = new THREE.BufferGeometry()
      const positions = new Float32Array(count * 3)
      const velocities = new Float32Array(count)

      for (let i = 0; i < count; i++) {
        const i3 = i * 3
        positions[i3] = (Math.random() - 0.5) * 40
        positions[i3 + 1] = (Math.random() - 0.5) * 30
        positions[i3 + 2] = (Math.random() - 0.5) * 40
        velocities[i] = 0.02 + Math.random() * 0.03
      }

      geometry.setAttribute('position', new THREE.BufferAttribute(positions, 3))
      geometry.userData.velocities = velocities

      const material = new THREE.PointsMaterial({
        color,
        size: 0.25,
        transparent: true,
        opacity: 0.85,
        depthWrite: false
      })

      return new THREE.Points(geometry, material)
    }

    seasonParticles.spring = createPoints(220, 0xffc1e3)
    seasonParticles.summer = createPoints(160, 0xfff1c1)
    seasonParticles.autumn = createPoints(200, 0xffe0a3)
    seasonParticles.winter = createPoints(260, 0xffffff)

    Object.keys(seasonParticles).forEach((key) => {
      const points = seasonParticles[key]
      if (points) {
        points.visible = false
        scene.add(points)
      }
    })
  }

  const updateSeasonParticles = () => {
    if (!scene || !seasonParticles.spring) return
    const current = typeof getSeason === 'function' ? getSeason() : 'spring'

    Object.keys(seasonParticles).forEach((seasonKey) => {
      const points = seasonParticles[seasonKey]
      if (!points) return

      const geometry = points.geometry
      const positions = geometry.attributes.position
      const velocities = geometry.userData.velocities

      points.visible = seasonKey === current
      if (!points.visible) return

      if (seasonKey === 'summer') {
        points.rotation.y += 0.002
        return
      }

      for (let i = 0; i < velocities.length; i++) {
        const i3 = i * 3
        if (seasonKey === 'spring') {
          positions.array[i3 + 1] += velocities[i]
          if (positions.array[i3 + 1] > 20) {
            positions.array[i3 + 1] = -10 - Math.random() * 10
          }
        } else if (seasonKey === 'autumn') {
          positions.array[i3 + 1] -= velocities[i]
          positions.array[i3] += Math.sin(i + performance.now() * 0.0005) * 0.01
          if (positions.array[i3 + 1] < -20) {
            positions.array[i3 + 1] = 15 + Math.random() * 10
          }
        } else if (seasonKey === 'winter') {
          positions.array[i3 + 1] -= velocities[i] * 0.6
          if (positions.array[i3 + 1] < -22) {
            positions.array[i3 + 1] = 18 + Math.random() * 10
          }
        }
      }

      positions.needsUpdate = true
    })
  }

  const updateTermParticles = () => {
    if (!termParticleMap || termParticleMap.size === 0) return
    const time = performance.now() * 0.001

    termParticleMap.forEach((entry) => {
      const { points, season } = entry
      if (!points || !points.geometry) return

      const geometry = points.geometry
      const positions = geometry.attributes.position
      const velocities = geometry.userData.velocities

      if (!positions) return
      if (!velocities) return

      const len = velocities.length
      for (let i = 0; i < len; i++) {
        const i3 = i * 3

        if (season === 'spring') {
          positions.array[i3 + 1] -= velocities[i]
          positions.array[i3] += (Math.random() - 0.5) * 0.001
          positions.array[i3 + 2] += (Math.random() - 0.5) * 0.001

          if (positions.array[i3 + 1] < -0.2) {
            const radius = 0.6
            const angle = Math.random() * Math.PI * 2
            positions.array[i3] = Math.cos(angle) * radius * (0.3 + Math.random() * 0.7)
            positions.array[i3 + 2] = Math.sin(angle) * radius * (0.3 + Math.random() * 0.7)
            positions.array[i3 + 1] = 0.6 + Math.random() * 1.2
          }
        } else if (season === 'summer') {
          const isRainDrop = i % 6 === 0
          if (isRainDrop) {
            positions.array[i3 + 1] -= velocities[i] * 1.1
            if (positions.array[i3 + 1] < -0.1) {
              positions.array[i3 + 1] = 0.8 + Math.random() * 0.8
            }
          } else {
            positions.array[i3 + 1] += Math.sin(time * 1.5 + i) * 0.0008
          }
        } else if (season === 'autumn') {
          positions.array[i3 + 1] -= velocities[i]
          positions.array[i3] += Math.sin(time * 2 + i * 0.3) * 0.01

          if (positions.array[i3 + 1] < -0.3) {
            const radius = 0.8 + Math.random() * 0.5
            const angle = Math.random() * Math.PI * 2
            positions.array[i3] = Math.cos(angle) * radius
            positions.array[i3 + 2] = Math.sin(angle) * radius
            positions.array[i3 + 1] = 0.8 + Math.random() * 1.4
          }
        } else if (season === 'winter') {
          positions.array[i3 + 1] -= velocities[i]
          positions.array[i3] += Math.sin(time * 1.8 + i) * 0.004
          positions.array[i3 + 2] += Math.cos(time * 1.2 + i) * 0.004

          if (positions.array[i3 + 1] < -0.3) {
            const radius = 0.5 + Math.random() * 0.4
            const angle = Math.random() * Math.PI * 2
            positions.array[i3] = Math.cos(angle) * radius
            positions.array[i3 + 2] = Math.sin(angle) * radius
            positions.array[i3 + 1] = 0.8 + Math.random() * 1.2
          }
        }
      }

      positions.needsUpdate = true

      if (season === 'summer' && points.material && 'opacity' in points.material) {
        const baseOpacity = 0.85
        const amp = 0.1
        points.material.opacity = baseOpacity + amp * Math.sin(time * 1.5)
      }
    })
  }

  const createStarfield = () => {
    const group = new THREE.Group()
    const layers = []

    const createStarLayer = ({
      count,
      radiusMin,
      radiusMax,
      size,
      opacity,
      twinkleAmp,
      twinkleSpeed,
      hueShift = 0
    }) => {
      const geometry = new THREE.BufferGeometry()
      const positions = new Float32Array(count * 3)
      const colors = new Float32Array(count * 3)

      const c = new THREE.Color()
      for (let i = 0; i < count; i++) {
        const i3 = i * 3

        const u = Math.random()
        const v = Math.random()
        const theta = 2 * Math.PI * u
        const phi = Math.acos(2 * v - 1)
        const r = radiusMin + Math.random() * (radiusMax - radiusMin)

        positions[i3] = r * Math.sin(phi) * Math.cos(theta)
        positions[i3 + 1] = r * Math.cos(phi)
        positions[i3 + 2] = r * Math.sin(phi) * Math.sin(theta)

        const t = Math.random()
        if (t < 0.82) c.setHex(0xffffff)
        else if (t < 0.94) c.setHSL(0.58 + hueShift, 0.35, 0.8) // 微蓝
        else c.setHSL(0.76 + hueShift, 0.4, 0.82) // 微紫

        colors[i3] = c.r
        colors[i3 + 1] = c.g
        colors[i3 + 2] = c.b
      }

      geometry.setAttribute('position', new THREE.BufferAttribute(positions, 3))
      geometry.setAttribute('color', new THREE.BufferAttribute(colors, 3))

      const material = new THREE.PointsMaterial({
        size,
        transparent: true,
        opacity,
        depthWrite: false,
        blending: THREE.AdditiveBlending,
        vertexColors: true,
        sizeAttenuation: true
      })

      const points = new THREE.Points(geometry, material)
      points.frustumCulled = false
      group.add(points)

      layers.push({
        points,
        material,
        baseOpacity: opacity,
        twinkleAmp,
        twinkleSpeed,
        twinkleOffset: Math.random() * Math.PI * 2
      })
    }

    createStarLayer({
      count: 2200,
      radiusMin: 120,
      radiusMax: 200,
      size: 0.55,
      opacity: 0.75,
      twinkleAmp: 0.06,
      twinkleSpeed: 0.45
    })

    createStarLayer({
      count: 900,
      radiusMin: 80,
      radiusMax: 140,
      size: 0.9,
      opacity: 0.55,
      twinkleAmp: 0.08,
      twinkleSpeed: 0.65,
      hueShift: -0.02
    })

    createStarLayer({
      count: 180,
      radiusMin: 60,
      radiusMax: 110,
      size: 1.6,
      opacity: 0.35,
      twinkleAmp: 0.1,
      twinkleSpeed: 0.9,
      hueShift: 0.02
    })

    return { group, layers }
  }

  const start = () => {
    const container = containerRef?.value
    if (!container) return

    const { clientWidth, clientHeight } = container

    scene = new THREE.Scene()
    camera = new THREE.PerspectiveCamera(45, clientWidth / clientHeight, 0.1, 1000)
    camera.position.set(0, 0, 30)

    renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true })
    renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))
    renderer.setSize(clientWidth, clientHeight)
    renderer.setClearColor(new THREE.Color(0x05060d), 1)
    container.appendChild(renderer.domElement)

    const starfield = createStarfield()
    starfieldGroup = starfield.group
    starfieldLayers = starfield.layers
    scene.add(starfieldGroup)

    const ambientLight = new THREE.AmbientLight(0xffffff, 0.7)
    scene.add(ambientLight)

    const directionalLight = new THREE.DirectionalLight(0xffffff, 1)
    directionalLight.position.set(10, 20, 10)
    scene.add(directionalLight)

    globeGeometry = new THREE.SphereGeometry(10, 64, 64)
    globeMaterial = new THREE.MeshStandardMaterial({
      roughness: 0.5,
      metalness: 0.1
    })

    const textureLoader = new THREE.TextureLoader()

    // 从 Vite 的 public 目录加载静态纹理
    // 请将图片放到：agent/frontend/public/earth/earth_day_4096.jpg
    const earthTexture = textureLoader.load('/earth/earth_day_4096.jpg')
    globeMaterial.map = earthTexture
    globeMaterial.needsUpdate = true

    globe = new THREE.Mesh(globeGeometry, globeMaterial)
    scene.add(globe)

    markerGroup = new THREE.Group()
    globe.add(markerGroup)

    controls = new OrbitControls(camera, renderer.domElement)
    controls.enableDamping = true
    controls.enablePan = false
    controls.minDistance = 14
    controls.maxDistance = 40

    createSolarTermMarkers(10.5, markerGroup)

    raycaster = new THREE.Raycaster()
    mouse = new THREE.Vector2()

    const handlePointer = (event, isClick) => {
      if (!renderer || !camera || !termMeshes.length) return
      const rect = renderer.domElement.getBoundingClientRect()
      const x = ((event.clientX - rect.left) / rect.width) * 2 - 1
      const y = -((event.clientY - rect.top) / rect.height) * 2 + 1
      mouse.set(x, y)

      raycaster.setFromCamera(mouse, camera)
      const intersects = raycaster.intersectObjects(termMeshes, false)

      if (!intersects.length) {
        if (!isClick) setHoveredTerm(null)
        return
      }

      const hit = intersects[0]
      const termId = hit.object.userData.termId

      if (!isClick) setHoveredTerm(termId)
      else setSelectedTerm(termId)
    }

    const onMouseMove = (event) => handlePointer(event, false)
    const onClick = (event) => handlePointer(event, true)
    container.addEventListener('mousemove', onMouseMove)
    container.addEventListener('click', onClick)

    createSeasonParticles()

    const onResize = () => {
      if (!container || !renderer || !camera) return
      const w = container.clientWidth
      const h = container.clientHeight
      camera.aspect = w / h
      camera.updateProjectionMatrix()
      renderer.setSize(w, h)
    }
    window.addEventListener('resize', onResize)

    const animate = () => {
      animationId = requestAnimationFrame(animate)
      const time = performance.now() * 0.001
      if (globe) globe.rotation.y += 0.002
      if (starfieldGroup) {
        starfieldGroup.rotation.y += 0.00025
        starfieldGroup.rotation.x = 0.06 + Math.sin(time * 0.05) * 0.01
        if (starfieldLayers && starfieldLayers.length) {
          starfieldLayers.forEach((layer) => {
            const { material, baseOpacity, twinkleAmp, twinkleSpeed, twinkleOffset } = layer
            if (!material) return
            material.opacity =
              baseOpacity + twinkleAmp * (0.5 + 0.5 * Math.sin(time * twinkleSpeed + twinkleOffset))
          })
        }
      }
      controls.update()
      updateSeasonParticles()
      updateTermParticles()
      renderer.render(scene, camera)
    }

    animate()

    const dispose = () => {
      window.removeEventListener('resize', onResize)
      container.removeEventListener('mousemove', onMouseMove)
      container.removeEventListener('click', onClick)

      if (animationId) {
        cancelAnimationFrame(animationId)
        animationId = null
      }
      if (controls) {
        controls.dispose()
        controls = null
      }
      if (renderer) {
        renderer.dispose()
        if (renderer.domElement && renderer.domElement.parentNode) {
          renderer.domElement.parentNode.removeChild(renderer.domElement)
        }
        renderer = null
      }

      termMeshes.forEach((mesh) => {
        if (mesh.material) mesh.material.dispose()
        if (scene) {
          if (mesh.parent) mesh.parent.remove(mesh)
          else scene.remove(mesh)
        }
      })
      termMeshes = []

      if (termParticleMap && termParticleMap.size > 0) {
        termParticleMap.forEach((entry) => {
          const { points } = entry
          if (!points) return
          if (points.geometry) points.geometry.dispose()
          if (points.material) points.material.dispose()
          if (points.parent) points.parent.remove(points)
          else if (scene) scene.remove(points)
        })
        termParticleMap.clear()
      }

      markerGroup = null

      Object.keys(seasonParticles).forEach((key) => {
        const points = seasonParticles[key]
        if (!points) return
        if (points.geometry) points.geometry.dispose()
        if (points.material) points.material.dispose()
        if (scene) scene.remove(points)
        seasonParticles[key] = null
      })

      if (starfieldGroup) {
        if (scene) scene.remove(starfieldGroup)
        if (starfieldLayers && starfieldLayers.length) {
          starfieldLayers.forEach((layer) => {
            const points = layer?.points
            const material = layer?.material
            if (points?.geometry) points.geometry.dispose()
            if (material) material.dispose()
          })
        }
        starfieldGroup = null
        starfieldLayers = []
      }

      if (markerGeometry) {
        markerGeometry.dispose()
        markerGeometry = null
      }

      if (globe) {
        if (scene) scene.remove(globe)
        globe = null
      }
      if (globeGeometry) {
        globeGeometry.dispose()
        globeGeometry = null
      }
      if (globeMaterial) {
        if (globeMaterial.map) {
          globeMaterial.map.dispose()
          globeMaterial.map = null
        }
        globeMaterial.dispose()
        globeMaterial = null
      }
      if (globeTexture) {
        globeTexture.dispose()
        globeTexture = null
      }

      scene = null
      camera = null
      raycaster = null
      mouse = null
      hoveredTermId = null
      selectedTermId = null
    }

    return dispose
  }

  let disposeFn = null

  const dispose = () => {
    if (typeof disposeFn === 'function') {
      disposeFn()
      disposeFn = null
    }
  }

  const startOnce = () => {
    if (disposeFn) return
    disposeFn = start() || null
  }

  return {
    start: startOnce,
    dispose,
    selectTerm,
    focusTerm,
    setControlsEnabled
  }
}


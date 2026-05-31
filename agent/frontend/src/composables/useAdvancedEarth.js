import { ref, onBeforeUnmount } from 'vue'
import * as THREE from 'three'
import { OrbitControls } from 'three/addons/controls/OrbitControls.js'
import earthVertexShader from '../shaders/earth/vertex.glsl?raw'
import earthFragmentShader from '../shaders/earth/fragment.glsl?raw'
import atmosphereVertexShader from '../shaders/atmosphere/vertex.glsl?raw'
import atmosphereFragmentShader from '../shaders/atmosphere/fragment.glsl?raw'
import sunGlowVertexShader from '../shaders/sun/vertex.glsl?raw'
import sunGlowFragmentShader from '../shaders/sun/fragment.glsl?raw'

/**
 * 高级地球 3D 可视化 Composable
 * 基于 38 文件夹的 Three.js 实现
 */
export function useAdvancedEarth({ containerRef, terms = [], onHover, onSelect }) {
  const scene = ref(null)
  const camera = ref(null)
  const renderer = ref(null)
  const controls = ref(null)
  const earth = ref(null)
  const atmosphere = ref(null)
  const sunGlow = ref(null)
  
  const textureLoader = new THREE.TextureLoader()
  const raycaster = new THREE.Raycaster()
  const mouse = new THREE.Vector2()
  
  let animationId = null
  let termMarkers = []
  let hoveredMarker = null
  let selectedMarker = null

  // 太阳参数
  const sunSpherical = new THREE.Spherical(1, Math.PI * 0.5, 0.5)
  const sunDirection = new THREE.Vector3()

  // 地球参数
  const earthParams = {
    atmosphereDayColor: '#00aaff',
    atmosphereTwilightColor: '#ff6600',
    sunGlowColor: '#ffdd88',
    sunGlowIntensity: 1.0,
    sunGlowScale: 1.5
  }

  /**
   * 初始化场景
   */
  function initScene() {
    scene.value = new THREE.Scene()
  }

  /**
   * 初始化相机
   */
  function initCamera(container) {
    const width = container.clientWidth
    const height = container.clientHeight
    
    camera.value = new THREE.PerspectiveCamera(25, width / height, 0.1, 100)
    camera.value.position.set(12, 5, 4)
    scene.value.add(camera.value)
  }

  /**
   * 初始化渲染器
   */
  function initRenderer(container) {
    const canvas = container.querySelector('canvas') || document.createElement('canvas')
    if (!container.querySelector('canvas')) {
      container.appendChild(canvas)
    }

    renderer.value = new THREE.WebGLRenderer({
      canvas,
      antialias: true,
      alpha: true
    })
    
    renderer.value.setSize(container.clientWidth, container.clientHeight)
    renderer.value.setPixelRatio(Math.min(window.devicePixelRatio, 2))
    renderer.value.setClearColor('#000011')
  }

  /**
   * 初始化控制器
   */
  function initControls(container) {
    const canvas = container.querySelector('canvas')
    controls.value = new OrbitControls(camera.value, canvas)
    controls.value.enableDamping = true
    controls.value.dampingFactor = 0.05
    controls.value.minDistance = 3
    controls.value.maxDistance = 20
  }

  /**
   * 加载地球
   */
  function loadEarth() {
    // 加载纹理
    const earthDayTexture = textureLoader.load('/earth/day.jpg')
    earthDayTexture.colorSpace = THREE.SRGBColorSpace
    earthDayTexture.anisotropy = 8

    const earthNightTexture = textureLoader.load('/earth/night.jpg')
    earthNightTexture.colorSpace = THREE.SRGBColorSpace
    earthNightTexture.anisotropy = 8

    const earthSpecularCloudsTexture = textureLoader.load('/earth/specularClouds.jpg')
    earthSpecularCloudsTexture.anisotropy = 8

    // 创建地球
    const earthGeometry = new THREE.SphereGeometry(2, 64, 64)
    const earthMaterial = new THREE.ShaderMaterial({
      vertexShader: earthVertexShader,
      fragmentShader: earthFragmentShader,
      uniforms: {
        uDayTexture: new THREE.Uniform(earthDayTexture),
        uNightTexture: new THREE.Uniform(earthNightTexture),
        uSpecularCloudsTexture: new THREE.Uniform(earthSpecularCloudsTexture),
        uSunDirection: new THREE.Uniform(new THREE.Vector3(0.0, 0.0, 1.0)),
        uAtmosphereDayColor: new THREE.Uniform(new THREE.Color(earthParams.atmosphereDayColor)),
        uAtmosphereTwilightColor: new THREE.Uniform(new THREE.Color(earthParams.atmosphereTwilightColor))
      }
    })

    earth.value = new THREE.Mesh(earthGeometry, earthMaterial)
    scene.value.add(earth.value)

    // 创建大气层
    const atmosphereMaterial = new THREE.ShaderMaterial({
      vertexShader: atmosphereVertexShader,
      fragmentShader: atmosphereFragmentShader,
      side: THREE.BackSide,
      transparent: true,
      uniforms: {
        uSunDirection: new THREE.Uniform(new THREE.Vector3(0.0, 0.0, 1.0)),
        uAtmosphereDayColor: new THREE.Uniform(new THREE.Color(earthParams.atmosphereDayColor)),
        uAtmosphereTwilightColor: new THREE.Uniform(new THREE.Color(earthParams.atmosphereTwilightColor))
      }
    })

    atmosphere.value = new THREE.Mesh(earthGeometry, atmosphereMaterial)
    atmosphere.value.scale.set(1.04, 1.04, 1.04)
    scene.value.add(atmosphere.value)
  }

  /**
   * 加载太阳光晕
   */
  function loadSunGlow() {
    const lensflare0Texture = textureLoader.load('/lenses/lensflare0.png')
    lensflare0Texture.colorSpace = THREE.SRGBColorSpace

    const sunGlowGeometry = new THREE.PlaneGeometry(1, 1)
    const sunGlowMaterial = new THREE.ShaderMaterial({
      vertexShader: sunGlowVertexShader,
      fragmentShader: sunGlowFragmentShader,
      uniforms: {
        uLensflareTexture: new THREE.Uniform(lensflare0Texture),
        uColor: new THREE.Uniform(new THREE.Color(earthParams.sunGlowColor)),
        uIntensity: new THREE.Uniform(earthParams.sunGlowIntensity)
      },
      transparent: true,
      depthWrite: false,
      blending: THREE.AdditiveBlending
    })

    sunGlow.value = new THREE.Mesh(sunGlowGeometry, sunGlowMaterial)
    sunGlow.value.scale.set(earthParams.sunGlowScale, earthParams.sunGlowScale, earthParams.sunGlowScale)
    scene.value.add(sunGlow.value)
  }

  /**
   * 更新太阳位置
   */
  function updateSun() {
    sunDirection.setFromSpherical(sunSpherical)
    
    // 更新太阳光晕位置
    if (sunGlow.value) {
      sunGlow.value.position.copy(sunDirection).multiplyScalar(5)
    }

    // 更新着色器
    if (earth.value) {
      earth.value.material.uniforms.uSunDirection.value.copy(sunDirection)
    }
    if (atmosphere.value) {
      atmosphere.value.material.uniforms.uSunDirection.value.copy(sunDirection)
    }
  }

  /**
   * 创建节气标记点
   */
  function createTermMarkers() {
    termMarkers = []
    
    terms.forEach((term, index) => {
      // 计算节气在地球上的位置（均匀分布在赤道附近）
      const angle = (index / terms.length) * Math.PI * 2
      const radius = 2.05 // 略高于地球表面
      
      const x = Math.cos(angle) * radius
      const z = Math.sin(angle) * radius
      const y = (Math.random() - 0.5) * 0.5 // 轻微的纬度变化

      // 创建标记点
      const markerGeometry = new THREE.SphereGeometry(0.05, 16, 16)
      const markerMaterial = new THREE.MeshBasicMaterial({
        color: getSeasonColor(term.season),
        transparent: true,
        opacity: 0.8
      })
      
      const marker = new THREE.Mesh(markerGeometry, markerMaterial)
      marker.position.set(x, y, z)
      marker.userData = { term, originalScale: 1 }
      
      scene.value.add(marker)
      termMarkers.push(marker)

      // 添加文字标签（可选）
      // 这里可以使用 THREE.Sprite 或 CSS2DRenderer 添加文字
    })
  }

  /**
   * 根据季节获取颜色
   */
  function getSeasonColor(season) {
    const colors = {
      spring: '#00ff88',
      summer: '#ff6600',
      autumn: '#ffaa00',
      winter: '#00aaff'
    }
    return colors[season] || '#ffffff'
  }

  /**
   * 处理鼠标移动
   */
  function onMouseMove(event) {
    const container = containerRef.value
    if (!container) return

    const rect = container.getBoundingClientRect()
    mouse.x = ((event.clientX - rect.left) / rect.width) * 2 - 1
    mouse.y = -((event.clientY - rect.top) / rect.height) * 2 + 1

    // 射线检测
    raycaster.setFromCamera(mouse, camera.value)
    const intersects = raycaster.intersectObjects(termMarkers)

    // 重置之前的悬停状态
    if (hoveredMarker && hoveredMarker !== selectedMarker) {
      hoveredMarker.scale.set(1, 1, 1)
      hoveredMarker.material.opacity = 0.8
    }

    if (intersects.length > 0) {
      hoveredMarker = intersects[0].object
      hoveredMarker.scale.set(1.5, 1.5, 1.5)
      hoveredMarker.material.opacity = 1.0
      
      if (onHover) {
        onHover(hoveredMarker.userData.term.id)
      }
      
      document.body.style.cursor = 'pointer'
    } else {
      hoveredMarker = null
      if (onHover) {
        onHover(null)
      }
      document.body.style.cursor = 'default'
    }
  }

  /**
   * 处理点击
   */
  function onClick(event) {
    const container = containerRef.value
    if (!container) return

    const rect = container.getBoundingClientRect()
    mouse.x = ((event.clientX - rect.left) / rect.width) * 2 - 1
    mouse.y = -((event.clientY - rect.top) / rect.height) * 2 + 1

    raycaster.setFromCamera(mouse, camera.value)
    const intersects = raycaster.intersectObjects(termMarkers)

    // 重置之前的选中状态
    if (selectedMarker) {
      selectedMarker.scale.set(1, 1, 1)
      selectedMarker.material.emissive = new THREE.Color(0x000000)
    }

    if (intersects.length > 0) {
      selectedMarker = intersects[0].object
      selectedMarker.scale.set(2, 2, 2)
      selectedMarker.material.emissive = new THREE.Color(0xffffff)
      
      if (onSelect) {
        onSelect(selectedMarker.userData.term.id)
      }
    }
  }

  /**
   * 处理窗口大小变化
   */
  function onResize() {
    const container = containerRef.value
    if (!container || !camera.value || !renderer.value) return

    const width = container.clientWidth
    const height = container.clientHeight

    camera.value.aspect = width / height
    camera.value.updateProjectionMatrix()

    renderer.value.setSize(width, height)
    renderer.value.setPixelRatio(Math.min(window.devicePixelRatio, 2))
  }

  /**
   * 动画循环
   */
  function animate() {
    animationId = requestAnimationFrame(animate)

    // 地球自转
    if (earth.value) {
      earth.value.rotation.y += 0.001
    }

    // 更新控制器
    if (controls.value) {
      controls.value.update()
    }

    // 渲染场景
    if (renderer.value && scene.value && camera.value) {
      renderer.value.render(scene.value, camera.value)
    }
  }

  /**
   * 启动
   */
  function start() {
    const container = containerRef.value
    if (!container) {
      console.error('Container not found')
      return
    }

    initScene()
    initCamera(container)
    initRenderer(container)
    initControls(container)
    loadEarth()
    loadSunGlow()
    updateSun()
    createTermMarkers()

    // 添加事件监听
    window.addEventListener('resize', onResize)
    container.addEventListener('mousemove', onMouseMove)
    container.addEventListener('click', onClick)

    // 开始动画
    animate()
  }

  /**
   * 清理资源
   */
  function dispose() {
    if (animationId) {
      cancelAnimationFrame(animationId)
    }

    window.removeEventListener('resize', onResize)
    
    const container = containerRef.value
    if (container) {
      container.removeEventListener('mousemove', onMouseMove)
      container.removeEventListener('click', onClick)
    }

    // 清理 Three.js 资源
    termMarkers.forEach(marker => {
      marker.geometry.dispose()
      marker.material.dispose()
      scene.value.remove(marker)
    })

    if (earth.value) {
      earth.value.geometry.dispose()
      earth.value.material.dispose()
    }

    if (atmosphere.value) {
      atmosphere.value.geometry.dispose()
      atmosphere.value.material.dispose()
    }

    if (sunGlow.value) {
      sunGlow.value.geometry.dispose()
      sunGlow.value.material.dispose()
    }

    if (renderer.value) {
      renderer.value.dispose()
    }

    document.body.style.cursor = 'default'
  }

  /**
   * 聚焦到指定节气
   */
  function focusTerm(termId, options = {}) {
    const marker = termMarkers.find(m => m.userData.term.id === termId)
    if (!marker || !camera.value || !controls.value) return

    const duration = options.duration || 1.0
    // 这里可以添加相机动画逻辑
    // 简单实现：直接设置控制器目标
    controls.value.target.copy(marker.position)
  }

  /**
   * 启用/禁用控制器
   */
  function setControlsEnabled(enabled) {
    if (controls.value) {
      controls.value.enabled = enabled
    }
  }

  onBeforeUnmount(() => {
    dispose()
  })

  return {
    start,
    dispose,
    focusTerm,
    setControlsEnabled
  }
}

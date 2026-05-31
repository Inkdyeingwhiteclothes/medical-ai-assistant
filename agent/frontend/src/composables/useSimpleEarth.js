import { onMounted, onBeforeUnmount } from 'vue'
import * as THREE from 'three'
import { OrbitControls } from 'three/addons/controls/OrbitControls.js'
import earthVertexShader from '../shaders/earth/vertex.glsl?raw'
import earthFragmentShader from '../shaders/earth/fragment.glsl?raw'
import atmosphereVertexShader from '../shaders/atmosphere/vertex.glsl?raw'
import atmosphereFragmentShader from '../shaders/atmosphere/fragment.glsl?raw'
import sunGlowVertexShader from '../shaders/sun/vertex.glsl?raw'
import sunGlowFragmentShader from '../shaders/sun/fragment.glsl?raw'

export function useSimpleEarth({ containerRef }) {
  let scene, camera, renderer, controls
  let earth, atmosphere, sunGlow, debugSun
  let earthMaterial, atmosphereMaterial, sunGlowMaterial
  let animationId = null

  const sunSpherical = new THREE.Spherical(1, Math.PI * 0.5, 0.5)
  const sunDirection = new THREE.Vector3()

  const textureLoader = new THREE.TextureLoader()

  const earthParams = {
    atmosphereDayColor: '#00aaff',
    atmosphereTwilightColor: '#ff6600'
  }

  const sunGlowParams = {
    color: '#ffdd88',
    intensity: 1.0,
    scale: 1.5
  }

  const updateSun = () => {
    sunDirection.setFromSpherical(sunSpherical)
    debugSun.position.copy(sunDirection).multiplyScalar(5)
    sunGlow.position.copy(sunDirection).multiplyScalar(5)
    earthMaterial.uniforms.uSunDirection.value.copy(sunDirection)
    atmosphereMaterial.uniforms.uSunDirection.value.copy(sunDirection)
  }

  const init = () => {
    if (!containerRef.value) return

    // Scene
    scene = new THREE.Scene()

    // Textures
    const earthDayTexture = textureLoader.load('/earth/day.jpg')
    earthDayTexture.colorSpace = THREE.SRGBColorSpace
    earthDayTexture.anisotropy = 8

    const earthNightTexture = textureLoader.load('/earth/night.jpg')
    earthNightTexture.colorSpace = THREE.SRGBColorSpace
    earthNightTexture.anisotropy = 8

    const earthSpecularCloudsTexture = textureLoader.load('/earth/specularClouds.jpg')
    earthSpecularCloudsTexture.anisotropy = 8

    const lensflare0Texture = textureLoader.load('/lenses/lensflare0.png')
    lensflare0Texture.colorSpace = THREE.SRGBColorSpace

    // Earth
    const earthGeometry = new THREE.SphereGeometry(2, 64, 64)
    earthMaterial = new THREE.ShaderMaterial({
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
    earth = new THREE.Mesh(earthGeometry, earthMaterial)
    scene.add(earth)

    // Atmosphere
    atmosphereMaterial = new THREE.ShaderMaterial({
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
    atmosphere = new THREE.Mesh(earthGeometry, atmosphereMaterial)
    atmosphere.scale.set(1.04, 1.04, 1.04)
    scene.add(atmosphere)

    // Debug Sun
    debugSun = new THREE.Mesh(
      new THREE.IcosahedronGeometry(0.1, 2),
      new THREE.MeshBasicMaterial()
    )
    scene.add(debugSun)

    // Sun Glow
    const sunGlowGeometry = new THREE.PlaneGeometry(1, 1)
    sunGlowMaterial = new THREE.ShaderMaterial({
      vertexShader: sunGlowVertexShader,
      fragmentShader: sunGlowFragmentShader,
      uniforms: {
        uLensflareTexture: new THREE.Uniform(lensflare0Texture),
        uColor: new THREE.Uniform(new THREE.Color(sunGlowParams.color)),
        uIntensity: new THREE.Uniform(sunGlowParams.intensity)
      },
      transparent: true,
      depthWrite: false,
      blending: THREE.AdditiveBlending
    })
    sunGlow = new THREE.Mesh(sunGlowGeometry, sunGlowMaterial)
    sunGlow.scale.set(sunGlowParams.scale, sunGlowParams.scale, sunGlowParams.scale)
    scene.add(sunGlow)

    updateSun()

    // Camera
    const width = containerRef.value.clientWidth
    const height = containerRef.value.clientHeight
    camera = new THREE.PerspectiveCamera(25, width / height, 0.1, 100)
    camera.position.set(12, 5, 4)
    scene.add(camera)

    // Renderer
    const canvas = document.createElement('canvas')
    canvas.className = 'webgl'
    containerRef.value.appendChild(canvas)

    renderer = new THREE.WebGLRenderer({
      canvas: canvas,
      antialias: true
    })
    renderer.setSize(width, height)
    renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))
    renderer.setClearColor('#000011')

    // Controls
    controls = new OrbitControls(camera, canvas)
    controls.enableDamping = true

    // Handle resize
    const handleResize = () => {
      if (!containerRef.value) return
      const width = containerRef.value.clientWidth
      const height = containerRef.value.clientHeight

      camera.aspect = width / height
      camera.updateProjectionMatrix()

      renderer.setSize(width, height)
      renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))
    }
    window.addEventListener('resize', handleResize)

    return () => {
      window.removeEventListener('resize', handleResize)
    }
  }

  const animate = () => {
    animationId = requestAnimationFrame(animate)

    const elapsedTime = performance.now() * 0.001
    earth.rotation.y = elapsedTime * 0.1

    controls.update()
    renderer.render(scene, camera)
  }

  const start = () => {
    const cleanup = init()
    animate()
    return cleanup
  }

  const dispose = () => {
    if (animationId) {
      cancelAnimationFrame(animationId)
      animationId = null
    }

    if (renderer) {
      renderer.dispose()
    }

    if (controls) {
      controls.dispose()
    }
  }

  return {
    start,
    dispose
  }
}

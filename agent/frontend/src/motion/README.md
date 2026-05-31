# `src/motion` 目录说明

## 目录用途

`src/motion` 用来存放前端中的**纯动画场景逻辑**。

这个目录里的文件不是 Vue 组件，也不负责页面结构，而是专门负责：

- 接收 `canvas` 元素
- 使用 `Canvas 2D API` 绘制动画场景
- 维护动画循环
- 处理尺寸变化
- 提供启动和停止控制

可以把它理解为“场景渲染层”或“动效实现层”。

---

## 当前文件说明

### `healingDawnScene.mjs`

作用：创建一个“晨曦治愈风格”的动态背景场景。

主要绘制内容包括：

- 天空渐变
- 日光和光晕
- 空气雾感
- 远景森林层
- 过渡湿地区域
- 水面反射和波纹
- 芦苇细节

对外暴露：

- `createHealingDawnScene(canvas)`
- 返回 `{ start, stop }`

---

### `twilightForestScene.mjs`

作用：创建一个“暮色森林风格”的动态背景场景。

主要绘制内容包括：

- 暮色天空渐变
- 晚霞云层
- 落日核心光效
- 薄雾
- 森林层次
- 前景树干
- 水面反光和波纹

对外暴露：

- `createTwilightForestScene(canvas)`
- 返回 `{ start, stop }`

---

## 设计方式

这两个文件都采用了类似的结构：

1. 校验传入的 `canvas`
2. 初始化绘图上下文 `ctx`
3. 维护宽高、像素比、动画帧 id 等状态
4. 定义多个独立的绘制函数
5. 在 `render()` 中按顺序逐帧绘制
6. 用 `requestAnimationFrame` 驱动动画
7. 用 `ResizeObserver` 响应尺寸变化
8. 对外提供 `start()` 和 `stop()`

这是一种比较典型的“渲染逻辑封装”方式。

---

## 为什么不直接写在 Vue 组件里

`src/motion` 目录存在的主要原因是职责拆分。

### 1. 组件层和动画层分离

Vue 组件负责：

- 模板结构
- DOM 挂载
- 生命周期管理

`motion` 目录负责：

- 场景绘制
- 动画运行
- 动效细节控制

这样可以避免 `.vue` 文件里同时堆积模板、样式和大量绘图代码。

### 2. 更容易维护

动画逻辑通常比较长，拆分后更方便修改单个场景，不会影响组件结构。

### 3. 更容易复用

如果以后别的页面也要复用同样的场景效果，可以直接调用这些函数，不需要复制组件内部代码。

### 4. 更容易做性能控制

像下面这些和动画性能相关的逻辑，集中写在 `motion` 里更合理：

- `requestAnimationFrame`
- `ResizeObserver`
- `devicePixelRatio`
- `prefers-reduced-motion`
- 停止动画与释放监听

---

## 和组件的关系

这个目录本身不直接渲染页面，它是被组件调用的。

当前调用关系如下：

- `src/components/HealingMorningScene.vue`
  - 引入 `createHealingDawnScene`
  - 在 `onMounted` 中创建并启动场景
  - 在 `onBeforeUnmount` 中停止场景

- `src/components/TwilightForestScene.vue`
  - 引入 `createTwilightForestScene`
  - 在 `onMounted` 中创建并启动场景
  - 在 `onBeforeUnmount` 中停止场景

也就是说：

- `components/` 是 Vue 外壳
- `motion/` 是动画内核

---

## 适合答辩时的表述

可以这样说明这个目录：

> `src/motion` 目录用于存放与 Vue 组件解耦的 Canvas 动画场景逻辑。组件只负责挂载 canvas 和生命周期管理，具体的逐帧绘制、尺寸适配、动画循环和停止控制都封装在这个目录中。这样做可以提升代码的可维护性、复用性和职责清晰度。

如果需要更简短一点，可以说：

> 这个目录主要负责复杂背景动画的实现，组件层只调用，不直接承担绘制细节。

---

## 一句话总结

`src/motion` 的作用是：**把复杂的 Canvas 动画场景从 Vue 组件中拆出来，作为独立的动效逻辑模块进行管理。**

<template>
  <div class="auth-page">
    <canvas ref="starCanvas" class="auth-star-canvas" aria-hidden="true"></canvas>
    <div class="auth-aurora auth-aurora-one" aria-hidden="true"></div>
    <div class="auth-aurora auth-aurora-two" aria-hidden="true"></div>
    <div class="auth-grid" aria-hidden="true"></div>

    <main class="auth-shell">
      <aside class="auth-aside">
        <router-link to="/" class="auth-brand">
          <span class="auth-brand-mark">TS</span>
          <span>
            <strong>技术汇 V1.0.0</strong>
            <small>TECH SHARE PLATFORM</small>
          </span>
        </router-link>

        <div class="auth-aside-content">
          <div class="auth-kicker"><span></span>EXPLORE · LEARN · CREATE</div>
          <h2>{{ asideTitle }}</h2>
          <p class="auth-aside-desc">{{ asideDescription }}</p>

          <div class="auth-features">
            <div v-for="feature in features" :key="feature.title" class="auth-feature">
              <span class="auth-feature-icon">
                <el-icon><component :is="feature.icon" /></el-icon>
              </span>
              <div>
                <strong>{{ feature.title }}</strong>
                <small>{{ feature.description }}</small>
              </div>
            </div>
          </div>
        </div>

        <div class="auth-aside-note">
          <span class="auth-status-dot"></span>
          <span>{{ note }}</span>
        </div>
      </aside>

      <section class="auth-panel">
        <div class="auth-card">
          <BackButton variant="dark" class="auth-back" />
          <router-link to="/" class="auth-brand auth-mobile-brand">
            <span class="auth-brand-mark">TS</span>
            <span><strong>技术汇 V1.0.0</strong></span>
          </router-link>

          <div class="auth-heading">
            <span class="auth-eyebrow">{{ eyebrow }}</span>
            <h1>{{ title }}</h1>
            <p>{{ subtitle }}</p>
          </div>

          <slot />
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import BackButton from './BackButton.vue'

defineProps({
  eyebrow: { type: String, required: true },
  title: { type: String, required: true },
  subtitle: { type: String, default: '' },
  asideTitle: { type: String, required: true },
  asideDescription: { type: String, default: '' },
  features: { type: Array, default: () => [] },
  note: { type: String, default: '' }
})

const starCanvas = ref(null)
let context = null
let width = 0
let height = 0
let frameId = 0
let stars = []
let nebulae = []
let meteors = []
let nextMeteorAt = 1400
let reducedMotion = false
const pointer = { x: 0, y: 0 }
const pointerTarget = { x: 0, y: 0 }

function createStars() {
  const count = Math.min(340, Math.max(130, Math.floor((width * height) / 6200)))
  stars = Array.from({ length: count }, () => ({
    x: Math.random() * width,
    y: Math.random() * height,
    radius: 0.25 + Math.pow(Math.random(), 2) * 1.8,
    speed: 0.01 + Math.random() * 0.065,
    drift: (Math.random() - 0.5) * 0.022,
    alpha: 0.26 + Math.random() * 0.68,
    phase: Math.random() * Math.PI * 2,
    twinkleSpeed: 0.001 + Math.random() * 0.0022,
    depth: 0.12 + Math.random() * 0.88,
    flare: Math.random() > 0.84,
    color: Math.random() > 0.76 ? '129, 212, 250' : Math.random() > 0.68 ? '196, 181, 253' : '226, 232, 240'
  }))

  const size = Math.max(width, height)
  nebulae = [
    { x: 0.16, y: 0.2, radius: size * 0.42, depth: 0.18, phase: 0, color: '37, 99, 235' },
    { x: 0.84, y: 0.72, radius: size * 0.48, depth: 0.28, phase: 2.1, color: '124, 58, 237' },
    { x: 0.56, y: 0.36, radius: size * 0.34, depth: 0.12, phase: 4.2, color: '14, 165, 233' }
  ]
}

function resizeCanvas() {
  if (!starCanvas.value || !context) return
  width = window.innerWidth
  height = window.innerHeight
  const ratio = Math.min(window.devicePixelRatio || 1, 2)
  starCanvas.value.width = Math.floor(width * ratio)
  starCanvas.value.height = Math.floor(height * ratio)
  context.setTransform(ratio, 0, 0, ratio, 0, 0)
  createStars()
}

function spawnMeteor(now) {
  const count = Math.random() > 0.7 ? 2 : 1
  for (let index = 0; index < count; index += 1) {
    meteors.push({
      x: width * (0.42 + Math.random() * 0.56) + index * 42,
      y: -30 - index * 28,
      vx: -(5.5 + Math.random() * 3.5),
      vy: 4.5 + Math.random() * 2.5,
      life: 0,
      maxLife: 70 + Math.random() * 45,
      tail: 16 + Math.random() * 9
    })
  }
  nextMeteorAt = now + 2200 + Math.random() * 3600
}

function drawNebulae(now) {
  context.save()
  context.globalCompositeOperation = 'screen'
  for (const cloud of nebulae) {
    const driftX = reducedMotion ? 0 : Math.sin(now * 0.00012 + cloud.phase) * 28
    const driftY = reducedMotion ? 0 : Math.cos(now * 0.0001 + cloud.phase) * 20
    const pulse = reducedMotion ? 1 : 0.88 + Math.sin(now * 0.00035 + cloud.phase) * 0.12
    const x = width * cloud.x + driftX + pointer.x * cloud.depth * 34
    const y = height * cloud.y + driftY + pointer.y * cloud.depth * 26
    const gradient = context.createRadialGradient(x, y, 0, x, y, cloud.radius)
    gradient.addColorStop(0, `rgba(${cloud.color}, ${0.055 * pulse})`)
    gradient.addColorStop(0.45, `rgba(${cloud.color}, ${0.022 * pulse})`)
    gradient.addColorStop(1, `rgba(${cloud.color}, 0)`)
    context.fillStyle = gradient
    context.fillRect(x - cloud.radius, y - cloud.radius, cloud.radius * 2, cloud.radius * 2)
  }
  context.restore()
}

function draw(now, singleFrame = false) {
  if (!context) return
  context.clearRect(0, 0, width, height)
  pointer.x += (pointerTarget.x - pointer.x) * 0.04
  pointer.y += (pointerTarget.y - pointer.y) * 0.04
  drawNebulae(now)

  for (const star of stars) {
    if (!reducedMotion) {
      star.x += star.speed * (0.45 + star.depth)
      star.y += star.drift
      if (star.x > width + 5) star.x = -5
      if (star.y < -5) star.y = height + 5
      if (star.y > height + 5) star.y = -5
    }

    const x = star.x + pointer.x * star.depth * 42
    const y = star.y + pointer.y * star.depth * 30
    const twinkle = reducedMotion ? 0.82 : 0.66 + Math.sin(now * star.twinkleSpeed + star.phase) * 0.34
    const alpha = Math.min(1, Math.max(0.06, star.alpha * twinkle))

    if (star.flare) {
      context.beginPath()
      context.arc(x, y, star.radius * (2.5 + twinkle), 0, Math.PI * 2)
      context.fillStyle = `rgba(${star.color}, ${alpha * 0.09})`
      context.fill()
    }

    context.beginPath()
    context.arc(x, y, star.radius, 0, Math.PI * 2)
    context.fillStyle = `rgba(${star.color}, ${alpha})`
    context.shadowColor = `rgba(${star.color}, ${alpha})`
    context.shadowBlur = star.radius > 1.1 ? 14 : 5
    context.fill()

    if (star.flare && twinkle > 0.78) {
      const length = star.radius * 4.6 * twinkle
      context.beginPath()
      context.moveTo(x - length, y)
      context.lineTo(x + length, y)
      context.moveTo(x, y - length)
      context.lineTo(x, y + length)
      context.strokeStyle = `rgba(${star.color}, ${alpha * 0.38})`
      context.lineWidth = 0.45
      context.stroke()
    }
  }
  context.shadowBlur = 0

  if (!reducedMotion) {
    if (now >= nextMeteorAt) spawnMeteor(now)
    meteors = meteors.filter(meteor => meteor.life < meteor.maxLife)
    context.save()
    context.globalCompositeOperation = 'lighter'
    for (const meteor of meteors) {
      meteor.x += meteor.vx
      meteor.y += meteor.vy
      meteor.life += 1
      const opacity = Math.sin((meteor.life / meteor.maxLife) * Math.PI) * 0.92
      const tailX = meteor.x - meteor.vx * meteor.tail
      const tailY = meteor.y - meteor.vy * meteor.tail
      const gradient = context.createLinearGradient(meteor.x, meteor.y, tailX, tailY)
      gradient.addColorStop(0, `rgba(224, 252, 255, ${opacity})`)
      gradient.addColorStop(0.2, `rgba(103, 232, 249, ${opacity * 0.85})`)
      gradient.addColorStop(0.58, `rgba(129, 140, 248, ${opacity * 0.38})`)
      gradient.addColorStop(1, 'rgba(129, 140, 248, 0)')
      context.beginPath()
      context.moveTo(meteor.x, meteor.y)
      context.lineTo(tailX, tailY)
      context.strokeStyle = gradient
      context.shadowColor = `rgba(103, 232, 249, ${opacity})`
      context.shadowBlur = 14
      context.globalAlpha = 0.22
      context.lineWidth = 4.2
      context.stroke()
      context.globalAlpha = 1
      context.lineWidth = 1.55
      context.stroke()
      context.beginPath()
      context.arc(meteor.x, meteor.y, 1.8, 0, Math.PI * 2)
      context.fillStyle = `rgba(224, 252, 255, ${opacity})`
      context.shadowBlur = 18
      context.fill()
    }
    context.restore()
  }

  if (!singleFrame) frameId = requestAnimationFrame(draw)
}

function handlePointerMove(event) {
  pointerTarget.x = event.clientX / Math.max(width, 1) - 0.5
  pointerTarget.y = event.clientY / Math.max(height, 1) - 0.5
}

function handleResize() {
  resizeCanvas()
  if (reducedMotion) draw(performance.now(), true)
}

onMounted(() => {
  reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
  context = starCanvas.value.getContext('2d')
  resizeCanvas()
  window.addEventListener('resize', handleResize)
  window.addEventListener('pointermove', handlePointerMove, { passive: true })
  if (reducedMotion) {
    draw(performance.now(), true)
  } else {
    frameId = requestAnimationFrame(draw)
  }
})

onBeforeUnmount(() => {
  cancelAnimationFrame(frameId)
  window.removeEventListener('resize', handleResize)
  window.removeEventListener('pointermove', handlePointerMove)
})
</script>

<style>
.auth-page {
  position: relative;
  isolation: isolate;
  min-height: 100vh;
  min-height: 100svh;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  padding: 32px;
  color: #e2e8f0;
  background:
    radial-gradient(circle at 50% 120%, rgba(49, 46, 129, 0.24), transparent 45%),
    linear-gradient(145deg, #030712 0%, #070b1d 45%, #090e24 100%);
}

.auth-star-canvas {
  position: fixed;
  inset: 0;
  z-index: -4;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.auth-aurora {
  position: absolute;
  z-index: -3;
  width: 620px;
  height: 620px;
  border-radius: 50%;
  filter: blur(90px);
  opacity: 0.2;
  pointer-events: none;
  will-change: transform;
}

.auth-aurora-one {
  top: -280px;
  left: -180px;
  background: #2563eb;
  animation: authAuroraOne 16s ease-in-out infinite alternate;
}

.auth-aurora-two {
  right: -250px;
  bottom: -300px;
  background: #7c3aed;
  animation: authAuroraTwo 19s ease-in-out infinite alternate;
}

.auth-grid {
  position: absolute;
  z-index: -2;
  inset: 0;
  opacity: 0.22;
  pointer-events: none;
  background-image:
    linear-gradient(rgba(148, 163, 184, 0.055) 1px, transparent 1px),
    linear-gradient(90deg, rgba(148, 163, 184, 0.055) 1px, transparent 1px);
  background-size: 56px 56px;
  -webkit-mask-image: radial-gradient(ellipse at center, #000 5%, transparent 75%);
  mask-image: radial-gradient(ellipse at center, #000 5%, transparent 75%);
}

.auth-shell {
  position: relative;
  width: min(1100px, 100%);
  min-height: 620px;
  display: grid;
  grid-template-columns: minmax(0, 1.08fr) minmax(0, 0.92fr);
  overflow: hidden;
  border: 1px solid rgba(148, 163, 184, 0.18);
  border-radius: 28px;
  background: rgba(8, 15, 35, 0.76);
  box-shadow:
    0 40px 100px rgba(0, 0, 0, 0.48),
    0 0 80px rgba(59, 130, 246, 0.07),
    inset 0 1px 0 rgba(255, 255, 255, 0.05);
  animation: authRise 0.7s cubic-bezier(0.2, 0.75, 0.25, 1) both;
}

.auth-shell::after {
  content: '';
  position: absolute;
  z-index: 4;
  top: 0;
  left: 8%;
  width: 36%;
  height: 1px;
  background: linear-gradient(90deg, transparent, #67e8f9, #818cf8, transparent);
  box-shadow: 0 0 16px rgba(103, 232, 249, 0.7);
  animation: authLineFlow 7s ease-in-out infinite;
  pointer-events: none;
}

.auth-aside {
  position: relative;
  display: flex;
  flex-direction: column;
  padding: 44px 46px 36px;
  overflow: hidden;
  background:
    radial-gradient(circle at 20% 15%, rgba(34, 211, 238, 0.09), transparent 35%),
    radial-gradient(circle at 85% 75%, rgba(129, 140, 248, 0.1), transparent 38%);
}

.auth-aside::before {
  content: '';
  position: absolute;
  width: 360px;
  height: 360px;
  right: -170px;
  top: 100px;
  border: 1px solid rgba(103, 232, 249, 0.09);
  border-radius: 50%;
  box-shadow:
    0 0 0 54px rgba(129, 140, 248, 0.025),
    0 0 0 108px rgba(129, 140, 248, 0.018);
  animation: authOrbitPulse 8s ease-in-out infinite;
  pointer-events: none;
}

.auth-brand {
  position: relative;
  z-index: 1;
  display: inline-flex;
  align-items: center;
  align-self: flex-start;
  gap: 12px;
  color: #f8fafc;
}

.auth-brand-mark {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  flex: none;
  border: 1px solid rgba(165, 243, 252, 0.35);
  border-radius: 13px;
  color: #fff;
  background: linear-gradient(135deg, rgba(34, 211, 238, 0.85), rgba(99, 102, 241, 0.95));
  box-shadow: 0 0 28px rgba(34, 211, 238, 0.25), inset 0 1px 0 rgba(255, 255, 255, 0.28);
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.04em;
}

.auth-brand strong {
  display: block;
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 0.04em;
}

.auth-brand small {
  display: block;
  margin-top: 4px;
  color: #64748b;
  font-size: 9px;
  letter-spacing: 0.22em;
}

.auth-aside-content {
  position: relative;
  z-index: 1;
  margin: auto 0;
  padding: 36px 0 28px;
}

.auth-kicker {
  display: flex;
  align-items: center;
  gap: 9px;
  margin-bottom: 18px;
  color: #67e8f9;
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.19em;
}

.auth-kicker span {
  width: 24px;
  height: 1px;
  background: #67e8f9;
  box-shadow: 0 0 8px #22d3ee;
}

.auth-aside h2 {
  max-width: 430px;
  margin: 0 0 16px;
  color: #f8fafc;
  font-size: clamp(26px, 2.4vw, 34px);
  line-height: 1.42;
  font-weight: 700;
  letter-spacing: -0.025em;
}

.auth-aside-desc {
  max-width: 420px;
  margin: 0;
  color: #94a3b8;
  font-size: 13.5px;
  line-height: 1.9;
}

.auth-features {
  display: grid;
  gap: 11px;
  margin-top: 30px;
}

.auth-feature {
  display: flex;
  align-items: center;
  gap: 13px;
  max-width: 420px;
  padding: 12px 14px;
  border: 1px solid rgba(148, 163, 184, 0.1);
  border-radius: 14px;
  background: rgba(15, 23, 42, 0.32);
  transition: transform 0.25s ease, border-color 0.25s ease, background 0.25s ease;
}

.auth-feature:hover {
  transform: translateX(5px);
  border-color: rgba(103, 232, 249, 0.25);
  background: rgba(15, 23, 42, 0.55);
}

.auth-feature-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  flex: none;
  border: 1px solid rgba(103, 232, 249, 0.18);
  border-radius: 11px;
  color: #67e8f9;
  background: linear-gradient(145deg, rgba(34, 211, 238, 0.1), rgba(99, 102, 241, 0.1));
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.04);
  font-size: 17px;
}

.auth-feature strong {
  display: block;
  color: #e2e8f0;
  font-size: 13px;
  font-weight: 600;
}

.auth-feature small {
  display: block;
  margin-top: 3px;
  color: #718096;
  font-size: 12px;
}

.auth-aside-note {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 9px;
  color: #64748b;
  font-size: 11.5px;
}

.auth-status-dot {
  width: 6px;
  height: 6px;
  flex: none;
  border-radius: 50%;
  background: #34d399;
  box-shadow: 0 0 0 4px rgba(52, 211, 153, 0.08), 0 0 12px rgba(52, 211, 153, 0.6);
  animation: authStatusPulse 2.4s ease-in-out infinite;
}

.auth-panel {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 44px;
  border-left: 1px solid rgba(148, 163, 184, 0.1);
  background: rgba(15, 23, 42, 0.3);
}

.auth-panel::before {
  content: '';
  position: absolute;
  top: -120px;
  right: -120px;
  width: 300px;
  height: 300px;
  border-radius: 50%;
  background: rgba(99, 102, 241, 0.1);
  filter: blur(70px);
  pointer-events: none;
}

.auth-card {
  position: relative;
  width: 100%;
  max-width: 360px;
}

.auth-back {
  margin-bottom: 22px;
}

.auth-mobile-brand {
  display: none;
  margin-bottom: 28px;
}

.auth-heading {
  margin-bottom: 26px;
}

.auth-eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  color: #818cf8;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.22em;
}

.auth-eyebrow::before {
  content: '';
  width: 18px;
  height: 1px;
  background: currentColor;
  box-shadow: 0 0 8px currentColor;
}

.auth-heading h1 {
  margin: 0 0 9px;
  color: #f8fafc;
  font-size: 30px;
  line-height: 1.25;
  font-weight: 700;
  letter-spacing: -0.025em;
}

.auth-heading p {
  margin: 0;
  color: #7c8aa5;
  font-size: 13px;
  line-height: 1.75;
}

.auth-card .el-form-item {
  margin-bottom: 18px;
}

.auth-card .el-form-item__label {
  padding-bottom: 7px;
  color: #aab7cf;
  font-size: 12.5px;
  font-weight: 500;
  line-height: 1.4;
}

.auth-card .el-input__wrapper {
  padding: 10px 14px;
  border: 1px solid rgba(148, 163, 184, 0.15);
  border-radius: 12px;
  background: rgba(2, 6, 23, 0.42) !important;
  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.16) !important;
  transition: border-color 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
}

.auth-card .el-input__wrapper:hover {
  border-color: rgba(103, 232, 249, 0.28);
  background: rgba(2, 6, 23, 0.58) !important;
}

.auth-card .el-input__wrapper.is-focus {
  border-color: rgba(103, 232, 249, 0.65);
  background: rgba(2, 6, 23, 0.65) !important;
  box-shadow: 0 0 0 3px rgba(34, 211, 238, 0.07), 0 0 24px rgba(34, 211, 238, 0.06) !important;
}

.auth-card .el-input__inner {
  color: #e2e8f0;
  font-size: 14px;
}

.auth-card .el-input__inner::placeholder {
  color: #526079;
}

.auth-card .el-input__prefix-inner,
.auth-card .el-input__suffix-inner {
  color: #64748b;
}

.auth-card .el-form-item__error {
  padding-top: 5px;
}

.auth-page .auth-card .auth-submit.el-button {
  position: relative;
  width: 100%;
  height: 47px;
  margin-top: 5px;
  overflow: hidden;
  gap: 7px;
  border: 1px solid rgba(165, 243, 252, 0.2) !important;
  border-radius: 12px;
  color: #fff;
  background: linear-gradient(110deg, #0891b2, #2563eb 48%, #7c3aed) !important;
  background-size: 180% 100%;
  box-shadow: 0 12px 30px rgba(37, 99, 235, 0.25), inset 0 1px 0 rgba(255, 255, 255, 0.2);
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 0.06em;
  transition: transform 0.2s ease, box-shadow 0.2s ease, background-position 0.45s ease;
}

.auth-page .auth-card .auth-submit.el-button:hover {
  transform: translateY(-2px);
  background-position: 100% 0;
  box-shadow: 0 16px 36px rgba(79, 70, 229, 0.34), 0 0 24px rgba(34, 211, 238, 0.1);
}

.auth-page .auth-card .auth-submit.el-button:active {
  transform: translateY(0);
}

.auth-card .auth-assist {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 16px;
  padding: 11px 13px;
  border: 1px dashed rgba(129, 140, 248, 0.2);
  border-radius: 12px;
  color: #7c8aa5;
  background: rgba(30, 41, 59, 0.24);
  font-size: 12px;
}

.auth-card .auth-assist code {
  padding: 2px 5px;
  border: 1px solid rgba(103, 232, 249, 0.12);
  border-radius: 5px;
  color: #a5f3fc;
  background: rgba(34, 211, 238, 0.06);
  font-size: 11px;
}

.auth-card .auth-fill {
  flex: none;
  padding: 0;
  border: 0;
  color: #67e8f9;
  background: none;
  font-size: 12px;
  cursor: pointer;
}

.auth-card .auth-fill:hover,
.auth-card .auth-link:hover {
  color: #a5f3fc;
  text-shadow: 0 0 12px rgba(103, 232, 249, 0.45);
}

.auth-card .auth-rules {
  display: grid;
  gap: 8px;
  margin: 16px 0 0;
  padding: 12px 14px;
  border: 1px dashed rgba(129, 140, 248, 0.18);
  border-radius: 12px;
  list-style: none;
  background: rgba(30, 41, 59, 0.2);
}

.auth-card .auth-rules li {
  display: flex;
  align-items: center;
  gap: 7px;
  color: #7c8aa5;
  font-size: 12px;
}

.auth-card .auth-rules .el-icon {
  color: #34d399;
}

.auth-card .auth-foot {
  margin-top: 22px;
  color: #64748b;
  text-align: center;
  font-size: 13px;
}

.auth-card .auth-link {
  margin-left: 6px;
  color: #67e8f9;
  font-weight: 500;
  transition: color 0.2s ease, text-shadow 0.2s ease;
}

@keyframes authRise {
  from { opacity: 0; transform: translateY(20px) scale(0.985); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}

@keyframes authAuroraOne {
  from { transform: translate3d(0, 0, 0) scale(1); }
  to { transform: translate3d(140px, 90px, 0) scale(1.15); }
}

@keyframes authAuroraTwo {
  from { transform: translate3d(0, 0, 0) scale(1.1); }
  to { transform: translate3d(-130px, -80px, 0) scale(0.95); }
}

@keyframes authLineFlow {
  0%, 100% { left: 8%; opacity: 0.35; }
  50% { left: 58%; opacity: 1; }
}

@keyframes authOrbitPulse {
  0%, 100% { transform: scale(0.96) rotate(0deg); opacity: 0.5; }
  50% { transform: scale(1.05) rotate(12deg); opacity: 1; }
}

@keyframes authStatusPulse {
  0%, 100% { opacity: 0.55; }
  50% { opacity: 1; }
}

@media (max-width: 900px) {
  .auth-page {
    align-items: flex-start;
    overflow-y: auto;
    padding: 22px 16px;
  }

  .auth-shell {
    width: min(480px, 100%);
    min-height: 0;
    grid-template-columns: 1fr;
    margin: auto;
    border-radius: 22px;
  }

  .auth-aside {
    display: none;
  }

  .auth-panel {
    padding: 34px 26px 30px;
    border-left: 0;
  }

  .auth-card {
    max-width: 100%;
  }

  .auth-mobile-brand {
    display: inline-flex;
  }
}

@media (max-width: 480px) {
  .auth-page { padding: 14px 10px; }
  .auth-shell { border-radius: 18px; }
  .auth-panel { padding: 28px 20px 24px; }
  .auth-mobile-brand { margin-bottom: 24px; }
  .auth-heading { margin-bottom: 22px; }
  .auth-heading h1 { font-size: 27px; }
  .auth-card .auth-assist { align-items: flex-start; flex-wrap: wrap; }
}

@media (prefers-reduced-motion: reduce) {
  .auth-shell,
  .auth-aurora,
  .auth-shell::after,
  .auth-aside::before,
  .auth-status-dot {
    animation: none;
  }

  .auth-feature,
  .auth-page .auth-card .auth-submit.el-button {
    transition: none;
  }
}
</style>

<script setup lang="ts">
import { ref, watch, onMounted, nextTick } from 'vue'
import { X, RotateCw, ZoomIn, ZoomOut, Check, Sparkles } from 'lucide-vue-next'

const props = defineProps<{
  open: boolean
  imageSrc: string
  aspectRatio: number
  withBorder: boolean
}>()

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'save', blob: Blob): void
}>()

const canvasRef = ref<HTMLCanvasElement | null>(null)
const zoom = ref(1)
const rotation = ref(0)
const offsetX = ref(0)
const offsetY = ref(0)
const filter = ref<'none' | 'warm' | 'bw' | 'vivid'>('none')
const isDragging = ref(false)
const dragStart = ref({ x: 0, y: 0 })
const loadedImg = ref<HTMLImageElement | null>(null)
const saving = ref(false)

const filterCssMap: Record<typeof filter.value, string> = {
  none: 'none',
  warm: 'sepia(0.18) saturate(1.18) brightness(1.03)',
  bw: 'grayscale(1) contrast(1.08)',
  vivid: 'contrast(1.1) saturate(1.28)',
}

function loadImage(src: string) {
  if (!src) return
  const img = new Image()
  img.crossOrigin = 'anonymous'
  img.onload = () => {
    loadedImg.value = img
    zoom.value = 1
    rotation.value = 0
    offsetX.value = 0
    offsetY.value = 0
    filter.value = 'none'
    nextTick(drawPreview)
  }
  img.src = src
}

watch(
  () => [props.open, props.imageSrc],
  ([open, src]) => {
    if (open && typeof src === 'string' && src) {
      loadImage(src)
    }
  },
  { immediate: true }
)

watch([zoom, rotation, offsetX, offsetY, filter, () => props.withBorder, () => props.aspectRatio], () => {
  drawPreview()
})

onMounted(() => {
  if (props.open && props.imageSrc) {
    loadImage(props.imageSrc)
  }
})

function renderToCanvas(canvas: HTMLCanvasElement, targetWidth: number) {
  const img = loadedImg.value
  if (!img) return
  const ctx = canvas.getContext('2d')
  if (!ctx) return

  const ratio = props.aspectRatio || 1
  const width = targetWidth
  const height = Math.round(targetWidth / ratio)
  canvas.width = width
  canvas.height = height

  ctx.save()
  ctx.fillStyle = '#FFFFFF'
  ctx.fillRect(0, 0, width, height)

  const pad = props.withBorder ? Math.round(width * 0.065) : 0
  const bottomPad = props.withBorder ? Math.round(width * 0.12) : 0
  const innerW = width - pad * 2
  const innerH = height - pad - bottomPad

  ctx.beginPath()
  ctx.rect(pad, pad, innerW, innerH)
  ctx.clip()

  const isRotated90 = Math.abs(rotation.value % 180) === 90
  const imgW = isRotated90 ? img.naturalHeight : img.naturalWidth
  const imgH = isRotated90 ? img.naturalWidth : img.naturalHeight

  const baseScale = Math.max(innerW / imgW, innerH / imgH)
  const scale = baseScale * zoom.value

  const cx = pad + innerW / 2 + offsetX.value * (width / 340)
  const cy = pad + innerH / 2 + offsetY.value * (width / 340)

  ctx.filter = filterCssMap[filter.value]
  ctx.translate(cx, cy)
  ctx.rotate((rotation.value * Math.PI) / 180)
  ctx.drawImage(
    img,
    (-img.naturalWidth * scale) / 2,
    (-img.naturalHeight * scale) / 2,
    img.naturalWidth * scale,
    img.naturalHeight * scale
  )
  ctx.restore()
}

function drawPreview() {
  if (!canvasRef.value) return
  renderToCanvas(canvasRef.value, 340)
}

function onPointerDown(e: PointerEvent) {
  isDragging.value = true
  dragStart.value = { x: e.clientX - offsetX.value, y: e.clientY - offsetY.value }
  ;(e.currentTarget as HTMLElement).setPointerCapture(e.pointerId)
}

function onPointerMove(e: PointerEvent) {
  if (!isDragging.value) return
  offsetX.value = e.clientX - dragStart.value.x
  offsetY.value = e.clientY - dragStart.value.y
}

function onPointerUp() {
  isDragging.value = false
}

function rotate90() {
  rotation.value = (rotation.value + 90) % 360
}

function handleSave() {
  if (!loadedImg.value) return
  saving.value = true
  const exportCanvas = document.createElement('canvas')
  renderToCanvas(exportCanvas, 900)
  exportCanvas.toBlob(
    (blob) => {
      saving.value = false
      if (blob) emit('save', blob)
    },
    'image/jpeg',
    0.92
  )
}
</script>

<template>
  <Teleport to="body">
    <div
      v-if="open"
      class="fixed inset-0 z-50 bg-black/60 backdrop-blur-xs flex items-center justify-center p-4"
    >
      <div class="bg-white rounded-3xl max-w-lg w-full overflow-hidden shadow-2xl border border-[#E8E2D9]">
        <div class="px-6 py-4 border-b border-[#E8E2D9] flex items-center justify-between">
          <div>
            <h3 class="font-display font-bold text-lg">Кадрирование магнита</h3>
            <p class="text-xs text-[#7A7267]">Перетащите фото, чтобы выбрать идеальный кадр</p>
          </div>
          <button
            type="button"
            @click="emit('close')"
            class="p-2 rounded-full hover:bg-[#F2ECE3] cursor-pointer"
          >
            <X class="w-5 h-5" />
          </button>
        </div>

        <div class="p-6 flex flex-col items-center bg-[#FAF8F5]">
          <div
            class="relative rounded-xl overflow-hidden magnet-shadow cursor-grab active:cursor-grabbing select-none touch-none bg-white"
            @pointerdown="onPointerDown"
            @pointermove="onPointerMove"
            @pointerup="onPointerUp"
            @pointercancel="onPointerUp"
          >
            <canvas ref="canvasRef" class="block max-w-full" />
          </div>

          <!-- Controls -->
          <div class="w-full mt-6 space-y-4">
            <div class="flex items-center gap-3">
              <ZoomOut class="w-4 h-4 text-[#7A7267]" />
              <input
                v-model.number="zoom"
                type="range"
                min="1"
                max="3"
                step="0.02"
                class="flex-1 accent-[#D95D39]"
              />
              <ZoomIn class="w-4 h-4 text-[#7A7267]" />
              <button
                type="button"
                @click="rotate90"
                class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full border border-[#DDD5C9] bg-white text-xs font-semibold hover:border-[#1A1816] cursor-pointer"
              >
                <RotateCw class="w-3.5 h-3.5" />
                Повернуть
              </button>
            </div>

            <div class="flex items-center gap-2 flex-wrap">
              <span class="text-xs text-[#7A7267] flex items-center gap-1 mr-1">
                <Sparkles class="w-3.5 h-3.5" /> Фильтр:
              </span>
              <button
                v-for="opt in [
                  { id: 'none', label: 'Оригинал' },
                  { id: 'warm', label: 'Тёплый' },
                  { id: 'vivid', label: 'Яркий' },
                  { id: 'bw', label: 'Ч/Б' },
                ]"
                :key="opt.id"
                type="button"
                @click="filter = opt.id as any"
                class="px-3 py-1 rounded-full text-xs font-medium border transition-colors cursor-pointer"
                :class="
                  filter === opt.id
                    ? 'bg-[#1A1816] text-white border-[#1A1816]'
                    : 'bg-white text-[#4A443E] border-[#DDD5C9] hover:border-[#1A1816]'
                "
              >
                {{ opt.label }}
              </button>
            </div>
          </div>
        </div>

        <div class="px-6 py-4 bg-white border-t border-[#E8E2D9] flex items-center justify-end gap-3">
          <button
            type="button"
            @click="emit('close')"
            class="px-4 py-2 rounded-full text-sm font-medium text-[#5C544B] hover:bg-[#F2ECE3] cursor-pointer"
          >
            Отмена
          </button>
          <button
            type="button"
            :disabled="saving"
            @click="handleSave"
            class="inline-flex items-center gap-2 px-5 py-2.5 rounded-full bg-[#D95D39] text-white text-sm font-semibold hover:bg-[#C24F2E] disabled:opacity-50 cursor-pointer"
          >
            <Check class="w-4 h-4" />
            {{ saving ? 'Сохраняем...' : 'Применить кадр' }}
          </button>
        </div>
      </div>
    </div>
  </Teleport>
</template>

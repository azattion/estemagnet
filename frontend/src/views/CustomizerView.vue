<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Upload,
  Crop,
  Trash2,
  Plus,
  Minus,
  ShoppingBag,
  Sparkles,
  CheckCircle2,
  AlertCircle,
  CopyPlus,
  ImagePlus,
} from 'lucide-vue-next'
import { api, calculatePackPrice, formatPrice } from '../api/client'
import { useCartStore } from '../stores/cart'
import type { Product, UploadedPhoto } from '../types'
import PhotoCropModal from '../components/PhotoCropModal.vue'

interface LocalPhoto extends UploadedPhoto {
  originalDataUrl: string
}

const route = useRoute()
const router = useRouter()
const cart = useCartStore()

const products = ref<Product[]>([])
const selectedProduct = ref<Product | null>(null)
const selectedPackSize = ref<number>(6)
const finish = ref<'GLOSSY' | 'MATTE'>('GLOSSY')
const withBorder = ref<boolean>(false)
const photos = ref<LocalPhoto[]>([])

const loading = ref(true)
const uploading = ref(false)
const uploadError = ref<string | null>(null)
const isDragOver = ref(false)
const fileInputRef = ref<HTMLInputElement | null>(null)

// Crop modal state
const editingPhotoId = ref<string | null>(null)
const editingPhoto = computed(() =>
  photos.value.find((p) => p.id === editingPhotoId.value) ?? null
)

onMounted(async () => {
  try {
    products.value = await api.getProducts()
    syncProductFromRoute()
  } catch (e: any) {
    uploadError.value = e?.message || 'Не удалось загрузить товары'
  } finally {
    loading.value = false
  }
})

watch(
  () => route.params.slug,
  () => {
    syncProductFromRoute()
  }
)

function syncProductFromRoute() {
  if (products.value.length === 0) return
  const slug = route.params.slug as string | undefined
  const found = products.value.find((p) => p.slug === slug) ?? products.value[0]
  selectedProduct.value = found
  selectedPackSize.value = found.packSizes[0] ?? 6
}

function selectProduct(p: Product) {
  selectedProduct.value = p
  selectedPackSize.value = p.packSizes[0] ?? 6
  router.replace(`/create/${p.slug}`)
}

const unitPrice = computed(() => {
  if (!selectedProduct.value) return 0
  return calculatePackPrice(selectedProduct.value, selectedPackSize.value)
})

const totalMagnetsFilled = computed(() =>
  photos.value.reduce((acc, p) => acc + p.copies, 0)
)

const remainingSlots = computed(() =>
  Math.max(0, selectedPackSize.value - totalMagnetsFilled.value)
)

const isComplete = computed(() => totalMagnetsFilled.value === selectedPackSize.value)
const isOverfilled = computed(() => totalMagnetsFilled.value > selectedPackSize.value)

function readFileAsDataUrl(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve(String(reader.result))
    reader.onerror = reject
    reader.readAsDataURL(file)
  })
}

function autoCropToBlob(dataUrl: string, aspectRatio: number, border: boolean): Promise<Blob> {
  return new Promise((resolve, reject) => {
    const img = new Image()
    img.onload = () => {
      const width = 900
      const height = Math.round(width / (aspectRatio || 1))
      const canvas = document.createElement('canvas')
      canvas.width = width
      canvas.height = height
      const ctx = canvas.getContext('2d')!

      ctx.fillStyle = '#FFFFFF'
      ctx.fillRect(0, 0, width, height)

      const pad = border ? Math.round(width * 0.065) : 0
      const bottomPad = border ? Math.round(width * 0.12) : 0
      const innerW = width - pad * 2
      const innerH = height - pad - bottomPad

      ctx.save()
      ctx.beginPath()
      ctx.rect(pad, pad, innerW, innerH)
      ctx.clip()

      const scale = Math.max(innerW / img.naturalWidth, innerH / img.naturalHeight)
      const drawW = img.naturalWidth * scale
      const drawH = img.naturalHeight * scale
      const dx = pad + (innerW - drawW) / 2
      const dy = pad + (innerH - drawH) / 2

      ctx.drawImage(img, dx, dy, drawW, drawH)
      ctx.restore()

      canvas.toBlob(
        (blob) => (blob ? resolve(blob) : reject(new Error('Ошибка обработки изображения'))),
        'image/jpeg',
        0.92
      )
    }
    img.onerror = () => reject(new Error('Не удалось прочитать изображение'))
    img.src = dataUrl
  })
}

async function handleFiles(fileList: FileList | null) {
  if (!fileList || fileList.length === 0 || !selectedProduct.value) return
  uploadError.value = null
  uploading.value = true

  try {
    const files = Array.from(fileList).filter((f) => f.type.startsWith('image/'))
    if (files.length === 0) {
      uploadError.value = 'Выберите файлы изображений (JPG, PNG, WebP)'
      return
    }

    for (const file of files) {
      const dataUrl = await readFileAsDataUrl(file)
      const croppedBlob = await autoCropToBlob(
        dataUrl,
        selectedProduct.value.aspectRatio,
        withBorder.value
      )
      const uploaded = await api.uploadPhoto(croppedBlob, file.name.replace(/\.[^.]+$/, '') + '.jpg')
      photos.value.push({
        id: `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`,
        fileUrl: uploaded.fileUrl,
        originalFilename: file.name,
        copies: 1,
        originalDataUrl: dataUrl,
      })
    }
  } catch (e: any) {
    uploadError.value = e?.message || 'Ошибка при загрузке фото'
  } finally {
    uploading.value = false
    if (fileInputRef.value) fileInputRef.value.value = ''
  }
}

function onDrop(e: DragEvent) {
  isDragOver.value = false
  handleFiles(e.dataTransfer?.files ?? null)
}

function updateCopies(id: string, delta: number) {
  const target = photos.value.find((p) => p.id === id)
  if (!target) return
  const next = target.copies + delta
  if (next <= 0) {
    photos.value = photos.value.filter((p) => p.id !== id)
  } else {
    target.copies = next
  }
}

function removePhoto(id: string) {
  photos.value = photos.value.filter((p) => p.id !== id)
}

function autoFillRemaining() {
  if (photos.value.length === 0 || remainingSlots.value <= 0) return
  let idx = 0
  let left = remainingSlots.value
  while (left > 0) {
    photos.value[idx % photos.value.length].copies += 1
    idx += 1
    left -= 1
  }
}

async function handleCropSave(blob: Blob) {
  const target = editingPhoto.value
  if (!target) return
  uploading.value = true
  uploadError.value = null
  try {
    const uploaded = await api.uploadPhoto(blob, target.originalFilename.replace(/\.[^.]+$/, '') + '-crop.jpg')
    target.fileUrl = uploaded.fileUrl
    editingPhotoId.value = null
  } catch (e: any) {
    uploadError.value = e?.message || 'Не удалось сохранить кадрирование'
  } finally {
    uploading.value = false
  }
}

function addToCart() {
  if (!selectedProduct.value || photos.value.length === 0) return
  if (remainingSlots.value > 0) {
    uploadError.value = `Добавьте ещё ${remainingSlots.value} фото или нажмите «Заполнить повторами»`
    return
  }
  if (isOverfilled.value) {
    uploadError.value = `Выбрано ${totalMagnetsFilled.value} магнитов, а в наборе ${selectedPackSize.value}. Увеличьте размер набора или уберите лишние копии.`
    return
  }

  cart.addItem({
    productId: selectedProduct.value.id,
    productSlug: selectedProduct.value.slug,
    productName: selectedProduct.value.name,
    sizeLabel: selectedProduct.value.sizeLabel,
    aspectRatio: selectedProduct.value.aspectRatio,
    packSize: selectedPackSize.value,
    finish: finish.value,
    withBorder: withBorder.value,
    quantity: 1,
    unitPrice: unitPrice.value,
    photos: photos.value.map(({ id, fileUrl, originalFilename, copies }) => ({
      id,
      fileUrl,
      originalFilename,
      copies,
    })),
  })

  photos.value = []
  uploadError.value = null
}
</script>

<template>
  <div class="max-w-6xl mx-auto px-4 sm:px-6 py-10">
    <div class="mb-8">
      <p class="text-xs font-bold uppercase tracking-widest text-[#D95D39] mb-1">Онлайн-конструктор</p>
      <h1 class="font-display font-extrabold text-3xl sm:text-4xl tracking-tight">
        Создайте свой набор фотомагнитов
      </h1>
    </div>

    <div v-if="loading" class="h-96 rounded-3xl bg-white border border-[#E8E2D9] animate-pulse" />

    <div v-else-if="selectedProduct" class="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
      <!-- Left: Photo uploader & Fridge Grid -->
      <div class="lg:col-span-7 space-y-6">
        <!-- Upload dropzone -->
        <div
          @dragover.prevent="isDragOver = true"
          @dragleave.prevent="isDragOver = false"
          @drop.prevent="onDrop"
          @click="fileInputRef?.click()"
          class="rounded-3xl border-2 border-dashed p-8 text-center transition-all cursor-pointer"
          :class="
            isDragOver
              ? 'border-[#D95D39] bg-[#FFF5F1]'
              : 'border-[#D6CCC0] bg-white hover:border-[#1A1816]'
          "
        >
          <input
            ref="fileInputRef"
            type="file"
            multiple
            accept="image/jpeg,image/png,image/webp"
            class="hidden"
            @change="handleFiles(($event.target as HTMLInputElement).files)"
          />
          <div class="w-14 h-14 rounded-2xl bg-[#FFF0EA] text-[#D95D39] flex items-center justify-center mx-auto mb-3">
            <Upload class="w-7 h-7" />
          </div>
          <p class="font-display font-bold text-lg mb-1">
            {{ uploading ? 'Загружаем фотографии...' : 'Перетащите фото сюда или нажмите для выбора' }}
          </p>
          <p class="text-xs sm:text-sm text-[#7A7267]">
            Можно выбрать сразу несколько снимков (JPG, PNG, WebP). После загрузки каждый магнит можно откадрировать.
          </p>
        </div>

        <!-- Status banner -->
        <div
          v-if="uploadError"
          class="rounded-2xl bg-red-50 border border-red-200 px-4 py-3 text-sm text-red-700 flex items-center gap-2"
        >
          <AlertCircle class="w-4 h-4 shrink-0" />
          <span>{{ uploadError }}</span>
        </div>

        <!-- Fridge preview grid -->
        <div class="rounded-3xl bg-[#EFEAE2] border border-[#E2D9CC] p-5 sm:p-6">
          <div class="flex flex-wrap items-center justify-between gap-3 mb-4">
            <div class="flex items-center gap-2">
              <span class="font-display font-bold text-base">Ваш набор на холодильнике</span>
              <span
                class="text-xs px-2.5 py-0.5 rounded-full font-semibold"
                :class="
                  isComplete
                    ? 'bg-emerald-100 text-emerald-800'
                    : isOverfilled
                    ? 'bg-red-100 text-red-700'
                    : 'bg-white text-[#5C544B]'
                "
              >
                {{ totalMagnetsFilled }} / {{ selectedPackSize }} шт.
              </span>
            </div>

            <button
              v-if="photos.length > 0 && remainingSlots > 0"
              type="button"
              @click="autoFillRemaining"
              class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-white text-xs font-semibold text-[#1A1816] border border-[#DDD5C9] hover:border-[#D95D39] hover:text-[#D95D39] transition-colors cursor-pointer"
            >
              <CopyPlus class="w-3.5 h-3.5" />
              Заполнить оставшиеся ({{ remainingSlots }}) повторами
            </button>
          </div>

          <div class="grid grid-cols-2 sm:grid-cols-3 gap-4">
            <!-- Uploaded photo cards -->
            <div
              v-for="photo in photos"
              :key="photo.id"
              class="bg-white rounded-2xl p-2.5 border border-[#E2D9CC] shadow-xs flex flex-col"
            >
              <div
                class="relative rounded-lg overflow-hidden magnet-shadow bg-white group"
                :class="finish === 'GLOSSY' ? 'magnet-gloss' : ''"
                :style="{ aspectRatio: String(selectedProduct.aspectRatio || 1) }"
              >
                <img
                  :src="api.resolveMediaUrl(photo.fileUrl)"
                  :alt="photo.originalFilename"
                  class="w-full h-full object-cover"
                />

                <!-- Hover crop button -->
                <button
                  type="button"
                  @click="editingPhotoId = photo.id"
                  class="absolute inset-0 bg-black/45 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-1.5 text-white text-xs font-semibold cursor-pointer"
                >
                  <Crop class="w-4 h-4" />
                  Кадрировать
                </button>
              </div>

              <div class="mt-2.5 flex items-center justify-between gap-1">
                <div class="inline-flex items-center border border-[#E2D9CC] rounded-full bg-[#FAF8F5]">
                  <button
                    type="button"
                    @click="updateCopies(photo.id, -1)"
                    class="p-1 hover:text-[#D95D39] cursor-pointer"
                    title="Уменьшить копии"
                  >
                    <Minus class="w-3 h-3" />
                  </button>
                  <span class="px-2 text-xs font-bold">{{ photo.copies }}</span>
                  <button
                    type="button"
                    @click="updateCopies(photo.id, 1)"
                    class="p-1 hover:text-[#D95D39] cursor-pointer"
                    title="Добавить копию"
                  >
                    <Plus class="w-3 h-3" />
                  </button>
                </div>

                <div class="flex items-center gap-1">
                  <button
                    type="button"
                    @click="editingPhotoId = photo.id"
                    class="p-1.5 rounded-full hover:bg-[#F2ECE3] text-[#5C544B] cursor-pointer"
                    title="Кадрировать"
                  >
                    <Crop class="w-3.5 h-3.5" />
                  </button>
                  <button
                    type="button"
                    @click="removePhoto(photo.id)"
                    class="p-1.5 rounded-full hover:bg-red-50 text-[#9E9487] hover:text-red-600 cursor-pointer"
                    title="Удалить"
                  >
                    <Trash2 class="w-3.5 h-3.5" />
                  </button>
                </div>
              </div>
            </div>

            <!-- Empty placeholder slots -->
            <button
              v-for="slot in Math.min(remainingSlots, 6)"
              :key="`empty-${slot}`"
              type="button"
              @click="fileInputRef?.click()"
              class="rounded-2xl border-2 border-dashed border-[#D3C8B9] bg-white/50 hover:bg-white hover:border-[#D95D39] transition-colors flex flex-col items-center justify-center p-4 text-[#8C8275] hover:text-[#D95D39] cursor-pointer"
              :style="{ aspectRatio: String(selectedProduct.aspectRatio || 1) }"
            >
              <ImagePlus class="w-6 h-6 mb-1.5" />
              <span class="text-xs font-medium">Добавить фото</span>
            </button>
          </div>
        </div>
      </div>

      <!-- Right: Configuration & Summary -->
      <div class="lg:col-span-5 bg-white rounded-3xl border border-[#E8E2D9] p-6 sm:p-7 space-y-6 lg:sticky lg:top-28">
        <!-- Format selector -->
        <div>
          <label class="block text-xs font-bold uppercase tracking-wider text-[#7A7267] mb-2">
            1. Формат магнитов
          </label>
          <select
            :value="selectedProduct.slug"
            @change="selectProduct(products.find((p) => p.slug === ($event.target as HTMLSelectElement).value)!)"
            class="w-full rounded-2xl border border-[#DDD5C9] bg-[#FAF8F5] px-4 py-3 text-sm font-semibold focus:outline-none focus:border-[#D95D39]"
          >
            <option v-for="p in products" :key="p.id" :value="p.slug">
              {{ p.name }} ({{ p.sizeLabel }})
            </option>
          </select>
          <p class="text-xs text-[#7A7267] mt-2">{{ selectedProduct.description }}</p>
        </div>

        <!-- Pack size -->
        <div>
          <label class="block text-xs font-bold uppercase tracking-wider text-[#7A7267] mb-2">
            2. Количество в наборе
          </label>
          <div class="grid grid-cols-2 sm:grid-cols-4 gap-2">
            <button
              v-for="size in selectedProduct.packSizes"
              :key="size"
              type="button"
              @click="selectedPackSize = size"
              class="py-2.5 px-3 rounded-2xl border text-center transition-all cursor-pointer"
              :class="
                selectedPackSize === size
                  ? 'bg-[#1A1816] text-white border-[#1A1816] shadow-xs'
                  : 'bg-[#FAF8F5] text-[#1A1816] border-[#DDD5C9] hover:border-[#1A1816]'
              "
            >
              <span class="block font-display font-bold text-sm">{{ size }} шт.</span>
              <span
                class="block text-[11px]"
                :class="selectedPackSize === size ? 'text-white/75' : 'text-[#7A7267]'"
              >
                {{ formatPrice(calculatePackPrice(selectedProduct, size)) }}
              </span>
            </button>
          </div>
        </div>

        <!-- Finish -->
        <div>
          <label class="block text-xs font-bold uppercase tracking-wider text-[#7A7267] mb-2">
            3. Покрытие
          </label>
          <div class="grid grid-cols-2 gap-2.5">
            <button
              type="button"
              @click="finish = 'GLOSSY'"
              class="p-3 rounded-2xl border text-left transition-all cursor-pointer"
              :class="
                finish === 'GLOSSY'
                  ? 'border-[#D95D39] bg-[#FFF5F1]'
                  : 'border-[#DDD5C9] bg-[#FAF8F5] hover:border-[#1A1816]'
              "
            >
              <span class="block text-sm font-bold">Глянцевое</span>
              <span class="block text-[11px] text-[#7A7267]">Яркие цвета и блеск</span>
            </button>
            <button
              type="button"
              @click="finish = 'MATTE'"
              class="p-3 rounded-2xl border text-left transition-all cursor-pointer"
              :class="
                finish === 'MATTE'
                  ? 'border-[#D95D39] bg-[#FFF5F1]'
                  : 'border-[#DDD5C9] bg-[#FAF8F5] hover:border-[#1A1816]'
              "
            >
              <span class="block text-sm font-bold">Матовое</span>
              <span class="block text-[11px] text-[#7A7267]">Бархатистое, без бликов</span>
            </button>
          </div>
        </div>

        <!-- Border toggle -->
        <label class="flex items-center justify-between p-3.5 rounded-2xl bg-[#FAF8F5] border border-[#E8E2D9] cursor-pointer">
          <div>
            <span class="text-sm font-semibold block">Белая рамка Polaroid</span>
            <span class="text-xs text-[#7A7267]">Применяется к новым и кадрированным фото</span>
          </div>
          <input
            v-model="withBorder"
            type="checkbox"
            class="w-5 h-5 accent-[#D95D39] rounded"
          />
        </label>

        <!-- Summary & CTA -->
        <div class="pt-4 border-t border-[#E8E2D9] space-y-4">
          <div class="flex items-baseline justify-between">
            <span class="text-sm text-[#5C544B]">Стоимость набора</span>
            <span class="font-display font-extrabold text-2xl">{{ formatPrice(unitPrice) }}</span>
          </div>

          <div
            v-if="isComplete"
            class="flex items-center gap-2 text-xs font-medium text-emerald-700 bg-emerald-50 border border-emerald-200 rounded-xl px-3 py-2"
          >
            <CheckCircle2 class="w-4 h-4 shrink-0" />
            Набор полностью собран ({{ selectedPackSize }} из {{ selectedPackSize }}) — можно добавлять в корзину!
          </div>

          <button
            type="button"
            :disabled="uploading || photos.length === 0"
            @click="addToCart"
            class="w-full py-3.5 px-6 rounded-full bg-[#D95D39] text-white font-semibold text-sm hover:bg-[#C24F2E] disabled:opacity-45 disabled:cursor-not-allowed transition-colors flex items-center justify-center gap-2 shadow-md cursor-pointer"
          >
            <ShoppingBag class="w-4 h-4" />
            Добавить набор в корзину
          </button>

          <p class="text-[11px] text-center text-[#7A7267] flex items-center justify-center gap-1">
            <Sparkles class="w-3.5 h-3.5 text-[#D95D39]" />
            Без онлайн-оплаты — подтвердим макеты перед печатью
          </p>
        </div>
      </div>
    </div>

    <!-- Crop Modal -->
    <PhotoCropModal
      :open="Boolean(editingPhoto)"
      :image-src="editingPhoto?.originalDataUrl || ''"
      :aspect-ratio="selectedProduct?.aspectRatio || 1"
      :with-border="withBorder"
      @close="editingPhotoId = null"
      @save="handleCropSave"
    />
  </div>
</template>

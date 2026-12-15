import { defineStore } from 'pinia'
import { computed, ref, watch } from 'vue'
import type { CartItem } from '../types'

const STORAGE_KEY = 'estemagnet_cart_v1'

function loadInitialCart(): CartItem[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) return []
    const parsed = JSON.parse(raw)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

export const useCartStore = defineStore('cart', () => {
  const items = ref<CartItem[]>(loadInitialCart())
  const isDrawerOpen = ref(false)

  watch(
    items,
    (val) => {
      try {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(val))
      } catch {
        // ignore storage quota issues
      }
    },
    { deep: true }
  )

  const totalCount = computed(() =>
    items.value.reduce((acc, item) => acc + item.quantity, 0)
  )

  const subtotal = computed(() =>
    items.value.reduce((acc, item) => acc + item.unitPrice * item.quantity, 0)
  )

  const freeShippingThreshold = 3000
  const remainingForFreeShipping = computed(() =>
    Math.max(0, freeShippingThreshold - subtotal.value)
  )

  function addItem(item: Omit<CartItem, 'id'>) {
    items.value.push({
      ...item,
      id: `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`,
    })
    isDrawerOpen.value = true
  }

  function updateQuantity(id: string, delta: number) {
    const target = items.value.find((i) => i.id === id)
    if (!target) return
    const next = target.quantity + delta
    if (next <= 0) {
      removeItem(id)
    } else {
      target.quantity = next
    }
  }

  function removeItem(id: string) {
    items.value = items.value.filter((i) => i.id !== id)
  }

  function clear() {
    items.value = []
  }

  function openDrawer() {
    isDrawerOpen.value = true
  }

  function closeDrawer() {
    isDrawerOpen.value = false
  }

  return {
    items,
    isDrawerOpen,
    totalCount,
    subtotal,
    freeShippingThreshold,
    remainingForFreeShipping,
    addItem,
    updateQuantity,
    removeItem,
    clear,
    openDrawer,
    closeDrawer,
  }
})

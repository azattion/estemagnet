import type { CreateOrderPayload, OrderDto, OrderStatus, Product } from '../types'

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? ''

async function request<T>(path: string, options?: RequestInit): Promise<T> {
  const res = await fetch(`${API_BASE}${path}`, options)
  if (!res.ok) {
    let message = `Ошибка сервера (${res.status})`
    try {
      const data = await res.json()
      if (data?.message) message = data.message
    } catch {
      // ignore json parse errors
    }
    throw new Error(message)
  }
  return res.json() as Promise<T>
}

export const api = {
  getProducts(): Promise<Product[]> {
    return request<Product[]>('/api/products')
  },

  getProductBySlug(slug: string): Promise<Product> {
    return request<Product>(`/api/products/${encodeURIComponent(slug)}`)
  },

  async uploadPhoto(file: Blob, filename: string): Promise<{ fileUrl: string; originalFilename: string; size: number }> {
    const formData = new FormData()
    formData.append('file', file, filename)
    return request('/api/uploads', {
      method: 'POST',
      body: formData,
    })
  },

  createOrder(payload: CreateOrderPayload): Promise<OrderDto> {
    return request<OrderDto>('/api/orders', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    })
  },

  getOrders(status?: OrderStatus): Promise<OrderDto[]> {
    const query = status ? `?status=${encodeURIComponent(status)}` : ''
    return request<OrderDto[]>(`/api/orders${query}`)
  },

  getOrderByNumber(orderNumber: string): Promise<OrderDto> {
    return request<OrderDto>(`/api/orders/number/${encodeURIComponent(orderNumber)}`)
  },

  updateOrderStatus(id: number, status: OrderStatus): Promise<OrderDto> {
    return request<OrderDto>(`/api/orders/${id}/status`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ status }),
    })
  },

  resolveMediaUrl(url: string): string {
    if (!url) return ''
    if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('data:')) {
      return url
    }
    return `${API_BASE}${url}`
  },
}

export function formatPrice(amount: number): string {
  return new Intl.NumberFormat('ru-RU', {
    style: 'currency',
    currency: 'RUB',
    maximumFractionDigits: 0,
  }).format(amount)
}

export function calculatePackPrice(product: Product, packSize: number): number {
  const minSize = product.packSizes[0] ?? packSize
  const extra = Math.max(0, packSize - minSize)
  return Number(product.basePrice) + extra * Number(product.extraMagnetPrice)
}

export interface Product {
  id: number
  slug: string
  name: string
  subtitle: string
  description: string
  sizeLabel: string
  aspectRatio: number
  magnetType: 'ACRYLIC' | 'FLEXIBLE' | 'PUZZLE' | 'GIFT_BOX' | string
  basePrice: number
  oldPrice: number | null
  extraMagnetPrice: number
  packSizes: number[]
  badge: string | null
  featured: boolean
}

export interface UploadedPhoto {
  id: string
  fileUrl: string
  originalFilename: string
  copies: number
}

export interface CartItem {
  id: string
  productId: number
  productSlug: string
  productName: string
  sizeLabel: string
  aspectRatio: number
  packSize: number
  finish: 'GLOSSY' | 'MATTE'
  withBorder: boolean
  quantity: number
  unitPrice: number
  photos: UploadedPhoto[]
}

export type OrderStatus =
  | 'NEW'
  | 'CONFIRMED'
  | 'IN_PRODUCTION'
  | 'READY'
  | 'COMPLETED'
  | 'CANCELLED'

export interface OrderPhotoDto {
  id: number
  fileUrl: string
  originalFilename: string
  copies: number
  sortOrder: number
}

export interface OrderItemDto {
  id: number
  productId: number
  productName: string
  sizeLabel: string
  packSize: number
  finish: string
  withBorder: boolean
  quantity: number
  unitPrice: number
  lineTotal: number
  photos: OrderPhotoDto[]
}

export interface OrderDto {
  id: number
  orderNumber: string
  customerName: string
  customerPhone: string
  customerEmail: string | null
  deliveryMethod: string
  deliveryAddress: string | null
  comment: string | null
  status: OrderStatus
  totalAmount: number
  createdAt: string
  updatedAt: string
  items: OrderItemDto[]
}

export interface CreateOrderPayload {
  customerName: string
  customerPhone: string
  customerEmail?: string
  deliveryMethod: 'PICKUP' | 'COURIER' | 'SHIPPING'
  deliveryAddress?: string
  comment?: string
  items: {
    productId: number
    packSize: number
    finish: 'GLOSSY' | 'MATTE'
    withBorder: boolean
    quantity: number
    photos: {
      fileUrl: string
      originalFilename: string
      copies: number
    }[]
  }[]
}

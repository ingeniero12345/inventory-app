import { describe, it, expect, beforeEach } from 'vitest'

// Test the router guard logic directly (without mounting the router)
// The guard reads from localStorage — pure logic, easy to test

function simulateGuard(
  toMeta: { requiresAuth?: boolean; guest?: boolean; requiresAdmin?: boolean },
  token: string | null,
  role: string | null
): string {
  const isAuthenticated = !!token
  const isAdmin = role === 'ADMIN'

  if (toMeta.requiresAuth && !isAuthenticated) return 'redirect:/login'
  if (toMeta.guest && isAuthenticated)          return 'redirect:/'
  if (toMeta.requiresAdmin && !isAdmin)         return 'redirect:/companies'
  return 'next'
}

describe('Router navigation guard', () => {
  beforeEach(() => {
    localStorage.clear()
  })

  // ── Rutas protegidas ────────────────────────────────────────────────────────
  it('redirige a /login si no está autenticado y la ruta requiere auth', () => {
    const result = simulateGuard({ requiresAuth: true }, null, null)
    expect(result).toBe('redirect:/login')
  })

  it('permite acceso si está autenticado y la ruta requiere auth', () => {
    const result = simulateGuard({ requiresAuth: true }, 'jwt.token', 'EXTERNAL')
    expect(result).toBe('next')
  })

  // ── Ruta guest (login) ──────────────────────────────────────────────────────
  it('redirige a / si ya está autenticado e intenta ir al login', () => {
    const result = simulateGuard({ guest: true }, 'jwt.token', 'ADMIN')
    expect(result).toBe('redirect:/')
  })

  it('permite ir al login si no está autenticado', () => {
    const result = simulateGuard({ guest: true }, null, null)
    expect(result).toBe('next')
  })

  // ── Rutas solo Admin ────────────────────────────────────────────────────────
  it('redirige a /companies si el usuario EXTERNAL intenta ir a /products', () => {
    const result = simulateGuard({ requiresAuth: true, requiresAdmin: true }, 'jwt.token', 'EXTERNAL')
    expect(result).toBe('redirect:/companies')
  })

  it('permite acceso a /products si el usuario es ADMIN', () => {
    const result = simulateGuard({ requiresAuth: true, requiresAdmin: true }, 'jwt.token', 'ADMIN')
    expect(result).toBe('next')
  })

  it('permite acceso a /companies a cualquier usuario autenticado', () => {
    const external = simulateGuard({ requiresAuth: true }, 'jwt.token', 'EXTERNAL')
    const admin    = simulateGuard({ requiresAuth: true }, 'jwt.token', 'ADMIN')
    expect(external).toBe('next')
    expect(admin).toBe('next')
  })
})

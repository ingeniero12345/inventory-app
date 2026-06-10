import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useAuthStore } from 'src/stores/auth'
import { api } from 'src/boot/axios'

vi.mock('src/boot/axios', () => ({
  api: { post: vi.fn() },
}))

describe('Auth Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
  })

  // ── isAuthenticated ─────────────────────────────────────────────────────────
  it('isAuthenticated es false cuando no hay token', () => {
    const auth = useAuthStore()
    expect(auth.isAuthenticated).toBe(false)
  })

  it('isAuthenticated es true cuando hay token en localStorage', () => {
    localStorage.setItem('token', 'fake.jwt.token')
    const auth = useAuthStore()
    expect(auth.isAuthenticated).toBe(true)
  })

  // ── isAdmin ─────────────────────────────────────────────────────────────────
  it('isAdmin es false cuando el rol es EXTERNAL', () => {
    localStorage.setItem('user', JSON.stringify({ role: 'EXTERNAL', email: 'u@test.com', name: 'User' }))
    const auth = useAuthStore()
    expect(auth.isAdmin).toBe(false)
  })

  it('isAdmin es true cuando el rol es ADMIN', () => {
    localStorage.setItem('user', JSON.stringify({ role: 'ADMIN', email: 'a@test.com', name: 'Admin' }))
    const auth = useAuthStore()
    expect(auth.isAdmin).toBe(true)
  })

  // ── login ───────────────────────────────────────────────────────────────────
  it('login guarda token y usuario en localStorage', async () => {
    const mockResponse = {
      data: {
        data: {
          token: 'jwt.token.123',
          tokenType: 'Bearer',
          email: 'admin@inventory.com',
          name: 'Administrator',
          role: 'ADMIN',
        },
      },
    }
    vi.mocked(api.post).mockResolvedValueOnce(mockResponse)

    const auth = useAuthStore()
    await auth.login({ email: 'admin@inventory.com', password: 'admin123' })

    expect(auth.token).toBe('jwt.token.123')
    expect(auth.user?.role).toBe('ADMIN')
    expect(auth.isAuthenticated).toBe(true)
    expect(auth.isAdmin).toBe(true)
    expect(localStorage.getItem('token')).toBe('jwt.token.123')
  })

  it('login lanza error cuando las credenciales son incorrectas', async () => {
    vi.mocked(api.post).mockRejectedValueOnce({
      response: { status: 401, data: { message: 'Invalid credentials' } },
    })

    const auth = useAuthStore()
    await expect(
      auth.login({ email: 'wrong@test.com', password: 'wrong' })
    ).rejects.toBeDefined()

    expect(auth.isAuthenticated).toBe(false)
    expect(localStorage.getItem('token')).toBeNull()
  })

  // ── logout ──────────────────────────────────────────────────────────────────
  it('logout limpia token, usuario y localStorage', async () => {
    localStorage.setItem('token', 'some.token')
    localStorage.setItem('user', JSON.stringify({ role: 'ADMIN' }))

    const auth = useAuthStore()
    auth.logout()

    expect(auth.token).toBeNull()
    expect(auth.user).toBeNull()
    expect(auth.isAuthenticated).toBe(false)
    expect(localStorage.getItem('token')).toBeNull()
    expect(localStorage.getItem('user')).toBeNull()
  })
})

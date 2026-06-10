import { describe, it, expect, vi, beforeEach } from 'vitest'
import { companyService } from 'src/services'
import { api } from 'src/boot/axios'

vi.mock('src/boot/axios', () => ({
  api: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn(),
  },
}))

const mockCompany = {
  nit: '900123456-1',
  name: 'TechCorp S.A.S',
  address: 'Bogotá',
  phone: '+57 1 234 5678',
}

const mockPageResponse = {
  data: {
    success: true,
    message: 'OK',
    data: {
      content: [mockCompany],
      page: 0,
      size: 10,
      totalElements: 1,
      totalPages: 1,
      last: true,
    },
  },
}

describe('Company Service', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('getAll llama GET /api/companies', async () => {
    vi.mocked(api.get).mockResolvedValueOnce(mockPageResponse)

    const result = await companyService.getAll({ page: 0, size: 10 })

    expect(api.get).toHaveBeenCalledWith('/api/companies', { params: { page: 0, size: 10 } })
    expect(result.data.data.content).toHaveLength(1)
    expect(result.data.data.content[0].nit).toBe('900123456-1')
  })

  it('getAll con búsqueda pasa el parámetro search', async () => {
    vi.mocked(api.get).mockResolvedValueOnce(mockPageResponse)

    await companyService.getAll({ search: 'Tech', page: 0, size: 10 })

    expect(api.get).toHaveBeenCalledWith('/api/companies', {
      params: { search: 'Tech', page: 0, size: 10 },
    })
  })

  it('getById llama GET /api/companies/:nit', async () => {
    vi.mocked(api.get).mockResolvedValueOnce({ data: { data: mockCompany } })

    await companyService.getById('900123456-1')

    expect(api.get).toHaveBeenCalledWith('/api/companies/900123456-1')
  })

  it('create llama POST /api/companies con los datos correctos', async () => {
    vi.mocked(api.post).mockResolvedValueOnce({ data: { data: mockCompany } })

    await companyService.create({
      nit: '900123456-1',
      name: 'TechCorp S.A.S',
      address: 'Bogotá',
      phone: '+57 1 234 5678',
    })

    expect(api.post).toHaveBeenCalledWith('/api/companies', {
      nit: '900123456-1',
      name: 'TechCorp S.A.S',
      address: 'Bogotá',
      phone: '+57 1 234 5678',
    })
  })

  it('update llama PUT /api/companies/:nit', async () => {
    vi.mocked(api.put).mockResolvedValueOnce({ data: { data: mockCompany } })

    await companyService.update('900123456-1', { ...mockCompany, name: 'Nuevo Nombre' })

    expect(api.put).toHaveBeenCalledWith(
      '/api/companies/900123456-1',
      expect.objectContaining({ name: 'Nuevo Nombre' })
    )
  })

  it('delete llama DELETE /api/companies/:nit', async () => {
    vi.mocked(api.delete).mockResolvedValueOnce({ data: { success: true } })

    await companyService.delete('900123456-1')

    expect(api.delete).toHaveBeenCalledWith('/api/companies/900123456-1')
  })
})

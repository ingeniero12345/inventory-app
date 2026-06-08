<template>
  <q-page class="page-container">
    <!-- Header -->
    <div class="row items-center q-mb-lg">
      <div class="col">
        <div class="text-h5 text-weight-bold text-grey-9">
          <q-icon name="business" color="primary" class="q-mr-sm" />Companies
        </div>
        <div class="text-caption text-grey-6">
          {{ authStore.isAdmin ? 'Manage companies' : 'View registered companies' }}
        </div>
      </div>
      <div class="col-auto" v-if="authStore.isAdmin">
        <q-btn color="primary" icon="add" label="New Company" rounded unelevated @click="openDialog()" />
      </div>
    </div>

    <!-- Search -->
    <q-card class="q-mb-md" flat bordered>
      <q-card-section class="q-py-sm">
        <q-input v-model="search" placeholder="Search by name or NIT…" dense outlined clearable debounce="400"
          @update:model-value="loadData(true)">
          <template #prepend><q-icon name="search" /></template>
        </q-input>
      </q-card-section>
    </q-card>

    <!-- Table -->
    <q-card flat bordered>
      <q-table :rows="rows" :columns="columns" row-key="nit" :loading="loading"
        v-model:pagination="pagination" @request="onRequest" flat bordered
        :rows-per-page-options="[10,20,50]" class="sticky-header-table">
        <template #body-cell-actions="props">
          <q-td :props="props">
            <q-btn flat round dense icon="visibility" color="blue" size="sm"
              :aria-label="`View company ${props.row.name}`"
              @click="viewCompany(props.row)">
              <q-tooltip>View</q-tooltip>
            </q-btn>
            <template v-if="authStore.isAdmin">
              <q-btn flat round dense icon="edit" color="orange" size="sm"
                :aria-label="`Edit company ${props.row.name}`"
                @click="openDialog(props.row)" class="q-ml-xs">
                <q-tooltip>Edit</q-tooltip>
              </q-btn>
              <q-btn flat round dense icon="delete" color="red" size="sm"
                :aria-label="`Delete company ${props.row.name}`"
                @click="confirmDelete(props.row)" class="q-ml-xs">
                <q-tooltip>Delete</q-tooltip>
              </q-btn>
            </template>
          </q-td>
        </template>
      </q-table>
    </q-card>

    <!-- Create / Edit Dialog -->
    <q-dialog v-model="dialog" persistent>
      <q-card style="min-width: 480px; border-radius: 16px">
        <q-card-section class="bg-primary text-white" style="border-radius: 16px 16px 0 0">
          <div class="text-h6">{{ editing ? 'Edit Company' : 'New Company' }}</div>
        </q-card-section>

        <q-card-section class="q-pt-lg">
          <q-form @submit="saveCompany" class="q-gutter-md">
            <q-input v-model="form.nit" label="NIT *" outlined :disable="editing"
              :rules="[v => !!v || 'NIT required']" hint="Format: 900123456-1" />
            <q-input v-model="form.name" label="Company Name *" outlined
              :rules="[v => !!v || 'Name required']" />
            <q-input v-model="form.address" label="Address" outlined />
            <q-input v-model="form.phone" label="Phone" outlined />

            <div class="row justify-end q-gutter-sm q-mt-md">
              <q-btn flat label="Cancel" v-close-popup />
              <q-btn type="submit" color="primary" :label="editing ? 'Update' : 'Create'"
                :loading="saving" unelevated rounded />
            </div>
          </q-form>
        </q-card-section>
      </q-card>
    </q-dialog>
  </q-page>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useQuasar } from 'quasar'
import { useAuthStore } from 'src/stores/auth'
import { companyService } from 'src/services'
import type { Company } from 'src/types'

const $q = useQuasar()
const authStore = useAuthStore()

const rows = ref<Company[]>([])
const loading = ref(false)
const saving = ref(false)
const dialog = ref(false)
const editing = ref(false)
const search = ref('')

const pagination = ref({ page: 1, rowsPerPage: 10, rowsNumber: 0 })

const form = reactive({ nit: '', name: '', address: '', phone: '' })

const columns = [
  { name: 'nit', label: 'NIT', field: 'nit', align: 'left' as const, sortable: true },
  { name: 'name', label: 'Company Name', field: 'name', align: 'left' as const, sortable: true },
  { name: 'address', label: 'Address', field: 'address', align: 'left' as const },
  { name: 'phone', label: 'Phone', field: 'phone', align: 'left' as const },
  { name: 'actions', label: 'Actions', field: 'actions', align: 'center' as const },
]

async function loadData(reset = false) {
  if (reset) pagination.value.page = 1
  loading.value = true
  try {
    const { data } = await companyService.getAll({
      search: search.value || undefined,
      page: pagination.value.page - 1,
      size: pagination.value.rowsPerPage,
    })
    rows.value = data.data.content
    pagination.value.rowsNumber = data.data.totalElements
  } finally { loading.value = false }
}

function onRequest(props: any) {
  pagination.value = props.pagination
  loadData()
}

function openDialog(company?: Company) {
  editing.value = !!company
  if (company) { Object.assign(form, company) }
  else { form.nit = ''; form.name = ''; form.address = ''; form.phone = '' }
  dialog.value = true
}

function viewCompany(company: Company) {
  $q.dialog({
    title: company.name,
    message: `NIT: ${company.nit}<br>Address: ${company.address || '-'}<br>Phone: ${company.phone || '-'}`,
    html: true,
  })
}

async function saveCompany() {
  saving.value = true
  try {
    if (editing.value) {
      await companyService.update(form.nit, form)
      $q.notify({ type: 'positive', message: 'Company updated successfully!' })
    } else {
      await companyService.create(form)
      $q.notify({ type: 'positive', message: 'Company created successfully!' })
    }
    dialog.value = false
    loadData()
  } catch (e: any) {
    $q.notify({ type: 'negative', message: e?.response?.data?.message || 'Error saving company' })
  } finally { saving.value = false }
}

function confirmDelete(company: Company) {
  $q.dialog({
    title: 'Delete Company',
    message: `Are you sure you want to delete <b>${company.name}</b>?`,
    html: true, cancel: true, persistent: true,
  }).onOk(async () => {
    try {
      await companyService.delete(company.nit)
      $q.notify({ type: 'positive', message: 'Company deleted.' })
      loadData()
    } catch {
      $q.notify({ type: 'negative', message: 'Could not delete company.' })
    }
  })
}

onMounted(() => loadData())
</script>

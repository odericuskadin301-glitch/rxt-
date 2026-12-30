import { onMounted, reactive, ref } from 'vue'

/** 通用分页列表：统一 loading / error / 空态，供各业务页复用。 */
export function useList(fetcher, initial = {}) {
  const rows = ref([])
  const total = ref(0)
  const loading = ref(false)
  const error = ref('')
  const query = reactive({ pageNum: 1, pageSize: 10, ...initial })

  async function load() {
    loading.value = true
    error.value = ''
    try {
      const data = await fetcher({ ...query })
      rows.value = Array.isArray(data) ? data : (data?.list || [])
      total.value = Array.isArray(data) ? data.length : Number(data?.total || 0)
    } catch (e) {
      error.value = e?.message || '加载失败，请稍后重试'
      rows.value = []
      total.value = 0
    } finally {
      loading.value = false
    }
  }

  function search(extra = {}) {
    Object.assign(query, extra)
    query.pageNum = 1
    return load()
  }
  function page(n) {
    query.pageNum = n
    return load()
  }
  function reset(extra = {}) {
    Object.keys(query).forEach((k) => {
      if (!(k in extra) && !['pageNum', 'pageSize'].includes(k)) delete query[k]
    })
    return search(extra)
  }

  onMounted(load)
  return { rows, total, loading, error, query, load, search, page, reset }
}

export default useList

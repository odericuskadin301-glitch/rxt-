<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import { cartApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const router = useRouter()
const rows = ref([])
const loading = ref(true)
const selected = ref([])

async function load() {
  loading.value = true
  try {
    const data = await cartApi.list()
    rows.value = Array.isArray(data) ? data : []
    selected.value = rows.value.filter((r) => r.checked).map((r) => r.id)
  } catch (e) { toast(e.message || '购物车加载失败', 'error') } finally { loading.value = false }
}
async function update(item, extra) {
  try {
    await cartApi.update(item.id, { quantity: item.quantity, checked: item.checked, ...extra })
  } catch (e) { toast(e.message, 'error'); load() }
}
async function remove(id) {
  try { await cartApi.remove(id); toast('已移除', 'success'); load() } catch (e) { toast(e.message, 'error') }
}
async function clearSelected() {
  if (!selected.value.length) return
  if (!window.confirm(`确定删除选中的 ${selected.value.length} 项商品？`)) return
  try { await cartApi.batchRemove(selected.value); toast('已删除', 'success'); load() } catch (e) { toast(e.message, 'error') }
}
const total = computed(() => rows.value.filter((r) => selected.value.includes(r.id)).reduce((s, r) => s + Number(r.price || 0) * Number(r.quantity || 0), 0))
function checkout() {
  if (!selected.value.length) return toast('请先选择要结算的商品', 'error')
  router.push({ path: '/me/checkout', query: { ids: selected.value.join(',') } })
}
onMounted(load)
</script>

<template>
  <div>
    <PageHead eyebrow="SHOPPING CART" title="购物车" desc="确认商品与数量后即可下单。">
      <template #actions>
        <button class="ba-button ba-button--secondary ba-button--sm" type="button" :disabled="!selected.length" @click="clearSelected">删除选中</button>
      </template>
    </PageHead>

    <EmptyState v-if="!loading && !rows.length" title="购物车是空的" desc="去货源大厅挑选优质农产品吧。">
      <router-link class="ba-button ba-button--sm" to="/goods">去逛逛</router-link>
    </EmptyState>
    <template v-else>
      <div class="wb-table-wrap">
        <table class="wb-table">
          <thead><tr><th>选择</th><th>商品</th><th>单价</th><th>数量</th><th>小计</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="item in rows" :key="item.id">
              <td><label class="ba-check"><input v-model="selected" type="checkbox" :value="item.id" @change="update(item, { checked: selected.includes(item.id) })" /><span class="ba-check__box"></span></label></td>
              <td>
                <div style="display:flex;gap:12px;align-items:center">
                  <div class="wb-cover" style="width:60px;height:50px;font-size:.8rem;flex:none"><img v-if="item.coverUrl" :src="item.coverUrl" :alt="item.title" /><span v-else>图</span></div>
                  <div><span class="wb-table__strong">{{ item.title }}</span><span class="wb-table__sub">{{ item.valid === false ? '商品已失效' : '可结算' }}</span></div>
                </div>
              </td>
              <td class="num">¥{{ item.price }}</td>
              <td><input v-model.number="item.quantity" class="ba-input" type="number" min="1" :max="item.stock" style="width:86px;min-height:36px" @change="update(item, { quantity: Number(item.quantity) })" /></td>
              <td class="num">¥{{ (Number(item.price || 0) * Number(item.quantity || 0)).toFixed(2) }}</td>
              <td><button class="ba-button ba-button--sm ba-button--flat" type="button" @click="remove(item.id)">删除</button></td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="wb-section" style="display:flex;align-items:center;justify-content:space-between;gap:16px;flex-wrap:wrap">
        <div>已选 <strong>{{ selected.length }}</strong> 项，合计 <span class="wb-price">¥ {{ total.toFixed(2) }}</span></div>
        <button class="ba-button ba-button--accent" type="button" @click="checkout">去结算</button>
      </div>
    </template>
  </div>
</template>

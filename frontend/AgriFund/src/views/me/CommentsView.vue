<script setup>
import { ref } from 'vue'
import PageHead from '@/components/PageHead.vue'
import EmptyState from '@/components/EmptyState.vue'
import DataPager from '@/components/DataPager.vue'
import { useList } from '@/composables/useList'
import { commentApi } from '@/api/resources'
import { toast } from '@/composables/useToast'

const targetType = ref('')
const list = useList((p) => {
  const params = { ...p }
  if (targetType.value) params.targetType = targetType.value
  return commentApi.myPage(params)
})
function filter(v) { targetType.value = v; list.search({ targetType: v || undefined }) }
async function remove(c) {
  if (!window.confirm('确定删除该评论？')) return
  try { await commentApi.remove(c.id); toast('已删除', 'success'); list.load() } catch (e) { toast(e.message, 'error') }
}
const TARGET = { goods: '货源', demand: '求购', knowledge: '知识', qa: '问答' }
const link = (c) => `/${TARGET[c.targetType] === '货源' ? 'goods' : TARGET[c.targetType] === '求购' ? 'demands' : TARGET[c.targetType] === '知识' ? 'knowledge' : 'qa'}/${c.targetId}`
</script>

<template>
  <div>
    <PageHead eyebrow="MY COMMENTS" title="我的评论" desc="查看与管理你发表过的评论。" />
    <div class="wb-tabs-line" role="tablist" aria-label="评论类型">
      <button v-for="t in [{v:'',l:'全部'},{v:'goods',l:'货源'},{v:'demand',l:'求购'},{v:'knowledge',l:'知识'},{v:'qa',l:'问答'}]" :key="t.v" type="button" role="tab" :aria-selected="targetType === t.v" @click="filter(t.v)">{{ t.l }}</button>
    </div>
    <EmptyState v-if="!list.loading.value && !list.rows.value.length" :desc="list.error.value || '还没有发表评论。'" />
    <div v-else class="wb-cards">
      <article v-for="c in list.rows.value" :key="c.id" class="wb-article">
        <div class="wb-article__meta"><span class="wb-tag-soft">{{ TARGET[c.targetType] || c.targetType }}</span><span>{{ c.createdAt }}</span></div>
        <p>{{ c.content }}</p>
        <div class="wb-article__foot">
          <router-link class="ba-button ba-button--secondary ba-button--sm" :to="link(c)">查看原文</router-link>
          <button class="ba-button ba-button--sm ba-button--flat" type="button" @click="remove(c)">删除</button>
        </div>
      </article>
    </div>
    <DataPager :total="list.total.value" :page-num="list.query.pageNum" :page-size="list.query.pageSize" @update:page-num="list.page" />
  </div>
</template>

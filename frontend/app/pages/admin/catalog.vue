<script setup lang="ts">
definePageMeta({ layout: 'admin', middleware: 'admin' })
useHead({ title: 'Catálogo · Admin' })
const { data, onlyRemoved, courses } = await useAdminCatalog()
</script>

<template lang="pug">
.gradua-admin-page.space-y-4
  h1.admin-title Catálogo
  p.admin-lead(v-if="data")
    | Versão {{ data.version?.version ?? '—' }} · {{ data.courses.length }} cursos · {{ data.removedComponents }} cadeiras fora do catálogo
  label.chip.inline-flex.items-center.gap-2
    input.sr-only(v-model="onlyRemoved" type="checkbox")
    | Só o que saiu do catálogo
  .admin-table-wrap
    table.admin-table
      thead
        tr
          th Curso
          th Instituição
          th Estruturas
      tbody
        tr(v-for="course in courses" :key="course.slug")
          td
            NuxtLink(class="text-brand hover:underline" :to="`/old/courses/${course.slug}`") {{ course.name }}
            .admin-muted {{ course.slug }}
            span.admin-tag.is-bad(v-if="course.removedAt") fora desde {{ formatDate(course.removedAt) }}
          td {{ course.institution }} · {{ course.campus }}
          td
            .admin-actions
              span.admin-tag(
                v-for="cu in course.curricula" :key="cu.code"
                :class="{ 'is-ok': cu.current && !cu.removedAt, 'is-bad': cu.removedAt }"
                :title="cu.removedAt ? 'Fora do catálogo' : cu.current ? 'Atual' : ''"
              ) {{ cu.code }}
</template>

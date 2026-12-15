<script setup lang="ts">
// Endereço antigo do passo a passo: tudo vai para o /app/new, mantendo a query de "Planejar este curso".
definePageMeta({ redirect: to => ({ path: '/app/new', query: to.query }) })
</script>

<template lang="pug">
div
</template>

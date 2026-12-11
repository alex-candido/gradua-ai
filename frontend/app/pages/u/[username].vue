<template lang="pug">
SitePlannedPage(
  title="Perfil" route="/u/:username"
  summary="O perfil público de quem escolher mostrar: o curso e o quanto já andou, no nível que a pessoa autorizar."
  :sections="['Nome, curso e universidade', 'Progresso e formatura prevista (se a pessoa permitir)', 'Plano semestre a semestre (se a pessoa permitir)']")
</template>

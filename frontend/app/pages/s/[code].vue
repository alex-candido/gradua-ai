<template lang="pug">
SitePlannedPage(
  title="Plano compartilhado" route="/s/:code"
  summary="Um plano que alguém compartilhou por link, só para ver: o progresso, a formatura prevista e os semestres, sem dados pessoais."
  :sections="['Curso, progresso e formatura prevista', 'Linha do tempo dos semestres, só leitura', 'Chamada “Faça o seu plano”']")
</template>

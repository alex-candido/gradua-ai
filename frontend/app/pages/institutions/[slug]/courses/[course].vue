<template lang="pug">
SitePlannedPage(
  title="O curso" route="/institutions/:slug/courses/:course"
  summary="O curso por inteiro, só para consulta: a estrutura curricular, semestre a semestre, com as cadeiras e os pré-requisitos. Daqui sai o botão para planejar."
  :sections="['Herói com o nome, o campus, o grau, o turno e a duração', 'Números do curso: carga total, obrigatórias, optativas e atividades', 'Os semestres com as cadeiras e a escolha da estrutura curricular', 'Optativas e trilhas', 'Folha da cadeira: o que exige e o que libera', 'Botão “Planejar este curso”, que abre o criar o plano já no passo 3']")
</template>

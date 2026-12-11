<template lang="pug">
SitePlannedPage(
  title="A universidade" route="/institutions/:slug"
  summary="A página de cada universidade: quem ela é e todos os cursos que o Gradua Aí já tem dela, para a pessoa achar o seu e começar o plano."
  :sections="['Herói com a sigla, o nome, a cidade e o número de cursos', 'Busca de cursos com filtro por campus, grau e turno', 'Lista de cursos em cartões (campus, turno, semestres, carga horária)', 'Sobre a universidade e de onde vêm os dados', 'Chamada para começar o plano']")
</template>

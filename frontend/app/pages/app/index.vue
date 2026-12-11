<template lang="pug">
SitePlannedPage(
  title="Meu curso" route="/app" access="account"
  summary="O coração do app: onde a pessoa está no curso, quando se forma e o que fazer agora. Tocar numa cadeira ajusta o plano."
  :sections="['Barra do app com o curso e o menu da conta', 'Situação do curso: anel de progresso e formatura prevista', 'Pendência do momento (confirmar matrícula, “Como foi?”)', 'Linha do tempo dos semestres, do passado ao último', 'Folha da cadeira: fixar, adiar, tirar, marcar como feita', 'Modo “E se?” para testar cenários e compartilhar o plano']")
</template>

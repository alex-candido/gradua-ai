<script setup lang="ts">
import { CircleCheck } from '@lucide/vue'
</script>

<template lang="pug">
SiteSectionPage(section="transparency" title="Privacidade" lead="O Gradua Aí guarda só o que precisa para montar e manter o seu plano.")
  section.section-band
    SiteContainer.section-band-stack
      section.section-block
        h2.section-h2 Em resumo
        ul.section-summary
          li
            CircleCheck
            div
              strong Só o necessário
              span Nome, e-mail e o que você informa sobre o curso.
          li
            CircleCheck
            div
              strong Você no controle
              span Baixe tudo ou exclua a conta quando quiser, em Configurações → Conta.
          li
            CircleCheck
            div
              strong Sem rastreamento
              span Sem anúncios, sem pixels e sem venda de dados.
      section.section-block
        h2.section-h2 O que guardamos
        ul.section-text
          li #[strong Conta:] nome e e-mail. A senha fica guardada só embaralhada, de um jeito que ninguém consegue ler. Se você entra pelo Google, guardamos também o identificador da sua conta Google.
          li #[strong Aceites:] qual documento você aceitou, a versão, a data e o endereço IP do aceite.
          li #[strong Curso e plano:] universidade, curso, estrutura, semestre de ingresso, cadeiras feitas, horas de atividades, preferências (trilha, carga, limite) e os ajustes que você fizer nas cadeiras.
          li #[strong Rascunho sem conta:] as respostas do passo a passo, ligadas a um cookie deste navegador, sem nome nem e-mail. Rascunho parado há mais de 30 dias é apagado.
          li #[strong Registros de segurança:] ações importantes, como excluir ou resgatar a conta, sem guardar o conteúdo delas.
      section.section-block
        h2.section-h2 Para que usamos
        p.section-text
          | Para calcular e guardar o seu plano, para você entrar e manter a conta segura, e para os e-mails da conta
          | (confirmar o e-mail e criar uma nova senha). Também contamos quantas pessoas começam e quantas salvam um plano,
          | sem identificar ninguém.
      section.section-block
        h2.section-h2 Com quem compartilhamos
        p.section-text Não vendemos nem cedemos os seus dados. Usamos três serviços:
        ul.section-text
          li o Google, só se você escolher entrar com ele;
          li o Resend, que envia os e-mails da conta;
          li a hospedagem, que pode registrar dados técnicos de acesso (IP, navegador, horário) por um período limitado, para segurança e diagnóstico.
      section.section-block
        h2.section-h2 Seus direitos
        ul.section-text
          li #[strong Baixar os seus dados:] um arquivo JSON com tudo, em Configurações → Conta.
          li #[strong Corrigir:] nome e senha, em Configurações.
          li #[strong Excluir a conta:] a conta sai do ar na hora. Por 30 dias você pode mudar de ideia: basta entrar de novo e escolher "Manter minha conta". Depois disso, a conta é apagada de vez, com os cursos, o histórico e os planos.
      section.section-block
        h2.section-h2 Mudanças nesta página
        p.section-text Quando esta política mudar, avisamos e pedimos o seu aceite de novo antes de você continuar usando a conta.
</template>

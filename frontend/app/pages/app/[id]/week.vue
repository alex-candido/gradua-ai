<template lang="pug">
SitePlannedPage(
  title="Minha semana" route="/app/<curso>/week" access="account"
  summary="A grade de horários do semestre atual, montada com as cadeiras do plano, para ver choques antes da matrícula."
  :sections="['Grade de segunda a sábado com as cadeiras do semestre', 'Colar o código de horário do SIGAA (como 24M12) com prévia', 'Choques de horário destacados', 'Sala e professor opcionais em cada cadeira']")
</template>

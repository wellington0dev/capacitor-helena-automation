# Instalação, permissões e integração

## Capacitor Android

O plugin segue o formato Android de plugins Capacitor 8 (`android/build.gradle`, `@CapacitorPlugin`, `registerPlugin`). Na aplicação host, inclua a dependência local, faça build do TypeScript e sincronize:

```bash
npm run build
npm install ../capacitor-helena-automation
npx cap sync android
```

O módulo nativo herda as versões compile/min/target SDK do host quando disponíveis. Gradle do plugin tem defaults compatíveis com Capacitor 8.

## Permissões

`device.status` não pede permissão: modelo, versão Android, ABI e nível estimado de bateria usam APIs públicas. Não há solicitação de acesso amplo a arquivos.

`automation.schedule` e `automation.cancel` implementam lembretes pontuais locais. No Android 13+, `scheduleReminder` exige `POST_NOTIFICATIONS`. Use `HelenaAutomation.requestPermission({ permissionId: 'notifications.post' })` para apresentar a solicitação nativa ao usuário; se negada, o agendamento falha com `NOTIFICATION_PERMISSION_REQUIRED`. Não conceda permissões via ADB.

`notifications.observe` continua indisponível e não inicia `NotificationListenerService`.

## Compatibilidade

Somente Android nativo disponibiliza essas operações. A implementação Web não tenta inferir acesso ao dispositivo nem fingir resultado.

## Lembretes pontuais

`scheduleReminder({ id, title, body, at })` aceita um identificador estável (1–128 caracteres de letras, números, ponto, sublinhado, dois-pontos ou hífen), título (1–100), corpo (1–500) e timestamp ISO-8601 futuro. O mesmo ID substitui o lembrete pendente anterior. `listReminders()` retorna os lembretes pendentes e `cancelReminder({ id })` cancela/remova um lembrete pendente.

O trabalho é persistido pelo WorkManager, mas a entrega é aproximada e pode atrasar por economia de bateria ou políticas do fabricante. Não é um alarme exato. Notificação entregue remove o lembrete da lista.

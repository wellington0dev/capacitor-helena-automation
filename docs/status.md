# Estado e roadmap

## Implementado na 0.1.0

- Plugin modular TypeScript/Kotlin para Capacitor 8.6.2.
- Registry enumera os 12 IDs do contrato; `device.status`, `automation.schedule` e `automation.cancel` estão disponíveis.
- `device.status/getStatus` retorna modelo, fabricante, versão/API, ABI e bateria.
- Resultados/IDs de operação persistidos em SharedPreferences do sandbox privado, gravação síncrona, deduplicação, limite 100 e retenção de 30 dias.
- Web fallback explícito; outras ações falham tipadamente.

## Não implementado (não declarar disponível)

- SAF (seleção, listagem, leitura, cópia, movimentação, organização).
- `NotificationListenerService`.
- Motor de gatilhos/condições/ações genérico e CRUD de automações.
- Abertura de apps e compartilhamento recebido.
- Criptografia autenticada para conteúdo privado; a operação disponível só grava metadados não secretos.
- Automações CRUD, histórico, execução ou cancelamento assíncrono.
- Evento nativo de progresso; o envelope de operação mantém IDs e estados compatíveis com futura correlação por RemoteOperation/BackgroundTask/AgentRun sem implementar transporte.

## Lembretes locais pontuais

- API Android: `scheduleReminder`, `listReminders` e `cancelReminder`; armazenamento privado e trabalho único via WorkManager.
- Horário ISO-8601 futuro obrigatório; ID de 1–128 caracteres permitidos, título de 1–100 e corpo de 1–500.
- WorkManager é persistente, mas a execução ocorre em horário aproximado e pode ser atrasada pelas políticas de bateria do Android; não substitui alarme de precisão.
- Android 13+ exige `POST_NOTIFICATIONS` concedida pelo usuário nas configurações do app. Sem ela, o plugin recusa agendar; não concede permissões por ADB.
- Canal de notificação próprio “Lembretes”; itens são removidos da lista pendente após execução.
- A implementação está aguardando validação física de permissão, entrega e cancelamento no SM-A145M.

## Verificação no ambiente

- Projeto/pacote npm: nome consultado e não encontrado no registry público em 30/11/2026.
- Capacitor no Helena Web v3: 8.6.2.
- Dispositivo ADB: Samsung SM-A145M, Android 15 / API 35, arm64-v8a, conexão USB `device`.
- Nenhuma permissão especial foi concedida por ADB.
- `:helena-automation:connectedDebugAndroidTest`: 3 testes passaram no SM-A145M / Android 15 (registry, execução/persistência/deduplicação e rejeições).
- O app `com.helenai.zerodev` foi atualizado com `adb install -r`; assinatura debug do APK candidato conferiu com a instalação existente, preservando os dados.
- Smoke test autenticado na página Automações: 1 capacidade disponível; `device.status/getStatus` executado pelo botão e gravado como `succeeded` em `2026-12-01T01:21:36.942376Z`. Resultado visual: Samsung SM-A145M, Android 15, bateria 100%.
- Nenhuma permissão especial foi concedida e nenhuma ação destrutiva foi executada.

## Próximos passos

1. Validar agendamento, notificação e cancelamento de lembrete no SM-A145M com permissão concedida manualmente.
2. Implementar SAF com cópia não destrutiva e URI grants.
3. Implementar observação de notificações somente após definir fluxo opt-in e histórico mínimo.
4. Criar CRUD de automações apenas quando houver gatilhos/ações executáveis reais.
5. Acrescentar testes instrumentados e integração Helena após cada capacidade.

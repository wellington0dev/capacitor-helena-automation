# Testes e verificação Android

## Host de teste isolado

O projeto `example/android` é um host de teste dedicado com ID `com.helena.automation.example`; seus testes instrumentados usam o sandbox do próprio host. Não instala, atualiza, limpa ou remove o app principal `com.helenai.zerodev`.

```bash
adb devices -l
cd example/android
./gradlew :helena-automation:assembleDebugAndroidTest
./gradlew :helena-automation:connectedDebugAndroidTest
```

Não use `pm clear`, `uninstall`, `reboot`, `grant` de permissões especiais ou acesso a dados do app principal. O teste instrumentado limpa somente a chave SharedPreferences de seu host sintético `com.helena.automation.example` para verificar persistência e deduplicação.

## Cobertura atual

- Unitários JS: fallback Web não inventa capacidades e rejeita operações Android/CRUD com `UNAVAILABLE`.
- Instrumentados Android: registry de 12 IDs com apenas `device.status` disponível; execução real da leitura de status; persistência/deduplicação; rejeição de operação planejada e argumentos fora do contrato.
- Testes Angular: serviço encapsulador fica inerte fora do Android.
- Validação física concluída em 2026-12-01: `:helena-automation:connectedDebugAndroidTest` passou com 3 testes no Samsung SM-A145M / Android 15.
- Smoke test concluído no app Helena autenticado: tocar em “Consultar status do dispositivo” retornou Samsung SM-A145M, Android 15, bateria 100%; o registro local da operação terminou em `succeeded`.
- Falha de toolchain/licença não conta como teste executado; registre somente resultados observados no aparelho.
- Lembretes: `ReminderValidatorTest` cobre campos obrigatórios, formato ISO-8601, datas passadas e horário futuro; o teste instrumentado cobre persistência e remoção do armazenamento local. A entrega da notificação deve ser confirmada no aparelho com permissão aprovada pelo usuário.
- A sessão anterior executou os testes unitários e 4 testes instrumentados no SM-A145M com sucesso. Após reinicialização do ambiente, o JDK 21 temporário deixou de existir; as últimas alterações de permissionamento ainda precisam de nova compilação e execução Android.

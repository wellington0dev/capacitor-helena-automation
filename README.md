# @helena/capacitor-automation

Plugin Capacitor 8 para operações locais Android, sem backend, credenciais ou dependência da aplicação Helena.

> **0.1.0 — fundação Android.** `device.status/getStatus` e lembretes locais pontuais via WorkManager (`scheduleReminder`, `listReminders`, `cancelReminder`) estão disponíveis. As demais capacidades permanecem indisponíveis.

## Requisitos e instalação local

- Capacitor `>=8 <9` (validado contra **8.6.2**).
- Android minSdk 24, compileSdk 36, toolchain Kotlin 2.2.20 / AGP 8.13.0 / Gradle 8.14.3 e JDK 21 (exigido pelo runtime Capacitor Android 8).
- Node 20+.

```bash
npm run build
npm install ../capacitor-helena-automation
npx cap sync android
```

O projeto Android host deve incluir o módulo gerado pelo `cap sync`. Desenvolvimento no monorepo pode usar `file:../capacitor-helena-automation`; o pacote npm ainda não foi publicado. Consulte [instalação e permissões](docs/installation.md).

## Uso

```ts
import { HelenaAutomation } from '@helena/capacitor-automation';

const { capabilities } = await HelenaAutomation.getCapabilities();
const statusCapability = capabilities.find(c => c.id === 'device.status');
if (statusCapability?.available) {
  const operation = await HelenaAutomation.execute({
    operationId: crypto.randomUUID(),
    capabilityId: 'device.status',
    operation: 'getStatus',
  });
  console.log(operation.result); // modelo, Android, ABI e percentual da bateria
}
```

No Android, solicite permissão de notificação quando necessário e crie um lembrete local:

```ts
await HelenaAutomation.requestPermission({ permissionId: 'notifications.post' });
const { reminder } = await HelenaAutomation.scheduleReminder({
  id: crypto.randomUUID(),
  title: 'Pausa',
  body: 'Hora de fazer uma pausa.',
  at: new Date(Date.now() + 10 * 60_000).toISOString(),
});
```

O horário do WorkManager é aproximado, não exato. Consulte a lista com `listReminders()` ou cancele por ID com `cancelReminder({ id })`. No Android 13+, a permissão precisa ser aprovada pelo usuário.

Repetir um `operationId` devolve o resultado persistido sem reexecutar a operação (se reutilizado com outra operação, falha com `OPERATION_ID_CONFLICT`). O histórico mantém no máximo 100 metadados recentes por 30 dias no armazenamento privado do app. Não são persistidos conteúdo de arquivos, notificações, tokens ou segredos.

Na Web/Electron, `getCapabilities()` retorna lista vazia e operações Android rejeitam explicitamente com `UNAVAILABLE`; isso não é simulação nativa.

## Contrato seguro

- Nenhum shell ou código arbitrário.
- Executor de operações aceita somente `device.status/getStatus`; lembretes usam API tipada separada.
- Operações não implementadas rejeitam com `UNSUPPORTED_OPERATION`.
- IDs das capacidades planejadas permanecem indisponíveis até existir implementação real e teste correspondente.
- Cancelamento não se aplica à operação síncrona disponível e rejeita explicitamente.

## Desenvolvimento

```bash
npm ci
npm test
npm run build
cd example/android
./gradlew :helena-automation:testDebugUnitTest :helena-automation:assembleDebug :helena-automation:assembleDebugAndroidTest
```

Visão atual e etapas pendentes: [docs/status.md](docs/status.md). A pasta `example/android` é o host Android mínimo para validar o AAR. Procedimento e limites dos testes estão em [docs/testing.md](docs/testing.md).

## GitHub e distribuição

O código-fonte está em `https://github.com/wellington0dev/capacitor-helena-automation.git`.
O repositório GitHub está atualmente **privado**; o pacote tem licença MIT e
`publishConfig.access=public`, mas não foi publicado no npm. Antes de alterar
a visibilidade, revise também os metadados de autoria do commit, que incluem
um endereço de e-mail pessoal.

# Integração mínima

```ts
import { HelenaAutomation } from '@helena/capacitor-automation';

const { capabilities } = await HelenaAutomation.getCapabilities();
const status = capabilities.find(({ id }) => id === 'device.status');
if (status?.available) {
  const result = await HelenaAutomation.execute({
    operationId: crypto.randomUUID(),
    capabilityId: 'device.status',
    operation: 'getStatus',
  });
  console.log(result.result);
}
```

Este exemplo não inclui UI Angular nem autenticação. O app host decide como apresentar permissões, eventos ou transportar resultados.

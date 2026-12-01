import test from 'node:test';
import assert from 'node:assert/strict';
import { HelenaAutomationWeb } from '../dist/web.js';

test('web fallback does not simulate Android capabilities', async () => {
  const plugin = new HelenaAutomationWeb();
  assert.deepEqual(await plugin.getCapabilities(), { capabilities: [] });
  await assert.rejects(() => plugin.execute({
    operationId: 'test', capabilityId: 'device.status', operation: 'getStatus',
  }), error => error.code === 'UNAVAILABLE');
});

test('web fallback reports unsupported automation API rather than succeeding', async () => {
  const plugin = new HelenaAutomationWeb();
  await assert.rejects(() => plugin.createAutomation({}), error => error.code === 'UNAVAILABLE');
  await assert.rejects(() => plugin.listAutomations(), error => error.code === 'UNAVAILABLE');
  await assert.rejects(() => plugin.getAutomationHistory(), error => error.code === 'UNAVAILABLE');
});

test('web fallback reports reminder operations as unavailable', async () => {
  const plugin = new HelenaAutomationWeb();
  await assert.rejects(
    () => plugin.scheduleReminder({ id: 'test', title: 'Test', body: 'Body', at: new Date().toISOString() }),
    error => error.code === 'UNAVAILABLE',
  );
  await assert.rejects(() => plugin.listReminders(), error => error.code === 'UNAVAILABLE');
  await assert.rejects(() => plugin.cancelReminder({ id: 'test' }), error => error.code === 'UNAVAILABLE');
});

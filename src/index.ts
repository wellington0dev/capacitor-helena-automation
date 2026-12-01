import { registerPlugin } from '@capacitor/core';
import type { HelenaAutomationPlugin } from './definitions.js';

const HelenaAutomation = registerPlugin<HelenaAutomationPlugin>('HelenaAutomation', {
  web: () => import('./web.js').then((m) => new m.HelenaAutomationWeb()),
});

export * from './definitions.js';
export { HelenaAutomation };

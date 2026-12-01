import { WebPlugin } from '@capacitor/core';
import { HelenaAutomationError } from './definitions.js';
import type {
  AutomationDefinition,
  AutomationHistory,
  AutomationUpdate,
  Capability,
  ExecuteOperation,
  HelenaAutomationPlugin,
  OperationRecord,
  PermissionInfo,
  RequestPermissionOptions,
  LocalReminder,
  ScheduleReminderOptions,
} from './definitions.js';

/** Explicit web fallback: reports Android-only capabilities unavailable and rejects operations. */
export class HelenaAutomationWeb extends WebPlugin implements HelenaAutomationPlugin {
  async getCapabilities(): Promise<{ capabilities: Capability[] }> { return { capabilities: [] }; }
  async getPermissions(): Promise<{ permissions: PermissionInfo[] }> { return { permissions: [] }; }
  async requestPermission(_options: RequestPermissionOptions): Promise<PermissionInfo> { throw this.rejectUnavailable('requestPermission'); }
  async execute(_operation: ExecuteOperation): Promise<OperationRecord> { throw this.rejectUnavailable('execute'); }
  async getOperationStatus(_options: { operationId: string }): Promise<{ operation: OperationRecord }> { throw this.rejectUnavailable('getOperationStatus'); }
  async cancelOperation(_options: { operationId: string }): Promise<{ operation: OperationRecord }> { throw this.rejectUnavailable('cancelOperation'); }
  async listAutomations(): Promise<{ automations: AutomationDefinition[] }> { throw this.rejectUnavailable('listAutomations'); }
  async createAutomation(_automation: Omit<AutomationDefinition, 'id' | 'createdAt' | 'updatedAt'>): Promise<{ automation: AutomationDefinition }> { throw this.rejectUnavailable('createAutomation'); }
  async updateAutomation(_options: { id: string; changes: AutomationUpdate }): Promise<{ automation: AutomationDefinition }> { throw this.rejectUnavailable('updateAutomation'); }
  async deleteAutomation(_options: { id: string }): Promise<void> { throw this.rejectUnavailable('deleteAutomation'); }
  async enableAutomation(_options: { id: string }): Promise<{ automation: AutomationDefinition }> { throw this.rejectUnavailable('enableAutomation'); }
  async disableAutomation(_options: { id: string }): Promise<{ automation: AutomationDefinition }> { throw this.rejectUnavailable('disableAutomation'); }
  async getAutomationHistory(_options?: { id?: string; limit?: number }): Promise<{ history: AutomationHistory[] }> { throw this.rejectUnavailable('getAutomationHistory'); }
  async scheduleReminder(_options: ScheduleReminderOptions): Promise<{ reminder: LocalReminder }> { throw this.rejectUnavailable('scheduleReminder'); }
  async listReminders(): Promise<{ reminders: LocalReminder[] }> { throw this.rejectUnavailable('listReminders'); }
  async cancelReminder(_options: { id: string }): Promise<void> { throw this.rejectUnavailable('cancelReminder'); }

  private rejectUnavailable(method: string): Error {
    return new HelenaAutomationError('UNAVAILABLE', `${method} is not available outside Android.`);
  }
}

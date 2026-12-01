export type PermissionState = 'granted' | 'denied' | 'prompt' | 'unsupported';
export type AutomationErrorCode =
  | 'UNAVAILABLE' | 'UNSUPPORTED_PERMISSION' | 'UNSUPPORTED_OPERATION'
  | 'INVALID_OPERATION_ID' | 'INVALID_ARGUMENTS' | 'OPERATION_ID_CONFLICT'
  | 'PERSISTENCE_FAILED' | 'NOT_FOUND' | 'OPERATION_FAILED';

export class HelenaAutomationError extends Error {
  constructor(readonly code: AutomationErrorCode, message: string) {
    super(message);
    this.name = 'HelenaAutomationError';
  }
}
export type CapabilityId =
  | 'device.status' | 'files.list' | 'files.read' | 'files.copy' | 'files.move'
  | 'files.organize' | 'notifications.observe' | 'notifications.post'
  | 'automation.schedule' | 'automation.cancel' | 'apps.open' | 'share.receive';

export interface Capability {
  id: CapabilityId;
  version: number;
  available: boolean;
  requiredPermissions: string[];
  grantedPermissions: string[];
  restrictions: string[];
  operations: string[];
}

export interface PermissionInfo { id: string; state: PermissionState; rationale?: string }
export interface RequestPermissionOptions { permissionId: string }
export interface DeviceStatus {
  manufacturer: string;
  model: string;
  androidVersion: string;
  apiLevel: number;
  abi: string;
  batteryPercent: number | null;
}
export interface ExecuteOperation {
  operationId: string;
  capabilityId: CapabilityId;
  operation: string;
  params?: Record<string, unknown>;
}
export type OperationState = 'running' | 'succeeded' | 'failed' | 'cancelled';
export interface OperationRecord {
  operationId: string;
  capabilityId: CapabilityId;
  operation: string;
  state: OperationState;
  result?: DeviceStatus;
  error?: { code: string; message: string };
  createdAt: string;
  completedAt?: string;
}
export interface AutomationDefinition {
  id: string;
  name: string;
  trigger: { type: string; [key: string]: unknown };
  conditions: Array<Record<string, unknown>>;
  actions: Array<{ type: string; [key: string]: unknown }>;
  enabled: boolean;
  requiredPermissions: string[];
  failurePolicy: 'stop' | 'continue';
  createdAt: string;
  updatedAt: string;
}
export interface AutomationHistory {
  automationId: string;
  status: string;
  startedAt: string;
  completedAt?: string;
  error?: string;
}
export interface AutomationUpdate { name?: string; enabled?: boolean }
export interface LocalReminder {
  id: string;
  title: string;
  body: string;
  at: string;
  state: 'scheduled';
}
export interface ScheduleReminderOptions {
  id: string;
  title: string;
  body: string;
  at: string;
}

export interface HelenaAutomationPlugin {
  getCapabilities(): Promise<{ capabilities: Capability[] }>;
  getPermissions(): Promise<{ permissions: PermissionInfo[] }>;
  requestPermission(options: RequestPermissionOptions): Promise<PermissionInfo>;
  execute(operation: ExecuteOperation): Promise<OperationRecord>;
  getOperationStatus(options: { operationId: string }): Promise<{ operation: OperationRecord }>;
  cancelOperation(options: { operationId: string }): Promise<{ operation: OperationRecord }>;
  listAutomations(): Promise<{ automations: AutomationDefinition[] }>;
  createAutomation(automation: Omit<AutomationDefinition, 'id' | 'createdAt' | 'updatedAt'>): Promise<{ automation: AutomationDefinition }>;
  updateAutomation(options: { id: string; changes: AutomationUpdate }): Promise<{ automation: AutomationDefinition }>;
  deleteAutomation(options: { id: string }): Promise<void>;
  enableAutomation(options: { id: string }): Promise<{ automation: AutomationDefinition }>;
  disableAutomation(options: { id: string }): Promise<{ automation: AutomationDefinition }>;
  getAutomationHistory(options?: { id?: string; limit?: number }): Promise<{ history: AutomationHistory[] }>;
  scheduleReminder(options: ScheduleReminderOptions): Promise<{ reminder: LocalReminder }>;
  listReminders(): Promise<{ reminders: LocalReminder[] }>;
  cancelReminder(options: { id: string }): Promise<void>;
}

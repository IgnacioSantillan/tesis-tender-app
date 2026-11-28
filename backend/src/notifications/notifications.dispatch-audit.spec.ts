import { NotificationsService } from './notifications.service';

function fixture() {
  const row = { id: 'event-1', user_id: 'A', laundry_load_id: 'load-A', category: 'IDEAL_HANGING_TIME',
    title_key: null, body_key: null, payload: {}, status: 'PENDING' };
  const sent: string[] = [];
  const source = {
    listDuePendingEvents: async () => ({ data: row.status === 'PENDING' ? [{ ...row }] : [], error: null }),
    findLatestActiveFcmRegistration: async () => ({ data: { id: 'reg-A', fcm_registration_token: 'test-token', notification_opt_in: true }, error: null }),
    updateNotificationEventDispatch: async (v: any) => { row.status = v.status; return { data: { ...row }, error: null }; },
  };
  const gateway = { isEnabled: () => true, sendToToken: async () => {
    await new Promise(resolve => setTimeout(resolve, 15)); sent.push('message-1'); return 'message-1';
  }};
  return { row, sent, source, service: new NotificationsService(source as any, gateway as any) };
}
describe('Despacho diferido local con servicios externos simulados', () => {
  it('una segunda corrida no vuelve a enviar un evento SENT', async () => {
    const f = fixture();
    expect((await f.service.dispatchDueNotifications()).sent).toBe(1);
    expect(await f.service.dispatchDueNotifications()).toEqual({ processed: 0, sent: 0, skipped: 0, failed: 0 });
    expect(f.sent).toHaveLength(1);
  });
  it('dos corridas superpuestas en la misma instancia no envían dos veces', async () => {
    const f = fixture();
    const outcomes = await Promise.allSettled([f.service.dispatchDueNotifications(), f.service.dispatchDueNotifications()]);
    expect(f.sent).toHaveLength(1);
    expect(outcomes.filter(x => x.status === 'fulfilled')).toHaveLength(1);
    const refused: any = outcomes.find(x => x.status === 'rejected');
    expect(refused.reason.getStatus()).toBe(409);
  });
  it('un error al consultar eventos libera el bloqueo para una corrida posterior', async () => {
    const f = fixture(); let fails = true;
    const original = f.source.listDuePendingEvents;
    f.source.listDuePendingEvents = async () => {
      if (fails) { fails = false; throw new Error('Simulated datastore outage'); }
      return original();
    };
    await expect(f.service.dispatchDueNotifications()).rejects.toThrow('Simulated datastore outage');
    expect((await f.service.dispatchDueNotifications()).sent).toBe(1);
  });
});


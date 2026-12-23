const BASE = 'https://gpsomkaytcbqzaffprka.supabase.co';
const KEY = 'sb_publishable_c_VEL9zim5sNED8cnOxFfw_nOQsUhZ-'; // public read-only client key
async function checkCatalog() {
  const start = Date.now();
  const response = await fetch(BASE + '/rest/v1/dl_published?select=id&limit=1', {
    headers: { apikey: KEY, Accept: 'application/json', 'Cache-Control': 'no-cache' },
    signal: AbortSignal.timeout(15000)
  });
  if (!response.ok) throw new Error('Catalog HTTP ' + response.status);
  const rows = await response.json();
  if (!Array.isArray(rows)) throw new Error('Invalid catalog response');
  console.info(JSON.stringify({ service: 'DarfinLingo catalog', health: 'ok', status: response.status, latency_ms: Date.now() - start }));
}
export default {
  async scheduled(controller, env, ctx) {
    await checkCatalog();
  },
  async fetch() {
    return new Response('DarfinLingo database monitor. Scheduled checks only.', {headers: {'Content-Type':'text/plain; charset=utf-8'}});
  }
};
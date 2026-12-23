# DarfinLingo database monitor

Deployed separately to Cloudflare Workers Free as `darfinlingo-db-monitor`; production Cron Trigger `17 */8 * * *` runs at 00:17, 08:17 and 16:17 WITA. It performs a minimal real read of the public catalog and logs HTTP status and latency; errors fail the job. No database writes, admin credentials, audio transfers, or user data in logs. HTTP requests to the Worker do not trigger database checks.

Use Cloudflare Dashboard → Workers & Pages → darfinlingo-db-monitor → Settings → Trigger events to manage the schedule; Observability to inspect executions. Source and Wrangler configuration provide a reproducible deployment, independent of the Android release workflow. Deployed via dashboard; future edits here do not automatically redeploy the Worker.

Supabase Free can pause for insufficient activity; routine real API requests usually help, but do not guarantee uptime. See https://supabase.com/docs/guides/platform/free-project-pausing . If paused, resume from Supabase Dashboard. No plan upgrade or paid service configured.

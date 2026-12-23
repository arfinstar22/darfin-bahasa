-- Dedicated DarfinLingo project. Add the authorized verified email separately,
-- through the database owner; never publish the allowlist in source control.
create schema if not exists private;
revoke all on schema private from public;
grant usage on schema private to authenticated;
create table private.dl_admins(email text primary key check (email=lower(email)));
revoke all on private.dl_admins from public,anon,authenticated;
alter table private.dl_admins enable row level security;
create function private.dl_is_admin() returns boolean language sql stable security definer set search_path='' as $$
 select exists(select 1 from auth.users u join private.dl_admins a on a.email=lower(u.email) where u.id=(select auth.uid()) and u.email_confirmed_at is not null)
$$;
revoke all on function private.dl_is_admin() from public,anon;
grant execute on function private.dl_is_admin() to authenticated;

create table public.dl_studio_drafts(
 id uuid primary key,
 document jsonb not null check(jsonb_typeof(document)='object' and octet_length(document::text)<=1048576),
 updated_at timestamptz not null default now()
);
create table public.dl_published(
 id uuid primary key,
 document jsonb not null check(jsonb_typeof(document)='object' and octet_length(document::text)<=1048576),
 updated_at timestamptz not null default now()
);
alter table public.dl_studio_drafts enable row level security;
alter table public.dl_published enable row level security;
revoke all on public.dl_studio_drafts,public.dl_published from public,anon,authenticated;
grant select,insert,update,delete on public.dl_studio_drafts to authenticated;
grant select on public.dl_published to anon,authenticated;
create policy dl_draft_read on public.dl_studio_drafts for select to authenticated using((select private.dl_is_admin()));
create policy dl_draft_insert on public.dl_studio_drafts for insert to authenticated with check((select private.dl_is_admin()));
create policy dl_draft_update on public.dl_studio_drafts for update to authenticated using((select private.dl_is_admin())) with check((select private.dl_is_admin()));
create policy dl_draft_delete on public.dl_studio_drafts for delete to authenticated using((select private.dl_is_admin()));
create policy dl_public_read on public.dl_published for select to anon,authenticated using(true);

insert into storage.buckets(id,name,public,file_size_limit,allowed_mime_types)
 values ('dl-drafts','dl-drafts',false,524288,array['audio/wav','audio/x-wav']),('dl-audio','dl-audio',true,524288,array['audio/wav','audio/x-wav']);
create policy dl_storage_select on storage.objects for select to authenticated using(bucket_id in ('dl-drafts','dl-audio') and (select private.dl_is_admin()));
create policy dl_storage_insert on storage.objects for insert to authenticated with check(bucket_id in ('dl-drafts','dl-audio') and (select private.dl_is_admin()) and name ~ '^[0-9a-f-]{36}/[0-9a-f-]{36}/[0-9a-f-]{36}\.wav$');
create policy dl_storage_delete_draft on storage.objects for delete to authenticated using(bucket_id='dl-drafts' and (select private.dl_is_admin()));

create function public.dl_admin_status() returns boolean language sql stable security invoker set search_path='' as $$ select private.dl_is_admin() $$;
revoke all on function public.dl_admin_status() from public,anon;
grant execute on function public.dl_admin_status() to authenticated;

-- Publication: validate saved draft, strip private fields, and replace catalog atomically.
-- Audio objects are copied to the public bucket only after the explicit publish action.
create function private.dl_publish_impl(p_id uuid,p_consent boolean) returns jsonb
language plpgsql security definer set search_path='' as $$
declare doc jsonb; entries jsonb; clean_entries jsonb; item jsonb; path text; entry_id text; published jsonb; cnt int;
begin
 if not private.dl_is_admin() then raise exception 'Admin diperlukan' using errcode='42501'; end if;
 if p_consent is distinct from true then raise exception 'Izin publikasi wajib'; end if;
 select document into doc from public.dl_studio_drafts where id=p_id for update;
 if doc is null then raise exception 'Draf tidak ditemukan'; end if;
 if char_length(btrim(coalesce(doc->>'name',''))) not between 2 and 80 or char_length(btrim(coalesce(doc->>'region',''))) not between 2 and 120 then raise exception 'Nama bahasa dan daerah wajib diisi'; end if;
 entries:=doc->'entries';
 if coalesce(jsonb_typeof(entries),'')<>'array' then raise exception 'Kosakata tidak valid'; end if;
 cnt:=jsonb_array_length(entries);
 if cnt not between 8 and 400 then raise exception 'Isi 8 sampai 400 kosakata'; end if;
 if (select count(distinct lower(btrim(e->>'meaning'))) from jsonb_array_elements(entries) e)<8
 or (select count(distinct lower(btrim(e->>'term'))) from jsonb_array_elements(entries) e)<8 then raise exception 'Minimal 8 kata dan arti berbeda'; end if;
 if (select count(distinct e->>'id') from jsonb_array_elements(entries) e)<>cnt then raise exception 'ID kosakata tidak unik'; end if;
 for item in select value from jsonb_array_elements(entries) loop
  entry_id:=item->>'id'; path:=coalesce(item->>'audio_path','');
  if entry_id is null or entry_id !~ '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$' or char_length(btrim(coalesce(item->>'term',''))) not between 1 and 160 or char_length(btrim(coalesce(item->>'meaning',''))) not between 1 and 160 or char_length(btrim(coalesce(item->>'category',''))) not between 1 and 80 then raise exception 'Lengkapi semua kosakata'; end if;
  if path<>'' then
   if path !~ ('^'||p_id::text||'/'||entry_id||'/[0-9a-f-]{36}\.wav$') then raise exception 'Path rekaman tidak valid'; end if;
   if not exists(select 1 from storage.objects where bucket_id='dl-audio' and name=path) then raise exception 'Rekaman belum diterbitkan'; end if;
  end if;
 end loop;
 select jsonb_agg(jsonb_build_object('id',e->>'id','term',btrim(e->>'term'),'meaning',btrim(e->>'meaning'),'category',btrim(e->>'category'),'roman',left(coalesce(e->>'roman',''),160),'audio_path',coalesce(e->>'audio_path','')) order by ord)
 into clean_entries from jsonb_array_elements(entries) with ordinality x(e,ord);
 published:=jsonb_build_object('name',btrim(doc->>'name'),'native',left(coalesce(nullif(btrim(doc->>'native'),''),btrim(doc->>'name')),80),'region',btrim(doc->>'region'),'variety',left(coalesce(doc->>'variety',''),80),'speaker',left(coalesce(doc->>'speaker',''),80),'entries',clean_entries);
 insert into public.dl_published(id,document,updated_at) values(p_id,published,now())
 on conflict(id) do update set document=excluded.document,updated_at=excluded.updated_at;
 return jsonb_build_object('id',p_id,'entries',cnt);
end $$;
revoke all on function private.dl_publish_impl(uuid,boolean) from public,anon;
grant execute on function private.dl_publish_impl(uuid,boolean) to authenticated;
create function public.dl_publish(p_id uuid,p_consent boolean) returns jsonb language sql security invoker set search_path='' as $$ select private.dl_publish_impl(p_id,p_consent) $$;
revoke all on function public.dl_publish(uuid,boolean) from public,anon;
grant execute on function public.dl_publish(uuid,boolean) to authenticated;

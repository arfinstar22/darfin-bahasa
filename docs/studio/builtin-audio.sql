-- Sparse, per-language overrides. Original bundled IDs and source metadata remain intact.
-- Uses the existing private drafts and public catalog; reserved UUID per built-in language.
create or replace function private.dl_publish_builtin_impl(p_id uuid,p_consent boolean) returns jsonb
language plpgsql security definer set search_path='' as $$
declare d jsonb; lang text; e jsonb; entries jsonb; cleaned jsonb:='[]'::jsonb; path text; term text; meaning text; n integer;
begin
 if not private.dl_is_admin() then raise exception 'Admin diperlukan' using errcode='42501'; end if;
 if p_consent is distinct from true then raise exception 'Izin publikasi wajib'; end if;
 select document into d from public.dl_studio_drafts where id=p_id for update;
 lang:=d->>'builtin_id';
 if lang is null or lang not in ('en','ja','ko','zh','ar','de','fr','es','pt','it','nl','tr','jv','su','bug','ban','ace','min','bbc','bjn','mad','nij','wakatobi','wolio','cia','muna','mak','tolaki','kulisusu','moronene','lasalimu') or p_id<>md5('dl-builtin:'||lang)::uuid then raise exception 'Bahasa bawaan tidak valid'; end if;
 entries:=d->'entries';
 if coalesce(jsonb_typeof(entries),'')<>'array' then raise exception 'Perubahan tidak valid'; end if;
 n:=jsonb_array_length(entries);
 if n>2000 or (select count(distinct x->>'id') from jsonb_array_elements(entries) x)<>n then raise exception 'Jumlah atau ID perubahan tidak valid'; end if;
 for e in select value from jsonb_array_elements(entries) loop
  if coalesce(e->>'id','') !~ '^[A-Za-z0-9_-]{1,200}$' then raise exception 'ID materi tidak valid'; end if;
  term:=btrim(coalesce(e->>'term','')); meaning:=btrim(coalesce(e->>'meaning','')); path:=coalesce(e->>'audio_path','');
  if char_length(term)>1000 or char_length(meaning)>1000 then raise exception 'Teks terlalu panjang'; end if;
  if path<>'' then
   if path !~ ('^'||p_id::text||'/[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}/[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\.wav$') then raise exception 'Path audio tidak valid'; end if;
   if not exists(select 1 from storage.objects where bucket_id='dl-audio' and name=path) then raise exception 'Rekaman belum diterbitkan'; end if;
  end if;
  if term<>'' and (path='' or btrim(coalesce(e->>'spoken_term',''))<>term) then raise exception 'Rekam ulang kata yang diubah'; end if;
  if term<>'' or meaning<>'' or path<>'' then
   cleaned:=cleaned||jsonb_build_array(jsonb_build_object('id',e->>'id','term',term,'meaning',meaning,'audio_path',path,'spoken_term',left(coalesce(e->>'spoken_term',''),1000),'speaker',left(btrim(coalesce(e->>'speaker','')),80),'accent',left(btrim(coalesce(e->>'accent','')),80)));
  end if;
 end loop;
 insert into public.dl_published(id,document,updated_at) values(p_id,jsonb_build_object('builtin_id',lang,'entries',cleaned),now())
 on conflict(id) do update set document=excluded.document,updated_at=excluded.updated_at;
 return jsonb_build_object('id',p_id,'entries',jsonb_array_length(cleaned));
end $$;
revoke all on function private.dl_publish_builtin_impl(uuid,boolean) from public,anon;
grant execute on function private.dl_publish_builtin_impl(uuid,boolean) to authenticated;
create or replace function public.dl_publish_builtin(p_id uuid,p_consent boolean) returns jsonb language sql security invoker set search_path='' as $$ select private.dl_publish_builtin_impl(p_id,p_consent) $$;
revoke all on function public.dl_publish_builtin(uuid,boolean) from public,anon;
grant execute on function public.dl_publish_builtin(uuid,boolean) to authenticated;

-- Recreates just enough of the "Supabase environment" to run the blog's real migration on plain Postgres:
-- the two roles anon and authenticated, and the function auth.jwt() (in Supabase it reads the caller's token).
create role anon nologin;
create role authenticated nologin;
grant usage on schema public to anon, authenticated;

create schema auth;
grant usage on schema auth to anon, authenticated;
create function auth.jwt() returns jsonb language sql stable as $$ select '{}'::jsonb $$;
grant execute on function auth.jwt() to anon, authenticated;

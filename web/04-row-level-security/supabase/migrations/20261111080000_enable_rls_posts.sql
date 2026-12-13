-- Readers (the anon role) may only READ posts that are published and whose publish time has arrived.
-- Layer 1: grant decides which role may do which operation on the table.
revoke all on public.posts from anon, authenticated;
grant select on public.posts to anon, authenticated;

-- Layer 2: Row Level Security decides which ROWS that role sees.
alter table public.posts enable row level security;

create policy "Anyone can read published posts"
on public.posts for select
to anon, authenticated
using (status = 'published' and published_at <= now());

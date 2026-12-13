-- Way A (WRONG): any signed-in user may write.
grant insert, update, delete on public.posts to authenticated;

create policy "Signed-in users can read every post"
on public.posts for select
to authenticated
using (true);

create policy "Signed-in users can insert posts"
on public.posts for insert
to authenticated
with check (true);

create policy "Signed-in users can edit posts"
on public.posts for update
to authenticated
using (true)
with check (true);

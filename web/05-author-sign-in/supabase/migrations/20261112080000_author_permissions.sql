-- Authors (signed-in users with app_metadata.role = 'author') may read every post and insert, edit and delete posts.
-- app_metadata can only be edited from the admin side (SQL, Dashboard); users cannot edit it themselves.

-- Layer 1: the authenticated role is allowed to write to the table.
grant insert, update, delete on public.posts to authenticated;

-- Layer 2: but only the rows the policy allows, and the policy only accepts authors.
create policy "Authors can read every post"
on public.posts for select
to authenticated
using ((select auth.jwt() -> 'app_metadata' ->> 'role') = 'author');

create policy "Authors can insert posts"
on public.posts for insert
to authenticated
with check ((select auth.jwt() -> 'app_metadata' ->> 'role') = 'author');

create policy "Authors can edit posts"
on public.posts for update
to authenticated
using ((select auth.jwt() -> 'app_metadata' ->> 'role') = 'author')
with check ((select auth.jwt() -> 'app_metadata' ->> 'role') = 'author');

create policy "Authors can delete posts"
on public.posts for delete
to authenticated
using ((select auth.jwt() -> 'app_metadata' ->> 'role') = 'author');

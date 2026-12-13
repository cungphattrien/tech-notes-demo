-- Add tags to posts. Backward compatible: existing posts get an empty array,
-- and the old app version (which does not know this column) can still insert posts because the column has a default.
alter table public.posts
  add column tags text[] not null default '{}'
    constraint posts_tags_limit check (cardinality(tags) <= 10);

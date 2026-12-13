# Episode 1 — A $0 personal blog: choosing the stack

`estimate.ts` estimates how many posts the Supabase Free plan (database 500 MB, storage 1 GB) can hold,
and why you should **not** store images in the database.

```bash
node estimate.ts                 # default numbers (measured from a real Tech Notes post)
node estimate.ts your-post.md  # measure with one of your own Markdown posts
```

The numbers "4 MB original image", "300 KB compressed image" and "x2 overhead" are assumptions; edit them at the top of the file to fit your blog.
The free-plan limits come from the Supabase and Vercel pricing pages, November 2026 — check them again when you read this.

import Link from "next/link";

import type { Post } from "@/content/posts";

// A shared component. It sits outside app/, so it can never be mistaken for a page.
export function PostCard({ post }: { post: Post }) {
  return (
    <article>
      <h2>
        <Link href={`/posts/${post.slug}`}>{post.title}</Link>
      </h2>
      <p>{post.description}</p>
    </article>
  );
}

import { notFound } from "next/navigation";

import { getPost, getAllSlugs } from "../../../lib/posts.js";

// Version 1: nothing tells Next.js about caching.
export async function generateStaticParams() {
  return (await getAllSlugs()).map((slug) => ({ slug }));
}

export default async function PostPage({ params }) {
  const { slug } = await params;
  const post = await getPost(slug);
  if (!post) notFound();
  return (
    <main>
      <h1>{post.title}</h1>
      <p>{post.body}</p>
    </main>
  );
}

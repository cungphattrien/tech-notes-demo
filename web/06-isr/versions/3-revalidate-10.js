import { notFound } from "next/navigation";

import { getPost, getAllSlugs } from "../../../lib/posts.js";

// Version 3: ISR. The page is cached, and at most once every 10 seconds Next.js rebuilds it in the background.
export const revalidate = 10;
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

import { notFound } from "next/navigation";

import { getPost, getAllSlugs } from "../../../lib/posts.js";

// Version 2: forces Next.js to rebuild the page on every request, as if the page called the database on every view.
export const dynamic = "force-dynamic";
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

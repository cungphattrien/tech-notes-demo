import { revalidatePath } from "next/cache";

// Called after the author edits a post: drops the cache of exactly that page, and the next view rebuilds it right away.
// Only someone who knows REVALIDATE_SECRET can call it. If this variable is not set, every request is refused.
export async function POST(request) {
  const secret = process.env.REVALIDATE_SECRET;
  if (!secret || request.headers.get("x-revalidate-secret") !== secret) {
    return Response.json({ error: "forbidden" }, { status: 401 });
  }
  const { slug } = await request.json();
  revalidatePath(`/posts/${slug}`);
  return Response.json({ refreshed: `/posts/${slug}` });
}

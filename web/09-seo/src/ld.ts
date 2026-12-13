// JSON-LD (schema.org) for a post: pure functions that return objects, so they can be tested. The same idea as src/lib/structured-data.ts of the Tech Notes blog.

/** The string to put inside <script type="application/ld+json">. Replaces "<" with < so the content can never close the script tag. */
export function serializeJsonLd(data: object): string {
  return JSON.stringify(data).replace(/</g, "\\u003c");
}

export type Crumb = { name: string; url: string };

export function breadcrumbLd(crumbs: Crumb[]) {
  return {
    "@context": "https://schema.org",
    "@type": "BreadcrumbList",
    itemListElement: crumbs.map((crumb, index) => ({ "@type": "ListItem", position: index + 1, name: crumb.name, item: crumb.url })),
  };
}

export type Post = {
  title: string;
  description: string;
  url: string;
  publishedAt: string;
  updatedAt?: string;
  tags: string[];
  authorName: string;
  siteName: string;
  siteUrl: string;
};

export function blogPostingLd(post: Post) {
  return {
    "@context": "https://schema.org",
    "@type": "BlogPosting",
    headline: post.title,
    description: post.description,
    datePublished: post.publishedAt,
    dateModified: post.updatedAt ?? post.publishedAt,
    inLanguage: "vi",
    keywords: post.tags.join(", "),
    mainEntityOfPage: { "@type": "WebPage", "@id": post.url },
    url: post.url,
    author: { "@type": "Person", name: post.authorName },
    publisher: { "@type": "Organization", name: post.siteName, url: post.siteUrl },
  };
}

import type { MetadataRoute } from "next";
export default function sitemap(): MetadataRoute.Sitemap {
 const base = "https://cinema-dz.onrender.com";
 const now = new Date();
 return ["", "/privacy", "/terms", "/contact"].map(path => ({
  url: base + path, lastModified: now, changeFrequency: path === "" ? "daily" : "yearly", priority: path === "" ? 1 : 0.4
 }));
}
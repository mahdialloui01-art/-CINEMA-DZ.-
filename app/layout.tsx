import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "CINEMA DZ | اكتشف عالم السينما",
  description: "اكتشف أعمالاً سينمائية مرخّصة وأفلاماً مجانية من الملكية العامة.",
  applicationName: "CINEMA DZ",
  metadataBase: new URL("https://cinema-dz.onrender.com")
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return <html lang="ar" dir="rtl"><body>{children}</body></html>;
}
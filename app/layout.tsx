import type { Metadata } from "next";
import "./globals.css";

const siteUrl = "https://cinema-dz.onrender.com";
export const metadata: Metadata = {
  metadataBase: new URL(siteUrl),
  title: { default: "CINEMA DZ | Discover Cinema", template: "%s | CINEMA DZ" },
  description: "CINEMA DZ helps you discover licensed films, series and verified public-domain cinema in Arabic, French and English.",
  applicationName: "CINEMA DZ",
  alternates: { canonical: "/" },
  openGraph: {
    type: "website",
    url: siteUrl,
    siteName: "CINEMA DZ",
    title: "CINEMA DZ | Discover Cinema",
    description: "Discover licensed cinema and verified public-domain works.",
    locale: "ar_DZ"
  },
  twitter: { card: "summary_large_image", title: "CINEMA DZ", description: "Discover cinema in Arabic, French and English." },
  robots: { index: true, follow: true },
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return <html lang="ar" dir="rtl"><head><meta name="google-site-verification" content="1stzPzdividqnoHpq20Ffi_5fISyD2dE-6zwHrfg8Jo" /></head><body>{children}</body></html>;
}
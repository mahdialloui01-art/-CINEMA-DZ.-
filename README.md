# CINEMA DZ

A responsive, Arabic-first, multilingual cinema discovery website built with Next.js.

## Run locally
- Node.js 20+
- `npm install`
- `npm run dev`
- Open http://localhost:3000

## Render
- Runtime: Node
- Build: `npm install && npm run build`
- Start: `npm start`
- Branch: `main`
- Region: Frankfurt

## Current status
This is a catalogue prototype. Search, category filters, language selector, and saved list are client-side demo features. It does not stream films or series yet. Only add media for which CINEMA DZ has documented distribution permission or that is verified public domain. Poster imagery is illustrative and must be rights-checked before production.

## Next milestones
1. Replace sample catalogue with a verified, licensed catalogue.
2. Add admin login and content management.
3. Add authorized playback, subtitles, and language-specific metadata.
4. Add privacy, terms, contact, and consent-aware advertising pages.
5. Add sitemap, robots.txt, and Google Search Console verification.

Google indexing and advertising approval are separate from deployment and are not guaranteed.

## Google Search Console
- Add a URL-prefix property for `https://cinema-dz.onrender.com/`.
- Choose HTML tag verification and copy only the verification token.
- Add it in Render as the environment variable `GOOGLE_SITE_VERIFICATION`.
- After the service redeploys, click Verify in Search Console and submit `https://cinema-dz.onrender.com/sitemap.xml`.
- Verification and indexing require the site owner's Google account. A sitemap helps discovery but does not guarantee ranking or indexing.

## Security
Next.js is pinned to the patched 15.5.29 release line. Run `npm run audit:prod` to check production dependencies separately from development tooling.

---
version: 1
slug: "components-records-records-component-html-1e9e3e0b"
primary_target: "tallyo-api/src/main/webui/src/app/components/records/records.component.html"
related_targets: ["tallyo-api/src/main/webui/src/app/pages/sign/sign.component.html","tallyo-api/src/main/webui/src/app/pages/user-config/user-config.component.html"]
---

Mode: Operate. Audience: people who report expenses on WhatsApp and open the web app, on phone and desktop equally, to check what was recorded and where the money went.
Task: read balance, in and out; see spending per category; check and delete records. Fictitious data in captures.
Constraints: Angular 21, PrimeNG, Tailwind, 8 kB per component stylesheet, pt-BR, logo unchanged.

## Direction contract

THESIS: The Copacabana promenade is the layout. The pavement between sea and sand is all the money that came in; each black wave is a spending category as thick as what it cost, and the white is what stayed. Refuses header, stat cards, donut and table.

OWN-WORLD: Portuguese pavement in the logo's own colours: waves in wordmark navy #35445a on white #f6f8fb stone, courses following the curve, logo blue #175ae9 as sea (also action and selection), logo green #10bea2 only as the lower shore. Rounded like the logo's balloon: panel 28px, wave ends 12px, controls 10px. White page, 1px lines, ink #1d2838, Sofia Sans.

STORY: Sees how much of what came in is gone and to what, reads the exact balance, checks the newest records by day, touches a wave and reads only its records, deletes a wrong one safely.

FIRST VIEWPORT: Left third (380 to 480px) is the promenade, a rounded panel as tall as the window, waves calming into category names and amounts. Right: logo and menu, balance at 4rem with in and out beside it, records grouped by day with delete in each row. On phones: menu, balance, promenade from 430px, growing up to 25% to keep the waves in scale, records.

SIGNATURE: Pointing at, focusing or pressing a wave or its name turns it to water; pressing filters the records. When data arrives or a record is deleted, the pavement re-lays itself in 900ms. Sign-in shares the same pavement, evenly laid.

FORM: Narrowed and recoloured after the user said it took too much space on desktop and did not match the logo. Copacabana promenade, named by the user after four rounds. World pinned by the user over the roll. seed:8cb8ae512905e306. "Pode ser com a cara do rio de janeiro (copacabana) calcadao." "refaca o frontend", "traga inovacao": layout rethought on request.

FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance

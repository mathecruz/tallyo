---
name: tallyo
description: The Copacabana promenade in the logo's colors, as a picture of the money, beside a plain white page for reading it.
colors:
  sea: "#175ae9"
  sea-deep: "#1146bb"
  shore: "#10bea2"
  navy: "#35445a"
  ink: "#1d2838"
  stone: "#f6f8fb"
  page: "#ffffff"
  mist: "#edf3fe"
  muted: "#55627a"
  field-line: "#8b97a8"
  line: "#d8dee7"
  disabled-surface: "#e9edf3"
  error: "#a8231a"
typography:
  display:
    fontFamily: "Sofia Sans, Helvetica Neue, Arial, sans-serif"
    fontSize: "4rem"
    fontWeight: 800
    lineHeight: 1
    letterSpacing: "-0.035em"
  headline:
    fontFamily: "Sofia Sans, Helvetica Neue, Arial, sans-serif"
    fontSize: "2rem"
    fontWeight: 800
    lineHeight: 1.15
    letterSpacing: "-0.015em"
  figure:
    fontFamily: "Sofia Sans, Helvetica Neue, Arial, sans-serif"
    fontSize: "1.375rem"
    fontWeight: 700
    lineHeight: 1.25
    fontFeature: "\"tnum\""
  title:
    fontFamily: "Sofia Sans, Helvetica Neue, Arial, sans-serif"
    fontSize: "1.0625rem"
    fontWeight: 700
    lineHeight: 1.45
  body:
    fontFamily: "Sofia Sans, Helvetica Neue, Arial, sans-serif"
    fontSize: "1.0625rem"
    fontWeight: 400
    lineHeight: 1.45
  label:
    fontFamily: "Sofia Sans, Helvetica Neue, Arial, sans-serif"
    fontSize: "1.0625rem"
    fontWeight: 600
    lineHeight: 1.45
  detail:
    fontFamily: "Sofia Sans, Helvetica Neue, Arial, sans-serif"
    fontSize: "0.9375rem"
    fontWeight: 400
    lineHeight: 1.45
rounded:
  control: "10px"
  wave-end: "12px"
  panel: "28px"
spacing:
  label-gap: "6px"
  button-gap: "8px"
  row-gap: "12px"
  field-inset: "14px"
  panel-margin: "16px"
  form-gap: "18px"
  button-inset: "22px"
  section-gap: "24px"
components:
  button-primary:
    backgroundColor: "{colors.sea}"
    textColor: "{colors.page}"
    rounded: "{rounded.control}"
    padding: "0 22px"
    height: "46px"
  button-primary-hover:
    backgroundColor: "{colors.sea-deep}"
  button-primary-disabled:
    backgroundColor: "{colors.disabled-surface}"
    textColor: "{colors.muted}"
  button-quiet:
    textColor: "{colors.sea}"
    rounded: "{rounded.control}"
    padding: "0 22px"
    height: "46px"
  button-quiet-hover:
    backgroundColor: "{colors.mist}"
  button-small:
    padding: "0 14px"
    height: "40px"
  icon-button:
    textColor: "{colors.muted}"
    rounded: "{rounded.control}"
    size: "44px"
  icon-button-hover:
    backgroundColor: "{colors.mist}"
    textColor: "{colors.sea}"
  field:
    backgroundColor: "{colors.page}"
    textColor: "{colors.ink}"
    rounded: "{rounded.control}"
    padding: "0 14px"
    height: "48px"
  field-disabled:
    backgroundColor: "{colors.stone}"
    textColor: "{colors.muted}"
  record-row:
    textColor: "{colors.ink}"
    padding: "6px 0"
    height: "62px"
  promenade-panel:
    backgroundColor: "{colors.stone}"
    textColor: "{colors.ink}"
    rounded: "{rounded.panel}"
  promenade-wave:
    backgroundColor: "{colors.navy}"
    rounded: "{rounded.wave-end}"
  promenade-wave-wet:
    backgroundColor: "{colors.sea}"
  toast:
    backgroundColor: "{colors.navy}"
    textColor: "{colors.page}"
    rounded: "{rounded.control}"
---

# Design System: tallyo

## Overview

**Creative North Star: "The Promenade at Copacabana"**

The wave pavement of Copacabana is the chart, the filter and the identity at once, laid in the colors of the tallyo logo. Blue sea sits at the top, a green shore at the bottom, and the pavement between them is all the money that came in. Each navy wave is one spending category, as thick as what it cost. The white that remains is what stayed.

The pavement is a rounded panel, soft like the speech balloon in the logo, set at the side of the window. The rest is a quiet white page: dark ink text, thin cool gray lines, one blue for anything that can be touched. Texture and color mass belong to the panel, so the reading side can stay plain and exact.

The system is light only. It moves in one place: the pavement re-lays itself when the data changes. Controls answer with short color changes and nothing else.

**Key Characteristics:**
- A narrow pavement panel on one side, a wide white reading page on the other.
- Hand-laid stone texture with irregular joints, drawn from data as SVG, never as an image.
- Navy, blue and green come from the logo, so the logo and the pavement read as one thing.
- One blue, with one meaning on the reading page: this can be touched, or this is selected.
- Lists and rules instead of boxes; no shadows.
- One type family, with weight and size doing the work.
- Interface text in Brazilian Portuguese, short and in sentence case.

## Colors

The three colors of the logo (blue, green and the navy of its lettering) on near-white stone, with cool gray-blue neutrals for reading.

### Primary
- **Logo Blue Sea** (`sea`): the water above the pavement, and every action and selection: filled buttons, links, the underline of the current menu item, focus outlines, text selection, and a wave that is pointed at or picked.
- **Deep Water** (`sea-deep`): the hover state of filled buttons and links.
- **Sea Mist** (`mist`): the hover background of quiet and icon buttons.

### Secondary
- **Logo Green Shore** (`shore`): the shore under the pavement. It carries only the balance sentence, in ink.

### Neutral
- **Wordmark Navy** (`navy`): the waves, the rule under each day heading, and toasts.
- **Ink** (`ink`): all main text, on the page and on the pavement. A darker step of the navy.
- **White Stone** (`stone`): the white of the pavement and the surface of disabled fields.
- **Page White** (`page`): the reading page, and fields.
- **Slate** (`muted`): secondary text such as the category under a record, hints, percentages, placeholders and resting icons.
- **Joint Gray** (`field-line`): field borders. Also the joints between stones (42% opacity, 0.9 stroke) and the worn stones (16% opacity).
- **Hairline** (`line`): separators between records and borders of disabled controls.
- **Dull Stone** (`disabled-surface`): the fill of disabled buttons.
- **Brick** (`error`): invalid fields and messages about something that failed.

### Named Rules
**The Logo Palette Rule.** The large areas of color (waves, sea, shore) use only the navy, blue and green of the logo. The logo is a speech balloon laid with the same waves: sea on top, a navy wave, green shore at the bottom.

**The Wet Stone Rule.** Selection turns navy stone to water: the wave becomes `sea`, and its name becomes `sea` with a 2px underline. Pointing, focusing and picking use the same change.

**The Shore Rule.** Green appears in the interface only as the lower shore. It does not mean success, income or a positive balance, and it is not a button color.

**The No Alarm Rule.** Money in and money out use the same ink and differ by the sign, `+` or `−`. Brick is for errors, never for spending.

## Typography

**Display Font:** Sofia Sans (with Helvetica Neue, Arial)
**Body Font:** Sofia Sans (with Helvetica Neue, Arial)

**Character:** One self-hosted variable family for everything. Its sturdy, slightly squared letters hold their own beside the stone pattern and the rounded logo, and its figures stay clear at small sizes.

### Hierarchy
- **Display** (800, 4rem, line-height 1): the balance, and nothing else. Up to 860px wide it is `clamp(2.5rem, 13vw, 4rem)`.
- **Headline** (800, 2rem, 1.15): the single page title, such as "Lançamentos" or "Que bom ver você". A picked category takes this place.
- **Figure** (700, 1.375rem, 1.25): the totals "Entrou" and "Saiu".
- **Title** (700, 1.0625rem, 1.45): day headings in the list. Category names on the pavement use the same weight at 1rem.
- **Body** (400, 1.0625rem, 1.45): running text, at most 48ch in introductory paragraphs. Menu items and the names of totals use weight 500.
- **Label** (600, 1.0625rem): field labels, record descriptions, record amounts, links and error messages. Button text is 700.
- **Detail** (400, 0.9375rem): the category under a record, hints and the list footer. On the pavement, percentages and the balance sentence (600) are 0.875rem.

### Named Rules
**The Columns of Figures Rule.** Amounts that are compared (records, totals, categories) use tabular figures and do not wrap. Record amounts are aligned to the right.

**The Weight Before Size Rule.** On the reading page, hierarchy inside a list comes from weight and gray, not from more font sizes. Text stays in sentence case.

## Layout

On desktop the pavement is a narrow panel at the left, in a column of `clamp(380px, 32vw, 480px)`, and the reading page takes the rest. The panel keeps a 16px margin from the window edges, is as tall as the window minus that margin (at least 600px), and stays in place while the page scrolls. The reading page has side padding of `clamp(20px, 3.6vw, 56px)` and runs in this order: logo and menu, balance with "Entrou" and "Saiu" beside it, records. The records column is limited to 780px wide so an amount stays close to its description; the menu goes to the window edge.

- **When the balance row is short of room:** "Entrou" and "Saiu" wrap below the balance. There is no intermediate breakpoint.
- **Up to 860px:** one column, in the order logo and menu, balance, pavement, records. The panel keeps its rounded corners with 12px at each side. It starts at 430px high and may grow by up to about 25% so its white stays to scale. The personal data page leaves out the balance and the pavement at this width.
- **Sign-in and sign-up:** the panel column is wider, `clamp(380px, 40vw, 640px)`, because the pavement carries no data to read there. The form is centered in the remaining space, in a column of at most 560px including its padding. Up to 860px, the panel becomes a 200px band above the form.

Rhythm is tight inside a group and open between groups: 6px between label and field, 18px between fields, 24px between days, 36px to 44px around the balance on desktop. The balance and the totals are 64px apart. The personal data form is at most 560px wide; paired fields sit side by side when each has at least 170px, and stack otherwise. Record rows are at least 62px high.

## Elevation & Depth

There are no shadows. Depth is only the difference between the textured panel and the flat white page; the panel has no border. On the page, 1px lines separate content. The one `box-shadow` in use is an inset 1px ring that thickens the border of an invalid field.

### Named Rules
**The Flat Ground Rule.** Everything lies on the ground, including toasts and the delete confirmation. Confirmation replaces the row in place; it does not open a dialog over the page.

## Shapes

Corners are rounded like the balloon in the logo, in proportion to the size of the shape: the pavement panel (28px), the ends of the waves (up to 12px, less on thin waves), and buttons, fields, selects and toasts (10px). Lists stay unboxed, with square-ended lines.

Inside the panel everything is curved: a sine wave 270px long, with stones about 12px high whose joints lean and wobble a little. The waves swell at the left and calm to horizontal as they reach the category names, so a decorative shape turns into a readable bar with a rounded end. The stone texture is clipped to that end, and in the white it fades out behind the names.

Borders are 1px. A navy line opens a day; a light gray line separates records within it.

## Components

### Buttons
Plain, firm and full-colored; one primary action per view.
- **Shape:** rounded corners (10px), at least 46px high, bold text.
- **Primary:** sea fill with white text, 22px side padding. In sign-in forms it fills the width; on the personal data page it takes the width of its text.
- **Quiet:** sea text and a 1px sea border with no fill; mist on hover. Used for "Manter", "Mais novos" and "Mais antigos".
- **Small:** 40px high with 14px side padding, for rows and pagination.
- **Hover / Focus:** background color changes in 0.15s. Focus is a 3px sea outline with a 2px offset, shared by every control.
- **Disabled:** dull stone fill, muted text, hairline border, and no hover change. A disabled quiet button keeps no fill. While sending, the label changes to say so: "Entrando…", "Salvando…".
- **Icon button:** 44px square, muted icon, no border; mist background and sea icon on hover. It always has an accessible name. Icons come from PrimeIcons.

### Links
Sea, weight 600, with a 1px underline 3px below the text. On hover the color deepens and the line becomes 2px.

### Inputs / Fields
- **Style:** white, 48px high, 10px corners, 1px joint-gray border, label above. The border turns sea on hover.
- **Focus:** a 3px sea outline with a 1px offset.
- **Error:** brick border with an inset 1px ring, and a brick message (weight 600) below that says what to type, such as "Digite o número com DDD." The message is tied to the field for screen readers.
- **Hint:** detail text in muted gray, in the same place the error will use.
- **Disabled:** white stone fill, hairline border, muted text at full opacity.

### Navigation
Logo on the left; "Gastos", "Dados pessoais" and "Sair" as plain text (weight 500) on the right. The current page is weight 800 with a 3px sea underline 8px below. Hover turns the text sea. Up to 860px wide the two page links move to a second line and "Sair" stays beside the logo.

### Records List
Records are grouped by day under a bold heading with a navy line. Each row has the description, the category below it in muted detail text, the signed amount on the right, and a trash icon button.

Deleting asks in the same row: "Excluir “Mercado da esquina”?", with the category and amount below, then "Excluir" (primary) and "Manter" (quiet). Focus moves to "Manter". When the list is filtered by a category, rows leave the category out and a "Ver todos" link appears beside the title. While reloading, the list fades to 50% opacity after 0.15s.

### Toasts
Navy with white text and icon, 10px corners, at the bottom right. No border, shadow or severity color.

### The Promenade
The signature component. It is both the chart and the filter.
- **Scale:** the pavement between the shores is worth all the income, or all the spending when that is larger. Wave thickness is the category's share. When the names need more room, all waves shrink together and the sentence says so: "branco fora de escala", or "O branco só separa as ondas." when more went out than came in.
- **Names:** each category has a row at the calm end of its wave (44px, or 52px when the pavement is at least 560px wide, which happens only in the stacked layout) with name, amount and percentage. The names are the real buttons, so keyboard and screen reader users get the same filter as those who press a wave.
- **Balance sentence:** ink on the shore, at the bottom right: "Em branco, ficou 3.218,40 (47%)". It explains the white in words.
- **State:** wet stone, over 0.2s. Pressing a picked wave again clears the filter.
- **Without data:** five even waves with no names, used while loading, on an empty account and in the sign-in pages, where the pavement is hidden from screen readers.
- **Motion:** new data re-lays the waves in 900ms with a quartic ease-out. With reduced motion, the final state appears at once and all other transitions are off.
- **Hidden amounts:** when the person hides amounts, figures become "••••" here and across the page. Wave shapes and percentages remain.

## Do's and Don'ts

### Do:
- **Do** keep the pavement a narrow side panel on desktop, so the records have the larger share of the window, and stack the two up to 860px wide.
- **Do** make every wave measure something when it stands for data, and say so in words when the white is out of scale.
- **Do** use sea for whatever can be touched or is selected on the reading page.
- **Do** separate content with 1px lines and space: navy to open a group, light gray inside it.
- **Do** ask for confirmation in the row itself and put focus on the safe answer.
- **Do** show category name and amount as text beside each wave.
- **Do** keep the 3px sea focus outline on every control, and respect reduced motion.

### Don't:
- **Don't** put stat cards, a donut or a table where the pavement and the list already answer.
- **Don't** lay stone texture under text on the reading page; it belongs to the pavement.
- **Don't** use the logo green outside the shore.
- **Don't** color spending red or income green.
- **Don't** add drop shadows, gradients as decoration, or a corner radius outside the three in use (10px, 12px, 28px).
- **Don't** give each category its own color; waves differ by thickness, position and name.
- **Don't** recolor or redraw the logo; its balloon already carries the waves of the pavement, in the same three colors.

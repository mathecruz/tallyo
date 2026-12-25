# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

People in Brazil who spend and forget to write it down. They tell Tallyo about a purchase on WhatsApp, then open the web app to check what was recorded and where the money went. Phone and desktop matter equally; neither is the secondary size.

## Product Purpose

Tallyo turns ordinary WhatsApp messages (text, audio, photos of receipts) into financial records without a form to fill in. It works when a person can trust that what they sent was understood, and can see their balance and where the money went at a glance.

## Positioning

The entry happens in the conversation the person already has open. The web app is where the records are read, checked and corrected, not where they are typed.

## Operating Context

- Records arrive from WhatsApp, read by an AI that extracts amount, description, type (in or out) and category. It can be wrong, so checking and deleting a record matter.
- The person can also ask for their balance on WhatsApp.
- The phone number links the WhatsApp conversation to the account; without the right number, messages do not reach it.

## Capabilities and Constraints

- Sign up, sign in, sign out.
- Overview: balance, total in, total out, spending per category, paginated records, deletion of a record.
- Amounts can be hidden on screen, for use near other people. This is not access protection.
- Personal data: only the phone number can be changed today.
- Categories: fixed costs, comfort, pleasures, goals, financial freedom, knowledge, general. Money in has no category.
- Interface in Brazilian Portuguese, amounts in reais (BRL).
- Not available today: creating or editing a record on the web, filtering by period, budgets.
- Stack: Angular with PrimeNG and Tailwind, served by Quarkus through Quinoa.

## Brand Commitments

- Name in lowercase: tallyo. Logo files in `tallyo-api/src/main/webui/public/` (`brandmarker.svg` with the name, `brand.svg` symbol only), both made from `docs/images/tallyo.svg`.
- Rente Finance (`~/workspace/rente`) is the reference for level of care and organization, not for its look.

## Evidence on Hand

No real customer data, testimonials or usage figures. Records shown in prototypes and captures are fictitious and must be identified as such.

## Product Principles

1. Reading comes first: the web app answers "was it recorded?" and "where did it go?" before anything else.
2. Every total can be traced to the records that form it.
3. Money out is information, not an alarm.
4. The AI can be wrong, so correcting it must be easy and safe.

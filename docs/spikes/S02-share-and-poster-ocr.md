# S02: Share intake probe and poster text recognition

**Context to load:** `../features/F12-share-intake-posters.md`, `../fixtures/whatsapp-captions.md`, `../decisions/ADR-0011-parser-pure-kotlin-on-device.md`, `../04-security-and-privacy.md` (intake safety). Skill: `run-spike`.
**Time box:** about 1 day. **Needs:** the phone, WhatsApp, Instagram, a browser, and 10 real competition posters (screenshots or forwarded images).

## Questions
A. When you share a WhatsApp message with a poster and caption, an Instagram post, or a web page to our app, what exactly arrives (text, caption, image URIs, link, source app)?
B. How good is on-device ML Kit text recognition on real posters (English), and how fast on this phone?

## Procedure
1. `spikes/S02/`: a tiny Android app that is a share target for text and images (single and multiple). On each share it displays and logs (to screen, never to a file with personal data) every field of the intent: action, MIME type, `EXTRA_TEXT`, `EXTRA_STREAM` list, `EXTRA_SUBJECT`, calling package if available.
2. Share, from each source: (a) WhatsApp message with image + caption, (b) WhatsApp text-only message with a link, (c) WhatsApp two images selected together, (d) Instagram post or story, (e) browser page, (f) a screenshot from the gallery. Fill the table.
3. Add ML Kit text recognition (Latin script, on-device) and run it on the 10 posters. Record time per image and the raw recognized text length. For each poster, note whether these were captured correctly: event name, date, time, venue, fee, prize, a URL or contact.
4. Check behavior with airplane mode on (the model must work offline) and the size impact of the bundled vs on-demand model.

## Results (fill in)
*Tested 2026-12-31 on POCO M2 Pro (Android 12) with `spikes/S02/` (`com.google.mlkit:text-recognition:16.0.1`).*

| Source | Intent action | Text arrives? | Image arrives? | Caption with image? | Source app known? |
|---|---|---|---|---|---|
| WhatsApp image + caption | `ACTION_SEND` | Yes | Yes | Yes (developer verified) | Not tested |
| WhatsApp text/link | | Not tested yet (deferred to F12) | | | |
| WhatsApp 2 images | | Not tested yet (deferred to F12) | | | |
| Instagram | | Not tested yet (deferred to F12) | | | |
| Browser | | Not tested yet (deferred to F12) | | | |
| Gallery screenshot | | Not tested yet (deferred to F12) | | | |

| Poster | OCR ms | Name | Date | Time | Venue | Fee | Prize | URL |
|---|---|---|---|---|---|---|---|---|
| Developer WhatsApp poster test | Working (exact ms not recorded) | Yes | | | | | | |
| Remaining 10-poster timing set | Deferred to F12 | | | | | | | |

## Decision rule
Intake design (F12) is accepted if the text and image reliably arrive from WhatsApp and at least one of Instagram or browser, and OCR captures date and venue correctly on at least 7 of 10 posters. If the caption does not travel with the image, F12 gets an explicit "paste the caption" step and a note-this-in-the-review-screen design; record it as a decision.

## Output
A table of what each source delivers, the OCR accuracy summary, and the poster test set kept outside git (private) for parser tests later.

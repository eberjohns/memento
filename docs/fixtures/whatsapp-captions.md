# Fixtures: real WhatsApp competition captions (phone numbers redacted)

Use these as parser test inputs (F12, spike S02). Organizers' personal phone numbers are replaced with `<PHONE-n>`; keep it that way (invariant 12: no real personal data in the repo). "Today" for the tests is **2026-12-31**, timezone `Asia/Kolkata`.

## Caption 1: online spaceathon
```
KOSMODROME 2027

Looking to make your vacation productive?

Join KOSMODROME 2027 – IIST's first-ever Nationwide Spaceathon, presented in association with Kepler Aerospace & Aerovity Advanced Systems.

🌌 48 Hours. Real Challenges. Hands-on Learning.

📅 Date: 16th & 17th January 2027
💻 Mode: Online
🏆 Prize Pool: ₹70,000/-
💰 Registration Fee: ₹499
👥 Team Size: 1–4 members

Whether you're into space, engineering, coding or problem-solving, make this vacation count by building skills that matter!

🔗 Register Now: https://kosmodrome.dhanakiist.org/

(For further details, check the website)
```
**Expected proposal:** event "KOSMODROME 2027", 2027-01-16 to 2027-01-17, no times given (all-day or flagged "time unknown"), mode online (no venue), prize 70000 INR, fee 499 INR (basis unclear: total or per head, flag), team size 1 to 4, organizer IIST (partners listed), link https://kosmodrome.dhanakiist.org/. No registration deadline given. Carry list for online hackathon: laptop, charger, stable internet.

## Caption 2: hackathon inside a fest
```
🚀 HACK.DEV – NATIONAL LEVEL HACKATHON 2027 💻🔥

Get ready to code, innovate, collaborate and create something extraordinary!

St. Joseph's College (Autonomous), Devagiri, Kozhikode, in association with ENVI FEST, proudly presents HACK.DEV, a 24-hour National Level Hackathon.

🏆 Prize Pool: ₹40,000
💰 Registration Fee: ₹300 per head
📅 Date: January 9 & 10, 2027
⏰ Time: 1:00 PM (Jan 9) – 1:00 PM (Jan 10)
📍 Venue: Block C, St. Joseph's College (Autonomous), Devagiri, Kozhikode

📌 Rules & Guidelines:
* Open to all UG and PG students from universities and colleges.
* Each team can have a maximum of 5 members.
* Participants from different colleges can form a team.
* College ID cards or valid ID proof are compulsory.
* Food will be provided to all participants during the event.

✨ Bring your ideas to life, challenge your creativity, and showcase your technical skills on a national platform!

🔗 Register Now: [www.envifest.in](https://www.envifest.in)

📞 For More Details:
* Gifty Merin Joy: <PHONE-1>
* Kavya Krishna: <PHONE-2>

🔥 Don't miss this opportunity to innovate, compete and win big!

HACK.DEV 2027 – Code Beyond Limits! 🚀
```
**Expected proposal:** event "HACK.DEV 2027", start 2027-01-09 13:00, end 2027-01-10 13:00 (24 h), venue "Block C, St. Joseph's College (Autonomous), Devagiri, Kozhikode" (place), fee 300 INR **per head** (basis explicit), prize 40000 INR, team max 5, mixed-college teams allowed, **ID proof required (carry list item)**, food provided, link envifest.in, two contacts. Related to the fest in caption 3 (same dates, venue, link).

## Caption 3: the parent fest with many sub-events
```
🚀⚡ GET READY FOR ENVI 9 – THE TECH FEST! ⚡

The Department of Computer Science, St. Joseph’s College (Autonomous), Devagiri, is back with ENVI 9 – Encoded Virtual Intelligence, our National Level Technical Fest!

💻 Hackathon – 9th & 10th January
🎯 Other Events – 12th January
📍 Venue – St. Joseph’s College, Devagiri

1. Hackathon: Develop innovative solutions to real-world problems through coding, creativity, and teamwork.

2. Star of ENVI: Showcase your talent, confidence, personality, and stage presence to become the Star of ENVI.

3. Escape Room: Solve exciting puzzles and hidden clues using teamwork and logical thinking.

4. UI/UX Design: Create visually appealing and user-friendly digital interfaces through innovative design.

5. Vibe Coding: Transform creative ideas into exciting digital projects using AI-powered coding.

6. Debate: Challenge perspectives and showcase your communication, critical thinking, and argumentation skills.

7. Ad Making: Create engaging advertisements that combine creativity, storytelling, and marketing skills.

8. CTF (Catch the Flag): Test your cybersecurity and problem-solving skills through thrilling digital challenges.

With exciting technical and non-technical events, challenges, creativity, and lots of fun, ENVI 9 is all about showcasing your talents and making memories! ✨

Certificates for all participants!

🚨 REGISTRATIONS ARE NOW OPEN!

🔗 REGISTER NOW:
[www.envifest.in](https://www.envifest.in)

With love,
TEAM ENVI 9
Department of Computer Science
St. Joseph’s College (Autonomous), Devagiri
```
**Expected proposal:** a **parent** event "ENVI 9" (venue St. Joseph's College, Devagiri; certificates for all participants; link envifest.in). **Years are missing**: "9th & 10th January" and "12th January" resolve to 2027 (next occurrence after today) and must be marked **inferred**. Sub-events: Hackathon (Jan 9 to 10), and seven others on Jan 12 without individual times (Star of ENVI, Escape Room, UI/UX Design, Vibe Coding, Debate, Ad Making, CTF). The user chooses which sub-events to track; the default is the parent plus none of the optional ones. **The Hackathon here is the same event as HACK.DEV in caption 2** (same dates, venue, link): merge them, not duplicate.

## Caption 4: deadline in the caption, event date probably only in the poster image
```
HIREATHON | K-ROC '27 ⚙️

All-Kerala 24-hour software and software + hardware challenge, by C-ROB TKMCE ,  in association with Department of Computer Science and Engineering

Build for 24 hours and get evaluated both individually and as a team. Do well and you get a shot at internships with our participating companies.

REGISTER NOW :

 https://tkmce-k-roc-27.vercel.app/register

Last date to register: 31 December ⏰
Get your team together and sign up.

Contact 📞
Goutham: <PHONE-3>
Adithya: <PHONE-4>
Benita: <PHONE-5>
```
**Expected proposal:** event "HIREATHON | K-ROC '27", 24 hours, organizer C-ROB TKMCE, **no event date in the caption** (proposal status: `incomplete: needs date`; OCR of the poster image should supply it; if not found the review screen asks). **Registration deadline 31 December: year missing, resolves to 2026 (today!) and is flagged "ends today"**. A deadline is not an event date: it creates a separate task "Register for HIREATHON" with `deadline_at`, online, phone, short estimate, which then ranks high in "What can I do now?". Three contacts, internship opportunity noted.

## What these captions teach the parser
1. **Dates come in many shapes:** `16th & 17th January 2027`, `January 9 & 10, 2027`, `9th & 10th January`, `31 December`, times like `1:00 PM (Jan 9) – 1:00 PM (Jan 10)`, durations like `48 Hours` and `24-hour`.
2. **Missing year** is common: infer the next occurrence relative to the date the message was received and mark the field inferred.
3. **Date roles differ:** event date, registration deadline, and other dates must not be confused.
4. **Incomplete captions:** the poster image may hold what the caption lacks; the proposal stays visibly incomplete until filled.
5. **Fest with sub-events:** parent event with optional children; the same event can arrive twice from different posts and must merge.
6. **Money has context:** `₹70,000/-` (prize), `₹300 per head` (fee basis), `₹499` (basis unknown: flag).
7. **Online vs offline:** `Mode: Online` means no venue and a different carry list.
8. **Requirements become carry-list items:** college ID proof, laptop, charger. Perks (food, certificates) become notes and an "after" checklist item (collect certificate).
9. **Contacts are personal data:** keep them as tappable details in the app, never in fixtures or logs.
10. **Emoji labels** (`📅 Date:`, `🏆 Prize Pool:`) are strong structure hints; plain-label variants (`Venue –`) must work too.

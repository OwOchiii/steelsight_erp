# Report 4: what changed

- **New draft:** `Report4_Software_Design_Document (2) DRAFT 2.docx` (260 pages)
- **Compared with:** `Report4_Software_Design_Document (2).docx`
- **Date:** 16/12/2026

"Page" is the page number printed in the new draft. "Old" is the page in (2) when Word lays it out; "-" means it is new or was not found. Rows that only change "ERP" to "web app", or only its capital letter, are left out.

## Added later on 16/12/2026: notice to the Admin about repeated violations

| Page | Where | Change |
| --- | --- | --- |
| 20 | Record of changes, 16/12/2026 | The notice is added; some wording of the row is shorter so that it stays on its page |
| 217 | 6.2.6, step 2 | The Admin gets one REPEATED_VIOLATIONS notice at a worse bonus level |
| 219 | Figure 87 | The notice is in step 13 |
| 221 | 6.2.7 | The notice comes at the 4th, 6th and 8th violation, for information only (BR-59) |

## Pictures

| Page | Figure | Change |
| --- | --- | --- |
| 21 | Figure 1 | "Web ERP" is "Web App" |
| 23 | Figure 2 | "web ERP" is "web app" (two boxes) |
| 24 | Figure 3 | Icon version at V40: GitHub Actions, Render Starter, web app |
| 26 | Figure 4 | Web app |
| 27 | Figure 5 | GitHub Actions and Render Starter, no GitLab |
| 59 | Figure 18b-2 | "South-west corner" is "South-east corner", and the small view symbol points north-west |
| 73 | Figure 18c | Old "Figure 18e" removed from inside the picture |
| 76 | Figure 18d | Old "Figure 18f" removed from inside the picture |
| 80 | Figure 18f | Base plate 0.25 m, not 2.25 m; old "Figure 18g" removed from inside the picture |
| 82 | Figure 18g-1 | Old "Figure 18i-1" removed from inside the picture |
| 83 | Figure 18g-2 | Old "Figure 18i-2" removed from inside the picture |
| 83 | Figure 18g-3 | Old "Figure 18i-3" removed from inside the picture |
| 84 | Figure 18g-4 | Old "Figure 18i-4" removed from inside the picture |
| 124 | Figure 39 | "web ERP" is "web app" |
| 128 | Figure 40 | Current roles and rights: only the Admin sees and corrects visits, the team leader only reads team tickets; no "settings" or "web ERP" |
| 159 | Figure 50a | Scan confirmed at 1.6 s |
| 169 | Figure 52 | Figures 52 to 109: all software diagrams (ERDs, package, class, sequence, state, integration) from the current code, in the plain PlantUML style. Figures 81 and 83 (pages 215, 216): the Admin, not HSE, records and corrects a visit |
| 239 | Figure 110 | Web app navigation; recording attendance is under ADMIN, no longer under HSE_OFFICER |
| 239 | Figure 111 | One violation for each missing item |
| 241 | Figure 113 | Login line removed |
| 243 | Figure 115 | "Send now" is "Copy last week"; deadline is Saturday 18:00 |
| 244 | Figure 116 | One violation for each missing item |
| 219 | Figure 87 | Step 13: REPEATED_VIOLATIONS to the Admin when the level dropped |
| 222 | Figure 93 | No comment, take or assign operations and no TicketComment class |
| 223 | Figure 94 | The Admin approves directly; no Take step |
| 223 | Figure 95 | In progress starts when the Admin asks an HSE officer, writes the facts or opens the attendance form; only an open ticket can be cancelled; the team leader only reads |
| 245 | Figure 117 | No comments; shows what the HSE Officer said |
| 247 | Figure 119 | No "Provisional" export; November can be exported from 03/12/2026 |

## Text and tables

| # | Page | Old | Section | Row | Before | Now |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | 19 | - | I. RECORD OF CHANGES | 11/12/2026 / M | (new) | 11/12/2026 / M / / Align with the code after migration V36 and Report 3 (6): GitHub Actions and ghcr.io are the CI/CD; Render Starter plan, which does not sleep; the browser application is called "web app" everywhere; day off and … |
| 2 | 20 | - | I. RECORD OF CHANGES | 14/12/2026 / M | (new) | 14/12/2026 / M / / Align with the code after migration V37 and Report 3 of 14/12/2026: both items missing is two violations, one for each item (BR-45; 4.5, 4.6, 5.3, 6.2.13); spoken reminders on CAM-02, CAM-03 and CAM-04 (BR-42); … |
| 3 | 20 | - | I. RECORD OF CHANGES | 15/12/2026 / M | (new) | 15/12/2026 / M / / Merge the camera edition with the software text of V36 and V37. Write Section 2.2.3 and Tables 19l and 19m again, since other sections refer to them. Correct the scan example in 4.4 and Figure 50a (confirmed at … |
| 4 | 20 | - | I. RECORD OF CHANGES | 16/12/2026 / M | (new) | 16/12/2026 / M / D / / Align the latest group version with the code after migration V40. "Web app" is the only name of the browser application, also in Figures 2 and 39. Remove the desktop login: the desktop application runs … |
| 5 | 21 | - | 1.1 System Context Diagram | Paragraph | (new) | [IMG rId9] |
| 6 | 22 | 17 | 1.1 System Context Diagram | 1 / Worker | … Face at CAM-01; Web app in a phone browser; Zalo / In: face image at the gate, tickets (appeal, attendance error, missing check-out, leave, other), Zalo link | … Face at CAM-01; web app in a phone browser; Zalo / In: face image at the gate, tickets (appeal, attendance error, missing check-out, day off, leave early, other), Zalo link |
| 7 | 22 | 17 | 1.1 System Context Diagram | 2 / Manager (team leader) | … of his team, comments on team tickets, overtime facts. Out: | … of his team, overtime facts. Out: |
| 8 | 22 | 17 | 1.1 System Context Diagram | 5 / Guard | … and detection settings after the desktop login. Out: live view, | … and detection settings (no login needed). Out: live view, |
| 9 | 22 | 17 | 1.1 System Context Diagram | 8 / Gate display and one powered speaker | … IN/OUT; Vietnamese attendance confirmation and CAM-02 gate PPE reminders / recorded-violation alerts. Work-area alerts remain in the control | … IN/OUT; Vietnamese attendance confirmation, PPE reminders (BR-42) and the recorded-violation warning of CAM-02. Alerts of CAM-03 and CAM-04 are shown in the control |
| 10 | 22 | - | 1.2 Multi-Tier System Architecture | Paragraph | (new) | [IMG rId10] |
| 11 | 23 | 18 | 1.2 Multi-Tier System Architecture | 3. AI and backend processing / Site … | … SQLite outbox. Cloud: Web app, notification service, Supabase PostgreSQL and Storage. / Run the AI on the site, keep the business rules and the data in the cloud. / AI runs next to the cameras, so no video leaves the site and … | … SQLite outbox. Cloud: web app, notification service, Supabase PostgreSQL and Storage. / Run the AI on the site, keep the business rules and the data in the cloud. / AI runs next to the cameras, so no video leaves the site and … |
| 12 | 24 | 19 | 1.3 Software Architecture | Paragraph | … code after migration V27 (25/11/2026). | … code after migration V40 (16/12/2026). |
| 13 | 24 | - | 1.3 Software Architecture | Paragraph | (new) | [IMG rId11] |
| 14 | 25 | 21 | 1.3 Software Architecture | Paragraph | … even while the Web app sleeps on the free tier of Render live in the | … even while the web app restarts or is being deployed live in the |
| 15 | 25 | - | 1.3 Software Architecture | Paragraph | (new) | [IMG rId12] |
| 16 | 27 | - | 1.5 Deployment | Paragraph | (new) | [IMG rId13] |
| 17 | 27 | 23 | 1.5 Deployment | 1 / Render web service (Starter plan) | 1 / Render free web service / One container of the Web app image (Java 17 JRE, non-root, sized for 512 MB) behind Render's HTTPS proxy, on $PORT. Render checks /actuator/health before switching to a new release. Flyway migrates … | 1 / Render web service (Starter plan) / One container of the web app image (Java 17 JRE, non-root, sized for 512 MB) behind Render's HTTPS proxy, on $PORT. Render checks /actuator/health before switching to a new release. Flyway … |
| 18 | 27 | 24 | 1.5 Deployment | 6 / GitHub | 6 / GitHub (for now) / GitHub Actions | 6 / GitHub / GitHub Actions |
| 19 | 27 | 24 | 1.5 Deployment | 7 / Cloudflare Tunnel (demo backup) | 8 / Cloudflare Tunnel (demo backup) / Exposes an Web app running on | 7 / Cloudflare Tunnel (demo backup) / Exposes a web app running on |
| 20 | 27 | 24 | 1.5 Deployment | 8 / Gate audio-visual station | 9 / Gate audio-visual | 8 / Gate audio-visual |
| 21 | 27 | 24 | 1.5 Deployment | 7 / GitLab (planned main repository) | 7 / GitLab (planned main repository) / The same pipeline with Semgrep and Trivy scans, the GitLab Container Registry and deploys from main | (deleted) |
| 22 | 27 | 24 | 1.5 Deployment | Paragraph | Release order: the Web app is deployed before a desktop application that depends on a new migration, because only the Web app changes the schema. Render's free service sleeps after 15 minutes idle and takes about a minute to … | Release order: the web app is deployed before a desktop application that depends on a new migration, because only the web app changes the schema. The Render service is on the Starter plan, which does not sleep; an outside uptime … |
| 23 | 29 | 25 | 1.6 Technology Stack and Justification | Backend / Schema migrations | … migrations V1 to V27, plus row level security after each run / Only the Web app changes the | … migrations V1 to V40, plus row level security after each run / Only the web app changes the |
| 24 | 29 | 26 | 1.6 Technology Stack and Justification | Backend / Scheduled jobs | … caught up after Render wakes / Routine status | … caught up after a restart / Routine status |
| 25 | 31 | 27 | 1.6 Technology Stack and Justification | Hosting / web app hosting | Hosting / Web app hosting / Render free web service / Runs the Web app container behind | Hosting / web app hosting / Render web service (Starter plan) / Runs the web app container behind |
| 26 | 31 | 28 | 1.6 Technology Stack and Justification | Hosting / Uptime monitor | … 5 minutes / Keeps the free Render service awake / Jobs and Zalo messages aren't delayed by Render sleeping (CR-13) | … 5 minutes / Reports when the site is down / An outage or a failed deploy is seen at once (CR-13) |
| 27 | 32 | - | 1.6 Technology Stack and Justification | CI/CD / Pipeline | (new) | CI/CD / Pipeline / GitHub Actions / Runs mvn verify on pushes and pull requests. From master, or by hand, it also builds the image and calls Render's deploy hook with that commit's tag / Only code that passes the tests reaches … |
| 28 | 32 | 28 | 1.6 Technology Stack and Justification | CI/CD / Image registry | CI/CD / Image registry, for now / GitHub Container Registry (ghcr.io/owochiii/steelsight_erp) / Holds the Web app image, tagged | CI/CD / Image registry / GitHub Container Registry (ghcr.io/owochiii/steelsight_erp) / Holds the web app image, tagged |
| 29 | 32 | 28 | 1.6 Technology Stack and Justification | CI/CD / Pipeline | CI/CD / Pipeline / GitLab CI/CD with a shared runner / Test, scan, build and deploy stages; merge requests stop after the scan / Only tested and scanned code reaches the live site | (deleted) |
| 30 | 32 | 28 | 1.6 Technology Stack and Justification | CI/CD / Code scan | CI/CD / Code scan / Semgrep, in GitLab CI/CD / Static analysis of the code / Finds security bugs before merge | (deleted) |
| 31 | 32 | 28 | 1.6 Technology Stack and Justification | CI/CD / Dependency scan | CI/CD / Dependency scan / Trivy, in GitLab CI/CD / Checks dependencies and the image for known vulnerabilities / Blocks known vulnerable libraries | (deleted) |
| 32 | 32 | 28 | 1.6 Technology Stack and Justification | CI/CD / Image registry | CI/CD / Image registry / GitLab Container Registry / Stores the Web app image tagged by commit / Render pulls the exact image that was tested | (deleted) |
| 33 | 32 | 28 | 1.6 Technology Stack and Justification | CI/CD / Deploy | CI/CD / Deploy / Render deploy hook, called by GitLab CI/CD from main / Tells Render which image to run / Releases happen only from the main branch | (deleted) |
| 34 | 32 | 28 | 1.6 Technology Stack and Justification | CI/CD / Testing and images, for now | CI/CD / Testing and images, for now / GitHub Actions / Runs mvn verify on pushes and pull requests. From master, or by hand, it also builds the image and calls Render's deploy hook with that commit's tag / Keeps tests and … | (deleted) |
| 35 | 32 | 29 | 1.6 Technology Stack and Justification | Paragraph | CI is GitHub Actions for now (tests on every push and pull request, the image published to ghcr.io/owochiii/steelsight_erp, deploy through the Render hook). The move to GitLab CI/CD with Semgrep and Trivy scans and the GitLab … | CI/CD is GitHub Actions (.github/workflows/ci.yml): mvn verify with Testcontainers on every push and pull request; from master, or by hand, it builds the image, publishes it to ghcr.io/owochiii/steelsight_erp tagged by commit, … |
| 36 | 33 | 30 | 1.7 Communication Protocols and Ports | HTTPS / 443 | … Uptime monitor -> Web app /actuator/health / Every 5 minutes, so the free service stays awake | … Uptime monitor -> web app /actuator/health / Every 5 minutes, to see that the site is up |
| 37 | 33 | 30 | 1.7 Communication Protocols and Ports | HTTPS / 443 | … / 443 / GitLab CI/CD -> Render deploy hook / Starts a deploy after the pipeline passes on main | … / 443 / GitHub Actions -> Render deploy hook / Starts a deploy after the tests pass on master |
| 38 | 33 | 30 | 1.7 Communication Protocols and Ports | HTTPS / 443 | … Render pulls the Web app image tagged by commit; GitLab Container Registry after the move | … Render pulls the web app image tagged by commit |
| 39 | 33 | 30 | 1.7 Communication Protocols and Ports | HTTPS / 443 | … site computer -> GitLab / git pull | … site computer -> GitHub / git pull |
| 40 | 33 | 30 | 1.7 Communication Protocols and Ports | HTTPS / 443 | … and pull request while the code is on GitHub | … and pull request |
| 41 | 34 | 31 | 2. PHYSICAL INFRASTRUCTURE AND SITE LAYOUT | Paragraph | … with Report 3. The SRS HW-01, HW-04, HW-05 and HW-08 names Hikvision DS-2CD1T41G2-LIU cameras, DS-3E1310P-EI/M managed PoE switch and DS-7108NI-Q1/M NVR. SteelSight reads the cameras directly and the NVR records independently. … | … with Report 3. Report 3 (HW-01, HW-05) names the Hikvision DS-2CD1T41G2-LIU cameras, the DS-3E1310P-EI/M managed PoE switch and the DS-7108NI-Q1/M NVR. Report 3 of 14/12/2026 also sets the camera acceptance items HW-08, MA-06, … |
| 42 | 37 | - | 2.1.2 Brands and Camera Models Compared | Paragraph | (new) | [IMG rId14] |
| 43 | 39 | 36 | 2.1.3 Decision: Hikvision DS-2CD1T41G2-LIU | Paragraph | … an independent reference. The available Report 3 HW-01 still uses 82°/45° and must be reconciled under CR-26. Neither value is | … an independent reference. Report 3 (HW-01) uses the same two values. Neither value is |
| 44 | 42 | - | 2.1.4 Housing, Optics and Electronics | Paragraph | (new) | [IMG rId15] |
| 45 | 42 | - | 2.1.4 Housing, Optics and Electronics | Paragraph | (new) | [IMG rId16] |
| 46 | 42 | - | 2.1.4 Housing, Optics and Electronics | Paragraph | (new) | [IMG rId17] |
| 47 | 44 | - | 2.1.5 Features that Matter for SteelSight | Paragraph | (new) | [IMG rId18] |
| 48 | 44 | - | 2.1.6 Pixel Density and Viewing Distance | Paragraph | (new) | [IMG rId19] |
| 49 | 47 | 44 | 2.1.7 Mounting Angle, Blind Zone and Stream Settings | CAM-04 / Area B - abutment M1 (the sand and … | … - abutment M1 and sand yard / South-east corner | … - abutment M1 (the sand and stone yard is not covered) / South-east corner |
| 50 | 48 | - | 2.2 Site Layout and Camera Coverage | Paragraph | (new) | [IMG rId20] |
| 51 | 48 | - | 2.2 Site Layout and Camera Coverage | Paragraph | (new) | [IMG rId21] |
| 52 | 49 | - | 2.2 Site Layout and Camera Coverage | Paragraph | (new) | [IMG rId22] |
| 53 | 51 | - | 2.2.1 Views of the Four Cameras and the Control Room on Site | Paragraph | (new) | [IMG rId23] |
| 54 | 52 | - | 2.2.1 Views of the Four Cameras and the Control Room on Site | Paragraph | (new) | [IMG rId24] |
| 55 | 53 | - | 2.2.1 Views of the Four Cameras and the Control Room on Site | Paragraph | (new) | [IMG rId25] |
| 56 | 54 | - | 2.2.1 Views of the Four Cameras and the Control Room on Site | Paragraph | (new) | [IMG rId26] |
| 57 | 55 | - | 2.2.1 Views of the Four Cameras and the Control Room on Site | Paragraph | (new) | [IMG rId27] |
| 58 | 56 | 53 | 2.2.2 Detailed Camera Installation Design | Paragraph | … status. This section implements HW-08, AC-06, MA-06 and proposed CR-25/26/27 of the revised SRS. It uses the | … status. This section covers HW-08, AC-06 and MA-06 of Report 3 and its proposed change requests CR-25/26/27. It uses the |
| 59 | 57 | - | 2.2.2.1 Elevation Drawings and Position Survey | Paragraph | (new) | [IMG rId28] |
| 60 | 58 | - | 2.2.2.1 Elevation Drawings and Position Survey | Paragraph | (new) | [IMG rId29] |
| 61 | 58 | - | 2.2.2.1 Elevation Drawings and Position Survey | Paragraph | (new) | [IMG rId30] |
| 62 | 59 | - | 2.2.2.1 Elevation Drawings and Position Survey | Paragraph | (new) | [IMG rId31] |
| 63 | 72 | - | 2.2.2.3 Ground Coverage, Blind Zones and Design Alternatives | Paragraph | (new) | [IMG rId32] |
| 64 | 72 | 70 | 2.2.2.3 Ground Coverage, Blind Zones and Design Alternatives | Paragraph | Figure 18c: Surveyed camera ground-coverage map, valid PPE footprints, blind zones and overlap (site CAD and | Figure 18c: Preliminary camera ground-coverage map on level ground: optical footprints and near-ground gaps (site CAD and |
| 65 | 74 | 71 | 2.2.2.4 Calibration and Mathematical Validation | Paragraph | … Agree tolerances before testing; suggested initial review | … Agree tolerances before testing. Report 3 (HW-08) proposes ±0.10 m for the lens height and ±2° for pitch, yaw and roll against the approved survey design; this report keeps these values as draft installation tolerances until … |
| 66 | 76 | - | 2.2.2.4 Calibration and Mathematical Validation | Paragraph | (new) | [IMG rId33] |
| 67 | 76 | 73 | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | … site staff. Figure 18c is a schematic connection detail, not structural approval. At CAM-01, use separately rated display and speaker mounts; verify combined support loading, enclosure/ventilation, protected cable entry, safe … | … site staff. Figure 18e is a schematic connection detail, not structural approval. At CAM-01, use separately rated display and speaker mounts; verify combined support loading, enclosure/ventilation, protected cable entry, safe … |
| 68 | 76 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | (new) | [IMG rId34] |
| 69 | 79 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | (new) | [IMG rId35] |
| 70 | 79 | 77 | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | Figure 18f: Dimensioned camera pole, bracket, base/anchor and junction-box drawing (approved site dimensions required) | Figure 18f: Camera pole, bracket, base/anchor and junction-box drawing (illustrative dimensions, not approved for fabrication) |
| 71 | 81 | 78 | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | … centre markers in Table 19n are predictions, not | … centre markers in Tables 19n-1 to 19n-4 are predictions, not |
| 72 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | (new) | [IMG rId36] |
| 73 | 81 | 79 | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | … and Point X (calibrated native RTSP frame; pending) | … and Point X (illustration; calibrated native RTSP frame pending) |
| 74 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | (new) | [IMG rId37] |
| 75 | 81 | 80 | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | … and exclusion boundaries (calibrated native RTSP frame; pending) | … and exclusion boundaries (illustration; calibrated native RTSP frame pending) |
| 76 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | (new) | [IMG rId38] |
| 77 | 81 | 80 | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | … and occlusion boundaries (calibrated native RTSP frame; pending) | … and occlusion boundaries (illustration; calibrated native RTSP frame pending) |
| 78 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | (new) | [IMG rId39] |
| 79 | 81 | 81 | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | … and far-bank exclusion (calibrated native RTSP frame; pending) | … and far-bank exclusion (illustration; calibrated native RTSP frame pending) |
| 80 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | (new) | 2.2.3 Gate Audio-Visual Station |
| 81 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | (new) | The gate has one audio-visual station at CAM-01: one HDMI display above the camera and one powered speaker on its own bracket (Figures 12a, 13 and 18a-1). Both are outputs of the site computer, not of a camera. The proposed … |
| 82 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | (new) | The display shows attendance only: the name, the time and IN or OUT of each valid scan (Section 7.3.2). Report 3 asks for a name and a clock at least 60 pixels high that can be read from point X (UI-05). The preferred candidate … |
| 83 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | (new) | The speaker says short Vietnamese sentences, one at a time (UI-06): the attendance confirmation with the name but not the time, the PPE reminders (BR-42) and the warning for a violation recorded by CAM-02. CAM-03 and CAM-04 … |
| 84 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | (new) | Report 3 also proposes limits for the gate audio (CR-28), which are not built yet: at most 8 waiting messages, with a recorded violation first, then a PPE reminder, then an attendance confirmation. A message that is too late is … |
| 85 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | (new) | Table 19l lists the proposed connections. The gate has its own AC supply and is not on the core UPS (Section 2.4), so the display and the speaker stop in a gate power cut while the AI, the NVR and the event queue go on (Section … |
| 86 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Connection / Design | (new) | Connection / Design / Length or load (survey pending) |
| 87 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Display signal / Active optical HDMI from … | (new) | Display signal / Active optical HDMI from the site computer / 15 m route + 5 m allowance = 20 m |
| 88 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Speaker signal / Balanced audio with a local … | (new) | Speaker signal / Balanced audio with a local patch lead of at most 2 m / 15 m route + 5 m allowance = 20 m |
| 89 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Display power / Separate gate AC supply | (new) | Display power / Separate gate AC supply / 25 W at most |
| 90 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Speaker power / Separate gate AC supply | (new) | Speaker power / Separate gate AC supply / 15 W example, 40 W allowance |
| 91 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Gate total / Display and speaker, without … | (new) | Gate total / Display and speaker, without interface losses / 40 W example, 65 W allowance |
| 92 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | (new) | Table 19l: Gate display and speaker connections (proposed) |
| 93 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | (new) | Table 19m lists the checks of the station. Report 3 (5.6) refers to it for HW-06, UI-05, UI-06, PE-02, RE-09 and CR-28. |
| 94 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Check ID / What is checked | (new) | Check ID / What is checked / Pass rule in Report 3 / Status |
| 95 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | AV-D01 to AV-D03 / Display: text size, … | (new) | AV-D01 to AV-D03 / Display: text size, reading at 1.5, 1.75 and 2.0 m from point X, result of valid and refused scans / UI-05: name and clock at least 60 px high; no false success. PE-01: name shown within 3 s in at least 95% of … |
| 96 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | AV-A01, AV-A02, AV-I01 / Speaker: sound … | (new) | AV-A01, AV-A02, AV-I01 / Speaker: sound level, speech that can be understood, start time, order and limit of the queue / UI-06: at least 70 dB at point X, at a safe level. PE-02: reminder within 2.5 s. Proposed (CR-28): warning … |
| 97 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | AV-I02, AV-M01 / Display, speaker or gate … | (new) | AV-I02, AV-M01 / Display, speaker or gate power fails and comes back / RE-09 (proposed): attendance, PPE, events and control-room alerts go on; the operator is warned where the fault can be detected; old messages are not played … |
| 98 | 81 | - | 2.2.2.5 Mechanical Mounting, Environmental Limits and ROI | Paragraph | (new) | Table 19m: Checks of the gate display and speaker (Not Run) |
| 99 | 85 | - | 2.3 PoE Switch | Paragraph | (new) | [IMG rId40] |
| 100 | 88 | - | 2.3 PoE Switch | Paragraph | (new) | [IMG rId41] |
| 101 | 88 | - | 2.3 PoE Switch | Paragraph | (new) | [IMG rId43] |
| 102 | 88 | - | 2.3 PoE Switch | Paragraph | (new) | [IMG rId44] |
| 103 | 90 | - | 2.3 PoE Switch | Paragraph | (new) | [IMG rId45] |
| 104 | 90 | - | 2.3 PoE Switch | Paragraph | (new) | [IMG rId46] |
| 105 | 91 | - | 2.3 PoE Switch | Paragraph | (new) | [IMG rId47] |
| 106 | 92 | - | 2.3 PoE Switch | Paragraph | (new) | [IMG rId48] |
| 107 | 95 | - | 2.4 Cabling, Power and Physical Wiring | Paragraph | (new) | [IMG rId49] |
| 108 | 96 | - | 2.4 Cabling, Power and Physical Wiring | Paragraph | (new) | [IMG rId50] |
| 109 | 96 | - | 2.4 Cabling, Power and Physical Wiring | Paragraph | (new) | [IMG rId51] |
| 110 | 97 | - | 2.4 Cabling, Power and Physical Wiring | Paragraph | (new) | [IMG rId52] |
| 111 | 98 | - | 2.4 Cabling, Power and Physical Wiring | Paragraph | (new) | [IMG rId53] |
| 112 | 98 | - | 2.4 Cabling, Power and Physical Wiring | Paragraph | (new) | [IMG rId54] |
| 113 | 98 | - | 2.4 Cabling, Power and Physical Wiring | Paragraph | (new) | [IMG rId55] |
| 114 | 99 | - | 2.4 Cabling, Power and Physical Wiring | Paragraph | (new) | [IMG rId56] |
| 115 | 99 | - | 2.4 Cabling, Power and Physical Wiring | Paragraph | (new) | [IMG rId57] |
| 116 | 99 | - | 2.4 Cabling, Power and Physical Wiring | Paragraph | (new) | [IMG rId58] |
| 117 | 101 | - | 2.4 Cabling, Power and Physical Wiring | Paragraph | (new) | [IMG rId59] |
| 118 | 101 | - | 2.4 Cabling, Power and Physical Wiring | Paragraph | (new) | [IMG rId60] |
| 119 | 102 | - | 2.4 Cabling, Power and Physical Wiring | Paragraph | (new) | [IMG rId61] |
| 120 | 102 | - | 2.4 Cabling, Power and Physical Wiring | Paragraph | (new) | [IMG rId62] |
| 121 | 102 | - | 2.4 Cabling, Power and Physical Wiring | Paragraph | (new) | [IMG rId63] |
| 122 | 102 | - | 2.4 Cabling, Power and Physical Wiring | Paragraph | (new) | [IMG rId64] |
| 123 | 110 | - | 2.4 Cabling, Power and Physical Wiring | Paragraph | (new) | [IMG rId65] |
| 124 | 110 | - | 2.5 Network Video Recorder and Disk | Paragraph | (new) | [IMG rId66] |
| 125 | 111 | - | 2.5 Network Video Recorder and Disk | Paragraph | (new) | [IMG rId67] |
| 126 | 112 | - | 2.5 Network Video Recorder and Disk | Paragraph | (new) | [IMG rId68] |
| 127 | 113 | - | 2.5 Network Video Recorder and Disk | Paragraph | (new) | [IMG rId69] |
| 128 | 116 | - | 2.7 Hardware Integration Tests and Risks | Target load / 4 | … GPU <90%; PE-08 agreed stream limits; RE-03 | … GPU <90%; PE-08 stream limits (Table 66); RE-03 |
| 129 | 117 | - | 2.7 Hardware Integration Tests and Risks | Gate AV integration / 4 + gate AV | … Correct attendance feedback; CAM-02 reminders and recorded alerts; queue latency; WAN/gate power loss / UI-05/06, HW-06, PE-01/02; record output timing, | … Correct attendance feedback; PPE reminders and recorded alerts; queue latency; WAN/gate power loss / UI-05/06, HW-06, PE-01/02, RE-09 (Table 19m); record output timing, |
| 130 | 117 | - | 2.7 Hardware Integration Tests and Risks | Paragraph | … sync support RE-01/02. For RE-03 remove | … sync support RE-01/02. Report 3 (RE-01) proposes at least 8 GiB free on the site computer at the start of that outage test. For RE-03 remove |
| 131 | 119 | - | 2.8 Bill of Materials and Upgrade Path | Cloud / Supabase (PostgreSQL 17, private … | … a Render web service; free tiers for the pilot, Supabase Pro when the photos pass the free quota / - / Database, photos, Web app | … a Render web service on the Starter plan; the Supabase free tier for the pilot, Supabase Pro when the photos pass the free quota / - / Database, photos, web app |
| 132 | 119 | - | 2.8 Bill of Materials and Upgrade Path | Powered gate speaker / Yamaha MS101-4 … | … Vietnamese attendance and CAM-02 gate PPE speech | … Vietnamese attendance and PPE speech |
| 133 | 124 | - | 3.1 Network Topology and Addressing | Paragraph | (new) | [IMG rId70] |
| 134 | 126 | - | 3.3 Authentication and Authorization | Guard or desktop operator / Desktop … | … application settings / Local password hashed with PBKDF2 / BR-73 | … application settings / No login. The application runs locally on the site computer, and its pages open only in the window that the application starts (launch token) / BR-73 |
| 135 | 127 | - | 3.3 Authentication and Authorization | Zones and cameras / - | Zones, cameras, company settings / - / | Zones and cameras / - / |
| 136 | 127 | - | 3.3 Authentication and Authorization | View all attendance, record or correct a … | … / - / Yes / Yes / | … / - / - / Yes / |
| 137 | 127 | - | 3.3 Authentication and Authorization | Create a ticket, view own tickets / Yes | … / Yes / Yes / TICKET_CREATE, TICKET_READ_OWN | … / Yes / - / TICKET_CREATE, TICKET_READ_OWN |
| 138 | 127 | - | 3.3 Authentication and Authorization | Read the team's tickets / - | Read and comment on the team's tickets | Read the team's tickets |
| 139 | 127 | - | 3.3 Authentication and Authorization | Read a PPE appeal and write the facts when … | Read and comment on a ticket when asked for facts / - / | Read a PPE appeal and write the facts when asked / - / |
| 140 | 127 | - | 3.3 Authentication and Authorization | Handle and decide tickets, decide appeals / - | … / - / Yes, not their own / TICKET_READ_ALL, TICKET_UPDATE_ALL, | … / - / Yes / TICKET_READ_ALL, TICKET_UPDATE_ALL, |
| 141 | 128 | - | 3.3 Authentication and Authorization | Paragraph | … Authorization matrix after V27 | … Authorization matrix after V40 |
| 142 | 128 | - | 3.3 Authentication and Authorization | Paragraph | (new) | [IMG rId71] |
| 143 | 130 | - | 3.4 Protection of Personal Data | Paragraph | … on Render and masked variables in CI (GitHub Actions now, GitLab later). They are never | … on Render and secrets in GitHub Actions. They are never |
| 144 | 132 | - | 4.1 Pipeline Overview | Paragraph | (new) | [IMG rId72] |
| 145 | 136 | - | 4.2.2 YOLO26 | Paragraph | (new) | [IMG rId73] |
| 146 | 137 | - | 4.2.2 YOLO26 | Paragraph | (new) | [IMG rId74] |
| 147 | 138 | - | 4.2.2 YOLO26 | Paragraph | (new) | [IMG rId75] |
| 148 | 141 | - | 4.2.3 InsightFace buffalo_l | Paragraph | (new) | [IMG rId76] |
| 149 | 141 | - | 4.2.3 InsightFace buffalo_l | Paragraph | … consent (Report 3, UC-46). Several photos are taken, each must hold exactly one clear face, and the vectors are saved in face_embedding; they are erased when the worker leaves (UC-47). | … consent (Report 3, UC-02). Several photos are taken, each must hold exactly one clear face, and the vectors are saved in face_embedding; they are erased when the worker leaves (UC-02). |
| 150 | 142 | - | 4.2.3 InsightFace buffalo_l | Paragraph | (new) | [IMG rId77] |
| 151 | 144 | - | 4.2.3 InsightFace buffalo_l | Paragraph | (new) | [IMG rId78] |
| 152 | 145 | - | 4.2.3 InsightFace buffalo_l | Paragraph | … an unknown person (UC-56) or by a manual check-in (UC-57). | … an unknown person (UC-07) or by a manual check-in (UC-15). |
| 153 | 146 | - | 4.2.4 Data Sets | Paragraph | (new) | [IMG rId79] |
| 154 | 147 | - | 4.2.4 Data Sets | Paragraph | (new) | [IMG rId80] |
| 155 | 148 | - | 4.2.4 Data Sets | Paragraph | (new) | [IMG rId81] |
| 156 | 150 | - | 4.2.4 Data Sets | Paragraph | … Web app violation types. | … and the violation types of the web app. |
| 157 | 156 | - | 4.4 Attendance Pipeline (CAM-01) | 8 / Feedback | … scans. See Section 2.2.3.6. / BR-72 | … scans. See Section 2.2.3. / BR-72 |
| 158 | 156 | - | 4.4 Attendance Pipeline (CAM-01) | Paragraph | … verified as implemented): after desktop login, validate unique camera code, authorized zone/role, RTSP endpoint and a decodable current frame at the intended main stream settings before saving; reject or flag | … verified as implemented): before saving, validate unique camera code, authorized zone/role, RTSP endpoint and a decodable current frame at the intended main stream settings; reject or flag |
| 159 | 158 | - | 4.4 Attendance Pipeline (CAM-01) | SCANNER_TOGGLE_SECONDS / 300 s | … is allowed (MSG50). | … is allowed (MSG50). Before the shift ends, a check-out needs an open or approved leave early request for that shift or day off request for that day; otherwise nothing is recorded and the gate screen shows when the shift ends … |
| 160 | 158 | - | 4.4 Attendance Pipeline (CAM-01) | Paragraph | … taken from the processing frame (at most 1280 pixels wide). SCRFD-10GF, the det_10g.onnx | … taken from the full camera frame, not the 1280-pixel processing frame (Section 4.3), so the 36-pixel minimum is measured on native pixels. SCRFD-10GF, the det_10g.onnx |
| 161 | 159 | - | 4.4 Attendance Pipeline (CAM-01) | Paragraph | … 0.4 s and 1.2 s match the same account and are more than 1 s apart, so the person is confirmed at 1.2 s. The match at 0.8 s is too close to the first vote and is not counted. If | … 0.4 s and 1.6 s match the same account and are more than 1 s apart, so the person is confirmed at 1.6 s. The matches at 0.8 s and 1.2 s are less than 1 s after the first vote and are not counted. If |
| 162 | 159 | - | 4.4 Attendance Pipeline (CAM-01) | Paragraph | (new) | [IMG rId82] |
| 163 | 160 | - | 4.5 PPE Pipeline (CAM-02, CAM-03, CAM-04) | Paragraph | (new) | [IMG rId83] |
| 164 | 161 | - | 4.5 PPE Pipeline (CAM-02, CAM-03, CAM-04) | MISSING / t reaches 1.5 s | … / REMINDED / CAM-02: enqueue one spoken gate reminder; CAM-03/04: control-room Live Monitor indicator. No violation saved yet. / BR-42 | … / REMINDED / One spoken reminder on the speaker, for CAM-02, CAM-03 and CAM-04. With both items missing it is one sentence for both. Nothing is saved. / BR-42 |
| 165 | 161 | - | 4.5 PPE Pipeline (CAM-02, CAM-03, CAM-04) | REMINDED / t reaches 10 s (hard hat) or 3 s … | … VIOLATION RECORDED / Apply BR-45 combined-item logic; durably save event and evidence, show alert, and play warning. CAM-02 uses gate speaker; CAM-03/04 remain control-room audio/visual alerts. / BR-43 | … VIOLATION RECORDED / Build one event for each missing item (BR-45); durably save the event and evidence, and show the alert on the Live Monitor. For CAM-02 the gate speaker also gives a warning (CR-28). / BR-43 |
| 166 | 161 | - | 4.5 PPE Pipeline (CAM-02, CAM-03, CAM-04) | Proposed CR-27 extension to the existing … | … cooldown (BR-44) and combined-item rule (BR-45). HSE shall | … cooldown (BR-44) and the rule of one violation for each missing item (BR-45). HSE shall |
| 167 | 161 | - | 4.5 PPE Pipeline (CAM-02, CAM-03, CAM-04) | Paragraph | … items are missing, Report 3 asks for one violation of the type NO_HARD_HAT_AND_VEST (BR-45). The vest timer reaches its threshold first (3 s). If the hard hat is also missing at that moment, the vest violation is held: if the … | … items are missing, the two state machines run side by side and the result is two violations, one NO_VEST and one NO_HARD_HAT (BR-45). The vest timer ends first (3 s) and its violation is saved at once; if the hard hat is still … |
| 168 | 161 | - | 4.5 PPE Pipeline (CAM-02, CAM-03, CAM-04) | Paragraph | … specified in Section 2.2.3.6; verify in code | … specified in Section 2.2.3; verify in code |
| 169 | 162 | - | 4.6 Events and Evidence | / type, time / violation_type, detected_at | … violation_type, detected_at / NO_HARD_HAT, NO_VEST or NO_HARD_HAT_AND_VEST; start of the | … violation_type, detected_at / NO_HARD_HAT or NO_VEST, one event per item (BR-45); start of the |
| 170 | 163 | - | 4.7 Failure Handling | Web app restarting or being deployed on … | Web app asleep on Render / Nothing to detect on the site / The desktop never calls the Web app. Database triggers attach the visit, write the CHECK_IN, CHECK_OUT and VIOLATION_ALERT notices and queue the Zalo delivery; the Web … | Web app restarting or being deployed on Render / Nothing to detect on the site / The desktop never calls the web app. Database triggers attach the visit, write the CHECK_IN, CHECK_OUT and VIOLATION_ALERT notices and queue the … |
| 171 | 163 | - | 4.7 Failure Handling | Gate display unavailable / Output status … | … PPE; operator warning/manual fallback. | … PPE; operator warning/manual fallback (RE-09, proposed MSG64). |
| 172 | 163 | - | 4.7 Failure Handling | Gate audio unavailable / Output/driver … | … visual/control-room alerts, notify operator. | … visual/control-room alerts, notify operator (RE-09, proposed MSG64). |
| 173 | 163 | - | 4.7 Failure Handling | Audio queue busy or stale / Queue age, … | … reminders without dropping records. | … reminders without dropping records (proposed CR-28, MSG65). |
| 174 | 165 | - | 4.8 Model Training and Validation | RTSP and recovery (PE-08, RE-03) / Proposed … | … (PE-08, RE-03) / Agreed stream limits; offline and reconnect each ≤10 s / 24–48 h concurrent; disconnect/restore individual cameras | … (PE-08, RE-03) / Proposed per camera: valid stream ≥99.5%, frame loss ≤1%, frame age p95 ≤500 ms, jitter p95 ≤100 ms; offline and reconnect each ≤10 s / 48 h concurrent (24 h preliminary); disconnect/restore individual cameras |
| 175 | 165 | - | 4.8 Model Training and Validation | Input image (PE-09) / Proposed: native 2560 … | (new) | Input image (PE-09) / Proposed: native 2560 × 1440; face ≥36 px, person ≥40 px high; frames older than 1 s rejected / Sharpness, exposure and PPE size limits are set by calibration, then tested on separate data |
| 176 | 165 | - | 4.8 Model Training and Validation | Lighting (AC-08) / Proposed: AC-01, AC-02, … | (new) | Lighting (AC-08) / Proposed: AC-01, AC-02, AC-03 and AC-07 met in each approved light condition / Conditions without enough evidence stay outside the approved coverage |
| 177 | 165 | - | 4.8 Model Training and Validation | Gate output failure (RE-09) / Proposed: no … | (new) | Gate output failure (RE-09) / Proposed: no lost event and no old message played again / Disconnect HDMI, audio and gate power safely (Table 19m) |
| 178 | 165 | - | 4.8 Model Training and Validation | Paragraph | … date. CR-25 to CR-27 remain proposed until | … date. CR-25 to CR-28 remain proposed until |
| 179 | 166 | - | 4.9 Camera Requirement Traceability and Verification Plan | HW-01/02/08; AC-06 / 2.1; 2.2; 2.2.2; Tables … | … 2.2; 2.2.2; Tables 19a-f / CAL/INS: measured | … 2.2; 2.2.2; Tables 19a to 19w / CAL/INS: measured |
| 180 | 166 | - | 4.9 Camera Requirement Traceability and Verification Plan | HW-06; UI-05/06; PE-01/02; BR-42/43/72; … | … CR-24 / 2.2.3; Figures 12a/13/18a-1; Tables | … CR-24 / 2.2.3; Table 19m; Figures 12a/13/18a-1; Tables |
| 181 | 166 | - | 4.9 Camera Requirement Traceability and Verification Plan | PE-09; BR-28/41; CR-26 / 2.1.6–2.1.7; 4.3 | (new) | PE-09; BR-28/41; CR-26 / 2.1.6–2.1.7; 4.3 / AI: native and processed frames, quality limits, stale frames; Not Run |
| 182 | 166 | - | 4.9 Camera Requirement Traceability and Verification Plan | AC-08 / 2.1; 2.2.2; 4.8 | (new) | AC-08 / 2.1; 2.2.2; 4.8 / AI: light level, camera mode and results for each condition; Not Run |
| 183 | 166 | - | 4.9 Camera Requirement Traceability and Verification Plan | RE-09; CR-28; MSG63–65 / 2.2.3; Table 19m; … | (new) | RE-09; CR-28; MSG63–65 / 2.2.3; Table 19m; 4.7 / AV: output and power faults, queue, no replay; Not Run |
| 184 | 166 | - | 4.9 Camera Requirement Traceability and Verification Plan | Paragraph | Use official Report | Report 3 (Table 110) lists the same links with proposed case IDs (TC-*). Use official Report |
| 185 | 166 | - | 4.9 Camera Requirement Traceability and Verification Plan | Report 5, Sections 1.3, 3.3, 4 and 5.3–5.4, … | … available Report5_Test_Documentation records M12 (manual system testing with the deployed build/site devices) and M13 (supervisor acceptance) as | … available Report5_Test_Documentation records M13 (manual system testing with the deployed build/site devices) and M14 (supervisor acceptance) as |
| 186 | 167 | - | 4.9 Camera Requirement Traceability and Verification Plan | OPT-01–04 / 2.1.3/2.2.2.4; model, lens and … | … and residuals / M12; DET-VIS physical / | … and residuals / M13; DET-VIS physical / |
| 187 | 167 | - | 4.9 Camera Requirement Traceability and Verification Plan | GEO-01–04 / 2.2.2.2–4; projection, markers, … | … error sheet / M12; HW-08/AC-06 / Not | … error sheet / M13; HW-08/AC-06 / Not |
| 188 | 167 | - | 4.9 Camera Requirement Traceability and Verification Plan | MNT-01–04 / 2.2.2.5; mechanical | MNT-01–04 / 2.2.2.5–6; mechanical / ROI / Approved drawing, as-built photos, ROI vertices / M12 / M13 / Not Run | MNT-01–04 / 2.2.2.5; mechanical / ROI / Approved drawing, as-built photos, ROI vertices / M13 / M14 / Not Run |
| 189 | 167 | - | 4.9 Camera Requirement Traceability and Verification Plan | CAB-01–05 / 2.4; per-segment Cat6 acceptance | … PoE/RTSP logs / M12 / M13 / Not Run | … PoE/RTSP logs / M13 / M14 / Not Run |
| 190 | 167 | - | 4.9 Camera Requirement Traceability and Verification Plan | PWR-01 / 2.4; day/night/transition and UPS | … outage log / M12; HW-04 / Not | … outage log / M13; HW-04 / Not |
| 191 | 167 | - | 4.9 Camera Requirement Traceability and Verification Plan | NET-01–05 / 2.6–2.7; simultaneous AI/NVR | … latency logs / M12; PE-05/08 / Not | … latency logs / M13; PE-05/08 / Not |
| 192 | 167 | - | 4.9 Camera Requirement Traceability and Verification Plan | AI-FACE / 4.3–4.4; Point X | … identity results / M12; DET-IDG / AC-01 | … identity results / M13; DET-IDG / AC-01 |
| 193 | 167 | - | 4.9 Camera Requirement Traceability and Verification Plan | AI-PPE / 4.3; person/helmet/vest at markers | … and distance / M12; DET-SAF / AC-03/06/07 | … and distance / M13; DET-SAF / AC-03/06/07 |
| 194 | 167 | - | 4.9 Camera Requirement Traceability and Verification Plan | AV-01 / 2.2.3, Table 19m; display/speaker | AV-01 / 2.2.3; display/speaker / Readability, SPL/noise, event timing, failure recovery / M12; HW-06 / UI-05/06 / Not Run | AV-01 / 2.2.3, Table 19m; display/speaker / Readability, SPL/noise, event timing, failure recovery / M13; HW-06 / UI-05/06 / RE-09 / Not Run |
| 195 | 167 | - | 4.9 Camera Requirement Traceability and Verification Plan | SAT-01 / 4.9; acceptance | SAT-01 / 2.2.2.6; acceptance / Corrective actions, approvals, sign-off / M13 / Not Run | SAT-01 / 4.9; acceptance / Corrective actions, approvals, sign-off / M14 / Not Run |
| 196 | 168 | - | 4.9 Camera Requirement Traceability and Verification Plan | HW-01 / CR-26 | … / Report 3 Vietnamese comparison copy: 82°/45° provisional; Report 4: 78°/45° independent calculation inputs; no installed-unit FOV verified. / OPT-01–04; approve common measured or provisional baseline, update Report 3 and … | … / Report 3 (HW-01) and Report 4 both use 78°/45° as design inputs; no installed-unit FOV verified. / OPT-01–04; approve the shared baseline after measurement; recalculate if the measured values differ. |
| 197 | 168 | - | 4.9 Camera Requirement Traceability and Verification Plan | HW-04 / HW-05 | … measured logs; approve loss/jitter/latency limits before testing. | … measured logs; approve the PE-08 loss, jitter and frame age limits before testing. |
| 198 | 168 | - | 4.9 Camera Requirement Traceability and Verification Plan | HW-08 / MA-06 | … MNT-01–04, AV-01, SAT-01; M12/M13 Not started in | … MNT-01–04, AV-01, SAT-01; M13/M14 Not started in |
| 199 | 168 | - | 4.9 Camera Requirement Traceability and Verification Plan | Paragraph | … Report 5 contains M12 and M13 as Not started; | … Report 5 contains M13 and M14 as Not started; |
| 200 | 168 | - | 5. DATABASE DESIGN | Paragraph | … after Flyway migration V27 (25/11/2026). The cloud database is the shared record of the Web app and the | … after Flyway migration V40 (16/12/2026). The cloud database is the shared record of the web app and the |
| 201 | 168 | - | 5.1 Data Stores | Cloud database / Supabase PostgreSQL 17 with … | … (Flyway V1 to V27 in src/main/resources/db/migration) | … (Flyway V1 to V40 in src/main/resources/db/migration) |
| 202 | 169 | - | 5.2 Domains and Entity Relationships | Paragraph | (new) | [IMG rId84] |
| 203 | 170 | - | 5.2 Domains and Entity Relationships | 5 / Tickets | … errors, missing check-outs, leave and others. | … errors, missing check-outs, day off and leave early requests, and others. |
| 204 | 170 | - | 5.2 Domains and Entity Relationships | 7 / Month Closing, Settings and Jobs | … of report exports, company options and the run | … of report exports, the appeal and explanation periods and the run |
| 205 | 170 | - | 5.2 Domains and Entity Relationships | Paragraph | (new) | [IMG rId85] |
| 206 | 171 | - | 5.3.1 Identity and Access Management | Paragraph | (new) | [IMG rId86] |
| 207 | 175 | - | 5.3.2 Teams, Zones and Shifts | Paragraph | (new) | [IMG rId87] |
| 208 | 176 | - | 5.3.2 Teams, Zones and Shifts | 3 / code | … it (SRS 3.2.23, 3.2.30; V26) | … it (SRS 3.2.23, 3.2.29; V26) |
| 209 | 178 | - | 5.3.3 Attendance | Paragraph | … through face_embedding: the Web app queues a photo, and the detection app computes the vector. A check_in row is one site visit, written by the detection app when a face is matched at the gate, or entered by hand by an HSE … | … through face_embedding: the web app queues a photo, and the detection app computes the vector. A check_in row is one site visit, written by the detection app when a face is matched at the gate, or entered by hand by the Admin. … |
| 210 | 178 | - | 5.3.3 Attendance | Paragraph | (new) | [IMG rId88] |
| 211 | 180 | - | 5.3.3 Attendance | 14 / incomplete | … shift end (BR-35). Defaults to false | … shift end (BR-35). Never set by the system on a visit with no shift (V37). Defaults to false |
| 212 | 180 | - | 5.3.3 Attendance | 16 / incomplete_notified_at | (new) | 16 / incomplete_notified_at / timestamptz / 8 bytes / / Yes / No / When the 23:00 job told the person of the Incomplete visit; each visit is told once (SRS 1.2.9) |
| 213 | 180 | - | 5.3.3 Attendance | 17 / event_id | 16 / event_id / | 17 / event_id / |
| 214 | 180 | - | 5.3.3 Attendance | 18 / version | 17 / version / | 18 / version / |
| 215 | 180 | - | 5.3.3 Attendance | 19 / created_at | 18 / created_at / | 19 / created_at / |
| 216 | 180 | - | 5.3.3 Attendance | 20 / updated_at | 19 / updated_at / | 20 / updated_at / |
| 217 | 181 | - | 5.3.3 Attendance | Paragraph | … after the shift end plus 20 minutes without an overtime shift (BR-34). It is paid | … after the shift end, when the check-out is more than 20 minutes late, without an overtime shift (BR-34, WF 1.2.10). It is paid |
| 218 | 182 | - | 5.3.3 Attendance | 5 / start_at | … the shift end plus 20 minutes | … the shift end (visit_end, so the end of an overtime shift the visit ran on into) |
| 219 | 182 | - | 5.3.3 Attendance | 12 / leader_note | 12 / leader_note / text / Variable / / Yes / No / The team leader's note for the Admin, up to 500 characters | (deleted) |
| 220 | 182 | - | 5.3.4 PPE Violations and Safety Score | Paragraph | (new) | [IMG rId89] |
| 221 | 183 | - | 5.3.4 PPE Violations and Safety Score | 4 / violation_type | … / No / NO_HARD_HAT, NO_VEST or NO_HARD_HAT_AND_VEST when both are missing (BR-45). NO_GLOVES and NO_HARNESS | … / No / NO_HARD_HAT or NO_VEST; both items missing gives two rows, one per item (BR-45). NO_HARD_HAT_AND_VEST, NO_GLOVES and NO_HARNESS |
| 222 | 186 | - | 5.3.5 Tickets | Paragraph | … is ADMIN, and an Admin can't handle a ticket they opened. The team leader of the person who opened a ticket can read it and comment, but not decide it. The Admin can ask an HSE Officer for the facts of a shift, who can then … | … is ADMIN, and the one Admin account, which decides every ticket, opens none (V31). The team leader of the person who opened a ticket can read it, but not decide it. For a PPE appeal (and only then), the Admin can ask the HSE … |
| 223 | 186 | - | 5.3.5 Tickets | Paragraph | (new) | [IMG rId90] |
| 224 | 187 | - | 5.3.5 Tickets | Paragraph | … of ticket. The five categories of BR-60 have a code: PPE appeal, Attendance error, Missing check-out, Leave request and Other. Older | … of ticket. The six categories of BR-60 have a code: PPE appeal, Attendance error, Missing check-out, Day off request (code LEAVE), Leave early request (LEAVE_EARLY) and Other. Older |
| 225 | 188 | - | 5.3.5 Tickets | 6 / assignee_id | … / The Admin working on it | … / The Admin who started to handle it; set by the web app, nobody is assigned by hand |
| 226 | 188 | - | 5.3.5 Tickets | 13 / shift_id | … attendance error, missing check-out or leave request; one open ticket | … attendance error, missing check-out, leave early request or an older leave ticket; one open ticket |
| 227 | 189 | - | 5.3.5 Tickets | 17 / leave_type | … UNPAID for a leave request | … UNPAID for a day off or leave early request |
| 228 | 189 | - | 5.3.5 Tickets | 18 / leave_from | … Start of the leave | … Start of the leave, on older leave tickets only (before V35) |
| 229 | 189 | - | 5.3.5 Tickets | 19 / leave_to | … End of the leave; required with leave_from, | … End of the leave on older leave tickets; required with leave_from, |
| 230 | 189 | - | 5.3.5 Tickets | 20 / day_from | (new) | 20 / day_from / date / 4 bytes / / Yes / No / First day of a day off request (BR-68) |
| 231 | 189 | - | 5.3.5 Tickets | 21 / day_to | (new) | 21 / day_to / date / 4 bytes / / Yes / No / Last day of a day off request; required with day_from, and not before it |
| 232 | 189 | - | 5.3.5 Tickets | 22 / zone_id | 20 / zone_id / | 22 / zone_id / |
| 233 | 189 | - | 5.3.5 Tickets | 23 / photo_path | 21 / photo_path / | 23 / photo_path / |
| 234 | 189 | - | 5.3.5 Tickets | 24 / resolved_at | 22 / resolved_at / | 24 / resolved_at / |
| 235 | 189 | - | 5.3.5 Tickets | 25 / cancelled_at | 23 / cancelled_at / | 25 / cancelled_at / |
| 236 | 189 | - | 5.3.5 Tickets | 26 / version | 24 / version / | 26 / version / |
| 237 | 189 | - | 5.3.5 Tickets | 27 / created_at | 25 / created_at / | 27 / created_at / |
| 238 | 189 | - | 5.3.5 Tickets | 28 / updated_at | 26 / updated_at / | 28 / updated_at / |
| 239 | 189 | - | 5.3.5 Tickets | 29 / deleted_at | 27 / deleted_at / | 29 / deleted_at / |
| 240 | 189 | - | 5.3.5 Tickets | Paragraph | Table 87 (ticket_comment). A message on a ticket. | Table 87 (ticket_comment). Comments written before V40. Tickets have no comments any more, so the web app no longer reads or adds rows; the table only keeps the old ones. |
| 241 | 190 | - | 5.3.5 Tickets | Paragraph | … facts of a ticket; they may read it and comment (SRS 3.1.3). | … facts of a PPE appeal; they may read it and write the facts (SRS 3.1.3). |
| 242 | 190 | - | 5.3.6 Notifications | Paragraph | … saved in the Web app first and shown in the Web app; then a delivery row says whether Zalo still has to send it (BR-15, BR-16). A notice stores its kind and parameters, not words, so each page shows it in the reader's language … | … saved in the web app first and shown in the web app; then a delivery row says whether Zalo still has to send it (BR-15, BR-16). A notice stores its kind and parameters, not words, so each page shows it in the reader's language … |
| 243 | 190 | - | 5.3.6 Notifications | Paragraph | (new) | [IMG rId91] |
| 244 | 193 | - | 5.3.7 Month Closing, Settings and Jobs | Paragraph | (new) | [IMG rId92] |
| 245 | 193 | - | 5.3.7 Month Closing, Settings and Jobs | 5 / provisional | … No / True when the month wasn't locked yet, so the figures may still change | … No / True for a file exported before its month was locked (before V36); since then a month is exported only once it is locked, so it is always false |
| 246 | 194 | - | 5.3.7 Month Closing, Settings and Jobs | Paragraph | … 94 (company_setting). The company options, in a single | … 94 (company_setting). The working-day periods for appeals and explanations, in a single |
| 247 | 194 | - | 5.3.7 Month Closing, Settings and Jobs | 2 / appeal_working_days | 3 / appeal_working_days / | 2 / appeal_working_days / |
| 248 | 194 | - | 5.3.7 Month Closing, Settings and Jobs | 3 / explanation_working_days | 4 / explanation_working_days / | 3 / explanation_working_days / |
| 249 | 194 | - | 5.3.7 Month Closing, Settings and Jobs | 4 / version | 5 / version / | 4 / version / |
| 250 | 194 | - | 5.3.7 Month Closing, Settings and Jobs | 2 / half_day_unexplained | 2 / half_day_unexplained / boolean / 1 byte / / No / No / On: an unexplained missing check-out is paid 50% of the shift; off: 0 hours and To review (BR-36). The Admin sets it on Company Settings. Defaults to false | (deleted) |
| 251 | 194 | - | 5.3.7 Month Closing, Settings and Jobs | Paragraph | … missed while the Web app slept is caught up once (SRS 3.2.38, CR-12). | … missed while the web app was down is caught up once (SRS 3.2.37, CR-12). |
| 252 | 194 | - | 5.4 Functions, Triggers and Row Level Security | Paragraph | … it and the Web app may be asleep on Render's free tier. Table 96 lists | … it and the web app may be down or restarting. Table 96 lists |
| 253 | 195 | - | 5.4 Functions, Triggers and Row Level Security | 3 / close_stale_check_ins(time_zone) | … 20 minutes after its shift end and closes it 4 hours after; a visit with no shift closes once its day has passed (BR-35). Called by the detection app and the 23:00 | … 20 minutes after visit_end and closes it 4 hours after; a visit with no shift, or whose shift was cancelled, closes once its day has passed and is not flagged (BR-35, V37). Called by the detection app, the hourly job and the … |
| 254 | 197 | - | 5.7 Schema History | Paragraph | … migrations V1 to V27. Table 99 groups | … migrations V1 to V40. Table 99 groups |
| 255 | 198 | - | 5.7 Schema History | V28 to V40 / The 23:00 job tells each … | (new) | V28 to V40 / The 23:00 job tells each Incomplete visit once (V28, check_in.incomplete_notified_at); an Admin warning for open visits (V29, removed again in V30, which brings workflows 1.2.9 and 1.2.10 back to Report 3); one Admin … |
| 256 | 198 | - | 5.7 Schema History | Paragraph | … runs V1 to V27 and checks the | … runs V1 to V40 and checks the |
| 257 | 198 | - | 5.8 Differences from the Report 3 Data Model | Table / Earlier model | … / Schema after V27 / Why | … / Schema after V40 / Why |
| 258 | 198 | - | 5.8 Differences from the Report 3 Data Model | pending_overtime / hours; check_in_id one to … | … also user_id, overtime_shift_id, leader_note, decided_at / One | … also user_id, overtime_shift_id, decided_at / One |
| 259 | 199 | - | 5.8 Differences from the Report 3 Data Model | ticket / leave_start, leave_end | … leave_start, leave_end / leave_from, leave_to; also cancelled_at / A ticket can be | … leave_start, leave_end / day_from, day_to (V35); leave_from and leave_to stay for older tickets; also cancelled_at / A day off runs from one day to another with no clock times; a ticket can be |
| 260 | 199 | - | 5.8 Differences from the Report 3 Data Model | ticket_category / category_name, … | … active / The five categories of BR-60 | … active / The six categories of BR-60 |
| 261 | 199 | - | 5.9 Backup and Recovery | Paragraph | … schema is at V27. | … schema is at V40. |
| 262 | 200 | - | 6. DETAILED SOFTWARE DESIGN | Paragraph | … the code after V27. Every class name, | … the code after V40. Every class name, |
| 263 | 200 | - | 6.1.1 Web App | Paragraph | (new) | [IMG rId93] |
| 264 | 201 | - | 6.1.1 Web App | 04 / identity | … that record" check), Permissions, CompanySettings | … that record" check), Permissions |
| 265 | 201 | - | 6.1.1 Web App | 08 / ticketing | … Ticket, TicketCategory, CategoryCode, TicketComment, TicketStatus, TicketOutcome; TicketService | … Ticket, TicketCategory, CategoryCode, TicketStatus, TicketOutcome; TicketService |
| 266 | 201 | - | 6.1.1 Web App | 13 / jobs | … jobs of SRS 3.2.38) | … jobs of SRS 3.2.37) |
| 267 | 201 | - | 6.1.1 Web App | 15 / resources | … db/migration V1 to V27 (Flyway) | … db/migration V1 to V40 (Flyway) |
| 268 | 202 | - | 6.1.2 Desktop Application | Paragraph | (new) | [IMG rId94] |
| 269 | 204 | - | 6.2 Feature Design | 6.2.8 / Tickets | … / ticket, ticket_category, ticket_comment, ticket_participant / TKT | … / ticket, ticket_category, ticket_participant / TKT |
| 270 | 204 | - | 6.2.1 Sign-in and Session | Paragraph | (new) | [IMG rId95] |
| 271 | 204 | - | 6.2.1 Sign-in and Session | Paragraph | (new) | [IMG rId96] |
| 272 | 205 | - | 6.2.1 Sign-in and Session | Paragraph | (new) | [IMG rId97] |
| 273 | 205 | - | 6.2.1 Sign-in and Session | Paragraph | (new) | [IMG rId98] |
| 274 | 206 | - | 6.2.2 Accounts, Face Photos and Zalo Link | Paragraph | (new) | [IMG rId99] |
| 275 | 207 | - | 6.2.2 Accounts, Face Photos and Zalo Link | AccessPolicy / Service | … canUpdateUser, canAssignShift, canReadTicket, canUpdateTicket, canCommentTicket: every record-level check, | … canUpdateUser, canAssignShift, canReadTicket, canUpdateTicket: every record-level check, |
| 276 | 207 | - | 6.2.2 Accounts, Face Photos and Zalo Link | PhotoStorage / Interface | … Interface / See 3.12 | … Interface / See Section 6.2.12 |
| 277 | 207 | - | 6.2.2 Accounts, Face Photos and Zalo Link | AppUser, FaceEmbedding / Entity | … See Section 5.3.1 and 2.3.1 | … See Section 5.3.1 |
| 278 | 207 | - | 6.2.2 Accounts, Face Photos and Zalo Link | Paragraph | (new) | [IMG rId100] |
| 279 | 207 | - | 6.2.2 Accounts, Face Photos and Zalo Link | Paragraph | (new) | [IMG rId101] |
| 280 | 208 | - | 6.2.2 Accounts, Face Photos and Zalo Link | Paragraph | (new) | [IMG rId102] |
| 281 | 208 | - | 6.2.2 Accounts, Face Photos and Zalo Link | Paragraph | (new) | [IMG rId103] |
| 282 | 209 | - | 6.2.2 Accounts, Face Photos and Zalo Link | Paragraph | (new) | [IMG rId104] |
| 283 | 210 | - | 6.2.3 Teams, Zones and Cameras | Paragraph | (new) | [IMG rId105] |
| 284 | 210 | - | 6.2.3 Teams, Zones and Cameras | Paragraph | (new) | [IMG rId106] |
| 285 | 211 | - | 6.2.4 Shift Planning and Timetable | Paragraph | (new) | [IMG rId107] |
| 286 | 211 | - | 6.2.4 Shift Planning and Timetable | Paragraph | (new) | [IMG rId108] |
| 287 | 212 | - | 6.2.4 Shift Planning and Timetable | Paragraph | (new) | [IMG rId109] |
| 288 | 212 | - | 6.2.4 Shift Planning and Timetable | Paragraph | (new) | [IMG rId110] |
| 289 | 213 | - | 6.2.5 Attendance and Pending Overtime | Paragraph | … before (BR-30). The Web app judges each visit against its shift: late after 5 minutes, early leave, paid hours by the shift frame, visits under 10 minutes ignored (BR-31 to BR-33). A visit with no check-out 20 minutes after the … | … before (BR-30). The web app judges each visit against its shift: late after 5 minutes, early leave, paid hours by the shift frame, visits under 10 minutes ignored (BR-31 to BR-33). A visit with no check-out 20 minutes after the … |
| 290 | 213 | - | 6.2.5 Attendance and Pending Overtime | Paragraph | (new) | [IMG rId111] |
| 291 | 214 | - | 6.2.5 Attendance and Pending Overtime | AttendanceCalculator, ShiftAttendance / … | … hours, absences, half day for an unexplained missing check-out (company setting, BR-36), valid and pending | … hours, absences, half the shift for a missing check-out not explained in time or rejected (BR-36), valid and pending |
| 292 | 214 | - | 6.2.5 Attendance and Pending Overtime | PendingOvertimeService / Service | … createFromVisits, expire, cancel, leaderNote, listOpen | … createFromVisits, expire, cancel, listOpen |
| 293 | 214 | - | 6.2.5 Attendance and Pending Overtime | Paragraph | (new) | [IMG rId112] |
| 294 | 215 | - | 6.2.5 Attendance and Pending Overtime | Paragraph | (new) | [IMG rId113] |
| 295 | 215 | - | 6.2.5 Attendance and Pending Overtime | Paragraph | (new) | [IMG rId114] |
| 296 | 216 | - | 6.2.5 Attendance and Pending Overtime | Paragraph | (new) | [IMG rId115] |
| 297 | 216 | - | 6.2.5 Attendance and Pending Overtime | Paragraph | (new) | [IMG rId116] |
| 298 | 217 | - | 6.2.6 Violation Review and Appeal | Paragraph | (new) | [IMG rId117] |
| 299 | 218 | - | 6.2.6 Violation Review and Appeal | Paragraph | (new) | [IMG rId118] |
| 300 | 219 | - | 6.2.6 Violation Review and Appeal | Paragraph | (new) | [IMG rId119] |
| 301 | 219 | - | 6.2.6 Violation Review and Appeal | Paragraph | (new) | [IMG rId120] |
| 302 | 219 | - | 6.2.6 Violation Review and Appeal | Paragraph | (new) | [IMG rId121] |
| 303 | 220 | - | 6.2.6 Violation Review and Appeal | Paragraph | (new) | [IMG rId122] |
| 304 | 221 | - | 6.2.7 Safety Score and Bonus Level | Paragraph | (new) | [IMG rId123] |
| 305 | 221 | - | 6.2.7 Safety Score and Bonus Level | Paragraph | (new) | [IMG rId124] |
| 306 | 222 | - | 6.2.8 Tickets | Paragraph | … in one of five categories: PPE appeal, attendance error, missing check-out, leave request and other (BR-60). Every ticket goes to the Admin (BR-61), and an Admin can't handle a ticket they opened. The team leader of the author … | … in one of six categories: PPE appeal, attendance error, missing check-out, day off request, leave early request and other (BR-60). A day off covers every regular shift of the person from one day to another (BR-68); a leave … |
| 307 | 222 | - | 6.2.8 Tickets | Paragraph | (new) | [IMG rId125] |
| 308 | 222 | - | 6.2.8 Tickets | TicketController / Controller | … new ticket, detail, comment, take, assign, ask HSE, HSE | … new ticket, detail, ask HSE, HSE |
| 309 | 222 | - | 6.2.8 Tickets | TicketService / Service | … / create, openDispute, addComment, assign, askHse, saveHseFacts, decide, | … / create, openDispute, askHse, saveHseFacts, decide, |
| 310 | 222 | - | 6.2.8 Tickets | Ticket, TicketCategory / Entity | Ticket, TicketCategory, TicketComment / Entity / | Ticket, TicketCategory / Entity / |
| 311 | 222 | - | 6.2.8 Tickets | Paragraph | (new) | [IMG rId126] |
| 312 | 223 | - | 6.2.8 Tickets | Paragraph | (new) | [IMG rId127] |
| 313 | 224 | - | 6.2.9 Notifications and the Zalo Bot | Paragraph | (new) | [IMG rId128] |
| 314 | 224 | - | 6.2.9 Notifications and the Zalo Bot | Paragraph | (new) | [IMG rId129] |
| 315 | 225 | - | 6.2.9 Notifications and the Zalo Bot | Paragraph | (new) | [IMG rId130] |
| 316 | 225 | - | 6.2.9 Notifications and the Zalo Bot | Paragraph | (new) | [IMG rId131] |
| 317 | 226 | - | 6.2.10 Scheduled Jobs and Month Closing | Paragraph | … run missed while Render slept runs once on | … run missed while the web app was down runs once on |
| 318 | 226 | - | 6.2.10 Scheduled Jobs and Month Closing | day-end / 23:00 | … closes stale visits (BR-35), splits time after the shift end plus 20 minutes into pending overtime (BR-34), sets the | … closes stale visits (BR-35) and tells each person with a flagged visit once, turns a check-out more than 20 minutes late into pending overtime from the shift end (BR-34), sets the |
| 319 | 226 | - | 6.2.10 Scheduled Jobs and Month Closing | morning / 07:00 | … / Tells the Admins how many violations are overdue and how much overtime is pending, and each team leader their team's pending overtime | … / Tells the Admin how many violations are overdue and how much overtime is pending (WF 1.2.10) |
| 320 | 226 | - | 6.2.10 Scheduled Jobs and Month Closing | old-tickets / 08:00 | … / Tells the Admins how many tickets | … / Tells the Admin how many tickets |
| 321 | 226 | - | 6.2.10 Scheduled Jobs and Month Closing | month-end / Last working day | … / Tells the Admins the open tickets | … / Tells the Admin the open tickets |
| 322 | 226 | - | 6.2.10 Scheduled Jobs and Month Closing | month-lock / 23:59 of the 2nd working day | … working day / Locks last month and freezes | … working day / Overturns last month's appeals that are still undecided (BR-64), then locks the month and freezes |
| 323 | 227 | - | 6.2.10 Scheduled Jobs and Month Closing | Paragraph | (new) | [IMG rId132] |
| 324 | 227 | - | 6.2.10 Scheduled Jobs and Month Closing | Paragraph | (new) | [IMG rId133] |
| 325 | 227 | - | 6.2.10 Scheduled Jobs and Month Closing | Paragraph | (new) | [IMG rId134] |
| 326 | 228 | - | 6.2.11 Home Page and Monthly Report | Paragraph | … and violations; HSE's queue and on-site list; the Admin's open | … and violations; HSE's review queue; the Admin's open |
| 327 | 228 | - | 6.2.11 Home Page and Monthly Report | Paragraph | … the site (BR-71). Before the month is locked it says "Provisional". Each export is | … the site (BR-71). A month can be exported only once it is locked, from the 3rd working day of the next month. Each export is |
| 328 | 228 | - | 6.2.11 Home Page and Monthly Report | Paragraph | (new) | [IMG rId135] |
| 329 | 229 | - | 6.2.11 Home Page and Monthly Report | Paragraph | (new) | [IMG rId136] |
| 330 | 229 | - | 6.2.12 Photo Storage | Paragraph | (new) | [IMG rId137] |
| 331 | 230 | - | 6.2.12 Photo Storage | Paragraph | (new) | [IMG rId138] |
| 332 | 231 | - | 6.2.13 Desktop Application: Gate, PPE, Outbox and Sync | Paragraph | … a hard hat for 10 seconds or a vest for 3 seconds gets a spoken reminder, then a violation with an evidence photo and a suggested person when the face is known; both missing is one NO_HARD_HAT_AND_VEST (BR-40 to BR-45). | … a hard hat or a vest for 1.5 seconds gets a spoken reminder; after 10 seconds (hard hat) or 3 seconds (vest) it is a violation with an evidence photo and a suggested person when the face is known; both missing is two … |
| 333 | 231 | - | 6.2.13 Desktop Application: Gate, PPE, Outbox and Sync | Paragraph | (new) | [IMG rId139] |
| 334 | 231 | - | 6.2.13 Desktop Application: Gate, PPE, Outbox and Sync | Paragraph | (new) | [IMG rId140] |
| 335 | 232 | - | 6.3 Interface Specifications | Paragraph | (new) | [IMG rId141] |
| 336 | 234 | - | 6.3.3 Photo Storage | 3 / evidence-photos | … local copies (SRS 3.2.41) | … local copies (SRS 3.2.40) |
| 337 | 235 | - | 6.3.4 Web App Routes | 5 / GET, POST | … / /team, /team/new, /team/{id}/edit, /team/{id}, /team/{id}/role, | … / /team, /team/new, /team/new/code, /team/{id}/edit, /team/{id}, /team/{id}/role, |
| 338 | 235 | - | 6.3.4 Web App Routes | 11 / GET, POST | 12 / GET, POST | 11 / GET, POST |
| 339 | 235 | - | 6.3.4 Web App Routes | 12 / GET | 13 / GET / | 12 / GET / |
| 340 | 235 | - | 6.3.4 Web App Routes | 13 / GET | 14 / GET / | 13 / GET / |
| 341 | 235 | - | 6.3.4 Web App Routes | 14 / GET | 15 / GET / /attendance/team / Team Leader, Admin / The team's visits and pending overtime | 14 / GET / /attendance/team / Team Leader, Admin / The team's visits |
| 342 | 235 | - | 6.3.4 Web App Routes | 15 / GET, POST | 16 / GET, POST / /attendance, /attendance/new, /attendance/{id}/edit, /attendance/{id} / Admin / Correct a visit from a ticket, with a reason; | 15 / GET, POST / /attendance, /attendance/new, /attendance/{id}/edit, /attendance/{id} / Admin / Record or correct a visit, with a reason; |
| 343 | 235 | - | 6.3.4 Web App Routes | 16 / GET, POST | 17 / GET, POST / /overtime, /overtime/cancel, /overtime/{id}/note / Admin; leader for the note / Pending overtime | 16 / GET, POST / /overtime, /overtime/cancel / Admin / Pending overtime |
| 344 | 235 | - | 6.3.4 Web App Routes | 17 / GET, POST | 18 / GET, POST | 17 / GET, POST |
| 345 | 235 | - | 6.3.4 Web App Routes | 18 / GET, POST | 19 / GET, POST | 18 / GET, POST |
| 346 | 235 | - | 6.3.4 Web App Routes | 19 / POST | 20 / POST / | 19 / POST / |
| 347 | 235 | - | 6.3.4 Web App Routes | 20 / GET | 21 / GET / | 20 / GET / |
| 348 | 235 | - | 6.3.4 Web App Routes | 21 / GET, POST | (new) | 21 / GET, POST / /tickets, /tickets/new, /tickets/{id}, /tickets/{id}/cancel, /tickets/{id}/photo / Everyone / Own tickets; a team leader also reads the team's; an HSE Officer who was asked reads the PPE appeal and writes the … |
| 349 | 235 | - | 6.3.4 Web App Routes | 22 / GET, POST | (new) | 22 / GET, POST / /tickets/queue, /tickets/{id}/ask, /tickets/{id}/facts, /tickets/{id}/decide, /tickets/{id}/resolve / Admin / The ticket queue and the decision; the Admin opens no tickets (V31). /facts is also open to the HSE … |
| 350 | 235 | - | 6.3.4 Web App Routes | 23 / POST | 24 / POST / | 23 / POST / |
| 351 | 235 | - | 6.3.4 Web App Routes | 24 / GET | 25 / GET / | 24 / GET / |
| 352 | 235 | - | 6.3.4 Web App Routes | 25 / GET, POST | 26 / GET, POST | 25 / GET, POST |
| 353 | 235 | - | 6.3.4 Web App Routes | 26 / POST | 27 / POST / | 26 / POST / |
| 354 | 235 | - | 6.3.4 Web App Routes | 27 / POST | 28 / POST / | 27 / POST / |
| 355 | 235 | - | 6.3.4 Web App Routes | 28 / GET | 29 / GET / | 28 / GET / |
| 356 | 235 | - | 6.3.4 Web App Routes | 29 / any | 30 / any / | 29 / any / |
| 357 | 235 | - | 6.3.4 Web App Routes | 11 / GET, POST | 11 / GET, POST / /settings / Admin / Company settings (half day for an unexplained missing check-out) | (deleted) |
| 358 | 235 | - | 6.3.4 Web App Routes | 22 / GET, POST | 22 / GET, POST / /tickets, /tickets/new, /tickets/{id}, /tickets/{id}/comments, /tickets/{id}/cancel, /tickets/{id}/photo / Everyone / Own tickets; a team leader also reads and comments on the team's; an HSE Officer who was asked … | (deleted) |
| 359 | 235 | - | 6.3.4 Web App Routes | 23 / GET, POST | 23 / GET, POST / /tickets/queue, /tickets/{id}/take, /tickets/{id}/assignee, /tickets/{id}/ask, /tickets/{id}/decide, /tickets/{id}/resolve / Admin / The ticket queue; an Admin can't handle a ticket they opened | (deleted) |
| 360 | 236 | - | 6.3.5 Cameras | Paragraph | … camera.camera_code in the Web app, and its zone is chosen by the zone's code (SRS 3.2.30). | … camera.camera_code in the web app, and its zone is chosen by the zone's code (SRS 3.2.29). |
| 361 | 237 | - | 6.3.6 Desktop Local API | Method and path / Purpose | … path / Purpose / Desktop login | … path / Purpose |
| 362 | 237 | - | 6.3.6 Desktop Local API | GET /, GET /gate, GET /login, GET /logout / … | … view page; gate screen; local sign-in page / No (gate screen never needs it) | … view page; gate screen. The sign-in page is left in the code but not used |
| 363 | 237 | - | 6.3.6 Desktop Local API | WS /ws / Push of alerts, counters and camera … | … to the page / No | … to the page |
| 364 | 237 | - | 6.3.6 Desktop Local API | GET /stream/{cam_index}, GET … | … for previews (ADR-121) / No | … for previews (ADR-121) |
| 365 | 237 | - | 6.3.6 Desktop Local API | GET /api/state, GET /api/gate-board, POST … | … the gate window / No | … the gate window |
| 366 | 237 | - | 6.3.6 Desktop Local API | GET /api/violations, DELETE /api/violations, … | … and gate log / Yes for delete | … and gate log |
| 367 | 237 | - | 6.3.6 Desktop Local API | POST /api/login, POST /api/logout, GET … | … / Local staff accounts, first set-up (BR-73) / - | … / Local staff accounts: left in the code but not used, because the application needs no login (BR-73) |
| 368 | 237 | - | 6.3.6 Desktop Local API | GET /api/cameras, POST /api/cameras, POST … | … on the network / Yes | … on the network |
| 369 | 237 | - | 6.3.6 Desktop Local API | POST /api/settings, POST /api/model / … | … the model file / Yes | … the model file |
| 370 | 237 | - | 6.3.6 Desktop Local API | GET /api/erp/status, POST /api/erp/retry, … | … clear done rows / Yes | … clear done rows |
| 371 | 237 | - | 6.3.6 Desktop Local API | GET /api/faceid/status, GET /api/workers, … | … people from the Web app; capture a test face / Yes | … people from the web app; capture a test face |
| 372 | 237 | - | 6.3.6 Desktop Local API | GET /api/reports, GET /api/reports/download, … | … reports in .xlsx / Yes | … reports in .xlsx |
| 373 | 239 | - | 7.2 Navigation by Role | Paragraph | (new) | [IMG rId142] |
| 374 | 239 | - | 7.2 Navigation by Role | Paragraph | … (3.2.27), Violation History (3.2.28) and the gate screen (3.2.26) open without a login; Settings (3.2.29) needs the desktop staff login. | … (3.2.27), Violation History (3.2.28), gate screen (3.2.26) and Settings (3.2.29) all open without a login (BR-73). |
| 375 | 239 | - | 7.3.1 Live Monitor | Paragraph | (new) | [IMG rId143] |
| 376 | 240 | - | 7.3.2 Gate Screen | Paragraph | (new) | [IMG rId144] |
| 377 | 240 | - | 7.3.2 Gate Screen | Paragraph | … last one (BR-29). The list on the right gives the last scans of the day so a worker can check that he is recorded before he walks on. The screen remains attendance-only in release 1.0. The separate powered gate speaker receives … | … last one (BR-29). A scan before the shift ends, with no leave early or day off request, records nothing and shows when the shift ends (proposed text MSG66). The list on the right gives the last scans of the day so a worker can … |
| 378 | 241 | - | 7.3.3 Camera Settings | Paragraph | (new) | [IMG rId145] |
| 379 | 241 | - | 7.3.3 Camera Settings | Paragraph | Settings open only after the desktop staff login (BR-73). The camera | Settings open without a login, because the application runs locally on the site computer (BR-73). The camera |
| 380 | 242 | - | 7.4.1 Home of the Admin | Paragraph | (new) | [IMG rId146] |
| 381 | 243 | - | 7.4.2 Shift Week Grid | Paragraph | (new) | [IMG rId147] |
| 382 | 244 | - | 7.4.3 Review Queue and Violation Detail | Paragraph | (new) | [IMG rId148] |
| 383 | 245 | - | 7.4.4 Ticket Detail of an Appeal | Paragraph | (new) | [IMG rId149] |
| 384 | 245 | - | 7.4.4 Ticket Detail of an Appeal | Paragraph | … side is the conversation: the worker's reason, the comments of his team leader and of the HSE Officer (BR-61). The right side is the decision of the Admin with the violation photo. Accept sets the violation to OVERTURNED and … | … side is the appeal: the worker's reason and what the HSE Officer of that shift said (BR-65). The right side is the decision of the Admin with the violation photo. Accept sets the violation to OVERTURNED and gives the points … |
| 385 | 246 | - | 7.4.5 Worker Pages on a Phone | Paragraph | (new) | [IMG rId150] |
| 386 | 247 | - | 7.4.6 Monthly Report Export | Paragraph | (new) | [IMG rId151] |
| 387 | 247 | - | 7.4.6 Monthly Report Export | Paragraph | The page shows whether the month is locked before the export, so accounting never takes a provisional file for the final one (BR-71, BR-70). Every export is logged with the user, the scope and the mark. | A month can be exported only once it is locked, from the 3rd working day of the next month; before that the page says from which day, so accounting only gets final figures (BR-71, BR-70). Every export is logged with the user and … |

Also on page 19: the two "Camera design" rows of 14/12 and 15/12/2026 are not in (2), so they are not in the draft.

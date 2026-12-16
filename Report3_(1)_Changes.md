# Report 3: new draft from "(1)"

- **New draft:** `Report3_Software_Requirement_Specification (1) DRAFT.docx` (195 pages)
- **Made from:** the group's `Report3_Software_Requirement_Specification (1).docx` and our `DRAFT 3`
- **Date:** 16/12/2026

## Already in DRAFT 3, missing in "(1)", now in the new draft

Details are in `Report3_Changes.md`.

- No ticket comments, Take or Assign; HSE Officer gives facts on PPE appeals only
- No desktop login; Desktop Login screen removed, so later figures and tables have new numbers
- UC-15 (page 69), Figure 33 (87) and Home (106): attendance of everyone is for the Admin only
- Database at V40 (pages 91, 100 to 102)
- Notice to the Admin when an employee reaches a worse bonus level

## Changed on top of DRAFT 3

| # | Page | Section | Before (DRAFT 3) | Now |
| --- | --- | --- | --- | --- |
| 1 | 80 | UC-15 | A check-in or check-out is added or corrected by hand, for example after an attendance error report or when CAM-01 was offline. | The Admin adds or corrects a check-in or check-out, normally from an attendance error ticket, using the photo of the gate screen and the gate log as evidence. The Admin can also correct a visit directly with a reason, for example a visit with no shift. Attendance is otherwise recorded by face only. |
| 2 | 80 | UC-15 | The Admin opens Attendance List, or presses Approve on an attendance error ticket. | The Admin presses Approve on an attendance error ticket, or opens Attendance List. |
| 3 | 80 | UC-15 | 1. The record is saved with method MANUAL; the old value, new value, editor and reason are kept. | 1. The record is saved with method MANUAL; the old value, new value, editor and reason are kept, and also the ticket when the change comes from one. |
| 4 | 80 | UC-15 | 1. The user finds the employee and the day. 2. The user adds a check-in and check-out, or changes the times, and gives the reason. 3. The system checks and saves the change and the history. 4. The employee is told on Zalo. | 1. From a ticket, the Admin compares the photo (CAM-01 image, list of latest scans, date and time) with the gate log and presses Approve; the Attendance Form opens filled in. Without a ticket, the Admin finds the employee and the day in Attendance List. 2. The Admin adds the missing check-in or check-out, or changes the times, and gives the reason. 3. The system checks and saves the change and the history. 4. The system resolves the ticket, if there is one, and tells the employee on Zalo. |
| 5 | 80 | UC-15 | None | AF-01 The evidence does not prove that the employee was at the gate: the Admin rejects the ticket with a reason, and nothing is changed. |
| 6 | 75 | UC-07 | the live view shows it offline; the employee reports the error (UC-14) and the Admin records attendance by hand (UC-15). | the live view shows it offline and nothing is recorded; the employee photographs the gate screen and sends an attendance error ticket within 2 days (UC-14), and the Admin corrects the record (UC-15). |
| 7 | 84 | UC-24 | For appeals the Admin asks the HSE Officer of that shift for the facts. | For PPE appeals the Admin asks the HSE Officer of that shift for the facts. Attendance errors are decided from the photo of the gate screen and the gate log. |
| 8 | 17 | 1.1.5 Context Diagram | handles a complaint about his shift | handles an appeal about his shift |
| 9 | 89 | 3.1.2 Screen Descriptions | flags; opens the Attendance Form. | flags; Admin only; opens the Attendance Form. |
| 10 | 89 | 3.1.2 Screen Descriptions | Add a MANUAL visit or correct the check-in or check-out with a reason; | Opened from an attendance error ticket or from Attendance List. Adds a MANUAL visit or corrects the check-in or check-out with a reason; |
| 11 | 120 | 3.2.14 Record or Correct Attendance | presses Correct attendance on an attendance error or missing check-out ticket. | presses Approve on an attendance error ticket. |
| 12 | 120 | 3.2.14 Record or Correct Attendance | with history (UC-15). | normally from a ticket, or directly with a reason, with history (UC-15). |
| 13 | 176 | BR-39 | Only the Admin adds or corrects attendance by hand. A manual | Attendance is recorded by face at CAM-01. Only the Admin adds or corrects it by hand, normally from an attendance error ticket with a photo of the gate screen; the Admin can also correct a visit directly with a reason. A manual |
| 14 | 184 | MSG46 |  Another Admin will handle it. | (deleted) |
| 15 | 184 | MSG46 |  Admin khác sẽ xử lý. | (deleted) |
| 16 | 145 | 3.2.29 Desktop Settings | unique ERP camera code | unique web app camera code |
| 17 | 39 | 1.2.7 Violation Appeal Workflow | tells every Admin on Zalo | tells the Admin on Zalo |
| 18 | 41 | 1.2.8 Attendance Error Report Workflow | every Admin is told | the Admin is told |
| 19 | 130 | 3.2.20 Create a Ticket | tells every active Admin | tells the Admin |
| 20 | 10 | I. Record of Changes |  "Web ERP" renamed "web app". | (deleted) |

- **Figures 68, 70, 71, 72:** "ERP" in the picture is now "web app", as in the tables under them.
- **Figures 8 and 21 to 25:** the group's picture files are used.
- **I. Record of Changes (page 11):** one new row, "In charge" is blank.

## Different from "(1)" on purpose

"(1)" lets the Admin correct attendance only from a ticket with a photo. The app also allows a direct correction with a reason, and a missing check-out ticket needs no photo. The draft follows the app (UC-15, BR-39, 3.1.2, 3.2.14).

- **Figure 3 (page 17, context diagram), 16/12/2026:** the circle said "Desktop application + Web ERP"; it now says "web app", the same picture as Figure 10 in Report 1.
- **Figure 18 (page 55, system architecture), 16/12/2026:** "Web ERP on Render" is now "Web app on Render".

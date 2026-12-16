# Report 5: what changed in DRAFT 2 (16/12/2026)

Draft: `Report5_Test_Documentation DRAFT 2.docx`, 20 pages (DRAFT had 19). The workbooks are `04_testing/Report5_Unit_Test DRAFT 2.xlsx` and `04_testing/Report5_Test_Report DRAFT 2.xlsx`. The old files were not changed.

Runs of 16/12/2026, on the code of commit b4b5536 (V40):

- Web app: 458 of 458 (unit 84, integration 365, system 9); 90.2% of lines (3,736 of 4,140), 72.6% of branches.
- Detection integration check against V1 to V40: 22 of 22.
- Detection pytest suite: 173 of 173, on the newer code without the vest number code, without `data/settings.json` (this computer keeps demo times there). **This code must be committed before the report is submitted**; the last commit (101fe27) still has the 26 vest number cases (199 in all).

| Page | Section | Change |
| --- | --- | --- |
| 3 | Record of Changes | New row, "In charge" empty |
| 4, 8-11, 18 | Text and tables | V36 to V40 |
| 4 | 1.1 | Report 3 of 16/12: 13 workflows; team leader only reads tickets |
| 5 | 1.1, 1.3 | "MF feature groups", "second column"; load test no longer out of scope |
| 6, 17 | 1.5, 5.7 | DEF-02 closed (fixed 15/12); DEF-04 closed (vest number code removed) |
| 9 | 2.3 | k6 added to the tools |
| 11 | 3.3 | Milestone M15, the run of 16/12 |
| 12 | 4 | 365 integration cases; 7 detection module groups |
| 13-16 | 5.1 to 5.6 | New counts and coverage; service classes 92.3% (MA-05 asks for 60%) |
| 14 | Table 14 | Workflow numbers of the current Report 3 |
| 7 | 1.5, C5 | The detection tests run on Windows, not Linux |
| 15 | 5.4 | Detection results of 16/12: 173 of 173, one run instead of two rounds |
| 18 | 5.8 (new) | Load test of 29/11, Table 18 |
| 19 | 5.9 (new) | Camera and AI field tests, Table 19, all "Not run" |
| 20 | 5.10 | Conclusion, was 5.8 |

Workbooks: sheets named TM01 to TM09 (were MF01 to MF09), current workflow numbers, V40, no "takes" step for the HSE Officer, the "Detection app" sheet has the 173 cases of the newer version.

`scripts/report5_test_cases.py` was not changed, so running it still gives the old sheet names and workflow numbers.

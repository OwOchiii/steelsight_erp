# SRS workflow diagrams (Report 3, section 1.2)

All 15 workflow figures of the SRS (Figures 2 to 16), redrawn on 10/12/2026. Each figure has an editable
draw.io source, an SVG and a PNG at 200 %. The PNG is the picture in the SRS.

They are generated, not drawn by hand:

```
python3 scripts/srs_workflow_diagrams.py            # every figure: .drawio, .svg and .png
python3 scripts/srs_workflow_diagrams.py wf-1-2-12  # only the figures whose file starts with this (1.2.12)
python3 scripts/srs_workflow_diagrams.py --no-png   # skip the PNG (needs Microsoft Edge on Windows/WSL)
```

The layouts (lanes, steps, decisions, lines) are in `scripts/srs_workflow_figures.py`; the drawing engine and
its checks are in `scripts/srs_workflow_diagrams.py`. A figure is written only if it passes every check:

- one Start with no line into it; an End has no line out of it; every step can be reached from Start and leads to an End;
- a decision has exactly two ways out, labelled Yes and No, and only decisions label their lines;
- lines are horizontal or vertical, never pass through a box, and never cross, touch or run along another line;
- boxes and labels do not overlap.

Change a step in `srs_workflow_figures.py` and run the generator again rather than editing the `.drawio` file,
which the next run overwrites.

| File | SRS figure |
|---|---|
| `wf-1-2-1-log-in` | Figure 2, 1.2.1 Log In and Change Password |
| `wf-1-2-2-onboarding` | Figure 3, 1.2.2 New Employee Onboarding |
| `wf-1-2-3-shift-scheduling` | Figure 4, 1.2.3 Team and Weekly Shift Scheduling |
| `wf-1-2-4-gate-check-in` | Figure 5, 1.2.4 Gate Check-in and Check-out |
| `wf-1-2-5-gate-ppe` | Figure 6, 1.2.5 Gate PPE Check |
| `wf-1-2-6-work-zone-ppe` | Figure 7, 1.2.6 Work Zone PPE Monitoring and HSE Alert |
| `wf-1-2-7-violation-review` | Figure 8, 1.2.7 Violation Review and Confirmation |
| `wf-1-2-8-violation-appeal` | Figure 9, 1.2.8 Violation Appeal |
| `wf-1-2-9-attendance-error` | Figure 10, 1.2.9 Attendance Error Report |
| `wf-1-2-10-missing-checkout` | Figure 11, 1.2.10 Missing Check-out Explanation |
| `wf-1-2-11-pending-overtime` | Figure 12, 1.2.11 Pending Overtime |
| `wf-1-2-12-day-off` | Figure 13, 1.2.12 Day Off Request |
| `wf-1-2-13-leave-early` | Figure 14, 1.2.13 Leave Early Request |
| `wf-1-2-14-month-close` | Figure 15, 1.2.14 Monthly Safety Score, Bonus Level and Report |
| `wf-1-2-15-offline-queue` | Figure 16, 1.2.15 Offline Queue and Notification Delivery |

Every step number and name matches the step table under the figure.

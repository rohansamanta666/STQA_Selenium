#!/usr/bin/env python3
"""Generates docs/Defect_Report.xlsx.

All six Selenium scenarios, the Cypress scenario, and all three JMeter plans
passed against the live/mirrored Selenium documentation site during this
project's verification runs - no reproducible product defect was found.

The single row in the table is a clearly labeled DEMO entry: it was produced
by deliberately breaking one assertion (SEL-05) to prove the screenshot-on-
failure + ExtentReports failure-logging mechanism actually works, then
reverting the change. It is not a real defect.
"""
import openpyxl
from openpyxl.styles import Alignment, Font, PatternFill
from openpyxl.utils import get_column_letter

OUT_PATH = "docs/Defect_Report.xlsx"

HEADERS = [
    "Defect ID", "Related Test ID", "Summary", "Reproduction Steps",
    "Expected Result", "Actual Result", "Severity", "Status", "Evidence",
]

ROWS = [
    [
        "DEMO-01",
        "SEL-05",
        "[DEMO ONLY - NOT A REAL DEFECT] Deliberately forced assertion failure to "
        "demonstrate the screenshot-on-failure and ExtentReports failure-logging mechanism.",
        "1) In Sel05AlertsTest.java, temporarily change the expected alert text in the "
        "assertEquals call to a wrong value.\n"
        "2) Run: mvn test -Dheadless=true -DsuiteXmlFile=src/test/resources/testng.xml\n"
        "3) Observe the test fail and check reports/ExtentReport.html and logs/automation.log.\n"
        "4) Revert the change back to AlertsPage.EXPECTED_ALERT_TEXT.",
        "Test fails as expected because the comparison value was deliberately wrong; a "
        "screenshot is saved under screenshots/, attached to the Extent report, and the "
        "failure is logged to automation.log.",
        "Confirmed: screenshot was saved, attached correctly in ExtentReport.html (viewable "
        "after downloading the reports/ and screenshots/ folders together), and the failure "
        "and stack trace were written to automation.log.",
        "N/A (Demo)",
        "Closed - demo verified, code reverted to passing state",
        "docs/evidence/DEMO_DEF-01_screenshot_mechanism_check.png",
    ],
]

NOTE = (
    "No reproducible product defects were found. All 6 Selenium scenarios (SEL-01..SEL-06), "
    "the Cypress scenario (CY-01), and all 3 JMeter plans (JM-01..JM-03) passed in their "
    "verification runs recorded in docs/Traceability_Matrix.xlsx. The single row below is a "
    "labeled demo used only to prove the defect-evidence capture mechanism works."
)


def build():
    wb = openpyxl.Workbook()
    ws = wb.active
    ws.title = "Defect Report"

    ws.merge_cells(start_row=1, start_column=1, end_row=1, end_column=len(HEADERS))
    note_cell = ws.cell(row=1, column=1, value=NOTE)
    note_cell.font = Font(italic=True, color="7A5B00")
    note_cell.fill = PatternFill("solid", fgColor="FFF3CD")
    note_cell.alignment = Alignment(wrap_text=True, vertical="top")
    ws.row_dimensions[1].height = 48

    header_row = 2
    for col, header in enumerate(HEADERS, start=1):
        cell = ws.cell(row=header_row, column=col, value=header)
        cell.font = Font(bold=True, color="FFFFFF")
        cell.fill = PatternFill("solid", fgColor="2F5496")
        cell.alignment = Alignment(wrap_text=True, vertical="center")

    for r, row in enumerate(ROWS, start=header_row + 1):
        for c, value in enumerate(row, start=1):
            cell = ws.cell(row=r, column=c, value=value)
            cell.alignment = Alignment(wrap_text=True, vertical="top")

    widths = [10, 14, 34, 42, 30, 34, 12, 30, 40]
    for i, w in enumerate(widths, start=1):
        ws.column_dimensions[get_column_letter(i)].width = w

    ws.freeze_panes = "A3"
    wb.save(OUT_PATH)
    print(f"Wrote {OUT_PATH}")


if __name__ == "__main__":
    build()

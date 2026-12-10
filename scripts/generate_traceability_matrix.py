#!/usr/bin/env python3
"""Generates docs/Traceability_Matrix.xlsx from the actual verification runs
performed while building this project (see README.md "Verification results")."""
import openpyxl
from openpyxl.styles import Alignment, Font, PatternFill
from openpyxl.utils import get_column_letter

OUT_PATH = "docs/Traceability_Matrix.xlsx"

HEADERS = ["ID", "Requirement", "Tool", "Expected Result", "Actual Run Status", "Evidence Path"]

SCENARIO_ROWS = [
    ["SEL-01", "Navigate homepage -> WebDriver -> Getting Started; verify heading and URL",
     "Selenium 4 + TestNG",
     "Heading text = 'Getting started'; URL contains 'documentation/webdriver/getting_started'",
     "Passed (headless and visible Chrome)",
     "reports/ExtentReport.html; target/surefire-reports/testng-results.xml"],

    ["SEL-02", "Submit web-form.html with sample text; verify 'Received!'",
     "Selenium 4 + TestNG",
     "Submission confirmation text = 'Received!'",
     "Passed (headless and visible Chrome)",
     "docs/evidence/SEL-02_viva_successful_form_submission.png; reports/ExtentReport.html"],

    ["SEL-03", "Select a dropdown option and check the initially-unchecked checkbox on web-form.html",
     "Selenium 4 + TestNG",
     "Dropdown shows selected option 'Two'; checkbox (#my-check-2) becomes checked",
     "Passed (headless and visible Chrome)",
     "reports/ExtentReport.html"],

    ["SEL-04", "Reveal hidden input on dynamic.html, type into it, verify its value",
     "Selenium 4 + TestNG",
     "Revealed field (#revealed) value = 'now visible'",
     "Passed (headless and visible Chrome)",
     "reports/ExtentReport.html"],

    ["SEL-05", "Trigger documented example alert, verify text, accept it",
     "Selenium 4 + TestNG",
     "Alert text = 'Sample alert'; alert accepted without error",
     "Passed (headless and visible Chrome)",
     "reports/ExtentReport.html"],

    ["SEL-06", "Subscribe to BiDi log.entryAdded before clicking console-log button; verify event text",
     "Selenium 4 WebDriver BiDi (LogInspector) + TestNG",
     "Captured BiDi ConsoleLogEntry text contains 'Hello, world!'",
     "Passed (headless and visible Chrome)",
     "reports/ExtentReport.html; logs/automation.log"],

    ["CY-01", "Homepage -> click WebDriver BiDi sidebar link; verify heading and URL",
     "Cypress 16 (JavaScript)",
     "Heading = 'WebDriver BiDi'; URL contains '/documentation/webdriver/bidi/'",
     "Passed (headless Chrome via 'npx cypress run')",
     "reports/cypress-results.xml"],

    ["JM-01", "5 simulated users request the documentation homepage",
     "Apache JMeter 5.6.3",
     "All requests return HTTP 200 and contain the homepage heading text; 0% errors",
     "Passed - 5/5 samples, 0% errors (local mirror server)",
     "jmeter/results/JM-01-homepage-5users/JM-01-homepage-5users.jtl; "
     "jmeter/results/JM-01-homepage-5users/html-report/index.html"],

    ["JM-02", "10 simulated users request homepage -> WebDriver page -> Getting Started in sequence",
     "Apache JMeter 5.6.3",
     "All requests return HTTP 200 with page-specific text; 0% errors",
     "Passed - 30/30 samples, 0% errors (local mirror server)",
     "jmeter/results/JM-02-sequence-10users/JM-02-sequence-10users.jtl; "
     "jmeter/results/JM-02-sequence-10users/html-report/index.html"],

    ["JM-03", "20 simulated users request a mix of documentation + example pages (incl. BiDi guide and web form)",
     "Apache JMeter 5.6.3",
     "All requests return HTTP 200 with page-specific text; 0% errors",
     "Passed - 80/80 samples, 0% errors (local mirror server)",
     "jmeter/results/JM-03-mixed-20users/JM-03-mixed-20users.jtl; "
     "jmeter/results/JM-03-mixed-20users/html-report/index.html"],
]

COVERAGE_ROWS = [
    ["COV-REPORT", "ExtentReports Spark integrated with TestNG; generated after every run, pass or fail",
     "ExtentReports 5.1.2 + TestNG listener",
     "reports/ExtentReport.html exists after every run with scenario IDs and pass/fail/failure details",
     "Verified - generated on both all-pass and forced-failure runs",
     "reports/ExtentReport.html"],

    ["COV-SCREENSHOT", "Screenshot captured on test failure and attached to the Extent report; stays viewable "
                        "when report + screenshots are downloaded together",
     "Selenium TakesScreenshot + ExtentTest.addScreenCaptureFromPath (relative path)",
     "PNG saved under screenshots/ and visible inside ExtentReport.html via a relative link",
     "Verified - confirmed with a deliberate, reverted failure (see docs/evidence/)",
     "docs/evidence/DEMO_DEF-01_screenshot_mechanism_check.png"],

    ["COV-LOGGING", "Test steps and errors logged to automation.log",
     "SLF4J + Log4j2",
     "logs/automation.log contains a line per major step and ERROR lines on failure",
     "Verified - log file produced on every run",
     "logs/automation.log"],

    ["COV-JENKINS", "Declarative Jenkinsfile runs Selenium + Cypress headlessly, starts/stops the JMeter "
                     "local server, runs all 3 JMeter plans, and publishes/archives all reports",
     "Jenkins declarative pipeline (jenkins-lts 2.555.3, local)",
     "Pipeline runs end-to-end on a configured Jenkins job and publishes JUnit + archives artifacts",
     "Passed - job 'project-68-selenium-bidi', build #4, SUCCESS in 104s. Published JUnit: 7/7 passed "
     "(6 Selenium + 1 Cypress). All 3 JMeter plans ran with 0% errors. Builds #1-#3 caught and fixed two "
     "real environment issues first (see README 'Jenkins run log').",
     "Jenkins build #4 console log + archived artifacts (ExtentReport.html, cypress-results.xml, "
     "automation.log, screenshots, jmeter/results/*) under the Jenkins job"],
]


def build():
    wb = openpyxl.Workbook()
    ws = wb.active
    ws.title = "Traceability Matrix"

    for col, header in enumerate(HEADERS, start=1):
        cell = ws.cell(row=1, column=col, value=header)
        cell.font = Font(bold=True, color="FFFFFF")
        cell.fill = PatternFill("solid", fgColor="2F5496")
        cell.alignment = Alignment(wrap_text=True, vertical="center")

    r = 2
    section_fill = PatternFill("solid", fgColor="D9E1F2")

    def section(title):
        nonlocal r
        ws.merge_cells(start_row=r, start_column=1, end_row=r, end_column=len(HEADERS))
        c = ws.cell(row=r, column=1, value=title)
        c.font = Font(bold=True)
        c.fill = section_fill
        r += 1

    section("Scenario coverage (all 10 scenario IDs: SEL-01..SEL-06, CY-01, JM-01..JM-03)")
    for row in SCENARIO_ROWS:
        for c, value in enumerate(row, start=1):
            cell = ws.cell(row=r, column=c, value=value)
            cell.alignment = Alignment(wrap_text=True, vertical="top")
        r += 1

    section("Cross-cutting coverage (reporting, screenshots, logging, Jenkins)")
    for row in COVERAGE_ROWS:
        for c, value in enumerate(row, start=1):
            cell = ws.cell(row=r, column=c, value=value)
            cell.alignment = Alignment(wrap_text=True, vertical="top")
        r += 1

    widths = [14, 46, 24, 40, 44, 46]
    for i, w in enumerate(widths, start=1):
        ws.column_dimensions[get_column_letter(i)].width = w

    ws.freeze_panes = "A2"
    wb.save(OUT_PATH)
    print(f"Wrote {OUT_PATH}")


if __name__ == "__main__":
    build()

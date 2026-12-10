# Project 68 — Selenium WebDriver BiDi / Selenium Examples

A college QA-automation project that tests the public **Selenium documentation
site** (`https://www.selenium.dev/documentation/`) and its official practice
pages, using Selenium 4 (including the new **WebDriver BiDi** API), Cypress,
and JMeter — with ExtentReports, screenshots, logging, a defect report, a
traceability matrix, and a Jenkins pipeline.

Everything below was actually run on a MacBook (macOS, zsh) while building
this project. See **"Verification results"** at the bottom for exactly what
passed.

## 1. What's in this project

| # | Deliverable | Where |
|---|---|---|
| 1 | Selenium Page Object Model framework (6 scenarios: SEL-01..SEL-06) | `src/main/java`, `src/test/java` |
| 2 | Cypress scenario (CY-01) | `cypress/` |
| 3 | 3 JMeter load tests (JM-01..JM-03) + local server | `jmeter/` |
| 4 | ExtentReports (Spark) | generated at `reports/ExtentReport.html` |
| 5 | Screenshots + logging | `screenshots/`, `logs/automation.log` |
| 6 | Defect report | `docs/Defect_Report.xlsx` |
| 7 | Traceability matrix | `docs/Traceability_Matrix.xlsx` |
| 8 | Jenkins pipeline | `Jenkinsfile` |

## 2. macOS prerequisites

Install these with Homebrew (`brew install ...`) if you don't already have them:

- **Java 17+** (`java -version`)
- **Maven** (`mvn -version`)
- **Node.js + npm** (`node -v`, `npm -v`)
- **Google Chrome** (any recent version — Selenium 4's built-in Selenium
  Manager downloads a matching `chromedriver` automatically, no manual setup)
- **Apache JMeter** (`brew install jmeter`)
- **Python 3** (`python3 --version`) — only needed to (re)generate the two
  `.xlsx` files, via `pip3 install --user openpyxl`

Everything else (Selenium, TestNG, ExtentReports, Cypress) is pulled in
automatically by Maven/npm.

## 3. Project structure

```
pom.xml                        Maven project (Java/Selenium/TestNG/ExtentReports)
src/main/java/.../pages/       Page Objects (locators + actions)
src/main/java/.../utils/       DriverFactory, ExtentManager, ScreenshotUtil, logger
src/test/java/.../tests/       6 TestNG test classes (SEL-01..SEL-06), one scenario each
src/test/resources/testng.xml  TestNG suite definition
cypress/                       Separate npm project, 1 spec: CY-01
jmeter/                        3 .jmx plans + local-server/ + run-jmeter-tests.sh
docs/                          Defect_Report.xlsx, Traceability_Matrix.xlsx, evidence/
reports/                       ExtentReport.html, cypress-results.xml (generated)
screenshots/                   PNG screenshots (generated)
logs/automation.log            Step/error log (generated)
Jenkinsfile                    Declarative Jenkins pipeline
```

## 4. Setup & run commands

### 4.1 Selenium (visible Chrome — use this for the viva)

```bash
cd STQA_Selenium
mvn test
```

This opens a real, visible Chrome window for each of the 6 scenarios in turn
(SEL-01 → SEL-06), one independent browser session per test.

### 4.2 Selenium (headless Chrome — use this for Jenkins/CI)

```bash
mvn test -Dheadless=true
```

Either command:
- writes `reports/ExtentReport.html` (deliverable 4),
- writes `logs/automation.log` (deliverable 5),
- saves a screenshot in `screenshots/` on any failure, plus one fixed
  "successful form submission" screenshot from SEL-02 for the viva.

### 4.3 Cypress (CY-01)

```bash
cd cypress
npm install
npm run cy:run        # headless, writes ../reports/cypress-results.xml (JUnit XML)
# or, to watch it run in a browser:
npm run cy:open
```

### 4.4 JMeter (JM-01, JM-02, JM-03)

```bash
cd jmeter
./run-jmeter-tests.sh
```

This script:
1. Builds a **local, static mirror** of the 5 public pages the 3 plans need
   (`jmeter/local-server/fetch-pages.sh`, run automatically the first time),
2. Serves that mirror on `http://127.0.0.1:8099` with `python3 -m http.server`,
3. Runs all three `.jmx` plans with `jmeter -n -t ... -l ....jtl -e -o html-report`,
4. Stops the local server,
5. Exits with a **non-zero status if any JMeter assertion failed** in any plan.

All load is sent only to `127.0.0.1:8099` — never to the real selenium.dev site.

To run a single plan by hand:

```bash
cd jmeter/local-server && ./fetch-pages.sh && ./serve.sh &     # start the mirror
cd ..
jmeter -n -t JM-01-homepage-5users.jmx -l results/JM-01.jtl -e -o results/JM-01-html
```

### 4.5 Regenerating the Excel deliverables

```bash
pip3 install --user openpyxl
python3 scripts/generate_defect_report.py
python3 scripts/generate_traceability_matrix.py
```

## 5. Where to find each report

| Report | Path |
|---|---|
| ExtentReport (Selenium) | `reports/ExtentReport.html` — open directly in a browser |
| Selenium JUnit-style XML | `target/surefire-reports/*.xml` |
| Cypress JUnit XML | `reports/cypress-results.xml` |
| Automation log | `logs/automation.log` |
| Screenshots | `screenshots/*.png` (failures) and `docs/evidence/` (viva/demo) |
| JMeter raw results | `jmeter/results/<plan>/<plan>.jtl` |
| JMeter HTML dashboard | `jmeter/results/<plan>/html-report/index.html` |
| Defect report | `docs/Defect_Report.xlsx` |
| Traceability matrix | `docs/Traceability_Matrix.xlsx` |

> Keep `reports/ExtentReport.html` together with the `screenshots/` folder
> (same relative position as in this repo) — the report links to screenshots
> with a relative path (`../screenshots/...`), so they open only if both
> folders are copied/downloaded together.

## 6. Configuring the Jenkins job

1. Open Jenkins → **New Item** → **Pipeline**, give it a name (e.g. `project-68-selenium-bidi`).
2. Under **Pipeline**, choose **Pipeline script from SCM** → SCM = **Git** →
   point it at this repository and branch, script path = `Jenkinsfile`.
   (If you aren't using git yet, you can instead paste the contents of
   `Jenkinsfile` directly into **Pipeline script**.)
3. Make sure the Jenkins **agent** running the job has `mvn`, `node`/`npm`,
   `jmeter`, and Google Chrome on its `PATH` — on macOS with Homebrew this is
   already true for the same shell Jenkins runs under; otherwise configure
   these as **Global Tools** in *Manage Jenkins → Tools* and reference them
   with a `tools {}` block.
4. Run **Build Now**. The pipeline:
   - checks out the repo,
   - runs Selenium headlessly (`mvn test -Dheadless=true`) and publishes JUnit results,
   - runs Cypress headlessly and publishes its JUnit results,
   - runs `jmeter/run-jmeter-tests.sh` (starts the local server, runs JM-01..JM-03, stops the server),
   - archives `reports/`, `screenshots/`, `docs/evidence/`, `logs/`, and `jmeter/results/`
     **even if a stage failed** (via `catchError` + a `post { always { ... } }` block),
   - still marks the overall build **FAILED** if any Selenium or Cypress test,
     or any JMeter assertion, failed.

## 7. Viva walkthrough (short script)

1. **Show the folder structure** and explain the Page Object Model: open
   [`WebFormPage.java`](src/main/java/com/stqa/selenium/pages/WebFormPage.java)
   and [`Sel02WebFormSubmitTest.java`](src/test/java/com/stqa/selenium/tests/Sel02WebFormSubmitTest.java).
   - *Page object* (`WebFormPage`) only knows **where things are** (locators
     like `By.id("my-text-id")`) and **what you can do** (`enterText(...)`,
     `submit()`). It has no assertions.
   - *Test class* (`Sel02WebFormSubmitTest`) only calls those actions and then
     asserts the result (`Assert.assertEquals(message, "Received!")`).
   - This separation is why, if selenium.dev ever renames an element, you fix
     one page object instead of every test that touches that page.
2. **Run it visibly**: `mvn test` — point out Chrome opening, each scenario
   getting its own fresh browser window, and the console log lines matching
   `logs/automation.log`.
3. **Open `reports/ExtentReport.html`** — show the 6 scenario IDs, pass/fail
   status, and (if you want to demo a failure) see the screenshot under
   "Demo" in `docs/Defect_Report.xlsx` / `docs/evidence/`.
4. **Explain BiDi** using
   [`BiDiLogPage.java`](src/main/java/com/stqa/selenium/pages/BiDiLogPage.java)
   and [`Sel06BiDiConsoleLogTest.java`](src/test/java/com/stqa/selenium/tests/Sel06BiDiConsoleLogTest.java):
   - Classic Selenium can only *drive* the browser (click, type, navigate).
     **WebDriver BiDi** adds a live, two-way WebSocket channel so Selenium can
     also **listen** to things happening inside the browser — here, the
     browser's own `console.log` output.
   - The test turns on BiDi with `options.setCapability("webSocketUrl", true)`,
     opens a `LogInspector`, and calls `logInspector.onConsoleEntry(...)`
     **before** clicking the button — so the subscription is already active
     when the page runs `console.log('Hello, world!')`.
   - A `CompletableFuture` + a 10-second bound (`future.get(10, TimeUnit.SECONDS)`)
     is the "bounded wait" for the asynchronous BiDi event; the test then
     asserts the captured event's text contains `"Hello, world!"`.
5. **Show Cypress**: `cd cypress && npm run cy:open`, run `CY-01`, and point
   out it's testing the same kind of sidebar navigation, in JavaScript, as a
   second framework.
6. **Show JMeter**: open `jmeter/results/JM-03-mixed-20users/html-report/index.html`
   and point out the response-time graphs and 0% error rate.

## 8. A note on page locators

All locators were checked against the **live** pages right before writing the
tests (rendered DOM, not just raw HTML, since the documentation site is a
JavaScript-rendered Docusaurus app). No official example had moved at the
time of writing — every URL in this project (`web-form.html`, `dynamic.html`,
`bidi/logEntryAdded.html`, the `alerts` and `bidi` documentation pages) is the
current official URL.

## 9. Verification results

All of the following were actually executed on this machine while building
the project (not just written and assumed to work):

- **Selenium (6/6 scenarios passed)**, both with a visible Chrome window and
  with `-Dheadless=true`. SEL-06 (BiDi) genuinely captured a real
  `log.entryAdded` WebDriver BiDi event containing `"Hello, world!"`.
- The **screenshot-on-failure + ExtentReports failure path** was verified by
  deliberately breaking one assertion, confirming a screenshot was saved and
  attached to `ExtentReport.html`, and the error was written to
  `automation.log` — then reverting the change (see the DEMO row in
  `docs/Defect_Report.xlsx`).
- **Cypress (CY-01 passed)**, headless, with `reports/cypress-results.xml`
  produced.
- **JMeter (JM-01, JM-02, JM-03 all passed, 0% errors)** against the local
  mirror server, with `.jtl` files and HTML dashboards generated for each.
  Measured results from these runs:

  | Plan | Samples | p95 response time | Throughput | Error rate |
  |---|---|---|---|---|
  | JM-01 (5 users, homepage) | 5 | 22 ms | 1.26 req/s | 0% |
  | JM-02 (10 users, 3-page sequence) | 30 | 17.8 ms | 3.35 req/s | 0% |
  | JM-03 (20 users, mixed pages) | 80 | 4.95 ms | 4.24 req/s | 0% |

  (Response times are sub-50ms because the local mirror server serves static
  files from disk on `localhost` — the point of this setup is to exercise
  JMeter's thread groups, ramp-up, and assertions safely, not to benchmark
  the real selenium.dev site.)

- **Not run**: the Jenkins pipeline itself. A local Jenkins (`jenkins-lts`)
  service was found already running on this machine on port 8080, but this
  automated session was not given its admin login, so the pipeline job could
  not actually be created or triggered here. The `Jenkinsfile` was reviewed
  by hand for correctness and mirrors exactly the commands verified above —
  you'll need to create the job yourself (see section 6) and run it once to
  get a fully verified Jenkins run.

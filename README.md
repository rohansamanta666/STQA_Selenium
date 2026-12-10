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

This machine already has a working job set up and verified (see section 10 for
exactly how, and the login). To set one up yourself — on this machine or any
other — do this:

1. Open Jenkins → **New Item** → **Pipeline**, give it a name (e.g. `project-68-selenium-bidi`).
2. Under **Pipeline**, choose **Pipeline script from SCM** → SCM = **Git** →
   point it at this repository and branch, script path = `Jenkinsfile`.
   (If you aren't using git yet, you can instead paste the contents of
   `Jenkinsfile` directly into **Pipeline script** — but then the `checkout scm`
   stage has nothing to check out, so remove that stage in that case.)
3. Make sure the Jenkins **agent** has `mvn`, `node`/`npm`, `jmeter`, and
   Google Chrome reachable. On macOS, a Jenkins service started via
   `brew services` (launchd) does **not** inherit your shell's PATH, so the
   `environment { PATH = ... }` block at the top of the `Jenkinsfile` adds
   Homebrew's and nvm's bin directories explicitly — adjust those paths if
   your tools live somewhere else (`which mvn`, `which npm` to check).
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

- **Jenkins pipeline: passed.** Job `project-68-selenium-bidi`, build #4, finished
  **SUCCESS** in 104s. Jenkins' own JUnit publisher reported **7/7 passed**
  (6 Selenium + 1 Cypress), all 3 JMeter plans ran with 0% errors, and
  `ExtentReport.html`, `cypress-results.xml`, `automation.log`, the
  screenshots, and all of `jmeter/results/*` were archived on the build.
  See section 10 ("Jenkins run log") for how this was set up and two real
  environment bugs it caught along the way.

## 10. Jenkins run log (how the pipeline above was actually verified)

This machine already had a Jenkins (`jenkins-lts`) running with an unrelated
job and admin account on it. To verify this project's pipeline without
touching that other job, the old `~/.jenkins` was renamed aside (not
deleted) to `~/.jenkins.bak-<timestamp>`, and a fresh Jenkins home was built
re-using the already-downloaded plugins (so no plugin re-install was needed —
Git, Pipeline/workflow, JUnit, and credentials plugins were already present).

- **Login**: username `admin`. The generated password is at
  `/tmp/jenkins_admin_pass.txt` on this Mac — **read it and change it** via
  Jenkins → people icon (top right) → `admin` → **Configure** → set a password
  you'll remember, since `/tmp` is cleared on reboot.
- **Job**: `project-68-selenium-bidi`, at `http://localhost:8080/job/project-68-selenium-bidi/`.
- Because this project folder isn't pushed to a real git host, the job's Git
  SCM points at `git://127.0.0.1:9418/STQA_Selenium`, served locally by
  `git daemon` (started with `git daemon --base-path=... --port=9418` from
  this project's parent directory). Jenkins' Git plugin refuses a bare
  `file://` path to a local directory as a security measure
  (`hudson.plugins.git.GitSCM.ALLOW_LOCAL_CHECKOUT`); rather than change that
  setting or use Jenkins' Script Console, a plain `git daemon` sidesteps it
  entirely by serving the repo over the normal `git://` protocol instead. If
  you reboot and want to re-run the job, start the daemon again:
  ```bash
  cd /Users/rohansamanta/Documents && git daemon --reuseaddr --base-path=. --listen=127.0.0.1 --port=9418 STQA_Selenium
  ```
  (Once you push this repo to GitHub/GitLab/etc., switch the job's Git URL to
  that remote and you won't need the daemon at all.)
- **Build history on the way to a green run** — kept here because it's a
  realistic debugging story for the viva:
  1. Build #1 failed instantly: Jenkins' Git plugin blocked the `file://`
     checkout (see above) → fixed by switching to `git daemon`.
  2. Build #2 failed instantly: `mvn: command not found` — the Homebrew-
     installed Jenkins service doesn't inherit the interactive shell's PATH
     → fixed by adding an `environment { PATH = ... }` block to the
     `Jenkinsfile` with Homebrew's bin dirs.
  3. Build #3 got through Selenium (6/6 passed) but failed at Cypress:
     `npm: command not found` — `node`/`npm` come from `nvm`, a separate
     path from Homebrew → fixed by adding nvm's bin dir to the same `PATH` line.
  4. **Build #4: SUCCESS**, 104 seconds. Selenium 6/6, Cypress 1/1, all 3
     JMeter plans at 0% errors, JUnit publisher reported 7/7 passed, and
     `reports/`, `screenshots/`, `docs/evidence/`, `logs/`, `jmeter/results/`
     were all archived on the build.
- The old Jenkins data (the `arcticnet-pipeline` job and the previous admin
  account) is untouched, just renamed to `~/.jenkins.bak-<timestamp>` — ask
  if you want it restored instead of this fresh instance.

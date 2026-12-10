pipeline {
    agent any

    options {
        timestamps()
        // Keep the workspace from a previous run from leaking into this one.
        skipDefaultCheckout(false)
    }

    environment {
        JMETER_PORT = '8099'
        // macOS launchd services (including Jenkins installed via Homebrew) don't
        // inherit the interactive shell's PATH, so Homebrew's mvn/jmeter and nvm's
        // node/npm aren't found by default. Prepend both explicitly.
        PATH = "/opt/homebrew/bin:/opt/homebrew/sbin:/Users/rohansamanta/.nvm/versions/node/v22.18.0/bin:${env.PATH}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Selenium tests (headless Chrome)') {
            steps {
                // Keep running later stages even if a scenario fails, but keep the
                // build's own result marked as failed (see "Preserve failure status" below).
                catchError(buildResult: 'FAILURE', stageResult: 'FAILURE') {
                    sh 'mvn -B -q test -Dheadless=true'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Cypress tests (headless Chrome)') {
            steps {
                dir('cypress') {
                    sh 'npm ci'
                    catchError(buildResult: 'FAILURE', stageResult: 'FAILURE') {
                        sh 'npx cypress run --headless --browser chrome --reporter junit --reporter-options mochaFile=../reports/cypress-results.xml'
                    }
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'reports/cypress-results.xml'
                }
            }
        }

        stage('JMeter load tests (local server)') {
            steps {
                dir('jmeter') {
                    // run-jmeter-tests.sh starts the local server, runs JM-01..JM-03, and
                    // always stops the server (trap) even if an assertion fails.
                    catchError(buildResult: 'FAILURE', stageResult: 'FAILURE') {
                        sh './run-jmeter-tests.sh'
                    }
                }
            }
        }
    }

    post {
        always {
            // Always archive evidence, even when an earlier stage failed.
            archiveArtifacts allowEmptyArchive: true, artifacts: 'reports/**, screenshots/**, docs/evidence/**, logs/**, jmeter/results/**'
        }
        failure {
            echo 'One or more stages failed - see the archived reports/logs/screenshots for details.'
        }
    }
}

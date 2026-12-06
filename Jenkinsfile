pipeline {
    agent any
    options {
        skipDefaultCheckout()
        disableConcurrentBuilds()
        timeout(time: 15, unit: 'MINUTES')
    }
    parameters {
        string(name: 'NOTIFY_EMAIL', defaultValue: '', description: 'Optional recipient; configure Jenkins SMTP before using.')
    }
    triggers { pollSCM('H/5 * * * *') }
    stages {
        stage('Checkout') {
            steps { checkout scm }
        }
        stage('Build') {
            steps { sh 'mvn -B clean compile' }
        }
        stage('Test') {
            steps { sh 'mvn -B test' }
            post {
                always { junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true }
            }
        }
        stage('Package') {
            steps {
                sh 'mvn -B -DskipTests package'
                archiveArtifacts artifacts: 'target/bustrack-1.0.0.jar', fingerprint: true
            }
        }
        stage('Staging Smoke Test') {
            steps {
                sh '''#!/bin/sh
set -eu
PORT=8083
if ss -ltn "sport = :$PORT" | grep -q LISTEN; then
    echo "Staging port $PORT already in use; stop the conflicting process first."
    exit 1
fi
java -jar target/bustrack-1.0.0.jar --server.address=127.0.0.1 --server.port=$PORT > smoke.log 2>&1 &
app_pid=$!
trap 'kill "$app_pid" 2>/dev/null || true; wait "$app_pid" 2>/dev/null || true' EXIT
trap 'exit 1' HUP INT TERM
for attempt in $(seq 1 60); do
    if ! kill -0 "$app_pid" 2>/dev/null; then
        cat smoke.log
        exit 1
    fi
    if curl --noproxy '*' -fsS --max-time 3 "http://127.0.0.1:$PORT/actuator/health" > health.json 2>/dev/null && grep -q '"status":"UP"' health.json; then
        cat health.json
        curl --noproxy '*' -fsS --max-time 5 "http://127.0.0.1:$PORT/api/buses" > /dev/null
        echo "BusTrack staging health and REST API checks passed."
        exit 0
    fi
    sleep 2
done
cat smoke.log
exit 1
'''
            }
            post {
                always { archiveArtifacts artifacts: 'smoke.log', allowEmptyArchive: true }
            }
        }
    }
    post {
        always {
            echo "BusTrack pipeline result: ${currentBuild.currentResult}"
            script {
                if (params.NOTIFY_EMAIL?.trim()) {
                    mail to: params.NOTIFY_EMAIL.trim(),
                         subject: "BusTrack #${env.BUILD_NUMBER}: ${currentBuild.currentResult}",
                         body: "Build result: ${currentBuild.currentResult}\n${env.BUILD_URL}"
                } else {
                    echo 'Email skipped: NOTIFY_EMAIL is empty.'
                }
            }
        }
    }
}

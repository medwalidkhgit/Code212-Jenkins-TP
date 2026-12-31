pipeline {
    agent any

    options {
        skipDefaultCheckout()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Vérification Maven') {
            steps {
                sh 'mvn -B -ntp clean verify'
            }
            post {
                success {
                    archiveArtifacts artifacts: 'target/site/jacoco/**,target/surefire-reports/TEST-*.xml'
                    recordCoverage tools: [[parser: 'JACOCO', pattern: 'target/site/jacoco/jacoco.xml']]
                }
                always {
                    junit 'target/surefire-reports/TEST-*.xml'
                }
            }
        }
    }
}

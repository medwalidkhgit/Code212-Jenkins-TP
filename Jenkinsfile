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
        stage('Analyse SonarQube') {
            when { branch 'main' }
            steps {
                withSonarQubeEnv('Sonar-TP') {
                    sh '''
                        test -d target/classes
                        test -s target/site/jacoco/jacoco.xml
                        mvn -B -ntp org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar \\
                          -Dsonar.projectKey=reservations-code212 \\
                          -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml \\
                          -Dsonar.scanner.skipJreProvisioning=true
                    '''
                }
            }
        }
        stage('Quality Gate') {
            when { branch 'main' }
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }
        stage('Livraison témoin') {
            when { branch 'main' }
            steps { echo 'Livraison autorisée après validation SonarQube' }
        }
    }
}

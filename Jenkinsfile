def verifierJdk(String version, String revision) {
    stage("Tests JDK ${version}") {
        ws("${env.WORKSPACE}-jdk${version}") {
            deleteDir()
            unstash 'sources'
            echo "JDK ${version} | SHA ${revision} | ${pwd()}"
            def image = docker.image("maven:3.9.9-eclipse-temurin-${version}")
            image.withRun("--network none -v res212-m2-${version}:/root/.m2 -w /build", 'sleep 900') { c ->
                try {
                    sh """
                        docker cp src ${c.id}:/build/
                        docker cp pom.xml ${c.id}:/build/
                        docker exec ${c.id} java -version
                        docker exec ${c.id} mvn -version
                        docker exec ${c.id} mvn -o -B -ntp clean verify
                    """
                } finally {
                    sh "docker cp ${c.id}:/build/target/surefire-reports reports"
                    junit 'reports/TEST-*.xml'
                    sh "mv reports junit-${version}"
                    archiveArtifacts artifacts: "junit-${version}/TEST-*.xml"
                }
            }
        }
    }
}

pipeline {
    parameters {
        booleanParam(name: 'SEQUENTIEL', defaultValue: false, description: 'Comparer les JDK en série')
    }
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
                    recordCoverage tools: [[parser: 'JACOCO', pattern: 'target/site/jacoco/jacoco.xml']],
                        qualityGates: [[threshold: 59.0, metric: 'LINE', baseline: 'PROJECT', criticality: 'FAILURE']]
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
        stage('Compatibilité des JDK') {
            when { expression { env.BRANCH_NAME != null } }
            steps {
                stash name: 'sources', includes: 'pom.xml,src/**'
                script {
                    def revision = sh(script: 'git rev-parse HEAD', returnStdout: true).trim()
                    def debut = System.currentTimeMillis()
                    if (params.SEQUENTIEL) {
                        verifierJdk('17', revision)
                        verifierJdk('21', revision)
                    } else {
                        parallel 'Java 17': { verifierJdk('17', revision) },
                                 'Java 21': { verifierJdk('21', revision) }
                    }
                    echo "DUREE_JDK_MS=${System.currentTimeMillis() - debut} SEQUENTIEL=${params.SEQUENTIEL}"
                }
            }
        }
        stage('Livraison témoin') {
            when { branch 'main' }
            steps { echo 'Livraison autorisée après validation SonarQube' }
        }
    }
}

pipeline {
    agent { label 'backend' }

    stages {
        stage('Get code') {
            steps {
                deleteDir()
                git branch: 'master', url: 'https://github.com/fennadafy/mr-jenk.git'
            }
        }

        stage('Build and test') {
            steps {
                sh '''
                    set -e
                    for service in user-service product-service media-service api-gateway discovery-service; do
                        echo "Testing $service"
                        (cd "backend/$service" && sh ./mvnw -B -Dspring.data.mongodb.auto-index-creation=false clean verify)
                    done
                '''
            }
            post {
                always {
                    junit 'backend/*/target/surefire-reports/TEST-*.xml'
                }
            }
        }

        stage('Install frontend dependencies') {
            steps {
                dir('frontend') {
                    sh 'npm ci'
                }
            }
        }

        stage('Build Angular') {
            steps {
                dir('frontend') {
                    sh 'npm run build'
                }
            }
        }
        
        stage('Test Angular') {
            steps {
                dir('frontend') {
                    sh 'npm test -- --watch=false --reporters=junit --output-file=frontend-junit.xml'
                }
            }
            post {
                always {
                    junit 'frontend/frontend-junit.xml'
                }
            }
        }    
    }
}
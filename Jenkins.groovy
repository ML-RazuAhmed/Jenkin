// Jenkinsfile
pipeline {
    agent any
    stages {
        stage('Checkout') {
            steps { git 'https://github.com/your-repo/java-app.git' }
        }
        stage('Build') {
            steps { sh 'mvn clean package -DskipTests' }
        }
        stage('Security Scan') {
            steps {
                sh 'trivy fs --security-checks vuln --exit-code 1 .'
            }
        }
        stage('Docker Build') {
            steps {
                sh 'docker build -t ba-registry/secure-java-app:${BUILD_ID} .'
                sh 'docker push ba-registry/secure-java-app:${BUILD_ID}'
            }
        }
        stage('Deploy to K8s') {
            steps {
                sh 'kubectl set image deployment/secure-java-app app=ba-registry/secure-java-app:${BUILD_ID} -n ba-cirt-infra'
            }
        }
    }
}
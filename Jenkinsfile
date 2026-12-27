pipeline {
    agent any
    options { skipDefaultCheckout() }

    environment {
        IMAGE_NAME    = 'tasstass11/backend-app'
        K8S_NAMESPACE = 'devops'
        KUBECONFIG    = '/etc/rancher/k3s/k3s.yaml'
    }

    stages {
        stage('Checkout') {
            steps { checkout scm }
        }

        stage('Build') {
            steps {
                dir('backend') {
                    sh 'mvn clean compile'
                }
            }
        }

        stage('Tests') {
            steps {
                dir('backend') {
                    sh 'mvn test'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        stage('SonarQube') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    dir('backend') {
                        sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar'
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Package') {
            steps {
                dir('backend') {
                    sh 'mvn package -DskipTests'
                }
            }
            post {
                success {
                    archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
                }
            }
        }

        stage('Docker Build') {
            steps {
                dir('backend') {
                    sh 'docker build -t $IMAGE_NAME:$BUILD_NUMBER -t $IMAGE_NAME:latest .'
                }
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds',
                                                  usernameVariable: 'DOCKER_USER',
                                                  passwordVariable: 'DOCKER_PASS')]) {
                    sh '''
                        echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
                        docker push $IMAGE_NAME:$BUILD_NUMBER
                        docker push $IMAGE_NAME:latest
                    '''
                }
            }
        }

        stage('Déploiement MySQL (K8s)') {
            steps {
                sh '''
                    kubectl apply -f k8s/mysql.yaml
                    kubectl rollout status deployment/mysql -n $K8S_NAMESPACE --timeout=180s
                '''
            }
        }

        stage('Déploiement backend (K8s)') {
            steps {
                sh '''
                    sed "s|$IMAGE_NAME:latest|$IMAGE_NAME:$BUILD_NUMBER|" k8s/backend.yaml | kubectl apply -f -
                    kubectl rollout status deployment/backend-app -n $K8S_NAMESPACE --timeout=300s
                '''
            }
        }

        stage('Vérification (K8s)') {
            steps {
                sh '''
                    kubectl get pods,svc -n $K8S_NAMESPACE
                    kubectl logs deployment/backend-app -n $K8S_NAMESPACE --tail=20
                    kubectl logs deployment/backend-app -n $K8S_NAMESPACE | grep -q "Started BackendApplication"
                    curl -sf http://localhost:30080/projet/all
                '''
            }
        }
    }

    post {
        always { sh 'docker logout || true' }
    }
}

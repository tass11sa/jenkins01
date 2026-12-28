pipeline {
    agent any

    environment {
        IMAGE_NAME    = 'tasstass11/backend-app'
        K8S_NAMESPACE = 'devops'
        KUBECONFIG    = '/var/lib/jenkins/.kube/minikube-config'
    }

    options {
        skipDefaultCheckout()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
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
                archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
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

        stage('Vérifier le cluster (Minikube)') {
            steps {
                sh '''
                    kubectl config current-context
                    kubectl get nodes -o wide
                    kubectl get nodes | grep -q " Ready"
                    kubectl get pods -n kube-system
                    for c in etcd kube-apiserver kube-controller-manager kube-scheduler kube-proxy coredns; do
                        if kubectl get pods -n kube-system | grep "$c" | grep -q "Running"; then
                            echo "OK : $c est Running"
                        else
                            echo "ERREUR : $c n'est pas Running"
                            exit 1
                        fi
                    done
                '''
            }
        }

        stage('Déploiement PV/PVC (K8s)') {
            steps {
                sh '''
                    kubectl apply -f k8s/pv-pvc/
                    kubectl get pv,pvc -n $K8S_NAMESPACE
                '''
            }
        }

        stage('Déploiement MySQL (K8s)') {
            steps {
                sh '''
                    kubectl apply -f k8s/deployment/mysql-deployment.yaml
                    kubectl apply -f k8s/service/mysql-service.yaml
                    kubectl rollout status deployment/mysql -n $K8S_NAMESPACE --timeout=180s
                '''
            }
        }

        stage('Déploiement backend (K8s)') {
            steps {
                sh '''
                    sed "s|$IMAGE_NAME:latest|$IMAGE_NAME:$BUILD_NUMBER|" k8s/deployment/backend-deployment.yaml | kubectl apply -f -
                    kubectl apply -f k8s/service/backend-service.yaml
                    kubectl rollout status deployment/backend-app -n $K8S_NAMESPACE --timeout=300s
                '''
            }
        }

        stage('Déploiement Pod (K8s)') {
            steps {
                sh '''
                    kubectl apply -f k8s/pod/test-pod.yaml
                    kubectl wait --for=condition=Ready pod/test-pod -n $K8S_NAMESPACE --timeout=120s
                '''
            }
        }

        stage('Vérification (K8s)') {
            steps {
                sh '''
                    kubectl get pods,svc,pv,pvc -n $K8S_NAMESPACE
                    sleep 20
                    kubectl logs deployment/backend-app -n $K8S_NAMESPACE --tail=20
                    kubectl logs deployment/backend-app -n $K8S_NAMESPACE | grep -q "Started BackendApplication"
                    NODE_IP=$(kubectl get nodes -o jsonpath='{.items[0].status.addresses[0].address}')
                    echo "Application : http://$NODE_IP:30080/projet/all"
                    curl -sf http://$NODE_IP:30080/projet/all
                '''
            }
        }
    }

    post {
        always {
            sh 'docker logout || true'
        }
    }
}

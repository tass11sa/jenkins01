pipeline {
    agent any
    options { skipDefaultCheckout() }

    environment {
        IMAGE_LOCAL  = 'backend-app:latest'
        IMAGE_REMOTE = 'tasstass11/backend-app:latest'
        NETWORK      = 'devops-net'
    }

    stages {
        stage('Checkout') {
            steps { checkout scm }
        }

        stage('Build & Test Maven') {
            steps {
                dir('backend') {
                    sh 'mvn clean package'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Docker Build') {
            steps {
                dir('backend') {
                    sh 'docker build -t $IMAGE_LOCAL .'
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
                        docker tag $IMAGE_LOCAL $IMAGE_REMOTE
                        docker push $IMAGE_REMOTE
                    '''
                }
            }
        }

               stage('Déploiement MySQL') {
            steps {
                sh '''
                    docker network create $NETWORK || true

                    if [ -n "$(docker ps -aq -f name=^mysql$)" ]; then
                        docker start mysql
                        docker network connect $NETWORK mysql || true
                    else
                        docker run -d --name mysql --network $NETWORK \
                          -e MYSQL_ROOT_PASSWORD=root \
                          -e MYSQL_DATABASE=test_db \
                          -v mysql-data:/var/lib/mysql \
                          mysql:latest
                    fi

                    echo "Attente du démarrage de MySQL..."
                    for i in $(seq 1 40); do
                        docker exec mysql mysqladmin ping -uroot -proot --silent && break
                        sleep 3
                    done
                '''
            }
        
        }

        stage('Déploiement backend-app') {
            steps {
                sh '''
                    docker rm -f backend-app || true
                    docker pull $IMAGE_REMOTE
                    docker run -d --name backend-app --network $NETWORK \
                      -p 8089:8080 \
                      -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/test_db?createDatabaseIfNotExist=true" \
                      -e SPRING_DATASOURCE_USERNAME=root \
                      -e SPRING_DATASOURCE_PASSWORD=root \
                      $IMAGE_REMOTE
                '''
            }
        }

        stage('Vérification') {
            steps {
                sh '''
                    for i in $(seq 1 40); do
                        docker logs backend-app 2>&1 | grep -q "Started BackendApplication" && break
                        sleep 3
                    done
                    docker ps
                    docker logs backend-app
                    docker logs backend-app 2>&1 | grep -q "Started BackendApplication"
                '''
            }
        }
    }

    post {
        always { sh 'docker logout || true' }
    }
}


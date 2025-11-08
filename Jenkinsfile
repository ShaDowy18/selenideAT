pipeline {

    agent any
    tools {
        maven 'Maven'
        jdk 'JDK17'
    }
    parameters {
        gitParameter branchFilter: 'origin/(.*)', defaultValue: 'master', name: 'BRANCH', type: 'PT_BRANCH'
        string(name: 'STAND', defaultValue: "", trim: true, description: 'Введите название стенда')
    }
    options {
//      timeout(time: 1, activity: true, unit: 'HOURS')
        timestamps ()
    }
    stages {
        stage('Checkout') {
            steps {
                cleanWs()
                checkout scmGit(branches: [[name: '*/${BRANCH}']], extensions: [], userRemoteConfigs:
                [[credentialsId: 'AT', url: 'https://gitlab.talentforce.ru/test/seleniumattf.git']])
            }
        }
        stage('Run tests') {
            steps {
                withAllureUpload(credentialsId: 'allure-credentials', name: '${JOB_NAME} - #${BUILD_NUMBER}',
                projectId: '1', results: [[path: 'target/allure-results']], serverId: 'Allure TestOps Union', tags: 'jenkins') {
                    sh 'printenv'
                    sh 'mvn test -Dstand=${STAND} -e'
                }
            }
        }
    }
}
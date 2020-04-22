/**
 * Simple Dockerfile build from kubernetes
 */

CFG.'docker.deploy_image' = CFG.'docker.deploy_image' ?: env.NODE_NAME

configFileProvider([configFile(fileId: 'DockerConfig', targetLocation: "${env.WORKSPACE}/.docker/config.json")]) {
  withEnv(["DOCKER_CONFIG=${env.WORKSPACE}/.docker", "PATH+KANIKO=${tool('kaniko')}"]) {
    sh """kaniko --insecure --log-format text --context '${env.WORKSPACE}' --destination 'nexus-service:5000/example-org/${CFG.'docker.deploy_image'}'"""
  }
}

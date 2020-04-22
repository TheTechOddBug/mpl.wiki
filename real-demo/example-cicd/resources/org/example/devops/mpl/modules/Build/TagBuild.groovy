/**
 * Git tag the current revision and push to the server
 *
 * Parameters:
 *   git.tag.user
 *   git.tag.email
 *   git.tag.name
 *   git.tag.description
 *   git.credentials
 */

def artifact_version = fileExists('pom.xml') ? readMavenPom().getVersion() : env.BUILD_NUMBER

sh """git config --local user.name 'Jenkins'"""
sh """git config --local user.email 'jenkins@jenkins'"""
sh script: "git tag -a '${artifact_version}' -m 'Jenkins build: ${currentBuild.absoluteUrl}'", returnStatus: true
withCredentials([sshUserPrivateKey(credentialsId: CFG.'git.credentials' ?: 'git-ssh',
                                   keyFileVariable: 'SSH_KEY', usernameVariable: 'SSH_USER')]) {
  withEnv(["GIT_SSH_COMMAND=ssh -o StrictHostKeyChecking=no -l ${env.SSH_USER} -i ${env.SSH_KEY}"]) {
    sh "git push origin --tags"
  }
}

/**
 * Nexus artifacts upload using maven
 *
 * Parameters:
 *   nexus.credentials    - user/password to deploy artifacts
 *   nexus.server_id      - server use to deploy
 *   nexus.repo.snapshots - url to snapshots repository
 */

withCredentials([usernamePassword(credentialsId: CFG.'nexus.credentials', passwordVariable: 'NEXUS_PASSWORD', usernameVariable: 'NEXUS_USER')]) {
  withEnv(["PATH+MAVEN=${tool('Maven 3')}/bin"]) {
    configFileProvider([configFile(fileId: 'GlobalMavenSettings', variable: 'MAVEN_SETTINGS')]) {
      def repo = """-DaltDeploymentRepository=${CFG.'nexus.server_id'}::default::${CFG.'nexus.repo.snapshots'}"""
      sh """mvn -s ${MAVEN_SETTINGS} -B -DskipTests '${repo}' deploy"""
    }
  }
}

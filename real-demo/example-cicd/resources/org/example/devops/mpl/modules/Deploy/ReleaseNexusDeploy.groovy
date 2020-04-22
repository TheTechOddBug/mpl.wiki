/**
 * Nexus artifacts release process
 *
 * Parameters:
 *   nexus.credentials - credential id to auth on nexus
 *   nexus.repo.releases  - url to releases repository
 */

def pom = readMavenPom()

withCredentials([usernamePassword(credentialsId: CFG.'nexus.credentials', passwordVariable: 'NEXUS_PASSWORD', usernameVariable: 'NEXUS_USER')]) {
  nexusAPI url: 'http://nexus-service',
           user: env.NEXUS_USER,
           password: env.NEXUS_PASSWORD

  nexusAPI.copyArtifacts(pom.getGroupId(), pom.getArtifactId(), pom.getVersion(), CFG.'nexus.repo.releases'.tokenize('/').last())
}

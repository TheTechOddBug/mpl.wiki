/**
 * Maven build
 */

MPLModulePostStep {
  // Collect JUnit reports after them maven build
  def junit_pattern = CFG.'junit.pattern' ?: 'target/surefire-reports/*.xml'
  if( findFiles(glob: junit_pattern) )
    junit allowEmptyResults: true, testResults: junit_pattern
}

OUT.'maven.version' = getArtifactVersion(readMavenPom().getVersion().replace('-SNAPSHOT', ''))

withEnv(["PATH+MAVEN=${tool('Maven 3')}/bin"]) {
  configFileProvider([configFile(fileId: 'GlobalMavenSettings', variable: 'MAVEN_SETTINGS')]) {
    sh """mvn -s ${MAVEN_SETTINGS} -B versions:set -DnewVersion=${OUT.'maven.version'}"""
    sh """mvn -s ${MAVEN_SETTINGS} -B clean install"""
  }
}

// Build is ok - so we can set the name of the build
currentBuild.displayName = OUT.'maven.version'

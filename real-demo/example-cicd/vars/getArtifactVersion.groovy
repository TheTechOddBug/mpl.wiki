/**
 * Return the version in format: <prefix>-<datetime>-<build>[-<hotfix>]
 *   prefix   - semantic version like "1.0.0"
 *   datetime - build start date and time "number-number"
 *   build    - current build number
 *   hotfix   - optional if this artifact is a hotfix of the existing artifact, number
 *
 * Parameters:
 *   prefix - semantic version to set
 *   hotfix - full version to create a fix
 */

def call(String prefix, String hotfix = null) {
  if( hotfix == null )
    return "${prefix}-${getBuildTime()}-${currentBuild.number}"

  // If this exec will fail - seems something is wrong with the input data
  def seq_number = sh script: """git rev-list --count '${hotfix}..HEAD'""", returnStdout: true

  return "${hotfix}-${seq_number.padLeft(4, '0')}"
}

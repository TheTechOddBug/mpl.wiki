/**
 * Get the current build time formatted as string to use in artifact version
 */

def call() {
  return (new Date(currentBuild.startTimeInMillis)).format('yyyyMMdd.HHmmss')
}

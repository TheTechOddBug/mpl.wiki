/**
 * Simple maven build & deploy
 *
 * Parameters:
 *   release_run          - deploy to release and save forever
 */

OUT.'build.artifact.version' =  MPLModule('Maven Build', CFG).'maven.version'

MPLModule('Nexus Deploy', CFG)

if( CFG.release_run )
  MPLModule('Release Nexus Deploy', CFG)

if( fileExists('Dockerfile') )
  MPLModule('Docker Build', CFG)

/**
 * Main deploy module
 */

echo("${CFG.toString()}")

// TBD
if( CFG.environment != 'dev' ) {
  timeout( 30 ) {
    def submitter = input message: "Are you approving to deploy the application to the ${CFG.environment} environment?",
                          submitter: CFG."environments_access.${CFG.environment}"?.join(','),
                          submitterParameter: 'submitter'
    echo "Was approved by ${submitter}"
  }
}

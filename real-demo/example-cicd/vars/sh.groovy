/**
 * Wrapper for sh step to run it on separate container
 */

def call(Map params = [:], String worker = "worker") {
  if( env.KUBERNETES_SERVICE_HOST != null ) {
    container(worker) {
      return steps.sh(params)
    }
  } else
    return steps.sh(params)
}

def call(String script) {
    return call(script: script)
}

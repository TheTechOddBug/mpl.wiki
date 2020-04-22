// Init script to enable MPL

def call() {
  // Using the default MPL and adding the custom path to find modules
  library('mpl')
  MPLModulesPath('org/example/devops/mpl')
}

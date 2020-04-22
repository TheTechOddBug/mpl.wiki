/**
 * Base testing class
 */
package org.example.devops.mpl.testing

import static com.lesfurets.jenkins.unit.global.lib.LibraryConfiguration.library
import static com.lesfurets.jenkins.unit.global.lib.LocalSource.localSource

import com.griddynamics.devops.mpl.MPLManager
import com.griddynamics.devops.mpl.testing.MPLTestBase

import org.apache.maven.model.Model

abstract class CICDTestBase extends MPLTestBase {
  def script = null

  void setUp() throws Exception {
    def shared_libs = this.class.getResource('.').getFile()

    helper.registerSharedLibrary(library()
      .name('example-cicd')
      .allowOverride(false)
      .retriever(localSource(shared_libs))
      .targetPath(shared_libs)
      .defaultVersion('snapshot')
      .implicit(true)
      .build()
    )

    helper.registerSharedLibrary(library()
      .name('mpl')
      .allowOverride(false)
      .retriever(localSource(shared_libs))
      .targetPath(shared_libs)
      .defaultVersion('snapshot')
      .implicit(true)
      .build()
    )

    setScriptRoots([ 'vars', shared_libs + 'mpl@snapshot/vars' ] as String[])
    setScriptExtension('groovy')

    super.setUp()

    // Methods & variables common for all tests
    binding.setVariable('env', [
      NEXUS_SERVER_ID: 'test-nexus',
      NEXUS_REPO_RELEASES: 'http://test-nexus:8080/repository/maven-releases',
      NEXUS_REPO_SNAPSHOTS: 'http://test-nexus:8080/repository/maven-snapshots',
    ])

    helper.registerAllowedMethod('tool', [String.class], { name -> "${name}_HOME" })
    helper.registerAllowedMethod('withEnv', [List.class, Closure.class], null)
    helper.registerAllowedMethod('fileExists', [String.class], { path -> true })
    helper.registerAllowedMethod('configFile', [Map.class], null)
    helper.registerAllowedMethod('configFileProvider', [List.class, Closure.class], null)
    helper.registerAllowedMethod('usernamePassword', [Map.class], null)
    helper.registerAllowedMethod('findFiles', [Map.class], { true })
    helper.registerAllowedMethod('junit', [Map.class], null)
    helper.registerAllowedMethod('readMavenPom', [], {
      def pom_model = new Model()
      pom_model.setGroupId('org.test')
      pom_model.setVersion('1.2.3-SNAPSHOT')
      pom_model
    })

    MPLManager.instance.addModulesLoadPath('org/example/devops/mpl')
  }
}

import org.junit.Before
import org.junit.Test

import static org.assertj.core.api.Assertions.assertThat

import org.example.devops.mpl.testing.CICDTestBase

class NexusDeployTest extends CICDTestBase {
  @Override
  @Before
  void setUp() throws Exception {
    super.setUp()

    binding.setVariable('MAVEN_SETTINGS', '/tmp/settings.xml')

    script = loadScript('MPLModule.groovy')
  }

  @Test
  void default_run() throws Exception {
    script.call('Nexus Deploy', [
      nexus: [
        server_id: 'test-id',
        repo: [
          snapshots: 'http://test-nexus/snapshots',
          releases: 'http://test-nexus/releases',
        ],
      ],
    ])

    printCallStack()

    assertThat(helper.callStack)
      .as('Running maven deploy of the artifacts to the nexus repository')
      .filteredOn { it.methodName == 'sh' }
      .filteredOn { it.argsToString().contains('mvn') }
      .filteredOn { it.argsToString().contains('/tmp/settings.xml') }
      .filteredOn { it.argsToString().contains('-DskipTests') }
      .filteredOn { it.argsToString().contains('altDeploymentRepository=test-id::default::http://test-nexus/snapshots') }
      .filteredOn { it.argsToString().contains('deploy') }
      .isNotEmpty()

    assertJobStatusSuccess()
  }
}

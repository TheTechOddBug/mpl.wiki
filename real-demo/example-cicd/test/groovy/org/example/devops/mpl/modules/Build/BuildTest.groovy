import org.junit.Before
import org.junit.Test

import static org.assertj.core.api.Assertions.assertThat

import org.example.devops.mpl.testing.CICDTestBase

class BuildTest extends CICDTestBase {
  @Override
  @Before
  void setUp() throws Exception {
    super.setUp()

    binding.setVariable('MAVEN_SETTINGS', '/tmp/settings.xml')
    binding.setVariable('currentBuild', [number: '123', result: 'SUCCESS'])
    helper.registerAllowedMethod('getBuildTime', [], { "20180101-010101" })

    script = loadScript('MPLModule.groovy')
  }

  @Test
  void default_run() throws Exception {
    script.call('Build')

    printCallStack()

    assertJobStatusSuccess()
  }

  @Test
  void test_run_maven() throws Exception {
    script.call('Build', [
      release_run: false,
    ])

    printCallStack()

    assertThat(helper.callStack)
      .as('Running maven build module')
      .filteredOn { it.methodName == 'MPLModule' }
      .filteredOn { it.argsToString().contains('Maven Build') }
      .isNotEmpty()

    assertThat(helper.callStack)
      .as('Running nexus deploy module')
      .filteredOn { it.methodName == 'MPLModule' }
      .filteredOn { it.argsToString().contains('Nexus Deploy') }
      .isNotEmpty()

    assertJobStatusSuccess()
  }
}

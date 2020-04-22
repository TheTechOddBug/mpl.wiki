import org.junit.Before
import org.junit.Test

import static org.assertj.core.api.Assertions.assertThat

import org.example.devops.mpl.testing.CICDTestBase

class MavenBuildTest extends CICDTestBase {
  @Override
  @Before
  void setUp() throws Exception {
    super.setUp()

    helper.registerAllowedMethod('getBuildTime', [], { "20190101-010101" })
    binding.setVariable('MAVEN_SETTINGS', '/tmp/settings.xml')

    script = loadScript('MPLModule.groovy')
  }

  @Test
  void default_run() throws Exception {
    script.call('Maven Build')

    printCallStack()

    assertThat(helper.callStack)
      .as('Maven tool is set properly')
      .filteredOn { it.methodName == 'tool' }
      .filteredOn { it.argsToString().contains('Maven 3') }
      .isNotEmpty()

    assertThat(helper.callStack)
      .as('Calling junit with default pattern')
      .filteredOn { it.methodName == 'junit' }
      .filteredOn { it.argsToString().contains('testResults=target/surefire-reports/*.xml') }
      .isNotEmpty()

    assertThat(helper.callStack)
      .as('Calling maven set version')
      .filteredOn { it.methodName == 'sh' }
      .filteredOn { it.argsToString().contains('versions:set') }
      .filteredOn { it.argsToString().contains('newVersion=1.2.3-20190101-010101-null') }
      .isNotEmpty()

    assertThat(helper.callStack)
      .as('Cleaning and installing')
      .filteredOn { it.methodName == 'sh' }
      .filteredOn { it.argsToString().contains('clean install') }
      .isNotEmpty()

    assertJobStatusSuccess()
  }
}

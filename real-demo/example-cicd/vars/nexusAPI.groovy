/**
 * Nexus 3.18.0 API implementation
 *
 * Usage:
 *   nexusAPI url: 'https://nexus.example.org'
 *   nexusAPI.searchArtifacts('com.group', 'artifact', '1.0.0')
 */
import static groovy.json.JsonOutput.toJson

def _CFG = [:]

/**
 * Set default configuration of the API
 */
def call(Map cfg) {
  this._CFG = cfg
}

/**
 * Simple search for the artifacts
 *
 * Return:
 *   Map with key: url, value: path
 */
def searchArtifacts(String group, String name, String version) {
  def out = [:]
  _request(_CFG + [
    type: 'json',
    path: "service/rest/v1/search?group=${group}&name=${name}&version=${version}",
  ]).items.each { it.assets.each { it.path.endsWith('.md5') || it.path.endsWith('.sha1') ?: out.put(it.downloadUrl, it.path) } }
  return out
}

/**
 * Getting data of the artifact from url
 *
 * Return:
 *   String
 */
def getUrl(String url) {
  def path = url.replace((_CFG.url ?: ''), '')
  path = path.startsWith('/') ? path[1..-1] : path
  echo "Getting path: ${path}"
  return _request(_CFG + [
    path: path,
  ])
}

def putArtifact(String path, String repo, String data) {
  echo "Uploading artifact to ${repo}/${path}"
  _request(_CFG + [
    method: 'PUT',
    path: "repository/${repo}/${path}",
    data: data,
  ])
}

/**
 * Copy artifacts to specified repo
 */
def copyArtifacts(String group, String name, String version, String repo) {
  def artifacts = searchArtifacts(group, name, version)
  for( def a in artifacts ) {
    def data = getUrl(a.key)
    def good_path = a.value.tokenize('/')
    good_path[-2] = version // We need to make sure the version is not snapshot
    putArtifact(good_path.join('/'), repo, data)
  }
}

def _request(Map cfg) {
  def conn = "${cfg.url}/${cfg.path}".toURL().openConnection()

  conn.setRequestMethod(cfg.method ?: 'GET')
  if( cfg.type == 'json' )
    conn.setRequestProperty('Content-Type', 'application/json')

  if( cfg.user && cfg.password )
    conn.setRequestProperty('Authorization', 'Basic ' + "${cfg.user}:${cfg.password}".bytes.encodeBase64().toString())

  cfg.properties.each { k,v -> conn.setRequestProperty(k, v) }

  if( cfg.data != null ) {
    conn.setDoOutput(true)
    conn.getOutputStream().write(cfg.data.getBytes('UTF-8'))
  }

  def resp_code = conn.getResponseCode()
  def stdout = conn.getInputStream()?.getText()
  def stderr = conn.getErrorStream()?.getText()

  conn = null

  if( !(resp_code in [200, 201]) )
    error "Request to ${cfg.api}/${cfg.path} failed, code ${resp_code}, error ${stderr}"

  if( cfg.type == 'json' )
    return readJSON(text: stdout)
  else
    return stdout
}

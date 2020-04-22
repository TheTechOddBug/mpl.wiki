FROM openjdk:8-jre-slim

RUN apt-get update && apt-get install -y --no-install-recommends curl \
  && rm -rf /var/lib/apt/lists/*

CMD curl -sSLo slave.jar "${JENKINS_URL}jnlpJars/slave.jar" && \
    java -cp slave.jar hudson.remoting.jnlp.Main -headless -url "${JENKINS_URL}" "${JENKINS_SECRET}" "${JENKINS_NAME}"

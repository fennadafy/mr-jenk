FROM docker.io/jenkins/jenkins:lts-jdk21@sha256:161ec15b027ea80911256552191034bf2aaede1aa39dd06ca1fef60d9b585be5

COPY plugins.txt /usr/share/jenkins/ref/plugins.txt
RUN jenkins-plugin-cli --latest false --plugin-file /usr/share/jenkins/ref/plugins.txt

USER root
RUN install -d -m 0700 -o jenkins -g jenkins /var/jenkins-pairing
USER jenkins
COPY pair-agent.groovy /usr/share/jenkins/ref/init.groovy.d/pair-agent.groovy
COPY pipeline-job.xml /usr/share/jenkins/ref/jobs/backend-tests/config.xml

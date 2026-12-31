# Node.js and npm
FROM docker.io/library/node:22-bookworm-slim AS node_tools

# Maven
FROM docker.io/library/maven:3-eclipse-temurin-21 AS maven_tools

# Final Jenkins Agent image
FROM docker.io/jenkins/inbound-agent:jdk21

# Copy Maven from 	Source build stage to Destination directory inside agent image
COPY --from=maven_tools /usr/share/maven/ /opt/maven/

# Copy Node.js
COPY --from=node_tools /usr/local/bin/node /usr/local/bin/node

# Copy npm
COPY --from=node_tools /usr/local/lib/node_modules/npm/ /usr/local/lib/node_modules/npm/

# Configure Maven environment variables
ENV MAVEN_HOME=/opt/maven
ENV PATH="${MAVEN_HOME}/bin:${PATH}"

# Create npm and npx executable links
USER root

# Docker executes this command during image construction 
RUN ln -sf ../lib/node_modules/npm/bin/npm-cli.js /usr/local/bin/npm \
 && ln -sf ../lib/node_modules/npm/bin/npx-cli.js /usr/local/bin/npx

# Run the agent as a non-root user
USER jenkins

# Verify installed tools
RUN java -version \
 && javac -version \
 && mvn --version \
 && git --version \
 && node --version \
 && npm --version \
 && npx --version
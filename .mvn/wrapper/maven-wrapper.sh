#!/bin/sh
# Licensed to the Apache Software Foundation (ASF) under one
# or more contributor license agreements.  See the NOTICE file
# distributed with this work for additional information
# regarding copyright ownership.  The ASF licenses this file
# to you under the Apache License, Version 2.0 (the
# "License"); you may not use this file except in compliance
# with the License.  You may obtain a copy of the License at
#
#    https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing,
# software distributed under the License is distributed on an
# "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
# KIND, either express or implied.  See the License for the
# specific language governing permissions and limitations
# under the License.

if [ -z "$JAVA_HOME" ]; then
  JAVA_EXE="java"
else
  JAVA_EXE="$JAVA_HOME/bin/java"
fi

set -e

MAVEN_WRAPPER_JAR="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.jar"
MAVEN_WRAPPER_PROPERTIES="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.properties"

# Prepare the wrapper
mkdir -p "$MAVEN_PROJECTBASEDIR/.mvn/wrapper"

if [ -r "$MAVEN_WRAPPER_PROPERTIES" ]; then
  . "$MAVEN_WRAPPER_PROPERTIES"
fi

# Default values
MAVEN_DOWNLOAD_DIR="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/dist"

if [ ! -d "$MAVEN_DOWNLOAD_DIR" ] && [ ! -f "$MAVEN_WRAPPER_JAR" ]; then
  mkdir -p "$MAVEN_DOWNLOAD_DIR"
  echo "Downloading Maven Wrapper JAR..."
  curl -L -o "$MAVEN_WRAPPER_JAR" "$wrapperUrl"
fi

exec "$JAVA_EXE" \
  -Xmx64m -Xms64m \
  -classpath "$MAVEN_WRAPPER_JAR" \
  org.apache.maven.wrapper.MavenWrapperMain \
  "$@"

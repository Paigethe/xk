#!/bin/bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
exec ./mvnw spring-boot:run -q

#!/bin/bash

if compgen -G "secret-santa*.jar" > /dev/null; then
    java -jar secret-santa*.jar
else
    echo "No jar file found. Please run setup.sh to build the project first."
fi
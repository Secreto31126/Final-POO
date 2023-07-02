#!/bin/bash

rm -rf bin
mkdir bin

javac \
    -d bin \
    @modules.argfile \
    @files.argfile

java \
    -cp "bin/" \
    @modules.argfile \
    frontend.AppLauncher

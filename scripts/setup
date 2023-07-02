#!/bin/bash

rm -rf lib/javafx-sdk-20.0.1

file="openjfx-20.0.1_linux-x64_bin-sdk.tar.gz"

if [[ "$OSTYPE" == "linux-gnu"* ]]; then
    file="openjfx-20.0.1_linux-x64_bin-sdk.tar.gz"
elif [[ "$OSTYPE" == "darwin"* ]]; then
    file="openjfx-20.0.1_macos-aarch64_bin-sdk.tar.gz"
fi

tar -vxf "lib/$file" -C lib

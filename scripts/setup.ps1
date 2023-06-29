if (test-path "lib\javafx-sdk-20.0.1") {
    Remove-Item "lib\javafx-sdk-20.0.1" -Recurse -Force
}

Expand-Archive lib\openjfx-20.0.1_windows-x64_bin-sdk.zip -DestinationPath lib

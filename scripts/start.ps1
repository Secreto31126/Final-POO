if (test-path "bin") {
    Remove-Item bin -Recurse -Force
}

New-Item -Path . -Name bin -ItemType "directory"

javac `
    -d bin `
    `@modules.argfile `
    `@files.argfile

java `
    -cp "bin/" `
    `@modules.argfile `
    frontend.AppLauncher

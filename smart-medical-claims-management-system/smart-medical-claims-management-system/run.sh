#!/usr/bin/env bash
# Usage: ./run.sh          (interactive menu)
#        ./run.sh demo     (automated demo)
set -e
./build.sh
java -cp out com.smartclaims.Main "$@"

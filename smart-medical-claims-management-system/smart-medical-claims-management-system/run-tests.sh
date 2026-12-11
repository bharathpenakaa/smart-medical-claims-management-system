#!/usr/bin/env bash
set -e
./build.sh
java -cp out com.smartclaims.ClaimServiceTest

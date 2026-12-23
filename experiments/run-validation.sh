#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
work_dir=$(mktemp -d)
trap 'rm -rf "$work_dir"' EXIT
mkdir "$work_dir/baseline" "$work_dir/current" "$work_dir/client"
git archive v1.1 src | tar -xf - -C "$work_dir/baseline"
find "$work_dir/baseline/src" -name '*.java' -print0 |
    xargs -0 java -m jdk.compiler/com.sun.tools.javac.Main -d "$work_dir/baseline"
find src -name '*.java' -print0 |
    xargs -0 java -m jdk.compiler/com.sun.tools.javac.Main -d "$work_dir/current"

for version in baseline current; do
    echo "$version: published test suite"
    java -cp "$work_dir/$version" RunTestSuite | awk '
        /^Test no:/ {
            print
            total++
            if ($NF == "PASS") passed++
        }
        END {if (total != 15 || passed != 15) exit 1}
    '
done
java -m jdk.compiler/com.sun.tools.javac.Main -cp "$work_dir/baseline" \
    -d "$work_dir/client" experiments/LegacyClient.java
echo "Client compiled against v1.1, running on prototype"
java -cp "$work_dir/current:$work_dir/client" LegacyClient
java -m jdk.compiler/com.sun.tools.javac.Main -cp "$work_dir/current" \
    -d "$work_dir/client" experiments/RegistryChecks.java experiments/DiagnosticChecks.java \
    experiments/PublishedDiagnosticChecks.java experiments/LibraryLendingChecks.java
java -cp "$work_dir/current:$work_dir/client" RegistryChecks
java -cp "$work_dir/current:$work_dir/client" DiagnosticChecks
java -cp "$work_dir/current:$work_dir/client" PublishedDiagnosticChecks
java -cp "$work_dir/current:$work_dir/client" LibraryLendingChecks
python3 experiments/compare-fourth-type.py

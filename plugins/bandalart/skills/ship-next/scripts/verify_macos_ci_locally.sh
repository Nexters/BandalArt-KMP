#!/usr/bin/env bash
# android-ci.yml의 macOS 작업(Unit tests, iOS host app build)을 로컬 Mac에서 같은 명령으로 실행한다.
# 사용법: 검증할 commit을 checkout한 worktree 루트에서 실행한다. 원격 상태는 바꾸지 않는다.
set -euo pipefail

ROOT="$(git rev-parse --show-toplevel)"
cd "$ROOT"

if test -n "$(git status --porcelain)"; then
    echo "FAIL: 커밋하지 않은 변경이 있어 어떤 commit을 검증했는지 보장할 수 없다" >&2
    exit 1
fi

export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
SHA="$(git rev-parse HEAD)"
LOG_DIR="$(mktemp -d)"
DERIVED_DATA="$ROOT/build/ios-derived-data"
CREATED_KEYSTORE=false
cleanup() {
    if test "$CREATED_KEYSTORE" = true; then rm -f "$ROOT/keystore.properties"; fi
}
trap cleanup EXIT

# 설정 단계에서만 필요한 파일이다. 이 스크립트는 release 서명을 하지 않는다.
if ! test -f keystore.properties; then
    CREATED_KEYSTORE=true
    printf 'STORE_FILE=unused\nSTORE_PASSWORD=unused\nKEY_ALIAS=unused\nKEY_PASSWORD=unused\n' > keystore.properties
fi

step() {
    local name="$1"
    shift
    local started=$SECONDS
    if "$@" > "$LOG_DIR/$name.log" 2>&1; then
        echo "PASS $name ($((SECONDS - started))s)"
    else
        echo "FAIL $name ($((SECONDS - started))s) log=$LOG_DIR/$name.log" >&2
        tail -40 "$LOG_DIR/$name.log" >&2
        exit 1
    fi
}

release_validation() {
    set -e
    bundle check || bundle install
    for test_file in fastlane/test/*_test.rb; do bundle exec ruby "$test_file"; done
    python3 -m unittest scripts.tests.test_play_release_scripts
    python3 -m unittest scripts.tests.test_play_screenshot_upload
    xmllint --noout iosApp/iosApp.xcodeproj/xcshareddata/xcschemes/iosApp.xcscheme
}

ios_build() {
    xcodebuild \
        -project iosApp/iosApp.xcodeproj \
        -scheme iosApp \
        -configuration Debug \
        -sdk iphonesimulator \
        -destination "generic/platform=iOS Simulator" \
        -derivedDataPath "$DERIVED_DATA" \
        ARCHS=arm64 \
        ONLY_ACTIVE_ARCH=YES \
        CODE_SIGNING_ALLOWED=NO \
        build
}

ios_localizations() {
    local bundle="$DERIVED_DATA/Build/Products/Debug-iphonesimulator/iosApp.app"
    for locale in en ja ko; do test -f "$bundle/$locale.lproj/Localizable.strings"; done
}

echo "SHA=$SHA"
xcodebuild -version | tr '\n' ' '
echo
step release-validation bash -c "$(declare -f release_validation); release_validation"
step unit-tests ./gradlew allTests :androidApp:testDebugUnitTest --stacktrace
step ios-build ios_build
step ios-localizations ios_localizations
echo "RESULT: PASS $SHA"

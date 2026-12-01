# Testing on Android

Build a package's tests for Android and run them on a device or emulator

## Overview

Tests for Android are cross-compiled like the rest of the package. You copy the test runner and the libraries it loads to a device or emulator, then run it with `adb`.

## Build the tests

Set `SWIFT_SDK` to the name of the Swift SDK for Android as `swift sdk list` shows it, such as `swift-6.4.1-RELEASE_android`, and `TRIPLE` to the target triple of the device:

```shell
$ SWIFT_SDK=swift-6.4.1-RELEASE_android
$ TRIPLE=aarch64-unknown-linux-android28
$ swift build --build-tests --swift-sdk "$SWIFT_SDK" --triple "$TRIPLE"
```

Each test target builds into its own `<Target>-test-runner` executable.

## Copy the tests to the device

The test runner needs the libraries built for the package, the Swift runtime from the Swift SDK, and `libc++_shared.so` from the Android NDK that `ANDROID_NDK_HOME` points to. Copy them into one folder and push it to the device:

```shell
$ BIN="$(swift build --show-bin-path --swift-sdk "$SWIFT_SDK" --triple "$TRIPLE")"
$ RESOURCES="$(swift sdk configure --show-configuration "$SWIFT_SDK" "$TRIPLE" \
    | sed -n 's/^swiftResourcesPath: //p')"
$ mkdir -p android-tests
$ cp "$BIN"/*-test-runner "$BIN"/*.so android-tests/
$ cp "$RESOURCES"/android/*.so android-tests/
$ cp "$ANDROID_NDK_HOME"/toolchains/llvm/prebuilt/*/sysroot/usr/lib/aarch64-linux-android/libc++_shared.so android-tests/
$ adb push android-tests /data/local/tmp/android-tests
```

For other architectures, take `libc++_shared.so` from the matching folder in `sysroot/usr/lib`, such as `x86_64-linux-android`.

## Run the tests

Run the test runner of each test target with `adb shell`:

```shell
$ adb shell "cd /data/local/tmp/android-tests && ./HelloWorldTests-test-runner --testing-library swift-testing"
✔ Test example() passed after 0.001 seconds.
✔ Test run with 1 test in 0 suites passed after 0.005 seconds.
```

Options of Swift Testing go after the runner's name. To run only some tests, pass part of their names with `--filter`, such as `--filter example`.

Before Android 13 (API level 33), Swift Testing can't capture backtraces of failed tests. To start an emulator for tests, see [Running tests for Android](https://github.com/swiftlang/swift-testing/blob/main/Documentation/Android.md) in the Swift Testing repository.

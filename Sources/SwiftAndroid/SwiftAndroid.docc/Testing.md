# Testing on Android

Build a package's tests for Android and run them on a device or emulator

## Overview

Tests for Android are cross-compiled like the rest of the package. You copy the test runner and the libraries it loads to a device or emulator, then run it with `adb`.

## Build the tests

Set `SWIFT_SDK` to the name of the Swift SDK for Android as `swift sdk list` shows it, such as `swift-6.4.1-RELEASE_android`, and `TRIPLE` to the target triple of the device:

```shell
$ SWIFT_SDK=swift-6.4.1-RELEASE_android
$ TRIPLE=aarch64-unknown-linux-android23
$ swift build --build-tests --swift-sdk "$SWIFT_SDK" --triple "$TRIPLE"
```

For an x86-64 emulator or device, use `x86_64-unknown-linux-android23`. Each test target builds into its own `<Target>-test-runner` executable.

## Start an emulator

To run the tests on an emulator, install the [Android SDK command-line tools](https://developer.android.com/studio#command-line-tools-only), which need JDK 17 or later, and set `ANDROID_HOME` to the Android SDK. Then install the emulator, `adb` and a system image with `sdkmanager`, and create and start an emulator. The emulator runs at full speed only when its architecture matches your machine: use `arm64-v8a` on Apple silicon and `x86_64` on an x86-64 machine. Earlier system images work too, but failing tests are easier to debug on API level 33 or later, where Swift Testing can capture backtraces.

```shell
$ ABI=arm64-v8a
$ export PATH="$PATH:$ANDROID_HOME/emulator:$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin"
$ sdkmanager --install "emulator" "platform-tools" "system-images;android-33;default;$ABI"
$ echo no | avdmanager create avd -n swift-tests -k "system-images;android-33;default;$ABI"
$ emulator -avd swift-tests -no-window -no-snapshot -no-audio &
$ adb wait-for-device shell 'while [ "$(getprop sys.boot_completed)" != 1 ]; do sleep 1; done'
```

The emulator needs hardware virtualization. To use a device instead, [turn on USB debugging](https://developer.android.com/studio/debug/dev-options) on it and connect it. If more than one emulator or device is connected, set `ANDROID_SERIAL` to the one to use, as `adb devices` lists it.

## Copy the tests to the device

The test runner needs the libraries built for the package, the Swift runtime from the Swift SDK, and `libc++_shared.so` from the Android NDK that `ANDROID_NDK_HOME` points to. Copy them into one folder and push it to the device:

```shell
$ BIN="$(swift build --show-bin-path --swift-sdk "$SWIFT_SDK" --triple "$TRIPLE")"
$ RESOURCES="$(swift sdk configure --show-configuration "$SWIFT_SDK" "$TRIPLE" \
    | sed -n 's/^swiftResourcesPath: //p')"
$ mkdir android-tests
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

For XCTest tests, pass `--testing-library xctest` instead:

```shell
$ adb shell "cd /data/local/tmp/android-tests && ./HelloWorldTests-test-runner --testing-library xctest"
Test Case 'HelloWorldXCTests.testExample' passed (0.002 seconds)
	 Executed 1 test, with 0 failures (0 unexpected) in 0.002 (0.002) seconds
```

If a test target has both kinds of tests, run its runner once with each option.

Options of Swift Testing go after the runner's name. To run only some tests, pass part of their names with `--filter`, such as `--filter example`. These options work only for Swift Testing, not XCTest. To run one XCTest test, pass its name instead, such as `HelloWorldTests.HelloWorldXCTests/testExample`.

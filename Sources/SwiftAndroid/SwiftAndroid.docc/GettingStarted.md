# Getting Started

Install the Swift toolchain, Android NDK, and Swift SDK for Android

## Overview

Development requires three components:

1. **Swift Toolchain** -- install with [swiftly](https://github.com/swiftlang/swiftly): `swiftly install latest`
2. **Android NDK** -- download from [developer.android.com](https://developer.android.com/ndk/downloads) (LTS r30 recommended); set `ANDROID_NDK_HOME` to its folder
3. **Swift SDK for Android** -- install with `swift sdk install` (see [swift.org](https://www.swift.org/documentation/articles/swift-sdk-for-android-getting-started.html))

## Hello World

```shell
$ swift package init --type executable
$ swift build --swift-sdk aarch64-unknown-linux-android23 --static-swift-stdlib
$ adb push .build/debug/HelloWorld /data/local/tmp/
$ adb push "$ANDROID_NDK_HOME"/toolchains/llvm/prebuilt/*/sysroot/usr/lib/aarch64-linux-android/libc++_shared.so /data/local/tmp/
$ adb shell "cd /data/local/tmp && LD_LIBRARY_PATH=. ./HelloWorld"
Hello, world!
```

## Target triples

| Architecture | Triple |
|---|---|
| ARM64 | `aarch64-unknown-linux-android23` |
| ARM32 | `armv7-unknown-linux-android23` |
| x86_64 | `x86_64-unknown-linux-android23` |

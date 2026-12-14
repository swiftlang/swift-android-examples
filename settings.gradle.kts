//===----------------------------------------------------------------------===//
//
// This source file is part of the Swift.org open source project
//
// Copyright (c) 2026 Apple Inc. and the Swift.org project authors
// Licensed under Apache License v2.0
//
// See LICENSE.txt for license information
// See CONTRIBUTORS.txt for the list of Swift.org project authors
//
// SPDX-License-Identifier: Apache-2.0
//
//===----------------------------------------------------------------------===//

pluginManagement {
    repositories {
        mavenLocal()
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        exclusiveContent {
            forRepository {
                maven("https://central.sonatype.com/repository/maven-snapshots/") {
                    mavenContent { snapshotsOnly() }
                }
            }
            filter { includeVersion("org.swift.swiftjava", "swiftkit-core", "0.7.1-SNAPSHOT") }
        }
        mavenLocal()
        google()
        mavenCentral()
    }
}

rootProject.name = "Swift Android Examples"

// swift-java examples
include(":hello-swift-java-hashing-lib")
project(":hello-swift-java-hashing-lib").projectDir = file("hello-swift-java/hashing-lib")
include(":hello-swift-java-hashing-app")
project(":hello-swift-java-hashing-app").projectDir = file("hello-swift-java/hashing-app")

include(":swift-java-weather-app-weather-lib")
project(":swift-java-weather-app-weather-lib").projectDir = file("swift-java-weather-app/weather-lib")
include(":swift-java-weather-app-weather-app")
project(":swift-java-weather-app-weather-app").projectDir = file("swift-java-weather-app/weather-app")

// raw-jni examples
include(":hello-swift-raw-jni")
include(":hello-swift-raw-jni-callback")
include(":hello-swift-raw-jni-library")

// native-only examples
include(":native-activity")

// cpp-swift example
include(":hello-cpp-swift:swift-lib")
include(":hello-cpp-swift:app")

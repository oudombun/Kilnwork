# Copyright 2026 Bun Monyoudom
# https://github.com/oudombun
# SPDX-License-Identifier: Apache-2.0

-keep class com.google.crypto.tink.** { *; }
-dontwarn com.google.errorprone.annotations.**

-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.oudombun.focusflow.**$$serializer { *; }
-keepclassmembers class com.oudombun.focusflow.** { *** Companion; }
-keepclasseswithmembers class com.oudombun.focusflow.** { kotlinx.serialization.KSerializer serializer(...); }

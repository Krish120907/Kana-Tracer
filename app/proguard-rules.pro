# Kotlin serialization / reflection
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-keep class kotlin.Metadata { *; }

# org.json is used at runtime for asset parsing
-keep class org.json.** { *; }

# Android TTS
-keep class android.speech.tts.** { *; }

# Jetpack Navigation safe args (none used but keep the generated classes)
-keep class androidx.navigation.** { *; }

# Compose compiler output must not be stripped
-keep class androidx.compose.runtime.** { *; }

# Keep all data classes used as JSON models (marked with data class)
-keep class com.example.n5study.data.** { *; }
-keep class com.example.n5study.quiz.** { *; }
-keep class com.example.n5study.drawing.** { *; }
-keep class com.example.n5study.audio.** { *; }

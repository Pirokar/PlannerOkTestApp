import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  id("com.android.application")
  id("org.jetbrains.kotlin.android")
  id("org.jetbrains.kotlin.plugin.serialization")
  id("org.jetbrains.kotlin.kapt")
  id("com.google.dagger.hilt.android")
  id("org.jetbrains.kotlin.plugin.compose")
}

android {
  namespace = "com.example.planneroktest"
  compileSdk = 36

  defaultConfig {
    applicationId = "com.example.planneroktest"
    minSdk = 24
    targetSdk = 36
    versionCode = 1
    versionName = "1.0"

    vectorDrawables {
      useSupportLibrary = true
    }
  }

  buildTypes {
  debug {
    buildConfigField("Boolean", "USE_MOCKS", "true")
    buildConfigField("Long", "MOCK_DELAY_MS", "250L")
  }

  release {
    isMinifyEnabled = false
    proguardFiles(
      getDefaultProguardFile("proguard-android-optimize.txt"),
      "proguard-rules.pro"
    )
    buildConfigField("Boolean", "USE_MOCKS", "false")
    buildConfigField("Long", "MOCK_DELAY_MS", "0L")
  }
}

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    isCoreLibraryDesugaringEnabled = true
  }

  buildFeatures {
    buildConfig = true
    compose = true
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }
}

kotlin {
    jvmToolchain(17)

    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        freeCompilerArgs.add("-Xannotation-default-target=param-property")
    }
}

dependencies {
  val composeBom = platform("androidx.compose:compose-bom:2024.05.00")
  implementation(composeBom)
  androidTestImplementation(composeBom)

  implementation("androidx.core:core-ktx:1.17.0")
  implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
  implementation("androidx.activity:activity-compose:1.12.2")

  implementation("androidx.compose.ui:ui")
  implementation("androidx.compose.ui:ui-tooling-preview")
  implementation("androidx.compose.material3:material3:1.4.0")
  implementation("androidx.compose.material:material-icons-extended")
  implementation("androidx.navigation:navigation-compose:2.9.6")

  debugImplementation("androidx.compose.ui:ui-tooling")
  debugImplementation("androidx.compose.ui:ui-test-manifest")

  // DataStore
  implementation("androidx.datastore:datastore-preferences:1.2.0")

  // Coroutines
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")

  // Serialization
  implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")

  // Retrofit + OkHttp
  implementation("com.squareup.retrofit2:retrofit:2.11.0")
  implementation("com.jakewharton.retrofit:retrofit2-kotlinx-serialization-converter:1.0.0")
  implementation("com.squareup.okhttp3:okhttp:4.12.0")
  implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

  // java.time backport for API < 26 (required due to minSdk=24)
  coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")

  // DI
  implementation("com.google.dagger:hilt-android:2.57.2")
  kapt("com.google.dagger:hilt-compiler:2.57.2")
  implementation("androidx.hilt:hilt-navigation-compose:1.3.0")

  // Images
  implementation("io.coil-kt:coil-compose:2.7.0")

  // Country code picker
  implementation("com.hbb20:ccp:2.7.3")

  // Material views
  implementation("com.google.android.material:material:1.13.0")
}

kapt {
  correctErrorTypes = true
}

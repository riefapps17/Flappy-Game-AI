android {
  namespace = "com.example.main"
  compileSdk = 37

  defaultConfig {
    applicationId = "com.example.main"
    minSdk = 24
    targetSdk = 37
    versionCode = 1
    versionName = "1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  signingConfigs { /* ... (sama seperti sebelumnya) ... */ }

  buildTypes { /* ... (sama seperti sebelumnya) ... */ }
  compileOptions { /* ... (sama seperti sebelumnya) ... */ }
  buildFeatures { /* ... (sama seperti sebelumnya) ... */ }
  testOptions { /* ... (sama seperti sebelumnya) ... */ }
  dependenciesInfo { /* ... (sama seperti sebelumnya) ... */ }
  // sisa konfigurasi tetap sama...
}
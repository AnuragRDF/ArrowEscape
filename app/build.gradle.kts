plugins { id("com.android.application"); kotlin("android"); kotlin("plugin.compose"); kotlin("kapt") }
val signingInputs = listOf("ANDROID_KEYSTORE_PATH", "ANDROID_KEYSTORE_PASSWORD", "ANDROID_KEY_ALIAS", "ANDROID_KEY_PASSWORD").associateWith { providers.environmentVariable(it).orNull }
val signedRelease = signingInputs.values.all { !it.isNullOrBlank() }
val requireSignedRelease = providers.gradleProperty("requireSignedRelease").orNull == "true"
val adKeys = listOf("ADMOB_APP_ID", "INTERSTITIAL_ID", "REWARDED_ID")
if (requireSignedRelease) {
    require(signedRelease) { "Missing release signing environment variables" }
    require(file(signingInputs.getValue("ANDROID_KEYSTORE_PATH")!!).isFile) { "Release keystore not found" }
    val ids = adKeys.associateWith { providers.gradleProperty(it).orNull.orEmpty() }
    require(ids.getValue("ADMOB_APP_ID").matches(Regex("ca-app-pub-[0-9]{16}~[0-9]{10}"))) { "Invalid AdMob app ID" }
    require(listOf("INTERSTITIAL_ID", "REWARDED_ID").all { ids.getValue(it).matches(Regex("ca-app-pub-[0-9]{16}/[0-9]{10}")) }) { "Invalid AdMob ad unit ID" }
    require(ids.values.none { it.contains("3940256099942544") }) { "Demo IDs not allowed in commercial release" }
    require(ids.getValue("INTERSTITIAL_ID") != ids.getValue("REWARDED_ID")) { "Ad units must be distinct" }
    require(ids.values.map { it.substringBefore('~').substringBefore('/') }.distinct().size == 1) { "AdMob publisher IDs must match" }
}
android {
    buildToolsVersion = "35.0.0"
    signingConfigs {
        if (signedRelease) create("upload") {
            storeFile = file(signingInputs.getValue("ANDROID_KEYSTORE_PATH")!!)
            storePassword = signingInputs.getValue("ANDROID_KEYSTORE_PASSWORD")
            keyAlias = signingInputs.getValue("ANDROID_KEY_ALIAS")
            keyPassword = signingInputs.getValue("ANDROID_KEY_PASSWORD")
        }
    }
    namespace = "com.arrowescape.tapsolve"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.arrowescape.tapsolve"
        minSdk = 26
        targetSdk = 36
        versionCode = providers.gradleProperty("releaseVersionCode").orElse("3").get().toInt()
        versionName = providers.gradleProperty("releaseVersionName").orElse("1.2.0").get()
        manifestPlaceholders["admobAppId"] = providers.gradleProperty("ADMOB_APP_ID").orElse("ca-app-pub-3940256099942544~3347511713").get()
        buildConfigField("String", "INTERSTITIAL_ID", "\"${providers.gradleProperty("INTERSTITIAL_ID").orElse("ca-app-pub-3940256099942544/1033173712").get()}\"")
        buildConfigField("String", "REWARDED_ID", "\"${providers.gradleProperty("REWARDED_ID").orElse("ca-app-pub-3940256099942544/5224354917").get()}\"")
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    buildTypes { debug {
        manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
        buildConfigField("String", "INTERSTITIAL_ID", "\"ca-app-pub-3940256099942544/1033173712\"")
        buildConfigField("String", "REWARDED_ID", "\"ca-app-pub-3940256099942544/5224354917\"")
    }; release { if (signedRelease) signingConfig = signingConfigs.getByName("upload"); isMinifyEnabled = true; proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro") 
    ndk {
    debugSymbolLevel = "SYMBOL_TABLE"
        }
            } }
}
kotlin { jvmToolchain(17) }
dependencies {
    implementation(project(":game-engine"))
    implementation(platform("androidx.compose:compose-bom:2025.10.01"))
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.4")
    implementation("androidx.activity:activity-ktx:1.11.0")
    implementation("androidx.room:room-runtime:2.7.2")
    implementation("androidx.room:room-ktx:2.7.2")
    kapt("androidx.room:room-compiler:2.7.2")
    implementation("com.google.android.gms:play-services-ads:24.7.0")
    implementation("com.google.android.ump:user-messaging-platform:3.2.0")
    implementation("com.android.billingclient:billing-ktx:8.0.0")
}

import java.util.Properties

plugins {
    kotlin("kapt")
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.android)
    id("com.google.gms.google-services")
    alias(libs.plugins.firebase.crashlytics)
}

val properties = Properties()
properties.load(project.rootProject.file("local.properties").inputStream())

android {
    namespace = "com.lucky_lotto.mvi_test"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.lucky_lotto.mvi_test"
        minSdk = 24
        targetSdk = 36
        versionCode = 14
        versionName = "2.1.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        val nativeAppKey = properties.getProperty("AD_APPLICATION_ID") ?: ""
        manifestPlaceholders["AD_APPLICATION_ID"] = nativeAppKey
        // 1등 지도(구글 지도) 키. 없으면 지도 칸만 비어 보인다(0015)
        manifestPlaceholders["MAPS_API_KEY"] = properties.getProperty("MAPS_API_KEY") ?: ""

        buildConfigField("String", "DEVELOPER_EMAIL", properties.getProperty("DEVELOPER_EMAIL"))
    }

    // GitHub 에서 배포할 때만 쓰는 서명(0044). 값은 GitHub 시크릿에서 오고 이 파일에는 적지 않는다
    val uploadKeyPath: String? = System.getenv("KEYSTORE_PATH")
    signingConfigs {
        if (uploadKeyPath != null) create("upload") {
            storeFile = file(uploadKeyPath)
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = System.getenv("KEY_ALIAS")
            keyPassword = System.getenv("KEY_PASSWORD")
        }
    }

    //
    lint {
        // androidx.lifecycle.lint.NonNullableMutableLiveDataDetector 버전 차이 이슈로 우회 처리
        disable += "NullSafeMutableLiveData"
    }

    buildTypes {
        release {
            buildConfigField("String", "AD_BOTTOM_BANNER_ID", properties.getProperty("AD_BOTTOM_BANNER_ID"))
            buildConfigField("String", "AD_DIALOG_BANNER_ID", properties.getProperty("AD_DIALOG_BANNER_ID"))
            buildConfigField("String", "AD_FULL_PAGE_ID", properties.getProperty("AD_FULL_PAGE_ID"))
            buildConfigField("String", "AD_FULL_OPENING_ID", properties.getProperty("AD_FULL_OPENING_ID"))

            // 크래시 수집은 운영 빌드에서만(operations.md 3절)
            manifestPlaceholders["CRASHLYTICS_ENABLED"] = "true"
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName(if (uploadKeyPath != null) "upload" else "debug")
        }
        debug {
            applicationIdSuffix = "dev"
            manifestPlaceholders["CRASHLYTICS_ENABLED"] = "false"

            buildConfigField("String", "AD_BOTTOM_BANNER_ID", properties.getProperty("AD_TEST_BANNER_ID"))
            buildConfigField("String", "AD_DIALOG_BANNER_ID", properties.getProperty("AD_TEST_BANNER_ID"))
            buildConfigField("String", "AD_FULL_PAGE_ID", properties.getProperty("AD_TEST_FULL_PAGE_ID"))
            buildConfigField("String", "AD_FULL_OPENING_ID", properties.getProperty("AD_TEST_FULL_OPENING_ID"))
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(projects.domain)
    implementation(projects.data)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.foundation)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    /* hilt */
    implementation(libs.hilt)
    kapt (libs.dagger.hilt.compiler)
    kapt (libs.androidx.hilt.compiler)

    // Hilt + Compose hiltViewModel()
    implementation(libs.androidx.hilt.navigation.compose)

    // ViewModel + Compose (기본 Compose 상태 관리용)
//    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")

    // Compose Navigation
    implementation(libs.androidx.navigation.compose)

    // Log
    implementation(libs.timber)

    // Material
    implementation(libs.androidx.material)

    // Ad
//    implementation("com.google.android.gms:play-services-ads:24.4.0")

    // Flow Row
    implementation(libs.accompanist.flowlayout) // 최신 버전 확인 필요

    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.camera.mlkit)

    // ML Kit Barcode Scanning
    implementation(libs.barcode.scanning)

    implementation(libs.accompanist.permissions)

    // 애드몹 광고
    implementation(libs.play.services.ads)
    implementation(libs.play.services.ads.api)

    // Google Play Billing
    implementation(libs.billing)

    // Google Play 평가 창(0038)
    implementation(libs.play.review)

    implementation(platform("com.google.firebase:firebase-bom:34.0.0"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-crashlytics")

    // 1등 지도
    implementation(libs.maps.compose)
    implementation(libs.maps.compose.utils)
    implementation(libs.play.services.maps)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.gkflashmaster"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.gkflashmaster"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    buildFeatures{
        dataBinding = true
        viewBinding = true
    }
}

dependencies {

    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")


    //for splash screen
    implementation ("androidx.core:core-splashscreen:1.0.1")
    // ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel:$2.9.1")
    // LiveData
    implementation("androidx.lifecycle:lifecycle-livedata:$2.9.1")


    val room_version = "2.7.2"

    implementation("androidx.room:room-runtime:$room_version")
    annotationProcessor("androidx.room:room-compiler:$room_version")

    implementation ("com.google.code.gson:gson:2.10.1") // GSON লাইব্রেরি


    val lifecycle_version = "2.9.1"
    // ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel:$lifecycle_version")
    // LiveData
    implementation("androidx.lifecycle:lifecycle-livedata:$lifecycle_version")


    val core_version = "1.10.0"

    // Java language implementation
    implementation("androidx.core:core:$core_version")


    val nav_version = "2.9.2"

    // Views/Fragments integration
    implementation("androidx.navigation:navigation-fragment:$nav_version")
    implementation("androidx.navigation:navigation-ui:$nav_version")


    //Pie chart
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

}
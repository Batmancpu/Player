plugins { id("com.android.library") }
android {
    namespace = "io.github.batmancpu.mangoglass"
    compileSdk = 37
    defaultConfig { minSdk = 23 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    sourceSets["main"].java.srcDir(rootProject.file("vendor/mango-glass/glass/src/main/java"))
}

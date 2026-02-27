import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import java.io.File
import java.time.LocalDate
import java.util.Properties

class AndroidAppConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            val versionProps = Properties().apply {
                val file = rootProject.file("version.properties")
                if (file.exists()) {
                    file.inputStream().use { load(it) }
                }
            }

            val patch = versionProps.getProperty("VERSION_PATCH", "0").toInt()
            val today = LocalDate.now()
            val year = today.year
            val month = today.monthValue

            val calVersionName = "$year.$month.$patch"
            // versionCode: YYYYMMPP (e.g. 20260201 for 2026.2.1)
            val calVersionCode = year * 10000 + month * 100 + patch

            extensions.configure<ApplicationExtension> {
                compileOptions {
                    sourceCompatibility = org.gradle.api.JavaVersion.VERSION_1_8
                    targetCompatibility = org.gradle.api.JavaVersion.VERSION_1_8
                }

                defaultConfig {
                    versionCode = calVersionCode
                    versionName = calVersionName
                }
            }

            tasks.register("printVersion") {
                group = "versioning"
                description = "Prints the CalVer version"
                doLast {
                    println("VERSION_NAME=$calVersionName")
                    println("VERSION_CODE=$calVersionCode")
                }
            }
        }
    }
}

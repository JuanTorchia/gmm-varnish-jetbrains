import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import org.jetbrains.intellij.platform.gradle.TestFrameworkType
import org.jetbrains.intellij.platform.gradle.tasks.PrepareSandboxTask
import java.net.URI
import java.security.MessageDigest
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

// Security alignment of build-only dependencies; plugin runtime libraries are unchanged.
buildscript {
    dependencies {
        classpath(platform("com.fasterxml.jackson:jackson-bom:2.23.0"))
        classpath("org.jsoup:jsoup:1.24.1")
    }
}

plugins {
    id("java")
    id("org.jetbrains.intellij.platform") version "2.20.1"
    id("org.jetbrains.kotlin.jvm") version "2.4.20"
}

group = "net.gmmhub"
version = project.findProperty("pluginVersion")?.toString() ?: "0.4.3"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        intellijIdea("2026.1.4")
        bundledPlugin("org.jetbrains.plugins.textmate")
        testFramework(TestFrameworkType.Platform)
        pluginVerifier()
    }

    testImplementation("junit:junit:4.13.2")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

// The language server and grammar come from a released gmm-varnish-vscode VSIX (Open VSX),
// pinned by version and SHA-256 in gradle.properties. See README "Bundled language server" to bump it.
val vclServerVersion = providers.gradleProperty("vclServerVersion").get()
val vclServerSourceCommit = providers.gradleProperty("vclServerSourceCommit").get()
val vclServerSha256 = providers.gradleProperty("vclServerSha256").get()
val localVclServerVsix = providers.gradleProperty("vclServerVsix")
val vclServerVsix = layout.buildDirectory.file("vcl-server/gmm-varnish-vscode-$vclServerVersion.vsix")
val vclServerDir = layout.buildDirectory.dir("vcl-server/extension")

val downloadLanguageServer = tasks.register("downloadLanguageServer") {
    group = "build"
    description = "Downloads the pinned gmm-varnish-vscode VSIX and checks its SHA-256."
    val version = vclServerVersion
    val expectedSha256 = vclServerSha256
    val vsix = vclServerVsix
    inputs.property("version", version)
    inputs.property("sourceCommit", vclServerSourceCommit)
    inputs.property("sha256", expectedSha256)
    inputs.property("localVsix", localVclServerVsix.orNull ?: "")
    outputs.file(vsix)

    doLast {
        val target = vsix.get().asFile
        target.parentFile.mkdirs()
        val localPath = localVclServerVsix.orNull
        val source = if (localPath != null) {
            file(localPath).inputStream()
        } else {
            val url = "https://open-vsx.org/api/gmm/gmm-varnish-vscode/$version/file/gmm.gmm-varnish-vscode-$version.vsix"
            URI(url).toURL().openStream()
        }
        source.use { input -> target.outputStream().use { input.copyTo(it) } }
        val actual = MessageDigest.getInstance("SHA-256").digest(target.readBytes()).joinToString("") { "%02x".format(it) }
        if (actual != expectedSha256) {
            target.delete()
            throw GradleException("Language-server VSIX SHA-256 mismatch: expected $expectedSha256, got $actual")
        }
    }
}

val extractLanguageServer = tasks.register<Sync>("extractLanguageServer") {
    group = "build"
    description = "Extracts server.js, the TextMate grammar and the language configuration from the pinned VSIX."
    from(zipTree(downloadLanguageServer.map { vclServerVsix.get() })) {
        include(
            "extension/server/out/server.js",
            "extension/syntaxes/vcl.tmLanguage.json",
            "extension/language-configuration.json",
        )
        eachFile { path = path.removePrefix("extension/") }
        includeEmptyDirs = false
    }
    into(vclServerDir)
}

tasks {
    withType<JavaCompile>().configureEach {
        sourceCompatibility = "21"
        targetCompatibility = "21"
    }

    withType<KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
            apiVersion.set(KotlinVersion.KOTLIN_2_3)
            languageVersion.set(KotlinVersion.KOTLIN_2_3)
        }
    }

    withType<PrepareSandboxTask>().configureEach {
        dependsOn(extractLanguageServer)
        val pluginDir = intellijPlatform.projectName.get()
        from(vclServerDir.map { it.file("server/out/server.js") }) {
            into("$pluginDir/language-server")
        }
        from(vclServerDir.map { it.file("syntaxes/vcl.tmLanguage.json") }) {
            into("$pluginDir/textmate/vcl/syntaxes")
        }
        from(vclServerDir.map { it.file("language-configuration.json") }) {
            into("$pluginDir/textmate/vcl")
        }
        from(layout.projectDirectory.file("src/main/textmate/package.json")) {
            into("$pluginDir/textmate/vcl")
        }
    }

    runIde {
        argumentProviders += CommandLineArgumentProvider {
            listOf(layout.projectDirectory.dir("demo").asFile.absolutePath)
        }
        jvmArgumentProviders += CommandLineArgumentProvider {
            listOf(
                "-Didea.trust.all.projects=true",
                "-Djb.consents.confirmation.enabled=false",
                "-Djb.privacy.policy.text=<!--999.999-->",
                "-Dide.show.tips.on.startup.default.value=false",
            )
        }
    }
}

intellijPlatform {
    buildSearchableOptions = false

    pluginConfiguration {
        ideaVersion {
            sinceBuild = "261.26222"
            untilBuild = provider { null }
        }
    }

    pluginVerification {
        ides {
            // -PverifierLocalIdes=/path/a,/path/b reuses already extracted IDEs (saves several GB per IDE).
            val localIdes = providers.gradleProperty("verifierLocalIdes").orNull
            if (localIdes != null) {
                localIdes.split(",").forEach { local(file(it.trim())) }
            } else {
                create(IntelliJPlatformType.IntellijIdea, "2026.1.4")
                create(IntelliJPlatformType.IntellijIdea, "263.8311.190")
                create(IntelliJPlatformType.PyCharm, "263.8311.194")
            }
        }
    }

    signing {
        certificateChain = System.getenv("CERTIFICATE_CHAIN")
        privateKey = System.getenv("PRIVATE_KEY")
        password = System.getenv("PRIVATE_KEY_PASSWORD")
    }

    publishing {
        token = System.getenv("PUBLISH_TOKEN")
    }
}

intellijPlatformTesting.runIde.register("runPyCharm") {
    type = IntelliJPlatformType.PyCharm
    version = "2026.1.4"
    task {
        argumentProviders += CommandLineArgumentProvider {
            listOf(layout.projectDirectory.dir("demo").asFile.absolutePath)
        }
        jvmArgumentProviders += CommandLineArgumentProvider {
            listOf(
                "-Didea.trust.all.projects=true",
                "-Djb.consents.confirmation.enabled=false",
                "-Djb.privacy.policy.text=<!--999.999-->",
            )
        }
    }
}

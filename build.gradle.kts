plugins {
    java
    alias(libs.plugins.shadow)
    alias(libs.plugins.run.paper)
}

group = "net.bxx2004"
version = providers.gradleProperty("version").get()

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io")
    // PlaceholderAPI 只在 ExtendedClip 仓库发布
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
}

dependencies {
    compileOnly(libs.paper.api)
    compileOnly(libs.slimefun4)
    compileOnly(libs.guizhan.lib.plugin)
    // 解决 cannot access NullMarked（Paper API 的注解依赖）
    compileOnly(libs.jspecify)
    compileOnly(libs.byte.buddy)

    // 原 pom 中为 compile scope，会被 shade 进产物
    implementation(libs.placeholderapi)
    implementation(libs.adventure.text.minimessage)
}

tasks.withType<JavaExec>().configureEach {
    systemProperty("file.encoding", "UTF-8")
    systemProperty("sun.stdout.encoding", "UTF-8")
    systemProperty("sun.stderr.encoding", "UTF-8")
}

tasks {
    compileJava {
        options.release = 21
        options.encoding = "UTF-8"
    }

    processResources {
        filesMatching("plugin.yml") {
            expand("version" to project.version.toString())
        }
    }

    shadowJar {
        archiveBaseName.set("FutureTech")
        archiveVersion.set(project.version.toString())
        archiveClassifier.set("")

        minimize()
        // 依赖 jar（PlaceholderAPI）自带 plugin.yml，不能覆盖本插件自己的 plugin.yml
        exclude {
            it.relativePath.pathString == "plugin.yml" &&
                !it.file.absolutePath.startsWith(layout.buildDirectory.get().asFile.absolutePath)
        }
        exclude("META-INF/*")
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        mergeServiceFiles()
    }

    build {
        dependsOn(shadowJar)
    }

    runServer {
        dependsOn(shadowJar)
        runDirectory.set(file(providers.gradleProperty("server.run.dir").orElse("run")))

        doFirst {
            val runDir = runDirectory.get().asFile
            runDir.resolve("eula.txt").writeText("eula=true")
            val plugins = runDir.resolve("plugins")
            plugins.mkdirs()
            copy {
                from(projectDir.resolve("build/libs")) {
                    include("${name}-${version}.jar")
                }
                into(plugins)
            }
        }

        minecraftVersion("1.21.11")
    }
}

defaultTasks("clean", "build")

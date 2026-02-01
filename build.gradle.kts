plugins {
    id("java")
}

group = "nintaco"
version = "2026.01.01"

repositories {
    maven { setUrl("https://maven.aliyun.com/repository/public") }
    mavenCentral()
}

dependencies {
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.named("build") {
    dependsOn("createJre", "createStartScript")
}

tasks.jar {
    manifest {
        attributes(
            "Manifest-Version" to "1.0",
            "Main-Class" to "${project.group}.Main"
        )
    }
}

tasks.register<Exec>("createJre") {
    val javaHome = System.getProperty("java.home")
    val outputJreDir = file(layout.buildDirectory.dir("libs/jre/"))
    if (outputJreDir.exists()) {
        outputJreDir.deleteRecursively()
    }

    val requiredModules = listOf(
        "java.base",
        "java.desktop",
    )

    commandLine(
        "${javaHome}/bin/jlink",
        "--module-path", "${javaHome}/jmods",
        "--add-modules", requiredModules.joinToString(","),
        "--output", outputJreDir.absolutePath,
        "--compress", "zip-9",
        "--strip-debug",
        "--no-header-files",
        "--no-man-pages",
    )
}

tasks.register("createStartScript") {
    dependsOn("createJre")
    doLast {
        val scriptName = when {
            System.getProperty("os.name").contains("Windows") -> "start-app.bat"
            System.getProperty("os.name").contains("Mac") -> "start-app.command"
            else -> "start-app.sh"
        }

        val jarName = "${project.name}-${project.version}.jar"
        val scriptContent = when (scriptName) {
            "start-app.bat" -> """
                @echo off
                ".\jre\bin\java.exe" -jar "$jarName"
            """.trimIndent()

            else -> """
                #!/bin/bash
                "./jre/bin/java" -jar "./$jarName"
            """.trimIndent()
        }

        val scriptFile = file(layout.buildDirectory.dir("libs/$scriptName"))

        scriptFile.writeText(scriptContent)

        if (scriptName.endsWith(".sh") || scriptName.endsWith(".command")) {
            scriptFile.setExecutable(true)
        }
    }
}
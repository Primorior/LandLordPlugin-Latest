plugins {
    id("com.gradleup.shadow") version "8.3.9"
    id("biz.princeps.library-conventions")
}

dependencies {
    implementation(project(":LandLord-core"))
    compileOnly("io.papermc.paper:paper-api:26.3.build.273-stable")
    compileOnly("com.sk89q.worldedit:worldedit-bukkit:7.2.20")
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.9")
    compileOnly("io.papermc:paperlib:1.0.8")

    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.mockito:mockito-core:5.20.0")
    // paper-api is compileOnly, the mobs tests mock parts of it, so it needs to be on the test classpath too
    testImplementation("io.papermc.paper:paper-api:26.3.build.273-stable")
}

description = "LandLord-latest"

val shadebade = project.group as String + ".landlord."

tasks {
    processResources {
        from(sourceSets.main.get().resources.srcDirs) {
            filesMatching("plugin.yml") {
                expand(
                    "version" to project.version.toString()
                )
            }
            duplicatesStrategy = DuplicatesStrategy.INCLUDE
        }
    }

    shadowJar {
        relocate("com.zaxxer", shadebade + "hikari")
        relocate("org.slf4j.slf4j-api", shadebade + "slf4j-api")
        relocate("io.github", shadebade + "nbteditor")
        relocate("io.papermc.lib", shadebade + "paperlib")
        relocate("net.kyori", shadebade + "kyori")
        mergeServiceFiles()
        archiveBaseName.set(project.parent?.name)
    }

    test {
        useJUnitPlatform()
        testLogging {
            events("passed", "skipped", "failed")
        }
    }
}

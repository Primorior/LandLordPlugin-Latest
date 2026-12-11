plugins {
    id("biz.princeps.library-conventions")
}

dependencies {
    api(project(":LandLord-api"))
    implementation("com.zaxxer:HikariCP:5.0.1")
    implementation("io.papermc:paperlib:1.0.8")
    // bridges Adventure components to the plain Bukkit API, so the plugin runs on Spigot too
    // api: PlatformAudiences is part of the exposed surface (used by LandLord-latest)
    api("net.kyori:adventure-platform-bukkit:4.4.1")
    compileOnly("io.papermc.paper:paper-api:26.3.build.273-stable")
    compileOnly("com.github.MilkBowl:VaultAPI:1.7.1")
    compileOnly("me.clip:placeholderapi:2.11.5")
    compileOnly("com.palmergames.bukkit.towny:towny:0.100.3.0")

    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.mockito:mockito-core:5.20.0")
    // paper-api is compileOnly, the storage tests mock parts of it, so it needs to be on the test classpath too
    testImplementation("io.papermc.paper:paper-api:26.3.build.273-stable")
}

description = "LandLord-core"
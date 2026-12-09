plugins {
    id("biz.princeps.library-conventions")
}

dependencies {
    api(project(":LandLord-api"))
    implementation("com.zaxxer:HikariCP:5.0.1")
    implementation("io.papermc:paperlib:1.0.8")
    compileOnly("io.papermc.paper:paper-api:26.3.build.273-stable")
    compileOnly("com.github.MilkBowl:VaultAPI:1.7.1")
    compileOnly("me.clip:placeholderapi:2.11.5")
    compileOnly("com.palmergames.bukkit.towny:towny:0.100.3.0")
}

description = "LandLord-core"
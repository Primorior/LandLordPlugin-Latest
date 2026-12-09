LandLord (Community Fork)
 
Fork notice: This is a community-maintained fork of LandlordPlugin/LandLord. The original project has been inactive for a long time, but servers still depend on it — including my own. I maintain this fork to keep LandLord alive on modern Minecraft versions. It is not affiliated with the original authors.

What this fork changes
Updated for modern Minecraft (26.x) — compiles against the Paper 26.3 API
Modern build stack: Gradle 9.1, Java 25, GradleUp Shadow plugin
Removed the legacy 1.12 module — this fork only supports modern versions (1.13+ era APIs and up, target 26.x)
Bug fixes for modern versions
Removed integrations


Building
Requirements: JDK 25 and nothing else (Gradle comes via the wrapper).
./gradlew shadowJar


Installing
Drop the built jar into your server's plugins/ folder
Requires WorldGuard 7.x (and WorldEdit)
Optional: Vault + an economy plugin (e.g. EssentialsX) for buying/selling lands
Optional: PlaceholderAPI for %landlord_...% placeholders

Download
Grab the latest jar from the Releases page of this fork, or build it yourself (see above).


Credits
All credit for the original plugin goes to SpatiumPrinceps and the LandLord team — original code, concept and documentation are theirs. This fork only exists so their work keeps running on servers with newer versions that still rely on it.

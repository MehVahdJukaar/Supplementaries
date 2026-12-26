plugins {
    id("com.possible-triangle.neoforge")
}

neoforge {
    dependOn(project(":common"))
    accessWidener(project(":common"))
}

neoForge {
    accessTransformers {
    }
}
val moonlight_version: String by extra
val codecui_version: String by extra
val polytone_version: String by extra
val mixin_squared_version: String by extra
val flywheel_forge_version: String by extra
val ponder_version: String by extra
val vanillin_version: String by extra
val registrate_version: String by extra
val shulker_box_tooltip_version: String by extra
val sable_companion_version: String by extra
val emi_version: String by extra
dependencies {

    annotationProcessor("com.github.bawnorton.mixinsquared:mixinsquared-common:${mixin_squared_version}")
    implementation("com.github.bawnorton.mixinsquared:mixinsquared-common:${mixin_squared_version}")
    apiInclude("com.github.bawnorton.mixinsquared:mixinsquared-forge:${mixin_squared_version}")
    implementation("com.github.bawnorton.mixinsquared:mixinsquared-forge:${mixin_squared_version}")

    modImplementation("net.mehvahdjukaar:moonlight-neoforge:${moonlight_version}")
    accessTransformers("net.mehvahdjukaar:moonlight-neoforge:${moonlight_version}")
    modRuntimeOnly("net.mehvahdjukaar:codecui-neoforge:${codecui_version}")
    modImplementation("net.mehvahdjukaar:polytone-neoforge:${polytone_version}")
    modRuntimeOnly("net.mehvahdjukaar:heraldics-neoforge:1.21.1-1.2.2")
    modRuntimeOnly("net.mehvahdjukaar:goated-neoforge:1.21-1.4.4")
    modRuntimeOnly("net.mehvahdjukaar:smooth_animations-neoforge:1.21.1-1.9.1")
    modRuntimeOnly("maven.modrinth:just-zoom:3.1.0-1.21.1-neoforge")
    modRuntimeOnly("maven.modrinth:konkrete:1.9.9-1.21-neoforge")
    modRuntimeOnly("maven.modrinth:etcetera:2.3.0-1.21.1-neoforge")
    modRuntimeOnly("maven.modrinth:yacl:3.8.2+1.21.1-neoforge")

    // modCompileOnly("net.mehvahdjukaar:suppsquared-neoforge:1.21-1.2.6")

    modImplementation("curse.maven:farmers-delight-398521:8083481")
    modCompileOnly("com.misterpemodder:shulkerboxtooltip-neoforge:${shulker_box_tooltip_version}")
    modCompileOnly("curse.maven:entity-model-features-844662:9188526")
    modCompileOnly("dev.emi:emi-neoforge:${emi_version}")
    modImplementation("curse.maven:jei-238222:7420587")
    modCompileOnly("curse.maven:jade-324717:7545219")
    modCompileOnly("maven.modrinth:wthit:1MZXi2LH")
    modCompileOnly("maven.modrinth:the-one-probe:CvWuH0At")
    modCompileOnly("curse.maven:roughly-enough-items-310111:6199140")
    modCompileOnly("curse.maven:the-twilight-forest-227639:7797302")
    modCompileOnly("curse.maven:environmental-388992:7122147")
    modImplementation("curse.maven:create-328085:7963363")
    //modCompileOnly("curse.maven:create-aeronautics-676721:8003941")
    modImplementation("dev.engine-room.flywheel:flywheel-neoforge-${flywheel_forge_version}")
    modImplementation("dev.engine-room.vanillin:vanillin-neoforge-${vanillin_version}")
    //modRuntimeOnly("curse.maven:modernfix-790626:4599348")
    //modRuntimeOnly("curse.maven:spark-361579:4738952")
    //modRuntimeOnly("curse.maven:nbtedit-reborn-678133:5012063")

    modImplementation("curse.maven:configured-457570:7276577")
    modImplementation("net.mehvahdjukaar:amendments-neoforge:1.21-2.2.2")
    //modRuntimeOnly("curse.maven:terrablender-neoforge-940057:5864140")
    //  modRuntimeOnly("curse.maven:regions-unexplored-659110:7745476")
//    modRuntimeOnly("curse.maven:lithostitched-936015:7731887")

    modCompileOnly("curse.maven:realistic-horse-genetics-339184:4685235")
    //modImplementation("curse.maven:forgified-fabric-api-889079:6289153")

    modImplementation("curse.maven:exposure-871755:8223555")

    modCompileOnly("curse.maven:cc-tweaked-282001:5714512")
    modCompileOnly("curse.maven:curios-309927:5296876")
    modCompileOnly("curse.maven:soul-fire-d-662413:5821523")
    modCompileOnly("curse.maven:cobweb-968456:5441209")
    modCompileOnly("curse.maven:better-archeology-835687:5668732")
    modCompileOnly("curse.maven:supermartijn642s-config-lib-438332:4715408")

    //modCompileOnly("curse.maven:quark-oddities-301051:3575623")
    //modImplementation("curse.maven:quark-243121:8146177")
    modImplementation("org.violetmoon.quark:Quark:4.1-488-SNAPSHOT")
    modImplementation("curse.maven:zeta-968868:7980010")
    modImplementation("curse.maven:biolith-852512:7074761")

    //modImplementation("curse.maven:recipe-advancements-nuker-925511:4836115")

    modCompileOnly("curse.maven:framedblocks-441647:3881493")
    modCompileOnly("curse.maven:haunted-harvest-541753:4647081")
    modCompileOnly("curse.maven:waystones-245755:5841748")
    modCompileOnly("curse.maven:goated-805646:4802277")
    modCompileOnly("curse.maven:enchanted-book-redesign-348076:4693221")
    modCompileOnly("com.lowdragmc.shimmer:Shimmer-forge:1.19.2-0.1.14")
    modCompileOnly("curse.maven:supplementaries-squared-838411:7351827")
    //modImplementation("curse.maven:shimmer-627824:4028644")

    //modImplementation("curse.maven:legendary-tooltips-532127:5591027")
    // modImplementation("curse.maven:prism-lib-638111:5625115")
    // modImplementation("curse.maven:iceberg-520110:5804224")
    modCompileOnly("curse.maven:balm-531761:4757228")
    modCompileOnly("curse.maven:buzzier-bees-355458:5229011")
    modCompileOnly("curse.maven:blueprint-382216:5292242")
    modCompileOnly("curse.maven:additional-banners-230137:3901622")
    modCompileOnly("curse.maven:cave-enhancements-597562:4388535")
    modCompileOnly("curse.maven:caverns-and-chasms-438005:8155745")
    modCompileOnly("curse.maven:the-bumblezone-forge-362479:5889009")
    modCompileOnly("curse.maven:bookshelf-228525:3927538")
    modImplementation("curse.maven:decorative-blocks-reborn-1327768:6897419")
    modCompileOnly("pebjebs.mapatlases:map_atlases-neoforge:1.21-6.7.3") { isTransitive = false }
    //- Only For TESTING - can be commented out or enabled
    modRuntimeOnly("curse.maven:terrablender-neoforge-940057:5864140") // v4.0.0.2 | BOP, Regions-Unexplored
    modRuntimeOnly("curse.maven:glitchcore-955399:5660740") // v2.1.0.0 | BOP
    modRuntimeOnly("curse.maven:biomes-o-plenty-220318:6501142")

    modCompileOnly("curse.maven:terrablender-563928:4590487")
    modCompileOnly("curse.maven:tetra-289712:4414851")
    modCompileOnly("curse.maven:mutil-351914:3941314")
    modCompileOnly("curse.maven:geckolib-388172:4064451")
    modCompileOnly("curse.maven:farmers-respite-551453:5543547")
    modCompileOnly("curse.maven:jade-324717:4801177")
    modCompileOnly("curse.maven:custom-villager-trades-forge-463402:4906130")

    //modCompileOnly("curse.maven:forge-config-api-port-fabric-547434:5982385")
    //modCompileOnly("curse.maven:flywheel-forge-1.20.1-0.6.9")

    modCompileOnly("com.tterrag.registrate:Registrate:${registrate_version}")
    modCompileOnly("net.createmod.ponder:Ponder-NeoForge-${ponder_version}")

    // modImplementation("curse.maven:skinned-lanterns-414154:3970173")
    //modImplementation("curse.maven:alexs-mobs-426558:4959531")
    modCompileOnly("curse.maven:citadel-331936:4786380")
    // modImplementation("curse.maven:immediatelyfast-686911:5861162")
    modCompileOnly("maven.modrinth:immediatelyfast:1.6.1+1.21.1-neoforge")

    modCompileOnly("curse.maven:cyanide-541676:4824162")
    //modImplementation("curse.maven:alltheleaks-1091339:7398946")
    modCompileOnly("curse.maven:embeddium-908741:5681729")
    // Sodium's NeoForge CF/Modrinth download is a bootstrap wrapper that bundles the real mod as a
    // nested JarJar, so the classes never reach the compile classpath. We extract that inner jar
    // (already mojmap-mapped) and drop it in neoforge/mods, resolved via the flatDir repo below.
    compileOnly(":sodium-neoforge:0.8.13")
    modCompileOnly("curse.maven:resourceful-lib-570073:5793500") //v2.1.29 | Chipped, Handcrafted, Cozy
    modCompileOnly("curse.maven:athena-841890:5629395") //v2.1.29 | Chipped, Handcrafted, Cozy

    modCompileOnly("curse.maven:integrated-stronghold-815548:5178479")
    modCompileOnly("curse.maven:integrated-api-817709:5241489")

    //modCompileOnly("maven.modrinth:immediatelyfast:1.2.0+1.20.1") // Get latest version from releases

    // modImplementation ("curse.maven:texture-dump-319039:3573998")

    api("dev.ryanhcode.sable-companion:sable-companion-common-1.21.1:[${sable_companion_version},)")
    jarJar("dev.ryanhcode.sable-companion:sable-companion-common-1.21.1:[${sable_companion_version},)")
    modRuntimeOnly("maven.modrinth:sable:fg9dTRz9")
    modRuntimeOnly("maven.modrinth:lootr:SPOrIzX8")
}


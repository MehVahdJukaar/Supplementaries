plugins {
    id("com.possible-triangle.fabric")
}


fabric {
    dependOn(project(":common"))
    accessWidener(project(":common"))
}


val moonlight_version: String by extra
val codecui_version: String by extra
val cloth_version: String by extra
val cca_version: String by extra
val mixin_squared_version: String by extra
val flywheel_fabric_version: String by extra
val trinkets_version: String by extra
val emi_version: String by extra
val shulker_box_tooltip_version: String by extra
val sable_companion_version: String by extra
dependencies {


    modImplementation("net.mehvahdjukaar:moonlight-fabric:${moonlight_version}") {
        exclude(group = "dev.ryanhcode.sable-companion")
    }
    // JiJ'd into Moonlight, so not on the dev runtime classpath, so add it explicitly to avoid missing schema codec class.
    modRuntimeOnly("net.mehvahdjukaar:codecui-fabric:${codecui_version}")

    include("com.github.bawnorton.mixinsquared:mixinsquared-fabric:${mixin_squared_version}")
    implementation("com.github.bawnorton.mixinsquared:mixinsquared-fabric:${mixin_squared_version}")
    annotationProcessor("com.github.bawnorton.mixinsquared:mixinsquared-fabric:${mixin_squared_version}")


    modCompileOnly("com.misterpemodder:shulkerboxtooltip-fabric:${shulker_box_tooltip_version}")
    modCompileOnly("curse.maven:entity-model-features-844662:9188543")
    modCompileOnly("dev.emi:emi-fabric:${emi_version}")
    modCompileOnly("curse.maven:jei-238222:9729606")
    modCompileOnly("curse.maven:roughly-enough-items-310111:8271476")
    modCompileOnly("curse.maven:roughly-enough-items-310111:8271476")
    modCompileOnly("curse.maven:jade-324717:8856979")
    modCompileOnly("dev.emi:trinkets:${trinkets_version}")
    modCompileOnly("curse.maven:curios-309927:4581099")
    modCompileOnly("curse.maven:exposure-871755:8223556")
    modCompileOnly("curse.maven:farmers-delight-refabricated-993166:9311935")


    //modImplementation("me.shedaniel.cloth:cloth-config-fabric:${cloth_version}")
    modCompileOnly("curse.maven:yacl-667299:8935500")

    modCompileOnly("curse.maven:modmenu-308702:8966566")
    modCompileOnly("curse.maven:the-twilight-forest-unofficial-1111023:6010673")


    modCompileOnly("curse.maven:irisshaders-455508:8868955")
    modCompileOnly("curse.maven:the-bumblezone-fabric-363949:9718091")
    modCompileOnly("curse.maven:goated-805646:9519826")
    //modImplementation("curse.maven:inmis-369254:6952335")
    modCompileOnly("maven.modrinth:sodium:mc26.1.2-0.9.2-fabric")
    //modImplementation("curse.maven:resourceful-lib-570073:5793501") //v2.1.29 | Chipped, Handcrafted, Cozy
    //modImplementation("curse.maven:midnightlib-488090:5687799")

    //modCompileOnly("curse.maven:architectury-419699:4581904")
    modCompileOnly("curse.maven:flan-404578:8699290")
    //modCompileOnly("curse.maven:farmers-delight-fabric-482834:4640640")
    //modCompileOnly("com.jozufozu.flywheel:flywheel-fabric-$flywheel_fabric_version")
    modCompileOnly ("dev.engine-room.flywheel:flywheel-fabric-${flywheel_fabric_version}")
    //modRuntimeOnly "curse.maven:forge-config-api-port-fabric-547434:6798213"


    modCompileOnly("curse.maven:decorative-blocks-reborn-1327768:8959320")
    modCompileOnly("curse.maven:cc-tweaked-282001:5714511")

    modCompileOnly("net.mehvahdjukaar:amendments-fabric:26.1.2-3.0.2")

    modCompileOnly("curse.maven:jei-fabric-waystones-410902:8453356")
    modCompileOnly("curse.maven:jei-fabric-waystones-owo-lib-532610:8589921")
    modCompileOnly("curse.maven:owo-lib-532610:8589921")
    modCompileOnly("org.ladysnake.cardinal-components-api:cardinal-components-base:${cca_version}")
    modCompileOnly("org.ladysnake.cardinal-components-api:cardinal-components-entity:${cca_version}")
    //modImplementation("curse.maven:biome-makeover-412182:4572458")
    //modImplementation("curse.maven:twigs-496913:3943447")
    //modImplementation("curse.maven:frame-api-580137:3943404")


    //modImplementation("curse.maven:cyanide-541676:4824161")
    modCompileOnly("maven.modrinth:wilder-wild:4.2.9-mc26.1")
    modCompileOnly("maven.modrinth:frozenlib:2.4.4-mc26.1")

    modCompileOnly("curse.maven:immediatelyfast-686911:8348738")
    //modImplementation("curse.maven:spectrum-556967:5080474")
    // Create integration disabled on Fabric: Create Fabric has no build for this Minecraft version
    // (latest release is for 1.20.1). See CompatHandler.CREATE.
    //modCompileOnly("curse.maven:create-fabric-624165:7286603")
    //modCompileOnly("io.github.fabricators_of_create.Porting-Lib:entity:2.3.15+1.20.1")

    modCompileOnly("org.embeddedt:embeddium-fabric-1.20.1:0.3.1-git.b3f920f+mc1.20.1")

//    modImplementation("maven.modrinth:immediatelyfast:1.2.0+1.20.1") // Get latest version from releases

    modApi("dev.ryanhcode.sable-companion:sable-companion-fabric-1.21.1:${sable_companion_version}")
    include("dev.ryanhcode.sable-companion:sable-companion-fabric-1.21.1:${sable_companion_version}")

}

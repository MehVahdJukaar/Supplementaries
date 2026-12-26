
plugins {
    id("com.possible-triangle.core") version "1.4.259"
    id("com.possible-triangle.common") version "1.4.259" apply false
    id("com.possible-triangle.fabric") version "1.4.259" apply false
    id("com.possible-triangle.neoforge") version "1.4.259" apply false
    id("net.mehvahdjukaar.candlelight") version "1.2.7" apply false

}

mod {
    additional.add("mod_description")
    additional.add("mod_credits")
    additional.add("mod_license")
    additional.add("mod_homepage")
    additional.add("mod_github")
    additional.add("moonlight_min_version")
}


subprojects {

    apply(plugin = "com.possible-triangle.core")
    apply(plugin = "net.mehvahdjukaar.candlelight")
    apply(plugin = "maven-publish")

    repositories {
        nexus()
    }

    dependencies {
        compileOnly("net.mehvahdjukaar:candlelight:1.2.7")
    }

    tasks.withType<JavaCompile> {
        options.compilerArgs.addAll(listOf("-Xmaxerrs", "4000"))
    }

    //mixin overwrite tags
    tasks.withType<Javadoc> {
        (options as StandardJavadocDocletOptions).tags("reason:a:Reason:", "date:a:Date:", "Date:a:Date:")
        (options as StandardJavadocDocletOptions).addBooleanOption("Xdoclint:all,-missing", true)
    }

    upload {

        curseforge {
            dependencies {
                required("selene")
            }
        }
        modrinth {
            dependencies {
                required("moonlight")
            }
        }

        forEach {
            changelog = rootProject.file("changelog.md").readText()
            versionName = "${mod.id.get()}-${mod.version.get()}-${project.name}"
        }

        //maven {
        //    nexus()
        //}
    }

    tasks.withType<net.darkhax.curseforgegradle.TaskPublishCurseForge>().configureEach {
        doFirst {
            uploadArtifacts.forEach { it.addEnvironment("Client", "Server") }
        }
    }

    repositories {
        // Standard repositories
        mavenLocal()
        mavenCentral()

        flatDir {
            dirs("mods")
        }

        maven { url = uri("https://jitpack.io") }

        maven { url = uri("https://maven.neoforged.net/releases") }
        maven { url = uri("https://maven.architectury.dev") }
        maven { url = uri("https://maven.parchmentmc.org") }
        maven { url = uri("https://maven.neoforged.net") }

        maven { url = uri("https://maven.createmod.net") } // Create Mod, Ponder, Flywheel
        maven { url = uri("https://maven.blamejared.com") } // JEI, Vazkii's Mods
        maven { url = uri("https://maven.ladysnake.org/releases") } // Ladysnake mods
        //maven { url = uri("https://maven.tterrag.com/") } // Flywheel, EnderIO
        maven { url = uri("https://mvn.devos.one/releases/") } // Registrate, Porting Lib (releases)
        maven { url = uri("https://mvn.devos.one/snapshots/") } // Registrate, Porting Lib (snapshots)
        maven { url = uri("https://maven.terraformersmc.com/") } // TerraformersMC mods
        maven { url = uri("https://maven.saps.dev/releases") } // FTB Mods
        maven { url = uri("https://dl.cloudsmith.io/public/tslat/sbl/maven/") }
        maven { url = uri("https://maven.theillusivec4.top/") } // Curios API
        maven { url = uri("https://maven.squiddev.cc") } // CC: Tweaked
        maven { url = uri("https://maven.su5ed.dev/releases") } // SU5ED mods
        maven { url = uri("https://harleyoconnor.com/maven") } // Dynamic Trees
        maven { url = uri("https://maven.misterpemodder.com/libs-release/") } // ShulkerBoxTooltip
        maven { url = uri("https://maven.firstdarkdev.xyz/snapshots") } // FirstDarkDev (snapshots)
        maven { url = uri("https://raw.githubusercontent.com/Fuzss/modresources/main/maven") } // Fuzss' Mod Resources
        maven { url = uri("https://maven.jamieswhiteshirt.com/libs-release") } // Jamie's Mods
        maven { url = uri("https://maven.ryanhcode.dev/releases") }
    }
}

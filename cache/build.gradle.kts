plugins {
    id("near-reality-project-kotlin")
}

group = "com.near_reality"
version = "0.1.0"

dependencies {
    api(projects.util)

    implementation(libs.jackson.dataformat.toml)

    api(projects.coreModel)

    implementation(projects.util)
    implementation(libs.kryo)
    implementation(libs.google.guava)
    implementation(libs.apache.commons.io)
    implementation(libs.zip4j)
    implementation(libs.apache.commons.compress)
    implementation(libs.apache.commons.lang3)
    implementation(libs.jsoup)
    implementation(libs.tradukisto)
    implementation(libs.apache.ant)
    implementation(libs.jackson.module.kotlin)
    implementation(libs.apache.commons.cli)

    implementation(projects.cs2)

    api(libs.toml4j)

    api(libs.runelite.api)
    api(libs.runelite.cache)
}

val dataDir = layout.projectDirectory.dir("data")

fun registerDownloadFileTask(
    taskName: String,
    name: String, url: String, destination: String
) = tasks.register<DownloadFileTask>(taskName) {
    group = "_nr_data"

    downloadName.set(name)
    downloadUrl.set(url)
    downloadDestination.set(dataDir.file(destination))
}

val download225Cache = registerDownloadFileTask(
    "download225Cache",

    "Cache (225)",
    "https://files.jire.org/nr211/cache-225.zip",
    "cache-225.zip"
)
val download225XTEAs = registerDownloadFileTask(
    "download225XTEAs",

    "XTEA Keys (225)",
    "https://files.jire.org/nr211/cache-225-keys.json",
    "cache-225-keys.json"
)

val download219Cache = registerDownloadFileTask(
    "download219Cache",

    "Cache (219)",
    "https://files.jire.org/nr211/cache-219.zip",
    "cache-219.zip"
)

val downloadRuneSpawnCache = registerDownloadFileTask(
    "downloadRuneSpawnCache",

    "Cache (RuneSpawn)",
    "https://files.jire.org/nr211/cache-runespawn.zip",
    "cache-runespawn.zip"
)

tasks.build {
    dependsOn(
        download225Cache, download225XTEAs,
        download219Cache,
        downloadRuneSpawnCache
    )
}

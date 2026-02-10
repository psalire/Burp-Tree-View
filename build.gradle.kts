plugins {
    id("java")
    id("com.gradleup.shadow") version "9.3.1"
}

group = "com.bureauveritas"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("net.portswigger.burp.extensions:montoya-api:2025.12")
    implementation("com.intellij:forms_rt:7.0.3")
    implementation("tools.jackson.core:jackson-databind:3.0.4")
    implementation("tools.jackson.dataformat:jackson-dataformat-xml:3.0.4")
    implementation("tools.jackson.dataformat:jackson-dataformat-yaml:3.0.4")
    implementation("org.apache.commons:commons-text:1.15.0")
    implementation("io.burt:jmespath-gson:0.6.0")
    implementation("com.google.code.gson:gson:2.13.2")
    implementation("com.jayway.jsonpath:json-path:2.10.0")

    compileOnly("org.projectlombok:lombok:1.18.42")
    annotationProcessor("org.projectlombok:lombok:1.18.42")

    testImplementation(platform("org.junit:junit-bom:5.11.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks {
    test {
        useJUnitPlatform()
    }
}
import net.labymod.labygradle.common.extension.LabyModAnnotationProcessorExtension.ReferenceType

dependencies {
    labyProcessor()
    api(project(":api"))
    // Supplied by the game. Optional Windows rank lookup is isolated from the voice client.
    compileOnly("net.java.dev.jna:jna-platform:5.17.0")
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
}

tasks.test { useJUnitPlatform() }

// Laby's metadata processor applies to the addon source set only.
tasks.named<JavaCompile>("compileTestJava") {
    options.compilerArgs.add("-proc:none")
}

labyModAnnotationProcessor {
    referenceType = ReferenceType.DEFAULT
}

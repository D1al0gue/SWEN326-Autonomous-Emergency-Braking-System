plugins {
    java
    id("java-library")
    id("com.github.spotbugs") version "5.2.1"
    id("info.solidsoft.pitest") version "1.15.0"
    id("me.champeau.jmh") version "0.7.2"
}

group = "edu.rit.swen326"
version = "1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
    
    // Configure source sets
    sourceSets {
        main {
            java {
                srcDirs("src/main/java")
                include("edu/rit/swen326/**")
            }
        }
        test {
            java {
                srcDirs("src/test/java")
                include("edu/rit/swen326/test/**")
            }
            resources {
                srcDirs("src/test/resources")
            }
        }
        create("testFixtures") {
            java {
                srcDirs("src/test/resources/fixtures")
                include("edu/rit/swen326/test/fixtures/**")
            }
        }
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // Production dependencies
    implementation("org.slf4j:slf4j-api:2.0.11")
    implementation("ch.qos.logback:logback-classic:1.4.14")
    
    // Test dependencies
    testImplementation(platform("org.junit:junit-bom:5.10.1"))
    testImplementation("org.junit.jupiter:junit-jupiter-api:5.10.1")
    testImplementation("org.junit.jupiter:junit-jupiter-engine:5.10.1")
    testImplementation("org.junit.jupiter:junit-jupiter-params:5.10.1")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.10.1")
    testImplementation("org.assertj:assertj-core:3.24.2")
    
    // JUnit Platform dependencies for TraceabilityPrinter
    testImplementation("org.junit.platform:junit-platform-launcher:1.10.1")
    testImplementation("org.junit.platform:junit-platform-engine:1.10.1")
    testImplementation("org.junit.platform:junit-platform-commons:1.10.1")
    
    // Test fixtures (shared test code)
    configurations.getByName("testFixturesImplementation") {
        extendsFrom(configurations.testImplementation.get())
    }
}

tasks {
    test {
        useJUnitPlatform()
        testLogging {
            events("passed", "skipped", "failed", "standardOut", "standardError")
            showExceptions = true
            showCauses = true
            showStackTraces = true
        }
        
        // Enable PIT mutation testing
        pitest {
            junit5PluginVersion.set("1.2.1")
            targetClasses.set(listOf("edu.rit.swen326.ecu.*", "edu.rit.swen326.validator.*"))
            outputFormats.set(listOf("XML", "HTML"))
            mutationThreshold.set(70)
            coverageThreshold.set(90)
        }
    }
    
    // SpotBugs configuration
    spotbugs {
        toolVersion.set("4.8.3")
        effort.set(com.github.spotbugs.snom.Effort.MAX)
        reportLevel.set(com.github.spotbugs.snom.Confidence.MEDIUM)
    }
    
    spotbugsMain {
        reports {
            create("html") {
                required.set(true)
            }
            create("xml") {
                required.set(true)
            }
        }
    }
    
    spotbugsTest {
        reports {
            create("html") {
                required.set(true)
            }
            create("xml") {
                required.set(true)
            }
        }
    }
    
    // JMH configuration
    jmh {
        includes.set(listOf(".*Benchmark.*"))
        warmupIterations.set(2)
        iterations.set(5)
        fork.set(1)
    }
    
    // Compiler settings
    compileJava {
        options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))
        options.encoding = "UTF-8"
    }
    
    compileTestJava {
        options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))
        options.encoding = "UTF-8"
    }
}

// Custom task to run traceability report
tasks.register("traceabilityReport") {
    group = "verification"
    description = "Generates requirement traceability report"
    
    doLast {
        // This will be implemented in TraceabilityPrinter
        println("Running traceability report...")
    }
    
    dependsOn("test")
} 
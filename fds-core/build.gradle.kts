plugins {
  `java-library`
}

java {
  toolchain { languageVersion.set(JavaLanguageVersion.of(21)) }
}

dependencies {
  testImplementation(platform("org.junit:junit-bom:5.11.0"))
  testImplementation("org.junit.jupiter:junit-jupiter")
}

tasks.test {
  useJUnitPlatform()
}

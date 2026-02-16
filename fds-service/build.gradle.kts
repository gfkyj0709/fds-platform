plugins {
  id("org.springframework.boot")
  id("io.spring.dependency-management")
  java
}

java {
  toolchain { languageVersion.set(JavaLanguageVersion.of(21)) }
}

dependencies {
  implementation(project(":fds-core"))

  implementation("org.springframework.boot:spring-boot-starter-web")
  implementation("org.springframework.boot:spring-boot-starter-validation")
  implementation("org.springframework.boot:spring-boot-starter-actuator")

  testImplementation("org.springframework.boot:spring-boot-starter-test")
}

tasks.test {
  useJUnitPlatform()
}

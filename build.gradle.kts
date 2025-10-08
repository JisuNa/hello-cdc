plugins {
    id("org.springframework.boot") version "3.2.0"
    id("io.spring.dependency-management") version "1.1.4"
    kotlin("jvm") version "2.1.10"
    kotlin("plugin.spring") version "2.1.10"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"
description = "hello-cdc"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter") // 스프링 컨텍스트, 자동 설정, 기본 유틸
    implementation("org.springframework.boot:spring-boot-starter-logging") // Sl4fj

    implementation("com.fasterxml.jackson.module:jackson-module-kotlin") // Jackson에서 Kotlin 데이터 클래스
    // -> dat class 자동 처리, null 처리, default

    implementation("org.jetbrains.kotlin:kotlin-reflect") // Kotlin 리플렉션 기능
    // -> 런타임에서 클래스/메서드/프로퍼티 이런정보들을 읽고 다루는데에 활용 (빈 등록, Jackson 직렬화)

    implementation("org.springframework.kafka:spring-kafka") // Spring 환경에서 kafka를 활용하기 위한 라이브러리
    // -> Kafka 프로듀서, 컨슈머 설정, 리스너, 메시지

    implementation("io.temporal:temporal-sdk:1.20.1") // 클라이언트 SDK
    // -> 워크 플로우 정의, 액티비티를 실행, 에러 핸들링 기능을 제공
    implementation("io.temporal:temporal-spring-boot-starter-alpha:1.20.1") // Temporal을 Spring Boot와 통합
    // -> 빈 설정 자동화, 워크 플로우를 등록하는 과정을 간략하게

    implementation("com.fasterxml.jackson.core:jackson-databind")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}

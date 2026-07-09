plugins {
    id("org.springframework.boot")
}

dependencies {
    implementation(project(":payroll-common"))
    implementation(project(":payroll-security"))
    implementation(project(":payroll-user"))
    implementation(project(":payroll-attendance"))
    implementation(project(":payroll-leave"))
    implementation(project(":payroll-engine"))
    
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    
    runtimeOnly("com.mysql:mysql-connector-j")
    runtimeOnly("org.flywaydb:flyway-mysql")
    
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.security:spring-security-test")
}

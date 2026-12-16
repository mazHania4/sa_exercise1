package edu.cunoc.sa.e3.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "edu.cunoc.sa.e3")
class DependencyRulesTest {

    /** El dominio es Java puro: sin Spring, Jakarta Persistence, Jakarta Validation ni MapStruct. */
    @ArchTest
    static final ArchRule dominioEsJavaPuro = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..",
                    "jakarta.persistence..",
                    "jakarta.validation..",
                    "org.mapstruct..");

    /** core (excepto port/out) no depende de infrastructure ni de HTTP/JPA. */
    @ArchTest
    static final ArchRule coreNoDependeDeInfraEstructuraOHttp = noClasses()
            .that().resideInAPackage("..core..")
            .and().resideOutsideOfPackage("..core.port.out..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..infrastructure..",
                    "org.springframework.web..",
                    "jakarta.persistence..",
                    "jakarta.servlet..");

    /** Los slices de módulo no se llaman entre sí directamente: solo hablan por core/api. */
    @ArchTest
    static final ArchRule studentsNoDependeDeOtrosSlices = noClasses()
            .that().resideInAPackage("edu.cunoc.sa.e3.students..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "edu.cunoc.sa.e3.courses.features..",
                    "edu.cunoc.sa.e3.enrollments.features..",
                    "edu.cunoc.sa.e3.courses.infrastructure..",
                    "edu.cunoc.sa.e3.enrollments.infrastructure..");

    @ArchTest
    static final ArchRule coursesNoDependeDeOtrosSlices = noClasses()
            .that().resideInAPackage("edu.cunoc.sa.e3.courses..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "edu.cunoc.sa.e3.students.features..",
                    "edu.cunoc.sa.e3.enrollments.features..",
                    "edu.cunoc.sa.e3.students.infrastructure..",
                    "edu.cunoc.sa.e3.enrollments.infrastructure..");

    @ArchTest
    static final ArchRule enrollmentsNoDependeDeOtrosSlices = noClasses()
            .that().resideInAPackage("edu.cunoc.sa.e3.enrollments..")
            .and().resideOutsideOfPackage("edu.cunoc.sa.e3.enrollments.features.assigncourse.core..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "edu.cunoc.sa.e3.students.features..",
                    "edu.cunoc.sa.e3.courses.features..",
                    "edu.cunoc.sa.e3.students.infrastructure..",
                    "edu.cunoc.sa.e3.courses.infrastructure..");

    /** AssignCourseUseCase solo puede tocar la api pública de courses (port/out) y students (core/api). */
    @ArchTest
    static final ArchRule assignCourseSoloUsaApiPublica = noClasses()
            .that().resideInAPackage("edu.cunoc.sa.e3.enrollments.features.assigncourse.core..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "edu.cunoc.sa.e3.students.features..",
                    "edu.cunoc.sa.e3.courses.features..",
                    "edu.cunoc.sa.e3.students.infrastructure..",
                    "edu.cunoc.sa.e3.courses.infrastructure..",
                    "edu.cunoc.sa.e3.courses.core.api..");

    /** Los endpoints web no contienen reglas de negocio (no instancian excepciones de aplicación). */
    @ArchTest
    static final ArchRule webNoDependeDeCore = noClasses()
            .that().resideInAPackage("..web..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..infrastructure..",
                    "..core.port.out..");
}

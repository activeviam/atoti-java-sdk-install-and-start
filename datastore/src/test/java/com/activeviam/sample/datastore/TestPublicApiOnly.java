/*
 * (C) ActiveViam 2026
 * ALL RIGHTS RESERVED. This material is the CONFIDENTIAL and PROPRIETARY
 * property of ActiveViam. Any unauthorized use,
 * reproduction or transfer of this material is strictly prohibited
 *
 */

package com.activeviam.sample.datastore;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Checks that the sample uses only the public API of Atoti.
 *
 * <p>The sample is published for anyone to copy, so the Atoti classes it uses must come from {@code
 * api} packages, never from {@code internal}, {@code private_} or {@code avinternal} ones.
 */
@AnalyzeClasses(
    packages = "com.activeviam.sample",
    importOptions = ImportOption.DoNotIncludeTests.class)
class TestPublicApiOnly {

  @ArchTest
  static final ArchRule sampleUsesOnlyPublicApi =
      noClasses()
          .that()
          .resideInAPackage("com.activeviam.sample..")
          .should()
          .dependOnClassesThat(
              resideInAPackage("com.activeviam..")
                  .and(not(resideInAPackage("com.activeviam.sample..")))
                  .and(
                      not(resideInAPackage("..api.."))
                          .or(
                              resideInAnyPackage(
                                  "..internal..", "..private_..", "..avinternal.."))))
          .as("the sample uses only classes of the api packages of Atoti");
}

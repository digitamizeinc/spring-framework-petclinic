package org.springframework.samples.petclinic.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

/**
 * Simple test to make sure that the {@link Visit#getDate()} constraint
 * rejects future dates while still allowing today's date.
 */
class VisitTests {

    private LocalValidatorFactoryBean localValidatorFactoryBean;

    @BeforeEach
    void setUp() {
        localValidatorFactoryBean = new LocalValidatorFactoryBean();
        localValidatorFactoryBean.afterPropertiesSet();
    }

    @AfterEach
    void tearDown() {
        localValidatorFactoryBean.close();
    }

    @Test
    void shouldNotValidateWhenDateIsInTheFuture() {
        Visit visit = new Visit();
        visit.setDate(LocalDate.now().plusDays(1));
        visit.setDescription("Annual check-up");

        Validator validator = createValidator();
        Set<ConstraintViolation<Visit>> constraintViolations = validator.validate(visit);

        assertThat(constraintViolations).hasSize(1);
        ConstraintViolation<Visit> violation = constraintViolations.iterator().next();
        assertThat(violation.getPropertyPath()).hasToString("date");
        assertThat(violation.getMessage()).isEqualTo("Visit date cannot be in the future");
    }

    @Test
    void shouldValidateWhenDateIsToday() {
        Visit visit = new Visit();
        visit.setDate(LocalDate.now());
        visit.setDescription("Annual check-up");

        Validator validator = createValidator();
        Set<ConstraintViolation<Visit>> constraintViolations = validator.validate(visit);

        assertThat(constraintViolations).isEmpty();
    }

    @Test
    void shouldValidateWhenDateIsInThePast() {
        Visit visit = new Visit();
        visit.setDate(LocalDate.now().minusDays(1));
        visit.setDescription("Annual check-up");

        Validator validator = createValidator();
        Set<ConstraintViolation<Visit>> constraintViolations = validator.validate(visit);

        assertThat(constraintViolations).isEmpty();
    }

    private Validator createValidator() {
        return localValidatorFactoryBean.getValidator();
    }

}

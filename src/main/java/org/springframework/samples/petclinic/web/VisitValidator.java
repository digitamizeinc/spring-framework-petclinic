/*
 * Copyright 2002-2022 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.web;

import java.time.LocalDate;
import java.time.ZoneId;

import org.jspecify.annotations.NullMarked;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.util.StringUtils;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

/**
 * <code>Validator</code> for <code>Visit</code> forms.
 * <p>
 * We're not using Bean Validation annotations here because it is easier to define such validation rule in Java.
 * </p>
 */
@NullMarked
public class VisitValidator implements Validator {

    private static final String REQUIRED = "required";

    private static final String FUTURE_DATE = "futureDate";

    @Override
    public void validate(Object obj, Errors errors) {
        Visit visit = (Visit) obj;

        // description validation
        String description = visit.getDescription();
        if (!StringUtils.hasLength(description)) {
            errors.rejectValue("description", REQUIRED, REQUIRED);
        }

        // date validation: a visit may not be scheduled for a date in the future
        LocalDate date = visit.getDate();
        if (date != null && date.isAfter(LocalDate.now(ZoneId.systemDefault()))) {
            errors.rejectValue("date", FUTURE_DATE, FUTURE_DATE);
        }
    }

    /**
     * This Validator validates *just* Visit instances
     */
    @Override
    public boolean supports(Class<?> clazz) {
        return Visit.class.isAssignableFrom(clazz);
    }

}

package com.leclowndu93150.thaumaturge.junit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;

/**
 * Marks a test that loads client classes. runJunitClient runs these tests in a dev client, and runJunit leaves them
 * out.
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Tag(ClientTest.TAG)
public @interface ClientTest {
    String TAG = "client";
}

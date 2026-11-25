package com.cusit.ssosmartschedule;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.cusit.ssosmartschedule.core.PasswordHasher;

import org.junit.Test;

public class PasswordHasherTest {

    @Test
    public void correctPasswordVerifies() {
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hash("s3cret!", salt);
        assertTrue(PasswordHasher.verify("s3cret!", salt, hash));
    }

    @Test
    public void wrongPasswordFails() {
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hash("s3cret!", salt);
        assertFalse(PasswordHasher.verify("S3cret!", salt, hash));
    }

    @Test
    public void saltsDiffer() {
        assertNotEquals(PasswordHasher.generateSalt(), PasswordHasher.generateSalt());
    }
}

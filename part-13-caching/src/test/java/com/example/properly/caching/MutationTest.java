package com.example.properly.caching;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Problem 2b: the cache hands every caller the same object. */
@SpringBootTest
class MutationTest {

    @Autowired ProfileService profiles;

    @Test
    void oneCallerChangesTheCachedObjectAndTheNextCallerSeesIt() {
        var forAlice = profiles.profile(1);
        forAlice.roles.add("ADMIN");                          // caller A tweaks its copy... or so it thinks
        var forBob = profiles.profile(1);                     // caller B, later, same user
        System.out.println("=== caller B sees roles: " + forBob.roles + ", same object as caller A's: " + (forBob == forAlice));
        assertThat(forBob.roles).containsExactly("CUSTOMER", "ADMIN");
        assertThat(forBob).isSameAs(forAlice);
    }

    @Test
    void anImmutableValueCannotBeChangedByAnyCaller() {
        var view = profiles.profileView(1);
        Throwable t = catchThrowable(() -> view.roles().add("ADMIN"));
        System.out.println("=== immutable view: add() threw " + t.getClass().getSimpleName()
                + ", next caller sees " + profiles.profileView(1).roles());
        assertThat(t).isInstanceOf(UnsupportedOperationException.class);
        assertThat(profiles.profileView(1).roles()).containsExactly("CUSTOMER");
    }
}

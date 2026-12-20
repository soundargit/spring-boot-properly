package com.example.properly.caching;

import java.util.ArrayList;
import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class ProfileService {

    /** A mutable class: anyone holding it can change it. */
    public static class Profile {
        public final long userId;
        public final List<String> roles;
        public Profile(long userId, List<String> roles) { this.userId = userId; this.roles = roles; }
    }

    /** The fix: a record holding an unmodifiable list. */
    public record ProfileView(long userId, List<String> roles) {
        public ProfileView { roles = List.copyOf(roles); }
    }

    @Cacheable("profiles")
    public Profile profile(long userId) {
        return new Profile(userId, new ArrayList<>(List.of("CUSTOMER")));
    }

    @Cacheable("profileViews")
    public ProfileView profileView(long userId) {
        return new ProfileView(userId, List.of("CUSTOMER"));
    }
}

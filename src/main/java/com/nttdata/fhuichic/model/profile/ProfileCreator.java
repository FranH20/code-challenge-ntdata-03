package com.nttdata.fhuichic.model.profile;

import com.nttdata.fhuichic.model.RulesProfile;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class ProfileCreator {

    private static final Map<RulesProfile, ProfileExchange> profiles = new ConcurrentHashMap<>();

    public ProfileCreator() {
        profiles.put(RulesProfile.LOW, new LowProfile());
        profiles.put(RulesProfile.MEDIUM, new MediumProfile());
        profiles.put(RulesProfile.HIGH, new HighProfile());
    }

    public ProfileExchange getProfileExchange(final RulesProfile profile) {
        return profiles.get(profile);
    }


}

package io.github.n3p_tun3.sidekick;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/** Reads and writes the colon-separated format of Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES. */
final class ServiceList {
    static Set<String> parse(String setting) {
        Set<String> out = new LinkedHashSet<>();
        if (setting == null) return out;
        for (String s : setting.split(":")) if (s.indexOf('/') > 0) out.add(fullName(s));
        return out;
    }

    /** Android accepts both a.b/.C and a.b/a.b.C for the same service. */
    static String fullName(String component) {
        int slash = component.indexOf('/');
        String pkg = component.substring(0, slash), cls = component.substring(slash + 1);
        return pkg + "/" + (cls.startsWith(".") ? pkg + cls : cls);
    }

    static String join(Collection<String> services) { return String.join(":", services); }

    static Set<String> common(Set<String> a, Set<String> b) {
        Set<String> out = new LinkedHashSet<>(a);
        out.retainAll(b);
        return out;
    }

    static Set<String> minus(Set<String> a, Set<String> b) {
        Set<String> out = new LinkedHashSet<>(a);
        out.removeAll(b);
        return out;
    }

    static Set<String> plus(Set<String> a, Set<String> b) {
        Set<String> out = new LinkedHashSet<>(a);
        out.addAll(b);
        return out;
    }

    private ServiceList() {}
}

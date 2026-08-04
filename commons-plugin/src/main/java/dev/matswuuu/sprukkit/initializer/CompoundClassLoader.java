package dev.matswuuu.sprukkit.initializer;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CompoundClassLoader extends ClassLoader {

    Collection<ClassLoader> defaultLoaders;

    @Override
    public URL getResource(String name) {
        for (var loader : defaultLoaders) {
            var resource = loader.getResource(name);
            if (resource != null) {
                return resource;
            }
        }

        return super.getResource(name);
    }

    @Override
    public InputStream getResourceAsStream(String name) {
        for (var delegate : defaultLoaders) {
            var is = delegate.getResourceAsStream(name);
            if (is != null) {
                return is;
            }
        }

        return super.getResourceAsStream(name);
    }

    @Override
    public Enumeration<URL> getResources(String name) {
        var urls = new ArrayList<URL>();
        for (var delegate : defaultLoaders) {
            try {
                var resources = delegate.getResources(name);
                while (resources.hasMoreElements()) {
                    var resource = resources.nextElement();
                    if (resource != null && !urls.contains(resource)) {
                        urls.add(resource);
                    }
                }
            } catch (IOException ignored) {
            }
        }

        return Collections.enumeration(urls);
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) {
        Class<?> c = findLoadedClass(name);

        if (c == null) {
            for (var delegate : defaultLoaders) {
                try {
                    c = delegate.loadClass(name);
                } catch (ClassNotFoundException ignored) {

                }
            }
        }

        if (resolve) {
            resolveClass(c);
        }

        return c;
    }

}

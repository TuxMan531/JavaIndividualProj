package edu.matc.service;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;
import java.util.Set;

/** only send requests under /api to jersey so the servlets still work */
@ApplicationPath("/api")
public class MovieApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        return Set.of(MovieService.class);
    }
}

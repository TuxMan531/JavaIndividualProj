package edu.matc.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import edu.matc.entity.Movie;
import edu.matc.persistence.GenericDao;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

/** movies saved in the movie hunter database */
@Path("/movies")
public class MovieService {
    private static final GenericDao<Movie> MOVIE_DAO = new GenericDao<>(Movie.class);
    private static final ObjectWriter WRITER = new ObjectMapper().writerWithDefaultPrettyPrinter();

    /**
     * @return all the movies as json
     * @throws JsonProcessingException if jackson can't convert the movies to json
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public String getMovies() throws JsonProcessingException {
        return WRITER.writeValueAsString(MOVIE_DAO.getAll());
    }
}

package si.skinstructor;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import si.skinstructor.catalog.model.ProblemDetail;

@Provider
public class NapakeMapper implements ExceptionMapper<RuntimeException> {

    @Override
    public Response toResponse(RuntimeException ex) {
        int status;
        if (ex instanceof NotFoundException) {
            status = 404;
        } else if (ex instanceof IllegalArgumentException) {
            status = 400;
        } else if (ex instanceof WebApplicationException w) {
            return w.getResponse();
        } else {
            throw ex;
        }

        ProblemDetail p = new ProblemDetail();
        p.setStatus(status);
        p.setTitle(status == 404 ? "Vir ni bil najden" : "Neveljavna zahteva");
        p.setDetail(ex.getMessage());
        return Response.status(status).type("application/problem+json").entity(p).build();
    }
}
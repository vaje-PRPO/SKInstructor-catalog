package si.skinstructor;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import si.skinstructor.catalog.api.TeachersApi;
import si.skinstructor.catalog.model.TeacherRequest;
import si.skinstructor.catalog.model.TeacherResponse;
import si.skinstructor.catalog.persistence.TeacherEntiteta;
import si.skinstructor.catalog.services.TeacherStoritev;

import java.net.URI;
import java.util.List;

@ApplicationScoped
public class TeachersVir implements TeachersApi {

    @Inject
    TeacherStoritev teacherStoritev;

    @Context
    UriInfo uriInfo;

    @Override
    public Response createTeacher(TeacherRequest request) {
        TeacherEntiteta shranjen = teacherStoritev.ustvariUcitele(vEntiteto(request));
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(shranjen.id)).build();
        return Response.created(location).entity(vOdgovor(shranjen)).build();
    }

    @Override
    public Response deleteTeacher(Long id) {
        if (!teacherStoritev.izbrisiUcitele(id)) {
            throw ne(id);
        }
        return Response.noContent().build();
    }

    @Override
    public Response getTeacherById(Long id) {
        TeacherEntiteta e = teacherStoritev.vrniUcitelePoIdju(id).orElseThrow(() -> ne(id));
        return Response.ok(vOdgovor(e)).build();
    }

    @Override
    public Response getTeachers(String resort, Double maxPrice, String language) {
        List<TeacherResponse> seznam = teacherStoritev.vrniVseUcitele(resort, maxPrice, language)
                .stream().map(this::vOdgovor).toList();
        return Response.ok(seznam).build();
    }

    @Override
    public Response updateTeacher(Long id, TeacherRequest request) {
        TeacherEntiteta e = teacherStoritev.posodobiUcitele(id, vEntiteto(request))
                .orElseThrow(() -> ne(id));
        return Response.ok(vOdgovor(e)).build();
    }

    private NotFoundException ne(Long id) {
        return new NotFoundException("Učitelj z ID-jem " + id + " ne obstaja.");
    }

    private TeacherEntiteta vEntiteto(TeacherRequest req) {
        TeacherEntiteta e = new TeacherEntiteta();
        e.name = req.getName();
        e.surname = req.getSurname();
        e.resort = req.getResort();
        e.pricePerHour = req.getPricePerHour();
        e.languages = req.getLanguages();
        e.licenseLevel = req.getLicenseLevel() != null ? req.getLicenseLevel().toString() : null;
        e.bio = req.getBio();
        e.contactEmail = req.getContactEmail();
        return e;
    }

    private TeacherResponse vOdgovor(TeacherEntiteta e) {
        TeacherResponse res = new TeacherResponse();
        res.setId(e.id);
        res.setName(e.name);
        res.setSurname(e.surname);
        res.setResort(e.resort);
        res.setPricePerHour(e.pricePerHour);
        res.setLanguages(e.languages);
        if (e.licenseLevel != null) {
            res.setLicenseLevel(TeacherResponse.LicenseLevelEnum.fromValue(e.licenseLevel));
        }
        res.setBio(e.bio);
        res.setContactEmail(e.contactEmail);
        return res;
    }
}
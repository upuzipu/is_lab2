package ru.ifmo.lab1.rest;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ru.ifmo.lab1.model.Dragon;
import ru.ifmo.lab1.model.Person;
import ru.ifmo.lab1.model.enums.DragonCharacter;
import ru.ifmo.lab1.model.enums.DragonType;
import ru.ifmo.lab1.model.ImportOperation;
import ru.ifmo.lab1.service.DragonService;
import ru.ifmo.lab1.service.ImportService;
import ru.ifmo.lab1.service.PersonService;

import java.util.List;
import java.util.Map;

@Path("/dragons")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DragonResource {
    @Inject
    private DragonService dragonService;

    @Inject
    private PersonService personService;

    @Inject
    private ImportService importService;

    @POST
    public Response createDragon(Dragon dragon) {
        try {
            Dragon created = dragonService.createDragon(dragon);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("error", e.getMessage())).build();
        }
    }

    @GET
    @Path("/{id}")
    public Response getDragon(@PathParam("id") Integer id) {
        return dragonService.getDragonById(id)
            .map(dragon -> Response.ok(dragon).build())
            .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @GET
    public Response getAllDragons(
            @QueryParam("first") @DefaultValue("0") int first,
            @QueryParam("pageSize") @DefaultValue("10") int pageSize,
            @QueryParam("nameFilter") String nameFilter) {
        List<Dragon> dragons;
        long total;
        
        if (nameFilter != null && !nameFilter.trim().isEmpty()) {
            dragons = dragonService.filterByName(nameFilter);
            total = dragons.size();
        } else {
            dragons = dragonService.getDragonsPaginated(first, pageSize);
            total = dragonService.getDragonsCount();
        }
        
        return Response.ok(Map.of("dragons", dragons, "total", total)).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateDragon(@PathParam("id") Integer id, Dragon dragon) {
        try {
            dragon.setId(id);
            Dragon updated = dragonService.updateDragon(dragon);
            return Response.ok(updated).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("error", e.getMessage())).build();
        }
    }

    @DELETE
    @Path("/{id}")
    public Response deleteDragon(
            @PathParam("id") Integer id,
            @QueryParam("reassignKillerId") Integer reassignKillerId) {
        try {
            dragonService.deleteDragon(id, reassignKillerId);
            return Response.noContent().build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("error", e.getMessage())).build();
        }
    }

    @POST
    @Path("/special/delete-by-type")
    public Response deleteByType(@QueryParam("type") DragonType type) {
        boolean deleted = dragonService.deleteDragonByType(type);
        if (deleted) {
            return Response.ok(Map.of("success", true)).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
            .entity(Map.of("error", "No dragon with specified type found")).build();
    }

    @GET
    @Path("/special/name-prefix")
    public Response findByNamePrefix(@QueryParam("prefix") String prefix) {
        List<Dragon> dragons = dragonService.findDragonsByNamePrefix(prefix);
        return Response.ok(dragons).build();
    }

    @GET
    @Path("/special/unique-characters")
    public Response getUniqueCharacters() {
        List<DragonCharacter> characters = dragonService.getUniqueCharacters();
        return Response.ok(characters).build();
    }

    @POST
    @Path("/import")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response importDragons(String json) {
        try {
            ImportOperation result = importService.importFromJson(json, null);
            return Response.status(Response.Status.CREATED).entity(result).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("error", e.getMessage())).build();
        }
    }

    @POST
    @Path("/special/kill/{id}")
    public Response killDragon(@PathParam("id") Integer dragonId, Person killer) {
        try {
            dragonService.killDragon(dragonId, killer);
            return Response.ok(Map.of("success", true)).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("error", e.getMessage())).build();
        }
    }
}


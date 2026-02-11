package ru.ifmo.lab1.rest;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ru.ifmo.lab1.model.DragonCave;
import ru.ifmo.lab1.service.DragonCaveService;

import java.util.List;

@Path("/caves")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DragonCaveResource {
    @Inject
    private DragonCaveService caveService;

    @GET
    public Response getAllCaves() {
        List<DragonCave> caves = caveService.getAllCaves();
        return Response.ok(caves).build();
    }

    @GET
    @Path("/{id}")
    public Response getCave(@PathParam("id") Long id) {
        return caveService.getCaveById(id)
            .map(cave -> Response.ok(cave).build())
            .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response createCave(DragonCave cave) {
        try {
            DragonCave created = caveService.createCave(cave);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(java.util.Map.of("error", e.getMessage())).build();
        }
    }
}


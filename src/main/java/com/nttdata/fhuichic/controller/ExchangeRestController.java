package com.nttdata.fhuichic.controller;

import com.nttdata.fhuichic.dto.ExchangeDto;
import com.nttdata.fhuichic.model.RulesProfile;
import com.nttdata.fhuichic.mapper.ExchangeMapper;
import com.nttdata.fhuichic.model.Exchange;
import com.nttdata.fhuichic.service.ExchangeService;
import com.nttdata.fhuichic.sse.SseBroadcaster;
import io.quarkus.logging.Log;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.sse.OutboundSseEvent;

@ApplicationScoped
@Path("/exchange")
public class ExchangeRestController {

    @Inject
    ExchangeService exchangeService;
    @Inject
    ExchangeMapper exchangeMapper;
    @Inject
    SseBroadcaster broadcaster;

    @POST
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Response> saveExchange(@Valid ExchangeDto request) {
        Exchange exchange = exchangeMapper.dtoToExchange(request);
        return exchangeService.save(exchange)
                .onItem().transform(savedExchange -> Response.status(Response.Status.NO_CONTENT).build()
                ).onFailure().recoverWithItem(throwable ->
                        Response.status(Response.Status.BAD_REQUEST)
                                .entity(throwable.getMessage())
                                .build());
    }

    @GET
    @Path("/realtime")
    @Produces(MediaType.SERVER_SENT_EVENTS)
    public Multi<OutboundSseEvent> getExchangeRealTime() {
        return broadcaster.broadcast()
                .onFailure().retry().atMost(3)
                .onCancellation().invoke(() -> Log.info("Client disconnected"));
    }

    @GET
    @Path("/{profile}")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Response> getExchange(@NotNull @PathParam("profile") RulesProfile profile,@NotNull @QueryParam("date") String date ) {
        return exchangeService.getExchangeByProfileByDate(profile, date)
                .onItem().transform(postureMetric -> Response.status(Response.Status.OK).entity(postureMetric).build()
                ).onFailure().recoverWithItem(throwable ->
                        Response.status(Response.Status.BAD_REQUEST)
                                .entity(throwable.getMessage())
                                .build());
    }

    @GET
    @Path("/all")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Response> getExchangeAll() {
        return exchangeService.findAll()
                .collect().asList()
                .map(exchanges -> exchanges.isEmpty()
                        ? Response.noContent().build()
                        : Response.ok(exchanges).build())
                .onFailure().recoverWithItem(throwable -> Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("Error interno del servidor")
                        .build());
    }


}
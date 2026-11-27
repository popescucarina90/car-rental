package ro.unibuc.carrental.controller;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * Builds the Location header of the 201 Created responses.
 */
final class LocationUtils {

    private LocationUtils() {
    }

    // URI of a resource created by the current POST request, e.g. POST /api/cars -> /api/cars/9
    static URI locationOf(Long id) {
        return ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
    }

    // URI of a resource created at the URI of the current POST request, e.g. /api/rentals/3/payment
    static URI currentLocation() {
        return ServletUriComponentsBuilder.fromCurrentRequest().build().toUri();
    }
}
